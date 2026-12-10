package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Conversation
import com.example.data.model.ConversationType
import com.example.data.model.DiscoverStudent
import com.example.ui.CampusViewModel
import com.example.ui.MessageInboxFilter
import com.example.ui.components.ActiveChatPane
import com.example.ui.components.ConversationAvatar
import com.example.ui.components.CreateGroupChatDialog
import com.example.ui.components.ReadReceiptStatusIcon
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val conversations by viewModel.conversations.collectAsState()
  val activeConv by viewModel.activeChatConversation.collectAsState()
  val connectedStudents by viewModel.connectedStudents.collectAsState()
  val allStudents by viewModel.discoverStudents.collectAsState()
  val selectedFilter by viewModel.messageInboxFilter.collectAsState()
  val messagingError by viewModel.messagingError.collectAsState()

  var searchQuery by remember { mutableStateOf("") }
  var showCreateGroupDialog by remember { mutableStateOf(false) }

  BackHandler(enabled = true) {
    when {
      showCreateGroupDialog -> showCreateGroupDialog = false
      activeConv != null -> viewModel.closeChat()
      else -> viewModel.setShowMessagesList(false)
    }
  }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    val currentConv = activeConv
    if (currentConv == null) {
      val filteredConversations = remember(conversations, selectedFilter, searchQuery) {
        conversations
          .filter { conv ->
            when (selectedFilter) {
              MessageInboxFilter.ALL -> true
              MessageInboxFilter.DIRECT -> conv.conversationType == ConversationType.DIRECT
              MessageInboxFilter.STUDY_GROUPS -> conv.conversationType == ConversationType.STUDY_GROUP
              MessageInboxFilter.SOCIAL_GROUPS -> conv.conversationType == ConversationType.SOCIAL_GROUP
            }
          }
          .filter { conv ->
            val q = searchQuery.trim().lowercase()
            q.isBlank() ||
              conv.studentName.lowercase().contains(q) ||
              conv.studentDept.lowercase().contains(q) ||
              conv.lastMessage.lowercase().contains(q) ||
              conv.groupTopic.lowercase().contains(q)
          }
      }

      val unreadCountsByFilter = remember(conversations) {
        var total = 0
        var direct = 0
        var study = 0
        var social = 0
        conversations.forEach { conv ->
          total += conv.unreadCount
          when (conv.conversationType) {
            ConversationType.DIRECT -> direct += conv.unreadCount
            ConversationType.STUDY_GROUP -> study += conv.unreadCount
            ConversationType.SOCIAL_GROUP -> social += conv.unreadCount
          }
        }
        mapOf(
          MessageInboxFilter.ALL to total,
          MessageInboxFilter.DIRECT to direct,
          MessageInboxFilter.STUDY_GROUPS to study,
          MessageInboxFilter.SOCIAL_GROUPS to social
        )
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
      ) {
        TopAppBar(
          title = {
            Column {
              Text("Campus Messages", fontWeight = FontWeight.Bold, fontSize = 18.sp)
              Text(
                text = "Direct chats, study pods & social groups",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = { viewModel.setShowMessagesList(false) },
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
          actions = {
            FilledTonalButton(
              onClick = { showCreateGroupDialog = true },
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier
                .padding(end = 8.dp)
                .testTag("create_group_button")
            ) {
              Icon(Icons.Default.GroupAdd, contentDescription = "New group chat", modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("New Group", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (messagingError != null) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = messagingError ?: "",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
              )
              IconButton(onClick = { viewModel.clearMessagingError() }) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss error")
              }
            }
          }
        }

        // Search input
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search chats, connected peers, or groups...", fontSize = 13.sp) },
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search messages", tint = CampusPrimary)
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("messages_search_input")
        )

        // Connected Students quick direct chat strip
        if (connectedStudents.isNotEmpty()) {
          ConnectedStudentsQuickChatStrip(
            connectedStudents = connectedStudents,
            onStudentClick = { student -> viewModel.startDirectChatWithStudent(student) }
          )
        }

        // Inbox Category Filter Chips (All, Direct, Study Groups, Social Groups)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          MessageInboxFilter.entries.forEach { filter ->
            val selected = selectedFilter == filter
            val countForFilter = unreadCountsByFilter[filter] ?: 0
            FilterChip(
              selected = selected,
              onClick = { viewModel.setMessageInboxFilter(filter) },
              label = {
                val badge = if (countForFilter > 0) " ($countForFilter)" else ""
                Text(
                  text = "${filter.label}$badge",
                  fontSize = 12.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = when (filter) {
                    MessageInboxFilter.ALL -> Icons.Default.Forum
                    MessageInboxFilter.DIRECT -> Icons.Default.Person
                    MessageInboxFilter.STUDY_GROUPS -> Icons.Default.MenuBook
                    MessageInboxFilter.SOCIAL_GROUPS -> Icons.Default.Celebration
                  },
                  contentDescription = null,
                  modifier = Modifier.size(15.dp)
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CampusPrimary.copy(alpha = 0.14f),
                selectedLabelColor = CampusPrimary,
                selectedLeadingIconColor = CampusPrimary
              ),
              modifier = Modifier.testTag("filter_tab_${filter.name}")
            )
          }
        }

        if (filteredConversations.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No matching conversations",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Message a connected student above or start a new Study/Social group.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(
              items = filteredConversations,
              key = { it.studentId },
              contentType = { it.conversationType }
            ) { conv ->
              ConversationInboxCard(
                conv = conv,
                onClick = { viewModel.openChat(conv) }
              )
            }
          }
        }
      }
    } else {
      ActiveChatPane(
        conversation = currentConv,
        connectedStudents = connectedStudents,
        allStudents = allStudents,
        onBack = { viewModel.closeChat() },
        onSendMessage = { text -> viewModel.sendMessage(currentConv.studentId, text) },
        onMarkAsRead = { viewModel.markConversationAsRead(currentConv.studentId) },
        onAddMembers = { peers -> viewModel.addMembersToGroup(currentConv.studentId, peers) }
      )
    }
  }

  if (showCreateGroupDialog) {
    CreateGroupChatDialog(
      connectedStudents = connectedStudents,
      allStudents = allStudents,
      onDismiss = { showCreateGroupDialog = false },
      onCreateGroup = { title, type, desc, topic, members ->
        showCreateGroupDialog = false
        viewModel.createGroupChat(
          title = title,
          groupType = type,
          description = desc,
          topic = topic,
          selectedMembers = members
        )
      }
    )
  }
}

