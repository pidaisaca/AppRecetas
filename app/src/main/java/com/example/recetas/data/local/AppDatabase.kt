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
    version = 5,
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
                            if (database.recipeDao().getUserCreatedRecipeCount(0) == 0 &&
                                database.userDao().getUserByEmail("lucia@recetas.com") == null) {
                                seedDatabase(database)
                            }
                        } catch (e: Exception) {
                            seedDatabase(database)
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

            // Categorías con imágenes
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
            ingredientDao.insertIngredient(IngredientEntity(7, "Tomates frescos"))
            ingredientDao.insertIngredient(IngredientEntity(8, "Pechuga de Pollo"))
            ingredientDao.insertIngredient(IngredientEntity(9, "Arroz Arborio"))
            ingredientDao.insertIngredient(IngredientEntity(10, "Chocolate Negro"))
            ingredientDao.insertIngredient(IngredientEntity(11, "Tofu firme"))

            // 10 Recetas Variadas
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
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 6,
                    nombre = "Gazpacho andaluz fresquito",
                    tiempo = 15,
                    dificultad = "Facil",
                    imagenResId = R.drawable.cat_vegetal,
                    esParaInvitado = true,
                    raciones = 4,
                    esDeTemporada = true,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 7,
                    nombre = "Ensalada César con pollo crujiente",
                    tiempo = 20,
                    dificultad = "Facil",
                    imagenResId = R.drawable.cat_rapidas,
                    esParaInvitado = true,
                    raciones = 2,
                    esDeTemporada = false,
                    esEleccionSemana = true
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 8,
                    nombre = "Risotto de setas y parmesano",
                    tiempo = 30,
                    dificultad = "Media",
                    imagenResId = R.drawable.cat_pastas,
                    esParaInvitado = false,
                    raciones = 3,
                    esDeTemporada = false,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 9,
                    nombre = "Brownie de chocolate y nueces",
                    tiempo = 40,
                    dificultad = "Facil",
                    imagenResId = R.drawable.cat_dulces,
                    esParaInvitado = true,
                    raciones = 6,
                    esDeTemporada = false,
                    esEleccionSemana = false
                )
            )
            recipeDao.insertRecipe(
                RecipeEntity(
                    id = 10,
                    nombre = "Wok de verduras y tofu al teriyaki",
                    tiempo = 15,
                    dificultad = "Facil",
                    imagenResId = R.drawable.cat_vegetal,
                    esParaInvitado = true,
                    raciones = 2,
                    esDeTemporada = true,
                    esEleccionSemana = false
                )
            )

            // Pivotes Categorías
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(1, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(2, 3))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(3, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(4, 3))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(5, 4))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(6, 2))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(7, 1))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(8, 3))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(9, 4))
            recipeDao.insertRecipeCategoryCrossRef(RecipeCategoryCrossRef(10, 2))

            // Pasos Genéricos y Específicos Reutilizables
            // Receta 1: Salmón
            stepDao.insertStep(StepEntity(1, 1, 1, "Preparar ingredientes", "Lavar todas las verduras frescas con agua fría y escurrir bien."))
            stepDao.insertStep(StepEntity(2, 1, 2, "Marinar", "Marinar el salmón en jugo de limón y naranja por 15 min."))
            stepDao.insertStep(StepEntity(3, 1, 3, "Montar y emplatar", "Servir sobre base de quinoa, agregar aguacate y rodajas de pepino."))

            // Receta 2: Pasta calabaza
            stepDao.insertStep(StepEntity(4, 2, 1, "Preparar ingredientes", "Lavar la calabaza, pelarla y trocearla en dados uniformes."))
            stepDao.insertStep(StepEntity(5, 2, 2, "Asar verduras", "Hornear la calabaza con salvia y aceite de oliva a 200°C durante 25 min."))
            stepDao.insertStep(StepEntity(6, 2, 3, "Mezclar y servir", "Triturar con crema vegetal y mezclar con la pasta recién cocida."))

            // Receta 3: Tortilla
            stepDao.insertStep(StepEntity(7, 3, 1, "Preparar ingredientes", "Pelar las papas y la cebolla, lavarlas y cortarlas en láminas finas."))
            stepDao.insertStep(StepEntity(8, 3, 2, "Freír a fuego lento", "Pochar las papas con la cebolla en abundante aceite hasta que estén tiernas."))
            stepDao.insertStep(StepEntity(9, 3, 3, "Cuajar y servir", "Batir los huevos, mezclar con las papas y cuajar en la sartén por ambos lados."))

            // Receta 4: Spaghetti Carbonara
            stepDao.insertStep(StepEntity(10, 4, 1, "Preparar ingredientes", "Rallar el queso parmesano y batir las yemas de huevo en un bol."))
            stepDao.insertStep(StepEntity(11, 4, 2, "Cocinar pasta", "Hervir los spaghetti en abundante agua salada hasta que estén al dente."))
            stepDao.insertStep(StepEntity(12, 4, 3, "Mezclar y servir", "Mezclar la pasta caliente con las yemas y el queso fuera del fuego para crear una crema sedosa."))

            // Recetas 5 a 10 con Pasos Genéricos Reutilizados
            listOf(5, 6, 7, 8, 9, 10).forEachIndexed { index, recipeId ->
                val baseStepId = 13 + (index * 3)
                stepDao.insertStep(StepEntity(baseStepId, recipeId, 1, "Preparar ingredientes", "Lavar y trocear cuidadosamente todos los ingredientes de la receta."))
                stepDao.insertStep(StepEntity(baseStepId + 1, recipeId, 2, "Cocinar a fuego controlado", "Cocinar o integrar los elementos principales en la sartén, cazuela u horno según los tiempos indicados."))
                stepDao.insertStep(StepEntity(baseStepId + 2, recipeId, 3, "Montar y emplatar", "Decorar, sazonar al gusto y servir bien fresco o caliente."))
            }

            // Ingredientes por defecto
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 1, "300 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(1, 2, "1 unidad"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(2, 3, "500 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(2, 4, "250 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(3, 5, "1 kg"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(3, 6, "6 unidades"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(4, 4, "250 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(4, 6, "3 yemas"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(6, 7, "1 kg"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(7, 8, "200 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(8, 9, "300 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(9, 10, "200 g"))
            recipeDao.insertRecipeIngredientCrossRef(RecipeIngredientCrossRef(10, 11, "250 g"))
        }
    }
}
