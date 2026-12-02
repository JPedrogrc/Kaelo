package com.mobile.kaelo.ui.screens.habits

import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import com.mobile.kaelo.ui.components.HabitIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobile.kaelo.ui.components.habitAccent
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val ptBR = Locale("pt", "BR")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onOpenHabit: (Long) -> Unit,
    onCreateHabit: () -> Unit,
    onEditHabit: (Long) -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hábitos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateHabit, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Criar hábito", tint = Color.White)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.rows.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Nenhum hábito ainda.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "+ Criar hábito",
                            modifier = Modifier.padding(top = 8.dp).clickable(onClick = onCreateHabit),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                items(state.rows, key = { it.habit.id }) { row ->
                    HabitCard(
                        row = row,
                        onOpen = { onOpenHabit(row.habit.id) },
                        onEdit = { onEditHabit(row.habit.id) },
                        onToggleToday = { viewModel.toggleToday(row) }
                    )
                }
            }
        }
    }
}

private fun frequencyLabel(days: String): String {
    val list = days.split(',').mapNotNull(String::toIntOrNull).filter { it in 1..7 }.sorted()
    return when (list.size) {
        7 -> "Todo dia"
        0 -> "Sem dias"
        else -> "${list.size}x por semana"
    }
}

@Composable
private fun HabitCard(row: HabitRow, onOpen: () -> Unit, onEdit: () -> Unit, onToggleToday: () -> Unit) {
    val accent = habitAccent(row.habit.colorHex)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 14.dp, top = 16.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        row.habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        frequencyLabel(row.habit.frequencyDays),
                        modifier = Modifier.padding(top = 4.dp)
                            .background(accent.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
                Box(Modifier.size(44.dp).background(accent, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    HabitIcon(row.habit.iconName, tint = Color.White)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.week.forEachIndexed { index, mark ->
                    val date = row.weekDates.getOrNull(index) ?: return@forEachIndexed
                    DaySquare(
                        date = date,
                        mark = mark,
                        accent = accent,
                        onClick = if (date == LocalDate.now() && mark != WeekDayMark.OFF) onToggleToday else null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = "Sequência", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                Text(" ${row.currentStreak}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(16.dp))
                Icon(Icons.Default.CheckCircleOutline, contentDescription = "Conclusão em 30 dias", tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    " ${row.rate30?.let { "${(it * 100).toInt()}%" } ?: "—"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onOpen) { Icon(Icons.Default.CalendarMonth, contentDescription = "Ver histórico de ${row.habit.name}") }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar ${row.habit.name}") }
            }
        }
    }
}

@Composable
private fun DaySquare(date: LocalDate, mark: WeekDayMark, accent: Color, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val isToday = date == LocalDate.now()
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, ptBR).replace(".", "").replaceFirstChar { it.uppercase() }
    val status = when (mark) {
        WeekDayMark.DONE -> "concluído"
        WeekDayMark.MISSED -> "não concluído"
        WeekDayMark.PENDING -> "hoje, toque para concluir"
        WeekDayMark.OFF -> "fora da agenda"
        WeekDayMark.FUTURE -> "programado"
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            weekday,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    when (mark) {
                        WeekDayMark.DONE -> accent.copy(alpha = 0.25f)
                        WeekDayMark.OFF -> Color.Transparent
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                )
                .then(
                    when {
                        mark == WeekDayMark.DONE -> Modifier.border(2.dp, accent, RoundedCornerShape(14.dp))
                        isToday -> Modifier.border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        else -> Modifier
                    }
                )
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .semantics { contentDescription = "$weekday ${date.dayOfMonth}: $status" },
            contentAlignment = Alignment.Center
        ) {
            Text(
                date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (mark == WeekDayMark.DONE || isToday) FontWeight.Bold else FontWeight.Normal,
                color = when (mark) {
                    WeekDayMark.DONE -> MaterialTheme.colorScheme.onSurface
                    WeekDayMark.OFF -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
