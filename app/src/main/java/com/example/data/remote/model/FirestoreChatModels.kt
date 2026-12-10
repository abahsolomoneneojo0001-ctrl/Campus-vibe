package com.example.data.remote.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

/**
 * Firestore document model representing a direct or group conversation in "/conversations/{conversationId}".
 * All fields have default values and @Keep/@IgnoreExtraProperties for safe deserialization.
 */
@Keep
@IgnoreExtraProperties
data class FirestoreConversation(
  @DocumentId
  val id: String = "",
  val conversationType: String = "DIRECT", // "DIRECT", "STUDY_GROUP", "SOCIAL_GROUP"
  val title: String = "",
  val description: String = "",
  val topic: String = "",
  val institution: String = "",
  val department: String = "",
  val createdBy: String = "",
  val memberIds: List<String> = emptyList(),
  val memberNames: Map<String, String> = emptyMap(),
  val lastMessage: String = "",
  val lastMessageSenderId: String = "",
  val lastMessageSenderName: String = "",
  val lastMessageStatus: String = "SENT",
  val lastMessageReadBy: List<String> = emptyList(),
  @ServerTimestamp
  val createdAt: Timestamp? = null,
  @ServerTimestamp
  val updatedAt: Timestamp? = null
)

/**
 * Firestore document model representing an individual message in "/conversations/{conversationId}/messages/{messageId}".
 * Denormalizes memberIds from parent conversation for low-latency flat security rule checks.
 */
@Keep
@IgnoreExtraProperties
data class FirestoreChatMessage(
  @DocumentId
  val id: String = "",
  val conversationId: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val senderAvatarKey: String = "avatar_1",
  val text: String = "",
  val memberIds: List<String> = emptyList(),
  val deliveryStatus: String = "SENT",
  val readBy: List<String> = emptyList(),
  val readByNames: List<String> = emptyList(),
  @ServerTimestamp
  val createdAt: Timestamp? = null,
  @ServerTimestamp
  val updatedAt: Timestamp? = null
)
