package com.fitfat.user.features.home.service

import com.fitfat.user.features.home.model.Session
import com.fitfat.user.features.home.model.SessionType
import com.fitfat.user.features.home.model.SessionType.Game
import com.fitfat.user.features.home.model.SessionType.Practice
import kotlinx.datetime.LocalDateTime

// Each row is one chart bar. Keep IDs unique, even when two sessions share a time.
internal val demoSessions = listOf<Session>(
    session("session-001", "RCB", Practice, "2026-11-24T18:32", high = 2, medium = 0, low = 0, team = "Falcon ok no"),
    session("session-002", "CSK", Practice, "2026-11-24T18:50:02", high = 4, medium = 1, low = 0),
    session("session-003", "Falcons", Practice, "2026-11-24T18:50:08", high = 2, medium = 6, low = 0),
    session("session-004", "Sunday walkthrough", Practice, "2026-11-22T09:30", high = 1, medium = 2, low = 4),
    session("session-005", "Falcons vs. Lions", Game, "2026-11-22T16:00", high = 3, medium = 5, low = 2),
    session("session-006", "Defensive drills", Practice, "2026-11-23T15:30", high = 1, medium = 4, low = 3),
    session("session-007", "Passing practice", Practice, "2026-11-23T17:00", high = 0, medium = 2, low = 5),
    session("session-008", "Falcons vs. Bears", Game, "2026-11-25T09:00", high = 2, medium = 3, low = 4),
    session("session-009", "November opener", Game, "2026-11-01T15:00", high = 2, medium = 4, low = 3),
    session("session-010", "Footwork drills", Practice, "2026-11-04T16:00", high = 0, medium = 3, low = 6),
    session("session-011", "Falcons vs. Hawks", Game, "2026-11-07T15:00", high = 3, medium = 6, low = 2),
    session("session-012", "Team scrimmage", Practice, "2026-11-12T16:30", high = 1, medium = 3, low = 2),
    session("session-013", "Falcons vs. Wolves", Game, "2026-11-14T14:00", high = 2, medium = 5, low = 4),
    session("session-014", "Recovery practice", Practice, "2026-11-18T10:00", high = 0, medium = 1, low = 3),
    session("session-015", "Saturday matchup", Game, "2026-11-21T15:00", high = 3, medium = 2, low = 4),
    session("session-016", "Season kickoff", Practice, "2026-09-01T10:00", high = 0, medium = 1, low = 4),
    session("session-017", "Opening game", Game, "2026-09-12T14:00", high = 1, medium = 4, low = 5),
    session("session-018", "Special teams", Practice, "2026-09-23T16:30", high = 1, medium = 2, low = 3),
    session("session-019", "Autumn invitational", Game, "2026-10-10T14:00", high = 2, medium = 5, low = 3),
    session("session-020", "October scrimmage", Practice, "2026-10-31T12:00", high = 1, medium = 3, low = 4),
    session("session-021", "Testting", Practice, "2026-11-25T11:56", high = 1, medium = 3, low = 2, team = "Falcon5"),
)

private fun session(
    id: String, name: String, type: SessionType, startedAt: String,
    high: Int, medium: Int, low: Int, team: String = "Falcon",
) = Session(id, name, team, type, LocalDateTime.parse(startedAt), high, medium, low)
