package com.example.recetas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.recetas.data.local.dao.RecipeDao
import com.example.recetas.data.local.dao.UserDao
import com.example.recetas.data.local.entities.CategoryEntity
import com.example.recetas.data.local.entities.FavoriteEntity
import com.example.recetas.data.local.entities.IngredientEntity
import com.example.recetas.data.local.entities.RecipeCategoryCrossRef
import com.example.recetas.data.local.entities.RecipeEntity
import com.example.recetas.data.local.entities.RecipeIngredientCrossRef
import com.example.recetas.data.local.entities.RolEntity
import com.example.recetas.data.local.entities.StepEntity
import com.example.recetas.data.local.entities.UserEntity
import com.example.recetas.data.local.entities.UserLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RolEntity::class,
        UserEntity::class,
        RecipeEntity::class,
        IngredientEntity::class,
        CategoryEntity::class,
        StepEntity::class,
        FavoriteEntity::class,
        RecipeCategoryCrossRef::class,
        RecipeIngredientCrossRef::class,
        UserLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recetas_room.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        private suspend fun seedDatabase(database: AppDatabase) {
            val userDao = database.userDao()
            val recipeDao = database.recipeDao()

            // Roles
            userDao.insertRole(RolEntity(1, "admin"))
            userDao.insertRole(RolEntity(2, "usuario_normal"))
            userDao.insertRole(RolEntity(3, "usuario_premium"))

            // Usuarios por defecto
            userDao.insertUser(UserEntity(1, "Admin App", "admin@recetas.com", "1234", 1))
            userDao.insertUser(UserEntity(2, "Juan Normal", "juan@recetas.com", "1234", 2))
            userDao.insertUser(UserEntity(3, "María Premium", "maria@recetas.com", "1234", 3))

            // Categorías
            recipeDao.insertCategory(CategoryEntity(1, "Española"))
            recipeDao.insertCategory(CategoryEntity(2, "Italiana"))
            recipeDao.insertCategory(CategoryEntity(3, "Postres"))
            recipeDao.insertCategory(CategoryEntity(4, "Saludable"))

            // Ingredientes
            recipeDao.insertIngredient(IngredientEntity(1, "Papas"))
            recipeDao.insertIngredient(IngredientEntity(2, "Huevos"))
            recipeDao.insertIngredient(IngredientEntity(3, "Cebolla"))
            recipeDao.insertIngredient(IngredientEntity(4, "Pasta Spaghetti"))
            recipeDao.insertIngredient(IngredientEntity(5, "Queso Parmesano"))
            recipeDao.insertIngredient(IngredientEntity(6, "Queso Crema"))

            // Recetas
            recipeDao.insertRecipe(RecipeEntity(1, "Tortilla de Papas Tradicional", 30, "Facil", esParaInvitado = true))
            recipeDao.insertRecipe(RecipeEntity(2, "Spaghetti Carbonara Italiana", 20, "Media", esParaInvitado = true))
            recipeDao.insertRecipe(RecipeEntity(3, "Tarta de Queso La Viña", 45, "Media", esParaInvitado = false))

            // Pivote Receta-Categoría
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(1, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(2, 2))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(3, 3))

            // Pasos para Tortilla
            recipeDao.insertStep(StepEntity(1, 1, 1, "Pelar y cortar", "Pelar las papas y picar la cebolla en láminas finas."))
            recipeDao.insertStep(StepEntity(2, 1, 2, "Freír", "Freír a fuego lento las papas con la cebolla hasta que estén blandas."))
            recipeDao.insertStep(StepEntity(3, 1, 3, "Mezclar y cuajar", "Batir los huevos, mezclar con las papas y cuajar en la sartén por ambos lados."))

            // Pivote Receta-Ingrediente
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 1, "1 kg"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 2, "6 unidades"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 3, "1 grande"))
        }
    }
}
