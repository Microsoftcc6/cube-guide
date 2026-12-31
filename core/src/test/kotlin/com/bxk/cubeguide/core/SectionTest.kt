package com.bxk.cubeguide.core

import org.junit.Assert.assertEquals
import org.junit.Test

class SectionTest {
    @Test fun homeSectionsAreUnique() {
        assertEquals(13, Section.values().map { it.title }.toSet().size)
    }
}
