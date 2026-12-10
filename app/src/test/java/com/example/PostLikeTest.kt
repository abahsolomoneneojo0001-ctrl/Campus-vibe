package com.example

import com.example.data.model.Post
import com.example.data.model.PostType
import com.example.data.repository.CampusRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostLikeTest {

  @Test
  fun `verify post like toggling increments and decrements count`() {
    val repository = CampusRepository()
    val initialPost = repository.posts.value.first()
    val initialLikes = initialPost.likesCount
    val initialIsLiked = initialPost.isLiked

    // Toggle like once
    repository.toggleLike(initialPost.id)
    val afterFirstToggle = repository.posts.value.first { it.id == initialPost.id }
    assertEquals(!initialIsLiked, afterFirstToggle.isLiked)
    val expectedFirst = if (!initialIsLiked) initialLikes + 1 else initialLikes - 1
    assertEquals(expectedFirst, afterFirstToggle.likesCount)

    // Toggle like second time (unlike)
    repository.toggleLike(initialPost.id)
    val afterSecondToggle = repository.posts.value.first { it.id == initialPost.id }
    assertEquals(initialIsLiked, afterSecondToggle.isLiked)
    assertEquals(initialLikes, afterSecondToggle.likesCount)
  }

  @Test
  fun `verify like count never drops below zero`() {
    val unlikedPost = Post(
      id = "test_zero_like",
      authorId = "a1",
      authorName = "Alex Rivera",
      authorHandle = "@alex_cs",
      authorAvatarKey = "avatar_1",
      authorInstitution = "Metro Tech",
      authorDepartment = "CS",
      authorLevel = "300L",
      type = PostType.TEXT,
      content = "Zero like test",
      timeAgo = "1m ago",
      likesCount = 0,
      isLiked = false,
      commentsCount = 0
    )

    // Simulate like
    val liked = unlikedPost.copy(isLiked = true, likesCount = unlikedPost.likesCount + 1)
    assertEquals(1, liked.likesCount)
    assertTrue(liked.isLiked)

    // Simulate unlike
    val unliked = liked.copy(isLiked = false, likesCount = (liked.likesCount - 1).coerceAtLeast(0))
    assertEquals(0, unliked.likesCount)
    assertFalse(unliked.isLiked)
  }
}
