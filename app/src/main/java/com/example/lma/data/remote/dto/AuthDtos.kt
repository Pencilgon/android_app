package com.example.lma.data.remote.dto

data class AuthRequestDto(
    val email: String,
    val password: String
)

data class AuthUserDto(
    val id: Int,
    val email: String,
    val createdAt: String
)

data class AuthResponseDto(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val user: AuthUserDto
)

data class LogoutResponseDto(
    val message: String
)