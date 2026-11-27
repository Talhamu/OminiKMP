package com.fitfat.user.features.session.service

import com.fitfat.user.features.session.model.SessionDetail

interface SessionDetailService {
    suspend fun detail(id: String): SessionDetail?
    suspend fun delete(id: String)
}
