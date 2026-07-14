package com.leroyfabbri.wfbuildrecommender.data.local

import com.leroyfabbri.wfbuildrecommender.R

fun categoryIcon(category: ModCategory): Int = when (category) {
    ModCategory.WARFRAME -> R.drawable.mod_category_warframe
    ModCategory.PRIMARY -> R.drawable.mod_category_primary
    ModCategory.SECONDARY -> R.drawable.mod_category_secondary
    ModCategory.MELEE -> R.drawable.mod_category_melee
}
