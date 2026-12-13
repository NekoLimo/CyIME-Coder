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

    /** 标签对应的命令名（`key:escape` 等）；不是导航/F 键时 null。 */
    fun commandFor(label: String): String? =
        keyCodeForLabel(label)?.let { "key:${commandName(it)}" }

    fun isFunctionLabel(label: String): Boolean = keyCodeForLabel(label) != null

    /** `key:page_up` → KEYCODE_PAGE_UP；未知命令返回 null。 */
    fun keyCodeForCommand(command: String): Int? {
        if (!command.startsWith("key:")) return null
        val name = command.removePrefix("key:")
        navigation.entries.firstOrNull { commandName(it.value) == name }?.let { return it.value }
        functionKeys.firstOrNull { commandName(it.second) == name }?.let { return it.second }
        return null
    }

    fun keyEvents(keyCode: Int, now: Long): List<KeyEvent> {
        val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
        fun event(action: Int) = KeyEvent(now, now, action, keyCode, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags)
        return listOf(event(KeyEvent.ACTION_DOWN), event(KeyEvent.ACTION_UP))
    }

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
