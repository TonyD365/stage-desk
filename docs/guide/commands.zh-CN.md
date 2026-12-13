# 命令行

按键在命令行(显示在显示器上)里拼出命令,语法同 Eos。空命令行上按数字会自动加 `Chan`;`At` 写成文字。**Enter** 执行。
**Clear** 撤回上一个按键,不会动舞台(释放要用 `Clear Sneak Enter`);空命令行上按 Clear 取消通道选择(Record、Update 之后也会结束选择,再做手动操作时自动恢复);`Shift`+`Clear` 清空整行。出错显示为 `Error: ... (command)`。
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
| `+%` / `-%`、电平轮 | Setup 里的 Plus % / Minus % 步进(默认 10),或用滚轮;`1 Thru 5 +%` 先选中再执行并自动结束 |
| `1 Rem Dim Enter`、`1 Rem Dim 2 Enter`、`1 Rem Dim / 50 Enter` | 其余已亮通道到 0(到 20、到一半);只降不升,跳过 park 和推子带的通道;再按 `Rem Dim` 恢复 |
| `Highlight Enter`、`Highlight At 50 Enter` | 选区到 Highlight 电平(Setup,默认 100)或临时电平,直到再按 Highlight;配合 `Next` / `Last` 时列表其余通道在 Lowlight 预设(Setup,15 %);没有 Lowlight 键 |
| `Sneak Enter`、`1 Sneak Enter` | 5 秒内把手动值放回 cue |
| `Sneak 3 Enter`、`1 At 5 Sneak 2 Enter`、`Sneak Sneak` | 3 秒;2 秒渐变到 50;只放参数(`Sneak Sneak` 自动结束) |
| `Park Enter` | 全部取消 park(`1 Park` park / 取消,`1 At Park` 按当前电平) |
| `{Make Manual}`、`{Make Absolute}`(软键第 4 页) | 当前值变为手动 / 调色板引用变为数值 |
| `{Release}`(Blind 软键) | 把选中通道的数据从 Blind 的 cue 或目标里移除;Live 里是错误 |
| `1 Home Enter`、`1 Thru 5 Color Home Enter`、`Group 1 Home Enter`、`Home Enter` | 参数(或某一类)归位,从不动强度;什么都不输入时作用于选区 |
| `Capture` | 让这些手动值在 Sneak 和 Record 后保留 |
| `1 Capture`、`Capture Capture Enter` | capture / 取消;Capture Enable(之后的手动改动都 capture) |
| `Highlight Enter` | Highlight 模式:选中通道全亮,颜色和图案归位;用 `Next`/`Last` 时列表其余通道 15 %;再 `Highlight Enter` 退出 |
| `{Address} 500 At 230 Enter`、`Address 2/1 At Full Enter`、`Address 5 Full Enter`(软键第 4 页) | Live 里直接控制输出地址(DMX 值 0-255;universe 必须是本台的),到下一条命令为止 |
| `Query At 4 Enter`、`1 Thru 40 Query At 4 Enter` | 选中电平为 40 % 的通道(在范围内);没有匹配时报错 |
| `Shift`+`Enter`、`Shift`+`At` | 再次放上上一条命令 / 上次的通道加 At |
| `Group 3 Copy To Preset 6 Enter`、`1 Thru 5 Copy To CP 7 Enter` | Copy To 后面的词是目标类型:通道的当前值录进该调色板、Preset 或 Sub;类型不兼容时报错(`can't copy Cue to Group`);`Copy To Copy To` = Move To |
| `Record Record`、`Recall From Recall From` | Record Only;Recall From Cue |
| `Cue 5 Intensity Block Enter`(`Shift`+`Block`) | 只锁定该 cue 的强度(PSD 标记 `I`;`b` = 部分通道被锁定) |
| `Shift`+`Next` / `Shift`+`Last` | 下一个 / 上一个 cue,通道选择不变 |
| `Shift`+`Delay`(两次) | Follow(Hang) |
| `Shift`+`Sneak` | 让手动数据变为非手动(数值保留为背景);行上有通道时只作用于这些 |
| `Shift`+`Highlight`、`Shift`+`Full` | 带选区的 Highlight,无需 Enter;全亮并提示 Flash |
| `Data` | 显示数据直到下一个键;`Data Data` 锁定;锁定时再按 `Data` 解除 |
| `Undo`、`Undo Undo`,再 `Enter` | 右屏打开命令历史,要撤销的命令金色标出;Enter 撤销 |
| `1 {Make Null} Enter` | 舞台不变但 Record 忽略它(灰色、`N`);再按一次取消;下一个 Cue 自动解除 |
| `1 Thru 10 {Offset} {Mirror In}` / `{Mirror Out}` | 外侧一对在前 / 中间一对在前(Offset 软键:Odd、Even、Reverse、Random、Mirror In、Mirror Out) |
| `1 Thru 5 At 10 Thru 30 {Mirror} Enter` | Fan 样式:Mirror(30 20 10 20 30)、Reverse、Random |
| `3 Copy To 4 Thru 9 Enter`、`2 Copy To Cue 5 Enter` | 一个通道复制到多个 / 通道复制进 Cue |
| `1 Recall From CP 3 Enter`、`Recall From Sub 2` | 取来调色板或 Sub 的值(变成普通数值) |
| `1 CP 3 Sneak 2 Enter` | 参数 2 秒渐变到调色板 |
| 点通道(Live 方块、表格行、直选按钮) | 加入选择;再点一下取消;双击只选它一个 |

