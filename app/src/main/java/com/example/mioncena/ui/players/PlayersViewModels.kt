package com.example.mioncena.ui.players

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mioncena.data.PhotoStorage
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.PlayerStats
import com.example.mioncena.data.Repository
import com.example.mioncena.data.Stats
import com.example.mioncena.data.positionEnum
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ------------------------------------------------------------------
// Lista de jugadores (plantilla)
// ------------------------------------------------------------------
data class PlayersUiState(
    val players: List<Player> = emptyList(),
    val stats: Map<Long, PlayerStats> = emptyMap(),
    val loading: Boolean = true
)

class PlayersViewModel(repository: Repository) : ViewModel() {
    val uiState: StateFlow<PlayersUiState> =
        combine(repository.players, repository.matches, repository.events) { players, matches, events ->
            PlayersUiState(
                players = players,
                stats = players.associate { it.id to Stats.playerStats(it.id, matches, events) },
                loading = false
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlayersUiState())
}

// ------------------------------------------------------------------
// Alta / edición de un jugador
// ------------------------------------------------------------------
data class PlayerEditState(
    val id: Long = 0,
    val name: String = "",
    val number: String = "",
    val position: PlayerPosition = PlayerPosition.MEDIOCENTRO,
    val photoPath: String? = null,
    val stats: PlayerStats? = null,
    val isNew: Boolean = true,
    val loadingPhoto: Boolean = false,
    val nameError: String? = null,
    val numberError: String? = null,
    val message: String? = null
)

class PlayerEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: Repository,
    private val app: Application
) : ViewModel() {

    private val playerId: Long = savedStateHandle.get<Long>("playerId") ?: -1L

    var state by mutableStateOf(PlayerEditState(isNew = playerId <= 0))
        private set

    private var original: Player? = null
    private var others: List<Player> = emptyList()
    private var finished = false

    init {
        viewModelScope.launch {
            val all = repository.players.first()
            others = all.filter { it.id != playerId }
            if (playerId > 0) {
                repository.getPlayer(playerId)?.let { p ->
                    original = p
                    val stats = Stats.playerStats(p.id, repository.matches.first(), repository.events.first())
                    state = state.copy(
                        id = p.id,
                        name = p.name,
                        number = p.number.toString(),
                        position = p.positionEnum,
                        photoPath = p.photoPath,
                        stats = stats,
                        isNew = false
                    )
                }
            } else {
                // Sugerir el primer número libre
                val free = (1..99).firstOrNull { n -> all.none { it.number == n } }
                state = state.copy(number = free?.toString() ?: "")
            }
        }
    }

    fun onNameChange(value: String) {
        state = state.copy(name = value, nameError = null)
    }

    fun onNumberChange(value: String) {
        state = state.copy(number = value.filter { it.isDigit() }.take(2), numberError = null)
    }

    fun onPositionChange(position: PlayerPosition) {
        state = state.copy(position = position)
    }

    fun onPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            state = state.copy(loadingPhoto = true)
            val path = PhotoStorage.saveFromUri(app, uri)
            if (path != null) {
                discardPendingPhoto()
                state = state.copy(photoPath = path, loadingPhoto = false)
            } else {
                state = state.copy(loadingPhoto = false, message = "No se pudo cargar la foto")
            }
        }
    }

    fun removePhoto() {
        discardPendingPhoto()
        state = state.copy(photoPath = null)
    }

    fun messageShown() {
        state = state.copy(message = null)
    }

    /** Borra la foto temporal si todavía no se ha guardado en la BD. */
    private fun discardPendingPhoto() {
        val current = state.photoPath
        if (current != null && current != original?.photoPath) PhotoStorage.delete(current)
    }

    fun save(onDone: () -> Unit) {
        val name = state.name.trim()
        val number = state.number.toIntOrNull()
        var ok = true
        if (name.isEmpty()) {
            state = state.copy(nameError = "Escribe el nombre del jugador"); ok = false
        }
        if (number == null || number !in 0..99) {
            state = state.copy(numberError = "Número del 0 al 99"); ok = false
        } else {
            others.firstOrNull { it.number == number }?.let { other ->
                state = state.copy(numberError = "El #$number ya lo usa ${other.name}"); ok = false
            }
        }
        if (!ok || number == null) return

        viewModelScope.launch {
            repository.savePlayer(
                Player(
                    id = state.id,
                    name = name,
                    number = number,
                    position = state.position.name,
                    photoPath = state.photoPath
                )
            )
            // Si se cambió la foto, borrar la anterior
            val old = original?.photoPath
            if (old != null && old != state.photoPath) PhotoStorage.delete(old)
            finished = true
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val p = original ?: return
        viewModelScope.launch {
            discardPendingPhoto()
            repository.deletePlayer(p)
            finished = true
            onDone()
        }
    }

    override fun onCleared() {
        // Si salió sin guardar, no dejar fotos huérfanas
        if (!finished) discardPendingPhoto()
        super.onCleared()
    }
}
