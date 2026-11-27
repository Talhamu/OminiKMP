package com.fitfat.user.features.session.view

import androidx.compose.runtime.Composable
import com.fitfat.user.features.session.model.*
import com.fitfat.user.ui.theme.Omni
import kotlinx.datetime.LocalDateTime
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

internal val Severity.label get() = when (this) {
    Severity.High -> Res.string.high
    Severity.Medium -> Res.string.medium
    Severity.Low -> Res.string.low
}
internal val Severity.color get() = when (this) {
    Severity.High -> Omni.high
    Severity.Medium -> Omni.medium
    Severity.Low -> Omni.low
}
internal val HeadZone.label get() = when (this) {
    HeadZone.Front -> Res.string.zone_front
    HeadZone.Rear -> Res.string.zone_rear
    HeadZone.Top -> Res.string.zone_top
    HeadZone.Left -> Res.string.zone_left
    HeadZone.Right -> Res.string.zone_right
}

@Composable
internal fun LocalDateTime.timeLabel(seconds: Boolean, period: Boolean = true): String {
    val h = (hour + 11) % 12 + 1
    val m = minute.toString().padStart(2, '0')
    val time = if (seconds) stringResource(Res.string.hms_time, h, m, second.toString().padStart(2, '0'))
        else stringResource(Res.string.hm_time, h, m)
    return if (period) stringResource(Res.string.period_time, time,
        stringResource(if (hour < 12) Res.string.am else Res.string.pm)) else time
}
