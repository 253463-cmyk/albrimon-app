package com.albrimon.app.domain.model.auth

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Sesión de la persona que inició sesión: token, datos básicos y rol (DISENADOR o CLIENTE).
 */
data class Session(
    val token: String,
    val userId: String,
    val name: String,
    val email: String,
    val role: String
) {
    val isDesigner: Boolean get() = role == ROLE_DESIGNER

    companion object {
        const val ROLE_DESIGNER = "DISENADOR"
        const val ROLE_CLIENT = "CLIENTE"
    }
}
