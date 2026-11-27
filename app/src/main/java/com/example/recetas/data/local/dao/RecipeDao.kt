package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.RecipeCategoryCrossRef
import com.example.recetas.data.local.entities.RecipeEntity
import com.example.recetas.data.local.entities.RecipeIngredientCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recetas WHERE es_para_invitado = 1 ORDER BY id DESC")
    fun getGuestRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recetas ORDER BY id DESC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recetas WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Int): RecipeEntity?

    @Query("""
        SELECT DISTINCT r.* FROM recetas r
        LEFT JOIN receta_ingrediente_pivot ri ON r.id = ri.id_receta
        LEFT JOIN ingredientes i ON ri.id_ingrediente = i.id
        WHERE (r.nombre LIKE :query OR i.nombre LIKE :query)
        AND (:isGuestOnly = 0 OR r.es_para_invitado = 1)
        AND (:maxTime <= 0 OR r.tiempo <= :maxTime)
        AND (:difficulty = '' OR r.dificultad = :difficulty)
        ORDER BY r.nombre ASC
    """)
    fun searchRecipes(
        query: String,
        isGuestOnly: Boolean,
        maxTime: Int = 0,
        difficulty: String = ""
    ): Flow<List<RecipeEntity>>

    @Query("""
        SELECT r.* FROM recetas r
        INNER JOIN receta_categoria_pivot cr ON r.id = cr.id_receta
        WHERE cr.id_categoria = :categoryId AND (:isGuestOnly = 0 OR r.es_para_invitado = 1)
    """)
    fun getRecipesByCategory(categoryId: Int, isGuestOnly: Boolean): Flow<List<RecipeEntity>>

    @Query("SELECT COUNT(*) FROM recetas WHERE id_usuario_creador = :userId")
    suspend fun getUserCreatedRecipeCount(userId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeCategoryCrossRef(crossRef: RecipeCategoryCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredientCrossRef(crossRef: RecipeIngredientCrossRef)
}
