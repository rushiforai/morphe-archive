# Scorecard for UDisc (Pebble watchapp)

Scores the active UDisc round from a Pebble. Needs UDisc patched with the "Pebble support" patch from
this repository, and the Core "Pebble" app or microPebble on the phone.

Runs on every Pebble: aplite, basalt, chalk, diorite, emery, flint and gabbro.

## Controls

| Button | Action |
|---|---|
| Up / Down | With no score: Up sets par, Down one under par. Then +1 / -1. Below 1 clears the score. |
| Select | Next player. After the last player, moves to the next hole. On the last hole, shows "Finish the round on your phone" and opens UDisc's final review page. |
| Back | Previous player. On the first player, the previous hole's last player. |
| Hold Back | Exit (the round stays on the phone) |
| Hold Up / Hold Down | Previous / next hole |
| Hold Select | Menu: go to hole, round summary, finish on phone, resend |

## Build

Requires the [Pebble SDK](https://developer.repebble.com/sdk/) (`pebble` tool).

```sh
pebble build
pebble install --emulator basalt
```

## Phone protocol

Message keys in `package.json` must match `UDiscPebbleProtocol.java` in `extensions/udisc`.
See `docs/udisc/plan.md` for the full protocol.
