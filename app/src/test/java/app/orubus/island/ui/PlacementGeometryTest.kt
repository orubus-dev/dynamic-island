package app.orubus.island.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacementGeometryTest {
    @Test fun onlyFillInForAMissingOverlay() {
        assertTrue(needsPlacementPreview(hideInApp = true, enabled = true, running = true))
        assertTrue(needsPlacementPreview(hideInApp = false, enabled = true, running = false))
        assertTrue(needsPlacementPreview(hideInApp = false, enabled = false, running = true))
        assertFalse(needsPlacementPreview(hideInApp = false, enabled = true, running = true))
    }

    @Test fun previewStaysOnScreenAtEitherEdge() {
        assertEquals(116f, previewOffset(360f, 104, 12, 200), 0f)
        assertEquals(-116f, previewOffset(360f, 104, 12, -200), 0f)
        assertEquals(20f, previewOffset(360f, 104, 12, 20), 0f)
        assertEquals(0f, previewOffset(120f, 170, 12, 20), 0f)
    }

    private fun align(vararg bounds: CutoutBounds, notch: Boolean = false) =
        cutoutPlacement(1080, 2400, 3f, 96, bounds.toList(), 104, 32, 12, notch)

    @Test fun onlyUseAnUnambiguousTopCutout() {
        assertNull(align())
        assertNull(align(CutoutBounds(0, 1000, 60, 1100)))
        assertNull(align(CutoutBounds(500, 25, 500, 65)))
        assertNull(align(CutoutBounds(0, 0, 1080, 96)))
        assertNull(align(CutoutBounds(450, 10, 480, 40), CutoutBounds(590, 10, 620, 40)))
        val top = listOf(CutoutBounds(510, 12, 570, 72))
        assertNull(cutoutPlacement(1080, 2400, 3f, 0, top, 104, 32, 12, false))
        assertNull(cutoutPlacement(2400, 1080, 3f, 96, top, 104, 32, 12, false))
    }

    @Test fun convertPhysicalBoundsToCenterAndTopOffsets() {
        assertEquals(PlacementOffsets(0, -2), align(CutoutBounds(510, 12, 570, 72)))
        assertEquals(PlacementOffsets(80, 4), align(CutoutBounds(750, 30, 810, 90)))
        assertEquals(PlacementOffsets(80, 0), align(CutoutBounds(750, 30, 810, 90), notch = true))
    }

    @Test fun keepPillOnScreenAndSkipUnreachableCutouts() {
        assertEquals(PlacementOffsets(-116, 1), align(CutoutBounds(66, 21, 126, 81)))
        assertNull(align(CutoutBounds(0, 21, 60, 81)))
        assertNull(align(CutoutBounds(1020, 21, 1080, 81)))
    }
}
