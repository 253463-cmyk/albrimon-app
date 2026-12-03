package com.albrimon.app.core.util

import java.util.Locale

/**
 * **Qué es:** Utilidad.
 * **Función principal:** Convierte milímetros a centímetros como texto para mostrar al usuario.
 */
fun mmToCm(mm: Int): String {
    val cm = mm / 10.0
    return if (mm % 10 == 0) (mm / 10).toString() else String.format(Locale.US, "%.1f", cm)
}

/**
 * **Qué es:** Utilidad.
 * **Función principal:** Da formato "ancho × alto cm" a las medidas de una pieza o retazo.
 */
fun sizeLabel(wMm: Int, hMm: Int) = "${mmToCm(wMm)} × ${mmToCm(hMm)} cm"
