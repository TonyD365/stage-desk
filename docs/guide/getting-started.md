# Getting started

## Install

| You need | Version |
| --- | --- |
| Minecraft | 1.20.1 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.15 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for 1.20.1 |
| [Theatrical](https://modrinth.com/mod/theatrical) | for 1.20.1 (Fabric) |
| [Architectury API](https://modrinth.com/mod/architectury-api) | needed by Theatrical |

Put all of them and the StageDesk jar from the
[latest release](https://github.com/TonyD365/theatrical-stagedesk/releases/latest) in your `mods` folder.

## Get and place the desk

There are two desks, both in the **Theatrical: StageDesk** creative tab: **StageDesk SD-1 Lighting Console**
(`/give @s stagedesk:sd1`) and the larger **StageDesk SD-X Lighting Console** (`/give @s stagedesk:sdx`).
They have no crafting recipe. Both run the same software; the SD-X's surface is described in
[The SD-X](sdx.md).

Place it on the floor. The block you place is the front-left corner. The desk grows 6 blocks to
the right and 2 deep, and its two monitors stand on a third row behind it, so leave a 6×3
footprint and two blocks of headroom clear. The SD-X grows 8 blocks to the right, so it needs an
8×3 footprint and three blocks of headroom. Breaking any part removes the whole desk.

## Working the desk

- **Right-click** any key, fader, button or screen. Holding right-click repeats, which is handy for
  the `+%`/`-%` keys.
- **Mouse wheel** over a fader, encoder or the level wheel turns it.
- A **readout under the crosshair** names the control and its value, for example `Fader 3: 75%`.
- **Hold the middle mouse button** on the desk or a monitor to zoom in. Release it to zoom back out.
- Clicks work from up to 8 blocks away, in any game mode, but never through walls.

## Pick a network

Click the **DMX network dropdown** at the bottom right of the palm rest. It lists the Theatrical
networks you may send on (public ones, and ones where you have the send role). Pick one. The desk
then outputs its universe there from the server, even when nobody is online.

**Univ+** and **Univ−** (softkeys, page 1) choose which universe of that network the desk drives.

## Patch

Open the **Patch** display (the `Patch` key or `Tab 12`). Then patch in either way:

- **Auto Patch** (button on the Patch display): every Theatrical fixture on the output universe is
  patched to a channel with the matching type, and channels inside a fixture's footprint are
  unpatched.
- **By hand:** with Patch showing, the command line is in patch mode. Type
  `1 @ 101 Enter` to put channel 1 at DMX address 101, or `1 @ Out Enter` to unpatch it. Tap the
  **Type** column to change a channel's fixture type.

Fixture types:

| Type | DMX slots |
| --- | --- |
| Dimmer | intensity |
| LED Fresnel, LED Panel (Theatrical) | intensity, R, G, B |
| Moving Light, Moving Wash (Theatrical) | intensity, R, G, B, focus, pan, tilt |
| Spot 8ch | intensity, pan, tilt, R, G, B, gobo, focus |
| RGB 3ch | R, G, B (virtual intensity) |
| Dimmer + RGB 4ch, RGB + Dimmer 4ch | intensity and R, G, B |
| Moving Head 5ch | intensity, pan, tilt, focus, gobo |

Lights without an intensity slot get virtual intensity: their colour is scaled by the level.

Now try `1 Thru 10 @ Full Enter`, then the [example show](example-show.md).
