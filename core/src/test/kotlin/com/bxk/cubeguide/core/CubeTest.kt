package com.bxk.cubeguide.core

import org.junit.Assert.*
import org.junit.Test

class CubeTest {
    private val all = Base.values().flatMap { b -> (1..3).map { Move(b, it) } }

    private fun order(alg: String): Int {
        var c = Cube().apply(alg)
        var n = 1
        while (c != Cube()) { c = c.apply(alg); n++ }
        return n
    }

    @Test fun fourTurnsAndInverses() = all.forEach { m ->
        assertEquals(Cube(), Cube().apply(List(4) { m }))
        assertEquals(Cube(), Cube().apply(m).apply(m.inverse()))
    }

    @Test fun algorithmThenInverse() {
        val moves = Algorithm.parse("R U2 F' L D B2 M E' S r u' x y2 z'")
        assertEquals(Cube(), Cube().apply(moves).apply(Algorithm.inverse(moves)))
    }

    @Test fun knownResults() {
        assertEquals("FFDFFDFFD", Cube().apply("R").facelets.substring(18, 27))
        assertEquals(6, order("R U R' U'"))
        assertEquals(105, order("R U"))
        assertEquals(2, order("R U R' U' R' F R2 U' R' U' R U R' F'"))
    }

    @Test fun compositeMoves() {
        assertEquals(Cube().apply("x"), Cube().apply("R M' L'"))
        assertEquals(Cube().apply("r"), Cube().apply("R M'"))
        assertTrue(Cube().apply("x y z").isSolved)
        assertFalse(Cube().apply("R").isSolved)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBadNotation() { Algorithm.parse("R Q") }

    @Test fun undoAndRedo() {
        val s = CubeSession()
        s.perform(Move(Base.R_, 1))
        val after = s.cube
        s.undo()
        assertEquals(Cube(), s.cube)
        s.redo()
        assertEquals(after, s.cube)
    }
}
