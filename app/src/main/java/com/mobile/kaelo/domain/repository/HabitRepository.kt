package com.mobile.kaelo.domain.repository

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getAllActiveHabits(): Flow<List<HabitEntity>>
    fun getAllHabits(): Flow<List<HabitEntity>>
    suspend fun getHabitById(id: Long): HabitEntity?
    suspend fun insertHabit(habit: HabitEntity): Long
    suspend fun updateHabit(habit: HabitEntity)
    suspend fun archiveHabit(id: Long, archivedAt: String)
    /** Apaga o hábito e todo o seu histórico. Não pode ser desfeito. */
    suspend fun deleteHabit(id: Long)
    /** Apaga todos os hábitos e, em cascata, todos os registros. */
    suspend fun deleteAllData()

    fun getAllRecords(): Flow<List<HabitRecordEntity>>
    fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecordEntity>>
    fun getRecordsForDate(date: String): Flow<List<HabitRecordEntity>>
    suspend fun upsertHabitRecord(record: HabitRecordEntity)
}
