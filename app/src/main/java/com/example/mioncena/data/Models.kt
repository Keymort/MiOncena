package com.example.mioncena.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Línea del campo a la que pertenece una posición (sirve para el color de la ficha). */
enum class Line { PORTERO, DEFENSA, MEDIO, DELANTERO }

/** Posiciones de fútbol 11. [short] es la abreviatura que se ve en la cancha. */
enum class PlayerPosition(val label: String, val short: String, val line: Line) {
    PORTERO("Portero", "POR", Line.PORTERO),
    DEFENSA_CENTRAL("Defensa central", "DFC", Line.DEFENSA),
    LATERAL_DERECHO("Lateral derecho", "LD", Line.DEFENSA),
    LATERAL_IZQUIERDO("Lateral izquierdo", "LI", Line.DEFENSA),
    MEDIOCENTRO_DEFENSIVO("Mediocentro defensivo", "MCD", Line.MEDIO),
    MEDIOCENTRO("Mediocentro", "MC", Line.MEDIO),
    MEDIAPUNTA("Mediapunta", "MCO", Line.MEDIO),
    EXTREMO_DERECHO("Extremo derecho", "ED", Line.DELANTERO),
    EXTREMO_IZQUIERDO("Extremo izquierdo", "EI", Line.DELANTERO),
    DELANTERO_CENTRO("Delantero centro", "DC", Line.DELANTERO);

    companion object {
        fun fromName(name: String?): PlayerPosition =
            entries.firstOrNull { it.name == name } ?: MEDIOCENTRO

        fun fromShort(short: String): PlayerPosition =
            entries.firstOrNull { it.short == short } ?: MEDIOCENTRO
    }
}

@Entity(tableName = "players")
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val number: Int,
    val position: String = PlayerPosition.MEDIOCENTRO.name,
    /** Ruta del archivo de la foto dentro del almacenamiento interno de la app. */
    val photoPath: String? = null
)

val Player.positionEnum: PlayerPosition get() = PlayerPosition.fromName(position)

/**
 * Un lugar dentro de la formación.
 * [x] va de 0 (banda izquierda) a 1 (banda derecha); [y] va de 0 (portería rival) a 1 (portería propia).
 */
data class FormationSlot(
    val role: String,
    val x: Float,
    val y: Float,
    val playerId: Long? = null
)

@Entity(tableName = "formations")
data class Formation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Esquema base, p. ej. "4-4-2". */
    val scheme: String,
    val slots: List<FormationSlot>
)

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Número de jornada. */
    val matchday: Int,
    /** Fecha en milisegundos (medianoche UTC del día del partido). */
    val dateMillis: Long,
    val rival: String,
    val isHome: Boolean = true,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val formationId: Long? = null,
    /** Copia del nombre de la formación por si después se borra. */
    val formationName: String? = null,
    /** Lo que se pagó de arbitraje en esta jornada. */
    val refereeFee: Double = 0.0,
    /** Jugadores que asistieron (convocados). */
    val playerIds: List<Long> = emptyList(),
    val notes: String = ""
)

val Match.result: MatchResult
    get() = when {
        goalsFor > goalsAgainst -> MatchResult.VICTORIA
        goalsFor < goalsAgainst -> MatchResult.DERROTA
        else -> MatchResult.EMPATE
    }

enum class MatchResult(val letter: String) { VICTORIA("G"), EMPATE("E"), DERROTA("P") }

enum class EventType(val label: String) {
    GOL("Gol"),
    AMARILLA("Tarjeta amarilla"),
    ROJA("Tarjeta roja")
}

@Entity(
    tableName = "match_events",
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class MatchEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long = 0,
    val type: String,
    /** Goleador o jugador amonestado. */
    val playerId: Long,
    /** Solo para goles: quién dio la asistencia. */
    val assistPlayerId: Long? = null,
    val minute: Int? = null
)

val MatchEvent.typeEnum: EventType
    get() = EventType.entries.firstOrNull { it.name == type } ?: EventType.GOL

/** Estadísticas acumuladas de un jugador (se calculan, no se guardan). */
data class PlayerStats(
    val matches: Int = 0,
    val goals: Int = 0,
    val assists: Int = 0,
    val yellows: Int = 0,
    val reds: Int = 0
)

/** Resumen de la temporada para el encabezado de Partidos. */
data class SeasonSummary(
    val played: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val totalRefereeFee: Double = 0.0
) {
    val points: Int get() = wins * 3 + draws
}

object Stats {
    fun playerStats(playerId: Long, matches: List<Match>, events: List<MatchEvent>): PlayerStats =
        PlayerStats(
            matches = matches.count { playerId in it.playerIds },
            goals = events.count { it.typeEnum == EventType.GOL && it.playerId == playerId },
            assists = events.count { it.typeEnum == EventType.GOL && it.assistPlayerId == playerId },
            yellows = events.count { it.typeEnum == EventType.AMARILLA && it.playerId == playerId },
            reds = events.count { it.typeEnum == EventType.ROJA && it.playerId == playerId }
        )

    fun season(matches: List<Match>): SeasonSummary = SeasonSummary(
        played = matches.size,
        wins = matches.count { it.result == MatchResult.VICTORIA },
        draws = matches.count { it.result == MatchResult.EMPATE },
        losses = matches.count { it.result == MatchResult.DERROTA },
        goalsFor = matches.sumOf { it.goalsFor },
        goalsAgainst = matches.sumOf { it.goalsAgainst },
        totalRefereeFee = matches.sumOf { it.refereeFee }
    )
}
