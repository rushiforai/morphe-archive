# Optimization ledger

Every bottleneck investigated for speed, kept or not. Read it before starting on one, and add to it while working, not
afterwards. Asked for by Max on Dec 25; the look and the motion stay as they are, only their cost may change.

## Rules
- **Before an investigation:** search this file and FAILED_APPROACHES.md for the interaction and the cause. Go on only if something has
  changed since, and write down what.
- **One entry per bottleneck**, with all eight fields. A field that was not measured says "not recorded", never a guess.
- **A gain counts only if measured:** old and new in turn, same machine and settings, median and number of runs. Name where: headless,
  emulator or phone. A gain in one is no claim about another.
- **Visual equivalence covers motion too:** screens at rest and the course of every motion (stepped clock, side by side, duration and
  curve), in Glass, Morphe and Original. No equivalence, no "retained".
- **After every retained change:** measure the priorities again, reorder them and date the table. Also measure again the retained entries
  that share its code, so that a later change does not quietly undo an earlier one.

## Priorities
**Last measured Dec 26, 0.1.49.** Glass, dark, headless, warm, longest gap between frames, medians of 6 to 8 at a quarter of the speed and 8 at full speed (60 Hz: 17 ms is the least). The
same files differ by up to 30 % within a run and by two times between runs (Player switch 80 and 235 ms), so the order below row 1 is not proven, and a comparison with an older table
says nothing. **At full speed no tap on a settled screen loses more than one frame.** Nothing here was timed on a phone.
After L-33, L-34, L-35, L-38 and L-40 were built (Dec 26, branch `claude/speed-fixes-dec26`) all taps of the table were timed again, old and new in turn, 8 pairs at both speeds: no
settled tap got slower. Fold looked 30 % slower with 8 pairs and was not with 24. Rows 1 and 2 have the new figures, from a busy PC, so they are not comparable with the rows below;
the order is unchanged, as the others did not move.

| # | Interaction | Quarter speed | Full speed | Known so far |
| --- | --- | --- | --- | --- |
| 1 | A tap or scroll while a screen is still being drawn | tap 369 to 530 ms (before: 770, 895) | tap 44 to 53 ms (81, 95) | L-34, L-40: built |
| 2 | Many settings at once (emulator) | not measured | 300: 179 ms (before: 822) | L-38: built |
| 3 | Value buttons | Shorts 260, Quality 215, Search bar 155, Miniplayer 147, SponsorBlock 116 ms | 20 to 30 ms | No large piece; fitting the pills is 44 ms of Quality |
| 4 | Original / Morphe, list drawn | Feed 223, Player 170 ms | 26, 25 ms | L-28 |
| 5 | Tab, fold, opening a card | Niconico 234, fold 205, cards 193 ms | 19 to 25 ms | |
| 6 | Switches, list drawn | 80 to 235 ms | 22 to 27 ms | L-41 |
| 7 | Previews (main thread per second, not a gap) | median 183 ms, heaviest 817 | 49 to 153 ms in the two timed | L-36, L-37; L-35 (after a preview) built |
| 8 | Scrolling a drawn list | 17 ms a frame, one of about 30 | no late frame | L-33 (its length) built |

First opening since YouTube started (emulator, another measure, so not ranked above): first frame 260 ms after L-30, 672 before; the growth itself is not judged there (L-31).

## Entry form
    ### L-nn · Title · date · RETAINED / REJECTED / OPEN
    - **Interaction:**
    - **Baseline:** value, version, where, runs
    - **Suspected cause:**
    - **Evidence:** confirms or rejects the cause, and how
    - **Solution:**
    - **Result:** value, same conditions as the baseline
    - **Visual equivalence:** what was compared, and the outcome
    - **Decision:** and why; check that guards it

## Entries carried over from before Dec 25
From STATUS.md and FAILED_APPROACHES.md, which hold the details. These figures were not measured again for this ledger, and come from different
versions, so do not compare them with one another.

"Motion audit" is the comparison of Dec 25: about 45 motions of 0.1.41 and 0.1.46's branch, filmed side by side in three designs, dark and light. It was made for the release
as a whole; which motion belongs to which entry was not recorded.

### L-01 · Drawing programs built during a first tap · Dec 24 · RETAINED
- **Interaction:** the first tap of each kind after a fresh start.
- **Baseline:** 0.1.44, new browser each time, menu at rest 16 s, programs built: Niconico comments 51, a card 22, Seekbar tab 37, Back 21.
- **Suspected cause:** the graphics side builds each drawing program on its first use, in the middle of the motion.
- **Evidence:** confirmed. 51 on the first tap, 8 to 13 on the second, 4 to 7 later; the page's own work is the same each time.
- **Solution:** `web/js/rehearse.js` runs unseen copies of the real screens through the real motions while the page rests.
- **Result:** Niconico comments 7, a card 0 to 4, Seekbar tab 5 to 8, Back 9. Emulator, five fresh starts, longest pause on Niconico comments
  197 (0.1.45) to 100 ms.
- **Visual equivalence:** motion audit.
- **Decision:** retained. Hand-made samples were tried first and rejected: 51 to 29 only.

### L-02 · A switch redraws cards that did not change · Dec 24 · RETAINED
- **Interaction:** a switch on Feed, Player or Miscellaneous.
- **Baseline:** headless, quarter speed, medians of 14: Feed 181 ms, Player 127 ms.
- **Suspected cause:** headings, notes and locked cards were always made new.
- **Evidence:** confirmed. On Feed 30 cards were made and 1 had changed; Player 9, Miscellaneous 10.
- **Solution:** a card is kept when its markup is the same (`paintList`, `cardKey`).
- **Result:** Feed 149 ms, Player 75 ms; one card made in all three.
- **Visual equivalence:** place, size and 15 style properties on 28 sections in three designs: no difference. Motion audit.
- **Decision:** retained. `dec24-a-switch-draws-only-the-cards-it-changed`.

### L-03 · Style rules that end in "any part" · Dec 24 · RETAINED
- **Interaction:** taps on switches, tabs and Original / Morphe.
- **Baseline:** headless, quarter speed, medians: Feed switch 257 ms, SponsorBlock 213, Flying comments 163, Original / Morphe 454.
- **Suspected cause:** three rules made the browser style whole cards and groups again at every tap.
- **Evidence:** confirmed by the number of parts styled per tap.
- **Solution:** the rules name their parts; new cards get their marks before the first style pass; only toggles on the screen glide.
- **Result:** 194, 163, 131 and 345 ms.
- **Visual equivalence:** 28 sections at rest, three designs: the same. Of 96 filmed glass presses 66 the same; the tabs differ as much between two
  runs of the old code, the Original / Morphe pill by a one-pixel line while it moves. Motion audit.
- **Decision:** retained. `dec24-a-tap-styles-only-what-it-changed`.

### L-04 · Closing search draws the whole screen in one step · Dec 24 · RETAINED
- **Interaction:** closing search on a long screen.
- **Baseline:** headless, quarter speed, medians of 5, longest frame on Feed: 412 ms, after typing 525.
- **Suspected cause:** every card drawn in one frame.
- **Evidence:** confirmed by the result.
- **Solution:** first page first, the rest after, as in a tab switch (`setSearch`, `drawTab`).
- **Result:** 214 and 152 ms. Back to the menu 283 to 254, within the noise.
- **Visual equivalence:** motion audit; no separate comparison recorded.
- **Decision:** retained, with a check in `tools/regress/checks/26.js`.

### L-05 · First opening of a dropdown waits for the graphics chip · Dec 24 · RETAINED
- **Interaction:** first opening of Niconico comments, Live chat translation, SponsorBlock.
- **Baseline:** 0.1.43 plus fixes, emulator, two runs each, longest stall: 94 to 123, 84 to 109, 84 to 116 ms.
- **Suspected cause:** the glass's bend maps were read back from canvases of the graphics chip.
- **Evidence:** confirmed. 83 of about 100 ms were that wait.
- **Solution:** the canvases stay in memory (`willReadFrequently`); lock openings off the screen are not played.
- **Result:** 36 to 44, 55, 45 to 51 ms.
- **Visual equivalence:** liquid maps identical, lens maps at most 1 of 255 levels off.
- **Decision:** retained, with a check in `tools/regress/checks/25.js`. Fonts were suspected too and rejected: 1 to 2 ms on Android.

### L-06 · The whole screen styled again for a change of one part · Dec 23 · RETAINED
- **Interaction:** opening a card, changing tab.
- **Baseline:** 0.1.42, headless, CPU 4x slower, medians: tap to first moving frame Feed 363 ms, App 359; longest stall of a tab tap 266.
- **Suspected cause:** broad selectors, an inherited property, and the list built from nothing in every tap.
- **Evidence:** confirmed. 1444 parts styled up to three times in one tap on Feed.
- **Solution:** classes on the parts themselves; the next screens drawn ahead at rest (`web/js/ready.js`).
- **Result:** 174, 247 and 121 ms. On the emulator frames per tap and the longest pause were not measurably better.
- **Visual equivalence:** every screen drawn ahead compared with the one its tap draws. Motion audit.
- **Decision:** retained, with checks in `tools/regress/checks/24.js`.

