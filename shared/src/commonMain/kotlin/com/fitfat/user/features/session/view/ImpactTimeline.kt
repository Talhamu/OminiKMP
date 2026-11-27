package com.fitfat.user.features.session.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.viewmodel.SessionPresentation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

// Input is chronological and prepared once by SessionPresentation.
internal fun timelineGroups(hits: List<Impact>, span: Int, plotWidth: Float): List<List<Impact>> {
    val groups = mutableListOf<MutableList<Impact>>()
    for (hit in hits) {
        val last = groups.lastOrNull()
        if (last != null && (hit.offsetSeconds - last.first().offsetSeconds) * plotWidth / span.coerceAtLeast(1) < 18f)
            last.add(hit)
        else groups.add(mutableListOf(hit))
    }
    return groups
}

@Composable
internal fun ImpactTimeline(data: SessionPresentation, wide: Boolean, select: (List<Impact>) -> Unit) {
    val d = data.detail
    Column(Modifier.fillMaxWidth().panel().padding(16.dp)) {
        Label(stringResource(Res.string.impact_timeline), if (wide) 24 else 20, weight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Label(stringResource(Res.string.timeline_hint), if (wide) 16 else 13, color = Omni.muted)
        Spacer(Modifier.height(18.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val left = if (wide) 64.dp else 50.dp
            val right = if (wide) 38.dp else 31.dp
            val plotWidth = (maxWidth - left - right).coerceAtLeast(1.dp)
            val lane = if (wide) 66.dp else 54.dp
            Canvas(Modifier.offset(x = left).width(plotWidth).height(lane * 3)) {
                val grid = Omni.muted.copy(alpha = .23f)
                for (i in 0..3) {
                    val x = size.width * i / 3
                    drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
                }
                for (i in 1..2) {
                    val y = size.height * i / 3
                    drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
            }
            val lanes by produceState<Map<Severity, List<Pair<List<Impact>, Float>>>>(emptyMap(), data, plotWidth) {
                value = withContext(Dispatchers.Default) {
                    Severity.entries.associateWith { severity ->
                        timelineGroups(data.bySeverity[severity].orEmpty(), d.durationSeconds, plotWidth.value).map { group ->
                            group to (group.sumOf { it.offsetSeconds.toLong() }.toDouble() /
                                group.size / d.durationSeconds.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
                        }
                    }
                }
            }
            Column {
                for (severity in Severity.entries) {
                    val groups = lanes[severity].orEmpty()
                    Box(Modifier.fillMaxWidth().height(lane), contentAlignment = Alignment.CenterStart) {
                        Label(stringResource(severity.label), if (wide) 14 else 11, color = Omni.muted)
                        groups.forEach { (group, fraction) ->
                            val label = stringResource(Res.string.timeline_group, group.size, stringResource(severity.label))
                            Box(Modifier.offset(x = left + plotWidth * fraction - 10.dp).size(20.dp, 44.dp)
                                .clickable { select(group) }.semantics { contentDescription = label },
                                contentAlignment = Alignment.Center) {
                                Box(Modifier.size(if (group.size == 1) 11.dp else 19.dp).background(severity.color, CircleShape),
                                    contentAlignment = Alignment.Center) {
                                    if (group.size > 1) Label(group.size.toString(), 9, color = Color.Black, weight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    for (tick in 0..3) {
                        val edge = tick == 0 || tick == 3
                        val text = d.timeAt(d.durationSeconds * tick / 3).timeLabel(d.durationSeconds < 60, edge)
                        val width = if (edge) right * 2 else plotWidth / 3
                        Label(text, if (wide) 13 else 10, Modifier.offset(x = left + plotWidth * (tick / 3f) - width / 2)
                            .width(width), color = Omni.muted, align = TextAlign.Center)
                    }
                }
            }
        }
    }
}
