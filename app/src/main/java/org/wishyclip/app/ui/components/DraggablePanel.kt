package org.wishyclip.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.wishyclip.app.ui.design.WishyTheme
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------------------------
// Adaptive docking
// ---------------------------------------------------------------------------------------------

/** Which screen edge a docked panel is hugging. */
enum class DockEdge { NONE, LEFT, RIGHT, TOP, BOTTOM }

/**
 * How a panel should lay itself out right now. It changes on drop/release after dragging:
 *  - floating in the open: its natural orientation, full tool set
 *  - hugging a left / right edge: a vertical strip
 *  - hugging a top / bottom edge: a horizontal strip
 *  - pushed into a corner: [compact], it "rolls up" and only shows the tools that matter
 */
data class DockLayout(
    val horizontal: Boolean,
    val compact: Boolean = false
)

private data class Zones(
    val left: Boolean = false,
    val right: Boolean = false,
    val top: Boolean = false,
    val bottom: Boolean = false
) {
    val any get() = left || right || top || bottom
    val corner get() = (left || right) && (top || bottom)
}

/**
 * Position and docking state of one floating panel. Everything is in pixels of the container the panel
 * floats in. While it is dragged the panel follows the finger 1-to-1 without shape-shifting; once it is
 * released near an edge the panel adapts its layout and docks smoothly onto that edge.
 */
