package com.example.grzyb_offline.data.history

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "recognition")
data class RecognitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imgPath: String,
    val dateMs: Long,
    val model: String,
)
@Entity(
    tableName = "prediction",
    foreignKeys = [ForeignKey(
        entity = RecognitionEntity::class,
        parentColumns = ["id"],
        childColumns = ["recognitionId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index(value = ["recognitionId"])],
)
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recognitionId: Long = 0,
    val position: Int,
    val gbifKey: Long,
    val namePl: String,
    val nameLat: String,
    val p: Double,
    val category: String,
)

data class RecognitionWithPredictions(
    @Embedded val recognition: RecognitionEntity,
    @Relation(parentColumn = "id", entityColumn = "recognitionId")
    val predictions: List<PredictionEntity>,
)
