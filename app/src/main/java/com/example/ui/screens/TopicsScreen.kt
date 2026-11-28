package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.ChemistryCurriculum
import com.example.model.ChemTopic
import com.example.model.TopicProgress
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.ChemEmerald
import com.example.viewmodel.MainViewModel

private enum class TopicFilter(val label: String) {
  ALL("Tất cả"),
  IN_PROGRESS("Chưa hoàn thành"),
  COMPLETED("Đã hoàn thành"),
}

@Composable
fun TopicsScreen(
  viewModel: MainViewModel,
  onOpenTopic: (String) -> Unit,
  onOpenQuiz: (String) -> Unit,
) {
  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val progressState by viewModel.topicProgressList.collectAsStateWithLifecycle()

  val profile = (profileState as? UiState.Success<UserProfile?>)?.data
  val progressMap =
    (progressState as? UiState.Success<List<TopicProgress>>)?.data?.associateBy { it.topicId }
      ?: emptyMap()

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedFilter by rememberSaveable { mutableStateOf(TopicFilter.ALL) }

  val topics = ChemistryCurriculum.topics
  val completedTopics = topics.count { progressMap[it.id]?.theoryRead == true }
  val recommendedTopic =
    topics.minByOrNull { topic ->
      val p = progressMap[topic.id]
      val score = (if (p?.theoryRead == true) 50 else 0) + (p?.quizBestScore?.toInt() ?: 0)
      score
    } ?: topics.first()

  val filteredTopics =
    remember(searchQuery, selectedFilter, progressMap, topics) {
      val trimmed = searchQuery.trim()
      topics.filter { topic ->
        val isDone = progressMap[topic.id]?.theoryRead == true
        val matchesFilter =
          when (selectedFilter) {
            TopicFilter.ALL -> true
            TopicFilter.IN_PROGRESS -> !isDone
            TopicFilter.COMPLETED -> isDone
          }
        val matchesQuery =
          trimmed.isBlank() ||
            topic.title.contains(trimmed, ignoreCase = true) ||
            topic.subtitle.contains(trimmed, ignoreCase = true) ||
            topic.theorySections.any { it.title.contains(trimmed, ignoreCase = true) }
        matchesFilter && matchesQuery
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().testTag("topics_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "hero_dashboard") {
        HeroDashboardCard(
          displayName = profile?.displayName ?: "Bạn học Hóa 10",
          xp = profile?.xp ?: 0L,
          completedTopics = completedTopics,
          totalTopics = topics.size,
          streakDays = profile?.streakDays ?: 1L,
        )
      }

      item(key = "recommended_banner") {
        RecommendedStudyBanner(
          topic = recommendedTopic,
          progress = progressMap[recommendedTopic.id],
          onStudyClick = { onOpenTopic(recommendedTopic.id) },
          onQuizClick = { onOpenQuiz(recommendedTopic.id) },
        )
      }

      item(key = "topics_header_and_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Chuyên đề ôn tập Hóa 10",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "$completedTopics/${topics.size} hoàn thành",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm chuyên đề, nội dung lý thuyết...") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Tìm kiếm chuyên đề",
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { searchQuery = "" },
                  modifier = Modifier.testTag("topics_clear_search_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = "Xóa từ khóa tìm kiếm",
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("topics_search_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TopicFilter.entries.forEach { filter ->
              FilterChip(
                selected = selectedFilter == filter,
                onClick = { selectedFilter = filter },
                label = { Text(filter.label) },
                modifier = Modifier.testTag("topic_filter_${filter.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (filteredTopics.isEmpty()) {
        item(key = "topics_empty_state") {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Không tìm thấy chuyên đề phù hợp",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Thử xóa bộ lọc hoặc tìm bằng từ khóa khác như Cấu tạo nguyên tử, Bảng tuần hoàn.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredTopics, key = { it.id }) { topic ->
          TopicCard(
            topic = topic,
            progress = progressMap[topic.id],
            onClick = { onOpenTopic(topic.id) },
          )
        }
      }

      item(key = "topics_bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HeroDashboardCard(
  displayName: String,
  xp: Long,
  completedTopics: Int,
  totalTopics: Int,
  streakDays: Long,
) {
  val overallPercent = if (totalTopics > 0) (completedTopics.toFloat() / totalTopics) else 0f

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_chem_hero),
      contentDescription = "Banner ôn tập Hóa 10",
      modifier = Modifier.matchParentSize(),
      contentScale = ContentScale.Crop,
    )
    Box(
      modifier =
        Modifier.matchParentSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(Color(0xEB072A3C), Color(0xB8093E52), Color(0x660A5463))
            )
          )
    )
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Xin chào, $displayName",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Lộ trình ôn tập Hóa học 10 cá nhân hóa",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
          )
        }
        Surface(
          color = Color(0x33FBBF24),
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = "Điểm XP",
              tint = Color(0xFFFBBF24),
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "$xp XP",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFFFEF3C7),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Tiến độ chuyên đề: ${(overallPercent * 100).toInt()}%",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFFCCFBF1),
        )
        Text(
          text = "Chuỗi học: $streakDays ngày",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFFFDE68A),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { overallPercent },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        color = Color(0xFF2DD4BF),
        trackColor = Color(0x44FFFFFF),
      )
    }
  }
}

