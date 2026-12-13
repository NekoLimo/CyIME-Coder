package com.kingzcheung.xime.keyboard

/**
 * 一块内存里按按下顺序记的键：修饰键和 Fn 页的导航/F 键都进同一个栈。
 * 「发」或按字母时整栈出栈；「清」只把修饰键从栈里拿掉，不动导航/F 键。
 */
sealed interface ChordEntry {
    data class Modifier(val value: ModifierShortcuts.Modifier) : ChordEntry
    data class Function(val label: String) : ChordEntry
}
