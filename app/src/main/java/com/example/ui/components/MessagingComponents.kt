package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.ConversationType
import com.example.data.model.DiscoverStudent
import com.example.data.model.MessageDeliveryStatus
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.OnlineGreen

@Composable
fun ConversationAvatar(
  conversation: Conversation,
  size: Dp = 50.dp,
  modifier: Modifier = Modifier
) {
  when (conversation.conversationType) {
    ConversationType.DIRECT -> {
      StudentAvatar(
        name = conversation.studentName,
        size = size,
        showOnline = conversation.isOnline,
        avatarKey = conversation.studentAvatarKey,
        modifier = modifier
      )
    }
    ConversationType.STUDY_GROUP, ConversationType.SOCIAL_GROUP -> {
      val isStudy = conversation.conversationType == ConversationType.STUDY_GROUP
      val gradient = if (isStudy) {
        Brush.linearGradient(listOf(CampusPrimary, Color(0xFF3B82F6)))
      } else {
        Brush.linearGradient(listOf(CampusSecondary, Color(0xFFF59E0B)))
      }
      Box(modifier = modifier.size(size)) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(size * 0.34f))
            .background(gradient),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isStudy) Icons.Default.MenuBook else Icons.Default.Celebration,
            contentDescription = conversation.conversationType.label,
            tint = Color.White,
            modifier = Modifier.size(size * 0.5f)
          )
        }
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
          Text(
            text = "${conversation.members.size.coerceAtLeast(2)}",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isStudy) CampusPrimary else CampusSecondary
          )
        }
      }
    }
  }
}

@Composable
fun ReadReceiptStatusIcon(
  status: MessageDeliveryStatus,
  modifier: Modifier = Modifier,
  size: Dp = 15.dp,
  tintOverride: Color? = null
) {
  val (icon, tint, description) = when (status) {
    MessageDeliveryStatus.SENDING -> Triple(
      Icons.Default.Schedule,
      tintOverride ?: MaterialTheme.colorScheme.onSurfaceVariant,
      "Sending"
    )
    MessageDeliveryStatus.SENT -> Triple(
      Icons.Default.Check,
      tintOverride ?: MaterialTheme.colorScheme.onSurfaceVariant,
      "Sent"
    )
    MessageDeliveryStatus.DELIVERED -> Triple(
      Icons.Default.DoneAll,
      tintOverride ?: MaterialTheme.colorScheme.onSurfaceVariant,
      "Delivered"
    )
    MessageDeliveryStatus.READ -> Triple(
      Icons.Default.DoneAll,
      tintOverride ?: CampusEmerald,
      "Read"
    )
  }

  Icon(
    imageVector = icon,
    contentDescription = description,
    tint = tint,
    modifier = modifier.size(size)
  )
}

