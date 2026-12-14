package com.example.lma.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lma.data.local.dao.MediaCaseDao
import com.example.lma.data.local.dao.RecoveryEventDao
import com.example.lma.data.local.entity.MediaCaseEntity
import com.example.lma.data.local.entity.RecoveryEventEntity

@Database(
    entities = [
        MediaCaseEntity::class,
        RecoveryEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ArchiveDatabase : RoomDatabase() {

    abstract fun mediaCaseDao(): MediaCaseDao

    abstract fun recoveryEventDao(): RecoveryEventDao
}