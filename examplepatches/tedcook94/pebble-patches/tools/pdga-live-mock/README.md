# Fake PDGA event

Tests PDGA Live's Pebble support without contacting PDGA. Development only: nothing here is in the released
patches. The replies are modeled on PDGA Live's own code, not recorded from PDGA's servers.

```sh
tools/pdga-live-mock/start.sh            # fresh round on a basalt emulator
tools/pdga-live-mock/start.sh chalk      # round watch
FORMAT=D TEE=3 tools/pdga-live-mock/start.sh   # doubles, starting on hole 3
LEAGUE=1 tools/pdga-live-mock/start.sh   # nine-hole league night, week 2
tools/pdga-live-mock/control.sh message A "Round 2 starts at 1:30 PM."
tools/pdga-live-mock/control.sh other Ann 4 5   # score conflict: the other scorekeeper has a 5 for Ann on hole 4
tools/pdga-live-mock/control.sh offline  # then: online
```

The arrow keys work as watch buttons in the emulator window (Left = Back, Right = Select), but the emulator
turns every hold into a short press. Use `control.sh hold select` for holds.

Run `build.sh` after changing the patch or the extension. After changing the watchapp, sideload it again in
the Pebble app.

Needs, all outside git:

- `apks/pdga-live/*.xapk`, `apks/morphe.keystore` and `apks/tools/morphe-desktop-*-all.jar` (from
  MorpheApp/morphe-cli releases)
- An Android emulator (`AVD`, default `udisc-test`) with the Core "Pebble" app, and `pdga-live.pbw`
  sideloaded in it once
- The `pebble` tool and Node.js
