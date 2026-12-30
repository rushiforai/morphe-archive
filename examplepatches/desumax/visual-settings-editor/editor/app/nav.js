"use strict";
// The App view's navigation in one place (ES modules plan, phase 8). The page is always in exactly one of
// the states below. The <html> classes that app.css draws each moment with follow from it: nav.go writes
// them, and nothing else does (tools/esm/navstate.js checks that). What an input does at each moment is one
// cell of NAV_TABLE. Before, the same facts were spread over flags (menuPage, peek.leaving, peek.timer,
// peek.wait, lp, leavingOut, the menu's and the screen's growths) and classes set from several places, and
// some of their combinations meant nothing (tools/fuzz found two on Dec 1: Back twice while the editor
// left, and the top bar fading in twice).
// app/app-post.js does the motions: it asks nav.verb(input) what an input does now, and moves the state with
// nav.go(state) where each motion starts and ends.
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { searching } from "./list-search.js";

// Where the page is
const NAV_STATES = {
  menu: "the menu page, still",
  menuGrow: "the menu grows out of the top bar's Back arrow, over the screen",
  exitPeek: "a Back swipe on the menu page: the whole editor follows the finger, and leaves when it lets go",
  exiting: "the editor shrinks away, then the app closes it",
  screen: "a screen, still",
  growing: "a screen grows out of its card, over the menu",
  grown: "the growing screen covers the menu, which is put away",
  peeking: "a Back swipe on a screen: the screen follows the finger, and the menu comes in behind it",
  backKey: "the Back key is down (the app sent its start, and Back follows): the screen is on its way out",
  springBack: "a cancelled Back swipe: the screen springs back",
  leaving: "a Back swipe let go: the screen slides the rest of the way, and the menu is the page from here",
  landed: "the slide is over while the finger that hurried it is still down: the menu takes over when it lifts",
};
// The <html> classes each state shows (app.css; app/app-pre.js reads them for the trace)
const NAV_CLASSES = {
  menu:       ["menupage"],menuGrow: ["menupage","menupop"],exitPeek: ["menupage"],exiting: ["menupage",],
  screen:     [],        growing: ["cardgrow"],grown: ["cardgrow","grown",  ],
  peeking:    ["peekback"],backKey: ["peekback"],springBack: ["peekback"],leaving: ["peekback"],landed: ["peekback",],
};
// The states on the menu's side: the menu is the page, or is about to be
const NAV_MENU = new Set(["menu", "menuGrow", "exitPeek", "exiting"]);

