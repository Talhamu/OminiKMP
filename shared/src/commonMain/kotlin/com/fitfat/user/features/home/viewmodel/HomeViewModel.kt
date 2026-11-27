package com.fitfat.user.features.home.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.service.HistoryService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.time.TimeSource
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HistoryPresentation(history: History?) {
    val chronological = history?.sessions.orEmpty().sortedBy { it.startedAt }
    val newestFirst = chronological.asReversed()
    val recent = newestFirst.take(3)
    val total = chronological.sumOf { it.total }
    val high = chronological.sumOf { it.high }
    val latest = chronological.lastOrNull()
    val byId = chronological.associateBy { it.id }
    val chartStep = maxOf(2, ((chronological.maxOfOrNull { it.total } ?: 0) + 4) / 5)
}

data class HomeState(
    val period: Period = Period.Week,
    val filter: SessionFilter = SessionFilter.All,
    val history: History? = null,
    val selectedId: String? = null,
    val failed: Boolean = false,
    val presentation: HistoryPresentation = HistoryPresentation(history),
    val requestedPeriod: Period = period,
    val requestedFilter: SessionFilter = filter,
    val refreshing: Boolean = false,
) {
    val chronological get() = presentation.chronological
    val newestFirst get() = presentation.newestFirst
    val recent get() = presentation.recent
    val total get() = presentation.total
    val high get() = presentation.high
    val latest get() = presentation.latest
    val selected get() = presentation.byId[selectedId]
}

@Stable
class HomeViewModel(
    private val service: HistoryService,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    var state by mutableStateOf(HomeState())
        private set
    private var request: Job? = null

    private data class Query(val period: Period, val filter: SessionFilter)
    private data class Cached(val state: HomeState, val created: TimeSource.Monotonic.ValueTimeMark)
    private val cache = mutableMapOf<Query, Cached>()

    init { load() }

    // Refreshes invalidate cached combinations after deletion, login, or an explicit retry.
    fun load(period: Period = state.requestedPeriod, filter: SessionFilter = state.requestedFilter) {
        cache.clear()
        request(Query(period, filter), debounce = false)
    }

    fun changePeriod(period: Period) = change(Query(period, state.requestedFilter))
    fun changeFilter(filter: SessionFilter) = change(Query(state.requestedPeriod, filter))

    private fun change(query: Query) {
        if (query.period == state.requestedPeriod && query.filter == state.requestedFilter) return
        request(query, debounce = true)
    }

    private fun request(query: Query, debounce: Boolean) {
        request?.cancel()
        state = state.copy(
            requestedPeriod = query.period, requestedFilter = query.filter,
            refreshing = true, failed = false, selectedId = null,
        )
        val cached = cache[query]?.takeIf { it.created.elapsedNow() < 30.seconds }
        if (cached != null) {
            state = cached.state
            return
        }
        request = viewModelScope.launch {
            try {
                // The controls respond immediately. Only the request is debounced.
                if (debounce) delay(120)
                val result = withContext(worker) {
                    HomeState(query.period, query.filter, service.history(query.period, query.filter))
                }
                cache[query] = Cached(result, TimeSource.Monotonic.markNow())
                state = result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state = state.copy(refreshing = false, failed = true)
            }
        }
    }

    fun select(id: String?) { state = state.copy(selectedId = id) }

    suspend fun session(id: String) = service.session(id)
}
