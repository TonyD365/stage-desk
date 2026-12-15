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
| `ranges` | Optional. `[min, max]` per parameter, the units the encoders and displays show (degrees for pan, tilt and zoom). Without it the normal 0 to 100 % range is used. |

Any other key (such as `"comment"`) is ignored. There are no per-fixture home values: every fixture starts from StageDesk's own home values.

**Slot names** (not case sensitive; spaces, `_` and `-` do not matter): `intensity` (or `dimmer`), `pan`, `tilt`, `red`, `green`, `blue`, `zoom`, `gobo`, `gobo rotation`, `prism`, `iris`, `edge`, `frost`, `strobe` (or `shutter`), and `spare` (or `none`) for a channel the fixture has but the desk does not drive; it always sends 0.

**16-bit.** Put `pan fine` (any parameter plus `fine`) on the channel that carries the low byte. The coarse and fine channels need not be next to each other. The desk then sends the value as 16 bits: coarse is the high byte, fine the low byte. A fine channel without a coarse channel of the same parameter is treated as `spare` and noted in the log.

## Where to put files

1. **Users:** `config/stagedesk/fixtures/*.json` in the game folder.
2. **Mod developers:** `data/<your namespace>/stagedesk_fixtures/*.json` inside your mod's jar (in `src/main/resources`). Nothing from StageDesk is needed to compile or run your mod. StageDesk reads the folder of every installed mod when the game starts. Data packs are not read.

Files are read once, **when the game starts**; restart to see changes.

## Order, the picker and saved shows

* The built-in lights come first, in a fixed order. Profiles follow, **sorted by maker, model and mode**, so the order does not depend on file names or mod load order. In the Patch type picker they therefore appear grouped by maker.
* A profile whose id is already taken (a built-in, or an earlier profile with the same maker, model and mode) is skipped.
* An invalid file or profile never stops the game: it is logged (`Fixture profile ... skipped: reason` in `latest.log`) and skipped. The line `Fixture library: N built in, M loaded from F profile file(s), S skipped` tells you how many.
* **Saved shows** name a channel's fixture type by its stable id, `maker|model|mode`, and also keep the old list position. Adding, removing or re-sorting profiles therefore does not change the fixtures of an existing show. Shows saved before this feature (position only) load as before. If a show uses a type that is no longer loaded, that channel becomes a **Dimmer** and the message line says which type is missing; put the file back and load the show again to get it back.
* **Multiplayer:** every client and the server must have the same profile files (the same mods and the same `config/stagedesk/fixtures`). Shows are saved and loaded by id, so a difference does not corrupt a show, but a desk and a screen with different libraries can show different types for a click in the picker. A dedicated server cannot send its library to clients; keep them identical.

## Included: Theatrical: Extra Lights

StageDesk ships `data/stagedesk/stagedesk_fixtures/theatrical_extra_lights.json`, with the channel layouts read from the Extra Lights jar:

| Profile | Channels |
| --- | --- |
| Theatrical Extra Lights Mac VIP, 7ch Standard | intensity, red, green, blue, zoom, pan, tilt |
| Theatrical Extra Lights Mac VIP, 10ch Extended | the 7 above and 3 spare (the mod registers them as extra Focus slots and does not read them) |
| Theatrical Extra Lights Profile (Gobo heads), 29ch Profile 16bit | the layout of the Profile, Pro Spot, Spot Xtreme, VL6C, Iris 700 and Mini Spot/Scan gobo fixtures |

The 29ch layout, slot by slot, and how it is mapped (**approximations are marked**):

| Slots | Extra Lights | StageDesk |
| --- | --- | --- |
| 1 | Shutter / Strobe | Strobe |
| 2, 3 | Intensity, Dimmer Fine | Intensity, 16-bit |
| 4-6 | Red, Green, Blue | Red, Green, Blue |
| 7, 8 | Gobo Wheel, Gobo Rotation | Gobo, Gobo Rot (**approximate**: the wheel is a 0-100 % value, not a named gobo list) |
| 9 | Prism | Prism |
| 10-12 | Prism Rotation, Animation Wheel, Animation Rotation | spare (**no StageDesk parameter**) |
| 13 | Frost | Frost |
| 14 | Zoom | Zoom |
| 15 | Focus (beam sharpness) | Edge (**approximate**) |
| 16-19 | Pan, Pan Fine, Tilt, Tilt Fine | Pan, Tilt, both 16-bit |
| 20 | Pan/Tilt Speed | spare |
| 21-29 | Blade 1 A to Blade 4 B, Framing Rotation | spare |

None of this has been tried with a real Extra Lights block in the game yet: the layouts come from reading the mod's code. Set the same mode on the light itself and patch it with the footprint shown in the Patch display. The Mac VIP profile uses the same ids as the library entry `Theatrical Extra Lights Mac VIP (10ch Extended)`; if the library already has that entry built in, the profile is skipped as a duplicate.
