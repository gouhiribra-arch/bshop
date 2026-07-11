package com.posapp.data

import androidx.room.TypeConverter
import com.posapp.data.entity.StockMovementType

class Converters {
    @TypeConverter
    fun fromMovementType(type: StockMovementType): String = type.name

    @TypeConverter
    fun toMovementType(value: String): StockMovementType = StockMovementType.valueOf(value)
}
