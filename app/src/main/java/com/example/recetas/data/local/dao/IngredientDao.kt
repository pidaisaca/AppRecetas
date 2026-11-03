package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.IngredientEntity

data class IngredientWithQuantity(
    @Embedded val ingredient: IngredientEntity,
    val cantidad: String
)

@Dao
interface IngredientDao {

    @Query("""
        SELECT i.*, ri.cantidad FROM ingredientes i
        INNER JOIN receta_ingrediente_pivot ri ON i.id = ri.id_ingrediente
        WHERE ri.id_receta = :recipeId
    """)
    suspend fun getIngredientsForRecipe(recipeId: Int): List<IngredientWithQuantity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long
}
