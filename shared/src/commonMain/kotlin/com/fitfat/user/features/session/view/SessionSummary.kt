package com.fitfat.user.features.session.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.home.view.*
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.viewmodel.SessionPresentation
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.*

@Composable
internal fun SessionHeading(d: SessionDetail, wide: Boolean) {
    val s = d.session
    val end = d.timeAt(d.durationSeconds)
    val seconds = d.durationSeconds < 60
    val startLabel = d.start.timeLabel(seconds, d.start.hour / 12 != end.hour / 12)
    val meta = listOf(
        stringResource(Res.string.session_range, d.start.date.fullDate(), startLabel, end.timeLabel(seconds)),
        stringResource(Res.string.type_date, stringResource(s.type.label), s.team),
        stringResource(Res.string.helmet_name, d.helmet),
    )
    Column {
        Label(stringResource(Res.string.session_details), if (wide) 18 else 14, color = Omni.muted)
        Label(s.name, if (wide) 36 else 28, weight = FontWeight.Black, italic = true)
        if (wide) FlowRow(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            meta.forEach { Label(it, 17, color = Omni.muted) }
        } else meta.forEach { Label(it, 14, color = Omni.muted) }
    }
}

@Composable
internal fun SessionStats(data: SessionPresentation, wide: Boolean) {
    val metricHeight = if (wide) 134 else 116
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Stat(Res.string.total, data.newest.size.toString(), Res.drawable.pulse, true,
            Modifier.weight(1f), metricHeight, wide)
        Stat(Res.string.score, formatScore(data.detail.scoreHundredths), Res.drawable.info_icon, false,
            Modifier.weight(1f), metricHeight, wide)
        if (wide) SeverityCounts(data, Modifier.weight(2.08f), metricHeight, wide)
    }
    if (!wide) SeverityCounts(data, Modifier.fillMaxWidth(), 72, wide)
}

@Composable
private fun Stat(title: StringResource, value: String, icon: DrawableResource, leading: Boolean,
                 modifier: Modifier, height: Int, wide: Boolean) {
    Column(modifier.panel().heightIn(min = height.dp).padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (leading) Glyph(icon, 15, Omni.blue)
            Label(stringResource(title), if (wide) 14 else 12, Modifier.weight(1f))
            if (!leading) Glyph(icon, 15)
        }
        Label(value, if (wide) 36 else 28, weight = FontWeight.Bold)
        Label(stringResource(Res.string.this_session), if (wide) 14 else 12, color = Omni.muted)
    }
}

@Composable
private fun SeverityCounts(data: SessionPresentation, modifier: Modifier, height: Int, wide: Boolean) {
    Row(modifier.panel().heightIn(min = height.dp).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Severity.entries.forEachIndexed { index, severity ->
            if (index > 0) VerticalDivider(Modifier.height((height - 30).dp), color = Omni.border)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Dot(severity.color, if (wide) 10 else 8)
                    Label(stringResource(severity.label), if (wide) 16 else 13)
                }
                Label((data.counts[severity] ?: 0).toString(), if (wide) 25 else 20, weight = FontWeight.Bold)
            }
        }
    }
}
