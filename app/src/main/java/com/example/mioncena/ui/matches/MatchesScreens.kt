package com.example.mioncena.ui.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mioncena.data.EventType
import com.example.mioncena.data.Formation
import com.example.mioncena.data.Match
import com.example.mioncena.data.MatchEvent
import com.example.mioncena.data.MatchResult
import com.example.mioncena.data.Player
import com.example.mioncena.data.result
import com.example.mioncena.data.typeEnum
import com.example.mioncena.ui.AppViewModelProvider
import com.example.mioncena.ui.components.CardIcon
import com.example.mioncena.ui.components.FutTopBar
import com.example.mioncena.ui.components.PlayerAvatar
import com.example.mioncena.ui.components.SectionTitle
import com.example.mioncena.ui.components.SelectField
import com.example.mioncena.ui.components.shortName
import com.example.mioncena.ui.formations.LineupField
import com.example.mioncena.ui.players.EmptyState
import com.example.mioncena.ui.theme.Cesped
import com.example.mioncena.ui.theme.CespedOscuro
import com.example.mioncena.ui.theme.Derrota
import com.example.mioncena.ui.theme.Dorado
import com.example.mioncena.ui.theme.Empate
import com.example.mioncena.ui.theme.Victoria
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ---------- Formatos ----------
private val esMX: Locale = Locale.forLanguageTag("es-MX")

fun formatDate(millis: Long): String =
    SimpleDateFormat("EEE d 'de' MMM yyyy", esMX).apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))
        .replaceFirstChar { it.uppercase() }

fun formatMoney(amount: Double): String = NumberFormat.getCurrencyInstance(esMX).format(amount)

fun resultColor(r: MatchResult): Color = when (r) {
    MatchResult.VICTORIA -> Victoria
    MatchResult.EMPATE -> Empate
    MatchResult.DERROTA -> Derrota
}

private fun playerName(id: Long?, players: Map<Long, Player>): String =
    id?.let { players[it]?.name } ?: "Jugador eliminado"

