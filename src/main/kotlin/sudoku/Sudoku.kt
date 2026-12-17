package sudoku

class Sudoku(cells: List<MutableList<Int>>) {
    private val cells = cells

    constructor(board: String) : this(SudokuParser.parse(board))
    constructor() : this(List(9) { MutableList(9) { 0 } })

    operator fun get(position: Pair<Int, Int>): Int {
        return cells[position.first][position.second]
    }

    operator fun set(position: Pair<Int, Int>, value: Int) {
        cells[position.first][position.second] = value
    }

    fun unset(position: Pair<Int, Int>) {
        this[position] = 0
    }

    fun isValid(): Boolean {
        fun validGroup(values: Iterable<Int>): Boolean {
            val digits = values.filter { it != 0 }
            return digits.size == digits.distinct().size
        }

        return cells.all(::validGroup) &&
                cells.indices.all { col -> validGroup(cells.map { it[col] }) } &&
                (0 until 9 step 3).all { row ->
                    (0 until 9 step 3).all { col -> validGroup(boxValues(row to col)) }
                }
    }

    fun isFinished(): Boolean {
        return cells.all { row -> row.all { it != 0 } } && isValid()
    }

    fun legalValues(position: Pair<Int, Int>): List<Int> {
        val rowValues = cells[position.first].toSet()
        val colValues = (0 until 9).map { cells[it][position.second] }.toSet()
        val threeByThreeValues = boxValues(position)

        return buildList {
            addAll(1..9)
            removeAll(rowValues)
            removeAll(colValues)
            removeAll(threeByThreeValues)
        }
    }

    fun copy(): Sudoku = Sudoku(cells.map { it.toMutableList() })

    fun getCells(): List<List<Int>> {
        return cells.map { it.toList() }
    }

    private fun boxValues(position: Pair<Int, Int>): List<Int> {
        val (row, col) = position
        val firstRow = row - row % 3
        val firstCol = col - col % 3
        return (firstRow until firstRow + 3).flatMap { r ->
            (firstCol until firstCol + 3).map { c -> cells[r][c] }
        }
    }

    override fun toString(): String = toString(compact = false)

    fun toString(compact: Boolean): String =
        if (compact) SudokuParser.compact(cells) else SudokuParser.formatted(cells)
}
