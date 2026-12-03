package com.example.mioncena.ui.formations

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mioncena.data.Formation
import com.example.mioncena.data.FormationSlot
import com.example.mioncena.data.FormationTemplates
import com.example.mioncena.data.Line
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.Repository
import com.example.mioncena.data.positionEnum
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ------------------------------------------------------------------
// Lista de formaciones
// ------------------------------------------------------------------
data class FormationsUiState(
    val formations: List<Formation> = emptyList(),
    val players: Map<Long, Player> = emptyMap()
)

class FormationsViewModel(repository: Repository) : ViewModel() {
    val uiState: StateFlow<FormationsUiState> =
        combine(repository.formations, repository.players) { f, p ->
            FormationsUiState(f, p.associateBy { it.id })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FormationsUiState())
}

// ------------------------------------------------------------------
// Editor de formación sobre la cancha
// ------------------------------------------------------------------
data class FormationEditState(
    val id: Long = 0,
    val name: String = "",
    val scheme: String = "4-4-2",
    val slots: List<FormationSlot> = FormationTemplates.slotsFor("4-4-2"),
    val isNew: Boolean = true
)

class FormationEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: Repository
) : ViewModel() {

    private val formationId: Long = savedStateHandle.get<Long>("formationId") ?: -1L
    private var original: Formation? = null

    var state by mutableStateOf(FormationEditState(isNew = formationId <= 0))
        private set

    val players: StateFlow<List<Player>> =
        repository.players.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        if (formationId > 0) {
            viewModelScope.launch {
                repository.getFormation(formationId)?.let { f ->
                    original = f
                    state = FormationEditState(f.id, f.name, f.scheme, f.slots, isNew = false)
                }
            }
        }
    }

    fun onNameChange(value: String) {
        state = state.copy(name = value)
    }

    /** Cambia el esquema y conserva a los jugadores ya asignados en el mismo orden. */
    fun selectScheme(scheme: String) {
        val template = FormationTemplates.slotsFor(scheme)
        val old = state.slots
        state = state.copy(
            scheme = scheme,
            slots = template.mapIndexed { i, s -> s.copy(playerId = old.getOrNull(i)?.playerId) }
        )
    }

    /** Arrastrar una ficha: mueve el lugar [index] en fracciones del tamaño de la cancha. */
    fun moveSlotBy(index: Int, dx: Float, dy: Float) {
        state = state.copy(slots = state.slots.mapIndexed { i, s ->
            if (i == index) s.copy(
                x = (s.x + dx).coerceIn(0.05f, 0.95f),
                y = (s.y + dy).coerceIn(0.04f, 0.96f)
            ) else s
        })
    }

    /** Cambia el rol (abreviatura) de un lugar, p. ej. de "MC" a "MCO". */
    fun setRole(index: Int, role: String) {
        state = state.copy(slots = state.slots.mapIndexed { i, s -> if (i == index) s.copy(role = role) else s })
    }

    /** Pone a un jugador en un lugar; si ya estaba en otro lugar, lo quita de ahí. */
    fun assign(index: Int, playerId: Long?) {
        state = state.copy(slots = state.slots.mapIndexed { i, s ->
            when {
                i == index -> s.copy(playerId = playerId)
                playerId != null && s.playerId == playerId -> s.copy(playerId = null)
                else -> s
            }
        })
    }

    /** Regresa las fichas a su lugar original del esquema (sin quitar jugadores). */
    fun resetPositions() {
        val template = FormationTemplates.slotsFor(state.scheme)
        state = state.copy(slots = state.slots.mapIndexed { i, s ->
            template.getOrNull(i)?.let { t -> s.copy(x = t.x, y = t.y, role = t.role) } ?: s
        })
    }

    fun clearPlayers() {
        state = state.copy(slots = state.slots.map { it.copy(playerId = null) })
    }

    /** Acomoda automáticamente a la plantilla según la posición de cada jugador. */
    fun autoFill() {
        state = state.copy(slots = autoAssign(state.slots, players.value))
    }

    fun save(onDone: () -> Unit) {
        val name = state.name.trim().ifBlank { "Formación ${state.scheme}" }
        viewModelScope.launch {
            repository.saveFormation(Formation(state.id, name, state.scheme, state.slots))
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val f = original ?: return
        viewModelScope.launch {
            repository.deleteFormation(f)
            onDone()
        }
    }

    companion object {
        /**
         * Llena los lugares vacíos: primero con jugadores de la misma posición,
         * luego de la misma línea y al final con cualquiera disponible.
         */
        fun autoAssign(slots: List<FormationSlot>, players: List<Player>): List<FormationSlot> {
            val used = slots.mapNotNull { it.playerId }.toMutableSet()
            val result = slots.toMutableList()

            fun fill(match: (FormationSlot, Player) -> Boolean) {
                result.forEachIndexed { i, slot ->
                    if (slot.playerId == null) {
                        val p = players.firstOrNull { it.id !in used && match(slot, it) }
                        if (p != null) {
                            result[i] = slot.copy(playerId = p.id)
                            used += p.id
                        }
                    }
                }
            }
            fill { s, p -> p.positionEnum.short == s.role }
            fill { s, p -> p.positionEnum.line == PlayerPosition.fromShort(s.role).line }
            fill { s, p -> PlayerPosition.fromShort(s.role).line != Line.PORTERO && p.positionEnum.line != Line.PORTERO }
            return result
        }
    }
}
