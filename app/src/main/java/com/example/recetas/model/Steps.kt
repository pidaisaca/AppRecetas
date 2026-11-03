package com.example.recetas.model

data class Steps(
    val id: Int = 0,
    val recipeId: Int,
    val stepNumber: Int,
    val name: String,
    val description: String,
    val gifUrl: String? = null
)
