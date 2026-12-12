package com.sazzeb.tavelwisemobile.trips

import org.junit.Assert.assertEquals
import org.junit.Test

class TripTabTest {
    @Test
    fun sectionBoundariesSelectTheOwningTabFromAnyOrigin() {
        val boundaries = mapOf(
            TripTab.SEARCH to listOf(0, 387),
            TripTab.RESEARCH to listOf(388, 653),
            TripTab.WALLETS to listOf(654, 711),
            TripTab.PROFILE to listOf(738, 751),
            TripTab.FRIENDS to listOf(761, 776)
        )
        for ((owner, screens) in boundaries) {
            for (screen in screens + owner.screen) {
                for (origin in TripTab.entries) {
                    assertEquals("Screen $screen from $origin", owner, TripTab.forScreen(screen, origin))
                }
            }
        }
    }

    @Test
    fun sharedAndUnknownScreensKeepTheirOrigin() {
        for (screen in listOf(-1, 712, 737, 752, 760, 777)) {
            for (origin in TripTab.entries) {
                assertEquals("Screen $screen from $origin", origin, TripTab.forScreen(screen, origin))
            }
        }
    }
}
