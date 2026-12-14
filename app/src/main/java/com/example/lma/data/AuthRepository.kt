package com.example.lma.data

import com.example.lma.data.local.CachedUser
import com.example.lma.data.local.TokenManager
import com.example.lma.data.remote.AuthApiService
import com.example.lma.data.remote.dto.AuthRequestDto
import com.example.lma.data.remote.dto.AuthUserDto
import retrofit2.HttpException

class AuthRepository(
    private val api: AuthApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(email: String, password: String): AuthUserDto {
        val response = api.login(AuthRequestDto(email, password))
        saveSession(response.access_token, response.user)
        return response.user
    }

    suspend fun register(email: String, password: String): AuthUserDto {
        val response = api.register(AuthRequestDto(email, password))
        saveSession(response.access_token, response.user)
        return response.user
    }

    suspend fun restoreSession(): AuthUserDto? {
        val token = tokenManager.getToken() ?: return null

        return try {
            val user = api.getCurrentUser()
            tokenManager.saveUser(
                CachedUser(user.id, user.email, user.createdAt)
            )
            user
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                tokenManager.clearSession()
                null
            } else {
                throw exception
            }
        }
    }

    suspend fun getCachedUser(): CachedUser? {
        return tokenManager.getCachedUser()
    }

    suspend fun logout() {
        try {
            api.logout()
        } finally {
            tokenManager.clearSession()
        }
    }

    private suspend fun saveSession(
        token: String,
        user: AuthUserDto
    ) {
        tokenManager.saveToken(token)
        tokenManager.saveUser(
            CachedUser(user.id, user.email, user.createdAt)
        )
    }
}