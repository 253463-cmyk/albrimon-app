package com.albrimon.app.presentation.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * **Qué es:** Modelo de dominio de UI.
 * **Función principal:** Un módulo del tablero de inicio: título, descripción, ícono, color y ruta.
 */
data class HomeModule(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val route: String
)
