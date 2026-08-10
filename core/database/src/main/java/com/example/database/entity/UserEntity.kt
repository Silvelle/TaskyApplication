package com.example.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(
    tableName = "users"
)
class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val displayName: String,
    val avatarURL: String?,
)