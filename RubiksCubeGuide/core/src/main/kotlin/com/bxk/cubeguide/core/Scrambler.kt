package com.bxk.cubeguide.core

import kotlin.random.Random

object Scrambler {
    /** Random face turns (not a random-state scramble). */
    fun generate(length: Int = 20, random: Random = Random.Default): List<Move> {
        val moves = mutableListOf<Move>()
        while (moves.size < length) {
            val face = random.nextInt(6)
            val last = moves.lastOrNull()?.base?.ordinal
            val before = moves.getOrNull(moves.size - 2)?.base?.ordinal
            // No repeated face, and no third turn in a row on one axis.
            if (face == last || (last != null && before != null && face % 3 == last % 3 && face % 3 == before % 3)) continue
            moves += Move(Base.values()[face], random.nextInt(1, 4))
        }
        return moves
    }
}
