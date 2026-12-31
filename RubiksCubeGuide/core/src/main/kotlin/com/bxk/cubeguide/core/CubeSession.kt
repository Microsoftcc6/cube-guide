package com.bxk.cubeguide.core

/** Current cube plus undo and redo history. */
class CubeSession {
    var cube = Cube()
        private set
    private val done = ArrayDeque<Move>()
    private val undone = ArrayDeque<Move>()

    fun perform(move: Move) {
        cube = cube.apply(move)
        done.addLast(move)
        undone.clear()
    }

    fun undo(): Move? = done.removeLastOrNull()?.let {
        undone.addLast(it)
        it.inverse().also { m -> cube = cube.apply(m) }
    }

    fun redo(): Move? = undone.removeLastOrNull()?.also {
        done.addLast(it)
        cube = cube.apply(it)
    }

    fun load(state: Cube) {
        reset()
        cube = state
    }

    fun reset() {
        cube = Cube()
        done.clear()
        undone.clear()
    }
}
