# 示例演出

一场只有四个 cue 的小演出,舞台上有十盏 Theatrical LED Fresnel 和两盏电脑灯。你将挂灯并做 Patch、
录制编组和调色板、建立 cue,然后用 **Go** 运行。每一步都会给出要按的键。

![设置好电平的 Live 显示页](../images/wiki/doc-cl-live.jpg)

## 1. 灯具与控台

1. 在同一个 DMX 网络上挂好 Theatrical 灯具并设置地址:十盏 Fresnel 的地址是 1-10,两盏电脑灯排在它们之后。
2. 放置控台,并在掌托的下拉菜单中选择网络([快速上手](getting-started.zh-CN.md#4-选择网络))。

## 2. Patch

1. 按 `Address Patch`。
2. `1` `Thru` `1` `0` `@` `1` `Enter` 把通道 1-10 从地址 1 起依次 Patch。点击 Type 列设为 LED Fresnel。用同样的方法把通道 11-12 Patch 为 Moving Light。
3. 按 `Live`。

## 3. 编组

| 按键 | 录制 |
| --- | --- |
| `1` `Thru` `1` `0` `Record` `Group` `1` `Enter` | 编组 1,前区面光 |
| `1` `1` `Thru` `1` `2` `Record` `Group` `2` `Enter` | 编组 2,摇头灯 |

## 4. 两个颜色调色板

1. `Group` `1` `Enter` 选中面光。
2. 打开 Color Picker(`Tab` `2` `7` `Enter`),点选一个暖琥珀色,然后 `Record` `CP` `1` `Enter`。
3. 点选一个深蓝色,然后 `Record` `CP` `2` `Enter`。

## 5. Cue

| Cue | 按键 |
| --- | --- |
| 1,预设氛围 | `Group` `1` `@` `3` `0` `Enter`,`@` `CP` `2` `Enter`,然后 `Record` `Cue` `1` `Time` `5` `Enter` |
| 2,场景 | `Group` `1` `@` `Full` `Enter`,`@` `CP` `1` `Enter`,`Group` `2` `@` `8` `0` `Enter`,用 ML Controls(`Tab` `5`)给摇头灯定位,然后 `Record` `Cue` `2` `Time` `3` `Enter` |
| 3,摇头灯的波浪 | `Group` `2` `Effect` `2` `Enter`(pan/tilt 圆形),`Group` `1` `@` `5` `0` `Enter`,然后 `Record` `Cue` `3` `Time` `2` `Follow` `1` `0` `Enter` |
| 4,淡出到黑场 | `Group` `1` `@` `Out` `Enter`,`Effect` `2` `Out` `Enter`,然后 `Record` `Cue` `4` `Time` `8` `Enter` |

## 6. 运行

1. `Sneak` `Enter` 释放仍处于手动的值,`Go` `To` `Cue` `Out` `Enter` 清空舞台。
2. 按 **Go** 播放 Cue 1,再按一次播放 Cue 2,依此类推。**Stop/Back** 回退。要手动淡入一个 cue,把 master 推子对推下去再推上来([控台面板](desk.zh-CN.md#中央列))。
3. 在显示器 2 上用 **PSD** 查看正在运行的时间([PSD](displays.zh-CN.md#psdtab-2))。

![Split 格式的 PSD](../images/wiki/doc-psd-split.jpg)

## 7. 保存

按 `Displays`,在 Browser 中打开 `File`,点击 `Save`(新演出会要求你输入名称)。
Open、Merge 以及可以挑选的部分见 [Browser](displays.zh-CN.md#browsercia)。

## 排练与修正

`Blind` 能让你在观众毫无察觉的情况下修正下一个 cue([Blind](displays.zh-CN.md#channels--live-tabletab-1))。
`Update` 把改动放进当前 cue,`Update` `Q Only` 则让改动不影响它之后的 cue。
命令语法见[命令行](commands.zh-CN.md)。
