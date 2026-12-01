package com.example.lma.data.remote.dto

import com.example.lma.model.RecoveryStatus

data class RecoveryStatusResultDto(
    val message: String,
    val previousStatus: RecoveryStatus,
    val newStatus: RecoveryStatus
)