## Cue

Cue 号范围 0.001 到 9999.999(`Cue 2.5`、`Cue 5.05`、`Cue 5.001`,显示时去掉末尾的 0)。旧版本按十分位保存的演出打开时自动转换。`List / Cue` 指定 Cue List:`Cue 2 / 5` 是 List 2 的 Cue 5;`Cue 2 / Enter` 选中 List 2(在 Blind 里只改变 Blind 的目标,主播放保持自己的 List 和 Cue)。`Go To Cue 2 / 5` 在已载入 List 2 的播放(主播放或推子)上运行 Cue 5;List 2 不在任何推子上时,作为没有推子的后台播放运行,按优先级和 LTP 占有通道,和推子播放一样。

| 命令 | 作用 |
| --- | --- |
| `Record Cue 5 Enter` | 把舞台存为 Cue 5(Tracking);覆盖已有 Cue 时会提示,再按 `Enter` 才替换 |
| `Record Enter`、`Record Next Enter` | 按当前 Cue 号的步长录下一个 Cue:5 之后是 6,5.5 之后是 5.6,5.05 之后是 5.06 |
| 在 Cue 5 上 `Record . 5 Enter` | 录成 Cue 5.5 |
| `Record Cue 5 + 10 + 15 Enter`、`Record Only Cue 3 Thru 7` | 同样的数据录进多个 Cue(只确认一次);`Thru` 只取已有的 Cue |
| `Update Cue 3 Thru 7 Enter`、`Update Cue 5 + 10 Enter` | 更新多个 Cue;不是当前 Cue 时手动值会保留 |
| `Delete Cue 2 Thru 8 Enter Enter` | 一次确认删除多个 Cue |
| `Cue 4 Thru 6 Time 2 Enter`、`Cue 4 + 6 Follow 3 Enter` | 给多个 Cue 设属性 |
| `1 Thru 5 {Focus} {Color} Record Cue 4 Enter` | 按类别({Intensity}、{Focus}、{Color}、{Beam})或按参数(CIA 的参数键)选择性录制,只录这些参数 |
| `- {Color} Record Cue 4 Enter`、`- Sub 7 Record Cue 4 Enter` | 负录制:除了某类别 / 除了 Sub 7 的通道 |
| `1 Thru 5 Rem Dim Record Cue 4 Enter` | 选中的通道照录,其余通道都录成 0 |
| `Record Cue` 再按某个推子的 `Load` | 把舞台录成下一个空闲 Cue List 的 Cue 1,并载入这个推子 |
| `1 Thru 5 Record Cue 4 Enter` | 选择性录制:只把 1-5 号通道录进 Cue 4 |
| `- 3 Thru 6 Record Cue 4 Enter` | 负录制:除了 3-6 都录 |
| `1 Time 7 Enter`、`1 {Color} Time 4`(Color Palette 键) | 通道 1 的独立时间(录之前红色 `t`,录后蓝色;PSD 时间带 "+") |
| `2 Assert Enter`、`2 Mark Enter` | 通道级 Assert / Mark(录之前红色 `A` / `M`;PSD 显示 `a`) |
| `Time 1 1 5` | 三位或四位数表示分和秒:1:15 |
| `Record Cue 5 Time 3 Enter` | 时间 3 秒 |
| `Record Cue 5 Time 3 / 5 Enter`、`Time 3 Time 5` | 升 3 秒、降 5 秒(第三、四、五个 `Time`:Focus、Color、Beam) |
| `Record Cue 5 Q Only Enter` | Cue Only:下一个 Cue 保持原值 |
| `Record Only Cue 5 Enter` | 只录手动值 |
| `Update Enter`、`Update Trace`、`Update Q Only` | 把手动值更新进当前 Cue |
| `Update {Make Absolute}`(默认)、`{Ref Only}`、`{All}`、`{Last Ref}` | 来自调色板和预设的值怎么处理:存成 Cue 里的普通数值;只改调色板和预设而不改 Cue;两者都改;最后一个引用。Setup > Record Defaults > Update Mode 设默认 |
| `Update Trace`、`Update Trace Trace` | 修改回到它沿用来源的 Cue,所有参数都算,遇到 Block 停止;`Trace Trace` 一直回到沿用范围的起点 |
| `1 At Enter` 之后 `Update Enter` | 把这个通道的移动从当前 Cue 里去掉 |
| `Record Only Cue 3 Thru 7 {Cue Only/Track}`(Setup 为 Cue Only 时) | Track 强制把值推过后面的 Block 和移动 |
| 空命令行按 `Q Only` | 在 Tracking 和 Cue Only 之间切换 |
| `Cue 5 Enter` | 选中 Cue 5(PSD 里金框,下方 Cue 信息栏显示它),不播放 |
| `Cue 5` 再按 `Load` | Cue 5 进入待执行,按 `Go` 播放它 |
| `Cue 3 Time 6 Load` | Cue 3 待执行,下一次 Go 用 6 秒 |
| `Cue 2 / Load`、`Cue 5 / 6 Load` | List 2 载入主播放,第一个 Cue 待执行 / List 5 的 Cue 6 |
| `Go To Cue 5 Enter` | 用 Go To Cue 时间(5 秒)跳到 Cue 5 |
| `Go To Cue 5 Time Enter`、`Go To Cue 5 Time 2 Enter` | 用 Cue 自己的时间(含 Follow / Hang)/ 用 2 秒 |
| `Go To Cue Out Enter`、`Go To Cue 0 Enter` | 所有 List(主播放和所有推子、后台播放)回 Cue Out:参数回默认、亮度归 0、第一个 Cue 待执行 / 只把亮度归 0 |
| `Go To Cue 2 / 0 Enter`、`Go To Cue 2 / Out Enter` | 只对 List 2 这样做,不管它在哪个播放上 |
| `Go To Cue 6 At 5 Enter` | 走到 Cue 6 的 50 %;`{Moves Only}` 只播这个 Cue 移动的通道;`{Use Marks}` 先设好被 Mark 的通道 |
| `Shift` + `Go`、`Shift` + `Stop/Back` | 立即(零时间)执行下一个 Cue / 回到上一个 Cue |
| `Go To Cue Enter`、`Go To Cue Next`、`Go To Cue Last` | 刷新当前 Cue / 下一个 / 上一个 |
| `Cue 5 Time 6 Enter`、`Delay 2`、`Delay / 2`、`Follow 4`、`Hang 4`、`Hang - 1` | 改时间(秒,最长 99:59);`Delay /` 是下降的延迟;负 Hang 让下一个 Cue 提前重叠 |
| `Cue 5 Time + 3 Enter`、`Cue 5 Time - 2`、`Cue 5 {Beam} Time - 2` | 相对时间;`Cue 5 Time Enter` 回到 Setup 的默认时间 |
| `Cue 5 Time {Manual} Enter` | 手动时间:Cue 的渐变由主推子运行(PSD 显示 "Man") |
| `Cue 5 {Time Disable} Enter`;`{Time Disable}` 再按 `Load` | 这个 Cue(待执行的 Cue)是切换,没有渐变(PSD 显示 "TD") |
| `Cue 5 {Note}`、`Shift` + `Label` | 打开标签键盘输入 Cue 的备注(PSD 的 Notes 列;Shift & Label 是选中 Cue 的备注) |
| `Cue 7 {Scene End} Enter` | 前面开始的 Scene 在 Cue 7 结束(PSD 的绿色横条在这里收尾) |
| `Cue 5 {Execute} Cue 2 / 3 Enter`、`{Execute} Snapshot 4` | Cue 5 运行时触发 List 2 的 Cue 3 / 调出显示快照 4(PSD 的 Ext Links 显示 "Q2/3"、"Snap 4") |
| `Cue 5 {Link/Loop} 1 Enter`、`{Link/Loop} 1 {Link/Loop} 3`、`{Link/Loop} Enter` | 链接到 Cue 1(放入待执行)、循环 3 次(0 为无限)、取消 |
| `Cue 5 {Rate} 50 Enter`、`{Curve} 2`、`{AF/MF}` | 所有时间按 50 %、亮度渐变曲线、AllFade(Cue 不管的亮着的通道淡出) |
| `Cue 5 {Color} Delay 4`、`Cue 5 {Scene} Enter`、`Cue 5 {Execute} Macro 9 Enter` | 颜色延迟;这个 Cue 开始一个 Scene(PSD 里绿色横条);这个 Cue 触发 Macro 9 |
| `Cue 5 Color Palette Time 6`,focus/beam 同理 | 按参数类别设时间 |
| `Cue 5 Mark Enter` | Mark:灯在黑暗中提前移动,在上一个渐变结束后按 Mark Time 渐变(Setup 的 Mark Time,0 = 该 Cue 自己的时间);开启 Setup 的 AutoMark 后每个 Cue 都这样。PSD 标记 `M`、`m`(AutoMark)、`D`(暗中移动) |
| `Cue 7 Stop FX 2 Enter`、`Cue 7 Stop FX Enter` | 该 Cue 停止效果 2(再按一次取消)/ 停止所有 Cue 效果;Cue 启动的效果会沿用到后面的 Cue,直到某个 Cue 停止它。PSD 的 FX 列显示 "STOP 2" / "STOP" |
| `Cue 5 Block Enter`、`Assert` | Block 标记 `B`(沿用值被固定,显示白色;再按一次取消)、Assert(被 Assert 的通道把沿用值当作移动重放,并重新取得 LTP 所有权) |
| `Cue 7 /` 再按某个推子的 select(Load)键 | 把 Cue List 7 放到这个推子上:bump 键是 Go,select 是 Stop/Back,推子按比例控制这个 List 的亮度;`Shift` + select 释放。多个 List 之间先看优先级,再看后动的优先(LTP) |
| `Cue 5 Path 1 Enter` | 颜色沿色相环渐变 |
| `1 Thru 4 Record Cue 5 Part 1 Time 8 Enter` | Part Cue,有自己的时间 |
| `Cue 5 Label` ... Enter | 命名 |
| `Delete Cue 5 Enter` | 删除 |
| `Cue 5 Copy To Cue 6 Enter`、`Cue 5 Move To 6 Enter` | 复制或移动 Cue |
| `Recall From Cue 5 Enter` | 把 Cue 5 里选中通道的值取到 programmer |

