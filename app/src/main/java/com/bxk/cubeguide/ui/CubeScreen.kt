package com.bxk.cubeguide.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.*
import kotlinx.coroutines.launch

// Kept while the app process lives.
private val session = CubeSession()

@Composable
fun CubeScreen(back: () -> Unit) {
    var shown by remember { mutableStateOf(session.cube) }
    var move by remember { mutableStateOf<Move?>(null) }
    var busy by remember { mutableStateOf(false) }
    var turns by remember { mutableStateOf(1) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    /** One turn at a time, so the picture cannot drift from the state. */
    fun run(action: () -> Move?) {
        if (busy) return
        val m = action() ?: return
        busy = true
        scope.launch {
            progress.snapTo(0f)
            move = m
            progress.animateTo(1f, tween(220))
            shown = session.cube
            move = null
            busy = false
        }
    }

    var scramble by remember { mutableStateOf("") }
    var entering by rememberSaveable { mutableStateOf(false) }

    if (entering) {
        BackHandler { entering = false }
        EntryScreen({ entering = false }) {
            session.load(Cube(it))
            shown = session.cube
            scramble = ""
            entering = false
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row {
            TextButton(onClick = back) { Text("Back") }
            TextButton(onClick = {
                if (!busy) {
                    val moves = Scrambler.generate()
                    session.reset()
                    moves.forEach { session.perform(it) }
                    shown = session.cube
                    scramble = moves.joinToString(" ")
                }
            }) { Text("Scramble") }
            TextButton(onClick = { if (!busy) entering = true }) { Text("Enter colors") }
            Spacer(Modifier.weight(1f))
            if (shown.isSolved) Text("Solved", Modifier.padding(12.dp))
        }
        if (scramble.isNotEmpty()) Text("Scramble: $scramble")
        CubeView(shown.facelets, move, { progress.value }, Modifier.fillMaxWidth().weight(1f))
        Keys(listOf("Clockwise", "Counter", "Double")) { i -> turns = listOf(1, 3, 2)[i] }
        Text("Selected: " + listOf("clockwise", "double", "counterclockwise")[turns - 1])
        for (row in listOf(listOf("U", "D", "R", "L", "F", "B"), listOf("x", "y", "z"))) {
            Keys(row.map { it + listOf("", "2", "'")[turns - 1] }) { i ->
                val m = Move(Base.values().first { it.symbol == row[i] }, turns)
                run { session.perform(m); m }
            }
        }
        Keys(listOf("Undo", "Redo", "Reset")) { i ->
            when (i) {
                0 -> run { session.undo() }
                1 -> run { session.redo() }
                else -> if (!busy) { session.reset(); shown = session.cube; scramble = "" }
            }
            Unit
        }
    }
}

@Composable
private fun Keys(labels: List<String>, press: (Int) -> Unit) =
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, label ->
            FilledTonalButton({ press(i) }, Modifier.weight(1f), contentPadding = PaddingValues(0.dp)) { Text(label) }
        }
    }
