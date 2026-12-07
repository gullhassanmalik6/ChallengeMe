package com.challengeme.app.feature.challenges

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.AppError
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.ARG_ASSIGNMENT_ID
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeStatus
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

data class ChallengeDetailUiState(
    val isLoading: Boolean = true,
    val assignment: ChallengeAssignment? = null,
    val challenge: Challenge? = null,
    val replacementsRemaining: Int = 0,
    val isBusy: Boolean = false,
    val errorRes: Int? = null,
)

@HiltViewModel
class ChallengeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val challengeRepository: ChallengeRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val assignmentId: String = checkNotNull(savedStateHandle[ARG_ASSIGNMENT_ID])

    private val _uiState = MutableStateFlow(ChallengeDetailUiState())
    val uiState: StateFlow<ChallengeDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null) }
            when (val result = challengeRepository.getAssignment(assignmentId)) {
                is Result.Success -> {
                    val (assignment, challenge) = result.data
                    val daily = authRepository.session.first()?.userId?.let { userId ->
                        challengeRepository.observeDailyChallenge(userId).first()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            assignment = assignment,
                            challenge = challenge,
                            replacementsRemaining = daily?.replacementsRemaining ?: 0,
                        )
                    }
                }
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, errorRes = R.string.error_challenge_not_found)
                }
            }
        }
    }

    fun accept() = mutate { challengeRepository.accept(assignmentId) }

    fun start() = mutate { challengeRepository.start(assignmentId) }

    fun skipOrReplace() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val prefs = userPreferencesRepository.preferences.first()
            when (val result = challengeRepository.skipOrReplace(assignmentId, prefs)) {
                is Result.Success -> {
                    _events.emit(UiEvent.NavigateToChallengeDetail(result.data.assignment.id))
                }
                is Result.Error -> emitError(result.error)
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun abandon() = mutate { challengeRepository.abandon(assignmentId) }

    fun openCompletion() {
        viewModelScope.launch {
            _events.emit(UiEvent.NavigateToCompletion(assignmentId))
        }
    }

    fun saveChallenge() {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            val challengeId = _uiState.value.challenge?.id ?: return@launch
            challengeRepository.saveChallenge(session.userId, challengeId)
            _events.emit(UiEvent.Message(R.string.message_challenge_saved))
        }
    }

    private fun mutate(block: suspend () -> Result<ChallengeAssignment>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (val result = block()) {
                is Result.Success -> {
                    _uiState.update { it.copy(assignment = result.data, isBusy = false) }
                    refresh()
                }
                is Result.Error -> {
                    emitError(result.error)
                    _uiState.update { it.copy(isBusy = false) }
                }
            }
        }
    }

    private suspend fun emitError(error: AppError) {
        val res = when {
            error is AppError.Validation && error.message == "no_replacements_left" ->
                R.string.error_no_replacements
            error is AppError.Validation && error.message == "invalid_challenge_state" ->
                R.string.error_invalid_challenge_state
            else -> R.string.error_generic
        }
        _events.emit(UiEvent.Message(res))
    }
}
