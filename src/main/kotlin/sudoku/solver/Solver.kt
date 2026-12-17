package sudoku.solver

import sudoku.model.Sudoku

interface Solver {
    fun solutions(board: Sudoku): Sequence<Sudoku>
    fun hasUniqueSolution(board: Sudoku): Boolean
}