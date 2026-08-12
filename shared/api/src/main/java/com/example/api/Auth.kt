package com.example.api

import kotlinx.serialization.Serializable
import java.io.Serial

@Serializable
data class GoogleLoginRequest(
    val idToken: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: String,
    val displayName: String?,
    val email: String?,
    val avatarUrl: String?
)