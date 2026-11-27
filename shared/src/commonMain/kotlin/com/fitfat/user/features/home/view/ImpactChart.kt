package com.fitfat.user.features.home.view

import androidx.compose.foundation.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign

@Composable
internal fun EmptyState(icon: DrawableResource, title: StringResource, message: StringResource?, height: Int) {
    Column(Modifier.fillMaxWidth().heightIn(min = height.dp).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Glyph(icon, 34, Omni.blue)
        Label(stringResource(title), 17, weight = FontWeight.Bold)
        message?.let { Label(stringResource(it), 14, color = Omni.muted, align = TextAlign.Center) }
    }
}

@Composable
internal fun ImpactChart(sessions: List<Session>, step: Int, wide: Boolean, select: (String) -> Unit) {
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    Column(Modifier.fillMaxWidth().panel().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            Label(stringResource(Res.string.chart), if (wide) 22 else 17, weight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(Omni.low to Res.string.low, Omni.medium to Res.string.medium, Omni.high to Res.string.high)
                    .forEach { (color, label) ->
                        Dot(color, 7)
                        Label(stringResource(label), if (wide) 13 else 11, color = Omni.muted)
                    }
            }
        }
        Label(stringResource(Res.string.chart_caption), if (wide) 13 else 11, color = Omni.muted)
        if (sessions.isEmpty()) {
            EmptyState(Res.drawable.bars, Res.string.empty_chart, Res.string.empty_body, if (wide) 250 else 205)
        } else {
            val ceiling = step * 5
            val height = if (wide) 194.dp else 162.dp
            val font = if (wide) 13 else 11
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.widthIn(min = 18.dp).padding(end = 3.dp)) {
                    for (tick in 0..5) {
                        Label((step * (5 - tick)).toString(), font,
                            Modifier.align(Alignment.TopEnd).offset(y = height * (tick / 5f) - 7.dp))
                    }
                }
                BoxWithConstraints(Modifier.weight(1f).drawWithCache {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                    val grid = Omni.muted.copy(alpha = .2f)
                    val axis = Omni.muted.copy(alpha = .5f)
                    val plotHeight = height.toPx()
                    val stroke = 1.dp.toPx()
                    onDrawBehind {
                        for (tick in 0..5) {
                            val y = plotHeight * tick / 5
                            drawLine(if (tick == 5) axis else grid,
                                Offset(0f, y), Offset(size.width, y), stroke,
                                pathEffect = if (tick == 5) null else dash)
                        }
                        drawLine(axis, Offset.Zero, Offset(0f, plotHeight), stroke)
                    }
                }) {
                    val slot = maxOf(46.dp, maxWidth / 5)
                    LazyRow(Modifier.fillMaxWidth().height(height + 52.dp)) {
                        items(sessions, key = { it.id }, contentType = { "session-bar" }) { session ->
                            val description = stringResource(Res.string.chart_session, session.name, session.total)
                            Column(Modifier.width(slot).clickable { select(session.id) }
                                .semantics { contentDescription = description },
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                val count = session.total.toString()
                                Spacer(Modifier.fillMaxWidth().height(height).drawWithCache {
                                    val scale = size.height / ceiling
                                    val left = size.width * .225f
                                    val width = size.width * .55f
                                    val top = size.height - session.total * scale
                                    val radius = CornerRadius(3.dp.toPx())
                                    val outline = Path().apply {
                                        addRoundRect(RoundRect(left, top, left + width, size.height,
                                            radius, radius, CornerRadius.Zero, CornerRadius.Zero))
                                    }
                                    val label = textMeasurer.measure(count,
                                        style = TextStyle(color = Color.White, fontSize = font.sp,
                                            lineHeight = (font * 1.22f).sp, letterSpacing = 0.sp,
                                            fontWeight = FontWeight.Bold))
                                    val labelPosition = Offset((size.width - label.size.width) / 2,
                                        top - label.size.height - 2.dp.toPx())
                                    onDrawBehind {
                                        clipPath(outline) {
                                            drawRect(Omni.low, Offset(left, size.height - session.low * scale),
                                                Size(width, session.low * scale))
                                            drawRect(Omni.medium, Offset(left, top + session.high * scale),
                                                Size(width, session.medium * scale))
                                            drawRect(Omni.high, Offset(left, top), Size(width, session.high * scale))
                                        }
                                        drawText(label, topLeft = labelPosition)
                                    }
                                })
                                val date = session.startedAt.date.shortDate()
                                val time = session.startedAt.clockTime()
                                Label(stringResource(Res.string.chart_axis_label, date, time), font,
                                    Modifier.padding(top = 4.dp), align = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Label(stringResource(Res.string.chart_hint), if (wide) 16 else 12,
                Modifier.align(if (wide) Alignment.End else Alignment.CenterHorizontally))
        }
    }
}
