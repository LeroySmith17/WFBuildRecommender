package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ModDao {

    // Usato solo dal seed iniziale del database, l'utente non crea mod nuove
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(mods: List<Mod>)

    @Query("SELECT * FROM mods ORDER BY category, name")
    fun getAllMods(): Flow<List<Mod>>

    @Query("SELECT * FROM mods WHERE category = :category ORDER BY name")
    fun getModsByCategory(category: ModCategory): Flow<List<Mod>>

    @Query("SELECT COUNT(*) FROM mods")
    suspend fun count(): Int
}
