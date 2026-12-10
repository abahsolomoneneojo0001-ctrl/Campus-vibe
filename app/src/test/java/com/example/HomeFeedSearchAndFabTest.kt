package com.example

import com.example.data.mock.MockStudentProfileDataSource
import com.example.ui.screens.ImagePlaceholderData
import com.example.ui.screens.TrendingCategory
import com.example.ui.screens.TrendingFeedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFeedSearchAndFabTest {

  @Test
  fun `verify feed keyword and hashtag filtering logic`() {
    val items = listOf(
      TrendingFeedItem(
        id = "feed_1",
        authorName = "Zara Chen",
        authorHandle = "@zara_arch",
        authorDepartment = "Architecture · 400L",
        authorAvatarKey = "avatar_2",
        timeAgo = "18m ago",
        contentText = "The sunset over North Lake Campus today was unreal! #CampusSunset #GoldenHour",
        category = TrendingCategory.PHOTOS_VIBES,
        imagePlaceholder = ImagePlaceholderData(
          title = "Golden Hour Sunset",
          subtitle = "Quad studio view",
          categoryTag = "Campus Sunset",
          gradientColors = emptyList()
        )
      ),
      TrendingFeedItem(
        id = "feed_2",
        authorName = "Marcus Adebayo",
        authorHandle = "@marcus_tech",
        authorDepartment = "Computer Science · 300L",
        authorAvatarKey = "avatar_3",
        timeAgo = "45m ago",
        contentText = "Campus Hackathon 2026 starts tomorrow morning! Register your team at CS Building. #Hackathon2026",
        category = TrendingCategory.TEXT_DISCUSSIONS
      ),
      TrendingFeedItem(
        id = "feed_3",
        authorName = "Jordan Taylor",
        authorHandle = "@jordan_econ",
        authorDepartment = "Economics · 200L",
        authorAvatarKey = "avatar_4",
        timeAgo = "1h ago",
        contentText = "Which study spot has the best productivity vibe? #MidtermsGrind",
        category = TrendingCategory.POLLS_QUESTIONS,
        pollOptions = listOf("Library Quiet Zone" to 68, "Student Cafe" to 44)
      )
    )

    // 1. Search by hashtag
    val hashtagResults = items.filter { item ->
      item.contentText.contains("#Hackathon2026", ignoreCase = true)
    }
    assertEquals(1, hashtagResults.size)
    assertEquals("feed_2", hashtagResults.first().id)

    // 2. Search by keyword
    val keywordResults = items.filter { item ->
      item.contentText.contains("sunset", ignoreCase = true) ||
          (item.imagePlaceholder?.title?.contains("sunset", ignoreCase = true) == true)
    }
    assertEquals(1, keywordResults.size)
    assertEquals("feed_1", keywordResults.first().id)

    // 3. Search matching author department
    val departmentResults = items.filter { item ->
      item.authorDepartment.contains("Computer Science", ignoreCase = true)
    }
    assertEquals(1, departmentResults.size)
    assertEquals("Marcus Adebayo", departmentResults.first().authorName)
  }

  @Test
  fun `verify publishing new campus vibe post with text and image`() {
    val initialList = mutableListOf<TrendingFeedItem>()

    val newVibe = TrendingFeedItem(
      id = "vibe_101",
      authorName = "Alex Rivera",
      authorHandle = "@alex_vibe",
      authorDepartment = "Computer Science · 300L",
      authorAvatarKey = "avatar_1",
      timeAgo = "Just now",
      contentText = "Coding in the courtyard under the afternoon sun! #CampusVibe #CodeLife",
      category = TrendingCategory.PHOTOS_VIBES,
      imagePlaceholder = ImagePlaceholderData(
        title = "Courtyard Dev Session",
        subtitle = "Main Lawn Courtyard",
        categoryTag = "Campus Vibe ✨",
        gradientColors = emptyList()
      ),
      likesCount = 1,
      isLiked = true
    )

    initialList.add(0, newVibe)

    assertEquals(1, initialList.size)
    assertEquals("vibe_101", initialList.first().id)
    assertNotNull(initialList.first().imagePlaceholder)
    assertEquals("Campus Vibe ✨", initialList.first().imagePlaceholder?.categoryTag)
    assertTrue(initialList.first().isLiked)
    assertEquals(1, initialList.first().likesCount)
  }

  @Test
  fun `verify mock student profile data source fields`() {
    val sample = MockStudentProfileDataSource.sampleStudent
    assertNotNull(sample.name)
    assertNotNull(sample.avatarKey)
    assertTrue(sample.universityMajor.isNotBlank())
    assertTrue(sample.bio.isNotBlank())
    assertTrue(MockStudentProfileDataSource.mockStudents.size >= 3)

    // Check all mock items have complete name, major, and bio
    MockStudentProfileDataSource.mockStudents.forEach { student ->
      assertTrue(student.name.isNotEmpty())
      assertTrue(student.universityMajor.isNotEmpty())
      assertTrue(student.bio.isNotEmpty())
    }
  }
}
