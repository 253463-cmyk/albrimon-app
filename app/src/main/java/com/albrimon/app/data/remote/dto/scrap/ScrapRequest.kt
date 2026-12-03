package com.albrimon.app.data.remote.dto.scrap

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo para crear o actualizar un retazo.
 */
data class ScrapRequest(
    val name: String,
    val fabricType: String,
    val colorHex: String,
    val widthMm: Int,
    val heightMm: Int,
    val hasGrain: Boolean,
    val photoPath: String? = null
)