@Stable
class DockableState(
    /** The orientation the panel uses when it floats away from every edge. */
    val naturalHorizontal: Boolean,
    private val startFx: Float,
    private val startFy: Float
) {
    private var px by mutableFloatStateOf(0f)
    private var py by mutableFloatStateOf(0f)
    /** 0 = follow the finger / free position, 1 = fully magnetised onto the docked edge(s). */
    private var blend by mutableFloatStateOf(0f)
    private var zones by mutableStateOf(Zones())
    private var ready by mutableStateOf(false)

    var dragging by mutableStateOf(false)
        private set
    var edge by mutableStateOf(DockEdge.NONE)
        private set
    var layout by mutableStateOf(DockLayout(naturalHorizontal))
        private set

    internal var container by mutableStateOf(IntSize.Zero)
        private set
    internal var panel by mutableStateOf(IntSize.Zero)
        private set
    internal var marginPx = 0f
    internal var snapPx = 0f
    private var job: Job? = null

    val isReady: Boolean get() = ready

    // --- geometry -------------------------------------------------------------------------

    private fun minX() = marginPx
    private fun minY() = marginPx
    private fun maxX(c: IntSize = container) = max(marginPx, c.width - panel.width - marginPx)
    private fun maxY(c: IntSize = container) = max(marginPx, c.height - panel.height - marginPx)

    private fun displayedX(c: IntSize = container): Float {
        val free = px.coerceIn(minX(), maxX(c))
        val flush = when {
            zones.left -> minX()
            zones.right -> maxX(c)
            else -> free
        }
        return free + (flush - free) * blend
    }

    private fun displayedY(c: IntSize = container): Float {
        val free = py.coerceIn(minY(), maxY(c))
        val flush = when {
            zones.top -> minY()
            zones.bottom -> maxY(c)
            else -> free
        }
        return free + (flush - free) * blend
    }

    /** Read from a layout lambda: only re-layouts (never recomposes) when the panel moves. */
    internal fun offsetPx(): IntOffset = IntOffset(displayedX().roundToInt(), displayedY().roundToInt())

    /** The panel's rectangle in container pixels (used to open menus next to it). */
    val bounds: Rect
        get() = Rect(Offset(displayedX(), displayedY()), Size(panel.width.toFloat(), panel.height.toFloat()))

    /** Position as a 0..1 fraction of the free space, so it survives rotation and is easy to save. */
    internal fun fractionX(): Float {
        if (!ready) return startFx
        val free = maxX() - minX()
        return if (free <= 0f) 0f else ((displayedX() - minX()) / free).coerceIn(0f, 1f)
    }

    internal fun fractionY(): Float {
        if (!ready) return startFy
        val free = maxY() - minY()
        return if (free <= 0f) 0f else ((displayedY() - minY()) / free).coerceIn(0f, 1f)
    }

    // --- container / panel size bookkeeping -------------------------------------------------

    internal fun updateContainer(new: IntSize) {
        if (new == container) return
        val oldFx = fractionX()
        val oldFy = fractionY()
        val hadOld = ready && container != IntSize.Zero
        container = new
        if (hadOld) {
            // Keep the same relative spot on the new screen size; docked edges follow by themselves.
            px = minX() + oldFx * (maxX() - minX())
            py = minY() + oldFy * (maxY() - minY())
        }
    }

    internal fun onPanelSized(new: IntSize) {
        val old = panel
        panel = new
        if (new.width == 0 || new.height == 0 || container == IntSize.Zero) return
        if (!ready) {
            px = minX() + startFx.coerceIn(0f, 1f) * (maxX() - minX())
            py = minY() + startFy.coerceIn(0f, 1f) * (maxY() - minY())
            applyZones(zonesFor(px, py, Zones()))
            blend = if (zones.any) 1f else 0f
            ready = true
            return
        }
        // Morph in place when layout changes while not being actively dragged.
        if (!dragging && old.width > 0 && old.height > 0) {
            px += (old.width - new.width) / 2f
            py += (old.height - new.height) / 2f
        }
    }

    // --- zones ----------------------------------------------------------------------------

    private fun zonesFor(x: Float, y: Float, prev: Zones): Zones {
        // Hysteresis: it takes a bit more distance to leave an edge than it took to enter it.
        fun near(d: Float, was: Boolean) = d <= (if (was) snapPx * 1.5f else snapPx)
        val left = near(x - minX(), prev.left)
        val top = near(y - minY(), prev.top)
        return Zones(
            left = left,
            right = !left && near(maxX() - x, prev.right),
            top = top,
            bottom = !top && near(maxY() - y, prev.bottom)
        )
    }

    private fun applyZones(z: Zones) {
        zones = z
        val horizontal = when {
            z.corner -> naturalHorizontal
            z.left || z.right -> false
            z.top || z.bottom -> true
            else -> naturalHorizontal
        }
        val nextEdge = when {
            z.left -> DockEdge.LEFT
            z.right -> DockEdge.RIGHT
            z.top -> DockEdge.TOP
            z.bottom -> DockEdge.BOTTOM
            else -> DockEdge.NONE
        }
        if (nextEdge != edge) edge = nextEdge

        val nextLayout = DockLayout(horizontal = horizontal, compact = z.corner)
        if (nextLayout != layout) layout = nextLayout
    }

    // --- gestures -------------------------------------------------------------------------

    internal fun beginDrag() {
        job?.cancel()
        // Freeze the panel exactly where it is on screen and hand control to the finger.
        px = displayedX()
        py = displayedY()
        blend = 0f
        dragging = true
    }

    internal fun dragBy(dx: Float, dy: Float) {
        px = (px + dx).coerceIn(minX(), maxX())
        py = (py + dy).coerceIn(minY(), maxY())
        // Keep layout steady while dragging: adaptation happens upon drop/release so dragging is smooth and flicker-free.
    }

    internal fun launchRelease(scope: CoroutineScope, vx: Float, vy: Float) {
        job?.cancel()
        job = scope.launch { release(vx, vy) }
    }

    internal fun releaseSync(vx: Float = 0f, vy: Float = 0f) {
        dragging = false
        val tx = (px + vx * 0.12f).coerceIn(minX(), maxX())
        val ty = (py + vy * 0.12f).coerceIn(minY(), maxY())
        applyZones(zonesFor(tx, ty, zones))
        blend = if (zones.any) 1f else 0f
    }

    private suspend fun release(vx: Float, vy: Float) {
        dragging = false
        // A flick carries the panel a little further; flicking toward an edge docks it there.
        val tx = (px + vx * 0.12f).coerceIn(minX(), maxX())
        val ty = (py + vy * 0.12f).coerceIn(minY(), maxY())
        applyZones(zonesFor(tx, ty, zones))
        val targetBlend = if (zones.any) 1f else 0f
        val spec = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        val startX = px
        val startY = py
        val startBlend = blend
        coroutineScope {
            launch { animate(startX, tx, animationSpec = spec) { v, _ -> px = v } }
            launch { animate(startY, ty, animationSpec = spec) { v, _ -> py = v } }
            launch { animate(startBlend, targetBlend, animationSpec = spec) { v, _ -> blend = v } }
        }
    }
}

