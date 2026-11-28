package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.ChemistryRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ForumScreen
import com.example.ui.screens.PeriodicTableScreen
import com.example.ui.screens.ProgressAndLeaderboardScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.theme.Hoa10Theme
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object AppRoutes {
  const val TOPICS = "topics"
  const val PERIODIC = "periodic_table"
  const val QUIZ = "quiz"
  const val QUIZ_WITH_TOPIC = "quiz?topicId={topicId}"
  const val FORUM = "forum"
  const val PROGRESS = "progress"
  const val TOPIC_DETAIL = "topic_detail/{topicId}"

  fun topicDetail(topicId: String) = "topic_detail/$topicId"
  fun quiz(topicId: String = "all") = "quiz?topicId=$topicId"
}

private data class BottomNavTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      Hoa10Theme {
        AppRoot()
      }
    }
  }
}

@Composable
private fun AppRoot() {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
  } else {
    val uid = user.uid
    key(uid) {
      MainAppShell(
        currentUserId = uid,
        initialDisplayName = user.displayName,
      )
    }
  }
}

@Composable
private fun MainAppShell(
  currentUserId: String,
  initialDisplayName: String?,
) {
  val viewModel: MainViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            MainViewModel(
              repository = ChemistryRepository(db),
              currentUserId = currentUserId,
              initialDisplayName = initialDisplayName,
            )
          }
        },
    )

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.feedbackMessage.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val tabs =
    remember {
      listOf(
        BottomNavTab(
          route = AppRoutes.TOPICS,
          labelRes = R.string.nav_topics,
          selectedIcon = Icons.Filled.MenuBook,
          unselectedIcon = Icons.Outlined.MenuBook,
          testTag = "nav_topics",
        ),
        BottomNavTab(
          route = AppRoutes.PERIODIC,
          labelRes = R.string.nav_periodic,
          selectedIcon = Icons.Filled.GridView,
          unselectedIcon = Icons.Outlined.GridView,
          testTag = "nav_periodic",
        ),
        BottomNavTab(
          route = AppRoutes.QUIZ,
          labelRes = R.string.nav_quiz,
          selectedIcon = Icons.Filled.Quiz,
          unselectedIcon = Icons.Outlined.Quiz,
          testTag = "nav_quiz",
        ),
        BottomNavTab(
          route = AppRoutes.FORUM,
          labelRes = R.string.nav_forum,
          selectedIcon = Icons.Filled.Forum,
          unselectedIcon = Icons.Outlined.Forum,
          testTag = "nav_forum",
        ),
        BottomNavTab(
          route = AppRoutes.PROGRESS,
          labelRes = R.string.nav_progress,
          selectedIcon = Icons.Filled.EmojiEvents,
          unselectedIcon = Icons.Outlined.EmojiEvents,
          testTag = "nav_progress",
        ),
      )
    }

  val showTopLevelNav = currentRoute != AppRoutes.TOPIC_DETAIL

  fun navigateToTab(route: String) {
    val target = if (route == AppRoutes.QUIZ) AppRoutes.quiz("all") else route
    navController.navigate(target) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEach { tab ->
              val isSelected =
                when (tab.route) {
                  AppRoutes.QUIZ -> currentRoute?.startsWith(AppRoutes.QUIZ) == true
                  else -> currentRoute == tab.route
                }
              NavigationBarItem(
                selected = isSelected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(tab.labelRes),
                    maxLines = 1,
                  )
                },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showTopLevelNav && useNavRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEach { tab ->
              val isSelected =
                when (tab.route) {
                  AppRoutes.QUIZ -> currentRoute?.startsWith(AppRoutes.QUIZ) == true
                  else -> currentRoute == tab.route
                }
              NavigationRailItem(
                selected = isSelected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = { Text(stringResource(tab.labelRes)) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = AppRoutes.TOPICS,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(AppRoutes.TOPICS) {
            TopicsScreen(
              viewModel = viewModel,
              onOpenTopic = { topicId ->
                navController.navigate(AppRoutes.topicDetail(topicId))
              },
              onOpenQuiz = { topicId ->
                navController.navigate(AppRoutes.quiz(topicId)) {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                }
              },
            )
          }

          composable(
            route = AppRoutes.TOPIC_DETAIL,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType }),
          ) { entry ->
            val topicId = entry.arguments?.getString("topicId").orEmpty()
            TopicDetailScreen(
              topicId = topicId,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
              onStartTopicQuiz = { id ->
                navController.navigate(AppRoutes.quiz(id)) {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                }
              },
            )
          }

          composable(AppRoutes.PERIODIC) {
            PeriodicTableScreen()
          }

          composable(
            route = AppRoutes.QUIZ_WITH_TOPIC,
            arguments =
              listOf(
                navArgument("topicId") {
                  type = NavType.StringType
                  defaultValue = "all"
                }
              ),
          ) { entry ->
            val topicId = entry.arguments?.getString("topicId")
            QuizScreen(
              initialTopicId = topicId,
              viewModel = viewModel,
            )
          }

          composable(AppRoutes.FORUM) {
            ForumScreen(
              viewModel = viewModel,
              currentUserId = currentUserId,
            )
          }

          composable(AppRoutes.PROGRESS) {
            ProgressAndLeaderboardScreen(
              viewModel = viewModel,
              currentUserId = currentUserId,
            )
          }
        }
      }
    }
  }
}
