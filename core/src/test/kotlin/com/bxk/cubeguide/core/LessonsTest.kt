package com.bxk.cubeguide.core

import org.junit.Assert.*
import org.junit.Test

class LessonsTest {
    @Test fun demonstrationsMatchAlgorithms() = beginnerLessons.flatMap { it.steps }.forEach {
        assertEquals(it.moves.size, it.reasons.size)
        if (it.isCase) {
            assertFalse(it.start.isSolved)
            assertTrue(it.start.apply(it.moves).isSolved)
        }
    }
}
