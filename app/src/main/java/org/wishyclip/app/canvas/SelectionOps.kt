package org.wishyclip.app.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Region
import kotlin.math.ceil
import kotlin.math.floor

/** How the selection tool outlines an area. */
enum class SelectMode { FREEFORM, RECTANGLE }

/**
 * An outlined area of the canvas. It is only an outline: no pixel has been touched, lifted or copied.
 * Move, Cut and Copy all start from one of these. [path] and [bounds] are in layer pixels.
 */
class SelectionMarquee private constructor(
    val path: Path,
    val bounds: RectF,
    private val region: Region
) {
    /** True when the layer-space point is inside the outline. */
    fun contains(x: Float, y: Float): Boolean = region.contains(x.toInt(), y.toInt())

    companion object {
        /** Null when the outline is too small to select anything. [outline] is copied. */
        fun create(outline: Path): SelectionMarquee? {
            val copy = Path(outline)
            val b = RectF()
            copy.computeBounds(b, true)
            if (b.width() < 2f || b.height() < 2f) return null
            val clip = Region(
                floor(b.left).toInt() - 1, floor(b.top).toInt() - 1,
                ceil(b.right).toInt() + 1, ceil(b.bottom).toInt() + 1
            )
            val region = Region()
            region.setPath(copy, clip)
            return SelectionMarquee(copy, b, region)
        }
    }
}

/**
 * Pixels that were copied or cut, waiting to be pasted. They remember where they came from so a paste
 * lands in the same spot (handy when copying a part of a drawing to the next frame). The bitmap is
 * owned by the clipboard: call [release] when it is replaced.
 */
class SelectionClipboard(val pixels: Bitmap, val left: Float, val top: Float) {
    fun release() {
        if (!pixels.isRecycled) pixels.recycle()
    }
}

/** Pixel operations shared by Move, Cut, Copy and the lasso lift. */
object SelectionOps {
    /** The pixels inside an outline, cut out into their own bitmap. */
    class Extracted(val pixels: Bitmap, val bounds: RectF, val rect: Rect)

    /**
     * Copies the pixels of [layer] that lie inside [outline] into a new bitmap. The layer is not changed.
     * Returns null when the outline is empty. The bitmap is exactly as big as the outline's bounds, so a
     * floating selection built from it pivots in the right place.
     */
    fun extract(layer: Bitmap, outline: Path): Extracted? {
        val raw = RectF()
        outline.computeBounds(raw, true)
        val width = ceil(raw.width()).toInt()
        val height = ceil(raw.height()).toInt()
        if (width <= 1 || height <= 1) return null

        val bounds = RectF(raw.left, raw.top, raw.left + width, raw.top + height)
        val rect = Rect(
            floor(bounds.left).toInt().coerceIn(0, layer.width),
            floor(bounds.top).toInt().coerceIn(0, layer.height),
            ceil(bounds.right).toInt().coerceIn(0, layer.width),
            ceil(bounds.bottom).toInt().coerceIn(0, layer.height)
        )
        if (rect.isEmpty) return null

        val floating = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val localPath = Path(outline)
        localPath.offset(-bounds.left, -bounds.top)
        val canvas = Canvas(floating)
        canvas.clipPath(localPath)
        canvas.drawBitmap(layer, -bounds.left, -bounds.top, null)
        return Extracted(floating, bounds, rect)
    }

    /**
     * Erases everything inside [outline]. Not anti-aliased: [extract] cuts with a hard clip, so the pixels
     * removed here must be exactly the pixels that were copied. An anti-aliased clear would eat a faint
     * fringe that is in neither place.
     */
    fun clear(layer: Bitmap, outline: Path) {
        val paint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
        Canvas(layer).drawPath(outline, paint)
    }
}
