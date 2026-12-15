# Example show

A short three-cue show for a stage with ten Theatrical LED Fresnels on universe 0 and two moving
lights at addresses after them.

1. **Hang the rig.** Hang and address the Theatrical fixtures on one DMX network.
2. **Place the desk and choose the network** in the palm-rest dropdown.
3. **Patch.** Press `Patch` and patch the fixtures by hand (`1 Thru 10 @ 1 Enter`).
   Press `Live`.
4. **Groups.** `1 Thru 10 Record Group 1 Enter` (front wash), `11 Thru 12 Record Group 2 Enter`
   (movers).
5. **A colour palette.** `Group 1 Enter`, open the Color Picker (`Tab 27 Enter`) and tap a warm
   amber, then `Record CP 1 Enter`. Tap a deep blue, `Record CP 2 Enter`.
6. **Cue 1, preset look.** `Group 1 @ 30 Enter`, `@ CP 2 Enter`, then
   `Record Cue 1 Time 5 Enter`.
7. **Cue 2, scene.** `Group 1 @ Full Enter`, `@ CP 1 Enter`, `Group 2 @ 80 Enter`, then use the
   ML Controls encoders to point them. `Record Cue 2 Time 3 Enter`.
8. **Cue 3, the movers wave.** `Group 2 Effect 2 Enter` (pan/tilt circle), `Group 1 @ 50 Enter`,
   `Record Cue 3 Time 2 Follow 10 Enter`, then `Record Cue 4 Time 8 Enter` after
   `Group 1 @ Out Enter` and `Effect 2 Out Enter` for a fade to black ten seconds later.
9. **Clear and rehearse.** `Release` (or Clear on an empty line), `Cue Out Enter`. Press **GO**
   to step through. Stop/Back goes back. To fade a cue by hand, take the master pair down and up.
10. **Save.** Open the Browser (`Displays` > `Browser`, File) and save the show to a slot.

Use the PSD (monitor 2) to check times while you run. `Blind` lets you fix the next cue without
anyone in the audience seeing.
