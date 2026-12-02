package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LetterProgressEntity::class,
        WordProgressEntity::class,
        SentenceProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlefbaDatabase : RoomDatabase() {
    abstract fun alefbaDao(): AlefbaDao

    companion object {
        @Volatile
        private var INSTANCE: AlefbaDatabase? = null

        fun getInstance(context: Context): AlefbaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlefbaDatabase::class.java,
                    "bagh_alefba_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
