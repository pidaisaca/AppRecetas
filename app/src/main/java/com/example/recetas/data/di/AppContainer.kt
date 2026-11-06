package com.example.recetas.data.di

import android.content.Context
import com.example.recetas.data.RecipeRepository
import com.example.recetas.data.local.AppDatabase

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val recipeRepository: RecipeRepository by lazy {
        RecipeRepository(database)
    }
}
