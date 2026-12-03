package com.albrimon.app.core.ui.util

import androidx.compose.ui.graphics.Color

/**
 * **Qué es:** Utilidad.
 * **Función principal:** Convierte un color "#RRGGBB" a Color de Compose; si no es válido devuelve gris.
 */
fun parseColorOrGray(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.Gray)
