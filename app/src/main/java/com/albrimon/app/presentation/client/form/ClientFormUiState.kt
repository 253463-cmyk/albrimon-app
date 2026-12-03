package com.albrimon.app.presentation.client.form

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Valores escritos en el formulario, guardado en curso y error.
 */
data class ClientFormUiState(
    val name: String = "",
    val phone: String = "",
    val age: String = "",
    val size: String = "",
    val bust: String = "",
    val waist: String = "",
    val hip: String = "",
    val length: String = "",
    val isSaving: Boolean = false,
    val error: String? = null
)
