package com.example.mioncena.data

import androidx.room.TypeConverter
import java.util.Locale

/**
 * Convierte listas a texto para guardarlas en Room.
 * Se usa un formato simple ("rol|x|y|jugador;...") para no depender de librerías JSON.
 */
class Converters {

    @TypeConverter
    fun fromLongList(list: List<Long>): String = list.joinToString(",")

    @TypeConverter
    fun toLongList(value: String): List<Long> =
        if (value.isBlank()) emptyList() else value.split(",").mapNotNull { it.trim().toLongOrNull() }

    @TypeConverter
    fun fromSlots(slots: List<FormationSlot>): String = encodeSlots(slots)

    @TypeConverter
    fun toSlots(value: String): List<FormationSlot> = decodeSlots(value)

    companion object {
        fun encodeSlots(slots: List<FormationSlot>): String = slots.joinToString(";") { slot ->
            listOf(
                slot.role,
                String.format(Locale.US, "%.4f", slot.x),
                String.format(Locale.US, "%.4f", slot.y),
                slot.playerId?.toString() ?: ""
            ).joinToString("|")
        }

        fun decodeSlots(value: String): List<FormationSlot> {
            if (value.isBlank()) return emptyList()
            return value.split(";").mapNotNull { part ->
                val p = part.split("|")
                if (p.size < 3) return@mapNotNull null
                FormationSlot(
                    role = p[0],
                    x = p[1].toFloatOrNull() ?: 0.5f,
                    y = p[2].toFloatOrNull() ?: 0.5f,
                    playerId = p.getOrNull(3)?.toLongOrNull()
                )
            }
        }
    }
}
