package com.albrimon.app.data.remote.dto.scrap

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Uso de un retazo calculado por el plan de corte (área usada y sobrante).
 */
data class UsageInput(
    val scrapId: Long,
    val usedAreaMm2: Long,
    val leftoverWmm: Int,
    val leftoverHmm: Int
)
