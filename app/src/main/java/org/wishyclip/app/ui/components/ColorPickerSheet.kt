package org.wishyclip.app.ui.components

import org.wishyclip.app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.painterResource
import org.wishyclip.app.ui.design.WishyIcons
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.wishyclip.app.ui.design.WishyTheme
import org.wishyclip.app.ui.design.themes.DarkTokens
import org.wishyclip.app.ui.design.themes.LightTokens
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.positionChange
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import java.util.Locale

private val PresetSwatches: List<Int> = listOf(
    0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFFFF5252.toInt(), 0xFFFF7A3D.toInt(),
    0xFFFFC107.toInt(), 0xFF4CAF50.toInt(), 0xFF00BCD4.toInt(), 0xFF2196F3.toInt(),
    0xFF9C27B0.toInt(), 0xFFE91E63.toInt(), 0xFF795548.toInt(), 0xFF607D8B.toInt()
)

/** The five ways of choosing a color; the choice is remembered by the editor between openings. */
enum class ColorPickerStyle(val label: String) {
    WHEEL("Wheel"),
    CLASSIC("Classic"),
    HARMONY("Harmony"),
    VALUE("Value"),
    SWATCH("Swatch")
}

/** 12 columns x 6 rows: a gray ramp, then every hue from pastel to deep. */
private val SwatchPalette: List<Int> by lazy {
    val out = ArrayList<Int>(72)
    for (i in 0 until 12) {
        val g = (i * 255f / 11f).roundToInt()
        out.add(android.graphics.Color.rgb(g, g, g))
    }
    val rows = listOf(0.30f to 1f, 0.60f to 1f, 1f to 1f, 1f to 0.72f, 1f to 0.45f)
    for ((sat, value) in rows) {
        for (h in 0 until 12) out.add(android.graphics.Color.HSVToColor(floatArrayOf(h * 30f, sat, value)))
    }
    out
}

private val HueColors = listOf(
    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
)

