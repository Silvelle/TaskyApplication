package com.example.auth

import java.time.Clock

class AuthService (
    private val store: AuthStore,
    private val googleVerifier: GoogleIdentityVerifier,
    private val refreshTokens: RefreshTokenGenerator,
    private val accessTokens: AccessTokenService,
    private val clock: Clock,
) {
    suspend fun refresh(rawRefreshToken: String): AuthResult {

    }
}
