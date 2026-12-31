package com.bxk.cubeguide.core

import org.junit.Assert.assertEquals
import org.junit.Test

class SectionTest {
    @Test fun homeHasTwelveUniqueSections() {
        assertEquals(12, Section.values().map { it.title }.toSet().size)
    }
}
