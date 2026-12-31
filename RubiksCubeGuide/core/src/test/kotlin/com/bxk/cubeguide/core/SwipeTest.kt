package com.bxk.cubeguide.core

import org.junit.Assert.assertEquals
import org.junit.Test

class SwipeTest {
    @Test fun stickerMovesTheWaySwiped() {
        for (i in 0 until 54) for (t in NORMALS) {
            val (p, n) = stickerAt(i)
            if (t.dot(n) != 0f) continue
            val m = swipeMove(i, t)
            val a = NORMALS[m.base.axis]
            val q = p.rotate(a, m.angle)
            val f = n.rotate(a, m.angle)
            val start = Cube(String(CharArray(54) { (it + 40).toChar() }))
            assertEquals(start.facelets[i], start.apply(m).facelets[stickerIndex(q, f)!!])
            // The face the sticker started on turns toward t.
            assertEquals(1f, f.dot(t), 0.01f)
        }
    }
}
