package com.example.lma.data.local

import com.example.lma.data.local.entity.MediaCaseEntity
import com.example.lma.data.local.entity.RecoveryEventEntity
import com.example.lma.data.remote.dto.MediaCaseDto
import com.example.lma.data.remote.dto.RecoveryEventDto
import com.example.lma.model.MediaCase
import com.example.lma.model.MediaCategory
import com.example.lma.model.RecoveryEvent
import com.example.lma.model.RecoveryStatus

fun MediaCaseDto.toEntity() = MediaCaseEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    lastKnownYear = lastKnownYear,
    recoveryStatus = recoveryStatus.name,
    sourceUrl = sourceUrl,
    isBookmarked = isBookmarked
)

fun MediaCaseEntity.toModel() = MediaCase(
    id = id,
    title = title,
    description = description,
    category = MediaCategory.valueOf(category),
    lastKnownYear = lastKnownYear,
    recoveryStatus = RecoveryStatus.valueOf(recoveryStatus),
    sourceUrl = sourceUrl,
    isBookmarked = isBookmarked
)

fun RecoveryEventDto.toEntity() = RecoveryEventEntity(
    id = id,
    mediaCaseId = mediaCaseId,
    previousStatus = previousStatus.name,
    newStatus = newStatus.name,
    note = note,
    createdAt = createdAt
)

fun RecoveryEventEntity.toModel() = RecoveryEvent(
    id = id,
    mediaCaseId = mediaCaseId,
    previousStatus = RecoveryStatus.valueOf(previousStatus),
    newStatus = RecoveryStatus.valueOf(newStatus),
    note = note,
    createdAt = createdAt
)

fun MediaCase.toEntity() = MediaCaseEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    lastKnownYear = lastKnownYear,
    recoveryStatus = recoveryStatus.name,
    sourceUrl = sourceUrl,
    isBookmarked = isBookmarked
)