package sudoku.model

import sudoku.solver.SOLVED
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SudokuTest {
    @Test
    fun `assigning zero preserves the digit and unset clears it`() {
        val board = Sudoku()
        val position = Position(3, 5)
        board[position] = 9

        assertFailsWith<IllegalArgumentException> { board[position] = 0 }
        assertEquals(9, board[position])
        board.unset(position)
        assertEquals(0, board[position])
    }

    @Test
    fun `a new board has nine rows of nine empty cells`() {
        val board = Sudoku()
        assertEquals(List(9) { List(9) { 0 } }, board.board)
        assertTrue(board.isValid())
        assertFalse(board.isFinished())
    }

    @Test
    fun `board owns its rows and validates dimensions and values`() {
        val rows = List(9) { MutableList(9) { 0 } }
        val board = Sudoku(rows)
        rows[0][0] = 9
        assertEquals(0, board[Position(0, 0)])
        for (value in listOf(-1, 10)) {
            rows[0][0] = value
            assertFailsWith<IllegalArgumentException> { Sudoku(rows) }
            assertFailsWith<IllegalArgumentException> { board[Position(0, 0)] = value }
        }
        val emptyRow = List(9) { 0 }
        assertFailsWith<IllegalArgumentException> { Sudoku(List(8) { emptyRow }) }
        assertFailsWith<IllegalArgumentException> { Sudoku(List(8) { emptyRow } + listOf(emptyRow + 0)) }
    }

    @Test
    fun `compact and formatted boards parse and print consistently`() {
        val compact = """
            100000002
            030000000
            000400000
            000050000
            000006000
            000000700
            000000080
            000000009
            .........
        """.trimIndent()
        val formatted = """
            1 . . | . . . | . . 2
            . 3 . | . . . | . . .
            . . . | 4 . . | . . .
            ------+-------+------
            . . . | . 5 . | . . .
            . . . | . . 6 | . . .
            . . . | . . . | 7 . .
            ------+-------+------
            . . . | . . . | . 8 .
            . . . | . . . | . . 9
            . . . | . . . | . . .
        """.trimIndent()

        assertEquals(formatted, Sudoku(compact).toString())
        val board = Sudoku(formatted)
        val compactOutput = board.toString(compact = true)
        assertEquals(compact.replace('.', '0'), compactOutput)
        assertEquals(board.board, Sudoku(compactOutput).board)
        assertEquals(formatted, board.toString(compact = false))
    }

    @Test
    fun `parser rejects malformed dimensions and unknown symbols`() {
        val row = "........."
        val validRows = List(9) { row }
        for (rows in listOf(validRows.drop(1), validRows + row)) {
            assertFailsWith<IllegalArgumentException> { Sudoku(rows.joinToString("\n")) }
        }
        for (badRow in listOf("........", "..........", "....x....")) {
            val rows = validRows.dropLast(1) + badRow
            assertFailsWith<IllegalArgumentException> { Sudoku(rows.joinToString("\n")) }
        }
    }

    @Test
    fun `copies and cell snapshots are independent of later edits`() {
        val cells = List(9) { MutableList(9) { 0 } }
        cells[2][6] = 4
        val board = Sudoku(cells)
        val snapshot = board.board
        val copy = board.copy()

        board.unset(Position(2, 6))
        copy[Position(6, 2)] = 7

        assertEquals(0, board[Position(2, 6)])
        assertEquals(0, board[Position(6, 2)])
        assertEquals(4, copy[Position(2, 6)])
        assertEquals(7, copy[Position(6, 2)])
        assertEquals(4, snapshot[2][6])
        assertEquals(0, snapshot[6][2])
    }

    @Test
    fun `each kind of duplicate invalidates an otherwise valid partial board`() {
        val board = Sudoku()
        board[Position(7, 5)] = 4
        board[Position(0, 0)] = 4
        for (conflict in listOf(Position(7, 8), Position(2, 5), Position(6, 3))) {
            assertTrue(board.isValid())
            board[conflict] = 4
            assertFalse(board.isValid(), "Expected a conflict at $conflict")
            board.unset(conflict)
        }
    }

    @Test
    fun `only complete valid boards are finished`() {
        val board = Sudoku(SOLVED)
        assertTrue(board.isFinished())
        board.unset(Position(0, 0))
        assertFalse(board.isFinished())
        board[Position(0, 0)] = 3
        assertFalse(board.isFinished())
    }

    @Test
    fun `legal values exclude digits in the row column and box`() {
        val board = Sudoku()
        board[Position(5, 0)] = 1
        board[Position(0, 7)] = 4
        board[Position(3, 6)] = 8
        board[Position(6, 8)] = 5
        assertEquals(listOf(2, 3, 5, 6, 7, 9), board.legalValues(Position(5, 7)))
    }
}
