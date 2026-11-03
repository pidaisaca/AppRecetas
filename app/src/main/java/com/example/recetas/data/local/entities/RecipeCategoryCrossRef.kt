package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(tableName = "receta_categoria_pivot", primaryKeys = ["id_receta", "id_categoria"])
data class RecipeCategoryCrossRef(
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "id_categoria")
    val idCategoria: Int
)
