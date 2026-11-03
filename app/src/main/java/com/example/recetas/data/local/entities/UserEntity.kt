package com.example.recetas.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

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
