package com.albrimon.app.presentation.project.list

import com.albrimon.app.domain.model.project.Project
import com.albrimon.app.domain.model.project.ProjectStatus

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Proyectos visibles, filtro, carga y error.
 */
data class ProjectListUiState(
    val searchQuery: String = "",
    // null = "Todo"
    val selectedStatus: ProjectStatus? = null,
    val isLoading: Boolean = false,
    val projects: List<Project> = emptyList(),
    val error: String? = null,
    // Si no es null, la lista muestra solo los proyectos de ese cliente
    val clientName: String? = null
)
