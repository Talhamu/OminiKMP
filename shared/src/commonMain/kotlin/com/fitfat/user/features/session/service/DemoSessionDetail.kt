package com.fitfat.user.features.session.service

import com.fitfat.user.core.model.HeadDirection
import com.fitfat.user.features.home.model.Session
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.model.Severity.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

private data class Sample(val second: Int, val severity: Severity, val peak: Int)

private val fiveImpactSample = listOf(
    Sample(0, High, 169), Sample(1, High, 262), Sample(2, Medium, 73),
    Sample(3, High, 215), Sample(4, High, 249),
)
private val eightImpactSample = listOf(
    Sample(31, High, 145), Sample(32, Medium, 82), Sample(33, Medium, 96), Sample(34, Medium, 107),
    Sample(35, Medium, 128), Sample(36, High, 139), Sample(37, Medium, 121), Sample(38, Medium, 117),
)

private val longSessionSample = listOf(
    Sample(6, Low, 42), Sample(216, Low, 57), Sample(979, Medium, 66),
    Sample(979, Medium, 97), Sample(980, Medium, 123), Sample(981, High, 132),
)

// The named samples reproduce the reference timelines. Edited dashboard counts and
// additional demo sessions get matching event records from the same summary.
internal fun Session.demoDetail(): SessionDetail {
    val reference = when (id) {
        "session-002" -> fiveImpactSample
        "session-003" -> eightImpactSample
        "session-021" -> longSessionSample
        else -> emptyList()
    }.takeIf { hits -> hits.size == total && hits.count { it.severity == High } == high &&
        hits.count { it.severity == Medium } == medium }
    val samples = reference ?: buildList {
        val levels = List(high) { High } + List(medium) { Medium } + List(low) { Low }
        levels.forEachIndexed { i, level ->
            val base = when (level) { High -> 140; Medium -> 75; Low -> 30 }
            add(Sample(i * 31, level, base + (i * 7 + name.length) % 25))
        }
    }
    val zones = listOf(HeadZone.Rear, HeadZone.Rear, HeadZone.Right, HeadZone.Left, HeadZone.Front, HeadZone.Top)
    val hits = samples.mapIndexed { i, sample ->
        val zone = if (reference != null) HeadZone.Rear else zones[i % zones.size]
        val spread = (i % 4 - 1.5f) * .26f
        val vertical = (i % 3 - 1) * .3f
        val direction = when (zone) {
            HeadZone.Rear -> HeadDirection(spread, vertical, -1f)
            HeadZone.Front -> HeadDirection(spread, vertical, 1f)
            HeadZone.Left -> HeadDirection(-1f, vertical, spread)
            HeadZone.Right -> HeadDirection(1f, vertical, spread)
            HeadZone.Top -> HeadDirection(spread, 1f, vertical)
        }
        Impact("$id-impact-${i + 1}", sample.second, sample.severity, sample.peak, zone, direction)
    }
    val start = if (reference == null) startedAt else LocalDateTime(startedAt.date, LocalTime(startedAt.hour, startedAt.minute))
    return SessionDetail(this, start, ((samples.lastOrNull()?.second ?: 0) / 60 + 1) * 60 - 1,
        helmet = "Soft Shell", scoreHundredths = when (id) { "session-002" -> 262; "session-003" -> 150; else -> 132 },
        impacts = hits)
}
