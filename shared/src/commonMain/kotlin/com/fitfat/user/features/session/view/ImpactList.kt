package com.fitfat.user.features.session.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.viewmodel.SessionPresentation
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImpactList(data: SessionPresentation, wide: Boolean, select: (Impact) -> Unit, all: () -> Unit) {
    Column(Modifier.fillMaxWidth().panel().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(stringResource(Res.string.impact_list), if (wide) 24 else 20, Modifier.weight(1f), weight = FontWeight.Bold)
            if (wide) Label(stringResource(Res.string.newest_first), 15, color = Omni.muted)
            if (data.newest.size > data.preview.size) {
                Label(stringResource(Res.string.view_all_count, data.newest.size), if (wide) 17 else 14,
                    Modifier.clickable(onClick = all).padding(start = 8.dp, top = 4.dp, bottom = 4.dp), Omni.blue)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp)) {
            if (wide) {
                listOf(Res.string.severity_heading, Res.string.impact_time, Res.string.location).forEach {
                    Label(stringResource(it), 15, Modifier.weight(1f), Omni.muted)
                }
            } else Label(stringResource(Res.string.newest_first), 12, Modifier.weight(1f), Omni.muted)
            Box(Modifier.width(if (wide) 78.dp else 64.dp), contentAlignment = Alignment.CenterEnd) {
                Label(stringResource(Res.string.peak_g), if (wide) 15 else 12, color = Omni.muted)
            }
            if (wide) Spacer(Modifier.width(20.dp))
        }
        data.preview.forEachIndexed { index, impact ->
            if (index > 0) HorizontalDivider(color = Omni.border)
            ImpactRow(data.detail, impact, wide) { select(impact) }
        }
        if (data.preview.isEmpty()) Label(stringResource(Res.string.no_impacts), 14, color = Omni.muted)
    }
}

@Composable
internal fun ImpactRow(d: SessionDetail, impact: Impact, wide: Boolean, open: () -> Unit) {
    val time = d.timeAt(impact.offsetSeconds).timeLabel(true)
    val location = stringResource(impact.location.label)
    Row(Modifier.fillMaxWidth().clickable(onClick = open).heightIn(min = 44.dp).padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Row(if (wide) Modifier.weight(1f) else Modifier.width(82.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Dot(impact.severity.color)
            Label(stringResource(impact.severity.label), if (wide) 17 else 14, weight = FontWeight.Bold)
        }
        Label(if (wide) time else stringResource(Res.string.type_date, time, location),
            if (wide) 15 else 13, Modifier.weight(1f), Omni.muted)
        if (wide) Label(location, 15, Modifier.weight(1f), Omni.muted)
        Box(Modifier.width(if (wide) 78.dp else 52.dp), contentAlignment = Alignment.CenterEnd) {
            Label(stringResource(Res.string.g_value, impact.peakG), if (wide) 18 else 15, weight = FontWeight.Bold)
        }
        Spacer(Modifier.width(6.dp))
        Glyph(Res.drawable.next, 14, Omni.muted)
    }
}
