package com.example.recetas.model

import androidx.annotation.DrawableRes

data class Category(
    val id: Int = 0,
    val name: String,
    @param:DrawableRes val imageResId: Int? = null
)
