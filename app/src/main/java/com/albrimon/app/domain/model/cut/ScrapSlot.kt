package com.albrimon.app.domain.model.cut

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Retazo disponible que el plan de corte puede usar, con sus medidas y si tiene hilo direccional.
 */
data class ScrapSlot(val id: Long, val name: String, val w: Int, val h: Int, val hasGrain: Boolean)
