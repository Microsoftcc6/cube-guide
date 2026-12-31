package com.bxk.cubeguide.core

private val color = mapOf('U' to "yellow", 'R' to "orange", 'F' to "green", 'D' to "white", 'L' to "red", 'B' to "blue")
private val face = mapOf('U' to "top", 'R' to "right", 'F' to "front", 'D' to "bottom", 'L' to "left", 'B' to "back")

/** Where each sticker of a piece is, read from the cube itself so it cannot be wrong. */
fun locate(cube: Cube, piece: String): String {
    val slot = Validator.pieces.first { p -> p.map { cube.facelets[it] }.toSet() == piece.toSet() }
    return slot.joinToString { "${color[cube.facelets[it]]} on ${face["URFDLB"[it / 9]]}" }
}

private fun pair(title: String, text: String, slot: String, vararg parts: Pair<String, String>): Step {
    val all = parts.map { Part(it.first, it.second) }
    val start = Step(title, text, all).start
    val info = "$text\nCorner: ${locate(start, "D$slot")}.\nEdge: ${locate(start, slot)}."
    return Step(title, info, all)
}

private fun show(title: String, text: String, vararg parts: Pair<String, String>) =
    Step(title, text, parts.map { Part(it.first, it.second) })

private fun note(title: String, text: String) = Step(title, text, isCase = false)

val beginnerF2l = listOf(
    Lesson("f_intro", "F2L introduction", "F2L solves a bottom corner and its middle edge together, after the white cross.", listOf(
        note("Idea", "Join the two pieces in the top layer, then insert both at once. There are four slots."),
        note("Basic concepts", "Turning a side lifts a slot to the top. Turn U to move pieces, then bring the side back so the cross survives."),
        note("Pair identification", "The front-right pair is the white, green and orange corner plus the green and orange edge. Find both before moving.")
    )),
    Lesson("f_basic", "Basic inserts", "Four inserts that every other case leads to. All use the front-right slot.", listOf(
        pair("Joined, from right", "The pieces are already a pair.", "FR", "U R" to "Line up the pair and open the slot.", "U' R'" to "Meet the pair and close."),
        pair("Joined, from front", "The mirror of the first insert.", "FR", "U' F'" to "Line up and open from the front.", "U F" to "Meet the pair and close."),
        pair("Split, right hand", "The pieces are apart but ready.", "FR", "R U R'" to "Open, bring the pieces together, close."),
        pair("Split, front", "The mirror case.", "FR", "F' U' F" to "Open, bring the pieces together, close.")
    )),
    Lesson("f_form", "Pair formation", "When the pieces do not fit a basic insert, first set them up.", listOf(
        pair("Set up, then insert", "Move one piece aside, then pair.", "FR", "U' R U' R' U" to "Hide the corner and reposition the edge.", "R U R'" to "Insert the pair.")
    )),
    Lesson("f_slots", "Four-slot insertion", "The same idea works in every slot. The cube stays facing you.", listOf(
        pair("Front right", "Slot one.", "FR", "R U R'" to "Open, move, close."),
        pair("Front left", "Slot two.", "FL", "L' U' L" to "Open, move, close with the left hand."),
        pair("Back right", "Slot three.", "BR", "R' U' R" to "Open the back right, move, close."),
        pair("Back left", "Slot four.", "BL", "L U L'" to "Open the back left, move, close.")
    ))
)

val advancedF2l = listOf(
    Lesson("a_stuck", "Advanced cases", "Cases where a piece is already in the slot.", listOf(
        pair("Corner placed, edge on top", "Recognise the solved corner first.", "FR", "U R U' R'" to "Take the corner out to meet the edge.", "U' F' U F" to "Insert both."),
        pair("Twisted corner: first way", "The edge is placed but the corner is twisted.", "FR", "R U' R' U R U2 R'" to "Extract and re-pair.", "U R U' R'" to "Insert the pair."),
        pair("Twisted corner: second way", "The edge is placed and the corner is twisted the other way.", "FR", "R U' R' U' R U R'" to "Extract without separating them badly.", "U2 R U' R'" to "Re-pair and insert.")
    )),
    Lesson("a_rotless", "Rotationless and advanced insertions", "Solve from where you stand instead of rotating the whole cube.", listOf(
        pair("Sledgehammer", "Insert while changing how edges are flipped on top.", "FR", "R' F R F'" to "Swap grips between R and F to place the pair."),
        pair("Back slot", "No y rotation needed.", "BR", "R' U R U'" to "Open the back slot and position.", "R' U R" to "Insert.")
    )),
    Lesson("a_keyhole", "Keyhole", "Use an unsolved corner slot as free space to insert an edge.", listOf(
        show("Edge through the keyhole", "Another bottom corner is still unsolved. Its slot is your keyhole.", "D" to "Move the empty corner slot under the edge slot.", "R U R'" to "Insert the edge freely.", "D'" to "Return the bottom layer.")
    )),
    Lesson("a_look", "Lookahead and recognition", "Efficiency comes from seeing the next pair early.", listOf(
        note("Recognition", "Find the corner, then its edge. Note which way white faces and whether the edge's top color matches the corner."),
        note("Lookahead", "Turn a little slower and watch the next pair while your hands finish this one."),
        note("Efficient choices", "Solve easy pairs first, prefer back slots early, and avoid whole-cube rotations.")
    ))
)
