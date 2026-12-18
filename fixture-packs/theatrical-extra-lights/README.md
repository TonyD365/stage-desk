# Theatrical: Extra Lights, StageDesk fixture pack

A StageDesk profile for every lamp of Theatrical: Extra Lights, in every mode, with the mod's own mode names and the channel order read from the mod's jar. **Pick the profile whose mode is the one set on the light block** (for the gobo heads: `10-Channel Mode`, `19ch - Framing Shutters` or `29ch - Profile 16bit`); the channel order differs from mode to mode. The gobo heads also have their real gobo wheel with the mod's own gobo pictures, shown on the ML Controls Image tool (29ch mode). The Mac VIP is also built into StageDesk.

The 19ch and 29ch modes drive the framing shutters, and the 29ch mode also the prism rotation and the animation wheel; this needs a StageDesk that has those parameters (an older StageDesk skips these profiles as unknown slots).

**Download:** https://github.com/TonyD365/theatrical-stagedesk/raw/main/fixture-packs/theatrical-extra-lights.zip (or from the website: https://tonyd365.github.io/theatrical-stagedesk/fixture-packs/theatrical-extra-lights.zip). This folder is the source of that zip.

## Install

1. **Server:** put the zip, unchanged, in `config/stagedesk/packs/` (create the folder).
2. **Every player:** put the same zip in their `config/stagedesk/packs/` **and** in the Resource Packs list (`resourcepacks/`, then enable it). Then press F3+T, or restart.

The server must have the same pack as the players, otherwise a fixture missing on one side falls back to a Dimmer (shows remember the type and get it back when the pack is there). Full format and details: `docs/guide/fixture-profiles.md`.

After changing files here, rebuild the zip with `python3 fixture-packs/build.py` and commit it (CI checks it matches). The gobo pictures are from Theatrical: Extra Lights (MIT); see `NOTICE`.
