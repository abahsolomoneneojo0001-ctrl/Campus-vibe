package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PostComment
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

/**
 * State representing who the user is replying to in the comment thread
 */
data class ReplyTarget(
  val commentId: String,
  val authorName: String
)

private val QUICK_COMMENT_EMOJIS = listOf("🔥", "👏", "💯", "🙌", "❤️", "😂")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsSheet(
  postId: String,
  postAuthorName: String,
  postSnippet: String,
  comments: List<PostComment>,
  currentUserAvatarKey: String,
  currentUserName: String,
  onDismiss: () -> Unit,
  onAddComment: (text: String, parentId: String?, replyToAuthor: String?) -> Unit,
  onToggleLikeComment: (commentId: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var commentInputText by remember { mutableStateOf("") }
  var activeReplyTarget by remember { mutableStateOf<ReplyTarget?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    modifier = modifier.testTag("comments_bottom_sheet")
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 600.dp)
          .fillMaxHeight(0.88f)
          .navigationBarsPadding()
          .imePadding()
      ) {
      // 1. Header with Post Context
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 6.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.ChatBubbleOutline,
              contentDescription = null,
              tint = CampusPrimary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            val totalComments = remember(comments) {
              comments.sumOf { 1 + it.replies.size }
            }
            Text(
              text = "Comments ($totalComments)",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Close comments")
          }
        }

        // Post Snippet Card
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(CampusPrimary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Post by $postAuthorName",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CampusPrimary
              )
              Text(
                text = postSnippet,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
        modifier = Modifier.padding(top = 6.dp)
      )

      // 2. Scrollable Comments List with Nesting Support
      Box(modifier = Modifier.weight(1f)) {
        if (comments.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.Chat,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.outlineVariant,
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No comments yet",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Be the first student to start the campus discussion!",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            items(
              items = comments,
              key = { it.id },
              contentType = { "parent_comment" }
            ) { parentComment ->
              ParentCommentItem(
                comment = parentComment,
                onLikeClick = { onToggleLikeComment(parentComment.id) },
                onReplyClick = {
                  activeReplyTarget = ReplyTarget(
                    commentId = parentComment.id,
                    authorName = parentComment.authorName
                  )
                },
                onNestedReplyClick = { replyAuthorName ->
                  activeReplyTarget = ReplyTarget(
                    commentId = parentComment.id,
                    authorName = replyAuthorName
                  )
                },
                onNestedLikeClick = { replyId ->
                  onToggleLikeComment(replyId)
                }
              )
            }
          }
        }
      }

      // 3. Sticky Reply / Comment Input Bar
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(top = 4.dp)
      ) {
        // "Replying to" Banner
        AnimatedVisibility(visible = activeReplyTarget != null) {
          Surface(
            color = CampusPrimary.copy(alpha = 0.12f),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("replying_to_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Reply,
                  contentDescription = null,
                  tint = CampusPrimary,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Replying to @${activeReplyTarget?.authorName}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = CampusPrimary
                )
              }
              IconButton(
                onClick = { activeReplyTarget = null },
                modifier = Modifier
                  .size(24.dp)
                  .testTag("cancel_reply_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Cancel reply",
                  tint = CampusPrimary,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }

        // Quick Emoji Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QUICK_COMMENT_EMOJIS.forEach { emoji ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier.clickable {
                commentInputText += emoji
              }
            ) {
              Text(
                text = emoji,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }

        // Main Input Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          StudentAvatar(
            name = currentUserName,
            avatarKey = currentUserAvatarKey,
            size = 36.dp
          )

          Spacer(modifier = Modifier.width(10.dp))

          OutlinedTextField(
            value = commentInputText,
            onValueChange = { commentInputText = it },
            placeholder = {
              Text(
                text = if (activeReplyTarget != null) "Reply to @${activeReplyTarget?.authorName}..." else "Add a campus comment...",
                fontSize = 13.sp
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(
              onSend = {
                val trimmed = commentInputText.trim()
                if (trimmed.isNotEmpty()) {
                  onAddComment(
                    trimmed,
                    activeReplyTarget?.commentId,
                    activeReplyTarget?.authorName
                  )
                  commentInputText = ""
                  activeReplyTarget = null
                }
              }
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("comment_input_field")
          )

          Spacer(modifier = Modifier.width(8.dp))

          IconButton(
            onClick = {
              val trimmed = commentInputText.trim()
              if (trimmed.isNotEmpty()) {
                onAddComment(
                  trimmed,
                  activeReplyTarget?.commentId,
                  activeReplyTarget?.authorName
                )
                commentInputText = ""
                activeReplyTarget = null
                Toast.makeText(context, "Comment posted! 🚀", Toast.LENGTH_SHORT).show()
              }
            },
            enabled = commentInputText.trim().isNotEmpty(),
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(
                if (commentInputText.trim().isNotEmpty()) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant
              )
              .testTag("send_comment_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Send Comment",
              tint = if (commentInputText.trim().isNotEmpty()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}
}

/**
 * Top-level comment row with nested reply thread support
 */
@Composable
private fun ParentCommentItem(
  comment: PostComment,
  onLikeClick: () -> Unit,
  onReplyClick: () -> Unit,
  onNestedReplyClick: (replyAuthor: String) -> Unit,
  onNestedLikeClick: (replyId: String) -> Unit
) {
  var showReplies by remember { mutableStateOf(true) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("comment_item_${comment.id}")
  ) {
    // Top-level comment layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      StudentAvatar(
        name = comment.authorName,
        avatarKey = comment.authorAvatarKey,
        size = 38.dp
      )

      Spacer(modifier = Modifier.width(10.dp))

      Column(modifier = Modifier.weight(1f)) {
        // Comment Box
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = comment.authorName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = comment.timeAgo,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Text(
              text = comment.authorDept,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = comment.text,
              fontSize = 13.sp,
              lineHeight = 18.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        // Action Bar (Like, Reply, View Replies)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(start = 6.dp, top = 4.dp)
        ) {
          // Like Action
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable(onClick = onLikeClick)
              .padding(horizontal = 6.dp, vertical = 4.dp)
          ) {
            Icon(
              imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Like comment",
              tint = if (comment.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp)
            )
            if (comment.likes > 0) {
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${comment.likes}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (comment.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          // Reply Action
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable(onClick = onReplyClick)
              .padding(horizontal = 6.dp, vertical = 4.dp)
              .testTag("reply_button_${comment.id}")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Reply,
              contentDescription = "Reply",
              tint = CampusPrimary,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Reply",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = CampusPrimary
            )
          }

          // Toggle View Replies Action (if any replies exist)
          if (comment.replies.isNotEmpty()) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = if (showReplies) "Hide replies" else "View ${comment.replies.size} replies",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier
                .clickable { showReplies = !showReplies }
                .padding(vertical = 4.dp)
            )
          }
        }
      }
    }

    // Nested Replies Section with Indentation and Thread Line
    if (comment.replies.isNotEmpty() && showReplies) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 30.dp, top = 8.dp)
      ) {
        comment.replies.forEach { reply ->
          NestedReplyItem(
            reply = reply,
            onLikeClick = { onNestedLikeClick(reply.id) },
            onReplyClick = { onNestedReplyClick(reply.authorName) }
          )
        }
      }
    }
  }
}

