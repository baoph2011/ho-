package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.ChemistryCurriculum
import com.example.model.ChemEquation
import com.example.model.ChemExercise
import com.example.model.QuizDifficulty
import com.example.model.TopicProgress
import com.example.model.UiState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
  topicId: String,
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onStartTopicQuiz: (String) -> Unit,
) {
  BackHandler { onBack() }

  val topic = remember(topicId) { ChemistryCurriculum.getTopicById(topicId) }
  if (topic == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Không tìm thấy chuyên đề.")
    }
    return
  }

  val progressState by viewModel.topicProgressList.collectAsStateWithLifecycle()
  val progress =
    (progressState as? UiState.Success<List<TopicProgress>>)?.data?.find { it.topicId == topicId }
  val isCompleted = progress?.theoryRead == true

  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("Lý thuyết", "Phương trình (${topic.equations.size})", "Bài tập (${topic.exercises.size})")

  LaunchedEffect(topicId) {
    viewModel.recordTopicStudyActivity(
      topicId = topic.id,
      equationsCount = topic.equations.size,
      exercisesCount = topic.exercises.size,
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Chương ${topic.chapterNumber}: ${topic.title}",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = topic.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("topic_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Quay lại danh sách chuyên đề",
            )
          }
        },
        actions = {
          IconButton(
            onClick = { onStartTopicQuiz(topic.id) },
            modifier = Modifier.testTag("topic_quiz_action"),
          ) {
            Icon(
              imageVector = Icons.Filled.Quiz,
              contentDescription = "Làm trắc nghiệm chuyên đề",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TabRow(selectedTabIndex = selectedTab) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
              )
            },
            modifier = Modifier.testTag("topic_tab_$index"),
          )
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        when (selectedTab) {
          0 ->
            TheoryTabContent(
              topic = topic,
              isCompleted = isCompleted,
              onMarkCompleted = {
                viewModel.markTopicTheoryCompleted(
                  topicId = topic.id,
                  equationsCount = topic.equations.size,
                  exercisesCount = topic.exercises.size,
                )
              },
              onStartQuiz = { onStartTopicQuiz(topic.id) },
            )
          1 -> EquationsTabContent(equations = topic.equations)
          else -> ExercisesTabContent(exercises = topic.exercises)
        }
      }
    }
  }
}

@Composable
private fun TheoryTabContent(
  topic: com.example.model.ChemTopic,
  isCompleted: Boolean,
  onMarkCompleted: () -> Unit,
  onStartQuiz: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          ),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Trọng tâm cần nhớ",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          topic.keyTakeaways.forEach { point ->
            Row(verticalAlignment = Alignment.Top) {
              Text(
                text = "•",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 8.dp),
              )
              Text(
                text = point,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }
    }

    items(topic.theorySections) { section ->
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = section.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          section.points.forEach { pt ->
            Text(
              text = "• $pt",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (!section.keyFormula.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = section.keyFormula,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onMarkCompleted,
          enabled = !isCompleted,
          modifier = Modifier.weight(1f).height(50.dp).testTag("mark_topic_completed_btn"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (isCompleted) Color(0xFF059669) else MaterialTheme.colorScheme.primary
            ),
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isCompleted) "Đã hoàn thành (+25 XP)" else "Đánh dấu hoàn thành")
        }
        OutlinedButton(
          onClick = onStartQuiz,
          modifier = Modifier.height(50.dp).testTag("topic_detail_quiz_btn"),
        ) {
          Icon(imageVector = Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Trắc nghiệm")
        }
      }
    }
  }
}

