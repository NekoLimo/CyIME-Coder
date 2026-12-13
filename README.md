# CyIME-Coder

CyIME 的代码向分支，基于 [Cyletix/CyIME](https://github.com/Cyletix/CyIME) 1.16.11。

这是**非官方修改版**，不是 Cyletix 发布的 CyIME。原版 README 保留在 **[README.original.md](README.original.md)**，查官方功能、安装和鸣谢请看那一份。

## 安装

安装包在 [Releases](https://github.com/NekoLimo/CyIME-Coder/releases) 下载。

- 应用名：**CyIME-Coder**
- 包名：`com.nekolimo.cyime.coder`
- 可以和官方 CyIME 同时安装
- 以后覆盖更新要用同一把签名；换签名需要先卸载
- 保留了「非官方安装包」提示

## 和官方版有什么不同

### 1. 剪贴板多了「代码」分类

复制到像代码的文本会自动进「代码」页，不用再从一堆普通记录里翻。

- 能认出常见代码、JSON、SQL、HTML/XML、CSS、命令行、Markdown 代码块等
- 中文聊天、链接、电话、地址不会被误判
- 和其他分类一样按条数清理，不会永久固定
- 在「剪贴板分组」设置里可以隐藏或调整顺序

### 2. 英文 26 键多了 Ctrl / Alt / Shift

- 字母上方多一排 Ctrl / Alt / Shift
- 点一下点亮，再按字母就是组合键，比如 Ctrl+Z、Ctrl+Shift+Z、Alt+字母
- Ctrl 单独用时，Ctrl+A/C/X/V 仍然是全选、复制、剪切、粘贴
- 只加在英文 26 键；九键、14 键、注音、蜂窝、分体和语音模式没有
- 默认开启，可在 **设置 → 键盘布局 → 修饰键行** 关闭

### 3. Fn 实体键盘页

修饰键行多了 **Fn**，点开是一整页：

- **导航**：Esc、Tab、方向键、Home、End、PgUp、PgDn、Ins、Del
- **F1–F12**
- **实体**：实体键盘上的数字和符号

用法：

- 导航和 F 键**短按立即发送**，点亮 Ctrl / Alt / Shift 时会带上修饰键
- **长按保持**：长按的键先留在暂存栈里，不会立刻发；长按时间跟设置里的「长按时长」走。长按后这个键会一直保持按下的样式，直到 Send / Clear / 短按别的 Fn 键清栈
- 按 **Send** 把暂存栈里的键按顺序发出去，所以 Ctrl+Shift+Del 和 Del+Ctrl+Shift 都行
- **Clear** 清掉修饰键和暂存栈（之前只清修饰键，Fn 键会留在栈里）
- 暂存着 F1 等键时按字母，会先发出暂存的键，再输入字母
- 退出 Fn 页不会丢暂存状态
- Ctrl 左边有 **↹**，点一下立即输入 Tab，不参与暂存；Fn 页导航里的 Tab 仍是 `Tab`
- 打开 Fn 页后不显示 Ctrl / Clear / Send 那一排，回主键盘按 Send

另外：

- 修饰键行 **Shift + 回车**换行，**Ctrl + 回车**发送
- 导航和 F 键不会进「最近使用」，也不会记进词库

## 和上游的关系

- 基于 Cyletix/CyIME 1.16.11，应用名、包名和版本号都和官方分开
- 没有使用官方签名，也没有冒充官方发布
- 上游对 README 的修改会合并到 `README.original.md`；本文件只写本分支自己的说明

## 许可证

GPL-3.0，见 [LICENSE](LICENSE)。原版 README、版权声明和鸣谢见 [README.original.md](README.original.md)。
