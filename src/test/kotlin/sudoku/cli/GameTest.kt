package sudoku.cli

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import sudoku.model.Position
import sudoku.model.Sudoku

class GameTest {
    @Test
    fun randomFillUsesOriginalSolutionEvenAfterAnIncorrectEntry() {
        val game = Game(Sudoku("""
            ..4678912
            672195348
            198342567
            859761423
            426853791
            713924856
            961537284
            287419635
            345286179
        """.trimIndent()))
        game.enter(3)
        game.checkSolvability()
        assertEquals("No solution with these entries.", game.message)
        game.fillRandom()
        assertEquals(Position(0, 1), game.selected)
        assertEquals(3, game.board[game.selected])
        assertTrue(game.full)
        assertFalse(game.solved)
        assertTrue(game.conflictsAt(game.selected))

        game.move(0, -1)
        game.enter(0)
        game.checkSolvability()
        assertEquals("Still solvable.", game.message)
        game.fillRandom()
        assertTrue(game.solved)
        game.move(1, 0)
        game.enter(0)
        assertTrue(game.solved)
    }
}
