package com.example

import com.example.data.model.ConversationType
import com.example.data.model.MessageDeliveryStatus
import com.example.data.repository.CampusRepository
import com.example.ui.CampusViewModel
import com.example.ui.MessageInboxFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MessagingFeatureTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `direct chat with connected student opens cleanly and tracks read receipts`() = runTest(testDispatcher) {
    val repo = CampusRepository()
    val viewModel = CampusViewModel(repository = repo)
    runCurrent()

    val connected = viewModel.connectedStudents.value
    assertTrue("Expected seeded connected students", connected.isNotEmpty())

    val jordan = connected.first { it.id == "s2" }
    viewModel.startDirectChatWithStudent(jordan)
    runCurrent()

    val active = viewModel.activeChatConversation.value
    assertNotNull(active)
    assertEquals(ConversationType.DIRECT, active?.conversationType)
    assertTrue(active?.isConnectedPeer == true)
    // Opening chat automatically marks incoming messages as read
    assertEquals(0, active?.unreadCount)
    assertTrue(active?.messages?.all { it.isFromMe || it.deliveryStatus == MessageDeliveryStatus.READ } == true)

    // Send a new message and verify SENT -> DELIVERED -> READ progression
    viewModel.sendMessage(jordan.id, "See you at the Quad!")
    runCurrent()
    val afterSend = viewModel.activeChatConversation.value?.messages?.last()
    assertNotNull(afterSend)
    assertEquals(MessageDeliveryStatus.SENT, afterSend?.deliveryStatus)

    advanceTimeBy(400L)
    runCurrent()
    val afterDelivered = viewModel.activeChatConversation.value?.messages?.last()
    assertEquals(MessageDeliveryStatus.DELIVERED, afterDelivered?.deliveryStatus)

    advanceTimeBy(700L)
    runCurrent()
    val afterRead = viewModel.activeChatConversation.value?.messages?.last()
    assertEquals(MessageDeliveryStatus.READ, afterRead?.deliveryStatus)
    assertTrue(afterRead?.readByNames?.contains("Jordan Hayes") == true)
  }

  @Test
  fun `study and social group chat creation includes members and read receipts`() = runTest(testDispatcher) {
    val repo = CampusRepository()
    val viewModel = CampusViewModel(repository = repo)
    runCurrent()

    val connected = viewModel.connectedStudents.value
    viewModel.createGroupChat(
      title = "AI Study Pod",
      groupType = ConversationType.STUDY_GROUP,
      description = "Weekly ML & Android study group",
      topic = "CS 401",
      selectedMembers = connected
    )
    runCurrent()

    val group = viewModel.activeChatConversation.value
    assertNotNull(group)
    assertEquals(ConversationType.STUDY_GROUP, group?.conversationType)
    assertEquals("AI Study Pod", group?.studentName)
    assertEquals(1 + connected.size, group?.members?.size)

    // Create a Social Group as well
    viewModel.createGroupChat(
      title = "Campus Concert Crew",
      groupType = ConversationType.SOCIAL_GROUP,
      description = "Friday acoustic night meetup",
      topic = "Music & Social",
      selectedMembers = connected
    )
    runCurrent()

    val socialGroup = viewModel.activeChatConversation.value
    assertEquals(ConversationType.SOCIAL_GROUP, socialGroup?.conversationType)

    // Verify inbox filtering supports Direct, Study Groups, and Social Groups
    viewModel.setMessageInboxFilter(MessageInboxFilter.STUDY_GROUPS)
    val studyCount = viewModel.conversations.value.count { it.conversationType == ConversationType.STUDY_GROUP }
    assertTrue(studyCount >= 3)

    val socialCount = viewModel.conversations.value.count { it.conversationType == ConversationType.SOCIAL_GROUP }
    assertTrue(socialCount >= 2)
  }

  @Test
  fun `incoming message increments unread count until conversation is marked read`() {
    val repo = CampusRepository()
    val group = repo.conversations.value.first { it.conversationType == ConversationType.STUDY_GROUP }
    repo.markConversationAsRead(group.studentId)
    assertEquals(0, repo.conversations.value.first { it.studentId == group.studentId }.unreadCount)

    repo.receiveIncomingMessage(
      conversationId = group.studentId,
      senderId = "s3",
      senderName = "Marcus Adebayo",
      senderAvatarKey = "avatar_4",
      text = "Pushed the study guide!",
      markImmediatelyRead = false
    )

    val updatedUnread = repo.conversations.value.first { it.studentId == group.studentId }
    assertEquals(1, updatedUnread.unreadCount)
    assertFalse(updatedUnread.messages.last().deliveryStatus == MessageDeliveryStatus.READ)

    val readIds = repo.markConversationAsRead(group.studentId)
    assertTrue(readIds.isNotEmpty())
    val afterMarkRead = repo.conversations.value.first { it.studentId == group.studentId }
    assertEquals(0, afterMarkRead.unreadCount)
    assertEquals(MessageDeliveryStatus.READ, afterMarkRead.messages.last().deliveryStatus)
  }
}
