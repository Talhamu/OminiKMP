package com.fitfat.user.features.home.service

import com.fitfat.user.features.home.model.*

interface HistoryService {
    suspend fun history(period: Period, filter: SessionFilter): History
    suspend fun session(id: String): Session?
}