@Composable
fun ColorPickerSheet(
    initialColor: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    /** Closes the sheet and lets the user tap the canvas to pick a color; null hides the button. */
    onEyedropper: (() -> Unit)? = null,
    /**
     * The color that was active before the picker was first opened, shown as "Old" and restored by
     * Cancel. [initialColor] follows the brush live (every change is applied at once), so it cannot
     * be used for this; when null the color at first composition is used.
     */
    oldColor: Int? = null,
    /** Brush opacity 0..1 and its setter; null hides the opacity slider. */
    opacity: Float = 1f,
    onOpacityChange: ((Float) -> Unit)? = null,
    /** Which layout is shown, and told when the user switches (so the editor can remember it). */
    style: ColorPickerStyle = ColorPickerStyle.WHEEL,
    onStyleChange: (ColorPickerStyle) -> Unit = {}
) {
    val tokens = WishyTheme.tokens
    // Every change is applied to the brush immediately via onPick; this is what Cancel restores.
    val originalColor = remember { oldColor ?: initialColor }
    val originalOpacity = remember { opacity }
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor, it) } }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    var currentStyle by remember { mutableStateOf(style) }

    val hsvArgb = remember(hue, sat, value) {
        android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
    }
    // A color typed as hex (or tapped as a swatch) is kept EXACTLY; the HSV round trip can be off by one
    // in a channel. The exact value is used only while hue/saturation/value are still the ones it produced.
    var exactColor by remember { mutableStateOf<Int?>(null) }
    var exactHsv by remember { mutableStateOf<FloatArray?>(null) }
    val argb = exactColor?.takeIf {
        exactHsv?.let { h -> h[0] == hue && h[1] == sat && h[2] == value } == true
    } ?: hsvArgb

    // Selecting a color applies it right away (no separate confirm step).
    // (Skipped until something actually changed, so opening the sheet never nudges the color.)
    androidx.compose.runtime.LaunchedEffect(argb) {
        val changed = exactColor != null || hue != start[0] || sat != start[1] || value != start[2]
        if (changed) onPick(argb)
    }

    var hexText by remember(argb) {
        mutableStateOf(String.format(Locale.US, "%06X", 0xFFFFFF and argb))
    }

    fun setFrom(c: Int) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c, hsv)
        hue = hsv[0]
        sat = hsv[1]
        value = hsv[2]
        exactColor = c or 0xFF000000.toInt()
        exactHsv = floatArrayOf(hsv[0], hsv[1], hsv[2])
    }

    val onHexChange: (String) -> Unit = { input ->
        hexText = input
        try {
            val clean = input.removePrefix("#").trim()
            if (clean.length == 6) {
                setFrom(clean.toLong(16).toInt() or 0xFF000000.toInt())
            }
        } catch (_: Exception) {}
    }

    // Full-screen scrim overlay
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onDismiss() })
            },
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            modifier = modifier
                .padding(tokens.spaceMedium)
                .widthIn(max = 400.dp)
                .pointerInput(Unit) { detectTapGestures { } },
            shape = RoundedCornerShape(tokens.largeRadius)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .padding(tokens.spaceMedium)
                    .heightIn(max = 600.dp)
            ) {
                val pickerSize = minOf(maxWidth, 280.dp)

                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(tokens.spaceSmall)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ui_color),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tokens.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(tokens.spaceXs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onEyedropper != null) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button, onClickLabel = stringResource(R.string.ui_pick_from_canvas)) { onEyedropper() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(WishyIcons.Eyedropper),
                                        contentDescription = stringResource(R.string.ui_pick_from_canvas),
                                        tint = tokens.onSurface,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(tokens.smallRadius))
                                    .clickable(role = Role.Button) {
                                        onPick(originalColor)
                                        onOpacityChange?.invoke(originalOpacity)
                                        onDismiss()
                                    }
                                    .padding(horizontal = tokens.spaceSmall, vertical = tokens.spaceXs)
                            ) {
                                Text(stringResource(R.string.ui_cancel), style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(tokens.smallRadius))
                                    .background(tokens.primary)
                                    .clickable(role = Role.Button) { onDismiss() }
                                    .padding(horizontal = tokens.spaceMedium, vertical = tokens.spaceXs)
                            ) {
                                Text(stringResource(R.string.ui_done), style = MaterialTheme.typography.labelMedium, color = tokens.onPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    StyleTabs(
                        selected = currentStyle,
                        onSelect = {
                            currentStyle = it
                            onStyleChange(it)
                        }
                    )

                    // The chosen layout of the color chooser itself.
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        when (currentStyle) {
                            ColorPickerStyle.WHEEL -> ColorWheel(
                                hue = hue, sat = sat, value = value,
                                onHueChange = { hue = it },
                                onSatValChange = { s, v -> sat = s; value = v },
                                modifier = Modifier.size(pickerSize)
                            )

                            ColorPickerStyle.CLASSIC -> Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceSmall)) {
                                SatValSquare(
                                    hue = hue, sat = sat, value = value,
                                    onSatValChange = { s, v -> sat = s; value = v },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(tokens.smallRadius))
                                )
                                HueBar(
                                    hue = hue,
                                    onHueChange = { hue = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(tokens.smallRadius))
                                )
                                PresetSwatchesGrid(
                                    currentColor = argb,
                                    onSelectSwatch = { setFrom(it); onPick(it or 0xFF000000.toInt()); onDismiss() }
                                )
                            }

                            ColorPickerStyle.HARMONY -> Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceSmall)) {
                                SatValSquare(
                                    hue = hue, sat = sat, value = value,
                                    onSatValChange = { s, v -> sat = s; value = v },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(tokens.smallRadius))
                                )
                                HueBar(
                                    hue = hue,
                                    onHueChange = { hue = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(tokens.smallRadius))
                                )
                                HarmonyRows(hue = hue, sat = sat, value = value, onSelect = { setFrom(it) })
                            }

                            ColorPickerStyle.VALUE -> ValueSliders(
                                hue = hue, sat = sat, value = value,
                                onHue = { hue = it }, onSat = { sat = it }, onValue = { value = it }
                            )

                            ColorPickerStyle.SWATCH -> SwatchGrid(
                                current = argb,
                                onSelect = { setFrom(it) }
                            )
                        }
                    }

                    if (onOpacityChange != null) {
                        OpacityBar(
                            color = Color(argb or 0xFF000000.toInt()),
                            opacity = opacity,
                            onOpacityChange = onOpacityChange
                        )
                    }

                    ColorComparisonAndHex(
                        initialColor = originalColor,
                        currentColor = argb,
                        initialOpacity = originalOpacity,
                        currentOpacity = opacity,
                        hexText = hexText,
                        onHexChange = onHexChange
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Style tabs
// ---------------------------------------------------------------------------------------------

@Composable
private fun StyleTabs(selected: ColorPickerStyle, onSelect: (ColorPickerStyle) -> Unit) {
    val tokens = WishyTheme.tokens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(tokens.spaceXs)
    ) {
        for (style in ColorPickerStyle.values()) {
            val isSelected = style == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) tokens.primary else tokens.surfaceVariant)
                    .clickable(role = Role.Tab, onClickLabel = style.label) { onSelect(style) }
                    .semantics { this.selected = isSelected }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) tokens.onPrimary else tokens.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Opacity (checkerboard under a transparent -> color gradient)
