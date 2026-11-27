package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recetas.data.local.entities.FavoriteEntity
import com.example.recetas.data.local.entities.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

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
    fun getFavoriteRecipes(userId: Int): Flow<List<RecipeEntity>>
}
