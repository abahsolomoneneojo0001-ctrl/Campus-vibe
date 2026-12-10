package com.example.data.remote.repository

import android.content.Context
import com.example.R
import com.example.data.remote.model.FirestoreCampusEvent
import com.example.data.remote.model.FirestoreUserProfile
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Await extension for Google Play Services Task in coroutines.
 */
internal suspend fun <T> Task<T>.awaitTask(): T =
  suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
      continuation.resume(result)
    }
    addOnFailureListener { exception ->
      continuation.resumeWithException(exception)
    }
    addOnCanceledListener {
      continuation.cancel()
    }
  }

/**
 * Repository interface for managing User Profiles and Campus Events in Firestore.
 */
interface CampusFirestoreRepository {

  // --- User Profile Functions ---

  /**
   * Real-time Flow observing a student user's profile.
   */
  fun getUserProfileFlow(userId: String): Flow<FirestoreUserProfile?>

  /**
   * One-time fetch of a student user's profile.
   */
  suspend fun getUserProfile(userId: String): Result<FirestoreUserProfile?>

  /**
   * Create or update a student user profile with merge options and server timestamps.
   */
  suspend fun createOrUpdateUserProfile(profile: FirestoreUserProfile): Result<Unit>

  /**
   * Update specific fields of a student user profile.
   */
  suspend fun updateUserProfileFields(userId: String, updates: Map<String, Any>): Result<Unit>

  /**
   * Delete a student user profile.
   */
  suspend fun deleteUserProfile(userId: String): Result<Unit>

  // --- Campus Event Functions ---

  /**
   * Real-time Flow observing campus events with optional campus and category filters.
   */
  fun getCampusEventsFlow(
    campus: String? = null,
    category: String? = null
  ): Flow<List<FirestoreCampusEvent>>

  /**
   * One-time fetch of campus events with optional filtering.
   */
  suspend fun getCampusEvents(
    campus: String? = null,
    category: String? = null
  ): Result<List<FirestoreCampusEvent>>

  /**
   * Real-time Flow observing a single campus event.
   */
  fun getCampusEventFlow(eventId: String): Flow<FirestoreCampusEvent?>

  /**
   * One-time fetch of a single campus event.
   */
  suspend fun getCampusEvent(eventId: String): Result<FirestoreCampusEvent?>

  /**
   * Create a new campus event and publish to Firestore.
   */
  suspend fun createCampusEvent(event: FirestoreCampusEvent): Result<String>

  /**
   * Update an existing campus event.
   */
  suspend fun updateCampusEvent(event: FirestoreCampusEvent): Result<Unit>

  /**
   * Atomically toggle a student user's RSVP status for a campus event.
   */
  suspend fun toggleEventRsvp(
    eventId: String,
    userId: String,
    isAttending: Boolean
  ): Result<Unit>

  /**
   * Delete a campus event.
   */
  suspend fun deleteCampusEvent(eventId: String): Result<Unit>
}

/**
 * Default implementation of CampusFirestoreRepository backed by Firebase Firestore.
 */
