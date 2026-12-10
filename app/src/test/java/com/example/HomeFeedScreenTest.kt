package com.example

import com.example.ui.screens.ImagePlaceholderData
import com.example.ui.screens.TrendingCategory
import com.example.ui.screens.TrendingFeedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFeedScreenTest {

  @Test
  fun `verify trending feed item structure and categories`() {
    val placeholder = ImagePlaceholderData(
      title = "Sunset at Campus Quad",
      subtitle = "Main Quadrangle",
      categoryTag = "Campus Sunset",
      gradientColors = emptyList()
    )

    val item = TrendingFeedItem(
      id = "test_feed_1",
      authorName = "Jordan Reed",
      authorHandle = "@jordan_r",
      authorDepartment = "Computer Science · 300L",
      authorAvatarKey = "avatar_1",
      timeAgo = "10m ago",
      contentText = "Hackathon starts tomorrow! Excited to meet all teams.",
      category = TrendingCategory.PHOTOS_VIBES,
      imagePlaceholder = placeholder,
      likesCount = 42,
      commentsCount = 7,
      sharesCount = 3,
      isLiked = true,
      isVerifiedAuthor = true
    )

    assertEquals("test_feed_1", item.id)
    assertEquals("Jordan Reed", item.authorName)
    assertEquals(TrendingCategory.PHOTOS_VIBES, item.category)
    assertNotNull(item.imagePlaceholder)
    assertEquals(42, item.likesCount)
    assertTrue(item.isLiked)
    assertTrue(item.isVerifiedAuthor)
  }
}
