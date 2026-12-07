package com.challengeme.app.feature.splash

import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.UserSession
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashRouteResolverTest {

    @Test
    fun noSession_routesToAuth() {
        assertEquals(SplashRoute.AUTH, SplashRouteResolver.resolve(null, false))
    }

    @Test
    fun sessionWithoutOnboarding_routesToOnboarding() {
        val session = UserSession("1", SessionType.GUEST)
        assertEquals(SplashRoute.ONBOARDING, SplashRouteResolver.resolve(session, false))
    }

    @Test
    fun sessionWithOnboarding_routesToHome() {
        val session = UserSession("1", SessionType.EMAIL, email = "a@b.com")
        assertEquals(SplashRoute.HOME, SplashRouteResolver.resolve(session, true))
    }
}
