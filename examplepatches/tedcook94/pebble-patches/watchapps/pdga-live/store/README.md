# Store listing assets

Used when publishing to the Pebble app store. See `watchapps/udisc/store/README.md` for how publishing and
releases work; both watchapps use the same workflow.

| File | Shows |
|---|---|
| `screenshots/<platform>_1.png` | Scoring a hole mid-round |
| `screenshots/<platform>_2.png` | Hole rules |
| `screenshots/<platform>_3.png` | Message from the tournament director |
| `screenshots/<platform>_4.png` | Score conflict |
| `screenshots/<platform>_5.png` | Round summary |
| `icon_small.png` (80×80), `icon_large.png` (144×144) | Store icons, from PDGA Live's app icon |

Listing: https://apps.repebble.com/b36795f1604b4f56b8e764bc. The release workflow publishes later versions to it.

It was created with (from `watchapps/pdga-live`, after `pebble login`):

```sh
pebble publish --pbw build/pdga-live.pbw --name "Scorecard for PDGA Live" \
  --description "$(cat store/description.txt)" --category tools \
  --icon-small store/icon_small.png --icon-large store/icon_large.png \
  --source https://github.com/tedcook94/pebble-patches \
  --screenshots store/screenshots/*.png --release-notes "$(cat store/release-notes.txt)"
```
