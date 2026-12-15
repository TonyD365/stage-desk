# Example StageDesk fixture pack

The Theatrical: Extra Lights profiles and eight gobo pictures, in the resource pack layout StageDesk reads. See docs/guide/fixture-profiles.md. StageDesk already has these profiles built in, so loading this pack as it is only logs "already in the library"; copy it and edit it for your own lights.

Make the zip (the files must be at the top of the zip, not inside a folder):

```bash
cd examples/extra-lights-pack && zip -r ../../extra-lights-pack.zip pack.mcmeta assets
```

Put the zip in `config/stagedesk/packs/` on the server and on every player, and/or enable it in the resource pack list.
