package sudoku

class Solver {
    companion object {
        fun solve(sudoku: Sudoku): Sequence<Sudoku> = sequence {
            if (sudoku.isFinished()) {
                yield(sudoku.copy())
                return@sequence
            }

            val legalMovesByPosition =
                (0 until 9).flatMap { row -> (0 until 9).map { col -> row to col } }.filter { sudoku[it] == 0 }
                    .associateWith { sudoku.legalValues(it) }

            val nextPosition = legalMovesByPosition.minBy { it.value.size }.key

            for (value in legalMovesByPosition[nextPosition]!!.shuffled()) {
                val branch = sudoku.copy()
                branch[nextPosition] = value
                yieldAll(solve(branch))
            }
        }
    }
}