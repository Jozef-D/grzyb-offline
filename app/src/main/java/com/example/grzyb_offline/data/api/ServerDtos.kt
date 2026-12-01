package com.example.grzyb_offline.data.api

import com.example.grzyb_offline.domain.model.Category
import com.example.grzyb_offline.domain.model.Prediction
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PredictionResponseDto(
    @SerialName("task_id") val taskId: String? = null,
    val status: String? = null,
    val model: String? = null,
    @SerialName("wezel") val node: String? = null,
    @SerialName("czas_ms") val timeMs: Long? = null,
    @SerialName("predykcje") val predictions: List<PredictionDto> = emptyList(),
    @SerialName("ostrzezenie") val warning: String? = null,
)

@Serializable
data class PredictionDto(
    @SerialName("gbif_key") val gbifKey: Long,
    @SerialName("nazwa_lac") val nameLat: String,
    @SerialName("nazwa_pl") val namePl: String? = null,
    val p: Double,
    @SerialName("toksycznosc") val category: String? = null,
)

fun PredictionDto.toDomain() = Prediction(
    gbifKey = gbifKey,
    namePl = namePl ?: nameLat,
    nameLat = nameLat,
    p = p,
    category = Category.fromCode(category),
)