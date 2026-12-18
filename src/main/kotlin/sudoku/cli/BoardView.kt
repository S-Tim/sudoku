package sudoku.cli

import com.googlecode.lanterna.SGR
import com.googlecode.lanterna.TextColor
import com.googlecode.lanterna.TextColor.ANSI
import com.googlecode.lanterna.screen.Screen
import sudoku.model.Sudoku

private val peerBackground = TextColor.RGB(44, 58, 76)

internal fun draw(screen: Screen, game: Game, panel: Panel, highlightMode: HighlightMode) {
    val size = screen.terminalSize
    val pen = screen.newTextGraphics()
    pen.fill(' ')
    if (size.columns < 40 || size.rows < 20) {
        pen.putString(0, 0, "Resize to at least 40 x 20. Q to quit.".take(size.columns))
        screen.refresh()
        return
    }

    fun line(row: Int, text: String) {
        pen.putString((size.columns - text.length) / 2, row, text)
    }

    if (panel == Panel.HELP) {
        val help = listOf("Arrow keys   Move selection", "1-9          Enter a digit",
            "Backspace    Clear entry", "C            Check solvability", "F            Fill a random empty cell",
            "H            Cycle highlight modes", "N            New puzzle", "Q            Quit")
        val top = (size.rows - 11) / 2
        help.forEachIndexed { index, text -> pen.putString((size.columns - 36) / 2, top + index, text) }
        line(top + 10, "Press any key to return")
        screen.refresh()
        return
    }

    val top = (size.rows - 20) / 2 + 2
    val left = (size.columns - 31) / 2
    val highlightLines = highlightMode != HighlightMode.OFF
    for (band in 0..3) {
        val border = when (band) {
            0 -> "┌─────────┬─────────┬─────────┐"
            3 -> "└─────────┴─────────┴─────────┘"
            else -> "├─────────┼─────────┼─────────┤"
        }
        val y = top + band * 4
        line(y, border)
        if (highlightLines && band in 1..2) {
            val selectedCol = game.selected.col
            val x = left + 1 + selectedCol * 3 + selectedCol / 3
            pen.backgroundColor = peerBackground
            pen.putString(x, y, "───")
            pen.backgroundColor = ANSI.DEFAULT
        }
    }
    val full = game.full
    val solved = full && game.solved
    for (cell in Sudoku.positions) {
        val row = top + 1 + cell.row + cell.row / 3
        val col = left + 1 + cell.col * 3 + cell.col / 3
        val selected = cell == game.selected
        val background = when {
            selected -> ANSI.WHITE_BRIGHT
            !highlightLines -> ANSI.DEFAULT
            cell.row == game.selected.row || cell.col == game.selected.col -> peerBackground
            highlightMode == HighlightMode.ALL_PEERS && cell.sameBox(game.selected) -> peerBackground
            else -> ANSI.DEFAULT
        }
        pen.backgroundColor = background
        pen.foregroundColor = when {
            full && !solved && game.conflictsAt(cell) -> if (selected) ANSI.RED else ANSI.RED_BRIGHT
            selected -> ANSI.BLACK
            game.isClue(cell) && background == ANSI.DEFAULT -> ANSI.DEFAULT
            game.isClue(cell) -> ANSI.WHITE_BRIGHT
            background == ANSI.DEFAULT -> ANSI.CYAN
            else -> ANSI.CYAN_BRIGHT
        }
        if (game.isClue(cell)) pen.enableModifiers(SGR.BOLD)
        val digit = game.board[cell]
        pen.putString(col, row, if (digit == 0) " . " else " $digit ")
        pen.disableModifiers(SGR.BOLD)
        pen.backgroundColor = ANSI.DEFAULT
        pen.foregroundColor = ANSI.DEFAULT
        if (cell.col % 3 == 0) {
            if (highlightLines && cell.col > 0 && cell.row == game.selected.row) pen.backgroundColor = peerBackground
            pen.setCharacter(col - 1, row, '│')
            pen.backgroundColor = ANSI.DEFAULT
        }
        if (cell.col == 8) pen.setCharacter(col + 3, row, '│')
    }

    val status = when {
        panel == Panel.CONFIRM_NEW -> "Discard entries and start over? [y/n]"
        solved -> "Solved! Press n for a new game."
        full -> "Board is full but incorrect."
        else -> game.message
    }
    pen.foregroundColor = when {
        panel == Panel.CONFIRM_NEW -> ANSI.DEFAULT
        solved -> ANSI.GREEN
        full -> ANSI.RED
        else -> ANSI.DEFAULT
    }
    line(top + 14, status)
    pen.foregroundColor = ANSI.DEFAULT
    line(top + 16, "↑↓←→ move  1-9 enter  ⌫ clear  ? help")
    line(top + 17, "c check f fill h highlight n new q quit")
    screen.refresh()
}
