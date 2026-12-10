package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Post
import com.example.data.model.PostType
import com.example.data.model.StudentProfile
import com.example.ui.CampusViewModel
import com.example.ui.components.CreateCampusVibeDialog
import com.example.ui.components.PostCommentsSheet
import com.example.ui.components.StudentAvatar
import com.example.ui.components.VerifiedStudentBadge
import com.example.ui.theme.CampusAmber
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor
import java.util.Calendar

/**
 * Filter categories for trending campus feed content
 */
enum class TrendingCategory(val label: String, val icon: ImageVector) {
  ALL("All Trending 🔥", Icons.Default.Whatshot),
  TEXT_DISCUSSIONS("Discussions 💬", Icons.Default.ChatBubbleOutline),
  PHOTOS_VIBES("Photos & Vibes 📸", Icons.Default.PhotoCamera),
  POLLS_QUESTIONS("Polls & Q&A 📊", Icons.Default.Poll),
  CAMPUS_NEWS("Announcements 📢", Icons.Default.Campaign)
}

/**
 * Data model for trending campus items in the feed
 */
data class TrendingFeedItem(
  val id: String,
  val authorName: String,
  val authorHandle: String,
  val authorDepartment: String,
  val authorAvatarKey: String,
  val timeAgo: String,
  val contentText: String,
  val category: TrendingCategory,
  val imagePlaceholder: ImagePlaceholderData? = null,
  val likesCount: Int = 0,
  val commentsCount: Int = 0,
  val sharesCount: Int = 0,
  val isLiked: Boolean = false,
  val isBookmarked: Boolean = false,
  val isVerifiedAuthor: Boolean = true,
  val pollOptions: List<Pair<String, Int>>? = null
)

/**
 * Placeholder details for rich campus visuals
 */
data class ImagePlaceholderData(
  val title: String,
  val subtitle: String,
  val categoryTag: String,
  val gradientColors: List<Color>,
  val icon: ImageVector? = null,
  val aspectRatio: Float = 1.77f, // 16:9
  val imageUri: Uri? = null
)

private val TRENDING_HASHTAGS = listOf(
  "#Hackathon2026",
  "#MidtermsGrind",
  "#CampusFest",
  "#LibraryVibes",
  "#FreeFoodAlert",
  "#VarsityCup",
  "#CampusVibe"
)

private val IMAGE_VIGNETTE_BRUSH = Brush.verticalGradient(
  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
)

private val DEFAULT_IMAGE_GRADIENT_COLORS = listOf(CampusPrimary, CampusSecondary)

