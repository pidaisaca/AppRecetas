package com.example.recetas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.recetas.data.local.entities.RolEntity
import com.example.recetas.data.local.entities.UserEntity
import com.example.recetas.data.local.entities.UserLogEntity

@Dao
interface UserDao {

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM usuarios WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT nombre FROM roles WHERE id = :roleId LIMIT 1")
    suspend fun getRoleName(roleId: Int): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRole(role: RolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: UserLogEntity): Long
}
