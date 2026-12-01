package com.example.lma.data.remote.dto

import com.example.lma.model.RecoveryStatus

data class RecoveryStatusUpdateDto(
    val newStatus: RecoveryStatus,
    val note: String? = null
)