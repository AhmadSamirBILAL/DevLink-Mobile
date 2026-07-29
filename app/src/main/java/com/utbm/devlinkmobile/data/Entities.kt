package com.utbm.devlinkmobile.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.utbm.devlinkmobile.domain.ApplicationStatus
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.UserRole
import com.utbm.devlinkmobile.domain.WorkspaceEventType

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
    ],
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: UserRole,
    val headline: String,
    val bio: String,
    val rating: Double = 0.0,
    val profilePicturePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "projects",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["developerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("clientId"),
        Index("developerId"),
        Index("status"),
    ],
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val requiredSkills: String,
    val budget: Double,
    val deadline: Long,
    val status: ProjectStatus,
    val clientId: Long,
    val developerId: Long? = null,
    val isFeatured: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "applications",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["developerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("projectId"),
        Index("developerId"),
        Index(value = ["projectId", "developerId"], unique = true),
    ],
)
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val developerId: Long,
    val proposal: String,
    val bidAmount: Double,
    val status: ApplicationStatus = ApplicationStatus.PENDING,
    val manuallyRejected: Boolean = false,
    val submittedCodeUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long? = null,
)

@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["reviewedByUserId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["reviewedDeveloperId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("projectId"),
        Index("reviewedByUserId"),
        Index("reviewedDeveloperId"),
        Index(value = ["projectId", "reviewedByUserId"], unique = true),
    ],
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val reviewedByUserId: Long,
    val reviewedDeveloperId: Long,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "workspace_events",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["senderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("projectId"),
        Index("senderId"),
    ],
)
data class WorkspaceEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val senderId: Long,
    val type: WorkspaceEventType,
    val content: String,
    val attachmentName: String? = null,
    val attachmentPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
