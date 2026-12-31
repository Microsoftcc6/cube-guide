package com.bxk.cubeguide.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class MethodSolverTest {
    @Test(timeout = 300000) fun methodsSolveScrambles() {
        for (method in Method.values()) repeat(15) {
            val cube = Cube().apply(Scrambler.generate(25, Random(it)))
            val solution = MethodSolver.solve(cube, method)
            assertNotNull("$method $it", solution)
            assertTrue(cube.apply(solution!!.map { s -> s.move }).isSolved)
        }
    }
}
