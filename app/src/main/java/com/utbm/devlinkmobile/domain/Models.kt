package com.utbm.devlinkmobile.domain

import com.utbm.devlinkmobile.data.ApplicationEntity
import com.utbm.devlinkmobile.data.ProjectEntity
import com.utbm.devlinkmobile.data.ReviewEntity
import com.utbm.devlinkmobile.data.UserEntity
import com.utbm.devlinkmobile.data.WorkspaceEventEntity

enum class UserRole {
    CLIENT,
    DEVELOPER,
    ADMIN,
}

enum class ProjectStatus {
    PENDING,
    IN_PROGRESS,
    FINISHED,
}

enum class ApplicationStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
}

enum class WorkspaceEventType {
    MESSAGE,
    FILE,
    LOCATION,
}

data class CatalogFilters(
    val searchQuery: String = "",
    val category: String = "All",
    val minimumBudget: Double? = null,
    val featuredOnly: Boolean = false,
)

data class RegistrationInput(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val role: UserRole = UserRole.CLIENT,
)

data class ProjectDraft(
    val title: String = "",
    val description: String = "",
    val category: String = "Web Development",
    val requiredSkills: String = "",
    val budget: String = "",
    val deadlineLabel: String = "",
)

data class ApplicationDraft(
    val proposal: String = "",
    val bidAmount: String = "",
    val submittedCodeUrl: String = "",
)

data class ReviewDraft(
    val rating: Int = 5,
    val comment: String = "",
)

data class ProjectCardUi(
    val project: ProjectEntity,
    val client: UserEntity,
    val developer: UserEntity?,
    val applications: List<ApplicationEntity>,
    val reviews: List<ReviewEntity>,
) {
    val pendingApplicationsCount: Int
        get() = applications.count { it.status == ApplicationStatus.PENDING }

    val hasAssignedDeveloper: Boolean
        get() = developer != null
}

data class ApplicationUi(
    val application: ApplicationEntity,
    val developer: UserEntity,
    val project: ProjectEntity,
)

data class ReviewUi(
    val review: ReviewEntity,
    val author: UserEntity,
)

data class WorkspaceEventUi(
    val event: WorkspaceEventEntity,
    val sender: UserEntity,
)

data class DashboardMetrics(
    val totalUsers: Int,
    val pendingProjects: Int,
    val inProgressProjects: Int,
    val finishedProjects: Int,
)

