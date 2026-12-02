package com.mobile.kaelo.data.local.entity

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconName: String,
    val colorHex: String,
    val createdAt: String = LocalDate.now().toString(),
    val isActive: Boolean = true,
    val archivedAt: String? = null,
    @ColumnInfo(defaultValue = "'1,2,3,4,5,6,7'")
    val frequencyDays: String = "1,2,3,4,5,6,7",
    @ColumnInfo(defaultValue = "'Geral'")
    val category: String = "Geral",
    val reminderTime: String? = null,
    val targetMinutes: Int? = null,
    val description: String? = null
)
