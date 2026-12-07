package com.challengeme.app.feature.mystery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.ChallengeRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MysteryUiState(
    val selectedMinutes: Int = 15,
    val isBusy: Boolean = false,
)

@HiltViewModel
class MysteryViewModel @Inject constructor(
    private val challengeRepository: ChallengeRepository,
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MysteryUiState())
    val uiState: StateFlow<MysteryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onMinutesSelected(minutes: Int) {
        _uiState.update { it.copy(selectedMinutes = minutes) }
    }

    fun reveal() {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            _uiState.update { it.copy(isBusy = true) }
            when (
                val result = challengeRepository.revealMystery(
                    userId = session.userId,
                    availableMinutes = _uiState.value.selectedMinutes,
                    preferences = userPreferencesRepository.preferences.first(),
                )
            ) {
                is Result.Success -> {
                    _events.emit(UiEvent.NavigateToChallengeDetail(result.data.first.id))
                }
                is Result.Error -> _events.emit(UiEvent.Message(R.string.error_daily_challenge_unavailable))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}
