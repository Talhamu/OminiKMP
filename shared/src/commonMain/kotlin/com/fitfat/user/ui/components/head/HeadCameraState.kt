package com.fitfat.user.ui.components.head

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.fitfat.user.core.model.HeadDirection
import androidx.compose.ui.graphics.Vertices

/** Hoist this state when an adaptive layout moves the viewer between slots. */
@Stable
class HeadCameraState internal constructor(
    internal val initial: HeadPose,
    pose: HeadPose = initial,
    zoom: Float = 1f,
) {
    // One immutable frame, scoped to this viewer. Kept across adaptive layout moves
    // but excluded from saved state, which contains only the small camera values.
    internal var retained: RetainedHeadFrame? = null
    internal var pose by mutableStateOf(pose)
    internal var zoom by mutableFloatStateOf(zoom)
    internal fun reset() { pose = initial; zoom = 1f }
}

@Composable
fun rememberHeadCameraState(directions: List<HeadDirection>): HeadCameraState {
    val initial = remember(directions) { HeadPose.facing(directions.firstOrNull()) }
    val saver = remember(initial) {
        listSaver<HeadCameraState, Float>(
            save = { listOf(it.pose.yaw, it.pose.pitch, it.zoom) },
            restore = { HeadCameraState(initial, HeadPose(it[0], it[1]), it[2]) },
        )
    }
    return rememberSaveable(initial, saver = saver) { HeadCameraState(initial) }
}

internal data class RetainedHeadFrame(
    val directions: List<HeadDirection>,
    val preview: HeadPreview,
    val pose: HeadPose,
    val vertices: Vertices,
)
