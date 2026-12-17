package sudoku

import sudoku.model.Sudoku
import sudoku.solver.PrioritizeMostConstrainedCellsSolver
import sudoku.solver.Solver
import kotlin.time.Duration
import kotlin.time.measureTimedValue

class Benchmark(private val solver: Solver) {
    data class Result(val solveTimes: List<Duration>, val generationTimes: List<Duration>)

    fun run(): Result {
        val puzzles = checkNotNull(javaClass.getResource("/sudoku/benchmark-puzzles.txt"))
            .readText().trim().split(Regex("""\r?\n\s*\r?\n"""))
            .map(::Sudoku)

        // Exercise both paths before collecting samples on the JVM.
        solver.solutions(puzzles.first().copy()).first()
        generateMinimalSudoku(solver)

        val solveTimes = puzzles.map { puzzle ->
            val input = puzzle.copy()
            val (solution, elapsed) = measureTimedValue { solver.solutions(input).first() }
            check(solution.isFinished() && Sudoku.positions.all { puzzle[it] == 0 || puzzle[it] == solution[it] }) {
                "Solver returned an invalid completion"
            }
            elapsed
        }
        val generationTimes = List(puzzles.size) {
            measureTimedValue { generateMinimalSudoku(solver) }.duration
        }
        return Result(solveTimes, generationTimes)
    }
}

private fun report(label: String, samples: List<Duration>) {
    val sorted = samples.sorted()
    val median = (sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]) / 2
    println("$label (${samples.size} puzzles): median $median, slowest ${sorted.last()}")
}

fun main() {
    val result = Benchmark(PrioritizeMostConstrainedCellsSolver).run()
    report("Solve to first solution", result.solveTimes)
    report("Generate minimal unique puzzle", result.generationTimes)
}
