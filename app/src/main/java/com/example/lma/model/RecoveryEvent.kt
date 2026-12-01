package com.example.lma.model

data class RecoveryEvent(
    val id: Int,
    val mediaCaseId: Int,
    val previousStatus: RecoveryStatus,
    val newStatus: RecoveryStatus,
    val note: String?,
    val createdAt: Long
)