@Composable
fun HomeFeedScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val currentUser by viewModel.currentUser.collectAsState()
  val selectedCampus by viewModel.selectedCampus.collectAsState()
  val commentsMap by viewModel.comments.collectAsState()
  val repositoryPosts by viewModel.posts.collectAsState()

  var selectedCategory by remember { mutableStateOf(TrendingCategory.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var activeCommentsPost by remember { mutableStateOf<TrendingFeedItem?>(null) }
  var showCreateVibeDialog by remember { mutableStateOf(false) }

  // Initial trending feed items including rich text posts and image placeholders
  var feedItems by remember {
    mutableStateOf(
      listOf(
        TrendingFeedItem(
          id = "feed_1",
          authorName = "Zara Chen",
          authorHandle = "@zara_arch",
          authorDepartment = "Architecture · 400L",
          authorAvatarKey = "avatar_2",
          timeAgo = "18m ago",
          contentText = "The sunset from the 7th floor of the Architecture Library today was unreal! Who else caught the golden hour over North Lake Campus? 🌇✨ Here's a snapshot before my model critique tomorrow morning!",
          category = TrendingCategory.PHOTOS_VIBES,
          imagePlaceholder = ImagePlaceholderData(
            title = "Golden Hour Over North Lake Quad",
            subtitle = "Captured from 7th Floor Architecture Studio",
            categoryTag = "Campus Sunset 🌇",
            gradientColors = listOf(Color(0xFFE65100), Color(0xFFF57C00), Color(0xFFFFB74D)),
            icon = Icons.Default.WbSunny
          ),
          likesCount = 284,
          commentsCount = 42,
          sharesCount = 18,
          isLiked = false
        ),
        TrendingFeedItem(
          id = "feed_2",
          authorName = "Dev Marcus",
          authorHandle = "@marcus_robotics",
          authorDepartment = "Robotics & AI · 500L",
          authorAvatarKey = "avatar_3",
          timeAgo = "45m ago",
          contentText = "🚀 Registration for the Annual 48-Hour Campus Hackathon 2026 is officially LIVE! Over $10,000 in student project prizes, free pizza every 4 hours, and mentor booths from top tech companies. Drop your tech stack in the comments if you need a team!",
          category = TrendingCategory.CAMPUS_NEWS,
          imagePlaceholder = ImagePlaceholderData(
            title = "Campus Hackathon 2026 · 48H Innovation Sprint",
            subtitle = "Engineering Center Ballroom · Oct 15-17",
            categoryTag = "Tech Event 💻",
            gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFF60A5FA)),
            icon = Icons.Default.Terminal
          ),
          likesCount = 412,
          commentsCount = 89,
          sharesCount = 54,
          isLiked = true
        ),
        TrendingFeedItem(
          id = "feed_3",
          authorName = "Jordan Taylor",
          authorHandle = "@jordan_econ",
          authorDepartment = "Economics · 200L",
          authorAvatarKey = "avatar_4",
          timeAgo = "1h ago",
          contentText = "Quick campus pulse check for midterms week: Which study zone has the best productivity vibe right now? The Main Library 3rd floor quiet zone or the 24/7 Student Commons cafe?",
          category = TrendingCategory.POLLS_QUESTIONS,
          pollOptions = listOf(
            "Main Library Quiet Zone 📚" to 68,
            "Student Commons 24/7 Cafe ☕" to 44,
            "Dorm Study Lounge 🛋️" to 19,
            "Outside Quad Benches 🌳" to 11
          ),
          likesCount = 156,
          commentsCount = 37,
          sharesCount = 6,
          isLiked = false
        ),
        TrendingFeedItem(
          id = "feed_4",
          authorName = "Elena Rostova",
          authorHandle = "@elena_swe",
          authorDepartment = "Computer Science · 300L",
          authorAvatarKey = "avatar_1",
          timeAgo = "2h ago",
          contentText = "Just wrapped up our OS kernel simulation lab! Shoutout to the TA who stayed until 10 PM in Lab B helping everyone debug memory leaks. You are the real campus MVP! 🙌💻",
          category = TrendingCategory.TEXT_DISCUSSIONS,
          likesCount = 198,
          commentsCount = 24,
          sharesCount = 9,
          isLiked = true
        ),
        TrendingFeedItem(
          id = "feed_5",
          authorName = "Liam Vance",
          authorHandle = "@liam_beats",
          authorDepartment = "Music Production · 100L",
          authorAvatarKey = "avatar_5",
          timeAgo = "3h ago",
          contentText = "Friday Night Quad Acoustic & Lo-Fi Jam is happening by the amphitheater! Bring your acoustic guitar, percussion, or just a blanket and chill with fellow musicians. Starts at 7:30 PM! 🎸🥁",
          category = TrendingCategory.PHOTOS_VIBES,
          imagePlaceholder = ImagePlaceholderData(
            title = "Acoustic Amphitheater Jam Session",
            subtitle = "Friday 7:30 PM · Bring instruments & good vibes",
            categoryTag = "Live Music 🎸",
            gradientColors = listOf(Color(0xFF4A148C), Color(0xFF7B1FA2), Color(0xFFBA68C8)),
            icon = Icons.Default.MusicNote
          ),
          likesCount = 315,
          commentsCount = 51,
          sharesCount = 33,
          isLiked = false
        ),
        TrendingFeedItem(
          id = "feed_6",
          authorName = "Amina Bello",
          authorHandle = "@amina_law",
          authorDepartment = "Law & Public Policy · 400L",
          authorAvatarKey = "avatar_6",
          timeAgo = "4h ago",
          contentText = "Friendly reminder: Student Government elections voting closes at 5 PM today. Make sure your department voices are represented in the new university curriculum committee! 🗳️⚖️",
          category = TrendingCategory.CAMPUS_NEWS,
          likesCount = 230,
          commentsCount = 19,
          sharesCount = 22,
          isLiked = false
        )
      )
    )
  }

  // Merge live repository posts with curated trending feed items and dynamic comments count
  val allFeedItems = remember(feedItems, repositoryPosts, commentsMap) {
    val existingFeedIds = feedItems.mapTo(HashSet(feedItems.size)) { it.id }
    val repoFeedItems = repositoryPosts.filter { post ->
      post.id !in existingFeedIds
    }.map { post ->
      val category = when (post.type) {
        PostType.PHOTO -> TrendingCategory.PHOTOS_VIBES
        PostType.POLL -> TrendingCategory.POLLS_QUESTIONS
        PostType.QUESTION -> TrendingCategory.POLLS_QUESTIONS
        else -> TrendingCategory.TEXT_DISCUSSIONS
      }
      val commentsForPost = commentsMap[post.id] ?: emptyList()
      val calculatedCount = commentsForPost.sumOf { 1 + it.replies.size }.coerceAtLeast(post.commentsCount)

      TrendingFeedItem(
        id = post.id,
        authorName = post.authorName,
        authorHandle = post.authorHandle,
        authorDepartment = "${post.authorDepartment} · ${post.authorLevel}",
        authorAvatarKey = post.authorAvatarKey,
        timeAgo = post.timeAgo,
        contentText = post.content,
        category = category,
        likesCount = post.likesCount,
        commentsCount = calculatedCount,
        sharesCount = 0,
        isLiked = post.isLiked,
        isBookmarked = post.isBookmarked,
        pollOptions = post.pollOptions?.map { it.text to it.votes }
      )
    }

    (repoFeedItems + feedItems).map { item ->
      val commentsForPost = commentsMap[item.id]
      if (commentsForPost != null) {
        val totalCount = commentsForPost.sumOf { 1 + it.replies.size }
        item.copy(commentsCount = totalCount.coerceAtLeast(item.commentsCount))
      } else item
    }
  }

  // Filter items based on selected category and search query (keywords or hashtags)
  val filteredItems = remember(allFeedItems, selectedCategory, searchQuery) {
    allFeedItems.filter { item ->
      val matchesCategory = when (selectedCategory) {
        TrendingCategory.ALL -> true
        TrendingCategory.TEXT_DISCUSSIONS -> item.category == TrendingCategory.TEXT_DISCUSSIONS || item.imagePlaceholder == null
        TrendingCategory.PHOTOS_VIBES -> item.imagePlaceholder != null
        TrendingCategory.POLLS_QUESTIONS -> item.category == TrendingCategory.POLLS_QUESTIONS || item.pollOptions != null
        TrendingCategory.CAMPUS_NEWS -> item.category == TrendingCategory.CAMPUS_NEWS
      }
      val query = searchQuery.trim()
      val matchesSearch = query.isBlank() ||
          item.contentText.contains(query, ignoreCase = true) ||
          item.authorName.contains(query, ignoreCase = true) ||
          item.authorDepartment.contains(query, ignoreCase = true) ||
          (item.imagePlaceholder?.title?.contains(query, ignoreCase = true) == true) ||
          (item.imagePlaceholder?.subtitle?.contains(query, ignoreCase = true) == true) ||
          (item.imagePlaceholder?.categoryTag?.contains(query, ignoreCase = true) == true) ||
          (item.pollOptions?.any { it.first.contains(query, ignoreCase = true) } == true)
      matchesCategory && matchesSearch
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("home_feed_lazy_column"),
      contentPadding = PaddingValues(bottom = 96.dp)
    ) {
      // 1. Welcome Greeting Header Section
      item(key = "greeting_header", contentType = "greeting_header") {
        WelcomeGreetingHeader(
          user = currentUser,
          campusName = selectedCampus,
          onCampusClick = { viewModel.setShowCampusPicker(true) },
          onCreatePostClick = { showCreateVibeDialog = true }
        )
      }

      // 2. Search & Category Filter Pills
      item(key = "filter_section", contentType = "filter_section") {
        FeedFilterSection(
          selectedCategory = selectedCategory,
          onSelectCategory = { selectedCategory = it },
          searchQuery = searchQuery,
          onSearchQueryChange = { searchQuery = it }
        )
      }

      // 3. Scrollable List of Trending Campus Items
      if (filteredItems.isEmpty()) {
        item(key = "empty_feed_notice", contentType = "empty_feed_notice") {
          EmptyFeedNotice(
            onResetFilters = {
              selectedCategory = TrendingCategory.ALL
              searchQuery = ""
            }
          )
        }
      } else {
        items(
          items = filteredItems,
          key = { it.id },
          contentType = { item ->
            when {
              item.imagePlaceholder != null -> "image_card"
              item.pollOptions != null -> "poll_card"
              else -> "text_card"
            }
          }
        ) { item ->
          TrendingContentCard(
            item = item,
            onLikeClick = {
              viewModel.toggleLike(item.id)
              feedItems = feedItems.map { curr ->
                if (curr.id == item.id) {
                  val newLiked = !curr.isLiked
                  val countDiff = if (newLiked) 1 else -1
                  curr.copy(isLiked = newLiked, likesCount = (curr.likesCount + countDiff).coerceAtLeast(0))
                } else curr
              }
            },
            onBookmarkClick = {
              feedItems = feedItems.map { curr ->
                if (curr.id == item.id) {
                  val newBookmarked = !curr.isBookmarked
                  Toast.makeText(
                    context,
                    if (newBookmarked) "Saved to your bookmarks!" else "Removed from bookmarks",
                    Toast.LENGTH_SHORT
                  ).show()
                  curr.copy(isBookmarked = newBookmarked)
                } else curr
              }
            },
            onCommentClick = {
              activeCommentsPost = item
            },
            onShareClick = {
              Toast.makeText(context, "Link copied to share with campus friends!", Toast.LENGTH_SHORT).show()
            }
          )
        }
      }
    }

    // Nested Comments Bottom Sheet Overlay
    val targetPost = activeCommentsPost
    if (targetPost != null) {
      val postComments = commentsMap[targetPost.id] ?: emptyList()
      PostCommentsSheet(
        postId = targetPost.id,
        postAuthorName = targetPost.authorName,
        postSnippet = targetPost.contentText,
        comments = postComments,
        currentUserAvatarKey = currentUser.avatarKey,
        currentUserName = currentUser.name,
        onDismiss = { activeCommentsPost = null },
        onAddComment = { text, parentId, replyToAuthor ->
          viewModel.addComment(targetPost.id, text, parentId, replyToAuthor)
          feedItems = feedItems.map {
            if (it.id == targetPost.id) it.copy(commentsCount = it.commentsCount + 1) else it
          }
        },
        onToggleLikeComment = { commentId ->
          viewModel.toggleLikeComment(targetPost.id, commentId)
        }
      )
    }

    // Floating Action Button (FAB) enabling users to create and publish new 'Campus Vibe' posts with text and images
    FloatingActionButton(
      onClick = { showCreateVibeDialog = true },
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(bottom = 80.dp, end = 20.dp)
        .testTag("create_vibe_fab"),
      containerColor = CampusPrimary,
      contentColor = Color.White,
      shape = RoundedCornerShape(18.dp),
      elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "Create Campus Vibe",
          modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "New Vibe ✨",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
      }
    }

    // Dialog enabling users to create and publish new 'Campus Vibe' posts with text and images
    if (showCreateVibeDialog) {
      CreateCampusVibeDialog(
        currentUser = currentUser,
        onDismiss = { showCreateVibeDialog = false },
        onPublish = { text, category, imagePlaceholder ->
          val newId = "vibe_${System.currentTimeMillis()}"
          val newItem = TrendingFeedItem(
            id = newId,
            authorName = currentUser.name,
            authorHandle = currentUser.handle,
            authorDepartment = "${currentUser.department} · ${currentUser.level}",
            authorAvatarKey = currentUser.avatarKey,
            timeAgo = "Just now",
            contentText = text,
            category = category,
            imagePlaceholder = imagePlaceholder,
            likesCount = 1,
            commentsCount = 0,
            sharesCount = 0,
            isLiked = true,
            isVerifiedAuthor = currentUser.isVerified
          )
          feedItems = listOf(newItem) + feedItems
          val postType = if (imagePlaceholder != null) PostType.PHOTO else PostType.TEXT
          viewModel.createPost(
            type = postType,
            content = text,
            imageUri = imagePlaceholder?.imageUri?.toString()
          )
          Toast.makeText(context, "Campus Vibe published to the feed! 🎉", Toast.LENGTH_SHORT).show()
          showCreateVibeDialog = false
        }
      )
    }
  }
}

