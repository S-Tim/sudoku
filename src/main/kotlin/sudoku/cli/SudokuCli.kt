package sudoku.cli

import com.googlecode.lanterna.input.KeyType
import com.googlecode.lanterna.screen.Screen
import com.googlecode.lanterna.screen.TerminalScreen
import com.googlecode.lanterna.terminal.DefaultTerminalFactory
import com.googlecode.lanterna.terminal.ansi.UnixLikeTerminal.CtrlCBehaviour

fun main() {
    val factory = DefaultTerminalFactory().setForceTextTerminal(true)
        .setUnixTerminalCtrlCBehaviour(CtrlCBehaviour.TRAP)
    factory.createTerminal().use { terminal ->
        TerminalScreen(terminal).use { screen ->
            screen.startScreen()
            screen.cursorPosition = null
            play(screen)
        }
    }
}

internal enum class Panel { BOARD, HELP, CONFIRM_NEW }

internal enum class HighlightMode {
    ALL_PEERS, ROW_AND_COLUMN, OFF;

    fun next(): HighlightMode = entries[(ordinal + 1) % entries.size]
}

private fun play(screen: Screen) {
    var game = Game()
    var panel = Panel.BOARD
    var highlightMode = HighlightMode.ALL_PEERS
    var redraw = true
    while (true) {
        if (screen.doResizeIfNecessary() != null || redraw) {
            draw(screen, game, panel, highlightMode)
            redraw = false
        }
        val key = screen.pollInput()
        if (key == null) {
            Thread.sleep(25)
            continue
        }
        val char = key.character?.lowercaseChar()
        if (key.keyType == KeyType.EOF || char == 'q' || (key.isCtrlDown && char == 'c')) return
        redraw = true
        when (panel) {
            Panel.HELP -> panel = Panel.BOARD
            Panel.CONFIRM_NEW -> when {
                char == 'y' -> {
                    game = Game()
                    panel = Panel.BOARD
                }
                char == 'n' || key.keyType == KeyType.Escape -> panel = Panel.BOARD
            }
            Panel.BOARD -> when (key.keyType) {
                KeyType.ArrowUp -> game.move(-1, 0)
                KeyType.ArrowDown -> game.move(1, 0)
                KeyType.ArrowLeft -> game.move(0, -1)
                KeyType.ArrowRight -> game.move(0, 1)
                KeyType.Backspace, KeyType.Delete -> game.enter(0)
                KeyType.Character -> when (char) {
                    in '1'..'9' -> game.enter(char!!.digitToInt())
                    'c' -> game.checkSolvability()
                    'h' -> highlightMode = highlightMode.next()
                    'f' -> game.fillRandom()
                    '?' -> panel = Panel.HELP
                    'n' -> if (game.hasEntries && !game.solved) panel = Panel.CONFIRM_NEW else game = Game()
                }
                else -> Unit
            }
        }
    }
}
