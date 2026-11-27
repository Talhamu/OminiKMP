package com.fitfat.user.features.session.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.service.SessionDetailService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job

internal class SessionPresentation(val detail: SessionDetail) {
    val newest = detail.impacts.asReversed().sortedByDescending { it.offsetSeconds }
    val byId = newest.associateBy { it.id }
    val bySeverity = newest.asReversed().groupBy { it.severity }
    val preview = newest.take(5)
    val counts = newest.groupingBy { it.severity }.eachCount()
    val topZone = newest.groupingBy { it.location }.eachCount().maxByOrNull { it.value }?.key
    val directions = newest.sortedByDescending { it.peakG }.mapNotNull { it.direction }
}

internal sealed interface DetailState {
    data object Loading : DetailState
    data object Missing : DetailState
    data object Error : DetailState
    data object Deleted : DetailState
    data class Ready(val data: SessionPresentation) : DetailState
}

@Stable
internal class SessionDetailViewModel(private val id: String, private val service: SessionDetailService) : ViewModel() {
    var state by mutableStateOf<DetailState>(DetailState.Loading)
        private set
    var deleting by mutableStateOf(false)
        private set
    var deleteFailed by mutableStateOf(false)
        private set

    private var request: Job? = null

    init { load() }

    fun load() {
        request?.cancel()
        state = DetailState.Loading
        request = viewModelScope.launch {
            state = try {
                withContext(Dispatchers.Default) {
                    service.detail(id)?.let { DetailState.Ready(SessionPresentation(it)) } ?: DetailState.Missing
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { DetailState.Error }
        }
    }

    fun delete() {
        if (deleting || state !is DetailState.Ready) return
        deleting = true
        deleteFailed = false
        viewModelScope.launch {
            try {
                service.delete(id)
                state = DetailState.Deleted
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { deleteFailed = true }
            finally { deleting = false }
        }
    }
}
