# StageDesk

A touch-panel DMX lighting console for [Theatrical](https://modrinth.com/mod/theatrical) in
Minecraft. You run the desk by clicking its faders, buttons and screen in the world, the same way
as the consoles in [VenueSound](https://github.com/TonyD365/venue-sound).

Minecraft 1.20.1, Fabric. Requires Fabric API and Theatrical.

![StageDesk SD-1](docs/images/sd1.png)

## StageDesk SD-1

A 6×2-block lighting console. Left to right on the deck: 40 faders in two rows of 20 (each with
a bump button and a select button), the master fader pair (Master and Rate) with **Stop/Back** and
**Go**, the Grand Master with **Blackout**, the level wheel and the command keypad. Two displays
lean back toward the operator: the Live channel display with the command line and softkeys, and
the Playback Status display with the cue list. Right-click any key, fader or screen. Faders:
click where you want the cap. Level wheel: hold right-click on its far half to raise the selected
channels, on its near half to lower them (further from the middle is faster).

It drives 48 channels on one DMX universe of a Theatrical DMX network (the placer's default
network). Channel *n* is patched to DMX address *n* by default. Theatrical fixtures on the same
network and universe follow it; an LED fresnel at address 1 uses channels 1-4 (intensity, red,
green, blue). Show data (patch, cues, submasters) is saved with the desk.

| Command | Does |
| --- | --- |
| `Chan 1 Thru 10 @ Full Enter` | channels 1-10 to 100 % (`+` / `-` add or remove channels) |
| `Chan 5 @ 50 Enter`, `@ 30 Enter` | set a level; `@` alone reuses the last selection |
| `Record Cue 1 Time 2.5 Enter` | record the stage into cue 1 with a 2.5 s fade (`Record Enter`: next cue) |
| `Cue 3 Enter`, `Cue 3 Time 5 Enter` | go to cue 3; change its fade time |
| `Delete Cue 3 Enter` | delete a cue |
| `Record Sub 2 Enter`, `Delete Sub 2 Enter` | store the manual levels on submaster 2 |
| GO / STOP-BACK | next cue; hold a running fade, or back one cue (1 s) |
| CLR | clear the command line; pressed again it releases manual levels |
| PATCH softkey | patch mode: `Chan 5 @ 101 Enter` patches channel 5 to address 101 |
| UNIV- / UNIV+ | output universe |
| `Chan 1 Thru 4 Record Group 1 Enter` | record the selection as group 1; `Group 1 @ 70 Enter` uses it |
| `Chan 1 Copy To 5 Enter`, `Chan 1 Move To 5 Enter` | copy or move levels (also `Cue 1 Copy To 4`, `Group 1 Move To 2`) |
| `Delete Group 1 Enter` | delete a group |
| `Sneak Enter`, `Chan 3 Sneak Enter` | release manual levels (all, or the channels given) |
| UNDO | undo the last command |
| Fader select button | selects the submaster's channels (`Sub n` on the command line) |
| Rate fader | fade speed: middle is real time, top 4×, bottom ¼ |
| GM / B.O. | Grand Master scales all output; Blackout cuts it |
| HILITE / LOWLT softkeys | selected channels at full; Lowlight dims the rest to 15 % |

Manual (red) levels override the cue; submasters combine highest-takes-precedence.

## 中文

StageDesk SD-1 是一台 6×2 方块的灯光控台：两排共 40 个推子（每个带 Bump 键和 Select 键）、主放推子对
（Master 与 Rate）及 **Stop/Back**、**Go**，总控推子（Grand Master）与 **Blackout**，亮度轮和命令键盘。
两块向操作者倾斜的显示屏：Live 通道显示（命令行与软键）和 Playback Status 显示（Cue 列表）。
直接右键点击按键、推子或屏幕即可操作；推子点在想要的位置；按住右键点亮度轮远半边加亮、近半边减暗。

控台在 Theatrical DMX 网络（放置者的默认网络）的一个 Universe 上输出 48 个通道，默认通道 *n*
配接到 DMX 地址 *n*。同一网络和 Universe 上的 Theatrical 灯具会跟随它；地址 1 的 LED Fresnel
使用通道 1-4（强度、红、绿、蓝）。配接、Cue 和分组随控台保存。

常用命令：`Chan 1 Thru 10 @ Full Enter`、`Chan 5 @ 50 Enter`、`Record Cue 1 Time 2.5 Enter`、
`Cue 3 Enter`、`Delete Cue 3 Enter`、`Record Sub 2 Enter`、`Chan 1 Thru 4 Record Group 1 Enter`、
`Group 1 @ 70 Enter`、`Chan 1 Copy To 5 Enter`、`Cue 1 Move To 4 Enter`、`Sneak Enter`；UNDO 撤销上一条命令，
HILITE/LOWLT 软键让选中通道全亮、其余调暗。GO 进入下一个 Cue，STOP/BACK
暂停渐变或退回上一个 Cue。CLR 清空命令行，再按一次释放手动亮度。PATCH 软键进入配接模式
（`Chan 5 @ 101 Enter`），UNIV-/UNIV+ 切换输出 Universe。

## Self-test

```
./gradlew runClient -Pselftest=true
```

Places a desk and an LED fresnel, runs `Chan 1 @ Full Enter`, records and plays cues, logs the
fixture's DMX intensity, takes `run/1.20.1/screenshots/stagedesk-sd1.png` and logs PASS or FAIL.

Status: early development.
