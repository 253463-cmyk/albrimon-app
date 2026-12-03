package com.albrimon.app.presentation.auth.register

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Datos del formulario de registro, código de vínculo, carga y error.
 *
 * Estado de la pantalla de CREAR CUENTA.
 */
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    /** Código de vínculo opcional (se escribe o se escanea del QR que muestra el diseñador). */
    val linkCode: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
