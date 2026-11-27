package com.fitfat.user.ui.components.head

import com.fitfat.user.core.model.HeadDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import omini.shared.generated.resources.Res
import kotlin.math.*

internal data class Vec(val x: Float, val y: Float, val z: Float) {
    operator fun minus(v: Vec) = Vec(x - v.x, y - v.y, z - v.z)
    operator fun times(scale: Float) = Vec(x * scale, y * scale, z * scale)
    fun dot(v: Vec) = x * v.x + y * v.y + z * v.z
    fun cross(v: Vec) = Vec(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x)
    fun unit() = this * (1f / sqrt(dot(this)).coerceAtLeast(.000001f))
}

internal data class Face(val a: Int, val b: Int, val c: Int)
internal data class HeadMesh(val points: List<Vec>, val faces: List<Face>) {
    // Intersect an impact ray with the actual skin. Keep the outermost intersection
    // where folds in the mesh give more than one surface along the same direction.
    fun surfacePoint(direction: HeadDirection): Vec? {
        val inverseLength = 1f / sqrt(direction.x * direction.x + direction.y * direction.y +
            direction.z * direction.z).coerceAtLeast(.000001f)
        val rx = direction.x * inverseLength
        val ry = direction.y * inverseLength
        val rz = direction.z * inverseLength
        var distance = 0f
        for (face in faces) {
            val a = points[face.a]
            val b = points[face.b]
            val c = points[face.c]
            val abx = b.x - a.x
            val aby = b.y - a.y
            val abz = b.z - a.z
            val acx = c.x - a.x
            val acy = c.y - a.y
            val acz = c.z - a.z
            val px = ry * acz - rz * acy
            val py = rz * acx - rx * acz
            val pz = rx * acy - ry * acx
            val det = abx * px + aby * py + abz * pz
            if (abs(det) < .0000001f) continue
            val u = (-a.x * px - a.y * py - a.z * pz) / det
            if (u !in 0f..1f) continue
            val qx = -a.y * abz + a.z * aby
            val qy = -a.z * abx + a.x * abz
            val qz = -a.x * aby + a.y * abx
            val v = (rx * qx + ry * qy + rz * qz) / det
            if (v < 0f || u + v > 1f) continue
            distance = max(distance, (acx * qx + acy * qy + acz * qz) / det)
        }
        return if (distance > 0f) Vec(rx * distance, ry * distance, rz * distance) else null
    }

}

// A welded, Y-up export of OmniSports/Resources/3D_Head_Model.usdz. Coordinates
// use ten-thousandths of the source unit. Both mobile targets read this resource.
internal object HeadMeshAsset {
    private val lock = Mutex()
    private var cached: HeadMesh? = null

    suspend fun load(): HeadMesh = lock.withLock {
        cached ?: withContext(Dispatchers.Default) {
            val lines = Res.readBytes("files/head.mesh").decodeToString().trim().lineSequence().iterator()
            val count = lines.next().toInt()
            fun coordinates() = lines.next().split(' ').map(String::toInt)
            val points = List(count) {
                val (x, y, z) = coordinates()
                Vec(x / 10000f, y / 10000f, z / 10000f)
            }
            val faces = buildList {
                while (lines.hasNext()) {
                    val (a, b, c) = coordinates()
                    add(Face(a, b, c))
                }
            }
            HeadMesh(points, faces)
        }.also { cached = it }
    }
}
