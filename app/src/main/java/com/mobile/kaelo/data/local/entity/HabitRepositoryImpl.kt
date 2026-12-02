package com.mobile.kaelo.data.repository

import com.mobile.kaelo.data.local.dao.HabitDao
import com.mobile.kaelo.data.local.dao.HabitRecordDao
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val recordDao: HabitRecordDao
) : HabitRepository {

    override fun getAllRecords() = recordDao.getAllRecords()

    override fun getAllActiveHabits(): Flow<List<HabitEntity>> {
        return habitDao.getAllActiveHabits()
    }

    override fun getAllHabits(): Flow<List<HabitEntity>> = habitDao.getAllHabits()

    override suspend fun getHabitById(id: Long): HabitEntity? {
        return habitDao.getHabitById(id)
    }

    override suspend fun insertHabit(habit: HabitEntity): Long {
        return habitDao.insertHabit(habit)
    }

    override suspend fun updateHabit(habit: HabitEntity) {
        habitDao.updateHabit(habit)
    }

    override suspend fun archiveHabit(id: Long, archivedAt: String) {
        habitDao.archiveHabit(id, archivedAt)
    }

    // Os registros são apagados explicitamente, sem depender do ON DELETE CASCADE
    override suspend fun deleteHabit(id: Long) {
        recordDao.deleteRecordsForHabit(id)
        habitDao.deleteHabitById(id)
    }

    override suspend fun deleteAllData() {
        recordDao.deleteAllRecords()
        habitDao.deleteAllHabits()
    }

    override fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecordEntity>> {
        return recordDao.getRecordsForHabit(habitId)
    }

    override fun getRecordsForDate(date: String): Flow<List<HabitRecordEntity>> {
        return recordDao.getRecordsForDate(date)
    }

    override suspend fun upsertHabitRecord(record: HabitRecordEntity) {
        recordDao.upsertHabitRecord(record)
    }

}
