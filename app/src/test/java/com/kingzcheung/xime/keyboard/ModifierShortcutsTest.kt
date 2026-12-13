package com.kingzcheung.xime.keyboard

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.Mockito.mockConstruction

class ModifierShortcutsTest {
    private data class Sent(val action: Int, val code: Int, val meta: Int)

    /** Android JVM stubs 不保存 KeyEvent 字段，按 TerminalEditorTest 的办法记下构造参数。 */
    private fun sentKeys(block: () -> Unit): List<Sent> {
        val events = mutableListOf<Sent>()
        mockConstruction(KeyEvent::class.java) { _, construction ->
            val args = construction.arguments()
            events += Sent(args[2] as Int, args[3] as Int, args[5] as Int)
        }.use { block() }
        return events
    }

    @Test fun commandUsesCanonicalOrderAndLowercaseLetter() {
        val combo = setOf(ModifierShortcuts.Modifier.SHIFT, ModifierShortcuts.Modifier.CTRL)
        assertEquals("meta:ctrl+shift:a", ModifierShortcuts.command(combo, 'A'))
        assertEquals("meta:shift:a", ModifierShortcuts.command(setOf(ModifierShortcuts.Modifier.SHIFT), 'a'))
    }

    @Test fun parseRoundTripsAndRejectsOtherCommands() {
        for (modifiers in listOf(
            setOf(ModifierShortcuts.Modifier.CTRL),
            setOf(ModifierShortcuts.Modifier.ALT),
            setOf(ModifierShortcuts.Modifier.CTRL, ModifierShortcuts.Modifier.SHIFT),
        )) {
            val command = ModifierShortcuts.command(modifiers, 'x')
            assertEquals(modifiers to 'x', ModifierShortcuts.parse(command))
        }
        assertNull(ModifierShortcuts.parse("ctrl:c"))
        assertNull(ModifierShortcuts.parse("meta::a"))
        assertNull(ModifierShortcuts.parse("meta:ctrl+shift"))
        assertNull(ModifierShortcuts.parse("meta:foo:a"))
        assertNull(ModifierShortcuts.parse("meta:ctrl:ab"))
    }

    @Test fun ctrlShiftLettersCarryBothMetaBits() {
        val modifiers = setOf(ModifierShortcuts.Modifier.CTRL, ModifierShortcuts.Modifier.SHIFT)
        val meta = KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
        val events = sentKeys { ModifierShortcuts.keyEvents('x', modifiers, 100L) }
        assertEquals(listOf(
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_CTRL_LEFT, meta),
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, meta),
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_X, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_X, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, 0),
        ), events)
    }

    @Test fun altAloneSendsAltAndTheLetter() {
        val meta = KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON
        val events = sentKeys { ModifierShortcuts.keyEvents('v', setOf(ModifierShortcuts.Modifier.ALT), 1L) }
        assertEquals(listOf(
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ALT_LEFT, meta),
            Sent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_V, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_V, meta),
            Sent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ALT_LEFT, 0),
        ), events)
    }
}