### L-07 · Screens painted two or three times per tap · Dec 23 · RETAINED
- **Interaction:** opening a card, Back.
- **Baseline:** 0.1.42, headless, Glass, pieces painted: Feed 64, Player 49, Back 87.
- **Suspected cause:** layers changed place at the start and the end of a motion.
- **Evidence:** confirmed by the paint counts.
- **Solution:** `will-change: opacity` in place of `transform`; the backdrop on a part of its own.
- **Result:** 36, 28 and 36. Tabs and switches unchanged.
- **Visual equivalence:** black round corners found and fixed (opacity ends at .999). Motion audit.
- **Decision:** retained, with checks in `tools/regress/checks/24.js`.

### L-08 · A fold draws the whole list again · Dec 23 · RETAINED
- **Interaction:** folding a section.
- **Baseline:** 0.1.42, 332 tiles drawn per fold, and a blank frame in every emulator film.
- **Suspected cause:** all cards shared one layer. The arrow's layer and the refit at the end were suspected first.
- **Evidence:** confirmed; the first two rejected, as the blank stayed in 6 of 6 films without them.
- **Solution:** each card has a layer from when it is drawn (base.css `#list`).
- **Result:** 44 to 90 tiles, 0 blanks in 6 films. Time not recorded.
- **Visual equivalence:** motion audit.
- **Decision:** retained, with a check in `tools/regress/checks/23.js`.

### L-09 · A group's glass edge drawn anew in every frame of a fold · Dec 24 · RETAINED
- **Interaction:** Flying comments and Ghost mode, on and off, Glass at Full.
- **Baseline:** emulator, medians of 4 taps, longest pause: Flying comments on 199 ms, off 142; Ghost mode 149 or 158, off 120.
- **Suspected cause:** one box as tall as the group; also glass prepared ahead between the frames of a motion.
- **Evidence:** traces of 214 taps: late frames wait for drawing, hardly ever for the page's code.
- **Solution:** two parts of a fixed size (glass.css); preparation waits for `stillMoving()`.
- **Result:** Flying comments 117 and 129 ms. Ghost mode: no difference. The two changes were not measured apart.
- **Visual equivalence:** a few pixels where the sides meet the bottom corners; the parts' overlap corrected on Dec 25. Motion audit.
- **Decision:** retained.

### L-10 · Screens drawn ahead start too late · Dec 24 · RETAINED
- **Interaction:** a tab tapped soon after its screen opened.
- **Baseline:** ready about 1.6 s after opening; 64 and 57 style passes per tab tap on GitHub, limit 50.
- **Suspected cause:** after any motion the preparation waited its whole rest again, a side effect of L-09.
- **Evidence:** confirmed by the check that failed on both pushes.
- **Solution:** it looks again after 150 ms (`getReady`).
- **Result:** about 0.8 s, 33 style passes.
- **Visual equivalence:** no drawing changed.
- **Decision:** retained. `tab-tap-lays-out-the-row-a-few-times`.

### L-11 · Drawing a card's list · Dec 22 · RETAINED
- **Interaction:** opening a card.
- **Baseline:** 166e897, headless, 7 paired runs, median `renderList`: Feed 16.4 ms, Watch page 13.3, Playback 11.0, Player 13.0.
- **Suspected cause:** too many cards laid out on the first page, marks removed later, the old list measured, lookups repeated.
- **Evidence:** Watch page laid out six cards too many, down to 2545 px on an 861 px screen.
- **Solution:** six small changes, (a) to (f) in STATUS.md.
- **Result:** 13.4, 8.5, 8.1 and 10.5 ms.
- **Visual equivalence:** all tabs of six cards place by place, and pixels, in Glass Full and Original.
- **Decision:** retained.

### L-12 · Live blurs and layers at rest · Dec 24 · RETAINED, gain not timed
- **Interaction:** Ambient mode tab; any screen with number wheels.
- **Baseline:** two page-wide live blurs; 33 wheel layers on Ambient mode, 61 on Flying comments.
- **Suspected cause:** blurs drawn live, and one layer per number.
- **Evidence:** counted in layers and blurs. Headless frame times did not differ.
- **Solution:** one quarter-size picture per blur value; one layer a wheel, and only while it turns.
- **Result:** layers and blurs gone. Time not recorded, so no claim of speed.
- **Visual equivalence:** the light at most 16 of 255 levels off. Motion audit.
- **Decision:** retained.

### L-13 · Reading sizes in one pass; the whole list's markup at once · Dec 22 · REJECTED
- **Interaction:** opening a card.
- **Baseline:** headless, 5 paired runs: Feed 14.2 ms.
- **Suspected cause:** reads and writes in turn; one `innerHTML` per card.
- **Evidence:** rejected by the result.
- **Solution:** one pass for the reads; one markup for the list.
- **Result:** 14.5 and 14.9 ms; Watch page and Player within .2 ms.
- **Visual equivalence:** not recorded.
- **Decision:** rejected, no gain.

### L-14 · The glass's word copies and repeated lens deals · Dec 24 · REJECTED
- **Interaction:** quick taps on a value button.
- **Baseline:** headless, quarter speed: 730 and 941 ms of work.
- **Suspected cause:** copies built again at each tap.
- **Evidence:** rejected. A value tap costs the same in Original as in Glass.
- **Solution:** build once, skip repeats.
- **Result:** 717 and 946 ms.
- **Visual equivalence:** not recorded.
- **Decision:** rejected, no gain.

### L-15 · The small motions of a value tap · Dec 24 · REJECTED
- **Interaction:** a value button.
- **Baseline:** headless, 62 layouts per tap.
- **Suspected cause:** the thumb's width motion, the ring on the preview, the row's colour.
- **Evidence:** rejected: stubbing them out gave fewer layouts but no less work.
- **Solution:** leave them out.
- **Result:** 43 layouts, main-thread work unchanged.
- **Visual equivalence:** none, motions were missing; tried only as an upper limit.
- **Decision:** rejected.

### L-16 · Measuring only the changed cards after a tap · Dec 24 · REJECTED
- **Interaction:** taps on Player, Comments, Feed.
- **Baseline:** headless, quarter speed: 923, 576 and 961 ms.
- **Suspected cause:** `fitLines` measures the whole list.
- **Evidence:** partly confirmed: leaving the pass out gives about a tenth, the most it can ever give.
- **Solution:** a set of touched cards.
- **Result:** 927, 567 and 881 ms.
- **Visual equivalence:** not recorded.
- **Decision:** rejected, too little for the bookkeeping.

### L-17 · Drawing a card's screen while the finger rests on it · Dec 23 · REJECTED
- **Interaction:** opening a card.
- **Baseline:** emulator, 8 films, Feed: growth starts 271 ms after the lift.
- **Suspected cause:** the screen is drawn only after the click.
- **Evidence:** the WebView holds timers back while a finger is down, 148 to 203 ms.
- **Solution:** `quickSection` 40 ms after `pointerdown`.
- **Result:** 405 ms, slower.
- **Visual equivalence:** not recorded.
- **Decision:** rejected. L-06 draws the screen ahead at rest instead.

### L-18 · Smaller ideas without gain · Dec 21 to 24 · REJECTED
- **Interaction:** folds, card openings.
- **Baseline:** not recorded, but for leaving the menu state straight for the growth: 133 ms of scripts (best of 5, CPU 4x slower).
- **Suspected cause:** layers and class changes in the tap.
- **Evidence:** rejected by comparison in turn.
- **Solution:** `will-change: opacity` on a fold's groups; hiding glass copies on lock doors; promoting clip paths or the cards after a fold;
  larger batches near the page's end; `menu` straight to `growing`.
- **Result:** no clear gain; the last one slower, 204 ms.
- **Visual equivalence:** not recorded.
- **Decision:** rejected.

### L-19 · Speed gained by a shorter or plainer motion · Dec 22 to 25 · REJECTED
- **Interaction:** quick glass taps, a card's opening spring, a search result, a tap during Back, a tapped button's shade.
- **Baseline:** the motions of 0.1.41.
- **Suspected cause:** the motion itself was taken as the cost.
- **Evidence:** the motion audit found them changed; Max saw the missing glass himself.
- **Solution:** glass left out under 100 ms, a direct draw of a search result, shorter slides.
- **Result:** faster, but a different look. Giving a search result its slide back costs about 250 ms.
- **Visual equivalence:** failed.
- **Decision:** rejected and put back in 0.1.46. `dec24-a-quick-tap-on-a-glass-control-plays-the-full-glass`,
  `dec25-speed-work-leaves-the-motions-as-they-were`.

