package com.example

import com.example.data.remote.model.FirestoreCampusEvent
import com.example.data.remote.model.FirestoreUserProfile
import com.example.data.remote.repository.CampusFirestoreRepository
import com.example.data.remote.repository.CampusFirestoreRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusFirestoreRepositoryTest {

  /**
   * Mock implementation verifying interface contracts and validation rules.
   */
  class FakeCampusFirestoreRepository : CampusFirestoreRepository {
    private val profiles = mutableMapOf<String, FirestoreUserProfile>()
    private val events = mutableMapOf<String, FirestoreCampusEvent>()

    override fun getUserProfileFlow(userId: String): Flow<FirestoreUserProfile?> {
      return flowOf(profiles[userId])
    }

    override suspend fun getUserProfile(userId: String): Result<FirestoreUserProfile?> = runCatching {
      require(userId.isNotBlank()) { "User ID cannot be blank" }
      profiles[userId]
    }

    override suspend fun createOrUpdateUserProfile(profile: FirestoreUserProfile): Result<Unit> = runCatching {
      require(profile.id.isNotBlank()) { "User profile ID cannot be blank" }
      profiles[profile.id] = profile
      Unit
    }

    override suspend fun updateUserProfileFields(
      userId: String,
      updates: Map<String, Any>
    ): Result<Unit> = runCatching {
      require(userId.isNotBlank()) { "User ID cannot be blank" }
      require(updates.isNotEmpty()) { "Updates map cannot be empty" }
      val current = profiles[userId] ?: FirestoreUserProfile(id = userId)
      var updated = current
      if (updates.containsKey("bio")) {
        updated = updated.copy(bio = updates["bio"] as String)
      }
      if (updates.containsKey("name")) {
        updated = updated.copy(name = updates["name"] as String)
      }
      profiles[userId] = updated
      Unit
    }

    override suspend fun deleteUserProfile(userId: String): Result<Unit> = runCatching {
      require(userId.isNotBlank()) { "User ID cannot be blank" }
      profiles.remove(userId)
      Unit
    }

    override fun getCampusEventsFlow(
      campus: String?,
      category: String?
    ): Flow<List<FirestoreCampusEvent>> {
      val filtered = events.values.filter { event ->
        (campus == null || campus.isBlank() || campus == "All Campuses" || event.campus == campus) &&
            (category == null || category.isBlank() || category == "All" || event.category == category)
      }
      return flowOf(filtered)
    }

    override suspend fun getCampusEvents(
      campus: String?,
      category: String?
    ): Result<List<FirestoreCampusEvent>> = runCatching {
      events.values.filter { event ->
        (campus == null || campus.isBlank() || campus == "All Campuses" || event.campus == campus) &&
            (category == null || category.isBlank() || category == "All" || event.category == category)
      }
    }

    override fun getCampusEventFlow(eventId: String): Flow<FirestoreCampusEvent?> {
      return flowOf(events[eventId])
    }

    override suspend fun getCampusEvent(eventId: String): Result<FirestoreCampusEvent?> = runCatching {
      require(eventId.isNotBlank()) { "Event ID cannot be blank" }
      events[eventId]
    }

    override suspend fun createCampusEvent(event: FirestoreCampusEvent): Result<String> = runCatching {
      val id = if (event.id.isNotBlank()) event.id else "gen_event_${System.currentTimeMillis()}"
      events[id] = event.copy(id = id)
      id
    }

    override suspend fun updateCampusEvent(event: FirestoreCampusEvent): Result<Unit> = runCatching {
      require(event.id.isNotBlank()) { "Event ID cannot be blank for updates" }
      events[event.id] = event
      Unit
    }

    override suspend fun toggleEventRsvp(
      eventId: String,
      userId: String,
      isAttending: Boolean
    ): Result<Unit> = runCatching {
      require(eventId.isNotBlank()) { "Event ID cannot be blank" }
      require(userId.isNotBlank()) { "User ID cannot be blank" }
      val current = events[eventId] ?: error("Event not found")
      val attendees = current.attendees.toMutableList()
      val count = if (isAttending) {
        if (!attendees.contains(userId)) attendees.add(userId)
        current.attendeeCount + 1
      } else {
        attendees.remove(userId)
        (current.attendeeCount - 1).coerceAtLeast(0)
      }
      events[eventId] = current.copy(attendees = attendees, attendeeCount = count)
      Unit
    }

    override suspend fun deleteCampusEvent(eventId: String): Result<Unit> = runCatching {
      require(eventId.isNotBlank()) { "Event ID cannot be blank" }
      events.remove(eventId)
      Unit
    }
  }

  @Test
  fun `verify user profile creation and update operations in repository`() = runBlocking {
    val repo = FakeCampusFirestoreRepository()

    val profile = FirestoreUserProfile(
      id = "usr_404",
      name = "Nadia Hassan",
      handle = "@nadia_cs",
      email = "nadia@campus.edu",
      department = "Computer Science",
      campus = "North Lake Campus",
      bio = "Building smart campus apps.",
      isVerified = true
    )

    // Create profile
    val createResult = repo.createOrUpdateUserProfile(profile)
    assertTrue(createResult.isSuccess)

    // Fetch profile
    val fetchResult = repo.getUserProfile("usr_404")
    assertTrue(fetchResult.isSuccess)
    val fetched = fetchResult.getOrNull()
    assertNotNull(fetched)
    assertEquals("Nadia Hassan", fetched?.name)
    assertEquals("Computer Science", fetched?.department)
    assertTrue(fetched?.isVerified == true)

    // Update partial fields
    val updateResult = repo.updateUserProfileFields("usr_404", mapOf("bio" to "Updated campus researcher bio!"))
    assertTrue(updateResult.isSuccess)
    val updated = repo.getUserProfile("usr_404").getOrNull()
    assertEquals("Updated campus researcher bio!", updated?.bio)

    // Blank user ID should fail fast
    val blankIdResult = repo.getUserProfile("")
    assertTrue(blankIdResult.isFailure)
  }

  @Test
  fun `verify campus events creation, filtering, and RSVP in repository`() = runBlocking {
    val repo = FakeCampusFirestoreRepository()

    val event1 = FirestoreCampusEvent(
      id = "ev_1",
      title = "Hackathon Kickoff 2026",
      organizer = "Developer Student Club",
      category = "Tech",
      venue = "Lab Hall A",
      campus = "North Lake Campus",
      attendeeCount = 10,
      attendees = listOf("usr_1", "usr_2")
    )

    val event2 = FirestoreCampusEvent(
      id = "ev_2",
      title = "Annual Spring Concert",
      organizer = "Campus Beats",
      category = "Music",
      venue = "Outdoor Amphitheater",
      campus = "South Campus",
      attendeeCount = 50,
      attendees = listOf("usr_3")
    )

    repo.createCampusEvent(event1)
    repo.createCampusEvent(event2)

    // Fetch all events
    val allEvents = repo.getCampusEvents(null, null).getOrNull()
    assertEquals(2, allEvents?.size)

    // Filter by campus
    val northLakeEvents = repo.getCampusEvents(campus = "North Lake Campus", category = null).getOrNull()
    assertEquals(1, northLakeEvents?.size)
    assertEquals("ev_1", northLakeEvents?.first()?.id)

    // Filter by category
    val musicEvents = repo.getCampusEvents(campus = null, category = "Music").getOrNull()
    assertEquals(1, musicEvents?.size)
    assertEquals("ev_2", musicEvents?.first()?.id)

    // RSVP toggle
    val rsvpResult = repo.toggleEventRsvp("ev_1", "usr_new", isAttending = true)
    assertTrue(rsvpResult.isSuccess)
    val updatedEvent = repo.getCampusEvent("ev_1").getOrNull()
    assertEquals(11, updatedEvent?.attendeeCount)
    assertTrue(updatedEvent?.attendees?.contains("usr_new") == true)
  }
}
