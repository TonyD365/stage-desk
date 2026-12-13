<p align="center">
  <img src="docs/images/banner.svg" alt="Theatrical: StageDesk：Theatrical 的触控 DMX 灯光控制台附属模组" width="820">
</p>

<p align="center">
  <a href="https://github.com/TonyD365/theatrical-stagedesk/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/TonyD365/theatrical-stagedesk?color=e8892b&include_prereleases"></a>
  <a href="https://github.com/TonyD365/theatrical-stagedesk/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/TonyD365/theatrical-stagedesk/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-62B47A">
  <img alt="Fabric" src="https://img.shields.io/badge/loader-Fabric%20%7C%20Forge-DBD0B4">
  <img alt="Needs Theatrical" src="https://img.shields.io/badge/needs-Theatrical-e8892b">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/github/license/TonyD365/theatrical-stagedesk?color=22d3ee"></a>
</p>

<p align="center">
  <a href="https://github.com/TonyD365/theatrical-stagedesk/releases/latest"><b>⬇️ 下载</b></a> ·
  <a href="https://tonyd365.github.io/theatrical-stagedesk/zh/">官网</a> ·
  <a href="#功能">功能</a> ·
  <a href="#安装">安装</a> ·
  <a href="CHANGELOG.md">更新日志</a> ·
  <a href="README.md">English</a> ·
  <a href="https://github.com/TonyD365/theatrical-stagedesk/issues/new/choose">反馈问题</a>
</p>

