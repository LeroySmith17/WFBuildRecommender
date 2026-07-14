package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "build_mod_cross_ref",
    primaryKeys = ["buildId", "modId"],
    foreignKeys = [
        ForeignKey(
            entity = Build::class,
            parentColumns = ["id"],
            childColumns = ["buildId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Mod::class,
            parentColumns = ["id"],
            childColumns = ["modId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("buildId"), Index("modId")]
)
data class BuildModCrossRef(
    val buildId: Int,
    val modId: Int
)
