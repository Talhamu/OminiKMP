package com.fitfat.user.features.impact.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitfat.user.features.impact.model.*
import com.fitfat.user.features.impact.service.ImpactDetailService
import kotlinx.coroutines.*

internal sealed interface ImpactState {
    data object Loading : ImpactState
    data object Missing : ImpactState
    data object Failed : ImpactState
    data class Ready(val detail: ImpactDetail, val spike: SpikeSeries) : ImpactState
}

@Stable
internal class ImpactDetailViewModel(
    private val sessionId: String,
    private val impactId: String,
    private val service: ImpactDetailService,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    var state by mutableStateOf<ImpactState>(ImpactState.Loading)
        private set
    var draft by mutableStateOf(ImpactNote())
        private set
    private var baseline by mutableStateOf(ImpactNote())
    var saving by mutableStateOf(false)
        private set
    var saveFailed by mutableStateOf(false)
        private set
    var saved by mutableStateOf(false)
        private set
    val dirty: Boolean get() = draft != baseline
    private var request: Job? = null

    init { load() }

    fun load() {
        if (saving) return
        request?.cancel()
        request = viewModelScope.launch {
            state = ImpactState.Loading
            try {
                val result = withContext(worker) {
                    val detail = service.detail(sessionId, impactId) ?: return@withContext null
                    Triple(detail, SpikeSeries.prepare(detail.samples), service.note(sessionId, impactId))
                }
                if (result == null) state = ImpactState.Missing else {
                    baseline = result.third
                    draft = result.third
                    state = ImpactState.Ready(result.first, result.second)
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { state = ImpactState.Failed }
        }
    }

    fun edit(text: String) = update(draft.copy(text = text))
    fun diagnose(value: Boolean) = update(draft.copy(diagnosedByProfessional = value))
    fun feel(feeling: Feeling, label: String, previousLabel: String?) {
        val selected = feeling.takeUnless { it == draft.feeling }
        val text = if (draft.text.isBlank() || draft.text == previousLabel) {
            if (selected == null || selected == Feeling.Other) "" else label
        } else draft.text
        update(draft.copy(feeling = selected, text = text))
    }
    private fun update(note: ImpactNote) {
        draft = note
        saveFailed = false
        saved = false
    }

    fun save() {
        if (!dirty || saving || state !is ImpactState.Ready) return
        val snapshot = draft
        saving = true
        saveFailed = false
        saved = false
        viewModelScope.launch {
            try {
                withContext(worker) { service.saveNote(sessionId, impactId, snapshot) }
                // An edit made while saving remains dirty and can be saved next.
                baseline = snapshot
                saved = draft == snapshot
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { saveFailed = true }
            finally { saving = false }
        }
    }
}
