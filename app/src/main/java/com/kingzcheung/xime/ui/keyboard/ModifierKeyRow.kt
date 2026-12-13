package com.kingzcheung.xime.ui.keyboard

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingzcheung.xime.keyboard.ModifierShortcuts

/** 修饰键行高：比正常字母行矮一点，键盘总高不变时其余行少缩一些。 */
internal const val MODIFIER_ROW_HEIGHT_WEIGHT = 0.55f

/**
 * 英文 26 键顶部的修饰键行（用户 12-13）：Ctrl / Alt / Shift 各一下点亮，点亮后按字母发组合键。
 * 旁边的 Fn 打开实体键盘页；「清」只清修饰键；「发」发送实体键盘页里挂起的键。
 */
@Composable
internal fun ModifierKeyRow(
    latched: Set<ModifierShortcuts.Modifier>,
    onToggle: (ModifierShortcuts.Modifier) -> Unit,
    /** Ctrl 前面的 ↹：不保持、不进栈，点一下立刻发 Tab。 */
    onTab: () -> Unit,
    /** 打开实体键盘页（导航 / F1–F12 / 实体符号）；null 或 [showFunctionsKey] 为 false 时不画 Fn。 */
    onOpenFunctions: (() -> Unit)? = null,
    /** 清掉修饰键和 Fn 页暂存的键；有内容时这个键显示为按下。 */
    onClearModifiers: () -> Unit,
    /** 发送实体键盘页里挂起的键；null 时不画「发」。 */
    onSend: (() -> Unit)? = null,
    /** 挂起等待发送的键名，显示在「发」的角上；null 表示没有。 */
    pendingLabel: String? = null,
    /** 栈里有 Fn 键时 Clear 也要亮（Clear 现在会清掉栈）。 */
    hasPending: Boolean = false,
    showFunctionsKey: Boolean = true,
    backgroundColor: Color,
    textColor: Color,
    accentColor: Color,
    shadowEnabled: Boolean,
    shadowElevation: Dp,
    shadowShapeRadius: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp).testTag("modifier-row"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KeyButton(
            text = "↹",
            onClick = onTab,
            backgroundColor = backgroundColor,
            textColor = textColor,
            fontSize = 14.sp,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("modifier-key:tab")
                .semantics { onClick(label = "Tab") { onTab(); true } },
            shadowEnabled = shadowEnabled,
            shadowElevation = shadowElevation,
            shadowShapeRadius = shadowShapeRadius,
        )
        Spacer(Modifier.width(6.dp))
        ModifierShortcuts.Modifier.entries.forEach { key ->
            val latchedKey = key in latched
            KeyButton(
                text = key.label,
                onClick = { onToggle(key) },
                backgroundColor = if (latchedKey) accentColor.copy(alpha = 0.25f) else backgroundColor,
                textColor = if (latchedKey) accentColor else textColor,
                isHighlighted = latchedKey,
                fontSize = 12.sp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("modifier-key:${key.name.lowercase()}")
                    .semantics { onClick(label = key.label) { onToggle(key); true } },
                shadowEnabled = shadowEnabled,
                shadowElevation = shadowElevation,
                shadowShapeRadius = shadowShapeRadius,
            )
            Spacer(Modifier.width(6.dp))
        }
        if (showFunctionsKey && onOpenFunctions != null) {
            KeyButton(
                text = "Fn",
                onClick = onOpenFunctions,
                backgroundColor = backgroundColor,
                textColor = textColor,
                fontSize = 12.sp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("modifier-key:fn")
                    .semantics { onClick(label = "实体键盘") { onOpenFunctions(); true } },
                shadowEnabled = shadowEnabled,
                shadowElevation = shadowElevation,
                shadowShapeRadius = shadowShapeRadius,
            )
            Spacer(Modifier.width(6.dp))
        }
        val anyClearable = latched.isNotEmpty() || hasPending
        KeyButton(
            text = "Clear",
            onClick = onClearModifiers,
            backgroundColor = if (anyClearable) accentColor.copy(alpha = 0.25f) else backgroundColor,
            textColor = if (anyClearable) accentColor else textColor,
            isHighlighted = anyClearable,
            fontSize = 10.sp,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("modifier-key:clear")
                .semantics { onClick(label = "Clear all") { onClearModifiers(); true } },
            shadowEnabled = shadowEnabled,
            shadowElevation = shadowElevation,
            shadowShapeRadius = shadowShapeRadius,
        )
        Spacer(Modifier.width(6.dp))
        if (onSend != null) {
            KeyButton(
                text = "Send",
                onClick = onSend,
                backgroundColor = if (pendingLabel != null) accentColor.copy(alpha = 0.25f) else backgroundColor,
                textColor = if (pendingLabel != null) accentColor else textColor,
                isHighlighted = pendingLabel != null,
                badgeText = pendingLabel,
                fontSize = 10.sp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("modifier-key:send")
                    .semantics { onClick(label = "Send pending keys") { onSend(); true } },
                shadowEnabled = shadowEnabled,
                shadowElevation = shadowElevation,
                shadowShapeRadius = shadowShapeRadius,
            )
            Spacer(Modifier.width(6.dp))
        }
        Spacer(Modifier.weight(1f))
    }
}
