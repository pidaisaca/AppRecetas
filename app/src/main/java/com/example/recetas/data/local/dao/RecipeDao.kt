package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.RecipeCategoryCrossRef
import com.example.recetas.data.local.entities.RecipeEntity
import com.example.recetas.data.local.entities.RecipeIngredientCrossRef

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recetas WHERE es_para_invitado = 1 ORDER BY id DESC")
    suspend fun getGuestRecipes(): List<RecipeEntity>

    @Query("SELECT * FROM recetas ORDER BY id DESC")
    suspend fun getAllRecipes(): List<RecipeEntity>

    @Query("SELECT * FROM recetas WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Int): RecipeEntity?

    @Query("SELECT * FROM recetas WHERE nombre LIKE :query AND (:isGuestOnly = 0 OR es_para_invitado = 1) ORDER BY nombre ASC")
    suspend fun searchRecipes(query: String, isGuestOnly: Boolean): List<RecipeEntity>

    @Query("""
        SELECT r.* FROM recetas r
        INNER JOIN receta_categoria_pivot cr ON r.id = cr.id_receta
        WHERE cr.id_categoria = :categoryId AND (:isGuestOnly = 0 OR r.es_para_invitado = 1)
    """)
    suspend fun getRecipesByCategory(categoryId: Int, isGuestOnly: Boolean): List<RecipeEntity>

    @Query("SELECT COUNT(*) FROM recetas WHERE id_usuario_creador = :userId")
    suspend fun getUserCreatedRecipeCount(userId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeCategoryCrossRef(crossRef: RecipeCategoryCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredientCrossRef(crossRef: RecipeIngredientCrossRef)
}
