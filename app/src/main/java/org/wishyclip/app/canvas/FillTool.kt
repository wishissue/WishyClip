package org.wishyclip.app.canvas

import android.graphics.Bitmap
import kotlin.math.abs

/**
 * Scanline flood fill with tolerance running off the main thread.
 */
interface FillTool {
    /** @return true if any pixel changed. */
    fun fill(target: Bitmap, x: Int, y: Int, argb: Int, tolerance: Int): Boolean
}

/**
 * Flood fill that leaves no halo.
 *
 * A plain flood fill stops at the first pixel that differs from the clicked colour. Strokes are
 * anti-aliased, so their edge is a ramp of semi-transparent pixels that the fill refuses to touch;
 * once the layer is composited those pixels show the paper through them as a pale rim between the
 * fill and the outline. After the flood we therefore *grow* the fill under the outline: every
 * semi-transparent pixel that touches the filled area (up to [GrowPasses] pixels deep, which covers
 * hard, soft and blurred edges) gets the fill colour composited BEHIND it. Opaque outline pixels are
 * never touched, and pixels of other regions (they match the clicked colour) are never entered, so
 * the fill cannot leak through a thin line.
 */
class ScanlineFillTool : FillTool {
    override fun fill(target: Bitmap, x: Int, y: Int, argb: Int, tolerance: Int): Boolean {
        val width = target.width
        val height = target.height
        val startX = x
        val startY = y
        if (startX !in 0 until width || startY !in 0 until height) return false

        val pixels = IntArray(width * height)
        target.getPixels(pixels, 0, width, 0, 0, width, height)

        val targetIndex = startY * width + startX
        val targetColor = pixels[targetIndex]

        if (colorMatches(targetColor, argb, 0)) return false

        val visited = BooleanArray(width * height)
        // One packed (y * width + x) stack that grows on demand. It used to be two full-canvas IntArrays
        // (70 MB on a 4096x2160 canvas) that were almost never needed, and a full stack silently dropped spans.
        var stack = IntArray(1024)
        var stackSize = 0

        stack[stackSize++] = startY * width + startX

        var changed = false
        // Bounding box of the filled area: the edge growth below only has to look around it.
        var minX = width
        var maxX = -1
        var minY = height
        var maxY = -1

        while (stackSize > 0) {
            val packed = stack[--stackSize]
            val currX = packed % width
            val currY = packed / width

            var left = currX
            while (left >= 0) {
                val idx = currY * width + left
                if (visited[idx] || !colorMatches(pixels[idx], targetColor, tolerance)) break
                left--
            }
            left++

            var right = currX
            while (right < width) {
                val idx = currY * width + right
                if (visited[idx] || !colorMatches(pixels[idx], targetColor, tolerance)) break
                right++
            }
            right--

            if (right >= left) {
                if (left < minX) minX = left
                if (right > maxX) maxX = right
                if (currY < minY) minY = currY
                if (currY > maxY) maxY = currY
            }

            for (i in left..right) {
                val idx = currY * width + i
                pixels[idx] = argb
                visited[idx] = true
                changed = true
            }

            for (nextY in intArrayOf(currY - 1, currY + 1)) {
                if (nextY in 0 until height) {
                    var inSpan = false
                    for (i in left..right) {
                        val idx = nextY * width + i
                        val matches = !visited[idx] && colorMatches(pixels[idx], targetColor, tolerance)
                        if (!inSpan && matches) {
                            if (stackSize == stack.size) stack = stack.copyOf(stack.size * 2)
                            stack[stackSize++] = nextY * width + i
                            inSpan = true
                        } else if (inSpan && !matches) {
                            inSpan = false
                        }
                    }
                }
            }
        }

        if (changed) {
            growUnderEdges(pixels, visited, width, height, argb, targetColor, tolerance, minX, maxX, minY, maxY)
            target.setPixels(pixels, 0, width, 0, 0, width, height)
        }
        return changed
    }