@Composable
fun ActiveChatPane(
  conversation: Conversation,
  connectedStudents: List<DiscoverStudent>,
  allStudents: List<DiscoverStudent>,
  onBack: () -> Unit,
  onSendMessage: (String) -> Unit,
  onMarkAsRead: () -> Unit,
  onAddMembers: (List<DiscoverStudent>) -> Unit,
  modifier: Modifier = Modifier
) {
  var inputMessage by remember(conversation.studentId) { mutableStateOf("") }
  var showMembersDialog by remember(conversation.studentId) { mutableStateOf(false) }
  val listState = rememberLazyListState()

  val quickReplies = remember(conversation.conversationType) {
    when (conversation.conversationType) {
      ConversationType.STUDY_GROUP -> listOf(
        "On my way to the library 📚",
        "Sharing my notes now 📝",
        "Anyone free for a study sprint?",
        "Got the past questions!"
      )
      ConversationType.SOCIAL_GROUP -> listOf(
        "Count me in! 🎉",
        "Meet at the SU Quad?",
        "Grabbing food first 🍔",
        "See everyone tonight!"
      )
      ConversationType.DIRECT -> listOf(
        "Library study? 📚",
        "Grabbing lunch at Cafeteria? 🍔",
        "Going to the party tonight? 🎉",
        "Hey, nice to connect! 👋"
      )
    }
  }

  // Automatically mark incoming messages as read when chat is visible or new messages arrive
  LaunchedEffect(conversation.studentId, conversation.messages.size) {
    if (conversation.unreadCount > 0 || conversation.messages.any { !it.isFromMe && it.deliveryStatus != MessageDeliveryStatus.READ }) {
      onMarkAsRead()
    }
    if (conversation.messages.isNotEmpty()) {
      listState.animateScrollToItem(conversation.messages.lastIndex)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .imePadding()
  ) {
    // Chat Header
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      shadowElevation = 1.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("chat_back_button")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to inbox")
        }

        ConversationAvatar(conversation = conversation, size = 42.dp)

        Spacer(modifier = Modifier.width(10.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .clickable(enabled = conversation.isGroupChat) { showMembersDialog = true }
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = conversation.studentName,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )
            if (conversation.isGroupChat) {
              val isStudy = conversation.conversationType == ConversationType.STUDY_GROUP
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = (if (isStudy) CampusPrimary else CampusSecondary).copy(alpha = 0.14f)
              ) {
                Text(
                  text = if (isStudy) "Study" else "Social",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isStudy) CampusPrimary else CampusSecondary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            } else if (conversation.isConnectedPeer) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = CampusEmerald.copy(alpha = 0.14f)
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

          val subtitle = if (conversation.isGroupChat) {
            val onlineCount = conversation.members.count { it.isOnline }.coerceAtLeast(1)
            val topicSuffix = if (conversation.groupTopic.isNotBlank()) " • ${conversation.groupTopic}" else ""
            "${conversation.members.size} members ($onlineCount online)$topicSuffix"
          } else {
            if (conversation.isOnline) "Online on campus • ${conversation.studentDept}" else conversation.studentDept
          }

          Text(
            text = subtitle,
            fontSize = 11.sp,
            color = if (conversation.isOnline) CampusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        if (conversation.isGroupChat) {
          IconButton(
            onClick = { showMembersDialog = true },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("group_members_button")
          ) {
            Icon(
              imageVector = Icons.Default.Group,
              contentDescription = "View group members",
              tint = CampusPrimary
            )
          }
        }
      }
    }

    // Group topic banner for Study / Social groups
    if (conversation.isGroupChat && conversation.groupDescription.isNotBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = if (conversation.conversationType == ConversationType.STUDY_GROUP) Icons.Default.AutoStories else Icons.Default.Groups,
            contentDescription = null,
            tint = CampusPrimary,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = conversation.groupDescription,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    // Message bubbles list
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (conversation.messages.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = if (conversation.isGroupChat) "Welcome to ${conversation.studentName}!" else "Start your chat with ${conversation.studentName}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Messages update in real time with read receipts.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      items(
        items = conversation.messages,
        key = { it.id },
        contentType = { if (it.isFromMe) "outgoing_msg" else "incoming_msg" }
      ) { msg ->
        MessageBubbleRow(
          msg = msg,
          isGroupChat = conversation.isGroupChat,
          totalGroupMembers = conversation.members.size
        )
      }
    }

    // Quick campus reply chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      quickReplies.forEach { chip ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.clickable { onSendMessage(chip) }
        ) {
          Text(
            text = chip,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }

    // Message input row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      OutlinedTextField(
        value = inputMessage,
        onValueChange = { inputMessage = it },
        placeholder = {
          Text(
            text = if (conversation.isGroupChat) "Message ${conversation.studentName}..." else "Message ${conversation.studentName}...",
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("chat_input_field"),
        maxLines = 3
      )

      IconButton(
        onClick = {
          if (inputMessage.isNotBlank()) {
            onSendMessage(inputMessage.trim())
            inputMessage = ""
          }
        },
        enabled = inputMessage.isNotBlank(),
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(if (inputMessage.isNotBlank()) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant)
          .testTag("send_message_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Send,
          contentDescription = "Send message",
          tint = if (inputMessage.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(19.dp)
        )
      }
    }
  }

  if (showMembersDialog && conversation.isGroupChat) {
    val availablePeers = remember(connectedStudents, allStudents) {
      (connectedStudents + allStudents).distinctBy { it.id }
    }
    GroupMembersDialog(
      conversation = conversation,
      availablePeers = availablePeers,
      onDismiss = { showMembersDialog = false },
      onAddMembers = { peers ->
        onAddMembers(peers)
        showMembersDialog = false
      }
    )
  }
}

@Composable
private fun MessageBubbleRow(
  msg: ChatMessage,
  isGroupChat: Boolean,
  totalGroupMembers: Int
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start,
    verticalAlignment = Alignment.Bottom
  ) {
    if (!msg.isFromMe && isGroupChat) {
      StudentAvatar(
        name = msg.senderName.ifBlank { "Student" },
        size = 30.dp,
        avatarKey = msg.senderAvatarKey
      )
      Spacer(modifier = Modifier.width(8.dp))
    }

    Column(
      horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start,
      modifier = Modifier.widthIn(max = 285.dp)
    ) {
      if (!msg.isFromMe && isGroupChat && msg.senderName.isNotBlank()) {
        Text(
          text = msg.senderName,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = CampusPrimary,
          modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
        )
      }

      Surface(
        shape = RoundedCornerShape(
          topStart = 16.dp,
          topEnd = 16.dp,
          bottomStart = if (msg.isFromMe) 16.dp else 4.dp,
          bottomEnd = if (msg.isFromMe) 4.dp else 16.dp
        ),
        color = if (msg.isFromMe) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant
      ) {
        Text(
          text = msg.text,
          fontSize = 14.sp,
          lineHeight = 19.sp,
          color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
      }

      Spacer(modifier = Modifier.height(3.dp))

      // Timestamp + Read Receipt Indicator
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.testTag("read_receipt_${msg.id}")
      ) {
        Text(
          text = msg.timestamp,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (msg.isFromMe) {
          ReadReceiptStatusIcon(status = msg.deliveryStatus, size = 14.dp)

          val receiptLabel = when (msg.deliveryStatus) {
            MessageDeliveryStatus.SENDING -> "Sending"
            MessageDeliveryStatus.SENT -> "Sent"
            MessageDeliveryStatus.DELIVERED -> "Delivered"
            MessageDeliveryStatus.READ -> {
              if (isGroupChat) {
                val othersCount = (totalGroupMembers - 1).coerceAtLeast(1)
                when {
                  msg.readByNames.isEmpty() -> "Read"
                  msg.readByNames.size >= othersCount && othersCount > 1 -> "Seen by everyone"
                  msg.readByNames.size <= 2 -> "Seen by ${msg.readByNames.joinToString(", ") { it.substringBefore(" ") }}"
                  else -> "Seen by ${msg.readByNames.first().substringBefore(" ")} +${msg.readByNames.size - 1}"
                }
              } else {
                val at = msg.readAtDisplay?.let { " • $it" } ?: ""
                "Read$at"
              }
            }
          }

          Text(
            text = receiptLabel,
            fontSize = 10.sp,
            fontWeight = if (msg.deliveryStatus == MessageDeliveryStatus.READ) FontWeight.SemiBold else FontWeight.Normal,
            color = if (msg.deliveryStatus == MessageDeliveryStatus.READ) CampusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
fun CreateGroupChatDialog(
  connectedStudents: List<DiscoverStudent>,
  allStudents: List<DiscoverStudent>,
  onDismiss: () -> Unit,
  onCreateGroup: (
    title: String,
    groupType: ConversationType,
    description: String,
    topic: String,
    members: List<DiscoverStudent>
  ) -> Unit
) {
  var groupType by remember { mutableStateOf(ConversationType.STUDY_GROUP) }
  var title by remember { mutableStateOf("") }
  var topic by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }

  val candidatePeers = remember(connectedStudents, allStudents) {
    (connectedStudents + allStudents).distinctBy { it.id }
  }
  var selectedIds by remember {
    mutableStateOf(connectedStudents.map { it.id }.toSet())
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Create Campus Group Chat",
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 460.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = "Group Category",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(ConversationType.STUDY_GROUP, ConversationType.SOCIAL_GROUP).forEach { typeOption ->
            val selected = groupType == typeOption
            val accent = if (typeOption == ConversationType.STUDY_GROUP) CampusPrimary else CampusSecondary
            Surface(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { groupType = typeOption }
                .testTag("group_type_${typeOption.name}"),
              shape = RoundedCornerShape(12.dp),
              color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              border = BorderStroke(1.5.dp, if (selected) accent else Color.Transparent)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Icon(
                  imageVector = if (typeOption == ConversationType.STUDY_GROUP) Icons.Default.MenuBook else Icons.Default.Celebration,
                  contentDescription = null,
                  tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = typeOption.label,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(if (groupType == ConversationType.STUDY_GROUP) "Study Group Name" else "Social Group Name") },
          placeholder = {
            Text(if (groupType == ConversationType.STUDY_GROUP) "e.g. CS 301 Midterm Prep" else "e.g. Weekend Quad Crew")
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("group_title_input")
        )

        OutlinedTextField(
          value = topic,
          onValueChange = { topic = it },
          label = { Text("Course / Topic (Optional)") },
          placeholder = { Text(if (groupType == ConversationType.STUDY_GROUP) "e.g. Algorithms & Notes" else "e.g. Campus Events & Food") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("group_topic_input")
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description (Optional)") },
          maxLines = 2,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Add Peers (${selectedIds.size} selected)",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (connectedStudents.isNotEmpty()) {
            TextButton(
              onClick = { selectedIds = connectedStudents.map { it.id }.toSet() },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text("All Connected", fontSize = 11.sp)
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          candidatePeers.forEach { peer ->
            val isChecked = peer.id in selectedIds
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  selectedIds = if (isChecked) selectedIds - peer.id else selectedIds + peer.id
                }
                .testTag("group_member_option_${peer.id}"),
              color = if (isChecked) CampusPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                StudentAvatar(name = peer.name, size = 32.dp, showOnline = peer.isConnected)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    Text(
                      text = peer.name,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    if (peer.isConnected) {
                      Text(
                        text = "Connected",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CampusEmerald
                      )
                    }
                  }
                  Text(
                    text = peer.department,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Checkbox(
                  checked = isChecked,
                  onCheckedChange = { checked ->
                    selectedIds = if (checked) selectedIds + peer.id else selectedIds - peer.id
                  }
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val selectedMembers = candidatePeers.filter { it.id in selectedIds }
          onCreateGroup(title.trim(), groupType, description.trim(), topic.trim(), selectedMembers)
        },
        enabled = title.isNotBlank() && selectedIds.isNotEmpty(),
        modifier = Modifier.testTag("create_group_confirm_button")
      ) {
        Text("Create Group")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun GroupMembersDialog(
  conversation: Conversation,
  availablePeers: List<DiscoverStudent>,
  onDismiss: () -> Unit,
  onAddMembers: (List<DiscoverStudent>) -> Unit
) {
  val existingIds = remember(conversation.members) { conversation.members.map { it.id }.toSet() }
  val invitees = remember(availablePeers, existingIds) { availablePeers.filter { it.id !in existingIds } }
  var newlySelectedIds by remember { mutableStateOf(emptySet<String>()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(
          text = conversation.studentName,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp
        )
        Text(
          text = "${conversation.conversationType.label} • ${conversation.members.size} members",
          fontSize = 12.sp,
          color = CampusPrimary
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 400.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "Current Members",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        conversation.members.forEach { member ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            StudentAvatar(
              name = member.name,
              size = 34.dp,
              showOnline = member.isOnline,
              avatarKey = member.avatarKey
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(text = member.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
              if (member.department.isNotBlank()) {
                Text(
                  text = member.department,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
            if (member.isOnline) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(OnlineGreen)
              )
            }
          }
        }

        if (invitees.isNotEmpty()) {
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          Text(
            text = "Invite More Peers",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          invitees.forEach { peer ->
            val checked = peer.id in newlySelectedIds
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  newlySelectedIds = if (checked) newlySelectedIds - peer.id else newlySelectedIds + peer.id
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              StudentAvatar(name = peer.name, size = 32.dp)
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(text = peer.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(text = peer.department, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Checkbox(
                checked = checked,
                onCheckedChange = { isChecked ->
                  newlySelectedIds = if (isChecked) newlySelectedIds + peer.id else newlySelectedIds - peer.id
                }
              )
            }
          }
        }
      }
    },
    confirmButton = {
      if (newlySelectedIds.isNotEmpty()) {
        Button(
          onClick = {
            onAddMembers(invitees.filter { it.id in newlySelectedIds })
          }
        ) {
          Text("Add (${newlySelectedIds.size})")
        }
      } else {
        TextButton(onClick = onDismiss) {
          Text("Done")
        }
      }
    },
    dismissButton = {
      if (newlySelectedIds.isNotEmpty()) {
        TextButton(onClick = onDismiss) {
          Text("Cancel")
        }
      }
    }
  )
}
