package com.albrimon.app.domain.model.cut

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Resumen del uso de un retazo en el plan: área usada, sobrante y porcentaje de aprovechamiento.
 *
 * Resultado por retazo usado; es lo que se envía a POST /api/scraps/apply-plan.
 */
data class ScrapUse(
    val scrapId: Long,
    val usedAreaMm2: Long,
    val leftoverWmm: Int,
    val leftoverHmm: Int,
    val usagePct: Double
)
