package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.annotation.DrawableRes

interface CatalogEntry {
    val name: String
    @get:DrawableRes val imageRes: Int
}
