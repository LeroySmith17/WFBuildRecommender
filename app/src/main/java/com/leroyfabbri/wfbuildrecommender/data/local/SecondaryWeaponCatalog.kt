package com.leroyfabbri.wfbuildrecommender.data.local

import com.leroyfabbri.wfbuildrecommender.R

object SecondaryWeaponCatalog {
    val entries: List<WeaponInfo> = listOf(
        WeaponInfo("Akarius", R.drawable.secondary_akarius),
        WeaponInfo("Aksomati", R.drawable.secondary_aksomati),
        WeaponInfo("Euphona Prime", R.drawable.secondary_euphonaprime),
        WeaponInfo("Furis", R.drawable.secondary_furis),
        WeaponInfo("Laetum", R.drawable.secondary_laetum),
        WeaponInfo("Lato", R.drawable.secondary_lato),
        WeaponInfo("Nukor", R.drawable.secondary_nukor),
        WeaponInfo("Pandero", R.drawable.secondary_pandero)


    )

    val names: List<String> = entries.map { it.name }
}