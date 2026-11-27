package com.fitfat.user.features.impact.service

import androidx.compose.runtime.Composable
import com.fitfat.user.features.impact.model.*
import kotlin.io.encoding.Base64

/** Platform persistence is injected so a future API can replace or sync it. */
internal interface ImpactNoteStore {
    suspend fun load(sessionId: String, impactId: String): ImpactNote
    suspend fun save(sessionId: String, impactId: String, note: ImpactNote)
}

@Composable
internal expect fun rememberImpactNoteStore(): ImpactNoteStore

internal fun noteKey(sessionId: String, impactId: String): String =
    "impact.v1." + Base64.UrlSafe.encode(sessionId.encodeToByteArray()) + "." +
        Base64.UrlSafe.encode(impactId.encodeToByteArray())

internal fun ImpactNote.encode(): String = listOf("1", feeling?.name.orEmpty(),
    diagnosedByProfessional.toString(), Base64.Default.encode(text.encodeToByteArray())).joinToString("\n")

internal fun decodeNote(value: String?): ImpactNote = runCatching {
    val parts = value?.split('\n', limit = 4) ?: return ImpactNote()
    require(parts.size == 4 && parts[0] == "1")
    ImpactNote(Base64.Default.decode(parts[3]).decodeToString(),
        parts[1].takeIf { it.isNotEmpty() }?.let(Feeling::valueOf), parts[2].toBooleanStrict())
}.getOrDefault(ImpactNote())
