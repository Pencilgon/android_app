package com.example.lma.data.remote.dto

import com.example.lma.model.MediaCategory
import com.example.lma.model.RecoveryStatus

data class MediaCaseCreateDto(
    val title: String,
    val description: String,
    val category: MediaCategory,
    val lastKnownYear: Int?,
    val recoveryStatus: RecoveryStatus = RecoveryStatus.LOST,
    val sourceUrl: String? = null
)