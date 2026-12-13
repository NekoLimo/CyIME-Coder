package com.kingzcheung.xime.keyboard

import android.view.KeyCharacterMap
import android.view.KeyEvent
import com.kingzcheung.xime.data.SymbolCategory

/**
 * 实体键盘页（Fn）：导航键、F1–F12 和 US 实体键盘上的全部符号。
 *
 * 导航/F 键发真实 KeyEvent（终端、编辑器能收到），符号按普通文本上屏。
 * 页面本身复用符号页的标签和网格，入口是英文 26 键修饰键行的 Fn 键。
 */
object PhysicalKeySymbols {

    /** 导航键标签 → 发出去的按键。 */
    private val navigation = linkedMapOf(
        "Esc" to KeyEvent.KEYCODE_ESCAPE,
        "Home" to KeyEvent.KEYCODE_MOVE_HOME,
        "↑" to KeyEvent.KEYCODE_DPAD_UP,
        "End" to KeyEvent.KEYCODE_MOVE_END,
        "PgUp" to KeyEvent.KEYCODE_PAGE_UP,
        "Tab" to KeyEvent.KEYCODE_TAB,
        "←" to KeyEvent.KEYCODE_DPAD_LEFT,
        "↓" to KeyEvent.KEYCODE_DPAD_DOWN,
        "→" to KeyEvent.KEYCODE_DPAD_RIGHT,
        "PgDn" to KeyEvent.KEYCODE_PAGE_DOWN,
        "Ins" to KeyEvent.KEYCODE_INSERT,
        "Del" to KeyEvent.KEYCODE_FORWARD_DEL,
    )

    private val functionKeys: List<Pair<String, Int>> = (1..12).map { "F$it" to (KeyEvent.KEYCODE_F1 + it - 1) }

    /** 标签 → KeyEvent code；不是导航/F 键时 null。 */
    fun keyCodeForLabel(label: String): Int? =
        navigation[label] ?: functionKeys.firstOrNull { it.first == label }?.second

    /** 标签对应的命令名（`key:escape`、`key:ctrl+shift:forward_del`）；不是导航/F 键时 null。 */
    fun commandFor(
        label: String,
        modifiers: Set<ModifierShortcuts.Modifier> = emptySet(),
    ): String? {
        val keyCode = keyCodeForLabel(label) ?: return null
        val names = ModifierShortcuts.Modifier.entries.filter { it in modifiers }
            .joinToString("+") { it.name.lowercase() }
        return if (names.isEmpty()) "key:${commandName(keyCode)}" else "key:$names:${commandName(keyCode)}"
    }

    fun isFunctionLabel(label: String): Boolean = keyCodeForLabel(label) != null

    /** `key:ctrl+shift:forward_del` → (Ctrl+Shift, KEYCODE_FORWARD_DEL)；未知命令返回 null。 */
    fun parseCommand(command: String): Pair<Set<ModifierShortcuts.Modifier>, Int>? {
        if (!command.startsWith("key:")) return null
        val rest = command.removePrefix("key:")
        val colon = rest.indexOf(':')
        val modifiers: Set<ModifierShortcuts.Modifier>
        val name: String
        if (colon < 0) {
            modifiers = emptySet()
            name = rest
        } else {
            modifiers = parseModifiers(rest.substring(0, colon)) ?: return null
            name = rest.substring(colon + 1)
        }
        val keyCode = keyCodeForName(name) ?: return null
        return modifiers to keyCode
    }

    fun keyCodeForCommand(command: String): Int? = parseCommand(command)?.second

    fun keyEvents(keyCode: Int, now: Long): List<KeyEvent> = keyEvents(keyCode, emptySet(), now)

    fun keyEvents(
        keyCode: Int,
        modifiers: Set<ModifierShortcuts.Modifier>,
        now: Long,
    ): List<KeyEvent> {
        val ordered = ModifierShortcuts.Modifier.entries.filter { it in modifiers }
        val meta = ordered.fold(0) { acc, modifier -> acc or modifier.meta }
        val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
        fun event(action: Int, code: Int, metaState: Int) =
            KeyEvent(now, now, action, code, 0, metaState, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags)
        if (ordered.isEmpty()) {
            return listOf(event(KeyEvent.ACTION_DOWN, keyCode, 0), event(KeyEvent.ACTION_UP, keyCode, 0))
        }
        return ordered.map { event(KeyEvent.ACTION_DOWN, it.keyCode, meta) } +
            event(KeyEvent.ACTION_DOWN, keyCode, meta) +
            event(KeyEvent.ACTION_UP, keyCode, meta) +
            ordered.reversed().map { event(KeyEvent.ACTION_UP, it.keyCode, 0) }
    }

    private fun parseModifiers(part: String): Set<ModifierShortcuts.Modifier>? {
        val names = part.split('+')
        val modifiers = names.mapNotNull { name ->
            ModifierShortcuts.Modifier.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
        if (modifiers.isEmpty() || modifiers.size != names.size) return null
        return modifiers.toSet()
    }

    private fun keyCodeForName(name: String): Int? =
        navigation.entries.firstOrNull { commandName(it.value) == name }?.value
            ?: functionKeys.firstOrNull { commandName(it.second) == name }?.second

    private fun commandName(keyCode: Int): String = when (keyCode) {
        KeyEvent.KEYCODE_ESCAPE -> "escape"
        KeyEvent.KEYCODE_TAB -> "tab"
        KeyEvent.KEYCODE_DPAD_LEFT -> "left"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "right"
        KeyEvent.KEYCODE_DPAD_UP -> "up"
        KeyEvent.KEYCODE_DPAD_DOWN -> "down"
        KeyEvent.KEYCODE_MOVE_HOME -> "home"
        KeyEvent.KEYCODE_MOVE_END -> "end"
        KeyEvent.KEYCODE_PAGE_UP -> "page_up"
        KeyEvent.KEYCODE_PAGE_DOWN -> "page_down"
        KeyEvent.KEYCODE_INSERT -> "insert"
        KeyEvent.KEYCODE_FORWARD_DEL -> "forward_del"
        in KeyEvent.KEYCODE_F1..KeyEvent.KEYCODE_F12 -> "f${keyCode - KeyEvent.KEYCODE_F1 + 1}"
        else -> keyCode.toString()
    }

    /** 实体键盘 US 布局上的数字和符号，按行排。 */
    private val physicalSymbols = listOf(
        "`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=",
        "~", "!", "@", "#", "$", "%", "^", "&", "*", "(", ")", "_", "+",
        "[", "]", "\\", ";", "'", ",", ".", "/",
        "{", "}", "|", ":", "\"", "<", ">", "?",
    )

    /** 符号页的分类：导航、F1–F12、实体符号。 */
    val categories: List<SymbolCategory> = listOf(
        // 按用户指定的 5 列排：第一排 Esc Home ↑ End PgUp，第二排 Tab ← ↓ → PgDn，第三排 Ins Del。
        SymbolCategory(name = "导航", id = "functionNav", symbols = navigation.keys.toList(), columns = 5),
        SymbolCategory(name = "F1–F12", id = "functionKeys", symbols = functionKeys.map { it.first }),
        SymbolCategory(name = "实体", id = "physicalSymbols", symbols = physicalSymbols),
    )
}
