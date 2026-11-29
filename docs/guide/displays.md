# The displays

![A monitor](../images/sd1-monitor.png)

The desk has two touch monitors. Tap them with right-click, and scroll lists with the mouse wheel.
Monitor 2 has the command line and the softkey row along its bottom.

## Tab bar and Displays browser

Each monitor keeps up to **6 open tabs**. When you open a seventh, the oldest one closes. Tap a tab
to bring it forward, or tap its × to close it. The **+** at the end of the tab bar (or the
`Displays` key) opens the **Displays browser**, which lists every display by tab number. Tap one
to open it on that monitor. `Tab n Enter` opens display *n* on monitor 1.

At first, monitor 1 shows the Live Table and monitor 2 shows the PSD.

| Tab | Display | Tab | Display |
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

## Live / Channels (Tab 1)

This is a tile for each channel, showing its level and parameters. The selection has an orange
outline. Tap a tile to select that channel, or to add it to a command you are typing. Drag across
tiles to select a range.
`Format` switches between the tile table and a spreadsheet. **Blind** opens this display on the
next cue, without changing the stage. Edits in Blind change that cue, and `Live` returns to the
stage.

## PSD (Tab 2) and softkeys

The Playback Status Display shows the cue list on the master playback: each cue's number,
label, times (up/down, delay, follow, hang) and flags (Mark, Block, Assert, Part). The current
cue is marked, and the list keeps it in view. Tap a cue to put `Cue n` on the command line. The six
softkeys under monitor 2's command line follow the `S1`-`S6` keys; `More SK` pages through them.

## Patch (Tab 12)

While Patch is showing, the command line patches: `1 @ 101 Enter` sets an address (1-512), and
`@ Out` unpatches. The **Auto Patch** button patches every Theatrical fixture on the universe. Tap
the **Type** column to cycle the fixture type. See [Getting started](getting-started.md#patch).

## Cues (Tab 16)

Every cue of every list, with its times and options. Tap a row to put it on the command line.

## Groups (Tab 17), Submasters (Tab 15)

These show groups with their channels in order, and the 80 submasters with their level, mode
(additive/inhibitive) and contents. Tap a row to put it on the command line, for example
`Group 3`.

## Palettes (Tabs 22-25) and Presets (Tab 26)

Intensity, focus, colour and beam palettes store only their own parameters. Presets store
everything. Recalled values keep a reference to the palette, so changing the palette later changes
every cue that uses it.

## Effects (Tab 13), Effect Status (Tab 6), Effect Channels (Tab 8)

Effects lists the effect library and lets you edit each effect:

- **Type:** *Step* (channels take turns at full), *Absolute* (a parameter steps through set values)
  or *Relative* (a wave added to the channels' own values, spread across them).
- **Pattern:** Sine, Ramp, Square or Circle.
- **Parameter:** Intensity, Pan, Tilt, Red, Green, Blue, Focus, Gobo, or Color (steps R/G/B
  together).
- **Size, cycle and steps.**

Effects 1-6 come preset: 1 a sine intensity wave, 2 a pan/tilt circle, 3 a step chase,
4 a colour step, 5 a ramp, 6 a fast square strobe. Effect Status shows what is running and on
which channels. `Stop FX` stops them all.

## Color Picker (Tab 27)

A CIE chart: tap to set the selected channels' colour. It has gel libraries, sorting by hue or by
similarity, a gamut outline, a brightness control, and a view of the show's own colour palettes.

## Curves (Tab 21)

Pick a dimmer curve for each channel: Linear, Square, Inverse Square, Preheat 10 %, Slow Top,
Switch at 50 %, or User (a five-point curve).

## Layout Sheet (Tab 3), 3D View (Tab 38), Pixel Maps (Tabs 9-10)

These show the rig laid out on a page and in 3D, using the positions of the Theatrical fixtures on
the output universe relative to the desk. Pixel Maps lay channels out on a grid.

## Park (Tab 20)

Shows parked channels. `1 Park Enter` parks channel 1 at its current output, `1 @ 50 Park Enter`
parks it at 50, and the same command again unparks it.

## Macros (Tab 18), Snapshots (Tab 19)

Macros lists the recorded key sequences. Snapshots store both monitors' tabs, so you can get a
screen layout back with one tap.

## File: Save / Load Show (Tab 42)

Saves the whole desk show into a numbered slot kept in the **world save**, or loads one back. Use
it to move a show between desks.

## Fader Config (Tab 36), Faders (Tab 28), Fader List (Tab 35)

Faders shows two banks of twenty strips with their levels. Fader Config sets each submaster's mode
(additive or inhibitive) and its bump button (flash, solo or off).

## Direct Selects (Tab 4), Custom Direct Selects (Tab 39)

These are three banks of buttons. Each bank shows Groups, Color Palettes, Presets, or another
palette kind; tap a bank's title to change what it shows. Tap a button to select a group or apply
a palette.

## ML Controls (Tab 5), Encoder Maps (Tab 40)

Encoders for the selected moving lights, on four pages (Intensity, Focus = pan/tilt,
Color = R/G/B, Beam = focus/gobo). There are also buttons for Home, Center, Open White and Flip.
Scroll an encoder to move it.

## Show Control (Tab 11)

Fires cues at a time of the Minecraft day (a real-time clock trigger per cue).

## Output Viewer (Tab 37), Channels In Use (Tab 32), Command History (Tab 30), Diagnostics (Tab 99)

These show the raw DMX values being sent, the channels with any level, the last 40 command lines,
and the desk's state.

## Virtual Keyboard (Tab 7)

This is an on-screen keypad with Record, Cue, Group, Sub, Time, Delete, Copy, Move, Chan, @, Thru,
+, −, Full, Out, Sneak, the digits, `+%`/`-%`, Last/Next, Backspace, Undo, Highlight, Lowlight,
Release, Patch, Univ±, Escape, Go, Back, Blackout, GM±, Follow, Hang and Stop FX. Use it from the
monitor side of the desk.
