package com.example.grzyb_offline.data.history

import com.example.grzyb_offline.domain.model.Category
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Prediction
import com.example.grzyb_offline.domain.model.Recognition

fun RecognitionWithPredictions.toDomain() = Recognition(
    id = recognition.id,
    imagePath = recognition.imgPath,
    dateMs = recognition.dateMs,
    model = ModelSource.fromName(recognition.model),
    predictions = predictions.sortedBy { it.position }.map { it.toDomain() },
)

fun PredictionEntity.toDomain() = Prediction(
    gbifKey = gbifKey, namePl = namePl, nameLat = nameLat, p = p,
    category = Category.fromCode(category),
)

fun Recognition.toEntity() = RecognitionEntity(
    id = id, imgPath = imagePath, dateMs = dateMs, model = model.name,
)

fun Prediction.toEntity(position: Int) = PredictionEntity(
    position = position, gbifKey = gbifKey, namePl = namePl, nameLat = nameLat,
    p = p, category = category.code,
)