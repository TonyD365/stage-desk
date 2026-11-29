# 命令行

按键会在命令行(显示在两块显示器上)中拼出一条命令。**Enter** 执行它。**Clear**
撤回上一个按键,**Escape** 清空整行。出错时显示为
`Error: ... (command)`。每条命令都可以用 `Undo` 撤销(16 步),`Shift`+`Undo`
则重做。

## 选择通道

| 命令 | 选中 |
| --- | --- |
| `1 Enter` 或 `Chan 1` | 通道 1 |
| `1 Thru 10` | 1 到 10 |
| `1 Thru 10 + 15 - 4` | 1-10 和 15,去掉 4 |
| `Group 2` | 编组 2 的通道,按其顺序 |
| `1 Thru 10 Odd`、`Even`、`Reverse`、`Offset 3` | 隔一个、反序、每三个 |
| `Last`、`Next` | 逐个切换通道 |
| Sel Last / Sel Manual / Sel Active | 上一次选择 / 有手动值的通道 / 有任何电平的通道 |

## 电平

| 命令 | 作用 |
| --- | --- |
| `1 Thru 10 @ Full Enter` | 到 100 %(`Full`) |
| `1 @ 50 Enter`、`@ 0 Enter` | 设置电平;选区会延续 |
| `1 @ Out Enter` | 到 0 |
| `1 Thru 10 @ 0 Thru 100 Enter` | 展开:电平按选择顺序从 0 到 100 均匀分布 |
| `+%` / `-%`、电平轮 | ±10,或用滚轮调节 |
| `Rem Dim` | 其他每个已亮通道归 0 |
| `Highlight`、`Lowlight` | 选区全亮;其余为 15 % |
| `Sneak Enter`、`1 Sneak Enter` | 释放手动值,渐变回 cue |
| `Release` | 释放 programmer |
| `Home` | 参数归位 |
| `Capture` | 让这些手动值在 Clear、Sneak 和 Record 后保留 |

## Cue

Cue 编号可以带小数(`Cue 2.5`)。`List / Cue` 用来选择 cue 列表:`Cue 2 / 5` 是列表 2 的
cue 5,你指定的列表会成为主播放上的列表。

| 命令 | 作用 |
| --- | --- |
| `Record Cue 5 Enter` | 把舞台存为 cue 5(tracking) |
| `Record Cue 5 Time 3 Enter` | 时间为 3 秒 |
| `Record Cue 5 Time 3 / 5 Enter` | 上升 3 秒,下降 5 秒 |
| `Record Cue 5 Q Only Enter` | 仅 cue:下一个 cue 保持其旧值 |
| `Record Only Cue 5 Enter` | 只存储手动值 |
| `Update Enter`、`Update Trace`、`Update Q Only` | 把手动值写入当前 cue |
| 空行上的 `Q Only` | 在 tracking 与 cue only 之间切换录制模式 |
| `Cue 5 Enter` | 跳到 cue 5(按其时间) |
| `Cue Out Enter` | 全部淡出 |
| `Cue 5 Time 6 Enter`、`Delay 2`、`Follow 4`、`Hang 4` | 修改时间(秒) |
| `Cue 5 Color Palette Time 6`,focus/beam 同理 | 按参数类别设置时间 |
| `Cue 5 Mark Enter` | mark:让暗着的灯提前移动(move in black) |
| `Cue 5 Block Enter`、`Assert` | block(停止 tracking)、assert |
| `Cue 5 Path 1 Enter` | 颜色绕色相环渐变 |
| `1 Thru 4 Record Cue 5 Part 1 Time 8 Enter` | 带独立时间的 part cue |
| `Cue 5 Label` ... Enter | 命名 |
| `Delete Cue 5 Enter` | 删除 |
| `Cue 5 Copy To Cue 6 Enter`、`Cue 5 Move To 6 Enter` | 复制或移动 cue |
| `Recall From Cue 5 Enter` | 把 cue 5 中选区的值调入 programmer |

`Go` 运行下一个 cue。`Stop/Back` 暂停渐变,或回退一个 cue。

## 编组、子推子、调色板

| 命令 | 作用 |
| --- | --- |
| `1 Thru 5 Record Group 1 Enter` | 录制编组 |
| `Group 1 @ 70 Enter` | 设置编组电平 |
| `Record Sub 3 Enter`,或 Record 再按某个推子的 Select 按钮 | 把舞台存到子推子 |
| `Sub 3 @ 50 Enter` | 设置子推子 |
| `Record CP 1 Enter`(IP、FP、BP、Preset 同理) | 用选区录制调色板 |
| `CP 1 Enter`、`@ CP 1` | 应用调色板 |
| `Delete Group 1`、`Delete Sub 3`、`Delete CP 1` | 删除 |
| `Group 1 Label` ... Enter | 给编组或调色板命名 |

## 效果、park、宏、编辑、显示页

| 命令 | 作用 |
| --- | --- |
| `1 Thru 8 Effect 3 Enter` | 在 1-8 上运行效果 3 |
| `Effect 3 Out Enter`、`Stop FX` | 停止单个、停止全部 |
| `1 Park Enter`、`1 @ 40 Park Enter` | park(再执行一次则取消) |
| `Learn Macro 5 Enter` ... `Learn` | 把按键录制为宏 5 |
| `Macro 5 Enter` | 播放 |
| `Query Full Enter`、`Query Out`、`Query Cue 5`、`Query Group 1`、`Query CP 2`、`Query Effect 3` | 按内容选择通道 |
| `1 Copy To 5 Enter`、`Group 1 Copy To 2` | 复制通道或编组 |
| `Tab 27 Enter` | 打开显示页 |
| `Blind`、`Live`、`Format` | 盲编下一个 cue;回到 live;表格/电子表格 |
| `Shift` | 下一个键的第二功能:Clear→Escape、Undo→Redo、Last→Sel Last |
