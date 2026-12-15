# Changelog

## 2.0.0 (2026-12-14)

StageDesk is now a replica of ETC Eos: the commands, displays and keys follow the official Eos manual (v3.3.10). The only differences are typing on the command line with your computer keyboard ("Do you mean ...?") and the At key shown as `@`.

Highlights:
- Cues, palettes, presets, groups (with subgroups and icons), effects (editor, Learn Time, BPM), subs, curves, snapshots, Magic Sheets and show files, as in Eos.
- Displays rebuilt as in Eos: the CIA browser, Home, Quick Access, PSD formats, Direct Selects, Color Picker with real gel catalogues, scrolling lists.
- Web mirror: both monitors and the key surface in a browser on your computer.
- Moving lights that follow players, with Focus Points and Trackables.
- Removed (not in Eos): Auto Patch, the Patch Footprint column, Tabs 41 and 42.

The full list follows.

### Eos checks, round 4 (manual v3.3.10)
- Subs: Exclude From Record and Exclude From Grandmaster flags (Sub List columns NoRec, NoGM; p.679). A cue record includes the output of subs not excluded (p.610).
- Effects: `Step n Thru m Offset ...` edits several rows; `Action` for Absolute effects (p.510). `Effect n BPM x` on a running effect with the editor closed is a cue level override, per channel with `{chans}`; recorded with the cue, shown as `En*` in Ext Links and `+` in Effect Status (p.663).
- Learn Time: absolute effects learn fade + dwell; `@` adds steps, Enter goes back to the first (p.662-663).
- Highlight / Lowlight Preset apply non-intensity values too (p.532); Setup: Rem Dim Preset and Highlight Rem Dim Preset (p.488, p.533).

