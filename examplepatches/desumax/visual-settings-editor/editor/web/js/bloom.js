"use strict";
// ---------- The light under a tap ("Bloom", Max, Dec 30) ----------
// A tap lights the part it lands on: a soft light opens from the finger over the whole part and fades, and the part sinks
// a little and springs back. The light is one picture that is only scaled and faded and the part is only scaled, so the
// phone's compositor runs it. It lies behind the words, and in the Morphe and Original designs it is 60% as strong.
// A press that turns into a scroll, a drag or a Back swipe takes it away at once.
// To the rest of the page it is drawing, not content (LENS_NODES, GLASS_CLASSES; its motions carry the id "bloom").
import "./stage-glass.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { cssVar } from "./list-popups.js";
import { theme, ytDark } from "./layout.js";

// The parts, the first match counts. light, warp: how strong, 0 to 1. now: nothing scrolls under it, so it starts with the
// finger; the others wait BLOOM_WAIT, by which a scroll has begun. up: the light is on the card around it (upGlass: in the
// Glass design only). flat: not in the Glass design, where the part has a glass of its own. own: a tap on one of these in
// it is not a tap on the part. calm: does not sink in the Glass design (its toggle's glass glides on it then and would be
// measured again at every frame). free: works on a locked card. carry: the screen it opens takes the light on.
const BLOOM_KINDS = [
  { sel: "#pickGrid .pick", light: .9, warp: 1, now: true, carry: true },
  { sel: "#pickGrid .themetog", light: .8, warp: .6, own: ".lt7", calm: true },
  { sel: "#barOff", light: .6, warp: 1, now: true }, // (its small red words were hard to read in more)
  { sel: "#dlgBox .dbtn, .tut .ok", light: 1, warp: 1, now: true },
  { sel: ".appbar .iconbtn", light: .9, warp: .5, now: true, flat: true },
  { sel: ".appbar .seg", light: .9, warp: 0, now: true, flat: true }, // (shrunk, its gliding pill landed with a jump; .seg3 is the same)
  { sel: ".seg3", light: .7, warp: 0, flat: true },
  { sel: "#tabs .tab7", light: .9, warp: 0, flat: true }, // (its edge showed while it sank)
  { sel: "#dlgBox .chopt", light: .9, warp: .8 },
  { sel: ".selbtn", light: 1, warp: .8, up: ".row", upGlass: true },
  { sel: ".ctl .opt, .lt7, .sw", light: .7, warp: .8, up: ".row" },
  { sel: "#list :is(.actpill, .lreset, .kidnote-go)", light: 1, warp: 1 },
  { sel: "#list .goto", light: 1, warp: 1, free: true },
  { sel: "#list .band", light: .8, warp: .3 },
  { sel: "#list .sres", light: .9, warp: .5 },
  { sel: "#list .row", light: .75, warp: .7, own: "button, input, select, textarea, a, .ctl .opt, .sw, .lt7, .lst, .wheel, .sg" },
];
const BLOOM_WAIT = 45, BLOOM_SPREAD = 420, BLOOM_IN = 90, BLOOM_OUT = 340, BLOOM_DROP = 130, BLOOM_PRESS = 130, BLOOM_BACK = 460; // ms
const BLOOM_TONE = .6, BLOOM_DISC = 128, BLOOM_EASE = "cubic-bezier(.16,.7,.3,1)", BLOOM_SINK = "cubic-bezier(.2,.7,.3,1)"; // (BLOOM_DISC: px, the light's picture)
const blooms = new Set(); // the ones on the page
let bloomHeld = null, bloomCard = null; // the finger's, and the menu card's whose screen may open

