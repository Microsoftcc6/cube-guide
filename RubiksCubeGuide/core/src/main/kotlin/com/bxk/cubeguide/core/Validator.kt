package com.bxk.cubeguide.core

/** Checks that entered colors form a reachable cube (white-top, green-front centers). */
object Validator {
    internal val pieces: List<List<Int>> = (0 until 54)
        .groupBy { stickerAt(it).first }.values.filter { it.size > 1 }.map { group ->
            // Reference sticker first: U/D, otherwise F/B. Corners keep one winding.
            val s = group.sortedBy { listOf(0, 2, 1, 0, 2, 1)[it / 9] }
            if (s.size == 3) {
                val (a, b, c) = s.map { stickerAt(it).second }
                if (a.dot(b.cross(c)) < 0) listOf(s[0], s[2], s[1]) else s
            } else s
        }

    internal val edgeOrder: List<Int> = pieces.filter { it.size == 2 }
        .let { e -> e.indices.sortedBy { i -> if (e[i].none { it / 9 == 0 || it / 9 == 3 }) 1 else 0 } }

    /** Piece and orientation in each slot of a valid cube. */
    internal fun decode(f: String, size: Int): Pair<IntArray, IntArray> {
        val slots = pieces.filter { it.size == size }
        val home = slots.map { s -> s.map { Cube.SOLVED[it] } }
        val found = slots.map { slot ->
            val seen = slot.map { f[it] }
            home.indices.flatMap { p -> (0 until size).map { p to it } }
                .first { (p, r) -> List(size) { home[p][(it + r) % size] } == seen }
        }
        return found.map { it.first }.toIntArray() to found.map { it.second }.toIntArray()
    }

    /** Returns null when valid, otherwise what is wrong. */
    fun problem(f: String): String? {
        if (f.length != 54 || f.any { it !in "URFDLB" }) return "Fill in every sticker."
        if ("URFDLB".any { c -> f.count { it == c } != 9 }) return "Each color must appear exactly 9 times."
        if ((0..5).any { f[it * 9 + 4] != "URFDLB"[it] }) return "The center colors are wrong."
        for (size in listOf(3, 2)) {
            val slots = pieces.filter { it.size == size }
            val home = slots.map { s -> s.map { Cube.SOLVED[it] } }
            var twist = 0
            val found = slots.map { slot ->
                val seen = slot.map { f[it] }
                val match = home.indices.flatMap { p -> (0 until size).map { p to it } }
                    .find { (p, r) -> List(size) { home[p][(it + r) % size] } == seen }
                    ?: return "A piece has an impossible color combination."
                twist += match.second
                match.first
            }
            if (found.toSet().size != found.size) return "The same piece appears twice."
            if (twist % size != 0) return if (size == 3) "A corner is twisted." else "An edge is flipped."
        }
        if (parity(f, 3) != parity(f, 2)) return "Two pieces are swapped."
        return null
    }

    private fun parity(f: String, size: Int): Int {
        val slots = pieces.filter { it.size == size }
        val home = slots.map { s -> s.map { Cube.SOLVED[it] }.toSet() }
        val perm = slots.map { s -> home.indexOf(s.map { f[it] }.toSet()) }
        return perm.indices.sumOf { i -> (i + 1 until perm.size).count { perm[i] > perm[it] } } % 2
    }
}
