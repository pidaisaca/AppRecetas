package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(tableName = "favoritos", primaryKeys = ["id_user", "id_receta"])
data class FavoriteEntity(
    @ColumnInfo(name = "id_user")
    val idUser: Int,
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "fecha_guardado")
    val fechaGuardado: Long
)
