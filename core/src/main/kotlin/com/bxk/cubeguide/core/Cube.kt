package com.bxk.cubeguide.core

import kotlin.math.roundToInt

private data class V(val x: Int, val y: Int, val z: Int) {
    fun dot(o: V) = x * o.x + y * o.y + z * o.z
    /** Quarter turn, clockwise when looking from the side n points to. */
    fun turn(n: V): V {
        val d = dot(n)
        return V(n.x * d + y * n.z - z * n.y, n.y * d + z * n.x - x * n.z, n.z * d + x * n.y - y * n.x)
    }
}

private val U = V(0, 1, 0)
private val R = V(1, 0, 0)
private val F = V(0, 0, 1)
private val D = V(0, -1, 0)
private val L = V(-1, 0, 0)
private val B = V(0, 0, -1)

/** 54 stickers in URFDLB order, each face read row by row: position and facing. */
private val stickers: List<Pair<V, V>> = listOf(U, R, F, D, L, B).flatMap { n ->
    (0..8).map { i ->
        val a = i % 3 - 1
        val b = i / 3 - 1
        val p = when (n) {
            U -> V(a, 1, b)
            R -> V(1, -b, -a)
            F -> V(a, -b, 1)
            D -> V(a, -1, -b)
            L -> V(-1, -b, a)
            else -> V(-a, -b, -1)
        }
        p to n
    }
}

private val index = stickers.withIndex().associate { it.value to it.index }

enum class Base(val symbol: String, val axis: Int, val layers: IntRange) {
    U_("U", 0, 1..1), R_("R", 1, 1..1), F_("F", 2, 1..1),
    D_("D", 3, 1..1), L_("L", 4, 1..1), B_("B", 5, 1..1),
    UW("u", 0, 0..1), RW("r", 1, 0..1), FW("f", 2, 0..1),
    DW("d", 3, 0..1), LW("l", 4, 0..1), BW("b", 5, 0..1),
    M("M", 4, 0..0), E("E", 3, 0..0), S("S", 2, 0..0),
    X("x", 1, -1..1), Y("y", 0, -1..1), Z("z", 2, -1..1);

    /** perm[i] = where the sticker now at i goes after one clockwise turn. */
    internal val perm: IntArray by lazy {
        val n = listOf(U, R, F, D, L, B)[axis]
        IntArray(54) { i ->
            val (p, facing) = stickers[i]
            if (p.dot(n) in layers) index.getValue(p.turn(n) to facing.turn(n)) else i
        }
    }
}

/** turns: 1 = clockwise, 2 = half, 3 = anticlockwise. */
data class Move(val base: Base, val turns: Int) {
    init { require(turns in 1..3) }
    fun inverse() = Move(base, 4 - turns)
    override fun toString() = base.symbol + listOf("", "2", "'")[turns - 1]
}

object Algorithm {
    fun parse(text: String): List<Move> = text.trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .map { token ->
            val base = requireNotNull(Base.values().find { it.symbol == token.take(1) }) { "Unknown move: $token" }
            val turns = when (token.drop(1).replace('’', '\'')) {
                "" -> 1
                "2", "2'" -> 2
                "'" -> 3
                else -> throw IllegalArgumentException("Unknown move: $token")
            }
            Move(base, turns)
        }

    fun inverse(moves: List<Move>) = moves.asReversed().map { it.inverse() }
}

/** Immutable cube state: 54 face letters in URFDLB order. */
data class Cube(val facelets: String = SOLVED) {
    fun apply(move: Move): Cube {
        var s = facelets
        repeat(move.turns) {
            val next = CharArray(54)
            for (i in 0 until 54) next[move.base.perm[i]] = s[i]
            s = String(next)
        }
        return Cube(s)
    }

    fun apply(moves: List<Move>) = moves.fold(this) { c, m -> c.apply(m) }
    fun apply(text: String) = apply(Algorithm.parse(text))

    /** True in any orientation. */
    val isSolved get() = facelets.chunked(9).all { face -> face.all { it == face[0] } }

    companion object {
        const val SOLVED = "UUUUUUUUURRRRRRRRRFFFFFFFFFDDDDDDDDDLLLLLLLLLBBBBBBBBB"
    }
}

/** Sticker i as (position, facing), and the reverse lookup. */
fun stickerAt(i: Int): Pair<Vec, Vec> = stickers[i].let { (p, n) ->
    Vec(p.x.toFloat(), p.y.toFloat(), p.z.toFloat()) to Vec(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())
}

fun stickerIndex(p: Vec, n: Vec): Int? =
    index[V(p.x.roundToInt(), p.y.roundToInt(), p.z.roundToInt()) to V(n.x.roundToInt(), n.y.roundToInt(), n.z.roundToInt())]
