package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.ChemistryCurriculum
import com.example.data.curriculum.QuizBankData
import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.viewmodel.MainViewModel

private enum class QuizStage {
  SETUP,
  ACTIVE,
  SUMMARY,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
  initialTopicId: String?,
  viewModel: MainViewModel,
) {
  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val displayName = (profileState as? UiState.Success<UserProfile?>)?.data?.displayName

  var selectedTopicId by remember(initialTopicId) { mutableStateOf(initialTopicId ?: "all") }
  var selectedDifficulty by remember { mutableStateOf<QuizDifficulty?>(null) }
  var stage by remember { mutableStateOf(QuizStage.SETUP) }

  var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedOption by remember { mutableStateOf<Int?>(null) }
  var isChecked by remember { mutableStateOf(false) }
  val userAnswers = remember { mutableStateListOf<Int>() }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    when (stage) {
      QuizStage.SETUP -> {
        val availableQuestions =
          remember(selectedTopicId, selectedDifficulty) {
            QuizBankData.getFilteredQuestions(selectedTopicId, selectedDifficulty)
          }

        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(22.dp))
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_study_lab),
              contentDescription = "Luyện tập trắc nghiệm Hóa 10",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.horizontalGradient(
                      colors = listOf(Color(0xE00F172A), Color(0x660F172A))
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.CenterStart).padding(20.dp),
            ) {
              Text(
                text = "Trắc nghiệm Hóa 10",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Phân loại độ khó • Giải thích chi tiết từng bước",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }

          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "1. Chọn chuyên đề",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                FilterChip(
                  selected = selectedTopicId == "all",
                  onClick = { selectedTopicId = "all" },
                  label = { Text("Tổng hợp (7 chương)") },
                  modifier = Modifier.testTag("quiz_topic_all"),
                )
                ChemistryCurriculum.topics.forEach { topic ->
                  FilterChip(
                    selected = selectedTopicId == topic.id,
                    onClick = { selectedTopicId = topic.id },
                    label = { Text("C${topic.chapterNumber}: ${topic.title}") },
                    modifier = Modifier.testTag("quiz_topic_${topic.id}"),
                  )
                }
              }

              Text(
                text = "2. Chọn mức độ khó",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp),
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                FilterChip(
                  selected = selectedDifficulty == null,
                  onClick = { selectedDifficulty = null },
                  label = { Text("Hỗn hợp các mức") },
                  modifier = Modifier.testTag("quiz_diff_all"),
                )
                QuizDifficulty.entries.forEach { diff ->
                  FilterChip(
                    selected = selectedDifficulty == diff,
                    onClick = { selectedDifficulty = diff },
                    label = { Text("${diff.labelVi} (+${diff.xpPerCorrect} XP/câu)") },
                    modifier = Modifier.testTag("quiz_diff_${diff.name}"),
                  )
                }
              }
            }
          }

          Card(
            shape = MaterialTheme.shapes.large,
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Số câu hỏi sẵn sàng",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "${availableQuestions.size.coerceAtMost(10)} câu trắc nghiệm",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Button(
                onClick = {
                  activeQuestions = availableQuestions.shuffled().take(10)
                  currentIndex = 0
                  selectedOption = null
                  isChecked = false
                  userAnswers.clear()
                  stage = QuizStage.ACTIVE
                },
                enabled = availableQuestions.isNotEmpty(),
                modifier = Modifier.height(50.dp).testTag("start_quiz_button"),
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bắt đầu làm bài")
              }
            }
          }
        }
      }

      QuizStage.ACTIVE -> {
        val question = activeQuestions.getOrNull(currentIndex)
        if (question == null) {
          stage = QuizStage.SETUP
        } else {
          val diffColor =
            when (question.difficulty) {
              QuizDifficulty.EASY -> Color(0xFF059669)
              QuizDifficulty.MEDIUM -> Color(0xFFD97706)
              QuizDifficulty.HARD -> Color(0xFFDC2626)
            }

          Column(
            modifier =
              Modifier.widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Câu ${currentIndex + 1} / ${activeQuestions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Surface(
                color = diffColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = "${question.difficulty.shortLabel} (+${question.difficulty.xpPerCorrect} XP)",
                  style = MaterialTheme.typography.labelMedium,
                  color = diffColor,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            LinearProgressIndicator(
              progress = { (currentIndex + 1).toFloat() / activeQuestions.size },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
            )

            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
              Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(18.dp),
              )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              val letters = listOf("A", "B", "C", "D")
              question.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedOption == idx
                val isCorrectOption = idx == question.correctIndex
                val bgColor =
                  when {
                    !isChecked && isSelected -> MaterialTheme.colorScheme.primaryContainer
                    isChecked && isCorrectOption -> Color(0x1F059669)
                    isChecked && isSelected && !isCorrectOption -> Color(0x1FDC2626)
                    else -> MaterialTheme.colorScheme.surface
                  }
                val borderColor =
                  when {
                    !isChecked && isSelected -> MaterialTheme.colorScheme.primary
                    isChecked && isCorrectOption -> Color(0xFF059669)
                    isChecked && isSelected && !isCorrectOption -> Color(0xFFDC2626)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                  }

                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .background(bgColor)
                      .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                      .clickable(enabled = !isChecked) { selectedOption = idx }
                      .padding(horizontal = 14.dp, vertical = 14.dp)
                      .testTag("quiz_option_$idx"),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier =
                      Modifier.size(30.dp)
                        .clip(CircleShape)
                        .background(borderColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = letters.getOrElse(idx) { "${idx + 1}" },
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Text(
                    text = optionText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                  if (isChecked && isCorrectOption) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = "Đáp án đúng",
                      tint = Color(0xFF059669),
                    )
                  } else if (isChecked && isSelected && !isCorrectOption) {
                    Icon(
                      imageVector = Icons.Filled.Cancel,
                      contentDescription = "Đáp án sai",
                      tint = Color(0xFFDC2626),
                    )
                  }
                }
              }
            }

            if (isChecked) {
              Card(
                shape = MaterialTheme.shapes.large,
                colors =
                  CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                  ),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = "Giải thích chi tiết từng bước",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  question.explanationSteps.forEachIndexed { stepIdx, step ->
                    Text(
                      text = "Bước ${stepIdx + 1}: $step",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedButton(
                onClick = { stage = QuizStage.SETUP },
                modifier = Modifier.height(50.dp),
              ) {
                Text("Thoát")
              }
              Button(
                onClick = {
                  if (!isChecked) {
                    isChecked = true
                  } else {
                    userAnswers.add(selectedOption ?: -1)
                    if (currentIndex < activeQuestions.lastIndex) {
                      currentIndex += 1
                      selectedOption = null
                      isChecked = false
                    } else {
                      val correctCount =
                        activeQuestions.indices.count { i ->
                          userAnswers.getOrNull(i) == activeQuestions[i].correctIndex
                        }
                      val xpEarned =
                        activeQuestions.indices.sumOf { i ->
                          if (userAnswers.getOrNull(i) == activeQuestions[i].correctIndex) {
                            activeQuestions[i].difficulty.xpPerCorrect
                          } else 0
                        }
                      viewModel.submitQuiz(
                        topicId = selectedTopicId,
                        difficulty = selectedDifficulty,
                        correctCount = correctCount,
                        totalQuestions = activeQuestions.size,
                        xpEarned = xpEarned,
                        displayName = displayName,
                      )
                      stage = QuizStage.SUMMARY
                    }
                  }
                },
                enabled = selectedOption != null,
                modifier = Modifier.weight(1f).height(50.dp).testTag("quiz_next_button"),
              ) {
                Text(
                  when {
                    !isChecked -> "Kiểm tra đáp án"
                    currentIndex < activeQuestions.lastIndex -> "Câu tiếp theo"
                    else -> "Hoàn thành & Lưu điểm"
                  }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
              }
            }
          }
        }
      }

      QuizStage.SUMMARY -> {
        val correctCount =
          activeQuestions.indices.count { i ->
            userAnswers.getOrNull(i) == activeQuestions[i].correctIndex
          }
        val xpEarned =
          activeQuestions.indices.sumOf { i ->
            if (userAnswers.getOrNull(i) == activeQuestions[i].correctIndex) {
              activeQuestions[i].difficulty.xpPerCorrect
            } else 0
          }
        val percent =
          if (activeQuestions.isNotEmpty()) ((correctCount * 100f) / activeQuestions.size).toInt()
          else 0

        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Card(
              shape = MaterialTheme.shapes.extraLarge,
              colors =
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.WorkspacePremium,
                  contentDescription = null,
                  tint = Color(0xFFD97706),
                  modifier = Modifier.size(48.dp),
                )
                Text(
                  text = "Kết quả: $correctCount / ${activeQuestions.size} câu đúng ($percent%)",
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Surface(
                  color = Color(0x33D97706),
                  shape = RoundedCornerShape(50),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color(0xFFB45309))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "+$xpEarned XP đã cộng vào Bảng xếp hạng",
                      style = MaterialTheme.typography.labelLarge,
                      color = Color(0xFF78350F),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                  onClick = { stage = QuizStage.SETUP },
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_retry_button"),
                ) {
                  Icon(Icons.Filled.Refresh, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Làm bài trắc nghiệm khác")
                }
              }
            }
          }

          itemsIndexed(activeQuestions) { idx, q ->
            val picked = userAnswers.getOrNull(idx) ?: -1
            val isRight = picked == q.correctIndex
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = if (isRight) Color(0xFF059669) else Color(0xFFDC2626),
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Câu ${idx + 1}: ${q.question}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "Đáp án đúng: ${q.options[q.correctIndex]}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF059669),
                  fontWeight = FontWeight.SemiBold,
                )
                q.explanationSteps.forEachIndexed { sIdx, step ->
                  Text(
                    text = "• Bước ${sIdx + 1}: $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
