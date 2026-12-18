package sudoku.cli

import com.googlecode.lanterna.TextColor.ANSI
import com.googlecode.lanterna.TerminalSize
import com.googlecode.lanterna.screen.TerminalScreen
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BoardViewTest {
    @Test
    fun cyclingHighlightsDropsTheBoxThenTheLinesAndRestoresBoth() {
        val terminal = DefaultVirtualTerminal(TerminalSize(40, 20))
        val game = Game()
        game.move(-8, -8)
        TerminalScreen(terminal).use { screen ->
            screen.startScreen()
            var mode = HighlightMode.ALL_PEERS
            for (expected in listOf(HighlightMode.ALL_PEERS, HighlightMode.ROW_AND_COLUMN,
                HighlightMode.OFF, HighlightMode.ALL_PEERS)) {
                assertEquals(expected, mode)
                draw(screen, game, Panel.BOARD, mode)
                fun background(row: Int, col: Int) =
                    screen.getFrontCharacter(6 + col * 3 + col / 3, 3 + row + row / 3).backgroundColor
                val peer = background(0, 4)
                assertEquals(expected != HighlightMode.OFF, peer != ANSI.DEFAULT)
                assertEquals(peer, background(4, 0))
                assertEquals(if (expected == HighlightMode.ALL_PEERS) peer else ANSI.DEFAULT, background(1, 1))
                for (x in listOf(14, 24)) {
                    val separator = screen.getFrontCharacter(x, 3)
                    assertEquals("│", separator.characterString)
                    assertEquals(peer, separator.backgroundColor)
                    assertEquals(ANSI.DEFAULT, screen.getFrontCharacter(x, 4).backgroundColor)
                }
                for (y in listOf(6, 10)) {
                    for (x in 5..7) {
                        val separator = screen.getFrontCharacter(x, y)
                        assertEquals("─", separator.characterString)
                        assertEquals(peer, separator.backgroundColor)
                    }
                    assertEquals(ANSI.DEFAULT, screen.getFrontCharacter(8, y).backgroundColor)
                }
                assertEquals(ANSI.DEFAULT, background(4, 4))
                assertEquals(ANSI.WHITE_BRIGHT, background(0, 0))
                mode = mode.next()
            }
        }
    }

    @Test
    fun resizingRecentersTheFixedSizeBoard() {
        val terminal = DefaultVirtualTerminal()
        val game = Game()
        TerminalScreen(terminal).use { screen ->
            screen.startScreen()
            for ((width, height) in listOf(80 to 24, 151 to 53, 65 to 100, 35 to 16, 40 to 20)) {
                terminal.terminalSize = TerminalSize(width, height)
                screen.doResizeIfNecessary()
                draw(screen, game, Panel.BOARD, HighlightMode.ALL_PEERS)
                fun line(y: Int) = (0 until width).joinToString("") { x ->
                    screen.getFrontCharacter(x, y).characterString
                }
                if (width < 40) {
                    assertEquals("Resize", line(0).take(6))
                    continue
                }
                val lines = (0 until height).map(::line)
                val top = lines.indexOfFirst { '┌' in it }
                val bottom = lines.indexOfFirst { '└' in it }
                val left = lines[top].indexOf('┌')
                val right = lines[top].indexOf('┐')
                val boardHeight = bottom - top + 1
                assertEquals(31, right - left + 1)
                assertEquals(13, boardHeight)
                assertTrue((width - right - 1) - left in 0..1)
                assertEquals(left, lines[bottom].indexOf('└'))
                assertEquals(right, lines[bottom].indexOf('┘'))
                assertEquals("c check f fill h highlight n new q quit", lines[bottom + 5].trim())
                val board = lines.subList(top + 1, bottom).joinToString("")
                assertTrue(board.any { it.isDigit() })
                assertTrue('.' in board)
            }
        }
    }
}
