package com.rzerodev.kernos.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun daData(data: LocalDate): Long = data.toEpochDay()

    @TypeConverter
    fun aData(giorni: Long): LocalDate = LocalDate.ofEpochDay(giorni)
}