### L-20 · Keeping each card's finished markup between visits · Dec 22 · OPEN, not tried
- **Interaction:** opening a card again.
- **Baseline:** not recorded for this idea.
- **Suspected cause:** the same markup is built at every visit.
- **Evidence:** none; estimated at about 3 ms on Feed and App.
- **Solution:** a store of finished cards.
- **Result:** none.
- **Visual equivalence:** at risk: a card's text depends on a dozen things besides its value, and one forgotten shows an old state.
- **Decision:** left alone; the risk is larger than the estimated gain.

## Entries of the pass of Dec 25
Baseline is the unchanged 0.1.46, always run beside the change (`editor/tools/bench/bench.js`, old and new in turn). None of it was measured on a phone.

### L-21 · Nothing is made ready on a display faster than 60 Hz · Dec 25 · RETAINED
- **Interaction:** every first tap after opening the editor, until a card has been opened once.
- **Baseline:** 0.1.46, start with saved settings, menu untouched, screens drawn ahead / motions rehearsed after 11 s. PC at 60 Hz 5 / 13, at 240 Hz
  0 / 0. Emulator (WebView 145) at 60 Hz 5 / 14, at 120 Hz 0 / 0. So L-01 and "drawn ahead" did nothing on a 120 Hz display.
- **Suspected cause:** the preparation asks for 10 ms of idle time, and at 120 Hz a frame is 8.3 ms.
- **Evidence:** confirmed, with a second cause below it. Idle time is one frame at most only while something asks for frames, and the resting menu always did: a
  transition still running on the screen as the menu covers it (`content-visibility: hidden`) is finished but never removed, 5 to 27 of them.
  With them cancelled an idle moment has 50 ms again. Opening the screen then starts the same transitions as before. Separately, a hidden part shown
  faintly on the covered screen stopped the drawing ahead, while the rehearsal counted its screens as shown.
- **Solution:** `getReady` (app-post.js) cancels finished transitions of the covered screen, and asks for 60% of a frame where that is less than 10 ms;
  `readyDraw` keeps the faint parts aside instead of giving up. Beside a selected setting it still asks for the whole 10 ms: a review the same day
  showed that whole screens were otherwise made ready between the frames of the playing preview, which 0.1.46 never did at 120 Hz.
- **Result:** PC at 240 Hz 5 / 13, emulator at 120 Hz 5 / 14, as at 60 Hz. First tap 4 s after a start, PC at full speed, 240 Hz, 5 pairs, longest frame:
  Feed 83 to 22 ms, Player 86 to 14 ms; the press itself unchanged within the noise. Measured again on the final code, 8 pairs: Feed 102 to 25, Player
  100 to 17 ms; first changed frame on Feed 53 to 19 ms. The price is work at rest: 60 and 83 ms more main thread time in the 900 ms after that tap
  and about 350 ms in the second that follows, one screen per idle moment, stopped by a touch.
- **Visual equivalence:** see "The whole pass of Dec 25" below.
- **Decision:** retained. `dec25-screens-are-made-ready-on-a-fast-display-too`, `dec25-nothing-is-made-ready-beside-a-playing-preview-on-a-fast-display`. Not kept: a rule against drawing under a resting finger; the
  browser gives no idle time while a finger is down, so it did nothing.

### L-22 · The glass's word copy and an unpicked button read and write in turn · Dec 25 · RETAINED
- **Interaction:** the first frame of a press on a value button, a tab or the Original / Morphe switch in Glass.
- **Baseline:** 0.1.46, headless, quarter speed, one traced tap on Search bar: 96 ms in the finger-up event, 39 ms of it forced style and layout.
  `lensCopyOf` forced layout up to 5 times per copy, about 3.5 ms; `lqUnpick` forced style 5 times per button, 4.3 and 4.4 ms.
- **Suspected cause:** each reads a size or a computed style after writing one, so the browser works the page out again for every property.
- **Evidence:** confirmed by the trace's own code lines.
- **Solution:** both read everything first and write afterwards (`layout.js`, `liquid.js`).
- **Result:** headless, quarter speed, ten taps on Search bar: `lensCopyOf` 14.6 to 9.3 ms and `lqUnpick` 11.6 to 7.4 ms of forced work, the finger-up event 126 to
  111 ms (one run each). Whole taps, 10 pairs: style passes 10 to 16% fewer (value_look 138 to 117), layouts 7 to 21% fewer with L-23. Times: no clear difference.
- **Visual equivalence:** see "The whole pass of Dec 25" below.
- **Decision:** retained: the same values are written, with less work. L-14 rejected drawing the copies less often; this keeps them all.

### L-23 · The list is fitted again for the glide's own marks · Dec 25 · RETAINED
- **Interaction:** a value button, all designs.
- **Baseline:** 0.1.46, 5 pairs, quarter speed, layouts per tap: Search bar 74, Miniplayer 100, Quality 65, SponsorBlock 80.
- **Suspected cause:** the gliding colour adds and removes its layer and classes; the list's observer took that for new content and ran `fitLines` over
  the whole list when it landed and once more after.
- **Evidence:** confirmed: those passes changed nothing.
- **Solution:** `glideDraws` in `list.js`, beside `wheelDraws`: the cards are still noted as touched, only the extra pass is left out.
- **Result:** layouts 65, 94, 59 and 73 (together with `lensCopyOf` of L-22). Times: no clear difference.
- **Visual equivalence:** see "The whole pass of Dec 25" below.
- **Decision:** retained as needless work removed. No gain in time is claimed.

### L-24 · A listener stays behind after every change · Dec 25 · RETAINED
- **Interaction:** long use; every change of a setting.
- **Baseline:** 0.1.46, 100 changes in Glass: listeners 210 to 312, elements steady at 2,987, heap 7.9 to 9.6 MB.
- **Suspected cause:** `holdRow` (select.js) waits for a touch, a pointer or a wheel, each removed only once it has fired. A phone never sends a wheel.
- **Evidence:** confirmed: one listener per change.
- **Solution:** the three share one `AbortController`, ended with the hold.
- **Result:** 40 changes: listeners 210 to 252 before, 210 to 210 now; elements and heap the same (9.3 and 9.2 MB).
- **Visual equivalence:** see "The whole pass of Dec 25" below.
- **Decision:** retained. `dec25-a-change-leaves-no-listener-behind`, which fails on 0.1.46.

### L-25 · Buttons of equal width but another height had no bend picture ready · Dec 25 · RETAINED
- **Interaction:** the first press on some single buttons in Glass.
- **Baseline:** 10 screens, 891 glass controls: 14 without a picture made ahead; the picture takes about 4 ms at full speed, during the press.
- **Suspected cause:** `liquidWarm` skips a button whose width it has seen, whatever its height.
- **Evidence:** confirmed for buttons of 318 x 34, 309 x 32, 299 x 34 and 299 x 32.
- **Solution:** width and height are compared.
- **Result:** 6 s on each of 10 screens, two runs each: 14 and 14 of 607 controls without a picture before, 11 and 4 now. The buttons of 318 x 34 and 309 x 32
  were missing in both runs before and in none now. With 1.8 s per screen the count says nothing: the pictures are still being made. Not timed: about
  4 ms of one press each. Left: a few pills whose words stand at another distance from the rim, and one button of 318 x 32 on Feed.
- **Visual equivalence:** see "The whole pass of Dec 25" below.
- **Decision:** retained.

### L-26 · Original / Morphe restyles the whole page · Dec 25 · REJECTED, then OVERTURNED by L-28
- **Interaction:** the Original / Morphe switch; the slowest tap of the editor.
- **Baseline:** 0.1.46, Feed, headless, quarter speed: 276 ms in the finger-up event.
- **Suspected cause:** the page's colours change.
- **Evidence:** confirmed: one style pass over 1,759 elements, 98 ms, because the app's own background really goes from #000000 to #0f0f0f and every part
  inherits it; the text of the new cards 35 ms.
- **Solution:** none that keeps the look. Only fewer parts on the page would help.
- **Result:** not applicable.
- **Visual equivalence:** not applicable.
- **Decision:** left alone. The largest remaining cost of a single tap.

### L-27 · Smaller ideas of Dec 25 · REJECTED
- **Interaction:** taps in general.
- **Baseline:** as L-22.
- **Suspected cause:** repeated work seen in the traces.
- **Evidence:** each was measured before writing a fix:
  - *Not drawing the preview when it would come out the same:* of 28 changes made again, 7 were truly identical, and the drawing is about 2 of 29 ms at full speed.
  - *The glass's reads in every frame:* they come first in their frame, so they are the layout the frame needs anyway; under 1 ms at quarter speed.
  - *One shared frame loop for ring, glass and unlock lens:* saves at most one pass, 1 ms at quarter speed, and needs a scheduler.
  - *No drawing ahead under a resting finger:* the browser gives no idle time while a finger is down, so the rule did nothing.
