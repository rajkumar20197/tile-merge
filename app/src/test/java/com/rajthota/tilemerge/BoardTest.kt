package com.rajthota.tilemerge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BoardTest {

    private fun board(vararg rows: List<Int>) = Board(rows.flatMap { it })

    @Test
    fun `merging a line collapses equal neighbours once`() {
        var gained = 0
        val result = Board.mergeLine(listOf(4, 4, 4, 4)) { gained += it }
        assertEquals(listOf(8, 8, 0, 0), result)
        assertEquals(16, gained)
    }

    @Test
    fun `merging leaves unequal tiles alone but packs them`() {
        val result = Board.mergeLine(listOf(0, 2, 0, 4)) { }
        assertEquals(listOf(2, 4, 0, 0), result)
    }

    @Test
    fun `merging the far pair does not chain into the near pair`() {
        val result = Board.mergeLine(listOf(2, 2, 4, 0)) { }
        assertEquals(listOf(4, 4, 0, 0), result)
    }

    @Test
    fun `slide left packs every row toward the left edge`() {
        val start = board(
            listOf(0, 2, 2, 0),
            listOf(4, 0, 0, 4),
            listOf(0, 0, 0, 8),
            listOf(2, 4, 2, 4),
        )
        val moved = start.slide(Direction.LEFT)
        assertEquals(
            listOf(
                4, 0, 0, 0,
                8, 0, 0, 0,
                8, 0, 0, 0,
                2, 4, 2, 4,
            ),
            moved.tiles,
        )
        assertEquals(12, moved.score)
    }

    @Test
    fun `slide right packs every row toward the right edge`() {
        val moved = board(
            listOf(2, 2, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ).slide(Direction.RIGHT)
        assertEquals(4, moved[0, 3])
        assertEquals(0, moved[0, 2])
    }

    @Test
    fun `slide up packs every column toward the top edge`() {
        val moved = board(
            listOf(2, 0, 0, 0),
            listOf(2, 0, 0, 0),
            listOf(4, 0, 0, 0),
            listOf(4, 0, 0, 0),
        ).slide(Direction.UP)
        assertEquals(listOf(4, 8, 0, 0), (0 until SIZE).map { moved[it, 0] })
        assertEquals(12, moved.score)
    }

    @Test
    fun `slide down packs every column toward the bottom edge`() {
        val moved = board(
            listOf(2, 0, 0, 0),
            listOf(2, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ).slide(Direction.DOWN)
        assertEquals(4, moved[3, 0])
        assertEquals(0, moved[2, 0])
    }

    @Test
    fun `a full board with no equal neighbours has no moves`() {
        val stuck = board(
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2),
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2),
        )
        assertTrue(stuck.isFull)
        assertFalse(stuck.hasMoves)
    }

    @Test
    fun `a full board with an equal neighbour still has moves`() {
        val playable = board(
            listOf(2, 2, 2, 4),
            listOf(4, 2, 4, 2),
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2),
        )
        assertTrue(playable.isFull)
        assertTrue(playable.hasMoves)
    }

    @Test
    fun `a new game starts with exactly two tiles and no score`() {
        repeat(50) { seed ->
            val fresh = Board.newGame(Random(seed))
            assertEquals(2, fresh.tiles.count { it != 0 })
            assertTrue(fresh.tiles.all { it == 0 || it == 2 || it == 4 })
            assertEquals(0, fresh.score)
        }
    }

    @Test
    fun `random tile fills exactly one empty cell`() {
        val before = board(
            listOf(2, 4, 8, 16),
            listOf(2, 4, 8, 16),
            listOf(2, 4, 8, 16),
            listOf(2, 4, 8, 0),
        )
        val after = before.withRandomTile(Random(1))
        assertTrue(after.isFull)
        assertTrue(after[3, 3] == 2 || after[3, 3] == 4)
    }

    @Test
    fun `winning is detected at 2048`() {
        assertFalse(Board.newGame(Random(0)).hasWon)
        assertTrue(board(
            listOf(2048, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ).hasWon)
    }

    @Test
    fun `a random playthrough always ends in a legal terminal state`() {
        val random = Random(42)
        var current = Board.newGame(random)
        var guard = 0
        while (current.hasMoves && guard++ < 20_000) {
            val moved = current.slide(Direction.entries.random(random))
            if (moved.tiles != current.tiles) current = moved.withRandomTile(random)
        }
        assertFalse(current.hasMoves)
        assertTrue(current.isFull)
        assertTrue(current.score > 0)
    }
}
