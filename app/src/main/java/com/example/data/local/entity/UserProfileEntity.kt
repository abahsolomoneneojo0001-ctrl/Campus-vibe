package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing a Student User Profile for local persistence and offline-first storage.
 */
@Entity(tableName = "user_profiles")
data class UserProfileEntity(
  @PrimaryKey
  val id: String,
  val name: String,
  val handle: String,
  val email: String,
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
  val age: Int = 20,
  val interests: List<String> = emptyList(),
  val hobbies: List<String> = emptyList(),
  val favoriteMusic: String = "",
  val favoriteSports: String = "",
  val friendshipPreference: String = "",
  val isVerified: Boolean = false,
  val verificationMethod: String = "",
  val showDepartment: Boolean = true,
  val showLevel: Boolean = true,
  val showDistance: Boolean = true,
  val connectionsCount: Int = 0,
  val postsCount: Int = 0,
  val vibePoints: Int = 0,
  val isOnboarded: Boolean = true,
  val updatedAt: Long = System.currentTimeMillis()
)
