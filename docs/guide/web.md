# Web mirror

The web mirror shows the desk in a browser on your computer, live and exactly as it looks in game: both monitors and the deck (keys, faders, master pair, level wheel). You can click, drag, use the mouse wheel and type on it. Each Minecraft client runs its own page; nobody else can reach it.

## Open it

When you join a world the chat shows **StageDesk web mirror** with an address like `http://127.0.0.1:7711/?t=...`. Click it (or copy it into a browser). The address is only valid until you close the game: the part after `t=` is a random token that changes every start, so other web pages cannot drive your desk.

The page listens on `127.0.0.1` only (never on the network). The port is 7711; if it is taken the next free one is used (the chat shows which). To change it, edit `port=` in `config/stagedesk-web.properties` and restart the game.

## Bind a desk

A new page says **Click any desk in game to bind this page to it.** Use any desk the normal way (right-click a key or the monitors, within 8 blocks and not through a wall) and the page shows that desk. Click another desk and the page switches to it.

Once a desk is bound there are **no distance limits**: you can control it from anywhere, for example from the audience. The binding ends when you bind another desk, the desk is broken, or you leave the world. The page shows the desk only while its chunk is loaded on your client (inside your view distance); otherwise it says so.

## Use it

| Action | Does |
| --- | --- |
| Left-click | Same as a right-click in game: press a key, tap a tab, select a row. |
| Right-click | The same as a right-click with the mouse in the screen view (for example the tab menu). |
| Hold and drag | Faders, the master pair, the level wheel, colour charts and pads follow the pointer. |
| Mouse wheel | Scrolls lists and turns faders, encoders and the level wheel. |
| Keyboard | After you click the command line on monitor 1, type words as in game: Space sends a word, Enter ends the command, Backspace clears, Esc stops. |

## Separate windows

Every part has a **Pop out** button. It opens that part alone in a new browser window, scaled to fit, so you can drag it to another display and make it full screen:

- `/monitor/1` and `/monitor/2`: one monitor each
- `/surface`: the keys, faders and wheel

The windows share one binding, and each follows the desk live. Use the same address with `?t=...` as the main page.

## Limits

- The SD-X deck is mirrored; the fourth target column on its display panel is not.
- If you play on a server, the page only works for the desk you bound with a click; the server checks that you bound it.
- Clicks and typing in the page also work while the game is paused (single player pauses when its window loses focus, which it does the moment you use the browser): the desk answers at once, only the rest of the world stands still.
