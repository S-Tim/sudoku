package sudoku

interface Solver {
    fun solutions(board: Sudoku): Sequence<Sudoku>
    fun hasUniqueSolution(board: Sudoku): Boolean
}