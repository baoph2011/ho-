package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.ChemistryCurriculum
import com.example.data.firebase.ChemistryRepository
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.example.model.LeaderboardEntry
import com.example.model.QuizAttempt
import com.example.model.QuizDifficulty
import com.example.model.TopicProgress
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
  private val repository: ChemistryRepository,
  private val currentUserId: String,
  initialDisplayName: String?,
) : ViewModel() {

  private val _feedbackMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackMessage = _feedbackMessage.asSharedFlow()

  private val _selectedPostId = MutableStateFlow<String?>(null)
  val selectedPostId = _selectedPostId.asStateFlow()

  val userProfile: StateFlow<UiState<UserProfile?>> =
    repository
      .observeUserProfile(currentUserId)
      .asUiState("Không thể tải hồ sơ học tập")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val topicProgressList: StateFlow<UiState<List<TopicProgress>>> =
    repository
      .observeTopicProgress(currentUserId)
      .asUiState("Không thể tải tiến độ chuyên đề")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val quizAttempts: StateFlow<UiState<List<QuizAttempt>>> =
    repository
      .observeQuizAttempts(currentUserId)
      .asUiState("Không thể tải lịch sử trắc nghiệm")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> =
    repository
      .observeLeaderboard()
      .asUiState("Không thể tải bảng xếp hạng")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val forumPosts: StateFlow<UiState<List<ForumPost>>> =
    repository
      .observeForumPosts()
      .asUiState("Không thể tải diễn đàn")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val selectedPostReplies: StateFlow<UiState<List<ForumReply>>> =
    _selectedPostId
      .flatMapLatest { postId ->
        if (postId.isNullOrBlank()) {
          flowOf(UiState.Success(emptyList()))
        } else {
          repository.observeForumReplies(postId).asUiState("Không thể tải bình luận")
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  init {
    viewModelScope.launch {
      repository.ensureUserProfileInitialized(initialDisplayName).onFailure { error ->
        Log.w(TAG, "Profile initialization warning: ${error.message}")
      }
    }
  }

  fun selectForumPost(postId: String?) {
    _selectedPostId.value = postId
  }

  fun markTopicTheoryCompleted(topicId: String, equationsCount: Int, exercisesCount: Int) {
    viewModelScope.launch {
      repository
        .markTopicStudied(
          topicId = topicId,
          theoryRead = true,
          equationsCount = equationsCount,
          exercisesCount = exercisesCount,
        )
        .onSuccess {
          _feedbackMessage.tryEmit("Đã ghi nhận hoàn thành chuyên đề!")
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể lưu tiến độ")
        }
    }
  }

  fun recordTopicStudyActivity(topicId: String, equationsCount: Int, exercisesCount: Int) {
    viewModelScope.launch {
      repository.markTopicStudied(
        topicId = topicId,
        theoryRead = false,
        equationsCount = equationsCount,
        exercisesCount = exercisesCount,
      )
    }
  }

  fun submitQuiz(
    topicId: String,
    difficulty: QuizDifficulty?,
    correctCount: Int,
    totalQuestions: Int,
    xpEarned: Int,
    displayName: String?,
  ) {
    val topicTitle =
      if (topicId == "all") "Tổng hợp Hóa 10"
      else ChemistryCurriculum.getTopicById(topicId)?.title ?: "Chuyên đề Hóa 10"
    viewModelScope.launch {
      repository
        .submitQuizResult(
          topicId = topicId,
          topicTitle = topicTitle,
          difficulty = difficulty,
          correctCount = correctCount,
          totalQuestions = totalQuestions,
          xpEarned = xpEarned,
          displayName = displayName,
        )
        .onSuccess {
          _feedbackMessage.tryEmit("Đã lưu kết quả (+${xpEarned} XP) và cập nhật bảng xếp hạng!")
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể lưu kết quả trắc nghiệm")
        }
    }
  }

  fun createForumPost(
    authorName: String?,
    topicTag: String,
    title: String,
    content: String,
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      repository
        .createForumPost(authorName, topicTag, title, content)
        .onSuccess {
          _feedbackMessage.tryEmit("Đã đăng bài thảo luận mới!")
          onSuccess()
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể đăng bài viết")
        }
    }
  }

  fun deleteForumPost(postId: String, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      repository
        .deleteForumPost(postId)
        .onSuccess {
          _feedbackMessage.tryEmit("Đã xóa bài viết")
          onSuccess()
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể xóa bài viết")
        }
    }
  }

  fun addForumReply(postId: String, authorName: String?, content: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository
        .addForumReply(postId, authorName, content)
        .onSuccess {
          _feedbackMessage.tryEmit("Đã gửi bình luận")
          onSuccess()
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể gửi bình luận")
        }
    }
  }

  fun deleteForumReply(postId: String, replyId: String) {
    viewModelScope.launch {
      repository
        .deleteForumReply(postId, replyId)
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể xóa bình luận")
        }
    }
  }

  fun updateDisplayName(newName: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository
        .updateDisplayName(newName)
        .onSuccess {
          _feedbackMessage.tryEmit("Đã cập nhật tên hiển thị")
          onSuccess()
        }
        .onFailure {
          _feedbackMessage.tryEmit(it.localizedMessage ?: "Không thể cập nhật tên")
        }
    }
  }

  private fun <T> Flow<T>.asUiState(fallbackError: String): Flow<UiState<T>> =
    this.map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackError, rootError)
        emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
      }

  private companion object {
    const val TAG = "MainViewModel"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
