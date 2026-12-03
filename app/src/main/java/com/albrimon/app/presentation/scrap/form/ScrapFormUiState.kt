package com.albrimon.app.presentation.scrap.form

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Valores del formulario, foto, errores por campo y estado del guardado.
 */
data class ScrapFormUiState(
    val scrapId: Long = 0L,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val name: String = "",
    val fabricType: String = "",
    val colorHex: String = "#C9A66B",
    val widthCm: String = "",
    val heightCm: String = "",
    val hasGrain: Boolean = false,
    val photoPath: String? = null,
    /** false cuando el retazo ya se usó en un plan: solo se consulta. */
    val available: Boolean = true,
    val nameError: String? = null,
    val fabricError: String? = null,
    val colorError: String? = null,
    val widthError: String? = null,
    val heightError: String? = null,
    /** Error de guardado/eliminación: el formulario se conserva para reintentar. */
    val error: String? = null,
    /** Aviso de foto o permiso de cámara. */
    val photoMessage: String? = null,
    val cameraPermissionBlocked: Boolean = false,
    val done: Boolean = false
) {
    val isEditing: Boolean get() = scrapId != 0L
    val readOnly: Boolean get() = isEditing && !available
}
