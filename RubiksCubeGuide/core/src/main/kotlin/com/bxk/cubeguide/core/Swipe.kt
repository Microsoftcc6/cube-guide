package com.bxk.cubeguide.core

import kotlin.math.roundToInt

/** The turn that pushes sticker i toward the direction t, which lies on its face. */
fun swipeMove(i: Int, t: Vec): Move {
    val (p, n) = stickerAt(i)
    val axis = n.cross(t)
    val layer = p.dot(axis).roundToInt()
    val bases = if (layer == 0) listOf(Base.M, Base.E, Base.S)
        else listOf(Base.U_, Base.R_, Base.F_, Base.D_, Base.L_, Base.B_)
    val base = bases.first {
        val d = NORMALS[it.axis].dot(axis).roundToInt()
        d != 0 && (layer == 0 || d == layer)
    }
    return Move(base, if (NORMALS[base.axis].dot(axis) > 0) 3 else 1)
}