const bloomPlay = (el, frames, o) => { const a = el.animate(frames, { fill: "both", ...o }); a.id = "bloom"; return a; };
function bloomFind(t) {
  if (GLIDE_REDUCED.matches) return null; // (reduced motion: a card changes at once, and nothing on it fades)
  const k = BLOOM_KINDS.find(k => t.closest(k.sel)); if (!k || (k.flat && theme === "glass")) return null;
  const el = t.closest(k.sel), own = k.own && t.closest(k.own); if (own && own !== el && el.contains(own)) return null;
  return el.matches(":disabled") || el.closest(".asleep, .lift, .lifted, .lk7, .trial7") || (!k.free && el.closest(".dis, [aria-disabled=true]")) ? null : { k, el };
}
// a part filled with a light colour takes a darker light, as everything does in the light looks
function bloomPale(host) { const [r, g, b, a = 1] = (getComputedStyle(host).backgroundColor.match(/[\d.]+/g) || [0, 0, 0]).map(Number); return a > .5 && r * .3 + g * .59 + b * .11 > 140; }
// the light, at x, y of a part w by h px
function bloomLight(x, y, w, h, light, dark) {
  const e = document.createElement("div"), k = light * (theme === "glass" ? 1 : BLOOM_TONE) * (dark ? .55 : 1);
  const ink = (dark ? { glass: "40,80,170", m3: "0,60,140", yt: "0,0,0" } : { glass: "225,236,255", m3: "190,215,255", yt: "255,255,255" })[theme], c = a => `rgba(${ink},${(a * k).toFixed(3)})`;
  e.className = "bloom"; e.setAttribute("aria-hidden", "true");
  e.innerHTML = `<i style="left:${x - BLOOM_DISC / 2}px;top:${y - BLOOM_DISC / 2}px;background:radial-gradient(closest-side, ${c(.2)}, ${c(.14)} 45%, ${c(.06)} 78%, transparent)"></i>`;
  const s = Math.hypot(Math.max(x, w - x), Math.max(y, h - y)) * 2.5 / BLOOM_DISC; // (a quarter past the farthest corner)
  e._open = o => bloomPlay(e.firstChild, { transform: [`scale(${s / 10})`, `scale(${s})`] }, { duration: BLOOM_SPREAD, easing: BLOOM_EASE, ...o });
  return e;
}
function bloomStart(p) {
  if (p.host || p.dead || !p.el.isConnected) return; // (a glass toggle picks as the finger lifts, and its pop-up is drawn anew)
  const { k, el } = p, glass = theme === "glass", host = p.host = (k.up && (glass || !k.upGlass) && el.closest(k.up)) || el;
  const r = host.getBoundingClientRect(), w = host.offsetWidth, h = host.offsetHeight, z = r.width / w || 1, x = (p.x - r.left) / z, y = (p.y - r.top) / z;
  // where it is, to find it again when a tap draws its card anew
  const root = el.closest("[data-row]"); p.row = root?.dataset.row; p.nth = root === el ? -1 : [...(root || document).querySelectorAll(k.sel)].indexOf(el);
  p.light = bloomLight(x, y, w, h, k.light, !ytDark() || bloomPale(host)); p.at = { x: x / w, y: y / w, h: h / w }; p.t0 = performance.now();
  // (in the Glass design a control on a card moves as glass does: only the light is added)
  p.sinks = k.warp && (!glass || (host === el && !k.calm)) && !el.matches(".lqhold");
  if (p.sinks) { const q = host === el ? { width: w, height: h } : el.getBoundingClientRect(); p.to = 1 - Math.min(.055, 7 / Math.max(q.width, q.height)) * k.warp * (glass ? 1 : BLOOM_TONE); }
  blooms.add(p); bloomPut(p);
  p.light._open(); p.glow = bloomPlay(p.light.firstChild, { opacity: [0, 1] }, { duration: BLOOM_IN, easing: "ease-out" });
  if (p.sinks) p.move = bloomPlay(el, { scale: [1, p.to] }, { duration: BLOOM_PRESS, easing: BLOOM_SINK });
  bloomCard = k.carry ? p : null;
}
const bloomPut = p => { p.host.classList.add("bloomed"); if (p.sinks) p.el.classList.add("bloomsink"); p.host.prepend(p.light); }; // (first: the menu cards' last part has a rule of its own)
// off: the press became something else
function bloomEnd(p, off) {
  if (!p.host && off) p.dead = true; else bloomStart(p); // (a tap shorter than the wait)
  if (!p.host || p.ended) return; p.ended = true;
  if (off) bloomCard = null;
  // Each motion takes over from the one before it, where that is now, and keeps its end until it is due: two motions of
  // one kind on a part would be run by the page at every frame, not by the compositor.
  const t = performance.now() - p.t0, far = a => a.effect.getComputedTiming().progress ?? 1, take = (a, el, frames, duration) => { const n = bloomPlay(el, frames, { duration }); a.cancel(); return n; };
  const hold = Math.max(0, BLOOM_SPREAD / 2 - t), d = hold + BLOOM_OUT, was = far(p.glow), all = [p.glow = take(p.glow, p.light.firstChild, off ? { opacity: [was, 0] }
    : [{ opacity: was, easing: "ease-out" }, { opacity: 1, offset: Math.max(0, BLOOM_IN - t) / d }, { opacity: 1, offset: hold / d, easing: "cubic-bezier(.3,0,.6,1)" }, { opacity: 0 }], off ? BLOOM_DROP : d)];
  // (a card lifted to be moved has had its motions taken off, list-menu.js)
  if (p.move && p.move.playState !== "idle") {
    const rest = Math.max(0, BLOOM_PRESS - t), s = rest + BLOOM_BACK;
    all.push(p.move = take(p.move, p.el, [{ scale: 1 + (p.to - 1) * far(p.move), easing: BLOOM_SINK }, { scale: p.to, offset: rest / s, easing: cssVar("--spring") || "ease-out" }, { scale: 1 }], s));
  }
  Promise.allSettled(all.map(a => a.finished)).then(() => bloomGone(p));
  if (blooms.has(p)) { p.watch = new MutationObserver(() => bloomKeep(p)); p.watch.observe($("phone"), { childList: true, subtree: true }); bloomKeep(p); }
}
function bloomGone(p) {
  if (!blooms.delete(p)) return;
  p.watch?.disconnect();
  p.light.remove(); p.move?.cancel();
  const still = [...blooms]; if (!still.some(q => q.host === p.host)) p.host.classList.remove("bloomed"); if (!still.some(q => q.sinks && q.el === p.el)) p.el.classList.remove("bloomsink");
}
// A tap may draw its card anew: the light and the spring go on in the new one, from where they were. A part that is
// gone (a search result) takes them with it. (Told by the page's changes, before the next
// frame is drawn.)
function bloomKeep(p) {
  if (!blooms.has(p)) return;
  if (!p.light.isConnected) {
    const root = p.row ? document.querySelector(`#list [data-row="${CSS.escape(p.row)}"]`) : document, el = root && (p.nth < 0 ? root : root.querySelectorAll(p.k.sel)[p.nth]);
    if (!el) return bloomGone(p);
    p.host = p.host === p.el ? el : el.closest(p.k.up) || el; p.el = el; bloomPut(p); if (p.move) p.move.effect.target = el;
  } else if (!p.host.classList.contains("bloomed")) bloomPut(p);
}
// A menu card's screen grows out of it (app-post.js cardGrow, whose clock these motions join): the light goes on in the
// screen, from the same spot, at under half its strength.
function bloomCarry(duration) {
  const p = bloomCard, sc = $("scroller"); bloomCard = null; if (!p) return [];
  const w = sc.clientWidth, h = sc.clientHeight, e = bloomLight(p.at.x * w, p.at.y * Math.min(w, h / p.at.h), w, h, p.k.light * .45, !ytDark());
  e.style.cssText = `top:${sc.scrollTop}px;bottom:auto;height:${h}px;z-index:60`; sc.append(e);
  const a = bloomPlay(e.firstChild, { opacity: [1, 1, 0], offset: [0, .25, 1] }, { duration, easing: "ease-in-out" }); a.finished.catch(() => {}).then(() => e.remove());
  return [e._open({ duration }), a];
}

