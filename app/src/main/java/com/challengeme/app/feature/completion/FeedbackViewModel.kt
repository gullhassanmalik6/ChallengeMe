package com.challengeme.app.feature.completion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.ARG_ASSIGNMENT_ID
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class FeedbackUiState(
    val enjoyment: Int = 4,
    val difficulty: Int = 3,
    val reflection: String = "",
    val xpAwarded: Int? = null,
    val isBusy: Boolean = false,
)

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val challengeRepository: ChallengeRepository,
) : ViewModel() {

    private val assignmentId: String = checkNotNull(savedStateHandle[ARG_ASSIGNMENT_ID])

    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            when (val result = challengeRepository.getAssignment(assignmentId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(xpAwarded = result.data.first.xpAwarded) }
                }
                is Result.Error -> Unit
            }
        }
    }

    fun onEnjoymentChanged(value: Int) {
        _uiState.update { it.copy(enjoyment = value) }
    }

    fun onDifficultyChanged(value: Int) {
        _uiState.update { it.copy(difficulty = value) }
    }

    fun onReflectionChanged(value: String) {
        _uiState.update { it.copy(reflection = value) }
    }

    fun submit() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isBusy = true) }
            val result = challengeRepository.submitFeedback(
                ChallengeFeedback(
                    assignmentId = assignmentId,
                    enjoymentRating = state.enjoyment,
                    difficultyRating = state.difficulty,
                    reflection = state.reflection.ifBlank { null },
                    createdAtEpochMs = Instant.now().toEpochMilli(),
                ),
            )
            when (result) {
                is Result.Success -> {
                    _events.emit(UiEvent.Message(R.string.message_feedback_saved))
                    _events.emit(UiEvent.Navigate(R.id.homeFragment, clearBackStack = true))
                }
                is Result.Error -> _events.emit(UiEvent.Message(R.string.error_generic))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun skip() {
        viewModelScope.launch {
            _events.emit(UiEvent.Navigate(R.id.homeFragment, clearBackStack = true))
        }
    }
}