**Cue List 属性**(Cue List Index:点列修改;About 里查看,`Cue 2 / About`):Priority 1-10(默认 4;优先级高的 List 不管先后都占有通道,同级按 LTP 或 HTP)、Background(上面的 List 释放后,后台 List 的值回来)、Back From First(Do Nothing、Cue Out、Wrap、Restore Background;默认 Cue Out)、Go From Last(同样四项;默认 Do Nothing)、Stomp(Disabled、Off、Release:通道全被别的 List 拿走后自动关闭或释放)、Master(Proportional、Intensity Master、Manual Master)、Assert、LTP / HTP。PSD 顶部显示当前 List 的 Master 类型。Cue List Index 有 {Autoblock Clean} 软键,清除多余的 AutoBlock。

**AutoBlock**:重录一个已经移动了某个通道的 Cue 时,如果值等于沿用值,这个移动保留为 Block(Live 里白色加下划线)。

**手动主推子 / 主推子对**:Go 之前两个主推子都在 0,Go 只加载不渐变,由推子运行(PSD 里红色 "Man";A 带动上升的通道,B 带动下降的通道)。渐变进行中把两个推子都推到 0,从当前位置接管。Cue 设了 {Manual} 时间也是如此。

**推子类型和按键**(Fader Configuration,Tab 36:点 Type / Button A / Button B):Master(跟随 List 的 Master 类型)、Intensity Master、Manual Master(Go 时推子在 0,由推子运行渐变)、Effect Rate、Effect Size(这个 List 的效果)、Rate Master(List 时间的 0-200 %,50 % 为正常)、Levels Only(不播参数)。按键:Go、Stop Back、Assert、Freeze、Off、Release、Solo、Back、Disabled(默认 A 为 Go,B 为 Stop/Back)。Freeze 暂停这个 List 所有的渐变和效果;Off 把它的值淡出(List 仍在,第一个 Cue 待执行);Release 还让参数回默认;Solo 让这个 List 占有它拥有的通道。

