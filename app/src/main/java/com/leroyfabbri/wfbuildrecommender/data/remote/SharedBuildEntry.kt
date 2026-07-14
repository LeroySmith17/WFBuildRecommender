package com.leroyfabbri.wfbuildrecommender.data.remote

data class SharedBuildEntry(
    val id: String = "",
    val buildName: String = "",
    val targetCategory: String = "",
    val targetName: String = "",
    val modNames: List<String> = emptyList(),
    val country: String = "",
    val sharedAt: Long = System.currentTimeMillis()
)
