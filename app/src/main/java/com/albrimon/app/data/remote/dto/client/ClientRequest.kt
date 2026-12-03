package com.albrimon.app.data.remote.dto.client

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo para crear o actualizar un cliente.
 */
data class ClientRequest(
    val name: String,
    val phone: String? = null,
    val age: Int? = null,
    val size: String? = null,
    val bustCm: Int? = null,
    val waistCm: Int? = null,
    val hipCm: Int? = null,
    val lengthCm: Int? = null,
    val active: Boolean? = true
)
