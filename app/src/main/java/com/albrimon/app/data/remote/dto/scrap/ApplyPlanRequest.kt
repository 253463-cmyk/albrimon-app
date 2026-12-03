package com.albrimon.app.data.remote.dto.scrap

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo de POST /scraps/apply-plan: proyecto y retazos usados.
 */
data class ApplyPlanRequest(val projectId: Long, val usages: List<UsageInput>)
