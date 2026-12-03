package com.albrimon.app.data.remote.dto.client

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cliente tal como lo devuelve la API, con sus medidas corporales.
 */
data class ClientDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    val age: Int? = null,
    val size: String? = null,
    val active: Boolean = true,
    val bustCm: Int? = null,
    val waistCm: Int? = null,
    val hipCm: Int? = null,
    val lengthCm: Int? = null,
    val linkCode: String? = null
)
