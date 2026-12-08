package com.challengeme.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.notifications.NotificationScheduler
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.SyncStatus
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.LibraryRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSettingsUiState(
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val sessionLabelRes: Int = R.string.session_type_guest,
    val displayName: String = "",
    val difficulty: DifficultyPreference = DifficultyPreference.EASY,
    val availableDailyMinutes: Int = 15,
    val notificationsEnabled: Boolean = true,
    val syncStatus: SyncStatus = SyncStatus(),
    val exportContent: String? = null,
    val exportFileName: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val libraryRepository: LibraryRepository,
    private val notificationScheduler: NotificationScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSettingsUiState())
    val uiState: StateFlow<ProfileSettingsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                authRepository.session.filterNotNull(),
                userPreferencesRepository.preferences,
            ) { session, prefs ->
                session to prefs
            }.collect { (session, prefs) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionLabelRes = when (session.type) {
                            SessionType.EMAIL -> R.string.session_type_email
                            SessionType.GUEST -> R.string.session_type_guest
                        },
                        displayName = prefs.displayName.ifBlank {
                            session.displayName.orEmpty()
                        },
                        difficulty = prefs.preferredDifficulty,
                        availableDailyMinutes = prefs.availableDailyMinutes,
                        notificationsEnabled = prefs.notificationsEnabled,
                    )
                }
                notificationScheduler.sync(prefs.notificationsEnabled)
            }
        }

        viewModelScope.launch {
            authRepository.session
                .filterNotNull()
                .flatMapLatest { session -> libraryRepository.observeSyncStatus(session.userId) }
                .collect { status ->
                    _uiState.update { it.copy(syncStatus = status) }
                }
        }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update { it.copy(displayName = value) }
    }

    fun onDifficultySelected(difficulty: DifficultyPreference) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun onDailyMinutesSelected(minutes: Int) {
        _uiState.update { it.copy(availableDailyMinutes = minutes) }
    }

    fun onNotificationsChanged(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun saveSettings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val current = userPreferencesRepository.preferences.first()
            val state = _uiState.value
            val updated = current.copy(
                displayName = state.displayName.trim(),
                preferredDifficulty = state.difficulty,
                availableDailyMinutes = state.availableDailyMinutes,
                notificationsEnabled = state.notificationsEnabled,
                onboardingCompleted = true,
            )
            userPreferencesRepository.updatePreferences(updated)
            notificationScheduler.sync(updated.notificationsEnabled)
            _events.emit(UiEvent.Message(R.string.message_settings_saved))
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun requestSync() {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            _uiState.update { it.copy(isBusy = true) }
            when (val result = libraryRepository.requestSync(session.userId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(syncStatus = result.data) }
                    _events.emit(UiEvent.Message(R.string.message_sync_local_only))
                }
                is Result.Error -> _events.emit(UiEvent.Message(R.string.error_generic))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun exportData() {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            _uiState.update { it.copy(isBusy = true) }
            when (val result = libraryRepository.exportLocalData(session.userId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            exportContent = result.data.content,
                            exportFileName = result.data.fileName,
                        )
                    }
                    _events.emit(UiEvent.ShareText(result.data.fileName, result.data.content))
                }
                is Result.Error -> _events.emit(UiEvent.Message(R.string.error_generic))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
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
            notificationScheduler.sync(false)
            if (authRepository.deleteAccount() is Result.Success) {
                _events.emit(UiEvent.Navigate(R.id.authWelcomeFragment, clearBackStack = true))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}
