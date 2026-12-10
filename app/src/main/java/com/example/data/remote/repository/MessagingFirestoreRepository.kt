package com.example.data.remote.repository

import android.content.Context
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.ConversationType
import com.example.data.model.GroupMember
import com.example.data.model.MessageDeliveryStatus
import com.example.data.remote.OperationType
import com.example.data.remote.findFirestoreException
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.model.FirestoreChatMessage
import com.example.data.remote.model.FirestoreConversation
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Firestore repository for real-time direct chats, study/social group chats, and read receipts.
 * Enforces named database binding, auth-gated queries, structured error logging, and server timestamps.
 */
class MessagingFirestoreRepository(
  private val firestore: FirebaseFirestore
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth get() = Firebase.auth

  companion object {
    const val CONVERSATIONS_COLLECTION = "conversations"
    const val MESSAGES_SUBCOLLECTION = "messages"

    private val timeFormatThreadLocal = object : ThreadLocal<SimpleDateFormat>() {
      override fun initialValue(): SimpleDateFormat {
        return SimpleDateFormat("h:mm a", Locale.getDefault())
      }
    }
  }

  private fun requireUserId(): String {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      throw IllegalStateException("User must be signed in with Google before accessing messaging.")
    }
    return uid
  }

  fun observeConversations(): Flow<Result<List<Conversation>>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emit(Result.success(emptyList()))
      return@flow
    }

    val path = CONVERSATIONS_COLLECTION
    emitAll(
      firestore.collection(CONVERSATIONS_COLLECTION)
        .whereArrayContains("memberIds", uid)
        .snapshots()
        .map { snapshot ->
          val docs = snapshot.toObjects(
            FirestoreConversation::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
          val mapped = docs
            .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            .map { it.toDomainConversation(uid) }
          Result.success(mapped)
        }
        .flowOn(Dispatchers.Default)
        .catch { error ->
          val firestoreError = error.findFirestoreException()
          if (firestoreError == null && error is CancellationException) throw error
          val rootError = firestoreError ?: (error as? Exception)
          if (rootError != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(rootError, OperationType.LIST, path)
          }
          emit(Result.failure(firestoreError ?: error))
        }
    )
  }

  fun observeMessages(conversationId: String): Flow<Result<List<ChatMessage>>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank() || conversationId.isBlank()) {
      emit(Result.success(emptyList()))
      return@flow
    }

    val path = "$CONVERSATIONS_COLLECTION/$conversationId/$MESSAGES_SUBCOLLECTION"
    emitAll(
      firestore.collection(CONVERSATIONS_COLLECTION)
        .document(conversationId)
        .collection(MESSAGES_SUBCOLLECTION)
        .whereArrayContains("memberIds", uid)
        .snapshots()
        .map { snapshot ->
          val docs = snapshot.toObjects(
            FirestoreChatMessage::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
          val messages = docs
            .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            .map { it.toDomainMessage(uid) }
          Result.success(messages)
        }
        .flowOn(Dispatchers.Default)
        .catch { error ->
          val firestoreError = error.findFirestoreException()
          if (firestoreError == null && error is CancellationException) throw error
          val rootError = firestoreError ?: (error as? Exception)
          if (rootError != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(rootError, OperationType.LIST, path)
          }
          emit(Result.failure(firestoreError ?: error))
        }
    )
  }

  suspend fun createOrGetDirectConversation(
    peerId: String,
    peerName: String,
    peerDept: String,
    peerInstitution: String,
    currentUserName: String
  ): Result<String> {
    val uid = auth.currentUser?.uid
    val sanitizedIds = listOfNotNull(uid, peerId).sorted()
    val convId = "dm_${sanitizedIds.joinToString("_").replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
    val docPath = "$CONVERSATIONS_COLLECTION/$convId"

    return try {
      val activeUid = requireUserId()
      require(peerId.isNotBlank()) { "Peer ID must not be blank" }
      val docRef = firestore.collection(CONVERSATIONS_COLLECTION).document(convId)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val memberIds = listOf(activeUid, peerId).distinct()
        val memberNames = mapOf(
          activeUid to currentUserName.ifBlank { "Student" },
          peerId to peerName.ifBlank { "Peer" }
        )
        val payload = mapOf(
          "conversationType" to ConversationType.DIRECT.name,
          "title" to peerName.ifBlank { "Direct Chat" },
          "description" to "",
          "topic" to "",
          "institution" to peerInstitution,
          "department" to peerDept,
          "createdBy" to activeUid,
          "memberIds" to memberIds,
          "memberNames" to memberNames,
          "lastMessage" to "",
          "lastMessageSenderId" to "",
          "lastMessageSenderName" to "",
          "lastMessageStatus" to MessageDeliveryStatus.SENT.name,
          "lastMessageReadBy" to emptyList<String>(),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
      }
      Result.success(convId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun createGroupConversation(
    title: String,
    groupType: ConversationType,
    description: String,
    topic: String,
    institution: String,
    department: String,
    currentUserName: String,
    memberIdsInput: List<String>,
    memberNamesInput: Map<String, String>
  ): Result<String> {
    val docRef = firestore.collection(CONVERSATIONS_COLLECTION).document()
    val convId = docRef.id
    val docPath = "$CONVERSATIONS_COLLECTION/$convId"

    return try {
      val uid = requireUserId()
      require(groupType != ConversationType.DIRECT) { "Group conversation type required" }
      val allMemberIds = (listOf(uid) + memberIdsInput).distinct().take(50)
      val allMemberNames = memberNamesInput.toMutableMap().apply {
        put(uid, currentUserName.ifBlank { "Student" })
      }
      val welcomeText = "Created ${groupType.label.lowercase()}: $title"

      val convPayload = mapOf(
        "conversationType" to groupType.name,
        "title" to title.trim().take(100),
        "description" to description.trim().take(300),
        "topic" to topic.trim().take(100),
        "institution" to institution.take(150),
        "department" to department.take(100),
        "createdBy" to uid,
        "memberIds" to allMemberIds,
        "memberNames" to allMemberNames,
        "lastMessage" to welcomeText,
        "lastMessageSenderId" to uid,
        "lastMessageSenderName" to currentUserName.ifBlank { "Student" },
        "lastMessageStatus" to MessageDeliveryStatus.SENT.name,
        "lastMessageReadBy" to listOf(uid),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )

      val msgRef = docRef.collection(MESSAGES_SUBCOLLECTION).document()
      val msgPayload = mapOf(
        "conversationId" to convId,
        "senderId" to uid,
        "senderName" to currentUserName.ifBlank { "Student" },
        "senderAvatarKey" to "avatar_1",
        "text" to welcomeText,
        "memberIds" to allMemberIds,
        "deliveryStatus" to MessageDeliveryStatus.SENT.name,
        "readBy" to listOf(uid),
        "readByNames" to listOf(currentUserName.ifBlank { "Student" }),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )

      val batch = firestore.batch()
      batch.set(docRef, convPayload)
      batch.set(msgRef, msgPayload)
      batch.commit().await()

      Result.success(convId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun sendMessage(
    conversationId: String,
    senderName: String,
    senderAvatarKey: String,
    text: String,
    memberIds: List<String>
  ): Result<Unit> {
    val uid = auth.currentUser?.uid
    val convRef = firestore.collection(CONVERSATIONS_COLLECTION).document(conversationId)
    val msgRef = convRef.collection(MESSAGES_SUBCOLLECTION).document()
    val msgPath = msgRef.path

    return try {
      val activeUid = requireUserId()
      require(conversationId.isNotBlank()) { "Conversation ID cannot be blank" }
      val trimmedText = text.trim()
      require(trimmedText.isNotBlank() && trimmedText.length <= 2000) { "Message text invalid" }

      val resolvedMemberIds = (listOf(activeUid) + memberIds).distinct().take(50)
      val displaySender = senderName.ifBlank { "Student" }

      val msgPayload = mapOf(
        "conversationId" to conversationId,
        "senderId" to activeUid,
        "senderName" to displaySender,
        "senderAvatarKey" to senderAvatarKey.ifBlank { "avatar_1" },
        "text" to trimmedText,
        "memberIds" to resolvedMemberIds,
        "deliveryStatus" to MessageDeliveryStatus.SENT.name,
        "readBy" to listOf(activeUid),
        "readByNames" to listOf(displaySender),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )

      val batch = firestore.batch()
      batch.set(msgRef, msgPayload)
      batch.update(
        convRef,
        mapOf(
          "lastMessage" to trimmedText,
          "lastMessageSenderId" to activeUid,
          "lastMessageSenderName" to displaySender,
          "lastMessageStatus" to MessageDeliveryStatus.SENT.name,
          "lastMessageReadBy" to listOf(activeUid),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      )
      batch.commit().await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, msgPath)
      Result.failure(e)
    }
  }

  suspend fun markMessagesAsRead(
    conversationId: String,
    readerName: String,
    unreadMessageIds: List<String>
  ): Result<Unit> {
    val convPath = "$CONVERSATIONS_COLLECTION/$conversationId"
    return try {
      val uid = requireUserId()
      if (conversationId.isBlank() || unreadMessageIds.isEmpty()) {
        return Result.success(Unit)
      }

      val convRef = firestore.collection(CONVERSATIONS_COLLECTION).document(conversationId)
      val batch = firestore.batch()
      val displayName = readerName.ifBlank { "Student" }

      unreadMessageIds.take(50).forEach { msgId ->
        val msgRef = convRef.collection(MESSAGES_SUBCOLLECTION).document(msgId)
        batch.update(
          msgRef,
          mapOf(
            "readBy" to FieldValue.arrayUnion(uid),
            "readByNames" to FieldValue.arrayUnion(displayName),
            "deliveryStatus" to MessageDeliveryStatus.READ.name,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        )
      }

      batch.update(
        convRef,
        mapOf(
          "lastMessageReadBy" to FieldValue.arrayUnion(uid),
          "lastMessageStatus" to MessageDeliveryStatus.READ.name,
          "updatedAt" to FieldValue.serverTimestamp()
        )
      )

      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, convPath)
      Result.failure(e)
    }
  }

  private fun FirestoreConversation.toDomainConversation(currentUid: String): Conversation {
    val type = enumValues<ConversationType>().firstOrNull { it.name == conversationType }
      ?: ConversationType.DIRECT

    val displayName = if (type == ConversationType.DIRECT) {
      memberNames.entries.firstOrNull { it.key != currentUid }?.value?.ifBlank { title } ?: title
    } else {
      title
    }

    val membersList = memberIds.map { memberId ->
      GroupMember(
        id = memberId,
        name = memberNames[memberId] ?: "Student",
        department = department,
        isOnline = true
      )
    }

    val updatedMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    val timeLabel = formatMillisLabel(updatedMillis)

    return Conversation(
      studentId = id,
      studentName = displayName.ifBlank { "Campus Chat" },
      studentHandle = if (type == ConversationType.DIRECT) "" else type.label,
      studentAvatarKey = "avatar_1",
      studentInstitution = institution.ifBlank { "CampusVibe" },
      studentDept = department.ifBlank { type.label },
      isOnline = true,
      lastMessage = lastMessage.ifBlank { "No messages yet" },
      lastTime = timeLabel,
      unreadCount = if (lastMessageSenderId.isNotBlank() && lastMessageSenderId != currentUid && currentUid !in lastMessageReadBy) 1 else 0,
      messages = emptyList(),
      conversationType = type,
      groupDescription = description,
      groupTopic = topic,
      members = membersList,
      memberIds = memberIds,
      isConnectedPeer = true,
      updatedAtMillis = updatedMillis,
      isFirestoreSynced = true
    )
  }

  private fun FirestoreChatMessage.toDomainMessage(currentUid: String): ChatMessage {
    val status = enumValues<MessageDeliveryStatus>().firstOrNull { it.name == deliveryStatus }
      ?: if (readBy.any { it != senderId }) MessageDeliveryStatus.READ else MessageDeliveryStatus.SENT
    val millis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    val otherReaders = readByNames.filter { it != senderName }
    return ChatMessage(
      id = id,
      senderId = senderId,
      text = text,
      timestamp = formatMillisLabel(millis),
      isFromMe = senderId == currentUid,
      senderName = senderName.ifBlank { "Student" },
      senderAvatarKey = senderAvatarKey.ifBlank { "avatar_1" },
      sentAtMillis = millis,
      deliveryStatus = status,
      readBy = readBy,
      readByNames = otherReaders,
      readAtDisplay = if (status == MessageDeliveryStatus.READ) formatMillisLabel(millis) else null
    )
  }

  private fun formatMillisLabel(millis: Long): String {
    if (millis <= 0L) return "Just now"
    val formatter = timeFormatThreadLocal.get() ?: SimpleDateFormat("h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
  }
}
