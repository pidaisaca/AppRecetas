package com.example.recetas.model

data class Rol(
    val id: Int,
    val name: String
) {
    companion object {
        const val ADMIN = "admin"
        const val USUARIO_NORMAL = "usuario_normal"
        const val USUARIO_PREMIUM = "usuario_premium"
    }
}
