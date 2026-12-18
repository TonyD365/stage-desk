# 灯具配置文件(Fixture profiles)

灯库(在 Patch 里点某个通道的 **Type** 时弹出的列表)不是固定的。除了 StageDesk 自带的灯,你可以把一个小小的 JSON 文件放进文件夹来添加自己的灯;灯光类模组也可以自带这些文件,完全不需要依赖 StageDesk 的代码。这和 Eos 把灯具配置文件载入灯库是同一个思路。

## 格式

一个文件可以是一个配置(对象)、一个配置列表,或 `{"profiles": [ ... ]}`。一个配置就是一种灯的一个**模式**。

```json
{
  "maker": "Acme",
  "model": "Beam 300",
  "mode": "12ch",
  "fixtureId": "acmelights:beam_300",
  "slots": [
    "pan", "pan fine", "tilt", "tilt fine",
    "intensity", "strobe", "red", "green", "blue",
    "zoom", "gobo", "spare"
  ],
  "ranges": { "zoom": [4, 40], "pan": [0, 540], "tilt": [0, 270] }
}
```

| 键 | 含义 |
| --- | --- |
| `maker`、`model` | 必填。显示在选择列表里,也是稳定 id 的一部分。不能含 `\|`。 |
| `mode` | 可选(例如 `8ch`)。也是稳定 id 的一部分。 |
| `fixtureId` | 可选。对应的 Theatrical 方块 id。目前只作记录,不会用来自动 Patch。 |
| `slots` | 必填。按顺序列出 DMX 通道,1 到 512 个。每一项是该通道所控制的 StageDesk 参数。 |
| `aliases` | 可选。该配置的旧 id(`maker\|model\|mode`),用于读取改名之前保存的存档。 |
| `gobos` | 可选。gobo 转轮各个位置及其图片,见下文。 |
| `ranges` | 可选。每个参数的 `[最小, 最大]`,即编码器和显示屏上的单位(pan、tilt、zoom 为度数)。不写则用普通的 0-100 %。 |

其他键(例如 `"comment"`)会被忽略。不支持按灯设置 home 值:所有灯都从 StageDesk 自己的 home 值开始。

**Slot 名称**(不区分大小写,空格、`_`、`-` 无所谓):`intensity`(或 `dimmer`)、`pan`、`tilt`、`red`、`green`、`blue`、`zoom`、`gobo`、`gobo rotation`、`prism`、`iris`、`edge`、`frost`、`strobe`(或 `shutter`;打开时发 0,数值随速度增大)、`shutter strobe`(0 为关闭的快门:打开时发 255,频闪时发 1-254,对应 1 到 10 Hz,Theatrical: Extra Lights 就是这样读的)、`prism rotation`、`animation`、`animation rotation`、`framing rotation`、`shutter a thrust` 与 `shutter a angle`(以及 `b`、`c`、`d`)、`shutter 1a`、`shutter 1b` 到 `shutter 4a`、`shutter 4b`(用于每片有两个推入通道的灯,遮片从上方起顺时针,`a` 是逆时针一侧的角:两者都是 Thrust,再加、减 Angle),以及 `spare`(或 `none`),表示灯有这个通道但控台不驱动,始终输出 0。

**16 位。** 在承载低字节的通道写 `pan fine`(任何参数加 `fine`)。粗调和细调通道不必相邻。控台会按 16 位输出:粗调为高字节,细调为低字节。只有细调、没有同一参数粗调的通道会当作 `spare`,并写入日志。

## Gobo 图片

带 `gobo` 通道的配置可以列出转轮每个位置是什么:

```json
"gobos": [
  { "name": "Open",  "range": [0, 20] },
  { "name": "Stars", "range": [21, 60], "image": "acme:stars" },
  { "name": "Ring",  "value": 200,      "image": "ring" }
]
```

`range` 是选中该项的 DMX 值(0 到 255,小的在前);`value` 是单个值(控台按整数百分比移动,相隔 2.55 DMX,所以 StageDesk 允许前后各 1)。`image` 是图片 id `命名空间:名字`(只写名字则属于 `stagedesk` 命名空间),对应资源包或模组里的 PNG `assets/<命名空间>/textures/stagedesk/gobos/<名字>.png`。请把图案画成**深色或透明背景上的亮色**;尺寸不限,会缩成 **16 x 16 的黑白位图**(一个格子大部分明亮且不透明就算亮)。位图用平面方块绘制,所以在 3D 显示器和网页镜像里看起来一样。没有图片的项只显示名字。

