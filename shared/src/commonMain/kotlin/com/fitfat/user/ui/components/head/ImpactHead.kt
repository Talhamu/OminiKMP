package com.fitfat.user.ui.components.head

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.flow.conflate
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.fitfat.user.core.model.HeadDirection
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** Head-local hit directions, strongest or selected hit first. Each viewer owns its camera. */
@Composable
fun ImpactHead(
    directions: List<HeadDirection>,
    modifier: Modifier = Modifier,
    showResetButton: Boolean = true,
    zoomEnabled: Boolean = false,
    styledReset: Boolean = false,
    camera: HeadCameraState? = null,
) {
    val cameraState = camera ?: rememberHeadCameraState(directions)
    val retained = remember(directions, cameraState) {
        cameraState.retained?.takeIf { it.directions === directions ||
            (directions.size <= 180 && it.directions == directions) }
    }
    val preview by produceState(retained?.preview, directions) {
        value = retained?.preview ?: HeadPreviewCache.get(directions)
    }
    val frame = remember(preview, cameraState) {
        mutableStateOf(retained?.takeIf { it.preview === preview }?.vertices ?: preview?.vertices)
    }
    LaunchedEffect(preview, cameraState) {
        val prepared = preview ?: return@LaunchedEffect
        var renderedPose = retained?.takeIf { it.preview === prepared }?.pose ?: prepared.pose
        // Publish at most once per display frame. Conflation keeps the latest gesture
        // without repeatedly cancelling partially prepared meshes at touch-event rate.
        snapshotFlow { cameraState.pose }.conflate().collect {
            val orientation = cameraState.pose
            if (orientation != renderedPose) {
                frame.value = if (orientation == prepared.pose) prepared.vertices
                    else withContext(Dispatchers.Default) { prepared.projection.project(orientation) }
                renderedPose = orientation
            }
            cameraState.retained = RetainedHeadFrame(directions, prepared, renderedPose, requireNotNull(frame.value))
            // Respond to the first gesture immediately, then gate subsequent work
            // on the frame clock while newer touch events remain conflated.
            withFrameNanos { }
        }
    }
    val description = stringResource(if (zoomEnabled) Res.string.head_zoom_accessibility else Res.string.rotate_head)
    val paint = remember { Paint().apply { color = Color.White } }
    Box(modifier, contentAlignment = Alignment.Center) {
        val model = preview
        if (model == null) CircularProgressIndicator(Modifier.size(24.dp)) else {
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = description }
                .pointerInput(cameraState, zoomEnabled) {
                    if (zoomEnabled) detectTransformGestures { _, pan, scale, _ ->
                        val sensitivity = 4f / minOf(size.width, size.height).coerceAtLeast(1)
                        if (pan != Offset.Zero) cameraState.pose = cameraState.pose.drag(pan.x * sensitivity, pan.y * sensitivity)
                        cameraState.zoom = (cameraState.zoom * scale).coerceIn(.75f, 2.5f)
                    } else detectDragGestures { change, movement ->
                        change.consume()
                        val sensitivity = 4f / minOf(size.width, size.height).coerceAtLeast(1)
                        cameraState.pose = cameraState.pose.drag(movement.x * sensitivity, movement.y * sensitivity)
                    }
                }.graphicsLayer {
                    // Isolate mesh recording in a viewport-sized offscreen layer.
                    // Scrolling and zoom update layer placement/transforms.
                    compositingStrategy = CompositingStrategy.Offscreen
                    scaleX = cameraState.zoom
                    scaleY = cameraState.zoom
                }) {
                frame.value?.let { vertices ->
                    val scale = minOf(size.width, size.height)
                    withTransform({
                        translate(size.width / 2, size.height / 2)
                        scale(scale, scale, pivot = Offset.Zero)
                    }) { drawContext.canvas.drawVertices(vertices, BlendMode.Modulate, paint) }
                }
            }
        }
        if (showResetButton) {
            IconButton(onClick = cameraState::reset,
                modifier = Modifier.align(Alignment.TopEnd).padding(if (styledReset) 6.dp else 0.dp)) {
                if (styledReset) Box(Modifier.size(32.dp)
                    .background(Color(0xFF232323), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF505050), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Glyph(Res.drawable.reset_head, 20, Omni.muted, stringResource(Res.string.reset_head))
                } else Glyph(Res.drawable.reset_head, 16, Omni.blue, stringResource(Res.string.reset_head))
            }
        }
    }
}
