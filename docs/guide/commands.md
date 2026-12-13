# Command line

StageDesk follows ETC Eos command syntax exactly. For the full command reference, see the official
[ETC Eos Family online help](https://www.etcconnect.com/WebDocs/Controls/EosFamilyOnlineHelp/en/Default.htm).
This page gives a quick start and lists what StageDesk adds or changes.
The PDF Operations Manual is a free download on [ETC's manuals page](https://www.etcconnect.com/Products/Consoles/Eos-Consoles/All-Eos-Downloads/Manuals.aspx).

Keys build a command on the command line (shown on both monitors). A number on an empty line posts `Chan`.
**Enter** runs it. **Clear** takes back the last key and never touches the stage (`Clear Sneak Enter` releases);
`Shift`+`Clear` clears the whole line. **Undo** on an empty line shows the last command, and **Enter** undoes it.

## Quick start

| Command | Does |
| --- | --- |
| `1 Thru 10 At Full Enter` | channels 1-10 to 100 % |
| `1 At 5 Enter` | channel 1 to 50 % (one digit is tens; `05` is 5 %) |
| `Group 2 At 70 Enter` | group 2 to 70 % |
| `1 At Enter` | remove the manual level |
| `Sneak Enter` | release manual values back to the cues |
| `Record Cue 5 Enter` | store the stage as cue 5 |
| `Update Enter` | put the manual values into the current cue |
| `Go To Cue 5 Enter` | go to cue 5 (`Cue 5 Enter` only selects it) |
| `1 Thru 5 Record Group 1 Enter` | record channels 1-5 as group 1 |
| `Delete Cue 5 Enter`, `Enter` | delete cue 5 (the second Enter confirms) |

## StageDesk-only commands and differences from Eos

- **Typing on the computer keyboard.** Click the command line, then type a word followed by Space
  (for example `thru`, `group`, `record`). A word that is not known shows `Do you mean ...?` on the line.
  Backspace removes the last key, Enter runs the line, and Esc stops typing.
- **`@` for At.** The command line shows `@` where Eos writes `At`, so `1 @ 50 Enter` is the same as
  `1 At 50 Enter`.
- **Screen view and mouse.** Shift + right-click a monitor to open the screen view: the camera moves in front
  of both monitors and the mouse pointer is free. Drag the Pan/Tilt pad, the colour chart and the ML sliders,
  and scroll lists with the wheel. Esc leaves the view.
- **Universes.** A show can use universes 1-64 on the desk's DMX network. A universe address is written
  `universe/address`, for example `Address 2/1 At Full Enter`. Shows saved before this change have their
  addresses converted when they are opened.
- **Output.** Each desk sends on its own DMX network, chosen on the network dropdown, and keeps its own User curve.
