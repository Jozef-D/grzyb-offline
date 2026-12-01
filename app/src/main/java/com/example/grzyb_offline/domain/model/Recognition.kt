package com.example.grzyb_offline.domain.model

enum class Category(val code: String, val label: String, val dangerLevel: Int) {
    VERY_POISONOUS("very_poisonous", "śmiertelnie trujący", 6),
    POISONOUS("poisonous", "trujący", 5),
    PSYCHOACTIVE("psychoactive", "psychoaktywny", 5),
    CAUTION("caution", "uwaga", 4),
    UNKNOWN("unknown", "nieznany", 4),
    INEDIBLE("inedible", "niejadalny", 3),
    EDIBLE("edible", "jadalny", 0);

    companion object {
        fun fromCode(code: String?): Category = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

enum class ModelSource { SERVER, LOCAL;
    companion object {
        fun fromName(name: String): ModelSource = entries.firstOrNull { it.name == name } ?: LOCAL
    }
}

data class Prediction(
    val gbifKey: Long,
    val namePl: String,
    val nameLat: String,
    val p: Double,
    val category: Category,
)

data class Recognition(
    val id: Long = 0,
    val imagePath: String,
    val dateMs: Long,
    val model: ModelSource,
    val predictions: List<Prediction>,
) {
    val top get() = predictions.firstOrNull()
    val warning get() = predictions.maxByOrNull { it.category.dangerLevel }?.category
}
