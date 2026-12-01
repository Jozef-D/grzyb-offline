package com.example.grzyb_offline.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzyb_offline.GrzybyApplication
import com.example.grzyb_offline.data.history.HistoryRepository
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Recognition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class HistoryFilter { ALL, ONLINE, OFFLINE }

data class HistoryUiState(
    val all: List<Recognition> = emptyList(),
    val filter: HistoryFilter = HistoryFilter.ALL,
) {
    val onlineCount: Int get() = all.count { it.model == ModelSource.SERVER }
    val offlineCount: Int get() = all.size - onlineCount
    val visible: List<Recognition>
        get() = when (filter) {
            HistoryFilter.ALL -> all
            HistoryFilter.ONLINE -> all.filter { it.model == ModelSource.SERVER }
            HistoryFilter.OFFLINE -> all.filter { it.model == ModelSource.LOCAL }
        }
}

class HistoryViewModel(repository: HistoryRepository) : ViewModel() {

    private val filter = MutableStateFlow(HistoryFilter.ALL)

    val state: StateFlow<HistoryUiState> = combine(repository.all, filter) { list, f -> HistoryUiState(list, f) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setFilter(f: HistoryFilter) {
        filter.value = f
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as GrzybyApplication).container
                HistoryViewModel(c.historyRepository)
            }
        }
    }
}
