package com.mobile.kaelo.ui.screens.home

import androidx.compose.material.icons.filled.LocalFireDepartment
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobile.kaelo.ui.components.HabitItemCard
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.format.TextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddHabit: () -> Unit,
    onOpenHabit: (Long) -> Unit,
    onOpenStreak: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
    val selectedDate = uiState.selectedDate
    val isToday = selectedDate == today
    val isPastDay = selectedDate.isBefore(today)
    val subtitle = if (uiState.userName.isBlank()) greeting else "$greeting, ${uiState.userName}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (isToday) "Hoje" else selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM", ptBR)).replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold
                        )
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = { StreakButton(uiState.streak, uiState.todayLinked, uiState.hasReturnBadge, onOpenStreak) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabit,
                containerColor = MaterialTheme.colorScheme.primary
            ) { Icon(Icons.Default.Add, contentDescription = "Criar hábito", tint = Color.White) }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item(key = "date_strip") {
                DateStrip(uiState.weekDays, selectedDate, onSelect = viewModel::selectDate)
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.habits.isEmpty()) {
                item(key = "empty_habits") {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (uiState.hasAnyActiveHabits) "Dia livre na sua programação." else "Seu próximo elo começa com um hábito.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!uiState.hasAnyActiveHabits) {
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = onAddHabit) { Text("Criar primeiro hábito") }
                        }
                    }
                }
            } else {
                items(uiState.habits, key = { it.id }) { habit ->
                    HabitItemCard(
                        habit = habit,
                        isCompleted = habit.id in uiState.completedHabitIds,
                        isPastDay = isPastDay,
                        onToggle = { checked -> viewModel.onToggleHabit(habit.id, checked) },
                        onEditClick = { onOpenHabit(habit.id) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

private val ptBR = Locale("pt", "BR")

@Composable
private fun DateStrip(days: List<WeekDaySummary>, selectedDate: LocalDate, onSelect: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    val todayIndex = days.indexOfFirst { it.date == today }.coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (todayIndex - 4).coerceAtLeast(0))
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(days, key = { it.date.toString() }) { day ->
            val selected = day.date == selectedDate
            val future = day.date.isAfter(today)
            val weekday = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, ptBR).replace(".", "").replaceFirstChar { it.uppercase() }
            val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            val marker = when {
                day.total == 0 || future -> Color.Transparent
                day.completed == day.total -> if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                day.completed > 0 -> MaterialTheme.colorScheme.tertiary
                else -> Color.Transparent
            }
            Column(
                Modifier.size(width = 52.dp, height = 68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(container)
                    .clickable(enabled = !future) { onSelect(day.date) }
                    .alpha(if (future) 0.5f else 1f)
                    .padding(vertical = 8.dp)
                    .semantics { contentDescription = "${day.date.dayOfMonth}, ${day.completed} de ${day.total} concluídos" },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(weekday, style = MaterialTheme.typography.labelSmall, color = content)
                Text(
                    day.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = content
                )
                Box(Modifier.size(width = 14.dp, height = 3.dp).background(marker, RoundedCornerShape(2.dp)))
            }
        }
    }
}

@Composable
private fun StreakButton(streak: Int, todayLinked: Boolean, showBadge: Boolean, onClick: () -> Unit) {
    Box(Modifier.padding(end = 12.dp)) {
        Row(
            Modifier.clip(RoundedCornerShape(20.dp))
                .background(
                    if (todayLinked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .semantics {
                    contentDescription = "Sequência de $streak dias" + if (showBadge) ", há uma sugestão de retomada" else ""
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = if (todayLinked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(streak.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (showBadge) {
            Box(
                Modifier.align(Alignment.TopEnd).size(12.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape)
                    .padding(2.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape)
            )
        }
    }
}