@Composable
private fun RecommendedStudyBanner(
  topic: ChemTopic,
  progress: TopicProgress?,
  onStudyClick: () -> Unit,
  onQuizClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.TipsAndUpdates,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Gợi ý ôn tập cá nhân hóa",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      val reason =
        when {
          progress == null || !progress.theoryRead ->
            "Bạn chưa hoàn thành lý thuyết Chương ${topic.chapterNumber}: ${topic.title}."
          progress.quizBestScore < 80 ->
            "Điểm trắc nghiệm cao nhất của chương ${topic.title} là ${progress.quizBestScore}%. Hãy luyện thêm bài tập!"
          else -> "Ôn tập củng cố Chương ${topic.chapterNumber}: ${topic.title} để giữ vững phong độ."
        }
      Text(
        text = reason,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          onClick = onStudyClick,
          color = MaterialTheme.colorScheme.secondary,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("recommended_study_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Học ngay",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondary,
            )
          }
        }
        Surface(
          onClick = onQuizClick,
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("recommended_quiz_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AutoGraph,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Làm trắc nghiệm",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicCard(
  topic: ChemTopic,
  progress: TopicProgress?,
  onClick: () -> Unit,
) {
  val accentColor = Color(topic.accentColorHex)
  val isDone = progress?.theoryRead == true
  val bestScore = progress?.quizBestScore ?: 0L

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .testTag("topic_card_${topic.id}")
        .clickable(onClick = onClick),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "C${topic.chapterNumber}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          if (isDone) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = "Đã hoàn thành",
              tint = ChemEmerald,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = topic.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (topic.theorySections.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              topic.theorySections.joinToString(" • ") {
                it.title.substringAfter(". ").trim()
              },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MetaPill(
            icon = Icons.Filled.Science,
            text = "${topic.equations.size} PTHH",
            color = accentColor,
          )
          MetaPill(
            icon = Icons.Filled.MenuBook,
            text = "${topic.exercises.size} bài giải",
            color = MaterialTheme.colorScheme.secondary,
          )
          if (bestScore > 0L) {
            MetaPill(
              icon = Icons.Filled.AutoGraph,
              text = "Max $bestScore%",
              color = ChemEmerald,
            )
          }
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Mở chuyên đề ${topic.title}",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun MetaPill(
  icon: ImageVector,
  text: String,
  color: Color,
) {
  Surface(
    color = color.copy(alpha = 0.1f),
    shape = RoundedCornerShape(8.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(12.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
      )
    }
  }
}
