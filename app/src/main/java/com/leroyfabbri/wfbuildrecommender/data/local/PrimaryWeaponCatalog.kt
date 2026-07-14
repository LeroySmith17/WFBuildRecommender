package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.annotation.DrawableRes
import com.leroyfabbri.wfbuildrecommender.R

data class WeaponInfo(
    override val name: String,
    @param:DrawableRes override val imageRes: Int
) : CatalogEntry

object PrimaryWeaponCatalog {
    val entries: List<WeaponInfo> = listOf(
        WeaponInfo("Boltor", R.drawable.primary_boltor),
        WeaponInfo("Braton", R.drawable.primary_braton),
        WeaponInfo("Latron", R.drawable.primary_latron),
        WeaponInfo("Opticor", R.drawable.primary_opticor),
        WeaponInfo("Paris", R.drawable.primary_paris),
        WeaponInfo("Sobek", R.drawable.primary_sobek),
        WeaponInfo("Soma", R.drawable.primary_soma),
        WeaponInfo("Tigris", R.drawable.primary_tigris)

    )

    val names: List<String> = entries.map { it.name }
}