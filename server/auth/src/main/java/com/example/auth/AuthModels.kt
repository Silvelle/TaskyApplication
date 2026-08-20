package com.example.auth

import java.util.UUID

data class GoogleChallenge (
    val id: UUID,
    val nonce: String,
)

data class AuthResult(
    val accessToken: String,
    val refreshToken: String,
    val expiresInSet: Long,
    val user: StoredUser,
)

class InvalidGoogleLoginException :
        RuntimeException("Google authentication failed")

class InvalidSessionException :
        RuntimeException("The session is invalid")
