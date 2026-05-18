package com.example.noteslist.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    val stackSpacing: StateFlow<Float> = repository.stackSpacing
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsRepository.DEFAULT_STACK_SPACING)

    val stackMaxVisible: StateFlow<Int> = repository.stackMaxVisible
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsRepository.DEFAULT_STACK_MAX_VISIBLE)

    fun setStackSpacing(dp: Float) {
        viewModelScope.launch { repository.setStackSpacing(dp) }
    }

    fun setStackMaxVisible(count: Int) {
        viewModelScope.launch { repository.setStackMaxVisible(count) }
    }
}
