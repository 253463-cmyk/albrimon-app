package com.albrimon.app.presentation.client.detail

import com.albrimon.app.domain.model.client.Client

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Cliente cargado, número de proyectos, carga y error.
 */
data class ClientDetailUiState(
    val isLoading: Boolean = true,
    val client: Client? = null,
    val relatedProjects: Int = 0,
    val measurementsExpanded: Boolean = false,
    val error: String? = null
)