- **Solution:** none kept.
- **Result:** below what can be measured, or none.
- **Visual equivalence:** not applicable.
- **Decision:** rejected. Known and left: a switch tapped while Original is shown draws the screen twice (`select.js`, `setMode` then `afterChange`); rare, and
  joining the two could change how cards fold.

### L-28 · Original / Morphe hands its colour only to what shows it · Dec 25 · RETAINED (overturns L-26)
- **Interaction:** the Original / Morphe switch.
- **Baseline:** `ca10fae`, Glass, dark, headless, quarter speed, warm, 24 pairs, medians: longest gap Feed 485 ms, Player 283 ms; tap to first new frame 649 and 394 ms.
- **Suspected cause:** L-26 took the restyling of the whole page as unavoidable because the background really changes. But only a few boxes paint that colour.
- **Evidence:** confirmed. In a trace five colour variables written on `html` and `.phone` have 1,775 to 1,789 parts styled in one pass on Feed, 954 to 966 on Player. A stub without
  those writes was 36 % (Feed) and 32 % (Player) shorter: the ceiling. Second cause: each of 21 redrawn toggles got its width after the list had been laid out, so it was laid out again.
- **Solution:** `--page` and `--app-bg` are registered as not inherited. One style rule (`pageRules`, layout.js) writes them on the boxes that paint them, a second one writes `--m-bg` and
  `--yt-bg` on `.stick` and the list's swatches. Pseudo-elements take theirs with `inherit`. A redrawn card's toggles take over the width they had (`paintList`), except in hidden rows.
- **Result:** the first pass styles 162 to 175 parts. Same conditions and runs: longest gap Feed 485 to 338 ms (pairs -143 [-174, -93]), Player 283 to 233 (-45 [-106, -2]); tap to frame
  649 to 503 and 394 to 344. Two more sets agree: 10 pairs, 457 to 374 and 301 to 189; light YouTube, 8 pairs, 460 to 381 and 354 to 213. Full speed, 12 pairs: 46 to 34 and 33 to 26.
  This PC's screen at 240 Hz, 8 pairs: 51 to 34 (-9 [-26, -1]), Player 31 to 27, not certain. The width alone, 36 pairs, Feed: 484 to 444 (-42 [-57, -32]).
  Morphe and YouTube designs: no clear difference, their cards use the changed colours too. All other taps, 10 pairs: no harm; Niconico and Search looked slower and were not with 24.
  Script time is 16 to 33 ms higher at quarter speed and equal at full speed; not traced further, the main thread's total is the same.
