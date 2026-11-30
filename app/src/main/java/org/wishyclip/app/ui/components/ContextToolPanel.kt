package org.wishyclip.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.wishyclip.app.R
import org.wishyclip.app.canvas.LassoSelection
import org.wishyclip.app.model.Tool
import org.wishyclip.app.model.displayName
import org.wishyclip.app.model.isBrush
import org.wishyclip.app.ui.design.WishyIcons

/**
 * Tool info / properties: a compact floating panel that only shows what the ACTIVE tool needs
 * (brush: brush / size / opacity / color; eraser: size; fill: tolerance / color; selection: transform
 * actions ...). Chips open the shared options popover ([onOpenToolOptions]) or the brush menu, so
 * the bar stays one row and never covers the canvas with sliders. It scrolls sideways on narrow
 * screens instead of clipping.
 *
 * It is a [DockablePanel]: drag it anywhere, and it re-flows by itself (a row at the top / bottom, a column
 * against the left / right edge, a short rolled-up version in a corner). The editor only keeps it on screen
 * while it is useful (see `onInteract`), so it is never a permanent bar over the canvas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextToolPanel(
    tool: Tool,
    color: Int,
    brushSize: Float,
    opacity: Float,
    fillTolerance: Int,
    onSizeChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onToleranceChange: (Int) -> Unit,
    onOpenColorPicker: () -> Unit,
    onOpenBrushMenu: () -> Unit,
    activeLasso: LassoSelection?,
    onCommitLasso: () -> Unit,
    onCancelLasso: () -> Unit,
    onDeleteLasso: () -> Unit,
    dock: DockableState,
    containerWidth: Dp,
    containerHeight: Dp,
    modifier: Modifier = Modifier,
    onSelectShapeTool: ((Tool) -> Unit)? = null,
    /** Re-opens the text editor for the selected text (null hides the button). */
    onEditText: (() -> Unit)? = null,
    /** Opens the size / opacity popover for the active tool. */
    onOpenToolOptions: () -> Unit = {},
    /** Placement actions for an imported picture (only shown while one is being placed). */
    onFitLasso: () -> Unit = {},
    onFillLasso: () -> Unit = {},
    onRotateLasso: () -> Unit = {},
    onResetProportions: () -> Unit = {},
    /** Selection tool: how an area is outlined, whether one is outlined, and what can be pasted. */
    selectMode: org.wishyclip.app.canvas.SelectMode = org.wishyclip.app.canvas.SelectMode.FREEFORM,
    hasSelection: Boolean = false,
    hasClipboard: Boolean = false,
    onSelectMode: (org.wishyclip.app.canvas.SelectMode) -> Unit = {},
    onMoveSelection: () -> Unit = {},
    onCutSelection: () -> Unit = {},
    onCopySelection: () -> Unit = {},
    onPasteSelection: () -> Unit = {},
    onDeselect: () -> Unit = {},
    /** Called on every touch of the panel, so the editor can keep it open while it is being used. */
    onInteract: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    // Eraser and shapes adjust size right in the bar: the chip expands into a slider (no popover).
    var quickSize by remember(tool) { mutableStateOf(false) }

    @Composable
    fun SizeChip(label: String, inline: Boolean = false) {
        // The leading dot previews the real brush size (clamped so it always fits the chip).
        val dot = (brushSize / 2f).coerceIn(4f, 18f)
        AssistChip(
            onClick = if (inline) ({ quickSize = !quickSize }) else onOpenToolOptions,
            label = { Text(label) },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(dot.dp)
                        .clip(CircleShape)
                        .background(scheme.onSurface)
                )
            }
        )
    }

    @Composable
    fun QuickSizeSlider(vertical: Boolean) {
        if (quickSize) {
            WishySlider(
                value = brushSize,
                onValueChange = onSizeChange,
                valueRange = 1f..100f,
                label = "",
                modifier = Modifier.width(if (vertical) 128.dp else 168.dp)
            )
        }
    }

    @Composable
    fun OpacityChip() {
        AssistChip(
            onClick = onOpenToolOptions,
            label = { Text("${(opacity * 100f).roundToInt()}%") }
        )
    }

    DockablePanel(
        state = dock,
        containerWidth = containerWidth,
        containerHeight = containerHeight,
        modifier = modifier.pointerInput(Unit) {
            // Observe only: any touch on the panel keeps it open a little longer.
            awaitEachGesture {
                awaitPointerEvent(PointerEventPass.Initial)
                onInteract()
            }
        }
    ) { layout, maxWidth, maxHeight ->
        val vertical = !layout.horizontal
        val compact = layout.compact
        // Long sentences only fit in the wide, un-rolled layout.
        val showHints = !vertical && !compact
        AdaptiveStack(vertical, maxWidth, maxHeight) {
            when {
                activeLasso != null && activeLasso.isImported -> {
                    ActionIconButton(
                        iconRes = WishyIcons.Check,
                        contentDescription = stringResource(R.string.ui_place),
                        onClick = onCommitLasso
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.FitScreen,
                        contentDescription = stringResource(R.string.ui_fit_canvas),
                        onClick = onFitLasso
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.RotateRight,
                        contentDescription = stringResource(R.string.ui_rotate_90),
                        onClick = onRotateLasso
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.Close,
                        contentDescription = stringResource(R.string.ui_cancel),
                        onClick = onCancelLasso
                    )
                }

                activeLasso != null -> {
                    ActionIconButton(
                        iconRes = WishyIcons.Check,
                        contentDescription = stringResource(R.string.ui_done),
                        onClick = onCommitLasso
                    )
                    if (activeLasso.isText) {
                        if (onEditText != null) {
                            ActionIconButton(
                                iconRes = WishyIcons.EditNote,
                                contentDescription = stringResource(R.string.ui_edit_text),
                                onClick = onEditText
                            )
                        }
                        ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                        OpacityChip()
                    }
                    ActionIconButton(
                        iconRes = WishyIcons.Undo,
                        contentDescription = stringResource(R.string.ui_put_back),
                        onClick = onCancelLasso
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.Delete,
                        contentDescription = stringResource(R.string.ui_delete),
                        onClick = onDeleteLasso
                    )
                }

                tool.isBrush -> {
                    if (!compact) {
                        AssistChip(
                            onClick = onOpenBrushMenu,
                            label = { Text(tool.displayName) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(brushIcon(tool)),
                                    contentDescription = stringResource(R.string.ui_select_brush),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                    SizeChip("${brushSize.roundToInt()} px")
                    if (!compact) OpacityChip()
                    ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                }

                tool == Tool.ERASER -> {
                    if (showHints) {
                        Text(
                            text = stringResource(R.string.ui_eraser),
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    SizeChip("${brushSize.roundToInt()} px", inline = true)
                    QuickSizeSlider(vertical)
                }

                tool == Tool.FILL -> {
                    AssistChip(
                        onClick = onOpenToolOptions,
                        label = { Text("${stringResource(R.string.ui_fill_tolerance)} $fillTolerance") }
                    )
                    ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                }

                tool == Tool.TEXT -> {
                    if (showHints) {
                        Text(
                            text = stringResource(R.string.ui_tap_the_canvas_to_add_text),
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                    OpacityChip()
                }

                tool == Tool.LINE || tool == Tool.RECT || tool == Tool.ELLIPSE -> {
                    ActionIconButton(
                        iconRes = WishyIcons.ShapeLine,
                        contentDescription = stringResource(R.string.ui_line),
                        selected = tool == Tool.LINE,
                        onClick = { onSelectShapeTool?.invoke(Tool.LINE) }
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.ShapeRect,
                        contentDescription = stringResource(R.string.ui_rectangle),
                        selected = tool == Tool.RECT,
                        onClick = { onSelectShapeTool?.invoke(Tool.RECT) }
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.ShapeEllipse,
                        contentDescription = stringResource(R.string.ui_ellipse),
                        selected = tool == Tool.ELLIPSE,
                        onClick = { onSelectShapeTool?.invoke(Tool.ELLIPSE) }
                    )
                    SizeChip("${brushSize.roundToInt()} px", inline = true)
                    QuickSizeSlider(vertical)
                    ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                }

                // Selection: pick freeform or rectangle, outline an area, then Move, Cut or Copy it.
                // Paste is there whenever something has been cut or copied.
                tool == Tool.LASSO -> {
                    ActionIconButton(
                        iconRes = WishyIcons.Lasso,
                        contentDescription = stringResource(R.string.ui_select_freeform),
                        selected = selectMode == org.wishyclip.app.canvas.SelectMode.FREEFORM,
                        onClick = { onSelectMode(org.wishyclip.app.canvas.SelectMode.FREEFORM) }
                    )
                    ActionIconButton(
                        iconRes = WishyIcons.ShapeRect,
                        contentDescription = stringResource(R.string.ui_select_rectangle),
                        selected = selectMode == org.wishyclip.app.canvas.SelectMode.RECTANGLE,
                        onClick = { onSelectMode(org.wishyclip.app.canvas.SelectMode.RECTANGLE) }
                    )
                    if (hasSelection) {
                        ActionIconButton(
                            iconRes = WishyIcons.Crop,
                            contentDescription = stringResource(R.string.ui_selection_move),
                            selected = true,
                            onClick = onMoveSelection
                        )
                        ActionIconButton(
                            iconRes = WishyIcons.Cut,
                            contentDescription = stringResource(R.string.ui_selection_cut),
                            onClick = onCutSelection
                        )
                        ActionIconButton(
                            iconRes = WishyIcons.Duplicate,
                            contentDescription = stringResource(R.string.ui_selection_copy),
                            onClick = onCopySelection
                        )
                    }
                    if (hasClipboard) {
                        ActionIconButton(
                            iconRes = WishyIcons.Paste,
                            contentDescription = stringResource(R.string.ui_selection_paste),
                            selected = true,
                            onClick = onPasteSelection
                        )
                    }
                    if (hasSelection) {
                        ActionIconButton(
                            iconRes = WishyIcons.Close,
                            contentDescription = stringResource(R.string.ui_selection_deselect),
                            onClick = onDeselect
                        )
                    }
                }

                // Eyedropper: show the colour currently held, and how to change it.
                tool == Tool.EYEDROPPER -> {
                    if (showHints) {
                        Text(
                            text = stringResource(R.string.ui_eyedropper_hint),
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    ColorSwatch(color = Color(color), onClick = onOpenColorPicker, size = 36.dp)
                }

                else -> {
                    Text(
                        text = tool.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

/** Lays the tool chips out as a row (top / bottom, floating) or a column (against a left / right edge). */
@Composable
private fun AdaptiveStack(
    vertical: Boolean,
    maxWidth: Dp,
    maxHeight: Dp,
    content: @Composable () -> Unit
) {
    val scroll = rememberScrollState()
    if (vertical) {
        Column(
            modifier = Modifier
                .widthIn(max = 176.dp)
                .heightIn(max = maxHeight)
                .verticalScroll(scroll, enabled = scroll.maxValue > 0)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    } else {
        Row(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .horizontalScroll(scroll, enabled = scroll.maxValue > 0)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
}
