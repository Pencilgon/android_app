package com.example.lma.data.remote.dto

import com.example.lma.model.RecoveryStatus

data class RecoveryEventDto(
    val id: Int,
    val mediaCaseId: Int,
    val previousStatus: RecoveryStatus,
    val newStatus: RecoveryStatus,
    val note: String?,
    val createdAt: Long
)