package com.fitfat.user.ui.components.head

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import com.fitfat.user.core.model.HeadDirection
import kotlin.math.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class HeadPose(val yaw: Float, val pitch: Float) {
    fun drag(dx: Float, dy: Float) = HeadPose(yaw + dx, (pitch + dy).coerceIn(-1.5f, 1.5f))

    companion object {
        fun facing(hit: HeadDirection?): HeadPose {
            if (hit == null) return HeadPose(0f, 0f)
            return HeadPose(-atan2(hit.x, hit.z), atan2(hit.y, hypot(hit.x, hit.z)))
        }
    }
}

/** Per-hit preparation is shared. Every projected frame owns its published arrays. */
internal class HeadProjection(private val mesh: HeadMesh, hits: List<HeadDirection>) {
    private val normals = mesh.faces.map { (a, b, c) ->
        (mesh.points[b] - mesh.points[a]).cross(mesh.points[c] - mesh.points[a]).unit()
    }
    private val heat = sampleHeadDirections(hits).mapNotNull(mesh::surfacePoint).let { anchors ->
        IntArray(mesh.points.size) { index ->
            val vertex = mesh.points[index]
            var distance = Float.POSITIVE_INFINITY
            for (anchor in anchors) {
                val dx = vertex.x - anchor.x
                val dy = vertex.y - anchor.y
                val dz = vertex.z - anchor.z
                distance = min(distance, dx * dx + dy * dy + dz * dz)
            }
            (exp(-distance / .0035f) * HeadLightingPalette.heatSteps).roundToInt()
        }
    }
    // Compose's public Vertices constructor copies lists into primitive arrays.
    // Reuse immutable templates rather than boxing thousands of points/colors per pose.
    private val positions = List(mesh.faces.size * 3) { Offset.Zero }
    private val colors = List(mesh.faces.size * 3) { Color.White }
    private val indices = List(mesh.faces.size * 3) { it }

    suspend fun project(pose: HeadPose): Vertices {
        val context = currentCoroutineContext()
        context.ensureActive()
        val cy = cos(pose.yaw)
        val sy = sin(pose.yaw)
        val cx = cos(pose.pitch)
        val sx = sin(pose.pitch)
        val x = FloatArray(mesh.points.size)
        val y = FloatArray(mesh.points.size)
        val z = FloatArray(mesh.points.size)
        for (i in mesh.points.indices) {
            if (i % 512 == 0) context.ensureActive()
            val point = mesh.points[i]
            val depth = -sy * point.x + cy * point.z
            x[i] = (cy * point.x + sy * point.z) * .94f
            y[i] = -(cx * point.y - sx * depth) * .94f
            z[i] = sx * point.y + cx * depth
        }
        val depths = IntArray(mesh.faces.size) { i ->
            val face = mesh.faces[i]
            val bits = (z[face.a] + z[face.b] + z[face.c]).toRawBits()
            // Map IEEE floats to unsigned sortable keys, including negative depths.
            if (bits < 0) bits.inv() else bits xor Int.MIN_VALUE
        }
        val order = depthOrder(depths)
        val frame = Vertices(VertexMode.Triangles, positions, positions, colors, indices)
        var vertex = 0
        fun add(index: Int, shade: Int) {
            val coordinate = vertex * 2
            frame.positions[coordinate] = x[index]
            frame.positions[coordinate + 1] = y[index]
            frame.colors[vertex] = HeadLightingPalette.color(shade, heat[index])
            vertex++
        }
        for (sequence in order.indices) {
            if (sequence % 256 == 0) context.ensureActive()
            val index = order[sequence]
            val normal = normals[index]
            val depth = -sy * normal.x + cy * normal.z
            val nx = cy * normal.x + sy * normal.z
            val ny = cx * normal.y - sx * depth
            val nz = sx * normal.y + cx * depth
            // Keep both surfaces: the source has open seams at the ears and scalp.
            val light = (.79f + .22f * (-.38f * nx + .78f * ny + .5f * nz)).coerceIn(0f, 1f)
            val shade = (light * 255f).roundToInt()
            val face = mesh.faces[index]
            add(face.a, shade)
            add(face.b, shade)
            add(face.c, shade)
        }
        return frame
    }
}

/** Stable radix ordering avoids boxed comparisons and preserves tied triangle order. */
private suspend fun depthOrder(keys: IntArray): IntArray {
    var order = IntArray(keys.size) { it }
    var scratch = IntArray(keys.size)
    val counts = IntArray(256)
    for (shift in 0..24 step 8) {
        currentCoroutineContext().ensureActive()
        counts.fill(0)
        for (index in order) counts[(keys[index] ushr shift) and 255]++
        var position = 0
        for (i in counts.indices) {
            val count = counts[i]
            counts[i] = position
            position += count
        }
        for (index in order) scratch[counts[(keys[index] ushr shift) and 255]++] = index
        val swap = order
        order = scratch
        scratch = swap
    }
    return order
}

internal fun sampleHeadDirections(hits: List<HeadDirection>): List<HeadDirection> {
    val seen = BooleanArray(180)
    val sampled = ArrayList<HeadDirection>(minOf(hits.size, seen.size))
    var previous: HeadDirection? = null
    for (direction in hits) {
        if (direction == previous) continue
        previous = direction
        val elevation = atan2(direction.y, hypot(direction.x, direction.z))
        val bearing = atan2(direction.x, direction.z)
        // 20-degree cells bound the work to 18 x 10 surface rays.
        val column = floor((bearing + PI) * 9 / PI).toInt().coerceIn(0, 17)
        val row = floor((elevation + PI / 2) * 9 / PI).toInt().coerceIn(0, 9)
        val cell = column * 10 + row
        if (!seen[cell]) {
            seen[cell] = true
            sampled.add(direction)
            if (sampled.size == seen.size) break
        }
    }
    return sampled
}
