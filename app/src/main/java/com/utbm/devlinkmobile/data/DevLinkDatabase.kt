package com.utbm.devlinkmobile.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        ProjectEntity::class,
        ApplicationEntity::class,
        ReviewEntity::class,
        WorkspaceEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class DevLinkDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun projectDao(): ProjectDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun reviewDao(): ReviewDao
    abstract fun workspaceEventDao(): WorkspaceEventDao

    companion object {
        @Volatile
        private var Instance: DevLinkDatabase? = null

        fun getDatabase(context: Context): DevLinkDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DevLinkDatabase::class.java,
                    "devlink-mobile.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { Instance = it }
            }
        }
    }
}
