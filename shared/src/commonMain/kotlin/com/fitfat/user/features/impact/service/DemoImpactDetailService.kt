package com.fitfat.user.features.impact.service

import com.fitfat.user.features.impact.model.*
import com.fitfat.user.features.session.model.Severity
import com.fitfat.user.features.session.service.SessionDetailService
import kotlin.math.exp

/** Synthetic measurements live here, never in the views or the head renderer. */
internal class DemoImpactDetailService(
    private val sessions: SessionDetailService,
    private val notes: ImpactNoteStore,
) : ImpactDetailService {
    override suspend fun detail(sessionId: String, impactId: String): ImpactDetail? {
        val session = sessions.detail(sessionId) ?: return null
        val impact = session.impacts.firstOrNull { it.id == impactId } ?: return null
        val samples = demoWaveform(impact.peakG, impact.severity, impact.offsetSeconds)
        // Demo OBLS and AUC values are fixtures, not a clinical scoring algorithm.
        return ImpactDetail(session.session, impact, session.timeAt(impact.offsetSeconds),
            session.helmet, impact.peakG, 90 + impact.peakG / 2 + impact.offsetSeconds % 17, samples)
    }

    override suspend fun note(sessionId: String, impactId: String) = notes.load(sessionId, impactId)

    override suspend fun saveNote(sessionId: String, impactId: String, note: ImpactNote) {
        require(detail(sessionId, impactId) != null) { "Impact unavailable" }
        notes.save(sessionId, impactId, note)
    }
}

private fun demoWaveform(peak: Int, severity: Severity, seed: Int): List<AccelerationSample> {
    fun pulse(x: Float, center: Float, width: Float): Float =
        exp(-.5f * ((x - center) / width) * ((x - center) / width))
    val laterPeak = severity == Severity.High && seed % 2 == 0
    val center = if (laterPeak) 22f else 12f + (seed % 3) * .5f
    val shape = (0..256).map { i ->
        val t = i / 8f
        val signal = .012f + pulse(t, center, .52f) +
            .16f * pulse(t, 8.6f, .75f) + .2f * pulse(t, 16.4f, 1.6f) +
            .19f * pulse(t, 20f, .8f) + .13f * pulse(t, 24f, .62f) +
            .025f * pulse(t, 28.3f, .7f) +
            (if (laterPeak) .65f * pulse(t, 13f, .4f) else 0f)
        AccelerationSample(t, signal)
    }
    val maximum = shape.maxOf { it.g }
    return shape.map { it.copy(g = it.g / maximum * peak) }
}
