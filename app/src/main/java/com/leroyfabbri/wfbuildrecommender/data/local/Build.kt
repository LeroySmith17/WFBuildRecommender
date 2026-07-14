package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * check se la build è di un Warframe o un'arma tramite targetCategory
 */
@Entity(tableName = "builds")
data class Build(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val targetCategory: ModCategory,
    val targetName: String,
    val notes: String = "",
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)
