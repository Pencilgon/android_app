package com.example.lma.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lma.data.local.entity.MediaCaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaCaseDao {

    @Query("SELECT * FROM media_cases ORDER BY id DESC")
    fun getAllCases(): Flow<List<MediaCaseEntity>>

    @Query("SELECT * FROM media_cases ORDER BY id DESC")
    suspend fun getAllCasesOnce(): List<MediaCaseEntity>

    @Query("SELECT * FROM media_cases WHERE id = :id")
    suspend fun getCaseById(id: Int): MediaCaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCases(cases: List<MediaCaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(mediaCase: MediaCaseEntity)

    @Query("DELETE FROM media_cases")
    suspend fun deleteAllCases()

    @Query("DELETE FROM media_cases WHERE id = :id")
    suspend fun deleteCaseById(id: Int)
}