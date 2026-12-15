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
| `ranges` | 可选。每个参数的 `[最小, 最大]`,即编码器和显示屏上的单位(pan、tilt、zoom 为度数)。不写则用普通的 0-100 %。 |

其他键(例如 `"comment"`)会被忽略。不支持按灯设置 home 值:所有灯都从 StageDesk 自己的 home 值开始。

**Slot 名称**(不区分大小写,空格、`_`、`-` 无所谓):`intensity`(或 `dimmer`)、`pan`、`tilt`、`red`、`green`、`blue`、`zoom`、`gobo`、`gobo rotation`、`prism`、`iris`、`edge`、`frost`、`strobe`(或 `shutter`),以及 `spare`(或 `none`),表示灯有这个通道但控台不驱动,始终输出 0。

**16 位。** 在承载低字节的通道写 `pan fine`(任何参数加 `fine`)。粗调和细调通道不必相邻。控台会按 16 位输出:粗调为高字节,细调为低字节。只有细调、没有同一参数粗调的通道会当作 `spare`,并写入日志。

## 文件放哪里

1. **玩家:** 游戏文件夹里的 `config/stagedesk/fixtures/*.json`。
2. **模组开发者:** 放在你的模组 jar 里的 `data/<你的命名空间>/stagedesk_fixtures/*.json`(源码里是 `src/main/resources`)。编译和运行你的模组都不需要 StageDesk。StageDesk 在游戏启动时读取每个已安装模组的该文件夹。数据包不会被读取。

文件只在**游戏启动时**读取一次;修改后需要重启。

## 顺序、选择列表和存档

* 内置的灯在前,顺序固定。配置文件在后,**按 maker、model、mode 排序**,所以顺序与文件名、模组加载顺序无关。因此在 Patch 的类型选择列表里它们按厂商分组。
* id 已被占用的配置(内置灯,或之前的同 maker、model、mode 的配置)会被跳过。
* 无效的文件或配置不会让游戏出错:`latest.log` 里会记录 `Fixture profile ... skipped: 原因`,然后跳过。`Fixture library: N built in, M loaded from F profile file(s), S skipped` 这一行告诉你各有多少。
* **存档**用稳定 id `maker|model|mode` 记录通道的灯具类型,同时保留旧的列表位置。所以增加、删除或重新排序配置文件不会改变已有存档里的灯。在此功能之前保存的存档(只有位置)照常读取。如果存档用到的类型现在没有加载,该通道会变成 **Dimmer**,消息栏会说明缺少哪个类型;把文件放回去再读取存档即可恢复。
* **多人游戏:** 每个客户端和服务器必须有相同的配置文件(相同的模组和相同的 `config/stagedesk/fixtures`)。存档按 id 保存和读取,所以不一致不会损坏存档,但控台和屏幕灯库不同时,选择列表里点击的类型可能不一样。专用服务器无法把灯库发给客户端,请保持一致。

## 自带:Theatrical: Extra Lights

StageDesk 自带 `data/stagedesk/stagedesk_fixtures/theatrical_extra_lights.json`,通道布局取自 Extra Lights 的 jar:

| 配置 | 通道 |
| --- | --- |
| Theatrical Extra Lights Mac VIP,7ch Standard | intensity、red、green、blue、zoom、pan、tilt |
| Theatrical Extra Lights Mac VIP,10ch Extended | 上面 7 个,再加 3 个 spare(模组把它们登记为多余的 Focus slot,并不读取) |
| Theatrical Extra Lights Profile (Gobo heads),29ch Profile 16bit | Profile、Pro Spot、Spot Xtreme、VL6C、Iris 700、Mini Spot/Scan 等 gobo 灯的布局 |

29ch 布局逐个通道及映射(**近似的映射已标出**):

| 通道 | Extra Lights | StageDesk |
| --- | --- | --- |
| 1 | Shutter / Strobe | Strobe |
| 2、3 | Intensity、Dimmer Fine | Intensity,16 位 |
| 4-6 | Red、Green、Blue | Red、Green、Blue |
| 7、8 | Gobo Wheel、Gobo Rotation | Gobo、Gobo Rot(**近似**:转轮是 0-100 % 的数值,不是带名字的图案列表) |
| 9 | Prism | Prism |
| 10-12 | Prism Rotation、Animation Wheel、Animation Rotation | spare(**StageDesk 没有对应参数**) |
| 13 | Frost | Frost |
| 14 | Zoom | Zoom |
| 15 | Focus(光束锐度) | Edge(**近似**) |
| 16-19 | Pan、Pan Fine、Tilt、Tilt Fine | Pan、Tilt,均为 16 位 |
| 20 | Pan/Tilt Speed | spare |
| 21-29 | Blade 1 A 到 Blade 4 B、Framing Rotation | spare |

目前还没有在游戏里用真实的 Extra Lights 方块试过:这些布局来自阅读模组代码。请在灯自己上设置相同的模式,并按 Patch 显示的占用通道数来 Patch。Mac VIP 配置使用与库条目 `Theatrical Extra Lights Mac VIP (10ch Extended)` 相同的 id;如果灯库已经内置了该条目,这个配置会因重复而被跳过。
