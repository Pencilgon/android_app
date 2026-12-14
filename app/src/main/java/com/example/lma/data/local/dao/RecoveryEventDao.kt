package com.example.lma.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lma.data.local.entity.RecoveryEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryEventDao {

    @Query("SELECT * FROM recovery_events ORDER BY createdAt DESC")
    fun getAllEvents(): Flow<List<RecoveryEventEntity>>

    @Query("SELECT * FROM recovery_events ORDER BY createdAt DESC")
    suspend fun getAllEventsOnce(): List<RecoveryEventEntity>

    @Query("SELECT * FROM recovery_events WHERE mediaCaseId = :caseId ORDER BY createdAt DESC")
    fun getEventsForCase(caseId: Int): Flow<List<RecoveryEventEntity>>

    @Query("SELECT * FROM recovery_events WHERE mediaCaseId = :caseId ORDER BY createdAt DESC")
    suspend fun getEventsForCaseOnce(caseId: Int): List<RecoveryEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<RecoveryEventEntity>)

    @Query("DELETE FROM recovery_events WHERE mediaCaseId = :caseId")
    suspend fun deleteEventsForCase(caseId: Int)

    @Query("DELETE FROM recovery_events")
    suspend fun deleteAllEvents()
}