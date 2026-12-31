package com.bxk.cubeguide.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class SolverTest {
    @Test(timeout = 180000) fun solvesScrambles() = repeat(30) {
        val cube = Cube().apply(Scrambler.generate(25, Random(it)))
        val solution = Solver.solve(cube)
        assertNotNull(solution)
        assertTrue(cube.apply(solution!!).isSolved)
    }

    @Test fun handlesTurnedAndImpossibleCubes() {
        val turned = Cube().apply("x y R U F'")
        assertTrue(turned.apply(Solver.solve(turned)!!).isSolved)
        assertNull(Solver.solve(Cube("U".repeat(54))))
    }
}
