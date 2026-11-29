package org.wishyclip.app.ui.components

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The docking rules: where a floating panel is and what layout it asks for. Pure state, no UI needed. */
class DockableStateTest {

    private fun state(): DockableState {
        val s = DockableState(naturalHorizontal = false, startFx = 0f, startFy = 0.5f)
        s.marginPx = 10f
        s.snapPx = 100f
        s.updateContainer(IntSize(1000, 2000))
        s.onPanelSized(IntSize(56, 400))
        return s
    }

    @Test
    fun startsDockedToTheLeftEdgeAsAVerticalStrip() {
        val s = state()
        assertTrue(s.isReady)
        assertEquals(DockEdge.LEFT, s.edge)
        assertFalse(s.layout.horizontal)
        assertFalse(s.layout.compact)
    }

    @Test
    fun floatingInTheOpenKeepsItsNaturalOrientation() {
        val s = state()
        s.beginDrag()
        s.dragBy(500f, 0f)
        s.releaseSync()
        assertEquals(DockEdge.NONE, s.edge)
        assertFalse(s.layout.horizontal)
        assertFalse(s.layout.compact)
    }

    @Test
    fun topEdgeTurnsItIntoAHorizontalStrip() {
        val s = state()
        s.beginDrag()
        s.dragBy(500f, -5000f)
        s.releaseSync()
        assertEquals(DockEdge.TOP, s.edge)
        assertTrue(s.layout.horizontal)
        assertFalse(s.layout.compact)
    }

    @Test
    fun aCornerRollsItUpIntoTheCompactForm() {
        val s = state()
        s.beginDrag()
        s.dragBy(0f, -5000f)
        s.releaseSync()
        assertTrue(s.layout.compact)
    }

    @Test
    fun leavingAnEdgeNeedsMoreThanEnteringIt() {
        val s = state()
        s.beginDrag()
        // 120 px from the left edge: outside the 100 px entry distance but inside the 150 px exit distance.
        s.dragBy(120f, 0f)
        s.releaseSync()
        assertEquals(DockEdge.LEFT, s.edge)
        s.beginDrag()
        s.dragBy(200f, 0f)
        s.releaseSync()
        assertEquals(DockEdge.NONE, s.edge)
    }

    @Test
    fun theSavedPositionIsAFractionOfTheFreeSpace() {
        val s = state()
        assertEquals(0f, s.fractionX(), 0.001f)
        assertEquals(0.5f, s.fractionY(), 0.01f)
    }
}
