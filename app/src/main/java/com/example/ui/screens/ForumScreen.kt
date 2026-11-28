package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.ChemistryCurriculum
import com.example.model.ForumPost
import com.example.model.ForumReply
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.viewmodel.MainViewModel
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ForumScreen(
  viewModel: MainViewModel,
  currentUserId: String,
) {
  val postsState by viewModel.forumPosts.collectAsStateWithLifecycle()
  val repliesState by viewModel.selectedPostReplies.collectAsStateWithLifecycle()
  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val selectedPostId by viewModel.selectedPostId.collectAsStateWithLifecycle()

  val displayName = (profileState as? UiState.Success<UserProfile?>)?.data?.displayName
  val postsList = (postsState as? UiState.Success<List<ForumPost>>)?.data.orEmpty()
  val activePost = postsList.find { it.id == selectedPostId }

  if (selectedPostId != null && activePost != null) {
    ForumPostDetailView(
      post = activePost,
      repliesState = repliesState,
      currentUserId = currentUserId,
      onBack = { viewModel.selectForumPost(null) },
      onDeletePost = {
        viewModel.deleteForumPost(activePost.id) { viewModel.selectForumPost(null) }
      },
      onSendReply = { content, onDone ->
        viewModel.addForumReply(activePost.id, displayName, content, onDone)
      },
      onDeleteReply = { replyId -> viewModel.deleteForumReply(activePost.id, replyId) },
    )
    return
  }

  var searchQuery by remember { mutableStateOf("") }
  var selectedTag by remember { mutableStateOf("Tất cả") }
  var showCreateDialog by remember { mutableStateOf(false) }

  val availableTags =
    remember {
      listOf("Tất cả", "Hỏi bài khó") + ChemistryCurriculum.topics.map { it.title }
    }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        modifier = Modifier.testTag("forum_new_post_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Đăng bài thảo luận mới")
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
          Text(
            text = "Diễn đàn trao đổi Hóa 10",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Đặt câu hỏi bài tập khó, chia sẻ mẹo cân bằng và giải nhanh",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm kiếm chủ đề thảo luận...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("forum_search_input"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(availableTags) { tag ->
              FilterChip(
                selected = selectedTag == tag,
                onClick = { selectedTag = tag },
                label = { Text(tag) },
              )
            }
          }
        }

        when (val state = postsState) {
          is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          }
          is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
              Text(
                text = state.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
          is UiState.Success -> {
            val filtered =
              remember(state.data, searchQuery, selectedTag) {
                state.data.filter { post ->
                  val matchesTag = selectedTag == "Tất cả" || post.topicTag == selectedTag
                  val matchesSearch =
                    searchQuery.isBlank() ||
                      post.title.contains(searchQuery, ignoreCase = true) ||
                      post.content.contains(searchQuery, ignoreCase = true)
                  matchesTag && matchesSearch
                }
              }

            if (filtered.isEmpty()) {
              Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Forum,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                  modifier = Modifier.size(56.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "Chưa có bài thảo luận nào",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Hãy nhấn nút + để đặt câu hỏi đầu tiên cho cộng đồng Hóa 10!",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(filtered, key = { it.id }) { post ->
                  ForumPostCard(
                    post = post,
                    isAuthor = post.authorId == currentUserId,
                    onClick = { viewModel.selectForumPost(post.id) },
                    onDelete = { viewModel.deleteForumPost(post.id) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateForumPostDialog(
      onDismiss = { showCreateDialog = false },
      onSubmit = { tag, title, content ->
        viewModel.createForumPost(displayName, tag, title, content) {
          showCreateDialog = false
        }
      },
    )
  }
}

@Composable
private fun ForumPostCard(
  post: ForumPost,
  isAuthor: Boolean,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("forum_post_${post.id}"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = post.authorName.take(1).uppercase(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = formatTimestamp(post.createdAt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = post.topicTag,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        if (isAuthor) {
          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = "Xóa bài viết",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Text(
        text = post.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = post.content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForumPostDetailView(
  post: ForumPost,
  repliesState: UiState<List<ForumReply>>,
  currentUserId: String,
  onBack: () -> Unit,
  onDeletePost: () -> Unit,
  onSendReply: (String, () -> Unit) -> Unit,
  onDeleteReply: (String) -> Unit,
) {
  BackHandler { onBack() }

  var replyText by remember { mutableStateOf("") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Thảo luận bài học", style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("forum_detail_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại diễn đàn")
          }
        },
        actions = {
          if (post.authorId == currentUserId) {
            IconButton(onClick = onDeletePost) {
              Icon(
                Icons.Filled.Delete,
                contentDescription = "Xóa bài viết",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      LazyColumn(
        modifier = Modifier.weight(1f).widthIn(max = 760.dp).fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = post.topicTag,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = post.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Đăng bởi ${post.authorName} • ${formatTimestamp(post.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
              Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        item {
          Text(
            text = "Bình luận & Trao đổi",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        when (repliesState) {
          is UiState.Loading -> {
            item { CircularProgressIndicator() }
          }
          is UiState.Error -> {
            item { Text(repliesState.message, color = MaterialTheme.colorScheme.error) }
          }
          is UiState.Success -> {
            if (repliesState.data.isEmpty()) {
              item {
                Text(
                  text = "Chưa có bình luận nào. Hãy chia sẻ lời giải hoặc gợi ý của bạn!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            } else {
              items(repliesState.data, key = { it.id }) { reply ->
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = MaterialTheme.shapes.medium,
                  tonalElevation = 1.dp,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Box(
                      modifier =
                        Modifier.size(30.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primaryContainer),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = reply.authorName.take(1).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Text(
                          text = reply.authorName,
                          style = MaterialTheme.typography.labelLarge,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = formatTimestamp(reply.createdAt),
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = reply.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    if (reply.authorId == currentUserId) {
                      IconButton(onClick = { onDeleteReply(reply.id) }) {
                        Icon(
                          Icons.Filled.Delete,
                          contentDescription = "Xóa bình luận",
                          tint = MaterialTheme.colorScheme.error,
                          modifier = Modifier.size(16.dp),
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

      Surface(
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier =
            Modifier.widthIn(max = 760.dp)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = replyText,
            onValueChange = { if (it.length <= 1000) replyText = it },
            placeholder = { Text("Viết câu trả lời hoặc gợi ý...") },
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).testTag("forum_reply_input"),
          )
          Spacer(modifier = Modifier.width(8.dp))
          IconButton(
            onClick = {
              val trimmed = replyText.trim()
              if (trimmed.isNotEmpty()) {
                onSendReply(trimmed) { replyText = "" }
              }
            },
            enabled = replyText.trim().isNotEmpty(),
            modifier = Modifier.size(48.dp).testTag("forum_send_reply_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Send,
              contentDescription = "Gửi bình luận",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateForumPostDialog(
  onDismiss: () -> Unit,
  onSubmit: (String, String, String) -> Unit,
) {
  val tags = remember { listOf("Hỏi bài khó") + ChemistryCurriculum.topics.map { it.title } }
  var selectedTag by remember { mutableStateOf(tags.first()) }
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }

  val titleValid = title.trim().length in 3..120
  val contentValid = content.trim().length in 5..2000

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Đăng bài thảo luận mới") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Chuyên đề:", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          tags.take(4).forEach { tag ->
            FilterChip(
              selected = selectedTag == tag,
              onClick = { selectedTag = tag },
              label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 120) title = it },
          label = { Text("Tiêu đề (tối thiểu 3 ký tự)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("forum_create_title"),
        )
        OutlinedTextField(
          value = content,
          onValueChange = { if (it.length <= 2000) content = it },
          label = { Text("Nội dung câu hỏi (tối thiểu 5 ký tự)") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().testTag("forum_create_content"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(selectedTag, title.trim(), content.trim()) },
        enabled = titleValid && contentValid,
        modifier = Modifier.testTag("forum_create_submit"),
      ) {
        Text("Đăng bài")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Hủy") }
    },
  )
}

private fun formatTimestamp(ts: Timestamp?): String {
  if (ts == null) return "Vừa xong"
  val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
  return sdf.format(ts.toDate())
}
