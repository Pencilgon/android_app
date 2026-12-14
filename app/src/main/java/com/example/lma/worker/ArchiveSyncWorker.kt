package com.example.lma.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.lma.data.ArchiveRepository
import com.example.lma.data.local.ArchiveDatabaseProvider
import com.example.lma.data.remote.RetrofitClient
import com.example.lma.notification.NotificationHelper
import retrofit2.HttpException
import java.io.IOException

class ArchiveSyncWorker(
    context: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            val context = applicationContext

            val database = ArchiveDatabaseProvider.getDatabase(context)

            val repository = ArchiveRepository(
                api = RetrofitClient.getArchiveApi(context),
                mediaCaseDao = database.mediaCaseDao(),
                recoveryEventDao = database.recoveryEventDao()
            )

            val currentIds = repository.syncArchiveCases().toSet()

            val preferences = context.getSharedPreferences(
                "archive_sync_preferences",
                Context.MODE_PRIVATE
            )

            val hasBaseline = preferences.contains("known_case_ids")

            val previousIds = preferences
                .getStringSet("known_case_ids", emptySet())
                .orEmpty()
                .toSet()
                .mapNotNull { it.toIntOrNull() }
                .toSet()

            val newCases = if (hasBaseline) {
                currentIds - previousIds
            } else {
                emptySet()
            }

            preferences.edit()
                .putStringSet(
                    "known_case_ids",
                    currentIds.map { it.toString() }.toSet()
                )
                .commit()

            if (newCases.isNotEmpty()) {
                NotificationHelper.showNewCasesNotification(
                    context = context,
                    count = newCases.size
                )
            }

            Result.success()

        } catch (e: IOException) {
            Result.retry()
        } catch (e: HttpException) {
            if (e.code() >= 500) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
}