# Seeing a bug on the phone itself

Some bugs only exist in the installed app on a phone (the main menu flashing over a screen opened right
after Back, ghost text on mid-speed flings: Max, Nov 28). The desktop checks (tools/regress, tools/animcheck)
cannot see them, so they are looked at on the device, with the editor's own flight recorder.

## Switch a debug run on

    adb shell setprop debug.morphe.ve 1     # until the phone restarts; 0 switches it off

Then open Morphe's settings again. In a debug run:

- the editor's WebView can be inspected from a computer (chrome://inspect, or any DevTools client on the
  `webview_devtools_remote_<pid>` socket);
- the page records every frame (`window.__trace`, editor/app/app-pre.js) and writes it to the log:
  `adb logcat -s MorpheVE`;
- two small squares sit in the top left corner. Left: what the page believes is on screen (blue: the menu
  page, green: a screen, red: a screen growing out of its card, yellow: a Back swipe). Right: flips black and
  white on every frame the page draws. In a screen recording (`adb shell screenrecord`) they show, frame by
  frame, whether a wrong picture comes from the page (the square is wrong too: a logic bug) or from the
  WebView drawing something the page did not ask for (the square is right, the picture is not: layers).

## The trace

    __trace.dump()      // lines: time in ms, kind, text
    __trace.clear()
    __trace.start() / __trace.stop()     // watch every frame (on by itself in a debug run)

Kinds: `nav` (the menu takes over or is left, with or without a card to grow from), `grow`, `peek`, `settle`,
`aim`, `java` (a call from the app arrives: morpheBack, morpheBackStart...), `app` (the app's own clock when
it sent Back), `pointerdown` / `pointerup` / `click` (what they landed on), `class` (every class change on
`<html>`), `frame` (what the page drew, whenever it changed), `slow` (more than 34 ms between two frames),
`scroll` (a burst: start, end, top speed), `BAD` (a frame the page itself knows is wrong).

## Switching suspects off

    __trace.flags({ nowc: true })    // kept for the next visits; { nowc: false } switches it back

| flag | what it switches off |
| --- | --- |
| `nowc` | every `will-change` (no element is promoted to a layer of its own ahead of time) |
| `nobf` | blur and filters (the glass design's backdrop, the colour glide's filter) |
| `keep` | the opposite test: the menu and the screen each keep a layer of their own all the time, so no layer is made or dropped when a motion starts or ends |
| `noscn` | the live preview |
| `nogrow` | the growth out of a card and the Back slide: screens change at once |

Whichever flag makes the flash (or the ghost text) go away names the cause.

## Filming for flashes

`node tools/device/flash.js <adb serial> <out folder> [bands|search|all] [runs] [try]` films sections folding and the search
opening with its keyboard in the installed editor, and names every picture that comes for one to three frames and goes again.

## Timing taps, two versions in turn

`python app/build_app_web.py <folder>` writes the page as the app carries it; run it in a checkout of each version. Then
`node tools/device/open.js <adb serial> <rounds> old=<folder> new=<folder> [film=<folder>] [trace=<folder>] [theme=morphe|original]` gives the installed editor each
version's page in turn, over DevTools and without building the app, and times what a tap costs: a card's opening, a tab, a
switch, Back. The app's own page comes back when the editor is opened again. `flash.js` run right after it films the last version.

What it does not tell (checked Dec 25): "frames" are the page's own frame calls, not what reached the screen (`trace=` knows that); a `film=` run is
slower than one without, so never compare the two; a switch counts as tapped once the finger event arrived, so read the "now at" line of the
first round; `first` is "-" where no motion was seen; two folders with the same page are not noticed. In Chromium on the computer,
`tools/bench/bench.js` checks all of that and is the one to use for old against new.
