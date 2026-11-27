package com.fitfat.user.features.home.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.features.home.viewmodel.HomeState
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun Metrics(state: HomeState, wide: Boolean) {
    val period = stringResource(state.period.label)
    val labels = listOf(Res.string.total, Res.string.high_impacts, Res.string.last, Res.string.score)
    val values = listOf(state.total.toString(), state.high.toString(), state.latest?.total?.toString()
        ?: stringResource(Res.string.missing), formatScore(state.history!!.oblsHundredths))
    val last = state.latest?.let { stringResource(Res.string.last_date, it.startedAt.date.fullDate()) }
        ?: stringResource(Res.string.no_sessions)
    val rows = labels.indices.chunked(if (wide) 4 else 2)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { indices ->
            MetricRow(indices.size, wide) {
                indices.forEach { i ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Label(stringResource(labels[i]), if (wide) 14 else 11, Modifier.weight(1f))
                        when (i) {
                            0 -> Glyph(Res.drawable.pulse, 15, Omni.blue)
                            1 -> Dot(Omni.high, 14)
                            2 -> Glyph(Res.drawable.calendar, 15)
                            3 -> Glyph(Res.drawable.info_icon, 15)
                        }
                    }
                    Label(values[i], if (wide) 36 else 28, Modifier.padding(vertical = 9.dp), weight = FontWeight.Bold)
                    Label(if (i == 2) last else period, if (wide) 14 else 11, color = Omni.muted)
                }
            }
        }
    }
}

@Composable
private fun MetricRow(count: Int, wide: Boolean, content: @Composable () -> Unit) {
    Layout(
        content = content,
        modifier = Modifier.fillMaxWidth().drawWithCache {
            val gap = 12.dp.toPx()
            val cardWidth = (size.width - gap * (count - 1)) / count
            val stroke = 1.dp.toPx()
            val corner = CornerRadius(18.dp.toPx())
            onDrawBehind {
                repeat(count) { index ->
                    val x = index * (cardWidth + gap)
                    drawRoundRect(Omni.surface, Offset(x, 0f), Size(cardWidth, size.height), corner)
                    drawRoundRect(Omni.border, Offset(x + stroke / 2, stroke / 2),
                        Size(cardWidth - stroke, size.height - stroke), corner, style = Stroke(stroke))
                }
            }
        },
    ) { measurables, constraints ->
        val gap = 12.dp.roundToPx()
        val padding = 15.dp.roundToPx()
        val width = (constraints.maxWidth - gap * (count - 1)) / count
        val childConstraints = Constraints(maxWidth = (width - padding * 2).coerceAtLeast(0))
        // Measure every label once, then align all footers using the tallest card.
        val children = measurables.map { it.measure(childConstraints) }
        val height = maxOf(
            (if (wide) 145.dp else 116.dp).roundToPx(),
            children.chunked(3).maxOf { card -> card.sumOf { it.height } + padding * 2 },
        )
        layout(constraints.maxWidth, height) {
            repeat(count) { index ->
                val x = index * (width + gap) + padding
                val header = children[index * 3]
                val value = children[index * 3 + 1]
                val footer = children[index * 3 + 2]
                val footerY = height - padding - footer.height
                header.placeRelative(x, padding)
                value.placeRelative(x, padding + header.height + (footerY - padding - header.height - value.height) / 2)
                footer.placeRelative(x, footerY)
            }
        }
    }
}
