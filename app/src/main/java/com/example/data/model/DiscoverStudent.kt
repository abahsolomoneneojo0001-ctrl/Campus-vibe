package com.example.data.model

data class DiscoverStudent(
  val id: String,
  val name: String,
  val handle: String,
  val avatarKey: String,
  val institution: String,
  val faculty: String,
  val department: String,
  val level: String,
  val distanceDesc: String,
  val city: String,
  val state: String,
  val country: String,
  val bio: String,
  val interests: List<String>,
  val mutualFriendsCount: Int,
  val mutualNames: List<String> = emptyList(),
  val vibeStatus: String,
  val matchPercentage: Int,
  val isConnected: Boolean = false,
  val isFollowed: Boolean = false,
  val isVerified: Boolean = true,
  val friendshipGoal: String = "Campus friend & Study buddy"
)
