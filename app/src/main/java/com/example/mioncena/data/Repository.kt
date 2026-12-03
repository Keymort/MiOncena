package com.example.mioncena.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Punto único de acceso a los datos del equipo (patrón Repository de MVVM). */
class Repository(
    private val db: AppDatabase,
    private val context: Context
) {
    private val playerDao = db.playerDao()
    private val formationDao = db.formationDao()
    private val matchDao = db.matchDao()

    // ---------- Jugadores ----------
    val players: Flow<List<Player>> = playerDao.observeAll()
    suspend fun getPlayer(id: Long) = playerDao.getById(id)
    suspend fun savePlayer(player: Player): Long =
        if (player.id == 0L) playerDao.insert(player) else {
            playerDao.update(player); player.id
        }

    suspend fun deletePlayer(player: Player) {
        playerDao.delete(player)
        PhotoStorage.delete(player.photoPath)
    }

    // ---------- Formaciones ----------
    val formations: Flow<List<Formation>> = formationDao.observeAll()
    suspend fun getFormation(id: Long) = formationDao.getById(id)
    suspend fun saveFormation(formation: Formation): Long =
        if (formation.id == 0L) formationDao.insert(formation) else {
            formationDao.update(formation); formation.id
        }

    suspend fun deleteFormation(formation: Formation) = formationDao.delete(formation)

    // ---------- Partidos ----------
    val matches: Flow<List<Match>> = matchDao.observeAll()
    val events: Flow<List<MatchEvent>> = matchDao.observeAllEvents()
    suspend fun getMatch(id: Long) = matchDao.getById(id)
    suspend fun getEvents(matchId: Long) = matchDao.getEvents(matchId)
    suspend fun nextMatchday(): Int = matchDao.maxMatchday() + 1
    suspend fun saveMatch(match: Match, events: List<MatchEvent>): Long =
        matchDao.saveWithEvents(match, events)

    suspend fun deleteMatch(match: Match) {
        matchDao.deleteEvents(match.id)
        matchDao.delete(match)
    }

    // ---------- Nombre del equipo ----------
    private val prefs = context.getSharedPreferences("mioncena_prefs", Context.MODE_PRIVATE)
    private val _teamName = MutableStateFlow(prefs.getString(KEY_TEAM, "Mi Equipo") ?: "Mi Equipo")
    val teamName: StateFlow<String> = _teamName.asStateFlow()

    fun setTeamName(name: String) {
        val clean = name.trim().ifBlank { "Mi Equipo" }
        prefs.edit().putString(KEY_TEAM, clean).apply()
        _teamName.value = clean
    }

    companion object {
        private const val KEY_TEAM = "team_name"
    }
}