- **Visual equivalence:** the switch both ways, every 16 ms, 36 combinations (three designs, dark and light, own colours, App and web), 1,656 frames, and every part's place and colours
  at the end: nothing beyond what `ca10fae` shows against itself. `equiv` at 412x896, App and web, 12,168 captures, three rounds: no picture differs beyond chance; the ones that kept
  coming (the demo's hand a step earlier or later, a title that fits or not) were drawn up to 16 more times per version and appear in both. Frames and animation check were repeated on the final code:
  no failure at 412x896 and 360x740; one light Glass frame (Seekbar, 96 ms) has two forms, 7 of 18 draws before and 2 of 18 after.
- **Decision:** retained. Guarded by `dec25-original-morphe-styles-only-what-shows-it` (fails on `ca10fae`) and `dec25-every-box-that-paints-the-page-has-its-colour`: a new box that
  paints the page must be named in `pageRules`.

- **Later (Dec 25):** the switch no longer changes the page's colour or the list at all (DECISIONS.md), so its figures above are out of date. The rules stay for a change of
  background, and `dec25-original-morphe-styles-only-what-shows-it` now covers the switch and that change. Not measured again.

### L-29 · The same for the card colours of the Morphe and YouTube designs, and bullets kept between draws · Dec 25 · REJECTED
- **Interaction:** Original / Morphe.
- **Baseline:** as L-28.
- **Suspected cause:** those designs mix their card colours from the background, so the whole page is styled again there. And bullet lists are packed anew on every redrawn card.
- **Evidence:** confirmed for the colours (329 of 2,196 parts use them in Morphe, 209 in YouTube), not for the bullets.
- **Solution:** tried in copies: the colours through a rule on 68 selectors; the packed bullets moved over to the new card.
- **Result:** colours: YouTube Feed, 9 pairs, 472 to 407 ms (-76 [-135, -25]), Morphe Player 375 to 363, no clear difference: a part named by a rule costs about four times
  what a part costs that only inherits. Bullets, 36 pairs: 449 to 443, no clear difference.
- **Visual equivalence:** not compared.
- **Decision:** rejected. More than 60 rules to rewrite and a list to keep up, for one design and at most 14 %.

### L-30 · The first opening starts the web engine and looks up Morphe's texts · Dec 25 · RETAINED
- **Interaction:** the first opening of the editor since YouTube started.
- **Baseline:** 0.1.47, emulator, 9 fresh starts: from the tap's new screen to its first frame, median 672 ms (179 to 722). A second opening: 116 ms (3 runs).
- **Suspected cause:** Android's web engine starts on the main thread.
- **Evidence:** confirmed (142 to 351 ms of main-thread work on a first opening, 7 to 13 ms on a second), but only half of it: with the engine started ahead the first frame
  still took 520 to 570 ms. Sampling the main thread showed the rest: `LiveSettings.meta()` reads each setting's question (`userDialogMessage`), Morphe looks its text
  up by name at the first use, and its settings search holds the same lock on another thread meanwhile.
- **Solution:** `EngineWarmup`, called from Morphe's `Utils.setActivity()`: once YouTube has drawn nothing for 0.6 s, 3 s or more after its start, the texts are looked up and
  the engine's files loaded on a background thread, then the engine is started. Only while the redesign is on, not on phones Android calls low on memory.
- **Result:** in turn with the baseline, 9 fresh starts: median 260 ms (212 to 307). The web engine takes 8 to 23 ms of the opening. The editor shows about 0.18 s sooner
  (4 pairs). The cost: one main-thread step of about 60 ms while YouTube rests, YouTube 31 MB larger and a spare web process of 5 MB (2 runs each).
- **Visual equivalence:** no page, style or motion file is touched.
- **Decision:** retained. No automatic check: it needs a patched YouTube on a device. The patch logs a warning if Morphe's method is gone. Not on a phone.

### L-31 · The page drawn once, unseen, before the editor grows in · Dec 25 · REJECTED
- **Interaction:** as L-30, the growth itself.
- **Baseline:** 0.1.47, emulator, 5 fresh starts: longest pause in the growth, median 420 ms; the growth begins 2,121 ms after the screen opens (a busy PC).
- **Suspected cause:** the page waits at opacity 0, where the browser draws nothing, so its first drawing falls into the growth.
- **Evidence:** confirmed: waiting at .004, up to 0.3 s of drawing moves ahead of the growth.
- **Solution:** tried for the first opening only: the app opened `index.html?first`, and the page waited at .004.
- **Result:** 5 pairs, with L-30: longest pause 323 ms, but the growth begins 0.9 s later (3,029 ms), as every unseen frame the app waits for is now a drawn one.
- **Visual equivalence:** not compared.
- **Decision:** rejected, taken out. The emulator has no real graphics chip and draws every frame of the growth in 60 to 150 ms, on a second opening too, so only a phone
  can tell what is left there. For the next try: the app answers `index.html#x` with "not found" (it takes the part after `#` as the file name); after `?` works.

### L-32 · A tab's main switch redraws and restyles all its settings · Dec 26 · RETAINED
- **Interaction:** Niconico comments on and off, at the top of Flying comments (26 settings under it). The same in Discord, Snackbar, SponsorBlock and Ghost mode.
- **Baseline:** 0.1.48, headless at a quarter of the speed, warm, Morphe design, 7 runs each way: from letting go to the first new frame 312 ms on, 364 ms off; longest gap 258
  and 312 ms.
- **Suspected cause:** its settings were sub-settings: every tap drew them all again, locked or not, and played their fold.
- **Evidence:** confirmed. With the same markup on and off the switch draws one card. What was left was style: `.dis` and `inert` each restyle every part of every
  control (260 ms to answer turning it on, 163 without both, 7 runs; `inert` one card a frame, or 0.7 s later, gave most of the gain back).
- **Solution:** cards of their own, not redrawn; one class (`.asleep`) with only `opacity`, and a guard in `press.js` in place of `inert`.
- **Result:** in turn with the baseline: 209 ms on, 197 ms off; longest gap 150 and 153 ms; work of the tap 921 to 668 ms and 944 to 576. Against leaving the controls out
  until it is on (7 runs): on 192 ms against 252, off 205 against 172. In the Glass design (7 runs each way): 357 to 220 ms
  on, 385 to 227 off; longest gap 242 to 126 and 216 to 123.
- **Visual equivalence:** not meant: Max chose a new layout. No unlock doors and no fold in these tabs any more.
- **Decision:** retained, controls greyed. Guarded by checks/30.js (the switch draws no other card again). Not on a phone.

### L-33 · A fling's length depends on how busy the page is · Dec 26 · RETAINED
- **Interaction:** flicking a list, above all right after its screen opens.
- **Baseline:** 0.1.49, headless, quarter speed, the same finger each time (1,060 px intended): 258 to 5,136 px on a first Feed scroll; 7 of 87 first flings lost.
  Full speed at rest: median 1,188 px (1,168 to 1,324).
- **Suspected cause:** the finger's speed is taken from `performance.now()`, the moment the page gets round to the touch, not the moment of the touch.
- **Evidence:** confirmed twice, with two finger scripts and with a page kept busy at full speed (632 to 921 px).
- **Solution:** built: the touch's own time (`e.timeStamp`) in `touchmove` and at the end of the touch (`interactions.js`, two lines).
- **Result:** 8 runs each in turn, the same finger. First scroll of Feed at a quarter of the speed: 813 to 824 px, 0.1.49 282 to 2,307. A drawn list at full speed: median 822 against 865 px.
- **Visual equivalence:** no, by choice: an ordinary flick is about 5 % shorter here, 11 % in the analysis.
- **Decision:** retained (on branch `claude/speed-fixes-dec26`, not on `main`). Max, Dec 26: "Yes fix the flick." Guard: `dec26-a-flick-goes-as-far-however-busy-the-page-is`. That Android's WebView stamps touches the same way is not tested.

### L-34 · The first scroll of a freshly opened screen · Dec 26 · RETAINED
- **Interaction:** a fling 0.6 s after opening Feed.
- **Baseline:** 0.1.49, headless, quarter speed, 6 runs: median gap 27.5 ms, longest 52, 32 late frames. A list already drawn: 16.7 ms, one late frame of about 30.
- **Suspected cause:** `growHurry` draws the waiting cards faster as soon as a finger lands, with more than a screen already drawn below.
- **Evidence:** confirmed by the result.
- **Solution:** built: nothing is drawn while the list moves, nor for 150 ms after, as long as more than a screen is drawn below; with less the cards come faster, under a third all at once as before.
- **Result:** all four fixes together, 8 runs in turn on a busy PC: 10 late frames against 35. The fix alone, two scripts, 5 runs each: longest frame 80 against 112 ms and 67 against 100.
- **Visual equivalence:** every card and control at rest the same in three designs; 0 frames with an undrawn end in fast flicks. 461 of 6,224 captures differed, 509 between two runs of 0.1.49 itself; drawn
  again, one was left, with the same picture: cards below the view were still waiting.
- **Decision:** retained (on branch `claude/speed-fixes-dec26`, not on `main`). Guard: `dec26-a-list-still-being-drawn-draws-nothing-while-it-moves-with-a-page-left-below`.

### L-35 · A preview's animations go on after it is gone · Dec 26 · RETAINED
- **Interaction:** the page at rest after a preview.
- **Baseline:** 0.1.49, headless, quarter speed, 4 runs, main thread per second at rest: after Gradient loading screen 84 ms, without end; after an ordinary one 54 ms until its 11 s
  are over. A page at rest otherwise takes 0.3.
- **Suspected cause:** an animation started from code keeps running when its part leaves the page.
- **Evidence:** confirmed: the progress line in 43 of 43 previews tried, endless ones in four settings.
- **Solution:** built: `drawOver` in `section-order.js` lists a drawing's animations, lets the new drawing or the removal happen, then ends those whose part is gone. Listed before, because Chromium
  reports none for a removed part.
- **Result:** main thread per second at rest, 4 runs in turn: Gradient loading screen 0.3 against 68 ms, an ordinary one 0.3 against 57. Battery and heat; no power was measured.
- **Visual equivalence:** 560 previews and demos at 8 moments, and 14,000 captures of quick changes between previews: no more difference than 0.1.49 against itself.
- **Decision:** retained (on branch `claude/speed-fixes-dec26`, not on `main`). Guard: `dec26-a-previews-animations-end-with-its-drawing`. Demos may leave a flash of 0.9 s at most.

### L-36 · Enhanced Ambient mode's battery-saving preview · Dec 26 · OPEN
- **Interaction:** that preview playing.
- **Baseline:** 0.1.49, headless, 3 runs, main thread per second: 817 ms at a quarter of the speed, 153 at full speed.
- **Suspected cause:** its strip is written anew in every frame.
- **Evidence:** confirmed by the result.
- **Solution:** prototype: animations of `transform` and `opacity`, started on the preview's own clock.
- **Result:** 574 and 89 ms. Part of it moves to the graphics process: all processes together 436 to 301 at full speed.
- **Visual equivalence:** the light trails the sun by 25 to 26 ms, 27 to 30 before. A first version let them drift apart by up to 133 ms: compare it on a real clock.
- **Decision:** open, one setting only.

### L-37 · The finger in previews moves by `left` and `top` · Dec 26 · OPEN
- **Interaction:** the previews and demos that show a finger (about 58).
- **Baseline:** 0.1.49, headless, 3 runs, precise seeking, main thread per second: 341 ms at a quarter of the speed, 49 at full speed.
- **Suspected cause:** each step of the finger lays the page out again.
- **Evidence:** confirmed by the result.
- **Solution:** prototype: placed at the end at once, `translate` animated from the old place.
- **Result:** 153 and 23 ms.
- **Visual equivalence:** the finger's path within 0.17 px. Whatever reads the finger's place or its transition text must follow: one preview (`playlist_long_press_drag`) ran 31 px apart
  until corrected.
- **Decision:** open. Battery rather than stutter; every reader of the finger has to be looked at.

### L-38 · Many settings at once are written one by one · Dec 26 · RETAINED
- **Interaction:** Reset, undo and taking back pending changes.
- **Baseline:** 0.1.49, emulator, longest gap in the page: 60 settings 167 ms (8 runs), 300 settings 863 ms (4 runs). A single tap: about 6 ms, of it 4 for the file.
- **Suspected cause:** Morphe writes its whole settings file for each setting and waits for the disk, on the main thread.
- **Evidence:** confirmed in the installed app's code (`commit()`) and by timing.
- **Solution:** built: the page sends all values in one call (`setBulkAll`); `SettingsBridge.saveAll` sets them and commits once, on the main thread, in one piece of work. If Morphe lacks something it
  needs, the values are saved one by one as before. Taking back pending changes goes the same way.
- **Result:** emulator, old and new in turn: 300 settings 179 against 822 ms (8 samples), a second script 115 against 756. Taking back 200: 96 against 751. 60 settings: no gain in the first
  script (210 against 179), 49 against 154 in the second.
- **Visual equivalence:** Morphe's settings file is the same as with 0.1.49 (apart from a time stamp Morphe writes). The page draws values sent back once together instead of one by one.
- **Decision:** retained (on branch `claude/speed-fixes-dec26`, not on `main`). Restart, close or take-back right after 300 changes lost none. Guard: the four checks in `checks/32.js`, for the page only: the Java side has none, so a
  commit per setting could come back unseen. `saveAll` repeats Morphe's storage format for its six kinds of setting; any other kind saves itself.

### L-39 · The list drawn again after a lock or unlock · Dec 26 · OPEN
- **Interaction:** a tap that locks or unlocks other settings.
- **Baseline:** 0.1.49, headless, quarter speed, 7 pairs: 32 ms of script for Ghost mode, 69 Niconico comments, 81 Miniplayer. Emulator, Ghost mode: 3 ms.
- **Suspected cause:** Morphe's answer words a reason differently from the page's guess, so the page draws again although nothing shown changes.
- **Evidence:** confirmed; a wrong guess is still drawn again.
- **Solution:** prototype: compare what the card says (`app-post.js`).
- **Result:** 0 ms. The longest gap of the tap is not shorter.
- **Visual equivalence:** two tiny differences: the Miniplayer list settles over about two more frames, where it snapped the last 4 px; the flying comments no longer jump by less
  than a frame of travel.
- **Decision:** open, low value.

### L-40 · A tap while the list is still being drawn · Dec 26 · RETAINED
- **Interaction:** Original / Morphe or a switch within about 0.7 s of opening Feed (3 s at a quarter of the speed).
- **Baseline:** 0.1.49, headless, quarter speed: Original / Morphe 429 ms (5 runs), a switch 602 (4 runs). Full speed, 0.3 s after opening: 63 ms. Once the list is drawn: 223 and 26 ms.
- **Suspected cause:** a redraw shows all waiting cards at once (`paintList`, `growRelease`).
- **Evidence:** confirmed; for a switch the focus of the tap does it once more (`growInput`).
- **Solution:** built: waiting cards go on waiting through a redraw; the focus of the finger's own tap is ignored for 1 s. Keys, folds, jumps and any other focus still draw everything.
- **Result:** in turn, 5 runs, quarter speed: Original / Morphe 369 against 770 ms, a switch 530 against 895. Full speed, 60 ms after opening, 6 runs: 44 against 81 and 53 against 95. The work is
  spread: a few more slightly late frames (9 against 7, 18 against 10).
- **Visual equivalence:** as L-34; the tapped control's animations the same in three designs.
- **Decision:** retained (on branch `claude/speed-fixes-dec26`, not on `main`). Guard: `dec26-a-tap-on-a-list-still-being-drawn-leaves-the-rest-waiting`, `dec26-what-needs-the-whole-list-still-finds-it-after-a-tap-left-it-waiting`.
  TalkBack itself was not tried.

### L-41 · A switch in a box of many settings draws the box anew · Dec 26 · OPEN
- **Interaction:** a switch on Player or Seekbar.
- **Baseline:** 0.1.49, headless: 235 and 213 ms at a quarter of the speed (5 runs), 23 and 24 at full speed (6 runs).
- **Suspected cause:** a card is kept or replaced as a whole.
- **Evidence:** confirmed by the result.
- **Solution:** prototype: only the rows that changed are replaced.
- **Result:** 173 and 163 ms; 19 and 20 at full speed.
- **Visual equivalence:** one lock link in Navigation is 7 px off right after the tap.
- **Decision:** open, only if a phone shows these taps to be slow: a quarter of a frame at full speed, for a delicate change.

### L-42 · A finger coming down styles whole cards · Dec 26 · OPEN
- **Interaction:** any touch on a card or the preview.
- **Baseline:** 0.1.49, headless, quarter speed, median of 8, style time: Feed card 14 ms, Feed preview 21, Player card 9.
- **Suspected cause:** every ancestor of the finger is marked, also those without a press look (`press.js`).
- **Evidence:** confirmed by the result.
- **Solution:** prototype: mark only the kinds that have a press rule.
- **Result:** 1 ms, 0 and 1. No scroll frame saved.
- **Visual equivalence:** computed styles equal for four kinds; seen on screen for the tab only.
- **Decision:** open, small.

### L-43 · Looked at on Dec 26 and left alone · Dec 26 · REJECTED
- **Interaction:** scrolling, saving, previews and taps, 0.1.49.
- **Baseline:** as in the results.
- **Suspected cause:** one each, below.
- **Evidence:** a version with the part switched off, headless at a quarter of the speed unless noted.
- **Solution:** none that keeps the look and gains enough.
- **Result:** listeners on every scroll frame: 0.5 ms a frame, no late frame saved. The top bar starting to hide: one late frame of 30 ms, gone only with its motion. Glass starting under a finger
  that scrolls from a section band: 37 to 29 ms, but the press would come 0.1 s later. The list styled under a playing preview: up to 28 %, no way found. The pulsing mark: only without the pulse.
  `sb_chapters` writing less: nothing. `pillsMeasure`: only pays for the new box's layout. Sending Morphe's answer in part, or in one walk (emulator): about 1 ms or less a save.
- **Visual equivalence:** not compared, nothing kept.
- **Decision:** rejected. Not explained: the page's memory grows by about 0.4 MB per 50 previews.

### L-44 · Morphe's glass worked harder than the glass it replaced · Dec 28 · RETAINED
- **Interaction:** a press on any glass control (toggles, tabs, option pills, buttons), Full and Light glass.
- **Baseline:** headless, density 3, Full, the glass alone (nothing picked, no background rehearsal), script time per press, two rounds of six presses in turn:
  0.1.50 toggle 18 and 19 ms, tabs 17 and 19, button 13, pills 22 and 27; Morphe's glass with the stronger bend 40 and 44, 38 and 40, 24, 50 and 58.
- **Suspected cause:** the old glass's savings were written for its SVG filter and went with it. Carried over: colours and boxes read once per binding, the part's
  look remembered, the shader made ready while the page rests, a glass per control kept for the next press; the number wheel and the unlock doors keep theirs, as they still
  use the old way. Lost: all reads before the first write (d869b16, L-22), nothing written or drawn when nothing changed (d869b16), a drawing area made once.
- **Evidence:** confirmed by profile: 16 of 44 ms were one read of the control's border after the frame's first write, which made the browser lay the page out again; the
  words' picture was painted and sent to the graphics chip 26 times in 50 frames, once for every step of their fading colour.
- **Solution:** (a) everything is read, and the words painted, before the first write; (b) the picture holds fading words in both colours and the shader mixes them;
  (c) the canvas gets its full size in its first frame; (d) springs come to rest exactly, and a glass that holds still is neither written nor drawn.
- **Result:** toggle 22 and 23 ms, tabs 23 and 23, button 18, pills 34 and 35. Pictures sent per press: toggle 26 to 1, tabs 21 to 4, pills 13 to 7. Style passes: toggle 81 to 54, pills 112 to 78.
  A held glass: no drawing (60 a second before). While words fade the shader looks twice as often: 45% more time in software drawing, for about half of a press.
  The main thread's whole time: toggle 93 and 98 to 85 and 85 ms, the others within the noise (part of the script's gain is layout that now happens later in the frame).
  Graphics, in software drawing: toggle 188 and 188 to 176 and 198 ms, button 197 to 166, tabs 250 to 280, pills 369 to 385: no gain overall, and still above 0.1.50
  (108, 129, 205, 153). A phone's chip draws the shader itself, and a copy sent to it costs there what it does not here. Not timed on a phone.
