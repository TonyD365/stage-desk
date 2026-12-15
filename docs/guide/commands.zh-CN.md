# 命令行

StageDesk 的命令语法与 ETC Eos 完全一致。完整的命令参考请见 ETC 官方的
[Eos Family 在线帮助](https://www.etcconnect.com/WebDocs/Controls/EosFamilyOnlineHelp/en/Default.htm)。
PDF 版的操作手册可以在 [ETC 手册下载页](https://www.etcconnect.com/Products/Consoles/Eos-Consoles/All-Eos-Downloads/Manuals.aspx) 免费下载。
本页只给出快速入门,并列出 StageDesk 增加或有所不同的地方。

按键会在命令行(显示在两块显示器上)里拼出命令。空命令行上按数字会自动加 `Chan`。**Enter** 执行。
**Clear** 撤回上一个按键,不会动舞台(释放用 `Clear Sneak Enter`);`Shift`+`Clear` 清空整行。
**Undo**:空命令行时显示上一条命令,按 **Enter** 才撤销。

## 快速入门

| 命令 | 作用 |
| --- | --- |
| `1 Thru 10 At Full Enter` | 通道 1-10 到 100 % |
| `1 At 5 Enter` | 通道 1 到 50 %(一位数表示十位;`05` 是 5 %) |
| `Group 2 At 70 Enter` | 编组 2 到 70 % |
| `1 At Enter` | 去掉手动电平 |
| `Sneak Enter` | 把手动值放回 cue |
| `Record Cue 5 Enter` | 把舞台存为 Cue 5 |
| `Update Enter` | 把手动值更新进当前 Cue |
| `Go To Cue 5 Enter` | 跳到 Cue 5(`Cue 5 Enter` 只是选中它) |
| `1 Thru 5 Record Group 1 Enter` | 把通道 1-5 录为编组 1 |
| `Delete Cue 5 Enter`,`Enter` | 删除 Cue 5(第二次 Enter 确认) |

## StageDesk 独有的命令,以及与 Eos 的不同之处

- **用电脑键盘输入。** 点击命令行,然后输入一个词并按空格(例如 `thru`、`group`、`record`)。
  不认识的词会在命令行上显示 `Do you mean ...?`。Backspace 删除最后一个键,Enter 执行整行,Esc 结束键盘输入。
- **用 `@` 代表 At。** 命令行上,Eos 写 `At` 的地方显示 `@`,所以 `1 @ 50 Enter` 与 `1 At 50 Enter` 相同。
- **屏幕视图与鼠标。** 在显示器上按住 Shift 再右键,打开屏幕视图:视角移到两块显示器正前方,鼠标指针可以自由移动。
  可以拖动 Pan/Tilt 面板、颜色图和 ML 滑块,用滚轮滚动列表。按 Esc 退出该视图。
- **Universe。** 一个演出可以使用控台 DMX 网络上的 1-64 号 universe。universe 地址的写法是
  `universe/address`,例如 `Address 2/1 At Full Enter`。这次改动之前保存的演出,打开时会自动转换地址。
- **输出。** 每台控台都在自己的 DMX 网络上发送数据(在网络下拉菜单里选择),并保留自己的 User 曲线。
