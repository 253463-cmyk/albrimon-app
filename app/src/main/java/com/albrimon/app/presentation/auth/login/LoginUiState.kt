package com.albrimon.app.presentation.auth.login

import com.albrimon.app.presentation.auth.register.RegisterUiState

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Datos del formulario de inicio de sesión, carga y error.
 *
 * Estado de la pantalla de INICIAR SESIÓN. El registro tiene el suyo: RegisterUiState.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
