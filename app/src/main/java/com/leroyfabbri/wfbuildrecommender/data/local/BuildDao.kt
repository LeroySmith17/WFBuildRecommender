package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuild(build: Build): Long

    @Delete
    suspend fun deleteBuild(build: Build)

    @Query("UPDATE builds SET isFavorite = :isFavorite WHERE id = :buildId")
    suspend fun setFavorite(buildId: Int, isFavorite: Boolean)

    @Transaction
    @Query("SELECT * FROM builds ORDER BY createdAt DESC")
    fun getAllBuildsWithMods(): Flow<List<BuildWithMods>>

    @Transaction
    @Query("SELECT * FROM builds WHERE id = :buildId")
    fun getBuildWithMods(buildId: Int): Flow<BuildWithMods?>

    @Transaction
    @Query("SELECT * FROM builds WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteBuilds(): Flow<List<BuildWithMods>>

    // Ricerca per nome
    @Transaction
    @Query(
        """
        SELECT * FROM builds 
        WHERE name LIKE '%' || :query || '%' 
           OR targetName LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
        """
    )
    fun searchBuilds(query: String): Flow<List<BuildWithMods>>

    @Transaction
    @Query("SELECT * FROM builds WHERE targetCategory = :category ORDER BY createdAt DESC")
    fun getBuildsByCategory(category: ModCategory): Flow<List<BuildWithMods>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun equipMod(crossRef: BuildModCrossRef)

    @Query("DELETE FROM build_mod_cross_ref WHERE buildId = :buildId AND modId = :modId")
    suspend fun unequipMod(buildId: Int, modId: Int)

    @Query("DELETE FROM build_mod_cross_ref WHERE buildId = :buildId")
    suspend fun clearModsForBuild(buildId: Int)
}
