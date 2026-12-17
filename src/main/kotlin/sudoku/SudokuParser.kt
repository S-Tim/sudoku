package sudoku

internal object SudokuParser {
    private const val BAND_SEPARATOR = "------+-------+------"

    fun parse(board: String): List<MutableList<Int>> {
        val rows = board.trim().lines().map { it.trim() }
            .filterNot { it == BAND_SEPARATOR }
        require(rows.size == 9) { "Expected 9 Sudoku rows" }

        return List(9) { row ->
            val line = rows[row]
            val values = line.filterNot { it.isWhitespace() || it == '|' }
            require(values.length == 9) { "Expected 9 cells in row ${row + 1}" }
            MutableList(9) { col ->
                when (val symbol = values[col]) {
                    '.' -> 0
                    in '0'..'9' -> symbol.digitToInt()
                    else -> throw IllegalArgumentException("Invalid cell '$symbol' at row ${row + 1}, column ${col + 1}")
                }
            }
        }
    }

    fun compact(cells: List<List<Int>>): String =
        cells.joinToString("\n") { row -> row.joinToString("") }

    fun formatted(cells: List<List<Int>>): String =
        cells.chunked(3).joinToString("\n$BAND_SEPARATOR\n") { band ->
            band.joinToString("\n") { row ->
                row.chunked(3).joinToString(" | ") { group ->
                    group.joinToString(" ") { value -> if (value == 0) "." else value.toString() }
                }
            }
        }
}
