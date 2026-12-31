package com.bxk.cubeguide.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.view.Surface
import android.view.TextureView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.bxk.cubeguide.core.*
import kotlinx.coroutines.launch

/** Cube in the upper half, live camera in the lower half. */
@Composable
fun HandScreen(back: () -> Unit) {
    val activity = LocalContext.current as ComponentActivity
    val session = remember { CubeSession() }
    var shown by remember { mutableStateOf(session.cube) }
    var move by remember { mutableStateOf<Move?>(null) }
    var busy by remember { mutableStateOf(false) }
    var layers by remember { mutableStateOf(true) }
    var count by remember { mutableStateOf(0) }
    var challenge by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Sweep one hand, then pause.") }
    var surface by remember { mutableStateOf<Surface?>(null) }
    var visible by remember { mutableStateOf(true) }
    var allowed by remember { mutableStateOf(activity.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }

    LaunchedEffect(Unit) { if (!allowed) ask.launch(Manifest.permission.CAMERA) }
    DisposableEffect(activity) {
        val watch = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) visible = false
            if (event == Lifecycle.Event.ON_START) visible = true
        }
        activity.lifecycle.addObserver(watch)
        onDispose { activity.lifecycle.removeObserver(watch) }
    }

    fun animate(action: () -> Move?) {
        if (busy) return
        val m = action() ?: return
        busy = true
        scope.launch {
            progress.snapTo(0f)
            move = m
            progress.animateTo(1f, tween(700))
            shown = session.cube
            move = null
            busy = false
            if (challenge && shown.isSolved) {
                challenge = false
                message = "Solved in $count moves!"
            }
        }
    }

    fun gesture(way: String) {
        if (busy) return
        val i = listOf("left", "right", "up", "down").indexOf(way)
        val m = Algorithm.parse((if (layers) listOf("U", "U'", "R", "R'") else listOf("y", "y'", "x", "x'"))[i]).first()
        message = "${listOf("←", "→", "↑", "↓")[i]}  $way = $m"
        count++
        animate { session.perform(m); m }
    }

    Column(Modifier.fillMaxSize().padding(8.dp)) {
        Column(Modifier.weight(1f)) {
            Row {
                TextButton(onClick = back) { Text("Back") }
                Spacer(Modifier.weight(1f))
                Text("Moves: $count", Modifier.padding(12.dp))
            }
            CubeView(shown.facelets, move, { progress.value }, Modifier.fillMaxWidth().weight(1f), highlight = move?.base)
        }
        Text(message, style = MaterialTheme.typography.titleMedium)
        Row {
            TextButton({
                // Short scramble using only the two layers your hand can turn.
                session.reset()
                repeat(3) { session.perform(Move(Base.U_, listOf(1, 3).random())); session.perform(Move(Base.R_, listOf(1, 3).random())) }
                shown = session.cube
                count = 0
                layers = true
                challenge = true
                message = "Challenge: solve the 6-move scramble."
            }, enabled = !busy) { Text("Challenge") }
            TextButton({ animate { session.undo()?.also { count++ } } }, enabled = !busy) { Text("Undo") }
            TextButton({ layers = !layers }, enabled = !challenge) { Text(if (layers) "Layers" else "Whole cube") }
        }
        Text(if (layers) "←→ turn top   ↑↓ turn right" else "←→ spin cube   ↑↓ tip cube")
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (!allowed) Button({ ask.launch(Manifest.permission.CAMERA) }) { Text("Allow camera") }
            else {
                AndroidView({ context ->
                    TextureView(context).apply {
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                                texture.setDefaultBufferSize(640, 480)
                                surface = Surface(texture)
                            }
                            override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {}
                            override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                                surface = null
                                return true
                            }
                            override fun onSurfaceTextureUpdated(texture: SurfaceTexture) {}
                        }
                    }
                }, Modifier.fillMaxHeight().aspectRatio(3f / 4f, matchHeightConstraintsFirst = true))
                val preview = surface
                if (preview != null && visible) CameraSwipe(::gesture, { message = "The camera could not start." }, preview)
            }
        }
    }
}