`Go` 播放待执行的 Cue(下一个,或 Load / Link 进来的),或继续被 `Stop/Back` 暂停的渐变。渐变按通道进行:顺序 Go 只对该 Cue 的移动启动渐变,跳转(Go To Cue、Back)则对所有与当前目标不同的值启动渐变,其余渐变按各自原来的时间走完。推子上的 Cue 列表与主播放使用同样的功能。`Stop/Back` 暂停渐变,或回退一个 Cue。`Load` 键在主推子上方。输入 `Cue n` 后软键变成 Eos 的 {Attributes}:Link/Loop、Rate、Curve、AF/MF、Block、Assert。PSD:当前 Cue 金色(渐变中红色),选中的 Cue 金框,由 Follow / Hang 触发的 Cue 前有 ">",Dur 是总时长,Delay 小字显示在升时间旁,Flags 为 M B A *,另有 Link、Loop、Curve、Rate 列;Cue 不动的类别时间显示灰色。List 1 的 Cue 号不带 "1/"。

## 编组、子推子、调色板

存储对象规则同 Eos:`Record Group n`、`Record CP n`、`Record Preset n`、`Record Sub n` 不带通道时,录所有非默认的通道(Preset:这些通道的所有参数);`1 Thru 5 Record ...` 是选择性录制(录进已有的调色板或 Sub 时合并);`Record Only ...` 只录手动值并追加;覆盖已有的组或调色板要再按一次 `Enter`。`Update CP n` 更新已在里面的通道,`1 Update Group n` / `1 Update CP n` 把通道 1 加进去。`1 Delete Group n` / `1 Delete CP n` 把通道 1 移出。`Record CP Next` 用下一个空号。录完调色板后通道引用它(`CP n`)。`Group Cue 3`、`Group Sub 2`、`Group CP 5` 选中该对象里的通道。目标键连按两次(`Group Group`、`Sub Sub`、`Macro Macro`、`CP CP`……)打开它的列表。`Sub 2 Copy To Sub 9`、`Move To`。删除要再按一次 `Enter` 确认。录 Cue 时正在运行的效果会录进 Cue(PSD 的 FX 列),播放时一起启动。`Learn 5 Enter` 录制宏 5(再按 `Learn` 结束)。

