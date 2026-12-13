package com.kingzcheung.xime.keyboard

import android.view.KeyCharacterMap
import android.view.KeyEvent

/**
 * 英文 26 键上方的修饰键行（用户 12-13）：Ctrl / Alt / Shift 点一下点亮，再按字母发组合键。
 *
 * 和「按住 !@# 当 Ctrl」同一套出口：命令名经 [GestureAction.COMMAND] 交给输入法服务，
 * 服务再按组合发按键；Ctrl 单独使用时仍走 Ctrl+A/C/X/V 的编辑动作。
 */
object ModifierShortcuts {

    /** 一行里的三个修饰键；顺序就是显示顺序。 */
    enum class Modifier(val label: String, val keyCode: Int, val meta: Int) {
        CTRL("Ctrl", KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON),
        ALT("Alt", KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON),
        SHIFT("Shift", KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON),
    }

    private const val PREFIX = "meta:"

    /** 命令名：`meta:ctrl+shift:a`（修饰键按 Ctrl/Alt/Shift 顺序，字母小写）。 */
    fun command(modifiers: Set<Modifier>, letter: Char): String {
        require(letter.lowercaseChar() in 'a'..'z') { "not a letter: $letter" }
        val names = Modifier.entries.filter { it in modifiers }.joinToString("+") { it.name.lowercase() }
        return "$PREFIX$names:${letter.lowercaseChar()}"
    }

    /** 解析 [command]；不是修饰键组合（或修饰键写错）时返回 null。 */
    fun parse(command: String): Pair<Set<Modifier>, Char>? {
        if (!command.startsWith(PREFIX)) return null
        val rest = command.removePrefix(PREFIX)
        val colon = rest.lastIndexOf(':')
        if (colon <= 0 || colon == rest.lastIndex) return null
        val letter = rest.substring(colon + 1).singleOrNull()?.takeIf { it in 'a'..'z' } ?: return null
        val names = rest.substring(0, colon).split('+')
        val modifiers = names.mapNotNull { name -> Modifier.entries.firstOrNull { it.name.equals(name, ignoreCase = true) } }
        if (modifiers.size != names.size || modifiers.isEmpty()) return null
        return modifiers.toSet() to letter
    }

    /**
     * 修饰键按下、字母按下抬起（带组合状态）、修饰键抬起；和实体键盘一样交给应用处理。
     * Ctrl 单独用时服务改走编辑动作，不调用这里。
     */
    fun keyEvents(letter: Char, modifiers: Set<Modifier>, now: Long): List<KeyEvent> {
        require(letter.lowercaseChar() in 'a'..'z') { "not a letter: $letter" }
        val ordered = Modifier.entries.filter { it in modifiers }
        if (ordered.isEmpty()) return emptyList()
        val meta = ordered.fold(0) { acc, modifier -> acc or modifier.meta }
        val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
        fun event(action: Int, keyCode: Int, metaState: Int) =
            KeyEvent(now, now, action, keyCode, 0, metaState, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags)
        val keyCode = KeyEvent.KEYCODE_A + (letter.lowercaseChar() - 'a')
        return ordered.map { event(KeyEvent.ACTION_DOWN, it.keyCode, meta) } +
            event(KeyEvent.ACTION_DOWN, keyCode, meta) +
            event(KeyEvent.ACTION_UP, keyCode, meta) +
            ordered.reversed().map { event(KeyEvent.ACTION_UP, it.keyCode, 0) }
    }
}