// ==================================================================
// Lista de jornadas
// ==================================================================
@Composable
fun MatchesScreen(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: MatchesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editTeam by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            FutTopBar(
                title = "Partidos",
                actions = {
                    IconButton(onClick = { editTeam = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Nombre del equipo")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = Dorado,
                contentColor = Color.Black,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Jornada") }
            )
        }
    ) { inner ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SeasonCard(state) }
            if (state.matches.isEmpty()) {
                item {
                    EmptyState(
                        "Todavía no registras partidos.\nToca \"Jornada\" para capturar el primero.",
                        Modifier.height(260.dp)
                    )
                }
            }
            items(state.matches, key = { it.id }) { m ->
                MatchCard(
                    match = m,
                    teamName = state.teamName,
                    goals = state.goalsByMatch[m.id].orEmpty(),
                    players = state.players
                ) { onOpen(m.id) }
            }
        }
    }

    if (editTeam) {
        var name by remember { mutableStateOf(state.teamName) }
        AlertDialog(
            onDismissRequest = { editTeam = false },
            title = { Text("Nombre de tu equipo") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setTeamName(name)
                    editTeam = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editTeam = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SeasonCard(state: MatchesUiState) {
    val s = state.summary
    Card(shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(CespedOscuro, Cesped)))
                .padding(16.dp)
        ) {
            Text(state.teamName.uppercase(), color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Text("Resumen de la temporada", color = Dorado, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryStat("PJ", s.played.toString())
                SummaryStat("G", s.wins.toString(), Color(0xFFA5D6A7))
                SummaryStat("E", s.draws.toString(), Color(0xFFFFE082))
                SummaryStat("P", s.losses.toString(), Color(0xFFEF9A9A))
                SummaryStat("GF", s.goalsFor.toString())
                SummaryStat("GC", s.goalsAgainst.toString())
                SummaryStat("PTS", s.points.toString(), Dorado)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Arbitraje pagado: ", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                Text(formatMoney(s.totalRefereeFee), color = Color.White, fontWeight = FontWeight.Bold)
            }
            if (state.topScorers.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Goleadores: " + state.topScorers.joinToString("  ·  ") { "${shortName(it.player.name)} (${it.goals})" },
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
    }
}

@Composable
private fun MatchCard(
    match: Match,
    teamName: String,
    goals: List<MatchEvent>,
    players: Map<Long, Player>,
    onClick: () -> Unit
) {
    val r = match.result
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Jornada
            Column(
                Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CespedOscuro),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("J", color = Dorado, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(match.matchday.toString(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${formatDate(match.dateMillis)} · ${if (match.isHome) "Local" else "Visitante"}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val home = if (match.isHome) teamName else match.rival
                val away = if (match.isHome) match.rival else teamName
                val homeGoals = if (match.isHome) match.goalsFor else match.goalsAgainst
                val awayGoals = if (match.isHome) match.goalsAgainst else match.goalsFor
                Text(
                    "$home  $homeGoals - $awayGoals  $away",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (goals.isNotEmpty()) {
                    val scorers = goals.groupBy { it.playerId }
                        .map { (id, list) ->
                            val n = shortName(playerName(id, players))
                            if (list.size > 1) "$n (${list.size})" else n
                        }
                    Text(
                        "⚽ " + scorers.joinToString(", "),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    listOfNotNull(
                        match.formationName?.let { "Formación: $it" },
                        if (match.refereeFee > 0) "Arbitraje ${formatMoney(match.refereeFee)}" else null
                    ).joinToString(" · "),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(resultColor(r)),
                contentAlignment = Alignment.Center
            ) {
                Text(r.letter, color = Color.White, fontWeight = FontWeight.Black)
            }
        }
    }
}

// ==================================================================
// Registro / edición de una jornada
// ==================================================================
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MatchEditScreen(
    onBack: () -> Unit,
    viewModel: MatchEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    val players by viewModel.players.collectAsStateWithLifecycle()
    val formations by viewModel.formations.collectAsStateWithLifecycle()
    val teamName by viewModel.teamName.collectAsStateWithLifecycle()
    val playersById = players.associateBy { it.id }

    var showDate by rememberSaveable { mutableStateOf(false) }
    var showGoal by rememberSaveable { mutableStateOf(false) }
    var cardDialog by rememberSaveable { mutableStateOf<Boolean?>(null) } // false = amarilla, true = roja
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    // Para elegir goleador/amonestado: primero los convocados
    val eventCandidates = players.sortedWith(
        compareByDescending<Player> { it.id in state.playerIds }.thenBy { it.number }
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            FutTopBar(
                title = if (state.isNew) "Nueva jornada" else "Jornada ${state.matchday}",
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
                .padding(horizontal = 16.dp)
        ) {
            // ---------- Datos ----------
            SectionTitle("Datos del partido")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.matchday,
                    onValueChange = viewModel::onMatchdayChange,
                    label = { Text("Jornada") },
                    singleLine = true,
                    isError = state.matchdayError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.32f)
                )
                OutlinedButton(
                    onClick = { showDate = true },
                    modifier = Modifier
                        .weight(0.68f)
                        .height(56.dp)
                        .padding(top = 6.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Filled.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(formatDate(state.dateMillis), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.rival,
                onValueChange = viewModel::onRivalChange,
                label = { Text("Rival") },
                singleLine = true,
                isError = state.rivalError != null,
                supportingText = if (state.rivalError != null) { { Text(state.rivalError ?: "") } } else null,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "Local", false to "Visitante").forEach { (home, label) ->
                    FilterChip(
                        selected = state.isHome == home,
                        onClick = { viewModel.onHomeChange(home) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CespedOscuro,
                            selectedLabelColor = Dorado
                        )
                    )
                }
            }

            // ---------- Marcador ----------
            SectionTitle("Marcador")
            Scoreboard(
                teamName = teamName,
                rival = state.rival.ifBlank { "Rival" },
                goalsFor = state.goalsFor,
                goalsAgainst = state.goalsAgainst,
                onFor = viewModel::changeGoalsFor,
                onAgainst = viewModel::changeGoalsAgainst
            )

            // ---------- Formación ----------
            SectionTitle("Formación utilizada")
            if (formations.isEmpty()) {
                Text(
                    "No tienes formaciones guardadas. Créalas en la pestaña Formaciones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val options: List<Formation?> = listOf<Formation?>(null) + formations
                SelectField(
                    label = "Formación",
                    selected = formations.firstOrNull { it.id == state.formationId },
                    options = options,
                    optionLabel = { f -> f?.let { "${it.name} (${it.scheme})" } ?: "Sin formación" },
                    onSelect = { viewModel.selectFormation(it) },
                    emptyText = state.formationName ?: "Sin formación",
                    modifier = Modifier.fillMaxWidth()
                )
                formations.firstOrNull { it.id == state.formationId }?.let { f ->
                    Spacer(Modifier.height(10.dp))
                    LineupField(
                        slots = f.slots,
                        players = playersById,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }

            // ---------- Convocados ----------
            SectionTitle("Jugadores que asistieron (${state.playerIds.size})") {
                Row {
                    TextButton(onClick = viewModel::selectAllPlayers) { Text("Todos") }
                    TextButton(onClick = viewModel::clearPlayers) { Text("Ninguno") }
                }
            }
            if (players.isEmpty()) {
                Text(
                    "Registra jugadores en la pestaña Plantilla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    players.forEach { p ->
                        FilterChip(
                            selected = p.id in state.playerIds,
                            onClick = { viewModel.togglePlayer(p.id) },
                            label = { Text("#${p.number} ${shortName(p.name)}") },
                            leadingIcon = { PlayerAvatar(p, 24.dp, showNumberBadge = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cesped,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // ---------- Goles ----------
            val goalEvents = state.events.withIndex().filter { it.value.typeEnum == EventType.GOL }
            SectionTitle("Goles y asistencias (${goalEvents.size})") {
                TextButton(onClick = { showGoal = true }, enabled = players.isNotEmpty()) {
                    Icon(Icons.Filled.Add, null, Modifier.size(18.dp)); Text(" Gol")
                }
            }
            if (goalEvents.isEmpty()) {
                Text("Sin goles registrados.", style = MaterialTheme.typography.bodyMedium)
            }
            goalEvents.forEach { (index, e) ->
                EventRow(
                    leading = { Text("⚽", fontSize = 18.sp) },
                    text = buildString {
                        e.minute?.let { append("$it'  ") }
                        append(playerName(e.playerId, playersById))
                        e.assistPlayerId?.let { append("  ·  asist. ${playerName(it, playersById)}") }
                    },
                    onRemove = { viewModel.removeEvent(index) }
                )
            }
            if (goalEvents.size != state.goalsFor && goalEvents.isNotEmpty()) {
                Text(
                    "El marcador dice ${state.goalsFor} goles a favor y hay ${goalEvents.size} goleadores registrados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Empate,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // ---------- Tarjetas ----------
            val cardEvents = state.events.withIndex().filter { it.value.typeEnum != EventType.GOL }
            SectionTitle("Tarjetas (${cardEvents.size})") {
                Row {
                    TextButton(onClick = { cardDialog = false }, enabled = players.isNotEmpty()) {
                        CardIcon(red = false); Text(" Amarilla")
                    }
                    TextButton(onClick = { cardDialog = true }, enabled = players.isNotEmpty()) {
                        CardIcon(red = true); Text(" Roja")
                    }
                }
            }
            if (cardEvents.isEmpty()) {
                Text("Sin tarjetas.", style = MaterialTheme.typography.bodyMedium)
            }
            cardEvents.forEach { (index, e) ->
                EventRow(
                    leading = { CardIcon(red = e.typeEnum == EventType.ROJA) },
                    text = buildString {
                        e.minute?.let { append("$it'  ") }
                        append(playerName(e.playerId, playersById))
                    },
                    onRemove = { viewModel.removeEvent(index) }
                )
            }

            // ---------- Arbitraje ----------
            SectionTitle("Arbitraje")
            OutlinedTextField(
                value = state.refereeFee,
                onValueChange = viewModel::onRefereeFeeChange,
                label = { Text("¿Cuánto se pagó de arbitraje?") },
                prefix = { Text("$ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- Notas ----------
            SectionTitle("Notas")
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChange,
                placeholder = { Text("Cancha, clima, lesiones, observaciones…") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { viewModel.save(onBack) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(if (state.isNew) "Registrar jornada" else "Guardar cambios")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    // ---------- Diálogos ----------
    if (showDate) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = state.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let(viewModel::onDateChange)
                    showDate = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showGoal) {
        GoalDialog(
            candidates = eventCandidates,
            onDismiss = { showGoal = false },
            onConfirm = { scorer, assist, minute ->
                viewModel.addGoal(scorer, assist, minute)
                showGoal = false
            }
        )
    }

    cardDialog?.let { red ->
        CardDialog(
            red = red,
            candidates = eventCandidates,
            onDismiss = { cardDialog = null },
            onConfirm = { playerId, minute ->
                viewModel.addCard(playerId, red, minute)
                cardDialog = null
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminar jornada") },
            text = { Text("¿Eliminar la jornada ${state.matchday} contra ${state.rival}? También se borrarán sus goles y tarjetas.") },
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
private fun Scoreboard(
    teamName: String,
    rival: String,
    goalsFor: Int,
    goalsAgainst: Int,
    onFor: (Int) -> Unit,
    onAgainst: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111111))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoreSide(teamName, goalsFor, onFor, Modifier.weight(1f))
            Text("-", color = Dorado, fontSize = 34.sp, fontWeight = FontWeight.Black)
            ScoreSide(rival, goalsAgainst, onAgainst, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ScoreSide(name: String, goals: Int, onChange: (Int) -> Unit, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            name,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledIconButton(
                onClick = { onChange(-1) },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF333333)),
                modifier = Modifier.size(34.dp)
            ) { Icon(Icons.Filled.Remove, "Menos", tint = Color.White) }
            Box(
                Modifier
                    .padding(horizontal = 10.dp)
                    .width(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Dorado.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(goals.toString(), color = Dorado, fontSize = 38.sp, fontWeight = FontWeight.Black)
            }
            FilledIconButton(
                onClick = { onChange(1) },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Cesped),
                modifier = Modifier.size(34.dp)
            ) { Icon(Icons.Filled.Add, "Más", tint = Color.White) }
        }
    }
}

@Composable
private fun EventRow(leading: @Composable () -> Unit, text: String, onRemove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Spacer(Modifier.width(10.dp))
        Text(text, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        IconButton(onClick = onRemove) { Icon(Icons.Filled.Close, contentDescription = "Quitar") }
    }
}

@Composable
private fun MinuteField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit).take(3)) },
        label = { Text("Minuto (opcional)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun GoalDialog(
    candidates: List<Player>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long?, Int?) -> Unit
) {
    var scorer by remember { mutableStateOf<Player?>(null) }
    var assist by remember { mutableStateOf<Player?>(null) }
    var minute by remember { mutableStateOf("") }
    val label: (Player?) -> String = { p -> p?.let { "#${it.number} ${it.name}" } ?: "Sin asistencia" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚽ Registrar gol") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectField(
                    label = "¿Quién anotó?",
                    selected = scorer,
                    options = candidates,
                    optionLabel = { "#${it.number} ${it.name}" },
                    onSelect = { scorer = it },
                    modifier = Modifier.fillMaxWidth()
                )
                SelectField(
                    label = "Asistencia",
                    selected = assist,
                    options = listOf<Player?>(null) + candidates.filter { it.id != scorer?.id },
                    optionLabel = label,
                    onSelect = { assist = it },
                    emptyText = "Sin asistencia",
                    modifier = Modifier.fillMaxWidth()
                )
                MinuteField(minute) { minute = it }
            }
        },
        confirmButton = {
            TextButton(
                enabled = scorer != null,
                onClick = { scorer?.let { onConfirm(it.id, assist?.id, minute.toIntOrNull()) } }
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CardDialog(
    red: Boolean,
    candidates: List<Player>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int?) -> Unit
) {
    var player by remember { mutableStateOf<Player?>(null) }
    var minute by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { CardIcon(red = red, modifier = Modifier.size(width = 22.dp, height = 30.dp)) },
        title = { Text(if (red) "Tarjeta roja" else "Tarjeta amarilla") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectField(
                    label = "Jugador",
                    selected = player,
                    options = candidates,
                    optionLabel = { "#${it.number} ${it.name}" },
                    onSelect = { player = it },
                    modifier = Modifier.fillMaxWidth()
                )
                MinuteField(minute) { minute = it }
            }
        },
        confirmButton = {
            TextButton(
                enabled = player != null,
                onClick = { player?.let { onConfirm(it.id, minute.toIntOrNull()) } },
                colors = ButtonDefaults.textButtonColors()
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
