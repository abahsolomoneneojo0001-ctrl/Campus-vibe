package com.example.data.model

enum class MessageDeliveryStatus(val label: String) {
  SENDING("Sending"),
  SENT("Sent"),
  DELIVERED("Delivered"),
  READ("Read")
}

enum class ConversationType(val label: String) {
  DIRECT("Direct"),
  STUDY_GROUP("Study Group"),
  SOCIAL_GROUP("Social Group")
}

data class GroupMember(
  val id: String,
  val name: String,
  val handle: String = "",
  val avatarKey: String = "avatar_1",
  val department: String = "",
  val isOnline: Boolean = true
)

data class ChatMessage(
  val id: String,
  val senderId: String,
  val text: String,
  val timestamp: String,
  val isFromMe: Boolean,
  val senderName: String = "",
  val senderAvatarKey: String = "avatar_1",
  val sentAtMillis: Long = System.currentTimeMillis(),
  val deliveryStatus: MessageDeliveryStatus = if (isFromMe) MessageDeliveryStatus.DELIVERED else MessageDeliveryStatus.READ,
  val readBy: List<String> = emptyList(),
  val readByNames: List<String> = emptyList(),
  val readAtDisplay: String? = null
)

data class Conversation(
  val studentId: String,
  val studentName: String,
  val studentHandle: String = "",
  val studentAvatarKey: String = "avatar_1",
  val studentInstitution: String = "",
  val studentDept: String = "",
  val isOnline: Boolean = true,
  val lastMessage: String = "",
  val lastTime: String = "",
  val unreadCount: Int = 0,
  val messages: List<ChatMessage> = emptyList(),
  val conversationType: ConversationType = ConversationType.DIRECT,
  val groupDescription: String = "",
  val groupTopic: String = "",
  val members: List<GroupMember> = emptyList(),
  val memberIds: List<String> = emptyList(),
  val isConnectedPeer: Boolean = true,
  val typingStudentName: String? = null,
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val isFirestoreSynced: Boolean = false
) {
  val isGroupChat: Boolean
    get() = conversationType != ConversationType.DIRECT
}

enum class NotificationType {
  CONNECTION_REQUEST,
  CONNECTION_ACCEPTED,
  POST_LIKE,
  POST_COMMENT,
  EVENT_REMINDER,
  POLL_VOTE,
  CAMPUS_TRENDING
}

data class CampusNotification(
  val id: String,
  val title: String,
  val message: String,
  val timeAgo: String,
  val type: NotificationType,
  val senderAvatarKey: String,
  val isRead: Boolean = false,
  val actionLabel: String? = null
)
