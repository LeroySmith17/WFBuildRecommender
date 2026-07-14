package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.annotation.DrawableRes
import com.leroyfabbri.wfbuildrecommender.R

data class WarframeInfo(
    override val name: String,
    @param:DrawableRes override val imageRes: Int
) : CatalogEntry

object WarframeCatalog {
    val entries: List<WarframeInfo> = listOf(
        WarframeInfo("Excalibur", R.drawable.warframe_excalibur),
        WarframeInfo("Mag", R.drawable.warframe_mag),
        WarframeInfo("Volt", R.drawable.warframe_volt),
        WarframeInfo("Rhino", R.drawable.warframe_rhino),
        WarframeInfo("Loki", R.drawable.warframe_loki),
        WarframeInfo("Nova", R.drawable.warframe_nova),
        WarframeInfo("Frost", R.drawable.warframe_frost),
        WarframeInfo("Ash", R.drawable.warframe_ash)
    )

    val names: List<String> = entries.map { it.name }
}
