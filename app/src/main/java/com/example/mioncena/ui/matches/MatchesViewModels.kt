package com.example.mioncena.ui.matches

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mioncena.data.EventType
import com.example.mioncena.data.Formation
import com.example.mioncena.data.Match
import com.example.mioncena.data.MatchEvent
import com.example.mioncena.data.Player
import com.example.mioncena.data.Repository
import com.example.mioncena.data.SeasonSummary
import com.example.mioncena.data.Stats
import com.example.mioncena.data.typeEnum
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

// ------------------------------------------------------------------
// Lista de partidos + resumen de temporada
// ------------------------------------------------------------------
data class Scorer(val player: Player, val goals: Int)

data class MatchesUiState(
    val teamName: String = "Mi Equipo",
    val matches: List<Match> = emptyList(),
    val goalsByMatch: Map<Long, List<MatchEvent>> = emptyMap(),
    val players: Map<Long, Player> = emptyMap(),
    val summary: SeasonSummary = SeasonSummary(),
    val topScorers: List<Scorer> = emptyList()
)

class MatchesViewModel(private val repository: Repository) : ViewModel() {

    val uiState: StateFlow<MatchesUiState> = combine(
        repository.matches, repository.events, repository.players, repository.teamName
    ) { matches, events, players, team ->
        val goals = events.filter { it.typeEnum == EventType.GOL }
        MatchesUiState(
            teamName = team,
            matches = matches,
            goalsByMatch = goals.groupBy { it.matchId },
            players = players.associateBy { it.id },
            summary = Stats.season(matches),
            topScorers = players
                .map { p -> Scorer(p, goals.count { it.playerId == p.id }) }
                .filter { it.goals > 0 }
                .sortedByDescending { it.goals }
                .take(3)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchesUiState())

    fun setTeamName(name: String) = repository.setTeamName(name)
}

// ------------------------------------------------------------------
// Registro / edición de una jornada
// ------------------------------------------------------------------
data class MatchEditState(
    val id: Long = 0,
    val matchday: String = "",
    val dateMillis: Long = todayUtcMillis(),
    val rival: String = "",
    val isHome: Boolean = true,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val formationId: Long? = null,
    val formationName: String? = null,
    val playerIds: Set<Long> = emptySet(),
    val refereeFee: String = "",
    val notes: String = "",
    val events: List<MatchEvent> = emptyList(),
    val isNew: Boolean = true,
    val rivalError: String? = null,
    val matchdayError: String? = null
) {
    val goalEventsCount: Int get() = events.count { it.typeEnum == EventType.GOL }
}

fun todayUtcMillis(): Long =
    LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

class MatchEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: Repository
) : ViewModel() {

    private val matchId: Long = savedStateHandle.get<Long>("matchId") ?: -1L
    private var original: Match? = null

    var state by mutableStateOf(MatchEditState(isNew = matchId <= 0))
        private set

    val players: StateFlow<List<Player>> =
        repository.players.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val formations: StateFlow<List<Formation>> =
        repository.formations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val teamName: StateFlow<String> = repository.teamName

    init {
        viewModelScope.launch {
            if (matchId > 0) {
                repository.getMatch(matchId)?.let { m ->
                    original = m
                    state = MatchEditState(
                        id = m.id,
                        matchday = m.matchday.toString(),
                        dateMillis = m.dateMillis,
                        rival = m.rival,
                        isHome = m.isHome,
                        goalsFor = m.goalsFor,
                        goalsAgainst = m.goalsAgainst,
                        formationId = m.formationId,
                        formationName = m.formationName,
                        playerIds = m.playerIds.toSet(),
                        refereeFee = if (m.refereeFee == 0.0) "" else formatMoneyInput(m.refereeFee),
                        notes = m.notes,
                        events = repository.getEvents(m.id),
                        isNew = false
                    )
                }
            } else {
                state = state.copy(matchday = repository.nextMatchday().toString())
            }
        }
    }

    // ---- Datos generales ----
    fun onMatchdayChange(v: String) {
        state = state.copy(matchday = v.filter { it.isDigit() }.take(3), matchdayError = null)
    }

    fun onDateChange(millis: Long) {
        state = state.copy(dateMillis = millis)
    }

    fun onRivalChange(v: String) {
        state = state.copy(rival = v, rivalError = null)
    }

    fun onHomeChange(home: Boolean) {
        state = state.copy(isHome = home)
    }

    fun onNotesChange(v: String) {
        state = state.copy(notes = v)
    }

    fun onRefereeFeeChange(v: String) {
        val clean = v.replace(',', '.').filter { it.isDigit() || it == '.' }
        if (clean.count { it == '.' } <= 1) state = state.copy(refereeFee = clean.take(8))
    }

    // ---- Marcador ----
    fun changeGoalsFor(delta: Int) {
        state = state.copy(goalsFor = (state.goalsFor + delta).coerceIn(0, 99))
    }

    fun changeGoalsAgainst(delta: Int) {
        state = state.copy(goalsAgainst = (state.goalsAgainst + delta).coerceIn(0, 99))
    }

    // ---- Formación y convocados ----
    fun selectFormation(formation: Formation?) {
        state = if (formation == null) {
            state.copy(formationId = null, formationName = null)
        } else {
            // Los jugadores de la formación se marcan como convocados automáticamente
            state.copy(
                formationId = formation.id,
                formationName = formation.name,
                playerIds = state.playerIds + formation.slots.mapNotNull { it.playerId }
            )
        }
    }

    fun togglePlayer(id: Long) {
        val ids = state.playerIds
        state = state.copy(playerIds = if (id in ids) ids - id else ids + id)
    }

    fun selectAllPlayers() {
        state = state.copy(playerIds = players.value.map { it.id }.toSet())
    }

    fun clearPlayers() {
        state = state.copy(playerIds = emptySet())
    }

    // ---- Eventos: goles y tarjetas ----
    fun addGoal(scorerId: Long, assistId: Long?, minute: Int?) {
        val events = state.events + MatchEvent(
            type = EventType.GOL.name,
            playerId = scorerId,
            assistPlayerId = assistId?.takeIf { it != scorerId },
            minute = minute
        )
        val goals = events.count { it.typeEnum == EventType.GOL }
        state = state.copy(
            events = events.sortedWith(compareBy(nullsLast<Int>()) { it.minute }),
            // Si hay más goles registrados que en el marcador, subir el marcador
            goalsFor = maxOf(state.goalsFor, goals),
            playerIds = state.playerIds + listOfNotNull(scorerId, assistId)
        )
    }

    fun addCard(playerId: Long, red: Boolean, minute: Int?) {
        val events = state.events + MatchEvent(
            type = if (red) EventType.ROJA.name else EventType.AMARILLA.name,
            playerId = playerId,
            minute = minute
        )
        state = state.copy(
            events = events.sortedWith(compareBy(nullsLast<Int>()) { it.minute }),
            playerIds = state.playerIds + playerId
        )
    }

    fun removeEvent(index: Int) {
        state = state.copy(events = state.events.filterIndexed { i, _ -> i != index })
    }

    // ---- Guardar / borrar ----
    fun save(onDone: () -> Unit) {
        val matchday = state.matchday.toIntOrNull()
        var ok = true
        if (matchday == null || matchday <= 0) {
            state = state.copy(matchdayError = "Número de jornada"); ok = false
        }
        if (state.rival.isBlank()) {
            state = state.copy(rivalError = "Escribe el nombre del rival"); ok = false
        }
        if (!ok || matchday == null) return

        val match = Match(
            id = state.id,
            matchday = matchday,
            dateMillis = state.dateMillis,
            rival = state.rival.trim(),
            isHome = state.isHome,
            goalsFor = state.goalsFor,
            goalsAgainst = state.goalsAgainst,
            formationId = state.formationId,
            formationName = state.formationName,
            refereeFee = state.refereeFee.toDoubleOrNull() ?: 0.0,
            playerIds = state.playerIds.toList(),
            notes = state.notes.trim()
        )
        viewModelScope.launch {
            repository.saveMatch(match, state.events)
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val m = original ?: return
        viewModelScope.launch {
            repository.deleteMatch(m)
            onDone()
        }
    }

    private fun formatMoneyInput(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
}