// (a press the App view keeps for itself, a part passing under the finger, never gets here: app-post.js stops it)
addEventListener("pointerdown", e => {
  if (bloomHeld) bloomEnd(bloomHeld, true); bloomHeld = bloomCard = null;
  const f = e.isPrimary && !e.button && e.target.closest && bloomFind(e.target); if (!f) return;
  const p = bloomHeld = { ...f, x: e.clientX, y: e.clientY }, t0 = performance.now();
  // (counted in frames: the browser holds timers back after a touch)
  const wait = () => { if (p.host || p.dead) return; if (p.k.now || performance.now() - t0 >= BLOOM_WAIT) bloomStart(p); else requestAnimationFrame(wait); };
  wait();
});
const bloomOff = off => { const p = bloomHeld; if (p) { bloomHeld = null; bloomEnd(p, off); } };
addEventListener("pointermove", e => { if (bloomHeld && Math.hypot(e.clientX - bloomHeld.x, e.clientY - bloomHeld.y) > 10) bloomOff(true); }, { capture: true, passive: true });
addEventListener("pointercancel", () => bloomOff(true), true);
addEventListener("pointerup", () => bloomOff(false), true);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { bloomCarry };
expose({
  BLOOM_BACK: () => BLOOM_BACK,
  BLOOM_DISC: () => BLOOM_DISC,
  BLOOM_DROP: () => BLOOM_DROP,
  BLOOM_EASE: () => BLOOM_EASE,
  BLOOM_IN: () => BLOOM_IN,
  BLOOM_KINDS: () => BLOOM_KINDS,
  BLOOM_OUT: () => BLOOM_OUT,
  BLOOM_PRESS: () => BLOOM_PRESS,
  BLOOM_SINK: () => BLOOM_SINK,
  BLOOM_SPREAD: () => BLOOM_SPREAD,
  BLOOM_TONE: () => BLOOM_TONE,
  BLOOM_WAIT: () => BLOOM_WAIT,
  bloomCard: () => bloomCard,
  bloomCarry: () => bloomCarry,
  bloomEnd: () => bloomEnd,
  bloomFind: () => bloomFind,
  bloomGone: () => bloomGone,
  bloomHeld: () => bloomHeld,
  bloomKeep: () => bloomKeep,
  bloomLight: () => bloomLight,
  bloomOff: () => bloomOff,
  bloomPale: () => bloomPale,
  bloomPlay: () => bloomPlay,
  bloomPut: () => bloomPut,
  bloomStart: () => bloomStart,
  blooms: () => blooms,
}, { bloomCard: v => (bloomCard = v), bloomHeld: v => (bloomHeld = v) });
