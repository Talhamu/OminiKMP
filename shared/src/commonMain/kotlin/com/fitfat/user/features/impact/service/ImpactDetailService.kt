package com.fitfat.user.features.impact.service

import com.fitfat.user.features.impact.model.*

/** A detail request addresses one impact, independently of the history filters. */
interface ImpactDetailService {
    suspend fun detail(sessionId: String, impactId: String): ImpactDetail?
    suspend fun note(sessionId: String, impactId: String): ImpactNote
    suspend fun saveNote(sessionId: String, impactId: String, note: ImpactNote)
}
