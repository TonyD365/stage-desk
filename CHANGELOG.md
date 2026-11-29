# Changelog

## Unreleased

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
- Hold the middle mouse button while looking at the desk (deck or monitors) to zoom in; release to zoom back.
- Self-test (`-Pselftest=true`).
- Project set up: Fabric 1.20.1 mod that depends on Theatrical.
