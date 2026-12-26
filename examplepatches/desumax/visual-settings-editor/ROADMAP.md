# Roadmap

Pending work, highest priority first. Remove items when done.

0. **Time the smoother taps on Max's phone: wait until Max says so** (Dec 24: "You can record this test for later, not yet").
   Released 0.1.44 (`ebcfbe1`) against `claude/smoother-animations`, Glass at Full: `python app/build_app_web.py <folder>` in a
   checkout of each, then `node tools/device/open.js <adb serial> 5 old=<folder> new=<folder>`. It needs `setprop debug.morphe.ve 1`
   (and back to 0), Morphe's settings opened again, and the phone unused for a while; it flips one Feed switch and puts it back.
0. **Heaviest taps left** (Dec 25, Glass, headless at a quarter of the speed, median longest gap; the table is in OPTIMIZATION_LEDGER.md "Priorities"):
   Original / Morphe 338 ms on Feed and 233 on Player (481 and 285 before L-28), switches 154 to 261,
   value buttons 123 to 219. Read the ledger before starting on one.
0. **Draw the new settings of Morphe 2.8.0** (Max, Dec 25: "needs to be reviewed on PC, let's do that later"): the last three lines of `WAITING` in
   `editor/tools/regress/checks/08.js`, among them five Liquid glass cards.
0. **Close pull request 50** once `claude/preview-pass-dec25` is on `main`: its catalogue lost 39 rows and is replaced.
0. **Previews follow the settings:** the maintainer's answer on the refactor proposal (one model of YouTube's screen
   parts for live scenes and stories); review the 68 single look-alikes in the engine's `records/follow.json` "maybe".
0. **Animation engine:** review the 106 decisions that differ from the editor's table, in small batches (`ENGINE_ON` switches a story on).
1. **Review the refilmed Comment font color film** (maintainer): its value pills now carry their colour.
2. **Check the Discord First line / Second line pickers** in the preview (Video title, Channel name, Title · Channel,
   Custom). Possible follow-up: placeholder chips inside the Custom text dialog.
3. **Still New, not yet reviewed**: Show unblurred thumbnails, Glass thumbnail badges, Scrub thumbnails to preview (dev.10, drawn Dec 11 evening), caption pickers and about notes, AI search type, Flying comments translation provider /
   DeepL key, Unwatched videos screen / about, All bookmarks screen.
3a. **Draw the 55 new settings of Morphe 2.7.0** (keyboard shortcuts, glass player controls, launcher actions,
   music playlists, restore home feed, transcript search...): the list is `WAITING` in
   `editor/tools/regress/checks/08.js` (dec10-every-new-morphe-setting...); take a setting off it when its story is drawn.
3b. **In the app on Morphe 2.7 the custom theme colours cannot be set**: they have no row there (the theme list's own
   dialog picks them), and `LiveSettings.meta` lists only settings with a row.
4. **Flaky check** `glide-end-no-pop` ("the glide never ended" once in a full run; passes alone).
5. **Engine findings backlog**: codecheck's known false positives (fallback-only toasts, opening < 800 ms on older stories).
6. **Release**: only through the release thread, after the round's items are approved.
7. **Dec 14 hunt, suspected by reading and not shown in a run** (each needs a failing check before any fix):
   a section fold cancelled midway may leave `overflow-anchor: none` on the list (list-glide.js; fixing it in the
   animation's `oncancel` is risky, that runs late); `guideLock` may leave `touchwait` on the list (press.js); a Glass
   thumbnail badge can keep its `fgbm7` class when its motion is cut (scenes/feed.js, cosmetic); after a Morphe row
   ran, the focus-return compare in WebEditorDialog.java (about line 1081) may list Morphe's internal, non-exported
   settings as changes; `tools/esm/waits.js` lets one listed line cover several copies; `Set.prototype.difference` and
   iterator `.map` in `liquidSync` (layout.js) need WebView 122, three versions above the rest of the code's floor.
8. **On the phone, when the next build is installed:** with the editor open, change dark mode or font size and come
   back: the editor should close with the settings screen, with no WindowLeaked line in logcat (Dec 15 fix, compiled
   only).

## Older open items (backfilled; may be stale, verify before acting)
- **Flaky or machine-dependent checks:** `card-opens-with-its-growth-right-after-back` (a few ms over budget, fails on old
  code too), `toggle-glides-land-without-a-jump`, `value-wheel-upright-beside-the-title` (font width),
  `glass-lens-bends-only-while-moving` (CI only), `glass-wheel-bend-fades-into-the-resting-number`,
  `round-7-5-pills-read-well-and-hold-still`, `lists-and-menu-nov30-1259` (Community cut at 360 in the app). Rerun a
  failing key alone before acting.
- **Phone-only reports never closed:** Startup animation duration wheel blank on the phone (not reproduced on the
  emulator); Settings button action preview moving left on the second press (asked back, no answer); colour picker cut
  off near the bottom (needs a screenshot); ghost scrolling; Glass toggle edge; black frame when returning via Recents on
  the redesign page; light sliver on quick tab taps.
- **Native pieces not yet confirmed on a phone build:** `NativeDialogMirror.Choices`, `MorpheApp.icon`, `WebEditorDialog`
  device/power state, whether Morphe's own snackbar shows above the dialog for action rows.
- **Performance:** the first unlock after opening the editor can still drop one long frame.
- **Coverage:** some sub-settings counted as "shown" may still lack their own story (Nov 25 audit listed about 47).
- **Catalogue watcher:** needs the repo setting that lets Actions open pull requests; never merge a scrambled auto branch.
- **App icon art** for YouTube's icon variants is guessed (`YT_ICON_ART`).
- **Engine:** default stories (step 7) still planned.
