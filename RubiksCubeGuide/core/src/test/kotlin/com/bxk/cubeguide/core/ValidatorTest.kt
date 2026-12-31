package com.bxk.cubeguide.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ValidatorTest {
    private fun cycle(vararg at: Int): String {
        val s = Cube.SOLVED.toCharArray()
        at.indices.forEach { s[at[(it + 1) % at.size]] = Cube.SOLVED[at[it]] }
        return String(s)
    }

    @Test fun scramblesAreValid() = repeat(200) {
        val moves = Scrambler.generate(random = Random(it))
        assertEquals(20, moves.size)
        assertTrue(moves.zipWithNext().none { (a, b) -> a.base == b.base })
        assertNull(Validator.problem(Cube().apply(moves).facelets))
    }

    @Test fun rejectsImpossibleCubes() {
        assertEquals("A corner is twisted.", Validator.problem(cycle(8, 9, 20)))
        assertEquals("An edge is flipped.", Validator.problem(cycle(5, 10)))
        // Swap the UF and UR edges.
        val s = Cube.SOLVED.toCharArray()
        s[10] = 'F'; s[19] = 'R'
        assertEquals("Two pieces are swapped.", Validator.problem(String(s)))
        assertNotNull(Validator.problem("U".repeat(54)))
    }
}
