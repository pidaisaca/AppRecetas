package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.StepEntity

@Dao
interface StepDao {

    @Query("SELECT * FROM pasos_receta WHERE id_receta = :recipeId ORDER BY numero_paso ASC")
    suspend fun getStepsForRecipe(recipeId: Int): List<StepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: StepEntity): Long
}
