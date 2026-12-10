package com.example.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Firestore document model representing a Student User Profile in the "users" collection.
 * Uses no-arg/default constructors to enable Firestore automatic deserialization.
 */
data class FirestoreUserProfile(
  @DocumentId
  val id: String = "",
  val name: String = "",
  val handle: String = "",
  val email: String = "",
  val phone: String = "",
  val avatarKey: String = "avatar_1",
  val bio: String = "",
  val institution: String = "",
  val faculty: String = "",
  val department: String = "",
  val level: String = "",
  val campus: String = "",
  val city: String = "",
  val state: String = "",
  val country: String = "",
  val gender: String = "",
  val age: Int = 0,
  val interests: List<String> = emptyList(),
  val hobbies: List<String> = emptyList(),
  val favoriteMusic: String = "",
  val favoriteSports: String = "",
  val friendshipPreference: String = "",
  @get:PropertyName("isVerified")
  @set:PropertyName("isVerified")
  var isVerified: Boolean = false,
  val verificationMethod: String = "",
  val showDepartment: Boolean = true,
  val showLevel: Boolean = true,
  val showDistance: Boolean = true,
  val connectionsCount: Int = 0,
  val postsCount: Int = 0,
  val vibePoints: Int = 0,
  val isOnboarded: Boolean = true,
  @ServerTimestamp
  val createdAt: Timestamp? = null,
  @ServerTimestamp
  val updatedAt: Timestamp? = null
)