**StageDesk** 把一台完整尺寸的剧场灯光控制台搬进 Minecraft。走到台前，像真正的灯光师一样操作：
在命令行输入（`Chan 1 Thru 10 @ Full Enter`）、推推子、录 Cue、按 **GO**。它通过 DMX 控制
[Theatrical](https://modrinth.com/mod/theatrical) 的灯具。

按键、推子、亮度滚轮和触屏全部在世界里直接点击，中间没有菜单，和姊妹模组
[VenueSound](https://github.com/TonyD365/venue-sound) 的调音台一样。

> ✅ **1.0.0 已发布。** 所有显示页和控件都能用，详见[更新日志](CHANGELOG.md)。

## 给 Eos 灯光师

这台控台的用法和 ETC Eos 一样：同样的命令行写法、按键、软键、显示画面和标签页编号。专业的 Eos 使用者
不需要任何培训，坐下来就能直接用它编程、跑戏。（StageDesk 是爱好者制作的模组，与 ETC 没有关联，也未获其认可。）

## 两台控台

| | |
| --- | --- |
| **SD-1**(6 格宽) | 小型控台:两排共 40 个推子,两块立式显示器。 |
| **SD-X**(8 格宽) | 旗舰控台:一块宽显示面板、40 个 target 键、十个带发光滚轮的电动推子、带六个编码器的编码器屏。见 [SD-X 说明](docs/guide/sdx.zh-CN.md)。 |

两台控台运行同一套软件,在一台上保存的演出可以在另一台上读取。

![StageDesk SD-X](docs/images/sdx.png)

## 功能

![StageDesk SD-1](docs/images/sd1.png)

**控台。** 6×2 方块的灯光控台，后方支架上立着两台显示器，造型参照全尺寸双屏控台（不使用任何品牌名）。
- **操作方式：** 右键点按键、推子或屏幕即可操作；鼠标滚轮可以转动推子、编码器和亮度轮。
- **悬停读数：** 准星下方显示控件名称和数值。
- **放大：** 按住鼠标中键放大控台。
- **触及范围：** 任何游戏模式下 8 格内都能点到，但不能隔墙点击。

- **推子：** 两排共 40 个推子，每个都带 Select 键和 Bump 键。五档推子选择轮在通道 1–40、41–80、81–120 与推子第 1、2 页之间切换。
- **主放：** 主推子对是分离交叉推子（把推子拉下再推上就是手动渐变），另有 Go 和 Stop/Back。
- **键盘：** 逐键照参考面板布置。
- **其他：** 亮度轮，掌托上的 DMX 网络下拉框。

**输出。** 在 Theatrical DMX 网络的一个 Universe 上输出 512 个通道，只列出你有权发送的网络。由服务器端发送，没人在线也照常工作。
- **配接：** Theatrical 灯具可手动配接，也可以用 **Auto Patch** 自动配接。
- **多个 DMX 通道合成一盏灯：** Theatrical 自带的 LED Fresnel、LED Panel、Moving Light、Moving Wash，以及 RGB 3ch、Dimmer + RGB、Moving Head 等通用类型。
- **虚拟亮度：** 没有调光通道的灯，用颜色深浅来做亮度。

**编程**（在键盘、屏幕上的虚拟键盘输入，或直接点屏幕）：

| 命令 | 作用 |
| --- | --- |
| `1 Thru 10 @ Full Enter`、`@ 0 Thru 100` | 设置亮度；在选中通道上铺开 |
| `Group 1 @ 70`、`Chan 1 Record Group 1` | 组 |
| `Record Cue 5 Time 3 / 5`、`Update [Trace] [Q Only]` | 录制（跟踪或仅本 Cue） |
| `Cue 5 Delay 2`、`Follow 4`、`Hang 4`、`Part 1 Time 8` | Cue 时间 |
| `Cue 5 Color Palette Time 6` | 颜色时间 |
| `Cue 5 Mark`、`Block`、`Assert`、`Path 1`、`Label` | Cue 选项 |
| `Cue 2 / 5 Enter`、`Cue Out` | 多个 Cue 列表；跳到指定 Cue |
| `Record CP 1`、`@ CP 1`、`Record Preset 2` | 亮度 / Focus / 颜色 / Beam 调色板和预设 |
| `Record Sub 3`，或按 Record 再按推子的 Select 键 | 把当前状态存到推子上 |
| `Effect 3`、`Effect 3 Out` | 步进、绝对、相对效果 |
| `Query Full`、`Recall From Cue 5`、`Copy To`、`Move To`、`Delete` | 编辑 |
| Sneak、Park、Capture、Rem Dim、Highlight、Lowlight、Undo、Shift | 手动控制 |
| `Learn Macro 5` … Learn、`Macro 5` | 宏 |
| Blind、Format、Live、`Tab 27` | 显示 |

**显示页。** 每块屏都有标签栏，Displays 浏览器按标签号列出所有显示页：
- Live 表格：选中的通道带橙框，点选或拖选通道。
- PSD、Patch、Cues、Groups、Submasters、Faders、Fader Config。
- 调色板与预设、Effects 与 Effect Status。
- Color Picker（CIE 色度图、滤色片库）。
- Curves、Layout Sheet、3D View、Pixel Maps、Direct Selects、Park、Macros、Snapshots。
- Show Control（按游戏时间触发 Cue）、带编码器的 ML Controls。
- Output Viewer、Command History、Diagnostics、Manual、虚拟键盘。
- File：演出文件保存在世界里。

![显示器](docs/images/sd1-monitor.png)

完整列表见[更新日志](CHANGELOG.md)。

## 安装

StageDesk 支持 **Fabric** 和 **Forge**（Minecraft 1.20.1）。

| 需要 | Fabric | Forge |
|---|---|---|
| Minecraft | 1.20.1 | 1.20.1 |
| 加载器 | [Fabric Loader](https://fabricmc.net/use/) 0.15 或更新 | [Forge](https://files.minecraftforge.net/) 47 或更新 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 1.20.1 版 | 不需要 |
| [Theatrical](https://modrinth.com/mod/theatrical) | 1.20.1（Fabric）版 | 1.20.1（Forge）版 |
| [Architectury API](https://modrinth.com/mod/architectury-api) | 1.20.1（Fabric）版 | 1.20.1（Forge）版 |

从[最新发布](https://github.com/TonyD365/theatrical-stagedesk/releases/latest)下载对应加载器的 StageDesk jar（Fabric 用 `stagedesk-<版本>+mc1.20.1.jar`，Forge 用 `stagedesk-forge-<版本>+mc1.20.1.jar`），和上面这些模组一起放进 `mods` 文件夹。

## 帮助与反馈

- 发现 bug 或有想法？[提交 issue](https://github.com/TonyD365/theatrical-stagedesk/issues/new/choose)。
- 另见 [SUPPORT.md](SUPPORT.md) 和 [CONTRIBUTING.md](CONTRIBUTING.md)。

## 许可

[MIT](LICENSE)。StageDesk 是独立的爱好者项目，与任何灯光控制台厂商无关。
