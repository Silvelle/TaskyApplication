package com.example.network

import kotlinx.serialization.Serializable

@Serializable
data class NetworkNote(
    val id: String,
    val title: String,
    val plainText: String,
    val contentJson: String,
    val createdAt: Long,
    val isPinned: Boolean,
    val color: String?,
    val tags: List<String>,
    val version: Long,
    val deleted: Boolean
)