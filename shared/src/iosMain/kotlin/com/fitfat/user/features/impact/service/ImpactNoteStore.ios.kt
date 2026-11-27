package com.fitfat.user.features.impact.service

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fitfat.user.features.impact.model.ImpactNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun rememberImpactNoteStore(): ImpactNoteStore = remember { IosImpactNoteStore() }

private class IosImpactNoteStore : ImpactNoteStore {
    private val preferences = NSUserDefaults.standardUserDefaults
    override suspend fun load(sessionId: String, impactId: String): ImpactNote = withContext(Dispatchers.Default) {
        decodeNote(preferences.stringForKey(noteKey(sessionId, impactId)))
    }
    override suspend fun save(sessionId: String, impactId: String, note: ImpactNote) = withContext(Dispatchers.Default) {
        preferences.setObject(note.encode(), forKey = noteKey(sessionId, impactId))
    }
}
