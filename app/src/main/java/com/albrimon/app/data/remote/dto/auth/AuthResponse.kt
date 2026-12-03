package com.albrimon.app.data.remote.dto.auth

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Respuesta de inicio de sesión y registro: token JWT y usuario.
 */
data class AuthResponse(val token: String, val tokenType: String? = null, val user: UserDto)
