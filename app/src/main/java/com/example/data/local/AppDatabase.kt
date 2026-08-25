package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        UserProfile::class,
        Partner::class,
        IntimacyLog::class,
        SelfLog::class,
        PeriodCycle::class,
        Memory::class,
        CustomPlace::class,
        CustomActivity::class,
        Reminder::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun partnerDao(): PartnerDao
    abstract fun intimacyLogDao(): IntimacyLogDao
    abstract fun selfLogDao(): SelfLogDao
    abstract fun periodCycleDao(): PeriodCycleDao
    abstract fun memoryDao(): MemoryDao
    abstract fun customPlaceDao(): CustomPlaceDao
    abstract fun customActivityDao(): CustomActivityDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "intimate_tracker_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