/** Remembers a panel's dock state (position survives rotation / process death). */
@Composable
fun rememberDockableState(
    naturalHorizontal: Boolean,
    startFx: Float,
    startFy: Float,
    /** Rebuilds the state when this changes (e.g. the left-handed setting moves the default spot). */
    key: Any? = null
): DockableState = rememberSaveable(
    key,
    saver = listSaver<DockableState, Float>(
        save = { listOf(it.fractionX(), it.fractionY()) },
        restore = { DockableState(naturalHorizontal, it[0], it[1]) }
    )
) { DockableState(naturalHorizontal, startFx, startFy) }

/**
 * A floating panel that can be dragged by any part of it (no long-press, no handle to hold), follows the
 * finger, keeps a little momentum when thrown, and docks itself to the nearest edge. The [content] is told
 * how to lay itself out ([DockLayout]) and how much room it may use; when that changes, the panel morphs
 * smoothly between layouts.
 *
 * Must be placed directly inside the (top-start aligned) box the panel floats in; [containerWidth] and
 * [containerHeight] are that box's size.
 */
@Composable
fun DockablePanel(
    state: DockableState,
    containerWidth: Dp,
    containerHeight: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (layout: DockLayout, maxWidth: Dp, maxHeight: Dp) -> Unit
) {
    val density = LocalDensity.current
    val margin = WishyTheme.tokens.floatMargin
    val scope = rememberCoroutineScope()
    val cw = with(density) { containerWidth.roundToPx() }
    val ch = with(density) { containerHeight.roundToPx() }
    SideEffect {
        state.marginPx = with(density) { margin.toPx() }
        state.snapPx = with(density) { 44.dp.toPx() }
        state.updateContainer(IntSize(cw, ch))
    }
    val lift by animateFloatAsState(
        targetValue = if (state.dragging) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "dockLift"
    )
    val maxW = containerWidth - margin * 2
    val maxH = containerHeight - margin * 2

    GlassSurface(
        modifier = modifier
            .graphicsLayer {
                // Hidden for the single frame before the first measurement so it never flashes at 0,0.
                alpha = if (state.isReady) 1f else 0f
                scaleX = lift
                scaleY = lift
            }
            .offset { state.offsetPx() }
            .onSizeChanged { state.onPanelSized(it) }
            .dockDrag(state, scope)
    ) {
        AnimatedContent(
            targetState = state.layout,
            transitionSpec = {
                (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.95f)) togetherWith
                    fadeOut(tween(100)) using
                    SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow) }
            },
            label = "dockLayout"
        ) { layout -> content(layout, maxW, maxH) }
    }
}

private fun Modifier.dockDrag(state: DockableState, scope: CoroutineScope): Modifier =
    pointerInput(state) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val tracker = VelocityTracker()
            // Local positions move together with the panel, so velocity is tracked on the summed deltas.
            var travelled = Offset.Zero
            tracker.addPosition(down.uptimeMillis, travelled)

            // Intercept touch slop on Initial pass so child components (buttons, scrollables) don't steal the drag.
            val slop = awaitTouchSlopOnInitialPass(down.id) { change ->
                change.consume()
            } ?: return@awaitEachGesture

            state.beginDrag()
            val finished = dragOnInitialPass(slop.id) { change ->
                val delta = change.positionChange()
                travelled += delta
                tracker.addPosition(change.uptimeMillis, travelled)
                state.dragBy(delta.x, delta.y)
                change.consume()
            }
            val v = if (finished) tracker.calculateVelocity() else Velocity.Zero
            state.launchRelease(scope, v.x, v.y)
        }
    }

private suspend fun AwaitPointerEventScope.awaitTouchSlopOnInitialPass(
    pointerId: PointerId,
    onTouchSlopReached: (PointerInputChange) -> Unit
): PointerInputChange? {
    var pointer = pointerId
    val touchSlop = viewConfiguration.touchSlop
    var totalDx = 0f
    var totalDy = 0f

    while (true) {
        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
        val change = event.changes.firstOrNull { it.id == pointer } ?: return null
        if (change.changedToUpIgnoreConsumed()) {
            val other = event.changes.firstOrNull { it.pressed }
            if (other == null) return null
            pointer = other.id
        } else {
            val delta = change.positionChange()
            totalDx += delta.x
            totalDy += delta.y
            if (hypot(totalDx, totalDy) >= touchSlop) {
                onTouchSlopReached(change)
                return change
            }
        }
    }
}

