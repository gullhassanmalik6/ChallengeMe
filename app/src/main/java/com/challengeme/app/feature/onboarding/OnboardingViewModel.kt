package com.challengeme.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.notifications.NotificationScheduler
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.ActivityType
import com.challengeme.app.domain.model.AgeGroup
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.UserPreferences
import com.challengeme.app.domain.repository.AuthRepository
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

data class OnboardingUiState(
    val displayName: String = "",
    val ageGroup: AgeGroup? = null,
    val interests: Set<String> = emptySet(),
    val preferredDifficulty: DifficultyPreference = DifficultyPreference.EASY,
    val availableDailyMinutes: Int = 15,
    val activityTypes: Set<ActivityType> = emptySet(),
    val notificationsEnabled: Boolean = true,
    val personalObjectives: Set<String> = emptySet(),
    val isSaving: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authRepository: AuthRepository,
    private val notificationScheduler: NotificationScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val prefs = userPreferencesRepository.preferences.first()
            val session = authRepository.session.first()
            _uiState.update {
                it.copy(
                    displayName = prefs.displayName.ifBlank { session?.displayName.orEmpty() },
                    ageGroup = prefs.ageGroup,
                    interests = prefs.interests,
                    preferredDifficulty = prefs.preferredDifficulty,
                    availableDailyMinutes = prefs.availableDailyMinutes,
                    activityTypes = prefs.activityTypes,
                    notificationsEnabled = prefs.notificationsEnabled,
                    personalObjectives = prefs.personalObjectives,
                )
            }
        }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update { it.copy(displayName = value) }
    }

    fun onAgeGroupSelected(ageGroup: AgeGroup?) {
        _uiState.update { it.copy(ageGroup = ageGroup) }
    }

    fun onInterestToggled(interestId: String, selected: Boolean) {
        _uiState.update { state ->
            val updated = state.interests.toMutableSet()
            if (selected) updated.add(interestId) else updated.remove(interestId)
            state.copy(interests = updated)
        }
    }

    fun onDifficultySelected(difficulty: DifficultyPreference) {
        _uiState.update { it.copy(preferredDifficulty = difficulty) }
    }

    fun onDailyMinutesSelected(minutes: Int) {
        _uiState.update { it.copy(availableDailyMinutes = minutes) }
    }

    fun onActivityTypeToggled(type: ActivityType, selected: Boolean) {
        _uiState.update { state ->
            val updated = state.activityTypes.toMutableSet()
            if (selected) updated.add(type) else updated.remove(type)
            state.copy(activityTypes = updated)
        }
    }

    fun onNotificationsChanged(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onObjectiveToggled(objectiveId: String, selected: Boolean) {
        _uiState.update { state ->
            val updated = state.personalObjectives.toMutableSet()
            if (selected) updated.add(objectiveId) else updated.remove(objectiveId)
            state.copy(personalObjectives = updated)
        }
    }

    fun onSkipClicked() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            userPreferencesRepository.markOnboardingCompleted()
            val prefs = userPreferencesRepository.preferences.first()
            notificationScheduler.sync(prefs.notificationsEnabled)
            _events.emit(UiEvent.Navigate(R.id.homeFragment, clearBackStack = true))
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    fun onContinueClicked() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isSaving = true) }
            notificationScheduler.sync(state.notificationsEnabled)
            userPreferencesRepository.saveOnboarding(
                UserPreferences(
                    onboardingCompleted = true,
                    displayName = state.displayName.trim(),
                    ageGroup = state.ageGroup,
                    interests = state.interests,
                    preferredDifficulty = state.preferredDifficulty,
                    availableDailyMinutes = state.availableDailyMinutes,
                    activityTypes = state.activityTypes,
                    notificationsEnabled = state.notificationsEnabled,
                    personalObjectives = state.personalObjectives,
                ),
            )
            _events.emit(UiEvent.Navigate(R.id.homeFragment, clearBackStack = true))
            _uiState.update { it.copy(isSaving = false) }
        }
    }
}
