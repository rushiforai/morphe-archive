# PDGA Live watchapp (Pebble)

Scores the open PDGA Live scorecard from a Pebble. Needs PDGA Live patched with the "Pebble support" patch
from this repository, and the Core "Pebble" app or microPebble on the phone.

Runs on every Pebble: aplite, basalt, chalk, diorite, emery, flint and gabbro.

## Controls

| Button | Action |
|---|---|
| Up / Down | With no score: Up sets par, Down one under par. Then +1 / -1. Below 1 clears the score. |
| Select | Next player. After the last player, moves to the next hole. PDGA Live needs a score for every player, so the watch says if one is missing. |
| Back | Previous player. On the first player, the previous hole's last player. |
| Hold Back | Exit (the scorecard stays open on the phone) |
| Hold Up / Hold Down | Previous / next hole |
| Hold Select | Menu: hole rules, messages, score conflicts, go to hole, round summary, finish on phone, resend |

Icons next to the hole number: a page if the tournament director entered notes for the hole, an envelope for
an unread message. `!` means that some changes haven't reached the phone.

Scorecards are always submitted on the phone.

## Build

```sh
pebble build
pebble install --emulator basalt
```

Message keys in `package.json` must match `PdgaPebbleProtocol.java` in `extensions/pdga-live`.
See `docs/pdga-live/plan.md` for the design.
