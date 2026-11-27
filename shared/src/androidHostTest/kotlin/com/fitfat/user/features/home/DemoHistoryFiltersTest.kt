package com.fitfat.user.features.home

import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.service.DemoHistoryService
import com.fitfat.user.features.home.service.demoSessions
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.*

class DemoHistoryFiltersTest {
    @Test
    fun sundayAtMonthBoundaryIncludesOnlySessionsThroughToday() = runBlocking {
        val service = DemoHistoryService { LocalDate(2026, 11, 1) }
        for (period in listOf(Period.Week, Period.Month)) {
            val all = service.history(period, SessionFilter.All)
            assertEquals(all.end, all.start)
            assertEquals(demoSessions.filter { it.startedAt.date == all.end }, all.sessions)
            assertTrue(all.sessions.all { it.startedAt.date == all.end })
        }
    }

    @Test
    fun allCombinesBothTypesWithinEachSelectedPeriod() = runBlocking {
        val service = DemoHistoryService { LocalDate(2026, 11, 25) }
        for (period in Period.entries) {
            val all = service.history(period, SessionFilter.All)
            val practices = service.history(period, SessionFilter.Practices).sessions
            val games = service.history(period, SessionFilter.Games).sessions
            assertTrue(practices.all { it.type == SessionType.Practice })
            assertTrue(games.all { it.type == SessionType.Game })
            assertEquals(all.sessions.toSet(), (practices + games).toSet())
            assertTrue(all.sessions.all { it.startedAt.date in all.start..all.end })
            assertEquals(all.sessions.size, all.sessions.distinctBy { it.id }.size)
            all.sessions.forEach { assertEquals(it, service.session(it.id)) }
        }
        val season = DemoHistoryService { LocalDate(2027, 1, 1) }.history(Period.Season, SessionFilter.All)
        assertEquals(LocalDate(2026, 9, 1), season.start)
    }
}