| 命令 | 作用 |
| --- | --- |
| `1 Thru 5 Record Group 1 Enter` | 录制编组 |
| `Group 1 @ 70 Enter` | 设置编组电平 |
| `Record Sub 3 Enter`,或 Record 再按某个推子的 Select 按钮 | 把舞台存到子推子 |
| `Sub 3 @ 50 Enter` | 设置子推子 |
| `Record CP 1 Enter`(IP、FP、BP、Preset 同理) | 用选区录制调色板 |
| `CP 1 Enter`、`@ CP 1` | 应用调色板 |
| `Delete Group 1`、`Delete Sub 3`、`Delete CP 1` | 删除(再按一次 Enter;Setup > Record Defaults > Delete Confirm 可关闭) |
| `Delete Group 3 + Group 5`、`Delete Group 3 Thru 9`、`Delete CP 1 Thru 4`、`Delete Macro 5`、`Delete Effect 7`、`Delete Snapshot 2` | 一次删多个;`Delete Sub 5` 清除内容、参数、名字、时间和效果 |
| `Delete Chan 3 Enter Enter`,Patch 里 `Delete 3 Enter Enter` | 删除通道:取消 patch、类型和名字复位、从编组、调色板、Sub 和 Cue 里移除 |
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
| `Shift` | 下一个键的第二功能:Clear→清空整行、Undo→Redo、Next / Last→下一个 / 上一个 cue、Block→Intensity Block、Delay→Follow / Hang、Sneak→非手动、Highlight、Full→Flash |
| `Sub 8 Time 1 Time 2 Time 1 Enter` | Sub 的 Bump 时间：上升、停留、下降 |
| `Effect 1 Label`、`Macro 2 Label` | 给效果或宏起名 |
| `CP 3 Absolute Enter`、`CP 3 Locked Enter`、`CP 3 By Type Enter` | 调色板选项（切换） |
| `Group 5 About`、`CP 2 About`、`Cue 3 About` | 对象的 About：内容、选项、在哪里用到 |
| Magic Sheet 编辑：输入 `Group 5`（或 `CP 3`、`Macro 1`、`Cue 4`、`Sub 2`、`Effect 1`）再点一个格子；`Label` 再点格子放文字；`Delete` 再点格子删除 | 自己搭 Magic Sheet |
| `Tab 5`、`Tab 30`（直接打开）、`Tab 1 Enter` | 打开标签页；`Tab Enter` 移动焦点；`Escape` 关闭有焦点的标签页；`Shift Tab` 只留 Tab 1 / 2 |
| Patch：`1 At 1/400 Enter`、`1 At Next Enter`、`1 At Enter Enter`、`1 Label`、`Format` | 按 universe/地址 patch、下一个空地址、取消 patch、给通道起名、按通道 / 按地址显示 |
| `Address 5 At 5 0 Park Enter`、`1 At / 125 Park Enter`、`Park Park` | park 地址、按比例 park、打开 Park 页 |
| `1 Thru 10 At 101 Offset 4 Enter`（Patch） | 按间隔 patch |
| `Group 1 Label Label` | 清掉名字 |
| `Help` 再按一个键 | 显示这个键的作用 |
| `Tab 1 . 2 Enter` | 同一显示开第二个（Live、PSD、Magic Sheet、Effect Channels、Park） |
| Browser: Setup | System > Cue Settings(默认 up / down / focus / color / beam 时间、Mark Time、AutoMark、Preheat Time、Back 时间、Go To Cue 时间)、User > Manual Control(Level、Plus %、Minus %、Rem Dim Level、Highlight Level、Lowlight Preset、Sneak 时间)、User > Record Defaults(Record Confirm、Delete Confirm)、显示选项。Browser > Clear > Reset System:新建节目并把所有 Setup 恢复默认 |
| Patch:`1 Proportion 125 Enter`、`1 Curve 3 Enter`、`1 GM Exempt Enter`、`1 Invert Pan Enter`、`1 Invert Tilt Enter`、`1 Swap P/T Enter`、`1 LD Flags Enter` | 通道属性(软键;More SK 翻页有 LD Flags、Unpatch、Preheat、Part、Label、Offset);显示在 Attributes 列。Proportion 缩放强度(0-200 %),GM Exempt 不受 Grand Master 和 Blackout 影响,Invert / Swap 作用在 DMX 输出上 |
| Patch:`3 Unpatch Enter Enter` | 把通道的地址、类型和名字复位 |
| `Cue 9 / 1 Enter` | 显示列表 9 并选中其 cue;主播放保持原列表和原 cue(Record、Update、Delete、Label、Link 里的 `n / m` 同理) |
| 第一个 cue 上按 `Back` | 在 Back 时间内渐变到 Cue Out |
| CIA（第 2 块屏幕）：类别键、参数格、编码器 [-] [+] 或滚轮；`1 {Red} At 25 Enter` | 编码器分页和参数，跟 Eos 的 CIA 一样 |
