package com.example.lma.data.remote

import com.example.lma.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ArchiveApiService {

    @GET("media-cases")
    suspend fun getAllCases(): List<MediaCaseDto>

    @GET("media-cases/{case_id}")
    suspend fun getCase(
        @Path("case_id") id: Int
    ): MediaCaseDto

    @POST("media-cases")
    suspend fun createCase(
        @Body request: MediaCaseCreateDto
    ): MediaCaseDto

    @PUT("media-cases/{case_id}")
    suspend fun updateCase(
        @Path("case_id") id: Int,
        @Body request: MediaCaseUpdateDto
    ): MediaCaseDto

    @DELETE("media-cases/{case_id}")
    suspend fun deleteCase(
        @Path("case_id") id: Int
    ): Response<Unit>

    @PUT("media-cases/{case_id}/bookmark")
    suspend fun addBookmark(
        @Path("case_id") id: Int
    ): BookmarkResponseDto

    @DELETE("media-cases/{case_id}/bookmark")
    suspend fun removeBookmark(
        @Path("case_id") id: Int
    ): BookmarkResponseDto

    @GET("media-cases/category/{category}")
    suspend fun getCasesByCategory(
        @Path("category") category: String
    ): List<MediaCaseDto>

    @GET("media-cases/status/{status}")
    suspend fun getCasesByStatus(
        @Path("status") status: String
    ): List<MediaCaseDto>

    @PATCH("media-cases/{case_id}/recovery-status")
    suspend fun updateRecoveryStatus(
        @Path("case_id") id: Int,
        @Body request: RecoveryStatusUpdateDto
    ): RecoveryStatusResultDto

    @GET("recovery-events")
    suspend fun getAllRecoveryEvents(): List<RecoveryEventDto>

    @GET("media-cases/{case_id}/recovery-events")
    suspend fun getRecoveryHistory(
        @Path("case_id") id: Int
    ): List<RecoveryEventDto>
}