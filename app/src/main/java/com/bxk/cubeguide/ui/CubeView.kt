package com.bxk.cubeguide.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import com.bxk.cubeguide.core.*

// URFDLB: yellow top, orange right, green front, white bottom, red left, blue back
internal val Paint = mapOf(
    'U' to Color(0xFFFFD500), 'R' to Color(0xFFFF5800), 'F' to Color(0xFF009B48),
    'D' to Color.White, 'L' to Color(0xFFC8102E), 'B' to Color(0xFF2F6FED)
)

/** Draws the three slabs along the turning axis, farthest first. */
@Composable
fun CubeView(facelets: String, move: Move?, progress: () -> Float, modifier: Modifier, highlight: Base? = null, swipe: ((Move) -> Unit)? = null, tap: ((Int) -> Unit)? = null) {
    val onSwipe by rememberUpdatedState(swipe)
    val onTap by rememberUpdatedState(tap)
    val hits = remember { mutableListOf<Pair<Int, List<Offset>>>() }
    var yaw by remember { mutableStateOf(-0.6f) }
    var pitch by remember { mutableStateOf(0.5f) }
    val path = remember { Path() }
    Canvas(modifier.pointerInput(Unit) {
        detectTapGestures { at ->
            hits.lastOrNull { inside(it.second, at) }?.let { onTap?.invoke(it.first) }
        }
    }.pointerInput(Unit) {
        var sticker: Int? = null
        var total = Offset.Zero
        detectDragGestures(onDragStart = { at ->
            total = Offset.Zero
            sticker = if (onSwipe == null) null else hits.lastOrNull { inside(it.second, at) }?.first
        }) { change, drag ->
            change.consume()
            val start = sticker
            if (start != null) {
                total += drag
                if (total.getDistance() > 40f) {
                    val n = stickerAt(start).second
                    val t = NORMALS.filter { it.dot(n) == 0f }.maxByOrNull {
                        val q = it.rotate(NORMALS[0], yaw).rotate(NORMALS[1], pitch)
                        (q.x * total.x - q.y * total.y) / (kotlin.math.hypot(q.x, q.y) + 0.001f)
                    }!!
                    onSwipe?.invoke(swipeMove(start, t))
                    sticker = null
                    total = Offset(-100000f, 0f)
                }
            } else if (total.x > -1000f) {
                yaw += drag.x * 0.008f
                pitch = (pitch + drag.y * 0.008f).coerceIn(-1.5f, 1.5f)
            }
        }
    }) {
        hits.clear()
        val scale = size.minDimension / 5.6f
        fun view(v: Vec) = v.rotate(NORMALS[0], yaw).rotate(NORMALS[1], pitch)
        val axis = NORMALS[move?.base?.axis ?: 0]
        val order = if (view(axis).z >= 0) listOf(-1, 0, 1) else listOf(1, 0, -1)
        for (layer in order) {
            val angle = if (move != null && layer in move.base.layers) move.angle * progress() else 0f
            fun place(v: Vec) = view(v.rotate(axis, angle))
            for (x in -1..1) for (y in -1..1) for (z in -1..1) {
                val cubie = Vec(x.toFloat(), y.toFloat(), z.toFloat())
                if (cubie.dot(axis).toInt() != layer) continue
                for (n in NORMALS) {
                    val next = cubie + n
                    val outside = maxOf(kotlin.math.abs(next.x), kotlin.math.abs(next.y), kotlin.math.abs(next.z)) > 1f
                    val cut = next.dot(axis).toInt() != layer
                    if (!(outside || cut) || place(n).z <= 0f) continue
                    val a = if (n.x != 0f) NORMALS[0] else NORMALS[1]
                    val b = n.cross(a)
                    fun quad(half: Float, color: Color, sticker: Int = -1) {
                        val corners = mutableListOf<Offset>()
                        path.reset()
                        listOf(1 to 1, -1 to 1, -1 to -1, 1 to -1).forEachIndexed { i, (s, t) ->
                            val q = place(cubie + n * 0.5f + a * (s * half) + b * (t * half))
                            val o = center + Offset(q.x * scale, -q.y * scale)
                            corners.add(o)
                            if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                        }
                        path.close()
                        drawPath(path, color)
                        if (sticker >= 0) hits.add(sticker to corners)
                    }
                    quad(0.5f, Color.Black)
                    if (outside) stickerIndex(cubie, n)?.let { quad(0.44f, (Paint[facelets[it]] ?: Color.DarkGray).let { c ->
                        if (highlight == null || cubie.dot(NORMALS[highlight.axis]).toInt() in highlight.layers) c else lerp(c, Color.Black, 0.6f)
                    }, it) }
                }
            }
        }
    }
}

private fun inside(q: List<Offset>, at: Offset): Boolean {
    val sides = (0..3).map { i ->
        val a = q[i]
        val b = q[(i + 1) % 4]
        (b.x - a.x) * (at.y - a.y) - (b.y - a.y) * (at.x - a.x)
    }
    return sides.all { it >= 0 } || sides.all { it <= 0 }
}
