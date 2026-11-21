package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val tiempo: Int,
    val dificultad: String,
    @ColumnInfo(name = "imagen_url")
    val imagenUrl: String? = null,
    @ColumnInfo(name = "imagen_res_id")
    val imagenResId: Int? = null,
    @ColumnInfo(name = "video_url")
    val videoUrl: String? = null,
    @ColumnInfo(name = "es_para_invitado")
    val esParaInvitado: Boolean = true,
    @ColumnInfo(name = "id_usuario_creador")
    val idUsuarioCreador: Int? = null,
    val raciones: Int = 2,
    @ColumnInfo(name = "es_de_temporada")
    val esDeTemporada: Boolean = false,
    @ColumnInfo(name = "es_eleccion_semana")
    val esEleccionSemana: Boolean = false
)