- **Visual equivalence:** `glassperf frames`, 96 presses, 8,604 frames, against the stronger bend (e3e6d19): apart from single frames of tabs and toggles that differ between
  two runs of e3e6d19 as well (a transition starts on the browser's own clock), at most 12 of 255 levels in a few dots. The number wheel and the doors are untouched.
  A first try mixed colour and opacity together: a see-through grey was up to 16 levels lighter for a tenth of a second in light mode.
- **Decision:** retained. `dec12-a-pressed-glass-draws-only-what-changes`.
- **On the phone** (Dec 28, as L-46): script per press, 0.1.50 / before / now: toggle 84 / 176 / 110 ms, tabs 59 / 129 / 83, button 47 / 111 / 73, pills 71 / 167 / 104. Main thread: toggle 394 / 407 / 382,
  tabs 358 / 375 / 371, button 323 / 337 / 323, pills 449 / 438 / 423. All threads: about level with 0.1.50. Graphics 3 to 4 ms a frame in all of them.

### L-45 · Morphe's shader itself · Dec 28 · REJECTED
- **Interaction:** as L-44.
- **Baseline:** one drawing in software, 1248 x 160 with a glass of 520 x 117: 5.2 ms.
- **Suspected cause:** highlights and edge light worked out in the flat middle, the whole shader run beside the glass, a size check at every look at the words.
- **Evidence:** the time follows the glass's own area, about 60 ns a pixel; pixels beside it are nearly free already.
- **Solution:** three tries: branches around the edge light; a second, small program for the words beside the glass; no size check.
- **Result:** 3.9 against 3.9 ms; 6.0 against 5.2; 5.9 against 5.2.
- **Visual equivalence:** not needed, nothing kept.
- **Decision:** rejected, the shader stays as Morphe wrote it.

### L-46 · Moving the glass makes the browser rebuild its layers · Dec 28 · REJECTED
- **Interaction:** every frame of every press, in the old glass as well.
- **Baseline:** headless, density 3: `PaintArtifactCompositor::Update` 0.85 ms a frame, 42 ms a press, the largest single part of the main thread's work (0.1.50 and now).
- **Suspected cause:** any `transform` written from script, even on a layer of its own; the cost grows with the page's number of layers (an empty page: 0.04 ms).
- **Evidence:** confirmed with one moving box: 30 rebuilds in 30 frames, wherever it stands. An `opacity` on a layer of its own: 3. A paused animation whose
  `currentTime` is set instead of the `transform`: none.
- **Solution:** not made: the glass moved by paused animations. It only pays where the glass keeps its size (toggles, buttons), and where its fill's opacity has a layer too.
- **Result:** not recorded.
- **Visual equivalence:** not recorded.
- **Decision:** open. Time it on the phone first.
- **On the phone** (Dec 28, RMX5210 at 90 Hz, page swapped in over DevTools, four rounds of four presses, traced): with paused animations a press rebuilds the layers 30 instead of 72 times
  (toggle), 9 instead of 68 (tabs), 30 instead of 57 (button), 76 as before (pills). Main thread: toggle 340 against 382 ms, tabs 311 against 371, button 313 against 323, pills 464 against 423;
  in the last round the others ran faster and the animations lost everywhere. Late frames: the same, about one a press.
- **Decision:** rejected for now: not faster everywhere, and nothing a person sees. The code is on `claude/glass-layer-trick`.

### L-47 · Every press gave the glass a new drawing area · Dec 28 · RETAINED, TO BE TIMED ON THE PHONE
- **Interaction:** the first and the last frame of every press with a canvas (Full and Light).
- **Baseline:** phone: about one frame a press late by one (worst 19 to 23 ms at 11 ms a frame), in 0.1.50 mostly none (13 to 15). Headless, density 3: the glass's script takes 4.4 ms in a
  press's first frame and 3.5 in its last, 0.4 to 1 in the others.
- **Suspected cause:** the canvas shrunk to 1 x 1 when a glass was put away and grown again for the next: two new buffers a press.
- **Solution:** a glass put away keeps its canvas's size (two glasses at most); the next press resizes it only if it needs another size.
- **Result:** headless 1.5 and 1 ms; the first press after opening still takes about 10. Whether the late frame goes is not known yet.
- **Regression check:** `dec12-a-pressed-glass-draws-only-what-changes`.

### L-48 · The live preview's Liquid glass handed its maps over with every frame · Dec 28 · RETAINED
- **Interaction:** scrolling the list or the live preview on the Navigation tab with Liquid glass on (Max: "it only affects this tab").
- **Baseline:** headless with a software GPU, density 3, whole frames redrawn as the phone does: 35 ms a frame (page 18.5 ms, graphics side 28.8), 17 without the glass (4.7 and 11.2).
- **Cause:** a filter's picture (feImage) is sent to the graphics side anew with every frame, once for each step that reads it, and a filter that branches is sent twice: six
  copies of a map at the screen's own pixels for one bar, also while only the list moved.
- **Solution:** maps at 1.5 px (stage-glass.js BEND_PX); the contrast step is a filter of its own, so nothing branches.
- **Result:** 17 ms a frame, page 6.5, graphics side 16.3. No pixel of the bar off by more than 17 of 255.
- **Regression check:** `dec28-the-live-previews-glass-bar-is-morphes-and-costs-a-scrolled-frame-little`. Not timed on the phone.
- **Rule:** count the pixels of every feImage times its readers for any glass that stays on screen.

### L-49 · A finger on a card restyles the thumb of every switch in its group · Dec 28 · OPEN
- **Interaction:** any press on a card or section name (found by `dec23-a-change-of-one-part-styles-that-part-and-not-the-screen` once Feed had no plain heading left).
- **Baseline:** about 240 parts styled by one press in Feed, headless, the same in 0.1.53. Not timed; each part is a bare `<i>`.
- **Cause:** `.lt7:active ... > i`: the group is `:active` too, so the browser looks at every `i` in it, twice (`touchwait` put on and taken off).
- **Idea, not tried:** set a custom property on the pressed switch and let its thumb read it, so no rule names the thumb behind `:active`.

### L-50 · An empty screen before the menu · Dec 29 · RETAINED, not tried on a phone
- **Interaction:** Morphe's row in YouTube's settings, first and later openings. (Started any other way, over adb for example, Android shows a start window of its own: film the row.)
- **Baseline:** 0.1.55, emulator, light Glass, filmed: an empty screen for 0.9 to 1.8 s in all 6 openings; the menu in place 2.7 to 3.6 s after the tap.
- **Cause:** Android slides the new screen in at its first frame. The page is ready 0.65 s (first opening: 1.1 s) after its window is made, and grows in after that.
- **Solution:** `MenuPicture.java`: the resting menu is kept as one picture (`menuLook`, app-post.js, tells what it looks like) and is the settings screen's background from its first frame.
  With `picture` in the app's state the page stands in place and has no growth. A tap on the picture reaches the page once it is in.
- **Result:** 9 openings filmed the same way, no empty screen; the menu in place 1.4 to 2.6 s after the tap. The new screen's first frame (Android's "Displayed", builds in turn, 6 first and
  12 later openings each) varies by about 0.4 s with both builds and shows no steady difference: medians 1.10 and 1.34 s first, 0.97 and 0.75 s later.
