package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.*
import com.example.data.remote.repository.MessagingFirestoreRepository
import com.example.data.repository.CampusRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavTab {
  HOME,
  DISCOVER,
  CREATE,
  EVENTS,
  PROFILE
}

enum class DiscoverScope(val label: String) {
  SAME_CAMPUS("Same Campus"),
  SAME_INSTITUTION("Same University"),
  SAME_CITY("Same City"),
  SAME_STATE("Same State"),
  ALL("All Campuses")
}

enum class DiscoverSubTab(val label: String) {
  PEOPLE("People"),
  SUGGESTED("Suggested Friends"),
  NEARBY("Nearby (GPS Radius)")
}

enum class FeedFilter(val label: String, val iconText: String) {
  ALL("All Feed", "🔥"),
  TRENDING("Trending", "⚡"),
  POLLS("Polls", "📊"),
  QUESTIONS("Questions", "❓"),
  CAMPUS_LIFE("Campus Life", "🏛️")
}

enum class EventFilter(val label: String) {
  ALL("All Events"),
  PARTIES("Parties 🎉"),
  TECH("Tech & Hackathons 💻"),
  SPORTS("Sports & Derby 🏆"),
  MUSIC("Music & Acoustic 🎸")
}

enum class MessageInboxFilter(val label: String) {
  ALL("All"),
  DIRECT("Direct"),
  STUDY_GROUPS("Study Groups"),
  SOCIAL_GROUPS("Social Groups")
}

enum class OnboardingStep {
  WELCOME,
  CREATE_ACCOUNT,
  BUILD_PROFILE,
  COMPLETED
}

