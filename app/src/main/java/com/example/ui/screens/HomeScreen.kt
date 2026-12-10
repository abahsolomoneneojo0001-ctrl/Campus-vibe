package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Post
import com.example.data.model.PostType
import com.example.ui.CampusViewModel
import com.example.ui.FeedFilter
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val posts by viewModel.posts.collectAsState()
  val feedFilter by viewModel.feedFilter.collectAsState()
  val commentingPost by viewModel.commentingPost.collectAsState()
  val commentsMap by viewModel.comments.collectAsState()

  // Story Vibe preview items
  val campusStories = listOf(
    "Zara" to "Architecture 400L",
    "Jordan" to "Economics 200L",
    "Marcus" to "Robotics 500L",
    "Elena" to "Software 300L",
    "Liam" to "Music 100L",
    "Amina" to "Law 400L"
  )

  // Filtered posts
  val filteredPosts = remember(posts, feedFilter) {
    when (feedFilter) {
      FeedFilter.ALL -> posts
      FeedFilter.TRENDING -> posts.sortedByDescending { it.likesCount + it.commentsCount }
      FeedFilter.POLLS -> posts.filter { it.type == PostType.POLL }
      FeedFilter.QUESTIONS -> posts.filter { it.type == PostType.QUESTION }
      FeedFilter.CAMPUS_LIFE -> posts.filter { it.type == PostType.PHOTO || it.type == PostType.TEXT }
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("home_feed_list"),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      // 1. Campus Stories / 24h Vibe Row
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp)
        ) {
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            // "Your Vibe" Story Creator
            item {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .clickable {
                    Toast.makeText(context, "Campus Vibe Story camera opening!", Toast.LENGTH_SHORT).show()
                  }
                  .testTag("add_vibe_story")
              ) {
                Box(
                  modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Campus Vibe",
                    tint = CampusPrimary,
                    modifier = Modifier.size(30.dp)
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Your Vibe",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            // Student active stories
            items(campusStories) { (name, major) ->
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .clickable {
                    Toast.makeText(context, "Viewing $name's 24h campus vibe snapshot", Toast.LENGTH_SHORT).show()
                  }
              ) {
                Box(
                  modifier = Modifier
                    .size(62.dp)
                    .border(
                      width = 2.5.dp,
                      brush = Brush.sweepGradient(listOf(CampusPrimary, CampusSecondary, CampusEmerald, CampusPrimary)),
                      shape = CircleShape
                    )
                    .padding(3.dp)
                ) {
                  StudentAvatar(name = name, size = 56.dp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = name,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1
                )
              }
            }
          }
        }
      }

      // 2. Trending Announcement Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = CampusPrimary.copy(alpha = 0.08f)
          ),
          border = androidx.compose.foundation.BorderStroke(1.dp, CampusPrimary.copy(alpha = 0.2f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = CircleShape,
              color = CampusPrimary,
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(text = "🔥", fontSize = 16.sp)
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Trending: Neon Welcome Bash Tonight! 🍕🎉",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "480+ verified students RSVP'd · Free food at Student Union",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 3. Feed Filters Chips Row
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FeedFilter.values().forEach { filter ->
            val isSelected = feedFilter == filter
            FilterChip(
              selected = isSelected,
              onClick = { viewModel.setFeedFilter(filter) },
              label = {
                Text(
                  text = "${filter.iconText} ${filter.label}",
                  fontSize = 12.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CampusPrimary,
                selectedLabelColor = Color.White
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isSelected,
                borderColor = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
              )
            )
          }
        }
      }

      // 4. Feed Posts List
      if (filteredPosts.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "🎓", fontSize = 42.sp)
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "No campus posts in this category yet!",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
              Text(
                text = "Be the first student to share your campus vibe.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        items(filteredPosts, key = { it.id }) { post ->
          PostCard(
            post = post,
            onLikeClick = { viewModel.toggleLike(post.id) },
            onBookmarkClick = {
              viewModel.toggleBookmark(post.id)
              Toast.makeText(context, if (post.isBookmarked) "Removed from bookmarks" else "Saved to campus bookmarks!", Toast.LENGTH_SHORT).show()
            },
            onCommentClick = { viewModel.openComments(post) },
            onVotePoll = { optionId -> viewModel.votePoll(post.id, optionId) },
            onAnswerQuestion = { ansText ->
              viewModel.answerQuestion(post.id, ansText)
              Toast.makeText(context, "Your answer has been posted!", Toast.LENGTH_SHORT).show()
            },
            onShareClick = {
              Toast.makeText(context, "Link copied to share with campus group!", Toast.LENGTH_SHORT).show()
            }
          )
        }
      }
    }

    // Comments Sheet
    commentingPost?.let { post ->
      var newCommentText by remember { mutableStateOf("") }
      val commentsList = commentsMap[post.id] ?: emptyList()

      ModalBottomSheet(
        onDismissRequest = { viewModel.closeComments() },
        modifier = Modifier.testTag("comments_bottom_sheet")
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Campus Comments (${post.commentsCount})",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { viewModel.closeComments() }) {
              Icon(Icons.Default.Close, contentDescription = "Close")
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // List of comments
          if (commentsList.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "No comments yet. Start the conversation!",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              items(commentsList) { comment ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.Top
                ) {
                  StudentAvatar(name = comment.authorName, size = 34.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                      .padding(10.dp)
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text(
                        text = comment.authorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                      )
                      Text(
                        text = comment.timeAgo,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(text = comment.text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Add comment input
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = newCommentText,
              onValueChange = { newCommentText = it },
              placeholder = { Text("Write a campus comment...", fontSize = 13.sp) },
              modifier = Modifier
                .weight(1f)
                .testTag("comment_input_field"),
              shape = RoundedCornerShape(20.dp),
              maxLines = 2
            )

            IconButton(
              onClick = {
                if (newCommentText.isNotBlank()) {
                  viewModel.addComment(post.id, newCommentText.trim())
                  newCommentText = ""
                }
              },
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(CampusPrimary)
                .testTag("submit_comment_button")
            ) {
              Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Post Comment",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}
