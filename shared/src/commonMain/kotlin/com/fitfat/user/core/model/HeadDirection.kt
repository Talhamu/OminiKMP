package com.fitfat.user.core.model

import androidx.compose.runtime.Immutable

/** OmniSports head-local direction: +X right, +Y up, +Z toward the face. */
@Immutable
data class HeadDirection(val x: Float, val y: Float, val z: Float)
