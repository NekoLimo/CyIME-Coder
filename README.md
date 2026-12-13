# CyIME-Coder

CyIME 的代码向分支，基于 [Cyletix/CyIME](https://github.com/Cyletix/CyIME) 1.16.11。
上游是一款基于 Rime 的 Android 输入法；本分支在它的基础上加了两项和写代码有关的功能，
包名、版本号、签名、构建方式和上游保持一致。

原版 README（功能、下载、安装、构建、鸣谢）保留在 **[README.original.md](README.original.md)**，
查完整说明、装官方包或对照上游改动时看那一份。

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

## 测试

新增了：

- `ClipboardCodeTest`：代码判定的正例和反例
- `ModifierShortcutsTest`：命令解析和组合键事件序列
- `ModifierRowTest`：点亮 Ctrl 后按字母、Alt+Shift 组合、再点取消、关掉整行恢复普通打字

同时更新了剪贴板分类顺序和标签页相关的既有测试。

已实际跑过的部分：代码判定用 Kotlin 单独编译运行，全部用例通过；`ModifierShortcutsTest` 用 JVM + Android stub + JUnit/Mockito 跑过 4 个用例。
完整的 `./gradlew test` 和 Compose 渲染测试需要 Android SDK platform、NDK 和子模块，本分支没有在这里跑完整套件。

## 构建与 Releases

安装包由 GitHub Actions 构建并发布在 [Releases](https://github.com/NekoLimo/CyIME-Coder/releases)。

- 工作流：`.github/workflows/coder-release.yml`
- 手动触发：Actions → **Build APK and Publish Release** → Run workflow；也可以推一个 `coder-*` 标签，例如 `git tag coder-1.16.11-1 && git push neko coder-1.16.11-1`
- 产物：arm64-v8a 的 debug APK（debug keystore 签名）+ `SHA256SUMS.txt`
- 这是调试签名，和官方 CyIME 的签名不同；手机上装着官方版时，覆盖安装前要先卸载，之后每次更新也要用同一个调试签名

## 和上游的关系

- 没有改包名、版本号、签名和发布配置。
- 同步上游时，上游对 README 的修改合并到 `README.original.md`；本文件只维护本分支自己的改动说明。
- 除上面两项功能和对应的设置、测试、文档外，没有其他改动。

## 许可证

GPL-3.0，见 [LICENSE](LICENSE)。原版 README、版权声明和鸣谢见 [README.original.md](README.original.md)。
