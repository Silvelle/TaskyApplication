package com.example.auth.dto

interface UserRepository {
    suspend fun findPassordHash(email: String): String?
}

data class PasswordHasher (
    val a: Int,
)

class AuthenticateUser(
    private val users: UserRepository,
    private val passwordHasher: PasswordHasher,
)