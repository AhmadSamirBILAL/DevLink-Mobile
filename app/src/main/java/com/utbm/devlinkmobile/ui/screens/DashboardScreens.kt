package com.utbm.devlinkmobile.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utbm.devlinkmobile.R
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.UserRole
import com.utbm.devlinkmobile.ui.MetricCard
import com.utbm.devlinkmobile.ui.ProjectCard
import com.utbm.devlinkmobile.viewmodel.AppViewModel
import java.util.Locale
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun HomeRoute(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onProjectClick: (Long) -> Unit,
    onWorkspaceClick: (Long) -> Unit,
    onCreateProject: () -> Unit,
    onProfileClick: () -> Unit,
    onOpenCatalogue: () -> Unit,
    onLogout: () -> Unit,
) {
    when (currentUser.role) {
        UserRole.CLIENT -> ClientDashboardScreen(
            currentUser = currentUser,
            viewModel = viewModel,
            onProjectClick = onProjectClick,
            onWorkspaceClick = onWorkspaceClick,
            onCreateProject = onCreateProject,
            onProfileClick = onProfileClick,
            onLogout = onLogout,
        )

        UserRole.DEVELOPER -> DeveloperDashboardScreen(
            currentUser = currentUser,
            viewModel = viewModel,
            onProjectClick = onProjectClick,
            onWorkspaceClick = onWorkspaceClick,
            onOpenCatalogue = onOpenCatalogue,
            onProfileClick = onProfileClick,
            onLogout = onLogout,
        )

        UserRole.ADMIN -> AdminDashboardScreen(
            currentUser = currentUser,
            viewModel = viewModel,
            onProjectClick = onProjectClick,
            onProfileClick = onProfileClick,
            onLogout = onLogout,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientDashboardScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onProjectClick: (Long) -> Unit,
    onWorkspaceClick: (Long) -> Unit,
    onCreateProject: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
) {
    val projects by viewModel.observeClientProjects(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val pending = projects.count { it.project.status.name == "PENDING" }
    val inProgress = projects.count { it.project.status.name == "IN_PROGRESS" }
    val finished = projects.count { it.project.status.name == "FINISHED" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Client workspace") },
                actions = {
                    IconButton(onClick = onProfileClick) { Icon(Icons.Default.Person, contentDescription = null) }
                    IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateProject) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                DashboardHero(
                    title = "Publish, arbitrate, deliver",
                    subtitle = "Mobile port of your web workflow: brief, application bidding, then workspace collaboration.",
                    imageRes = R.drawable.devlink_client_delivery,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Pending", pending.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    MetricCard("In progress", inProgress.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    MetricCard("Finished", finished.toString(), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }
            val activeProjects = projects.filter { it.project.status != ProjectStatus.FINISHED }
            if (activeProjects.isNotEmpty()) {
                items(activeProjects) { project ->
                    ProjectCard(project = project, onClick = { onProjectClick(project.project.id) })
                }
            } else {
                item { EmptyState("No active project yet. Publish your first brief from the + button.") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeveloperDashboardScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onProjectClick: (Long) -> Unit,
    onWorkspaceClick: (Long) -> Unit,
    onOpenCatalogue: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
) {
    val assignments by viewModel.observeDeveloperAssignments(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val applications by viewModel.observeApplicationsForDeveloper(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer workspace") },
                actions = {
                    IconButton(onClick = onProfileClick) { Icon(Icons.Default.Person, contentDescription = null) }
                    IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenCatalogue) {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                DashboardHero(
                    title = "Explore, apply, ship",
                    subtitle = "Catalogue, application, deliverables and shared GPS position from the Android workspace.",
                    imageRes = R.drawable.devlink_developer_discovery,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Assignments", assignments.size.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    MetricCard("Applications", applications.size.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    MetricCard("Rating", String.format(Locale.US, "%.1f", currentUser.rating), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }
            item {
                Button(onClick = onOpenCatalogue) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open project catalogue")
                }
            }
            if (assignments.isNotEmpty()) {
                items(assignments) { project ->
                    ProjectCard(project = project, onClick = { onProjectClick(project.project.id) })
                }
            } else {
                item { EmptyState("No active assignment. Open the catalogue to apply.") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDashboardScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onProjectClick: (Long) -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
) {
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val users by viewModel.observeAllUsers().collectAsStateWithLifecycle(initialValue = emptyList())
    val projects by viewModel.observeProjectCardList().collectAsStateWithLifecycle(initialValue = emptyList())

    var userToEdit by remember { mutableStateOf<UserEntity?>(null) }
    var userToDelete by remember { mutableStateOf<UserEntity?>(null) }

    userToEdit?.let { user ->
        EditUserDialog(
            user = user,
            onDismiss = { userToEdit = null },
            onSave = { name, headline, bio ->
                viewModel.updateUserProfileByAdmin(
                    actorId = currentUser.id,
                    targetUserId = user.id,
                    name = name,
                    headline = headline,
                    bio = bio
                )
                userToEdit = null
            }
        )
    }

    userToDelete?.let { user ->
        ConfirmDeleteDialog(
            title = "Delete user",
            message = "Are you sure you want to delete ${user.name}? This action cannot be undone.",
            onDismiss = { userToDelete = null },
            onConfirm = {
                viewModel.deleteUser(actorId = currentUser.id, targetUserId = user.id)
                userToDelete = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin oversight") },
                actions = {
                    IconButton(onClick = onProfileClick) { Icon(Icons.Default.Person, contentDescription = null) }
                    IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DashboardHero(
                title = "Moderate the platform",
                subtitle = "Users, featured projects, and overall pipeline health in one Android dashboard.",
                imageRes = R.drawable.devlink_admin_oversight,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Users", metrics.totalUsers.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricCard("Pending", metrics.pendingProjects.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                MetricCard("Finished", metrics.finishedProjects.toString(), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups2, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("User Management", style = MaterialTheme.typography.titleMedium)
                    }

                    val sortedUsers = users.sortedWith(compareBy<UserEntity> { it.role }.thenBy { it.name })
                    sortedUsers.forEach { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            text = user.role.name.lowercase(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }

                                if (user.headline.isNotBlank()) {
                                    Text(user.headline, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                }

                                if (user.bio.isNotBlank()) {
                                    Text(user.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                if (user.id != currentUser.id) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { userToEdit = user }) {
                                            Text("Edit Profile")
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        TextButton(
                                            onClick = { userToDelete = user },
                                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Delete User")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Flag, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Project moderation", style = MaterialTheme.typography.titleMedium)
                    }
                    projects.forEach { project ->
                        ProjectCard(project = project, onClick = { onProjectClick(project.project.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EditUserDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(user.name) }
    var headline by remember { mutableStateOf(user.headline) }
    var bio by remember { mutableStateOf(user.bio) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit User Profile", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(name, headline, bio) }) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(message, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.onError)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DeveloperCatalogScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onProjectClick: (Long) -> Unit,
) {
    val filters by viewModel.catalogFilters.collectAsStateWithLifecycle()
    val projects by viewModel.observeOpenCatalogue(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val categories = remember { listOf("All", "Web Development", "Mobile Development", "Design", "DevOps") }
    var minBudgetText by rememberSaveable { mutableStateOf(filters.minimumBudget?.toInt()?.toString().orEmpty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Opportunity catalogue") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = filters.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search by title, client, or skills") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    )
                    OutlinedTextField(
                        value = minBudgetText,
                        onValueChange = {
                            minBudgetText = it.filter(Char::isDigit)
                            viewModel.updateMinimumBudget(minBudgetText.toDoubleOrNull())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Minimum budget") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { category ->
                            FilterChip(
                                selected = filters.category == category,
                                onClick = { viewModel.updateCategory(category) },
                                label = { Text(category) },
                            )
                        }
                    }
                }
            }
            if (projects.isNotEmpty()) {
                items(projects) { project ->
                    ProjectCard(project = project, onClick = { onProjectClick(project.project.id) })
                }
            } else {
                item { EmptyState("No project matches the current filters.") }
            }
        }
    }
}

@Composable
private fun DashboardHero(
    title: String,
    subtitle: String,
    imageRes: Int,
) {
    Card {
        Column {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
