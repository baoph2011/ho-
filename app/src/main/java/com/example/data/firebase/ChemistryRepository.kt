package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.example.model.LeaderboardEntry
import com.example.model.QuizAttempt
import com.example.model.QuizDifficulty
import com.example.model.TopicProgress
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChemistryRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Vui lòng đăng nhập bằng Google trước khi thực hiện thao tác.")
  }

  private fun safeDisplayName(rawName: String?): String {
    val trimmed = rawName?.trim().orEmpty()
    val fallback = if (trimmed.isBlank()) "Học sinh Hóa 10" else trimmed
    return fallback.take(60)
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "User mismatch" }
    val docRef = db.collection("users").document(uid)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          logFlowError(error, OperationType.GET, docRef.path, uid)
          throw error
        }
    )
  }

  fun observeTopicProgress(userId: String): Flow<List<TopicProgress>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "User mismatch" }
    val path = "users/$uid/topic_progress"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("topic_progress")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            TopicProgress::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "User mismatch" }
    val path = "users/$uid/quiz_attempts"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("quiz_attempts")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              QuizAttempt::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
    val uid = requireUserId()
    val path = "leaderboard"
    emitAll(
      db.collection("leaderboard")
        .whereEqualTo("visibility", "public")
        .limit(100)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              LeaderboardEntry::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.xp }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeForumPosts(): Flow<List<ForumPost>> = flow {
    val uid = requireUserId()
    val path = "forum_posts"
    emitAll(
      db.collection("forum_posts")
        .whereEqualTo("visibility", "public")
        .limit(100)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              ForumPost::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeForumReplies(postId: String): Flow<List<ForumReply>> = flow {
    val uid = requireUserId()
    val path = "forum_posts/$postId/replies"
    emitAll(
      db.collection("forum_posts")
        .document(postId)
        .collection("replies")
        .whereEqualTo("visibility", "public")
        .limit(100)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              ForumReply::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun ensureUserProfileInitialized(preferredName: String?): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      val name = safeDisplayName(preferredName ?: auth.currentUser?.displayName)
      val userRef = db.collection("users").document(uid)
      path = userRef.path
      val userSnap = userRef.get().await()
      if (!userSnap.exists()) {
        val profilePayload =
          mapOf(
            "userId" to uid,
            "displayName" to name,
            "xp" to 0L,
            "quizzesCompleted" to 0L,
            "totalQuestionsAnswered" to 0L,
            "totalCorrectAnswers" to 0L,
            "topicsCompleted" to 0L,
            "streakDays" to 1L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        userRef.set(profilePayload).await()
      }

      val lbRef = db.collection("leaderboard").document(uid)
      path = lbRef.path
      val lbSnap = lbRef.get().await()
      if (!lbSnap.exists()) {
        val lbPayload =
          mapOf(
            "userId" to uid,
            "visibility" to "public",
            "displayName" to name,
            "xp" to (userSnap.getLong("xp") ?: 0L),
            "quizzesCompleted" to (userSnap.getLong("quizzesCompleted") ?: 0L),
            "topicsCompleted" to (userSnap.getLong("topicsCompleted") ?: 0L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        lbRef.set(lbPayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateDisplayName(newName: String): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      val sanitized = newName.trim().take(60)
      require(sanitized.isNotEmpty()) { "Tên hiển thị không được để trống." }

      val userRef = db.collection("users").document(uid)
      path = userRef.path
      userRef
        .update(
          mapOf(
            "displayName" to sanitized,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      val lbRef = db.collection("leaderboard").document(uid)
      path = lbRef.path
      if (lbRef.get().await().exists()) {
        lbRef
          .update(
            mapOf(
              "displayName" to sanitized,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun markTopicStudied(
    topicId: String,
    theoryRead: Boolean,
    equationsCount: Int,
    exercisesCount: Int,
  ): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      require(topicId.isNotBlank() && topicId.length <= 64) { "Invalid topicId" }
      val progressRef =
        db.collection("users").document(uid).collection("topic_progress").document(topicId)
      path = progressRef.path
      val existingSnap = progressRef.get().await()
      val prevTheory = existingSnap.getBoolean("theoryRead") ?: false
      val prevEq = (existingSnap.getLong("equationsStudied") ?: 0L).toInt()
      val prevEx = (existingSnap.getLong("exercisesCompleted") ?: 0L).toInt()
      val prevBest = existingSnap.getLong("quizBestScore") ?: 0L
      val prevAttempts = existingSnap.getLong("quizAttempts") ?: 0L

      val newTheory = prevTheory || theoryRead
      val newEq = maxOf(prevEq, equationsCount).coerceIn(0, 500)
      val newEx = maxOf(prevEx, exercisesCount).coerceIn(0, 500)

      if (!existingSnap.exists()) {
        progressRef
          .set(
            mapOf(
              "topicId" to topicId,
              "theoryRead" to newTheory,
              "equationsStudied" to newEq.toLong(),
              "exercisesCompleted" to newEx.toLong(),
              "quizBestScore" to 0L,
              "quizAttempts" to 0L,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        progressRef
          .update(
            mapOf(
              "theoryRead" to newTheory,
              "equationsStudied" to newEq.toLong(),
              "exercisesCompleted" to newEx.toLong(),
              "quizBestScore" to prevBest,
              "quizAttempts" to prevAttempts,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      // Recompute completed topics count (theoryRead == true)
      val allProgress =
        db.collection("users").document(uid).collection("topic_progress").get().await()
      val completedCount =
        allProgress.documents.count { it.getBoolean("theoryRead") == true }.coerceIn(0, 7).toLong()

      val userRef = db.collection("users").document(uid)
      path = userRef.path
      val userSnap = userRef.get().await()
      val currentXp = userSnap.getLong("xp") ?: 0L
      val xpBonus = if (!prevTheory && newTheory) 25L else 0L
      val updatedXp = (currentXp + xpBonus).coerceAtMost(10_000_000L)

      if (userSnap.exists()) {
        userRef
          .update(
            mapOf(
              "topicsCompleted" to completedCount,
              "xp" to updatedXp,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      val lbRef = db.collection("leaderboard").document(uid)
      path = lbRef.path
      if (lbRef.get().await().exists()) {
        lbRef
          .update(
            mapOf(
              "topicsCompleted" to completedCount,
              "xp" to updatedXp,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun submitQuizResult(
    topicId: String,
    topicTitle: String,
    difficulty: QuizDifficulty?,
    correctCount: Int,
    totalQuestions: Int,
    xpEarned: Int,
    displayName: String?,
  ): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      val safeTotal = totalQuestions.coerceIn(1, 50)
      val safeCorrect = correctCount.coerceIn(0, safeTotal)
      val safeXp = xpEarned.coerceIn(0, 10000)
      val diffCode = difficulty?.name ?: "MIXED"
      val safeTopicId = topicId.ifBlank { "all" }.take(64)
      val safeTopicTitle = topicTitle.ifBlank { "Tổng hợp Hóa 10" }.take(120)

      val attemptRef = db.collection("users").document(uid).collection("quiz_attempts").document()
      path = attemptRef.path
      attemptRef
        .set(
          mapOf(
            "topicId" to safeTopicId,
            "topicTitle" to safeTopicTitle,
            "difficulty" to diffCode,
            "score" to safeCorrect.toLong(),
            "totalQuestions" to safeTotal.toLong(),
            "xpEarned" to safeXp.toLong(),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      if (safeTopicId != "all") {
        val percent = ((safeCorrect.toDouble() / safeTotal.toDouble()) * 100).toInt().coerceIn(0, 100)
        val progRef =
          db.collection("users").document(uid).collection("topic_progress").document(safeTopicId)
        path = progRef.path
        val progSnap = progRef.get().await()
        if (!progSnap.exists()) {
          progRef
            .set(
              mapOf(
                "topicId" to safeTopicId,
                "theoryRead" to false,
                "equationsStudied" to 0L,
                "exercisesCompleted" to 0L,
                "quizBestScore" to percent.toLong(),
                "quizAttempts" to 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        } else {
          val prevBest = (progSnap.getLong("quizBestScore") ?: 0L).toInt()
          val prevAttempts = progSnap.getLong("quizAttempts") ?: 0L
          progRef
            .update(
              mapOf(
                "quizBestScore" to maxOf(prevBest, percent).toLong(),
                "quizAttempts" to (prevAttempts + 1L),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }

      val userRef = db.collection("users").document(uid)
      path = userRef.path
      val userSnap = userRef.get().await()
      val name = safeDisplayName(displayName ?: userSnap.getString("displayName"))
      val newXp = ((userSnap.getLong("xp") ?: 0L) + safeXp).coerceAtMost(10_000_000L)
      val newQuizzes = (userSnap.getLong("quizzesCompleted") ?: 0L) + 1L
      val newQuestions = (userSnap.getLong("totalQuestionsAnswered") ?: 0L) + safeTotal.toLong()
      val newCorrect = (userSnap.getLong("totalCorrectAnswers") ?: 0L) + safeCorrect.toLong()
      val topicsCompleted = (userSnap.getLong("topicsCompleted") ?: 0L).coerceIn(0L, 7L)

      if (!userSnap.exists()) {
        userRef
          .set(
            mapOf(
              "userId" to uid,
              "displayName" to name,
              "xp" to newXp,
              "quizzesCompleted" to newQuizzes,
              "totalQuestionsAnswered" to newQuestions,
              "totalCorrectAnswers" to newCorrect,
              "topicsCompleted" to topicsCompleted,
              "streakDays" to 1L,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        userRef
          .update(
            mapOf(
              "xp" to newXp,
              "quizzesCompleted" to newQuizzes,
              "totalQuestionsAnswered" to newQuestions,
              "totalCorrectAnswers" to newCorrect,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      val lbRef = db.collection("leaderboard").document(uid)
      path = lbRef.path
      val lbSnap = lbRef.get().await()
      if (!lbSnap.exists()) {
        lbRef
          .set(
            mapOf(
              "userId" to uid,
              "visibility" to "public",
              "displayName" to name,
              "xp" to newXp,
              "quizzesCompleted" to newQuizzes,
              "topicsCompleted" to topicsCompleted,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        lbRef
          .update(
            mapOf(
              "displayName" to name,
              "xp" to newXp,
              "quizzesCompleted" to newQuizzes,
              "topicsCompleted" to topicsCompleted,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun createForumPost(
    authorName: String?,
    topicTag: String,
    title: String,
    content: String,
  ): Result<String> {
    var path = "forum_posts"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim()
      val cleanContent = content.trim()
      val cleanTag = topicTag.trim().ifBlank { "Hóa 10 Chung" }.take(64)
      require(cleanTitle.length in 3..120) { "Tiêu đề cần từ 3 đến 120 ký tự." }
      require(cleanContent.length in 5..2000) { "Nội dung cần từ 5 đến 2000 ký tự." }

      val docRef = db.collection("forum_posts").document()
      path = docRef.path
      docRef
        .set(
          mapOf(
            "authorId" to uid,
            "authorName" to safeDisplayName(authorName ?: auth.currentUser?.displayName),
            "visibility" to "public",
            "topicTag" to cleanTag,
            "title" to cleanTitle,
            "content" to cleanContent,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteForumPost(postId: String): Result<Unit> {
    val path = "forum_posts/$postId"
    return try {
      requireUserId()
      require(postId.isNotBlank()) { "Post ID invalid" }
      db.collection("forum_posts").document(postId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun addForumReply(
    postId: String,
    authorName: String?,
    content: String,
  ): Result<Unit> {
    var path = "forum_posts/$postId/replies"
    return try {
      val uid = requireUserId()
      require(postId.isNotBlank()) { "Post ID invalid" }
      val cleanContent = content.trim()
      require(cleanContent.length in 1..1000) { "Bình luận cần từ 1 đến 1000 ký tự." }

      val replyRef = db.collection("forum_posts").document(postId).collection("replies").document()
      path = replyRef.path
      replyRef
        .set(
          mapOf(
            "postId" to postId,
            "authorId" to uid,
            "authorName" to safeDisplayName(authorName ?: auth.currentUser?.displayName),
            "visibility" to "public",
            "content" to cleanContent,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteForumReply(postId: String, replyId: String): Result<Unit> {
    val path = "forum_posts/$postId/replies/$replyId"
    return try {
      requireUserId()
      require(postId.isNotBlank() && replyId.isNotBlank()) { "Invalid reply path" }
      db.collection("forum_posts")
        .document(postId)
        .collection("replies")
        .document(replyId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private fun logFlowError(
    error: Throwable,
    operationType: OperationType,
    path: String,
    uid: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
      handleFirestoreError(exceptionToLog, operationType, path)
    }
  }
}
