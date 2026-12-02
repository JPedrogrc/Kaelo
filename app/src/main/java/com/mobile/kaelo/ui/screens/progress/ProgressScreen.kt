package com.mobile.kaelo.ui.screens.progress

import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.EmojiEvents
import com.mobile.kaelo.ui.components.HabitIcon
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobile.kaelo.ui.components.habitAccent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBR = Locale("pt", "BR")
private val weekdayLetters = listOf("S", "T", "Q", "Q", "S", "S", "D")
private val weekdayShort = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    onOpenAchievements: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progresso", fontWeight = FontWeight.Bold) },
                actions = { TextButton(onClick = onOpenAchievements) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Conquistas")
                    } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                Column {
                    Text("Seu progresso", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Continue construindo bons hábitos, um elo de cada vez.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "overview") { OverviewGrid(uiState.overview) }

            item(key = "weekly_chart") { WeeklyChartCard(uiState.thisWeek, uiState.previousWeek) }

            item(key = "weekly_blocks") {
                WeeklyCompletion(uiState.thisWeek, uiState.selectedDate, onSelect = viewModel::selectDate)
            }

            item(key = "habit_records") { HabitRecords(uiState.habitSummaries) }

            item(key = "selected_day") { SelectedDayCard(uiState) }
        }
    }
}

// ---------- Visão geral ----------

@Composable
private fun OverviewGrid(overview: ProgressOverview) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Hábitos ativos", overview.activeHabits.toString(), Icons.AutoMirrored.Filled.ListAlt)
            StatCard(
                "Concluídos hoje",
                if (overview.scheduledToday == 0) "—" else "${overview.completedToday}/${overview.scheduledToday}",
                Icons.Default.CheckCircleOutline
            )
        }
    }
}

@Composable
private fun RowScope.StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------- Gráfico semanal ----------

@Composable
private fun WeeklyChartCard(thisWeek: List<ConsistencyDay>, previousWeek: List<ConsistencyDay>) {
    val primary = MaterialTheme.colorScheme.primary
    val previousColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val thisRates = thisWeek.map { it.rate }
    val prevRates = previousWeek.map { it.rate }
    val thisAvg = average(thisWeek)
    val prevAvg = average(previousWeek)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("Progresso semanal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        comparisonText(thisAvg, prevAvg),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    thisAvg?.let { "${(it * 100).toInt()}%" } ?: "—",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
            }
            Spacer(Modifier.height(16.dp))
            Canvas(
                Modifier.fillMaxWidth().height(140.dp).semantics {
                    contentDescription = "Gráfico da semana atual comparada com a semana anterior"
                }
            ) {
                val stepX = size.width / 6f
                fun y(rate: Float) = size.height - rate * size.height
                listOf(0f, 0.5f, 1f).forEach { level ->
                    drawLine(gridColor, Offset(0f, y(level)), Offset(size.width, y(level)), strokeWidth = 1.dp.toPx())
                }
                fun drawSeries(rates: List<Float?>, color: Color, dashed: Boolean) {
                    val path = Path()
                    var started = false
                    rates.forEachIndexed { index, rate ->
                        if (rate == null) return@forEachIndexed
                        val point = Offset(index * stepX, y(rate))
                        if (!started) { path.moveTo(point.x, point.y); started = true } else path.lineTo(point.x, point.y)
                    }
                    drawPath(
                        path, color,
                        style = Stroke(
                            width = (if (dashed) 2 else 3).dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null
                        )
                    )
                    if (!dashed) rates.forEachIndexed { index, rate ->
                        if (rate != null) drawCircle(color, 4.dp.toPx(), Offset(index * stepX, y(rate)))
                    }
                }
                drawSeries(prevRates, previousColor, dashed = true)
                drawSeries(thisRates, primary, dashed = false)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                weekdayLetters.forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(primary, "Esta semana")
                LegendDot(previousColor, "Semana anterior")
            }
        }
    }
}

private fun average(days: List<ConsistencyDay>): Float? {
    val total = days.sumOf { it.total }
    return if (total == 0) null else days.sumOf { it.completed }.toFloat() / total
}

private fun comparisonText(current: Float?, previous: Float?): String = when {
    current == null -> "Ainda não há dias programados nesta semana."
    previous == null -> "Primeira semana com registros. Bom começo!"
    current > previous -> "${((current - previous) * 100).toInt()} pontos acima da semana anterior."
    current < previous -> "${((previous - current) * 100).toInt()} pontos abaixo da semana anterior. Um passo de cada vez."
    else -> "No mesmo ritmo da semana anterior."
}

// ---------- Conclusão por dia da semana ----------

@Composable
private fun WeeklyCompletion(week: List<ConsistencyDay>, selectedDate: LocalDate, onSelect: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Conclusão da semana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            week.forEachIndexed { index, day ->
                val rate = day.rate
                val future = day.date.isAfter(today)
                val background = when {
                    future || rate == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    rate >= 0.8f -> MaterialTheme.colorScheme.primary
                    rate >= 0.5f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    rate > 0f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val foreground = if (!future && rate != null && rate >= 0.5f) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    Modifier.weight(1f)
                        .background(background, RoundedCornerShape(12.dp))
                        .then(if (day.date == selectedDate) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp)) else Modifier)
                        .clickable(enabled = !future) { onSelect(day.date) }
                        .padding(vertical = 10.dp)
                        .semantics { contentDescription = "${weekdayShort[index]}: ${day.completed} de ${day.total}" },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(weekdayLetters[index], style = MaterialTheme.typography.labelSmall, color = foreground)
                    Text(
                        if (future || rate == null) "–" else "${(rate * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = foreground,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ---------- Registros por hábito ----------

@Composable
private fun HabitRecords(summaries: List<HabitConsistencySummary>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Seus hábitos nos últimos 30 dias", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (summaries.isEmpty()) {
            Text(
                "Crie um hábito para acompanhar seu ritmo aqui.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(summaries, key = { it.habit.id }) { summary -> HabitRecordCard(summary) }
            }
        }
    }
}

@Composable
private fun HabitRecordCard(summary: HabitConsistencySummary) {
    val accent = habitAccent(summary.habit.colorHex)
    val percent = (summary.rate * 100).toInt()
    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.16f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$percent%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
                HabitIcon(summary.habit.iconName, tint = accent)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                summary.habit.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${summary.completed}/${summary.scheduled} dias",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = { summary.rate },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = accent,
                trackColor = accent.copy(alpha = 0.2f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (percent == 100) "Todos os dias programados" else "Em andamento",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------- Dia selecionado ----------

@Composable
private fun SelectedDayCard(state: ProgressUiState) {
    val today = LocalDate.now()
    val label = when (state.selectedDate) {
        today -> "Hoje"
        today.minusDays(1) -> "Ontem"
        else -> state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", ptBR))
    }.replaceFirstChar { it.uppercase() }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (state.totalHabits == 0) "Nenhum hábito programado" else "${state.completedHabitsCount} de ${state.totalHabits} hábitos previstos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.totalHabits > 0) {
                    Text(
                        "${(state.completionRate * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            state.completedHabitsList.forEach { habit ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(habit.name, modifier = Modifier.padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (state.totalHabits > 0 && state.completedHabitsList.isEmpty()) {
                Text(
                    "Sem conclusões neste dia. Tudo bem: o próximo passo é o que importa.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
