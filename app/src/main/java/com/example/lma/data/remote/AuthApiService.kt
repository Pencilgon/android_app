package com.example.lma.data.remote

import com.example.lma.data.remote.dto.AuthRequestDto
import com.example.lma.data.remote.dto.AuthResponseDto
import com.example.lma.data.remote.dto.AuthUserDto
import com.example.lma.data.remote.dto.LogoutResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: AuthRequestDto
    ): AuthResponseDto

    @POST("auth/login")
    suspend fun login(
        @Body request: AuthRequestDto
    ): AuthResponseDto

    @GET("auth/me")
    suspend fun getCurrentUser(): AuthUserDto

    @POST("auth/logout")
    suspend fun logout(): LogoutResponseDto
}