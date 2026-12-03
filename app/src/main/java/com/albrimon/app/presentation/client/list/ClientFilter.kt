package com.albrimon.app.presentation.client.list

/**
 * **Qué es:** Enumeración de UI.
 * **Función principal:** Filtros de la lista de clientes: todos, activos o inactivos.
 */
enum class ClientFilter(val label: String) {
    TODOS("Todos"),
    ACTIVOS("Activos"),
    INACTIVOS("Inactivos")
}
