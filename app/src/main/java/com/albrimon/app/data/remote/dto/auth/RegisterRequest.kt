package com.albrimon.app.data.remote.dto.auth

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo de POST /auth/register: datos de la cuenta y código de vínculo opcional.
 */
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val linkCode: String? = null
)
