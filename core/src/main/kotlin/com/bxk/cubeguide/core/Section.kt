package com.bxk.cubeguide.core

enum class Section(val title: String, val phase: Int) {
    CUBE("Interactive Cube", 3),
    LEARN("Learn", 5),
    SOLVE("Solve My Cube", 9),
    BEGINNER("Beginner's Guide", 5),
    BEGINNER_F2L("Beginner F2L", 6),
    ADVANCED_F2L("Advanced F2L", 6),
    CFOP("CFOP", 7),
    ROUX("Roux", 7),
    BLINDFOLD("Blindfold Solving", 8),
    SPEED("Speedcubing", 10),
    PRACTICE("Practice and Timer", 10),
    PROGRESS("Progress", 10),
    HAND("Hand Control", 10);

    val ready get() = this == CUBE || this == SOLVE || this == BEGINNER || this == LEARN || this == BEGINNER_F2L || this == ADVANCED_F2L || this == HAND
}
