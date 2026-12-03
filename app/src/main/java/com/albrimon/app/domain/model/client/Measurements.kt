package com.albrimon.app.domain.model.client

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Medidas corporales de un cliente en centímetros: busto, cintura, cadera y largo.
 */
data class Measurements(
    val bust: Int,
    val waist: Int,
    val hip: Int,
    val length: Int
)
