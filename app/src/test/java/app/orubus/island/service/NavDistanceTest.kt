package app.orubus.island.service

import org.junit.Assert.*
import org.junit.Test

class NavDistanceTest {
    @Test fun convertsUnitsWithoutConsumingMilesAsMeters() {
        assertEquals(804.672, NavDistance.meters("0.5 mi"), 0.0001)
        assertEquals(30.48, NavDistance.meters("100 FT"), 0.0001)
        assertEquals(1200.0, NavDistance.meters("1,2\u202fкм"), 0.0001)
        assertEquals(50.0, NavDistance.meters("50 м."), 0.0001)
    }

    @Test fun preservesWholeDistancesInDirections() {
        assertEquals("1234 m", NavDistance.pattern.find("Turn in 1234 m")?.value)
        assertNull(NavDistance.pattern.find("Speed 40 km/h"))
        assertNull(NavDistance.pattern.find("Arrive in 12 min"))
        assertNull(NavDistance.pattern.find("12345 m"))
        assertEquals(-1.0, NavDistance.meters("invalid"), 0.0)
    }
}