    /**
     * Pushes the fill colour under the semi-transparent rim of the outline (see the class comment).
     * [visited] marks the filled area and is extended with every rim pixel that was reached.
     */
    private fun growUnderEdges(
        pixels: IntArray,
        visited: BooleanArray,
        width: Int,
        height: Int,
        fill: Int,
        targetColor: Int,
        tolerance: Int,
        minX: Int,
        maxX: Int,
        minY: Int,
        maxY: Int
    ) {
        var x0 = (minX - GrowPasses).coerceAtLeast(0)
        var x1 = (maxX + GrowPasses).coerceAtMost(width - 1)
        var y0 = (minY - GrowPasses).coerceAtLeast(0)
        var y1 = (maxY + GrowPasses).coerceAtMost(height - 1)
        if (x1 < x0 || y1 < y0) return

        var rim = IntArray(256)
        repeat(GrowPasses) {
            var rimSize = 0
            for (py in y0..y1) {
                val row = py * width
                for (px in x0..x1) {
                    val idx = row + px
                    if (visited[idx]) continue
                    val c = pixels[idx]
                    // Fully opaque pixels are the outline itself; pixels that match the clicked colour belong
                    // to some other empty region and must not be entered.
                    if ((c ushr 24) == 0xFF || colorMatches(c, targetColor, tolerance)) continue
                    val touches = (px > 0 && visited[idx - 1]) ||
                        (px < width - 1 && visited[idx + 1]) ||
                        (py > 0 && visited[idx - width]) ||
                        (py < height - 1 && visited[idx + width])
                    if (!touches) continue
                    if (rimSize == rim.size) rim = rim.copyOf(rim.size * 2)
                    rim[rimSize++] = idx
                }
            }
            if (rimSize == 0) return
            // Applied after the scan so one pass grows exactly one pixel, never a chain across the pass.
            for (i in 0 until rimSize) {
                val idx = rim[i]
                pixels[idx] = compositeOver(pixels[idx], fill)
                visited[idx] = true
            }
        }
    }

    /** [src] (straight ARGB) drawn over [dst] (straight ARGB). */
    private fun compositeOver(src: Int, dst: Int): Int {
        val sa = (src ushr 24) and 0xFF
        if (sa == 0xFF) return src
        val da = (dst ushr 24) and 0xFF
        if (sa == 0) return dst
        val sAlpha = sa / 255f
        val dAlpha = da / 255f
        val outAlpha = sAlpha + dAlpha * (1f - sAlpha)
        if (outAlpha <= 0f) return 0
        fun mix(shift: Int): Int {
            val sc = (src ushr shift) and 0xFF
            val dc = (dst ushr shift) and 0xFF
            val v = (sc * sAlpha + dc * dAlpha * (1f - sAlpha)) / outAlpha
            return (v + 0.5f).toInt().coerceIn(0, 255)
        }
        val a = (outAlpha * 255f + 0.5f).toInt().coerceIn(0, 255)
        return (a shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    private fun colorMatches(c1: Int, c2: Int, tolerance: Int): Boolean {
        if (c1 == c2) return true
        if (tolerance <= 0) return false
        val a1 = (c1 ushr 24) and 0xFF
        val a2 = (c2 ushr 24) and 0xFF
        // Two (nearly) invisible pixels are the same "empty": their leftover RGB means nothing.
        if (a1 <= tolerance && a2 <= tolerance) return true
        val r1 = (c1 ushr 16) and 0xFF
        val g1 = (c1 ushr 8) and 0xFF
        val b1 = c1 and 0xFF

        val r2 = (c2 ushr 16) and 0xFF
        val g2 = (c2 ushr 8) and 0xFF
        val b2 = c2 and 0xFF

        return abs(a1 - a2) <= tolerance &&
                abs(r1 - r2) <= tolerance &&
                abs(g1 - g2) <= tolerance &&
                abs(b1 - b2) <= tolerance
    }

    private companion object {
        /** How many pixels deep the fill is pushed under a soft outline. */
        const val GrowPasses = 3
    }
}
