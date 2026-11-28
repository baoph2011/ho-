package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.ChemistryCurriculum
import com.example.data.firebase.signOut
import com.example.model.LeaderboardEntry
import com.example.model.QuizAttempt
import com.example.model.TopicProgress
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.viewmodel.MainViewModel

@Composable
fun ProgressAndLeaderboardScreen(
  viewModel: MainViewModel,
  currentUserId: String,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var selectedSection by remember { mutableIntStateOf(0) }
  var showEditNameDialog by remember { mutableStateOf(false) }

  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val progressState by viewModel.topicProgressList.collectAsStateWithLifecycle()
  val attemptsState by viewModel.quizAttempts.collectAsStateWithLifecycle()
  val leaderboardState by viewModel.leaderboard.collectAsStateWithLifecycle()

  val profile = (profileState as? UiState.Success<UserProfile?>)?.data

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedSection == 0,
            onClick = { selectedSection = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = { Icon(Icons.Filled.Timeline, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("Tiến độ cá nhân") },
            modifier = Modifier.testTag("tab_personal_progress"),
          )
          SegmentedButton(
            selected = selectedSection == 1,
            onClick = { selectedSection = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = { Icon(Icons.Filled.Leaderboard, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("Bảng xếp hạng") },
            modifier = Modifier.testTag("tab_leaderboard"),
          )
        }
      }

      if (selectedSection == 0) {
        PersonalProgressSection(
          profile = profile,
          progressState = progressState,
          attemptsState = attemptsState,
          onEditName = { showEditNameDialog = true },
          onSignOut = {
            signOut(credentialManager = credentialManager, scope = scope)
          },
        )
      } else {
        LeaderboardSection(
          leaderboardState = leaderboardState,
          currentUserId = currentUserId,
        )
      }
    }
  }

  if (showEditNameDialog) {
    var nameInput by remember(profile?.displayName) {
      mutableStateOf(profile?.displayName ?: "")
    }
    AlertDialog(
      onDismissRequest = { showEditNameDialog = false },
      title = { Text("Đổi tên hiển thị") },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { if (it.length <= 60) nameInput = it },
          label = { Text("Tên của bạn trên Bảng xếp hạng") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.updateDisplayName(nameInput) { showEditNameDialog = false }
          },
          enabled = nameInput.trim().isNotEmpty(),
        ) {
          Text("Lưu")
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditNameDialog = false }) { Text("Hủy") }
      },
    )
  }
}

@Composable
private fun PersonalProgressSection(
  profile: UserProfile?,
  progressState: UiState<List<TopicProgress>>,
  attemptsState: UiState<List<QuizAttempt>>,
  onEditName: () -> Unit,
  onSignOut: () -> Unit,
) {
  val progressList = (progressState as? UiState.Success<List<TopicProgress>>)?.data.orEmpty()
  val progressMap = progressList.associateBy { it.topicId }
  val attempts = (attemptsState as? UiState.Success<List<QuizAttempt>>)?.data.orEmpty()

  val totalQ = profile?.totalQuestionsAnswered ?: 0L
  val totalCorrect = profile?.totalCorrectAnswers ?: 0L
  val accuracyPercent = if (totalQ > 0L) ((totalCorrect * 100L) / totalQ).toInt() else 0

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = (profile?.displayName ?: "H").take(1).uppercase(),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = profile?.displayName ?: "Đang tải...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              IconButton(onClick = onEditName, modifier = Modifier.size(32.dp)) {
                Icon(
                  Icons.Filled.Edit,
                  contentDescription = "Chỉnh sửa tên hiển thị",
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = "${profile?.xp ?: 0} XP  •  ${profile?.quizzesCompleted ?: 0} bài kiểm tra",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Logout,
              contentDescription = "Đăng xuất",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatBox("Tổng XP", "${profile?.xp ?: 0}", Color(0xFFD97706), Modifier.weight(1f))
        StatBox("Hoàn thành", "${profile?.topicsCompleted ?: 0}/7", Color(0xFF059669), Modifier.weight(1f))
        StatBox("Chính xác", "$accuracyPercent%", Color(0xFF1D4ED8), Modifier.weight(1f))
      }
    }

    item {
      Text(
        text = "Mức độ thành thạo từng chuyên đề",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    items(ChemistryCurriculum.topics, key = { it.id }) { topic ->
      val p = progressMap[topic.id]
      val mastery =
        (((if (p?.theoryRead == true) 40 else 0) + ((p?.quizBestScore ?: 0L).toInt() * 0.6f)) / 100f)
          .coerceIn(0f, 1f)

      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "C${topic.chapterNumber}: ${topic.title}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            if (p?.theoryRead == true) {
              Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Đã đọc lý thuyết",
                tint = Color(0xFF059669),
                modifier = Modifier.size(16.dp),
              )
            }
          }
          LinearProgressIndicator(
            progress = { mastery },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = Color(topic.accentColorHex),
          )
          Text(
            text =
              "Điểm trắc nghiệm cao nhất: ${p?.quizBestScore ?: 0}%  •  Số lượt làm: ${p?.quizAttempts ?: 0}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (attempts.isNotEmpty()) {
      item {
        Text(
          text = "Lịch sử trắc nghiệm gần đây",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 6.dp),
        )
      }
      items(attempts.take(10), key = { it.id }) { att ->
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = att.topicTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Độ khó: ${att.difficulty}  •  Đúng ${att.score}/${att.totalQuestions}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "+${att.xpEarned} XP",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFFD97706),
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = color,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LeaderboardSection(
  leaderboardState: UiState<List<LeaderboardEntry>>,
  currentUserId: String,
) {
  when (leaderboardState) {
    is UiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
    is UiState.Error -> {
      Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
          text = leaderboardState.message,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
    is UiState.Success -> {
      val entries = leaderboardState.data
      val myRankIndex = entries.indexOfFirst { it.userId == currentUserId }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (myRankIndex >= 0) {
          val me = entries[myRankIndex]
          item {
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = Color(0xFFD97706),
                  modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Thứ hạng của bạn: #${myRankIndex + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${me.displayName} • ${me.topicsCompleted}/7 chuyên đề",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
                Text(
                  text = "${me.xp} XP",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }

        itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
          val rank = index + 1
          val isCurrentUser = entry.userId == currentUserId
          val rankColor =
            when (rank) {
              1 -> Color(0xFFD97706)
              2 -> Color(0xFF64748B)
              3 -> Color(0xFFB45309)
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

          Card(
            shape = MaterialTheme.shapes.medium,
            colors =
              CardDefaults.cardColors(
                containerColor =
                  if (isCurrentUser) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                  else MaterialTheme.colorScheme.surface
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(34.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "#$rank",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = rankColor,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isCurrentUser) "${entry.displayName} (Bạn)" else entry.displayName,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${entry.quizzesCompleted} bài test • ${entry.topicsCompleted}/7 chuyên đề",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Filled.Bolt,
                  contentDescription = null,
                  tint = Color(0xFFD97706),
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = "${entry.xp}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}
