package com.albrimon.app.data.remote.dto.auth

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo de POST /auth/login: correo y contraseña.
 */
data class LoginRequest(val email: String, val password: String)
