package com.fitfat.user.core.dependencyinjection

import com.fitfat.user.features.home.service.DemoHistoryService
import com.fitfat.user.features.home.service.HistoryService
import com.fitfat.user.features.session.service.SessionDetailService

import com.fitfat.user.features.impact.service.*

internal object AppDependencies {
    private val sessions = DemoHistoryService()
    fun impactDetails(notes: ImpactNoteStore): ImpactDetailService = DemoImpactDetailService(sessions, notes)
    val history: HistoryService get() = sessions
    val sessionDetails: SessionDetailService get() = sessions
}
