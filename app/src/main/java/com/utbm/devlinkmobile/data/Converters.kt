package com.utbm.devlinkmobile.data

import androidx.room.TypeConverter
import com.utbm.devlinkmobile.domain.ApplicationStatus
import com.utbm.devlinkmobile.domain.ProjectStatus
import com.utbm.devlinkmobile.domain.UserRole
import com.utbm.devlinkmobile.domain.WorkspaceEventType

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromProjectStatus(value: ProjectStatus): String = value.name

    @TypeConverter
    fun toProjectStatus(value: String): ProjectStatus = ProjectStatus.valueOf(value)

    @TypeConverter
    fun fromApplicationStatus(value: ApplicationStatus): String = value.name

    @TypeConverter
    fun toApplicationStatus(value: String): ApplicationStatus = ApplicationStatus.valueOf(value)

    @TypeConverter
    fun fromWorkspaceEventType(value: WorkspaceEventType): String = value.name

    @TypeConverter
    fun toWorkspaceEventType(value: String): WorkspaceEventType = WorkspaceEventType.valueOf(value)
}

