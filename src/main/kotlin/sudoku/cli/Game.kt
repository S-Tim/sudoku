package sudoku.cli

import sudoku.generateMinimalSudoku
import sudoku.model.Position
import sudoku.model.Sudoku
import sudoku.solver.PrioritizeMostConstrainedCellsSolver

internal class Game(private val clues: Sudoku = generateMinimalSudoku()) {
    private val solver = PrioritizeMostConstrainedCellsSolver
    private val solution = solver.solutions(clues).first()
    val board = clues.copy()
    var selected = Sudoku.positions.first { !isClue(it) }
        private set
    var message = ""
        private set

    val full get() = Sudoku.positions.none { board[it] == 0 }
    val solved get() = board.isFinished()
    val hasEntries get() = Sudoku.positions.any { !isClue(it) && board[it] != 0 }

    fun isClue(position: Position) = clues[position] != 0

    fun move(rows: Int, columns: Int) {
        selected = Position((selected.row + rows).coerceIn(0, 8), (selected.col + columns).coerceIn(0, 8))
    }

    fun enter(value: Int) {
        if (isClue(selected)) {
            message = "That cell is a fixed clue."
            return
        }
        if (value == 0) board.unset(selected) else board[selected] = value
        message = ""
    }

    fun fillRandom() {
        val empty = Sudoku.positions.filter { board[it] == 0 }.randomOrNull() ?: return
        selected = empty
        enter(solution[empty])
    }

    fun checkSolvability() {
        message = if (solver.solutions(board).any()) "Still solvable." else "No solution with these entries."
    }

    fun conflictsAt(cell: Position) = Sudoku.positions.any { other ->
        cell != other && board[cell] != 0 && board[cell] == board[other] &&
            (cell.row == other.row || cell.col == other.col || cell.sameBox(other))
    }
}

internal fun Position.sameBox(other: Position) = row / 3 == other.row / 3 && col / 3 == other.col / 3
