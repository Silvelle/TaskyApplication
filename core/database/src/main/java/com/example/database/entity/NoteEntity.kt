package com.example.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "notes",
    primaryKeys = ["ownerId", "id"]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val ownerId: String,
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val plainText: String,
    val contentJson: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isPinned: Boolean,
    val isArchieved: Boolean,
    val color: String?,
    val tags: List<String> = emptyList()
)
