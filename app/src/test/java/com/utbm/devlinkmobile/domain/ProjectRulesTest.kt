package com.utbm.devlinkmobile.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectRulesTest {

    @Test
    fun `Client cannot create more than maximum allowed active projects`() {
        val max = ProjectRules.maxActiveProjectsPerClient
        assertFalse("Should be false when at max", ProjectRules.canClientCreateProject(max))
        assertFalse("Should be false when over max", ProjectRules.canClientCreateProject(max + 1))
        assertTrue("Should be true when below max", ProjectRules.canClientCreateProject(max - 1))
    }

    @Test
    fun `Developer can only take one project at a time`() {
        assertFalse("Developer with 1 project cannot take more", ProjectRules.canDeveloperTakeNewWork(activeProjects = 1))
        assertTrue("Developer with 0 projects can take work", ProjectRules.canDeveloperTakeNewWork(activeProjects = 0))
    }

    @Test
    fun `Candidacy rules - prevent applying to own project`() {
        val allowed = ProjectRules.canSubmitApplication(
            isOwnProject = true,
            projectStatus = ProjectStatus.PENDING,
            projectAlreadyAssigned = false,
            developerActiveProjects = 0,
            existingApplication = null,
            manuallyRejected = false
        )
        assertFalse("Client should not apply to their own project", allowed)
    }

    @Test
    fun `Candidacy rules - automatic rejection can be challenged if not manual`() {
        val allowed = ProjectRules.canSubmitApplication(
            isOwnProject = false,
            projectStatus = ProjectStatus.PENDING,
            projectAlreadyAssigned = false,
            developerActiveProjects = 0,
            existingApplication = ApplicationStatus.REJECTED,
            manuallyRejected = false
        )
        assertTrue("Automatic rejection (e.g. project closed then reopened) should allow re-applying", allowed)
    }

    @Test
    fun `Average rating calculation is accurate`() {
        assertEquals(4.0, ProjectRules.averageRating(listOf(5, 3)), 0.001)
        assertEquals(0.0, ProjectRules.averageRating(emptyList()), 0.001)
        assertEquals(4.333, ProjectRules.averageRating(listOf(5, 4, 4)), 0.001)
    }
}
