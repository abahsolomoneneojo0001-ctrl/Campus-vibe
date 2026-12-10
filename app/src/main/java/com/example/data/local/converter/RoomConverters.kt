package com.example.data.local.converter

import androidx.room.TypeConverter

/**
 * Room TypeConverters for persisting complex types such as List<String> into SQLite.
 */
class RoomConverters {

  private val delimiter = "||--||"

  @TypeConverter
  fun fromStringList(value: List<String>?): String {
    return value?.joinToString(delimiter) ?: ""
  }

  @TypeConverter
  fun toStringList(value: String?): List<String> {
    if (value.isNullOrBlank()) return emptyList()
    return value.split(delimiter).filter { it.isNotBlank() }
  }
}