// What each input does in each state. The inputs:
//   press, lift   a finger goes down, and lifts
//   tap           a finger's tap
//   click         a click the page makes itself (Back pressing the arrow, a tap passed on to what rests
//                 under the finger)
//   edge          a swipe in from the page's own left edge begins (the App view, and Android that leaves
//                 the edge to the app)
//   backStart, backMove, backCancel   the app's Back gesture (or the Back key) starts, moves, is cancelled
//   back          Back itself: the gesture let go, or the key
// The verbs:
//   run     it acts now, on what is there
//   finish  the motion running now is put at its end at once, then the input acts on what is there
//   hurry   the motion goes on faster to its end; the tap that follows goes to what rests under the finger
//   queue   the input waits for the screen's slide (the one about to start, or the one running), which
//           hurries; the tap then goes to what rests under the finger
//   ignore  nothing happens
// The dialog row: an open dialog, the tutorial or search takes the inputs while the page under it is
// still or growing (Back closes it first, and no Back swipe starts under it). A second finger while a Back
// swipe holds the page, and any tap while the editor leaves, are ignored: what they would open has nowhere
// to go (the swipe still owns the page, the editor is closing).
const NAV_INPUTS = ["press", "lift", "tap", "click", "edge", "backStart", "backMove", "backCancel", "back"];
const NAV_TABLE = {
  //          press     lift   tap       click     edge      backStart backMove  backCancel back
  menu:       ["run",    "run", "run",    "run",    "run",    "run",    "ignore", "ignore", "run"],
  menuGrow:   ["hurry",  "run", "finish", "finish", "run",    "finish", "ignore", "ignore", "finish"],
  exitPeek:   ["ignore", "run", "ignore", "run",    "ignore", "run",    "run",    "run",    "run"],
  exiting:    ["ignore", "run", "ignore", "ignore", "ignore", "ignore", "ignore", "ignore", "ignore"],
  screen:     ["run",    "run", "run",    "run",    "run",    "run",    "ignore", "ignore", "run"],
  growing:    ["run",    "run", "run",    "run",    "run",    "finish", "ignore", "ignore", "run"],
  grown:      ["run",    "run", "run",    "run",    "run",    "finish", "ignore", "ignore", "run"],
  peeking:    ["ignore", "run", "ignore", "run",    "ignore", "run",    "run",    "run",    "run"],
  backKey:    ["queue",  "run", "queue",  "run",    "ignore", "run",    "run",    "run",    "run"],
  springBack: ["run",    "run", "finish", "finish", "ignore", "run",    "ignore", "ignore", "ignore"],
  leaving:    ["hurry",  "run", "queue",  "finish", "ignore", "finish", "ignore", "ignore", "ignore"],
  landed:     ["hurry",  "run", "finish", "finish", "ignore", "finish", "ignore", "ignore", "ignore"],
  dialog:     ["run",    "run", "run",    "run",    "ignore", "ignore", "ignore", "ignore", "run"],
};
// the states in which an open dialog, the tutorial or search takes the inputs (the dialog row)
const NAV_STILL = new Set(["menu", "screen", "growing", "grown"]);

const nav = {
  state: "screen", // (the page starts as a screen; the menu takes over at once, app-post.js)
  is: (...s) => s.includes(nav.state),
  // the menu is the page, or is about to be
  get menu() { return NAV_MENU.has(nav.state); },
  // what lies over the page: a dialog, the tutorial or search (their own files open and close them)
  over() {
    const tut = $("tut");
    return $("dlg").classList.contains("open") ? "dialog" : tut && tut.classList.contains("on") ? "tutorial" : searching ? "search" : null;
  },
  // what the input does now (NAV_TABLE)
  verb(input) {
    const o = NAV_STILL.has(nav.state) && nav.over(), v = NAV_TABLE[o ? "dialog" : nav.state][NAV_INPUTS.indexOf(input)];
    if (v !== "run" && input !== "backMove") __trace.mark("input", `${input} while ${o || nav.state}: ${v}`);
    return v;
  },
  // the page moves to another state; its classes follow
  go(to, why) {
    const from = nav.state;
    if (to === from) return;
    if (!NAV_CLASSES[to]) throw new Error("nav: no state " + to);
    const c = document.documentElement.classList, was = NAV_CLASSES[from], now = NAV_CLASSES[to];
    for (const x of was) if (!now.includes(x)) c.remove(x);
    for (const x of now) if (!was.includes(x)) c.add(x);
    nav.state = to;
    __trace.mark("state", `${from} -> ${to}${why ? ": " + why : ""}`);
  },
  // a few frames without transitions: what changes now is in place at once (the menu put away or taking over)
  quiet() {
    const c = document.documentElement.classList, still = $("picker").dataset, n = ++quietN; c.add("peekreset"); still.still = "";
    requestAnimationFrame(() => requestAnimationFrame(() => { if (n === quietN) { c.remove("peekreset"); delete still.still; } }));
  },
};
let quietN = 0;
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { nav };
expose({
  NAV_CLASSES: () => NAV_CLASSES,
  NAV_INPUTS: () => NAV_INPUTS,
  NAV_MENU: () => NAV_MENU,
  NAV_STATES: () => NAV_STATES,
  NAV_STILL: () => NAV_STILL,
  NAV_TABLE: () => NAV_TABLE,
  nav: () => nav,
  quietN: () => quietN,
}, { quietN: v => (quietN = v) });
