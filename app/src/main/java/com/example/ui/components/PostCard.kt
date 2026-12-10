package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Post
import com.example.data.model.PostType
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@Composable
fun PostCard(
  post: Post,
  onLikeClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onCommentClick: () -> Unit,
  onVotePoll: (Int) -> Unit,
  onAnswerQuestion: (String) -> Unit,
  onShareClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showAnswerDialog by remember { mutableStateOf(false) }
  var answerInput by remember { mutableStateOf("") }

  val heartTint by animateColorAsState(
    targetValue = if (post.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
    label = "heartTint"
  )

  val heartScale by animateFloatAsState(
    targetValue = if (post.isLiked) 1.25f else 1.0f,
    animationSpec = androidx.compose.animation.core.spring(
      dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
      stiffness = androidx.compose.animation.core.Spring.StiffnessLow
    ),
    label = "heartScale"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .testTag("post_card_${post.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // Header: Author Avatar + Details + Campus Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        StudentAvatar(
          name = post.authorName,
          size = 46.dp,
          showVerified = post.isAuthorVerified
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = post.authorName,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )

            if (post.isAuthorVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              VerifiedStudentBadge(compact = true)
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "${post.authorDepartment} • ${post.authorLevel}",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Medium
            )
            Text(text = "•", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = post.timeAgo,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
          Text(
            text = post.campusTag,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Main Content Text
      Text(
        text = post.content,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = MaterialTheme.colorScheme.onSurface
      )

      // Post Type-specific UI
      when (post.type) {
        PostType.PHOTO -> {
          post.imageRes?.let { resId ->
            Spacer(modifier = Modifier.height(12.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
            ) {
              AsyncImage(
                model = resId,
                contentDescription = "Post photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          }
        }

        PostType.POLL -> {
          post.pollOptions?.let { options ->
            Spacer(modifier = Modifier.height(12.dp))
            val totalVotes = remember(options) { options.sumOf { it.votes }.coerceAtLeast(1) }
            val hasVoted = post.userVotedOptionId != null

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "📊 Campus Live Poll",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = CampusPrimary
                )
                Text(
                  text = "$totalVotes student votes",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              options.forEach { option ->
                val isSelected = post.userVotedOptionId == option.id
                val percentage = (option.votes.toFloat() / totalVotes.toFloat())
                val animatedProgress by animateFloatAsState(
                  targetValue = if (hasVoted) percentage else 0f,
                  label = "pollProgress"
                )
                val fillColor = if (isSelected) {
                  CampusPrimary.copy(alpha = 0.22f)
                } else {
                  MaterialTheme.colorScheme.surfaceVariant
                }

                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .drawBehind {
                      if (hasVoted) {
                        val width = (size.width * animatedProgress).coerceIn(0f, size.width)
                        if (width > 0f) {
                          drawRect(
                            color = fillColor,
                            size = Size(width, size.height)
                          )
                        }
                      }
                    }
                    .border(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onVotePoll(option.id) }
                ) {

                  Row(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.weight(1f)
                    ) {
                      if (isSelected) {
                        Icon(
                          imageVector = Icons.Default.CheckCircle,
                          contentDescription = null,
                          tint = CampusPrimary,
                          modifier = Modifier.size(16.dp)
                        )
                      }
                      Text(
                        text = option.text,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }

                    if (hasVoted) {
                      Text(
                        text = "${(percentage * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }
              }
            }
          }
        }

        PostType.QUESTION -> {
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = CampusEmerald.copy(alpha = 0.08f),
            border = androidx.compose.foundation.BorderStroke(1.dp, CampusEmerald.copy(alpha = 0.25f))
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    tint = CampusEmerald,
                    modifier = Modifier.size(16.dp)
                  )
                  Text(
                    text = "Campus Inquiry",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CampusEmerald
                  )
                }

                TextButton(
                  onClick = { showAnswerDialog = true },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                  Text("Answer +", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CampusEmerald)
                }
              }

              if (post.answers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                val firstAnswer = post.answers.first()
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "${firstAnswer.authorName} (${firstAnswer.authorDepartment})",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = firstAnswer.timeAgo, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(text = firstAnswer.text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
              }
            }
          }
        }

        else -> {}
      }

      // Hashtags
      if (post.tags.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          post.tags.take(3).forEach { tag ->
            Text(
              text = tag,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = CampusPrimary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
      Spacer(modifier = Modifier.height(8.dp))

      // Bottom Action Row: Like, Comment, Bookmark, Share
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Like Button
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onLikeClick() }
            .padding(vertical = 8.dp, horizontal = 8.dp)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("like_button_${post.id}")
        ) {
          Icon(
            imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (post.isLiked) "Unlike Post (${post.likesCount} likes)" else "Like Post (${post.likesCount} likes)",
            tint = heartTint,
            modifier = Modifier
              .size(20.dp)
              .graphicsLayer {
                scaleX = heartScale
                scaleY = heartScale
              }
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = post.likesCount.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (post.isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("like_count_${post.id}")
          )
        }

        // Comment Button
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clickable { onCommentClick() }
            .padding(vertical = 4.dp, horizontal = 6.dp)
            .testTag("comment_button_${post.id}")
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = "Comments",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = post.commentsCount.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Bookmark Button
        IconButton(
          onClick = onBookmarkClick,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Bookmark",
            tint = if (post.isBookmarked) CampusPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }

        // Share Button
        IconButton(
          onClick = onShareClick,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Share",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }

  // Answer Dialog
  if (showAnswerDialog) {
    AlertDialog(
      onDismissRequest = { showAnswerDialog = false },
      title = { Text("Answer Campus Question") },
      text = {
        Column {
          Text(
            text = post.content,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = answerInput,
            onValueChange = { answerInput = it },
            placeholder = { Text("Write your advice or answer...") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 4
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (answerInput.isNotBlank()) {
              onAnswerQuestion(answerInput.trim())
              answerInput = ""
              showAnswerDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = CampusEmerald)
        ) {
          Text("Submit Answer")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAnswerDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
