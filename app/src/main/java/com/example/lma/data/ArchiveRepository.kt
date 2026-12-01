package com.example.lma.data

import com.example.lma.data.remote.ArchiveApiService
import com.example.lma.data.remote.dto.MediaCaseCreateDto
import com.example.lma.data.remote.dto.MediaCaseUpdateDto
import com.example.lma.data.remote.dto.RecoveryStatusUpdateDto
import com.example.lma.model.MediaCase
import com.example.lma.model.RecoveryEvent
import com.example.lma.model.RecoveryStatus
import retrofit2.HttpException

class ArchiveRepository(
    private val api: ArchiveApiService
) {

    private fun com.example.lma.data.remote.dto.MediaCaseDto.toModel() =
        MediaCase(
            id = id,
            title = title,
            description = description,
            category = category,
            lastKnownYear = lastKnownYear,
            recoveryStatus = recoveryStatus,
            sourceUrl = sourceUrl,
            isBookmarked = isBookmarked
        )

    private fun com.example.lma.data.remote.dto.RecoveryEventDto.toModel() =
        RecoveryEvent(
            id = id,
            mediaCaseId = mediaCaseId,
            previousStatus = previousStatus,
            newStatus = newStatus,
            note = note,
            createdAt = createdAt
        )

    suspend fun getAllCases(): List<MediaCase> =
        api.getAllCases().map { it.toModel() }

    suspend fun getCaseById(id: Int): MediaCase? {
        return try {
            api.getCase(id).toModel()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
    }

    suspend fun addCase(mediaCase: MediaCase): MediaCase {
        return api.createCase(
            MediaCaseCreateDto(
                title = mediaCase.title,
                description = mediaCase.description,
                category = mediaCase.category,
                lastKnownYear = mediaCase.lastKnownYear,
                recoveryStatus = mediaCase.recoveryStatus,
                sourceUrl = mediaCase.sourceUrl
            )
        ).toModel()
    }

    suspend fun updateCase(mediaCase: MediaCase): MediaCase {
        return api.updateCase(
            id = mediaCase.id,
            request = MediaCaseUpdateDto(
                title = mediaCase.title,
                description = mediaCase.description,
                category = mediaCase.category,
                lastKnownYear = mediaCase.lastKnownYear,
                recoveryStatus = mediaCase.recoveryStatus,
                sourceUrl = mediaCase.sourceUrl,
                isBookmarked = mediaCase.isBookmarked
            )
        ).toModel()
    }

    suspend fun deleteCase(id: Int) {
        val response = api.deleteCase(id)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun toggleBookmark(id: Int): MediaCase =
        api.toggleBookmark(id).toModel()

    suspend fun getAllRecoveryEvents(): List<RecoveryEvent> =
        api.getAllRecoveryEvents().map { it.toModel() }

    suspend fun getRecoveryHistory(id: Int): List<RecoveryEvent> =
        api.getRecoveryHistory(id).map { it.toModel() }

    suspend fun updateRecoveryStatus(
        id: Int,
        newStatus: RecoveryStatus,
        note: String = ""
    ): RecoveryStatusUpdateResult {

        val currentCase = getCaseById(id)
            ?: return RecoveryStatusUpdateResult.CaseNotFound

        val currentStatus = currentCase.recoveryStatus

        if (currentStatus == newStatus) {
            return RecoveryStatusUpdateResult.NoChange
        }

        return try {
            val result = api.updateRecoveryStatus(
                id = id,
                request = RecoveryStatusUpdateDto(
                    newStatus = newStatus,
                    note = note.ifBlank { null }
                )
            )

            RecoveryStatusUpdateResult.Success(
                previousStatus = result.previousStatus,
                newStatus = result.newStatus
            )
        } catch (e: HttpException) {
            when (e.code()) {
                404 -> RecoveryStatusUpdateResult.CaseNotFound

                400 -> RecoveryStatusUpdateResult.InvalidTransition(
                    currentStatus = currentStatus,
                    requestedStatus = newStatus
                )

                else -> throw e
            }
        }
    }
}