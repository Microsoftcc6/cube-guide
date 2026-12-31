package com.bxk.cubeguide.core

import org.junit.Assert.assertTrue
import org.junit.Test

class F2lLessonsTest {
    /** A case may disturb only two pieces of the first two layers. */
    @Test fun casesKeepTheRestSolved() = (beginnerF2l + advancedF2l).flatMap { it.steps }.filter { it.isCase }.forEach { step ->
        val wrong = Validator.pieces.count { p ->
            p.none { it < 9 || step.start.facelets[it] == 'U' } && p.any { step.start.facelets[it] != Cube.SOLVED[it] }
        }
        assertTrue("${step.title}: $wrong", wrong <= 2)
        assertTrue(step.start.apply(step.moves).isSolved)
    }
}
