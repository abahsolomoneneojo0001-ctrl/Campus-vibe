package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Firestore data model representing a registered university student.
 * All properties provide default values to ensure compatibility with Firestore deserialization.
 */
@Keep
@IgnoreExtraProperties
data class User(
  val userId: String = "",
  val email: String = "",
  val displayName: String = "",
  val university: String = "",
  val department: String = "",
  val faculty: String = "",
  val level: String = "",
  val interests: List<String> = emptyList(),
  val bio: String = "",
  val avatarUrl: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null
)
