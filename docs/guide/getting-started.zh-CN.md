# 快速上手

## 安装

| 需要 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.15 或更新 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 1.20.1 版 |
| [Theatrical](https://modrinth.com/mod/theatrical) | 1.20.1(Fabric)版 |
| [Architectury API](https://modrinth.com/mod/architectury-api) | Theatrical 的前置 |

把以上所有模组和 StageDesk 的 jar(来自
[最新发布版](https://github.com/TonyD365/theatrical-stagedesk/releases/latest))一起放进 `mods` 文件夹。

## 获取并放置控台

共有两台控台,都在创造模式的 **Theatrical: StageDesk** 物品栏页:**StageDesk SD-1 灯光控台**
(`/give @s stagedesk:sd1`)和更大的 **StageDesk SD-X 大型灯光控台**(`/give @s stagedesk:sdx`)。
它们没有合成配方。两台运行同一套软件,SD-X 的面板见 [SD-X](sdx.zh-CN.md)。

把它放在地面上。你放下的方块是控台的左前角。控台向右延伸 6 格、向后 2 格深,两块显示器立在后方第三排,
所以请留出 6×3 的空地,并保证上方有两格净空。SD-X 向右延伸 8 格,需要 8×3 的空地和三格净空。破坏任意一部分都会拆除整台控台。

## 操作控台

- **右键点击**任意按键、推子、按钮或屏幕。按住右键会连续触发,适合 `+%`/`-%` 键。
- 在推子、编码器或电平轮上**滚动鼠标滚轮**即可转动它。
- 准星下方的**读数**会显示控件名称及其数值,例如 `Fader 3: 75%`。
- 在控台或显示器上**按住鼠标中键**可放大视角,松开后恢复。
- 在任何游戏模式下,最远 8 格内都能点击,但不能隔墙操作。

## 选择网络

点击掌托右下角的 **DMX network dropdown**(DMX 网络下拉菜单)。它会列出你有权发送的 Theatrical
网络(公开网络,以及你拥有发送角色的网络)。选一个即可。之后控台会从服务器把它的 Universe 输出到该网络,
即使没有玩家在线也一样。

**Univ+** 和 **Univ−**(softkey,第 1 页)用来选择控台驱动该网络的哪个 Universe。

## 补丁(Patch)

打开 **Patch** 显示页(按 `Patch` 键或输入 `Tab 12`)。然后用以下任一方式补丁:

- **Auto Patch**(Patch 显示页上的按钮):输出 Universe 上的每个 Theatrical 灯具都会补丁到类型匹配的通道,
  灯具占用范围内的其他通道会被取消补丁。
- **手动:** 在 Patch 显示页打开时,命令行处于补丁模式。输入
  `1 @ 101 Enter` 把通道 1 放到 DMX 地址 101,输入 `1 @ Out Enter` 取消补丁。点击
  **Type** 列可更改通道的灯具类型。

灯具类型:

| 类型 | DMX 槽位 |
| --- | --- |
| Dimmer | 强度 |
| LED Fresnel, LED Panel (Theatrical) | 强度、R、G、B |
| Moving Light, Moving Wash (Theatrical) | 强度、R、G、B、焦点、pan、tilt |
| Spot 8ch | 强度、pan、tilt、R、G、B、gobo、焦点 |
| RGB 3ch | R、G、B(虚拟强度) |
| Dimmer + RGB 4ch, RGB + Dimmer 4ch | 强度以及 R、G、B |
| Moving Head 5ch | 强度、pan、tilt、焦点、gobo |

没有强度槽位的灯会获得虚拟强度:它们的颜色会按电平缩放。

现在试试 `1 Thru 10 @ Full Enter`,然后看看[示例演出](example-show.zh-CN.md)。
