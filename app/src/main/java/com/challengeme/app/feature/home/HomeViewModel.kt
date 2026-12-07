package com.challengeme.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.DailyChallenge
import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.UserProgress
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.ChallengeRepository
import com.challengeme.app.domain.repository.ProgressRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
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

data class HomeUiState(
    val isLoading: Boolean = true,
    val welcomeName: String = "",
    val sessionLabelRes: Int = R.string.session_type_guest,
    val daily: DailyChallenge? = null,
    val progress: UserProgress? = null,
    val errorMessageRes: Int? = null,
    val isBusy: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val challengeRepository: ChallengeRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val progressRepository: ProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            progressRepository.ensureReady()
            val session = authRepository.session.filterNotNull().first()
            _uiState.update {
                it.copy(
                    welcomeName = session.displayName?.takeIf { name -> name.isNotBlank() }
                        ?: session.email.orEmpty(),
                    sessionLabelRes = when (session.type) {
                        SessionType.EMAIL -> R.string.session_type_email
                        SessionType.GUEST -> R.string.session_type_guest
                    },
                )
            }
            ensureDaily(session.userId)
        }

        viewModelScope.launch {
            authRepository.session
                .filterNotNull()
                .flatMapLatest { session ->
                    challengeRepository.observeDailyChallenge(session.userId)
                }
                .collect { daily ->
                    _uiState.update { it.copy(isLoading = false, daily = daily) }
                }
        }

        viewModelScope.launch {
            authRepository.session
                .filterNotNull()
                .flatMapLatest { session ->
                    progressRepository.observeProgress(session.userId)
                }
                .collect { progress ->
                    _uiState.update { it.copy(progress = progress) }
                }
        }
    }

    fun refreshDaily() {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            ensureDaily(session.userId)
        }
    }

    private suspend fun ensureDaily(userId: String) {
        _uiState.update { it.copy(isBusy = true, errorMessageRes = null) }
        when (
            val result = challengeRepository.ensureDailyChallenge(
                userId = userId,
                preferences = userPreferencesRepository.preferences.first(),
            )
        ) {
            is Result.Success -> _uiState.update {
                it.copy(daily = result.data, isLoading = false, isBusy = false)
            }
            is Result.Error -> _uiState.update {
                it.copy(
                    errorMessageRes = R.string.error_daily_challenge_unavailable,
                    isLoading = false,
                    isBusy = false,
                )
            }
        }
    }

    fun openDailyDetails() {
        val assignmentId = _uiState.value.daily?.assignment?.id ?: return
        viewModelScope.launch {
            _events.emit(UiEvent.NavigateToChallengeDetail(assignmentId))
        }
    }

    fun openDiscovery() {
        viewModelScope.launch { _events.emit(UiEvent.Navigate(R.id.discoveryFragment)) }
    }

    fun openMystery() {
        viewModelScope.launch { _events.emit(UiEvent.Navigate(R.id.mysteryFragment)) }
    }

    fun openStats() {
        viewModelScope.launch { _events.emit(UiEvent.Navigate(R.id.statsFragment)) }
    }

    fun openAchievements() {
        viewModelScope.launch { _events.emit(UiEvent.Navigate(R.id.achievementsFragment)) }
    }

    fun onLogoutClicked() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (authRepository.logout() is Result.Success) {
                _events.emit(UiEvent.Navigate(R.id.authWelcomeFragment, clearBackStack = true))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun onDeleteAccountClicked() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (authRepository.deleteAccount() is Result.Success) {
                _events.emit(UiEvent.Navigate(R.id.authWelcomeFragment, clearBackStack = true))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}
