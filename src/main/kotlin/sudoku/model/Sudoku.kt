package sudoku.model

import sudoku.SudokuParser

class Sudoku(cells: List<List<Int>>) {
    companion object {
        val positions: List<Position> = List(81) { Position(it / 9, it % 9) }
    }

    init {
        require(cells.size == 9 && cells.all { it.size == 9 }) { "Expected a 9 by 9 board" }
        require(cells.all { row -> row.all { it in 0..9 } }) { "Cell values must be in 0..9" }
    }

    private val cells = cells.map { it.toMutableList() }

    val board: List<List<Int>>
        get() = cells.map { it.toList() }

    constructor(board: String) : this(SudokuParser.parse(board))
    constructor() : this(List(9) { MutableList(9) { 0 } })

    fun isValid(): Boolean {
        fun validGroup(values: Iterable<Int>): Boolean {
            val digits = values.filter { it != 0 }
            return digits.size == digits.distinct().size
        }

        return cells.all(::validGroup) &&
                cells.indices.all { col -> validGroup(cells.map { it[col] }) } &&
                (0 until 9 step 3).all { row ->
                    (0 until 9 step 3).all { col -> validGroup(threeByThreeValues(Position(row, col))) }
                }
    }

    fun isFinished(): Boolean {
        return cells.all { row -> row.all { it != 0 } } && isValid()
    }

    fun legalValues(position: Position): List<Int> {
        val rowValues = cells[position.row].toSet()
        val colValues = (0 until 9).map { cells[it][position.col] }.toSet()
        val threeByThreeValues = threeByThreeValues(position)

        return buildList {
            addAll(1..9)
            removeAll(rowValues)
            removeAll(colValues)
            removeAll(threeByThreeValues)
        }
    }

    private fun threeByThreeValues(position: Position): List<Int> {
        val (row, col) = position
        val firstRow = row - row % 3
        val firstCol = col - col % 3
        return (firstRow until firstRow + 3).flatMap { r ->
            (firstCol until firstCol + 3).map { c -> cells[r][c] }
        }
    }

    operator fun get(position: Position): Int {
        return cells[position.row][position.col]
    }

    operator fun set(position: Position, value: Int) {
        require(value in 1..9) { "Cell value must be in 1..9. Use unset to clear a cell." }
        cells[position.row][position.col] = value
    }

    fun unset(position: Position) {
        cells[position.row][position.col] = 0
    }

    fun copy(): Sudoku = Sudoku(cells)

    override fun toString(): String = toString(compact = false)

    fun toString(compact: Boolean): String =
        if (compact) SudokuParser.compact(cells) else SudokuParser.formatted(cells)
}
