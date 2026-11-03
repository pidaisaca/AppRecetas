package com.example.recetas.model

data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val rolId: Int,
    val loginAttempts: Int = 0,
    val unblockTime: Long = 0L
)
