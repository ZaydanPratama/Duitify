
package com.example.duitify.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class AccountEntity(
    @PrimaryKey
    val id: Int = 1,
    val name: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val currency: String,
    val createdAt: Long = System.currentTimeMillis()
)
