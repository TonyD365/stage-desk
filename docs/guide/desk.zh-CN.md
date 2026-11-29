# 控台面板

![The SD-1](../images/sd1.png)

从左到右依次是:四组推子、中央播放列、键盘区和电平轮。网络下拉菜单位于掌托上。

## 推子(Faders)

共有 **40 个推子**,分两排:后排 1-20,前排 21-40,每五个一组。
每个推子轨道下方有两个按钮:

- **Select:** 选中该子推子的通道,并在命令行写入 `Sub n`。先按 `Record`(录制)再按某个 Select 按钮,
  即可把当前舞台状态存到该推子上。
- **Bump:** 按住时让子推子闪现,带一个指示灯。Fader Config 可以把每个 bump 设为
  *flash*(闪现)、*solo*(独奏,按住时只有该子推子的通道亮)或 *off*(关闭)。

拖动推子,或在推子上滚动鼠标滚轮。

### 推子选择旋钮(Fader selection wheel)

中央列顶部的五档旋钮用来切换这 40 个推子控制的对象:

| 档位 | 推子控制 |
| --- | --- |
| Channels 1-40, 41-80, 81-120 | 直接控制通道电平(bump 会闪现该通道) |
| Faders 1-40, 41-80 | 子推子 1-40 或 41-80 |

控台启动时位于 *Faders 1-40*。子推子默认是**叠加式(additive)**。Fader Config 可以把子推子设为
**抑制式(inhibitive)**:这样它会把其通道限制在推子电平以内。

## 播放区(中央列)

- **Master:** 显示主播放当前使用的是哪个 cue 列表。
- **Master 推子对:** 分体式交叉推子。A 手柄控制上升的通道,B 手柄控制下降的通道。
  要手动淡入下一个 cue,把两个手柄都推到底再推回来。每个手柄只要到过 0 就算数。
- **Go:** 按其时间触发下一个 cue。
- **Stop/Back:** 暂停正在进行的渐变。再按一次则回退一个 cue(用时 1 秒)。

## 键盘(Keypad)

按键的用法与正式的剧院灯光控台一致。这里写的是按键上印的名称;命令行里显示的是括号中的词。

**顶排:** `Displays`(打开显示页浏览器)、`Patch`、`ML Ctrl`、softkey `S1`-`S6`、
`More SK`(下一页 softkey)、`Live`、`Blind`、`Scroll Lock`。

**Softkey 页**(显示在 2 号显示器命令行下方):

| 页 | S1 | S2 | S3 | S4 | S5 | S6 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Patch | Highlight | Lowlight | Release | Univ− | Univ+ |
| 2 | Format | Blind | Live | Stop FX | Blackout | Capture |
| 3 | Odd | Even | Reverse | Offset | Rem Dim | Trace |

**功能键:**

| 按键 | 作用 |
| --- | --- |
| Macro, Learn | 运行宏、录制宏(`Learn Macro 5`,按键……,`Learn`) |
| Delete | 删除 cue、group、sub 或调色板 |
| Path | cue 的颜色路径(0 为直接 RGB,1 为绕色相环) |
| Effect | 运行或停止效果 |
| Query | 按内容选择通道 |
| Copy To, Recall From | 复制通道、cue 或 group;从某个 cue 调回电平 |
| Go To Cue | 开始输入 `Cue` |
| Block, Assert | cue 选项 |
| Label | 给 cue、group 或调色板命名(1 号显示器会弹出键盘) |
| Undo | 撤销上一条命令(16 步)。`Shift` + `Undo` 为重做 |
| Highlight | 选中通道全亮,其余保持不变 |
| Fan | 在选区内展开电平 |
| Park | 把通道固定在某电平;固定的电平会覆盖一切 |
| Capture | 被捕获的通道在 Clear、Sneak 和 Record 后仍保留手动值 |
| Escape, ▲, Select, ◀ ▼ ▶ | 清空整行;滚动和翻页显示页 |
| Tab, Time, Format | `Tab n` 打开显示页;第二个 Time 键;Live 表格 ⇄ 电子表格 |

**下方按键区:**

| 按键 | 作用 |
| --- | --- |
| Part, Cue, Record | part、cue、录制 |
| Int Palette, Focus Palette, Record Only | 调色板;只录制手动值 |
| Color Palette, Beam Palette, Update | 调色板;更新当前 cue |
| Preset, Sub, Group | 预设、子推子、编组 |
| Shift, Delay, Time | 换挡;cue 延迟;cue 时间 |
| `+`, Thru, `−`, 数字键, `.` | 数字与范围 |
| Clear | 撤回上一个按键。在空行上则释放 programmer。`Shift` + `Clear` = Escape |
| `/`, Mark, Sneak | 列表/cue 分隔符、上升/下降时间;mark;sneak(释放) |
| Rem Dim, `+%`, Home | 其他已亮通道归 0;电平 +10;参数归位 |
| Out, `−%`, Trace | 电平 0;电平 −10;带 trace 录制 |
| Full, Level, Q Only | 电平 100;电平;仅 cue(在空行上:切换 tracking ⇄ cue only) |
| @, Enter | at;执行命令 |
| Sel Last, Sel Manual, Sel Active, Last, Next | 重新选择;选择手动或活动通道;逐个切换通道 |

`Shift` + `Last` = Select Last。`Help`、`Blank`、`Scroll Lock`、`ML Ctrl`、`Flexi`、`Expand` 和
`Data` 暂未启用,按下时控台会提示。

## 电平轮(Level wheel)

滚动滚轮可提高或降低所选通道的电平。读数显示为
`Level wheel: Chan 1-10 @ 50`。

## Grand Master 与 Blackout

它们在 softkey(第 2 页的 `Blackout`)和 Virtual Keyboard(`GM+`、`GM−`、`BO`)上。
Grand Master 会缩放全部强度;`GM+` 和 `GM−` 每次调整 10 %。Blackout 会把所有强度归 0,直到你再按一次。

## 网络下拉菜单(Network dropdown)

下拉菜单位于掌托右下角,列表向上展开。参见
[快速上手](getting-started.zh-CN.md#pick-a-network)。
