package com.example.mioncena.ui.formations

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraintsScope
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mioncena.data.Formation
import com.example.mioncena.data.FormationSlot
import com.example.mioncena.data.FormationTemplates
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.positionEnum
import com.example.mioncena.ui.AppViewModelProvider
import com.example.mioncena.ui.components.FutTopBar
import com.example.mioncena.ui.components.Pill
import com.example.mioncena.ui.components.PlayerAvatar
import com.example.mioncena.ui.components.PlayerToken
import com.example.mioncena.ui.components.SectionTitle
import com.example.mioncena.ui.components.SoccerField
import com.example.mioncena.ui.components.lineColor
import com.example.mioncena.ui.components.roleColor
import com.example.mioncena.ui.players.EmptyState
import com.example.mioncena.ui.theme.CespedOscuro
import com.example.mioncena.ui.theme.Dorado

// ==================================================================
// Lista de formaciones
// ==================================================================
@Composable
fun FormationsScreen(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: FormationsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { FutTopBar(title = "Formaciones") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = Dorado,
                contentColor = Color.Black,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Formación") }
            )
        }
    ) { inner ->
        if (state.formations.isEmpty()) {
            EmptyState(
                "Crea tu primera formación de fútbol 11:\nelige el esquema y acomoda a tus jugadores en la cancha.",
                Modifier.padding(inner)
            )
        } else {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.formations, key = { it.id }) { f ->
                    FormationCard(f, state.players) { onOpen(f.id) }
                }
            }
        }
    }
}