显示位置:在 **ML Controls 的 Image 工具**(Gobo Select)里,所选灯的各项以图片加名字显示,每行四个、共两行,多于八项时右侧有滚动条(点上半部分向上,点下半部分向下);点一项会把 gobo 设为其范围内的值。凡是以文字显示 gobo 值的地方(ML 条、表格)会显示该项的**名字**而不是数字。过长的名字会按图片宽度截断(选中时消息栏显示完整名字)。目前只有 gobo 转轮有条目,动画轮和色轮还没有。没有 `gobos` 时,Image 工具仍是原来的八个通用图案。

## 文件放哪里

StageDesk 在各处读取同一种结构,即普通 Minecraft **资源包**的结构:

```
my-lights/
  pack.mcmeta
  assets/<命名空间>/stagedesk/fixtures/*.json
  assets/<命名空间>/textures/stagedesk/gobos/*.png
```

1. **config/stagedesk/packs/**(这种结构的 zip 或文件夹)。**服务器和客户端**都会读取,专用服务器也是。需要在多人游戏里生效的包请放这里。
2. **客户端的资源包**(资源包界面)。每次资源重新加载(**F3+T** 或更改资源包列表)都会重新读取,改了配置马上就能看到;每个通道都保留自己的灯具,因为存档用稳定 id。专用服务器没有资源包,读不到这些。
3. **模组 jar 里:** jar 内的 `assets/<命名空间>/stagedesk/fixtures/*.json` 和 `.../textures/stagedesk/gobos/*.png`(或旧的 `data/<命名空间>/stagedesk_fixtures/*.json`)。不需要依赖 StageDesk 的代码。服务器和客户端在游戏启动时读取。
4. **config/stagedesk/fixtures/*.json:** 方便快速修改的散文件,启动时读取。

数据包不会被读取。(1)、(3)、(4) 在游戏启动时读取;客户端每次资源重新加载时会再读一遍 (1) 到 (4)。

**服务器必须有同样的包。** 控台引擎在服务器上运行,需要和玩家屏幕相同的通道定义。请把同一个包 zip 放进服务器和每个玩家的 `config/stagedesk/packs/`(或安装相同的模组)。如果某个类型只有一边有,另一边对它退回为 Dimmer,消息栏会说明缺哪个类型;存档仍记得该类型,配置回来后会自动恢复。

**制作包 zip。** 做好的包在仓库的 `fixture-packs/` 文件夹里。每个文件夹是一个包,`python3 fixture-packs/build.py` 会把它们打成 zip,放在文件夹旁边(可重现,`pack.mcmeta` 在 zip 最上层);zip 已提交,CI 会检查它与文件夹一致。要让资源包出现在资源包界面,需要 `pack.mcmeta` 里写 `"pack_format": 15`(Minecraft 1.20.1);放在 `config/stagedesk/packs/` 的 zip 不需要。

**下载:Theatrical: Extra Lights 包。** zip 已提交在仓库里:<https://github.com/TonyD365/theatrical-stagedesk/raw/main/fixture-packs/theatrical-extra-lights.zip>(网站上也在手册旁边:<https://tonyd365.github.io/theatrical-stagedesk/fixture-packs/theatrical-extra-lights.zip>)。文件夹 `fixture-packs/theatrical-extra-lights` 是它的源文件。它包含 Extra Lights 的 gobo 灯(Profile 3、Pro Spot、Spot Xtreme、VL6C、Iris 700、Mini Spot、Mini Scan),每盏灯有自己真实的转轮和模组自带的 gobo 图片。安装:把 zip 放进**服务器**和**每个玩家**的 `config/stagedesk/packs/`,玩家还要放进资源包列表,然后按 F3+T。复制该文件夹即可开始做你自己的包。

**版权说明。** gobo 图片是 Theatrical: Extra Lights(作者 dumann089、Rushmead、J8-Diablo,MIT 许可)的 gobo 贴图,见包里的 `NOTICE` 文件。

## 顺序、选择列表和存档

* 内置的灯在前,顺序固定。配置文件在后,**按 maker、model、mode 排序**,所以顺序与文件名、模组加载顺序无关。因此在 Patch 的类型选择列表里它们按厂商分组。
* id 已被占用的配置(内置灯,或之前的同 maker、model、mode 的配置)会被跳过。
* 无效的文件或配置不会让游戏出错:`latest.log` 里会记录 `Fixture profile ... skipped: 原因`,然后跳过。`Fixture library: N built in, M loaded from F profile file(s), S skipped` 这一行告诉你各有多少。
* **存档**用稳定 id `maker|model|mode` 记录通道的灯具类型,同时保留旧的列表位置。所以增加、删除或重新排序配置文件不会改变已有存档里的灯。在此功能之前保存的存档(只有位置)照常读取。如果存档用到的类型现在没有加载,该通道会变成 **Dimmer**,消息栏会说明缺少哪个类型;把文件放回去再读取存档即可恢复。
* **多人游戏:** 见上文"服务器必须有同样的包"。专用服务器无法把灯库发给客户端,请保持一致。

## 自带:Theatrical: Extra Lights

**请选择与灯方块上所设模式相同的配置。** Extra Lights 的每盏灯都有多个模式,各模式的通道顺序不同。配置沿用模组自己的模式名(例如 `10-Channel Mode`、`19ch - Framing Shutters`、`29ch - Profile 16bit`),所以请选模式与灯上所示一致的那个配置,并按 Patch 显示的占用通道数来 Patch。灯保持默认模式时,通常是列表里的第一个模式(gobo 灯是 10 通道那个)。

StageDesk 本体只自带 Mac VIP(`assets/stagedesk/stagedesk/fixtures/theatrical_extra_lights.json`)。**灯具包**(见上文)里有模组里每一盏灯具(属于灯的)的每个模式,顺序直接读自模组 jar:

2x2 Blinder, Atomic Tilt, Beam 7r, Big Panel 3x2, Big Panel 3x3, Big Scroller, Blinder 4x2, Blinder1X1, Followspot, Horizontal Scroller, Invisible Light (25 blocks), Iris 700 Spot (Gobos), LED Facade, LED Panel 2, LED Par, Led Fountain, Mac Vip, Mini RGB Bar, Mini Scan Gobos, Mini Spot Gobos, Mini Wash, Moving 500, Moving Bar, Moving Beam, Moving Jet (Adjustable), Moving Mini Bar, Moving Panel Par64 (DWT), Moving Scan, Moving Scan (Gobos), Moving VL2, Moving VL2 (Gobos), Moving VL6, Pro Spot LX (Gobos), Profile 3 Spot (Gobos), RGB Bar, Robit Spot, Searchlight, Sharplus, Source Four, Strobe, Truss 3x3 Lights, VL 6000, VL6C Spot (Gobos), Vertical RGB Bar, Vertical Scroller, Verve Spot, Wash FX648, Wash Led, Xtreme Spot (Gobos)。

包里没有的:不是灯的,或单通道调光器(内置的 Dimmer 已够用):烟火、火焰、彩带、水柱、激光、管风琴、旋转器以及所有单通道灯;还有 Atomic Strobe 的 34 通道模式(模组用循环构建,无法读出布局)。

九款 gobo / 光束灯(Profile 3、Pro Spot、Xtreme Spot、VL6C、Iris 700、Mini Spot、Mini Scan、Moving Scan、Moving VL2)的三个模式,按从 1 开始的地址:

| 模式 | 布局 |
| --- | --- |
| 10-Channel Mode | 1 intensity、2 red、3 green、4 blue、5 zoom、6 pan、7 tilt、8-10 spare |
| 19ch - Framing Shutters | 上面的 10 个,11-18 为遮片 `shutter 1a` 到 `shutter 4b`,19 为遮片旋转 |
| 29ch - Profile 16bit | 见下表 |

29ch 布局逐个通道及映射(**近似的映射已标出**):

| 通道 | Extra Lights | StageDesk |
| --- | --- | --- |
| 1 | Shutter / Strobe(0 关闭,255 打开) | Strobe(`shutter strobe`) |
| 2、3 | Intensity、Dimmer Fine | Intensity,16 位 |
| 4-6 | Red、Green、Blue | Red、Green、Blue |
| 7、8 | Gobo Wheel、Gobo Rotation | Gobo(带命名位置和图片)、Gobo Rot |
| 9 | Prism | Prism |
| 10-12 | Prism Rotation、Animation Wheel、Animation Rotation | Prism Rot、Animation、Anim Rot |
| 13 | Frost | Frost |
| 14 | Zoom | Zoom |
| 15 | Focus(光束锐度) | Edge(**近似**) |
| 16-19 | Pan、Pan Fine、Tilt、Tilt Fine | Pan、Tilt,均为 16 位 |
| 20 | Pan/Tilt Speed | spare |
| 21-29 | Blade 1 A 到 Blade 4 B、Framing Rotation | A 到 D 的 Thrust 与 Angle、Frame Rot |

其他模式里,模组的 Focus 通道是光束大小,所以是 **Zoom**;模组不读取的多余 Focus 通道是 spare。包里每盏灯的 gobo 转轮(仅 29ch 模式)来自模组代码:模组选择第 round(DMX / 255 x (位置数 - 1)) 个位置,所以每项占一段 DMX 范围。条目按贴图命名("Gobo 15";模组本身没有名字),图片就是那张贴图,在控台上缩成 16 x 16 黑白,所以只能看出图案的大致形状。

StageDesk 2.1.0 的配置(模式名为 `7ch Standard`、`10ch Extended`、`29ch Profile 16bit`)已改成模组的模式名;旧 id 保留为 `aliases`,所以用旧 id 保存的存档仍能找到对应灯具。

目前还没有在游戏里用真实的 Extra Lights 方块试过:这些布局来自阅读模组代码。
