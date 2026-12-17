package sudoku.solver

import sudoku.model.Position
import sudoku.model.Sudoku
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

class PrioritizeMostConstrainedCellsSolverTest {
    @Test
    fun `a completed board yields one independent solution`() {
        val board = Sudoku(SOLVED)
        val solution = PrioritizeMostConstrainedCellsSolver.solutions(board).single()
        assertEquals(board.board, solution.board)
        solution.unset(Position(0, 0))
        assertEquals(5, board[Position(0, 0)])
    }

    @Test
    fun `solutions use the board at call time and conflicting clues yield none`() {
        val board = Sudoku(SOLVED)
        val solutions = PrioritizeMostConstrainedCellsSolver.solutions(board)
        board[Position(0, 0)] = 3

        assertEquals(SOLVED, solutions.single().toString(compact = true))
        assertTrue(PrioritizeMostConstrainedCellsSolver.solutions(board).none())
        board.unset(Position(8, 8))
        assertTrue(PrioritizeMostConstrainedCellsSolver.solutions(board).none())
    }

    @Test
    fun `a unique puzzle yields its exact solution and preserves the input`() {
        val puzzle = Sudoku(
            """
            530070000
            600195000
            098000060
            800060003
            400803001
            700020006
            060000280
            000419005
            000080079
        """.trimIndent()
        )
        val clues = puzzle.board

        assertEquals(Sudoku(SOLVED).board, PrioritizeMostConstrainedCellsSolver.solutions(puzzle).single().board)
        assertTrue(PrioritizeMostConstrainedCellsSolver.hasUniqueSolution(puzzle))
        assertEquals(clues, puzzle.board)
    }

    @Test
    fun `a puzzle with two solutions yields each exactly once`() {
        // Removing the 6 and 7 from these two rows allows either pair ordering.
        val puzzle = Sudoku(SOLVED)
        for (row in listOf(0, 3)) {
            puzzle.unset(Position(row, 3))
            puzzle.unset(Position(row, 4))
        }
        val alternative = Sudoku(SOLVED)
        alternative[Position(0, 3)] = 7
        alternative[Position(0, 4)] = 6
        alternative[Position(3, 3)] = 6
        alternative[Position(3, 4)] = 7

        val solutions = PrioritizeMostConstrainedCellsSolver.solutions(puzzle).map { it.board }.toList()
        assertFalse(PrioritizeMostConstrainedCellsSolver.hasUniqueSolution(puzzle))
        assertEquals(2, solutions.size)
        assertEquals(setOf(Sudoku(SOLVED).board, alternative.board), solutions.toSet())
    }

    @Test
    fun `a valid puzzle with a blocked cell yields no solutions`() {
        val puzzle = Sudoku()
        for (col in 1..8) puzzle[Position(0, col)] = col
        puzzle[Position(3, 0)] = 9
        assertTrue(puzzle.isValid())
        assertTrue(PrioritizeMostConstrainedCellsSolver.solutions(puzzle).none())
        assertFalse(PrioritizeMostConstrainedCellsSolver.hasUniqueSolution(puzzle))
    }
}
