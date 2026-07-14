package com.leroyfabbri.wfbuildrecommender.data.local

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromModCategory(category: ModCategory): String = category.name

    @TypeConverter
    fun toModCategory(value: String): ModCategory = ModCategory.valueOf(value)

    @TypeConverter
    fun fromPolarity(polarity: Polarity): String = polarity.name

    @TypeConverter
    fun toPolarity(value: String): Polarity = Polarity.valueOf(value)
}
