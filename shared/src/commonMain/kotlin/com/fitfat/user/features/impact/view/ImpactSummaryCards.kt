package com.fitfat.user.features.impact.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.impact.model.ImpactDetail
import com.fitfat.user.features.home.view.*
import com.fitfat.user.features.session.model.Severity
import com.fitfat.user.features.session.view.*
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.components.head.ImpactHead
import com.fitfat.user.ui.components.head.HeadCameraState
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.*

@Composable
internal fun ImpactMetrics(data: ImpactDetail, wide: Boolean) {
    var information by rememberSaveable { mutableStateOf<Int?>(null) }
    val titles = listOf(Res.string.peak_g, Res.string.obls_short, Res.string.auc)
    val descriptions = listOf(Res.string.peak_explanation, Res.string.obls_explanation, Res.string.auc_explanation)
    val values = listOf(stringResource(Res.string.g_value, data.impact.peakG), formatScore(data.oblsHundredths), data.auc.toString())
    val fontScale = LocalDensity.current.fontScale
    val card: @Composable (Int, Modifier) -> Unit = { i, modifier ->
        Column(modifier.panel(12).padding(if (wide) 12.dp else 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label(stringResource(titles[i]), if (wide) 16 else 12, Modifier.weight(1f), color = Omni.muted)
                IconButton({ information = i }, Modifier.size(24.dp)) {
                    Glyph(Res.drawable.info_icon, 14, Omni.muted, stringResource(Res.string.about_metric, stringResource(titles[i])))
                }
            }
            Label(values[i], if (wide) 30 else 23, weight = FontWeight.Bold)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < (280 * fontScale).dp) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { card(it, Modifier.fillMaxWidth()) }
        } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { card(it, Modifier.weight(1f)) }
        }
    }
    information?.let { index ->
        AlertDialog(onDismissRequest = { information = null },
            title = { Text(stringResource(titles[index])) },
            text = { Text(stringResource(descriptions[index])) },
            confirmButton = { TextButton({ information = null }) { Text(stringResource(Res.string.close)) } })
    }
}

@Composable
internal fun ImpactSessionCard(data: ImpactDetail, wide: Boolean) {
    val session = data.session
    val date = data.recordedAt.date.fullDate()
    val time = data.recordedAt.timeLabel(true)
    val type = stringResource(session.type.label)
    if (wide) Column(Modifier.fillMaxWidth().heightIn(min = 210.dp).panel(12).padding(16.dp)) {
        Label(stringResource(Res.string.session_heading), 15, color = Omni.muted, weight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Label(session.name, 24, weight = FontWeight.Bold)
        Label(stringResource(Res.string.team_meta, type, session.team), 16, color = Omni.muted)
        Spacer(Modifier.height(42.dp))
        HorizontalDivider(color = Omni.border)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Label(stringResource(Res.string.impact_recorded), 15, color = Omni.muted)
                Label(stringResource(Res.string.date_time, date, time), 16)
            }
            Column {
                Label(stringResource(Res.string.helmet), 15, color = Omni.muted)
                Label(data.helmet, 16)
            }
        }
    } else BoxWithConstraints(Modifier.fillMaxWidth().panel(14).padding(12.dp)) {
        if (maxWidth < (260 * LocalDensity.current.fontScale).dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(Res.drawable.football, 24, Omni.blue)
                    Column {
                        Label(session.name, 15, weight = FontWeight.Bold)
                        Label(stringResource(Res.string.type_date, type, session.team), 13, color = Omni.muted)
                    }
                }
                HorizontalDivider(color = Omni.border)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(Res.drawable.calendar, 18)
                    Column { Label(date, 13); Label(time, 13) }
                }
            }
        } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glyph(Res.drawable.football, 24, Omni.blue)
            Column(Modifier.weight(1f)) {
                Label(session.name, 15, weight = FontWeight.Bold)
                Label(stringResource(Res.string.type_date, type, session.team), 13, color = Omni.muted)
            }
            Spacer(Modifier.width(1.dp).height(52.dp).background(Omni.muted))
            Glyph(Res.drawable.calendar, 18)
            Column(Modifier.weight(1.15f)) {
                Label(date, 13)
                Label(time, 13)
            }
        }
    }
}

@Composable
internal fun ImpactLocationCard(data: ImpactDetail, modifier: Modifier, wide: Boolean, camera: HeadCameraState) {
    val directions = remember(data.impact.direction) { listOfNotNull(data.impact.direction) }
    Column(modifier.heightIn(min = if (wide) 304.dp else 0.dp).panel().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(stringResource(Res.string.impact_location), if (wide) 24 else 22, weight = FontWeight.Bold)
        Label(stringResource(Res.string.head_gestures), if (wide) 16 else 15, color = Omni.muted)
        ImpactHead(directions, Modifier.fillMaxWidth().aspectRatio(if (wide) 1.45f else 1.2f)
            .clip(RoundedCornerShape(12.dp)).background(Color.Black), zoomEnabled = true, styledReset = true, camera = camera)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(Severity.Low, Severity.Medium, Severity.High).forEach { severity ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Dot(severity.color, 10)
                    Label(stringResource(severity.label), if (wide) 16 else 15)
                }
            }
        }
    }
}
