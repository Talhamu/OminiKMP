package com.fitfat.user.features.impact.model

import androidx.compose.runtime.Immutable
import com.fitfat.user.features.home.model.Session
import com.fitfat.user.features.session.model.Impact
import kotlinx.datetime.LocalDateTime

@Immutable
data class AccelerationSample(val milliseconds: Float, val g: Float)

enum class Feeling { Fine, Headache, Dizzy, Nausea, Other }

/** Athlete/parent reported information. The app does not infer a diagnosis. */
@Immutable
data class ImpactNote(
    val text: String = "",
    val feeling: Feeling? = null,
    val diagnosedByProfessional: Boolean = false,
)

data class ImpactDetail(
    val session: Session,
    val impact: Impact,
    val recordedAt: LocalDateTime,
    val helmet: String,
    val oblsHundredths: Int,
    val auc: Int,
    val samples: List<AccelerationSample>,
)
