package com.example.mioncena.ui.players

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mioncena.data.Line
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.PlayerStats
import com.example.mioncena.data.positionEnum
import com.example.mioncena.ui.AppViewModelProvider
import com.example.mioncena.ui.components.CardIcon
import com.example.mioncena.ui.components.FutTopBar
import com.example.mioncena.ui.components.Pill
import com.example.mioncena.ui.components.PlayerAvatar
import com.example.mioncena.ui.components.SectionTitle
import com.example.mioncena.ui.components.SelectField
import com.example.mioncena.ui.components.lineColor
import com.example.mioncena.ui.theme.Cesped
import com.example.mioncena.ui.theme.CespedOscuro
import com.example.mioncena.ui.theme.Dorado

private val lineTitles = mapOf(
    Line.PORTERO to "Porteros",
    Line.DEFENSA to "Defensas",
    Line.MEDIO to "Medios",
    Line.DELANTERO to "Delanteros"
)

// ==================================================================
// Lista de la plantilla
// ==================================================================
@Composable
fun PlayersScreen(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: PlayersViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { FutTopBar(title = "Plantilla (${state.players.size})") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = Dorado,
                contentColor = Color.Black,
                icon = { Icon(Icons.Filled.PersonAdd, null) },
                text = { Text("Jugador") }
            )
        }
    ) { inner ->
        if (state.players.isEmpty() && !state.loading) {
            EmptyState(
                text = "Aún no tienes jugadores.\nToca \"Jugador\" para registrar al primero.",
                modifier = Modifier.padding(inner)
            )
        } else {
            val grouped = state.players.groupBy { it.positionEnum.line }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Line.entries.forEach { line ->
                    val list = grouped[line].orEmpty()
                    if (list.isNotEmpty()) {
                        item(key = "h_$line") {
                            Text(
                                "${lineTitles[line]} · ${list.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = lineColor(line),
                                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                            )
                        }
                        items(list, key = { it.id }) { player ->
                            PlayerRow(player, state.stats[player.id] ?: PlayerStats()) { onOpen(player.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(player: Player, stats: PlayerStats, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PlayerAvatar(player, size = 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(player.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(player.positionEnum.short, lineColor(player.positionEnum.line))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        player.positionEnum.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniStat("PJ", stats.matches)
                    MiniStat("⚽", stats.goals)
                    MiniStat("🅰", stats.assists)
                    CardIcon(red = false); Text(" ${stats.yellows}  ", fontSize = 12.sp)
                    CardIcon(red = true); Text(" ${stats.reds}", fontSize = 12.sp)
                }
            }
            Text(
                "#${player.number}",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Cesped.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int) {
    Text("$label $value   ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.SportsSoccer, null,
            tint = Cesped.copy(alpha = 0.5f),
            modifier = Modifier.size(84.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ==================================================================
// Ficha del jugador (alta / ver / editar)
// ==================================================================
@Composable
fun PlayerEditScreen(
    onBack: () -> Unit,
    viewModel: PlayerEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onPhotoPicked(uri)
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            FutTopBar(
                title = if (state.isNew) "Nuevo jugador" else "Ficha del jugador",
                onBack = onBack,
                actions = {
                    if (!state.isNew) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            )
        }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // ---- Encabezado con la foto ----
            val preview = Player(
                id = state.id,
                name = state.name,
                number = state.number.toIntOrNull() ?: 0,
                position = state.position.name,
                photoPath = state.photoPath
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(CespedOscuro, Cesped)))
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        PlayerAvatar(preview, size = 128.dp, showNumberBadge = true)
                        if (state.loadingPhoto) CircularProgressIndicator(color = Dorado)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        state.name.ifBlank { "Nombre del jugador" },
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "#${state.number.ifBlank { "--" }} · ${state.position.label}",
                        color = Dorado,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Dorado, contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Filled.PhotoCamera, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.photoPath == null) "Subir foto" else "Cambiar foto")
                        }
                        if (state.photoPath != null) {
                            OutlinedButton(
                                onClick = viewModel::removePhoto,
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                )
                            ) { Text("Quitar") }
                        }
                    }
                }
            }

            // ---- Datos ----
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionTitle("Datos del jugador")
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = state.nameError != null,
                    supportingText = if (state.nameError != null) { { Text(state.nameError ?: "") } } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.number,
                        onValueChange = viewModel::onNumberChange,
                        label = { Text("Número") },
                        singleLine = true,
                        isError = state.numberError != null,
                        supportingText = if (state.numberError != null) { { Text(state.numberError ?: "") } } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.38f)
                    )
                    SelectField(
                        label = "Posición",
                        selected = state.position,
                        options = PlayerPosition.entries,
                        optionLabel = { "${it.short} · ${it.label}" },
                        onSelect = viewModel::onPositionChange,
                        modifier = Modifier.weight(0.62f)
                    )
                }

                // ---- Estadísticas ----
                state.stats?.let { stats ->
                    SectionTitle("Estadísticas de la temporada")
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CespedOscuro)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            BigStat("Partidos", stats.matches.toString())
                            BigStat("Goles", stats.goals.toString())
                            BigStat("Asist.", stats.assists.toString())
                            BigStat("Amarillas", stats.yellows.toString(), Color(0xFFFFD600))
                            BigStat("Rojas", stats.reds.toString(), Color(0xFFFF5252))
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.save(onBack) },
                    enabled = !state.loadingPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.isNew) "Registrar jugador" else "Guardar cambios")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminar jugador") },
            text = { Text("¿Seguro que quieres eliminar a ${state.name}? Sus goles y tarjetas registrados quedarán como \"jugador eliminado\".") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onBack)
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun BigStat(label: String, value: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
    }
}
