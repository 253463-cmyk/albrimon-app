package com.albrimon.app.presentation.project.form

import com.albrimon.app.domain.model.client.Client

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Valores del formulario, clientes disponibles, guardado y error.
 */
data class ProjectFormUiState(
    val clients: List<Client> = emptyList(),
    val loadingClients: Boolean = true,
    val name: String = "",
    val selectedClient: Client? = null,
    /** Fecha ISO "2026-12-12" que se envía a la API; null si no se eligió. */
    val dueDate: String? = null,
    val notes: String = "",
    val isSaving: Boolean = false,
    val error: String? = null
)
