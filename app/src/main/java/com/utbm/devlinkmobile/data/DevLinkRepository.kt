package com.utbm.devlinkmobile.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.utbm.devlinkmobile.domain.ApplicationDraft
import com.utbm.devlinkmobile.domain.ApplicationStatus
import com.utbm.devlinkmobile.domain.ApplicationUi
import com.utbm.devlinkmobile.domain.CatalogFilters
import com.utbm.devlinkmobile.domain.DashboardMetrics
import com.utbm.devlinkmobile.domain.ProjectCardUi
import com.utbm.devlinkmobile.domain.ProjectDraft
import com.utbm.devlinkmobile.domain.ProjectRules
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.RegistrationInput
import com.utbm.devlinkmobile.domain.ReviewDraft
import com.utbm.devlinkmobile.domain.ReviewUi
import com.utbm.devlinkmobile.domain.UserRole
import com.utbm.devlinkmobile.domain.WorkspaceEventType
import com.utbm.devlinkmobile.domain.WorkspaceEventUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale

class DevLinkRepository(
    private val context: Context,
    private val database: DevLinkDatabase,
    private val sessionStore: SessionStore,
) {
    private val userDao = database.userDao()
    private val projectDao = database.projectDao()
    private val applicationDao = database.applicationDao()
    private val reviewDao = database.reviewDao()
    private val workspaceEventDao = database.workspaceEventDao()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUser(): Flow<UserEntity?> {
        return sessionStore.currentUserId.flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                userDao.observeById(userId)
            }
        }
    }

    fun observeDashboardMetrics(): Flow<DashboardMetrics> {
        return combine(userDao.observeAll(), projectDao.observeAll()) { users, projects ->
            DashboardMetrics(
                totalUsers = users.size,
                pendingProjects = projects.count { it.status == ProjectStatus.PENDING },
                inProgressProjects = projects.count { it.status == ProjectStatus.IN_PROGRESS },
                finishedProjects = projects.count { it.status == ProjectStatus.FINISHED },
            )
        }
    }

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAll()

    fun observeProjectCards(): Flow<List<ProjectCardUi>> {
        return combine(
            projectDao.observeAll(),
            userDao.observeAll(),
            applicationDao.observeAll(),
            reviewDao.observeAll(),
        ) { projects, users, applications, reviews ->
            val usersById = users.associateBy(UserEntity::id)

            projects.mapNotNull { project ->
                val client = usersById[project.clientId] ?: return@mapNotNull null
                ProjectCardUi(
                    project = project,
                    client = client,
                    developer = project.developerId?.let(usersById::get),
                    applications = applications.filter { it.projectId == project.id },
                    reviews = reviews.filter { it.projectId == project.id },
                )
            }.sortedWith(
                compareByDescending<ProjectCardUi> { it.project.isFeatured }
                    .thenByDescending { it.project.createdAt }
            )
        }
    }

    fun observeProjectCard(projectId: Long): Flow<ProjectCardUi?> {
        return observeProjectCards().combine(userDao.observeAll()) { projects, _ ->
            projects.firstOrNull { it.project.id == projectId }
        }
    }

    fun observeClientProjects(clientId: Long): Flow<List<ProjectCardUi>> {
        return observeProjectCards().combine(userDao.observeAll()) { projects, _ ->
            projects.filter { it.project.clientId == clientId }
        }
    }

    fun observeDeveloperAssignments(developerId: Long): Flow<List<ProjectCardUi>> {
        return observeProjectCards().combine(userDao.observeAll()) { projects, _ ->
            projects.filter { it.project.developerId == developerId && it.project.status == ProjectStatus.IN_PROGRESS }
        }
    }

    fun observeOpenCatalogue(developerId: Long, filters: CatalogFilters): Flow<List<ProjectCardUi>> {
        return observeProjectCards().combine(userDao.observeAll()) { projects, _ ->
            projects.filter { card ->
                card.project.status == ProjectStatus.PENDING &&
                    card.project.developerId == null &&
                    card.project.clientId != developerId
            }.filter { card ->
                val query = filters.searchQuery.trim().lowercase(Locale.getDefault())
                val searchMatches = query.isBlank() ||
                    card.project.title.lowercase(Locale.getDefault()).contains(query) ||
                    card.project.description.lowercase(Locale.getDefault()).contains(query) ||
                    card.project.requiredSkills.lowercase(Locale.getDefault()).contains(query) ||
                    card.client.name.lowercase(Locale.getDefault()).contains(query)

                val categoryMatches = filters.category == "All" || card.project.category == filters.category
                val budgetMatches = filters.minimumBudget == null || card.project.budget >= filters.minimumBudget
                val featuredMatches = !filters.featuredOnly || card.project.isFeatured

                searchMatches && categoryMatches && budgetMatches && featuredMatches
            }
        }
    }

    fun observeApplicationsForProject(projectId: Long): Flow<List<ApplicationUi>> {
        return combine(
            applicationDao.observeAll(),
            userDao.observeAll(),
            projectDao.observeAll(),
        ) { applications, users, projects ->
            val developersById = users.associateBy(UserEntity::id)
            val projectsById = projects.associateBy(ProjectEntity::id)

            applications.filter { it.projectId == projectId }
                .mapNotNull { application ->
                    val developer = developersById[application.developerId] ?: return@mapNotNull null
                    val project = projectsById[application.projectId] ?: return@mapNotNull null
                    ApplicationUi(application, developer, project)
                }
                .sortedWith(
                    compareBy<ApplicationUi> {
                        when (it.application.status) {
                            ApplicationStatus.ACCEPTED -> 0
                            ApplicationStatus.PENDING -> 1
                            ApplicationStatus.REJECTED -> 2
                        }
                    }.thenByDescending { it.application.createdAt }
                )
        }
    }

    fun observeApplicationsForDeveloper(developerId: Long): Flow<List<ApplicationUi>> {
        return combine(
            applicationDao.observeAll(),
            userDao.observeAll(),
            projectDao.observeAll(),
        ) { applications, users, projects ->
            val developersById = users.associateBy(UserEntity::id)
            val projectsById = projects.associateBy(ProjectEntity::id)
            val developer = developersById[developerId]

            applications.filter { it.developerId == developerId }
                .mapNotNull { application ->
                    val project = projectsById[application.projectId] ?: return@mapNotNull null
                    val user = developer ?: return@mapNotNull null
                    ApplicationUi(application, user, project)
                }
                .sortedByDescending { it.application.createdAt }
        }
    }

    fun observeReviewsForDeveloper(developerId: Long): Flow<List<ReviewUi>> {
        return combine(reviewDao.observeAll(), userDao.observeAll()) { reviews, users ->
            val usersById = users.associateBy(UserEntity::id)
            reviews.filter { it.reviewedDeveloperId == developerId }
                .mapNotNull { review ->
                    val author = usersById[review.reviewedByUserId] ?: return@mapNotNull null
                    ReviewUi(review, author)
                }
                .sortedByDescending { it.review.createdAt }
        }
    }

    fun observeWorkspace(projectId: Long): Flow<List<WorkspaceEventUi>> {
        return combine(workspaceEventDao.observeByProject(projectId), userDao.observeAll()) { events, users ->
            val usersById = users.associateBy(UserEntity::id)
            events.mapNotNull { event ->
                val sender = usersById[event.senderId] ?: return@mapNotNull null
                WorkspaceEventUi(event, sender)
            }
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> = runCatching {
        val user = userDao.getByEmail(email.trim().lowercase(Locale.getDefault()))
            ?: error("Account not found.")

        check(user.passwordHash == password.sha256()) { "Invalid password." }
        sessionStore.setCurrentUserId(user.id)
        user
    }

    suspend fun register(input: RegistrationInput): Result<UserEntity> = runCatching {
        require(input.name.isNotBlank()) { "Name is required." }
        require(input.email.isNotBlank()) { "Email is required." }
        require(input.password.length >= 8) { "Password must be at least 8 characters." }

        val normalizedEmail = input.email.trim().lowercase(Locale.getDefault())
        check(userDao.getByEmail(normalizedEmail) == null) { "An account already exists with this email." }

        val createdId = userDao.insert(
            UserEntity(
                name = input.name.trim(),
                email = normalizedEmail,
                passwordHash = input.password.sha256(),
                role = input.role,
                headline = when (input.role) {
                    UserRole.CLIENT -> "Client product owner"
                    UserRole.DEVELOPER -> "Developer available for delivery"
                    UserRole.ADMIN -> "Platform supervisor"
                },
                bio = when (input.role) {
                    UserRole.CLIENT -> "Publishes projects, reviews proposals, and drives delivery."
                    UserRole.DEVELOPER -> "Explores the catalogue, applies to projects, and collaborates in workspaces."
                    UserRole.ADMIN -> "Oversees users, projects, and platform quality."
                },
            )
        )

        val user = userDao.getById(createdId) ?: error("Account created but not found.")
        sessionStore.setCurrentUserId(createdId)
        user
    }

    fun logout() {
        sessionStore.setCurrentUserId(null)
    }

    suspend fun updateProfilePicture(userId: Long, path: String): Result<Unit> = runCatching {
        val user = userDao.getById(userId) ?: error("User not found.")
        userDao.update(user.copy(profilePicturePath = path))
    }

    suspend fun createProject(clientId: Long, draft: ProjectDraft): Result<Long> = runCatching {
        val client = userDao.getById(clientId) ?: error("Client not found.")
        check(client.role == UserRole.CLIENT) { "Only clients can publish projects." }
        check(ProjectRules.canClientCreateProject(projectDao.countActiveByClient(clientId))) {
            "A client can only have up to ${ProjectRules.maxActiveProjectsPerClient} active projects."
        }

        val budget = draft.budget.trim().replace(',', '.').toDoubleOrNull()
            ?: error("Budget must be a valid number.")
        require(budget > 0) { "Budget must be greater than zero." }

        val deadline = parseDeadline(draft.deadlineLabel)

        projectDao.insert(
            ProjectEntity(
                title = draft.title.trim(),
                description = draft.description.trim(),
                category = draft.category,
                requiredSkills = draft.requiredSkills.trim(),
                budget = budget,
                deadline = deadline,
                status = ProjectStatus.PENDING,
                clientId = clientId,
                isFeatured = budget >= 4000.0,
            )
        )
    }

    suspend fun submitApplication(
        developerId: Long,
        projectId: Long,
        draft: ApplicationDraft,
    ): Result<Unit> = runCatching {
        val developer = userDao.getById(developerId) ?: error("Developer not found.")
        val project = projectDao.getById(projectId) ?: error("Project not found.")
        val existingApplication = applicationDao.getByProjectAndDeveloper(projectId, developerId)
        val activeProjects = projectDao.countActiveByDeveloper(developerId)

        check(developer.role == UserRole.DEVELOPER) { "Only developers can apply." }
        check(
            ProjectRules.canSubmitApplication(
                isOwnProject = project.clientId == developerId,
                projectStatus = project.status,
                projectAlreadyAssigned = project.developerId != null,
                developerActiveProjects = activeProjects,
                existingApplication = existingApplication?.status,
                manuallyRejected = existingApplication?.manuallyRejected ?: false,
            )
        ) {
            when {
                project.clientId == developerId -> "You cannot apply to your own project."
                project.status != ProjectStatus.PENDING -> "This project is no longer open."
                project.developerId != null -> "This project already has an assigned developer."
                activeProjects > 0 -> "You already have an active project."
                existingApplication != null -> "You have already applied to this project."
                else -> "Application not possible."
            }
        }

        val bidAmount = draft.bidAmount.trim().replace(',', '.').toDoubleOrNull()
            ?: error("Bid amount is invalid.")

        if (existingApplication != null) {
            applicationDao.update(
                existingApplication.copy(
                    proposal = draft.proposal.trim(),
                    bidAmount = bidAmount,
                    status = ApplicationStatus.PENDING,
                    manuallyRejected = false,
                    submittedCodeUrl = draft.submittedCodeUrl.ifBlank { null },
                    updatedAt = System.currentTimeMillis(),
                    createdAt = System.currentTimeMillis(),
                )
            )
        } else {
            applicationDao.insert(
                ApplicationEntity(
                    projectId = projectId,
                    developerId = developerId,
                    proposal = draft.proposal.trim(),
                    bidAmount = bidAmount,
                    submittedCodeUrl = draft.submittedCodeUrl.ifBlank { null },
                )
            )
        }
    }

    suspend fun acceptApplication(actorId: Long, applicationId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        val application = applicationDao.getById(applicationId) ?: error("Application not found.")
        val project = projectDao.getById(application.projectId) ?: error("Project not found.")
        val developer = userDao.getById(application.developerId) ?: error("Developer not found.")

        check(actor.role == UserRole.ADMIN || project.clientId == actorId) { "Unauthorized action." }
        check(
            ProjectRules.canAcceptApplication(
                projectStatus = project.status,
                projectAlreadyAssigned = project.developerId != null,
                developerActiveProjects = projectDao.countActiveByDeveloper(developer.id),
                applicationStatus = application.status,
            )
        ) {
            "The application cannot be accepted in its current state."
        }

        val allApplications = applicationDao.getAll()
        allApplications.filter { it.projectId == project.id && it.id != application.id && it.status == ApplicationStatus.PENDING }
            .forEach { other ->
                applicationDao.update(
                    other.copy(
                        status = ApplicationStatus.REJECTED,
                        manuallyRejected = false,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }

        allApplications.filter {
            it.developerId == developer.id && it.id != application.id && it.status == ApplicationStatus.PENDING
        }.forEach { other ->
            applicationDao.update(
                other.copy(
                    status = ApplicationStatus.REJECTED,
                    manuallyRejected = false,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }

        applicationDao.update(application.copy(status = ApplicationStatus.ACCEPTED, updatedAt = System.currentTimeMillis()))
        projectDao.update(
            project.copy(
                status = ProjectStatus.IN_PROGRESS,
                developerId = developer.id,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun rejectApplication(actorId: Long, applicationId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        val application = applicationDao.getById(applicationId) ?: error("Application not found.")
        val project = projectDao.getById(application.projectId) ?: error("Project not found.")

        check(actor.role == UserRole.ADMIN || project.clientId == actorId) { "Unauthorized action." }
        applicationDao.update(
            application.copy(
                status = ApplicationStatus.REJECTED,
                manuallyRejected = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleFeatured(actorId: Long, projectId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        check(actor.role == UserRole.ADMIN) { "Action reserved for administrators." }
        val project = projectDao.getById(projectId) ?: error("Project not found.")
        projectDao.update(project.copy(isFeatured = !project.isFeatured, updatedAt = System.currentTimeMillis()))
    }

    suspend fun finishProject(actorId: Long, projectId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        val project = projectDao.getById(projectId) ?: error("Project not found.")
        check(actor.role == UserRole.ADMIN || project.clientId == actorId) { "Unauthorized action." }
        check(project.status == ProjectStatus.IN_PROGRESS) { "Project is not in progress." }

        projectDao.update(project.copy(status = ProjectStatus.FINISHED, updatedAt = System.currentTimeMillis()))
    }

    suspend fun submitReview(actorId: Long, projectId: Long, draft: ReviewDraft): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        val project = projectDao.getById(projectId) ?: error("Project not found.")
        val developerId = project.developerId ?: error("No developer assigned to this project.")

        check(project.clientId == actorId) { "Only the client can leave a review." }
        check(project.status == ProjectStatus.FINISHED) { "The project must be finished." }
        check(reviewDao.getByProjectAndAuthor(projectId, actorId) == null) { "Review already submitted for this project." }

        val rating = draft.rating.coerceIn(1, 5)
        reviewDao.insert(
            ReviewEntity(
                projectId = projectId,
                reviewedByUserId = actorId,
                reviewedDeveloperId = developerId,
                rating = rating,
                comment = draft.comment.trim(),
            )
        )

        // Update developer average rating
        val devReviews = reviewDao.getAll().filter { it.reviewedDeveloperId == developerId }
        val avgRating = devReviews.map { it.rating }.average()
        val developer = userDao.getById(developerId)!!
        userDao.update(developer.copy(rating = avgRating))
    }

    suspend fun sendMessage(actorId: Long, projectId: Long, content: String): Result<Unit> = runCatching {
        if (content.isBlank()) return@runCatching
        workspaceEventDao.insert(
            WorkspaceEventEntity(
                projectId = projectId,
                senderId = actorId,
                type = WorkspaceEventType.MESSAGE,
                content = content,
            )
        )
    }

    suspend fun shareLocation(actorId: Long, projectId: Long, latitude: Double, longitude: Double): Result<Unit> =
        runCatching {
            workspaceEventDao.insert(
                WorkspaceEventEntity(
                    projectId = projectId,
                    senderId = actorId,
                    type = WorkspaceEventType.LOCATION,
                    content = "Shared location",
                    latitude = latitude,
                    longitude = longitude,
                )
            )
        }

    suspend fun attachFile(actorId: Long, projectId: Long, uri: Uri): Result<Unit> = runCatching {
        val doc = DocumentFile.fromSingleUri(context, uri) ?: error("Invalid file.")
        val fileName = doc.name ?: "attachment"

        workspaceEventDao.insert(
            WorkspaceEventEntity(
                projectId = projectId,
                senderId = actorId,
                type = WorkspaceEventType.FILE,
                content = "Attached file: $fileName",
                attachmentName = fileName,
                attachmentPath = uri.toString(),
            )
        )
    }

    suspend fun updateProfile(userId: Long, name: String, headline: String, bio: String): Result<Unit> = runCatching {
        require(name.isNotBlank()) { "Name is required." }
        val user = userDao.getById(userId) ?: error("User not found.")
        userDao.update(user.copy(name = name.trim(), headline = headline.trim(), bio = bio.trim()))
    }

    suspend fun deleteUser(actorId: Long, targetUserId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        check(actor.role == UserRole.ADMIN) { "Only admins can delete users." }
        check(actor.id != targetUserId) { "You cannot delete yourself." }
        userDao.deleteById(targetUserId)
    }

    suspend fun deleteProject(actorId: Long, projectId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        check(actor.role == UserRole.ADMIN) { "Only admins can delete projects." }
        projectDao.deleteById(projectId)
    }

    suspend fun deleteWorkspaceEvent(actorId: Long, eventId: Long): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        check(actor.role == UserRole.ADMIN) { "Only admins can delete workspace events." }
        workspaceEventDao.deleteById(eventId)
    }

    suspend fun updateUserProfileByAdmin(
        actorId: Long,
        targetUserId: Long,
        name: String,
        headline: String,
        bio: String,
    ): Result<Unit> = runCatching {
        val actor = userDao.getById(actorId) ?: error("User not found.")
        check(actor.role == UserRole.ADMIN) { "Only admins can edit user profiles." }
        require(name.isNotBlank()) { "Name is required." }
        val targetUser = userDao.getById(targetUserId) ?: error("Target user not found.")
        userDao.update(targetUser.copy(name = name.trim(), headline = headline.trim(), bio = bio.trim()))
    }

    suspend fun seedDemoDataIfNeeded() {
        if (userDao.getByEmail("admin@example.com") != null) return

        val demoPasswordHash = "password123".sha256()

        val adminId = userDao.insert(
            UserEntity(
                name = "Admin Root",
                email = "admin@example.com",
                passwordHash = demoPasswordHash,
                role = UserRole.ADMIN,
                headline = "Platform Administrator",
                bio = "Overseeing the DevLink ecosystem."
            )
        )

        val clientId1 = userDao.insert(
            UserEntity(
                name = "Jean Dupont",
                email = "client1@example.com",
                passwordHash = demoPasswordHash,
                role = UserRole.CLIENT,
                headline = "CTO at TechStart",
                bio = "Looking for talented developers for ambitious projects."
            )
        )

        val devId1 = userDao.insert(
            UserEntity(
                name = "Alice Martin",
                email = "dev1@example.com",
                passwordHash = demoPasswordHash,
                role = UserRole.DEVELOPER,
                headline = "Fullstack Kotlin Developer",
                bio = "Passionate about clean code and Android development.",
                rating = 5.0
            )
        )

        val projectId1 = projectDao.insert(
            ProjectEntity(
                title = "E-commerce Mobile App",
                description = "Develop a modern e-commerce application using Jetpack Compose.",
                category = "Mobile Development",
                requiredSkills = "Kotlin, Compose, Room",
                budget = 5000.0,
                deadline = System.currentTimeMillis() + 2592000000L,
                status = ProjectStatus.PENDING,
                clientId = clientId1,
                isFeatured = true
            )
        )

        val projectId2 = projectDao.insert(
            ProjectEntity(
                title = "Personal Portfolio",
                description = "Create a minimalist portfolio for a designer.",
                category = "Web Development",
                requiredSkills = "React, Tailwind",
                budget = 1200.0,
                deadline = System.currentTimeMillis() + 1296000000L,
                status = ProjectStatus.IN_PROGRESS,
                clientId = clientId1,
                developerId = devId1
            )
        )

        applicationDao.insert(
            ApplicationEntity(
                projectId = projectId1,
                developerId = devId1,
                proposal = "I have extensive experience with Compose and I'd love to help.",
                bidAmount = 4800.0,
                status = ApplicationStatus.PENDING
            )
        )

        reviewDao.insert(
            ReviewEntity(
                projectId = projectId2,
                reviewedByUserId = clientId1,
                reviewedDeveloperId = devId1,
                rating = 5,
                comment = "Excellent work on the portfolio!",
            )
        )
    }

    private fun String.sha256(): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(this.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private fun parseDeadline(label: String): Long {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(label)?.time ?: (System.currentTimeMillis() + 604800000L)
        } catch (e: Exception) {
            System.currentTimeMillis() + 604800000L
        }
    }
}
