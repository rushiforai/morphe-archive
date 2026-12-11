"use strict";
// One owner for each motion, and lifetimes for what a screen or a story starts (ES modules plan, phase 9).
//
// motion.play(el, slot, keyframes, timing): every motion of an element runs in a slot, a name for the group
// of properties it moves ("grow", "fade", "pop"...). A slot holds one motion: a new one in a busy slot
// starts from where the old one has the element on screen now, and the old one is cancelled. So handing a
// moving element over to the next motion is done here, once, not solved again by each feature (two motions
// on one property at once was the shape of the menu flashes, v175).
// motion.done(el, slot) is the wait for it: true when the motion reached its end, false when it was
// cancelled or replaced (the new owner then takes care of the element). motion.transition(el, prop, ms)
// waits for a CSS transition the same way: its own end is the signal, the clock only a net for one that
// never starts or is cut short.
//
// lifetime(): timers, frames, listeners and motions started for something that ends (a pass of a story, a
// demo's run, a screen) are stopped together when it ends, so a late callback of the old one never runs in
// the new one. The clock's tracks (core.js) keep one per run. DisposableStack holds the cleanups where the
// browser has it (Chromium 134 and later); elsewhere a list does the same.
import "./dom.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";

// A length that CSS and JS share, from :root (base.css): "280ms" -> 280, "44px" -> 44. The styles are applied before
// the modules run (the page inlines them in the app), so a missing one is a loud error, not a silent 0.
function cssNum(name) {
  const v = parseFloat(getComputedStyle(document.documentElement).getPropertyValue(name));
  if (!(v >= 0)) throw new Error("css variable " + name + " is missing");
  return v;
}

// what moves a part on screen: a thumb, glass fill or pill read for where it rests must have every one of these
// transitions finished, not only transform (Customize captions' thumb slides by left and width, Dec 10; the Morphe
// design's switch knob by left and width too)
const MOVE_PROPS = new Set(["transform", "translate", "left", "right", "top", "bottom", "inset", "width", "height", "margin-left", "margin-top"]);
const isMove = a => a instanceof CSSTransition && MOVE_PROPS.has(a.transitionProperty);
const SLOTS = new WeakMap(); // element -> Map(slot -> Animation)
const TIMING_KEYS = new Set(["offset", "easing", "composite"]);
const motion = {
  // keyframes: a list, or a function that makes it once the slot is free (to measure the element at rest)
  play(el, slot, keyframes, timing) {
    let slots = SLOTS.get(el);
    if (!slots) SLOTS.set(el, (slots = new Map()));
    const old = motion.get(el, slot);
    let now = null;
    if (old) {
      // what the old one shows now, read while it still applies; the new motion starts from there
      const cs = getComputedStyle(el); now = {};
      for (const k of old.effect.getKeyframes()) for (const p of Object.keys(k)) if (!TIMING_KEYS.has(p) && p !== "computedOffset" && cs[p] !== undefined) now[p] = cs[p];
      old.cancel();
    }
    if (typeof keyframes === "function") keyframes = keyframes();
    if (now && Array.isArray(keyframes) && keyframes.length) {
      const first = { ...keyframes[0] };
      for (const p of Object.keys(first)) if (p in now) first[p] = now[p];
      keyframes = [first, ...keyframes.slice(1)];
    }
    const a = el.animate(keyframes, timing);
    slots.set(slot, a);
    const free = () => { if (slots.get(slot) === a) slots.delete(slot); };
    a.addEventListener("finish", free); a.addEventListener("cancel", free);
    return a;
  },
  // the motion running (or waiting, or paused) in el's slot, or null
  get(el, slot) {
    const a = SLOTS.get(el)?.get(slot);
    return a && a.playState !== "idle" && a.playState !== "finished" ? a : null;
  },
  // resolves when el's slot is free: true when its motion reached its end, false when it was cancelled or
  // replaced (never rejects)
  done(el, slot) {
    const a = motion.get(el, slot);
    return a ? a.finished.then(() => true, () => false) : Promise.resolve(true);
  },
  cancel(el, slot) { const a = motion.get(el, slot); if (a) a.cancel(); },
  // resolves when el's CSS transition of prop (expected to take ms) ends, or ms + 150 later at the latest
  transition(el, prop, ms) {
    const { promise, resolve } = Promise.withResolvers();
    const end = e => { if (e && (e.target !== el || e.propertyName !== prop)) return; clearTimeout(t); el.removeEventListener("transitionend", end); resolve(); };
    el.addEventListener("transitionend", end);
    const t = setTimeout(end, ms + 150);
    return promise;
  },
};

function lifetime() {
  const stack = typeof DisposableStack === "function" ? new DisposableStack() : listStack();
  const timers = new Set(), intervals = new Set(), frames = new Set();
  let over = false;
  stack.defer(() => {
    timers.forEach(clearTimeout); intervals.forEach(clearInterval); frames.forEach(cancelAnimationFrame);
    timers.clear(); intervals.clear(); frames.clear();
  });
  const life = {
    get over() { return over; },
    // fn after ms, unless the lifetime has ended by then
    timeout(fn, ms) { const id = setTimeout(() => { timers.delete(id); if (!over) fn(); }, ms); timers.add(id); return id; },
    interval(fn, ms) { const id = setInterval(() => { if (!over) fn(); }, ms); intervals.add(id); return id; },
    // fn on the next frame, unless the lifetime has ended by then
    frame(fn) { const id = requestAnimationFrame(t => { frames.delete(id); if (!over) fn(t); }); frames.add(id); return id; },
    // a listener that goes when the lifetime ends
    listen(target, type, fn, opts) { target.addEventListener(type, fn, opts); stack.defer(() => target.removeEventListener(type, fn, opts)); },
    // anything else to undo when it ends (cancelling a motion, removing a node)
    defer(fn) { stack.defer(fn); },
    dispose() { if (over) return; over = true; stack.dispose(); },
  };
  if (typeof Symbol.dispose === "symbol") life[Symbol.dispose] = life.dispose;
  return life;
}
// DisposableStack's part that lifetime() uses: cleanups run once, last added first
function listStack() {
  const fns = [];
  return { defer: fn => { fns.push(fn); }, dispose: () => { while (fns.length) { try { fns.pop()(); } catch (e) { setTimeout(() => { throw e; }); } } } };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { cssNum, isMove, motion, lifetime };
expose({ cssNum: () => cssNum, MOVE_PROPS: () => MOVE_PROPS, isMove: () => isMove, SLOTS: () => SLOTS,
  TIMING_KEYS: () => TIMING_KEYS, motion: () => motion, lifetime: () => lifetime, listStack: () => listStack },
  { cssNum: v => (cssNum = v), lifetime: v => (lifetime = v), listStack: v => (listStack = v) });