// ---------------------------------------------------------------------------------------------

private const val MinOpacity = 0.05f

/** Classic transparency grid. */
private fun DrawScope.drawChecker(cell: Float) {
    val light = Color(0xFFFFFFFF)
    val dark = Color(0xFFD0D0D0)
    drawRect(light)
    val cols = (size.width / cell).toInt() + 1
    val rows = (size.height / cell).toInt() + 1
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c) % 2 == 1) {
                drawRect(
                    color = dark,
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(
                        min(cell, size.width - c * cell).coerceAtLeast(0f),
                        min(cell, size.height - r * cell).coerceAtLeast(0f)
                    )
                )
            }
        }
    }
}

/** A color shown over the transparency grid, so semi-transparent colors read as what they are. */
private fun Modifier.checkerBehind(cell: Float = 6f): Modifier = this.drawBehind {
    drawChecker(cell * density)
}

@Composable
private fun OpacityBar(
    color: Color,
    opacity: Float,
    onOpacityChange: (Float) -> Unit
) {
    val tokens = WishyTheme.tokens
    Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceXs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Opacity", style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceVariant)
            Text("${(opacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = tokens.onSurface)
        }
        GradientSlider(
            fraction = ((opacity - MinOpacity) / (1f - MinOpacity)).coerceIn(0f, 1f),
            onFractionChange = { onOpacityChange(MinOpacity + it * (1f - MinOpacity)) },
            brush = Brush.horizontalGradient(listOf(color.copy(alpha = MinOpacity), color)),
            thumbColor = color.copy(alpha = opacity),
            checker = true,
            modifier = Modifier.fillMaxWidth().height(28.dp)
        )
    }
}

/**
 * A pill-shaped slider whose track is painted by [brush] (optionally over a transparency grid).
 * [fraction] is 0..1 along the track.
 */
@Composable
private fun GradientSlider(
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    brush: Brush,
    thumbColor: Color,
    modifier: Modifier = Modifier,
    checker: Boolean = false
) {
    val currentOnChange by rememberUpdatedState(onFractionChange)
    val tokens = WishyTheme.tokens
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .then(if (checker) Modifier.checkerBehind() else Modifier)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val pad = size.height / 2f
                    fun update(x: Float) {
                        currentOnChange(((x - pad) / (size.width - 2f * pad).coerceAtLeast(1f)).coerceIn(0f, 1f))
                    }
                    update(down.position.x)
                    down.consume()
                    drag(down.id) { change ->
                        update(change.position.x)
                        change.consume()
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = brush)
            val pad = size.height / 2f
            val cx = pad + fraction.coerceIn(0f, 1f) * (size.width - 2f * pad)
            val r = size.height / 2f - 2.dp.toPx()
            // Thumb: the current color over its own little transparency grid, ringed for contrast.
            clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(cx, size.height / 2f), r)) }) {
                drawChecker(5.dp.toPx())
                drawRect(thumbColor)
            }
            drawCircle(Color.White, radius = r, center = Offset(cx, size.height / 2f), style = Stroke(3.dp.toPx()))
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = r + 1.5.dp.toPx(), center = Offset(cx, size.height / 2f), style = Stroke(1.dp.toPx()))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Wheel: hue ring around a saturation / value disc
// ---------------------------------------------------------------------------------------------

