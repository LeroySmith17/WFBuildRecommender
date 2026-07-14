package com.leroyfabbri.wfbuildrecommender.data.repository

import com.leroyfabbri.wfbuildrecommender.data.local.Build
import com.leroyfabbri.wfbuildrecommender.data.local.BuildDao
import com.leroyfabbri.wfbuildrecommender.data.local.BuildModCrossRef
import com.leroyfabbri.wfbuildrecommender.data.local.BuildWithMods
import com.leroyfabbri.wfbuildrecommender.data.local.Mod
import com.leroyfabbri.wfbuildrecommender.data.local.ModDao
import kotlinx.coroutines.flow.Flow

class BuildRepository(
    private val buildDao: BuildDao,
    private val modDao: ModDao
) {

    fun getAllMods(): Flow<List<Mod>> = modDao.getAllMods()

    fun getAllBuilds(): Flow<List<BuildWithMods>> = buildDao.getAllBuildsWithMods()

    fun getFavoriteBuilds(): Flow<List<BuildWithMods>> = buildDao.getFavoriteBuilds()

    fun getBuild(buildId: Int): Flow<BuildWithMods?> = buildDao.getBuildWithMods(buildId)

    fun searchBuilds(query: String): Flow<List<BuildWithMods>> =
        if (query.isBlank()) getAllBuilds() else buildDao.searchBuilds(query)

    suspend fun setFavorite(buildId: Int, isFavorite: Boolean) =
        buildDao.setFavorite(buildId, isFavorite)

    suspend fun deleteBuild(build: Build) = buildDao.deleteBuild(build)

    suspend fun saveBuild(build: Build, equippedModIds: Set<Int>): Long {
        val newId = buildDao.insertBuild(build)
        val resolvedId = if (build.id == 0) newId.toInt() else build.id

        buildDao.clearModsForBuild(resolvedId)
        equippedModIds.forEach { modId ->
            buildDao.equipMod(BuildModCrossRef(buildId = resolvedId, modId = modId))
        }
        return resolvedId.toLong()
    }
}
