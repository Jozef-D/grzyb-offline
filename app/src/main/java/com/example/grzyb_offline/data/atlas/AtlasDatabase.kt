package com.example.grzyb_offline.data.atlas

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SpeciesEntity::class, SpeciesImageEntity::class, LookalikeEntity::class, AtlasMetaEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun atlasDao(): AtlasDao
}