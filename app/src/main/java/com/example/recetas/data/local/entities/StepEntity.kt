package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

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
