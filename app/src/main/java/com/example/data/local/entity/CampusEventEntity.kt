package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing a Campus Event for local persistence, offline caching, and RSVP state.
 */
@Entity(tableName = "campus_events")
data class CampusEventEntity(
  @PrimaryKey
  val id: String,
  val title: String,
  val organizer: String,
  val organizerAvatarKey: String = "avatar_1",
  val category: String, // e.g. "Parties", "Academic", "Sports", "Music", "Tech", "Career"
  val dateDisplay: String,
  val timeDisplay: String,
  val venue: String,
  val campus: String,
  val institution: String,
  val description: String,
  val attendeeCount: Int = 0,
  val isAttending: Boolean = false,
  val priceTag: String = "Free for Students",
  val tags: List<String> = emptyList(),
  val eventTimestamp: Long = System.currentTimeMillis()
)
