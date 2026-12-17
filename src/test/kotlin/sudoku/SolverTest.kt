package sudoku

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal val SOLVED = """
    534678912
    672195348
    198342567
    859761423
    426853791
    713924856
    961537284
    287419635
    345286179
""".trimIndent()

class SolverTest {
    @Test
    fun `a completed board yields one independent solution`() {
        val board = Sudoku(SOLVED)
        val solution = Solver.solve(board).single()
        assertEquals(board.getCells(), solution.getCells())
        solution.unset(0 to 0)
        assertEquals(5, board[0 to 0])
    }

    @Test
    fun `a unique puzzle yields its exact solution and preserves the input`() {
        val puzzle = Sudoku("""
            530070000
            600195000
            098000060
            800060003
            400803001
            700020006
            060000280
            000419005
            000080079
        """.trimIndent())
        val clues = puzzle.getCells()

        assertEquals(Sudoku(SOLVED).getCells(), Solver.solve(puzzle).single().getCells())
        assertEquals(clues, puzzle.getCells())
    }

    @Test
    fun `a puzzle with two solutions yields each exactly once`() {
        // Removing the 6 and 7 from these two rows allows either pair ordering.
        val puzzle = Sudoku(SOLVED)
        for (row in listOf(0, 3)) {
            puzzle.unset(row to 3)
            puzzle.unset(row to 4)
        }
        val alternative = Sudoku(SOLVED)
        alternative[0 to 3] = 7
        alternative[0 to 4] = 6
        alternative[3 to 3] = 6
        alternative[3 to 4] = 7

        val solutions = Solver.solve(puzzle).map { it.getCells() }.toList()
        assertEquals(2, solutions.size)
        assertEquals(setOf(Sudoku(SOLVED).getCells(), alternative.getCells()), solutions.toSet())
    }

    @Test
    fun `a valid puzzle with a blocked cell yields no solutions`() {
        val puzzle = Sudoku()
        for (col in 1..8) puzzle[0 to col] = col
        puzzle[3 to 0] = 9
        assertTrue(puzzle.isValid())
        assertTrue(Solver.solve(puzzle).none())
    }
}
