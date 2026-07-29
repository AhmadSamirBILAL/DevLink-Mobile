package com.utbm.devlinkmobile.domain

object ProjectRules {
    const val maxActiveProjectsPerClient = 5

    fun canClientCreateProject(activeProjects: Int): Boolean = activeProjects < maxActiveProjectsPerClient

    fun canDeveloperTakeNewWork(activeProjects: Int): Boolean = activeProjects == 0

    fun canSubmitApplication(
        isOwnProject: Boolean,
        projectStatus: ProjectStatus,
        projectAlreadyAssigned: Boolean,
        developerActiveProjects: Int,
        existingApplication: ApplicationStatus?,
        manuallyRejected: Boolean,
    ): Boolean {
        if (isOwnProject) return false
        if (projectStatus != ProjectStatus.PENDING) return false
        if (projectAlreadyAssigned) return false
        if (!canDeveloperTakeNewWork(developerActiveProjects)) return false
        if (existingApplication == null) return true

        return existingApplication == ApplicationStatus.REJECTED && !manuallyRejected
    }

    fun canAcceptApplication(
        projectStatus: ProjectStatus,
        projectAlreadyAssigned: Boolean,
        developerActiveProjects: Int,
        applicationStatus: ApplicationStatus,
    ): Boolean {
        if (projectStatus != ProjectStatus.PENDING) return false
        if (projectAlreadyAssigned) return false
        if (!canDeveloperTakeNewWork(developerActiveProjects)) return false

        return applicationStatus == ApplicationStatus.PENDING
    }

    fun averageRating(ratings: List<Int>): Double {
        if (ratings.isEmpty()) return 0.0

        return ratings.average()
    }
}
