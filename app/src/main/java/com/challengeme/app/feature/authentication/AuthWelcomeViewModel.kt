package com.challengeme.app.feature.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.UiEvent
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

data class AuthWelcomeUiState(
    val isLoading: Boolean = false,
)

@HiltViewModel
class AuthWelcomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthWelcomeUiState())
    val uiState: StateFlow<AuthWelcomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onLoginClicked() {
        viewModelScope.launch {
            _events.emit(UiEvent.Navigate(R.id.loginFragment))
        }
    }

    fun onRegisterClicked() {
        viewModelScope.launch {
            _events.emit(UiEvent.Navigate(R.id.registerFragment))
        }
    }

    fun onContinueAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = authRepository.continueAsGuest()) {
                is Result.Success -> navigateAfterAuth()
                is Result.Error -> _events.emit(UiEvent.Message(result.error.toAuthMessageRes()))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onGoogleSignInClicked() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = authRepository.signInWithGoogle()) {
                is Result.Success -> navigateAfterAuth()
                is Result.Error -> _events.emit(UiEvent.Message(result.error.toAuthMessageRes()))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun navigateAfterAuth() {
        val onboardingCompleted = userPreferencesRepository.preferences.first().onboardingCompleted
        val destination = if (onboardingCompleted) R.id.homeFragment else R.id.onboardingFragment
        _events.emit(UiEvent.Navigate(destination, clearBackStack = true))
    }
}
