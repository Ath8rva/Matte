package com.matte.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CustomCommand::class, CommandHistoryEntry::class],
    version = 1,
    exportSchema = false,
)
abstract class MatteDatabase : RoomDatabase() {
    abstract fun customCommandDao(): CustomCommandDao
    abstract fun commandHistoryDao(): CommandHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: MatteDatabase? = null

        fun getInstance(context: Context): MatteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MatteDatabase::class.java,
                    "matte_database",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
