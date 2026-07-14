package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ModCategory {
    WARFRAME,
    PRIMARY,
    SECONDARY,
    MELEE
}

enum class Polarity {
    MADURAI,
    VAZARIN,
    NARAMON,
    ZENURIK,
    UMBRA,
    NONE
}

@Entity(tableName = "mods")
data class Mod(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: ModCategory,
    val polarity: Polarity,
    val drainCost: Int,
    val description: String
)
