package com.example.recetas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.recetas.data.local.dao.CategoryDao
import com.example.recetas.data.local.dao.FavoriteDao
import com.example.recetas.data.local.dao.IngredientDao
import com.example.recetas.data.local.dao.RecipeDao
import com.example.recetas.data.local.dao.StepDao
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
    abstract fun categoryDao(): CategoryDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun stepDao(): StepDao
    abstract fun favoriteDao(): FavoriteDao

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
            val categoryDao = database.categoryDao()
            val ingredientDao = database.ingredientDao()
            val recipeDao = database.recipeDao()
            val stepDao = database.stepDao()

            // Roles
            userDao.insertRole(RolEntity(1, "admin"))
            userDao.insertRole(RolEntity(2, "usuario_normal"))
            userDao.insertRole(RolEntity(3, "usuario_premium"))

            // Usuarios por defecto
            userDao.insertUser(UserEntity(1, "Admin App", "admin@recetas.com", "1234", 1))
            userDao.insertUser(UserEntity(2, "Juan Normal", "juan@recetas.com", "1234", 2))
            userDao.insertUser(UserEntity(3, "María Premium", "maria@recetas.com", "1234", 3))

            // Categorías
            categoryDao.insertCategory(CategoryEntity(1, "Española"))
            categoryDao.insertCategory(CategoryEntity(2, "Italiana"))
            categoryDao.insertCategory(CategoryEntity(3, "Postres"))
            categoryDao.insertCategory(CategoryEntity(4, "Saludable"))

            // Ingredientes
            ingredientDao.insertIngredient(IngredientEntity(1, "Papas"))
            ingredientDao.insertIngredient(IngredientEntity(2, "Huevos"))
            ingredientDao.insertIngredient(IngredientEntity(3, "Cebolla"))
            ingredientDao.insertIngredient(IngredientEntity(4, "Pasta Spaghetti"))
            ingredientDao.insertIngredient(IngredientEntity(5, "Queso Parmesano"))
            ingredientDao.insertIngredient(IngredientEntity(6, "Queso Crema"))

            // Recetas
            recipeDao.insertRecipe(RecipeEntity(1, "Tortilla de Papas Tradicional", 30, "Facil", esParaInvitado = true))
            recipeDao.insertRecipe(RecipeEntity(2, "Spaghetti Carbonara Italiana", 20, "Media", esParaInvitado = true))
            recipeDao.insertRecipe(RecipeEntity(3, "Tarta de Queso La Viña", 45, "Media", esParaInvitado = false))

            // Pivote Receta-Categoría
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(1, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(2, 2))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(3, 3))

            // Pasos para Tortilla
            stepDao.insertStep(StepEntity(1, 1, 1, "Pelar y cortar", "Pelar las papas y picar la cebolla en láminas finas."))
            stepDao.insertStep(StepEntity(2, 1, 2, "Freír", "Freír a fuego lento las papas con la cebolla hasta que estén blandas."))
            stepDao.insertStep(StepEntity(3, 1, 3, "Mezclar y cuajar", "Batir los huevos, mezclar con las papas y cuajar en la sartén por ambos lados."))

            // Pivote Receta-Ingrediente
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 1, "1 kg"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 2, "6 unidades"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 3, "1 grande"))
        }
    }
}
