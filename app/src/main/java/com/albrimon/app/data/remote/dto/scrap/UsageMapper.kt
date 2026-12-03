package com.albrimon.app.data.remote.dto.scrap

import com.albrimon.app.data.local.entity.UsageEntity

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte UsageDto a la entidad local UsageEntity para guardarla en Room.
 */
fun UsageDto.toEntity() = UsageEntity(id, projectId, scrapId, scrapName, usedAreaMm2, leftoverWmm, leftoverHmm, createdAt)