/**
 * Nested child reply row with thread indentation
 */
@Composable
private fun NestedReplyItem(
  reply: PostComment,
  onLikeClick: () -> Unit,
  onReplyClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .testTag("nested_reply_${reply.id}"),
    verticalAlignment = Alignment.Top
  ) {
    // Left Thread Line indicator
    Box(
      modifier = Modifier
        .width(2.dp)
        .height(36.dp)
        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    )

    Spacer(modifier = Modifier.width(10.dp))

    StudentAvatar(
      name = reply.authorName,
      avatarKey = reply.authorAvatarKey,
      size = 30.dp
    )

    Spacer(modifier = Modifier.width(8.dp))

    Column(modifier = Modifier.weight(1f)) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
      ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = reply.authorName,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = reply.timeAgo,
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          if (reply.replyToAuthor != null) {
            Text(
              text = "Replying to @${reply.replyToAuthor}",
              fontSize = 11.sp,
              color = CampusPrimary,
              fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
          }

          Text(
            text = reply.text,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }

      // Nested Action Bar
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clickable(onClick = onLikeClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
          Icon(
            imageVector = if (reply.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Like reply",
            tint = if (reply.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp)
          )
          if (reply.likes > 0) {
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${reply.likes}",
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (reply.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clickable(onClick = onReplyClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Reply,
            contentDescription = "Reply",
            tint = CampusPrimary,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "Reply",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = CampusPrimary
          )
        }
      }
    }
  }
}
