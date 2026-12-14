package com.example.lma.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recovery_events")
data class RecoveryEventEntity(
    @PrimaryKey
    val id: Int,
    val mediaCaseId: Int,
    val previousStatus: String,
    val newStatus: String,
    val note: String?,
    val createdAt: Long
)