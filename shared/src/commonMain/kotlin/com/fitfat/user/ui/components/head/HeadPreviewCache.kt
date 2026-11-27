package com.fitfat.user.ui.components.head

import androidx.compose.ui.graphics.Vertices
import com.fitfat.user.core.model.HeadDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class HeadPreview(
    val projection: HeadProjection,
    val pose: HeadPose,
    val vertices: Vertices,
)

/** Shares immutable geometry only. Each viewer keeps its own camera state. */
internal object HeadPreviewCache {
    private const val capacity = 4
    private val mutex = Mutex()
    private val entries = linkedMapOf<List<HeadDirection>, HeadPreview>()

    suspend fun get(directions: List<HeadDirection>): HeadPreview = withContext(Dispatchers.Default) {
        // Retain at most one direction per heat-map cell, including for very large sessions.
        val key = sampleHeadDirections(directions)
        mutex.withLock {
            val cached = entries.remove(key)
            if (cached != null) {
                entries[key] = cached
                return@withLock cached
            }
            val projection = HeadProjection(HeadMeshAsset.load(), key)
            val pose = HeadPose.facing(key.firstOrNull())
            val preview = HeadPreview(projection, pose, projection.project(pose))
            entries[key] = preview
            if (entries.size > capacity) entries.remove(entries.keys.first())
            preview
        }
    }
}
