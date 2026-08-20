package com.example.auth

import java.time.Instant
import java.util.UUID

data class ExternalIdentityInput(
    val provider: String,
    val subject: String,
    val displayName: String?,
    val email: String?,
    val emailVerified: Boolean,
    val avatarUrl: String?,
)

data class StoredUser(
    val id: UUID,
    val displayName: String?,
    val email: String?,
    val avatarUrl: String?,
)

data class NewRefreshToken(
    val id: UUID,
    val hash: ByteArray,
    val expiresAt: Instant,
)

sealed interface RotationResult {
    data class Rotated(
        val userId: UUID,
        val sessionId: UUID,
        val newTokenId: UUID,
    ) : RotationResult

    data object Invalid : RotationResult

    data object ReuseDetected : RotationResult
}

interface AuthStore {
    suspend fun createGoogleChallenge(
        challengeId: UUID,
        nonceHash: ByteArray,
        expiresAt: Instant,
        now: Instant,
    )

    suspend fun consumeGoogleChallenge(
        challengeId: UUID,
        nonceHash: ByteArray,
        now: Instant,
    ): Boolean
    suspend fun findOrCreateUser(
        identity: ExternalIdentityInput,
        now: Instant,
    ): StoredUser

    suspend fun createSession(
        sessionId: UUID,
        userId: UUID,
        sessionExpiresAt: Instant,
        initialToken: NewRefreshToken,
        now: Instant,
    )

    suspend fun rotateRefreshToken(
        presentedTokenHash: ByteArray,
        replacement: NewRefreshToken,
        now: Instant,
    ): RotationResult

    suspend fun revokeSession(
        sessionId: UUID,
        now: Instant,
    )

}