private suspend fun AwaitPointerEventScope.dragOnInitialPass(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit
): Boolean {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
        val change = event.changes.firstOrNull { it.id == pointer } ?: return false
        if (change.changedToUpIgnoreConsumed()) {
            val other = event.changes.firstOrNull { it.pressed }
            if (other == null) return true
            pointer = other.id
        } else {
            onDrag(change)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Popovers (brush menu, tool options, layers): drag anywhere, open next to what spawned them
// ---------------------------------------------------------------------------------------------

/**
 * Draggable popover: grab it anywhere and it follows the finger straight away (no long-press), never
 * leaving its parent. With [spawn] the popover first opens at a computed spot (see [spawnBeside] /
 * [spawnAtCorner]) instead of wherever the layout put it.
 */
@Composable
fun Modifier.draggablePanel(
    spawn: ((panel: IntSize, container: IntSize, natural: Offset) -> Offset)? = null
): Modifier {
    var offsetX by rememberSaveable { mutableStateOf(0f) }
    var offsetY by rememberSaveable { mutableStateOf(0f) }
    var spawned by rememberSaveable { mutableStateOf(spawn == null) }
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    return this
        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
        .onGloballyPositioned { c ->
            coords = c
            if (!spawned && spawn != null) {
                val parent = c.parentLayoutCoordinates
                if (parent != null) {
                    // The offset is still zero here, so this is where the layout naturally put the panel.
                    val natural = c.positionInParent()
                    val target = spawn(c.size, parent.size, natural)
                    offsetX = target.x - natural.x
                    offsetY = target.y - natural.y
                    spawned = true
                }
            }
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val slop = awaitTouchSlopOnInitialPass(down.id) { change -> change.consume() }
                    ?: return@awaitEachGesture
                dragOnInitialPass(slop.id) { change ->
                    val delta = change.positionChange()
                    var dx = delta.x
                    var dy = delta.y
                    val c = coords
                    val parent = c?.parentLayoutCoordinates
                    if (c != null && c.isAttached && parent != null) {
                        val r = c.boundsInParent()
                        val loX = -r.left
                        val hiX = parent.size.width - r.right
                        val loY = -r.top
                        val hiY = parent.size.height - r.bottom
                        dx = if (loX > hiX) 0f else dx.coerceIn(loX, hiX)
                        dy = if (loY > hiY) 0f else dy.coerceIn(loY, hiY)
                    }
                    offsetX += dx
                    offsetY += dy
                    change.consume()
                }
            }
        }
}

/**
 * Opens a popover next to [anchor] (e.g. the tool rail): on the side of a vertical anchor that has room,
 * or above / below a horizontal one. Always clamped inside the container.
 */
fun spawnBeside(anchor: Rect, marginPx: Float): (IntSize, IntSize, Offset) -> Offset = { panel, container, _ ->
    val x: Float
    val y: Float
    if (anchor.height >= anchor.width) {
        x = if (anchor.center.x < container.width / 2f) anchor.right + marginPx else anchor.left - panel.width - marginPx
        y = anchor.top
    } else {
        x = anchor.center.x - panel.width / 2f
        y = if (anchor.center.y < container.height / 2f) anchor.bottom + marginPx else anchor.top - panel.height - marginPx
    }
    Offset(
        x.coerceIn(marginPx, max(marginPx, container.width - panel.width - marginPx)),
        y.coerceIn(marginPx, max(marginPx, container.height - panel.height - marginPx))
    )
}

/** Opens a popover in a corner of the container (the layers panel uses the opposite corner to the tool rail). */
fun spawnAtCorner(atEnd: Boolean, atTop: Boolean, marginPx: Float): (IntSize, IntSize, Offset) -> Offset =
    { panel, container, _ ->
        Offset(
            if (atEnd) max(marginPx, container.width - panel.width - marginPx) else marginPx,
            if (atTop) marginPx else max(marginPx, container.height - panel.height - marginPx)
        )
    }
