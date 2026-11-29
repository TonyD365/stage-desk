# 显示页面

![A monitor](../images/sd1-monitor.png)

控台有两块触控显示器。用右键点击操作,用鼠标滚轮滚动列表。
2 号显示器的底部是命令行和 softkey 行。

## 标签栏与 Displays 浏览器

每块显示器最多保留 **6 个打开的标签**。打开第 7 个时,最早的那个会关闭。点击标签可把它切到前面,
点击其 × 可关闭。标签栏末尾的 **+**(或 `Displays` 键)会打开 **Displays browser**,
按标签编号列出所有显示页。点一个即可在该显示器上打开。`Tab n Enter` 会在 1 号显示器上打开 *n* 号显示页。

初始时,1 号显示器显示 Live Table,2 号显示器显示 PSD。

| Tab | 显示页 | Tab | 显示页 |
| --- | --- | --- | --- |
| 1 | Channels (Live Table) | 22 | Intensity Palettes |
| 2 | PSD | 23 | Focus Palettes |
| 3 | Layout Sheet | 24 | Color Palettes |
| 4 | Direct Selects | 25 | Beam Palettes |
| 5 | ML Controls | 26 | Presets |
| 6 | Effect Status | 27 | Color Picker |
| 7 | Virtual Keyboard | 28 | Faders |
| 8 | Effect Channels | 29 | About |
| 9 | Pixel Maps | 30 | Command History |
| 10 | Pixel Map Preview | 31 | Lamp Controls |
| 11 | Show Control | 32 | Channels In Use |
| 12 | Patch | 33 | Color Paths |
| 13 | Effects | 35 | Fader List Display |
| 14 | Layout Sheet List | 36 | Fader Config |
| 15 | Submasters | 37 | Output Viewer |
| 16 | Cues | 38 | 3D View |
| 17 | Groups | 39 | Custom Direct Selects |
| 18 | Macros | 40 | Encoder Maps |
| 19 | Snapshots | 41 | Video Stream |
| 20 | Park | 42 | File: Save / Load Show |
| 21 | Curves | 99, 100 | Diagnostics, Manual |

## Live / Channels(Tab 1)

每个通道对应一个图块,显示其电平和参数。当前选区带橙色外框。点击图块可选中该通道,
或把它加入你正在输入的命令。在图块上拖动可选择一个范围。
`Format` 在图块表格和电子表格之间切换。**Blind** 会把本页切换为下一个 cue 的内容,
而不改变舞台。在 Blind 中的修改会改动那个 cue,按 `Live` 则回到舞台。

## PSD(Tab 2)与 softkey

Playback Status Display 显示主播放上的 cue 列表:每个 cue 的编号、
标签、时间(上升/下降、延迟、follow、hang)和标记(Mark、Block、Assert、Part)。当前
cue 会被标出,列表会让它保持在视野内。点击一个 cue 会把 `Cue n` 写入命令行。2 号显示器命令行下方的六个
softkey 对应 `S1`-`S6` 键;`More SK` 用来翻页。

## Patch(Tab 12)

