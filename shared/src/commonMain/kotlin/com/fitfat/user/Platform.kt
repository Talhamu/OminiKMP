package com.fitfat.user

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform