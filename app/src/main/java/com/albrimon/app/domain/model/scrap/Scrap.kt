package com.albrimon.app.domain.model.scrap

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Retazo de tela del inventario del taller, con sus medidas y disponibilidad.
 */
data class Scrap(
    val id: Long,
    val name: String,
    val fabricType: String,
    val colorHex: String,
    val widthMm: Int,
    val heightMm: Int,
    val hasGrain: Boolean,
    val photoPath: String?,
    val available: Boolean
) {
    val areaMm2: Long get() = widthMm.toLong() * heightMm
}
