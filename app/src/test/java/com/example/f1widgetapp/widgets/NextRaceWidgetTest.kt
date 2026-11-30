package com.example.f1widgetapp.widgets

import com.example.f1widgetapp.data.modals.Race
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class NextRaceWidgetTest {
    @Test
    fun selectsEarliestRaceThatHasNotFinished() {
        val later = race(round = "2", date = "2025-04-10", time = "12:00:00Z")
        val earlier = race(round = "1", date = "2025-03-10", time = "12:00:00Z")

        val result = nextRaceOnSchedule(listOf(later, earlier), nowMillis = 1_740_000_000_000L)

        assertEquals(earlier, result)
    }

    @Test
    fun returnsNullWhenEveryRaceWeekendHasFinished() {
        val completed = race(round = "1", date = "2025-03-10", time = "12:00:00Z")

        assertNull(nextRaceOnSchedule(listOf(completed), nowMillis = 1_750_000_000_000L))
    }

    @Test
    fun doesNotSelectRaceThatHasAlreadyStarted() {
        val started = race(round = "1", date = "2025-03-10", time = "12:00:00Z")
        val justAfterStart = started.getRaceStartTimeMillis() + 60_000L

        assertNull(nextRaceOnSchedule(listOf(started), nowMillis = justAfterStart))
    }

    @Test
    fun formatsSessionTimeInTheRequestedTimezone() {
        val result = formatSessionDateTime(
            date = "2025-06-20",
            time = "14:30:00Z",
            use24HourTime = true,
            zoneId = ZoneId.of("America/Los_Angeles")
        )

        assertTrue(result.orEmpty().contains("07:30"))
    }

    private fun race(round: String, date: String, time: String) = Race(
        round = round,
        season = "2025",
        raceName = "Test Grand Prix",
        date = date,
        time = time,
        circuitName = "Test Circuit"
    )
}