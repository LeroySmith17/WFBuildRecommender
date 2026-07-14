package com.leroyfabbri.wfbuildrecommender.data.local

import com.leroyfabbri.wfbuildrecommender.R

object MeleeWeaponCatalog {
    val entries: List<WeaponInfo> = listOf(
        WeaponInfo("Arca Titron", R.drawable.melee_arcatitron),
        WeaponInfo("Bo", R.drawable.melee_bo),
        WeaponInfo("Cronus", R.drawable.melee_cronus),
        WeaponInfo("Glaive", R.drawable.melee_glaive),
        WeaponInfo("Hespar", R.drawable.melee_hespar),
        WeaponInfo("Kama", R.drawable.melee_kama),
        WeaponInfo("Nikana", R.drawable.melee_nikana),
        WeaponInfo("War", R.drawable.melee_war)
    )

    val names: List<String> = entries.map { it.name }
}