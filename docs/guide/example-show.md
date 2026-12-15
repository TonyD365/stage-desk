# Example show

A short four-cue show for a stage with ten Theatrical LED Fresnels and two moving lights. You will hang and patch the
rig, record groups and palettes, build the cues, and run them with **Go**. Each step gives the keys to press.

![The Live display with levels set](../images/wiki/doc-cl-live.jpg)

## 1. Rig and desk

1. Hang and address the Theatrical fixtures on one DMX network: the ten Fresnels at addresses 1-10, the two moving lights after them.
2. Place the desk and choose the network in the palm-rest dropdown ([Getting started](getting-started.md#4-pick-a-network)).

## 2. Patch

1. Press `Address Patch`.
2. `1` `Thru` `1` `0` `@` `1` `Enter` patches channels 1-10 at address 1 onward. Tap the Type column to set LED Fresnel. Patch channels 11-12 the same way as Moving Light.
3. Press `Live`.

## 3. Groups

| Keys | Records |
| --- | --- |
| `1` `Thru` `1` `0` `Record` `Group` `1` `Enter` | Group 1, the front wash |
| `1` `1` `Thru` `1` `2` `Record` `Group` `2` `Enter` | Group 2, the movers |

## 4. Two color palettes

1. `Group` `1` `Enter` to select the wash.
2. Open the Color Picker (`Tab` `2` `7` `Enter`) and tap a warm amber, then `Record` `CP` `1` `Enter`.
3. Tap a deep blue, then `Record` `CP` `2` `Enter`.

## 5. Cues

| Cue | Keys |
| --- | --- |
| 1, preset look | `Group` `1` `@` `3` `0` `Enter`, `@` `CP` `2` `Enter`, then `Record` `Cue` `1` `Time` `5` `Enter` |
| 2, the scene | `Group` `1` `@` `Full` `Enter`, `@` `CP` `1` `Enter`, `Group` `2` `@` `8` `0` `Enter`, aim the movers with ML Controls (`Tab` `5`), then `Record` `Cue` `2` `Time` `3` `Enter` |
| 3, the movers wave | `Group` `2` `Effect` `2` `Enter` (a pan/tilt circle), `Group` `1` `@` `5` `0` `Enter`, then `Record` `Cue` `3` `Time` `2` `Follow` `1` `0` `Enter` |
| 4, fade to black | `Group` `1` `@` `Out` `Enter`, `Effect` `2` `Out` `Enter`, then `Record` `Cue` `4` `Time` `8` `Enter` |

## 6. Run it

1. `Sneak` `Enter` releases what is still manual, and `Go` `To` `Cue` `Out` `Enter` clears the stage.
2. Press **Go** to play cue 1, again for cue 2, and so on. **Stop/Back** goes back. To fade a cue by hand, take the master pair down and up ([The desk surface](desk.md#centre-column)).
3. Watch the **PSD** on monitor 2 for the running times ([PSD](displays.md#psd-tab-2)).

![The PSD in Split format](../images/wiki/doc-psd-split.jpg)

## 7. Save

Press `Displays`, open `File` in the Browser and tap `Save` (a new show asks for a name). See
[Browser](displays.md#browser-the-cia) for Open, Merge and the parts you can pick.

## Rehearse and fix

`Blind` lets you fix the next cue without anyone in the audience seeing it ([Blind](displays.md#channels--live-table-tab-1)).
`Update` puts changes into the current cue, and `Update` `Q Only` keeps them out of the cues after it.
Command syntax is on [Command line](commands.md).
