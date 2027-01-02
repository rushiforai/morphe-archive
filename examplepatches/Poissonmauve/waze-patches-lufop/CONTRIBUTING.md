# Taking part

French or English, both are fine. / En français ou en anglais.

## What is where

| File | What it does |
|---|---|
| `lufop/exceptions.txt` | countries where Blitzer.de is paused from the start |
| `lufop/apply.py` | the lines of Forsigh's code we change, each with its reason; adds the files below |
| `lufop/RadarExtras.java` | what alerts and map need to know about the added cameras: source, limit |
| `lufop/AlertCard.java`, `AlertSound.java` | the alert: the card and the frame around the screen; when it beeps |
| `lufop/BlitzerLive.java`, `BlitzerSettings.java` | the live cameras, and their row in the settings |
| `lufop/NoWarnZones.java` | country outlines; no upkeep |
| `lufop/LufopImportActivity.java`, `LufopPatch.kt` | the import of Lufop's file, and its row in Morphe Manager |
| `lufop/SourceRows.java` | the Radarbot, Lufop and update rows |
| `lufop/LufopPage.java`, `Updates.java` | Lufop's page inside the app; this version next to the newest one. Google Maps uses them too |
| `lufop/pick.py` | which Forsigh version stable and dev get |
| `lufop/blitzer.py`, `blitzer.txt` | address and headers, followed from v1rtu0s/morphe-googlemaps-blitzer |
| `lufop/health.py` | asks the real servers |
| `lufop/watch.py` | twice a day, looks for what is broken; a failed check on the pull request of the branch `watch` then wakes Claude. Keep that one open |
| `lufop/news.py` | once a week, lists what is new at Forsigh's and v1rtu0s's, in the log of the News workflow |
| `lufop/circuit.py` | makes a test drive on real roads, past real cameras, to replay on a phone (README, "Test it without driving") |
| `lufop/test/` | the tests; `Checks.java` drives Forsigh's real code past cameras, and along the whole drive of `circuit/` |

Forsigh's code is never copied here. When it changes and one of our lines no longer fits, `apply.py` names it: adapt that
entry of `EDITS`, nothing else.

## Change something

1. Open a pull request against `main`. The build and all the tests run on it, with the Forsigh version of
   each channel; nothing is published.
2. Write what users will notice as a line `feat: ...` or `fix: ...` in the commit message: it goes into the changelog.
3. Something new gets a check in `Checks.java` or `test_scripts.py`.

Quick tests, without Android: `python3 -m unittest discover lufop/test` and `python3 lufop/health.py`.

`patches-bundle.json`, `patches-list.json`, `CHANGELOG.md` and the `dev` branch are written by the build.

## For the maintainer

- **Waze is broken and Forsigh has the fix:** Actions → Build → Run workflow → tick "Urgent". Stable gets it at once.
- **A Forsigh version is bad:** put the label `blocker` on an open issue. Stable keeps the version it has until the issue is
  closed.
- **A bad release is out:** revert the commit; the next version replaces it within minutes.
