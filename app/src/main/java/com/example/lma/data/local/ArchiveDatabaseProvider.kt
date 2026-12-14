package com.example.lma.data.local

import android.content.Context
import androidx.room.Room

object ArchiveDatabaseProvider {

    @Volatile
    private var INSTANCE: ArchiveDatabase? = null

    fun getDatabase(context: Context): ArchiveDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                ArchiveDatabase::class.java,
                "archive_database"
            ).build().also {
                INSTANCE = it
            }
        }
    }
}