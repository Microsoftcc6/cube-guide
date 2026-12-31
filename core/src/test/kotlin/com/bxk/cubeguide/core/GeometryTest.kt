package com.bxk.cubeguide.core

import org.junit.Assert.assertEquals
import org.junit.Test

class GeometryTest {
    /** The end of every animation must match the cube state. */
    @Test fun animationMatchesState() {
        val start = Cube(String(CharArray(54) { (it + 40).toChar() }))
        for (base in Base.values()) for (turns in 1..3) {
            val move = Move(base, turns)
            val n = NORMALS[base.axis]
            val result = start.apply(move).facelets
            for (i in 0 until 54) {
                var (p, f) = stickerAt(i)
                if (p.dot(n).toInt() in base.layers) {
                    p = p.rotate(n, move.angle)
                    f = f.rotate(n, move.angle)
                }
                assertEquals("$move $i", start.facelets[i], result[stickerIndex(p, f)!!])
            }
        }
    }
}
