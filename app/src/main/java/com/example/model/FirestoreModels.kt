package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val xp: Long = 0L,
  val quizzesCompleted: Long = 0L,
  val totalQuestionsAnswered: Long = 0L,
  val totalCorrectAnswers: Long = 0L,
  val topicsCompleted: Long = 0L,
  val streakDays: Long = 1L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TopicProgress(
  @DocumentId val id: String = "",
  val topicId: String = "",
  val theoryRead: Boolean = false,
  val equationsStudied: Long = 0L,
  val exercisesCompleted: Long = 0L,
  val quizBestScore: Long = 0L,
  val quizAttempts: Long = 0L,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
  @DocumentId val id: String = "",
  val topicId: String = "",
  val topicTitle: String = "",
  val difficulty: String = "MIXED",
  val score: Long = 0L,
  val totalQuestions: Long = 0L,
  val xpEarned: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val visibility: String = "public",
  val displayName: String = "",
  val xp: Long = 0L,
  val quizzesCompleted: Long = 0L,
  val topicsCompleted: Long = 0L,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ForumPost(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val visibility: String = "public",
  val topicTag: String = "",
  val title: String = "",
  val content: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ForumReply(
  @DocumentId val id: String = "",
  val postId: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val visibility: String = "public",
  val content: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)
