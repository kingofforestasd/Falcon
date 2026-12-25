package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedItemEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FalconDatabase : RoomDatabase() {
    abstract fun savedItemDao(): SavedItemDao

    companion object {
        @Volatile
        private var INSTANCE: FalconDatabase? = null

        fun getInstance(context: Context): FalconDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FalconDatabase::class.java,
                    "falcon_video_saver.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
