package com.example.grzyb_offline.data.atlas

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AtlasDao {
    @Transaction
    @Query("SELECT * FROM species WHERE gbifKey = :key")
    suspend fun byKey(key: Long): SpeciesWithDetails?

    @Query("SELECT * FROM species WHERE gbifKey IN (:keys)")
    suspend fun byKeys(keys: List<Long>): List<SpeciesEntity>

    @Query("""SELECT * FROM species
              WHERE namePl LIKE '%' || :q || '%' OR nameLat LIKE '%' || :q || '%'
              ORDER BY nameLat""")
    fun search(q: String): Flow<List<SpeciesEntity>>

    @Query("SELECT COUNT(*) FROM species")
    suspend fun count(): Int

    @Query("SELECT metaValue FROM atlas_meta WHERE metaKey = :key")
    suspend fun meta(key: String): String?
}