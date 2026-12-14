package com.apep.todone.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** The app's Room database. */
@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class ToDoneDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        private const val NAME = "todone.db"

        /** Opens the on-disk database. */
        fun create(context: Context): ToDoneDatabase =
            Room.databaseBuilder(context.applicationContext, ToDoneDatabase::class.java, NAME).build()
    }
}
