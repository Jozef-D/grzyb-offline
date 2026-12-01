package com.example.grzyb_offline.data.atlas

import com.example.grzyb_offline.domain.model.Category
import com.example.grzyb_offline.domain.model.Prediction
import com.example.grzyb_offline.domain.model.Species
import com.example.grzyb_offline.domain.model.SpeciesImage
import com.example.grzyb_offline.domain.model.SpeciesRef
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AtlasRepository(private val dao: AtlasDao) {

    suspend fun get(gbifKey: Long): Species? = dao.byKey(gbifKey)?.toDomain()

    fun search(query: String): Flow<List<SpeciesRef>> =
        dao.search(query).map { list -> list.map { it.toRef() } }

    suspend fun version(): String? = dao.meta("version")


    suspend fun toPredictions(scores: List<Pair<Long, Double>>): List<Prediction> {
        val found = dao.byKeys(scores.map { it.first }).associateBy { it.gbifKey }
        return scores.map { (key, p) ->
            val s = found[key]
            Prediction(
                gbifKey = key,
                namePl = s?.namePl ?: s?.nameLat ?: "Nieznany gatunek",
                nameLat = s?.nameLat ?: "?",
                p = p,
                category = Category.fromCode(s?.category),
            )
        }
    }
    suspend fun enrich(predictions: List<Prediction>): List<Prediction> {
        val found = dao.byKeys(predictions.map { it.gbifKey }).associateBy { it.gbifKey }
        return predictions.map { p ->
            val s = found[p.gbifKey] ?: return@map p
            p.copy(
                namePl = s.namePl ?: s.nameLat,
                nameLat = s.nameLat,
                category = safer(Category.fromCode(s.category), p.category),
            )
        }
    }

    private fun safer(a: Category, b: Category): Category = when {
        a == Category.UNKNOWN -> b
        b == Category.UNKNOWN -> a
        else -> maxOf(a, b, compareBy { it.dangerLevel })
    }
}

private fun SpeciesEntity.toRef() = SpeciesRef(gbifKey, nameLat, namePl, Category.fromCode(category))
private fun SpeciesWithDetails.toDomain() = Species(
    gbifKey = species.gbifKey, nameLat = species.nameLat, namePl = species.namePl,
    genus = species.genus, family = species.family, category = Category.fromCode(species.category),
    description = species.description, habitat = species.habitat,
    monthFrom = species.monthFrom, monthTo = species.monthTo, preparation = species.preparation,
    images = images.map { SpeciesImage(it.path, it.author, it.license) },
    lookalikes = lookalikes.map { it.toRef() },
)