package com.example.recetas.model

data class Recipe(
    val id: Int = 0,
    val name: String,
    val timeMinutes: Int,
    val difficulty: Complexity,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val isGuestAllowed: Boolean = true,
    val createdByUserId: Int? = null
)
