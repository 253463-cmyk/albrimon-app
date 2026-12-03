package com.albrimon.app.data.remote.dto.auth

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Usuario que devuelve la API (id, nombre, correo y rol).
 */
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val createdAt: String? = null
)
