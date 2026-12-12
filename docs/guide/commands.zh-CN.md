# 命令行

按键在命令行(显示在显示器上)里拼出命令,语法同 Eos。空命令行上按数字会自动加 `Chan`;`At` 写成文字。**Enter** 执行。
**Clear** 撤回上一个按键,不会动舞台(释放要用 `Clear Sneak Enter`);`Shift`+`Clear` 清空整行。出错显示为 `Error: ... (command)`。
**Undo**:命令行有内容时先清空命令行;空命令行时显示上一条命令,按 **Enter** 才撤销(100 步)。`Shift`+`Undo` 重做。

## 选择通道

| 命令 | 选中 |
| --- | --- |
| `1 Enter` 或 `Chan 1` | 通道 1 |
| `1 Thru 10`、`10 Thru 1` | 1 到 10,保留输入顺序(`Thru Thru` 相同) |
| `1 Thru 10 + 15 - 4` | 1-10 和 15,去掉 4 |
| `+ 20 Enter`、`- 15 Enter` | 往当前选区加 / 减 |
| `Group 2`、`Group 2 Thru 4` | 编组 2(2 到 4)的通道,按其顺序 |
| `1 Thru 10 Odd`、`Even`、`Reverse`、`Random`、`Offset 3` | 奇数号 / 偶数号通道、反序、打乱、每三个 |
| `Next`、`Last` | 选了一串时:先取第一个 / 最后一个,再在这串里逐个走;只选一个时:Flexi 视图里的下一个 |
| `Select Last` | Next/Last 之后:恢复整串;否则循环最近 5 次选择,放到命令行上 |
| `Select Manual`、`Select Active`(前面带范围时只在范围内) | 有手动值的 / 有电平的通道 |

## 电平

| 命令 | 作用 |
| --- | --- |
| `1 Thru 10 Full Enter`、`1 Full Full` | 到 100 %(`Full Full` 自动结束) |
| `1 At 5 Enter`、`1 At 05 Enter` | 一位数表示十位:50 %;`05` 才是 5 % |
| `1 Out`、`1 Level` | 到 0 / 到 80 %,自动结束(`At At` = Level) |
| `1 At + 3 Enter`、`At - 4 Enter` | 加 30 / 减 40 |
| `1 At / 50 Enter`、`At / / 239 Enter` | 当前电平的 50 % / DMX 值 239 |
| `1 At Enter` | 去掉手动值 |
| `1 Thru 10 At 0 Thru 100 Enter` | 展开:按选择顺序从 0 到 100 |
| `+%` / `-%`、电平轮 | ±10,或用滚轮 |
| `1 Rem Dim Enter`、`1 Rem Dim 2 Enter`、`1 Rem Dim / 50 Enter` | 其余已亮通道到 0(到 20、到一半);只降不升,跳过 park 和推子带的通道;再按 `Rem Dim` 恢复 |
| `Highlight`、`Lowlight` | 选区全亮;其余 15 % |
| `Sneak Enter`、`1 Sneak Enter` | 5 秒内把手动值放回 cue |
| `Sneak 3 Enter`、`1 At 5 Sneak 2 Enter`、`Sneak Sneak Enter` | 3 秒;2 秒渐变到 50;只放参数 |
| `Park Enter` | 全部取消 park(`1 Park` park / 取消,`1 At Park` 按当前电平) |
| `{Make Manual}`、`{Make Absolute}`(软键第 4 页) | 当前值变为手动 / 调色板引用变为数值 |
| `Release` | 释放 programmer |
| `Home` | 参数归位 |
| `Capture` | 让这些手动值在 Sneak 和 Record 后保留 |
| `1 Capture`、`Capture Capture Enter` | capture / 取消;Capture Enable(之后的手动改动都 capture) |
| `Highlight Enter` | Highlight 模式:选中通道全亮,颜色和图案归位;用 `Next`/`Last` 时列表其余通道 15 %;再 `Highlight Enter` 退出 |
| `{Address} 500 At Full Enter`(软键第 4 页) | Live 里直接控制输出地址,到下一条命令为止 |
| `Query At 4 Enter`、`1 Thru 40 Query At 4 Enter` | 选中电平为 40 % 的通道(在范围内);没有匹配时报错 |
| `Shift`+`Enter`、`Shift`+`At` | 再次放上上一条命令 / 上次的通道加 At |
| `Undo`、`Undo Undo`,再 `Enter` | 右屏打开命令历史,要撤销的命令金色标出;Enter 撤销 |
| `1 {Make Null} Enter` | 舞台不变但 Record 忽略它(灰色、`N`);再按一次取消;下一个 Cue 自动解除 |
| `1 Thru 10 {Offset} {Mirror In}` / `{Mirror Out}` | 外侧一对在前 / 中间一对在前(Offset 软键:Odd、Even、Reverse、Random、Mirror In、Mirror Out) |
| `1 Thru 5 At 10 Thru 30 {Mirror} Enter` | Fan 样式:Mirror(30 20 10 20 30)、Reverse、Random |
| `3 Copy To 4 Thru 9 Enter`、`2 Copy To Cue 5 Enter` | 一个通道复制到多个 / 通道复制进 Cue |
| `1 Recall From CP 3 Enter`、`Recall From Sub 2` | 取来调色板或 Sub 的值(变成普通数值) |
| `1 CP 3 Sneak 2 Enter` | 参数 2 秒渐变到调色板 |
| 点通道(Live 方块、表格行、直选按钮) | 加入选择;再点一下取消;双击只选它一个 |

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

`Go` 运行下一个 cue,或继续被 `Stop/Back` 暂停的渐变。`Stop/Back` 暂停渐变,或回退一个 cue。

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
| `Shift` | 下一个键的第二功能:Clear→清空整行、Undo→Redo、Last→Sel Last |
