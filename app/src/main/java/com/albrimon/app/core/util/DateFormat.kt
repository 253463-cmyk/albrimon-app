package com.albrimon.app.core.util

private val MONTHS = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)

/**
 * **Qué es:** Utilidad.
 * **Función principal:** Convierte una fecha ISO (2026-12-12) al texto "12 de diciembre de 2026".
 *
 * "2026-12-12" -> "12 de diciembre de 2026". Se hace a mano (sin java.time)
 * porque la app soporta Android 7 (minSdk 24).
 */
fun formatDueDate(iso: String?): String {
    if (iso.isNullOrBlank()) return "Sin fecha de entrega"
    val parts = iso.take(10).split("-")
    val year = parts.getOrNull(0)
    val month = parts.getOrNull(1)?.toIntOrNull()
    val day = parts.getOrNull(2)?.toIntOrNull()
    if (year == null || month == null || day == null || month !in 1..12) return iso
    return "$day de ${MONTHS[month - 1]} de $year"
}
