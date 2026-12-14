package com.example.lma.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lma.data.ArchiveRepository
import com.example.lma.data.RecoveryStatusUpdateResult
import com.example.lma.data.remote.dto.MediaCaseCreateDto
import com.example.lma.model.MediaCase
import com.example.lma.model.MediaCategory
import com.example.lma.model.RecoveryEvent
import com.example.lma.model.RecoveryStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ArchiveUiState(
    val cases: List<MediaCase> = emptyList(),
    val recoveryEvents: List<RecoveryEvent> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: MediaCategory? = null,
    val selectedStatus: RecoveryStatus? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val saveCompleted: Boolean = false
) {
    val filteredCases: List<MediaCase>
        get() = cases.filter { mediaCase ->
            val matchesQuery =
                mediaCase.title.contains(searchQuery, ignoreCase = true) ||
                        mediaCase.description.contains(searchQuery, ignoreCase = true)

            val matchesCategory =
                selectedCategory == null ||
                        mediaCase.category == selectedCategory

            val matchesStatus =
                selectedStatus == null ||
                        mediaCase.recoveryStatus == selectedStatus

            matchesQuery && matchesCategory && matchesStatus
        }

    val lostCount: Int
        get() = cases.count {
            it.recoveryStatus == RecoveryStatus.LOST
        }

    val partiallyFoundCount: Int
        get() = cases.count {
            it.recoveryStatus == RecoveryStatus.PARTIALLY_FOUND
        }

    val foundCount: Int
        get() = cases.count {
            it.recoveryStatus == RecoveryStatus.FOUND
        }

    val totalCases: Int
        get() = cases.size
}

