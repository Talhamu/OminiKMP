package com.fitfat.user.features.session

import com.fitfat.user.core.model.HeadDirection
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.service.*
import com.fitfat.user.features.session.model.Severity
import com.fitfat.user.features.home.viewmodel.HomeState
import com.fitfat.user.features.session.service.demoDetail
import com.fitfat.user.features.session.view.timelineGroups
import com.fitfat.user.features.session.viewmodel.SessionPresentation
import com.fitfat.user.ui.components.head.*
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.*

class SessionDetailsTest {
    @Test
    fun dashboardCountsAndDetailRecordsAgreeIncludingEditedFixtures() = runBlocking {
        val service = DemoHistoryService()
        for (s in demoSessions + demoSessions.first { it.id == "session-003" }.copy(high = 0)) {
            val data = SessionPresentation(s.demoDetail())
            assertEquals(s.total, data.newest.size)
            assertEquals(s.high, data.counts[Severity.High] ?: 0)
            assertEquals(s.medium, data.counts[Severity.Medium] ?: 0)
            assertEquals(s.low, data.counts[Severity.Low] ?: 0)
            assertEquals(s.total, data.newest.distinctBy { it.id }.size)
            assertTrue(data.newest.all { it.offsetSeconds in 0..data.detail.durationSeconds })
        }
        val d = assertNotNull(service.detail("session-003"))
        assertEquals(listOf(117, 121, 139, 128, 107), SessionPresentation(d).preview.map { it.peakG })
        val medium = d.impacts.filter { it.severity == Severity.Medium }
        assertEquals(listOf(4, 2), timelineGroups(medium, d.durationSeconds, 235f).map { it.size })
        val long = assertNotNull(service.detail("session-021"))
        assertEquals("12:12:21", long.timeAt(long.impacts.last().offsetSeconds).time.toString())
    }

    @Test
    fun deletingADemoSessionUpdatesDetailAndFilteredHistory(): Unit = runBlocking {
        val service = DemoHistoryService { LocalDate(2026, 11, 26) }
        service.delete("session-003")
        assertNull(service.detail("session-003"))
        assertTrue(service.history(Period.Week, SessionFilter.Practices).sessions.none { it.id == "session-003" })
        assertNotNull(service.detail("session-002"))
    }

    @Test
    fun rearHitIntersectsRearSkinAndCanBeRefocusedAfterDragging() {
        val mesh = HeadMesh(listOf(Vec(-1f,-1f,-.3f), Vec(1f,-1f,-.3f), Vec(0f,1f,-.3f)), listOf(Face(0,1,2)))
        val direction = HeadDirection(0f, 0f, -1f)
        assertEquals(-.3f, assertNotNull(mesh.surfacePoint(direction)).z, .0001f)
        assertNull(mesh.surfacePoint(HeadDirection(0f, 0f, 1f)))
        val start = HeadPose.facing(direction)
        assertNotEquals(start, start.drag(.8f, -.2f))
        assertEquals(start, HeadPose.facing(direction))
    }
    @Test
    fun largeHistoriesReusePreparedDataWhenSelectionChanges() {
        val template = demoSessions.first()
        val sessions = List(10000) { template.copy(id = "session-$it") }
        val history = History(LocalDate(2026, 11, 1), LocalDate(2026, 11, 30), sessions, 262)
        val state = HomeState(history = history)
        val selected = state.copy(selectedId = "session-9999")
        assertSame(state.presentation, selected.presentation)
        assertSame(state.chronological, selected.chronological)
        assertEquals(10000 * template.total, selected.total)
        assertEquals("session-9999", selected.selected?.id)
    }

    @Test
    fun largeImpactListsHaveBoundedTimelineGroupsAndConsistentIndexes() = runBlocking {
        val template = demoSessions.first().demoDetail()
        val hit = template.impacts.first()
        val impacts = List(50000) {
            hit.copy(id = "impact-$it", offsetSeconds = it,
                severity = Severity.entries[it % 3])
        }
        val data = SessionPresentation(template.copy(durationSeconds = 50000, impacts = impacts))
        assertEquals(50000, data.byId.size)
        assertEquals(50000, data.counts.values.sum())
        assertEquals("impact-49999", data.preview.first().id)
        for (severity in Severity.entries) {
            val lane = data.bySeverity[severity].orEmpty()
            val groups = timelineGroups(lane, 50000, 240f)
            assertTrue(groups.size <= 15)
            assertEquals(lane.size, groups.sumOf { it.size })
        }
        // Many near-identical directions still yield a finite, valid head frame.
        val mesh = HeadMesh(listOf(Vec(-1f,-1f,-.3f), Vec(1f,-1f,-.3f), Vec(0f,1f,-.3f)), listOf(Face(0,1,2)))
        val hits = List(50000) { HeadDirection((it % 100) / 10000f, 0f, -1f) }
        val projection = HeadProjection(mesh, hits)
        val frame = projection.project(HeadPose.facing(hits.first()))
        assertTrue(frame.positions.all { it.isFinite() })
        assertEquals(6, frame.positions.size)
    }

}
