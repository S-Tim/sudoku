package sudoku.solver

import sudoku.model.Sudoku

object PrioritizeMostConstrainedCellsSolver : Solver {
    /** Lazily enumerates solutions for the board */
    override fun solutions(board: Sudoku): Sequence<Sudoku> {
        val snapshot = board.copy()
        return if (snapshot.isValid()) search(snapshot) else emptySequence()
    }

    override fun hasUniqueSolution(board: Sudoku): Boolean = solutions(board).take(2).count() == 1

    private fun search(board: Sudoku): Sequence<Sudoku> = sequence {
        val next = Sudoku.positions.asSequence()
            .filter { board[it] == 0 }
            .map { it to board.legalValues(it) }
            .minByOrNull { (_, candidates) -> candidates.size }

        if (next == null) {
            yield(board.copy())
            return@sequence
        }

        val (position, candidates) = next
        for (value in candidates.shuffled()) {
            val branch = board.copy()
            branch[position] = value
            yieldAll(search(branch))
        }
    }
}
