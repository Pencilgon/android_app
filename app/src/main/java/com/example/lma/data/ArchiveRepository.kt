package com.example.lma.data

import com.example.lma.data.local.dao.MediaCaseDao
import com.example.lma.data.local.dao.RecoveryEventDao
import com.example.lma.data.local.toEntity
import com.example.lma.data.local.toModel
import com.example.lma.data.remote.ArchiveApiService
import com.example.lma.data.remote.dto.MediaCaseCreateDto
import com.example.lma.data.remote.dto.MediaCaseUpdateDto
import com.example.lma.data.remote.dto.RecoveryStatusUpdateDto
import com.example.lma.model.MediaCase
import com.example.lma.model.RecoveryEvent
import com.example.lma.model.RecoveryStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class ArchiveRepository(
    private val api: ArchiveApiService,
    private val mediaCaseDao: MediaCaseDao,
    private val recoveryEventDao: RecoveryEventDao
) {

    fun observeCases(): Flow<List<MediaCase>> =
        mediaCaseDao.getAllCases().map { entities ->
            entities.map { it.toModel() }
        }

    fun observeRecoveryEvents(): Flow<List<RecoveryEvent>> =
        recoveryEventDao.getAllEvents().map { entities ->
            entities.map { it.toModel() }
        }

    fun observeRecoveryHistory(caseId: Int): Flow<List<RecoveryEvent>> =
        recoveryEventDao.getEventsForCase(caseId).map { entities ->
            entities.map { it.toModel() }
        }

    suspend fun getAllCases(): List<MediaCase> {
        return try {
            val remoteCases = api.getAllCases()

            mediaCaseDao.insertCases(
                remoteCases.map { it.toEntity() }
            )

            remoteCases.map { it.toEntity().toModel() }
        } catch (e: IOException) {
            mediaCaseDao.getAllCasesOnce().map { it.toModel() }
        }
    }

    suspend fun getCaseById(id: Int): MediaCase? {
        return try {
            val remoteCase = api.getCase(id)
            mediaCaseDao.insertCase(remoteCase.toEntity())
            remoteCase.toEntity().toModel()
        } catch (e: IOException) {
            mediaCaseDao.getCaseById(id)?.toModel()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
    }

    suspend fun addCase(mediaCase: MediaCase): MediaCase {
        val createdCase = api.createCase(
            MediaCaseCreateDto(
                title = mediaCase.title,
                description = mediaCase.description,
                category = mediaCase.category,
                lastKnownYear = mediaCase.lastKnownYear,
                recoveryStatus = mediaCase.recoveryStatus,
                sourceUrl = mediaCase.sourceUrl
            )
        )

        mediaCaseDao.insertCase(createdCase.toEntity())

        return createdCase.toEntity().toModel()
    }

    suspend fun updateCase(mediaCase: MediaCase): MediaCase {
        val updatedCase = api.updateCase(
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
        )

        mediaCaseDao.insertCase(updatedCase.toEntity())

        return updatedCase.toEntity().toModel()
    }

    suspend fun deleteCase(id: Int) {
        val response = api.deleteCase(id)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        mediaCaseDao.deleteCaseById(id)
        recoveryEventDao.deleteEventsForCase(id)
    }

    suspend fun toggleBookmark(id: Int): MediaCase {
        val currentCase = getCaseById(id)
            ?: throw NoSuchElementException("Media case not found")

        val response = if (currentCase.isBookmarked) {
            api.removeBookmark(id)
        } else {
            api.addBookmark(id)
        }

        val updatedCase = currentCase.copy(
            isBookmarked = response.isBookmarked
        )

        mediaCaseDao.insertCase(updatedCase.toEntity())

        return updatedCase
    }

    suspend fun getAllRecoveryEvents(): List<RecoveryEvent> {
        return try {
            val remoteEvents = api.getAllRecoveryEvents()

            recoveryEventDao.insertEvents(
                remoteEvents.map { it.toEntity() }
            )

            remoteEvents.map { it.toEntity().toModel() }
        } catch (e: IOException) {
            recoveryEventDao.getAllEventsOnce().map { it.toModel() }
        }
    }

    suspend fun getRecoveryHistory(id: Int): List<RecoveryEvent> {
        return try {
            val remoteEvents = api.getRecoveryHistory(id)

            recoveryEventDao.insertEvents(
                remoteEvents.map { it.toEntity() }
            )

            remoteEvents.map { it.toEntity().toModel() }
        } catch (e: IOException) {
            recoveryEventDao.getEventsForCaseOnce(id).map { it.toModel() }
        }
    }

    suspend fun syncArchiveCases(): List<Int> {
        val remoteCases = api.getAllCases()

        mediaCaseDao.insertCases(
            remoteCases.map { it.toEntity() }
        )

        return remoteCases.map { it.id }
    }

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

            val updatedCase = currentCase.copy(
                recoveryStatus = result.newStatus
            )

            mediaCaseDao.insertCase(updatedCase.toEntity())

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