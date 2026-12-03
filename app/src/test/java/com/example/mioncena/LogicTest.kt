package com.example.mioncena

import com.example.mioncena.data.Converters
import com.example.mioncena.data.EventType
import com.example.mioncena.data.FormationSlot
import com.example.mioncena.data.FormationTemplates
import com.example.mioncena.data.Match
import com.example.mioncena.data.MatchEvent
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.Stats
import com.example.mioncena.ui.formations.FormationEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LogicTest {

    @Test
    fun todosLosEsquemasTienen11JugadoresYUnPortero() {
        FormationTemplates.templates.forEach { (scheme, slots) ->
            assertEquals("Esquema $scheme", 11, slots.size)
            assertEquals("Esquema $scheme", 1, slots.count { it.role == "POR" })
        }
    }

    @Test
    fun convertidorDeFormacionConservaLosDatos() {
        val slots = listOf(
            FormationSlot("POR", 0.5f, 0.92f, 7L),
            FormationSlot("DC", 0.35f, 0.2f, null)
        )
        val decoded = Converters.decodeSlots(Converters.encodeSlots(slots))
        assertEquals(2, decoded.size)
        assertEquals(7L, decoded[0].playerId)
        assertEquals(0.92f, decoded[0].y, 0.0001f)
        assertNull(decoded[1].playerId)
    }

    @Test
    fun resumenDeTemporadaCuentaPuntosYArbitraje() {
        val matches = listOf(
            Match(id = 1, matchday = 1, dateMillis = 0, rival = "A", goalsFor = 3, goalsAgainst = 1, refereeFee = 300.0),
            Match(id = 2, matchday = 2, dateMillis = 0, rival = "B", goalsFor = 1, goalsAgainst = 1, refereeFee = 250.0),
            Match(id = 3, matchday = 3, dateMillis = 0, rival = "C", goalsFor = 0, goalsAgainst = 2, refereeFee = 300.0)
        )
        val s = Stats.season(matches)
        assertEquals(1, s.wins)
        assertEquals(1, s.draws)
        assertEquals(1, s.losses)
        assertEquals(4, s.points)
        assertEquals(850.0, s.totalRefereeFee, 0.001)
    }

    @Test
    fun estadisticasDelJugadorCuentanGolesAsistenciasYTarjetas() {
        val matches = listOf(
            Match(id = 1, matchday = 1, dateMillis = 0, rival = "A", playerIds = listOf(10L, 11L)),
            Match(id = 2, matchday = 2, dateMillis = 0, rival = "B", playerIds = listOf(10L))
        )
        val events = listOf(
            MatchEvent(matchId = 1, type = EventType.GOL.name, playerId = 10L, assistPlayerId = 11L),
            MatchEvent(matchId = 2, type = EventType.GOL.name, playerId = 10L),
            MatchEvent(matchId = 2, type = EventType.AMARILLA.name, playerId = 10L)
        )
        val s = Stats.playerStats(10L, matches, events)
        assertEquals(2, s.matches)
        assertEquals(2, s.goals)
        assertEquals(1, s.yellows)
        assertEquals(1, Stats.playerStats(11L, matches, events).assists)
    }

    @Test
    fun acomodoAutomaticoPoneAlPorteroEnLaPorteria() {
        val players = listOf(
            Player(id = 1, name = "Delantero", number = 9, position = PlayerPosition.DELANTERO_CENTRO.name),
            Player(id = 2, name = "Portero", number = 1, position = PlayerPosition.PORTERO.name)
        )
        val result = FormationEditViewModel.autoAssign(FormationTemplates.slotsFor("4-3-3"), players)
        assertEquals(2L, result.first { it.role == "POR" }.playerId)
        assertEquals(1L, result.first { it.role == "DC" }.playerId)
    }
}
