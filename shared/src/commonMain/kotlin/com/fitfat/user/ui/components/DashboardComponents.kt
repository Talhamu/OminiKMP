package com.fitfat.user.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.ui.theme.Omni
import org.jetbrains.compose.resources.*
import omini.shared.generated.resources.*

@Composable
fun Label(value: String, size: Int, modifier: Modifier = Modifier, color: Color = Color.White,
          weight: FontWeight = FontWeight.Normal, italic: Boolean = false,
          align: androidx.compose.ui.text.style.TextAlign? = null) {
    Text(value, modifier, color, fontSize = size.sp, lineHeight = (size * 1.22f).sp,
        fontWeight = weight, letterSpacing = 0.sp, textAlign = align,
        fontStyle = if (italic) androidx.compose.ui.text.font.FontStyle.Italic else null)
}

@Composable
fun Glyph(asset: DrawableResource, size: Int, tint: Color = Color.White, description: String? = null) {
    Icon(painterResource(asset), description, Modifier.size(size.dp), tint = tint)
}

fun Modifier.panel(radius: Int = 18): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    return clip(shape).background(Omni.surface).border(1.dp, Omni.border, shape)
}

@Composable
fun Dot(color: Color, size: Int = 8) {
    Spacer(Modifier.size(size.dp).background(color, RoundedCornerShape(50)))
}
