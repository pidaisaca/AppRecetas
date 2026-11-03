package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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
