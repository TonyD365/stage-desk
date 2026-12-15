# Theatrical: StageDesk wiki

Theatrical: StageDesk, an add-on for Theatrical, adds a full-size touch DMX lighting console to Minecraft 1.19.2 and 1.20.1
(Fabric and Forge): the compact **SD-1** and the larger **SD-X**. It replicates **ETC Eos**: the command line, keys, softkeys and
displays work the same way, so if you already program an Eos console you can use the desk straight away. (Fan-made,
not affiliated with ETC.) It drives [Theatrical](https://modrinth.com/mod/theatrical) fixtures over DMX.

![The SD-1](../images/sd1.png)

## Start here

| If you want to... | Read |
| --- | --- |
| Install the mod, place a desk, patch a light | [Getting started](getting-started.md) |
| Build a show from nothing and run it | [Example show](example-show.md) |
| Learn the keys, faders and the level wheel | [The desk surface](desk.md) |
| Know what each display shows and how to use it | [The displays](displays.md) |
| Look up a command | [Command line](commands.md) |
| Run the large console | [The SD-X](sdx.md) |
| Use the desk in a web browser | [Fixture profiles](fixture-profiles.md) | Add your own lights to the library with JSON files; how a mod ships them |
| [Web mirror](web.md) |
| Fix a problem | [FAQ and troubleshooting](faq.md) |

## Pages

| Page | What it covers |
| --- | --- |
| [Getting started](getting-started.md) | Install, place the desk, pick a network, patch |
| [The desk surface](desk.md) | Faders, playback, every keypad key, level wheel, network dropdown |
| [The displays](displays.md) | Every display on the two monitors, the Browser, Home and Quick Access |
| [The SD-X (large desk)](sdx.md) | Fader wing, target keys, encoders, keypad touchscreen |
| [Web mirror](web.md) | Both monitors and the keys in a web browser, in separate windows if you like |
| [Command line](commands.md) | Syntax reference with examples |
| [Example show](example-show.md) | A worked show from an empty desk to GO |
| [FAQ and troubleshooting](faq.md) | Common problems |

## A tour in four pictures

| | |
| --- | --- |
| ![Live Summary](../images/wiki/doc-cl-live.jpg) | **Live.** Tiles for every channel, with levels coloured as on Eos. Select channels, set levels, watch what is on stage. [Channels](displays.md#channels--live-table-tab-1) |
| ![ML Controls](../images/wiki/doc-ml-spot.jpg) | **Move lights.** Pan/Tilt, color picker, gobos and every beam parameter, with the encoders. [ML Controls](displays.md#ml-controls-tab-5) |
| ![Magic Sheet](../images/wiki/doc-magic-sheet.jpg) | **Magic Sheet.** Lay the rig out as a stage plan and tap lights, groups and palettes. [Magic Sheets](displays.md#magic-sheets-tab-3-and-magic-sheet-list-tab-14) |
| ![Home](../images/wiki/doc-home-workspaces.jpg) | **Your layout.** Workspaces, monitor snapshots and the Quick Access pop-ups. [Home](displays.md#home) |

## Differences from Eos

Only two:

- You can type on the command line with your computer keyboard; a word it does not know shows `Do you mean ...?`.
- The At key is shown as `@` on the command line.

## Quick facts

512 channels on one universe at a time (universes 1-64 per show), 80 submasters on 40 physical faders in two pages,
several cue lists with tracking, five palette kinds (intensity, focus, color, beam and presets), effects, macros,
snapshots, Magic Sheets and show files kept in a world-wide archive. Moving lights can follow players
([Focus Points](displays.md#focus-points-tab-43-and-trackables-tab-44)).
