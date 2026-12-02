package com.mobile.kaelo.ui.screens.retomada

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.mobile.kaelo.ui.components.HabitIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobile.kaelo.domain.ReturnPlan
import com.mobile.kaelo.ui.components.habitAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetomadaScreen(
    habitId: Long,
    onNavigateBack: () -> Unit,
    viewModel: RetomadaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(habitId) { viewModel.load(habitId) }
    val habit = state.habit
    val accent = habitAccent(habit?.colorHex)
    val goal = habit?.targetMinutes
    // A celebração só aparece quando o passo é registrado nesta tela (não ao reabrir um dia já feito)
    var sawPending by remember { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }
    LaunchedEffect(habit?.id, state.isDoneToday) {
        if (habit != null && !state.isDoneToday) sawPending = true
        if (sawPending && state.isDoneToday) celebrate = true
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Retomada", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (habit == null) return@Scaffold
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(56.dp).background(accent.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { HabitIcon(habit.iconName, tint = accent, size = 28.dp) }
                Column(Modifier.padding(start = 14.dp)) {
                    Text("Seu plano de retomada", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.SemiBold)
                    Text(habit.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                state.daysAway?.let { "Você ficou $it dias longe deste hábito. Tudo bem: o Kaelo não cobra os dias perdidos, ele ajuda você a dar o próximo passo." }
                    ?: "Vamos começar pequeno. O importante é o próximo passo, não o dia perfeito.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PlanStep(
                        number = 1,
                        title = "Hoje",
                        text = "${state.suggestedMinutes} minutos. Só isso já fecha o elo de hoje.",
                        accent = accent,
                        done = state.isDoneToday
                    )
                    PlanStep(
                        number = 2,
                        title = "Próximos ${ReturnPlan.EASY_DAYS} dias programados",
                        text = "Mantenha os ${state.suggestedMinutes} minutos. Repetir é mais importante que aumentar.",
                        accent = accent
                    )
                    PlanStep(
                        number = 3,
                        title = "Depois",
                        text = goal?.let { "Volte à sua meta de $it minutos, no seu ritmo." }
                            ?: "Siga no seu ritmo e aumente só se fizer sentido.",
                        accent = accent
                    )
                }
            }

            when {
                state.isDoneToday -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Passo de hoje registrado. Sua nova sequência começou!",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Voltar para Hoje")
                    }
                }
                state.isScheduledToday -> {
                    Button(
                        onClick = viewModel::registerTodayStep,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Fiz meus ${state.suggestedMinutes} minutos hoje", style = MaterialTheme.typography.titleMedium) }
                    Text(
                        "Registre só depois de fazer. O Kaelo não conta marcações retroativas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> Text(
                    "Este hábito não está programado para hoje. A retomada começa no próximo dia escolhido.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (celebrate && habit != null) {
        ReturnCelebration(
            habitName = habit.name,
            recoveries = state.recoveries,
            accent = accent,
            onContinue = { celebrate = false; onNavigateBack() }
        )
    }
    }
}

@Composable
private fun PlanStep(number: Int, title: String, text: String, accent: Color, done: Boolean = false) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(30.dp).background(if (done) accent else accent.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(Icons.Default.Check, contentDescription = "Feito", tint = Color.White, modifier = Modifier.size(18.dp))
            } else {
                Text(number.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent)
            }
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReturnCelebration(habitName: String, recoveries: Int, accent: Color, onContinue: () -> Unit) {
    val ringScale = remember { Animatable(0.4f) }
    val linkRotation = remember { Animatable(-90f) }
    val contentAlpha = remember { Animatable(0f) }
    val flameScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { ringScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 180f)) }
        launch { linkRotation.animateTo(0f, tween(durationMillis = 700, easing = FastOutSlowInEasing)) }
        launch {
            delay(450)
            flameScale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 220f))
        }
        launch {
            delay(350)
            contentAlpha.animateTo(1f, tween(500))
        }
    }
    Box(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(150.dp)
                        .graphicsLayer { scaleX = ringScale.value; scaleY = ringScale.value }
                        .background(accent.copy(alpha = 0.16f), CircleShape)
                )
                Box(
                    Modifier.size(104.dp)
                        .graphicsLayer { scaleX = ringScale.value; scaleY = ringScale.value }
                        .background(accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Link,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(58.dp).graphicsLayer { rotationZ = linkRotation.value }
                    )
                }
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.align(Alignment.TopEnd).size(44.dp)
                        .graphicsLayer { scaleX = flameScale.value; scaleY = flameScale.value }
                )
            }
            Spacer(Modifier.height(28.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = contentAlpha.value }
            ) {
                Text("Você voltou.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Isso é o que importa.",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "O elo de $habitName está fechado de novo. Agora são $recoveries ${if (recoveries == 1) "elo recuperado" else "elos recuperados"}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                    Text("Continuar", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
