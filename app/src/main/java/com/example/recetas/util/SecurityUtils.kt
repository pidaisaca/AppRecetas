package com.example.recetas.util

import java.security.MessageDigest

object SecurityUtils {

    /**
     * Hashea una contraseña recibida en texto plano utilizando el algoritmo SHA-256.
     * Retorna la representación hexadecimal del hash.
     */
    fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
