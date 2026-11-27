package com.fitfat.user.features.impact

import androidx.lifecycle.ViewModelStore
import com.fitfat.user.features.home.service.DemoHistoryService
import com.fitfat.user.features.impact.model.*
import com.fitfat.user.features.impact.service.*
import com.fitfat.user.features.impact.viewmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ImpactDetailsTest {
    private val store = ViewModelStore()
    @AfterTest fun cleanup() { store.clear(); Dispatchers.resetMain() }

    private class Notes : ImpactNoteStore {
        val values = mutableMapOf<String, String>()
        override suspend fun load(sessionId: String, impactId: String) = decodeNote(values[noteKey(sessionId, impactId)])
        override suspend fun save(sessionId: String, impactId: String, note: ImpactNote) {
            values[noteKey(sessionId, impactId)] = note.encode()
        }
    }

    private fun TestScope.vm(service: ImpactDetailService, id: String = "session-003-impact-6"): ImpactDetailViewModel {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        return ImpactDetailViewModel("session-003", id, service, dispatcher).also { store.put(id, it) }
    }

    @Test fun detailUsesTheTappedImpactAndRejectsOtherSessions() = runTest {
        val service = DemoImpactDetailService(DemoHistoryService(), Notes())
        val detail = assertNotNull(service.detail("session-003", "session-003-impact-6"))
        assertEquals(139, detail.impact.peakG)
        assertEquals(36, detail.recordedAt.second)
        assertEquals(139f, detail.samples.maxOf { it.g })
        assertNull(service.detail("session-002", "session-003-impact-6"))
        assertNull(service.detail("missing", "session-003-impact-6"))
        val vm = vm(service, "missing")
        advanceUntilIdle()
        assertEquals(ImpactState.Missing, vm.state)
    }

    @Test fun saveSurvivesServiceRecreationAndIsIsolatedPerImpact() = runTest {
        val notes = Notes()
        val service = DemoImpactDetailService(DemoHistoryService(), notes)
        val vm = vm(service)
        advanceUntilIdle()
        assertFalse(vm.dirty)
        vm.feel(Feeling.Headache, "Slight headache", null)
        vm.diagnose(true)
        vm.edit("Typed note\nUnicode ✓ 🏈")
        vm.save()
        advanceUntilIdle()
        assertFalse(vm.dirty)
        assertTrue(vm.saved)
        val recreated = DemoImpactDetailService(DemoHistoryService(), notes)
        assertEquals(vm.draft, recreated.note("session-003", "session-003-impact-6"))
        assertEquals(ImpactNote(), recreated.note("session-003", "session-003-impact-7"))
        assertNotEquals(noteKey("ab", "c"), noteKey("a", "bc"))
        assertEquals(ImpactNote(), decodeNote("corrupt"))
    }

    @Test fun chipChangesPreserveCustomTextAndCanClearSelection() = runTest {
        val vm = vm(DemoImpactDetailService(DemoHistoryService(), Notes()))
        advanceUntilIdle()
        vm.feel(Feeling.Headache, "Slight headache", null)
        vm.feel(Feeling.Dizzy, "Dizzy", "Slight headache")
        assertEquals("Dizzy", vm.draft.text)
        vm.feel(Feeling.Dizzy, "Dizzy", "Dizzy")
        assertFalse(vm.dirty)
        vm.edit("Keep my words")
        vm.feel(Feeling.Fine, "Felt fine", null)
        assertEquals("Keep my words", vm.draft.text)
    }

    @Test fun otherStartsBlankAndPersistsCustomTextWithoutReplacingItOnReselection() = runTest {
        val service = DemoImpactDetailService(DemoHistoryService(), Notes())
        val vm = vm(service)
        advanceUntilIdle()
        vm.feel(Feeling.Headache, "Slight headache", null)
        vm.feel(Feeling.Other, "Other", "Slight headache")
        assertEquals(Feeling.Other, vm.draft.feeling)
        assertEquals("", vm.draft.text)
        vm.edit("My own description\nSecond line ✓")
        vm.save()
        advanceUntilIdle()
        assertFalse(vm.dirty)
        val restored = vm(service)
        advanceUntilIdle()
        assertEquals(vm.draft, restored.draft)
        restored.feel(Feeling.Other, "Other", "Other")
        restored.feel(Feeling.Other, "Other", null)
        assertEquals("My own description\nSecond line ✓", restored.draft.text)
        assertEquals(Feeling.Other, restored.draft.feeling)
    }

    @Test fun failureRetainsDraftAndEditingDuringSaveRemainsDirty() = runTest {
        val delegate = DemoImpactDetailService(DemoHistoryService(), Notes())
        var fail = true
        var writes = 0
        val service = object : ImpactDetailService by delegate {
            override suspend fun saveNote(sessionId: String, impactId: String, note: ImpactNote) {
                writes++
                delay(100)
                if (fail) error("Offline")
                delegate.saveNote(sessionId, impactId, note)
            }
        }
        val vm = vm(service)
        advanceUntilIdle()
        vm.edit("First")
        vm.save(); vm.save()
        advanceUntilIdle()
        assertEquals(1, writes)
        assertTrue(vm.saveFailed)
        assertEquals("First", vm.draft.text)
        assertTrue(vm.dirty)
        fail = false
        vm.save()
        runCurrent()
        vm.edit("New edit while saving")
        advanceUntilIdle()
        assertTrue(vm.dirty)
        assertFalse(vm.saved)
        assertEquals("First", delegate.note("session-003", "session-003-impact-6").text)
        vm.save()
        advanceUntilIdle()
        assertFalse(vm.dirty)
        assertEquals("New edit while saving", delegate.note("session-003", "session-003-impact-6").text)
        vm.edit("")
        vm.save()
        advanceUntilIdle()
        assertEquals("", delegate.note("session-003", "session-003-impact-6").text)
    }

    @Test fun largeWaveformIsBoundedWithoutLosingANarrowPeakOrEndpoints() {
        val samples = (0..100_000).map { AccelerationSample(it / 1000f, if (it == 52347) 262f else (it % 30).toFloat()) }
        val series = SpikeSeries.prepare(samples)
        assertTrue(series.points.size <= 256)
        assertEquals(samples.first(), series.points.first())
        assertEquals(samples.last(), series.points.last())
        assertEquals(262f, series.peak?.g)
        assertTrue(series.points.contains(series.peak))
        assertTrue(series.maximumG >= 262)
        assertTrue(series.points.zipWithNext().all { (a, b) -> a.milliseconds <= b.milliseconds })
        val invalid = SpikeSeries.prepare(listOf(AccelerationSample(Float.NaN, 8f), AccelerationSample(1f, Float.POSITIVE_INFINITY)))
        assertTrue(invalid.points.isEmpty())
        assertTrue(invalid.maximumG.isFinite() && invalid.maximumG > 0)
    }
}
