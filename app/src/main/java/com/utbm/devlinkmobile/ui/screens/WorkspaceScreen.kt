package com.utbm.devlinkmobile.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.device.LocationGateway
import com.utbm.devlinkmobile.domain.WorkspaceEventType
import com.utbm.devlinkmobile.domain.WorkspaceEventUi
import com.utbm.devlinkmobile.ui.formatDate
import com.utbm.devlinkmobile.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.material3.Button
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.UserRole
import androidx.compose.material.icons.filled.Delete

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkspaceScreen(
    currentUser: UserEntity,
    projectId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit,
) {
    val events by viewModel.observeWorkspace(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationGateway = remember { LocationGateway(context) }
    var messageText by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    val documentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            viewModel.attachFile(currentUser.id, projectId, uri)
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            scope.launch {
                locationGateway.captureCurrentLocation()
                    .onSuccess { (latitude, longitude) ->
                        viewModel.shareLocation(currentUser.id, projectId, latitude, longitude)
                    }
                    .onFailure {
                        viewModel.sendMessage(currentUser.id, projectId, "Location capture failed: ${it.message}")
                    }
            }
        } else {
            viewModel.sendMessage(currentUser.id, projectId, "Location permission was denied on this device.")
        }
    }

    val filteredEvents = events.filter { event ->
        when (selectedFilter) {
            "Messages" -> event.event.type == WorkspaceEventType.MESSAGE
            "Files" -> event.event.type == WorkspaceEventType.FILE
            "Pins" -> event.event.type == WorkspaceEventType.LOCATION
            else -> true
        }
    }

    val projectCardUi by viewModel.observeProjectCard(projectId).collectAsStateWithLifecycle(initialValue = null)
    
    val hasAccess = remember(projectCardUi, currentUser) {
        val card = projectCardUi ?: return@remember true
        when (currentUser.role) {
            UserRole.ADMIN -> true
            UserRole.CLIENT -> card.project.clientId == currentUser.id
            UserRole.DEVELOPER -> card.project.developerId == currentUser.id && card.project.status == ProjectStatus.IN_PROGRESS
        }
    }

    if (projectCardUi != null && !hasAccess) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Access Denied") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        }
                    },
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "This workspace is closed because the project is completed, or you are not authorized to view it.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Private workspace") },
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
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All", "Messages", "Files", "Pins").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredEvents) { event ->
                    WorkspaceEventCard(
                        event = event,
                        currentUserRole = currentUser.role,
                        onDeleteClick = { viewModel.deleteWorkspaceEvent(currentUser.id, event.event.id) }
                    )
                }
            }
            if (currentUser.role != UserRole.ADMIN) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Message") },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { documentLauncher.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                    }
                    IconButton(onClick = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }) {
                        Icon(Icons.Default.MyLocation, contentDescription = null)
                    }
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                viewModel.sendMessage(currentUser.id, projectId, messageText)
                                messageText = ""
                            }
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceEventCard(
    event: WorkspaceEventUi,
    currentUserRole: UserRole,
    onDeleteClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(event.sender.name, fontWeight = FontWeight.SemiBold)
                    Text(event.sender.role.name.lowercase(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatDate(event.event.createdAt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (currentUserRole == UserRole.ADMIN) {
                        IconButton(onClick = onDeleteClick) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            when (event.event.type) {
                WorkspaceEventType.MESSAGE -> {
                    Text(event.event.content)
                }

                WorkspaceEventType.FILE -> {
                    Text(event.event.attachmentName ?: "Attachment", fontWeight = FontWeight.Medium)
                    Text(event.event.content, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (event.event.attachmentPath != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(event.event.attachmentPath, style = MaterialTheme.typography.bodySmall)
                    }
                }

                WorkspaceEventType.LOCATION -> {
                    Text(event.event.content)
                    Text(
                        "Lat ${event.event.latitude ?: 0.0}, Lng ${event.event.longitude ?: 0.0}",
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
