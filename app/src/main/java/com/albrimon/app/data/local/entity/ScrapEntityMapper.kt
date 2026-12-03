package com.albrimon.app.data.local.entity

import com.albrimon.app.domain.model.scrap.Scrap

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte la entidad local de retazo al modelo de dominio Scrap.
 */
fun ScrapEntity.toDomain() = Scrap(id, name, fabricType, colorHex, widthMm, heightMm, hasGrain, photoPath, available)
