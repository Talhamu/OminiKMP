package com.fitfat.user.features.session.model

import androidx.compose.runtime.Immutable
import com.fitfat.user.core.model.HeadDirection
import com.fitfat.user.features.home.model.Session
import kotlinx.datetime.*
import kotlin.time.Duration.Companion.seconds

enum class Severity { High, Medium, Low }
enum class HeadZone { Front, Rear, Left, Right, Top }

@Immutable
data class Impact(
    val id: String,
    val offsetSeconds: Int,
    val severity: Severity,
    val peakG: Int,
    val location: HeadZone,
    val direction: HeadDirection?,
)

data class SessionDetail(
    val session: Session,
    val start: LocalDateTime,
    val durationSeconds: Int,
    val helmet: String,
    val scoreHundredths: Int,
    val impacts: List<Impact>,
) {
    fun timeAt(offset: Int): LocalDateTime =
        (start.toInstant(TimeZone.UTC) + offset.seconds).toLocalDateTime(TimeZone.UTC)
}