class CampusFirestoreRepositoryImpl(
  private val firestore: FirebaseFirestore
) : CampusFirestoreRepository {

  /**
   * Convenience constructor resolving the named database ID from string resources.
   */
  constructor(context: Context) : this(
    resolveFirestore(context)
  )

  companion object {
    private const val USERS_COLLECTION = "users"
    private const val EVENTS_COLLECTION = "events"

    private fun resolveFirestore(context: Context): FirebaseFirestore {
      val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
      require(databaseId.isNotBlank()) { "firestore_database_id string resource must not be blank" }
      return FirebaseFirestore.getInstance(databaseId)
    }
  }

  // =========================================================================
  // User Profile Operations
  // =========================================================================

  override fun getUserProfileFlow(userId: String): Flow<FirestoreUserProfile?> = callbackFlow {
    if (userId.isBlank()) {
      trySend(null)
      close()
      return@callbackFlow
    }

    val docRef = firestore.collection(USERS_COLLECTION).document(userId)
    val registration = docRef.addSnapshotListener { snapshot, error ->
      if (error != null) {
        close(error)
        return@addSnapshotListener
      }

      val profile = if (snapshot != null && snapshot.exists()) {
        snapshot.toObject(FirestoreUserProfile::class.java)?.copy(id = snapshot.id)
      } else {
        null
      }
      trySend(profile)
    }

    awaitClose { registration.remove() }
  }

  override suspend fun getUserProfile(userId: String): Result<FirestoreUserProfile?> = runCatching {
    require(userId.isNotBlank()) { "User ID cannot be blank" }
    val snapshot = firestore.collection(USERS_COLLECTION)
      .document(userId)
      .get()
      .awaitTask()

    if (snapshot.exists()) {
      snapshot.toObject(FirestoreUserProfile::class.java)?.copy(id = snapshot.id)
    } else {
      null
    }
  }

  override suspend fun createOrUpdateUserProfile(profile: FirestoreUserProfile): Result<Unit> = runCatching {
    require(profile.id.isNotBlank()) { "User profile ID cannot be blank" }

    val docRef = firestore.collection(USERS_COLLECTION).document(profile.id)
    val profileMap = mutableMapOf<String, Any>(
      "id" to profile.id,
      "name" to profile.name,
      "handle" to profile.handle,
      "email" to profile.email,
      "phone" to profile.phone,
      "avatarKey" to profile.avatarKey,
      "bio" to profile.bio,
      "institution" to profile.institution,
      "faculty" to profile.faculty,
      "department" to profile.department,
      "level" to profile.level,
      "campus" to profile.campus,
      "city" to profile.city,
      "state" to profile.state,
      "country" to profile.country,
      "gender" to profile.gender,
      "age" to profile.age,
      "interests" to profile.interests,
      "hobbies" to profile.hobbies,
      "favoriteMusic" to profile.favoriteMusic,
      "favoriteSports" to profile.favoriteSports,
      "friendshipPreference" to profile.friendshipPreference,
      "isVerified" to profile.isVerified,
      "verificationMethod" to profile.verificationMethod,
      "showDepartment" to profile.showDepartment,
      "showLevel" to profile.showLevel,
      "showDistance" to profile.showDistance,
      "connectionsCount" to profile.connectionsCount,
      "postsCount" to profile.postsCount,
      "vibePoints" to profile.vibePoints,
      "isOnboarded" to profile.isOnboarded,
      "updatedAt" to FieldValue.serverTimestamp()
    )

    if (profile.createdAt == null) {
      profileMap["createdAt"] = FieldValue.serverTimestamp()
    }

    docRef.set(profileMap, SetOptions.merge()).awaitTask().run { Unit }
  }

  override suspend fun updateUserProfileFields(
    userId: String,
    updates: Map<String, Any>
  ): Result<Unit> = runCatching {
    require(userId.isNotBlank()) { "User ID cannot be blank" }
    require(updates.isNotEmpty()) { "Updates map cannot be empty" }

    val mutableUpdates = updates.toMutableMap()
    mutableUpdates["updatedAt"] = FieldValue.serverTimestamp()

    firestore.collection(USERS_COLLECTION)
      .document(userId)
      .update(mutableUpdates)
      .awaitTask()
      .run { Unit }
  }

  override suspend fun deleteUserProfile(userId: String): Result<Unit> = runCatching {
    require(userId.isNotBlank()) { "User ID cannot be blank" }
    firestore.collection(USERS_COLLECTION)
      .document(userId)
      .delete()
      .awaitTask()
      .run { Unit }
  }

  // =========================================================================
  // Campus Events Operations
  // =========================================================================

  override fun getCampusEventsFlow(
    campus: String?,
    category: String?
  ): Flow<List<FirestoreCampusEvent>> = callbackFlow {
    var query: Query = firestore.collection(EVENTS_COLLECTION)

    if (!campus.isNullOrBlank() && !campus.equals("All Campuses", ignoreCase = true)) {
      query = query.whereEqualTo("campus", campus)
    }

    if (!category.isNullOrBlank() && !category.equals("All", ignoreCase = true) && !category.equals("All Events", ignoreCase = true)) {
      query = query.whereEqualTo("category", category)
    }

    val registration = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        close(error)
        return@addSnapshotListener
      }

      val events = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(FirestoreCampusEvent::class.java)?.copy(id = doc.id)
      } ?: emptyList()

      trySend(events)
    }

    awaitClose { registration.remove() }
  }

  override suspend fun getCampusEvents(
    campus: String?,
    category: String?
  ): Result<List<FirestoreCampusEvent>> = runCatching {
    var query: Query = firestore.collection(EVENTS_COLLECTION)

    if (!campus.isNullOrBlank() && !campus.equals("All Campuses", ignoreCase = true)) {
      query = query.whereEqualTo("campus", campus)
    }

    if (!category.isNullOrBlank() && !category.equals("All", ignoreCase = true) && !category.equals("All Events", ignoreCase = true)) {
      query = query.whereEqualTo("category", category)
    }

    val snapshot = query.get().awaitTask()
    snapshot.documents.mapNotNull { doc ->
      doc.toObject(FirestoreCampusEvent::class.java)?.copy(id = doc.id)
    }
  }

  override fun getCampusEventFlow(eventId: String): Flow<FirestoreCampusEvent?> = callbackFlow {
    if (eventId.isBlank()) {
      trySend(null)
      close()
      return@callbackFlow
    }

    val docRef = firestore.collection(EVENTS_COLLECTION).document(eventId)
    val registration = docRef.addSnapshotListener { snapshot, error ->
      if (error != null) {
        close(error)
        return@addSnapshotListener
      }

      val event = if (snapshot != null && snapshot.exists()) {
        snapshot.toObject(FirestoreCampusEvent::class.java)?.copy(id = snapshot.id)
      } else {
        null
      }
      trySend(event)
    }

    awaitClose { registration.remove() }
  }

  override suspend fun getCampusEvent(eventId: String): Result<FirestoreCampusEvent?> = runCatching {
    require(eventId.isNotBlank()) { "Event ID cannot be blank" }
    val snapshot = firestore.collection(EVENTS_COLLECTION)
      .document(eventId)
      .get()
      .awaitTask()

    if (snapshot.exists()) {
      snapshot.toObject(FirestoreCampusEvent::class.java)?.copy(id = snapshot.id)
    } else {
      null
    }
  }

  override suspend fun createCampusEvent(event: FirestoreCampusEvent): Result<String> = runCatching {
    val docRef = if (event.id.isNotBlank()) {
      firestore.collection(EVENTS_COLLECTION).document(event.id)
    } else {
      firestore.collection(EVENTS_COLLECTION).document()
    }

    val generatedId = docRef.id
    val eventMap = mutableMapOf<String, Any>(
      "id" to generatedId,
      "title" to event.title,
      "organizer" to event.organizer,
      "organizerId" to event.organizerId,
      "organizerAvatarKey" to event.organizerAvatarKey,
      "category" to event.category,
      "dateDisplay" to event.dateDisplay,
      "timeDisplay" to event.timeDisplay,
      "venue" to event.venue,
      "campus" to event.campus,
      "institution" to event.institution,
      "description" to event.description,
      "attendeeCount" to event.attendeeCount,
      "attendees" to event.attendees,
      "priceTag" to event.priceTag,
      "tags" to event.tags,
      "createdAt" to (event.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp()
    )

    docRef.set(eventMap, SetOptions.merge()).awaitTask()
    generatedId
  }

  override suspend fun updateCampusEvent(event: FirestoreCampusEvent): Result<Unit> = runCatching {
    require(event.id.isNotBlank()) { "Event ID cannot be blank for updates" }

    val docRef = firestore.collection(EVENTS_COLLECTION).document(event.id)
    val eventMap = mapOf<String, Any>(
      "title" to event.title,
      "organizer" to event.organizer,
      "category" to event.category,
      "dateDisplay" to event.dateDisplay,
      "timeDisplay" to event.timeDisplay,
      "venue" to event.venue,
      "campus" to event.campus,
      "institution" to event.institution,
      "description" to event.description,
      "priceTag" to event.priceTag,
      "tags" to event.tags,
      "updatedAt" to FieldValue.serverTimestamp()
    )

    docRef.update(eventMap).awaitTask().run { Unit }
  }

  override suspend fun toggleEventRsvp(
    eventId: String,
    userId: String,
    isAttending: Boolean
  ): Result<Unit> = runCatching {
    require(eventId.isNotBlank()) { "Event ID cannot be blank" }
    require(userId.isNotBlank()) { "User ID cannot be blank" }

    val docRef = firestore.collection(EVENTS_COLLECTION).document(eventId)
    val updates = if (isAttending) {
      mapOf(
        "attendees" to FieldValue.arrayUnion(userId),
        "attendeeCount" to FieldValue.increment(1),
        "updatedAt" to FieldValue.serverTimestamp()
      )
    } else {
      mapOf(
        "attendees" to FieldValue.arrayRemove(userId),
        "attendeeCount" to FieldValue.increment(-1),
        "updatedAt" to FieldValue.serverTimestamp()
      )
    }

    docRef.update(updates).awaitTask().run { Unit }
  }

  override suspend fun deleteCampusEvent(eventId: String): Result<Unit> = runCatching {
    require(eventId.isNotBlank()) { "Event ID cannot be blank" }
    firestore.collection(EVENTS_COLLECTION)
      .document(eventId)
      .delete()
      .awaitTask()
      .run { Unit }
  }
}
