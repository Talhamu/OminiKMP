package com.fitfat.user.ui.components.head

import com.fitfat.user.core.model.HeadDirection
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.test.*

class HeadRenderingTest {
    private val mesh = HeadMesh(
        listOf(Vec(-.9f,-.3f,-.4f), Vec(-.5f,-.3f,-.4f), Vec(-.7f,.3f,-.4f),
            Vec(.2f,-.3f,.4f), Vec(.6f,-.3f,.4f), Vec(.4f,.3f,.4f)),
        // Front is first in source order; the rear must be painted before it.
        listOf(Face(3,4,5), Face(0,1,2)),
    )

    @Test fun painterOrderFlipsWithCameraAndKeepsBothSurfaces(): Unit = runBlocking {
        val projection = HeadProjection(mesh, emptyList())
        val front = projection.project(HeadPose(0f,0f))
        assertEquals(12, front.positions.size)
        assertEquals(-.9f * .94f, front.positions[0], .000001f)
        val rear = projection.project(HeadPose(PI.toFloat(),0f))
        assertEquals(-.2f * .94f, rear.positions[0], .000001f)
        assertTrue(front.colors.all { (it ushr 24) == 255 })
        assertTrue(rear.positions.all(Float::isFinite))
    }

    @Test fun equalDepthTrianglesKeepTheirSourceOrder(): Unit = runBlocking {
        val flat = mesh.copy(points = mesh.points.map { it.copy(z = 0f) })
        val frame = HeadProjection(flat, emptyList()).project(HeadPose(0f,0f))
        assertEquals(.2f * .94f, frame.positions[0], .000001f)
        assertEquals(-.9f * .94f, frame.positions[6], .000001f)
    }

    @Test fun rayPlacementUsesOutermostSkinAndRejectsMissingDirections() {
        val skin = HeadMesh(
            listOf(Vec(-1f,-1f,-.2f), Vec(1f,-1f,-.2f), Vec(0f,1f,-.2f),
                Vec(-1f,-1f,-.4f), Vec(1f,-1f,-.4f), Vec(0f,1f,-.4f)),
            listOf(Face(0,1,2), Face(3,4,5)),
        )
        val hit = assertNotNull(skin.surfacePoint(HeadDirection(0f,0f,-1f)))
        assertEquals(-.4f, hit.z, .000001f)
        assertNull(skin.surfacePoint(HeadDirection(0f,0f,1f)))
        assertNull(skin.surfacePoint(HeadDirection(0f,0f,0f)))
    }

    @Test fun directionSamplingKeepsTheFirstHitAndLateDistinctLocations() {
        val front = HeadDirection(0f,0f,1f)
        val rear = HeadDirection(0f,0f,-1f)
        val hits = List(50000) { if (it % 2 == 0) front else HeadDirection(.001f,0f,1f) } + rear
        val sampled = sampleHeadDirections(hits)
        assertEquals(listOf(front, rear), sampled)
        assertSame(front, sampled.first())
    }

    @Test fun sharedProjectionDoesNotMutatePublishedFramesDuringConcurrentRendering(): Unit = runBlocking {
        val projection = HeadProjection(mesh, listOf(HeadDirection(-.7f,0f,-.4f)))
        val original = projection.project(HeadPose(0f,0f))
        val positions = original.positions.copyOf()
        val colors = original.colors.copyOf()
        val poses = List(12) { HeadPose(it * .2f, it * .03f) }
        val sequential = poses.map { projection.project(it) }
        val concurrent = coroutineScope {
            poses.map { pose -> async(Dispatchers.Default) { projection.project(pose) } }.awaitAll()
        }
        for (i in sequential.indices) {
            assertContentEquals(sequential[i].positions, concurrent[i].positions)
            assertContentEquals(sequential[i].colors, concurrent[i].colors)
        }
        assertContentEquals(positions, original.positions)
        assertContentEquals(colors, original.colors)
    }
}
