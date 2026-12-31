package com.bxk.cubeguide.core

/** Two-phase (Kociemba style) solver. Solutions are short, not always optimal. */
object Solver {
    private class Turn(val cp: IntArray, val co: IntArray, val ep: IntArray, val eo: IntArray)

    private val moves = (0 until 18).map { Move(Base.values()[it / 3], it % 3 + 1) }
    private val all = IntArray(18) { it }
    private val half = all.filter { it / 3 % 3 == 0 || it % 3 == 1 }.toIntArray()

    private fun read(f: String): Turn {
        val (cp, co) = Validator.decode(f, 3)
        val (p, o) = Validator.decode(f, 2)
        // Put the four middle-slice edges last.
        val order = Validator.edgeOrder
        return Turn(cp, co, IntArray(12) { order.indexOf(p[order[it]]) }, IntArray(12) { o[order[it]] })
    }

    private val turns by lazy { moves.map { read(Cube().apply(it).facelets) } }

    private fun act(v: IntArray, p: IntArray, o: IntArray?, mod: Int) =
        IntArray(v.size) { if (o == null) v[p[it]] else (v[p[it]] + o[it]) % mod }

    private fun key(v: IntArray) = v.fold(0L) { k, x -> k * 13 + x }

    /** Numbers every value of one coordinate; 0 is solved. */
    private class Coord(start: IntArray, allowed: IntArray, step: (IntArray, Int) -> IntArray) {
        val ids = HashMap<Long, Int>()
        val next: IntArray
        val size: Int

        init {
            val states = mutableListOf(start)
            ids[key(start)] = 0
            val table = mutableListOf<IntArray>()
            var i = 0
            while (i < states.size) {
                val row = IntArray(18)
                for (m in allowed) {
                    val s = step(states[i], m)
                    row[m] = ids.getOrPut(key(s)) { states.add(s); states.size - 1 }
                }
                table.add(row)
                i++
            }
            size = states.size
            next = IntArray(size * 18) { table[it / 18][it % 18] }
        }

        fun id(v: IntArray) = ids.getValue(key(v))
    }

    /** Fewest moves to solve a pair of coordinates. */
    private class Prune(val a: Coord, val b: Coord, allowed: IntArray) {
        val depth = ByteArray(a.size * b.size) { -1 }

        init {
            depth[0] = 0
            var d = 0
            var found = true
            while (found) {
                found = false
                for (i in depth.indices) if (depth[i].toInt() == d) for (m in allowed) {
                    val j = a.next[i / b.size * 18 + m] * b.size + b.next[i % b.size * 18 + m]
                    if (depth[j] < 0) { depth[j] = (d + 1).toByte(); found = true }
                }
                d++
            }
        }

        operator fun get(x: Int, y: Int) = depth[x * b.size + y].toInt()
    }

    private val solvedSlice = IntArray(12) { if (it >= 8) 1 else 0 }
    private val twist by lazy { Coord(IntArray(8), all) { v, m -> act(v, turns[m].cp, turns[m].co, 3) } }
    private val flip by lazy { Coord(IntArray(12), all) { v, m -> act(v, turns[m].ep, turns[m].eo, 2) } }
    private val slice by lazy { Coord(solvedSlice, all) { v, m -> act(v, turns[m].ep, null, 0) } }
    private val corners by lazy { Coord(IntArray(8) { it }, half) { v, m -> act(v, turns[m].cp, null, 0) } }
    private val edges by lazy { Coord(IntArray(8) { it }, half) { v, m -> IntArray(8) { v[turns[m].ep[it]] } } }
    private val middle by lazy { Coord(IntArray(4) { it }, half) { v, m -> IntArray(4) { v[turns[m].ep[it + 8] - 8] } } }
    private val p1 by lazy { Prune(twist, slice, all) }
    private val p2 by lazy { Prune(flip, slice, all) }
    private val p3 by lazy { Prune(corners, middle, half) }
    private val p4 by lazy { Prune(edges, middle, half) }

    private fun allowedAfter(m: Int, path: List<Int>): Boolean {
        val last = path.lastOrNull()?.div(3) ?: return true
        val face = m / 3
        return face != last && !(face % 3 == last % 3 && face < last)
    }

    private fun second(c: Int, e: Int, s: Int, left: Int, path: MutableList<Int>): Boolean {
        if (p3[c, s] > left || p4[e, s] > left) return false
        if (left == 0) return true
        for (m in half) if (allowedAfter(m, path)) {
            path.add(m)
            if (second(corners.next[c * 18 + m], edges.next[e * 18 + m], middle.next[s * 18 + m], left - 1, path)) return true
            path.removeAt(path.lastIndex)
        }
        return false
    }

    private fun first(start: Turn, t: Int, f: Int, s: Int, left: Int, path: MutableList<Int>): Boolean {
        if (p1[t, s] > left || p2[f, s] > left) return false
        if (left == 0) {
            var cp = start.cp
            var ep = start.ep
            for (m in path) {
                cp = act(cp, turns[m].cp, null, 0)
                ep = act(ep, turns[m].ep, null, 0)
            }
            val c = corners.id(cp)
            val e = edges.id(ep.copyOfRange(0, 8))
            val mid = middle.id(IntArray(4) { ep[it + 8] - 8 })
            return (0..13).any { second(c, e, mid, it, path) }
        }
        for (m in all) if (allowedAfter(m, path)) {
            path.add(m)
            if (first(start, twist.next[t * 18 + m], flip.next[f * 18 + m], slice.next[s * 18 + m], left - 1, path)) return true
            path.removeAt(path.lastIndex)
        }
        return false
    }

    /** Whole-cube turns that put the centers back, or null. */
    internal fun upright(cube: Cube): List<Move>? = listOf("", "x", "x2", "x'", "z", "z'")
        .flatMap { a -> listOf("", "y", "y2", "y'").map { Algorithm.parse("$a $it") } }
        .find { r -> cube.apply(r).facelets.let { f -> (0..5).all { f[it * 9 + 4] == "URFDLB"[it] } } }

    /** Moves that solve the cube, or null if it cannot be solved. Includes turning the whole cube upright. */
    fun solve(cube: Cube): List<Move>? {
        val upright = upright(cube) ?: return null
        val state = cube.apply(upright)
        if (Validator.problem(state.facelets) != null) return null
        val start = read(state.facelets)
        val t = twist.id(start.co)
        val f = flip.id(start.eo)
        val s = slice.id(IntArray(12) { if (start.ep[it] >= 8) 1 else 0 })
        val path = mutableListOf<Int>()
        if ((0..20).none { first(start, t, f, s, it, path) }) return null
        val result = upright + path.map { moves[it] }
        return result.takeIf { cube.apply(it).isSolved }
    }
}
