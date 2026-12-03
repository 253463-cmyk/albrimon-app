package com.albrimon.app.presentation.client.list

import com.albrimon.app.domain.model.client.Client

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Clientes visibles, texto de búsqueda, filtro activo, carga y error.
 */
data class ClientListUiState(
    val searchQuery: String = "",
    val filter: ClientFilter = ClientFilter.TODOS,
    val isLoading: Boolean = false,
    val clients: List<Client> = emptyList(),
    val error: String? = null
)
