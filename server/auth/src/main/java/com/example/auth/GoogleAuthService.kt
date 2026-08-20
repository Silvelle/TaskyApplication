package com.example.auth

import java.util.UUID

interface GoogleIdentityVerifier {
    suspend fun verify(
        idToken: String,
    ): VerifiedGoogleIdentity?
}
data class VerifiedGoogleIdentity(
    val subject: String,
    val displayName: String?,
    val email: String?,
    val emailVerified: Boolean,
    val avatarUrl: String?
)

interface AccessTokenService {
    fun issue(userId: UUID, sessionId: UUID): String
}
