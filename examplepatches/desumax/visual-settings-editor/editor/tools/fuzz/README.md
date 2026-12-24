# fuzz

Random sequences of what a person does in the App view, each at a random moment, with the page checked
on every frame and once it has settled (ES modules plan, phase 7). It changes no editor code: it finds
the moments where two things move or wait at once and nothing decides which one wins.

```sh
node tools/fuzz/fuzz.js                          # seeds 1-40, 40 steps each, App view at 412x896
node tools/fuzz/fuzz.js --seeds 1-400 --jobs 12  # more seeds, side by side (the PC)
node tools/fuzz/fuzz.js --replay /tmp/fuzz/seed-17.json --times 5 --shrink
```

The actions: taps on menu cards, rows, their buttons, tabs, the top bar, search and dialogs; Back from
the app (`morpheBack`); the Back key (its start, then Back or a cancel, sometimes a tap between); swipes
from the left edge (the App view turns them into the app's Back gesture, some let go early); the system's
Back gesture as the app passes it on (start, the finger's place, then Back or a cancel); scrolls; search;
waits. A seed always draws the same actions, and each seed's actions
with their times go to `<out>/seed-N.json`.

| Invariant | Fails when |
| --- | --- |
| `page-error` | the page threw |
| `menu-over` | on any frame, the menu is drawn over a screen that is neither growing out of it nor swiped away (`window.__trace`'s BAD line, app/app-pre.js) |
| `two-motions` | on any frame, two running animations animate the same property of the same element (one of them is a leftover nobody stopped) |
| `left-classes` | a motion class is still on `<html>`, or `touchwait` on any part, 3 s after the last action (cardgrow, grown, menupop, peekreset, peekback) |
| `left-motion` | a finite animation still runs 3 s after the last action (comparisons and live demos loop on purpose and are left out) |
| `belief` | once settled, the page believes the menu (or a screen) is shown and something else is drawn there |
| `nav-classes` | on any frame, the navigation's `<html>` classes are not the ones its state shows (app/nav.js, since phase 8) |
| `left-state` | the navigation is still in a motion's state (growing, a Back swipe...) 3 s after the last action (since phase 8) |

The clock is the real one, so a replay can miss a failure that depends on timing alone: `--times` plays
it several times, and `--shrink` drops actions while the same invariant still fails at least once. A replay prints each failure's details once (which element, which property, which motions).

Every bug it finds gets a regression check in tools/regress (named after the bug, with "tools/fuzz" in
its report line), which fails on the code before the fix.
