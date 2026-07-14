package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class BuildWithMods(
    @Embedded
    val build: Build,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = BuildModCrossRef::class,
            parentColumn = "buildId",
            entityColumn = "modId"
        )
    )
    val mods: List<Mod>
)
