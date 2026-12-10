package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.converter.RoomConverters
import com.example.data.local.dao.CampusEventDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.entity.CampusEventEntity
import com.example.data.local.entity.UserProfileEntity

/**
 * Room Database for local persistence of student profiles and campus events.
 */
@Database(
  entities = [
    UserProfileEntity::class,
    CampusEventEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class CampusDatabase : RoomDatabase() {

  abstract fun userProfileDao(): UserProfileDao
  abstract fun campusEventDao(): CampusEventDao

  companion object {
    @Volatile
    private var INSTANCE: CampusDatabase? = null

    fun getDatabase(context: Context): CampusDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          CampusDatabase::class.java,
          "campus_vibe.db"
        )
          .fallbackToDestructiveMigration(dropAllTables = false)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
