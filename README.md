# Sudoku

[![CI](https://github.com/S-Tim/sudoku/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/S-Tim/sudoku/actions/workflows/ci.yml)

Play Sudoku in a full-screen terminal or use the Kotlin generator and solver in
your own code. Each new game starts with a random 9×9 puzzle that has exactly
one solution. Press `c` at any point to check whether you can still finish
the puzzle with your current entries.

![Sudoku in the terminal showing the last five moves, a solvability check, and the solved board](docs/sudoku.gif)

## Build and play

Use JDK 25 to build from source. The project includes the Gradle wrapper.
From the repository root, run these commands in a terminal at least 40 columns
wide and 20 rows tall.

```sh
./gradlew installDist
./build/install/sudoku/bin/sudoku
```

The first command builds the game. Run the second command again whenever you
want to play. After changing the source, rerun `./gradlew installDist`.

The built game runs on **Java 8 or newer**. To play on another machine, copy
the entire `build/install/sudoku/` directory, keeping `bin/` and `lib/` together.
Launch `bin/sudoku` from that directory.

## Controls

Fill each row, column, and 3×3 box with the digits 1 through 9 exactly once.
Dots mark empty cells. Bold digits are fixed clues.

| Key | Action |
| --- | --- |
| Arrow keys | Move the selection. |
| `1`–`9` | Enter or replace a digit. |
| Backspace or Delete | Clear your entry. |
| `c` | Check whether any solution fits all current entries. |
| `f` | Fill a random empty cell from the original solution and select it. |
| `h` | Cycle highlights from row, column, and box (default) to row and column only, then off. |
| `n` | Start a new puzzle. If you have unfinished entries, press `y` to discard them or `n` to keep playing. |
| `?` | Show keyboard shortcuts. |
| `q` | Quit and restore the previous terminal screen. |

The game checks the board automatically when you fill the last cell. A green
message confirms a win. If the board is incorrect, conflicting digits appear
in red and you can keep editing.

## Kotlin API

The [generator](src/main/kotlin/sudoku/Main.kt) creates a **minimal** puzzle.
It starts with a complete board and tries removing clues in random order,
keeping each removal only if the solution stays unique. Every remaining clue
is necessary for uniqueness.

```kotlin
import sudoku.generateMinimalSudoku
import sudoku.model.Sudoku
import sudoku.solver.PrioritizeMostConstrainedCellsSolver

fun main() {
    val puzzle = generateMinimalSudoku()
    val solver = PrioritizeMostConstrainedCellsSolver
    val cell = Sudoku.positions.first { puzzle[it] == 0 }

    val trial = puzzle.copy()
    trial[cell] = trial.legalValues(cell).first()
    println("Still solvable? ${solver.solutions(trial).any()}")
    println(solver.solutions(puzzle).first())
}
```

[Sudoku](src/main/kotlin/sudoku/model/Sudoku.kt) uses zero-based row and
column indices. A cell reads as `0` when empty. Use `board.unset(cell)` to
clear it.

`legalValues(cell)` checks the row, column, and box. A digit can pass that
local check and still make the puzzle impossible to finish. The
[solver](src/main/kotlin/sudoku/solver/Solver.kt) returns solutions lazily,
so `.any()` stops at the first completion. Use `solver.hasUniqueSolution(board)`
to check whether exactly one completion exists.

## Tests and benchmarks

```sh
./gradlew test
./gradlew benchmark
```

The benchmark reports median and slowest times for finding the first solution
to the [sample puzzles](src/main/resources/sudoku/benchmark-puzzles.txt) and
for generating new minimal puzzles.

## License

Sudoku, including the terminal game, generator, and solver, is licensed under
the [GNU Lesser General Public License v3 or later](LICENSE) (`LGPL-3.0-or-later`).
The full terms are in [COPYING.LESSER](COPYING.LESSER) and [COPYING](COPYING).

The terminal UI uses [Lanterna](https://github.com/mabe02/lanterna), also
licensed under the LGPL v3 or later.
