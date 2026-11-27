package com.fitfat.user.features.impact.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.features.impact.viewmodel.SpikeSeries
import com.fitfat.user.features.session.model.Severity
import com.fitfat.user.features.session.view.color
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.math.pow

@Composable
internal fun ImpactSpikeChart(series: SpikeSeries, severity: Severity, wide: Boolean) {
    val measurer = rememberTextMeasurer()
    val axisStyle = TextStyle(color = Omni.muted, fontSize = 12.sp)
    val peakStyle = TextStyle(color = severity.color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    val peak = series.peak
    val peakLabel = if (peak == null) "" else stringResource(Res.string.g_value, peak.g.roundToInt())
    val description = stringResource(Res.string.spike_description, peakLabel)
    val acceleration = stringResource(Res.string.acceleration_axis)
    val time = stringResource(Res.string.time_axis)
    Column(Modifier.fillMaxWidth().panel().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Label(stringResource(Res.string.impact_spike), if (wide) 24 else 22, weight = FontWeight.Bold)
        Label(stringResource(Res.string.acceleration_caption), 16, color = Omni.muted)
        Spacer(Modifier.fillMaxWidth().height(if (wide) 250.dp else 240.dp)
            .semantics { contentDescription = description }
            .drawWithCache {
                val yAxis = measurer.measure(acceleration, axisStyle)
                val xAxis = measurer.measure(time, axisStyle)
                val peakText = measurer.measure(peakLabel, peakStyle)
                val tickSize = measurer.measure(series.maximumG.roundToInt().toString(), axisStyle).size
                val left = yAxis.size.height + tickSize.width + 10.dp.toPx()
                val top = maxOf(24.dp.toPx(), peakText.size.height + 8.dp.toPx())
                val right = size.width - 4.dp.toPx()
                val bottom = size.height - xAxis.size.height - tickSize.height - 12.dp.toPx()
                val width = (right - left).coerceAtLeast(1f)
                val height = (bottom - top).coerceAtLeast(1f)
                fun position(ms: Float, g: Float) = Offset(left + ms / series.durationMs * width,
                    bottom - g.coerceAtLeast(0f) / series.maximumG * height)
                val curve = Path()
                // Samples are prepared off the UI thread and capped at 256 points.
                series.points.forEachIndexed { i, sample ->
                    val point = position(sample.milliseconds, sample.g)
                    if (i == 0) curve.moveTo(point.x, point.y) else curve.lineTo(point.x, point.y)
                }
                val fill = Path().apply {
                    addPath(curve)
                    series.points.lastOrNull()?.let { lineTo(position(it.milliseconds, 0f).x, bottom) }
                    series.points.firstOrNull()?.let { lineTo(position(it.milliseconds, 0f).x, bottom) }
                    close()
                }
                val yLabels = (0..(series.maximumG / series.stepG).roundToInt()).map { i ->
                    val value = i * series.stepG
                    val text = if (value == value.roundToInt().toFloat()) value.roundToInt().toString() else value.toString()
                    value to measurer.measure(text, axisStyle)
                }
                val tickWidth = measurer.measure(series.durationMs.roundToInt().toString(), axisStyle).size.width
                val tickCount = (width / maxOf(28.dp.toPx(), tickWidth * 1.8f)).toInt().coerceIn(2, 7)
                val timePower = 10f.pow(kotlin.math.floor(kotlin.math.log10(series.durationMs / tickCount)))
                val timeStep = listOf(1f, 2f, 5f, 10f).first { it * timePower >= series.durationMs / tickCount } * timePower
                val xLabels = (0..(series.durationMs / timeStep).toInt()).map { i ->
                    val value = i * timeStep
                    value to measurer.measure(value.roundToInt().toString(), axisStyle)
                }
                val peakPosition = peak?.let { position(it.milliseconds, it.g) }
                val dashed = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))
                val stroke = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val brush = Brush.verticalGradient(listOf(Omni.blue.copy(alpha = .22f), Omni.blue.copy(alpha = .015f)), top, bottom)
                onDrawBehind {
                    yLabels.forEach { (g, text) ->
                        val y = position(0f, g).y
                        drawLine(Omni.border.copy(alpha = .6f), Offset(left, y), Offset(right, y), 1.dp.toPx())
                        drawText(text, topLeft = Offset(left - text.size.width - 4.dp.toPx(), y - text.size.height / 2f))
                    }
                    xLabels.forEach { (ms, text) ->
                        val x = position(ms, 0f).x
                        drawLine(Omni.border.copy(alpha = .5f), Offset(x, top), Offset(x, bottom),
                            1.dp.toPx(), pathEffect = dashed)
                        drawText(text, topLeft = Offset((x - text.size.width / 2f).coerceIn(left, (size.width - text.size.width).coerceAtLeast(left)), bottom + 4.dp.toPx()))
                    }
                    clipRect(left, top - 12.dp.toPx(), right, bottom) {
                        drawPath(fill, brush)
                        drawPath(curve, Omni.blue, style = stroke)
                    }
                    peakPosition?.let {
                        drawCircle(severity.color, 6.dp.toPx(), it)
                        drawText(peakText, topLeft = Offset((it.x - peakText.size.width / 2f)
                            .coerceIn(left, (right - peakText.size.width).coerceAtLeast(left)), it.y - peakText.size.height - 8.dp.toPx()))
                    }
                    drawText(xAxis, topLeft = Offset(left + (width - xAxis.size.width) / 2, size.height - xAxis.size.height))
                    rotate(-90f, pivot = Offset(yAxis.size.height / 2f, top + height / 2)) {
                        drawText(yAxis, topLeft = Offset(yAxis.size.height / 2f - yAxis.size.width / 2f, top + height / 2 - yAxis.size.height / 2f))
                    }
                }
            })
    }
}
