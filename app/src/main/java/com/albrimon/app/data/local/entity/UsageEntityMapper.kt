package com.albrimon.app.data.local.entity

import com.albrimon.app.domain.model.scrap.ScrapUsage

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte la entidad local de uso al modelo de dominio ScrapUsage.
 */
fun UsageEntity.toDomain() = ScrapUsage(id, projectId, scrapId, scrapName, usedAreaMm2, leftoverWmm, leftoverHmm, createdAt)
