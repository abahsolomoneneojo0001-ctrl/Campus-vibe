package com.example.data.model

data class CampusEvent(
  val id: String,
  val title: String,
  val organizer: String,
  val organizerAvatarKey: String,
  val category: String, // "Parties", "Academic", "Sports", "Music", "Tech", "Career"
  val dateDisplay: String,
  val timeDisplay: String,
  val venue: String,
  val campus: String,
  val institution: String,
  val description: String,
  val attendeeCount: Int,
  val isAttending: Boolean = false,
  val imageRes: Int? = null,
  val priceTag: String = "Free for Students",
  val tags: List<String> = emptyList()
)
