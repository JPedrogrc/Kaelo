package com.mobile.kaelo.ui.screens.settings

import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobile.kaelo.BuildConfig
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import kotlinx.coroutines.launch
import java.util.Calendar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenSettings: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val photo by viewModel.photo.collectAsStateWithLifecycle()
    var showNameDialog by remember { mutableStateOf(false) }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::setProfilePhoto)
    }
    val launchPicker = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = "Configurações") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item(key = "header") {
                ProfileHeader(
                    state = uiState,
                    photo = photo,
                    onEditName = { showNameDialog = true },
                    onPickPhoto = launchPicker,
                    onRemovePhoto = viewModel::removeProfilePhoto
                )
            }

            item(key = "stats") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileStat(Icons.Default.LocalFireDepartment, "${uiState.bestStreak} dias", "Melhor sequência", MaterialTheme.colorScheme.tertiary)
                    ProfileStat(Icons.Default.CheckCircleOutline, uiState.totalCompletions.toString(), "Conclusões", MaterialTheme.colorScheme.primary)
                    ProfileStat(Icons.Default.Timer, formatFocus(uiState.focusMinutes), "Tempo de foco", MaterialTheme.colorScheme.secondary)
                }
            }

            item(key = "recoveries") {
                RecoveriesCard(uiState.recoveries)
            }

            item(key = "theme") {
                Section("Aparência") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThemeOption("Claro", listOf(Color(0xFFF9FCF9), Color(0xFF43A047), Color(0xFFFFD54F)), uiState.themeMode == ThemePreferences.THEME_LIGHT) {
                            viewModel.setThemeMode(ThemePreferences.THEME_LIGHT)
                        }
                        ThemeOption("Escuro", listOf(Color(0xFF121613), Color(0xFF43A047), Color(0xFFFFD54F)), uiState.themeMode == ThemePreferences.THEME_DARK) {
                            viewModel.setThemeMode(ThemePreferences.THEME_DARK)
                        }
                        ThemeOption("Sistema", listOf(Color(0xFFF9FCF9), Color(0xFF121613), Color(0xFF43A047)), uiState.themeMode == ThemePreferences.THEME_SYSTEM) {
                            viewModel.setThemeMode(ThemePreferences.THEME_SYSTEM)
                        }
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        var name by remember { mutableStateOf(uiState.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Como podemos te chamar?") },
            text = {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 30) name = it }, singleLine = true, label = { Text("Seu nome") })
            },
            confirmButton = { TextButton(onClick = { viewModel.setUserName(name); showNameDialog = false }) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ProfileHeader(
    state: SettingsUiState,
    photo: android.graphics.Bitmap?,
    onEditName: () -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit
) {
    val displayName = state.userName.ifBlank { "Você" }
    var menuOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Box(
                Modifier.size(104.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                    .clickable { if (photo == null) onPickPhoto() else menuOpen = true },
                contentAlignment = Alignment.Center
            ) {
                if (photo != null) {
                    Image(
                        bitmap = photo.asImageBitmap(),
                        contentDescription = "Foto de perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        displayName.first().uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Box(
                Modifier.align(Alignment.BottomEnd).size(34.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(3.dp)
                    .background(MaterialTheme.colorScheme.onSurface, CircleShape)
                    .clickable { if (photo == null) onPickPhoto() else menuOpen = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = "Alterar foto de perfil", tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Trocar foto") }, onClick = { menuOpen = false; onPickPhoto() })
                DropdownMenuItem(text = { Text("Remover foto") }, onClick = { menuOpen = false; onRemovePhoto() })
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onEditName)) {
            Text(displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(6.dp))
            Icon(Icons.Default.Edit, contentDescription = "Editar nome", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            state.memberSince?.let { "Construindo elos desde $it · ${state.activeHabits} hábitos ativos" } ?: "Seu primeiro elo começa com um hábito",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RowScope.ProfileStat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, tint: Color) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(48.dp).background(tint.copy(alpha = 0.15f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RowScope.ThemeOption(label: String, colors: List<Color>, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.weight(1f).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                colors.forEach { Box(Modifier.size(14.dp).background(it, CircleShape).then(Modifier)) }
            }
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

private fun formatFocus(minutes: Int): String = when {
    minutes <= 0 -> "0 min"
    minutes < 60 -> "$minutes min"
    else -> "${minutes / 60}h ${minutes % 60}min"
}

/** Destaque da métrica própria do Kaelo: quantas vezes a pessoa voltou depois de uma pausa. */
@Composable
internal fun RecoveriesCard(count: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(
                    if (count == 1) "1 elo recuperado" else "$count elos recuperados",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    if (count == 0) "Quando você voltar a um hábito depois de uma pausa, ele conta aqui."
                    else "Vezes em que você voltou a um hábito depois de uma pausa. É isso que constrói constância.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
