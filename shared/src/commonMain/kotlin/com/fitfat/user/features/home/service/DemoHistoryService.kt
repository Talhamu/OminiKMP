package com.fitfat.user.features.home.service

import com.fitfat.user.features.home.model.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.fitfat.user.features.session.service.SessionDetailService
import com.fitfat.user.features.session.service.demoDetail
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class DemoHistoryService(
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : HistoryService, SessionDetailService {
    private val deletedIds = mutableSetOf<String>()
    private val lock = Mutex()

    override suspend fun history(period: Period, filter: SessionFilter): History {
        val end = today()
        val start = when (period) {
            // Sunday is the first day in the reference dashboard.
            Period.Week -> end - DatePeriod(days = (end.dayOfWeek.ordinal + 1) % 7)
            Period.Month -> LocalDate(end.year, end.month, 1)
            Period.Season -> LocalDate(if (end.month >= Month.SEPTEMBER) end.year else end.year - 1, 9, 1)
        }
        val deleted = lock.withLock { deletedIds.toSet() }
        val records = demoSessions.filter { session ->
            session.id !in deleted && session.startedAt.date in start..end && when (filter) {
                SessionFilter.All -> true
                SessionFilter.Practices -> session.type == SessionType.Practice
                SessionFilter.Games -> session.type == SessionType.Game
            }
        }
        // Sample OBLS supplied by the demo; the API will return the actual score.
        return History(start, end, records, if (records.isEmpty()) 0 else 262)
    }

    override suspend fun session(id: String) = lock.withLock { demoSessions.find { it.id == id && id !in deletedIds } }

    override suspend fun detail(id: String) = session(id)?.demoDetail()

    override suspend fun delete(id: String) { lock.withLock { deletedIds.add(id) } }
}
