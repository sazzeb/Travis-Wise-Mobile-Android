package com.sazzeb.tavelwisemobile.trips.builder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchStepTest {
    @Test
    fun datesLeadThroughEveryStepExactlyOnceBeforeReview() {
        val byScreen = SearchStep.entries.associateBy { it.screen }
        val visited = mutableSetOf<SearchStep>()
        var screen = SearchStep.DATES.screen
        while (true) {
            val step = byScreen[screen] ?: break
            assertTrue("Navigation cycle at $step", visited.add(step))
            screen = step.next
        }
        assertEquals("Review screen", 67, screen)
        assertEquals(SearchStep.entries.toSet(), visited)
    }

    @Test
    fun eachTripFilterHasOneEditableStep() {
        val filters = SearchStep.entries.mapNotNull { it.filter }
        assertEquals(TripFilter.entries.toSet(), filters.toSet())
        assertEquals(TripFilter.entries.size, filters.size)
    }
}
