package com.fitfat.user.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object Omni {
    val background = Color(0xFF0E0E0E)
    val surface = Color(0xFF171D25)
    val border = Color(0xFF2A3642)
    val muted = Color(0xFFC5D1D5)
    val blue = Color(0xFF008BFF)
    val low = Color(0xFF67C7FF)
    val medium = Color(0xFFFFAE44)
    val high = Color(0xFFFF5967)
    val headImpact = Color(0xFFFF756A)
    val destructive = Color(0xFFFF646B)
    val glassSurface = Color(0xE6272C33)
    val glassRim = Color.White.copy(alpha = .26f)
    val glassSheen = Brush.linearGradient(listOf(Color.White.copy(alpha = .13f), Color.Transparent))
    val periodMenuSurface = Color(0xF216181B)
    val periodMenuBorder = Color.White.copy(alpha = .14f)
    val tabletWidth = 600.dp
}

@Composable
fun OmniTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Omni.blue, background = Omni.background, surface = Omni.surface,
        onSurface = Color.White, onBackground = Color.White, onPrimary = Color.Black,
    ), content = content)
}
