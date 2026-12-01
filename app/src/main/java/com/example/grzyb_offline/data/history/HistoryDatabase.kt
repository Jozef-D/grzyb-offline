package com.example.grzyb_offline.data.history

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RecognitionEntity::class, PredictionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
}