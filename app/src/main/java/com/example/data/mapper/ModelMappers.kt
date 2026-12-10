package com.example.data.mapper

import com.example.data.local.entity.CampusEventEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.model.CampusEvent
import com.example.data.model.StudentProfile
import com.example.data.remote.model.FirestoreCampusEvent
import com.example.data.remote.model.FirestoreUserProfile

/**
 * Extension functions to map between Domain models, Room entities, and Firestore documents.
 */

// --- Student Profile Mappings ---

fun StudentProfile.toEntity(): UserProfileEntity {
  return UserProfileEntity(
    id = this.id,
    name = this.name,
    handle = this.handle,
    email = this.email,
    phone = this.phone,
    avatarKey = this.avatarKey,
    bio = this.bio,
    institution = this.institution,
    faculty = this.faculty,
    department = this.department,
    level = this.level,
    campus = this.campus,
    city = this.city,
    state = this.state,
    country = this.country,
    gender = this.gender,
    age = this.age,
    interests = this.interests,
    hobbies = this.hobbies,
    favoriteMusic = this.favoriteMusic,
    favoriteSports = this.favoriteSports,
    friendshipPreference = this.friendshipPreference,
    isVerified = this.isVerified,
    verificationMethod = this.verificationMethod,
    showDepartment = this.showDepartment,
    showLevel = this.showLevel,
    showDistance = this.showDistance,
    connectionsCount = this.connectionsCount,
    postsCount = this.postsCount,
    vibePoints = this.vibePoints,
    isOnboarded = this.isOnboarded
  )
}

fun UserProfileEntity.toDomain(): StudentProfile {
  return StudentProfile(
    id = this.id,
    name = this.name,
    handle = this.handle,
    email = this.email,
    phone = this.phone,
    avatarKey = this.avatarKey,
    bio = this.bio,
    institution = this.institution,
    faculty = this.faculty,
    department = this.department,
    level = this.level,
    campus = this.campus,
    city = this.city,
    state = this.state,
    country = this.country,
    gender = this.gender,
    age = this.age,
    interests = this.interests,
    hobbies = this.hobbies,
    favoriteMusic = this.favoriteMusic,
    favoriteSports = this.favoriteSports,
    friendshipPreference = this.friendshipPreference,
    isVerified = this.isVerified,
    verificationMethod = this.verificationMethod,
    showDepartment = this.showDepartment,
    showLevel = this.showLevel,
    showDistance = this.showDistance,
    connectionsCount = this.connectionsCount,
    postsCount = this.postsCount,
    vibePoints = this.vibePoints,
    isOnboarded = this.isOnboarded
  )
}

fun StudentProfile.toFirestore(): FirestoreUserProfile {
  return FirestoreUserProfile(
    id = this.id,
    name = this.name,
    handle = this.handle,
    email = this.email,
    phone = this.phone,
    avatarKey = this.avatarKey,
    bio = this.bio,
    institution = this.institution,
    faculty = this.faculty,
    department = this.department,
    level = this.level,
    campus = this.campus,
    city = this.city,
    state = this.state,
    country = this.country,
    gender = this.gender,
    age = this.age,
    interests = this.interests,
    hobbies = this.hobbies,
    favoriteMusic = this.favoriteMusic,
    favoriteSports = this.favoriteSports,
    friendshipPreference = this.friendshipPreference,
    isVerified = this.isVerified,
    verificationMethod = this.verificationMethod,
    showDepartment = this.showDepartment,
    showLevel = this.showLevel,
    showDistance = this.showDistance,
    connectionsCount = this.connectionsCount,
    postsCount = this.postsCount,
    vibePoints = this.vibePoints,
    isOnboarded = this.isOnboarded
  )
}

fun FirestoreUserProfile.toDomain(): StudentProfile {
  return StudentProfile(
    id = this.id.ifBlank { "student_me" },
    name = this.name,
    handle = this.handle,
    email = this.email,
    phone = this.phone,
    avatarKey = this.avatarKey,
    bio = this.bio,
    institution = this.institution,
    faculty = this.faculty,
    department = this.department,
    level = this.level,
    campus = this.campus,
    city = this.city,
    state = this.state,
    country = this.country,
    gender = this.gender,
    age = this.age,
    interests = this.interests,
    hobbies = this.hobbies,
    favoriteMusic = this.favoriteMusic,
    favoriteSports = this.favoriteSports,
    friendshipPreference = this.friendshipPreference,
    isVerified = this.isVerified,
    verificationMethod = this.verificationMethod,
    showDepartment = this.showDepartment,
    showLevel = this.showLevel,
    showDistance = this.showDistance,
    connectionsCount = this.connectionsCount,
    postsCount = this.postsCount,
    vibePoints = this.vibePoints,
    isOnboarded = this.isOnboarded
  )
}

// --- Campus Event Mappings ---

fun CampusEvent.toEntity(): CampusEventEntity {
  return CampusEventEntity(
    id = this.id,
    title = this.title,
    organizer = this.organizer,
    organizerAvatarKey = this.organizerAvatarKey,
    category = this.category,
    dateDisplay = this.dateDisplay,
    timeDisplay = this.timeDisplay,
    venue = this.venue,
    campus = this.campus,
    institution = this.institution,
    description = this.description,
    attendeeCount = this.attendeeCount,
    isAttending = this.isAttending,
    priceTag = this.priceTag,
    tags = this.tags
  )
}

fun CampusEventEntity.toDomain(): CampusEvent {
  return CampusEvent(
    id = this.id,
    title = this.title,
    organizer = this.organizer,
    organizerAvatarKey = this.organizerAvatarKey,
    category = this.category,
    dateDisplay = this.dateDisplay,
    timeDisplay = this.timeDisplay,
    venue = this.venue,
    campus = this.campus,
    institution = this.institution,
    description = this.description,
    attendeeCount = this.attendeeCount,
    isAttending = this.isAttending,
    priceTag = this.priceTag,
    tags = this.tags
  )
}

fun CampusEvent.toFirestore(organizerId: String = ""): FirestoreCampusEvent {
  return FirestoreCampusEvent(
    id = this.id,
    title = this.title,
    organizer = this.organizer,
    organizerId = organizerId,
    organizerAvatarKey = this.organizerAvatarKey,
    category = this.category,
    dateDisplay = this.dateDisplay,
    timeDisplay = this.timeDisplay,
    venue = this.venue,
    campus = this.campus,
    institution = this.institution,
    description = this.description,
    attendeeCount = this.attendeeCount,
    attendees = emptyList(),
    priceTag = this.priceTag,
    tags = this.tags
  )
}

fun FirestoreCampusEvent.toDomain(currentUserId: String = ""): CampusEvent {
  return CampusEvent(
    id = this.id,
    title = this.title,
    organizer = this.organizer,
    organizerAvatarKey = this.organizerAvatarKey,
    category = this.category,
    dateDisplay = this.dateDisplay,
    timeDisplay = this.timeDisplay,
    venue = this.venue,
    campus = this.campus,
    institution = this.institution,
    description = this.description,
    attendeeCount = this.attendeeCount,
    isAttending = if (currentUserId.isNotBlank()) this.attendees.contains(currentUserId) else false,
    priceTag = this.priceTag,
    tags = this.tags
  )
}
