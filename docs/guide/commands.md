# Command line

Keys build a command on the command line (shown on the monitors), with Eos syntax. A number on an empty line posts
`Chan`; `At` is written out. **Enter** runs it. **Clear** takes back the last key and never touches the stage
(`Clear Sneak Enter` releases); on an empty line it deselects the channels (Record and Update end the selection too, a manual action brings it back); `Shift`+`Clear` clears the whole line. Errors show as `Error: ... (command)`.
**Undo** with something on the line clears the line; on an empty line it shows the last command and **Enter** undoes it
(100 steps). `Shift`+`Undo` redoes.

## Selecting channels

| Command | Selects |
| --- | --- |
| `1 Enter` or `Chan 1` | channel 1 |
| `1 Thru 10`, `10 Thru 1` | 1 to 10, in the typed order (`Thru Thru` is the same) |
| `1 Thru 10 + 15 - 4` | 1-10 and 15, without 4 |
| `+ 20 Enter`, `- 15 Enter` | add to / take from the current selection |
| `Group 2`, `Group 2 Thru 4` | group 2's channels (groups 2 to 4), in their order |
| `1 Thru 10 Odd`, `Even`, `Reverse`, `Random`, `Offset 3` | odd- / even-numbered channels, reversed, shuffled, every third |
| `Next`, `Last` | with a list selected: its first / last channel, then step inside the list; with one channel: the next one in the Flexi view |
| `Select Last` | after Next/Last: the whole list again; otherwise loops the last five selections, posted on the line |
| `Select Manual`, `Select Active` (after a range: only in it) | channels with manual values / with any level |

## Levels