### Eos checks, round 3 (manual v3.3.10)
- Palette and preset recall with nothing selected does nothing (p.563, p.574); already so. `Recall From Palette n` takes the palette's own channels.
- Shielded (Exclusive) subs now beat cues, other subs and manual control (p.677); only Park beats them.
- Setup: Highlight Preset and Lowlight Preset (a preset's intensities replace the Highlight and Lowlight levels; p.532); the old percentage rows stay as Highlight Level / Lowlight Level. `{chans} Highlight Rem Dim [/] n Enter` sets a temporary Highlight rem dim (p.533).
- Query: `Can't Be` added. The other conditions (Moves Only, Track, Up/Down/Live/Dark Moves, Time, Delay, Broken Mark, Marking) are only named in the manual (p.544), so they are not built.
- Offset: `Reorder` = numeric order, `Interleave` spreads the sets as in the manual, `Jump n` skips n channels after each group (p.509-510).
- Effects: `Effect n Learn Time Enter` samples BPM from Enter taps; `Effect n Learn Time Time Enter` learns each step time from the taps (p.662).
- Home: headings use the manual's names (Display and Control Icons, Single Monitor Snapshots); the Browser tab is called Browser.

### Eos checks (batch 6)
- Query: `Less Than` and `Greater Than` include equal to (Eos). In Patch, `Query {Unpatched}` selects the channels that exist but have no address, and `Query Unpatched Delete Enter Enter` deletes them.
- Highlight: pressing `Highlight` while in Highlight leaves it with no `Enter`. Setup > User > Manual Control has **Highlight Rem Dim** (channels not selected drop to it while in Highlight; Off by default). With no Lowlight Preset the rest of a Next / Last list is left alone (the default used to be 15 %); Lowlight Preset cycles through None and 0-100 %.
- Effect BPM: `Effect n BPM x` works on step-based and absolute effects only (Eos); a step effect runs one step per beat. Editing the cycle time removes the BPM. The effect list and editor show the BPM.
- Color Picker: a press just outside the chart now clamps to the edge instead of doing nothing (the corners of the wide gamuts), and with a gamut triangle chosen a press outside it lands on the nearest edge point.
- Holding the use or attack button on a pad, slider, encoder or fader (anything that follows a drag) on the monitors in the world now sends a sample every tick, so the value follows the crosshair.

### Eos audit 2, batch 5 (displays)
- Browser: the Browser is the Central Information Area on monitor 2, not Tab 42 (`Displays` > `Browser`, or the `Displays` key; `Displays` again closes it). It holds File, Setup, Clear and **Record Target Lists** (Groups, Palettes, Presets, Subs, Macros, Snapshots, Effects, Curves, Magic Sheets, blue header). Tab 41 (Video Stream) and Tab 42 are gone.
- Home (C5): the Displays list has four parts, Displays / Controls, Layout Options (close all tabs, reset this workspace, reset all, swap monitors), Monitor Snapshots and four Workspaces.
- Quick Access (C6): three icons at the top of each monitor open Magic Sheet, ML Controls and Snapshots as pop-ups; the Blind label goes Live when tapped.
- PSD: Expanded Cue List, Split PSD and Fader Display formats (`Format` on the PSD), a Time Countdown option (Setup > Displays: PSD Time Countdown, also by tapping the status panel).
- Direct Selects: a type button, a three-column grid and a pager per bank; Custom Direct Selects as eight-column tiles with a scroll bar.
- Faders: palette faders orange, Virtual Faders knob coloured by type. Lists draw a scroll bar; the newest Command History row is gold; Patch by Channel has Output, Attributes and Text columns.
- Removed: Auto Patch and the Patch Footprint column (not in Eos).
- Magic Sheet zoom (K3): the tab tools Zoom scales the cells (columns beyond the view are panned with the arrows).
- Groups (G2): `Next` / `Last` step through a group one element at a time, `Reverse` and `Reorder` work on elements (a subgroup keeps its order).
- Command History lists only commands that changed something (selection-only lines and failed lines are left out); Undo greys the undone commands and a `{Redo}` row redoes them. Summary: tapping the Intensity header collapses the Live Summary to intensity only.
- Display Setup: Preserve Blind, Blind Next/Last target, Pop-up Nav Lock, Pop-up Magic Sheet. Reset Columns (tab tools menu) returns a table to the first column.
- Cue List Index: Partition, List Solo, List Properties and List Edit softkeys. Park shows channels and addresses in two halves.
- sACN Output Viewer: a side panel with universe arrows and box, Follow Command Line, About, the address, its source and the patch; the Patch Output cell shows every address value (wraps into the free columns, " +n" when it still does not fit).
- About Channel: sections (Current Value, Background, Moves, Usage, Patch, Fixture Notes, Lamp Controls), Link (follows the selection) and A size. Encoders: Home, Min, Max and Mode buttons.
- ML Controls: each block folds; the wheel and a scroll bar move through categories. Color Picker: xy, u'v', HS, HSB, RGB and CMY views; gel match Brightest, Spectral or Hybrid; Sort No.
- Snapshots: record one monitor or both (three `+` rows).
- Docshots for Home (Layout Options, Monitor Snapshots, Workspaces), Split PSD, Fader Display, Quick Access and the changed views.
- Cue List Index: the top half lists the cue lists (List, Cues, Playback, Current, Pending, Pri, Bkg, Asrt, Mode, Back 1st, Go Last, Stomp, Master, Solo, Partition), the bottom half the cues of the chosen list with the PSD columns; moves show L (live), D (dark) or + (both).
- Partitions and Solo Mode: `Cue n / {Partition} p`, `[chans] Record Partition p`, `Delete Partition p`; a partitioned list records and plays only its own channels. `Cue n / {Solo Mode}` toggles solo; Go To Cue Out does not touch a solo list.
- Encoders: Next and Last (range steps), Expand (frame table on monitor 2, again to return) and XYZ (X, Y, Z encoders move the target of the selected lights). Virtual encoder on ML Controls Pan/Tilt (`V.Enc`).
- Clickable displays: several clicks select a range, double-click on a row header picks only that row; History rows select down to the clicked one for undo and undoing several commands needs a second Enter; Output Viewer range select.
- Gel Picker window (ML Controls `Gel`, or `Gels` tool of the Color Picker): library buttons, Find by number or name, Match, scrolling swatch grid. Libraries are Rosco (Roscolux, E-Colour+, Roscolene, Cinegel), Lee, GAM GamColor and Apollo, with the published numbers and names; swatch colours are the dataset's display RGB (eosti/color-filter-sds, MIT), not spectral data. Omitted: Permacolor, OPTI-FLECS, the white diffusions and a few entries that could not be read. Gel dots show on the chart; a channel set from a gel shows "G".
- Color Picker `Tint` (cooler / warmer, saturation, magenta, hue) and `Spectrum` (emitter bars, grey composite line, gel levels dotted, Hold Color Point; needs four or more colour parameters, so it refuses on RGB).
- Faders snapshots hold which cue list is on each fader and its pending cue.
- Rate Master also speeds and slows Follow and Hang times; manual values updated into a cue that is not active show magenta; Update `{All}` also updates the palette nested inside a preset (`{Last Ref}` stops at the preset).

### Eos audit 2, batch 4 (second half)
- Palettes: selective Record by category / parameter keys for palettes and presets (T2), `{All NPs}` and `Record Only Preset Next` (T10), Update `{Break Nested}` / `{Last Ref}` / `{Make Absolute}` on presets and palettes (T5), By Type `{Discrete}` / `{Cleanup}` (T6), palettes and presets on faders that follow the palette (T9).
- Subs: 999 subs, any sub or palette on any fader with Load (S6, T9), button options Bump / Solo / Off / Assert / Group Select / Freeze / Release / Start-Stop Effect / Mark NPs / Macro (S3), Copy To `{Attrs Only}` / `{Labels Only}` (S8).
- Effects: effect editor (`Effect n Enter` with no channels) with Step charts (F3: per-step channels, parameter, Step Time, In, Dwell, Decay, On / Off), Absolute charts (F4: Param, Time, Dwell, Level incl. palettes), the Linear / Focus / Color relative types with a pattern graph and the Form / Scale / Size / Gamma / Rotate / Smooth / Mirror / Subdivide / Draw tools (F5), ten variables and background-relative On / Off / Level states (F12), Continuous Run and Repeat on Go (F7).
- Curves: curves of the show (1-899, 2 to 100 points, interpolated or stepped) with an editor (Draw, Form, Points, Stepped, Interpolated), Copy / Move / Delete, built-ins numbered 901-907, and any curve number accepted for a cue or a channel (C1, C2).
- Snapshots: Record Snapshot with elements (Monitors, Faders, Encoders, Direct Selects), elements switched on and off per snapshot, one list column per element (N1, N3).
- Moving lights that follow a player: Trackables (the players) and Focus Points (fixed or tracking a player, with a height) lists, `Focus Point n`, `Track`, `Height`, `Fixed`, `Record Focus Point`, `[chans] Focus Point n`; Pan and Tilt are worked out each tick from the patched fixture's position, stored like an effect so cues record and stop it; Augment3d marks players and Focus Points.
- Color paths per channel in a cue: `[chans] Cue n Path p`; by hand `[chans] Path p` kept by the next Record / Update; red / blue `c` in Live; the Color Path display draws every path's fade with a scrub bar and Replay (CP2).
- Blind on a By Type palette: leader blue, discrete data white, followers magenta (T6). Subs get fader types Rate Master and Effect Master (S3); a sub set by command blinks its bump LED until its fader is moved, and `s` marks channels shielded by an Exclusive sub (S9). Effect attributes Build, Break Mode, Bounce Channels and Forward (F7). Delete Focus Point waits for the second Enter.
- Effects are copied into cues, subs and presets, not referenced (editing the effect later changes nothing recorded); `Effect n Delay t`, `Cue c Effect n Delay t` / `Part p`, an effect in a part also waits for the part's delay; Copy To / Move To / Delete of subs and presets carry their effects (F13).
- Magic Sheets: many sheets (`Magic Sheet n`, list in Tab 14, labels, delete) (K1); objects for snapshots, magic sheets, faders, console buttons, softkeys, commands and pixel maps, with size, shape, font and colour (K2); Quick Layout and Quick Target, grid snap (K3).
- Direct Selects: Snapshots, Magic Sheets and Custom banks, `Record` + button, group buttons that go on an open line without Enter (U3).
- Show files: Advanced partial open / merge (Start / End target, cue lists) (H1), Merge Channels and Merge Patch (H3).
- Patch: Text 1-10 fields per channel (P19).
- Groups: subgroups with parentheses, effects treat a subgroup as one element (G2); group icons (G6).
- Temporary fader lists: `Load` + an empty fader's button, then Presets / Palettes on the Direct Selects (or `Fader 10 Preset 1 Preset 2 Enter`), Enter makes a cue list with a cue per item on that fader (T9).

### Web mirror
- Each client runs a web page of the desk on `127.0.0.1` only (port 7711, the next free one when taken; `config/stagedesk-web.properties`), with a random per-session token in its address, which is printed in chat on joining a world. The page shows both monitors and the keys, faders and wheel exactly as in game and follows them live, and every part pops out into its own browser window (`/monitor/1`, `/monitor/2`, `/surface`) for an extended display.
- Click any desk in game to bind the page to it (normal reach and sight, as when using the desk); clicking another desk rebinds. Once bound there is no distance limit: clicks, right-clicks, drags, the wheel and typing on the command line work from anywhere. The page draws from the same renderers and box trees as the desk and sends its clicks through the same server code as in-game clicks.

### Eos audit 2, batch 2b: cue lists, recording, fader playbacks
- Cue numbers go from 0.001 to 9999.999 (`Cue 5.05`, `Cue 5.001`, printed without trailing zeros). A show saved with cues in tenths converts when it is opened: every cue number and reference (links, current, pending, selected, Blind and playback cues, show control times) is multiplied by 100.
- Cue lists have properties, kept in the show: Priority 1-10 (4), Background, Back From First and Go From Last (Do Nothing, Cue Out, Wrap, Restore Background), Stomp (Disabled, Off, Release) and Master type (Proportional, Intensity Master, Manual Master). Tap them in the Cue List Index list half, or in About on a list (`Cue 2 / About`). A higher priority owns a channel whatever the order, equal priority is LTP / HTP, a Background list sits under the rest and comes back when the list above lets go. The PSD header shows the master type of the list.
- Go To Cue runs on the playback that has the list: `Go To Cue 2 / 5` goes to the master or the fader that holds list 2, and if list 2 is on no fader it runs as a background playback. Selecting a list (`Cue 2 / Enter`) in Blind only changes the Blind target. `Go To Cue Out` and `Go To Cue 0` act on every list; `Go To Cue 2 / 0` and `2 / Out` on list 2 only. `Go To Cue 6 At 5` goes half way; {Moves Only}, {Use Marks}; `Shift` + `Go` / `Stop/Back` is a cut.
- Fader playbacks: Fader Configuration sets a type (Master, Intensity Master, Manual Master, Effect Rate, Effect Size, Rate Master, Levels Only) and what each of the two buttons does (Go, Stop Back, Assert, Freeze, Off, Release, Solo, Back, Disabled). A Manual Master runs the crossfade by the fader when it is at 0 at Go.
- Master pair as Manual Master: with both sliders at 0 before Go the fade is held back and the sliders run it (red "Man" in the PSD); moving them to 0 during a running fade takes it over. A cue with {Manual} time does the same; {Time Disable} makes a cue a cut (PSD "TD").
- Recording: `Record Next` / `Record Enter` number by the step of the current cue (5, 5.5 -> 5.6, 5.05 -> 5.06), `Record . 5` on cue 5 is 5.5; `Record Cue 5 + 10 + 15`, `Update Cue 3 Thru 7`, `Delete Cue 2 Thru 8` (one confirm) and cue attributes on a range (`Cue 4 Thru 6 Time 2`); selective store by category or parameter (`1 Thru 5 {Focus} {Color} Record`), negative store (`- {Color} Record`, `- Sub 7 Record`), `Rem Dim Record`; `Record Cue` then a fader's Load records the next free list and loads it.
- Update: {Make Absolute} (default), {Ref Only}, {All}, {Last Ref} (Setup > Record Defaults > Update Mode sets the default); updating a cue that is not active keeps the manual values; `1 At Enter` then Update takes the channel's moves out of the active cue. Trace changes every parameter and stops at a block, `Trace Trace` goes back through the tracking range. AutoBlock keeps a re-recorded move that equals the tracked value (white, underscored); {Autoblock Clean} in the Cue List Index removes them. Track on Record Only forces the values through later blocks and moves.
- Times up to 99:59, relative times (`Cue 5 Time + 3`, `{Beam} Time - 2`), `Cue 5 Time Enter` resets to the Setup times. Cue notes (`Cue 5 Note`, `Shift` + `Label`, PSD Notes column), {Scene End}, {Execute} Cue 2 / 3 and Snapshot 4 (PSD Ext Links "Q2/3", "Snap 4"). `Cue 3 Time 6 Load`, `Cue 2 / Load` and `Cue 5 / 6 Load`.
- An in-sequence Go no longer restarts a cue effect the operator stopped by hand: it starts only the effects the new cue itself runs and applies its stops; Go To Cue and Back still sync the whole set.

### Eos audit 2, batch 2a: cue playback
- Fades are per channel: every intensity and every parameter has its own fade. A Go starts fades only for what the cue moves; a fade still running with no new move in the cue finishes in its own (old) time, and a new move on a value that is mid-fade redirects from where it is now. In sequence (the next cue) the cue plays its recorded moves, Assert and Mark; out of sequence (Go To Cue, Back, a cue that is not next) every value that differs from where it is heading fades to the cue's tracked value.
- Assert (cue flag, cue list property, channel `A`) plays the tracked values of the asserted channels as moves even if they do not change: they take LTP ownership again and fade back to the cue's values.
- Effects track through cues: an effect a cue runs keeps running in the cues after it until one stops it. `Cue 7 Stop FX 2 Enter` adds a stop of effect 2 to cue 7 (again removes it), `Cue 7 Stop FX Enter` stops every cue effect. Go, Back and Go To Cue make the running cue effects match the target cue (missing ones start, extra ones stop with their exit mode); Go To Cue Out / 0 and Back on the first cue stop them all. Manual effects are never touched. Recording after a cue effect was stopped by hand (`Stop FX`, `Effect 2 Out`) stores the stop in the new cue; an effect an earlier cue already runs is not stored again. The PSD FX column shows "STOP 2" / "STOP".
- Mark moves run as a timed fade after the previous fade ends, in the Mark Time (0 = the marked cue's own category time). With AutoMark every cue behaves as marked for channels that come up from 0 and change parameters. PSD flags: `m` (AutoMark acts), `D` (the cue moves parameters of a channel that is at 0).
- Fader cue lists use the same cue code as the master: follow and hang, link and loop with a count, rate, curve, AllFade, category and discrete times, parts, down delay, the Back time for Stop/Back, Preheat, Mark, Assert, Execute macro and effects. Back on the first cue is Cue Out.
- Saved shows keep the running fades.

### Eos audit 2, batch 1
- Command line: `Group 3 Copy To Preset 6` records the group's channels into the preset (the word after Copy To is the destination type; an incompatible one is an error); `Copy To Copy To` = Move To, `Record Record` = Record Only, `Recall From Recall From` = Recall From Cue.
- Clear on an empty line deselects; Record and Update end the selection (a manual action brings it back). `Data` once shows data until the next key, twice latches. `+%` / `-%` select typed channels first.
- `Home` is a command (`1 Color Home Enter`, never touches intensity). `Sneak Sneak` ends itself. `Address 2/1 At 230 Enter` takes a DMX value and a universe, `Address 5 Full`. `Highlight At 50 Enter` sets a temporary highlight level.
- Shift keys: Next / Last = next / previous cue, Block = Intensity Block (PSD flag `I`, `b` for channel blocks), Delay = Follow (twice Hang), Sneak = make unmanual, Highlight, Full = Flash.
- Release is a Blind softkey (takes the selected channels out of the Blind cue); the Live Release and Lowlight keys are gone. Lowlight is a Setup preset (15 %) used while Highlight steps through a Next / Last list.
- Cue lists: selecting another list (`Cue 3 / Enter`, or `n / m` in Record, Update, Delete, Label, Link) does not move the master playback. Back on the first cue fades to Cue Out.
- Setup: Default Up / Down / Focus / Color / Beam Time, Mark Time, AutoMark, Preheat Time, Level, Plus %, Minus %, Rem Dim Level, Highlight Level, Lowlight Preset, Record Confirm, Delete Confirm; Browser > Clear > Reset System.
- Patch: `Proportion`, `Curve`, `GM Exempt`, `Invert Pan`, `Invert Tilt`, `Swap P/T`, `LD Flags`, `Unpatch` (own softkeys, Attributes column); `Delete Chan 3 Enter Enter`. More deletes: `Delete Group 3 + Group 5`, `Group 3 Thru 9`, `CP 1 Thru 4`, `Sub 5` (everything), `Macro`, `Effect`, `Snapshot`.
- Displays: tab names and labels as Eos ("1 Live Summary", "2 Playback Status Display"), tabs shrink so all of them and the "+" stay visible, plain display titles, six softkeys across the full width (no More SK cell), PSD target status bar fills Dur, Focus, Color, Beam, P, Mv, R, Label and FX, Ext Links shows "M9", a collapsed category keeps a summary column ("*").
- Help has a text for every key.

### Patch parts
- `1 Part 2 At 101 Enter` (Patch) gives channel 1 a second part with its own address; `1 Part 2 At Enter` removes it. Every part outputs the channel's values. Patch by Channel lists the parts after the address ("+ P2 1/101"); Patch by Address shows "1 P2" on the part's addresses, and a tap on Type there changes the part's fixture type.

### Decimal group and palette numbers
- Groups, palettes and presets take one decimal, as on Eos: `Record Group 1.5`, `CP 2.3`, `Group 1 Thru 2` (includes 1.5). Lists sort by number. Saved shows load unchanged: whole numbers keep their keys and their palette references.

### Keyboard on the command line, and leftovers
- Click the command line box (screen view or normal view) to type with the keyboard: a word and Space (or Enter) presses that key (`chan 12 thru 14 at 5`); a word that is no command is an error with "Do you mean ...?". Enter ends the command, Backspace on an empty word is Clear, Esc stops typing.
- Effects recorded into Subs (run while the sub is up) and Presets (run when recalled). `1 Thru 5 Preset 2` applies without At, as Eos.
- `1 Thru 5 Block Enter` blocks channels in the current cue (Blind: the Blind cue).
- Cue List Index: Assert, Wrap and HTP / LTP per list (tap to toggle).
- Macro Editor: tap a macro's contents; keys go in at the cursor; Delete Step, Last / Next, Done.
- Preheat: `1 Preheat 15 Enter` in Patch, `Cue 5 Preheat Enter`; while a preheat cue is pending, the channels it brings up wait at their preheat level.

### Eos UI system, part 4: the CIA and encoders
- Monitor 2 has a CIA band between its softkeys and command line: the encoder category keys (Intensity, Focus, Color, Shutter, Image, Form; the current one gold), the selected fixture's parameters in that category with their values, and four encoders (parameter, value, [-] / [+]; the mouse wheel turns them).
- A parameter tile posts the parameter, as Eos: `1 {Red} At 25 Enter` sets only Red; `{Red} At Enter` releases it.
- Virtual Faders fit the space they are given (monitor 2 above the CIA), and their slots and knobs now show (they were hidden behind the frame).

### Eos UI system, part 3: Setup, tab instances
- Browser > Setup: System (Default Cue Time, Back Time, Go To Cue Time, Tracking), User (Sneak Time, Show Reference Labels), Device (Live in Table view, High Contrast, Group by 5). A tap changes the value; new cues take the Default Cue Time.
- `Tab 1 . 2 Enter` opens a second instance of a display (Live/Blind, PSD, Magic Sheet, Effect Channels, Park), shown as "1.2" on the tab bar; after a tab that opened at once (`Tab 20`), `. 2 Enter` still makes the instance.

### Eos UI system, part 2: Park, Patch Offset, Label Label, Clear functions, Help
- Park: `Address 5 At 50 Park Enter` parks an address (`Address 5 Park` toggles it at its value, `Address Park Enter` unparks all addresses); `1 At / 125 Park Enter` is a scaled park; `Park Enter` asks for a confirm; `Park Park` opens the Park display, which lists parked channels on top and parked addresses below. "Parked Dimmers" shows when only addresses are parked.
- Patch: `1 Thru 10 At 101 Offset 4 Enter` leaves 4 addresses between starts.
- `Label Label` clears the label of the target on the command line (channels, groups, palettes, subs, macros, cues, effects).
- Browser > Clear: Clear Targets (choose the data), Clear Show, Clear Patch, Patch 1 to 1, each with a confirm. Browser rows use Eos's colours: Save / Save As green, Open / New / Clear red, Merge yellow.
- `Help` then any key shows what the key does and example syntax (the key does not run).

### Eos UI system, part 1: focus, Tab key, softkeys, Patch, sACN Output Viewer
- One focused tab across both monitors (gold); the other monitor's front tab is grey-edged. A click on a monitor gives it focus; Page keys and scrolling act on the focused tab. Control tabs have magenta names.
- `Tab n` opens the tab as soon as the number can only mean one tab (`Tab 5`, `Tab 30`), with no Enter; `Tab 1 Enter` for ambiguous ones. `Tab Enter` moves the focus to the next open tab. `Escape` on an empty line closes the focused tab (never Tab 1 / 2). `Shift Tab` closes all tabs but 1 / 2 on the focused monitor; twice in a row, on both.
- Softkeys show two rows like Eos: the active page in white, the other page in grey above it.
- Patch: `n At u/address` (`1 At 1/400`), absolute addresses (`513` = 2/1), `n At Next` (next free range), `n At Enter` unpatches after a confirm, `n Label` names a channel (Label column, About). `Format` switches Patch by Channel / by Address (address, channel and slot, type, label, output value).
- sACN Output Viewer: patched addresses outlined, the value as a black-to-red ramp, the selected channels' addresses outlined in gold.

### Eos Magic Sheet, palette options, About on targets
- Magic Sheet (Tab 3): in edit mode (tap the title) type a target (`Group 5`, `CP 3`, `Preset 2`, `Macro 1`, `Cue 4`, `Sub 2`, `Effect 1`) and tap a cell to place its button; `Label` then a cell places text; tap an object to pick it up and an empty cell to put it down; `Delete` then a cell removes it. Eight free rows past the channels hold objects. In Live a button acts like its key (selects the group, applies the palette, runs the macro, Go To Cue, bumps the sub, runs the effect) and turns gold when active, grey when it does not apply.
- Palette options: `CP n {Absolute}` (recalled as plain values), `{Locked}` (no record, update or delete), `{By Type}` (one channel's data serves every channel of the same fixture type). Palette softkeys appear while a palette is on the command line; the palette lists show A / L / T columns, tap to toggle.
- `[About]` with a target (`Group 5 About`, `CP 2 About`, `Cue 3 About`, `Sub 1 About`, `Macro 4 About`, `Effect 1 About`): its contents, options and, for palettes, the cues that reference it.

### Eos effect editor, sub bump timing, macro list, direct select states
- Effect List (Tab 13) has the Eos effect editor fields: Label, Type, Pattern / steps, Parameter, Scale, Cycle, Entry and Exit (Immediate, Cascade, Fade by Size / Rate, Stop and Fade, Stop and Hold), Grouping, Trail, Attributes (Bounce, Reverse, Positive, Negative, Random Group) and Duration. Tap a field to change it; `Effect n Label` names it.
- Stopping an effect runs its Exit mode; a Duration ends it after that many cycles.
- `Sub n Time up Time dwell Time down` sets bump timing; a bump then runs that fade up, hold and fade down. The Submaster List shows Label, Button mode and the times.
- Macro List shows Label and Contents; `Macro n Label` names it.
- Direct Selects turn gold when active for the selection (the group is the selection, the palette is applied, the channel is selected, the sub is up) and grey when the palette holds nothing for the selected channels.

- **ML Controls rebuilt after Eos's Tab 5**: category keys down the left (Intens, Focus, Color, Form, Image, Shutter,
  Home, AllNPs; greyed when the selection has none of that category); every category as a block of a header column
  (Home, Invert Pan / Invert Tilt / Center, Open White / Gel), its tool (Pan/Tilt grid with Home and Flip, color picker,
  gobo select) and one fader strip per parameter (value, Home, Max, fader, Min). Tap a category key to scroll to it.
- **New parameters**, named as on Eos: the beam size is now **Zoom** (Focus on Eos is pan/tilt), plus **Iris**, **Edge**,
  **Frost**, **Strobe**, **Gobo Rot** and **Prism**. Encoder pages are Eos's six: Intensity, Focus, Color, Shutter,
  Image, Form. New library fixtures **Spot 14ch** and **Wash 9ch** carry them on DMX. On Theatrical lights (which have
  no such channels) Strobe chops the intensity and Iris narrows the beam; Beam palettes and presets store them too.
- **Sub n Label**: name a submaster as on Eos (`Sub 3 Label` Enter, type, Enter); the name shows in Submasters,
  Fader List, Direct Selects and on the Faders display.
- Live redrawn after Eos Live Summary: tiles in groups of five with number strip, intensity band (`FL`, palette references)
  and Focus / Color / Beam rows, Eos value colours, red `Manual Channels` advisory, `Live Summary <flexi state>` label,
  gap markers, and the Eos target status bar (Cue | Int Up Int Down Focus Color Beam | Dur | M B A P Mv R | Fw/Hg Link
  Loop Curve Rate | Label | FX).
- Record targets as Eos: groups, palettes, presets and subs record every non-default channel when none are named,
  named channels merge, Record Only adds manual values, Update changes or adds, overwriting and deleting ask for a
  second Enter, `[chans] Delete Group / CP n`, `Record CP Next`, palette references after recording, Group as a channel
  collector (`Group Cue / Sub / CP n`), double-press target keys open their lists, Sub Copy / Move To, effects recorded
  into cues, `Learn n`. Tabs 3 and 14 are named Magic Sheet / Magic Sheet List, Tab 15 Submaster List.
- Show files as Eos: a world-wide Show File Archive (every desk in the world sees the same shows), named shows with a
  dated version per save (newest bold, older ones under the arrow), Browser > File with Save, Save As..., Open, Merge,
  New and Delete, the save warning for unsaved changes, the partial open / merge screen, `Shift` + `Update` quick save,
  and the show name with `*` at the top of the monitors. The old numbered slots move into the archive as "Show n".
- Blind as Eos: opens the selected cue; cues, palettes, presets and subs can be Blind targets; every edit (levels, At
  Enter, palettes, ML Controls, encoders) changes only the target; Next / Last step targets; Blind colours; Blind
  spreadsheet with cues as rows. Data key ("Data Latched"), About Channel, tile indicators R and I, fading values in a
  lighter shade.
- More of Eos cues: discrete timing per channel and category (red `t` until recorded), channel-level Assert and Mark,
  category delays, {Scene} (green bar in the PSD), {Execute} Macro n, negative store, min:sec times (shown 1:15).
- Cue lists on faders as Eos playbacks: `Cue n /` then a fader's Load (select) button loads list n; the bump button is
  Go, select is Stop/Back, the fader is a proportional master, Shift + Load releases it. Several lists play at once and
  the latest move owns a channel (LTP). The fader status bar shows them green with list and cue. Tab 16 is the Cue List
  Index: every list with where it plays, its current and pending cue, then the cues.
- Cues and playback as Eos: `Cue n Enter` selects a cue (it no longer plays it); `Go To Cue n` plays in the Go To
  Cue time (`Time` alone: the cue's own times; `Time t`; `Out`; `0`; `Enter`; `Next` / `Last`); the deck's master
  button is `Load` (pending cue); Go runs the pending cue. Cue attributes {Link/Loop}, {Rate}, {Curve}, {AF/MF};
  Block is a removable flag (held values white); `Time a Time b`, `Delay / n`, negative Hang; selective store
  (`1 Thru 5 Record Cue 4`); overwriting a cue asks for a second Enter; palette references are recorded as moves.
  The PSD is drawn after Eos (gold current, red while fading, gold outline selected, Flags, Dur total, Link, Loop,
  Curve, Rate, grey category times, ">" follow marks, no "1/" for list 1).
- Mouse as on Eos: left click on a monitor clicks the screen (any item in hand, never breaks the block). The Eos tab
  tools menu (gear left of the tabs, or right-click / double-click a tab): Close Tab, Replace Tab, Close All Tabs But
  This, Close All Tabs, Reset Columns, Lock Frame, Open New Tabs In This Frame, Zoom Out / In, and on Live its
  configuration submenu (Suppress Target Status Bar, MC Line Wrap, Suppress Target Labels, Show Reference Labels, Group
  Channels By 5, High Contrast, 100 Channel Display Mode 5x20 / 4x25, Reset to Default, Set Current as Default, Reset to
  Eos Default). Tabs 1 and 2 cannot be closed. Shift + right click on a monitor opens a screen view with a free mouse
  pointer in front of both monitors; Esc leaves it.
- Breaking the desk needs a left click on its deck and a second one within a second (the first shows a warning).
- Selecting as on Eos: a tap on a Live tile, table row or channel direct select adds the channel, a second tap takes it
  out, a double tap keeps only that one.
- Undo opens the command history on monitor 2 with the commands to undo in gold (Undo Undo takes one more), Enter undoes.
  {Make Null}, {Offset} softkeys with Mirror In / Mirror Out, fan styles Mirror / Reverse / Random, Copy To one-to-many
  and into a cue, Recall From a palette / preset / sub, Sneak to a palette.
- Fader status bar along the bottom of monitor 2, as on Eos: the forty faders of the Fader Mode switch (channels or
  submasters) with number, label, level bar and percent; subs yellow, inhibitive red. The PSD no longer has its own
  F1-F10 strip (Eos has none).
- Live colours: values are coloured against the cue that set them (also after the master changes list); parameters no
  cue ever set show grey (default).
- Table view, as on Eos: `Format` in Live switches Summary and Table (Blind adds Spreadsheet, which is Blind-only now).
  Intensity-only channels stay tiles; other fixtures are tables by fixture type (type name, Ch | Intens | Focus |
  Color | Beam columns, one row per channel), tappable and scrollable.
- Eos command line: a number posts `Chan`, `At` is written out; `1 Thru 10 Full Enter`, `Full Full`, `Out` and
  `Level` (80 %) work without At and end themselves; `At 5` is 50 % (`05` is 5 %); `At + 3`, `At - 4`, `At / 50`,
  `At / / 239` (DMX) and `At Enter` (remove); selections keep the typed order (`10 Thru 1`), `+ n` / `- n` edit the
  selection, `Group 2 Thru 4`, `Thru Thru`; Odd / Even go by channel number, `Random` shuffles; Next / Last walk the
  selected list (or the Flexi view) and Select Last gives the list back or loops the last five selections.
- Clear never touches the stage any more (it takes back a key; `Clear Sneak Enter` releases); Undo asks first and
  Enter undoes (100 steps); a new command clears Redo.
- Sneak fades: 5 s by default, `Sneak 3`, `At 5 Sneak 2` (to a level), `Sneak Sneak` (parameters only).
- Rem Dim is Eos's: `1 Rem Dim Enter` (or with a level / `/ 50`), it only lowers, skips parked and sub-held channels,
  and `Rem Dim` again puts the stage back; Live shows "Rem Dim" and "Parked Channels" advisories.
- `Park Enter` unparks everything, `1 At Park` parks at the current level; `{Make Manual}` / `{Make Absolute}`
  softkeys; Copy To copies every parameter, not only intensity.
- Fix: Go after Stop/Back resumes the held fade instead of firing the next cue.
- Highlight is an Eos mode (`Highlight Enter`): selection full with colour and image at home, the rest of a Next/Last
  list at lowlight. Capture Capture Enter = Capture Enable; a mixed selection releases first. `{Address} n At level`
  in Live. `Query At n`, range-limited Query, an error when nothing matches. Shift+Enter re-posts the last command,
  Shift+At the last channels.
- Group List (Tab 17) works as Eos's blind group editor: `Group n` Enter picks or creates a group, then channels Enter
  put them in (in the order typed), `+` / `-` add and remove, `n {Insert Before} m` / `{Insert After}` move a channel,
  `n Delete` takes it out, `{Reorder}` / `{Reverse}` / `{Random}` reorder, `Label` names it, Format switches ordered and
  numeric view. The command line reads `BLIND: Group n`.
- Flexi now steps the states in Eos order (All, Patched, Manual, Show, Active, In Use, Selected, View) and always keeps
  the selected channels in view; Shift Flexi is {View Chans}: the selected channels (e.g. Group 9 Enter) become View
  Channels, and the header names the group.
- Shows saved by earlier versions load unchanged (cues, palettes, submasters and manual values move to the new layout).
- Dev runs: the self-test window never shows on the screen (created invisible), the game is silent, and Minecraft's
  first-run accessibility screen, which stopped the self-test, is turned off.

## 1.5.0 (2026-12-04)

- **Forge 1.20.1**: StageDesk now also runs on Forge (47 or newer), with Theatrical and Architectury API for Forge.
  Every feature is the same as on Fabric; the Forge jar is `stagedesk-forge-<version>+mc1.20.1.jar`.
- On Fabric, Architectury API (already needed by Theatrical) is now listed as a dependency of StageDesk too.
  Worlds and shows are unchanged.

## 1.4.2 (2026-11-30)

- **Cheaper to draw**: the desk and what its displays show are kept apart in video memory instead of being sent again
  vertex by vertex every frame; displays are drawn again at most ten times a second, and a desk off the screen isn't
  drawn. With a shader pack on, the desk is drawn as before.
- The server only looks through submasters that are up when keeping their positions; with 512 channels it went
  through 80 submasters for every parameter each tick.

## 1.4.1 (2026-11-29)

- The Layout Sheet and Pixel Map have a cell for every one of the 512 channels: 8 rows show at a time, the mouse wheel scrolls (also in edit mode), and the title counts the rows. Channels 121-512 no longer have to be swapped in to be seen.

## 1.4.0 (2026-11-29)

- 512 channels per desk (was 120), one for every address of the universe. The panel is unchanged: the Live table scrolls with the mouse wheel and counts `1-120 of 512`; faders still reach channels 1-120; the Layout Sheet and Pixel Map keep 120 cells, and edit mode moves any channel in.
- Shows are stored more compactly (palette references, parameters and submaster values only where set), so big shows stay well inside the network limit. Shows saved with 120 channels load as before.

## 1.3.0 (2026-11-29)

- Shift + tap multi-selects: press Shift, then tap channels on a display to add each to the selection (tap a selected one to take it out). Shift stays on until another key.
- Moving lights never jump: pan and tilt glide to every new position (about 1.5 s for a full sweep, easing out at the end), whether the move comes from a cue, a submaster, an encoder or a command. Cue times still set how long a cue's move takes.
- Submasters latch their parameters: raising a submaster that holds positions, colours or beam moves them to its values, and they stay there when the fader goes back to 0 (latest takes precedence). Only the intensity follows the fader.

## 1.2.0 (2026-11-29)

- Flexichannel: the Flexi key now chooses which channels the Live table (and its spreadsheet format) shows. Flexi steps Patched, Selected and All; Shift Flexi steps through All, Patched, Selected, Active, Manual, Show, In Use and View Channels. View Channels is a custom set kept in the order you typed it, so you can sort the table yourself. The state is saved with the desk.

## 1.1.1 (2026-11-29)

- Fix: patch addresses no longer overlap. Changing a channel's fixture type in Patch (for example to a 7-channel Moving Light) unpatches the channels whose addresses it now covers, instead of letting their dimmer levels overwrite the light's colour, pan and tilt. `Patch` on several channels lays them out back to back by footprint, and the Patch display marks any remaining overlap with OVERLAP.

## 1.1.0 (2026-11-29)

- Docs: the README, the website and the guide (getting started, FAQ) now cover both desks, with an SD-X screenshot.
- New desk: StageDesk SD-X, a larger console (8 blocks wide) on the same software, laid out like a flagship desk. It has one wide display panel with the two touchscreens, four target columns of ten keys, two playback modules of five motorised faders with lit scroll wheels and fader displays, a main playback column, the keypad with its softkey touchscreen and level wheel, eight mini encoders, and a portrait encoder screen with six large encoders.

## 1.0.0 (2026-11-29)

First stable release: every display and control of the console works.

- Displays browser: every display has a drawn pictogram icon instead of a text abbreviation.
- Effect Channels display (tab 8): every channel an effect runs on; tap to stop the effect on that channel.
- Fader Config: tap Chans to assign the selected channels to a fader at their current levels.
- Layout Sheet and Pixel Map Preview are editable: tap the title for edit mode, then select a channel and tap a cell to move it (saved with the desk).
- Color Paths: a third, user path fades through a via colour set from the Color Picker (`Cue n Path 2`).
- The User dimmer curve is kept per desk (it was shared by every desk).

## 0.1.2-beta (2026-11-29)

- Fixed a crash when drawing the desk without Sodium installed (0.1.1-beta): the Sodium support class is no longer loaded when Sodium is absent.

## 0.1.1-beta (2026-11-28)

- Fixed a crash when placing or viewing the desk with Sodium (and Iris) installed: the desk's cached drawing now accepts Sodium's fast text and vertex path. Self-test also runs with Sodium and Iris (`-Psodium=true`).

## 0.1.0-beta (2026-11-28)

- StageDesk SD-1 lighting console: submaster faders, GO/STOP-BACK playback, command keypad and two touch screens, all clicked in the world.
- Command line (`Chan 1 Thru 10 @ Full Enter`, `Record Cue 1 Time 2 Enter`, ...), live channel grid, cue list with fades, patch mode.
- Outputs a DMX universe to Theatrical fixtures on its DMX network; show is saved with the desk.
- Groups, Copy To / Move To (channels, cues, groups), Sneak, Undo, Highlight / Lowlight.
- SD-1 surface laid out like a full-size two-monitor desk: 40 faders in two rows of four groups of five with select and bump buttons, centre column with paging knob, Master button, master fader pair, Stop/Back and Go, full keypad, Grand Master and Blackout keys, level wheel in its well, two monitors on stands; Live and Playback Status display layouts.
- Mouse wheel turns the fader, master, rate or level wheel under the crosshair (not the hotbar); hover readout shows the control and its value.
- DMX network dropdown on the desk (networks you may send on); the desk keeps sending with nobody online.
- Display framework: each monitor has a tab bar (m.n Name, close x, + opens the Displays / Controls browser with every display by tab number) and an orange command line. Working displays: Channels (Table) with cue strip, PSD with softkeys, Patch (puts the command line in patch mode), Cues, Groups, Submasters, Command History (scrollable lists), Faders, Output Viewer, Virtual Keyboard, About.
- Fixture library (Dimmer, LED Fresnel, LED Panel, Moving Light, Moving Wash matching Theatrical's channel layouts, plus a Spot with gobo); typed patch with footprints, Auto Patch from the fixtures on the DMX network; Pan, Tilt, Red, Green, Blue, Focus and Gobo in the programmer, cues and fades; encoders with Intensity / Focus / Color / Beam pages on the PSD; Home.
- Palettes and presets: `Chan 1 Record CP 1 Enter`, `Chan 1 @ CP 1 Enter`, `CP 1 Enter` (selection or its own channels), Intensity / Focus / Color / Beam palettes and Presets, Copy To / Move To / Delete, and their list displays (tabs 22-26).
- Keypad laid out key for key like the reference facepanel: Displays, Address/Patch, S1-S6 softkeys, Live, Escape, Page keys, Tab, the record targets block, numeric pad, level block (+%, -%, Home, Full, Out, At, double-width Enter), Select Last / Manual / Active, Last, Next. Clear takes back the last key, Escape clears the line, `Tab 12 Enter` opens a display by tab number.
- 120 channels; tapping a channel tile selects it at once. The five-position fader selection wheel switches the 40 faders between channels 1-40, 41-80, 81-120 (direct channel control, flash, select) and fader pages 1-40 and 41-80 (80 submasters), with LEDs showing the position.
- Cues: tracking with move instructions (values track until a later cue moves them; Live tiles show manual red, tracked magenta, up blue, down green), Q Only/Track toggles cue-only mode, Record Only, Update (also `Update Q Only`), split up / down times (`Cue 5 Time 3 / 5`), Delay, Follow, Hang, Mark (move in black), several cue lists (`Cue 2 / 5`), Go To Cue Out; PSD, Cue List Index and the Live cue strip show the new columns.
- Master fader pair as a split crossfader: take a handle to 0 to load the next cue, bring A up to fade the channels going up and B the channels going down by hand; Go runs it timed. Inhibitive submasters (tap Mode in the Submasters display) limit their channels to the fader level. (On this desk, as on the reference, the cue list lives on the master pair only.)
- Effects: step (channels take turns), absolute (a parameter or colour steps through values) and relative (sine, ramp, square, circle on pan/tilt, spread across the channels); `Chan 21 Thru 24 Effect 3 Enter`, `Effect 3 Out`, Stop FX; six ready-made effects editable in the Effects display (tab 13), running ones in Effect Status (tab 6).
- Blind (edit the pending cue without touching the stage; `Cue n Enter` picks the cue), Format (spreadsheet view with all parameters), Park (`Chan 11 @ 70 Park Enter`, Park display), Macros (`Learn Macro 5 Enter` … Learn, `Macro 5 Enter`), Snapshots of the display layout, Direct Selects (groups, colour palettes, presets), Channels In Use, and show files saved in the world (File display: eight slots, Save / Load).
- Color Picker (tab 27) laid out like the reference: CIE xy chart with crosshair at the selected channel's colour, brightness bar, 2020 / 709 / ProPhoto gamut outlines, Brightest / Sort Hue / Similar / cone / Show tools, gel libraries (own names) and Standard Colors, Brightness / x / y fields; all clickable. Curves (tab 21) applied to the DMX intensity; Layout Sheet (tab 3) with channel icons coloured by their output.
- Clicking, scrolling and the hover readout reach every part of the desk, monitors included, up to 8 blocks and in any game mode; the click carries the view it was aimed with, and the server only accepts it when the desk is the first block on that line of sight (no clicking through walls).
- Part cues (`Chan 31 Thru 32 Record Cue 5 Part 1 Time 8`), focus / color / beam times (`Cue 5 Color Palette Time 6`), Query (Full, Out, Cue, Group, palette, Effect), Recall From Cue, Block, Assert, Fan (`@ 0 Thru 100`), colour Path (around the hue circle), Label with an on-screen keyboard (cues, groups, palettes), Rem Dim, Trace, Capture, Shift (Shift+Clear clears the line, Shift+Undo redoes), three softkey pages with More SK, Odd / Even / Reverse / Offset selection, palette references in cues (editing a palette updates the cues that use it), encoders showing only the selected fixture's parameters.
- Touch like the real displays: a tap on a channel tile selects it, holding right-click across tiles selects the range; tapping a group selects it, tapping a palette applies it to the selection. Every display in the browser now works: 3D View (plan of the fixtures on the universe, lit by their output), Pixel Maps and Pixel Map Preview, Show Control (cues fired by the time of day), Diagnostics, Manual, Encoder Maps, Fader Config and Fader List, Color Paths, Custom Direct Selects (channel buttons), Layout Sheet List, Lamp and ML Controls (Home, Center, Open White, Flip), Video Stream.
- Displays restyled after the reference screenshots: PSD as the full cue table (Cue, Int Up, Int Down, Focus, Color, Beam, Dur, M B A P, Fw/Hg, Link, Loop, Curve, Rate, Label, FX, Execute, Timecode) with the master fader strip; softkeys and More SK under monitor 2's command line; encoders in ML Controls; Patch and Blind in blue with BLIND in the top bar; full label keyboard (Esc, symbols, Caps, Shift, Sym, space); orange-outlined selected channel tiles; pop-up displays in magenta on the tab bar; coloured icons in the Displays browser.
- Several DMX channels as one light: RGB 3ch, Dimmer + RGB, RGB + Dimmer, Moving Head 5ch types; lights without a dimmer channel get virtual intensity (level scales the colour). Submasters keep colour and other parameters; Record then a fader's select button stores the stage on that fader. Fader Config: bump Flash / Solo / Off per fader. Direct Selects: each bank shows groups, any palette type, presets, channels, macros, effects or submasters. Curves: an editable user curve.
- Much faster drawing: the desk is drawn once and kept, and only drawn again when what it shows changes; monitor content is flat, skipped beyond 32 blocks and its text beyond 16; live updates during fades and effects every 4 ticks.
- Hold the middle mouse button while looking at the desk (deck or monitors) to zoom in; release to zoom back.
- Self-test (`-Pselftest=true`).
- Project set up: Fabric 1.20.1 mod that depends on Theatrical.
