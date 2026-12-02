package com.mobile.kaelo.ui.screens.add_edit

data class AddEditHabitUiState(
    val name: String = "",
    val selectedIcon: String = "star",
    val selectedColor: String = "#43A047",
    val createdAt: String = "",
    val selectedDays: Set<Int> = (1..7).toSet(),
    val category: String = "Bem-estar",
    val reminderTime: String? = null,
    val targetMinutes: String = "",
    val isDaily: Boolean = true,
    val description: String = ""
)
