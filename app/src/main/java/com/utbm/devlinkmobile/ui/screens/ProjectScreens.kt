package com.utbm.devlinkmobile.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ForwardToInbox
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import com.utbm.devlinkmobile.ui.RatingStars
import com.utbm.devlinkmobile.ui.StarRatingBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.domain.ApplicationDraft
import com.utbm.devlinkmobile.domain.ApplicationStatus
import com.utbm.devlinkmobile.domain.ProjectCardUi
import com.utbm.devlinkmobile.domain.ProjectDraft
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.ReviewDraft
import com.utbm.devlinkmobile.domain.UserRole
import com.utbm.devlinkmobile.ui.ApplicationStatusChip
import com.utbm.devlinkmobile.ui.CameraCapture
import com.utbm.devlinkmobile.ui.ProjectStatusChip
import com.utbm.devlinkmobile.ui.formatCurrency
import com.utbm.devlinkmobile.ui.formatDate
import com.utbm.devlinkmobile.viewmodel.AppViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectFormScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onBack: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var skills by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var deadline by rememberSaveable { mutableStateOf("2026-07-15") }
    var category by rememberSaveable { mutableStateOf("Web Development") }
    val categories = remember { listOf("Web Development", "Mobile Development", "Design", "DevOps") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publish a project") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "Same DevLink workflow, now published directly from Android with local Room persistence.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
            )
            OutlinedTextField(
                value = skills,
                onValueChange = { skills = it },
                label = { Text("Required skills") },
                modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item) },
                    )
                }
            }
            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it },
                label = { Text("Budget") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                value = deadline,
                onValueChange = { deadline = it },
                label = { Text("Deadline (yyyy-MM-dd)") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    viewModel.createProject(
                        clientId = currentUser.id,
                        draft = ProjectDraft(
                            title = title,
                            description = description,
                            category = category,
                            requiredSkills = skills,
                            budget = budget,
                            deadlineLabel = deadline,
                        )
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Publish project")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailScreen(
    currentUser: UserEntity,
    projectId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenWorkspace: (Long) -> Unit,
) {
    val project by viewModel.observeProjectCard(projectId).collectAsStateWithLifecycle(initialValue = null)
    val applications by viewModel.observeApplicationsForProject(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    var showApplySheet by rememberSaveable { mutableStateOf(false) }
    var showReviewSheet by rememberSaveable { mutableStateOf(false) }

    val card = project

    if (showApplySheet && card != null) {
        ApplyBottomSheet(
            onDismiss = { showApplySheet = false },
            onSubmit = { draft ->
                viewModel.submitApplication(currentUser.id, projectId, draft)
                showApplySheet = false
            },
        )
    }

    if (showReviewSheet && card != null) {
        ReviewBottomSheet(
            onDismiss = { showReviewSheet = false },
            onSubmit = { draft ->
                viewModel.submitReview(currentUser.id, projectId, draft)
                showReviewSheet = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { innerPadding ->
        if (card == null) {
            Column(modifier = Modifier.padding(innerPadding).fillMaxSize(), verticalArrangement = Arrangement.Center) {
                Text("Project not found.", modifier = Modifier.padding(16.dp))
            }
            return@Scaffold
        }

        val myApplication = card.applications.firstOrNull { it.developerId == currentUser.id }
        val canOpenWorkspace = when (currentUser.role) {
            UserRole.ADMIN -> true
            UserRole.CLIENT -> card.project.clientId == currentUser.id && card.project.status != ProjectStatus.PENDING
            UserRole.DEVELOPER -> card.project.developerId == currentUser.id && card.project.status == ProjectStatus.IN_PROGRESS
        }
        val alreadyReviewed = card.reviews.any { it.reviewedByUserId == currentUser.id }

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
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(card.project.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProjectStatusChip(card.project.status)
                            if (myApplication != null) {
                                ApplicationStatusChip(myApplication.status)
                            }
                        }
                        Text(card.project.description, style = MaterialTheme.typography.bodyMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = true, onClick = {}, label = { Text(card.project.category) })
                            FilterChip(selected = true, onClick = {}, label = { Text(card.project.requiredSkills) })
                        }
                        Text("Client: ${card.client.name}")
                        card.developer?.let { dev ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Developer: ${dev.name} ")
                                RatingStars(rating = dev.rating)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "(${String.format(Locale.US, "%.1f", dev.rating)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text("Budget: ${formatCurrency(card.project.budget)}")
                        Text("Deadline: ${formatDate(card.project.deadline)}")
                    }
                }
            }
            item {
                ActionBlock(
                    currentUser = currentUser,
                    card = card,
                    myApplicationStatus = myApplication?.status,
                    alreadyReviewed = alreadyReviewed,
                    onApply = { showApplySheet = true },
                    onOpenWorkspace = { onOpenWorkspace(projectId) },
                    onFinishProject = { 
                        viewModel.finishProject(currentUser.id, projectId)
                        showReviewSheet = true
                    },
                    onReview = { showReviewSheet = true },
                    onDeleteProject = {
                        viewModel.deleteProject(currentUser.id, projectId)
                        onBack()
                    },
                )
            }
            if (currentUser.id == card.project.clientId || currentUser.role == UserRole.ADMIN) {
                item {
                    Text("Applications", style = MaterialTheme.typography.titleMedium)
                }
                items(applications) { application ->
                    var isExpanded by remember { mutableStateOf(false) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded }
                            .animateContentSize()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text(application.developer.name, fontWeight = FontWeight.SemiBold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RatingStars(rating = application.developer.rating)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "(${String.format(Locale.US, "%.1f", application.developer.rating)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatCurrency(application.application.bidAmount), color = MaterialTheme.colorScheme.primary)
                                }
                                ApplicationStatusChip(application.application.status)
                            }
                            if (isExpanded) {
                                Text(application.application.proposal, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (application.application.submittedCodeUrl != null) {
                                    Text("Delivery link: ${application.application.submittedCodeUrl}", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(
                                    text = application.application.proposal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (application.application.status == ApplicationStatus.PENDING && currentUser.role != UserRole.ADMIN) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = { viewModel.acceptApplication(currentUser.id, application.application.id) }) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Accept")
                                    }
                                    TextButton(onClick = { viewModel.rejectApplication(currentUser.id, application.application.id) }) {
                                        Text("Reject")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (canOpenWorkspace) {
                item {
                    Button(onClick = { onOpenWorkspace(projectId) }) {
                        Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open workspace")
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionBlock(
    currentUser: UserEntity,
    card: ProjectCardUi,
    myApplicationStatus: ApplicationStatus?,
    alreadyReviewed: Boolean,
    onApply: () -> Unit,
    onOpenWorkspace: () -> Unit,
    onFinishProject: () -> Unit,
    onReview: () -> Unit,
    onDeleteProject: () -> Unit,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (currentUser.role) {
                UserRole.CLIENT -> {
                    if (currentUser.id == card.project.clientId && card.project.status == ProjectStatus.IN_PROGRESS) {
                        Button(onClick = onFinishProject, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Flag, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Mark project as finished")
                        }
                    }
                    if (currentUser.id == card.project.clientId && card.project.status == ProjectStatus.FINISHED && !alreadyReviewed) {
                        Button(onClick = onReview, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Star, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Leave developer review")
                        }
                    }
                }

                UserRole.DEVELOPER -> {
                    when {
                        card.project.status == ProjectStatus.PENDING && myApplicationStatus == null -> {
                            Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.AutoMirrored.Filled.ForwardToInbox, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Apply to this project")
                            }
                        }

                        myApplicationStatus != null -> {
                            Text("Your application is already tracked in the mobile workflow.")
                        }
                    }
                }

                UserRole.ADMIN -> {
                    Button(
                        onClick = onDeleteProject,
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onError)
                        Spacer(Modifier.width(8.dp))
                        Text("Delete Project", color = MaterialTheme.colorScheme.onError)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplyBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (ApplicationDraft) -> Unit,
) {
    var proposal by rememberSaveable { mutableStateOf("") }
    var bid by rememberSaveable { mutableStateOf("") }
    var link by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Submit application", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = proposal, onValueChange = { proposal = it }, label = { Text("Proposal") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
            OutlinedTextField(
                value = bid,
                onValueChange = { bid = it },
                label = { Text("Bid amount") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Delivery link (optional)") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onSubmit(ApplicationDraft(proposal = proposal, bidAmount = bid, submittedCodeUrl = link)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Send application")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (ReviewDraft) -> Unit,
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Developer review", style = MaterialTheme.typography.titleLarge)
            Text("Rating:", style = MaterialTheme.typography.titleMedium)
            StarRatingBar(
                rating = rating,
                onRatingChanged = { rating = it }
            )
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Comment") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            Button(
                onClick = { onSubmit(ReviewDraft(rating = rating, comment = comment)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Submit review")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    currentUser: UserEntity,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onProjectClick: (Long) -> Unit,
) {
    val reviews = if (currentUser.role == UserRole.DEVELOPER) {
        viewModel.observeReviewsForDeveloper(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList()).value
    } else {
        emptyList()
    }

    val clientProjects by if (currentUser.role == UserRole.CLIENT) {
        viewModel.observeClientProjects(currentUser.id).collectAsStateWithLifecycle(initialValue = emptyList())
    } else {
        remember { mutableStateOf(emptyList()) }
    }
    val finishedProjects = clientProjects.filter { it.project.status == ProjectStatus.FINISHED }

    var showCamera by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember(currentUser) { mutableStateOf(currentUser.name) }
    var editHeadline by remember(currentUser) { mutableStateOf(currentUser.headline) }
    var editBio by remember(currentUser) { mutableStateOf(currentUser.bio) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera = true
        }
    }

    if (showCamera) {
        Dialog(
            onDismissRequest = { showCamera = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box {
                    CameraCapture(
                        onImageCaptured = { uri ->
                            viewModel.updateProfilePicture(currentUser.id, uri.toString())
                            showCamera = false
                        },
                        onError = { showCamera = false }
                    )
                    IconButton(
                        onClick = { showCamera = false },
                        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Section Photo de Profil
            Box(contentAlignment = Alignment.BottomEnd) {
                if (currentUser.profilePicturePath != null) {
                    AsyncImage(
                        model = currentUser.profilePicturePath,
                        contentDescription = "Profile picture",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.padding(24.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),
                    colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = "Change photo", modifier = Modifier.size(20.dp))
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                AnimatedContent(targetState = isEditing, label = "profile_edit_transition") { editing ->
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (editing) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editHeadline,
                                onValueChange = { editHeadline = it },
                                label = { Text("Headline") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editBio,
                                onValueChange = { editBio = it },
                                label = { Text("Bio") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { isEditing = false }) {
                                    Text("Cancel")
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(onClick = {
                                    viewModel.updateProfile(currentUser.id, editName, editHeadline, editBio)
                                    isEditing = false
                                }) {
                                    Text("Save")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(currentUser.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    Text(currentUser.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { isEditing = true }) {
                                    Text("Edit Info")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(currentUser.headline, style = MaterialTheme.typography.titleMedium)
                            Text(currentUser.bio, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            if (currentUser.role == UserRole.DEVELOPER) {
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Average rating: ${String.format(Locale.US, "%.1f", currentUser.rating)} / 5",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                RatingStars(rating = currentUser.rating)
                            }
                        }
                    }
                }
            }

            if (currentUser.role == UserRole.CLIENT && finishedProjects.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Archived Projects", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    finishedProjects.forEach { projectCardUi ->
                        com.utbm.devlinkmobile.ui.ProjectCard(project = projectCardUi, onClick = { onProjectClick(projectCardUi.project.id) })
                    }
                }
            }

            if (currentUser.role == UserRole.DEVELOPER && reviews.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Client reviews", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    reviews.forEach { review ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(review.author.name, fontWeight = FontWeight.SemiBold)
                                    Row {
                                        repeat(review.review.rating) {
                                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                Text(review.review.comment, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else if (currentUser.role == UserRole.DEVELOPER) {
                Text("No reviews yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
