package com.albrimon.app.presentation.home

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Nombre del usuario y módulos del tablero.
 */
data class HomeUiState(
    val userName: String = "",
    val quote: String = "La moda también es una forma de cuidar el mundo.",
    val modules: List<HomeModule> = emptyList()
)
