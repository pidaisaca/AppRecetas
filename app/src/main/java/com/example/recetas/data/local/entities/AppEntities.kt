package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "roles")
data class RolEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String
)

@Entity(
    tableName = "usuarios",
    foreignKeys = [
        ForeignKey(
            entity = RolEntity::class,
            parentColumns = ["id"],
            childColumns = ["rol_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val password: String,
    @ColumnInfo(name = "rol_id")
    val rolId: Int,
    @ColumnInfo(name = "login_attempts")
    val loginAttempts: Int = 0,
    @ColumnInfo(name = "unblock_time")
    val unblockTime: Long = 0L
)

@Entity(tableName = "recetas")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val tiempo: Int,
    val dificultad: String,
    @ColumnInfo(name = "imagen_url")
    val imagenUrl: String? = null,
    @ColumnInfo(name = "video_url")
    val videoUrl: String? = null,
    @ColumnInfo(name = "es_para_invitado")
    val esParaInvitado: Boolean = true,
    @ColumnInfo(name = "id_usuario_creador")
    val idUsuarioCreador: Int? = null
)

@Entity(tableName = "ingredientes")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val img: String? = null
)

@Entity(tableName = "categorias")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String
)

@Entity(
    tableName = "pasos_receta",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["id_receta"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class StepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "numero_paso")
    val numeroPaso: Int,
    val nombre: String,
    val descripcion: String,
    @ColumnInfo(name = "gif_url")
    val gifUrl: String? = null
)

@Entity(tableName = "favoritos", primaryKeys = ["id_user", "id_receta"])
data class FavoriteEntity(
    @ColumnInfo(name = "id_user")
    val idUser: Int,
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "fecha_guardado")
    val fechaGuardado: Long
)

@Entity(tableName = "receta_categoria_pivot", primaryKeys = ["id_receta", "id_categoria"])
data class RecipeCategoryCrossRef(
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "id_categoria")
    val idCategoria: Int
)

@Entity(tableName = "receta_ingrediente_pivot", primaryKeys = ["id_receta", "id_ingrediente"])
data class RecipeIngredientCrossRef(
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "id_ingrediente")
    val idIngrediente: Int,
    val cantidad: String
)

@Entity(tableName = "logs_usuario")
data class UserLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "id_user")
    val idUser: Int,
    @ColumnInfo(name = "login_time")
    val loginTime: Long,
    @ColumnInfo(name = "logout_time")
    val logoutTime: Long? = null
)
