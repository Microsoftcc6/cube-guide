package com.bxk.cubeguide.core

/** A group of moves and why they are made. */
class Part(val alg: String, val why: String)

/** isCase: the demo starts from the position these moves solve. */
class Step(val title: String, val text: String, val parts: List<Part> = emptyList(), val isCase: Boolean = true) {
    val moves = parts.flatMap { Algorithm.parse(it.alg) }
    val reasons = parts.flatMap { p -> Algorithm.parse(p.alg).map { p.why } }
    val start = if (isCase) Cube().apply(Algorithm.inverse(moves)) else Cube()
}

class Lesson(val id: String, val title: String, val intro: String, val steps: List<Step>)

private fun case(title: String, text: String, vararg parts: Pair<String, String>) =
    Step(title, text, parts.map { Part(it.first, it.second) })

private fun show(title: String, text: String, vararg parts: Pair<String, String>) =
    Step(title, text, parts.map { Part(it.first, it.second) }, false)

/** Held with white on the bottom, yellow on top, green in front, orange on the right. */
val beginnerLessons = listOf(
    Lesson("intro", "Cube introduction", "Learn the pieces before the moves. Hold white down, yellow up, green in front.", listOf(
        show("Pieces", "6 centers never move relative to each other. 12 edges have 2 colors, 8 corners have 3. You solve pieces, not single stickers."),
        show("Centers", "Turn a layer and watch: its center stays in place, so the center tells you the face's color.", "U U'" to "Turn the top layer and put it back.")
    )),
    Lesson("notation", "Cube notation", "A letter is a clockwise turn as seen looking at that face. ' is counterclockwise, 2 is a half turn.", listOf(
        show("Faces", "Up, Right and Front.", "U U'" to "U turns the top; U' undoes it.", "R R'" to "R turns the right face; R' undoes it.", "F F'" to "F turns the front; F' undoes it."),
        show("Others", "Down, Left and Back.", "D D'" to "D turns the bottom.", "L L'" to "L turns the left face.", "B2 B2" to "Two half turns return the back face.")
    )),
    Lesson("cross", "White cross", "Make a white cross on the bottom, with each edge's other color matching its side center. First turn U until the edge is above its home.", listOf(
        case("White faces up", "The white and green edge is at top front, white facing up.", "F2" to "A half turn carries it straight down, white underneath."),
        case("White faces front", "The same edge is above its home but white faces you.", "U'" to "Move the edge to the right side.", "R' F" to "Open the front-right layer and slide the edge down, white underneath.", "R" to "Restore the right face.")
    )),
    Lesson("corners", "First-layer corners", "Fill the four bottom corners. Turn U until the corner is above its slot at front right.", listOf(
        case("White faces right", "The white, green and orange corner is above its slot.", "R U" to "Lift the slot and move the corner aside.", "R'" to "Bring the joined pieces down."),
        case("White faces front", "Mirror the idea from the front face.", "F' U'" to "Lift the slot and move the corner aside.", "F" to "Bring it down."),
        case("White faces up", "Repeat R U R' U' three times.", "R U R' U'" to "First pass twists the corner while keeping the cross.", "R U R' U'" to "Second pass twists it again.", "R U R' U'" to "Third pass leaves it solved.")
    )),
    Lesson("middle", "Middle-layer edges", "Pick a top edge with no yellow. Turn U until its front color matches the front center.", listOf(
        case("Insert right", "Its top color is orange, so it goes to the right.", "U R U' R'" to "Move the edge away and take out the right corner to meet it.", "U' F' U F" to "Put the corner back together with the edge."),
        case("Insert left", "Its top color is red, so it goes to the left.", "U' L' U L" to "Move the edge away and take out the left corner to meet it.", "U F U' F'" to "Put the corner back together with the edge.")
    )),
    Lesson("ycross", "Yellow cross", "Look only at the yellow edge stickers on top.", listOf(
        case("Line", "Hold the yellow line left to right. With an L shape, hold it at back and left and do this twice. With only a dot, do it, then repeat for the shape you get.", "F" to "Open the front to bring edges into play.", "R U R' U'" to "Flip edges while keeping the first two layers safe.", "F'" to "Close the front.")
    )),
    Lesson("orient", "Last-layer orientation", "Turn all yellow corner stickers upward (Sune). With one yellow corner up, hold it at front left. Otherwise do the moves and look again.", listOf(
        case("Sune", "One corner already shows yellow.", "R U R' U" to "Take out a pair and turn the top, twisting corners.", "R U2 R'" to "Return the pair, restoring the lower layers.")
    )),
    Lesson("permute", "Last-layer permutation", "Move corners to their places, then edges. Turn U to line up as many as possible. If the case differs, do the moves, realign and repeat.", listOf(
        case("Three corners", "Three corners need to swap places.", "R' F R' B2" to "Set up and move corners with the back layer.", "R F' R' B2 R2" to "Undo the setup, leaving three corners cycled."),
        case("Three edges", "Three edges need to swap places.", "R U' R U R U" to "Start cycling edges using only R and U.", "R U' R' U' R2" to "Restore corners and lower layers.")
    )),
    Lesson("full", "Complete beginner method", "Use the earlier lessons in this order.", listOf(
        show("Order", "1. White cross\n2. White corners\n3. Middle edges\n4. Yellow cross\n5. Yellow corners facing up\n6. Place corners, then edges")
    ))
)
