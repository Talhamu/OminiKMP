package com.fitfat.user.features.home.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

enum class SessionType { Practice, Game }
enum class SessionFilter { All, Practices, Games }
enum class Period { Week, Month, Season }

@Immutable
data class Session(
    val id: String,
    val name: String,
    val team: String,
    val type: SessionType,
    val startedAt: LocalDateTime,
    val high: Int,
    val medium: Int,
    val low: Int,
) {
    val total get() = high + medium + low
}

data class History(
    val start: LocalDate,
    val end: LocalDate,
    val sessions: List<Session>,
    val oblsHundredths: Int,
)