Patch 显示时,命令行用于补丁:`1 @ 101 Enter` 设置地址(1-512),`@ Out` 取消补丁。
**Auto Patch** 按钮会补丁该 Universe 上的所有 Theatrical 灯具。点击
**Type** 列可循环切换灯具类型。参见[快速上手](getting-started.zh-CN.md#patch)。

## Cues(Tab 16)

所有列表中的所有 cue,连同它们的时间和选项。点击一行即可把它写入命令行。

## Groups(Tab 17)、Submasters(Tab 15)

分别显示按顺序排列的编组及其通道,以及 80 个子推子的电平、模式
(additive/inhibitive)和内容。点击一行即可写入命令行,例如
`Group 3`。

## 调色板(Tab 22-25)与 Presets(Tab 26)

Intensity、focus、color 和 beam 调色板只存储各自的参数。Presets 存储
全部参数。调回的数值会保留对调色板的引用,因此之后修改调色板,会改变
所有使用它的 cue。

## Effects(Tab 13)、Effect Status(Tab 6)、Effect Channels(Tab 8)

Effects 列出效果库,并可编辑每个效果:

- **Type:** *Step*(通道轮流全亮)、*Absolute*(某个参数在设定值之间步进)
  或 *Relative*(把波形叠加到通道自身的值上,并在通道间展开)。
- **Pattern:** Sine、Ramp、Square 或 Circle。
- **Parameter:** Intensity、Pan、Tilt、Red、Green、Blue、Focus、Gobo,或 Color(R/G/B
  一起步进)。
- **Size、cycle 和 steps。**

效果 1-6 为预置:1 为正弦强度波,2 为 pan/tilt 圆形,3 为步进追逐,
4 为颜色步进,5 为斜坡,6 为快速方波频闪。Effect Status 显示正在运行的效果及其所在
通道。`Stop FX` 会全部停止。

## Color Picker(Tab 27)

CIE 色度图:点击即可设置所选通道的颜色。它带有色纸(gel)库、按色相或按
相似度排序、色域轮廓、亮度控制,以及演出自带颜色调色板的视图。

## Curves(Tab 21)

为每个通道选择调光曲线:Linear、Square、Inverse Square、Preheat 10 %、Slow Top、
Switch at 50 %,或 User(五点曲线)。

## Layout Sheet(Tab 3)、3D View(Tab 38)、Pixel Maps(Tab 9-10)

以平面图和 3D 方式显示灯架布局,依据的是输出 Universe 上 Theatrical 灯具相对于控台的
位置。Pixel Maps 把通道排布在网格上。

## Park(Tab 20)

显示被固定(park)的通道。`1 Park Enter` 把通道 1 固定在当前输出,`1 @ 50 Park Enter`
把它固定在 50,再执行同一条命令则取消固定。

## Macros(Tab 18)、Snapshots(Tab 19)

Macros 列出已录制的按键序列。Snapshots 保存两块显示器的标签页,因此一键即可恢复
屏幕布局。

## File: Save / Load Show(Tab 42)

把整台控台的演出保存到**世界存档**中带编号的槽位,或把某个槽位读回来。可用它在不同控台之间
迁移演出。

## Fader Config(Tab 36)、Faders(Tab 28)、Fader List(Tab 35)

Faders 显示两组各二十条推子及其电平。Fader Config 设置每个子推子的模式
(additive 或 inhibitive)及其 bump 按钮(flash、solo 或 off)。

## Direct Selects(Tab 4)、Custom Direct Selects(Tab 39)

这是三组按钮。每组可显示 Groups、Color Palettes、Presets 或其他调色板类型;点击某组的标题可更改其显示内容。
点击按钮可选中编组或应用调色板。

## ML Controls(Tab 5)、Encoder Maps(Tab 40)

所选 Moving Light 的编码器,分四页(Intensity、Focus = pan/tilt、
Color = R/G/B、Beam = focus/gobo)。另有 Home、Center、Open White 和 Flip 按钮。
在编码器上滚动即可转动它。

## Show Control(Tab 11)

在 Minecraft 一天中的某个时刻触发 cue(每个 cue 一个实时时钟触发器)。

## Output Viewer(Tab 37)、Channels In Use(Tab 32)、Command History(Tab 30)、Diagnostics(Tab 99)

分别显示正在发送的原始 DMX 值、有任何电平的通道、最近 40 条命令行,
以及控台状态。

## Virtual Keyboard(Tab 7)

这是屏幕上的键盘,包含 Record、Cue、Group、Sub、Time、Delete、Copy、Move、Chan、@、Thru、
+、−、Full、Out、Sneak、数字键、`+%`/`-%`、Last/Next、Backspace、Undo、Highlight、Lowlight、
Release、Patch、Univ±、Escape、Go、Back、Blackout、GM±、Follow、Hang 和 Stop FX。适合站在
显示器一侧操作时使用。
