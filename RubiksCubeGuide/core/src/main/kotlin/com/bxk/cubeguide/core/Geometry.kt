package com.bxk.cubeguide.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Vec(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec) = Vec(x + o.x, y + o.y, z + o.z)
    operator fun times(s: Float) = Vec(x * s, y * s, z * s)
    fun dot(o: Vec) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec) = Vec(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)

    /** Right-handed rotation about the unit axis n. */
    fun rotate(n: Vec, radians: Float): Vec {
        val c = cos(radians)
        return this * c + n.cross(this) * sin(radians) + n * (n.dot(this) * (1 - c))
    }
}

/** Face normals in URFDLB order. */
val NORMALS = listOf(
    Vec(0f, 1f, 0f), Vec(1f, 0f, 0f), Vec(0f, 0f, 1f),
    Vec(0f, -1f, 0f), Vec(-1f, 0f, 0f), Vec(0f, 0f, -1f)
)

/** Full angle of an animated move. Clockwise is negative. */
val Move.angle: Float get() = (if (turns == 3) 1 else -turns) * (PI / 2).toFloat()
