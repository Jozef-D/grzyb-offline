package com.example.grzyb_offline.data.history

import com.example.grzyb_offline.domain.model.Recognition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(private val dao: HistoryDao) {

    val all: Flow<List<Recognition>> = dao.all().map { list -> list.map { it.toDomain() } }

    fun byId(id: Long): Flow<Recognition?> = dao.byId(id).map { it?.toDomain() }

    suspend fun save(recognition: Recognition): Long =
        dao.save(
            recognition.toEntity(),
            recognition.predictions.mapIndexed { i, p -> p.toEntity(position = i + 1) },
        )

    suspend fun delete(id: Long) = dao.deleteById(id)
}