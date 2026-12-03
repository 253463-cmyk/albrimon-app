package com.albrimon.app.data.remote.dto.scrap

import com.albrimon.app.data.local.entity.ScrapEntity

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte ScrapDto a la entidad local ScrapEntity para guardarla en Room.
 */
fun ScrapDto.toEntity() = ScrapEntity(id, name, fabricType, colorHex, widthMm, heightMm, hasGrain, photoPath, available)
