package com.example

import com.example.data.local.converter.RoomConverters
import com.example.data.local.entity.CampusEventEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.data.mapper.toFirestore
import com.example.data.model.CampusEvent
import com.example.data.model.StudentProfile
import com.example.data.remote.model.FirestoreCampusEvent
import com.example.data.remote.model.FirestoreUserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomAndFirestoreModelsTest {

  private val converters = RoomConverters()

  @Test
  fun `verify RoomConverters string list serialization and deserialization`() {
    val sampleList = listOf("Coding", "Robotics", "Afrobeats", "Campus Parties")
    val serialized = converters.fromStringList(sampleList)
    val deserialized = converters.toStringList(serialized)

    assertEquals(sampleList, deserialized)
    assertTrue(converters.toStringList("").isEmpty())
    assertTrue(converters.toStringList(null).isEmpty())
    assertEquals("", converters.fromStringList(emptyList()))
  }

  @Test
  fun `verify UserProfileEntity Room entity and domain mapping`() {
    val domainProfile = StudentProfile(
      id = "std_test_1",
      name = "Samantha Wright",
      handle = "@sam_tech",
      email = "sam.wright@campus.edu",
      department = "Robotics & AI",
      faculty = "Engineering",
      level = "300 Level",
      institution = "Metro State Tech",
      campus = "North Lake Campus",
      interests = listOf("Robotics", "Python", "Music"),
      isVerified = true,
      connectionsCount = 88
    )

    // Domain to Room Entity
    val entity = domainProfile.toEntity()
    assertEquals("std_test_1", entity.id)
    assertEquals("Samantha Wright", entity.name)
    assertEquals("Robotics & AI", entity.department)
    assertTrue(entity.isVerified)
    assertEquals(listOf("Robotics", "Python", "Music"), entity.interests)

    // Room Entity to Domain
    val restoredDomain = entity.toDomain()
    assertEquals(domainProfile.id, restoredDomain.id)
    assertEquals(domainProfile.name, restoredDomain.name)
    assertEquals(domainProfile.handle, restoredDomain.handle)
    assertEquals(domainProfile.department, restoredDomain.department)
    assertEquals(domainProfile.interests, restoredDomain.interests)
    assertEquals(domainProfile.connectionsCount, restoredDomain.connectionsCount)
  }

  @Test
  fun `verify CampusEventEntity Room entity and domain mapping`() {
    val domainEvent = CampusEvent(
      id = "event_room_1",
      title = "Robotics Team Showcase",
      organizer = "IEEE Student Chapter",
      organizerAvatarKey = "avatar_3",
      category = "Tech",
      dateDisplay = "Thu, Oct 15",
      timeDisplay = "4:00 PM",
      venue = "Engineering Hall Room 102",
      campus = "Main Campus",
      institution = "Metro State Tech",
      description = "Live demo of autonomous student rovers and drones.",
      attendeeCount = 42,
      isAttending = true,
      priceTag = "Free for Students",
      tags = listOf("Tech", "Robotics", "Hack")
    )

    val entity = domainEvent.toEntity()
    assertEquals("event_room_1", entity.id)
    assertEquals("Robotics Team Showcase", entity.title)
    assertTrue(entity.isAttending)
    assertEquals(42, entity.attendeeCount)

    val restored = entity.toDomain()
    assertEquals(domainEvent.id, restored.id)
    assertEquals(domainEvent.title, restored.title)
    assertEquals(domainEvent.venue, restored.venue)
    assertEquals(domainEvent.isAttending, restored.isAttending)
    assertEquals(domainEvent.tags, restored.tags)
  }

  @Test
  fun `verify FirestoreUserProfile document model and domain mapping`() {
    // Default constructor check for Firestore deserialization
    val emptyFirestoreProfile = FirestoreUserProfile()
    assertEquals("", emptyFirestoreProfile.id)
    assertEquals("", emptyFirestoreProfile.name)
    assertFalse(emptyFirestoreProfile.isVerified)

    val domainProfile = StudentProfile(
      id = "std_fs_1",
      name = "Liam O'Connor",
      handle = "@liam_sound",
      email = "liam@music.edu",
      department = "Music Production",
      bio = "Campus DJ & audio engineer",
      isVerified = true
    )

    val firestoreModel = domainProfile.toFirestore()
    assertEquals("std_fs_1", firestoreModel.id)
    assertEquals("Liam O'Connor", firestoreModel.name)
    assertEquals("Music Production", firestoreModel.department)
    assertTrue(firestoreModel.isVerified)

    val restoredDomain = firestoreModel.toDomain()
    assertEquals(domainProfile.id, restoredDomain.id)
    assertEquals(domainProfile.name, restoredDomain.name)
    assertEquals(domainProfile.bio, restoredDomain.bio)
  }

  @Test
  fun `verify FirestoreCampusEvent document model and domain mapping`() {
    val emptyFirestoreEvent = FirestoreCampusEvent()
    assertEquals("", emptyFirestoreEvent.id)
    assertEquals("Free for Students", emptyFirestoreEvent.priceTag)
    assertTrue(emptyFirestoreEvent.attendees.isEmpty())

    val domainEvent = CampusEvent(
      id = "event_fs_1",
      title = "Sunset Campus Jam Session",
      organizer = "Campus Beats Guild",
      organizerAvatarKey = "avatar_5",
      category = "Music",
      dateDisplay = "Fri, Oct 16",
      timeDisplay = "7:30 PM",
      venue = "Quad Amphitheater",
      campus = "North Lake Campus",
      institution = "Metro State Tech",
      description = "Bring acoustic instruments and chill vibes.",
      attendeeCount = 115,
      isAttending = false,
      tags = listOf("LiveMusic", "Acoustic")
    )

    val firestoreModel = domainEvent.toFirestore(organizerId = "student_me")
    assertEquals("event_fs_1", firestoreModel.id)
    assertEquals("student_me", firestoreModel.organizerId)
    assertEquals("Sunset Campus Jam Session", firestoreModel.title)

    // With user in attendees list
    val firestoreWithUser = firestoreModel.copy(attendees = listOf("student_me", "user_2"))
    val restoredAttending = firestoreWithUser.toDomain(currentUserId = "student_me")
    assertTrue(restoredAttending.isAttending)

    // With user NOT in attendees list
    val restoredNotAttending = firestoreWithUser.toDomain(currentUserId = "other_user")
    assertFalse(restoredNotAttending.isAttending)
  }
}
