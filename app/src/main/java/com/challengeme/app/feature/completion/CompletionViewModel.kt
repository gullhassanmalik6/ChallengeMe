package com.challengeme.app.feature.completion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.ARG_ASSIGNMENT_ID
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.CompletionMethod
import com.challengeme.app.domain.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompletionUiState(
    val isLoading: Boolean = true,
    val challenge: Challenge? = null,
    val note: String = "",
    val checkedSteps: Set<Int> = emptySet(),
    val remainingSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val isBusy: Boolean = false,
    val photoNoteVisible: Boolean = false,
)

@HiltViewModel
class CompletionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val challengeRepository: ChallengeRepository,
) : ViewModel() {

    private val assignmentId: String = checkNotNull(savedStateHandle[ARG_ASSIGNMENT_ID])

    private val _uiState = MutableStateFlow(CompletionUiState())
    val uiState: StateFlow<CompletionUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            when (val result = challengeRepository.getAssignment(assignmentId)) {
                is Result.Success -> {
                    val challenge = result.data.second
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            challenge = challenge,
                            remainingSeconds = if (challenge.completionMethod == CompletionMethod.TIMER) {
                                challenge.estimatedMinutes * 60
                            } else {
                                0
                            },
                            photoNoteVisible = challenge.completionMethod == CompletionMethod.PHOTO,
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(UiEvent.Message(R.string.error_challenge_not_found))
                }
            }
        }
    }

    fun onNoteChanged(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun onStepToggled(index: Int, checked: Boolean) {
        _uiState.update { state ->
            val updated = state.checkedSteps.toMutableSet()
            if (checked) updated.add(index) else updated.remove(index)
            state.copy(checkedSteps = updated)
        }
    }

    fun startTimer() {
        if (_uiState.value.timerRunning) return
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _uiState.update { it.copy(timerRunning = true) }
            while (isActive && _uiState.value.remainingSeconds > 0) {
                delay(1000)
                _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            _uiState.update { it.copy(timerRunning = false) }
        }
    }

    fun submitCompletion() {
        viewModelScope.launch {
            val state = _uiState.value
            val challenge = state.challenge ?: return@launch
            when (challenge.completionMethod) {
                CompletionMethod.TEXT -> if (state.note.isBlank()) {
                    _events.emit(UiEvent.Message(R.string.error_completion_note_required))
                    return@launch
                }
                CompletionMethod.CHECKLIST -> if (state.checkedSteps.size < challenge.checklistSteps.size) {
                    _events.emit(UiEvent.Message(R.string.error_checklist_incomplete))
                    return@launch
                }
                CompletionMethod.TIMER -> if (state.remainingSeconds > 0) {
                    _events.emit(UiEvent.Message(R.string.error_timer_incomplete))
                    return@launch
                }
                CompletionMethod.PHOTO -> {
                    // Photos stay in the user's camera app; only the optional note is stored.
                }
                CompletionMethod.SELF_CONFIRMATION -> Unit
            }

            _uiState.update { it.copy(isBusy = true) }
            when (
                val result = challengeRepository.complete(
                    assignmentId = assignmentId,
                    completionNote = state.note.ifBlank { null },
                )
            ) {
                is Result.Success -> {
                    _events.emit(UiEvent.NavigateToFeedback(assignmentId))
                }
                is Result.Error -> _events.emit(UiEvent.Message(R.string.error_invalid_challenge_state))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
