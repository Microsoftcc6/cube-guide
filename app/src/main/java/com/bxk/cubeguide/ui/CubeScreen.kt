package com.bxk.cubeguide.ui

import androidx.activity.compose.BackHandler
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Kept while the app process lives.
private val session = CubeSession()

@Composable
fun CubeScreen(back: () -> Unit) {
    var shown by remember { mutableStateOf(session.cube) }
    var move by remember { mutableStateOf<Move?>(null) }
    var busy by remember { mutableStateOf(false) }
    var turns by remember { mutableStateOf(1) }
    var speed by rememberSaveable { mutableStateOf(0) }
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
            progress.animateTo(1f, tween(listOf(1200, 700, 350)[speed]))
            shown = session.cube
            move = null
            busy = false
        }
    }

    var scramble by remember { mutableStateOf("") }
    var entering by rememberSaveable { mutableStateOf(false) }

    var plan by remember { mutableStateOf(listOf<SolveMove>()) }
    var expected by remember { mutableStateOf<Cube?>(null) }
    var note by remember { mutableStateOf("") }

    var method by rememberSaveable { mutableStateOf(Method.BEGINNER) }

    var control by rememberSaveable { mutableStateOf(0) }
    var layers by rememberSaveable { mutableStateOf(false) }
    var seen by remember { mutableStateOf("Wave one hand across the front camera.") }
    val activity = LocalContext.current as ComponentActivity
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) control = 2 else seen = "Camera permission was not given."
    }
    DisposableEffect(activity) {
        val watch = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP && control == 2) control = 0 }
        activity.lifecycle.addObserver(watch)
        onDispose { activity.lifecycle.removeObserver(watch) }
    }
    fun turn(m: Move) = run { session.perform(m); m }

    if (entering) {
        BackHandler { entering = false }
        EntryScreen({ entering = false }) { painted, chosen ->
            method = chosen
            plan = emptyList()
            session.load(Cube(painted))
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
        Button(onClick = {
            val start = shown
            note = "Solving… the first time can take a while."
            scope.launch {
                val found = withContext(Dispatchers.Default) { MethodSolver.solve(start, method) }
                if (shown == start) {
                    plan = found ?: emptyList()
                    expected = start
                    note = if (found == null) "No solution for this cube." else ""
                } else note = ""
            }
        }, enabled = !busy && !note.startsWith("Solving")) { Text("Solve: ${method.title}") }
        if (note.isNotEmpty()) Text(note)
        if (plan.isNotEmpty() && expected == shown) {
            Text("${plan.first().stage} (${plan.size} moves left): " + plan.take(10).joinToString(" ") { it.move.toString() })
            Button(onClick = {
                run {
                    val next = plan.first().move
                    session.perform(next)
                    plan = plan.drop(1)
                    expected = session.cube
                    next
                }
            }, enabled = !busy) { Text("Next move: ${plan.first().move}") }
        }
        CubeView(shown.facelets, move, { progress.value }, Modifier.fillMaxWidth().weight(1f), highlight = move?.base, swipe = if (control == 1) ::turn else null)
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Buttons", "Screen swipe", "Camera (test)").forEachIndexed { i, label ->
                TextButton(onClick = {
                    if (i == 2 && activity.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) permission.launch(Manifest.permission.CAMERA)
                    else control = i
                }) { Text(if (control == i) "● $label" else label) }
            }
        }
        if (control == 2) {
            CameraSwipe({ way ->
                seen = "Saw: $way"
                val i = listOf("left", "right", "up", "down").indexOf(way)
                turn(Algorithm.parse((if (layers) listOf("U", "U'", "R", "R'") else listOf("y", "y'", "x", "x'"))[i]).first())
            }, { seen = "The camera could not start."; control = 0 })
            TextButton(onClick = { layers = !layers }) { Text(if (layers) "Waves turn: top and right layers" else "Waves turn: whole cube") }
        }
        if (control == 2 || seen.startsWith("Camera") || seen.startsWith("The camera")) Text(seen)
        TextButton(onClick = { speed = (speed + 1) % 3 }) {
            Text("Speed: " + listOf("Slow", "Medium", "Fast")[speed] + (move?.let { "   Turning $it" } ?: ""))
        }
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
