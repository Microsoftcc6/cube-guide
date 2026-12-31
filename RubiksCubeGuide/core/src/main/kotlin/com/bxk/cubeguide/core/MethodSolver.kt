package com.bxk.cubeguide.core

enum class Method(val title: String) { BEGINNER("Beginner"), LBL("My LBL"), CFOP("CFOP 2-look"), FAST("Fastest") }

class SolveMove(val move: Move, val stage: String)

/** Human-style solving, white on the bottom: each stage is a search over that method's algorithms. */
object MethodSolver {
    private class Macro(alg: String) {
        val moves = Algorithm.parse(alg)
        private val from = Cube(String(CharArray(54) { (it + 40).toChar() })).apply(moves).facelets
            .map { it.code - 40 }.toIntArray()
        fun on(s: String) = String(CharArray(54) { s[from[it]] })
    }

    private val sides = listOf("R" to "F", "B" to "R", "L" to "B", "F" to "L")
    private val top = listOf("U", "U'", "U2").map { Macro(it) }
    private val faces = "URFDLB".flatMap { f -> listOf("", "'", "2").map { Macro("$f$it") } }
    private val triggers = top + sides.flatMap { (a, b) ->
        listOf("$a U $a'", "$a U' $a'", "$b' U $b", "$b' U' $b").map { Macro(it) }
    }
    private val inserts = top + sides.flatMap { (a, b) ->
        listOf("U $a U' $a' U' $b' U $b", "U' $b' U $b U $a U' $a'").map { Macro(it) }
    }
    private val cross = top + Macro("F R U R' U' F'")
    private val sune = top + Macro("R U R' U R U2 R'")
    private val permute = top + Macro("R' F R' B2 R F' R' B2 R2") + Macro("R U' R U R U R U' R' U' R2")

    private val place = top + Macro("U R U' L' U R' U' L")
    private val flip = Macro("x2")
    private val trigger = Macro("R U R' U' R U R' U'")
    private val bottom = Macro("D")

    /** Shortest macro sequence reaching the goal. */
    private fun search(start: String, macros: List<Macro>, goal: (String) -> Boolean): List<Macro>? {
        if (goal(start)) return emptyList()
        val seen = hashSetOf(start)
        val queue = ArrayDeque(listOf(start to emptyList<Macro>()))
        while (queue.isNotEmpty() && seen.size < 500_000) {
            val (s, path) = queue.removeFirst()
            for (m in macros) {
                val next = m.on(s)
                if (!seen.add(next)) continue
                if (goal(next)) return path + m
                queue.addLast(next to path + m)
            }
        }
        return null
    }

    fun solve(cube: Cube, method: Method): List<SolveMove>? {
        if (method == Method.FAST) return Solver.solve(cube)?.map { SolveMove(it, "Two-phase") }
        val upright = Solver.upright(cube) ?: return null
        var state = cube.apply(upright).facelets
        if (Validator.problem(state) != null) return null
        val result = upright.map { SolveMove(it, "Turn upright") }.toMutableList()
        val keep = mutableListOf<Set<Char>>()

        fun stage(name: String, macros: List<Macro>, extra: List<Int> = emptyList(), full: Boolean = false, also: (String) -> Boolean = { true }): Boolean {
            val slots = Validator.pieces.filter { p -> p.map { Cube.SOLVED[it] }.toSet() in keep }.flatten()
            // Hide pieces this stage does not care about, which keeps the search small.
            val shown = state.toCharArray()
            if (!full) Validator.pieces.forEach { p ->
                if (p.map { state[it] }.toSet() !in keep) p.forEach { shown[it] = '.' }
            }
            val start = String(shown)
            val path = search(start, macros) { s ->
                slots.all { s[it] == Cube.SOLVED[it] } && extra.all { s[it] == 'U' } && also(s)
            } ?: return false
            for (macro in path) {
                state = macro.on(state)
                result += macro.moves.map { SolveMove(it, name) }
            }
            return true
        }

        for (edge in listOf("DF", "DR", "DB", "DL")) {
            keep += edge.toSet()
            if (!stage("White cross", faces)) return null
        }
        val corners = listOf("DFR", "DRB", "DBL", "DLF").map { it.toSet() }
        val edges = listOf("FR", "BR", "BL", "FL").map { it.toSet() }
        if (method != Method.CFOP) {
            for (c in corners) { keep += c; if (!stage("White corners", triggers)) return null }
            for (e in edges) { keep += e; if (!stage("Middle edges", inserts)) return null }
        } else {
            for (i in 0..3) { keep += corners[i]; keep += edges[i]; if (!stage("F2L pair ${i + 1}", triggers)) return null }
        }
        val yellowEdges = listOf(1, 3, 5, 7)
        val yellow = yellowEdges + listOf(0, 2, 6, 8)
        if (!stage("Yellow cross", cross, yellowEdges, true)) return null
        if (method == Method.LBL) {
            fun perform(macro: Macro, name: String) {
                state = macro.on(state)
                result += macro.moves.map { SolveMove(it, name) }
            }
            keep += listOf("UF", "UR", "UB", "UL").map { it.toSet() }
            if (!stage("Match top edges", sune, yellowEdges, true)) return null
            val corner = Validator.pieces.filter { p -> p.size == 3 && p.any { it < 9 } }
            val placed = stage("Place corners", place, yellowEdges, true) { s ->
                corner.all { p -> p.map { s[it] }.toSet() == p.map { Cube.SOLVED[it] }.toSet() }
            }
            if (!placed) return null
            perform(flip, "Turn yellow to the bottom")
            repeat(4) {
                var tries = 0
                // Sticker 29 is the bottom face of the front-right corner.
                while (state[29] != 'U' && tries++ < 2) perform(trigger, "Twist corner: R U R' U'")
                perform(bottom, "Bring the next corner")
            }
            perform(flip, "Turn white back to the bottom")
        } else {
            if (!stage("Orient corners", sune, yellow, true)) return null
            keep.clear()
            keep += Validator.pieces.map { p -> p.map { Cube.SOLVED[it] }.toSet() }
            if (!stage("Permute last layer", permute, yellow, true)) return null
        }

        // Merge neighbouring turns of the same face.
        val merged = mutableListOf<SolveMove>()
        for (next in result) {
            val last = merged.lastOrNull()
            if (last == null || last.move.base != next.move.base) merged += next
            else {
                merged.removeAt(merged.lastIndex)
                val turns = (last.move.turns + next.move.turns) % 4
                if (turns != 0) merged += SolveMove(Move(next.move.base, turns), next.stage)
            }
        }
        return merged.takeIf { list -> cube.apply(list.map { it.move }).isSolved }
    }
}
