package com.mobile.kaelo.di

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mobile.kaelo.BuildConfig
import com.mobile.kaelo.data.local.AppDatabase
import com.mobile.kaelo.data.local.dao.HabitDao
import com.mobile.kaelo.data.local.dao.HabitRecordDao
import com.mobile.kaelo.data.notifications.ReminderScheduler
import com.mobile.kaelo.domain.DemoData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import java.time.LocalDate

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        val builder = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kaelo_database"
        )
            .addMigrations(AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6, AppDatabase.MIGRATION_6_7, AppDatabase.MIGRATION_7_8)
            // Bancos anteriores à v1.0.0 (versões 1 a 3) só existiram em builds de desenvolvimento
            .fallbackToDestructiveMigrationFrom(true, 1, 2, 3)

        if (BuildConfig.DEBUG || BuildConfig.DEMO_SEED) {
            builder.addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    seedDemoData(db)
                    val scheduler = ReminderScheduler(context)
                    DemoData.habits(LocalDate.now()).forEach { habit ->
                        habit.reminderTime?.let {
                            scheduler.scheduleHabitReminder(habit.id, habit.name, it, habit.frequencyDays, habit.targetMinutes)
                        }
                    }
                }
            })
        }

        return builder.build()
    }

    private fun seedDemoData(db: SupportSQLiteDatabase) {
        val today = LocalDate.now()
        DemoData.habits(today).forEach { habit ->
            db.insert("habits", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("id", habit.id)
                put("name", habit.name)
                put("iconName", habit.iconName)
                put("colorHex", habit.colorHex)
                put("createdAt", habit.createdAt)
                put("isActive", 1)
                put("frequencyDays", habit.frequencyDays)
                put("category", habit.category)
                habit.reminderTime?.let { put("reminderTime", it) }
                habit.targetMinutes?.let { put("targetMinutes", it) }
                habit.description?.let { put("description", it) }
            })
        }
        DemoData.records(today).forEach { record ->
            db.insert("habit_records", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("habitId", record.habitId)
                put("date", record.date)
                put("isCompleted", 1)
                put("isRetroactive", 0)
                put("updatedAt", record.updatedAt)
            })
        }
    }

    @Provides
    @Singleton
    fun provideHabitDao(database: AppDatabase): HabitDao {
        return database.habitDao()
    }

    @Provides
    @Singleton
    fun provideHabitRecordDao(database: AppDatabase): HabitRecordDao {
        return database.habitRecordDao()
    }
}
