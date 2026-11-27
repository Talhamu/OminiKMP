package com.fitfat.user.features.home.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.ui.theme.Omni
import org.jetbrains.compose.resources.*
import omini.shared.generated.resources.*
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.viewmodel.*
import com.fitfat.user.ui.components.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun SessionRow(s: Session, wide: Boolean, open: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().panel(15).clickable { open(s.id) }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!wide) Box(Modifier.size(44.dp).background(Omni.blue, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center) { Glyph(Res.drawable.football, 30) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(s.name, if (wide) 19 else 16, weight = FontWeight.Bold)
            val kind = stringResource(s.type.label)
            Label(if (wide) stringResource(Res.string.team_meta, kind, s.team) else
                stringResource(Res.string.type_date, kind, s.startedAt.date.shortDate()),
                if (wide) 16 else 13, color = Omni.muted)
            if (!wide) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(Triple(s.high, Omni.high, Res.string.high), Triple(s.medium, Omni.medium, Res.string.med),
                    Triple(s.low, Omni.low, Res.string.low)).forEach { (count, color, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Dot(color)
                        Label(stringResource(Res.string.count_severity, count, stringResource(label)), 12)
                    }
                }
            }
        }
        if (wide) Label(stringResource(Res.string.date_time, s.startedAt.date.fullDate(), s.startedAt.clockTime()),
            16, Modifier.weight(1f), Omni.muted)
        if (wide) Label(stringResource(Res.string.chart_session_count, s.total), 21, weight = FontWeight.Bold)
        else Column(horizontalAlignment = Alignment.End) {
            Label(s.total.toString(), 22, weight = FontWeight.Bold)
            Label(stringResource(Res.string.impacts), 12, color = Omni.muted)
        }
        Glyph(Res.drawable.next, 14, Omni.muted)
    }
}

@Composable
internal fun SessionFacts(s: Session, wide: Boolean) {
    val size = if (wide) 20 else 16
    Label(s.name, if (wide) 24 else 20, weight = FontWeight.Bold)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Glyph(Res.drawable.calendar, 16, Omni.muted)
        Label(stringResource(Res.string.session_meta, stringResource(s.type.label),
            s.startedAt.date.fullDate(), s.startedAt.clockTime()), size - 2, color = Omni.muted)
    }
    Row {
        Label(stringResource(Res.string.total), size, Modifier.weight(1f))
        Label(s.total.toString(), size, weight = FontWeight.Bold)
    }
    Label(stringResource(Res.string.severity), size - 2, color = Omni.muted)
    listOf(Triple(Res.string.high, Omni.high, s.high), Triple(Res.string.medium, Omni.medium, s.medium),
        Triple(Res.string.low, Omni.low, s.low)).forEach { (label, color, value) ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Dot(color)
            Label(stringResource(label), size, Modifier.weight(1f))
            Label(value.toString(), size, weight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun SessionDialog(s: Session, wide: Boolean, close: () -> Unit, open: () -> Unit) {
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), contentAlignment = Alignment.Center) {
            // The scrim receives outside taps even when the platform dialog fills the window.
            Spacer(Modifier.matchParentSize().clickable(indication = null, interactionSource = null, onClick = close))
            Column(Modifier.widthIn(max = 500.dp).fillMaxWidth().panel().clickable(
                indication = null, interactionSource = null) {}.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)) {
                SessionFacts(s, wide)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(close) { Label(stringResource(Res.string.close), 16, color = Omni.muted, weight = FontWeight.Bold) }
                    Button(open) { Label(stringResource(Res.string.open_session), 16, weight = FontWeight.Bold) }
                }
            }
        }
    }
}
