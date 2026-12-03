package com.albrimon.app.domain.repository

import com.albrimon.app.data.remote.ApiResult
import com.albrimon.app.data.remote.dto.client.ClientRequest
import com.albrimon.app.domain.model.client.Client

/**
 * **Qué es:** Contrato (interfaz) de repositorio.
 * **Función principal:** Define cómo se consultan y se crean los clientes del diseñador, sin exponer la red a la UI.
 */
interface ClientRepository {
    suspend fun clients(): ApiResult<List<Client>>

    suspend fun client(id: Long): ApiResult<Client>

    suspend fun create(request: ClientRequest): ApiResult<Client>
}
