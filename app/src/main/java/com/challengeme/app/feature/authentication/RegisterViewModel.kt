package com.challengeme.app.feature.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.common.AppError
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

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onDisplayNameChanged(value: String) {
        _uiState.update { it.copy(displayName = value) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value) }
    }

    fun onRegisterClicked() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.password != state.confirmPassword) {
                _events.emit(UiEvent.Message(AppError.Validation("passwords_do_not_match").toAuthMessageRes()))
                return@launch
            }
            _uiState.update { it.copy(isLoading = true) }
            when (
                val result = authRepository.register(
                    email = state.email,
                    password = state.password,
                    displayName = state.displayName,
                )
            ) {
                is Result.Success -> {
                    val onboardingCompleted =
                        userPreferencesRepository.preferences.first().onboardingCompleted
                    val destination =
                        if (onboardingCompleted) R.id.homeFragment else R.id.onboardingFragment
                    _events.emit(UiEvent.Navigate(destination, clearBackStack = true))
                }
                is Result.Error -> _events.emit(UiEvent.Message(result.error.toAuthMessageRes()))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onEmailVerificationInfoClicked() {
        viewModelScope.launch {
            _events.emit(UiEvent.Message(R.string.message_email_verification_requires_backend))
        }
    }
}
