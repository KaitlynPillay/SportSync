package com.example.sportsync.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey


@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val username: String,
    val password: String
)