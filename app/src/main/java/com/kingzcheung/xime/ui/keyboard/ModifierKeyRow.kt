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
 * 英文 26 键顶部的修饰键行（用户 12-13）：Ctrl / Alt / Shift 各一下点亮，点亮后按字母发组合键，
 * 发完自动熄灭；再点一下取消。三个键靠左排，右侧留白不占键位。
 */
@Composable
internal fun ModifierKeyRow(
    latched: Set<ModifierShortcuts.Modifier>,
    onToggle: (ModifierShortcuts.Modifier) -> Unit,
    /** 打开实体键盘页（导航 / F1–F12 / 实体符号）。 */
    onOpenFunctions: () -> Unit,
    /** 清掉所有点亮的修饰键；有修饰键点亮时这个键也显示为按下。 */
    onClearModifiers: () -> Unit,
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
        val anyLatched = latched.isNotEmpty()
        KeyButton(
            text = "清",
            onClick = onClearModifiers,
            backgroundColor = if (anyLatched) accentColor.copy(alpha = 0.25f) else backgroundColor,
            textColor = if (anyLatched) accentColor else textColor,
            isHighlighted = anyLatched,
            fontSize = 12.sp,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("modifier-key:clear")
                .semantics { onClick(label = "清除修饰键") { onClearModifiers(); true } },
            shadowEnabled = shadowEnabled,
            shadowElevation = shadowElevation,
            shadowShapeRadius = shadowShapeRadius,
        )
        Spacer(Modifier.weight(3f))
    }
}
