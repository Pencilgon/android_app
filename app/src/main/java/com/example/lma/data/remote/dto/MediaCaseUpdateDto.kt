package com.example.lma.data.remote.dto

import com.example.lma.model.MediaCategory
import com.example.lma.model.RecoveryStatus

data class MediaCaseUpdateDto(
    val title: String? = null,
    val description: String? = null,
    val category: MediaCategory? = null,
    val lastKnownYear: Int? = null,
    val recoveryStatus: RecoveryStatus? = null,
    val sourceUrl: String? = null,
    val isBookmarked: Boolean? = null
)