package com.example.grzyb_offline.data.local

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ModelMeta(
    val version: String,
    @SerialName("input_size") val inputSize: Int,
    val layout: String = "NCHW",
    @SerialName("resize_mode") val resizeMode: String = "center_crop",
    @SerialName("resize_short") val resizeShort: Int? = null,
    val mean: List<Float> = listOf(0.485f, 0.456f, 0.406f),
    val std: List<Float> = listOf(0.229f, 0.224f, 0.225f),
    val temperature: Float = 1f,
    val classes: List<Long>,
)