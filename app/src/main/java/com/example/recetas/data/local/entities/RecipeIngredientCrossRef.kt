package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(tableName = "receta_ingrediente_pivot", primaryKeys = ["id_receta", "id_ingrediente"])
data class RecipeIngredientCrossRef(
    @ColumnInfo(name = "id_receta")
    val idReceta: Int,
    @ColumnInfo(name = "id_ingrediente")
    val idIngrediente: Int,
    val cantidad: String
)
