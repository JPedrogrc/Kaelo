package com.mobile.kaelo.ui.screens.add_edit

import com.mobile.kaelo.ui.components.rememberReminderPermissionRequest
import androidx.compose.material3.DropdownMenu
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Alarm
import com.mobile.kaelo.ui.components.habitAccent
import com.mobile.kaelo.ui.components.habitIconOptions
import android.app.TimePickerDialog
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Calendar

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHabitScreen(
    habitId: Long?,
    onNavigateBack: () -> Unit,
    onArchived: () -> Unit = onNavigateBack,
    viewModel: AddEditHabitViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reminderTime = state.reminderTime
    val context = LocalContext.current
    var categoryExpanded by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val requestReminderPermissions = rememberReminderPermissionRequest()
    val isEditing = habitId != null
    val categories = listOf("Saúde", "Bem-estar", "Estudos", "Produtividade", "Outro")
    val colors = listOf("#43A047", "#1976D2", "#7E57C2", "#EF6C55", "#E0A526", "#00897B")
    val dayNames = listOf("Seg" to 1, "Ter" to 2, "Qua" to 3, "Qui" to 4, "Sex" to 5, "Sáb" to 6, "Dom" to 7)

    LaunchedEffect(habitId) { viewModel.loadHabit(habitId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar hábito" else "Novo hábito", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") } },
                actions = {
                    if (isEditing) Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Arquivar hábito") },
                                leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                                onClick = { menuOpen = false; showArchiveDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Apagar definitivamente", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { menuOpen = false; showDeleteDialog = true }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            SurfaceForHabitAction {
                Button(
                    onClick = { viewModel.saveHabit(onSaveComplete = onNavigateBack) },
                    enabled = state.name.isNotBlank() && state.selectedDays.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text(if (isEditing) "Salvar hábito" else "Criar hábito", style = MaterialTheme.typography.titleMedium) }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(PaddingValues(20.dp)),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("Um hábito de cada vez", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Nome do hábito") },
                placeholder = { Text("Ex.: Ler 10 páginas") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Descrição (opcional)") },
                placeholder = { Text("Um detalhe que ajude você a começar") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                minLines = 2,
                maxLines = 3
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ícone", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                habitIconOptions.chunked(5).forEach { rowOptions ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowOptions.forEach { option ->
                        val selected = state.selectedIcon == option.key
                        val accent = habitAccent(state.selectedColor)
                        Box(
                            Modifier.size(40.dp).background(
                                if (selected) accent else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            ).clickable { viewModel.onIconChange(option.key) }
                                .semantics { contentDescription = "Ícone ${option.label}${if (selected) ", selecionado" else ""}" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                option.vector,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Cor de destaque", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    colors.forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        Surface(
                            modifier = Modifier.size(34.dp).clickable { viewModel.onColorChange(hex) }
                                .semantics { contentDescription = "Cor $hex${if (state.selectedColor == hex) ", selecionada" else ""}" },
                            shape = CircleShape,
                            color = color,
                            border = if (state.selectedColor == hex) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null
                        ) {}
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                OutlinedTextField(
                    value = state.category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoria") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    categories.forEach { category ->
                        DropdownMenuItem(text = { Text(category) }, onClick = { viewModel.onCategoryChange(category); categoryExpanded = false })
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Frequência", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = state.isDaily, onClick = viewModel::setDaily, label = { Text("Diário") })
                    FilterChip(selected = !state.isDaily, onClick = viewModel::setWeekly, label = { Text("Semanal") })
                }
                if (!state.isDaily) {
                    Text("Escolha os dias", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        dayNames.chunked(4).forEach { rowDays ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowDays.forEach { (label, day) ->
                                    FilterChip(selected = day in state.selectedDays, onClick = { viewModel.toggleDay(day) }, label = { Text(label) })
                                }
                            }
                        }
                    }
                    if (state.selectedDays.isEmpty()) Text("Selecione ao menos um dia.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            OutlinedTextField(
                value = state.targetMinutes,
                onValueChange = viewModel::onTargetMinutesChange,
                label = { Text("Meta em minutos (opcional)") },
                placeholder = { Text("Ex.: 10") },
                suffix = { Text("min") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f))) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Lembrete", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Um toque gentil no horário escolhido.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = reminderTime != null, onCheckedChange = { enabled ->
                            if (enabled) requestReminderPermissions()
                            viewModel.onReminderTimeChange(if (enabled) reminderTime ?: "09:00" else null)
                        })
                    }
                    if (reminderTime != null) {
                        OutlinedButton(onClick = {
                            val parts = reminderTime.split(":")
                            val calendar = Calendar.getInstance()
                            TimePickerDialog(context, { _, hour, minute -> viewModel.onReminderTimeChange(String.format("%02d:%02d", hour, minute)) }, parts[0].toInt(), parts[1].toInt(), true).show()
                        }) {
                            Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(reminderTime)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showArchiveDialog) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            title = { Text("Arquivar este hábito?") },
            text = { Text("O hábito sai da rotina diária e o histórico continua salvo.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteHabit(onDeleteComplete = onArchived) }) { Text("Arquivar") } },
            dismissButton = { TextButton(onClick = { showArchiveDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Apagar \"${state.name}\"?") },
            text = { Text("O hábito e todo o histórico dele serão removidos. Essa ação não pode ser desfeita. Se quiser só tirar da rotina e guardar o histórico, use Arquivar.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.deleteHabitPermanently(onDeleteComplete = onArchived) }) {
                    Text("Apagar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SurfaceForHabitAction(content: @Composable () -> Unit) {
    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background, shadowElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) { content() }
    }
}
