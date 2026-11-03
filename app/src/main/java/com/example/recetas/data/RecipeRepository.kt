package com.example.recetas.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.recetas.model.Category
import com.example.recetas.model.Complexity
import com.example.recetas.model.Ingredient
import com.example.recetas.model.Recipe
import com.example.recetas.model.Rol
import com.example.recetas.model.Steps
import com.example.recetas.model.User

class RecipeRepository(context: Context) {

    private val dbHelper = RecipeDbHelper(context)

    fun getGuestRecipes(): List<Recipe> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Recipe>()
        val cursor = db.query(
            RecipeDbHelper.TABLE_RECETAS,
            null,
            "${RecipeDbHelper.COLUMN_REC_ES_INVITADO} = 1",
            null,
            null,
            null,
            "${RecipeDbHelper.COLUMN_REC_ID} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecipe(it))
            }
        }
        return list
    }

    fun getAllRecipes(): List<Recipe> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Recipe>()
        val cursor = db.query(
            RecipeDbHelper.TABLE_RECETAS,
            null,
            null,
            null,
            null,
            null,
            "${RecipeDbHelper.COLUMN_REC_ID} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecipe(it))
            }
        }
        return list
    }

    fun getRecipeById(recipeId: Int): Recipe? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            RecipeDbHelper.TABLE_RECETAS,
            null,
            "${RecipeDbHelper.COLUMN_REC_ID} = ?",
            arrayOf(recipeId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToRecipe(it)
            }
        }
        return null
    }

    fun searchRecipes(query: String, isGuestOnly: Boolean = false): List<Recipe> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Recipe>()
        val selection = if (isGuestOnly) {
            "${RecipeDbHelper.COLUMN_REC_NOMBRE} LIKE ? AND ${RecipeDbHelper.COLUMN_REC_ES_INVITADO} = 1"
        } else {
            "${RecipeDbHelper.COLUMN_REC_NOMBRE} LIKE ?"
        }
        val selectionArgs = arrayOf("%$query%")

        val cursor = db.query(
            RecipeDbHelper.TABLE_RECETAS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "${RecipeDbHelper.COLUMN_REC_NOMBRE} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecipe(it))
            }
        }
        return list
    }

    fun getRecipesByCategory(categoryId: Int, isGuestOnly: Boolean = false): List<Recipe> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Recipe>()
        val query = """
            SELECT r.* FROM ${RecipeDbHelper.TABLE_RECETAS} r
            INNER JOIN ${RecipeDbHelper.TABLE_PIVOT_CAT_RECETA} cr ON r.${RecipeDbHelper.COLUMN_REC_ID} = cr.id_receta
            WHERE cr.id_categoria = ? ${if (isGuestOnly) "AND r.${RecipeDbHelper.COLUMN_REC_ES_INVITADO} = 1" else ""}
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(categoryId.toString()))
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecipe(it))
            }
        }
        return list
    }


    fun getRecipeSteps(recipeId: Int): List<Steps> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Steps>()
        val cursor = db.query(
            RecipeDbHelper.TABLE_PASOS,
            null,
            "${RecipeDbHelper.COLUMN_PASO_RECETA_ID} = ?",
            arrayOf(recipeId.toString()),
            null,
            null,
            "${RecipeDbHelper.COLUMN_PASO_NUMERO} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_ID))
                val recId = it.getInt(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_RECETA_ID))
                val stepNum = it.getInt(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_NUMERO))
                val name = it.getString(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_NOMBRE))
                val desc = it.getString(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_DESCRIPCION))
                val gif = it.getString(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_PASO_GIF))
                list.add(Steps(id, recId, stepNum, name, desc, gif))
            }
        }
        return list
    }

    fun getCategories(): List<Category> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Category>()
        val cursor = db.query(
            RecipeDbHelper.TABLE_CATEGORIAS,
            null,
            null,
            null,
            null,
            null,
            "${RecipeDbHelper.COLUMN_CAT_NOMBRE} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_CAT_ID))
                val name = it.getString(it.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_CAT_NOMBRE))
                list.add(Category(id, name))
            }
        }
        return list
    }

    fun getRecipeIngredients(recipeId: Int): List<Pair<Ingredient, String>> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Pair<Ingredient, String>>()
        val query = """
            SELECT i.${RecipeDbHelper.COLUMN_ING_ID}, i.${RecipeDbHelper.COLUMN_ING_NOMBRE}, i.${RecipeDbHelper.COLUMN_ING_IMG}, ri.cantidad
            FROM ${RecipeDbHelper.TABLE_INGREDIENTES} i
            INNER JOIN ${RecipeDbHelper.TABLE_PIVOT_RECETA_ING} ri ON i.${RecipeDbHelper.COLUMN_ING_ID} = ri.id_ingrediente
            WHERE ri.id_receta = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(recipeId.toString()))
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(0)
                val nombre = it.getString(1)
                val img = it.getString(2)
                val cantidad = it.getString(3)
                list.add(Pair(Ingredient(id, nombre, img), cantidad))
            }
        }
        return list
    }


    fun loginUser(email: String, password: String): Result<User> {
        val db = dbHelper.writableDatabase
        val cursor = db.query(
            RecipeDbHelper.TABLE_USUARIOS,
            null,
            "${RecipeDbHelper.COLUMN_USER_EMAIL} = ?",
            arrayOf(email),
            null,
            null,
            null
        )

        cursor.use {
            if (!it.moveToFirst()) {
                return Result.failure(Exception("Usuario no encontrado"))
            }

            val user = cursorToUser(it)
            val currentTime = System.currentTimeMillis()

            // Verificación de bloqueo por tiempo
            if (user.unblockTime > currentTime) {
                val remainingMinutes = ((user.unblockTime - currentTime) / 1000 / 60) + 1
                return Result.failure(Exception("Usuario bloqueado por intentos fallidos. Intenta de nuevo en $remainingMinutes minuto(s)."))
            }

            // Verificación de contraseña
            if (user.password != password) {
                val newAttempts = user.loginAttempts + 1
                var unblockTime = 0L

                val values = ContentValues()
                values.put(RecipeDbHelper.COLUMN_USER_LOGIN_ATTEMPTS, newAttempts)

                if (newAttempts >= 3) {
                    unblockTime = currentTime + (5 * 60 * 1000) // Bloqueo de 5 minutos
                    values.put(RecipeDbHelper.COLUMN_USER_UNBLOCK_TIME, unblockTime)
                }

                db.update(
                    RecipeDbHelper.TABLE_USUARIOS,
                    values,
                    "${RecipeDbHelper.COLUMN_USER_ID} = ?",
                    arrayOf(user.id.toString())
                )

                return if (newAttempts >= 3) {
                    Result.failure(Exception("Has superado el límite de 3 intentos fallidos. Cuenta bloqueada por 5 minutos."))
                } else {
                    Result.failure(Exception("Contraseña incorrecta. Llevas $newAttempts de 3 intentos."))
                }
            }

            // Login correcto: resetear intentos y registrar log
            val resetValues = ContentValues()
            resetValues.put(RecipeDbHelper.COLUMN_USER_LOGIN_ATTEMPTS, 0)
            resetValues.put(RecipeDbHelper.COLUMN_USER_UNBLOCK_TIME, 0)
            db.update(
                RecipeDbHelper.TABLE_USUARIOS,
                resetValues,
                "${RecipeDbHelper.COLUMN_USER_ID} = ?",
                arrayOf(user.id.toString())
            )

            recordLoginLog(user.id)
            return Result.success(user.copy(loginAttempts = 0, unblockTime = 0))
        }
    }

    fun registerUser(name: String, email: String, password: String, roleId: Int = 2): Result<User> {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(RecipeDbHelper.COLUMN_USER_NAME, name)
            put(RecipeDbHelper.COLUMN_USER_EMAIL, email)
            put(RecipeDbHelper.COLUMN_USER_PASSWORD, password)
            put(RecipeDbHelper.COLUMN_USER_ROLE_ID, roleId)
            put(RecipeDbHelper.COLUMN_USER_LOGIN_ATTEMPTS, 0)
            put(RecipeDbHelper.COLUMN_USER_UNBLOCK_TIME, 0)
        }

        return try {
            val id = db.insertOrThrow(RecipeDbHelper.TABLE_USUARIOS, null, values)
            Result.success(User(id.toInt(), name, email, password, roleId, 0, 0))
        } catch (e: Exception) {
            Result.failure(Exception("El correo ya está registrado"))
        }
    }

    private fun recordLoginLog(userId: Int) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(RecipeDbHelper.COLUMN_LOG_USER_ID, userId)
            put(RecipeDbHelper.COLUMN_LOG_LOGIN_TIME, System.currentTimeMillis())
        }
        db.insert(RecipeDbHelper.TABLE_LOGS, null, values)
    }


    fun toggleFavorite(userId: Int, recipeId: Int): Boolean {
        val db = dbHelper.writableDatabase
        val isFav = isFavorite(userId, recipeId)

        return if (isFav) {
            db.delete(
                RecipeDbHelper.TABLE_FAVORITOS,
                "${RecipeDbHelper.COLUMN_FAV_USER_ID} = ? AND ${RecipeDbHelper.COLUMN_FAV_RECETA_ID} = ?",
                arrayOf(userId.toString(), recipeId.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put(RecipeDbHelper.COLUMN_FAV_USER_ID, userId)
                put(RecipeDbHelper.COLUMN_FAV_RECETA_ID, recipeId)
                put(RecipeDbHelper.COLUMN_FAV_FECHA, System.currentTimeMillis())
            }
            db.insert(RecipeDbHelper.TABLE_FAVORITOS, null, values)
            true
        }
    }

    fun isFavorite(userId: Int, recipeId: Int): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            RecipeDbHelper.TABLE_FAVORITOS,
            null,
            "${RecipeDbHelper.COLUMN_FAV_USER_ID} = ? AND ${RecipeDbHelper.COLUMN_FAV_RECETA_ID} = ?",
            arrayOf(userId.toString(), recipeId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            return it.count > 0
        }
    }

    fun getFavoriteRecipes(userId: Int): List<Recipe> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Recipe>()
        val query = """
            SELECT r.* FROM ${RecipeDbHelper.TABLE_RECETAS} r
            INNER JOIN ${RecipeDbHelper.TABLE_FAVORITOS} f ON r.${RecipeDbHelper.COLUMN_REC_ID} = f.${RecipeDbHelper.COLUMN_FAV_RECETA_ID}
            WHERE f.${RecipeDbHelper.COLUMN_FAV_USER_ID} = ?
            ORDER BY f.${RecipeDbHelper.COLUMN_FAV_FECHA} DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToRecipe(it))
            }
        }
        return list
    }


    fun getUserCreatedRecipeCount(userId: Int): Int {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            RecipeDbHelper.TABLE_RECETAS,
            arrayOf("COUNT(*)"),
            "${RecipeDbHelper.COLUMN_REC_CREADOR_ID} = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getInt(0)
            }
        }
        return 0
    }

    fun getUserRoleName(roleId: Int): String {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            RecipeDbHelper.TABLE_ROLES,
            arrayOf(RecipeDbHelper.COLUMN_ROLE_NAME),
            "${RecipeDbHelper.COLUMN_ROLE_ID} = ?",
            arrayOf(roleId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getString(0)
            }
        }
        return Rol.USUARIO_NORMAL
    }

    fun canUserCreateRecipe(userId: Int, roleId: Int): Boolean {
        val roleName = getUserRoleName(roleId)
        if (roleName == Rol.ADMIN || roleName == Rol.USUARIO_PREMIUM) {
            return true
        }
        // Para usuario normal el límite es 5
        return getUserCreatedRecipeCount(userId) < 5
    }

    private fun cursorToRecipe(cursor: Cursor): Recipe {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_ID))
        val name = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_NOMBRE))
        val time = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_TIEMPO))
        val difficultyStr = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_DIFICULTAD))
        val img = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_IMG))
        val video = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_VIDEO))
        val isGuest = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_ES_INVITADO)) == 1
        val creatorIdIndex = cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_REC_CREADOR_ID)
        val creatorId = if (cursor.isNull(creatorIdIndex)) null else cursor.getInt(creatorIdIndex)

        val difficulty = try {
            Complexity.valueOf(difficultyStr)
        } catch (e: Exception) {
            Complexity.Facil
        }

        return Recipe(id, name, time, difficulty, img, video, isGuest, creatorId)
    }

    private fun cursorToUser(cursor: Cursor): User {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_ID))
        val name = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_NAME))
        val email = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_EMAIL))
        val pass = cursor.getString(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_PASSWORD))
        val roleId = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_ROLE_ID))
        val attempts = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_LOGIN_ATTEMPTS))
        val unblockTime = cursor.getLong(cursor.getColumnIndexOrThrow(RecipeDbHelper.COLUMN_USER_UNBLOCK_TIME))

        return User(id, name, email, pass, roleId, attempts, unblockTime)
    }
}
