"use strict";
// The lock on a locked setting's control, and its opening.
import "./list-glide.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { ULK_MS } from "./list-glide.js";
import { lensMap, lensInstance, LENS_MOTION, motionLensOK } from "./layout.js";

// copies of old rows (kept on screen while they fold away) must not bring a finished or running badge back
// ---- The lock on a locked setting's control, and its opening
// The gold lock (same colour as the "Parent setting must be…" line) is drawn in two parts, the shackle
// and the body, so it can open and break.
const LOCK_SVG = `<svg class="lki" viewBox="0 0 24 24" aria-hidden="true"><path class="lks" d="M8 11V8a4 4 0 0 1 8 0v3"/><rect class="lkb" x="5.5" y="10.5" width="13" height="10" rx="2.4"/><circle class="lkk" cx="12" cy="15.5" r="1.5"/></svg>`;
// a <b>, not a <span>: the toggle styles its own spans (its two words)
const LOCK_COVER = `<b class="lk7" aria-hidden="true">${LOCK_SVG}</b>`;
// the cover goes inside the control's own box (a toggle, a switch, a state chip, a box of options)
const withLock = html => html.replace(/<\/(\w+)>\s*$/, `${LOCK_COVER}</$1>`);
const lockHost = row => row.querySelector(".side > .lt7, .side > .sw") || row.querySelector(".txt > .ctl");
// The opening (design A "Doors"), in ULK_MS like the rest of the unlock: the shackle swings
// open on the left door, the lock cracks down the middle and its two halves slide out to both ends with
// the grey, like sliding doors. As they part, each door casts a shadow on the control behind it and shows
// a lit edge, and a shade over the control lifts, so the doors read as in front of it. The control itself
// is never moved, scaled or filtered: that made it settle and shift at the end.
function lockOpening(host) {
  const u = document.createElement("b");
  u.className = "lk7 go"; u.setAttribute("aria-hidden", "true");
  const half = side => `<span class="lkh ${side}"><span class="lkc">${LOCK_SVG}</span><i class="lkab"></i></span>`;
  // each door's shadow and lit edge right above it (and under the other door), faded rather than animated (workbench.css)
  u.innerHTML = `<span class="lkshade"></span>` + half("l") + `<i class="lkds l"></i>` + half("r") + `<i class="lkds r"></i>`;
  host.appendChild(u);
  return u;
}
const lockClosed = (host, u) => u.remove();
// Glass ("the glass effect on setting unlock ... doesn't have glass like refraction on the animation, just
// looks frosted. we want a similar glass effect you did for toggles and tabs"): each door is clear glass that shows
// the control behind it, bent at the door's rim by the same motion lens as the toggles (layout.js lensMap,
// lensInstance). Each door holds a copy of the control, kept still over the control while the door slides away; the
// copy's lens follows the door. It shows once the doors start to part and bends only while they move. One frame
// loop serves every opening at once (reads first, then writes).
const ulkLens = new Set(), ULK_LENS = .5; let ulkLensRaf = 0;
// When several cards open at once, only the first ULK_LENS_MAX doors on screen bend (each is a copy of the control under
// an SVG filter, three for a split one) and only ULK_SPLIT_MAX split; the rest open as plain glass doors
// (Settings button unlocking YouTube's entries stepped on the phone in Glass while Original and Morphe were smooth).
const ULK_LENS_MAX = 2; // (one card: the phone still waited on the GPU with two, Dec 7)
const ULK_SPLIT = 1, ULK_SPLIT_MAX = 2; // (red and blue bent 0 and 2 times as far as green: the doors bend gently, so the liquid glass's 0.36 did not show)
// The doors are made in the next frame, for every opening at once (tapping Niconico comments on and off
// quickly froze the page: a dozen rows unlocking, each door measured right after the last one was written, made the
// browser lay the whole page out about 25 times per tap), and only for controls on screen.
const ulkLensQ = [];
function lockLens(host, u, el = 0, back = false) {
  if (!motionLensOK()) return;
  ulkLensQ.push({ host, u, t0: performance.now() - el, back });
  if (!ulkLensRaf) ulkLensRaf = requestAnimationFrame(ulkLensFrame);
}
function lockLensBuild() {
  const vh = innerHeight;
  // reads, for every opening
  const plans = ulkLensQ.splice(0).map(({ host, u, t0, back }) => {
    if (!host.isConnected || !u.isConnected || !host.offsetWidth) return null;
    const r = host.getBoundingClientRect(); if (r.bottom < 0 || r.top > vh) return null;
    const cs = getComputedStyle(host);
    return { host, t0, back, rad: parseFloat(cs.borderTopLeftRadius) || 0, col: cs.color, w: host.offsetWidth, h: host.offsetHeight, doors: [...u.querySelectorAll(".lkh")].map(d => [d, d.offsetWidth, d.offsetHeight]) };
  }).filter(Boolean);
  // then the writes. On Full glass the doors split red and blue as the liquid glass does (ULK_SPLIT of the bend), for
  // the first ULK_SPLIT_MAX doors on screen; more at once (a parent with dozens of sub-settings) bend in one pass
  let split = +($("phone").dataset.gt || 0) >= 2 ? ULK_SPLIT_MAX : 0;
  let room = ULK_LENS_MAX - [...ulkLens].filter(L => L.c.isConnected).length;
  for (const P of plans) for (const [d, dw, dh] of (room >= P.doors.length ? (room -= P.doors.length, P.doors) : [])) { // (both doors of a card, or neither)
    const c = P.host.cloneNode(true);
    c.querySelectorAll(".lk7, glide-layer, .glayer, .lqbub, .lqgl").forEach(e => e.remove()); c.querySelectorAll("[id]").forEach(e => e.removeAttribute("id"));
    c.removeAttribute("id"); c.classList.add("lkcopy"); c.classList.remove("gliding", "glanding", "lqhold", "lensing", "lqflat"); c.setAttribute("aria-hidden", "true"); c.inert = true;
    c.style.width = P.w + "px"; c.style.height = P.h + "px"; c.style.color = P.col;
    d.prepend(c);
    ulkLens.add({ host: P.host, d, c, t0: P.t0, back: P.back, rim: split > 0 ? rimOn(d.querySelector(".lkab")) : null, inst: lensInstance(c, lensMap(dw, dh, P.rad, LENS_MOTION), P.w, P.h, { split: split-- > 0 ? ULK_SPLIT : 0, idle: true }) });
  }
}
// the rim's red and blue edge is drawn (and blended) only on the doors that split (glass.css .lkab.lkrim)
const rimOn = ab => { if (ab) ab.classList.add("lkrim"); return ab; };
function ulkLensFrame() {
  ulkLensRaf = 0; if (ulkLensQ.length) lockLensBuild(); const now = performance.now(), live = [];
  for (const L of ulkLens) {
    if (!L.c.isConnected || now - L.t0 > ULK_MS + 40) { L.inst.remove(); ulkLens.delete(L); continue; }
    live.push([L, L.host.getBoundingClientRect(), L.d.getBoundingClientRect(), L.host.offsetWidth || 1, L.d.offsetWidth || 1]);
  }
  for (const [L, h, d, w, dw] of live) {
    const k = h.width / w || 1, s = d.width / (dw * k) || 1, p0 = (now - L.t0) / ULK_MS, p = L.back ? 1 - p0 : p0; // k: the page's zoom, s: the door's own scale (a lock closing again runs it backwards)
    L.c.style.transform = `translate(${((h.left - d.left) / (k * s)).toFixed(2)}px, ${((h.top - d.top) / (k * s)).toFixed(2)}px) scale(${(1 / s).toFixed(4)})`;
    L.inst.place((d.left - h.left) / k, (d.top - h.top) / k);
    // bent as strongly as a toggle's glass at a brisk pace (ULK_LENS), easing in as the doors start to part (30 %) and
    // out as they leave: at full strength all the way the words melted at the crack
    const bend = Math.max(0, Math.sin(Math.PI * Math.min(1, Math.max(0, (p - .3) / .65))));
    L.inst.set(ULK_LENS * bend);
    if (L.rim) { const v = bend.toFixed(2); if (L.ab !== v) { L.ab = v; const o = (2 * v).toFixed(2); L.rim.style.boxShadow = v > 0 ? `inset ${o}px ${o}px 0 0 rgba(255,40,40,${(.8 * v).toFixed(2)}), inset -${o}px -${o}px 0 0 rgba(40,120,255,${(.85 * v).toFixed(2)})` : "none"; } } // (the rim's colour split)
  }
  if (ulkLens.size) ulkLensRaf = requestAnimationFrame(ulkLensFrame);
}
const stripUnlock = root => { root.querySelectorAll(".ulk, .lk7.go").forEach(e => e.remove()); (root.matches?.(".row") ? [root] : []).concat([...root.querySelectorAll(".row")]).forEach(r => { r.classList.remove("unlock", "relock"); delete r.dataset.ulk; }); };
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { LOCK_COVER, withLock, lockHost, lockOpening, lockClosed, lockLens, stripUnlock };
expose({ LOCK_SVG: () => LOCK_SVG, LOCK_COVER: () => LOCK_COVER, withLock: () => withLock, lockHost: () => lockHost,
  lockOpening: () => lockOpening, lockClosed: () => lockClosed, ulkLens: () => ulkLens, ULK_LENS: () => ULK_LENS,
  ulkLensRaf: () => ulkLensRaf, ULK_LENS_MAX: () => ULK_LENS_MAX, ULK_SPLIT: () => ULK_SPLIT,
  ULK_SPLIT_MAX: () => ULK_SPLIT_MAX, ulkLensQ: () => ulkLensQ, lockLens: () => lockLens,
  lockLensBuild: () => lockLensBuild, rimOn: () => rimOn, ulkLensFrame: () => ulkLensFrame,
  stripUnlock: () => stripUnlock },
  { lockOpening: v => (lockOpening = v), ulkLensRaf: v => (ulkLensRaf = v), lockLens: v => (lockLens = v),
  lockLensBuild: v => (lockLensBuild = v), ulkLensFrame: v => (ulkLensFrame = v) });
