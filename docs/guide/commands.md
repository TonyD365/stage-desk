# Command line

Keys build a command on the command line (shown on the monitors). **Enter** runs it. **Clear**
takes back the last key, and **Escape** clears the whole line. Errors show as
`Error: ... (command)`. Every command can be undone with `Undo` (16 steps), and `Shift`+`Undo`
redoes it.

## Selecting channels

| Command | Selects |
| --- | --- |
| `1 Enter` or `Chan 1` | channel 1 |
| `1 Thru 10` | 1 to 10 |
| `1 Thru 10 + 15 - 4` | 1-10 and 15, without 4 |
| `Group 2` | group 2's channels, in their order |
| `1 Thru 10 Odd`, `Even`, `Reverse`, `Offset 3` | every other one, reversed, every third |
| `Last`, `Next` | step through channels |
| Sel Last / Sel Manual / Sel Active | previous selection / channels with manual values / channels with any level |

## Levels

| Command | Does |
| --- | --- |
| `1 Thru 10 @ Full Enter` | to 100 % (`Full`) |
| `1 @ 50 Enter`, `@ 0 Enter` | set level; a selection carries over |
| `1 @ Out Enter` | to 0 |
| `1 Thru 10 @ 0 Thru 100 Enter` | fan: levels spread from 0 to 100 in selection order |
| `+%` / `-%`, level wheel | ±10, or by the wheel |
| `Rem Dim` | every other lit channel to 0 |
| `Highlight`, `Lowlight` | selection full; the rest at 15 % |
| `Sneak Enter`, `1 Sneak Enter` | release manual values, fading back to the cues |
| `Release` | release the programmer |
| `Home` | parameters to home |
| `Capture` | keep these manual values through Clear, Sneak and Record |

## Cues

Cue numbers can have a decimal (`Cue 2.5`). `List / Cue` picks a cue list: `Cue 2 / 5` is cue 5
of list 2, and the list you name becomes the one on the master playback.

| Command | Does |
| --- | --- |
| `Record Cue 5 Enter` | store the stage as cue 5 (tracking) |
| `Record Cue 5 Time 3 Enter` | with a 3 s time |
| `Record Cue 5 Time 3 / 5 Enter` | 3 s up, 5 s down |
| `Record Cue 5 Q Only Enter` | cue only: the next cue keeps its old values |
| `Record Only Cue 5 Enter` | store only manual values |
| `Update Enter`, `Update Trace`, `Update Q Only` | put manual values into the current cue |
| `Q Only` on an empty line | switch record mode between tracking and cue only |
| `Cue 5 Enter` | go to cue 5 (with its times) |
| `Cue Out Enter` | fade everything out |
| `Cue 5 Time 6 Enter`, `Delay 2`, `Follow 4`, `Hang 4` | change times (seconds) |
| `Cue 5 Color Palette Time 6`, focus/beam likewise | time by parameter category |
| `Cue 5 Mark Enter` | mark: move dark lights early (move in black) |
| `Cue 5 Block Enter`, `Assert` | block (stop tracking), assert |
| `Cue 5 Path 1 Enter` | colour fade around the hue circle |
| `1 Thru 4 Record Cue 5 Part 1 Time 8 Enter` | part cue with its own time |
| `Cue 5 Label` ... Enter | name it |
| `Delete Cue 5 Enter` | delete |
| `Cue 5 Copy To Cue 6 Enter`, `Cue 5 Move To 6 Enter` | copy or move a cue |
| `Recall From Cue 5 Enter` | bring cue 5's values for the selection into the programmer |

`Go` runs the next cue. `Stop/Back` holds a fade, or goes back a cue.

## Groups, subs, palettes

| Command | Does |
| --- | --- |
| `1 Thru 5 Record Group 1 Enter` | record a group |
| `Group 1 @ 70 Enter` | set a group |
| `Record Sub 3 Enter`, or Record then a fader's select button | store the stage on a submaster |
| `Sub 3 @ 50 Enter` | set a submaster |
| `Record CP 1 Enter` (IP, FP, BP, Preset likewise) | record a palette from the selection |
| `CP 1 Enter`, `@ CP 1` | apply a palette |
| `Delete Group 1`, `Delete Sub 3`, `Delete CP 1` | delete |
| `Group 1 Label` ... Enter | name a group or palette |

## Effects, park, macros, editing, displays

| Command | Does |
| --- | --- |
| `1 Thru 8 Effect 3 Enter` | run effect 3 on 1-8 |
| `Effect 3 Out Enter`, `Stop FX` | stop one, stop all |
| `1 Park Enter`, `1 @ 40 Park Enter` | park (again to unpark) |
| `Learn Macro 5 Enter` ... `Learn` | record keys as macro 5 |
| `Macro 5 Enter` | play it |
| `Query Full Enter`, `Query Out`, `Query Cue 5`, `Query Group 1`, `Query CP 2`, `Query Effect 3` | select channels by content |
| `1 Copy To 5 Enter`, `Group 1 Copy To 2` | copy channels or groups |
| `Tab 27 Enter` | open a display |
| `Blind`, `Live`, `Format` | edit the next cue blind; back live; table/spreadsheet |
| `Shift` | next key's second function: Clear→Escape, Undo→Redo, Last→Sel Last |
