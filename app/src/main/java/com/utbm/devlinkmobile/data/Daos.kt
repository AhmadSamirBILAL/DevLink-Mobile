package com.utbm.devlinkmobile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: UserEntity): Long

    @Update
    suspend fun update(item: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY isFeatured DESC, createdAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: ProjectEntity): Long

    @Update
    suspend fun update(item: ProjectEntity)

    @Query("SELECT COUNT(*) FROM projects WHERE clientId = :clientId AND status IN ('PENDING', 'IN_PROGRESS')")
    suspend fun countActiveByClient(clientId: Long): Int

    @Query("SELECT COUNT(*) FROM projects WHERE developerId = :developerId AND status = 'IN_PROGRESS'")
    suspend fun countActiveByDeveloper(developerId: Long): Int

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ApplicationDao {
    @Query("SELECT * FROM applications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM applications")
    suspend fun getAll(): List<ApplicationEntity>

    @Query("SELECT * FROM applications WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ApplicationEntity?

    @Query("SELECT * FROM applications WHERE projectId = :projectId AND developerId = :developerId LIMIT 1")
    suspend fun getByProjectAndDeveloper(projectId: Long, developerId: Long): ApplicationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ApplicationEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: ApplicationEntity): Long

    @Update
    suspend fun update(item: ApplicationEntity)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews")
    suspend fun getAll(): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE projectId = :projectId AND reviewedByUserId = :reviewedByUserId LIMIT 1")
    suspend fun getByProjectAndAuthor(projectId: Long, reviewedByUserId: Long): ReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReviewEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: ReviewEntity): Long
}

@Dao
interface WorkspaceEventDao {
    @Query("SELECT * FROM workspace_events WHERE projectId = :projectId ORDER BY createdAt ASC")
    fun observeByProject(projectId: Long): Flow<List<WorkspaceEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WorkspaceEventEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: WorkspaceEventEntity): Long

    @Query("DELETE FROM workspace_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}
