package com.utbm.devlinkmobile.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utbm.devlinkmobile.DevLinkApplication
import com.utbm.devlinkmobile.data.DevLinkRepository
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.domain.ApplicationDraft
import com.utbm.devlinkmobile.domain.ApplicationUi
import com.utbm.devlinkmobile.domain.CatalogFilters
import com.utbm.devlinkmobile.domain.DashboardMetrics
import com.utbm.devlinkmobile.domain.ProjectCardUi
import com.utbm.devlinkmobile.domain.ProjectDraft
import com.utbm.devlinkmobile.domain.RegistrationInput
import com.utbm.devlinkmobile.domain.ReviewDraft
import com.utbm.devlinkmobile.domain.ReviewUi
import com.utbm.devlinkmobile.domain.WorkspaceEventUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object SignedOut : SessionUiState
    data class SignedIn(val user: UserEntity) : SessionUiState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DevLinkRepository = (application as DevLinkApplication).repository
    private val _catalogFilters = MutableStateFlow(CatalogFilters())
    private val _snackbarMessages = MutableSharedFlow<String>()

    val catalogFilters: StateFlow<CatalogFilters> = _catalogFilters.asStateFlow()
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    val sessionState: StateFlow<SessionUiState> = repository.observeCurrentUser()
        .map { user ->
            if (user == null) SessionUiState.SignedOut else SessionUiState.SignedIn(user)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionUiState.Loading)

    val dashboardMetrics: StateFlow<DashboardMetrics> = repository.observeDashboardMetrics()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            DashboardMetrics(0, 0, 0, 0),
        )

    fun updateSearchQuery(value: String) {
        _catalogFilters.value = _catalogFilters.value.copy(searchQuery = value)
    }

    fun updateCategory(value: String) {
        _catalogFilters.value = _catalogFilters.value.copy(category = value)
    }

    fun updateMinimumBudget(value: Double?) {
        _catalogFilters.value = _catalogFilters.value.copy(minimumBudget = value)
    }

    fun toggleFeaturedOnly() {
        _catalogFilters.value = _catalogFilters.value.copy(featuredOnly = !_catalogFilters.value.featuredOnly)
    }

    fun observeAllUsers(): Flow<List<UserEntity>> = repository.observeAllUsers()

    fun observeProjectCardList(): Flow<List<ProjectCardUi>> = repository.observeProjectCards()

    fun observeProjectCard(projectId: Long): Flow<ProjectCardUi?> = repository.observeProjectCard(projectId)

    fun observeClientProjects(clientId: Long): Flow<List<ProjectCardUi>> = repository.observeClientProjects(clientId)

    fun observeDeveloperAssignments(developerId: Long): Flow<List<ProjectCardUi>> =
        repository.observeDeveloperAssignments(developerId)

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeOpenCatalogue(developerId: Long): Flow<List<ProjectCardUi>> =
        _catalogFilters.flatMapLatest { filters ->
            repository.observeOpenCatalogue(developerId, filters)
        }

    fun observeApplicationsForProject(projectId: Long): Flow<List<ApplicationUi>> =
        repository.observeApplicationsForProject(projectId)

    fun observeApplicationsForDeveloper(developerId: Long): Flow<List<ApplicationUi>> =
        repository.observeApplicationsForDeveloper(developerId)

    fun observeReviewsForDeveloper(developerId: Long): Flow<List<ReviewUi>> =
        repository.observeReviewsForDeveloper(developerId)

    fun observeWorkspace(projectId: Long): Flow<List<WorkspaceEventUi>> =
        repository.observeWorkspace(projectId)

    fun login(email: String, password: String) {
        launchAndReport(
            successMessage = "Logged in successfully.",
            block = { repository.login(email, password) }
        )
    }

    fun register(input: RegistrationInput) {
        launchAndReport(
            successMessage = "Account created.",
            block = { repository.register(input) }
        )
    }

    fun logout() {
        repository.logout()
    }

    fun updateProfilePicture(userId: Long, path: String) {
        launchAndReport(
            successMessage = "Profile picture updated.",
            block = { repository.updateProfilePicture(userId, path) }
        )
    }

    fun createProject(clientId: Long, draft: ProjectDraft) {
        launchAndReport(
            successMessage = "Project published.",
            block = { repository.createProject(clientId, draft) }
        )
    }

    fun submitApplication(developerId: Long, projectId: Long, draft: ApplicationDraft) {
        launchAndReport(
            successMessage = "Application submitted.",
            block = { repository.submitApplication(developerId, projectId, draft) }
        )
    }

    fun acceptApplication(actorId: Long, applicationId: Long) {
        launchAndReport(
            successMessage = "Application accepted. Workspace is now open.",
            block = { repository.acceptApplication(actorId, applicationId) }
        )
    }

    fun rejectApplication(actorId: Long, applicationId: Long) {
        launchAndReport(
            successMessage = "Application rejected.",
            block = { repository.rejectApplication(actorId, applicationId) }
        )
    }

    fun toggleFeatured(actorId: Long, projectId: Long) {
        launchAndReport(
            successMessage = "Project visibility updated.",
            block = { repository.toggleFeatured(actorId, projectId) }
        )
    }

    fun finishProject(actorId: Long, projectId: Long) {
        launchAndReport(
            successMessage = "Project completed.",
            block = { repository.finishProject(actorId, projectId) }
        )
    }

    fun submitReview(actorId: Long, projectId: Long, draft: ReviewDraft) {
        launchAndReport(
            successMessage = "Review submitted.",
            block = { repository.submitReview(actorId, projectId, draft) }
        )
    }

    fun sendMessage(actorId: Long, projectId: Long, content: String) {
        launchAndReport(
            successMessage = null,
            block = { repository.sendMessage(actorId, projectId, content) }
        )
    }

    fun shareLocation(actorId: Long, projectId: Long, latitude: Double, longitude: Double) {
        launchAndReport(
            successMessage = "Location shared.",
            block = { repository.shareLocation(actorId, projectId, latitude, longitude) }
        )
    }

    fun attachFile(actorId: Long, projectId: Long, uri: Uri) {
        launchAndReport(
            successMessage = "File uploaded to workspace.",
            block = { repository.attachFile(actorId, projectId, uri) }
        )
    }

    fun updateProfile(userId: Long, name: String, headline: String, bio: String) {
        launchAndReport(
            successMessage = "Profile updated.",
            block = { repository.updateProfile(userId, name, headline, bio) }
        )
    }

    fun deleteUser(actorId: Long, targetUserId: Long) {
        launchAndReport(
            successMessage = "User deleted.",
            block = { repository.deleteUser(actorId, targetUserId) }
        )
    }

    fun deleteProject(actorId: Long, projectId: Long) {
        launchAndReport(
            successMessage = "Project deleted.",
            block = { repository.deleteProject(actorId, projectId) }
        )
    }

    fun deleteWorkspaceEvent(actorId: Long, eventId: Long) {
        launchAndReport(
            successMessage = "Message deleted.",
            block = { repository.deleteWorkspaceEvent(actorId, eventId) }
        )
    }

    fun updateUserProfileByAdmin(
        actorId: Long,
        targetUserId: Long,
        name: String,
        headline: String,
        bio: String,
    ) {
        launchAndReport(
            successMessage = "User profile updated by Admin.",
            block = { repository.updateUserProfileByAdmin(actorId, targetUserId, name, headline, bio) }
        )
    }

    private fun launchAndReport(
        successMessage: String?,
        block: suspend () -> Result<*>,
    ) {
        viewModelScope.launch {
            val result = block()
            result.onSuccess {
                if (!successMessage.isNullOrBlank()) {
                    _snackbarMessages.emit(successMessage)
                }
            }.onFailure { throwable ->
                _snackbarMessages.emit(throwable.message ?: "An error occurred.")
            }
        }
    }
}
