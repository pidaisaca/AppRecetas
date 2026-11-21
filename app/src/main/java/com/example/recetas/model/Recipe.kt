package com.example.recetas.model

import androidx.annotation.DrawableRes

data class Recipe(
    val id: Int = 0,
    val name: String,
    val timeMinutes: Int,
    val difficulty: Complexity,
    val imageUrl: String? = null,
    @param:DrawableRes val imageResId: Int? = null,
    val videoUrl: String? = null,
    val isGuestAllowed: Boolean = true,
    val createdByUserId: Int? = null,
    val servings: Int = 2,
    val isSeason: Boolean = false,
    val isChoiceOfWeek: Boolean = false
)