class CampusViewModel(
  private val repository: CampusRepository = CampusRepository(),
  private val messagingFirestoreRepository: MessagingFirestoreRepository? = null
) : ViewModel() {

  companion object {
    fun factory(
      context: Context,
      initialProfile: StudentProfile? = null
    ): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val repo = CampusRepository()
        if (initialProfile != null) {
          repo.setCurrentUser(initialProfile)
        }
        val firestoreMessaging = MessagingFirestoreRepository(context.applicationContext)
        CampusViewModel(
          repository = repo,
          messagingFirestoreRepository = firestoreMessaging
        )
      }
    }
  }

  val currentUser: StateFlow<StudentProfile> = repository.currentUser
  val posts: StateFlow<List<Post>> = repository.posts
  val comments: StateFlow<Map<String, List<PostComment>>> = repository.comments
  val discoverStudents: StateFlow<List<DiscoverStudent>> = repository.discoverStudents
  val events: StateFlow<List<CampusEvent>> = repository.events
  val conversations: StateFlow<List<Conversation>> = repository.conversations
  val notifications: StateFlow<List<CampusNotification>> = repository.notifications
  val selectedCampus: StateFlow<String> = repository.selectedCampus

  val connectedStudents: StateFlow<List<DiscoverStudent>> = discoverStudents
    .map { students -> students.filter { it.isConnected } }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = repository.discoverStudents.value.filter { it.isConnected }
    )

  // Navigation & UI States
  private val _currentTab = MutableStateFlow(NavTab.HOME)
  val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

  private val _onboardingStep = MutableStateFlow(OnboardingStep.COMPLETED)
  val onboardingStep: StateFlow<OnboardingStep> = _onboardingStep.asStateFlow()

  // Messaging States
  private val _activeConversationId = MutableStateFlow<String?>(null)
  val activeChatConversation: StateFlow<Conversation?> = combine(
    _activeConversationId,
    conversations
  ) { activeId, list ->
    if (activeId == null) null else list.find { it.studentId == activeId }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = null
  )

  private val _messageInboxFilter = MutableStateFlow(MessageInboxFilter.ALL)
  val messageInboxFilter: StateFlow<MessageInboxFilter> = _messageInboxFilter.asStateFlow()

  private val _messagingError = MutableStateFlow<String?>(null)
  val messagingError: StateFlow<String?> = _messagingError.asStateFlow()

  private var activeMessagesListenerJob: Job? = null

  private val _showNotificationsSheet = MutableStateFlow(false)
  val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

  private val _showCampusPicker = MutableStateFlow(false)
  val showCampusPicker: StateFlow<Boolean> = _showCampusPicker.asStateFlow()

  private val _showMessagesList = MutableStateFlow(false)
  val showMessagesList: StateFlow<Boolean> = _showMessagesList.asStateFlow()

  private val _showCreateModal = MutableStateFlow(false)
  val showCreateModal: StateFlow<Boolean> = _showCreateModal.asStateFlow()

  private val _commentingPost = MutableStateFlow<Post?>(null)
  val commentingPost: StateFlow<Post?> = _commentingPost.asStateFlow()

  // Feed Filter
  private val _feedFilter = MutableStateFlow(FeedFilter.ALL)
  val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

  // Discover Controls
  private val _discoverSubTab = MutableStateFlow(DiscoverSubTab.PEOPLE)
  val discoverSubTab: StateFlow<DiscoverSubTab> = _discoverSubTab.asStateFlow()

  private val _discoverScope = MutableStateFlow(DiscoverScope.SAME_CAMPUS)
  val discoverScope: StateFlow<DiscoverScope> = _discoverScope.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedFacultyFilter = MutableStateFlow<String?>(null)
  val selectedFacultyFilter: StateFlow<String?> = _selectedFacultyFilter.asStateFlow()

  // Events Filter
  private val _eventFilter = MutableStateFlow(EventFilter.ALL)
  val eventFilter: StateFlow<EventFilter> = _eventFilter.asStateFlow()

  // Profile Edit
  private val _showEditProfileDialog = MutableStateFlow(false)
  val showEditProfileDialog: StateFlow<Boolean> = _showEditProfileDialog.asStateFlow()

  init {
    startFirestoreMessagingSyncIfAuthenticated()
  }

  private fun startFirestoreMessagingSyncIfAuthenticated() {
    val firestoreRepo = messagingFirestoreRepository ?: return
    val currentUid = try {
      Firebase.auth.currentUser?.uid
    } catch (_: Exception) {
      null
    }
    if (currentUid.isNullOrBlank()) return

    viewModelScope.launch {
      firestoreRepo.observeConversations().collect { result ->
        result.onSuccess { remoteList ->
          repository.mergeRemoteConversations(remoteList)
        }.onFailure { err ->
          _messagingError.value = err.localizedMessage
        }
      }
    }
  }

  fun setTab(tab: NavTab) {
    _currentTab.value = tab
  }

  fun setOnboardingStep(step: OnboardingStep) {
    _onboardingStep.value = step
  }

  fun setCurrentUser(profile: StudentProfile) {
    repository.setCurrentUser(profile)
  }

  fun setMessageInboxFilter(filter: MessageInboxFilter) {
    _messageInboxFilter.value = filter
  }

  fun clearMessagingError() {
    _messagingError.value = null
  }

  fun openChat(conversation: Conversation) {
    _activeConversationId.value = conversation.studentId
    _showMessagesList.value = true
    markConversationAsRead(conversation.studentId)
    startObservingConversationMessages(conversation)
  }

  fun startDirectChatWithStudent(student: DiscoverStudent) {
    val conv = repository.openOrCreateDirectConversation(student)
    _activeConversationId.value = conv.studentId
    _showMessagesList.value = true
    markConversationAsRead(conv.studentId)
    startObservingConversationMessages(conv)
  }

  fun openChatWithStudent(student: DiscoverStudent) {
    val existing = repository.conversations.value.find { !it.isGroupChat && it.studentId == student.id }
    val conv = existing ?: repository.openOrCreateDirectConversation(student)
    _activeConversationId.value = conv.studentId
    _showMessagesList.value = true
    markConversationAsRead(conv.studentId)
    if (conv.messages.isEmpty()) {
      sendMessage(conv.studentId, "Hey ${student.name}! Saw you on CampusVibe 👋")
    }
    startObservingConversationMessages(conv)
  }

  private fun startObservingConversationMessages(conversation: Conversation) {
    activeMessagesListenerJob?.cancel()
    val firestoreRepo = messagingFirestoreRepository ?: return
    if (!conversation.isFirestoreSynced) return
    val currentUid = try {
      Firebase.auth.currentUser?.uid
    } catch (_: Exception) {
      null
    }
    if (currentUid.isNullOrBlank()) return

    activeMessagesListenerJob = viewModelScope.launch {
      firestoreRepo.observeMessages(conversation.studentId).collect { result ->
        result.onSuccess { remoteMsgs ->
          repository.mergeRemoteMessages(conversation.studentId, remoteMsgs)
          if (_activeConversationId.value == conversation.studentId) {
            markConversationAsRead(conversation.studentId)
          }
        }.onFailure { err ->
          _messagingError.value = err.localizedMessage
        }
      }
    }
  }

  fun createGroupChat(
    title: String,
    groupType: ConversationType,
    description: String,
    topic: String,
    selectedMembers: List<DiscoverStudent>
  ) {
    if (title.isBlank()) return
    val me = currentUser.value
    val firestoreRepo = messagingFirestoreRepository
    val uid = try {
      Firebase.auth.currentUser?.uid
    } catch (_: Exception) {
      null
    }

    if (firestoreRepo != null && !uid.isNullOrBlank()) {
      viewModelScope.launch {
        val memberNames = selectedMembers.associate { it.id to it.name }
        val result = firestoreRepo.createGroupConversation(
          title = title,
          groupType = groupType,
          description = description,
          topic = topic,
          institution = me.institution,
          department = me.department,
          currentUserName = me.name,
          memberIdsInput = selectedMembers.map { it.id },
          memberNamesInput = memberNames
        )
        val createdId = result.getOrNull()
        val group = repository.createGroupConversation(
          title = title,
          groupType = groupType,
          description = description,
          topic = topic,
          selectedMembers = selectedMembers,
          customId = createdId,
          isFirestoreSynced = createdId != null
        )
        openChat(group)
      }
    } else {
      val group = repository.createGroupConversation(
        title = title,
        groupType = groupType,
        description = description,
        topic = topic,
        selectedMembers = selectedMembers
      )
      openChat(group)
    }
  }

  fun addMembersToGroup(conversationId: String, newMembers: List<DiscoverStudent>) {
    repository.addMembersToGroup(conversationId, newMembers)
  }

  fun markConversationAsRead(conversationId: String) {
    val newlyReadIds = repository.markConversationAsRead(conversationId)
    val conv = repository.conversations.value.find { it.studentId == conversationId }
    val firestoreRepo = messagingFirestoreRepository
    if (newlyReadIds.isNotEmpty() && conv?.isFirestoreSynced == true && firestoreRepo != null) {
      viewModelScope.launch {
        firestoreRepo.markMessagesAsRead(
          conversationId = conversationId,
          readerName = currentUser.value.name,
          unreadMessageIds = newlyReadIds
        )
      }
    }
  }

  fun closeChat() {
    activeMessagesListenerJob?.cancel()
    activeMessagesListenerJob = null
    _activeConversationId.value = null
  }

  fun setShowMessagesList(show: Boolean) {
    _showMessagesList.value = show
    if (!show) {
      closeChat()
    }
  }

  fun setShowNotificationsSheet(show: Boolean) {
    _showNotificationsSheet.value = show
  }

  fun setShowCampusPicker(show: Boolean) {
    _showCampusPicker.value = show
  }

  fun setShowCreateModal(show: Boolean) {
    _showCreateModal.value = show
  }

  fun openComments(post: Post) {
    _commentingPost.value = post
  }

  fun closeComments() {
    _commentingPost.value = null
  }

  fun setFeedFilter(filter: FeedFilter) {
    _feedFilter.value = filter
  }

  fun setDiscoverSubTab(subTab: DiscoverSubTab) {
    _discoverSubTab.value = subTab
  }

  fun setDiscoverScope(scope: DiscoverScope) {
    _discoverScope.value = scope
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setFacultyFilter(faculty: String?) {
    _selectedFacultyFilter.value = faculty
  }

  fun setEventFilter(filter: EventFilter) {
    _eventFilter.value = filter
  }

  fun setShowEditProfileDialog(show: Boolean) {
    _showEditProfileDialog.value = show
  }

  // Repository pass-throughs
  fun toggleLike(postId: String) = repository.toggleLike(postId)
  fun toggleBookmark(postId: String) = repository.toggleBookmark(postId)
  fun votePoll(postId: String, optionId: Int) = repository.votePoll(postId, optionId)
  fun answerQuestion(postId: String, text: String) = repository.answerQuestion(postId, text)
  fun addComment(
    postId: String,
    text: String,
    parentCommentId: String? = null,
    replyToAuthor: String? = null
  ) = repository.addComment(postId, text, parentCommentId, replyToAuthor)

  fun toggleLikeComment(postId: String, commentId: String) =
    repository.toggleLikeComment(postId, commentId)
  fun toggleConnect(studentId: String) = repository.toggleConnect(studentId)
  fun toggleFollow(studentId: String) = repository.toggleFollow(studentId)
  fun toggleEventAttendance(eventId: String) = repository.toggleEventAttendance(eventId)

  fun sendMessage(studentId: String, text: String) {
    val sentMsg = repository.sendMessageAndReturn(studentId, text) ?: return
    val conv = repository.conversations.value.find { it.studentId == studentId } ?: return
    val firestoreRepo = messagingFirestoreRepository

    if (conv.isFirestoreSynced && firestoreRepo != null) {
      viewModelScope.launch {
        firestoreRepo.sendMessage(
          conversationId = conv.studentId,
          senderName = currentUser.value.name,
          senderAvatarKey = currentUser.value.avatarKey,
          text = sentMsg.text,
          memberIds = conv.memberIds
        ).onFailure { err ->
          _messagingError.value = err.localizedMessage
        }
      }
    } else {
      // Simulate real-time delivery & read-receipt confirmation for local campus peers & groups
      viewModelScope.launch {
        delay(350L)
        repository.updateMessageReceipt(
          conversationId = conv.studentId,
          messageId = sentMsg.id,
          status = MessageDeliveryStatus.DELIVERED
        )
        delay(650L)
        if (conv.isGroupChat) {
          val readers = conv.members.filter { it.id != currentUser.value.id }.take(2)
          readers.forEach { member ->
            repository.updateMessageReceipt(
              conversationId = conv.studentId,
              messageId = sentMsg.id,
              status = MessageDeliveryStatus.READ,
              readerId = member.id,
              readerName = member.name,
              readAtDisplay = "Just now"
            )
          }
          if (readers.isEmpty()) {
            repository.updateMessageReceipt(
              conversationId = conv.studentId,
              messageId = sentMsg.id,
              status = MessageDeliveryStatus.READ,
              readAtDisplay = "Just now"
            )
          }
        } else {
          repository.updateMessageReceipt(
            conversationId = conv.studentId,
            messageId = sentMsg.id,
            status = MessageDeliveryStatus.READ,
            readerId = conv.studentId,
            readerName = conv.studentName,
            readAtDisplay = "Just now"
          )
        }
      }
    }
  }

  fun updateProfile(profile: StudentProfile) = repository.updateProfile(profile)
  fun setCampus(campus: String) = repository.setCampus(campus)
  fun markNotificationAsRead(id: String) = repository.markNotificationAsRead(id)

  fun createPost(
    type: PostType,
    content: String,
    pollOptions: List<String> = emptyList(),
    questionTopic: String? = null,
    tags: List<String> = emptyList(),
    imageUri: String? = null
  ) {
    repository.createPost(type, content, pollOptions, questionTopic, tags, imageUri)
    _showCreateModal.value = false
    _currentTab.value = NavTab.HOME
  }

  fun startOnboarding() {
    _onboardingStep.value = OnboardingStep.WELCOME
  }

  fun completeOnboarding(profile: StudentProfile) {
    repository.updateProfile(profile.copy(isOnboarded = true))
    _onboardingStep.value = OnboardingStep.COMPLETED
  }
}
