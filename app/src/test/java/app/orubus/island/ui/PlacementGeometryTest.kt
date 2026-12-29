package app.orubus.island.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
