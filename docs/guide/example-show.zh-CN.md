# 示例演出

一个三 cue 的小演出,舞台上有十盏 Theatrical LED Fresnel 位于 Universe 0,另有两盏
Moving Light 的地址排在它们之后。

1. **挂灯。** 在同一个 DMX 网络上挂好 Theatrical 灯具并设置地址。
2. **放置控台,并在掌托的下拉菜单中选择网络。**
3. **补丁。** 按 `Patch`,手动补丁灯具(`1 Thru 10 @ 1 Enter`)。
   然后按 `Live`。
4. **编组。** `1 Thru 10 Record Group 1 Enter`(前区面光),`11 Thru 12 Record Group 2 Enter`
   (摇头灯)。
5. **颜色调色板。** `Group 1 Enter`,打开 Color Picker(`Tab 27 Enter`),点选一个暖
   琥珀色,然后 `Record CP 1 Enter`。再点选一个深蓝色,`Record CP 2 Enter`。
6. **Cue 1,预设氛围。** `Group 1 @ 30 Enter`,`@ CP 2 Enter`,然后
   `Record Cue 1 Time 5 Enter`。
7. **Cue 2,场景。** `Group 1 @ Full Enter`,`@ CP 1 Enter`,`Group 2 @ 80 Enter`,然后用
   ML Controls 的编码器给它们定位。`Record Cue 2 Time 3 Enter`。
8. **Cue 3,摇头灯的波浪。** `Group 2 Effect 2 Enter`(pan/tilt 圆形),`Group 1 @ 50 Enter`,
   `Record Cue 3 Time 2 Follow 10 Enter`,然后先执行
   `Group 1 @ Out Enter` 和 `Effect 2 Out Enter`,再 `Record Cue 4 Time 8 Enter`,
   做出十秒后淡出到黑场的效果。
9. **清空并排练。** `Release`(或在空行上按 Clear),`Cue Out Enter`。按 **GO**
   逐个推进。Stop/Back 回退。要手动淡入一个 cue,把 master 推子对推下去再推上来。
10. **保存。** 打开 Browser(`Displays` > `Browser`,File),把演出保存到一个槽位。

运行时用 PSD(2 号显示器)检查时间。`Blind` 能让你在观众毫无察觉的情况下修正下一个 cue。
