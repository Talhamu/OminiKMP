package com.fitfat.user.features.home

import androidx.lifecycle.ViewModelStore
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.service.DemoHistoryService
import com.fitfat.user.features.home.service.HistoryService
import com.fitfat.user.features.home.viewmodel.HomeViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlinx.datetime.LocalDate
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeFilterTransitionsTest {
    private val store = ViewModelStore()

    @AfterTest
    fun cleanup() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(service: HistoryService): HomeViewModel {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        return HomeViewModel(service, dispatcher).also { store.put("home", it) }
    }

    @Test
    fun changesKeepVisibleDataAndDebounceRequests() = runTest {
        val service = RecordingService()
        val vm = viewModel(service)
        advanceUntilIdle()
        val original = vm.state.history
        assertNotNull(original)

        vm.changePeriod(Period.Month)
        vm.changeFilter(SessionFilter.Games)
        runCurrent()
        assertSame(original, vm.state.history)
        assertTrue(vm.state.refreshing)
        assertEquals(Period.Month, vm.state.requestedPeriod)
        assertEquals(SessionFilter.Games, vm.state.requestedFilter)
        assertEquals(1, service.requests.size)

        advanceTimeBy(120)
        runCurrent()
        assertEquals(listOf(Period.Week to SessionFilter.All, Period.Month to SessionFilter.Games), service.requests)
        // The request is still suspended. Visible data never becomes null.
        assertSame(original, vm.state.history)
        advanceUntilIdle()
        assertEquals(Period.Month, vm.state.period)
        assertEquals(SessionFilter.Games, vm.state.filter)
        assertFalse(vm.state.refreshing)
        assertTrue(vm.state.chronological.all { it.type == SessionType.Game })
    }

    @Test
    fun failedRefreshRetainsContentAndRetryUsesRequestedFilters() = runTest {
        val service = RecordingService()
        val vm = viewModel(service)
        advanceUntilIdle()
        val original = vm.state.history
        service.fail = true
        vm.changeFilter(SessionFilter.Practices)
        advanceUntilIdle()
        assertSame(original, vm.state.history)
        assertTrue(vm.state.failed)
        assertFalse(vm.state.refreshing)
        service.fail = false
        vm.load()
        advanceUntilIdle()
        assertEquals(SessionFilter.Practices, vm.state.filter)
        assertFalse(vm.state.failed)
    }

    @Test
    fun cachedFiltersDoNotReloadAndExplicitRefreshInvalidatesAllCombinations() = runTest {
        val service = RecordingService()
        val vm = viewModel(service)
        advanceUntilIdle()
        val original = vm.state.presentation
        vm.changeFilter(SessionFilter.Games)
        advanceUntilIdle()
        vm.changeFilter(SessionFilter.All)
        assertSame(original, vm.state.presentation)
        assertEquals(2, service.requests.size)
        vm.load()
        advanceUntilIdle()
        assertEquals(3, service.requests.size)
        vm.changeFilter(SessionFilter.Games)
        advanceUntilIdle()
        assertEquals(4, service.requests.size)
    }

    @Test
    fun lateCancelledResponseCannotReplaceLatestSelection() = runTest {
        val service = RecordingService()
        val vm = viewModel(service)
        advanceUntilIdle()
        service.slowMonth = true
        vm.changePeriod(Period.Month)
        advanceTimeBy(120)
        runCurrent()
        vm.changePeriod(Period.Season)
        advanceUntilIdle()
        assertEquals(Period.Season, vm.state.period)
        assertEquals(Period.Season, vm.state.requestedPeriod)
        assertFalse(vm.state.refreshing)
    }

    private class RecordingService : HistoryService {
        val requests = mutableListOf<Pair<Period, SessionFilter>>()
        var fail = false
        var slowMonth = false
        private val demo = DemoHistoryService { LocalDate(2026, 11, 26) }

        override suspend fun history(period: Period, filter: SessionFilter): History {
            requests += period to filter
            if (slowMonth && period == Period.Month) {
                withContext(NonCancellable) { delay(1000) }
            } else delay(200)
            if (fail) error("Simulated failure")
            return demo.history(period, filter)
        }

        override suspend fun session(id: String) = demo.session(id)
    }
}