@Composable
private fun FormationCard(formation: Formation, players: Map<Long, Player>, onClick: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MiniField(formation.slots, Modifier.width(96.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(formation.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Pill(formation.scheme, CespedOscuro)
                Spacer(Modifier.height(8.dp))
                val assigned = formation.slots.count { slot -> slot.playerId?.let { players.containsKey(it) } == true }
                Text(
                    "$assigned/11 jugadores asignados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val gk = formation.slots.firstOrNull { it.role == "POR" }?.playerId?.let { players[it] }
                if (gk != null) {
                    Text(
                        "Portero: ${gk.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Cancha pequeña con puntos de colores; se usa en listas y en el registro de partidos. */
@Composable
fun MiniField(slots: List<FormationSlot>, modifier: Modifier = Modifier) {
    SoccerField(modifier) {
        val dot = maxWidth * 0.1f
        slots.forEach { s ->
            Box(
                Modifier
                    .offset(x = maxWidth * s.x - dot / 2, y = maxHeight * s.y - dot / 2)
                    .size(dot)
                    .clip(CircleShape)
                    .background(if (s.playerId != null) roleColor(s.role) else Color.White.copy(alpha = 0.6f))
            )
        }
    }
}

/** Cancha con las fichas de los jugadores (solo lectura). */
@Composable
fun LineupField(slots: List<FormationSlot>, players: Map<Long, Player>, modifier: Modifier = Modifier) {
    SoccerField(modifier) {
        val token = tokenSizeFor(maxWidth)
        slots.forEach { s ->
            PlayerToken(
                player = s.playerId?.let { players[it] },
                role = s.role,
                size = token,
                modifier = Modifier.offset(x = maxWidth * s.x - token, y = maxHeight * s.y - token / 2)
            )
        }
    }
}

private fun tokenSizeFor(fieldWidth: Dp): Dp = (fieldWidth * 0.12f).coerceIn(30.dp, 54.dp)

// ==================================================================
// Editor de formación
// ==================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationEditScreen(
    onBack: () -> Unit,
    viewModel: FormationEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    val players by viewModel.players.collectAsStateWithLifecycle()
    val playersById = players.associateBy { it.id }
    var editingSlot by rememberSaveable { mutableStateOf<Int?>(null) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            FutTopBar(
                title = if (state.isNew) "Nueva formación" else "Editar formación",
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
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Nombre de la formación") },
                placeholder = { Text("Ej. Titular, Ofensiva, Contra el líder…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionTitle("Esquema")
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormationTemplates.schemes.forEach { scheme ->
                    FilterChip(
                        selected = state.scheme == scheme,
                        onClick = { viewModel.selectScheme(scheme) },
                        label = { Text(scheme, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CespedOscuro,
                            selectedLabelColor = Dorado
                        )
                    )
                }
            }

            SectionTitle("Alineación")
            Text(
                "Toca una ficha para elegir al jugador · Mantén y arrastra para moverla",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            // ---- Cancha editable ----
            SoccerField(Modifier.fillMaxWidth()) {
                EditableTokens(
                    slots = state.slots,
                    players = playersById,
                    selected = editingSlot,
                    onTap = { editingSlot = it },
                    onDrag = viewModel::moveSlotBy
                )
            }

            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = viewModel::autoFill,
                    label = { Text("Acomodar automático") },
                    leadingIcon = { Icon(Icons.Filled.AutoFixHigh, null, Modifier.size(18.dp)) }
                )
                AssistChip(
                    onClick = viewModel::resetPositions,
                    label = { Text("Reiniciar posiciones") },
                    leadingIcon = { Icon(Icons.Filled.RestartAlt, null, Modifier.size(18.dp)) }
                )
                AssistChip(
                    onClick = viewModel::clearPlayers,
                    label = { Text("Vaciar") },
                    leadingIcon = { Icon(Icons.Filled.PersonOff, null, Modifier.size(18.dp)) }
                )
            }

            // ---- Banca ----
            val inField = state.slots.mapNotNull { it.playerId }.toSet()
            val bench = players.filter { it.id !in inField }
            SectionTitle("Banca (${bench.size})")
            if (players.isEmpty()) {
                Text(
                    "Primero registra jugadores en la pestaña Plantilla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (bench.isEmpty()) {
                Text("Todos tus jugadores están en la cancha.", style = MaterialTheme.typography.bodyMedium)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bench.forEach { p ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(64.dp)
                        ) {
                            PlayerAvatar(p, 44.dp)
                            Text(p.name, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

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
                Text("Guardar formación")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    editingSlot?.let { index ->
        val slot = state.slots.getOrNull(index)
        if (slot != null) {
            SlotDialog(
                slot = slot,
                players = players,
                slots = state.slots,
                onRoleChange = { viewModel.setRole(index, it) },
                onPick = { id ->
                    viewModel.assign(index, id)
                    editingSlot = null
                },
                onDismiss = { editingSlot = null }
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminar formación") },
            text = { Text("¿Eliminar \"${state.name}\"? Los partidos que la usaron conservarán su nombre.") },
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
private fun BoxWithConstraintsScope.EditableTokens(
    slots: List<FormationSlot>,
    players: Map<Long, Player>,
    selected: Int?,
    onTap: (Int) -> Unit,
    onDrag: (Int, Float, Float) -> Unit
) {
    val token = tokenSizeFor(maxWidth)
    val widthPx = constraints.maxWidth.toFloat()
    val heightPx = constraints.maxHeight.toFloat()
    slots.forEachIndexed { index, s ->
        PlayerToken(
            player = s.playerId?.let { players[it] },
            role = s.role,
            size = token,
            highlighted = selected == index,
            modifier = Modifier
                .offset(x = maxWidth * s.x - token, y = maxHeight * s.y - token / 2)
                .pointerInput(index, widthPx, heightPx) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        onDrag(index, drag.x / widthPx, drag.y / heightPx)
                    }
                }
                .clickable { onTap(index) }
        )
    }
}

/** Diálogo para escoger el jugador (y el rol) de un lugar de la cancha. */
@Composable
private fun SlotDialog(
    slot: FormationSlot,
    players: List<Player>,
    slots: List<FormationSlot>,
    onRoleChange: (String) -> Unit,
    onPick: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val role = PlayerPosition.fromShort(slot.role)
    // Primero los de la posición del lugar, luego los de su línea, luego el resto
    val sorted = players.sortedWith(
        compareByDescending<Player> { it.positionEnum == role }
            .thenByDescending { it.positionEnum.line == role.line }
            .thenBy { it.number }
    )
    val placedIn = slots.mapNotNull { s -> s.playerId?.let { it to s.role } }.toMap()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lugar: ${role.label}") },
        text = {
            Column {
                Text("Rol en la cancha", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayerPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = slot.role == pos.short,
                            onClick = { onRoleChange(pos.short) },
                            label = { Text(pos.short) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = lineColor(pos.line),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                HorizontalDivider()
                if (players.isEmpty()) {
                    Text(
                        "No hay jugadores registrados todavía.",
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                LazyColumn(Modifier.heightIn(max = 340.dp)) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onPick(null) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.PersonOff, null)
                            Spacer(Modifier.width(12.dp))
                            Text("Dejar vacío")
                        }
                    }
                    items(sorted, key = { it.id }) { p ->
                        val isCurrent = p.id == slot.playerId
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) Dorado.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { onPick(p.id) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerAvatar(p, 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("#${p.number} ${p.name}", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(p.positionEnum.label, fontSize = 12.sp)
                            }
                            placedIn[p.id]?.let { r ->
                                if (!isCurrent) Pill("en $r", roleColor(r))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}
