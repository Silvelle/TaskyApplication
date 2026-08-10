package com.example.network.model

import kotlinx.serialization.Serializable

@Serializable
class NeteorkUser(
    val id: String,
    val displayName: String,
    val email: String,
    val avatarURL: String?,
)