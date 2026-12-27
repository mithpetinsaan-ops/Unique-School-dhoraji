package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ScheduleItem::class,
        QuizResult::class,
        BookmarkedTopic::class,
        UserAccount::class,
        ActiveSession::class,
        DoubtMessage::class,
        ParentSettings::class,
        ParentAlertLog::class,
        DownloadedMaterial::class,
        Ai3dLessonRecord::class
    ],
    version = 7,
    exportSchema = false
)
abstract class SarthiDatabase : RoomDatabase() {
    abstract fun sarthiDao(): SarthiDao

    companion object {
        @Volatile
        private var INSTANCE: SarthiDatabase? = null

        fun getDatabase(context: Context): SarthiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SarthiDatabase::class.java,
                    "sarthi_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
