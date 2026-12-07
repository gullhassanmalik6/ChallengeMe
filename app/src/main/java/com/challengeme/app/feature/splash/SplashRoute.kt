package com.challengeme.app.feature.splash

import com.challengeme.app.domain.model.UserSession

enum class SplashRoute {
    AUTH,
    ONBOARDING,
    HOME,
}

object SplashRouteResolver {
    fun resolve(session: UserSession?, onboardingCompleted: Boolean): SplashRoute = when {
        session == null -> SplashRoute.AUTH
        !onboardingCompleted -> SplashRoute.ONBOARDING
        else -> SplashRoute.HOME
    }
}
