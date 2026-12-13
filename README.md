<p align="center">
  <img src="docs/images/banner.svg" alt="Theatrical: StageDesk, a touch DMX lighting console add-on for Theatrical" width="820">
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
  <a href="https://github.com/TonyD365/theatrical-stagedesk/releases/latest"><b>⬇️ Download</b></a> ·
  <a href="https://tonyd365.github.io/theatrical-stagedesk/">Website</a> ·
  <a href="#features">Features</a> ·
  <a href="#install">Install</a> ·
  <a href="CHANGELOG.md">What's new</a> ·
  <a href="README.zh-CN.md">中文</a> ·
  <a href="https://github.com/TonyD365/theatrical-stagedesk/issues/new/choose">Report a problem</a>
</p>

**StageDesk** puts a full-size theatre lighting console into Minecraft. Walk up to it and run
your show the way a real lighting operator does: type on the command line (`Chan 1 Thru 10 @ Full
Enter`), push faders, record cues and press **GO**. It drives the fixtures from
[Theatrical](https://modrinth.com/mod/theatrical) over DMX.

Everything is clicked directly in the world, with no menus in between: the keys, the faders, the level
wheel and the touch screens, just like the consoles in
[VenueSound](https://github.com/TonyD365/venue-sound), its sister mod for sound.

> ✅ **1.0.0 is out.** Every display and control works; see the [changelog](CHANGELOG.md).

## For Eos programmers

The desk works like an ETC Eos console: the same command line syntax, keys, softkeys, displays and
tab numbers. A professional Eos programmer can sit down and run a show on it straight away, with no
training. (StageDesk is a fan-made mod and is not affiliated with or endorsed by ETC.)

## Two desks

| | |
| --- | --- |
| **SD-1** (6 blocks wide) | The compact desk: 40 faders in two rows, two monitors on stands. |
| **SD-X** (8 blocks wide) | The flagship desk: one wide display panel, 40 target keys, ten motorised faders with lit scroll wheels, an encoder screen with six encoders. See the [SD-X guide](docs/guide/sdx.md). |

Both run the same software, and a show saved on one loads on the other.

![The StageDesk SD-X](docs/images/sdx.png)

## Features

![The StageDesk SD-1](docs/images/sd1.png)

**The desk.** A 6×2-block lighting console with two monitors on stands behind it, modelled on a
full-size two-monitor desk (no brand names). Right-click any key, fader or screen; the mouse wheel
turns faders, encoders and the level wheel; a readout under the crosshair names the control and its
value; hold the middle mouse button to zoom in on the desk. Clicks work up to 8 blocks away in any
game mode, but never through walls.

- **Faders:** 40 faders in two rows, each with a select and a bump button. The five-position fader
  selection wheel switches them between channels 1-40, 41-80, 81-120 and fader pages 1-40, 41-80.
- **Playback:** the master fader pair (a split crossfader: take a handle down and back up to fade by
  hand), Go and Stop/Back.
- **Keypad:** laid out key for key like the reference facepanel.
- **Other controls:** the level wheel, and a DMX network dropdown on the palm rest.

**Output.** The desk drives 512 channels on one universe of a Theatrical DMX network (only networks
you may send on are offered), from the server, even with nobody online. Patch Theatrical fixtures by
hand or with **Auto Patch**. Several DMX channels can be one light:
- Theatrical's own lights: LED Fresnel, LED Panel, Moving Light, Moving Wash.
- Generic types: RGB 3ch, Dimmer + RGB, Moving Head and others.

Lights without a dimmer channel get virtual intensity.

**Programming** (type on the keypad, the monitor's Virtual Keyboard, or tap the screens):

| Command | Does |
| --- | --- |
| `1 Thru 10 @ Full Enter`, `@ 0 Thru 100` | levels; fan across the selection |
| `Group 1 @ 70`, `Chan 1 Record Group 1` | groups |
| `Record Cue 5 Time 3 / 5`, `Update [Trace] [Q Only]` | record (tracking or cue only) |
| `Cue 5 Delay 2`, `Follow 4`, `Hang 4`, `Part 1 Time 8` | cue timing |
| `Cue 5 Color Palette Time 6` | colour time |
| `Cue 5 Mark`, `Block`, `Assert`, `Path 1`, `Label` | cue options |
| `Cue 2 / 5 Enter`, `Cue Out` | cue lists; go to cue |
| `Record CP 1`, `@ CP 1`, `Record Preset 2` | intensity / focus / colour / beam palettes and presets |
| `Record Sub 3`, or Record then a fader's select button | store the stage on a fader |
| `Effect 3`, `Effect 3 Out` | step, absolute and relative effects |
| `Query Full`, `Recall From Cue 5`, `Copy To`, `Move To`, `Delete` | editing |
| Sneak, Park, Capture, Rem Dim, Highlight, Lowlight, Undo, Shift | manual control |
| `Learn Macro 5` ... Learn, `Macro 5` | macros |
| Blind, Format, Live, `Tab 27` | displays |

**Displays.** Each monitor has tabs and a Displays browser with every display by tab number:
- Live table with an orange-outlined selection, tap or drag to select channels.
- PSD, Patch, Cues, Groups, Submasters, Faders, Fader Config.
- Palettes and Presets, Effects and Effect Status.
- Color Picker (CIE chart, gel libraries).
- Curves, Layout Sheet, 3D View, Pixel Maps, Direct Selects, Park, Macros, Snapshots.
- Show Control (cues fired by the time of day), ML Controls with encoders.
- Output Viewer, Command History, Diagnostics, Manual, Virtual Keyboard.
- File: shows saved in the world.

![Monitor](docs/images/sd1-monitor.png)

See the [changelog](CHANGELOG.md) for the full list.

## Install

StageDesk runs on **Fabric** and on **Forge** (Minecraft 1.20.1).

| You need | Fabric | Forge |
|---|---|---|
| Minecraft | 1.20.1 | 1.20.1 |
| Loader | [Fabric Loader](https://fabricmc.net/use/) 0.15 or newer | [Forge](https://files.minecraftforge.net/) 47 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for 1.20.1 | not needed |
| [Theatrical](https://modrinth.com/mod/theatrical) | for 1.20.1 (Fabric) | for 1.20.1 (Forge) |
| [Architectury API](https://modrinth.com/mod/architectury-api) | for 1.20.1 (Fabric) | for 1.20.1 (Forge) |

Download the StageDesk jar for your loader from the [latest release](https://github.com/TonyD365/theatrical-stagedesk/releases/latest)
(`theatrical-stagedesk-<version>+mc1.20.1.jar` for Fabric, `theatrical-stagedesk-forge-<version>+mc1.20.1.jar` for Forge)
and put it in your `mods` folder with the mods above.

## Help and feedback

- Found a bug or have an idea? [Open an issue](https://github.com/TonyD365/theatrical-stagedesk/issues/new/choose).
- See [SUPPORT.md](SUPPORT.md) and [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE). StageDesk is an independent fan project and is not affiliated with any lighting
console manufacturer.
