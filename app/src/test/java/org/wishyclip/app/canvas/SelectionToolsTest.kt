package org.wishyclip.app.canvas

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The Select tool: rectangle and freeform outlines, and extracting pixels without changing the layer. */
@RunWith(RobolectricTestRunner::class)
class SelectionToolsTest {

    private fun redLayer(): Bitmap =
        Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).also { it.eraseColor(Color.RED) }

    private fun boundsOf(path: Path): RectF = RectF().also { path.computeBounds(it, true) }

    @Test
    fun rectangleModeOutlinesTheDraggedBox() {
        val tool = StandardLassoTool().apply { mode = SelectMode.RECTANGLE }
        tool.begin(10f, 20f)
        tool.addPoint(60f, 50f)
        val b = boundsOf(tool.currentPath)
        assertEquals(10f, b.left, 0.01f)
        assertEquals(20f, b.top, 0.01f)
        assertEquals(60f, b.right, 0.01f)
        assertEquals(50f, b.bottom, 0.01f)
    }

    @Test
    fun rectangleModeAcceptsADragInAnyDirection() {
        val tool = StandardLassoTool().apply { mode = SelectMode.RECTANGLE }
        tool.begin(60f, 50f)
        tool.addPoint(10f, 20f)
        val b = boundsOf(tool.currentPath)
        assertEquals(10f, b.left, 0.01f)
        assertEquals(20f, b.top, 0.01f)
        assertEquals(60f, b.right, 0.01f)
        assertEquals(50f, b.bottom, 0.01f)
    }

    @Test
    fun rectangleBoxFollowsTheFingerInsteadOfGrowingAPath() {
        val tool = StandardLassoTool().apply { mode = SelectMode.RECTANGLE }
        tool.begin(10f, 10f)
        tool.addPoint(90f, 90f)
        tool.addPoint(40f, 30f) // finger moved back: the box shrinks with it
        val b = boundsOf(tool.currentPath)
        assertEquals(40f, b.right, 0.01f)
        assertEquals(30f, b.bottom, 0.01f)
    }

    @Test
    fun freeformModeStillFollowsTheLoop() {
        val tool = StandardLassoTool()
        assertEquals(SelectMode.FREEFORM, tool.mode)
        tool.begin(10f, 10f)
        tool.addPoint(70f, 20f)
        tool.addPoint(40f, 80f)
        val b = boundsOf(tool.currentPath)
        assertEquals(10f, b.left, 0.01f)
        assertEquals(10f, b.top, 0.01f)
        assertEquals(70f, b.right, 0.01f)
        assertEquals(80f, b.bottom, 0.01f)
    }

    @Test
    fun extractingCopiesTheAreaAndLeavesTheLayerAlone() {
        val layer = redLayer()
        val outline = Path().apply { addRect(10f, 10f, 50f, 40f, Path.Direction.CW) }

        val out = SelectionOps.extract(layer, outline)

        assertNotNull(out)
        assertEquals(40, out!!.pixels.width)
        assertEquals(30, out.pixels.height)
        assertEquals(10f, out.bounds.left, 0.01f)
        assertEquals(10f, out.bounds.top, 0.01f)
        // Copying never changes the picture.
        assertEquals(Color.RED, layer.getPixel(20, 20))
        assertEquals(Color.RED, layer.getPixel(5, 5))
    }

    @Test
    fun anOutlineThatIsOnlyALineSelectsNothing() {
        val layer = redLayer()
        val line = Path().apply { addRect(10f, 10f, 10.5f, 80f, Path.Direction.CW) }
        assertNull(SelectionOps.extract(layer, line))
    }

    @Test
    fun anOutlineOutsideTheLayerSelectsNothing() {
        val layer = redLayer()
        val outside = Path().apply { addRect(200f, 200f, 240f, 240f, Path.Direction.CW) }
        assertNull(SelectionOps.extract(layer, outside))
    }

    @Test
    fun liftStillRemovesTheAreaAndKeepsTheOriginalPixelsForCancel() {
        val layer = redLayer()
        val tool = StandardLassoTool().apply { mode = SelectMode.RECTANGLE }
        val outline = Path().apply { addRect(10f, 10f, 50f, 50f, Path.Direction.CW) }

        val lifted = tool.lift(layer, outline)

        assertNotNull(lifted)
        assertNotNull(lifted!!.liftBefore)
        assertEquals(40, lifted.pixels.width)
        assertNotNull(lifted.liftRect)
        assertFalse(lifted.isText)
    }

    @Test
    fun theClipboardKeepsWhereTheAreaCameFromAndFreesItsPixels() {
        val bmp = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val clip = SelectionClipboard(bmp, 12f, 34f)
        assertEquals(12f, clip.left, 0.01f)
        assertEquals(34f, clip.top, 0.01f)
        assertFalse(bmp.isRecycled)
        clip.release()
        assertTrue(bmp.isRecycled)
    }
}
