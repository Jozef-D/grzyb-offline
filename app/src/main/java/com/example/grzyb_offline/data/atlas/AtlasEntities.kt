package com.example.grzyb_offline.data.atlas

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "species")
data class SpeciesEntity(
    @PrimaryKey val gbifKey: Long,
    val nameLat: String,
    val namePl: String?,
    val genus: String?,
    val family: String?,
    val category: String,
    val description: String?,
    val habitat: String?,
    val monthFrom: Int?,
    val monthTo: Int?,
    val preparation: String?,
)

@Entity(
    tableName = "species_image",
    foreignKeys = [ForeignKey(
        entity = SpeciesEntity::class, parentColumns = ["gbifKey"], childColumns = ["gbifKey"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index(value = ["gbifKey"])],
)
data class SpeciesImageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gbifKey: Long,
    val path: String,
    val author: String?,
    val license: String?,
    val sourceUrl: String?,
)

@Entity(
    tableName = "lookalike",
    primaryKeys = ["gbifKey", "lookalikeKey"],
    foreignKeys = [
        ForeignKey(entity = SpeciesEntity::class, parentColumns = ["gbifKey"], childColumns = ["gbifKey"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SpeciesEntity::class, parentColumns = ["gbifKey"], childColumns = ["lookalikeKey"],
            onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index(value = ["lookalikeKey"])],
)
data class LookalikeEntity(
    val gbifKey: Long,
    val lookalikeKey: Long,
    val note: String?,
)

@Entity(tableName = "atlas_meta")
data class AtlasMetaEntity(
    @PrimaryKey val metaKey: String,
    val metaValue: String,
)

data class SpeciesWithDetails(
    @Embedded val species: SpeciesEntity,
    @Relation(parentColumn = "gbifKey", entityColumn = "gbifKey")
    val images: List<SpeciesImageEntity>,
    @Relation(
        parentColumn = "gbifKey", entityColumn = "gbifKey",
        associateBy = Junction(LookalikeEntity::class, parentColumn = "gbifKey", entityColumn = "lookalikeKey"),
    )
    val lookalikes: List<SpeciesEntity>,
)