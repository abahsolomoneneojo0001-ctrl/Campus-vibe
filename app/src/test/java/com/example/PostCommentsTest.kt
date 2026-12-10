package com.example

import com.example.data.model.PostComment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCommentsTest {

  @Test
  fun `verify nested post comments structure`() {
    val nestedReply = PostComment(
      id = "reply_1",
      postId = "post_100",
      authorName = "Zara Chen",
      authorAvatarKey = "avatar_2",
      authorDept = "Architecture · 400L",
      text = "Yes, totally agree with your point!",
      timeAgo = "5m ago",
      parentId = "comment_1",
      replyToAuthor = "Elena Rostova",
      likes = 3,
      isLiked = true
    )

    val parentComment = PostComment(
      id = "comment_1",
      postId = "post_100",
      authorName = "Elena Rostova",
      authorAvatarKey = "avatar_1",
      authorDept = "Computer Science · 300L",
      text = "What a fantastic campus initiative!",
      timeAgo = "10m ago",
      likes = 8,
      isLiked = false,
      replies = listOf(nestedReply)
    )

    assertEquals("comment_1", parentComment.id)
    assertEquals(1, parentComment.replies.size)
    val reply = parentComment.replies.first()
    assertEquals("reply_1", reply.id)
    assertEquals("comment_1", reply.parentId)
    assertEquals("Elena Rostova", reply.replyToAuthor)
    assertTrue(reply.isLiked)
    assertEquals(3, reply.likes)
  }

  @Test
  fun `verify multi-level reply target data`() {
    val target = com.example.ui.components.ReplyTarget(
      commentId = "c_1",
      authorName = "Marcus"
    )
    assertEquals("c_1", target.commentId)
    assertEquals("Marcus", target.authorName)
  }
}