/**
 * Welcome greeting header customized to the student with dynamic time of day greeting
 */
@Composable
private fun WelcomeGreetingHeader(
  user: StudentProfile,
  campusName: String,
  onCampusClick: () -> Unit,
  onCreatePostClick: () -> Unit
) {
  val greeting = remember {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    when (hour) {
      in 5..11 -> "Good morning"
      in 12..16 -> "Good afternoon"
      in 17..22 -> "Good evening"
      else -> "Late night vibe"
    }
  }

  val firstName = remember(user.name) {
    user.name.split(" ").firstOrNull() ?: "Student"
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    // Greeting Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "$greeting, $firstName! 👋",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Spacer(modifier = Modifier.width(6.dp))
          if (user.isVerified) {
            VerifiedStudentBadge()
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Campus context link
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onCampusClick)
            .padding(vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = CampusPrimary,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = campusName,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = CampusPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Switch campus",
            tint = CampusPrimary,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      // User Avatar
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        StudentAvatar(name = user.name, avatarKey = user.avatarKey, size = 46.dp)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // "What's happening on campus?" Action Bar
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onCreatePostClick)
        .testTag("create_post_trigger_card"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
      )
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(CampusPrimary.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = null,
            tint = CampusPrimary,
            modifier = Modifier.size(18.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
          text = "Share what's happening on campus...",
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f)
        )

        IconButton(
          onClick = onCreatePostClick,
          modifier = Modifier.size(32.dp)
        ) {
          Icon(
            imageVector = Icons.Default.PhotoCamera,
            contentDescription = "Attach photo",
            tint = CampusSecondary,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

/**
 * Filter categories and search bar for filtering posts by hashtags or keywords
 */
@Composable
private fun FeedFilterSection(
  selectedCategory: TrendingCategory,
  onSelectCategory: (TrendingCategory) -> Unit,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // 1. Search Bar for filtering posts by hashtags or keywords
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("feed_search_bar"),
      placeholder = {
        Text(
          text = "Search keywords or #hashtag (e.g. #Hackathon, vibe)...",
          fontSize = 13.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = "Search campus feed",
          tint = CampusPrimary
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.testTag("clear_search_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Clear search",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CampusPrimary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
      )
    )

    // 2. Clickable Hashtag Quick Filters (Filter posts by hashtag)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Trending:",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      TRENDING_HASHTAGS.forEach { tag ->
        val isSelected = searchQuery.equals(tag, ignoreCase = true)
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
          modifier = Modifier
            .clickable {
              if (isSelected) onSearchQueryChange("") else onSearchQueryChange(tag)
            }
            .testTag("hashtag_chip_${tag.removePrefix("#")}")
        ) {
          Text(
            text = tag,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    }

    // 3. Category Filter Chips Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TrendingCategory.entries.forEach { category ->
        FilterChip(
          selected = selectedCategory == category,
          onClick = { onSelectCategory(category) },
          label = { Text(category.label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
          shape = RoundedCornerShape(12.dp)
        )
      }
    }
  }
}

/**
 * Card rendering both text-based content and visual image placeholder content
 */
@Composable
private fun TrendingContentCard(
  item: TrendingFeedItem,
  onLikeClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onCommentClick: () -> Unit,
  onShareClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("trending_card_${item.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // 1. Author Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        StudentAvatar(name = item.authorName, avatarKey = item.authorAvatarKey, size = 42.dp)

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = item.authorName,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (item.isVerifiedAuthor) {
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified student",
                tint = VerifiedBadgeColor,
                modifier = Modifier.size(15.dp)
              )
            }
          }

          Text(
            text = "${item.authorDepartment} · ${item.timeAgo}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        IconButton(
          onClick = onBookmarkClick,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Bookmark",
            tint = if (item.isBookmarked) CampusPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 2. Post Text Content
      Text(
        text = item.contentText,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurface
      )

      // 3. Image Placeholder (if post contains an image vibe)
      if (item.imagePlaceholder != null) {
        Spacer(modifier = Modifier.height(12.dp))
        CampusImagePlaceholder(data = item.imagePlaceholder)
      }

      // 4. Poll Options (if poll type)
      if (item.pollOptions != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val totalVotes = remember(item.pollOptions) {
            item.pollOptions.sumOf { it.second }.coerceAtLeast(1)
          }
          item.pollOptions.forEach { (option, votes) ->
            val percentage = (votes * 100) / totalVotes
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            ) {
              // Percentage bar
              Box(
                modifier = Modifier
                  .fillMaxHeight()
                  .fillMaxWidth(fraction = percentage / 100f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(CampusPrimary.copy(alpha = 0.2f))
              )

              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = option,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "$percentage% ($votes)",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = CampusPrimary
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
      Spacer(modifier = Modifier.height(8.dp))

      // 5. Action Buttons (Like, Comment, Share)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Like Button
        // Like Button with Heart Icon & Animated Count
        val isLiked = item.isLiked
        val heartScale by animateFloatAsState(
          targetValue = if (isLiked) 1.25f else 1.0f,
          animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
          label = "trendingHeartScale"
        )
        val heartColor by animateColorAsState(
          targetValue = if (isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
          label = "trendingHeartColor"
        )

        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onLikeClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("like_button_${item.id}"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike post (${item.likesCount} likes)" else "Like post (${item.likesCount} likes)",
            tint = heartColor,
            modifier = Modifier
              .size(20.dp)
              .graphicsLayer {
                scaleX = heartScale
                scaleY = heartScale
              }
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${item.likesCount}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isLiked) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("like_count_${item.id}")
          )
        }

        // Comment Button
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onCommentClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("comment_button_${item.id}"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = "View comments",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${item.commentsCount}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Share Button
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onShareClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Share",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${item.sharesCount}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

/**
 * Rich placeholder component for campus photo and banner content
 */
@Composable
private fun CampusImagePlaceholder(data: ImagePlaceholderData) {
  val backgroundBrush = remember(data.gradientColors) {
    Brush.linearGradient(colors = data.gradientColors.ifEmpty { DEFAULT_IMAGE_GRADIENT_COLORS })
  }
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(data.aspectRatio)
      .clip(RoundedCornerShape(16.dp))
      .background(backgroundBrush),
    contentAlignment = Alignment.Center
  ) {
    if (data.imageUri != null) {
      AsyncImage(
        model = data.imageUri,
        contentDescription = data.title,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
      )
    }

    // Background artistic pattern / vignette
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(IMAGE_VIGNETTE_BRUSH)
    )

    // Decorative Icon & Category Tag (shown if no uploaded photo or as overlay)
    if (data.imageUri == null) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
      ) {
        if (data.icon != null) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = data.icon,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(30.dp)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
        }

        Surface(
          color = Color.Black.copy(alpha = 0.35f),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(
            text = data.categoryTag,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }
    }

    // Bottom Caption Overlay
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Text(
        text = data.title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = data.subtitle,
        fontSize = 12.sp,
        color = Color.White.copy(alpha = 0.85f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/**
 * Notice displayed when no items match search or category filters
 */
@Composable
private fun EmptyFeedNotice(onResetFilters: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = Icons.Default.FilterList,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(48.dp)
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "No trending posts match this filter",
      fontSize = 16.sp,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Try switching to another category or reset your search.",
      fontSize = 13.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedButton(onClick = onResetFilters) {
      Text("Reset Filters")
    }
  }
}
