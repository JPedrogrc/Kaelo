package com.mobile.kaelo.ui.screens.home

import android.os.Build
import androidx.annotation.RequiresApi
import com.mobile.kaelo.data.local.entity.HabitEntity
import java.time.LocalDate

data class WeekDaySummary(
    val date: LocalDate,
    val completed: Int,
    val total: Int
)

@RequiresApi(Build.VERSION_CODES.O)
data class HomeUiState(
    val isLoading: Boolean = true,
    val habits: List<HabitEntity> = emptyList(),
    val weekDays: List<WeekDaySummary> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val activeDaysThisWeek: Int = 0,
    val completedHabitIds: Set<Long> = emptySet(),
    val streak: Int = 0,
    val todayLinked: Boolean = false,
    val hasReturnBadge: Boolean = false,
    val hasAnyActiveHabits: Boolean = false,
    val userName: String = ""
)
