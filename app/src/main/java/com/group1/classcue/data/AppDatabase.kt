package com.group1.classcue.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The Room database. It is a SQLite file stored inside the app, so schedules
 * stay saved after the app is closed or the phone restarts.
 */
@Database(
    entities = [SubjectEntity::class, ScheduleEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun classDao(): ClassDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        /** One shared database for the whole app (singleton). */
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "classcue.db",
                ).build().also { instance = it }
            }
    }
}
