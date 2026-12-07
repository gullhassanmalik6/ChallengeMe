package com.challengeme.app.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.R
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DELAY_MS)
            val session = authRepository.session.first()
            val onboardingCompleted = userPreferencesRepository.preferences.first().onboardingCompleted
            val destination = when (SplashRouteResolver.resolve(session, onboardingCompleted)) {
                SplashRoute.AUTH -> R.id.authWelcomeFragment
                SplashRoute.ONBOARDING -> R.id.onboardingFragment
                SplashRoute.HOME -> R.id.homeFragment
            }
            _events.emit(UiEvent.Navigate(destination, clearBackStack = true))
        }
    }

    private companion object {
        const val SPLASH_DELAY_MS = 700L
    }
}