@Composable
private fun ColorWheel(
    hue: Float,
    sat: Float,
    value: Float,
    onHueChange: (Float) -> Unit,
    onSatValChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueCb by rememberUpdatedState(onHueChange)
    val svCb by rememberUpdatedState(onSatValChange)
    val pureHue = remember(hue) { Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f))) }
    val current = remember(hue, sat, value) { Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))) }

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val center = Offset(size.width / 2f, size.height / 2f)
                val outer = min(size.width, size.height) / 2f
                val ringWidth = outer * 0.17f
                val gap = outer * 0.06f
                val discRadius = outer - ringWidth - gap
                // Where the gesture began decides what it edits: the ring (hue) or the disc (shade).
                val onRing = hypot(down.position.x - center.x, down.position.y - center.y) > discRadius + gap / 2f

                fun update(p: Offset) {
                    val dx = p.x - center.x
                    val dy = p.y - center.y
                    if (onRing) {
                        val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        hueCb(((deg % 360f) + 360f) % 360f)
                    } else {
                        val len = hypot(dx, dy)
                        val k = if (len > discRadius) discRadius / len else 1f
                        val x = dx * k
                        val y = dy * k
                        svCb(
                            (x / (2f * discRadius) + 0.5f).coerceIn(0f, 1f),
                            (1f - (y / (2f * discRadius) + 0.5f)).coerceIn(0f, 1f)
                        )
                    }
                }
                update(down.position)
                down.consume()
                drag(down.id) { change ->
                    update(change.position)
                    change.consume()
                }
            }
        }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outer = min(size.width, size.height) / 2f
        val ringWidth = outer * 0.17f
        val gap = outer * 0.06f
        val discRadius = outer - ringWidth - gap

        // Hue ring (the sweep gradient starts at 3 o'clock and runs clockwise, which is exactly hue 0..360).
        drawCircle(
            brush = Brush.sweepGradient(HueColors, center),
            radius = outer - ringWidth / 2f,
            center = center,
            style = Stroke(width = ringWidth)
        )

        // Saturation / value disc.
        val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, discRadius)) }
        clipPath(disc) {
            val tl = Offset(center.x - discRadius, center.y - discRadius)
            val sz = Size(discRadius * 2f, discRadius * 2f)
            drawRect(pureHue, tl, sz)
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.White, Color.Transparent), startX = tl.x, endX = tl.x + sz.width),
                topLeft = tl, size = sz
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = tl.y, endY = tl.y + sz.height),
                topLeft = tl, size = sz
            )
        }

        // Hue handle on the ring.
        val a = Math.toRadians(hue.toDouble())
        val ringR = outer - ringWidth / 2f
        val hueHandle = Offset(center.x + (cos(a) * ringR).toFloat(), center.y + (sin(a) * ringR).toFloat())
        val hr = ringWidth * 0.62f
        drawCircle(pureHue, radius = hr, center = hueHandle)
        drawCircle(Color.White, radius = hr, center = hueHandle, style = Stroke(3.dp.toPx()))
        drawCircle(Color.Black.copy(alpha = 0.35f), radius = hr + 1.5.dp.toPx(), center = hueHandle, style = Stroke(1.dp.toPx()))

        // Shade handle in the disc.
        val sv = Offset(
            center.x + (sat - 0.5f) * 2f * discRadius,
            center.y + ((1f - value) - 0.5f) * 2f * discRadius
        )
        val dx = sv.x - center.x
        val dy = sv.y - center.y
        val len = hypot(dx, dy)
        val k = if (len > discRadius) discRadius / len else 1f
        val handle = Offset(center.x + dx * k, center.y + dy * k)
        drawCircle(current, radius = 11.dp.toPx(), center = handle)
        drawCircle(Color.White, radius = 11.dp.toPx(), center = handle, style = Stroke(3.dp.toPx()))
        drawCircle(Color.Black.copy(alpha = 0.35f), radius = 12.5.dp.toPx(), center = handle, style = Stroke(1.dp.toPx()))
    }
}

