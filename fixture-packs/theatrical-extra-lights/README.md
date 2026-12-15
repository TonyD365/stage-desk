# Theatrical: Extra Lights, StageDesk fixture pack

Profiles for the gobo heads of Theatrical: Extra Lights (Profile 3, Pro Spot, Spot Xtreme, VL6C, Iris 700, Mini Spot, Mini Scan), each with its real gobo wheel: names, DMX ranges and the mod's own gobo pictures, shown on the ML Controls Image tool. The Mac VIP and the generic 29-channel layout are already built into StageDesk.

**Download:** https://github.com/TonyD365/theatrical-stagedesk/raw/main/fixture-packs/theatrical-extra-lights.zip (or from the website: https://tonyd365.github.io/theatrical-stagedesk/fixture-packs/theatrical-extra-lights.zip). This folder is the source of that zip.

## Install

1. **Server:** put the zip, unchanged, in `config/stagedesk/packs/` (create the folder).
2. **Every player:** put the same zip in their `config/stagedesk/packs/` **and** in the Resource Packs list (`resourcepacks/`, then enable it). Then press F3+T, or restart.

The server must have the same pack as the players, otherwise a fixture missing on one side falls back to a Dimmer (shows remember the type and get it back when the pack is there). Full format and details: `docs/guide/fixture-profiles.md`.

After changing files here, rebuild the zip with `python3 fixture-packs/build.py` and commit it (CI checks it matches). The gobo pictures are from Theatrical: Extra Lights (MIT); see `NOTICE`.
