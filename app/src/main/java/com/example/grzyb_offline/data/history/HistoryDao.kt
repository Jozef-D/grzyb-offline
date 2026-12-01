package com.example.grzyb_offline.data.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class HistoryDao {

    @Transaction
    @Query("SELECT * FROM recognition ORDER BY dateMs DESC")
    abstract fun all(): Flow<List<RecognitionWithPredictions>>

    @Transaction
    @Query("SELECT * FROM recognition WHERE id = :id")
    abstract fun byId(id: Long): Flow<RecognitionWithPredictions?>

    @Insert
    abstract suspend fun insertRecognition(recognition: RecognitionEntity): Long

    @Insert
    abstract suspend fun insertPredictions(predictions: List<PredictionEntity>)

    @Query("DELETE FROM recognition WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM prediction")
    abstract suspend fun countPredictions(): Int

    @Transaction
    open suspend fun save(recognition: RecognitionEntity, predictions: List<PredictionEntity>): Long {
        val id = insertRecognition(recognition)
        insertPredictions(predictions.map { it.copy(recognitionId = id) })
        return id
    }
}