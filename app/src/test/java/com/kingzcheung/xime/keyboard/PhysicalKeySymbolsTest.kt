package com.kingzcheung.xime.keyboard

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mockConstruction

class PhysicalKeySymbolsTest {
    private data class Sent(val action: Int, val code: Int, val meta: Int)

    private fun sentKeys(block: () -> Unit): List<Sent> {
        val events = mutableListOf<Sent>()
        mockConstruction(KeyEvent::class.java) { _, construction ->
            val args = construction.arguments()
            events += Sent(args[2] as Int, args[3] as Int, args[5] as Int)
        }.use { block() }
        return events
    }

    @Test fun navigationAndFunctionLabelsMapToCommands() {
        assertEquals(KeyEvent.KEYCODE_PAGE_UP, PhysicalKeySymbols.keyCodeForLabel("PgUp"))
        assertEquals("key:page_up", PhysicalKeySymbols.commandFor("PgUp"))
        assertEquals("key:escape", PhysicalKeySymbols.commandFor("Esc"))
        assertEquals("key:left", PhysicalKeySymbols.commandFor("←"))
        assertEquals("key:f12", PhysicalKeySymbols.commandFor("F12"))
        assertTrue(PhysicalKeySymbols.isFunctionLabel("Home"))
        assertFalse(PhysicalKeySymbols.isFunctionLabel("!"))

        assertEquals(KeyEvent.KEYCODE_PAGE_UP, PhysicalKeySymbols.keyCodeForCommand("key:page_up"))
        assertEquals(KeyEvent.KEYCODE_F5, PhysicalKeySymbols.keyCodeForCommand("key:f5"))
        assertEquals(null, PhysicalKeySymbols.keyCodeForCommand("ctrl:a"))
    }

    @Test fun fKeysAndNavigationAreComplete() {
        val categories = PhysicalKeySymbols.categories.associateBy { it.id }
        assertEquals(12, categories.getValue("functionKeys").symbols.size)
        assertEquals((1..12).map { "F$it" }, categories.getValue("functionKeys").symbols)
        assertEquals(
            listOf("Esc", "Home", "↑", "End", "PgUp", "Tab", "←", "↓", "→", "PgDn", "Ins", "Del"),
            categories.getValue("functionNav").symbols,
        )
        assertEquals(5, categories.getValue("functionNav").columns)
    }

    @Test fun physicalSymbolsCoverTheUsKeyboard() {
        val symbols = PhysicalKeySymbols.categories.first { it.id == "physicalSymbols" }.symbols
        val expected = listOf(
            "`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=",
            "~", "!", "@", "#", "$", "%", "^", "&", "*", "(", ")", "_", "+",
            "[", "]", "\\", ";", "'", ",", ".", "/",
            "{", "}", "|", ":", "\"", "<", ">", "?",
        )
        assertEquals(expected, symbols)
    }

    @Test fun modifiersAreCombinedIntoTheCommand() {
        val modifiers = setOf(ModifierShortcuts.Modifier.CTRL, ModifierShortcuts.Modifier.SHIFT)
        assertEquals("key:ctrl+shift:forward_del", PhysicalKeySymbols.commandFor("Del", modifiers))
        assertEquals(
            modifiers to KeyEvent.KEYCODE_FORWARD_DEL,
            PhysicalKeySymbols.parseCommand("key:ctrl+shift:forward_del"),
        )
        val events = sentKeys { PhysicalKeySymbols.keyEvents(KeyEvent.KEYCODE_FORWARD_DEL, modifiers, 5L) }
        val meta = KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
        assertEquals(listOf(
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_CTRL_LEFT, meta),
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, meta),
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_FORWARD_DEL, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_FORWARD_DEL, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, 0),
        ), events)
    }

    @Test fun keyEventsSendDownAndUp() {
        val events = sentKeys { PhysicalKeySymbols.keyEvents(KeyEvent.KEYCODE_PAGE_DOWN, 10L) }
        assertEquals(listOf(
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_PAGE_DOWN, 0),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_PAGE_DOWN, 0),
        ), events)
    }
}
