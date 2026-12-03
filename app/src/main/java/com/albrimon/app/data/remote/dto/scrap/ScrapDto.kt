package com.albrimon.app.data.remote.dto.scrap

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Retazo del inventario tal como lo devuelve la API.
 */
data class ScrapDto(
    val id: Long,
    val name: String,
    val fabricType: String,
    val colorHex: String,
    val widthMm: Int,
    val heightMm: Int,
    val hasGrain: Boolean,
    val photoPath: String? = null,
    val available: Boolean
)
