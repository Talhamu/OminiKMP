package com.fitfat.user.features.impact.viewmodel

import com.fitfat.user.features.impact.model.AccelerationSample
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow

/** Bounded min/max buckets preserve the peak when API waveforms contain many samples. */
internal class SpikeSeries private constructor(
    val points: List<AccelerationSample>,
    val peak: AccelerationSample?,
    val maximumG: Float,
    val stepG: Float,
    val durationMs: Float,
) {
    companion object {
        fun prepare(samples: List<AccelerationSample>): SpikeSeries {
            val valid = samples.filter { it.milliseconds.isFinite() && it.milliseconds >= 0 && it.g.isFinite() }
                .sortedBy { it.milliseconds }
            val peak = valid.maxByOrNull { it.g }
            val max = (peak?.g ?: 0f).coerceAtLeast(1f)
            val power = 10f.pow(kotlin.math.floor(log10(max / 4f)))
            val step = listOf(1f, 2f, 2.5f, 5f, 10f).first { it * power >= max / 4f } * power
            val plotted = if (valid.size <= 256) valid else buildList {
                add(valid.first())
                val bucket = ceil((valid.size - 2) / 126.0).toInt()
                var start = 1
                while (start < valid.lastIndex) {
                    val end = (start + bucket).coerceAtMost(valid.lastIndex)
                    var minIndex = start
                    var maxIndex = start
                    for (i in start until end) {
                        if (valid[i].g < valid[minIndex].g) minIndex = i
                        if (valid[i].g > valid[maxIndex].g) maxIndex = i
                    }
                    add(valid[minOf(minIndex, maxIndex)])
                    if (minIndex != maxIndex) add(valid[maxOf(minIndex, maxIndex)])
                    start = end
                }
                add(valid.last())
            }
            return SpikeSeries(plotted, peak, ceil(max / step) * step, step,
                (valid.lastOrNull()?.milliseconds ?: 32f).coerceAtLeast(1f))
        }
    }
}
