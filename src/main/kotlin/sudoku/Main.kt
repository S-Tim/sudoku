package sudoku

fun generateMinimalSudoku(): Sudoku {
    val board = Solver.solutions(Sudoku()).first()
    val randomPositions = Sudoku.positions.shuffled()

    randomPositions.forEach { position ->
        val temp = board[position]
        board.unset(position)
        if (!Solver.hasUniqueSolution(board)) board[position] = temp
    }

    return board
}

fun main() {
    println("Random minimal Sudoku with unique solution:")
    println(generateMinimalSudoku())
    println()

    val cluesLeft = List(50) { generateMinimalSudoku().board.flatten().count { it != 0 } }
    println("Average clues left for ${cluesLeft.size} sudokus: ${cluesLeft.sum().toDouble() / cluesLeft.size}")
}
