# Fixture profiles

The fixture library (the list you pick from when you tap a channel's **Type** in Patch) is not fixed. Besides the lights that come with StageDesk you can add your own by dropping a small JSON file into a folder, and a light mod can ship its own files with no code dependency on StageDesk. This is the same idea as loading a fixture profile into the library on Eos.

## The format

A file holds one profile (an object), a list of profiles, or `{"profiles": [ ... ]}`. One profile is one *mode* of one fixture.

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

| Key | Meaning |
| --- | --- |
| `maker`, `model` | Required. Shown in the picker, and part of the stable id. May not contain `\|`. |
| `mode` | Optional (for example `8ch`). Part of the stable id. |
| `fixtureId` | Optional. The id of the Theatrical block this profile belongs to. It is kept for information; it is not used to patch anything yet. |
| `slots` | Required. The DMX channels in order, 1 to 512 of them. Each is the StageDesk parameter that channel carries. |
| `aliases` | Optional. Older ids (`maker\|model\|mode`) of this profile, for shows saved before it was renamed. |
| `gobos` | Optional. The positions of the gobo wheel, with pictures: see below. |
| `ranges` | Optional. `[min, max]` per parameter, the units the encoders and displays show (degrees for pan, tilt and zoom). Without it the normal 0 to 100 % range is used. |

Any other key (such as `"comment"`) is ignored. There are no per-fixture home values: every fixture starts from StageDesk's own home values.

**Slot names** (not case sensitive; spaces, `_` and `-` do not matter): `intensity` (or `dimmer`), `pan`, `tilt`, `red`, `green`, `blue`, `zoom`, `gobo`, `gobo rotation`, `prism`, `iris`, `edge`, `frost`, `strobe` (or `shutter`; sends 0 for open, rising with speed), `shutter strobe` (a shutter that is closed at 0: sends 255 for open and 1-254 for a strobe of 1 to 10 Hz, as Theatrical: Extra Lights reads it), `prism rotation`, `animation`, `animation rotation`, `framing rotation`, `shutter a thrust` and `shutter a angle` (and `b`, `c`, `d`), `shutter 1a`, `shutter 1b` to `shutter 4a`, `shutter 4b` (for fixtures with two insertions per blade, blades clockwise from the top, `a` the counterclockwise corner: both get Thrust, plus and minus Angle), and `spare` (or `none`) for a channel the fixture has but the desk does not drive; it always sends 0.

**16-bit.** Put `pan fine` (any parameter plus `fine`) on the channel that carries the low byte. The coarse and fine channels need not be next to each other. The desk then sends the value as 16 bits: coarse is the high byte, fine the low byte. A fine channel without a coarse channel of the same parameter is treated as `spare` and noted in the log.

## Gobo pictures

A profile with a `gobo` slot can list what each position of the wheel is:

```json
"gobos": [
  { "name": "Open",  "range": [0, 20] },
  { "name": "Stars", "range": [21, 60], "image": "acme:stars" },
  { "name": "Ring",  "value": 200,      "image": "ring" }
]
```

`range` is the DMX values (0 to 255, low first) that select the entry; `value` is a single value (the desk moves in whole percents, 2.55 DMX apart, so StageDesk allows 1 either side). `image` is a picture id `namespace:name` (a bare name is in the `stagedesk` namespace): the PNG `assets/<namespace>/textures/stagedesk/gobos/<name>.png` of a pack or mod. Draw the pattern **light on a dark or transparent background**; any size, it is reduced to a **16 x 16 black-and-white bitmap** (a cell is lit when it is mostly bright and not transparent). The bitmap is drawn as flat squares, so it looks the same on the 3D monitor and in the web mirror. Entries without a picture show only their name.

Where the entries show up: on **ML Controls, the Image tool** (Gobo Select) the entries of the selected fixture appear as pictures with their names, four across and two rows high, with a scroll bar on the right when there are more (tap its top half to scroll up, bottom half to scroll down); tapping one sets the gobo to a value inside its range. Everywhere the gobo value is shown as text (the ML strip, tables) it shows the **name** of the entry instead of a number. Long names are cut to fit the picture (the full name is in the message line when you pick it). Only the gobo wheel has entries; there are none yet for animation or colour wheels. Without `gobos` the Image tool is the old row of eight generic patterns.

## Where to put files

StageDesk reads the same layout everywhere, the layout of a normal Minecraft **resource pack**:

```
my-lights/
  pack.mcmeta
  assets/<namespace>/stagedesk/fixtures/*.json
  assets/<namespace>/textures/stagedesk/gobos/*.png
```

1. **config/stagedesk/packs/** (zips or folders in that layout). Read by the **server and the client**, also on a dedicated server. Use this for a pack that must work in multiplayer.
2. **The client's resource packs** (the Resource Packs screen). Read again whenever resources reload (**F3+T**, or changing the pack list), so you can edit a profile and see it at once; every channel keeps its fixture, because shows use the stable id. A dedicated server has no resource packs, so it cannot read these.
3. **A mod's jar:** `assets/<namespace>/stagedesk/fixtures/*.json` and `.../textures/stagedesk/gobos/*.png` inside the jar (or the older `data/<namespace>/stagedesk_fixtures/*.json`). No code dependency on StageDesk is needed. Read by server and client when the game starts.
4. **config/stagedesk/fixtures/*.json:** loose files for a quick edit, read at start.

Data packs are not read. Files in (1), (3) and (4) are read when the game starts; the client also reads (1) to (4) again on every resource reload.

**The server must have the same pack.** The desk engine runs on the server and needs the same slots as the players' screens. Put the same pack zip in `config/stagedesk/packs/` on the server and on every player (or install the same mods). If a type exists on one side only, the other side falls back to a Dimmer for it and the message line says which type is missing; the show still remembers the type and gets it back when the profile is there again.

**Making a pack zip.** Ready packs are in the repository folder `fixture-packs/`. Each folder is a pack, and `python3 fixture-packs/build.py` zips them next to the folders (reproducibly, `pack.mcmeta` at the zip root); the zips are committed and CI checks they match. A resource pack needs a `pack.mcmeta` with `"pack_format": 15` (Minecraft 1.20.1) to appear in the Resource Packs screen; a zip in `config/stagedesk/packs/` does not need one.

**Download: Theatrical: Extra Lights pack.** The zip is committed in the repository: <https://github.com/TonyD365/theatrical-stagedesk/raw/main/fixture-packs/theatrical-extra-lights.zip> (also on the website next to the Handbook: <https://tonyd365.github.io/theatrical-stagedesk/fixture-packs/theatrical-extra-lights.zip>). The folder `fixture-packs/theatrical-extra-lights` is its source. It holds the gobo heads of Extra Lights (Profile 3, Pro Spot, Spot Xtreme, VL6C, Iris 700, Mini Spot, Mini Scan) with each light's real wheel and the mod's own gobo pictures. To install: put the zip in `config/stagedesk/packs/` on the **server** and on **every player**, and also in the player's Resource Packs list, then F3+T. Copy the folder to start a pack of your own.

**Credit.** The gobo pictures are the gobo textures of Theatrical: Extra Lights by dumann089, Rushmead and J8-Diablo (MIT licence); see the `NOTICE` file in the pack.

## Order, the picker and saved shows

* The built-in lights come first, in a fixed order. Profiles follow, **sorted by maker, model and mode**, so the order does not depend on file names or mod load order. In the Patch type picker they therefore appear grouped by maker.
* A profile whose id is already taken (a built-in, or an earlier profile with the same maker, model and mode) is skipped.
* An invalid file or profile never stops the game: it is logged (`Fixture profile ... skipped: reason` in `latest.log`) and skipped. The line `Fixture library: N built in, M loaded from F profile file(s), S skipped` tells you how many.
* **Saved shows** name a channel's fixture type by its stable id, `maker|model|mode`, and also keep the old list position. Adding, removing or re-sorting profiles therefore does not change the fixtures of an existing show. Shows saved before this feature (position only) load as before. If a show uses a type that is no longer loaded, that channel becomes a **Dimmer** and the message line says which type is missing; put the file back and load the show again to get it back.
* **Multiplayer:** see "The server must have the same pack" above. A dedicated server cannot send its library to clients; keep them identical.

## Included: Theatrical: Extra Lights

**Pick the mode that is set on the light block.** Every Extra Lights light has modes, and the channel order is different in each. The profiles carry the mod's own mode names (for example `10-Channel Mode`, `19ch - Framing Shutters`, `29ch - Profile 16bit`), so choose the profile whose mode matches the mode shown on the light, and patch it with the footprint Patch shows. A light left in its default mode is usually the first mode of the list (the 10-channel one for the gobo heads).

StageDesk itself ships only the Mac VIP (`assets/stagedesk/stagedesk/fixtures/theatrical_extra_lights.json`). The **pack** (see above) has a profile for every light of the mod that is a lamp, each in every mode, with the order read straight from the mod's jar:

2x2 Blinder, Atomic Tilt, Beam 7r, Big Panel 3x2, Big Panel 3x3, Big Scroller, Blinder 4x2, Blinder1X1, Followspot, Horizontal Scroller, Invisible Light (25 blocks), Iris 700 Spot (Gobos), LED Facade, LED Panel 2, LED Par, Led Fountain, Mac Vip, Mini RGB Bar, Mini Scan Gobos, Mini Spot Gobos, Mini Wash, Moving 500, Moving Bar, Moving Beam, Moving Jet (Adjustable), Moving Mini Bar, Moving Panel Par64 (DWT), Moving Scan, Moving Scan (Gobos), Moving VL2, Moving VL2 (Gobos), Moving VL6, Pro Spot LX (Gobos), Profile 3 Spot (Gobos), RGB Bar, Robit Spot, Searchlight, Sharplus, Source Four, Strobe, Truss 3x3 Lights, VL 6000, VL6C Spot (Gobos), Vertical RGB Bar, Vertical Scroller, Verve Spot, Wash FX648, Wash Led, Xtreme Spot (Gobos).

Not in the pack (not lamps, or one-channel dimmers that the built-in Dimmer already fits): pyro and fireworks, flame, confetti, water jets, the laser and the organ pipes, the spinner and all single-channel lights; and the Atomic Strobe 34-channel mode, whose layout the mod builds in a loop that could not be read.

The three modes of the nine gobo and beam heads (Profile 3, Pro Spot, Xtreme Spot, VL6C, Iris 700, Mini Spot, Mini Scan, Moving Scan, Moving VL2), by 1-based address:

| Mode | Layout |
| --- | --- |
| 10-Channel Mode | 1 intensity, 2 red, 3 green, 4 blue, 5 zoom, 6 pan, 7 tilt, 8-10 spare |
| 19ch - Framing Shutters | the 10 above, 11-18 framing blades `shutter 1a` to `shutter 4b`, 19 framing rotation |
| 29ch - Profile 16bit | the table below |

The 29ch layout, slot by slot, and how it is mapped (**approximations are marked**):

| Slots | Extra Lights | StageDesk |
| --- | --- | --- |
| 1 | Shutter / Strobe (0 closed, 255 open) | Strobe (`shutter strobe`) |
| 2, 3 | Intensity, Dimmer Fine | Intensity, 16-bit |
| 4-6 | Red, Green, Blue | Red, Green, Blue |
| 7, 8 | Gobo Wheel, Gobo Rotation | Gobo (with the named positions and pictures), Gobo Rot |
| 9 | Prism | Prism |
| 10-12 | Prism Rotation, Animation Wheel, Animation Rotation | Prism Rot, Animation, Anim Rot |
| 13 | Frost | Frost |
| 14 | Zoom | Zoom |
| 15 | Focus (beam sharpness) | Edge (**approximate**) |
| 16-19 | Pan, Pan Fine, Tilt, Tilt Fine | Pan, Tilt, both 16-bit |
| 20 | Pan/Tilt Speed | spare |
| 21-29 | Blade 1 A to Blade 4 B, Framing Rotation | Thrust and Angle A to D, Frame Rot |

In all other modes the mod's Focus slot is the beam size, so it is **Zoom**; extra Focus slots the mod does not read are spare. In the pack, a light's gobo wheel (29ch mode only) is read from the mod's code: the mod selects position round(DMX / 255 x (positions - 1)), so each entry owns a DMX range. Entries are named after the texture ("Gobo 15"; the mod has no names for them), and the picture is that texture, reduced to 16 x 16 black and white on the desk, so it shows the pattern's shape, not its detail.

Profiles from StageDesk 2.1.0 (modes named `7ch Standard`, `10ch Extended`, `29ch Profile 16bit`) were renamed to the mod's mode names; the old ids are kept as `aliases`, so shows saved with them still find their fixture.

None of this has been tried with a real Extra Lights block in the game yet: the layouts come from reading the mod's code.
