package com.albrimon.app.presentation.scrap.list

import com.albrimon.app.domain.model.scrap.Scrap

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Retazos visibles, filtro, carga, error y si hay conexión.
 */
data class ScrapListUiState(
    val scraps: List<Scrap> = emptyList(),
    val onlyAvailable: Boolean = true,
    val isLoading: Boolean = true,
    val isDesigner: Boolean = true,
    /** Mensaje recuperable (error de red, sesión, etc.). Si hay caché se sigue mostrando la lista. */
    val error: String? = null,
    val isOffline: Boolean = false,
    val sessionExpired: Boolean = false
)