class ArchiveViewModel(
    private val repository: ArchiveRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArchiveUiState())
    val uiState = _uiState.asStateFlow()

    private var casesObservationJob: Job? = null
    private var recoveryEventsObservationJob: Job? = null

    init {
        observeCases()
        refreshCases()
        loadRecoveryEvents()
    }

    private fun observeCases() {
        casesObservationJob = viewModelScope.launch {
            repository.observeCases().collect { cases ->
                _uiState.update {
                    it.copy(
                        cases = cases,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun refreshCases() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                repository.getAllCases()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = getErrorMessage(e)
                    )
                }
            }
        }
    }

    private suspend fun refreshCasesAfterAction() {
        repository.getAllCases()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun updateCategory(category: MediaCategory?) {
        _uiState.update {
            it.copy(selectedCategory = category)
        }
    }

    fun updateStatusFilter(status: RecoveryStatus?) {
        _uiState.update {
            it.copy(selectedStatus = status)
        }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedStatus = null
            )
        }
    }

    fun getCaseById(id: Int): MediaCase? {
        return _uiState.value.cases.find {
            it.id == id
        }
    }

    fun addCase(
        title: String,
        description: String,
        category: MediaCategory,
        lastKnownYear: Int?,
        sourceUrl: String?
    ) {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()

        if (cleanTitle.isBlank() || cleanDescription.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Title and description are required.",
                    successMessage = null,
                    saveCompleted = false
                )
            }
            return
        }

        val request = MediaCaseCreateDto(
            title = cleanTitle,
            description = cleanDescription,
            category = category,
            lastKnownYear = lastKnownYear,
            recoveryStatus = RecoveryStatus.LOST,
            sourceUrl = sourceUrl
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    successMessage = null,
                    saveCompleted = false
                )
            }

            try {
                repository.addCase(
                    MediaCase(
                        id = 0,
                        title = request.title,
                        description = request.description,
                        category = request.category,
                        lastKnownYear = request.lastKnownYear,
                        recoveryStatus = request.recoveryStatus,
                        sourceUrl = request.sourceUrl,
                        isBookmarked = false
                    )
                )

                refreshCasesAfterAction()

                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Case added successfully.",
                        saveCompleted = true,
                        searchQuery = "",
                        selectedCategory = null,
                        selectedStatus = null
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to save case: ${getErrorMessage(e)}",
                        successMessage = null,
                        saveCompleted = false
                    )
                }
            }
        }
    }

    fun updateCase(
        id: Int,
        title: String,
        description: String,
        category: MediaCategory,
        lastKnownYear: Int?,
        sourceUrl: String?
    ) {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()

        if (cleanTitle.isBlank() || cleanDescription.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Title and description are required.",
                    successMessage = null,
                    saveCompleted = false
                )
            }
            return
        }

        val existingCase = getCaseById(id)

        if (existingCase == null) {
            _uiState.update {
                it.copy(
                    errorMessage = "Case not found.",
                    successMessage = null,
                    saveCompleted = false
                )
            }
            return
        }

        val updatedCase = existingCase.copy(
            title = cleanTitle,
            description = cleanDescription,
            category = category,
            lastKnownYear = lastKnownYear,
            sourceUrl = sourceUrl
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    successMessage = null,
                    saveCompleted = false
                )
            }

            try {
                repository.updateCase(updatedCase)
                refreshCasesAfterAction()

                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Case updated successfully.",
                        saveCompleted = true
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to update case: ${getErrorMessage(e)}",
                        successMessage = null,
                        saveCompleted = false
                    )
                }
            }
        }
    }

    fun deleteCase(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteCase(id)
                refreshCasesAfterAction()

                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = "Case deleted successfully."
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to delete case: ${getErrorMessage(e)}",
                        successMessage = null
                    )
                }
            }
        }
    }

    fun updateRecoveryStatus(
        id: Int,
        status: RecoveryStatus,
        note: String = ""
    ) {
        viewModelScope.launch {
            try {
                val result = repository.updateRecoveryStatus(
                    id = id,
                    newStatus = status,
                    note = note
                )

                when (result) {
                    is RecoveryStatusUpdateResult.Success -> {
                        refreshCasesAfterAction()
                        loadRecoveryEvents()

                        _uiState.update {
                            it.copy(
                                errorMessage = null,
                                successMessage =
                                    "Recovery status updated: " +
                                            "${result.previousStatus.displayName} → " +
                                            result.newStatus.displayName
                            )
                        }
                    }

                    RecoveryStatusUpdateResult.NoChange -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = null,
                                successMessage =
                                    "Status is already set to ${status.displayName}."
                            )
                        }
                    }

                    RecoveryStatusUpdateResult.CaseNotFound -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = "Case not found.",
                                successMessage = null
                            )
                        }
                    }

                    is RecoveryStatusUpdateResult.InvalidTransition -> {
                        _uiState.update {
                            it.copy(
                                errorMessage =
                                    "Cannot change status from " +
                                            "${result.currentStatus.displayName} to " +
                                            "${result.requestedStatus.displayName}.",
                                successMessage = null
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage =
                            "Failed to update status: ${getErrorMessage(e)}",
                        successMessage = null
                    )
                }
            }
        }
    }

    fun toggleBookmark(id: Int) {
        viewModelScope.launch {
            try {
                repository.toggleBookmark(id)
                refreshCasesAfterAction()
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage =
                            "Failed to update bookmark: ${getErrorMessage(e)}"
                    )
                }
            }
        }
    }

    fun loadRecoveryEvents() {
        recoveryEventsObservationJob?.cancel()

        recoveryEventsObservationJob = viewModelScope.launch {
            try {
                repository.getAllRecoveryEvents()

                repository.observeRecoveryEvents().collect { events ->
                    _uiState.update {
                        it.copy(recoveryEvents = events)
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(errorMessage = getErrorMessage(e))
                }
            }
        }
    }

    fun loadRecoveryHistory(caseId: Int) {
        recoveryEventsObservationJob?.cancel()

        recoveryEventsObservationJob = viewModelScope.launch {
            try {
                repository.getRecoveryHistory(caseId)

                repository.observeRecoveryHistory(caseId).collect { events ->
                    _uiState.update {
                        it.copy(recoveryEvents = events)
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(errorMessage = getErrorMessage(e))
                }
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    fun clearSuccessMessage() {
        _uiState.update {
            it.copy(successMessage = null)
        }
    }

    fun clearSaveCompleted() {
        _uiState.update {
            it.copy(saveCompleted = false)
        }
    }

    private fun getErrorMessage(e: Exception): String {
        return when (e) {
            is IOException ->
                "Cannot connect to the server. Check your connection and backend."

            is HttpException ->
                "Server error: ${e.code()} ${e.message()}"

            else ->
                e.localizedMessage ?: "An unexpected error occurred."
        }
    }
}