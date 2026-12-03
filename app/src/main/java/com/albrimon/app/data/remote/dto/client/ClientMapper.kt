package com.albrimon.app.data.remote.dto.client

import com.albrimon.app.domain.model.client.Client
import com.albrimon.app.domain.model.client.Measurements

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte ClientDto al modelo de dominio Client (agrupa las medidas en Measurements).
 */
fun ClientDto.toDomain() = Client(
    id = id,
    name = name,
    size = size.orEmpty(),
    age = age,
    isActive = active,
    phone = phone.orEmpty(),
    measurements = Measurements(
        bust = bustCm ?: 0,
        waist = waistCm ?: 0,
        hip = hipCm ?: 0,
        length = lengthCm ?: 0
    ),
    linkCode = linkCode
)
