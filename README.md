# CyIME-Coder

CyIME 的代码向分支，基于 [Cyletix/CyIME](https://github.com/Cyletix/CyIME) 1.16.11。
上游是一款基于 Rime 的 Android 输入法；本分支在它的基础上加了两项和写代码有关的功能。
这是**非官方修改版**，不是 Cyletix 发布的 CyIME。

原版 README（功能、下载、安装、构建、鸣谢）保留在 **[README.original.md](README.original.md)**，
查完整说明、装官方包或对照上游改动时看那一份。

## 身份

按上游对 fork 发布安装包的要求，应用名、包名和版本号都和官方分开：

- 应用名：**CyIME-Coder**
- 包名：`com.nekolimo.cyime.coder`（官方是 `com.cyletix.cyime`，两者可以并存）
- 版本：`1.16.11-coder.10`，来自上游 1.16.11
- 签名：优先用仓库 Secrets 里的发布 keystore；没配置时回退 GitHub Actions 的 debug 签名
- 保留了「非官方安装包」提示，没有冒充官方发布

## 这个分支改了什么

### 1. 剪贴板新增「代码」分类，自动归类

- 键盘剪贴板多一个「代码」标签页，复制到像代码的文本会自动归进去。
- 能识别：声明（`fun`/`def`/`class`/`const`/`val`/`import` 等）、JSON、SQL、HTML/XML、CSS、命令行、成排分号/花括号、函数调用、缩进代码块、Markdown 围栏代码块。
- 中文闲聊、链接、电话、地址不会被误判；判定偏保守，漏判时按普通文本处理。
- 只是分类，不改保留规则：代码记录和普通历史一样按条数清理，不会永久固定。
- 在「剪贴板分组」设置里可以像其他内置分类一样隐藏、拖动排序。
- 实现：`clipboard/ClipboardCode.kt`、`clipboard/ClipboardBoard.kt`

### 2. 英文 26 键新增 Ctrl / Alt / Shift 修饰键行

- 英文 26 键字母上方多一排 Ctrl / Alt / Shift。
- 点一下点亮，再按字母发组合键（`Ctrl+Z`、`Ctrl+Shift+Z`、`Alt+字母` 等），发完自动熄灭；再点一下取消。
- Ctrl 单独使用时，`Ctrl+A/C/X/V` 仍走编辑面板的全选、复制、剪切、粘贴，和原来的 Ctrl 手势一致。
- 只加在英文 26 键；九键、14 键、注音、蜂窝、分体和语音模式不加。
- 默认开启；**设置 → 键盘布局 → 修饰键行** 可关闭，设置搜索里搜「修饰键」或「Ctrl」也能找到。
- 实现：`keyboard/ModifierShortcuts.kt`、`ui/keyboard/ModifierKeyRow.kt`、`ui/keyboard/KeyboardLayout.kt`、`service/XimeInputMethodService.kt`

### 3. 实体键盘页（Fn）

- 修饰键行多一个 **Fn**，点开是和符号页同款的整页，里面三个标签：
  - **导航**（5 列）：第一排 `Esc Home ↑ End PgUp`，第二排 `Tab ← ↓ → PgDn`，第三排 `Ins Del`
  - **F1–F12**
  - **实体**：US 实体键盘上的全部数字和符号（`` ` ``、`~`、`!`、`@`…`?`）
- 导航和 F 键发真实 `KeyEvent`，终端、编辑器能收到；符号按普通文本上屏。
- 修饰键和导航/F 键进的是**同一个内存栈**，按按下顺序保存：`Ctrl` 压栈、`Shift` 压栈、`Del` 压栈，按 **Send** 整栈出栈，发成 `Ctrl+Shift+Del`；顺序反过来也一样。
- 字母不保持挂起：栈里有 F1 时按字母，会先把 F1 弹出发掉，再处理字母。F11+A 是「先 F11、再 A」的顺序，不是同时按。
- **Clear** 只把修饰键从栈里拿掉，导航/F 键留在栈里；**Send** 在 Clear 旁边，有键时会亮并显示键名或数量。栈放在 ViewModel，退出 Fn 页不丢。
- Ctrl 左边多一个 **↹**：不保持、不进栈，点一下立刻发 Tab；栈里有内容也不影响它。Fn 页导航里的 Tab 仍然是英文 `Tab`。
- 打开 Fn 页后不再显示 Ctrl/Clear/Send 那一条；Fn 页只负责把导航/F 键压栈，退出后回主键盘按 **Send**。
- 回车仍由 `EnterKeyAction` 决定：有搜索/前往/下一项/完成就执行动作，多行/发送框换行，终端发回车键。修饰键行的 Shift + 回车发 Shift+Enter（换行），Ctrl + 回车发 Ctrl+Enter（发送）；和 Hacker's Keyboard 的 Shift+回车一致。
- 导航/F 键不会进「最近使用」，也不会被当成文本记进词库。
- 实现：`keyboard/PhysicalKeySymbols.kt`、`ui/keyboard/SymbolKeyboardLayout.kt`、`ui/keyboard/KeyboardView.kt`、`service/XimeInputMethodService.kt`

## 测试

新增了：

- `ClipboardCodeTest`：代码判定的正例和反例
- `ModifierShortcutsTest`：命令解析和组合键事件序列
- `ModifierRowTest`：点亮 Ctrl 后按字母、Alt+Shift 组合、再点取消、关掉整行恢复普通打字，以及 Fn 打开实体键盘页
- `PhysicalKeySymbolsTest`：导航/F 键映射、F1–F12、US 实体键盘符号、按键事件

同时更新了剪贴板分类顺序和标签页相关的既有测试。

已实际跑过的部分：代码判定用 Kotlin 单独编译运行，全部用例通过；`ModifierShortcutsTest` 用 JVM + Android stub + JUnit/Mockito 跑过 4 个用例。
完整的 `./gradlew test` 和 Compose 渲染测试需要 Android SDK platform、NDK 和子模块，本分支没有在这里跑完整套件。

## 构建与 Releases

安装包由 GitHub Actions 构建并发布在 [Releases](https://github.com/NekoLimo/CyIME-Coder/releases)。

- 工作流：`.github/workflows/coder-release.yml`
- 手动触发：Actions → **Build APK and Publish Release** → Run workflow；也可以推一个 `coder-*` 标签，例如 `git tag coder-1.16.11-coder.14 && git push neko coder-1.16.11-coder.14`
- 产物：arm64-v8a APK + `SHA256SUMS.txt` + `signature.txt`
- 离线翻译库：上游 `models` Release 的 `libcytranslate` 已 404，CI 会从官方 1.16.11 arm64 APK 提取同一份 arm64 库并校验 SHA-256
- 正式发布签名：在仓库 **Settings → Secrets and variables → Actions** 配置 `SIGNING_KEY`（keystore 的 base64）、`KEY_STORE_PASSWORD`、`ALIAS`、`KEY_PASSWORD`，工作流会改跑 `assembleRelease` 并用你的 keystore 签名；没有这些 Secrets 时回退 debug 签名
- 包名和官方不同，可以和官方 CyIME 并存；以后覆盖更新必须使用同一把签名

## 和上游的关系

- 按上游 README 对 fork 的要求改了应用名、包名和版本号；没有使用官方签名，也没有冒充官方发布。
- 源码 namespace 仍是 `com.kingzcheung.xime`，插件 ID、`xime.yaml` / `xime.custom.yaml`、偏好设置和词库等持久化标识保持不变，方便继续合并上游。
- 同步上游时，上游对 README 的修改合并到 `README.original.md`；本文件只维护本分支自己的改动说明。
- 除上面两项功能、身份信息和对应的设置、测试、文档外，没有其他改动。

## 许可证

GPL-3.0，见 [LICENSE](LICENSE)。原版 README、版权声明和鸣谢见 [README.original.md](README.original.md)。
