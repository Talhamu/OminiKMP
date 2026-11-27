package com.fitfat.user.features.home.view

import androidx.compose.runtime.Composable
import kotlinx.datetime.*
import com.fitfat.user.features.home.model.*
import org.jetbrains.compose.resources.*
import omini.shared.generated.resources.*

internal val Period.label get() = when(this) {
    Period.Week -> Res.string.week
    Period.Month -> Res.string.month
    Period.Season -> Res.string.season
}
internal val SessionFilter.label get() = when(this) {
    SessionFilter.All -> Res.string.all_sessions
    SessionFilter.Practices -> Res.string.practices
    SessionFilter.Games -> Res.string.games
}
internal val SessionType.label get() = when(this) {
    SessionType.Practice -> Res.string.practice
    SessionType.Game -> Res.string.game
}
@Composable
internal fun LocalDate.shortDate() = stringResource(Res.string.short_date,
    stringArrayResource(Res.array.months)[month.ordinal], day)

@Composable
internal fun LocalDate.fullDate() = stringResource(Res.string.full_date, shortDate(), year)

@Composable
internal fun LocalDateTime.clockTime() = stringResource(Res.string.time_value,
    (hour + 11) % 12 + 1, minute.toString().padStart(2, '0'),
    stringResource(if (hour < 12) Res.string.am else Res.string.pm))

@Composable
internal fun History.dateRange() = if (start.year == end.year && start.month == end.month)
    stringResource(Res.string.range_same, start.day, end.day, stringArrayResource(Res.array.months)[end.month.ordinal])
else stringResource(Res.string.range_long, start.shortDate(), end.shortDate())

internal fun formatScore(hundredths: Int) =
    (hundredths / 100).toString() + "." + (hundredths % 100).toString().padStart(2, '0')
