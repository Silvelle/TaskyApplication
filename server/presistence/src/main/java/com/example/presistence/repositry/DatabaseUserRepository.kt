package com.example.presistence.repositry

import com.example.auth.dto.UserRepository

class DatabaseUserRepository : UserRepository {
    override suspend fun findPassordHash(email: String): String? {
        TODO("Not yet implemented")
    }
}