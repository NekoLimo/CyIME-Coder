package com.kingzcheung.xime.ui.keyboard

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import com.kingzcheung.xime.keyboard.GestureAction
import com.kingzcheung.xime.keyboard.KeyboardPage
import com.kingzcheung.xime.keyboard.OverlayRoute
import com.kingzcheung.xime.settings.KeysConfigHelper
import com.kingzcheung.xime.viewmodel.KeyboardUiState
import com.kingzcheung.xime.viewmodel.KeyboardViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * 英文 26 键的修饰键行（用户 12-13）：Ctrl / Alt / Shift 点亮后按字母发组合键，发完熄灭；
 * 没点亮时照常上屏；设置关掉后整行不出现。
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h800dp-xhdpi")
class ModifierRowTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val keys = mutableListOf<String>()
    private val commands = mutableListOf<String>()
    private lateinit var vm: KeyboardViewModel

    private fun show(enabled: Boolean = true) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        KeysConfigHelper.loadConfig(app)
        KeysConfigHelper.setActiveKeyboardSchema("")
        com.kingzcheung.xime.ui.theme.KeyboardThemes.initFromConfig(app)
        AppFonts.initialize(app)
        vm = KeyboardViewModel(app)
        rule.setContent {
            CompositionLocalProvider(
                LocalKeyboardExplicitWidth provides true,
                LocalKeyboardInputPreferences provides KeyboardInputPreferences(modifierRow = enabled, numberRow = false),
            ) {
                MaterialTheme {
                    Box(Modifier.requiredSize(360.dp, 240.dp)) {
                        KeyboardLayout({ keys += it }, vm,
                            KeyboardCallbacks(onKeyPress = { _, _ -> }, onCandidateSelect = {},
                                onGestureAction = { action, value -> if (action == GestureAction.COMMAND) commands += value }),
                            KeyboardUiState(currentSchemaId = "", isAsciiMode = true), true,
                            Modifier.requiredSize(360.dp, 240.dp))
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun tap(tag: String) {
        rule.onNodeWithTag(tag, true).performTouchInput { click() }
        rule.waitForIdle()
    }

    private fun longPress(tag: String) {
        rule.onNodeWithTag(tag, true).performTouchInput { longClick() }
        rule.waitForIdle()
    }

    @Test fun latchedCtrlSendsCtrlLetterAndClears() {
        show()
        rule.onNodeWithTag("modifier-row", true).assertExists()
        tap("modifier-key:ctrl")
        tap("qwerty-key:q")
        assertEquals(listOf("meta:ctrl:q"), commands)
        // 发完自动熄灭：再按字母就是普通按键。
        tap("qwerty-key:w")
        assertTrue(commands.size == 1)
        assertTrue("w" in keys)
    }

    @Test fun altAndShiftCombineWithoutCtrl() {
        show()
        tap("modifier-key:alt")
        tap("modifier-key:shift")
        tap("qwerty-key:a")
        assertEquals(listOf("meta:alt+shift:a"), commands)
    }

    @Test fun tappingTheSameModifierTwiceCancelsIt() {
        show()
        tap("modifier-key:shift")
        tap("modifier-key:shift")
        tap("qwerty-key:z")
        assertTrue(commands.isEmpty())
        assertTrue("z" in keys)
    }

    private fun backToText() {
        rule.runOnIdle { vm.returnToTextKeyboard() }
        rule.waitForIdle()
    }

    @Test fun fnOpensThePhysicalKeyboardPageAndKeepsModifiers() {
        show()
        tap("modifier-key:ctrl")
        tap("modifier-key:shift")
        tap("modifier-key:fn")
        val page = vm.page.value
        assertTrue(page is KeyboardPage.Overlay && page.route is OverlayRoute.Functions)
        assertEquals(setOf(com.kingzcheung.xime.keyboard.ModifierShortcuts.Modifier.CTRL,
            com.kingzcheung.xime.keyboard.ModifierShortcuts.Modifier.SHIFT), vm.latchedModifiers.value)
        // 退出页面不丢修饰键状态。
        vm.returnToTextKeyboard()
        assertEquals(setOf(com.kingzcheung.xime.keyboard.ModifierShortcuts.Modifier.CTRL,
            com.kingzcheung.xime.keyboard.ModifierShortcuts.Modifier.SHIFT), vm.latchedModifiers.value)
    }

    @Test fun fnKeyTapSendsImmediately() {
        show()
        tap("modifier-key:fn")
        tap("symbol-key:Del")
        assertEquals(listOf("key:forward_del"), commands)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
    }

    @Test fun longPressFnKeyWaitsForSend() {
        show()
        tap("modifier-key:fn")
        longPress("symbol-key:Del")
        assertEquals(listOf("Del"), vm.pendingFunctionKeys.value)
        backToText()
        tap("modifier-key:ctrl")
        tap("modifier-key:shift")
        tap("modifier-key:send")
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
        assertEquals(listOf("key:ctrl+shift:forward_del"), commands)
    }

    @Test fun clearAlsoDropsFnStack() {
        show()
        tap("modifier-key:fn")
        longPress("symbol-key:Del")
        backToText()
        tap("modifier-key:ctrl")
        tap("modifier-key:clear")
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
        assertTrue(vm.latchedModifiers.value.isEmpty())
        tap("modifier-key:send")
        assertTrue(commands.isEmpty())
    }

    @Test fun tabKeyIsImmediateAndDoesNotTouchTheStack() {
        show()
        tap("modifier-key:ctrl")
        tap("modifier-key:tab")
        assertEquals(listOf("key:tab"), commands)
        assertEquals(setOf(com.kingzcheung.xime.keyboard.ModifierShortcuts.Modifier.CTRL),
            vm.latchedModifiers.value)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
    }

    @Test fun ctrlShiftDelShortTapSendsImmediately() {
        show()
        tap("modifier-key:ctrl")
        tap("modifier-key:shift")
        tap("modifier-key:fn")
        tap("symbol-key:Del")
        assertEquals(listOf("key:ctrl+shift:forward_del"), commands)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
        assertTrue(vm.latchedModifiers.value.isEmpty())
    }

    @Test fun longPressedCtrlShiftDelWaitsForSend() {
        show()
        tap("modifier-key:ctrl")
        tap("modifier-key:shift")
        tap("modifier-key:fn")
        longPress("symbol-key:Del")
        assertEquals(listOf("Del"), vm.pendingFunctionKeys.value)
        backToText()
        tap("modifier-key:send")
        assertEquals(listOf("key:ctrl+shift:forward_del"), commands)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
        assertTrue(vm.latchedModifiers.value.isEmpty())
    }

    @Test fun stackSendsAllPendingKeysInOrder() {
        show()
        tap("modifier-key:fn")
        longPress("symbol-key:Del")
        longPress("symbol-key:Home")
        assertEquals(listOf("Del", "Home"), vm.pendingFunctionKeys.value)
        backToText()
        tap("modifier-key:send")
        assertEquals(listOf("key:forward_del", "key:home"), commands)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
    }

    @Test fun modifierShiftEnterSendsShiftEnter() {
        show()
        tap("modifier-key:shift")
        tap("qwerty-enter-key")
        assertEquals(listOf("shift:enter"), commands)
        assertTrue(vm.latchedModifiers.value.isEmpty())
    }

    @Test fun modifierCtrlEnterSendsCtrlEnter() {
        show()
        tap("modifier-key:ctrl")
        tap("qwerty-enter-key")
        assertEquals(listOf("ctrl:enter"), commands)
        assertTrue(vm.latchedModifiers.value.isEmpty())
    }

    @Test fun letterFlushesPendingStackBeforeTyping() {
        show()
        tap("modifier-key:fn")
        longPress("symbol-key:Del")
        rule.runOnIdle { vm.returnToTextKeyboard() }
        rule.waitForIdle()
        tap("qwerty-key:q")
        assertEquals(listOf("key:forward_del"), commands)
        assertTrue("q" in keys)
        assertTrue(vm.pendingFunctionKeys.value.isEmpty())
    }

    @Test fun clearKeyDropsLatchedModifiers() {
        show()
        tap("modifier-key:ctrl")
        tap("modifier-key:shift")
        assertTrue(vm.latchedModifiers.value.isNotEmpty())
        tap("modifier-key:clear")
        assertTrue(vm.latchedModifiers.value.isEmpty())
        tap("qwerty-key:q")
        assertTrue(commands.isEmpty())
        assertTrue("q" in keys)
    }

    @Test fun hidingTheRowRestoresPlainTyping() {
        show(enabled = false)
        rule.onNodeWithTag("modifier-row", true).assertDoesNotExist()
        tap("qwerty-key:q")
        assertTrue(commands.isEmpty())
        assertTrue("q" in keys)
    }
}
