package com.albrimon.app.presentation.auth.common

/**
 * **Qué es:** Objeto de validación.
 * **Función principal:** Reglas de validación de nombre, correo y contraseña compartidas por inicio de sesión y registro.
 */
object AuthValidation {
    fun name(name: String): String? =
        if (name.isBlank()) "Ingresa tu nombre completo" else null

    fun email(email: String): String? =
        if (email.isBlank() || !email.contains("@")) "Ingresa un correo electrónico válido" else null

    fun password(password: String): String? =
        if (password.length < 6) "La contraseña debe tener al menos 6 caracteres" else null
}
