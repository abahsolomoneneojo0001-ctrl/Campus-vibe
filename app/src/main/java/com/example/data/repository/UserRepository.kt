package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.User
import com.example.data.remote.OperationType
import com.example.data.remote.findFirestoreException
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Repository using Firebase Firestore to store, retrieve, and observe student profile data.
 * Adheres to zero-trust architecture, structured error handling, and custom database ID binding.
 */
class UserRepository(private val context: Context) {

  private val tag = "UserRepository"

  private val databaseId: String by lazy {
    context.applicationContext.getString(R.string.firestore_database_id)
  }

  private val firestore: FirebaseFirestore by lazy {
    FirebaseFirestore.getInstance(databaseId)
  }

  private val auth get() = Firebase.auth

  private val usersCollection by lazy {
    firestore.collection("users")
  }

  private fun requireUserId(): String {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }
    return uid
  }

  /**
   * Stores or updates the user profile document in Firestore.
   */
  suspend fun saveUser(user: User): Result<Unit> {
    val docPath = "users/${user.userId}"
    return try {
      val uid = requireUserId()
      require(user.userId.isNotBlank() && user.userId == uid) {
        "User ID must match the authenticated Google user."
      }

      val userMap = mutableMapOf<String, Any>(
        "userId" to uid,
        "displayName" to user.displayName,
        "university" to user.university,
        "department" to user.department,
        "interests" to user.interests,
        "updatedAt" to FieldValue.serverTimestamp()
      )

      if (user.email.isNotBlank()) userMap["email"] = user.email
      if (user.faculty.isNotBlank()) userMap["faculty"] = user.faculty
      if (user.level.isNotBlank()) userMap["level"] = user.level
      if (user.bio.isNotBlank()) userMap["bio"] = user.bio
      if (user.avatarUrl.isNotBlank()) userMap["avatarUrl"] = user.avatarUrl
      if (user.createdAt == null) {
        userMap["createdAt"] = FieldValue.serverTimestamp()
      }

      usersCollection.document(uid)
        .set(userMap, SetOptions.merge())
        .await()

      Log.d(tag, "Successfully saved profile for user: $uid")
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Retrieves a single user profile from Firestore by user ID.
   * Checks local Firestore cache first to avoid blocking cold startup on network roundtrips,
   * falling back to the server if no cached profile is available.
   */
  suspend fun getUser(userId: String, preferCache: Boolean = true): Result<User?> {
    val docPath = "users/$userId"
    return try {
      requireUserId()
      require(userId.isNotBlank()) { "User ID cannot be blank." }
      if (preferCache) {
        val cachedUser = try {
          val cachedSnap = usersCollection.document(userId).get(Source.CACHE).await()
          if (cachedSnap.exists()) {
            cachedSnap.toObject(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else null
        } catch (ce: CancellationException) {
          throw ce
        } catch (_: Exception) {
          null
        }
        if (cachedUser != null) {
          return Result.success(cachedUser)
        }
      }
      val snapshot = usersCollection.document(userId).get().await()
      val user = snapshot.toObject(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(user)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docPath)
      Result.failure(e)
    }
  }

  /**
   * Real-time observation of a user's profile document.
   */
  fun observeUser(userId: String): Flow<User?> {
    val activeUid = auth.currentUser?.uid
    if (activeUid.isNullOrBlank() || userId.isBlank()) {
      return emptyFlow()
    }
    val docPath = "users/$userId"
    return usersCollection.document(userId)
      .snapshots()
      .map { snapshot ->
        snapshot.toObject(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        val firestoreError = error.findFirestoreException()
        if (firestoreError == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == activeUid) {
          handleFirestoreError(firestoreError ?: error, OperationType.GET, docPath)
        }
        emit(null)
      }
  }

  /**
   * Retrieves students who attend the given university.
   */
  suspend fun getUsersByUniversity(university: String): Result<List<User>> {
    return try {
      requireUserId()
      val snapshot = usersCollection
        .whereEqualTo("university", university)
        .get()
        .await()
      val users = snapshot.toObjects(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(users)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, "users")
      Result.failure(e)
    }
  }

  /**
   * Retrieves students enrolled in the given department / major.
   */
  suspend fun getUsersByDepartment(department: String): Result<List<User>> {
    return try {
      requireUserId()
      val snapshot = usersCollection
        .whereEqualTo("department", department)
        .get()
        .await()
      val users = snapshot.toObjects(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(users)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, "users")
      Result.failure(e)
    }
  }

  /**
   * Retrieves students who share a specific campus interest or hobby.
   */
  suspend fun getUsersByInterest(interest: String): Result<List<User>> {
    return try {
      requireUserId()
      val snapshot = usersCollection
        .whereArrayContains("interests", interest)
        .get()
        .await()
      val users = snapshot.toObjects(User::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(users)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, "users")
      Result.failure(e)
    }
  }
}