@Composable
private fun ConnectedStudentsQuickChatStrip(
  connectedStudents: List<DiscoverStudent>,
  onStudentClick: (DiscoverStudent) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp, bottom = 4.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Connected Students • Tap to Chat",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "${connectedStudents.size} online",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = CampusEmerald
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      items(
        items = connectedStudents,
        key = { it.id },
        contentType = { "connected_student" }
      ) { student ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .width(68.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onStudentClick(student) }
            .padding(vertical = 4.dp)
            .testTag("connected_student_chip_${student.id}")
        ) {
          StudentAvatar(
            name = student.name,
            size = 48.dp,
            showOnline = true,
            avatarKey = student.avatarKey
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = student.name.substringBefore(" "),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = student.department,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
private fun ConversationInboxCard(
  conv: Conversation,
  onClick: () -> Unit
) {
  val lastMsg = conv.messages.lastOrNull()

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("conversation_item_${conv.studentId}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ConversationAvatar(conversation = conv, size = 50.dp)

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = conv.studentName,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = conv.lastTime,
            fontSize = 11.sp,
            fontWeight = if (conv.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
            color = if (conv.unreadCount > 0) CampusPrimary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          when (conv.conversationType) {
            ConversationType.STUDY_GROUP -> {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = CampusPrimary.copy(alpha = 0.12f)
              ) {
                Text(
                  text = "Study Group • ${conv.members.size}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = CampusPrimary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            ConversationType.SOCIAL_GROUP -> {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = CampusSecondary.copy(alpha = 0.12f)
              ) {
                Text(
                  text = "Social Group • ${conv.members.size}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = CampusSecondary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            ConversationType.DIRECT -> {
              if (conv.isConnectedPeer) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = CampusEmerald.copy(alpha = 0.12f)
                ) {
                  Text(
                    text = "Connected",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CampusEmerald,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
            }
          }

          Text(
            text = if (conv.isGroupChat) conv.groupTopic.ifBlank { conv.studentDept } else "${conv.studentDept} • ${conv.studentInstitution}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          if (lastMsg != null && lastMsg.isFromMe) {
            ReadReceiptStatusIcon(status = lastMsg.deliveryStatus, size = 14.dp)
          }
          Text(
            text = conv.lastMessage,
            fontSize = 13.sp,
            fontWeight = if (conv.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
            color = if (conv.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      if (conv.unreadCount > 0) {
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(CampusPrimary),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = conv.unreadCount.toString(),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
