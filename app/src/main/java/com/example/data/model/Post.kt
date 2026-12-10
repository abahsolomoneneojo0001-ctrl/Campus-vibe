package com.example.data.model

enum class PostType {
  TEXT,
  PHOTO,
  POLL,
  QUESTION,
  REEL
}

data class PollOption(
  val id: Int,
  val text: String,
  val votes: Int
)

data class QuestionAnswer(
  val id: String,
  val authorName: String,
  val authorDepartment: String,
  val authorAvatarKey: String,
  val text: String,
  val timeAgo: String,
  val upvotes: Int
)

data class PostComment(
  val id: String,
  val postId: String,
  val authorName: String,
  val authorAvatarKey: String,
  val authorDept: String,
  val text: String,
  val timeAgo: String,
  val likes: Int = 0,
  val isLiked: Boolean = false,
  val parentId: String? = null,
  val replyToAuthor: String? = null,
  val replies: List<PostComment> = emptyList()
)

data class Post(
  val id: String,
  val authorId: String,
  val authorName: String,
  val authorHandle: String,
  val authorAvatarKey: String,
  val authorInstitution: String,
  val authorDepartment: String,
  val authorLevel: String,
  val isAuthorVerified: Boolean = true,
  val type: PostType,
  val content: String,
  val imageRes: Int? = null,
  val imageUri: String? = null,
  val timeAgo: String,
  val likesCount: Int,
  val isLiked: Boolean = false,
  val isBookmarked: Boolean = false,
  val commentsCount: Int,
  val campusTag: String = "Main Campus",
  val tags: List<String> = emptyList(),
  // For Polls:
  val pollQuestion: String? = null,
  val pollOptions: List<PollOption>? = null,
  val userVotedOptionId: Int? = null,
  // For Questions:
  val questionTopic: String? = null,
  val answers: List<QuestionAnswer> = emptyList(),
  // For Reel/Audio:
  val reelDurationSec: Int? = null,
  val audioTrackTitle: String? = null
)
