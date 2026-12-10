package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.CampusEventEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for CampusEventEntity operations.
 */
@Dao
interface CampusEventDao {

  @Query("SELECT * FROM campus_events ORDER BY eventTimestamp ASC")
  fun getAllEventsFlow(): Flow<List<CampusEventEntity>>

  @Query("SELECT * FROM campus_events WHERE campus = :campus ORDER BY eventTimestamp ASC")
  fun getEventsByCampusFlow(campus: String): Flow<List<CampusEventEntity>>

  @Query("SELECT * FROM campus_events WHERE category = :category ORDER BY eventTimestamp ASC")
  fun getEventsByCategoryFlow(category: String): Flow<List<CampusEventEntity>>

  @Query("SELECT * FROM campus_events WHERE id = :eventId LIMIT 1")
  fun getEventByIdFlow(eventId: String): Flow<CampusEventEntity?>

  @Query("SELECT * FROM campus_events WHERE isAttending = 1")
  fun getAttendingEventsFlow(): Flow<List<CampusEventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: CampusEventEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvents(events: List<CampusEventEntity>)

  @Query("UPDATE campus_events SET isAttending = :isAttending, attendeeCount = attendeeCount + :delta WHERE id = :eventId")
  suspend fun updateAttendance(eventId: String, isAttending: Boolean, delta: Int)

  @Query("DELETE FROM campus_events WHERE id = :eventId")
  suspend fun deleteEvent(eventId: String)

  @Query("DELETE FROM campus_events")
  suspend fun clearAllEvents()
}