@Composable
private fun EquationsTabContent(equations: List<ChemEquation>) {
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(query, equations) {
      if (query.isBlank()) equations
      else
        equations.filter {
          it.equation.contains(query, ignoreCase = true) ||
            it.reactionType.contains(query, ignoreCase = true) ||
            it.explanation.contains(query, ignoreCase = true)
        }
    }

  LazyColumn(
    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Tìm phương trình, chất phản ứng...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("equations_search_input"),
      )
    }

    items(filtered, key = { it.id }) { eq ->
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = eq.reactionType,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = eq.equation,
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(12.dp),
            )
          }
          Text(
            text = "Điều kiện: ${eq.conditions}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Hiện tượng: ${eq.observation}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Giải thích: ${eq.explanation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ExercisesTabContent(exercises: List<ChemExercise>) {
  var selectedDifficulty by remember { mutableStateOf<QuizDifficulty?>(null) }
  val filtered =
    remember(selectedDifficulty, exercises) {
      if (selectedDifficulty == null) exercises
      else exercises.filter { it.difficulty == selectedDifficulty }
    }

  LazyColumn(
    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        FilterChip(
          selected = selectedDifficulty == null,
          onClick = { selectedDifficulty = null },
          label = { Text("Tất cả") },
        )
        QuizDifficulty.entries.forEach { diff ->
          FilterChip(
            selected = selectedDifficulty == diff,
            onClick = { selectedDifficulty = if (selectedDifficulty == diff) null else diff },
            label = { Text(diff.shortLabel) },
          )
        }
      }
    }

    items(filtered, key = { it.id }) { exercise ->
      StepByStepExerciseCard(exercise = exercise)
    }
  }
}

@Composable
private fun StepByStepExerciseCard(exercise: ChemExercise) {
  var revealedSteps by remember(exercise.id) { mutableIntStateOf(0) }
  var showHint by remember(exercise.id) { mutableStateOf(false) }

  val diffColor =
    when (exercise.difficulty) {
      QuizDifficulty.EASY -> Color(0xFF059669)
      QuizDifficulty.MEDIUM -> Color(0xFFD97706)
      QuizDifficulty.HARD -> Color(0xFFDC2626)
    }

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = exercise.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = diffColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = exercise.difficulty.shortLabel,
            style = MaterialTheme.typography.labelMedium,
            color = diffColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = exercise.problemStatement,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { showHint = !showHint },
          modifier = Modifier.height(40.dp).testTag("hint_btn_${exercise.id}"),
        ) {
          Icon(imageVector = Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (showHint) "Ẩn phương pháp" else "Gợi ý phương pháp", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = {
            revealedSteps =
              if (revealedSteps < exercise.steps.size) revealedSteps + 1 else 0
          },
          modifier = Modifier.height(40.dp).testTag("step_btn_${exercise.id}"),
        ) {
          Icon(
            imageVector = if (revealedSteps == exercise.steps.size) Icons.Filled.ExpandLess else Icons.Filled.Visibility,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              when {
                revealedSteps == 0 -> "Giải từng bước (1/${exercise.steps.size})"
                revealedSteps < exercise.steps.size -> "Bước tiếp (${revealedSteps + 1}/${exercise.steps.size})"
                else -> "Thu gọn lời giải"
              },
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      AnimatedVisibility(visible = showHint) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Phương pháp: ${exercise.methodHint}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      if (revealedSteps > 0) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          exercise.steps.take(revealedSteps).forEach { step ->
            Row(verticalAlignment = Alignment.Top) {
              Box(
                modifier =
                  Modifier.size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${step.stepNumber}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimary,
                  fontWeight = FontWeight.Bold,
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = step.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = step.detail,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (!step.mathOrEquation.isNullOrBlank()) {
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = step.mathOrEquation,
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(10.dp),
                    )
                  }
                }
              }
            }
          }

          if (revealedSteps >= exercise.steps.size) {
            Surface(
              color = Color(0x1A059669),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Kết luận: ${exercise.finalAnswer}",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF065F46),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp),
              )
            }
          } else {
            OutlinedButton(
              onClick = { revealedSteps = exercise.steps.size },
              modifier = Modifier.align(Alignment.End),
            ) {
              Icon(Icons.Filled.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Xem toàn bộ lời giải", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}
