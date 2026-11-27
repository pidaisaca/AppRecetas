package com.example.recetas.data

import android.content.Context
import com.example.recetas.data.local.AppDatabase
import com.example.recetas.data.local.entities.FavoriteEntity
import com.example.recetas.data.local.entities.RecipeEntity
import com.example.recetas.data.local.entities.UserEntity
import com.example.recetas.data.local.entities.UserLogEntity
import com.example.recetas.model.Category
import com.example.recetas.model.Complexity
import com.example.recetas.model.Ingredient
import com.example.recetas.model.Recipe
import com.example.recetas.model.Rol
import com.example.recetas.model.Steps
import com.example.recetas.model.User
import com.example.recetas.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecipeRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val recipeDao = db.recipeDao()
    private val userDao = db.userDao()
    private val categoryDao = db.categoryDao()
    private val ingredientDao = db.ingredientDao()
    private val stepDao = db.stepDao()
    private val favoriteDao = db.favoriteDao()

    // ==========================================
    // RECETAS (REACTIVAS CON FLOW)
    // ==========================================

    fun getGuestRecipes(): Flow<List<Recipe>> {
        return recipeDao.getGuestRecipes().map { list -> list.map { it.toDomainModel() } }
    }

    fun getAllRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAllRecipes().map { list -> list.map { it.toDomainModel() } }
    }

    suspend fun getRecipeById(recipeId: Int): Recipe? {
        return recipeDao.getRecipeById(recipeId)?.toDomainModel()
    }

    fun searchRecipes(
        query: String,
        isGuestOnly: Boolean = false,
        maxTime: Int = 0,
        difficulty: String = ""
    ): Flow<List<Recipe>> {
        return recipeDao.searchRecipes("%$query%", isGuestOnly, maxTime, difficulty).map { list -> list.map { it.toDomainModel() } }
    }

    fun getRecipesByCategory(categoryId: Int, isGuestOnly: Boolean = false): Flow<List<Recipe>> {
        return recipeDao.getRecipesByCategory(categoryId, isGuestOnly).map { list -> list.map { it.toDomainModel() } }
    }

    // ==========================================
    // PASOS, INGREDIENTES Y CATEGORÍAS
    // ==========================================

    suspend fun getRecipeSteps(recipeId: Int): List<Steps> {
        return stepDao.getStepsForRecipe(recipeId).map {
            Steps(
                id = it.id,
                recipeId = it.idReceta,
                stepNumber = it.numeroPaso,
                name = it.nombre,
                description = it.descripcion,
                gifUrl = it.gifUrl
            )
        }
    }

    fun getCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { Category(id = it.id, name = it.nombre, imageResId = it.imagenResId) }
        }
    }

    suspend fun getRecipeIngredients(recipeId: Int): List<Pair<Ingredient, String>> {
        return ingredientDao.getIngredientsForRecipe(recipeId).map {
            Pair(
                Ingredient(id = it.ingredient.id, nombre = it.ingredient.nombre, img = it.ingredient.img),
                it.cantidad
            )
        }
    }

    // ==========================================
    // USUARIOS, LOGIN Y BLOQUEOS
    // ==========================================

    suspend fun loginUser(email: String, password: String): Result<User> {
        val userEntity = userDao.getUserByEmail(email)
            ?: return Result.failure(Exception("Usuario no encontrado"))

        val currentTime = System.currentTimeMillis()

        // Verificación de bloqueo por tiempo
        if (userEntity.unblockTime > currentTime) {
            val remainingMinutes = ((userEntity.unblockTime - currentTime) / 1000 / 60) + 1
            return Result.failure(Exception("Usuario bloqueado por intentos fallidos. Intenta de nuevo en $remainingMinutes minuto(s)."))
        }

        // Verificación de contraseña hasheada
        val inputPasswordHash = SecurityUtils.hashPassword(password)
        if (userEntity.password != inputPasswordHash) {
            val newAttempts = userEntity.loginAttempts + 1
            var unblockTime = 0L

            if (newAttempts >= 3) {
                unblockTime = currentTime + (5 * 60 * 1000) // Bloqueo de 5 minutos
            }

            val updatedUser = userEntity.copy(loginAttempts = newAttempts, unblockTime = unblockTime)
            userDao.updateUser(updatedUser)

            return if (newAttempts >= 3) {
                Result.failure(Exception("Has superado el límite de 3 intentos fallidos. Cuenta bloqueada por 5 minutos."))
            } else {
                Result.failure(Exception("Contraseña incorrecta. Llevas $newAttempts de 3 intentos."))
            }
        }

        // Login correcto: resetear intentos y registrar log
        val resetUser = userEntity.copy(loginAttempts = 0, unblockTime = 0L)
        userDao.updateUser(resetUser)
        userDao.insertLog(UserLogEntity(idUser = userEntity.id, loginTime = System.currentTimeMillis()))

        return Result.success(resetUser.toDomainModel())
    }

    suspend fun registerUser(name: String, email: String, password: String, roleId: Int = 2): Result<User> {
        val hashedPassword = SecurityUtils.hashPassword(password)
        val newUser = UserEntity(
            nombre = name,
            email = email,
            password = hashedPassword,
            rolId = roleId,
            loginAttempts = 0,
            unblockTime = 0L
        )

        return try {
            val id = userDao.insertUser(newUser)
            Result.success(User(id.toInt(), name, email, roleId, 0, 0L))
        } catch (e: Exception) {
            Result.failure(Exception("El correo ya está registrado"))
        }
    }

    // ==========================================
    // FAVORITOS
    // ==========================================

    suspend fun toggleFavorite(userId: Int, recipeId: Int): Boolean {
        val isFav = isFavorite(userId, recipeId)

        return if (isFav) {
            favoriteDao.deleteFavorite(userId, recipeId)
            false
        } else {
            favoriteDao.insertFavorite(
                FavoriteEntity(
                    idUser = userId,
                    idReceta = recipeId,
                    fechaGuardado = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun isFavorite(userId: Int, recipeId: Int): Boolean {
        return favoriteDao.getFavorite(userId, recipeId) != null
    }

    fun getFavoriteRecipes(userId: Int): Flow<List<Recipe>> {
        return favoriteDao.getFavoriteRecipes(userId).map { list -> list.map { it.toDomainModel() } }
    }

    // ==========================================
    // LIMITES Y ROLES
    // ==========================================

    suspend fun getUserCreatedRecipeCount(userId: Int): Int {
        return recipeDao.getUserCreatedRecipeCount(userId)
    }

    suspend fun getUserRoleName(roleId: Int): String {
        return userDao.getRoleName(roleId) ?: Rol.USUARIO_NORMAL
    }

    suspend fun canUserCreateRecipe(userId: Int, roleId: Int): Boolean {
        val roleName = getUserRoleName(roleId)
        if (roleName == Rol.ADMIN || roleName == Rol.USUARIO_PREMIUM) {
            return true
        }
        return getUserCreatedRecipeCount(userId) < 5
    }

    // ==========================================
    // MAPPERS
    // ==========================================

    private fun RecipeEntity.toDomainModel(): Recipe {
        val difficulty = try {
            Complexity.valueOf(dificultad)
        } catch (e: Exception) {
            Complexity.Facil
        }

        return Recipe(
            id = id,
            name = nombre,
            timeMinutes = tiempo,
            difficulty = difficulty,
            imageUrl = imagenUrl,
            imageResId = imagenResId,
            videoUrl = videoUrl,
            isGuestAllowed = esParaInvitado,
            createdByUserId = idUsuarioCreador,
            servings = raciones,
            isSeason = esDeTemporada,
            isChoiceOfWeek = esEleccionSemana
        )
    }

    private fun UserEntity.toDomainModel(): User {
        return User(
            id = id,
            name = nombre,
            email = email,
            rolId = rolId,
            loginAttempts = loginAttempts,
            unblockTime = unblockTime
        )
    }
}
