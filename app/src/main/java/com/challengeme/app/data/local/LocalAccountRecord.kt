package com.challengeme.app.data.local

data class LocalAccountRecord(
    val userId: String,
    val email: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
)
