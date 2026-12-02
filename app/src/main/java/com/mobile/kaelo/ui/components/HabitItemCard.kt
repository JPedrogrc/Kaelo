package com.mobile.kaelo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mobile.kaelo.data.local.entity.HabitEntity

/** Linha simples da lista de Hoje: ícone, nome, etiqueta e o círculo de conclusão. */
@Composable
fun HabitItemCard(
    habit: HabitEntity,
    isCompleted: Boolean,
    isPastDay: Boolean,
    onToggle: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = habitAccent(habit.colorHex)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).background(accent, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            HabitIcon(habit.iconName, tint = androidx.compose.ui.graphics.Color.White, size = 26.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                habit.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag(habit.category, accent)
                habit.targetMinutes?.let {
                    Spacer(Modifier.width(6.dp))
                    Tag("$it min", accent)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        CheckCircle(
            isCompleted = isCompleted,
            readOnly = isPastDay,
            name = habit.name,
            onClick = { onToggle(!isCompleted) }
        )
    }
}

@Composable
private fun Tag(text: String, accent: androidx.compose.ui.graphics.Color) {
    Text(
        text,
        modifier = Modifier.background(accent.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = accent
    )
}

@Composable
private fun CheckCircle(isCompleted: Boolean, readOnly: Boolean, name: String, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val description = when {
        readOnly && isCompleted -> "$name: concluído"
        readOnly -> "$name: não concluído"
        isCompleted -> "Desmarcar $name"
        else -> "Marcar $name como concluído"
    }
    Box(
        Modifier.size(44.dp)
            .clip(CircleShape)
            .background(if (isCompleted) primary.copy(alpha = 0.18f) else androidx.compose.ui.graphics.Color.Transparent)
            .then(if (isCompleted) Modifier else Modifier.border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
            .then(if (readOnly) Modifier else Modifier.clickable(onClick = onClick))
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        when {
            isCompleted -> Icon(Icons.Default.Check, contentDescription = null, tint = primary, modifier = Modifier.size(26.dp))
            readOnly -> Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
        }
    }
}
