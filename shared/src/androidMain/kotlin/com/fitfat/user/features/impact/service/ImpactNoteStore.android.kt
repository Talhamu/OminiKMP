package com.fitfat.user.features.impact.service

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.fitfat.user.features.impact.model.ImpactNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal actual fun rememberImpactNoteStore(): ImpactNoteStore {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidImpactNoteStore(context) }
}

private class AndroidImpactNoteStore(context: Context) : ImpactNoteStore {
    private val preferences = context.getSharedPreferences("impact_notes", Context.MODE_PRIVATE)
    override suspend fun load(sessionId: String, impactId: String): ImpactNote = withContext(Dispatchers.IO) {
        decodeNote(preferences.getString(noteKey(sessionId, impactId), null))
    }
    override suspend fun save(sessionId: String, impactId: String, note: ImpactNote) = withContext(Dispatchers.IO) {
        check(preferences.edit().putString(noteKey(sessionId, impactId), note.encode()).commit())
    }
}
