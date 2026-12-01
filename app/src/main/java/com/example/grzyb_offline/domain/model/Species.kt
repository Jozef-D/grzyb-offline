package com.example.grzyb_offline.domain.model

data class SpeciesImage(val assetPath: String, val author: String?, val license: String?)

data class SpeciesRef(val gbifKey: Long, val nameLat: String, val namePl: String?, val category: Category)

data class Species(
    val gbifKey: Long,
    val nameLat: String,
    val namePl: String?,
    val genus: String?,
    val family: String?,
    val category: Category,
    val description: String?,
    val habitat: String?,
    val monthFrom: Int?,
    val monthTo: Int?,
    val preparation: String?,
    val images: List<SpeciesImage>,
    val lookalikes: List<SpeciesRef>,
)