- **Visual equivalence:** the picture and the page differ by sub-pixel text edges only (12,018 of 2.6 million px by more than 8 of 255). The growth of the menu is gone where a picture is up.
  First visit after an update, theme switch or another screen size: as before, with the empty screen.
- **Cost:** taking the picture (Android's `PixelCopy`) makes YouTube's drawing thread work about twice as hard on the emulator until YouTube restarts: the page then takes the picture's
  place 1.5 s after it is ready instead of 0.4. Once per update, changed menu or theme. `keepPicture()` has used the same call since before. Whether a phone does this is not known.
- **Not kept:** saying that the picture is opaque (`setHasAlpha(false)`): no gain in the same runs. The picture is saved only once the menu has rested; a visit of about 3 s on the emulator was too short.
- **Decision:** retained; checks/57.js guards the page's side. The app's side needs a patched YouTube on a device.

### L-51 · Smaller ideas for the opening · Dec 29
- **Reading the settings while the page loads** (`loadUrl` before `LiveSettings.meta()`): 7 to 35 ms, RETAINED, as it costs nothing.
- **Serving the editor's files already unpacked:** 15 ms at most in 6 rounds, within the noise, REJECTED.
- **One bundled script instead of 97 requests:** see L-53.

### L-52 · The page is loaded before Morphe's row is tapped · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** the tap on Morphe's row in YouTube's settings, until the menu itself takes touches (until then its picture is up, L-50).
- **Baseline:** 14030f5, emulator, four rounds with the builds in turn, each round in a freshly started emulator: 1.18 to 1.24 s for the first opening since YouTube started, 0.83 to 0.90 s for later ones.
- **Cause:** making the WebView, and fetching and compiling the scripts, only began at the tap.
- **Solution:** `EarlyPage.java`: once YouTube's own settings screen rests, the page is fetched and compiled in a WebView that waits, and nothing of it runs. The tap runs it. So no value of `state()` can be old.
- **Result:** first openings 0.90 to 1.04 s, later ones 0.49 to 0.71 s: about a quarter of a second sooner. (Left out: stretches in which the emulator ran at half speed, in all builds.)
- **Cost:** while YouTube's settings are open, the page's own process grows from 4 to 62 MB and YouTube from 231 to 250 MB. Afterwards that process is gone and YouTube keeps about 20 MB more until it restarts.
  Ten more visits add as much as before (about 13 MB, either build). Nothing at all for someone who never opens YouTube's settings.
- **Not done:** running the page ahead as well, at most 0.3 to 0.4 s more: every value it reads as it starts would have to be kept fresh.
- **Decision:** retained; checks/58.js.
- **Rule:** the emulator slows down after some minutes of YouTube restarts, and with it every number. Start it afresh for each round, and turn the order of the builds round.

### L-54 · The opening moves evenly and does not jump · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** the tap on Morphe's row until the menu rests: straight after an update, without any kept picture, and later on.
- **Baseline (0.1.56, emulator, films):** later openings: the menu's texts 1 px toward its middle for 0.10 to 0.18 s after the page took over, then back. Without a picture: the wallpaper
  alone after 0.64 to 0.66 s, 0.4 s later the cards in 4 to 5 frames, each drawn for the first time.
- **Cause:** the menu was first drawn at 95% and that drawing stayed up; the kept picture's name held the build, so an update dropped it; at opacity 0 nothing is drawn ahead.
- **Change:** no growth of the menu at the start; the last build's picture serves once; without a picture the page waits at opacity .01 under a cover; it no longer comes in by itself after 600 ms.
- **Result:** nothing moves after the slide in 4 of 4 openings. Without a picture wallpaper and cards come in together, first seen after 1.05 to 1.24 s (4 runs; the old cards 1.02 to 1.07 s, 2 runs).
- **Look:** the same at rest. The growth at the opening without a picture now includes the wallpaper.
- **Cost:** the page says it is ready later, 0.86 to 1.06 s against 0.66 to 0.68 s without a picture, because its hidden drawing now really happens.

### L-57 · The menu's picture is there in more openings · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** the tap on Morphe's row (Max on 0.1.57: the wait "sometimes happens anyway").
- **Earlier work:** L-50, L-52 and L-54.
- **Cause:** no picture on the screen in some cases: read in more than 200 ms, it was thrown away; only one was kept, so light and dark threw each other's away; a page without an idle moment never told the menu's look;
  Android may empty the cache. The browser engine's early start also waited for as long as YouTube's feed moved.
- **Change:** a late picture is put on when it is read; one for each theme and screen, outside the cache; the look is told after 0.5 s without an idle moment; the engine's part beside the main thread waits 4 s at most.
- **Result:** emulator, filmed old and new, a read of 0.6 s more and light, dark, light: an empty screen for over a second before, the menu at once now. One or two films each; the last two causes and the engine's start were not timed.
- **Cost:** one more picture on the disk per theme and screen. Opening time with the bars' room held (0.1.57's way in turn, 17 each): 1.84 s without, 1.92 s with, spread 0.9 to 3.1 s on a busy PC, so no difference shown.
- **Left:** a menu changed and left within about half a second has no picture the next time: it would show the old menu. (Changed in L-59.)
- **Look and motion:** unchanged. **Decision:** retained; checks/57.js.

