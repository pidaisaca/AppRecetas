package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.CategoryEntity
import com.example.recetas.data.local.entities.FavoriteEntity
import com.example.recetas.data.local.entities.IngredientEntity
import com.example.recetas.data.local.entities.RecipeCategoryCrossRef
import com.example.recetas.data.local.entities.RecipeEntity
import com.example.recetas.data.local.entities.RecipeIngredientCrossRef
import com.example.recetas.data.local.entities.StepEntity

data class IngredientWithQuantity(
    @Embedded val ingredient: IngredientEntity,
    val cantidad: String
)

@Dao
interface RecipeDao {

    // Recetas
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

    // Categorías
    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    // Ingredientes
    @Query("""
        SELECT i.*, ri.cantidad FROM ingredientes i
        INNER JOIN receta_ingrediente_pivot ri ON i.id = ri.id_ingrediente
        WHERE ri.id_receta = :recipeId
    """)
    suspend fun getIngredientsForRecipe(recipeId: Int): List<IngredientWithQuantity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    // Pasos
    @Query("SELECT * FROM pasos_receta WHERE id_receta = :recipeId ORDER BY numero_paso ASC")
    suspend fun getStepsForRecipe(recipeId: Int): List<StepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: StepEntity): Long

    // Favoritos
    @Query("SELECT * FROM favoritos WHERE id_user = :userId AND id_receta = :recipeId LIMIT 1")
    suspend fun getFavorite(userId: Int, recipeId: Int): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favoritos WHERE id_user = :userId AND id_receta = :recipeId")
    suspend fun deleteFavorite(userId: Int, recipeId: Int)

    @Query("""
        SELECT r.* FROM recetas r
        INNER JOIN favoritos f ON r.id = f.id_receta
        WHERE f.id_user = :userId
        ORDER BY f.fecha_guardado DESC
    """)
    suspend fun getFavoriteRecipes(userId: Int): List<RecipeEntity>
}
