package com.challengeme.app.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.SavedChallengeItem
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.ChallengeRepository
import com.challengeme.app.domain.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedUiState(
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val items: List<SavedChallengeItem> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SavedViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val libraryRepository: LibraryRepository,
    private val challengeRepository: ChallengeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            authRepository.session
                .filterNotNull()
                .flatMapLatest { session ->
                    libraryRepository.observeSavedChallenges(session.userId)
                }
                .collect { items ->
                    _uiState.update { it.copy(isLoading = false, items = items) }
                }
        }
    }

    fun unsave(challengeId: String) {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            libraryRepository.unsaveChallenge(session.userId, challengeId)
        }
    }

    fun startSaved(challengeId: String) {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            _uiState.update { it.copy(isBusy = true) }
            when (
                val result = challengeRepository.assignFromDiscovery(session.userId, challengeId)
            ) {
                is Result.Success ->
                    _events.emit(UiEvent.NavigateToChallengeDetail(result.data.id))
                is Result.Error ->
                    _events.emit(UiEvent.Message(R.string.error_generic))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}
