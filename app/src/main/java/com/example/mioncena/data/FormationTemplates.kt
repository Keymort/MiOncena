package com.example.mioncena.data

/**
 * Esquemas de fútbol 11 con la posición inicial de cada jugador sobre la cancha.
 * Coordenadas: x de 0 a 1 (izquierda→derecha), y de 0 a 1 (ataque→portería propia).
 */
object FormationTemplates {

    private fun s(role: String, x: Float, y: Float) = FormationSlot(role, x, y)

    private val portero = s("POR", 0.50f, 0.92f)
    private val defensa4 = listOf(
        s("LI", 0.12f, 0.73f), s("DFC", 0.37f, 0.77f),
        s("DFC", 0.63f, 0.77f), s("LD", 0.88f, 0.73f)
    )
    private val defensa3 = listOf(
        s("DFC", 0.25f, 0.77f), s("DFC", 0.50f, 0.79f), s("DFC", 0.75f, 0.77f)
    )
    private val defensa5 = listOf(
        s("LI", 0.08f, 0.68f), s("DFC", 0.29f, 0.77f), s("DFC", 0.50f, 0.79f),
        s("DFC", 0.71f, 0.77f), s("LD", 0.92f, 0.68f)
    )

    val templates: Map<String, List<FormationSlot>> = linkedMapOf(
        "4-4-2" to listOf(portero) + defensa4 + listOf(
            s("EI", 0.12f, 0.48f), s("MC", 0.37f, 0.52f), s("MC", 0.63f, 0.52f), s("ED", 0.88f, 0.48f),
            s("DC", 0.36f, 0.22f), s("DC", 0.64f, 0.22f)
        ),
        "4-3-3" to listOf(portero) + defensa4 + listOf(
            s("MC", 0.25f, 0.50f), s("MCD", 0.50f, 0.57f), s("MC", 0.75f, 0.50f),
            s("EI", 0.15f, 0.25f), s("DC", 0.50f, 0.18f), s("ED", 0.85f, 0.25f)
        ),
        "4-2-3-1" to listOf(portero) + defensa4 + listOf(
            s("MCD", 0.35f, 0.58f), s("MCD", 0.65f, 0.58f),
            s("EI", 0.15f, 0.36f), s("MCO", 0.50f, 0.38f), s("ED", 0.85f, 0.36f),
            s("DC", 0.50f, 0.17f)
        ),
        "4-1-4-1" to listOf(portero) + defensa4 + listOf(
            s("MCD", 0.50f, 0.61f),
            s("EI", 0.12f, 0.43f), s("MC", 0.37f, 0.45f), s("MC", 0.63f, 0.45f), s("ED", 0.88f, 0.43f),
            s("DC", 0.50f, 0.18f)
        ),
        "4-5-1" to listOf(portero) + defensa4 + listOf(
            s("EI", 0.10f, 0.46f), s("MC", 0.30f, 0.50f), s("MCD", 0.50f, 0.56f),
            s("MC", 0.70f, 0.50f), s("ED", 0.90f, 0.46f),
            s("DC", 0.50f, 0.18f)
        ),
        "3-5-2" to listOf(portero) + defensa3 + listOf(
            s("LI", 0.08f, 0.48f), s("MC", 0.30f, 0.52f), s("MCD", 0.50f, 0.58f),
            s("MC", 0.70f, 0.52f), s("LD", 0.92f, 0.48f),
            s("DC", 0.36f, 0.22f), s("DC", 0.64f, 0.22f)
        ),
        "3-4-3" to listOf(portero) + defensa3 + listOf(
            s("LI", 0.10f, 0.50f), s("MC", 0.37f, 0.54f), s("MC", 0.63f, 0.54f), s("LD", 0.90f, 0.50f),
            s("EI", 0.15f, 0.25f), s("DC", 0.50f, 0.18f), s("ED", 0.85f, 0.25f)
        ),
        "5-3-2" to listOf(portero) + defensa5 + listOf(
            s("MC", 0.25f, 0.49f), s("MC", 0.50f, 0.53f), s("MC", 0.75f, 0.49f),
            s("DC", 0.36f, 0.22f), s("DC", 0.64f, 0.22f)
        )
    )

    val schemes: List<String> get() = templates.keys.toList()

    fun slotsFor(scheme: String): List<FormationSlot> = templates[scheme] ?: templates.getValue("4-4-2")
}