| Command | Does |
| --- | --- |
| `1 Thru 10 Full Enter`, `1 Full Full` | to 100 % (`Full Full` ends itself) |
| `1 At 5 Enter`, `1 At 05 Enter` | a single digit is tens: 50 %; `05` is 5 % |
| `1 Out`, `1 Level` | to 0 / to 80 %, ends itself (`At At` = Level) |
| `1 At + 3 Enter`, `At - 4 Enter` | add 30 / take 40 |
| `1 At / 50 Enter`, `At / / 239 Enter` | 50 % of the current level / DMX value 239 |
| `1 At Enter` | remove the manual move |
| `1 Thru 10 At 0 Thru 100 Enter` | fan: levels spread from 0 to 100 in selection order |
| `+%` / `-%`, level wheel | the Plus % / Minus % step (Setup, 10), or by the wheel; `1 Thru 5 +%` selects first and ends itself |
| `1 Rem Dim Enter`, `1 Rem Dim 2 Enter`, `1 Rem Dim / 50 Enter` | every other lit channel to 0 (to 20, to half); it only lowers and skips parked and sub-held channels; `Rem Dim` again puts the stage back |
| `Highlight Enter`, `Highlight At 50 Enter` | selection at the Highlight level (Setup, 100) or a temporary level until Highlight is pressed again; with `Next` / `Last` the rest of the list sits at the Lowlight preset (Setup, 15 %); there is no Lowlight key |
| `Sneak Enter`, `1 Sneak Enter` | release manual values back to the cues in 5 s |
| `Sneak 3 Enter`, `1 At 5 Sneak 2 Enter`, `Sneak Sneak` | in 3 s; fade to 50 in 2 s; parameters only (`Sneak Sneak` ends itself) |
| `Park Enter` | unpark everything (`1 Park` parks / unparks, `1 At Park` at the current level) |
| `{Make Manual}`, `{Make Absolute}` (softkeys, page 4) | current values become manual / palette references become values |
| `{Release}` (Blind softkey) | takes the selected channels' data out of the Blind cue or target; in Live it is an error |
| `1 Home Enter`, `1 Thru 5 Color Home Enter`, `Group 1 Home Enter`, `Home Enter` | parameters (or a category) to home, never the intensity; with nothing typed the selection |
| `Capture` | keep these manual values through Sneak and Record |
| `1 Capture`, `Capture Capture Enter` | capture / release the channels; Capture Enable (every later change is captured) |
| `Highlight Enter` | Highlight mode: selected channels full, colour and image at home; with `Next`/`Last` the rest of the list at 15 %; `Highlight Enter` again leaves it |
| `{Address} 500 At 230 Enter`, `Address 2/1 At Full Enter`, `Address 5 Full Enter` (softkey page 4) | an output address in Live (a DMX value 0-255; the universe must be the desk's), until the next command |
| `Query At 4 Enter`, `1 Thru 40 Query At 4 Enter` | select channels at 40 % (in a range); no match is an error |
| `Shift`+`Enter`, `Shift`+`At` | the last command line again / the last channels with At |
| `Undo`, `Undo Undo`, then `Enter` | the command history opens on monitor 2 with the commands to undo in gold; Enter undoes them |
| `1 {Make Null} Enter` | the channel keeps its look but Record ignores it (grey, `N`); again to remove; lifted by the next cue |
| `1 Thru 10 {Offset} {Mirror In}` / `{Mirror Out}` | outside pair first / middle pair first (Offset softkeys: Odd, Even, Reverse, Random, Mirror In, Mirror Out) |
| `1 Thru 5 At 10 Thru 30 {Mirror} Enter` | fan styles: Mirror (30 20 10 20 30), Reverse, Random |
| `3 Copy To 4 Thru 9 Enter`, `2 Copy To Cue 5 Enter` | one channel to many / channels into a cue |
| `Group 3 Copy To Preset 6 Enter`, `1 Thru 5 Copy To CP 7 Enter` | the word after Copy To is the destination type: the channels' current values are recorded into that palette, preset or sub; an incompatible type is an error (`can't copy Cue to Group`); `Copy To Copy To` = Move To |
| `Record Record`, `Recall From Recall From` | Record Only; Recall From Cue |
| `Cue 5 Intensity Block Enter` (`Shift`+`Block`) | blocks only the cue's intensities (PSD flag `I`; `b` = some channels blocked) |
| `Shift`+`Next` / `Shift`+`Last` | the next / previous cue, the channel selection stays |
| `Shift`+`Delay` (twice) | Follow (Hang) |
| `Shift`+`Sneak` | makes manual data unmanual (the values stay as background); with channels on the line only those |
| `Shift`+`Highlight`, `Shift`+`Full` | Highlight with the selection and no Enter; full with "Flash" |
| `Data` | shows data until the next key; `Data Data` latches it; `Data` while latched lets go |
| `1 Recall From CP 3 Enter`, `Recall From Sub 2` | a palette's or sub's values, as plain values |
| `1 CP 3 Sneak 2 Enter` | fade the parameters to the palette in 2 s |
| Tap a channel (Live tile, table row, direct select) | adds it to the selection; tap again takes it out; double tap keeps only that one |

## Cues

Cue numbers can have a decimal (`Cue 2.5`). `List / Cue` picks a cue list: `Cue 2 / 5` is cue 5
of list 2, and the list you name becomes the one on the master playback.

| Command | Does |
| --- | --- |
| `Record Cue 5 Enter` | store the stage as cue 5 (tracking); over an existing cue it asks, `Enter` again replaces it |
| `1 Thru 5 Record Cue 4 Enter` | selective store: only channels 1-5 go into cue 4 |
| `- 3 Thru 6 Record Cue 4 Enter` | negative store: everything except 3-6 |
| `1 Time 7 Enter`, `1 {Color} Time 4` (Color Palette key) | discrete timing for channel 1 (red `t` until recorded, then blue; "+" in the PSD time) |
| `2 Assert Enter`, `2 Mark Enter` | channel assert / mark (red `A` / `M` until recorded; the PSD shows `a`) |
| `Time 1 1 5` | three or four digits are minutes and seconds: 1:15 |
| `Record Cue 5 Time 3 Enter` | with a 3 s time |
| `Record Cue 5 Time 3 / 5 Enter`, `Time 3 Time 5` | 3 s up, 5 s down (a third, fourth, fifth `Time`: focus, color, beam) |
| `Record Cue 5 Q Only Enter` | cue only: the next cue keeps its old values |
| `Record Only Cue 5 Enter` | store only manual values |
| `Update Enter`, `Update Trace`, `Update Q Only` | put manual values into the current cue |
| `Q Only` on an empty line | switch record mode between tracking and cue only |
| `Cue 5 Enter` | select cue 5 (gold outline in the PSD; the selected cue detail line shows it); it does not play |
| `Cue 5` then `Load` | cue 5 goes to pending: `Go` runs it |
| `Go To Cue 5 Enter` | go to cue 5 in the Go To Cue time (5 s) |
| `Go To Cue 5 Time Enter`, `Go To Cue 5 Time 2 Enter` | in the cue's own times (with its follow / hang) / in 2 s |
| `Go To Cue Out Enter`, `Go To Cue 0 Enter` | everything to its default / the list's intensity out, first cue pending |
| `Go To Cue Enter`, `Go To Cue Next`, `Go To Cue Last` | refresh the current cue / step |
| `Cue 5 Time 6 Enter`, `Delay 2`, `Delay / 2`, `Follow 4`, `Hang 4`, `Hang - 1` | change times (seconds); `Delay /` the down fade's delay; a negative hang overlaps the next cue |
| `Cue 5 {Link/Loop} 1 Enter`, `{Link/Loop} 1 {Link/Loop} 3`, `{Link/Loop} Enter` | link to cue 1 (it goes to pending), loop 3 times (0 forever), remove |
| `Cue 5 {Rate} 50 Enter`, `{Curve} 2`, `{AF/MF}` | every time at 50 %, intensity fade curve, AllFade (lit channels the cue does not hold fade out) |
| `Cue 5 {Color} Delay 4`, `Cue 5 {Scene} Enter`, `Cue 5 {Execute} Macro 9 Enter` | colour delay; the cue starts a scene (green bar in the PSD); the cue fires macro 9 |
| `Cue 5 Color Palette Time 6`, focus/beam likewise | time by parameter category |
| `Cue 5 Mark Enter` | mark: move dark lights early (move in black), in a timed fade after the previous fade (Setup Mark Time, 0 = the cue's own time); with Setup AutoMark every cue does it. PSD flags `M`, `m` (AutoMark), `D` (dark move) |
| `Cue 7 Stop FX 2 Enter`, `Cue 7 Stop FX Enter` | the cue stops effect 2 (again removes it) / stops every cue effect; effects a cue runs track through the next cues until a cue stops them. PSD FX column "STOP 2" / "STOP" |
| `Cue 5 Block Enter`, `Assert` | block flag `B` (tracked values held, shown white; again removes it), assert (the asserted channels replay their tracked values as moves and take LTP ownership again) |
| `Cue 7 /` then a fader's select (Load) button | cue list 7 on that fader: its bump button is Go, select is Stop/Back, the fader is the list's proportional master; `Shift` + select releases it. Between lists the latest move wins (LTP) |
| `Cue 5 Path 1 Enter` | colour fade around the hue circle |
| `1 Thru 4 Record Cue 5 Part 1 Time 8 Enter` | part cue with its own time |
| `Cue 5 Label` ... Enter | name it |
| `Delete Cue 5 Enter` | delete |
| `Cue 5 Copy To Cue 6 Enter`, `Cue 5 Move To 6 Enter` | copy or move a cue |
| `Recall From Cue 5 Enter` | bring cue 5's values for the selection into the programmer |

`Go` runs the pending cue (the next one, or one loaded or linked), or resumes a fade held by `Stop/Back`. Fades are per channel: a Go starts fades only for what the cue moves (in sequence) or for every value that differs (out of sequence: Go To Cue, Back); other fades run on in their own time. Cue lists on faders play with the same features as the master. `Stop/Back` holds a fade, or goes back a cue. The `Load` key sits over the master playback. After `Cue n` the softkeys are the Eos {Attributes}: Link/Loop, Rate, Curve, AF/MF, Block, Assert. The PSD shows the current cue in gold (red while its fade runs), the selected cue with a gold outline, ">" before a cue a follow or hang fires, Dur as the total time, the delay small beside the up time, Flags M B A *, Link, Loop, Curve and Rate; category times are grey when the cue does not move that category. Cue numbers in list 1 have no "1/".

## Groups, subs, palettes

Record targets as Eos: `Record Group n`, `Record CP n`, `Record Preset n`, `Record Sub n` with no channels take every
channel not at its default (a preset: all parameters of each such channel); `1 Thru 5 Record ...` is a selective store
(into an existing palette or sub it merges); `Record Only ...` takes manual values and adds them; recording over an
existing group or palette asks for a second `Enter`. `Update CP n` changes the channels already in it, `1 Update Group n`
/ `1 Update CP n` adds channel 1. `1 Delete Group n` / `1 Delete CP n` takes channel 1 out. `Record CP Next` uses the next
free number. After recording a palette the channels reference it (`CP n`). `Group Cue 3`, `Group Sub 2`, `Group CP 5`
select the channels in that target. Pressing a target key twice (`Group Group`, `Sub Sub`, `Macro Macro`, `CP CP`, ...)
opens its list. `Sub 2 Copy To Sub 9`, `Move To`. Deletes ask for a second `Enter`. Effects running when a cue is
recorded go into the cue (PSD FX column) and start with it. `Learn 5 Enter` records macro 5 (`Learn` again ends it).

| Command | Does |
| --- | --- |
| `1 Thru 5 Record Group 1 Enter` | record a group |
| `Group 1 @ 70 Enter` | set a group |
| `Record Sub 3 Enter`, or Record then a fader's select button | store the stage on a submaster |
| `Sub 3 @ 50 Enter` | set a submaster |
| `Record CP 1 Enter` (IP, FP, BP, Preset likewise) | record a palette from the selection |
| `CP 1 Enter`, `@ CP 1` | apply a palette |
| `Delete Group 1`, `Delete Sub 3`, `Delete CP 1` | delete (second Enter; Setup > Record Defaults > Delete Confirm switches it off) |
| `Delete Group 3 + Group 5`, `Delete Group 3 Thru 9`, `Delete CP 1 Thru 4`, `Delete Macro 5`, `Delete Effect 7`, `Delete Snapshot 2` | several at once; `Delete Sub 5` clears contents, parameters, label, timing and effects |
| `Delete Chan 3 Enter Enter`, Patch: `Delete 3 Enter Enter` | deletes the channel: unpatched, type and label reset, out of groups, palettes, subs and cues |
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
| `Shift` | next key's second function: Clear→clear line, Undo→Redo, Next / Last→next / previous cue, Block→Intensity Block, Delay→Follow / Hang, Sneak→unmanual, Highlight, Full→Flash |
| `Sub 8 Time 1 Time 2 Time 1 Enter` | sub bump timing: up, dwell, down |
| `Effect 1 Label`, `Macro 2 Label` | name an effect or macro |
| `CP 3 Absolute Enter`, `CP 3 Locked Enter`, `CP 3 By Type Enter` | palette options (toggle) |
| `Group 5 About`, `CP 2 About`, `Cue 3 About` | About a target: contents, options, where it is used |
| Magic Sheet edit: `Group 5` (or `CP 3`, `Macro 1`, `Cue 4`, `Sub 2`, `Effect 1`) then tap a cell; `Label` then a cell for text; `Delete` then a cell | build the Magic Sheet |
| `Tab 5`, `Tab 30` (opens at once), `Tab 1 Enter` | open a tab; `Tab Enter` moves the focus; `Escape` closes the focused tab; `Shift Tab` closes all but Tab 1 / 2 |
| Patch: `1 At 1/400 Enter`, `1 At Next Enter`, `1 At Enter Enter`, `1 Label`, `Format` | patch to universe/address, next free range, unpatch, label a channel, by channel / by address |
| `Address 5 At 5 0 Park Enter`, `1 At / 125 Park Enter`, `Park Park` | park an address, scaled park, open the Park display |
| `1 Thru 10 At 101 Offset 4 Enter` (Patch) | patch with a gap between starts |
| `Group 1 Label Label` | clear a label |
| `Help` then a key | what the key does |
| `Tab 1 . 2 Enter` | a second instance of a display (Live, PSD, Magic Sheet, Effect Channels, Park) |
| Browser: Setup | System > Cue Settings (default up / down / focus / color / beam time, Mark Time, AutoMark, Preheat Time, back time, Go To Cue time), User > Manual Control (Level, Plus %, Minus %, Rem Dim Level, Highlight Level, Lowlight Preset, sneak time), User > Record Defaults (Record Confirm, Delete Confirm), display options. Browser > Clear > Reset System: a new show and every Setup value back to default |
| Patch: `1 Proportion 125 Enter`, `1 Curve 3 Enter`, `1 GM Exempt Enter`, `1 Invert Pan Enter`, `1 Invert Tilt Enter`, `1 Swap P/T Enter`, `1 LD Flags Enter` | channel attributes (softkeys; More SK for LD Flags, Unpatch, Preheat, Part, Label, Offset); shown in the Attributes column. Proportion scales the intensity (0-200 %), GM Exempt ignores the Grand Master and Blackout, Invert / Swap are applied in the DMX output |
| Patch: `3 Unpatch Enter Enter` | resets the channel's address, type and label |
| `Cue 9 / 1 Enter` | shows list 9 and selects its cue; the master playback keeps its list and cue (Record, Update, Delete, Label and Link with `n / m` work the same way) |
| `Back` on the first cue | fades to Cue Out in the back time |
| CIA (monitor 2): category key, parameter tile, encoder [-] [+] or wheel; `1 {Red} At 25 Enter` | encoder pages and parameters, as Eos's CIA |
