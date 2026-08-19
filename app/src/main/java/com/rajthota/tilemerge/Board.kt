package com.rajthota.tilemerge

import kotlin.random.Random

const val SIZE = 4
const val WINNING_TILE = 2048

enum class Direction { UP, DOWN, LEFT, RIGHT }

/**
 * An immutable 4x4 merge-puzzle board. [tiles] is row-major, 0 means empty.
 *
 * All game rules live here so they can be unit tested without an Android device.
 */
data class Board(
    val tiles: List<Int> = List(SIZE * SIZE) { 0 },
    val score: Int = 0,
) {
    operator fun get(row: Int, col: Int): Int = tiles[row * SIZE + col]

    val isFull: Boolean get() = tiles.none { it == 0 }

    val hasWon: Boolean get() = tiles.any { it >= WINNING_TILE }

    /** True when no direction produces a change, i.e. the game is over. */
    val hasMoves: Boolean
        get() = !isFull || Direction.entries.any { slide(it).tiles != tiles }

    /** Returns the board after sliding and merging in [direction]. Score is added on merges. */
    fun slide(direction: Direction): Board {
        var gained = 0
        val next = MutableList(SIZE * SIZE) { 0 }

        for (line in 0 until SIZE) {
            val values = (0 until SIZE).map { index -> tiles[indexOf(direction, line, index)] }
            val merged = mergeLine(values) { gained += it }
            merged.forEachIndexed { index, value ->
                next[indexOf(direction, line, index)] = value
            }
        }
        return Board(next, score + gained)
    }

    /** Returns a copy with a 2 (90%) or 4 (10%) placed in a random empty cell. */
    fun withRandomTile(random: Random = Random.Default): Board {
        val empty = tiles.indices.filter { tiles[it] == 0 }
        if (empty.isEmpty()) return this
        val next = tiles.toMutableList()
        next[empty.random(random)] = if (random.nextInt(10) == 0) 4 else 2
        return copy(tiles = next)
    }

    /**
     * Maps a position along a line to a flat index. [line] walks across the lines,
     * [index] walks along one line starting from the edge the tiles move toward.
     */
    private fun indexOf(direction: Direction, line: Int, index: Int): Int = when (direction) {
        Direction.LEFT -> line * SIZE + index
        Direction.RIGHT -> line * SIZE + (SIZE - 1 - index)
        Direction.UP -> index * SIZE + line
        Direction.DOWN -> (SIZE - 1 - index) * SIZE + line
    }

    companion object {
        fun newGame(random: Random = Random.Default): Board =
            Board().withRandomTile(random).withRandomTile(random)

        /**
         * Collapses one line toward index 0. Each tile merges at most once per move,
         * which is what makes 4-4-4-4 become 8-8 rather than 16.
         */
        internal fun mergeLine(values: List<Int>, onMerge: (Int) -> Unit): List<Int> {
            val packed = values.filter { it != 0 }
            val result = ArrayList<Int>(SIZE)
            var i = 0
            while (i < packed.size) {
                if (i + 1 < packed.size && packed[i] == packed[i + 1]) {
                    val sum = packed[i] * 2
                    result.add(sum)
                    onMerge(sum)
                    i += 2
                } else {
                    result.add(packed[i])
                    i += 1
                }
            }
            while (result.size < SIZE) result.add(0)
            return result
        }
    }
}
