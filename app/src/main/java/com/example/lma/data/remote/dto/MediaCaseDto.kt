package com.example.lma.data.remote.dto

import com.example.lma.model.MediaCategory
import com.example.lma.model.RecoveryStatus

data class MediaCaseDto(
    val id: Int,
    val title: String,
    val description: String,
    val category: MediaCategory,
    val lastKnownYear: Int?,
    val recoveryStatus: RecoveryStatus,
    val sourceUrl: String?,
    val isBookmarked: Boolean
)