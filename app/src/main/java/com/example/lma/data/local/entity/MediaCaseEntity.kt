package com.example.lma.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_cases")
data class MediaCaseEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val lastKnownYear: Int?,
    val recoveryStatus: String,
    val sourceUrl: String?,
    val isBookmarked: Boolean
)