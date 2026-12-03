package com.example.mioncena.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY number ASC, name ASC")
    fun observeAll(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun getById(id: Long): Player?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: Player): Long

    @Update
    suspend fun update(player: Player)

    @Delete
    suspend fun delete(player: Player)
}

@Dao
interface FormationDao {
    @Query("SELECT * FROM formations ORDER BY name ASC")
    fun observeAll(): Flow<List<Formation>>

    @Query("SELECT * FROM formations WHERE id = :id")
    suspend fun getById(id: Long): Formation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(formation: Formation): Long

    @Update
    suspend fun update(formation: Formation)

    @Delete
    suspend fun delete(formation: Formation)
}

@Dao
abstract class MatchDao {
    @Query("SELECT * FROM matches ORDER BY matchday DESC, dateMillis DESC")
    abstract fun observeAll(): Flow<List<Match>>

    @Query("SELECT * FROM matches WHERE id = :id")
    abstract suspend fun getById(id: Long): Match?

    @Query("SELECT * FROM match_events")
    abstract fun observeAllEvents(): Flow<List<MatchEvent>>

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY minute ASC, id ASC")
    abstract suspend fun getEvents(matchId: Long): List<MatchEvent>

    @Query("SELECT COALESCE(MAX(matchday), 0) FROM matches")
    abstract suspend fun maxMatchday(): Int

    @Insert
    abstract suspend fun insert(match: Match): Long

    @Update
    abstract suspend fun update(match: Match)

    @Delete
    abstract suspend fun delete(match: Match)

    @Query("DELETE FROM match_events WHERE matchId = :matchId")
    abstract suspend fun deleteEvents(matchId: Long)

    @Insert
    abstract suspend fun insertEvents(events: List<MatchEvent>)

    /** Guarda el partido y reemplaza todos sus eventos en una sola transacción. */
    @Transaction
    open suspend fun saveWithEvents(match: Match, events: List<MatchEvent>): Long {
        val id = if (match.id == 0L) insert(match) else {
            update(match); match.id
        }
        deleteEvents(id)
        insertEvents(events.map { it.copy(id = 0, matchId = id) })
        return id
    }
}