// ---------------------------------------------------------------------------------------------
// Value: one gradient slider per component
// ---------------------------------------------------------------------------------------------

@Composable
private fun ValueSliders(
    hue: Float,
    sat: Float,
    value: Float,
    onHue: (Float) -> Unit,
    onSat: (Float) -> Unit,
    onValue: (Float) -> Unit
) {
    val tokens = WishyTheme.tokens
    fun hsv(h: Float, s: Float, v: Float) = Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))

    @Composable
    fun Row3(label: String, readout: String, content: @Composable () -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceXs)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceVariant)
                Text(readout, style = MaterialTheme.typography.labelMedium, color = tokens.onSurface)
            }
            content()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceSmall)) {
        Row3("Hue", "${hue.roundToInt()}°") {
            GradientSlider(
                fraction = hue / 360f,
                onFractionChange = { onHue(it * 360f) },
                brush = Brush.horizontalGradient(HueColors),
                thumbColor = hsv(hue, 1f, 1f),
                modifier = Modifier.fillMaxWidth().height(28.dp)
            )
        }
        Row3("Saturation", "${(sat * 100f).roundToInt()}%") {
            GradientSlider(
                fraction = sat,
                onFractionChange = onSat,
                brush = Brush.horizontalGradient(listOf(hsv(hue, 0f, value), hsv(hue, 1f, value))),
                thumbColor = hsv(hue, sat, value),
                modifier = Modifier.fillMaxWidth().height(28.dp)
            )
        }
        Row3("Brightness", "${(value * 100f).roundToInt()}%") {
            GradientSlider(
                fraction = value,
                onFractionChange = onValue,
                brush = Brush.horizontalGradient(listOf(Color.Black, hsv(hue, sat, 1f))),
                thumbColor = hsv(hue, sat, value),
                modifier = Modifier.fillMaxWidth().height(28.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Swatch: a big palette grid
// ---------------------------------------------------------------------------------------------

@Composable
private fun SwatchGrid(current: Int, onSelect: (Int) -> Unit) {
    val tokens = WishyTheme.tokens
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (row in SwatchPalette.chunked(12)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in row) {
                    val isSelected = (current and 0xFFFFFF) == (c and 0xFFFFFF)
                    val hex = "#%06X".format(c and 0xFFFFFF)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(c))
                            .border(
                                if (isSelected) 3.dp else 0.5.dp,
                                if (isSelected) tokens.primary else tokens.glassBorder,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable(role = Role.Button, onClickLabel = hex) { onSelect(c) }
                            .semantics { contentDescription = hex; selected = isSelected }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Harmony: related colors of the current one
// ---------------------------------------------------------------------------------------------

@Composable
private fun HarmonyRows(hue: Float, sat: Float, value: Float, onSelect: (Int) -> Unit) {
    val tokens = WishyTheme.tokens
    val schemes = listOf(
        "Complementary" to floatArrayOf(0f, 180f),
        "Analogous" to floatArrayOf(-30f, 0f, 30f),
        "Triadic" to floatArrayOf(0f, 120f, 240f),
        "Split" to floatArrayOf(0f, 150f, 210f),
        "Square" to floatArrayOf(0f, 90f, 180f, 270f)
    )
    Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceXs)) {
        for ((name, offsets) in schemes) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(tokens.spaceSmall)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceVariant,
                    modifier = Modifier.width(92.dp)
                )
                for (o in offsets) {
                    val c = android.graphics.Color.HSVToColor(floatArrayOf(((hue + o) % 360f + 360f) % 360f, sat, value))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(c))
                            .border(1.5.dp, tokens.glassBorder, CircleShape)
                            .clickable(role = Role.Button, onClickLabel = name) { onSelect(c) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Classic pieces (shared)
// ---------------------------------------------------------------------------------------------

@Composable
private fun SatValSquare(
    hue: Float,
    sat: Float,
    value: Float,
    onSatValChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }

    Box(
        modifier = modifier
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height).coerceIn(0f, 1f)
                    onSatValChange(s, v)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                    onSatValChange(s, v)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(color = pureHueColor)

            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.White, Color.Transparent)
                )
            )

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black)
                )
            )

            val handleX = sat * w
            val handleY = (1f - value) * h
            drawCircle(
                color = Color.Black,
                radius = 7.dp.toPx(),
                center = Offset(handleX, handleY),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(handleX, handleY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun HueBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val h = (offset.x / size.width * 360f).coerceIn(0f, 360f)
                    onHueChange(h)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                    onHueChange(h)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.horizontalGradient(colors = HueColors)
            )

            val handleX = (hue / 360f) * w
            drawCircle(
                color = Color.Black,
                radius = 8.dp.toPx(),
                center = Offset(handleX, h / 2f),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = 7.dp.toPx(),
                center = Offset(handleX, h / 2f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun ColorComparisonAndHex(
    initialColor: Int,
    currentColor: Int,
    initialOpacity: Float,
    currentOpacity: Float,
    hexText: String,
    onHexChange: (String) -> Unit
) {
    val tokens = WishyTheme.tokens
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.spaceSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(tokens.smallRadius))
                .border(1.dp, tokens.glassBorder, RoundedCornerShape(tokens.smallRadius))
        ) {
            ComparisonHalf(color = initialColor, alpha = initialOpacity, label = stringResource(R.string.ui_color_old), modifier = Modifier.weight(1f))
            ComparisonHalf(color = currentColor, alpha = currentOpacity, label = stringResource(R.string.ui_color_new), modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier
                .width(100.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(tokens.smallRadius))
                .background(tokens.surfaceVariant)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("#", style = MaterialTheme.typography.labelSmall, color = tokens.onSurfaceVariant)
            BasicTextField(
                value = hexText,
                // Only hex digits (and an optional #), at most 7 characters: stops junk like "zz!!" or 40-char pastes.
                onValueChange = { raw ->
                    onHexChange(raw.filter { c -> c == '#' || c.isDigit() || c.lowercaseChar() in 'a'..'f' }.take(7))
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.labelSmall.copy(color = tokens.onSurface),
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
private fun ComparisonHalf(color: Int, alpha: Float, label: String, modifier: Modifier = Modifier) {
    val c = Color(color or 0xFF000000.toInt())
    Box(
        modifier = modifier
            .fillMaxHeight()
            .checkerBehind()
            .background(c.copy(alpha = alpha)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            // Semi-transparent colors mostly show the white / gray grid, so judge contrast on that blend.
            color = if (c.copy(alpha = alpha).compositeOver(Color.White).luminance() > 0.5f) Color.Black else Color.White
        )
    }
}

@Composable
private fun PresetSwatchesGrid(
    currentColor: Int,
    onSelectSwatch: (Int) -> Unit
) {
    val tokens = WishyTheme.tokens
    Column(verticalArrangement = Arrangement.spacedBy(tokens.spaceXs)) {
        for (rowColors in listOf(PresetSwatches.take(6), PresetSwatches.drop(6))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (c in rowColors) {
                    val hex = "#%06X".format(c and 0xFFFFFF)
                    val swatchLabel = stringResource(R.string.ui_color_swatch, hex)
                    // Compare RGB only: the alpha byte is irrelevant to which swatch is "the" color.
                    val isSelected = (currentColor and 0xFFFFFF) == (c and 0xFFFFFF)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClickLabel = swatchLabel) { onSelectSwatch(c) }
                            .semantics { contentDescription = swatchLabel; selected = isSelected },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(
                                    if (isSelected) 3.dp else 1.5.dp,
                                    if (isSelected) tokens.primary else tokens.glassBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(WishyIcons.Check),
                                    contentDescription = null,
                                    tint = if (Color(c).luminance() > 0.5f) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "ColorPickerSheet Light")
@Composable
private fun ColorPickerSheetLightPreview() {
    WishyTheme(tokens = LightTokens) {
        ColorPickerSheet(initialColor = 0xFFE53935.toInt(), onPick = {}, onDismiss = {})
    }
}

@Preview(name = "ColorPickerSheet Dark")
@Composable
private fun ColorPickerSheetDarkPreview() {
    WishyTheme(tokens = DarkTokens) {
        ColorPickerSheet(initialColor = 0xFF1E88E5.toInt(), onPick = {}, onDismiss = {})
    }
}
