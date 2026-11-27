package com.fitfat.user.ui.components.head

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.fitfat.user.ui.theme.Omni

/**
 * Shared material table, initialized by the projection worker. Lighting is already
 * 8-bit sRGB; 128 heat intervals retain the soft footprint without per-vertex
 * Oklab conversions on every drag frame. The original mesh is unchanged.
 */
internal object HeadLightingPalette {
    const val heatSteps = 128
    private val colors = IntArray(256 * (heatSteps + 1)) { index ->
        val shade = index / (heatSteps + 1) / 255f
        val heat = index % (heatSteps + 1)
        val skin = Color(shade, shade, shade)
        if (heat == 0) skin.toArgb()
        else lerp(skin, Omni.headImpact, heat.toFloat() / heatSteps).toArgb()
    }

    fun color(shade: Int, heat: Int): Int = colors[shade * (heatSteps + 1) + heat]
}
