package com.challengeme.app.domain.model

data class UserSession(
    val userId: String,
    val type: SessionType,
    val email: String? = null,
    val displayName: String? = null,
)
