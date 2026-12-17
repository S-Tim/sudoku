package sudoku

import sudoku.Solver.Companion.solve


fun main() {
    val cluesLeft = mutableListOf<Int>()
    repeat(100) {
        val random = Sudoku()
        val solution = solve(random).first()

        val cellOrder =
            (0 until 9).flatMap { row -> (0 until 9).map { col -> row to col } }.shuffled()

        cellOrder.forEach { position ->
            val temp = solution[position]
            solution.unset(position)
            if (solve(solution).take(2).count() != 1) solution[position] = temp
        }
        cluesLeft.add(solution.getCells().flatMap { it.toList() }.count { it != 0 })
    }
    println("Average clues left for ${cluesLeft.size} sudokus: ${cluesLeft.sum().toDouble() / cluesLeft.size}")
}