### L-59 · The menu's picture is no longer deleted by a visit · Dec 31 · RETAINED, not tried on a phone
- **Interaction:** every opening after the first (Max: "sometimes it shows the fade in/reload", in light mode).
- **Earlier work:** L-50, L-54 and L-57.
- **Cause:** in light, a screen opened and left changed the order of the page's classes, which read as another menu, and leaving deleted all pictures; the first visit in a new theme or size deleted those of the others.
- **Change and result:** STATUS.md, "The menu's picture is there every time". Emulator: the old way had no picture after such a visit in 2 of 2; now one at every repeated opening, in ten settings.
- **Cost:** one picture on the disk per theme, screen and text size, as before; they now stay.
- **Look and motion:** unchanged. **Decision:** retained; checks/57.js.

### L-53 · One script instead of 94 · Dec 30 · BUILT, REJECTED, no gain beside L-52
- **Interaction:** every opening.
- **Baseline and result:** same runs as L-52. Alone: first openings 1.16 to 1.22 s (baseline 1.18 to 1.24), later ones 0.75 to 0.86 (0.83 to 0.90), about 35 ms. Together with L-52: no difference from L-52 alone.
  The 110 ms expected before were an estimate. PC, throttled four times: 314 ms sooner, faster in 8 of 9 pairs.
- **Also:** `WebAssets.java` 1,016,757 to 901,342 bytes; the waiting page 62 MB instead of 69 (one reading each).
- **Solution:** `editor/app/join_scripts.js` joins the modules into `js/editor.js` for the patch, in the order they run. `document.fonts.ready` is read in a microtask (list-menu.js, list-glide.js):
  read while the script runs, it makes Chromium parse the whole file again, and the joined page was slower than the 94 files.
- **Decision:** left out (Max, Dec 30): it adds a build step for little. It is on branch `claude/faster-opening`, with its checks.

### L-55 · The first opening of a pop-up · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** the first opening of Customize captions, Theme colors, a color picker, a list, the player order.
- **Baseline:** 0.1.56, PC, quarter speed, 3 fresh browsers, median: Customize captions' longest frame 390 ms, 3 frames over 34 ms, 10 drawing programs; Theme colors 232 ms, 3 frames, 8 programs. Later openings: none built.
- **Suspected cause:** the rehearsal (rehearse.js) showed a dummy pop-up only.
- **Evidence:** confirmed. Profile: the pop-up's lens map (`lensFilter`) 86 ms, first fonts and layout about 60 to 115, the slider's pill picture 23. 0.1.55 did it too, so the slider's glass only added to it.
- **Solution:** `rehearsePop` opens the real pop-ups, one of each kind, on a copy out of sight while the page rests; those on the screen in view first. The fonts of the long lists and of the captions are loaded one at a time before.
  `lensFilter` works out the corners only and repeats the straight sides: 3,850 maps 4.4 s before, 0.8 now.
  One glass from opening to closing (layout.js `_unfold`): Customize captions unfolds while it opens, and got a new glass for each height it passed, and another as it closed (up to three, every time).
- **Result:** same runs, old and new in turn: Customize captions 155 ms, 1 frame, 4 programs; Theme colors 145 ms, 1 frame, 0 programs. No glass picture is built while a pop-up opens (5 before).
  Another thread was testing on the PC meanwhile, so the times are high; alone, one reading of Customize captions gave 28 ms, like its later openings.
- **Visual equivalence:** every map of a whole-pixel corner identical, 3,625 of 3,625; the other 225 (half-pixel corners) were lopsided before and are asked for nowhere in the app. The pop-ups' pictures are the same.
- **Cost:** a rehearsed pop-up holds the resting page 23 to 126 ms at quarter speed. All are ready about 13 to 16 s after the start on the PC; one opened sooner still makes its own.
- **Not in the times above:** the one glass, added after them.
- **Decision:** retained; checks/27.js `dec30-…`.

### L-56 · A changed setting drops only the screens that show it · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** a tap on a menu card soon after a setting was changed and Back was tapped (Max: some cards wait between the tap and the animation).
- **Cause:** any redraw of the shown screen threw away every screen drawn ahead, so the next card was drawn in its own tap.
- **Change:** the settings read while a screen is drawn ahead are noted with their values, and it is used as long as those are the same (`readyValid`). On the menu the screens with the most settings are drawn first.
- **Result:** headless on the PC, slowed 4 times, median of 6, tap to first moving frame. 0.4 s after Back: Feed 436 to 210 ms, Player 416 to 196. 1 s after: App 355 to 209, Browsing 222 to 164; Feed, Player and Watch about the same. Drawing itself: no slower.
- **Locks:** Morphe's answer drops only the screens that show the lock or its reason (`ext.lockOf`); 145 of the 1,108 settings move a lock, and each had thrown away every screen. A screen also goes when the tabs' settings are worked out anew (`buildMembers`).
- **Stale values:** each of the 1,108 settings changed in turn, 57,450 kept screens compared with a fresh draw, none different.
- **Memory:** about 6 MB for the menu's 5 screens, 16 to 21 MB for all 27 (headless on the PC, private memory of the page's process).

### L-58 · What the light under a tap costs · Dec 30 · RETAINED, not tried on a phone
- **Interaction:** a tap on any part with the light (`bloom.js`), measured before adding it to five of them (Max: "only if work overhead is negligible").
- **Cause:** two layers and up to three motions for about 0.7 s, most of it style work.
- **Change:** one motion of a kind at a time on a part, each taking over from the last, so the compositor runs them. A redrawn card is noticed by an observer, not by looking at every frame. In Glass the Group row does not shrink: its gliding toggle was measured again at every frame.
- **Result:** headless on the PC, slowed 4 times, work of the page's thread in the 0.9 s after the tap, without and with, median of 9, in ms:

  | Part | Glass | Morphe | Original |
  | --- | --- | --- | --- |
  | Drop-down | 885, 913 | 196, 277 | 188, 282 |
  | Tab | no light | 778, 792 | 726, 788 |
  | Group row | 700, 751 | 292, 350 | 282, 341 |
  | Action button | 385, 440 | 318, 385 | 302, 386 |
  | Take me there | 341, 403 | 229, 285 | 217, 275 |
  | Menu card | 656, 756 | 571, 688 | 576, 691 |

- **Frames:** the longest gap between frames grew by about one frame at that speed (67 to 83 ms on the Group row).
- **No clear gain:** the observer instead of a look at every frame (within the noise); kept, it is no more code.
- **Look:** nothing moves under the light, 1,700 parts of the Glass design compared.

## The whole pass of Dec 25 (L-21 to L-25 together, against 0.1.46)
- **Look at rest:** `equiv`, 360x740, App view and web, all three designs, both lists, every screen and every opened card, 7,680 captures: 402 differed once, 58 of
  them in all three re-draws. Those 58 differ between two runs of 0.1.46 as well (an empty `style=""` on a menu title, set or not by chance).
- **Motion:** `glassperf frames`, every frame of 48 glass presses, App and web, normal and Full glass, dark and light, 1x and 3x. The scenarios that differ (tabs, one
  pill frame of 5 px) also differ between runs of 0.1.46: a CSS transition starts on the compositor's own clock. One tiny state (at most 12 px by 3 of
  255 levels) came up more often in the new runs (5 of 10 against 1 of 11); not visible, not explained further.
- **Behaviour:** animation check at 412x896 and 360x740 without a failure; 30 random runs clean; regression suite: two checks fail, on 0.1.46 too on this PC
  (`dec23-a-tap-paints-each-part-once`, `round-7-5-pills-read-well-and-hold-still`).
- **Stories:** `equiv --part stories --lite`, 360x740, App view, 2,240 captures at four moments: 224 differed once, four in all three re-draws. Those four are one
  story whose markup has two forms, both drawn by 0.1.46 as well (6 runs each side); two more blur stories are never drawn the same twice by one version.
- **Other designs and conditions, times:** Morphe and Original, quarter speed, 5 pairs: no difference that held (the Morphe tab, slower with 5 pairs, 114 to 104 ms
  with 24). Full speed, 60 Hz, 7 pairs: longest gaps 19 to 44 ms, no clear difference; the main thread works 12 ms more in Original / Morphe on Feed, not explained.
  First tap after a start, quarter speed, 60 Hz, 6 pairs: no clear difference, as expected, for 60 Hz was always prepared. Ten taps on Search bar 130 ms
  apart, 8 rounds: style passes 752 to 670, layouts 346 to 306, 95th percentile 71 and 78 ms, longest gap 102 and 119 ms, no clear difference.
- **Not covered:** stories in the web view and at 412x896, light theme for the times, and anything on a phone.
