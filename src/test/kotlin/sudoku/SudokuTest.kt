package sudoku

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SudokuTest {
    @Test
    fun `a new board has nine rows of nine empty cells`() {
        val board = Sudoku()
        assertEquals(List(9) { List(9) { 0 } }, board.getCells())
        assertTrue(board.isValid())
        assertFalse(board.isFinished())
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
        assertEquals(board.getCells(), Sudoku(compactOutput).getCells())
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
        val snapshot = board.getCells()
        val copy = board.copy()

        board.unset(2 to 6)
        copy[6 to 2] = 7

        assertEquals(0, board[2 to 6])
        assertEquals(0, board[6 to 2])
        assertEquals(4, copy[2 to 6])
        assertEquals(7, copy[6 to 2])
        assertEquals(4, snapshot[2][6])
        assertEquals(0, snapshot[6][2])
    }

    @Test
    fun `each kind of duplicate invalidates an otherwise valid partial board`() {
        val board = Sudoku()
        board[7 to 5] = 4
        board[0 to 0] = 4
        for (conflict in listOf(7 to 8, 2 to 5, 6 to 3)) {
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
        board.unset(0 to 0)
        assertFalse(board.isFinished())
        board[0 to 0] = 3
        assertFalse(board.isFinished())
    }

    @Test
    fun `legal values exclude digits in the row column and box`() {
        val board = Sudoku()
        board[5 to 0] = 1
        board[0 to 7] = 4
        board[3 to 6] = 8
        board[6 to 8] = 5
        assertEquals(listOf(2, 3, 5, 6, 7, 9), board.legalValues(5 to 7))
    }
}
