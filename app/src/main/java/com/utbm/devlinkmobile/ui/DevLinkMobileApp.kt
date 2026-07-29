package com.utbm.devlinkmobile.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.ui.screens.AuthRoute
import com.utbm.devlinkmobile.ui.screens.DeveloperCatalogScreen
import com.utbm.devlinkmobile.ui.screens.HomeRoute
import com.utbm.devlinkmobile.ui.screens.ProfileScreen
import com.utbm.devlinkmobile.ui.screens.ProjectDetailScreen
import com.utbm.devlinkmobile.ui.screens.ProjectFormScreen
import com.utbm.devlinkmobile.ui.screens.WorkspaceScreen
import com.utbm.devlinkmobile.viewmodel.AppViewModel
import com.utbm.devlinkmobile.viewmodel.SessionUiState

private object AppRoute {
    const val home = "home"
    const val catalog = "catalog"
    const val projectForm = "project-form"
    const val profile = "profile"
    const val projectDetailPattern = "project/{projectId}"
    const val workspacePattern = "workspace/{projectId}"

    fun projectDetail(projectId: Long): String = "project/$projectId"
    fun workspace(projectId: Long): String = "workspace/$projectId"
}

@Composable
fun DevLinkMobileApp(viewModel: AppViewModel) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        AnimatedContent(targetState = sessionState, label = "session_state") { state ->
            when (state) {
                SessionUiState.Loading -> LoadingScreen()
                SessionUiState.SignedOut -> AuthRoute(
                    onLogin = viewModel::login,
                    onRegister = viewModel::register,
                )

                is SessionUiState.SignedIn -> SignedInNavigation(
                    currentUser = state.user,
                    viewModel = viewModel,
                )
            }
        }
    }
}

@Composable
private fun SignedInNavigation(
    currentUser: UserEntity,
    viewModel: AppViewModel,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.home,
    ) {
        composable(AppRoute.home) {
            HomeRoute(
                currentUser = currentUser,
                viewModel = viewModel,
                onProjectClick = { navController.navigate(AppRoute.projectDetail(it)) },
                onWorkspaceClick = { navController.navigate(AppRoute.workspace(it)) },
                onCreateProject = { navController.navigate(AppRoute.projectForm) },
                onProfileClick = { navController.navigate(AppRoute.profile) },
                onOpenCatalogue = { navController.navigate(AppRoute.catalog) },
                onLogout = viewModel::logout,
            )
        }

        composable(AppRoute.catalog) {
            DeveloperCatalogScreen(
                currentUser = currentUser,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onProjectClick = { navController.navigate(AppRoute.projectDetail(it)) },
            )
        }

        composable(AppRoute.projectForm) {
            ProjectFormScreen(
                currentUser = currentUser,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.profile) {
            ProfileScreen(
                currentUser = currentUser,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onProjectClick = { navController.navigate(AppRoute.projectDetail(it)) },
            )
        }

        composable(
            route = AppRoute.projectDetailPattern,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType }),
        ) { entry ->
            val projectId = entry.arguments?.getLong("projectId") ?: return@composable
            ProjectDetailScreen(
                currentUser = currentUser,
                projectId = projectId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenWorkspace = { navController.navigate(AppRoute.workspace(it)) },
            )
        }

        composable(
            route = AppRoute.workspacePattern,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType }),
        ) { entry ->
            val projectId = entry.arguments?.getLong("projectId") ?: return@composable
            WorkspaceScreen(
                currentUser = currentUser,
                projectId = projectId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
        Text(
            text = "Loading DevLink Mobile",
            modifier = Modifier.align(Alignment.BottomCenter),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
