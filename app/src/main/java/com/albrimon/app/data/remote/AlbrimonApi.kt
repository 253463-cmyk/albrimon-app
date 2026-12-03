package com.albrimon.app.data.remote

import com.albrimon.app.data.remote.dto.auth.AuthResponse
import com.albrimon.app.data.remote.dto.auth.LoginRequest
import com.albrimon.app.data.remote.dto.auth.RegisterRequest
import com.albrimon.app.data.remote.dto.auth.UserDto
import com.albrimon.app.data.remote.dto.client.ClientDto
import com.albrimon.app.data.remote.dto.client.ClientRequest
import com.albrimon.app.data.remote.dto.project.PieceDto
import com.albrimon.app.data.remote.dto.project.PieceRequest
import com.albrimon.app.data.remote.dto.project.ProjectDto
import com.albrimon.app.data.remote.dto.project.ProjectRequest
import com.albrimon.app.data.remote.dto.scrap.ApplyPlanRequest
import com.albrimon.app.data.remote.dto.scrap.ScrapDto
import com.albrimon.app.data.remote.dto.scrap.ScrapRequest
import com.albrimon.app.data.remote.dto.scrap.UsageDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * **Qué es:** Servicio API (Retrofit).
 * **Función principal:** Único contrato REST de la app con el backend: autenticación, clientes, proyectos, piezas y retazos.
 *
 * Contrato REST del backend (Node.js + Express + PostgreSQL, carpeta backend/). La URL base termina en /api/.
 */
interface AlbrimonApi {

    // ---------- Autenticación ----------
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("auth/me")
    suspend fun me(): UserDto

    // ---------- Clientes ----------
    @GET("clients")
    suspend fun clients(): List<ClientDto>

    @GET("clients/{id}")
    suspend fun client(@Path("id") id: Long): ClientDto

    @GET("clients/me")
    suspend fun myClientProfile(): ClientDto

    @POST("clients")
    suspend fun createClient(@Body request: ClientRequest): ClientDto

    @PUT("clients/{id}")
    suspend fun updateClient(@Path("id") id: Long, @Body request: ClientRequest): ClientDto

    // ---------- Proyectos ----------
    @GET("projects")
    suspend fun projects(): List<ProjectDto>

    @GET("projects/{id}")
    suspend fun project(@Path("id") id: Long): ProjectDto

    @POST("projects")
    suspend fun createProject(@Body request: ProjectRequest): ProjectDto

    @PUT("projects/{id}")
    suspend fun updateProject(@Path("id") id: Long, @Body request: ProjectRequest): ProjectDto

    // ---------- Piezas de patronaje ----------
    @GET("projects/{projectId}/pieces")
    suspend fun pieces(@Path("projectId") projectId: Long): List<PieceDto>

    @POST("projects/{projectId}/pieces")
    suspend fun createPiece(@Path("projectId") projectId: Long, @Body request: PieceRequest): PieceDto

    @DELETE("projects/{projectId}/pieces/{pieceId}")
    suspend fun deletePiece(@Path("projectId") projectId: Long, @Path("pieceId") pieceId: Long)

    // ---------- Retazos ----------
    @GET("scraps")
    suspend fun scraps(): List<ScrapDto>

    @POST("scraps")
    suspend fun createScrap(@Body request: ScrapRequest): ScrapDto

    @PUT("scraps/{id}")
    suspend fun updateScrap(@Path("id") id: Long, @Body request: ScrapRequest): ScrapDto

    @DELETE("scraps/{id}")
    suspend fun deleteScrap(@Path("id") id: Long)

    @POST("scraps/apply-plan")
    suspend fun applyPlan(@Body request: ApplyPlanRequest): List<UsageDto>

    @GET("scraps/usage/project/{projectId}")
    suspend fun usage(@Path("projectId") projectId: Long): List<UsageDto>
}
