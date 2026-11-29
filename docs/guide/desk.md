# The desk surface

![The SD-1](../images/sd1.png)

From left to right: four groups of faders, the centre playback column, the keypad, and the level
wheel. The network dropdown sits on the palm rest.

## Faders

There are **40 faders** in two rows: 1-20 on the back row and 21-40 on the front, in groups of five.
Under each fader's track are two buttons:

- **Select:** selects the submaster's channels and puts `Sub n` on the command line. Press
  `Record` then a select button to store the stage on that fader.
- **Bump:** flashes the submaster while held, with an LED. Fader Config can set each bump to
  *flash*, *solo* (only this sub's channels while bumped) or *off*.

Drag a fader, or scroll the mouse wheel on it.

### Fader selection wheel

The five-position knob at the top of the centre column switches what the 40 faders control:

| Position | Faders control |
| --- | --- |
| Channels 1-40, 41-80, 81-120 | channel levels directly (the bump flashes that channel) |
| Faders 1-40, 41-80 | submasters 1-40 or 41-80 |

The desk starts on *Faders 1-40*. Submasters are **additive** by default. Fader Config can make a
submaster **inhibitive**: it then limits its channels to the fader level.

## Playback (centre column)

- **Master:** says which cue list is on the master playback.
- **Master fader pair:** a split crossfader. Handle A moves channels going up, handle B moves
  channels going down. To fade to the next cue by hand, take both handles down and back up. Each
  handle counts once it has been to 0.
- **Go:** fires the next cue with its times.
- **Stop/Back:** holds a running fade. Pressed again, it goes back one cue (in 1 s).

## Keypad

Keys work as on a full theatre desk. The printed name is shown; the command line shows the word
in brackets.

**Top row:** `Displays` (opens the Displays browser), `Patch`, `ML Ctrl`, softkeys `S1`-`S6`,
`More SK` (next softkey page), `Live`, `Blind`, `Scroll Lock`.

**Softkey pages** (shown on monitor 2 under its command line):

| Page | S1 | S2 | S3 | S4 | S5 | S6 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Patch | Highlight | Lowlight | Release | Univ− | Univ+ |
| 2 | Format | Blind | Live | Stop FX | Blackout | Capture |
| 3 | Odd | Even | Reverse | Offset | Rem Dim | Trace |

**Function keys:**

| Key | Does |
| --- | --- |
| Macro, Learn | run a macro, record one (`Learn Macro 5`, keys..., `Learn`) |
| Delete | delete a cue, group, sub or palette |
| Path | colour path of a cue (0 straight RGB, 1 around the hue circle) |
| Effect | run or stop an effect |
| Query | select channels by what they hold |
| Copy To, Recall From | copy channels, cues or groups; recall levels from a cue |
| Go To Cue | starts `Cue` |
| Block, Assert | cue options |
| Label | name a cue, group or palette (a keyboard opens on monitor 1) |
| Undo | undo the last command (16 steps). `Shift` + `Undo` redoes it |
| Highlight | selected channels at full, the rest as they are |
| Fan | fan levels across the selection |
| Park | park channels at a level; parked levels override everything |
| Capture | captured channels keep their manual values through Clear, Sneak and Record |
| Escape, ▲, Select, ◀ ▼ ▶ | clear the whole line; scroll and page the displays |
| Tab, Time, Format | `Tab n` opens a display; second Time key; Live table ⇄ spreadsheet |

**Lower band:**

| Keys | Does |
| --- | --- |
| Part, Cue, Record | parts, cues, record |
| Int Palette, Focus Palette, Record Only | palettes; record manual values only |
| Color Palette, Beam Palette, Update | palettes; update the current cue |
| Preset, Sub, Group | presets, submasters, groups |
| Shift, Delay, Time | shift; cue delay; cue time |
| `+`, Thru, `−`, digits, `.` | numbers and ranges |
| Clear | takes back the last key. On an empty line it releases the programmer. `Shift` + `Clear` = Escape |
| `/`, Mark, Sneak | list/cue separator, time up/down; mark; sneak (release) |
| Rem Dim, `+%`, Home | other lit channels to 0; level +10; parameters home |
| Out, `−%`, Trace | level 0; level −10; record with trace |
| Full, Level, Q Only | level 100; level; cue only (on an empty line: switch tracking ⇄ cue only) |
| @, Enter | at; run the command |
| Sel Last, Sel Manual, Sel Active, Last, Next | reselect; select manual or active channels; step through channels |

`Shift` + `Last` = Select Last. `Help`, `Blank`, `Scroll Lock`, `ML Ctrl`, `Flexi`, `Expand` and
`Data` aren't used yet; the desk says so when you press them.

## Level wheel

Scroll the wheel to raise or lower the selected channels' levels. The readout shows
`Level wheel: Chan 1-10 @ 50`.

## Grand Master and Blackout

These are on the softkeys (page 2, `Blackout`) and the Virtual Keyboard (`GM+`, `GM−`, `BO`).
The Grand Master scales all intensity; `GM+` and `GM−` move it in steps of 10 %. Blackout takes all intensity to 0 until you press it again.

## Network dropdown

The dropdown sits at the bottom right of the palm rest, and its list opens upward. See
[Getting started](getting-started.md#pick-a-network).
