package com.example.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Firestore document model representing a Campus Event in the "events" collection.
 * Supports cloud queries by campus, category, and attendee tracking.
 */
data class FirestoreCampusEvent(
  @DocumentId
  val id: String = "",
  val title: String = "",
  val organizer: String = "",
  val organizerId: String = "",
  val organizerAvatarKey: String = "avatar_1",
  val category: String = "Campus Life", // e.g. "Parties", "Academic", "Sports", "Music", "Tech", "Career"
  val dateDisplay: String = "",
  val timeDisplay: String = "",
  val venue: String = "",
  val campus: String = "",
  val institution: String = "",
  val description: String = "",
  val attendeeCount: Int = 0,
  val attendees: List<String> = emptyList(), // List of student user IDs RSVP'd
  val priceTag: String = "Free for Students",
  val tags: List<String> = emptyList(),
  @ServerTimestamp
  val eventTimestamp: Timestamp? = null,
  @ServerTimestamp
  val createdAt: Timestamp? = null,
  @ServerTimestamp
  val updatedAt: Timestamp? = null
)
