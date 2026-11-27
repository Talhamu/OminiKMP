package com.fitfat.user

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fitfat.user.features.impact.service.rememberImpactNoteStore
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitfat.user.app.navigation.OmniNavigation
import com.fitfat.user.core.dependencyinjection.AppDependencies
import com.fitfat.user.features.home.viewmodel.HomeViewModel
import com.fitfat.user.ui.theme.OmniTheme

@Composable
fun App() {
    val home = viewModel { HomeViewModel(AppDependencies.history) }
    val notes = rememberImpactNoteStore()
    val impacts = remember(notes) { AppDependencies.impactDetails(notes) }
    OmniTheme { OmniNavigation(home, AppDependencies.sessionDetails, impacts) }
}
