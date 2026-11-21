package com.example.recetas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.recetas.R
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
import com.example.recetas.util.SecurityUtils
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
    version = 3,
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

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            if (database.userDao().getUserByEmail("lucia@recetas.com") == null) {
                                seedDatabase(database)
                            }
                        } catch (e: Exception) {
                            // Ignorar si las tablas aún no están creadas
                        }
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

            // Usuarios por defecto con contraseñas encriptadas
            val defaultPassHash = SecurityUtils.hashPassword("1234")
            userDao.insertUser(UserEntity(1, "Lucía Martín", "lucia@recetas.com", defaultPassHash, 3))
            userDao.insertUser(UserEntity(2, "Juan Normal", "juan@recetas.com", defaultPassHash, 2))
            userDao.insertUser(UserEntity(3, "María Premium", "maria@recetas.com", defaultPassHash, 3))

            // Categorías con imágenes para Figma "Explora por antojo"
            categoryDao.insertCategory(CategoryEntity(1, "Rápidas", R.drawable.cat_rapidas))
            categoryDao.insertCategory(CategoryEntity(2, "Vegetal", R.drawable.cat_vegetal))
            categoryDao.insertCategory(CategoryEntity(3, "Pastas", R.drawable.cat_pastas))
            categoryDao.insertCategory(CategoryEntity(4, "Dulces", R.drawable.cat_dulces))

            // Ingredientes
            ingredientDao.insertIngredient(IngredientEntity(1, "Salmón fresco"))
            ingredientDao.insertIngredient(IngredientEntity(2, "Aguacate y Pepino"))
            ingredientDao.insertIngredient(IngredientEntity(3, "Calabaza asada"))
            ingredientDao.insertIngredient(IngredientEntity(4, "Pasta Rigatoni"))
            ingredientDao.insertIngredient(IngredientEntity(5, "Papas"))
            ingredientDao.insertIngredient(IngredientEntity(6, "Huevos"))

            // Recetas de Figma
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 1,
                    nombre = "Bowl de salmón cítrico",
                    tiempo = 25,
                    dificultad = "Facil",
                    imagenResId = R.drawable.img_salmon_bowl,
                    esParaInvitado = true,
                    raciones = 2,
                    esDeTemporada = false,
                    esEleccionSemana = true
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 2,
                    nombre = "Pasta cremosa de calabaza",
                    tiempo = 35,
                    dificultad = "Facil",
                    imagenResId = R.drawable.img_pasta_calabaza,
                    esParaInvitado = true,
                    raciones = 4,
                    esDeTemporada = true,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 3,
                    nombre = "Tortilla de papas tradicional",
                    tiempo = 30,
                    dificultad = "Facil",
                    imagenResId = R.drawable.img_tortilla,
                    esParaInvitado = true,
                    raciones = 4,
                    esDeTemporada = false,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 4,
                    nombre = "Spaghetti Carbonara Italiana",
                    tiempo = 20,
                    dificultad = "Media",
                    imagenResId = R.drawable.img_carbonara,
                    esParaInvitado = true,
                    raciones = 2,
                    esDeTemporada = false,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 5,
                    nombre = "Tarta de queso La Viña",
                    tiempo = 45,
                    dificultad = "Media",
                    imagenResId = R.drawable.img_tarta_queso,
                    esParaInvitado = false,
                    raciones = 8,
                    esDeTemporada = false,
                    esEleccionSemana = false
                )
            )

            // Pivote Receta-Categoría
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(1, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(2, 3))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(3, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(4, 3))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(5, 4))

            // Pasos para Salmón
            stepDao.insertStep(StepEntity(1, 1, 1, "Marinar", "Marinar el salmón en jugo de limón y naranja por 15 min."))
            stepDao.insertStep(StepEntity(2, 1, 2, "Montar bowl", "Servir sobre base de quinoa, agregar aguacate y rodajas de pepino."))

            // Pasos para Pasta Calabaza
            stepDao.insertStep(StepEntity(3, 2, 1, "Asar calabaza", "Hornear la calabaza con salvia y aceite de oliva a 200°C."))
            stepDao.insertStep(StepEntity(4, 2, 2, "Triturar y mezclar", "Triturar con crema vegetal y mezclar con la pasta al dente."))
        }
    }
}
