package com.bxk.cubeguide.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.*
import kotlinx.coroutines.launch

@Composable
fun LessonList(title: String, lessons: List<Lesson>, back: () -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("progress", Context.MODE_PRIVATE)
    var open by rememberSaveable { mutableStateOf(-1) }
    var done by remember { mutableStateOf(lessons.filter { prefs.getBoolean(it.id, false) }.map { it.id }.toSet()) }
    if (open >= 0) {
        val lesson = lessons[open]
        BackHandler { open = -1 }
        key(open) {
            LessonView(lesson, lesson.id in done, { open = -1 }) {
                prefs.edit().putBoolean(lesson.id, true).apply()
                done = done + lesson.id
            }
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = back) { Text("Back") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        lessons.forEachIndexed { i, l ->
            Card(onClick = { open = i }, modifier = Modifier.fillMaxWidth()) {
                Text("${i + 1}. ${l.title}" + if (l.id in done) "  ✓" else "", Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
private fun LessonView(lesson: Lesson, done: Boolean, back: () -> Unit, complete: () -> Unit) {
    var index by rememberSaveable { mutableStateOf(0) }
    val step = lesson.steps[index]
    var cube by remember(index) { mutableStateOf(step.start) }
    var count by remember(index) { mutableStateOf(0) }
    var practice by remember(index) { mutableStateOf(false) }
    var turns by remember { mutableStateOf(1) }
    var move by remember { mutableStateOf<Move?>(null) }
    var busy by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun play(m: Move) {
        busy = true
        scope.launch {
            progress.snapTo(0f)
            move = m
            progress.animateTo(1f, tween(1200))
            cube = cube.apply(m)
            move = null
            busy = false
        }
    }
    fun restart() { cube = step.start; count = 0 }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = back) { Text("Back") }
        Text("${lesson.title}: ${step.title} (${index + 1}/${lesson.steps.size})", style = MaterialTheme.typography.titleMedium)
        val next = step.moves.getOrNull(count)
        CubeView(cube.facelets, move, { progress.value }, Modifier.fillMaxWidth().weight(1f),
            highlight = if (practice) null else move?.base ?: next?.base)
        Column(Modifier.fillMaxWidth().height(150.dp).verticalScroll(rememberScrollState())) {
            if (index == 0) Text(lesson.intro)
            Text(step.text)
            if (step.moves.isNotEmpty() && !practice) {
                Text("Algorithm: " + step.moves.joinToString(" "), style = MaterialTheme.typography.titleMedium)
                Text(if (next != null) "Next $next: ${step.reasons[count]}" else "Demonstration complete.")
            }
            if (practice) Text(if (cube.isSolved) "Solved. Well done!" else "Your turn: solve this case.")
        }
        if (practice) {
            Row {
                listOf("U", "D", "R", "L", "F", "B").forEach { s ->
                    TextButton({ play(Move(Base.values().first { it.symbol == s }, turns)) }, Modifier.weight(1f), enabled = !busy) {
                        Text(s + listOf("", "2", "'")[turns - 1])
                    }
                }
            }
            TextButton(onClick = { turns = turns % 3 + 1 }) { Text("Change turn type: ' / 2") }
        }
        if (step.moves.isNotEmpty()) Row {
            if (!practice) TextButton({ if (next != null) { play(next); count++ } }, enabled = !busy && next != null) { Text("Play move") }
            TextButton(::restart, enabled = !busy) { Text("Restart") }
            if (step.isCase) TextButton({ practice = !practice; restart() }, enabled = !busy) { Text(if (practice) "Demo" else "Practice") }
        }
        Row {
            TextButton({ index-- }, enabled = !busy && index > 0) { Text("Previous") }
            TextButton({ index++ }, enabled = !busy && index < lesson.steps.lastIndex) { Text("Next step") }
            Spacer(Modifier.weight(1f))
            TextButton(complete, enabled = !done) { Text(if (done) "Completed" else "Mark complete") }
        }
    }
}
