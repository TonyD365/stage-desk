<p align="center">
  <img src="docs/images/banner.svg" alt="StageDesk: a touch DMX lighting console for Minecraft" width="820">
</p>

<p align="center">
  <a href="https://github.com/TonyD365/stage-desk/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/TonyD365/stage-desk?color=e8892b&include_prereleases"></a>
  <a href="https://github.com/TonyD365/stage-desk/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/TonyD365/stage-desk/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-62B47A">
  <img alt="Fabric" src="https://img.shields.io/badge/loader-Fabric-DBD0B4">
  <img alt="Needs Theatrical" src="https://img.shields.io/badge/needs-Theatrical-e8892b">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/github/license/TonyD365/stage-desk?color=22d3ee"></a>
</p>

<p align="center">
  <a href="https://github.com/TonyD365/stage-desk/releases/latest"><b>⬇️ Download</b></a> ·
  <a href="#features">Features</a> ·
  <a href="#install">Install</a> ·
  <a href="CHANGELOG.md">What's new</a> ·
  <a href="README.zh-CN.md">中文</a> ·
  <a href="https://github.com/TonyD365/stage-desk/issues/new/choose">Report a problem</a>
</p>

**StageDesk** puts a full-size theatre lighting console into Minecraft. Walk up to it and run
your show the way a real lighting operator does: type on the command line (`Chan 1 Thru 10 @ Full
Enter`), push faders, record cues and press **GO**. It drives the fixtures from
[Theatrical](https://modrinth.com/mod/theatrical) over DMX.

Everything is clicked directly in the world, with no menus in between: the keys, the faders, the level
wheel and the touch screens, just like the consoles in
[VenueSound](https://github.com/TonyD365/venue-sound), its sister mod for sound.

> 🚧 **Early development.** The console is being built in milestones; see the
> [changelog](CHANGELOG.md) for what works today.

## Features

<!-- This section is filled in as each milestone of the console lands. -->

- Command-line programming, channel display, cues with GO/BACK, submaster faders.
- Drives Theatrical fixtures through DMX.
- More with every milestone: see the [changelog](CHANGELOG.md).

## Install

| You need | Version |
|---|---|
| Minecraft | 1.20.1 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.15 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for 1.20.1 |
| [Theatrical](https://modrinth.com/mod/theatrical) | for 1.20.1 (Fabric) |
| [Architectury API](https://modrinth.com/mod/architectury-api) | needed by Theatrical |

Download the StageDesk jar from the [latest release](https://github.com/TonyD365/stage-desk/releases/latest)
and put it in your `mods` folder with the mods above.

## Help and feedback

- Found a bug or have an idea? [Open an issue](https://github.com/TonyD365/stage-desk/issues/new/choose).
- See [SUPPORT.md](SUPPORT.md) and [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE). StageDesk is an independent fan project and is not affiliated with any lighting
console manufacturer.
