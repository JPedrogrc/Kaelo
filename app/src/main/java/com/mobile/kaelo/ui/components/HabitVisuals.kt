package com.mobile.kaelo.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

/** Ícones disponíveis para um hábito: valor salvo no banco, rótulo acessível e vetor. */
data class HabitIconOption(val key: String, val label: String, val vector: ImageVector)

val habitIconOptions = listOf(
    HabitIconOption("plant", "Planta", Icons.Default.Spa),
    HabitIconOption("book", "Leitura", Icons.AutoMirrored.Filled.MenuBook),
    HabitIconOption("study", "Estudos", Icons.Default.School),
    HabitIconOption("walk", "Caminhada", Icons.AutoMirrored.Filled.DirectionsWalk),
    HabitIconOption("water", "Água", Icons.Default.WaterDrop),
    HabitIconOption("meditate", "Meditação", Icons.Default.SelfImprovement),
    HabitIconOption("fitness", "Exercício", Icons.Default.FitnessCenter),
    HabitIconOption("sleep", "Sono", Icons.Default.Bedtime),
    HabitIconOption("star", "Outro", Icons.Default.Star)
)

fun habitIcon(iconName: String?): ImageVector =
    habitIconOptions.firstOrNull { it.key == iconName }?.vector ?: Icons.Default.Star

/** Ícone do hábito pronto para usar dentro de um fundo colorido. */
@Composable
fun HabitIcon(iconName: String?, tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Icon(habitIcon(iconName), contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** Cor de destaque do hábito, com fallback para a cor primária do tema. */
@Composable
fun habitAccent(colorHex: String?): Color =
    colorHex?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
        ?: MaterialTheme.colorScheme.primary
