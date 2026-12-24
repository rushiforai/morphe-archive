"use strict";
// Option pills' fitting, and the glide: one motion for every picked thumb.
import "./list-render.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { isMove } from "./motion.js";
import { I, section, selected, LS, parentsOk } from "./core.js";
import { sectionOf } from "./stories/members.js";
import { listQuiet, fitCards } from "./list.js";
import { editorRuleUnmet, blockerOf } from "./list-needs.js";
import { fitLines } from "./list-fit.js";
import { LOCK_COVER, lockHost, lockOpening, lockClosed, lockLens } from "./list-lock.js";
import { sizeAnim } from "./select.js";
import { liquidGlide, liquidTapSwitch } from "./liquid.js";

// Option pills: as many columns as the longest label allows on this screen width, then the rows evened
// out (6 speeds a row, 5 qualities, all pitches on one line when they fit), worked out again whenever
// the list is drawn or the window changes size. Nothing is fixed per setting.
let optCtx = null;
// Every pill in a box gets the width of the one with the longest text. When an even row would stretch
// them far past that (a few long options, one per line), they keep that width instead of filling the line.
// What fitPills reads from the page, read for every box before any box is changed: reading after each
// write made the browser lay the whole list out again once per box (performance).
function pillsMeasure(box, pills) {
  const W = box.clientWidth; if (!W || !pills.length) return null;
  const cs = getComputedStyle(pills[0]);
  return { W, fontSize: cs.fontSize, font: `${cs.fontWeight} ${cs.fontSize} ${cs.fontFamily}`, gap: parseFloat(getComputedStyle(box).columnGap) || 6 };
}
function fitPills(box, pills, textOf, chrome, tight = false, pre) {
  box.style.removeProperty("--lcenter");
  if (!pre) { box.classList.remove("tight"); box.style.removeProperty("--tight-fs"); pre = pillsMeasure(box, pills); }
  if (!pre) return;
  const { W, gap } = pre, cs = { fontSize: pre.fontSize };
  optCtx = optCtx || document.createElement("canvas").getContext("2d"); optCtx.font = pre.font;
  let need = Math.ceil(Math.max(...pills.map(o => optCtx.measureText(textOf(o)).width)) + chrome), colCap = Infinity;
  // Pills that fit one line at their own widths share it in proportion to their text, before any label is broken onto two
  // lines to gain a column (Dec 11, Max: Litho logging's "Path and buffer" took two lines with room left on the line)
  { const own = pills.map(o => Math.ceil(optCtx.measureText(textOf(o)).width + chrome)), sum = own.reduce((a, b) => a + b, 0) + gap * (pills.length - 1);
    if (pills.length > 1 && Math.floor((W + gap) / (need + gap)) < pills.length && sum <= W) { box.style.gridTemplateColumns = own.map(w => `minmax(${w}px, 1fr)`).join(" "); box.style.justifyContent = ""; return; } }
  // A few long labels (Chinese (Simplified)) take two lines when that gains a column, so one long name
  // does not halve the grid. Each label's best two-line width is its widest half.
  if (!tight || pills.length > 8 || pills.some(o => /\s/.test(textOf(o).trim()))) {
    const w = t => optCtx.measureText(t).width;
    const two = t => { const p = t.split(/\s+/); let b = w(t); for (let i = 1; i < p.length; i++) b = Math.min(b, Math.max(w(p.slice(0, i).join(" ")), w(p.slice(i).join(" ")))); return b; };
    const need2 = Math.ceil(Math.max(...pills.map(o => two(textOf(o)))) + chrome);
    const wraps = pills.filter(o => w(textOf(o)) + chrome > need2).length;
    // Labels of two words or more may take two lines whenever one more column saves a line of pills
    // (Player icon style, 2 columns of 5 lines became 3 of 4), every word kept whole.
    // (columns past the number of pills gain nothing: every pill already fitting on one line keeps its words on one
    // line; "Google Translate" took two lines beside DeepL with half the card empty)
    const colsAt = nd => Math.min(pills.length, Math.max(1, Math.floor((W + gap) / (nd + gap)))), rowsAt = c => Math.ceil(pills.length / Math.min(pills.length, c));
    const c1 = colsAt(need), c2 = Math.min(colsAt(need2), c1 + 1);
    if (colsAt(need2) > c1 && wraps <= Math.max(1, Math.floor(pills.length / 4))) need = need2; // a few long labels: as many columns as fit
    else if (c2 > c1 && rowsAt(c2) < rowsAt(c1)) { need = need2; colCap = c2; } // many: one more column, one line less
  }
  const maxCols = Math.min(colCap, Math.max(1, Math.floor((W + gap) / (need + gap))));
  const n = pills.length, rows = Math.ceil(n / Math.min(n, maxCols)), cols = Math.ceil(n / rows);
  // fill the line only when that stretches the pills by at most a quarter; otherwise each keeps the
  // widest pill's width (three long options one per line stay that long, not the whole card wide)
  // One line beats equal widths: when equal pills would wrap but the pills at their own widths fit
  // on one line (Off · Volume · Brightness · Speed), they share the line in proportion to their text.
  if (maxCols < n) {
    const own = pills.map(o => Math.ceil(optCtx.measureText(textOf(o)).width + chrome)), sum = own.reduce((a, b) => a + b, 0) + gap * (n - 1);
    // (the room left over goes to the shorter pills, evenly: a long label keeps its own width instead of taking most
    // of it, "Default (160)" in Volume steps was wide and its six numbers narrow)
    if (sum <= W) { box.style.gridTemplateColumns = own.map(w => `minmax(${w}px, 1fr)`).join(" "); box.style.justifyContent = ""; return; }
    // Short values that only just miss one line (Auto · 2160p · … · 240p) get a smaller text and the
    // least padding to stay on it, down to 10.5 px text; past that they wrap as usual.
    if (tight) {
      const fs = parseFloat(cs.fontSize), texts = pills.map(o => optCtx.measureText(textOf(o)).width), T = texts.reduce((a, b) => a + b, 0), TC = 8;
      const sc = Math.min(1, (W - TC * n - gap * (n - 1)) / T);
      if (fs * sc >= 10.5) {
        box.classList.add("tight"); box.style.setProperty("--tight-fs", (fs * sc).toFixed(2) + "px");
        box.style.gridTemplateColumns = texts.map(w => { const px = Math.ceil(w * sc + TC); return `minmax(${px}px, ${px}fr)`; }).join(" "); box.style.justifyContent = ""; return;
      }
    }
  }
  const even = (W - gap * (cols - 1)) / cols;
  const fill = cols > 1 && (even <= need * 1.25 || colCap === cols); // a column gained by wrapping: the pills share the line
  box.style.gridTemplateColumns = fill ? `repeat(${cols}, minmax(0, 1fr))` : `repeat(${cols}, ${Math.min(need, W)}px)`;
  box.style.justifyContent = fill ? "" : "center"; // pills that don't fill the line sit in its middle
  // A list's add field stays where it starts, at the box's left, however the entries above it are laid out
  // (Custom filter: the field jumped to the middle when a third entry made one centred column).
  if (box.classList.contains("lst")) box.style.setProperty("--lcenter", fill ? "0px" : Math.max(0, (W - cols * Math.min(need, W) - gap * (cols - 1)) / 2).toFixed(1) + "px");
}
function fitOpts(root = $("list")) {
  const all = q => (Array.isArray(root) ? root : [root]).flatMap(r => [...r.querySelectorAll(q)]); // one box, or the cards just drawn
  const jobs = all(".ctl.optgrid").map(box => [box, [...box.querySelectorAll(".opt")], o => o.textContent, 2 * OPT_PAD + 2, true])
    // list chips (speeds, words): text, then the remove button; the add field takes its own line
    .concat(all(".ctl.lst").map(box => [box, [...box.querySelectorAll(".lchip")], o => o.firstChild ? o.firstChild.textContent : "", LCHIP_CHROME, false]));
  // all writes undone, then all reads, then all writes: one layout for the whole list instead of one per box
  jobs.forEach(([box]) => { box.classList.remove("tight"); box.style.removeProperty("--tight-fs"); });
  const pre = jobs.map(([box, pills]) => pillsMeasure(box, pills));
  jobs.forEach((j, i) => { if (pre[i]) fitPills(...j, pre[i]); });
}
// ---------- Glide: one motion for every picked thumb ----------
// Option grids, the three-way toggles in the menu, the two-way Hide/Show toggles and the tabs all move
// their colour from the old choice to the new one through glideRun(), so they always move alike and a
// new motion is one change here. The motion is drawn by temporary blobs in a .glayer laid over the box
// (under the labels): the control's own thumb or picked fill is hidden while they run (.gliding) and
// shows again, in place, when they finish. Each motion is sampled once into keyframes (transform, size,
// corner, opacity) and played by the compositor-friendly Web Animations engine: no per-frame script.
// A tap during a glide carries on from where the colour is (glideNow).
// The motions are the five iterations from Nov 23 (option-glide/iterations); the preview page can switch
// between them (inspector, "Glide style").
const GLIDE_STYLES = [["pour", "Smooth pour (D1, chosen)"], ["goo", "Goo drop"], ["spring", "Spring slide"], ["lens", "Liquid lens"], ["worm", "Worm"], ["grow", "Grow in place"]];
let glideStyle = (() => { try { const v = localStorage.getItem(LS + "-glide"); return GLIDE_STYLES.some(s => s[0] === v) ? v : "pour"; } catch { return "pour"; } })();
function setGlideStyle(v) { glideStyle = v; try { localStorage.setItem(LS + "-glide", v); } catch { /* storage unavailable */ } }
// smoothstep on 0..1, clamped
const smooth01 = x => { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); };
// Option pills on two different lines of a card ("selecting option pills in settings cards that have multiple lines is
// still very broken", Max, Dec 10): a drop pouring from one line to another crossed the gap and the other pills' words as a
// loose blob, and the new fill only began 140 ms later. Between lines the old fill shrinks away where it is while the new
// one grows in its own pill at once: blob 0 is the new fill (it lands), blob 1 the old one (it goes).
const SWAP_MOTION = { goo: 0, end: 300, draw: (f, t, d) => {
  const p = Math.min(1, d / 300), q = smooth01(p / .6), r = smooth01(p);
  return [{ x: t.x + t.w * (1 - r) * .2, y: t.y + t.h * (1 - r) * .2, w: t.w * (.6 + .4 * r), h: t.h * (.6 + .4 * r), o: r },
    { x: f.x + f.w * q * .2, y: f.y + f.h * q * .2, w: f.w * (1 - .4 * q), h: f.h * (1 - .4 * q), o: 1 - q }];
} };
const GLIDE_REDUCED = matchMedia("(prefers-reduced-motion: reduce)");
// a damped spring from 0 to 1 after t ms: [position, speed] (k stiffness, z damping ratio)
function gSpring(t, k, z) {
  const w0 = Math.sqrt(k), s = t / 1000; if (s <= 0) return [0, 0];
  if (z < 1) { const wd = w0 * Math.sqrt(1 - z * z), e = Math.exp(-z * w0 * s), c = Math.cos(wd * s), sn = Math.sin(wd * s); return [1 - e * (c + (z * w0 / wd) * sn), e * (w0 * w0 / wd) * sn / w0]; }
  const e = Math.exp(-w0 * s); return [1 - e * (1 + w0 * s), w0 * s * e];
}
const gLerp = (a, b, p) => a + (b - a) * p;
// the settings' toggles (switches, two-way toggles, option pills: off/on, show/hide...) change 15 % slower than the
// motions were drawn ("current animation is too fast"); the glass design's toggles too (liquid.js)
const TOGGLE_PACE = .85;
// each motion: the blobs at d ms from the old place f to the new place t ({x, y, w, h} in the box)
const GLIDE_MOTION = {
  // D1 "Smooth pour" (the chosen one): the drop travels on a critically damped spring; the old
  // fill drains into a drop as it leaves and the drop melts into the new fill as it lands, so the colour
  // is always somewhere. Its goo neck is a little wider than goo's (stdDeviation 7, alpha 18 -7).
  // iOS-like landing: the new fill grows on its own spring from the moment the drop is 40% of the
  // way (113 ms); since Dec 1 it stops at its size instead of swelling 6% past it (it spilled over the pill's border).
  pour: { goo: [7, 18, -7], end: 800, draw: (f, t, d) => {
    const sm = smooth01;
    const [p, v0] = gSpring(d, 150, 1), v = v0 * 1.6, oldK = 1 - sm(p / .55), newK = d < 113 ? 0 : Math.min(1, gSpring(d - 113, 180, .66)[0]);
    const fx = f.x + f.w / 2, fy = f.y + f.h / 2, tx = t.x + t.w / 2, ty = t.y + t.h / 2, hor = Math.abs(tx - fx) >= Math.abs(ty - fy);
    const bell = Math.pow(Math.max(0, 1 - Math.abs(2 * p - 1)), .35), s0 = Math.min(f.h, t.h) * .95 * bell, sp = Math.min(1, Math.abs(v) * .6);
    // the landing stays inside the pill it lands in (Translation provider: the bubble swelled past the
    // pill's border at the end of the glide, which broke the motion): the new fill grows to its size without
    // overshooting, and the drop is never wider or taller than the pill it reaches
    const dw = Math.min(s0 * (hor ? 1 + sp * .8 : 1 - sp * .2), p > .5 ? t.w : Infinity), dh = Math.min(s0 * (hor ? 1 - sp * .2 : 1 + sp * .8), p > .5 ? t.h : Infinity), on = p > .005 && p < .995 ? 1 : 0;
    return [{ x: t.x + t.w * (1 - newK) / 2, y: t.y + t.h * (1 - newK) / 2, w: t.w * newK, h: t.h * newK },
      { x: gLerp(fx, tx, p) - dw * on / 2, y: gLerp(fy, ty, p) - dh * on / 2, w: dw * on, h: dh * on },
      { x: f.x + f.w * (1 - oldK) / 2, y: f.y + f.h * (1 - oldK) / 2, w: f.w * oldK, h: f.h * oldK }]; } },
  spring: { end: 520, draw: (f, t, d) => { const [p] = gSpring(d, 560, .78); return [{ x: gLerp(f.x, t.x, p), y: gLerp(f.y, t.y, p), w: gLerp(f.w, t.w, p), h: gLerp(f.h, t.h, p) }]; } },
  lens: { end: 600, draw: (f, t, d) => {
    const [p, v] = gSpring(d, 480, .74), lift = Math.max(0, Math.min(1, Math.abs(v) * 1.2)), dist = Math.hypot(t.x - f.x, t.y - f.y), hor = Math.abs(t.x - f.x) >= Math.abs(t.y - f.y) || !dist;
    const st = 1 + Math.min(.35, lift * .35 * Math.min(1, dist / 60)), sq = 1 - (st - 1) * .45, up = 1 + lift * .1;
    const w = gLerp(f.w, t.w, p) * (hor ? st : sq) * up, h = gLerp(f.h, t.h, p) * (hor ? sq : st) * up, cx = gLerp(f.x + f.w / 2, t.x + t.w / 2, p), cy = gLerp(f.y + f.h / 2, t.y + t.h / 2, p);
    return [{ x: cx - w / 2, y: cy - h / 2, w, h, o: 1 - lift * .25 }]; } },
  worm: { end: 560, draw: (f, t, d) => {
    const fast = gSpring(d, 760, .8)[0], slow = gSpring(Math.max(0, d - 20), 400, .84)[0], right = t.x + t.w / 2 >= f.x + f.w / 2, down = t.y + t.h / 2 >= f.y + f.h / 2;
    const l = gLerp(f.x, t.x, right ? slow : fast), r = gLerp(f.x + f.w, t.x + t.w, right ? fast : slow), tp = gLerp(f.y, t.y, down ? slow : fast), bt = gLerp(f.y + f.h, t.y + t.h, down ? fast : slow);
    return [{ x: l, y: tp, w: r - l, h: bt - tp }]; } },
  // metaball liquid: the old fill shrinks, a drop pulls away from it, travels stretched by its speed and
  // melts into the new fill as it swells (the blobs are joined by the goo filter on the layer)
  goo: { goo: [5, 20, -8], end: 620, draw: (f, t, d) => {
    const [p, v] = gSpring(d, 400, .82), old = Math.max(0, 1 - Math.pow(Math.min(1, d / 270), 1.3)), nw = gSpring(Math.max(0, d - 70), 520, .72)[0];
    const fx = f.x + f.w / 2, fy = f.y + f.h / 2, tx = t.x + t.w / 2, ty = t.y + t.h / 2, hor = Math.abs(tx - fx) >= Math.abs(ty - fy);
    const s0 = Math.min(f.h, t.h) * .9, sp = Math.min(1, Math.abs(v) * .6), dw = s0 * (hor ? 1 + sp * 1.4 : 1 - sp * .25), dh = s0 * (hor ? 1 - sp * .25 : 1 + sp * 1.4), on = p < .97 ? 1 : 0;
    return [{ x: t.x + t.w * (1 - nw) / 2, y: t.y + t.h * (1 - nw) / 2, w: t.w * nw, h: t.h * nw },
      { x: gLerp(fx, tx, p) - dw * on / 2, y: gLerp(fy, ty, p) - dh * on / 2, w: dw * on, h: dh * on },
      { x: f.x + f.w * (1 - old) / 2, y: f.y + f.h * (1 - old) / 2, w: f.w * old, h: f.h * old }]; } },
  // Material 3 Expressive: nothing crosses the other choices; the old fill melts, the new springs out
  grow: { end: 520, draw: (f, t, d) => {
    const out = Math.max(0, 1 - d / 160), g = gSpring(d, 620, .62)[0], w = t.w * g, h = t.h * (.4 + .6 * g);
    return [{ x: t.x + (t.w - w) / 2, y: t.y + (t.h - h) / 2, w, h, r: gLerp(t.h * .2, t.h / 2, Math.min(1, d / 260)) },
      { x: f.x + f.w * (1 - out) * .15, y: f.y + f.h * (1 - out) * .15, w: f.w * (1 - (1 - out) * .3), h: f.h * (1 - (1 - out) * .3), o: out }]; } },
};
// the goo filter of a motion ([blur, alpha gain, alpha offset]), made once per motion
// Nov 24 round 3 (a toggle's travelling pill lost the reflective glass edge, which came back only
// when the glide ended): the goo filter turns every box-shadow into nothing, so the filter now draws the
// landing part's own rim itself (its inset shadows: a ring of n px, a highlight shifted by x/y px) around
// the merged shape, wherever it is. The colour then looks like the part it lands on all the way.
function rimParts(sh) {
  if (!sh || sh === "none") return [];
  return sh.split(/,(?![^(]*\))/).map(x => x.trim()).filter(x => /\binset\b/.test(x)).map(x => {
    const c = (/rgba?\([^)]*\)/.exec(x) || [""])[0], n = x.replace(c, "").replace("inset", "").trim().split(/\s+/).map(parseFloat);
    const m = /rgba?\(([^,]+),([^,]+),([^,)]+)(?:,([^)]+))?\)/.exec(c.replace(/\s/g, ""));
    return m && { rgb: [+m[1] / 255, +m[2] / 255, +m[3] / 255], a: m[4] === undefined ? 1 : +m[4], x: n[0] || 0, y: n[1] || 0, b: n[2] || 0, s: n[3] || 0 };
  }).filter(q => q && !q.b && q.a > 0 && (q.s > 0 || q.x || q.y));
}
function gooFilter([sd, a, b], rim) {
  const parts = rimParts(rim), tag = parts.length ? "_r" + [...JSON.stringify(parts)].reduce((h, ch) => (h * 31 + ch.charCodeAt(0)) >>> 0, 7).toString(36) : "";
  const id = `gGoo${sd}_${a}_${-b}${tag}`;
  if (!document.getElementById(id)) {
    const fx = parts.map((q, i) => (q.s > 0 ? `<feMorphology in="g" operator="erode" radius="${q.s}" result="e${i}"/>` : "")
      + (q.x || q.y ? `<feOffset in="${q.s > 0 ? "e" + i : "g"}" dx="${q.x}" dy="${q.y}" result="e${i}"/>` : "")
      + `<feComposite in="g" in2="e${i}" operator="out" result="b${i}"/><feColorMatrix in="b${i}" type="matrix" values="0 0 0 0 ${q.rgb[0]}  0 0 0 0 ${q.rgb[1]}  0 0 0 0 ${q.rgb[2]}  0 0 0 ${q.a} 0" result="w${i}"/>`).join("");
    const merge = parts.length ? `<feMerge><feMergeNode in="c"/>${parts.map((q, i) => `<feMergeNode in="w${i}"/>`).join("")}</feMerge>` : "";
    document.body.insertAdjacentHTML("beforeend", `<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="${id}" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur in="SourceGraphic" stdDeviation="${sd}"/><feColorMatrix mode="matrix" values="1 0 0 0 0  0 1 0 0 0  0 0 1 0 0  0 0 0 ${a} ${b}" result="g"/><feComposite in="SourceGraphic" in2="g" operator="atop" result="c"/>${fx}${merge}</filter></svg>`);
  }
  return id;
}
// a part's place in a box, in the box's own coordinates (padding box, scrolled content included)
function gRect(el, box) { const b = box.getBoundingClientRect(), r = el.getBoundingClientRect(); return { x: r.left - b.left - box.clientLeft + box.scrollLeft, y: r.top - b.top - box.clientTop + box.scrollTop, w: r.width, h: r.height }; }
// where a running glide's colour is now (the largest blob), or null
function glideNow(box) {
  const g = box._glide; if (!g || !g.layer.isConnected) return null;
  let best = null; g.layer.querySelectorAll("i").forEach(e => { const r = gRect(e, box); if (r.w > 1 && r.h > 1 && (!best || r.w * r.h > best.w * best.h)) best = r; });
  return best;
}
const GLIDE_HANDOFF = 140;
// Nov 28 ("the last frames the round colour transitions to the static squircle positions. this happens
// abruptly, almost feels like a frame drop or hitch"): the goo filter draws the landed colour rounder and a
// little larger than the part's own fill, and that difference went in one short fade after the colour had
// stopped. Now the colour lands while it settles: over the glide's last GLIDE_LAND ms an unfiltered copy of
// the part's own fill (its exact place, corners, colour and rim) comes in under the moving colour, which
// then fades away, so the round merged shape melts into the part's own shape and the part takes over unseen.
const GLIDE_LAND = 240;
// The layer is its own element type, never a span or a b: a toggle's labels are spans styled by their place
// (".lt7[data-at=l] > span:first-of-type"), and a span layer put first made the new label wait for the end.
const GLIDE_TAG = "glide-layer";
// what a part's fill carries besides its colour, for the landing copy: a background image (a Morphe switch
// knob's check or cross) and a border (a Glass option pill's green edge)
function fillPaint(cs) {
  const o = {};
  if (cs.backgroundImage && cs.backgroundImage !== "none") Object.assign(o, { backgroundImage: cs.backgroundImage, backgroundSize: cs.backgroundSize, backgroundPosition: cs.backgroundPosition, backgroundRepeat: cs.backgroundRepeat });
  if (parseFloat(cs.borderTopWidth) > 0 && cs.borderTopStyle !== "none") Object.assign(o, { boxSizing: "border-box", borderWidth: cs.borderWidth, borderStyle: cs.borderStyle, borderColor: cs.borderColor });
  return Object.keys(o).length ? o : null;
}
// the same for an element, read without its transitions (a value caught mid-change would land wrong)
function settledPaint(el) { const keep = el.style.transition; el.style.transition = "none"; const p = fillPaint(getComputedStyle(el)); void el.offsetWidth; el.style.transition = keep; return p; }
// Something that redraws the list from outside a press (the app's answers that come in after a change: Morphe's
// availability, a value it kept) waits until the controls' motions have landed: drawn over them it cut the glide and
// the glass lens off half way (Custom playback speed menu and App refresh rate had neither on the phone,
// Speed change notifications, which unlocks nothing, had both). At most GLIDE_WAIT_MAX ms.
const GLIDE_WAIT_MAX = 1200;
const tapSlides = new Set(); // the thumbs a quick tap slides (toggleGlide): no layer or class of theirs shows it
const glidesBusy = () => [...tapSlides].some(a => a.playState === "running") || !!document.querySelector("#list .gliding, #list .glanding, #dlgBox .gliding, #list glide-layer, #list .glayer, #list .lqhold, #dlgBox .lqhold")
  || [...document.querySelectorAll("#list .sw")].some(x => x._swAnim && x._swAnim.playState === "running");
function afterGlides(fn, t0 = performance.now()) {
  if (!glidesBusy() || performance.now() - t0 > GLIDE_WAIT_MAX) { fn(); return; }
  setTimeout(() => afterGlides(fn, t0), 80);
}
function glideStop(box) { if (box._handoff) { box._handoff.remove(); box._handoff = null; } const g = box._glide; if (g) { box._glide = null; inkClear(box); g.anims.forEach(a => a.cancel()); g.layer.remove(); if (g.settle) g.settle.remove(); box.classList.remove("gliding", "glanding"); if (g.to) g.to.classList.remove("glto"); (g.path || []).forEach(c => c.classList.remove("gpath")); } }
// o: bg (the new colour), fromBg (the old one, if it differs), rim (the part's box-shadow), paint (fillPaint:
// its background image), radius (the thumb's corner), z (layer stacking), to (the element landed on, when it
// has a look of its own while the colour moves), done (called once the colour has landed or the glide was
// replaced)
// Every glide takes the chosen element's final colour, never a value caught mid-transition
// ("there's a delay before it turns white"). settled(els, fn) runs a state change with the elements'
// transitions off for that frame; settledBg(el) reads an element's settled background.
// Only colours are held: a pressed part still eases back from its press (transform), it used to snap.
function settled(els, fn) {
  const list = [...els]; list.forEach(e => { e.style.transitionProperty = "transform"; });
  fn(); list.forEach(e => void e.offsetWidth);
  requestAnimationFrame(() => list.forEach(e => { e.style.transitionProperty = ""; }));
}
function settledStyle(el, prop) {
  const keep = el.style.transition; el.style.transition = "none";
  const v = getComputedStyle(el)[prop]; void el.offsetWidth; el.style.transition = keep; return v;
}
const settledBg = el => settledStyle(el, "backgroundColor");
// the part's settled rim (its box-shadow), drawn around the moving colour by the goo filter
const settledRim = el => settledStyle(el, "boxShadow");
// A tab's label is dark exactly where the white fill is under it (and the phone recordings: quick
// taps left labels white on the white fill for 100 to 300 ms; then, with colours set every frame from the
// page's own script, still light on the fill in 35 of 48 pairs, as the page is busy drawing the new tab's
// screen while the fill moves by itself). The colours now run on the fill's own clock, where the fill does:
// every label gets a dark copy on top, whose strength follows the share of the label the fill covers, frame
// by frame, as an animation of the same length (worked out in advance from the fill's frames); the labels
// themselves stay light meanwhile. Nothing waits for the page.
const INK_STRIP = 6;
function inkPrep(box, frames, f) {
  const tabs = [...box.querySelectorAll(":scope > .tab7")], cur = tabs.find(b => b.getAttribute("aria-selected") === "true");
  if (!cur) return null;
  // the colour off the fill: an unpicked tab's, one the fill does not start on (not mid-change)
  const plain = tabs.find(b => b !== cur && (() => { const r = gRect(b, box); return r.x + r.w < f.x || r.x > f.x + f.w; })());
  const off = plain && getComputedStyle(plain.querySelector(".tx")).color;
  if (!off) return null;
  const last = frames.length - 1;
  const cover = (fr, r) => r.w > 0 ? Math.min(1, fr.reduce((k, q) => q.w > 1 && q.h > 1 ? k + Math.max(0, Math.min(q.x + q.w, r.x + r.w) - Math.max(q.x, r.x)) / r.w * Math.max(0, Math.min(1, q.o ?? 1)) : k, 0)) : 0;
  // in narrow strips (INK_STRIP px), each cut out of a whole copy and faded by its own share: the fill's edge
  // crosses a label strip by strip, so the letters under it are dark and the ones beside it light (one copy
  // per label faded by the share of the whole label left a quarter of a label light under the fill's edge)
  // all the places are read first and every copy is written after (reads between writes made the browser lay the
  // row out again for each strip: about 100 style and layout passes on every tab tap on the phone, "card
  // opening ... continue optimizing"), and only the labels the fill passes over get strips (the others stay light)
  const B = box.getBoundingClientRect(), at = el => { const r = el.getBoundingClientRect(); return { x: r.left - B.left - box.clientLeft + box.scrollLeft, w: r.width }; };
  const plan = [];
  for (const b of tabs) {
    const tx = b.querySelector(".ol > .tx"); if (!tx) continue;
    const r = at(tx), W = tx.offsetWidth, n = Math.max(1, Math.ceil(W / INK_STRIP)), strips = [];
    if (frames.some(fr => cover(fr, r) > 0)) for (let i = 0; i < n; i++) {
      const a = W * i / n, z = W * (i + 1) / n, rs = { x: r.x + a * (r.w / (W || 1)), w: (z - a) * (r.w / (W || 1)) };
      strips.push({ a, z, kf: frames.map((fr, j) => ({ opacity: +cover(fr, rs).toFixed(3), offset: j / last })) });
    }
    plan.push({ tx, W, left: tx.offsetLeft, top: tx.offsetTop, strips });
  }
  const items = [];
  for (const { tx, W, left, top, strips } of plan) {
    tx.style.transition = "none"; tx.style.color = off;
    for (const { a, z, kf } of strips) {
      const c = tx.cloneNode(true); c.classList.add("inkc"); c.removeAttribute("id"); c.setAttribute("aria-hidden", "true");
      // (the strips overlap by half a pixel, so no hairline shows between two dark ones; each copy keeps the
      // label's own width on one line: given the label's width rounded to whole pixels, a two-word label a
      // fraction of a pixel wider wrapped to two lines inside its pill for the whole glide)
      c.style.cssText = `position:absolute;left:${left}px;top:${top}px;width:max-content;white-space:nowrap;margin:0;color:var(--tab-ink);opacity:${kf[0].opacity};transition:none;pointer-events:none;clip-path:inset(-4px ${Math.max(0, W - z - .5).toFixed(2)}px -4px ${Math.max(0, a - .5).toFixed(2)}px)`;
      tx.parentNode.appendChild(c); items.push({ c, kf });
    }
  }
  return items;
}
// the dark copies run (also the lens copy's, the words seen while the glass lens bends them)
function inkRun(box, items, copy, dur) {
  const anims = [], cs = copy ? [...copy.querySelectorAll(".inkc")] : [];
  items.forEach((it, i) => {
    anims.push(it.c.animate(it.kf, { duration: dur, easing: "linear", fill: "forwards" }));
    if (cs[i]) anims.push(cs[i].animate(it.kf, { duration: dur, easing: "linear", fill: "forwards" }));
  });
  return anims;
}
function inkClear(box) {
  if (!box.matches(".tabs7")) return;
  box.querySelectorAll(":scope > .tab7 .inkc").forEach(c => c.remove());
  const txs = [...box.querySelectorAll(":scope > .tab7 > .ol > .tx")]; if (!txs.some(tx => tx.style.color || tx.style.transition)) return;
  // back to their own colours in this frame (a label easing from light to dark after the fill landed popped)
  txs.forEach(tx => { tx.style.transition = "none"; tx.style.color = ""; }); txs.forEach(tx => void getComputedStyle(tx).color);
  requestAnimationFrame(() => txs.forEach(tx => { if (!box.querySelector(".inkc")) tx.style.transition = ""; }));
}
// Glass: the picked control's shading goes with its colour (the tabs' shading in light mode appeared at
// once): it grows under the new pick and fades from the old one over the glide's visible time, from the shading an
// unpicked one of its row wears. (A pick changes with transitions off, settled(), so this is its only motion.)
const GLIDE_SHADE_MS = 460;
function glideShade(to, from) {
  if (!to || !to.isConnected || !to.closest(".theme-glass") || GLIDE_REDUCED.matches) return;
  const plain = e => e.getAttribute("aria-selected") !== "true" && e.getAttribute("aria-pressed") !== "true" && e.getAttribute("aria-checked") !== "true";
  const ref = [...to.parentElement.children].find(e => e !== to && e !== from && e.tagName === to.tagName && plain(e) && e.offsetWidth);
  const end = getComputedStyle(to).boxShadow, rest = ref ? getComputedStyle(ref).boxShadow : "none";
  if (end === rest) return;
  const T = { duration: GLIDE_SHADE_MS, easing: "cubic-bezier(.2, 0, 0, 1)" };
  to.animate([{ boxShadow: rest }, { boxShadow: end }], T);
  if (from && from !== to && from.isConnected) from.animate([{ boxShadow: end }, { boxShadow: rest }], T);
}
// glideWords: how many frames (60 a second) the picked part's words take to turn from the unpicked colour to their own
const GLIDE_WORDS_FRAMES = 8;
function glideWords(to, from, a, z, ms) {
  if (!to.isConnected || !to.parentElement) return null;
  const plain = e => e.getAttribute("aria-selected") !== "true" && e.getAttribute("aria-pressed") !== "true" && e.getAttribute("aria-checked") !== "true";
  const ref = [...to.parentElement.children].find(e => e !== to && e !== from && e.tagName === to.tagName && plain(e) && e.offsetWidth);
  if (!ref) return null;
  const rest = getComputedStyle(ref).color, end = getComputedStyle(to).color;
  if (rest === end) return null;
  return to.animate([{ color: rest }, { color: rest, offset: a }, { color: end, offset: Math.max(a, z) }, { color: end }], { duration: ms, easing: "linear" });
}
function glideRun(box, f, t, o) {
  const prev = box._glide; glideStop(box); if (prev && prev.done) prev.done(true);
  if (o.to) glideShade(o.to, o.from);
  // the Glass design's controls move by the liquid glass instead (liquid.js: HushFeed's press)
  if (liquidGlide(box, f, t, o)) return;
  if (GLIDE_REDUCED.matches || Math.hypot(t.x - f.x, t.y - f.y) < 1 && Math.abs(t.w - f.w) < 1) { if (o.done) o.done(false); return; }
  const M = o.motion || GLIDE_MOTION[glideStyle] || GLIDE_MOTION.pour, goo = M.goo && gooFilter(M.goo, o.rim);
  // (a setting's toggle, in the list or a popup list, moves at TOGGLE_PACE of the motion's speed: too fast)
  const STEP = 1000 / 60, frames = [], pace = box.closest("#list, #dlgBox") ? TOGGLE_PACE : 1;
  for (let d = 0; d < M.end / pace; d += STEP) frames.push(M.draw(f, t, d * pace));
  frames.push([{ x: t.x, y: t.y, w: t.w, h: t.h }]);
  // a motion's last frames that no longer move (under half a pixel from the end) are dropped: the control's
  // own fill takes over as soon as the colour has landed, not a quarter second later
  // (a blob melting inside the landed fill can't be seen either)
  const near = (b, e) => Math.abs(Math.max(0, b.w) - Math.max(0, e.w)) < .5 && Math.abs(Math.max(0, b.h) - Math.max(0, e.h)) < .5 && (b.w < .5 || b.h < .5 || Math.abs(b.x - e.x) < .5 && Math.abs(b.y - e.y) < .5) && (b.o ?? 1) > .98;
  const inside = b => b.w < .5 || b.h < .5 || b.x >= t.x - .5 && b.y >= t.y - .5 && b.x + b.w <= t.x + t.w + .5 && b.y + b.h <= t.y + t.h + .5;
  const still = fr => { const landed = fr.some(b => near(b, t)); return fr.every((b, i) => near(b, frames[frames.length - 1][i] || { x: 0, y: 0, w: 0, h: 0 }) || landed && inside(b)); };
  while (frames.length > 3 && still(frames[frames.length - 2])) frames.splice(frames.length - 2, 1);
  // a colour that grows into its place without swelling past it covers it only on its last frames: the landing
  // (below) still gets its 150 ms, the colour standing in place meanwhile, so the part's rim fades in under it
  // instead of popping in after it (Translation provider)
  const covers = fr => fr.some(b => (b.o ?? 1) > .98 && b.x <= t.x + 2 && b.y <= t.y + 2 && b.x + b.w >= t.x + t.w - 2 && b.y + b.h >= t.y + t.h - 2); // (the goo draws a colour about 2 px past its blob)
  if (goo) { let L = frames.length - 1; while (L > 0 && covers(frames[L - 1])) L--; for (let k = frames.length - 1 - L; k < 9; k++) frames.push(frames[frames.length - 1]); }
  // the goo filter turns a see-through colour (a glass switch's off thumb) to nothing: the blobs are
  // drawn opaque and the layer carries the colour's own see-through instead
  const split = c => { const m = /^rgba?\(([^,]+),([^,]+),([^,)]+)(?:,\s*([\d.]+))?\)$/.exec(String(c || "").replace(/\s/g, "")); return m ? [`rgb(${m[1]},${m[2]},${m[3]})`, m[4] === undefined ? 1 : +m[4]] : [c, 1]; };
  const [bgO, aTo] = split(o.bg), [fromO, aFrom] = o.fromBg ? split(o.fromBg) : [null, aTo];
  const bgRest = o.bg; // the part's own colour, see-through included (the landing copy wears it)
  if (goo && (aTo < 1 || aFrom < 1)) o = { ...o, bg: bgO, fromBg: fromO, alpha: [aFrom, aTo] };
  const layer = document.createElement(GLIDE_TAG); layer.className = goo ? "glayer goo" : "glayer"; layer.setAttribute("aria-hidden", "true");
  layer.style.cssText = `z-index:${o.z ?? 0};width:${box.scrollWidth}px;height:${box.scrollHeight}px${goo ? `;filter:url(#${goo})` : ""}`;
  // Only transform and opacity move, so the compositor plays the glide by itself: a phone draws the new
  // screen on the main thread while a tab's glide runs, and a glide that animated sizes and corners froze
  // there and skipped half its way ("changed but not fixed"). Each blob is drawn once at its
  // resting size (or its largest, if it melts away) and scaled from there; a colour change is a second
  // blob in the old colour fading out on top.
  const n = Math.max(...frames.map(fr => fr.length)), R = o.radius ?? 999, last = frames.length - 1, mid = Math.round(last * .4);
  const anims = [], twin = o.fromBg && o.fromBg !== o.bg;
  for (let i = 0; i < n; i++) {
    const at = fr => fr[i] || { x: t.x + t.w / 2, y: t.y + t.h / 2, w: 0, h: 0 };
    const rest = at(frames[last]); let W = Math.max(0, rest.w), H = Math.max(0, rest.h), rr = rest.r;
    if (W < 1 || H < 1) frames.forEach(fr => { const b = at(fr); if (b.w * b.h > W * H) { W = b.w; H = b.h; rr = b.r; } });
    if (W < 1 || H < 1) continue;
    const css = `width:${W}px;height:${H}px;border-radius:${Math.max(0, Math.min(rr ?? R, W / 2, H / 2))}px`;
    const kf = frames.map(fr => { const b = at(fr), w = Math.max(0, b.w), h = Math.max(0, b.h); return { transform: `translate(${b.x}px,${b.y}px) scale(${w / W},${h / H})`, opacity: b.o ?? 1 }; });
    const e = document.createElement("i"); e.style.cssText = css; e.style.backgroundColor = (o.blobBg && o.blobBg[i]) || o.bg; layer.appendChild(e);
    anims.push(e.animate(kf, { duration: last * STEP, easing: "linear", fill: "forwards" }));
    if (twin && !o.blobBg) {
      const e2 = document.createElement("i"); e2.style.cssText = css; e2.style.backgroundColor = o.fromBg; layer.appendChild(e2);
      anims.push(e2.animate(kf.map((k, j) => ({ ...k, opacity: k.opacity * Math.max(0, 1 - j / mid) })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    }
  }
  if (!anims.length) { if (o.done) o.done(false); return; }
  // (the Glass design's motion lens that bent the words of a moving colour is replaced by the liquid glass, liquid.js)
  const ink = box.matches(".tabs7") ? inkPrep(box, frames, f) : null;
  // the landing (GLIDE_LAND): it starts once the colour covers its resting place for good, and no earlier
  // than GLIDE_LAND ms before the end. Its first third brings the copy in under the still opaque colour (only
  // an outer shadow of the part shows), the rest fades the moving colour out. A see-through colour keeps the
  // same strength where the two overlap: the copy's share s makes (1 - a s)(1 - a g) = 1 - a at every frame.
  let land = -1, settle = null;
  if (goo) {
    let L = last; while (L > 0 && covers(frames[L - 1])) L--;
    L = Math.max(L, last - Math.round(GLIDE_LAND / STEP));
    if (last - L >= 6) land = L;
  }
  const alphaAt = j => !o.alpha ? 1 : j < last * .4 ? gLerp(o.alpha[0], o.alpha[1], j / (last * .4)) : o.alpha[1];
  if (land >= 0) {
    const P = land + (last - land) / 3, sm = smooth01;
    const g = j => 1 - sm((j - P) / (last - P));
    const s = j => aTo < 1 ? (g(j) >= 1 ? 0 : (1 - (1 - aTo) / (1 - aTo * g(j))) / aTo) : sm((j - land) / (P - land));
    settle = document.createElement(GLIDE_TAG); settle.className = "glayer"; settle.setAttribute("aria-hidden", "true");
    settle.style.cssText = `z-index:${o.z ?? 0};width:${box.scrollWidth}px;height:${box.scrollHeight}px`;
    const e = document.createElement("i");
    e.style.cssText = `width:${t.w}px;height:${t.h}px;border-radius:${Math.max(0, Math.min(R, t.w / 2, t.h / 2))}px;left:${t.x}px;top:${t.y}px;transform:none;will-change:auto;contain:none`;
    e.style.backgroundColor = bgRest; e.style.boxShadow = o.rim || "none"; if (o.paint) Object.assign(e.style, o.paint); settle.appendChild(e);
    const js = frames.map((fr, j) => j);
    anims.push(layer.animate(js.map(j => ({ opacity: alphaAt(j) * g(j), offset: j / last })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    anims.push(e.animate(js.map(j => ({ opacity: Math.max(0, Math.min(1, s(j))), offset: j / last })), { duration: last * STEP, easing: "linear", fill: "forwards" }));
    // the part it lands on (o.to: a pill or tab drawn unpicked while the colour moves) loses that look as the
    // colour fades in over it (.glanding, motion.css), on the glide's own clock
    if (o.to) {
      o.to.classList.add("glto");
      const cue = new Animation(new KeyframeEffect(null, null, P * STEP), document.timeline); anims.push(cue); cue.play();
      cue.onfinish = () => { if (box._glide && box._glide.anims === anims) { box.style.setProperty("--land", Math.round((last - P) * STEP) + "ms"); box.classList.add("glanding"); } };
    }
  } else if (o.alpha) anims.push(layer.animate([{ opacity: o.alpha[0] }, { opacity: o.alpha[1], offset: .4 }, { opacity: o.alpha[1] }], { duration: last * STEP, fill: "forwards" }));
  // The goo filter draws the colour a little larger and rounder than its blobs, and it merged with the landed fill
  // past the border of the pill it lands in (Translation provider: "the bubble expands and it surrounds
  // over the borders of the static pill"). The layer is clipped to the pill as the colour arrives: each frame's clip
  // reaches past the pill as far as the blobs still do (twice that, so nothing still on its way is cut), and is the
  // pill's own shape once every blob is inside it. (Only transform, opacity and clip-path move: all three run on
  // the compositor.)
  if (goo) {
    const W = box.scrollWidth, H = box.scrollHeight, rr = Math.max(0, Math.min(R, t.w / 2, t.h / 2)), cut = [];
    const reach = fr => { let l = 0, r = 0, u = 0, d = 0; fr.forEach(q => { if (q.w < .5 || q.h < .5 || (q.o ?? 1) < .02) return; l = Math.max(l, t.x - q.x); r = Math.max(r, q.x + q.w - t.x - t.w); u = Math.max(u, t.y - q.y); d = Math.max(d, q.y + q.h - t.y - t.h); }); return [l, r, u, d].map(v => v > 0 ? v + Math.min(v, 8) : 0); };
    frames.forEach((fr, j) => { const [l, r, u, d] = reach(fr), m = Math.max(l, r, u, d); cut.push({ offset: j / last, clipPath: `inset(${(t.y - u).toFixed(1)}px ${(W - t.x - t.w - r).toFixed(1)}px ${(H - t.y - t.h - d).toFixed(1)}px ${(t.x - l).toFixed(1)}px round ${(rr + m).toFixed(1)}px)` }); });
    anims.push(layer.animate(cut, { duration: last * STEP, easing: "linear", fill: "forwards" }));
  }
  // the parts the colour passes over lose their glass lens while it moves (a lens bends the fill into
  // streaks and lifts the part above it); the others keep theirs, so nothing else flickers when it ends
  const x0 = Math.min(f.x, t.x) - 4, x1 = Math.max(f.x + f.w, t.x + t.w) + 4, y0 = Math.min(f.y, t.y) - 4, y1 = Math.max(f.y + f.h, t.y + t.h) + 4;
  const path = [...box.children].filter(c => { if (c.classList.contains("glayer")) return false; const r = gRect(c, box); return r.x < x1 && r.x + r.w > x0 && r.y < y1 && r.y + r.h > y0; });
  path.forEach(c => c.classList.add("gpath"));
  box.prepend(layer); if (settle) box.prepend(settle); // the copy under the moving colour
  box.classList.add("gliding");
  // the words of the part it lands on keep an unpicked part's colour until the colour covers them for good, then
  // turn to their picked colour as it lands (Dark theme background: the picked pill's words turned green
  // at the tap, while the colour was still on its way); tabs have their own strip-by-strip ink (inkPrep)
  if (o.to && !ink) { let L = last; while (L > 0 && covers(frames[L - 1])) L--; const a = glideWords(o.to, o.from, L / last, Math.min(last, L + GLIDE_WORDS_FRAMES) / last, last * STEP); if (a) anims.push(a); }
  const g = box._glide = { layer, settle, anims, done: o.done, path, to: settle && o.to };
  if (ink) anims.push(...inkRun(box, ink, null, last * STEP));
  // the control's own fill comes back without its transitions (done turns them off for a frame)
  // Nov 24 (the static part popped in at the end, and a glass thumb got its rim back at once): the
  // control's own fill, rim and label colour come back under the landed colour, which then fades out over
  // GLIDE_HANDOFF ms instead of vanishing in one frame
  anims[0].onfinish = () => {
    if (box._glide !== g) return; box._glide = null;
    // Nov 24 round 3: the part's own fill must be in place in this very frame. A finished animation's
    // event runs just before the frame's rAF callbacks, so a "transitions off until the next rAF" in done
    // was undone before the style was worked out, and a glass tab faded from see-through grey to white
    // (and its label from light to dark) after the colour had landed: settled() works the style out at once.
    settled([...box.children].filter(c => c !== layer && c !== settle), () => { if (o.done) o.done(false); inkClear(box); box.classList.remove("gliding", "glanding"); if (g.to) g.to.classList.remove("glto"); path.forEach(c => c.classList.remove("gpath")); });
    if (box._handoff) box._handoff.remove();
    // landed: the moving colour is gone and the copy looks exactly like the part now drawn under it
    if (settle) { layer.remove(); settle.remove(); return; }
    // a see-through colour (a glass tab's white) over the same colour adds up to a brighter one while it
    // fades: it goes at once, as the colour now carries the part's rim and matches it
    if (aTo < 1) { layer.remove(); return; }
    box._handoff = layer;
    layer.animate([{ opacity: 1 }, { opacity: 0 }], { duration: GLIDE_HANDOFF, easing: "ease-out", fill: "forwards" }).onfinish = () => { layer.remove(); if (box._handoff === layer) box._handoff = null; };
  };
}
// Every two-state toggle glides like the other choices ("Group screens into tabs" and the
// Original/Morphe toggle still slid on their own). One helper for all of them: a switch (.sw, its thumb is
// ::after), the Original/Morphe toggle (.seg and the tutorial's .tseg, ::before) and the two-way toggle
// (.lt7 > i). put(v) sets the control to a state; was and now are the two states. Used by the list, the
// screen menu, the top bar and the tutorial.
function thumbBox(x) {
  const th = x.matches(".lt7") && x.querySelector(":scope > i");
  const cs = th ? getComputedStyle(th) : getComputedStyle(x, x.matches(".seg, .tseg") ? "::before" : "::after");
  let r;
  if (th) r = gRect(th, x);
  else { const m = cs.transform && cs.transform !== "none" ? new window.DOMMatrixReadOnly(cs.transform) : null; r = { x: parseFloat(cs.left) + (m ? m.e : 0), y: parseFloat(cs.top) + (m ? m.f : 0), w: parseFloat(cs.width), h: parseFloat(cs.height) }; }
  return { r, bg: cs.backgroundColor, rim: cs.boxShadow, rad: parseFloat(cs.borderTopLeftRadius) || 0, paint: fillPaint(cs) };
}
function toggleGlide(x, was, now, put) {
  if (!x || !x.isConnected || !x.offsetWidth || String(was) === String(now)) { put(now); return; }
  if (liquidTapSwitch(x) && Array.isArray(was) && was[1] !== now[1]) {
    const thumb = x.querySelector(":scope > i"), right = now[1] === "r";
    const old = thumb.getAnimations().find(a => a.id === "glass-slide");
    const from = old ? getComputedStyle(thumb).transform : right ? "translateX(0%)" : "translateX(100%)";
    old?.cancel();
    const duration = 280 / TOGGLE_PACE;
    // In light mode the inactive ink is dark. Keep the outgoing word
    // light until the moving thumb clears it, including on a reversal.
    if ($("phone").classList.contains("lite")) {
      const words = [...x.querySelectorAll(":scope > span")];
      x.classList.add("still");
      put(was);
      const colors = words.map(word => getComputedStyle(word).color);
      words.forEach(word => word.getAnimations().forEach(a => { if (a.id === "glass-ink") a.cancel(); }));
      put(now);
      const end = words.map(word => getComputedStyle(word).color);
      x.classList.remove("still");
      words.forEach((word, i) => {
        const entering = i === (right ? 1 : 0);
        word.animate([{ color: colors[i] }, { color: colors[i], offset: entering ? .05 : .70 },
          { color: end[i], offset: entering ? .27 : .87 }, { color: end[i] }],
          { id: "glass-ink", duration, easing: "ease-out" });
      });
    } else put(now);
    const slide = thumb.animate([
      { transform: from, scale: "1" },
      { scale: "1.11 1.08", offset: .32 },
      { transform: right ? "translateX(103%)" : "translateX(-3%)", offset: .78 },
      { transform: right ? "translateX(100%)" : "translateX(0%)", scale: "1" }
    ], { id: "glass-slide", duration, easing: "ease-out" });
    tapSlides.add(slide); slide.onfinish = slide.oncancel = () => tapSlides.delete(slide);
    return;
  }
  const running = glideNow(x); glideStop(x);
  x.classList.add("still"); put(was); void x.offsetWidth; const f = thumbBox(x);
  put(now); void x.offsetWidth; const t = thumbBox(x); // read at once: the style object is live
  if (running) f.r = running;
  put(was); void x.offsetWidth; x.classList.remove("still"); void x.offsetWidth; put(now); // the labels' colour still eases
  if (x.matches(".sw") && x.closest(".theme-glass")) { glassSwitchGlide(x, f, t); return; }
  glideRun(x, f.r, t.r, { bg: t.bg, fromBg: f.bg, rim: t.rim, paint: t.paint, radius: t.rad, z: x.matches(".sw") ? 1 : -1, done: () => thumbSettle(x) });
}
// The thumb moves by its own transition while the glide hides it, and the springy one outlasts the glide (the top
// bar's Original/Morphe: 560 ms under a 467 ms glide), so it was still swinging past its place when it showed
// again: once the colour has landed the thumb is put where it rests (whatever moves it: the Morphe design's switch knob
// slides by left and width, and only its transform was finished)
function thumbSettle(x) {
  const th = x.matches(".lt7") && x.querySelector(":scope > i");
  x.getAnimations({ subtree: true }).forEach(a => { if (!isMove(a)) return; const e = a.effect; if (th ? e.target === th : (e.target === x && /^::(before|after)$/.test(e.pseudoElement || ""))) a.finish(); });
}
// A glass switch's thumb travels as a lens (the glass switch showed no effect): the thumb itself moves
// (no glide copy), swells past the track as it goes, turns clear so the track shows through it, lifted and ringed
// by a brighter rim, and settles back to its resting size. Transform, colour and rim only, on the thumb (::after).
// A tap during the motion carries on from where the thumb is.
const SW_SWELL = [1.55, 1.45], SW_GLIDE_MS = 520;
function glassSwitchGlide(x, f, t) {
  const cur = x._swAnim; let from = f.r.x - t.r.x;
  if (cur && cur.playState === "running") { const m = new DOMMatrixReadOnly(getComputedStyle(x, "::after").transform); from = (x._swTo ?? t.r.x) + m.e - t.r.x; cur.cancel(); }
  x._swTo = t.r.x;
  if (GLIDE_REDUCED.matches || Math.abs(from) < 1) return;
  const rest = getComputedStyle(x, "::after"), bg = rest.backgroundColor, rim = rest.boxShadow;
  const lens = "rgba(255,255,255,.04)", ring = "inset 0 0 0 1.5px rgba(255,255,255,.95), inset 0 2px 2px rgba(255,255,255,1), inset 0 -3px 5px rgba(255,255,255,.55), 0 6px 16px rgba(0,0,0,.4)";
  const a = x._swAnim = x.animate([
    { transform: `translateX(${from.toFixed(1)}px) scale(1)`, backgroundColor: bg, boxShadow: rim },
    { offset: .18, transform: `translateX(${(from * .8).toFixed(1)}px) scale(${SW_SWELL[0]}, ${SW_SWELL[1]})`, backgroundColor: lens, boxShadow: ring },
    { offset: .62, transform: `translateX(${(from * .06).toFixed(1)}px) scale(${SW_SWELL[0]}, ${SW_SWELL[1]})`, backgroundColor: lens, boxShadow: ring },
    // at rest a moment before the end: the last sub-pixel of the shrink left one row of the lit track showing at the
    // thumb's top edge until the very end, a 1 px flick once the track's green got deeper (glass contrast)
    { offset: .985, transform: "translateX(0px) scale(1)", backgroundColor: bg, boxShadow: rim },
    { transform: "translateX(0px) scale(1)", backgroundColor: bg, boxShadow: rim },
  ], { pseudoElement: "::after", duration: SW_GLIDE_MS / TOGGLE_PACE, easing: "cubic-bezier(.3, .7, .25, 1)" });
  a.onfinish = a.oncancel = () => { if (x._swAnim === a) x._swAnim = null; };
}
// The Original/Morphe toggle in the top bar
function modeButtons(was, now) {
  toggleGlide(document.querySelector(".appbar .seg"), was, now, m => { $("btnOrig").setAttribute("aria-pressed", String(m === "orig")); $("btnMod").setAttribute("aria-pressed", String(m === "mod")); });
}
// A row of choices whose picked one carries the fill itself (the tutorial's small menu pickers and tabs):
// pickSnap before the change, pickGlide after it.
function pickSnap(box, sel = ".on") {
  const o = box && box.querySelector(`:scope > ${sel}`); if (!o) return null;
  const cs = getComputedStyle(o), r = glideNow(box) || gRect(o, box); glideStop(box);
  return { r, bg: cs.backgroundColor, rad: parseFloat(cs.borderTopLeftRadius) || 0 };
}
function pickGlide(box, f, sel = ".on", z = -1) {
  const n = box && box.querySelector(`:scope > ${sel}`); if (!f || !n) return;
  glideRun(box, f.r, gRect(n, box), { bg: settledBg(n), fromBg: f.bg, rim: settledRim(n), paint: settledPaint(n), radius: f.rad, z, to: n });
}
// Option pills: optSnap runs before the state changes (the grid is redrawn), optGlide once the new grid
// is laid out, in every option grid (list rows and the "needs" popup).
let optFrom = null;
function optSnap(btn) {
  optFrom = null;
  const box = btn.closest(".ctl.optgrid"); if (!box || GLIDE_REDUCED.matches) return;
  const old = box.querySelector('.opt[aria-pressed="true"]'), now = glideNow(box);
  const r = now || (old ? gRect(old, box) : gRect(btn, box));
  const f = optFrom = { k: btn.dataset.set, pop: !!box.closest(".dlglist"), ...r, bg: box._glide ? box._glide.layer.firstChild.style.backgroundColor : old ? getComputedStyle(old).backgroundColor : null };
  // good for the press that took it however long the change takes (on a slow phone a change that redraws a
  // comparison took over 0.4 s, and the glide was dropped: Left swipe gesture and Fullscreen video
  // scale had no animation); a press that never calls optGlide doesn't leave it to a later one
  setTimeout(() => { if (optFrom === f) optFrom = null; });
  glideStop(box);
}
function optGlide() {
  const f = optFrom; optFrom = null;
  if (!f) return;
  const scope = f.pop ? document.querySelector("#dlgBox .dlglist") : $("list");
  const on = scope && [...scope.querySelectorAll(`.opt[data-set="${f.k}"][aria-pressed="true"]`)].find(o => o.offsetParent);
  const box = on && on.parentElement; if (!box || !box.classList.contains("optgrid")) return;
  const cs = getComputedStyle(on), t = gRect(on, box);
  // nothing was picked before: the colour grows out of the tapped pill
  const from = f.bg ? f : { x: t.x + t.w * .3, y: t.y + t.h * .25, w: t.w * .4, h: t.h * .5 };
  const lines = f.bg && Math.abs((f.y + f.h / 2) - (t.y + t.h / 2)) > Math.min(f.h, t.h) / 2; // (the old pill is on another line)
  glideRun(box, from, t, { bg: settledBg(on), fromBg: f.bg, rim: settledRim(on), paint: settledPaint(on), radius: parseFloat(cs.borderTopLeftRadius) || 0, z: 1, to: on,
    ...(lines ? { motion: SWAP_MOTION, blobBg: [settledBg(on), f.bg] } : {}), done: () => {
    // hand back to the pill without its background transition flashing it on the last frame
    on.style.transitionProperty = "transform"; requestAnimationFrame(() => { on.style.transitionProperty = ""; }); } });
}
const OPT_PAD = 6; // the least room beside a pill's text
const LCHIP_CHROME = 8 + 2 + 22 + 2; // left padding, gap, remove button, right padding (4 speeds a row in a ~300px card)
addEventListener("resize", () => { clearTimeout(fitOpts._t); fitOpts._t = setTimeout(() => listQuiet(() => { fitOpts(); fitLines($("list")); }), 120); });
if (document.fonts) document.fonts.ready.then(() => listQuiet(() => fitLines($("list"))));
// A locked setting whose lock is a setting on another tab stays listed, with its lock, its "Needs ..." line and the button
// to that setting: nothing on its own tab can unlock it, so hidden it was nowhere to be found (Hide 'Lock
// screen' menu, locked by the Settings button in Player > Controls, and the other entries of the Settings button's
// menu: Player menu showed none of them, search found one, squeezed into half a box with no way to unlock it)
const lockedFromAfar = k => { const b = blockerOf(k); return !!b && sectionOf(b) !== section; };
function hideLocked(list) {
  const gone = new Set();
  list.querySelectorAll(".row.dis[data-row]").forEach(r => {
    const k = r.dataset.row; if (k === selected || r.closest(".kids") || editorRuleUnmet(k)?.keepShown || lockedFromAfar(k)) return;
    const unit = r.parentElement.classList.contains("unit") && r.parentElement.firstElementChild === r ? r.parentElement : r;
    unit.classList.add("gone", "gunit"); gone.add(k);
  });
  syncHeads(list, null);
  return gone;
}
// Captions and headings ("Swipe zones", "More settings", a Miscellaneous group) only show while
// something under them does, in every tab and list design: worked out from the rows, never fixed in
// the markup. A row folding away ("going") already counts as gone, so its heading folds with it.
// before: the headings shown before the change (headId), to fold the ones that came or went; null
// just sets them.
const HEADS = ".subhead, .sechead, .gtitle";
// Section bands fold (Dec 11, Max: "allow the sections to have a drop down icon on the right side"): a tap on an area
// box's name, a caption or a group title folds what it heads (a box's cards; the cards after a caption or a title up to
// the next one) and unfolds it again; the arrow on the right turns. Kept per screen and band while the editor is open,
// and put back after every redraw (applyFolds).
const BANDS = ".shared[data-area] > .shead, .subhead, .gtitle";
const folded = new Set(), bandId = h => section + "|" + h.textContent.trim().replace(/\s*·\s*\d+$/, "");
function bandBody(h) {
  if (h.matches(".shead")) return [...h.parentElement.querySelectorAll(":scope > .kin")];
  const out = []; let el = h.nextElementSibling, host = h.parentElement;
  for (;;) {
    while (!el && host && host.id !== "list" && host.matches(".group")) { el = host.nextElementSibling; host = host.parentElement; }
    if (!el || el.matches(".sechead, .subhead, .gtitle") || el.querySelector(":scope > :is(.sechead, .subhead, .gtitle)")) break;
    out.push(el); el = el.nextElementSibling;
  }
  return out;
}
// The card a caption or a group title heads joins it: the band is that card's rounded top (Dec 11 16:50, Max: "some section
// titles ... are not merged to the settings they drop down ... Fullscreen > On the player (correct) vs Swipe zones").
// The first card shown under it, found anew after every redraw (rows come and go with their locks).
const shownEl = e => e && !e.classList.contains("gone") && !e.classList.contains("going") && !e.classList.contains("secfold");
function bandJoin(h) {
  if (h.matches(".shead")) return null;
  for (const e of bandBody(h)) { if (!shownEl(e)) continue; if (!e.matches(".group")) return e; const c = [...e.children].find(shownEl); if (c) return c; }
  return null;
}
// A band's state is written into its markup (list-render.js, list-fit.js areaCard): a card drawn later, a part dripped in
// after the redraw (list.js growRelease), came without it for a frame or more, and a rounded band showed square corners
// (Dec 11 17:13, Max: "the rounded top left/right borders of the new section titles flash back into an edge and then
// round again on certain actions like toggle changes or pressing option pills. global bug"). bandAttrs(name) goes in the
// head's opening tag after its class list's other names; BAND_PILL ends it.
const BAND_PILL = `<span class="kidbtn bandbtn" aria-hidden="true">${I("expand")}</span>`;
const bandAttrs = name => { const f = folded.has(section + "|" + name); return ` band${f ? " bandshut" : ""}" role="button" tabindex="0" aria-expanded="${!f}`; };
function applyFolds(list) {
  // (the cards to join are worked out first and only a card whose join changes is touched: taken off every card and put
  // back, each kept card under a band counted as changed and was drawn anew at the next tap,
  // a-tap-after-the-window-resized-redraws-only-the-tapped-card)
  const joins = new Set();
  list.querySelectorAll(BANDS).forEach(h => {
    const f = folded.has(bandId(h)), set = (n, v) => { if (h.getAttribute(n) !== v) h.setAttribute(n, v); };
    if (!h.classList.contains("band")) h.classList.add("band"); if (h.classList.contains("bandshut") !== f) h.classList.toggle("bandshut", f);
    set("role", "button"); set("aria-expanded", String(!f)); set("tabindex", "0");
    // its arrow is the editor's sub-settings pill (the same look and, in Glass, the same glass under the finger)
    if (!h.querySelector(":scope > .bandbtn")) h.insertAdjacentHTML("beforeend", BAND_PILL);
    bandBody(h).forEach(e => { if (e.classList.contains("secfold") !== f) e.classList.toggle("secfold", f); });
    if (!f) { const j = bandJoin(h); if (j) joins.add(j); }
  });
  list.querySelectorAll(".bandjoin").forEach(e => { if (!joins.has(e)) e.classList.remove("bandjoin"); });
  joins.forEach(e => { if (!e.classList.contains("bandjoin")) e.classList.add("bandjoin"); });
}
// Folding is the section closing like one card (Dec 11 21:56, Max: "the bottom edges of the last setting card in a section
// should retract on fold and merge into the bottom section of the section name/title in a rounded way. should be more
// seamless"; each card used to shrink on its own, its words squeezed together and its corners squashed, while the band's
// bottom rounded early above them). Now nothing inside changes size: the section's rounded bottom edge slides up over its
// cards (each is cut off below the edge, clip-path, the edge's corners rounded as the last card's), the content after it
// rises with it (the last card's bottom margin), and in the last corner's height the edge's rounding passes into the
// band's own bottom corners. Unfolding is the same, the other way. An area box is a card already: it is cut by its own
// rounded shape while it shrinks.
const FOLD_STEPS = 24;
const foldEase = t => { // cubic-bezier(.4,0,.2,1), solved for x
  let a = 0, b = 1, x = t;
  for (let i = 0; i < 20; i++) { const m = (a + b) / 2, u = 1 - m, bx = 3 * u * u * m * .4 + 3 * u * m * m * .2 + m * m * m; if (bx < t) a = m; else b = m; x = m; }
  const u = 1 - x; return 3 * u * x * x + x * x * x;
};
const px = v => parseFloat(v) || 0;
// the bottom corner radius a card draws (a group of cards: its last shown card's)
function bottomRadius(e) { for (let n = e; n; n = [...n.children].reverse().find(shownEl)) { const r = px(getComputedStyle(n).borderBottomLeftRadius); if (r) return r; } return 0; }
// what folding needs to know, in the open state: where everything is, and how far the list ends up shorter
// cards that come out of a folded section: their pills were not fitted while they had no width
const refit = els => listQuiet(() => { fitOpts(els); fitCards([...new Set(els.map(e => e.closest(".group > *") || e))]); }); // (only theirs: the rest of the list has not changed)
function foldPlan(h, els, list, shutNow) {
  const z = h.getBoundingClientRect().width / h.offsetWidth || 1, rect = e => { const r = e.getBoundingClientRect(); return { top: r.top / z, bottom: r.bottom / z, height: r.height / z }; }; // (in the list's own px: the preview is drawn scaled on a computer)
  const box = h.matches(".shead") ? h.parentElement : null, last = els[els.length - 1];
  // In a single stack the end moves from the last card's bottom margin to the heading's. Keep the
  // cards laid out when closing and avoid inserting a marker (which restyles every following card).
  const host = h.parentElement;
  const stack = !box && host === last.parentElement && host.matches(".group") && getComputedStyle(host).columnCount === "auto";
  const setShut = on => { h.classList.toggle("bandshut", on); if (!stack || shutNow) els.forEach(e => e.classList.toggle("secfold", on)); };
  // (where the content after the section starts: a 1 px mark right after its last card, so no margin collapses through it)
  const mark = stack ? null : document.createElement("i");
  if (mark) { mark.style.cssText = "display:block;height:1px;margin-top:-1px;pointer-events:none"; last.after(mark); }
  const endAt = () => rect(mark).top - rect(list).top;
  h.style.transition = "none";
  setShut(true); const cs = getComputedStyle(h), shutEnd = stack ? px(cs.marginBottom) : endAt(), shutBox = box && rect(box).height;
  const shutR = px(cs.borderBottomLeftRadius), shutLine = cs.borderBottomColor;
  setShut(false);
  // Only now can bandJoin see the first card. Fit the newly visible controls at their open width.
  if (shutNow) { bandJoin(h)?.classList.add("bandjoin"); refit(els); }
  const bandBottom = rect(h).bottom, m = px(getComputedStyle(last).marginBottom);
  const openEnd = stack ? rect(last).bottom - bandBottom + m : endAt(); mark?.remove();
  const rects = els.map(e => { const r = rect(e); return { top: r.top, h: r.height, own: bottomRadius(e) }; });
  const cardsEnd = Math.max(...rects.map(r => r.top + r.h));
  return { box, openBox: box && rect(box).height, shutBox, last, drop: openEnd - shutEnd, m, bandBottom, rects, reach: cardsEnd - bandBottom,
    R: shutR || bottomRadius(last), shutR, joined: Math.abs(rects[0].top - bandBottom) < 1.5, openLine: getComputedStyle(h).borderBottomColor, shutLine };
}
// the frames for a fold from open (p = 0) to shut (p = 1), or back
function foldFrames(P, h, els, fold) {
  const band = [], cards = els.map(() => []), last = [];
  for (let k = 0; k <= FOLD_STEPS; k++) {
    const t = k / FOLD_STEPS, q = foldEase(t), p = fold ? q : 1 - q, edge = P.bandBottom + P.reach * (1 - p), d = edge - P.bandBottom;
    // an area box is one card: it shrinks, its rounded bottom rising, and cuts what it holds (overflow: clip)
    if (P.box) { last.push({ offset: t, boxSizing: "border-box", height: `${P.openBox + (P.shutBox - P.openBox) * p}px` }); continue; }
    last.push({ offset: t, marginBottom: `${P.m - P.drop * p}px` });
    // in the last corner's height the rounded edge passes into the band: the corner is one arc of radius R, its upper
    // part drawn as the band's bottom corners and its lower part as the first card's cut (a: how far in the arc is where
    // the two meet), so no notch shows where they join
    const R = P.R, dd = Math.min(R, Math.max(0, d)), a = R - Math.sqrt(Math.max(0, R * R - (R - dd) * (R - dd)));
    band.push({ offset: t, borderBottomLeftRadius: d < R ? `${a}px ${R - dd}px` : "0px", borderBottomRightRadius: d < R ? `${a}px ${R - dd}px` : "0px" });
    P.rects.forEach((r, i) => {
      const v = Math.max(0, Math.min(r.h, edge - r.top)), cut = r.h - v;
      if (i === 0 && P.joined && v < R) { cards[i].push({ offset: t, clipPath: `inset(0px ${a}px ${cut}px ${a}px round 0px 0px ${R - a}px ${R - a}px / 0px 0px ${v}px ${v}px)` }); return; }
      const rr = r.own + (Math.min(R, v) - r.own) * Math.min(1, cut / (R || 1));
      cards[i].push({ offset: t, clipPath: `inset(0px 0px ${cut}px 0px round 0px 0px ${rr}px ${rr}px / 0px 0px ${rr}px ${rr}px)` });
    });
  }
  // A card is fully visible or fully clipped for most of the fold. Keep
  // both ends of each constant interval so reversals have the same timing.
  const compact = (frames, key) => frames.filter((frame, i) => !i || i === frames.length - 1 ||
    frame[key] !== frames[i - 1][key] || frame[key] !== frames[i + 1][key]);
  return { band: compact(band, "borderBottomLeftRadius"), cards: cards.map(c => compact(c, "clipPath")), last };
}
function toggleBand(h) {
  const id = bandId(h), f = !folded.has(id); f ? folded.add(id) : folded.delete(id);
  listQuiet(() => h.setAttribute("aria-expanded", String(!f)));
  // tapped again while it folds: the same motion runs back from where it is
  if (h._fold && h._fold.anims[0].playState === "running") { h._fold.shut = f; h._fold.anims.forEach(a => a.reverse()); return; }
  const els = bandBody(h).filter(e => !e.classList.contains("gone")), ms = GLIDE_REDUCED.matches ? 0 : 300, list = $("list");
  const close = () => { bandJoin(h)?.classList.remove("bandjoin"); h.classList.add("bandshut"); els.forEach(e => e.classList.add("secfold")); };
  // a fold still running is ended where it is
  [h, h.parentElement, ...els].forEach(e => e.getAnimations().forEach(a => { if (a.id === "fold") a.cancel(); }));
  if (!ms || !els.length) {
    if (f) close();
    else {
      h.classList.remove("bandshut"); els.forEach(e => e.classList.remove("secfold"));
      bandJoin(h)?.classList.add("bandjoin"); refit(els);
    }
    return;
  }
  // the band stays where the finger is: the browser's scroll anchoring would hold the content after the section still
  // and move the band and the cards up instead
  const sc = $("scroller"); if (sc) sc.style.overflowAnchor = "none";
  // The mark and the temporary styles do not change the fit. Observing them refitted the whole list
  // again on the first and last animation frames.
  const P = listQuiet(() => {
    const plan = foldPlan(h, els, list, !f);
    if (plan.box) plan.box.style.overflow = "clip";
    return plan;
  });
  const F = foldFrames(P, h, els, f), o = { duration: ms, easing: "linear", fill: "both", id: "fold" };
  const anims = [(P.box || P.last).animate(F.last, o)];
  if (!P.box) { anims.push(h.animate(F.band, o)); els.forEach((e, i) => anims.push(e.animate(F.cards[i], o))); }
  const run = h._fold = { anims, shut: f };
  anims[0].onfinish = () => {
    // (unseen by the list's own watcher: it took the end for a change and fitted every card on the screen again, the
    // widths, order and columns of all boxes, in the frame after the fold)
    listQuiet(() => {
      if (run.shut) close();
      anims.forEach(a => a.cancel());
      if (P.box) P.box.style.overflow = "";
    });
    if (sc) sc.style.overflowAnchor = "";
    requestAnimationFrame(() => requestAnimationFrame(() => { if (h._fold === run) { h._fold = null; listQuiet(() => { h.style.transition = ""; }); } }));
  };
}
// a search result or a part pressed in the preview whose card is in a folded section: the section opens, at once
function unfoldFor(k) {
  const list = $("list"), row = list.querySelector(`[data-row="${CSS.escape(k)}"]`); if (!row) return;
  const h = [...list.querySelectorAll(BANDS)].find(x => folded.has(bandId(x)) && bandBody(x).some(e => e.contains(row))); if (!h) return;
  // still folding shut (the cards are marked only at its end, which then hid the card just landed on): it runs back
  if (h._fold && h._fold.anims[0].playState === "running") { toggleBand(h); return; }
  if (!row.closest(".secfold")) return;
  folded.delete(bandId(h)); applyFolds(list); refit(bandBody(h));
}
const isOut = n => n.classList.contains("gone") || n.classList.contains("going");
const headId = h => h.dataset.h || h.textContent;
const shownHeads = list => new Set([...list.querySelectorAll(HEADS)].filter(h => !isOut(h)).map(headId));
function headBody(h) {
  if (h.classList.contains("subhead")) { const out = []; for (let n = h.nextElementSibling; n && !n.matches(HEADS); n = n.nextElementSibling) out.push(n); return out; }
  const g = h.nextElementSibling; return g && g.classList.contains("group") ? [...g.children].filter(n => !n.matches(HEADS)) : [];
}
function syncHeads(list, before) {
  // a shared card goes once every row in it is gone
  list.querySelectorAll(".shared").forEach(c => c.classList.toggle("gone", ![...c.querySelectorAll(":scope > .row, :scope > .kin > .row")].some(n => !isOut(n)))); // a family card's rows sit in its grid
  list.querySelectorAll(HEADS).forEach(h => {
    const items = headBody(h).filter(n => !isOut(n)), show = items.length > 0, going = h.classList.contains("going");
    const gn = h.querySelector(".gn"); if (gn && show) gn.textContent = items.length;
    const was = before ? before.has(headId(h)) : show;
    if (was === show && !(going && show)) { if (!going) h.classList.toggle("gone", !show); return; }
    h.getAnimations().forEach(a => a.cancel()); h.classList.remove("going", "gone", "sizing", "sizew", "sizei");
    if (show) sizeAnim(h, true);
    else foldAway(h);
  });
  syncGroups(list);
}
// a card group stays while a row in it is still folding away
const syncGroups = list => list.querySelectorAll(".group").forEach(g => g.classList.toggle("gone", ![...g.children].some(n => !n.matches(HEADS) && !n.classList.contains("gone"))));
// folds a row or heading away, then hides it for good
function foldAway(el, then) {
  el.classList.remove("gone"); el.classList.add("going");
  const an = sizeAnim(el, false);
  const end = () => { el.classList.remove("going"); el.classList.add("gone"); el.getAnimations().forEach(a => a.cancel()); if (then) then(); };
  if (an) an.onfinish = end; else end();
}
// "Swipe zone preview" is a button under the three zones, across the card's width (Dec 11, Max, UX review, approved: it was
// a narrow column beside them with its title written sideways, hard to read and easy to miss), pressed like the
// editor's other buttons (list.css .row.zprev)
function mergeZonePreview(list) {
  const pv = list.querySelector('.row[data-row="morphe_swipe_zone_preview"]'); if (!pv) return;
  pv.classList.add("zprev");
}
// One unlock animation per setting, on one clock. Every tap redraws the list, which threw the running
// badge away with the old rows (it vanished, or a stale copy of the row brought it back from the start:
// the flicker on a quick second tap). Now a redraw picks the animation up where it was instead.
const ULK_MS = 560, unlocking = new Map(); // setting -> when its unlock animation started
// Several unlocks in one redraw (a main switch turned on unlocks every row under it) are done in
// passes over all the rows: read what is moving, write every row, then find the started animations
// in one look and move them to their time. Row by row, each read after a write made the browser
// work out the whole page's styles again (25 rows: 50 times), which was most of that redraw's cost.
let ulkBatch = null; // row -> out, while unlockBatch collects
function unlockBatch(fn) {
  if (ulkBatch) return fn();
  ulkBatch = new Map();
  let rows;
  try { fn(); } finally { rows = [...ulkBatch]; ulkBatch = null; }
  const writes = rows.map(([row, out]) => unlockPlan(row, out));
  const seeks = new Map(writes.map(w => w()).filter(Boolean).map(x => [x.row, x]));
  if (!seeks.size) return;
  // openings picked up after a redraw carry on from where they were: those rows' own animations are moved there in the
  // next frame, before it is drawn (asking for the page's animations right in the tap made the browser work out the
  // whole new list's styles once more: the biggest part of what tapping a parent setting on and off quickly cost,
  // Niconico comments)
  const t0 = performance.now();
  requestAnimationFrame(() => {
    const late = performance.now() - t0, hits = [];
    for (const x of seeks.values()) if (x.row.isConnected) x.row.getAnimations({ subtree: true }).forEach(a => {
      const n = a.animationName || ""; if (!/^(unlock|lk)/.test(n)) return;
      const t = a.effect && a.effect.target; if (!t || t.closest(".row") !== x.row) return;
      if (/^unlock/.test(n) ? t === x.row && !a.effect.pseudoElement : !!x.host && x.host.contains(t)) hits.push([a, x.el + late]);
    });
    hits.forEach(([a, el]) => { a.currentTime = el; });
  });
}
function unlockFx(row, out = false) {
  if (!ulkBatch) return unlockBatch(() => unlockFx(row, out));
  if (!ulkBatch.has(row)) ulkBatch.set(row, out);
}
// reads only; returns the row's writes. When the row resumes an opening they return { row, host, el }:
// its animations are then moved to el, where the opening was
function unlockPlan(row, out) {
  const k = row.dataset.row, t0 = unlocking.get(k), resume = t0 !== undefined && performance.now() - t0 < ULK_MS;
  if (!resume) unlocking.set(k, performance.now());
  // A row that just appeared (a sub-option unfolding) is still growing from zero height with its
  // overflow clipped: measuring it then put the badge in the wrong place, clipped, between two cards.
  // So a new badge waits until the row and its sub-option group have finished moving, and it is placed
  // inside the control's own box (centred by CSS), so it can't drift from it whatever the layout does.
  const moving = resume ? [] : [row, row.closest(".kids")].filter(Boolean).flatMap(e => e.getAnimations())
    .filter(a => { const t = a.effect && a.effect.getComputedTiming(); return t && isFinite(t.endTime); });
  // a card out of sight (below or above the screen) opens without its doors: a switch that unlocks many cards at once
  // played every card's opening, nearly all of them off screen, and their layers dropped frames on the phone
  // (Settings button unlocking all of YouTube's entries). It is simply unlocked when scrolled to.
  const unseen = !resume && !out && !moving.length && !ulkMust.has(k) && offScreen(row);
  const go = () => {
    if (!row.isConnected) return null;
    if (unseen) { row.querySelectorAll(".ulk, .lk7").forEach(e => e.remove()); unlocking.delete(k); return null; }
    if (!resume && moving.length) unlocking.set(k, performance.now()); // the opening plays whole once the row stops moving
    const el = performance.now() - unlocking.get(k); if (el >= ULK_MS) return null;
    // locked again mid-opening: the row's own locked cover stays, the opening fades over it
    row.querySelectorAll(out ? ".ulk, .lk7.go" : ".ulk, .lk7").forEach(e => e.remove());
    row.classList.add("unlock");
    // the locked cover comes back on the now unlocked control and plays its opening (lockOpening)
    const host = lockHost(row), u = host && lockOpening(host); if (u) lockLens(host, u, el);
    if (!host) setTimeout(() => row.classList.remove("unlock"), ULK_MS - el);
    // locked again mid-animation (the parent tapped off): the badge fades from where it is, no jump
    else if (out) { unlocking.delete(k); u.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 150, fill: "forwards" }).onfinish = () => { lockClosed(host, u); row.classList.remove("unlock"); }; }
    else setTimeout(() => { lockClosed(host, u); row.classList.remove("unlock"); }, ULK_MS - el);
    return resume ? { row, host, el } : null; // a new opening starts at zero by itself
  };
  return () => {
    row.dataset.ulk = "1";
    // the control stays locked (greyed, gold lock) until its opening starts, so it never shows unlocked first
    if (!resume && !out) { const h = lockHost(row); if (h && !h.querySelector(".lk7")) h.insertAdjacentHTML("beforeend", LOCK_COVER); }
    if (!moving.length) return go();
    let done = false; const once = () => { if (!done) { done = true; go(); } };
    Promise.all(moving.map(a => a.finished.catch(() => {}))).then(once); setTimeout(once, 700);
    return null;
  };
}
// Locking again (Max, Dec 10: "an unlock animation but not relock animation, which should ... be the same animation in
// reverse, once conditions no longer comply"): a card whose parent stops allowing it plays the opening backwards, the
// doors sliding in from both ends and meeting, the lock closing its shackle (glass.css / workbench.css .lk7.go.back),
// with the same glass bend run backwards. The locked cover it closes into waits hidden until the doors have met.
// A card still opening is left to unlockPlan (its badge fades from where it is); one out of sight simply locks.
// (seen: the caller has already found it on screen, among its reads)
function relockFx(row, seen = false) {
  const k = row.dataset.row, host = lockHost(row);
  if (!host || !row.isConnected || (!seen && offScreen(row))) return false;
  const t0 = unlocking.get(k); if (t0 !== undefined && performance.now() - t0 < ULK_MS) return false;
  row.classList.add("relock"); // (its resting cover hidden meanwhile, workbench.css; a copy of the card taken now is cleaned by stripUnlock)
  host.querySelectorAll(":scope > .lk7.go").forEach(e => e.remove());
  const u = lockOpening(host); u.classList.add("back"); lockLens(host, u, 0, true);
  setTimeout(() => { lockClosed(host, u); row.classList.remove("relock"); }, ULK_MS);
  return true;
}
// settings whose card must play its opening wherever it is (the one a popup was opened for)
const ulkMust = new Set();
// a row wholly outside the list's visible part (with a little margin)
function offScreen(row) {
  const sc = $("scroller"); if (!sc) return false;
  const v = sc.getBoundingClientRect(), r = row.getBoundingClientRect();
  return r.height > 0 && (r.bottom < v.top - 24 || r.top > v.bottom + 24);
}
// after a redraw: running unlocks carry on on the new rows (only while the setting is still unlocked)
function carryUnlocks(list) {
  const now = performance.now();
  unlocking.forEach((t, k) => {
    if (now - t >= ULK_MS) return unlocking.delete(k);
    const r = list.querySelector(`.row[data-row="${k}"]`);
    if (!r || r.dataset.ulk || r.classList.contains("hide")) return;
    unlockFx(r, r.classList.contains("dis") || !parentsOk(k));
  });
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { fitOpts, GLIDE_STYLES, glideStyle, setGlideStyle, GLIDE_REDUCED, TOGGLE_PACE, gRect, glideNow, fillPaint,
  settledPaint, afterGlides, glideStop, settled, settledBg, settledRim, glideRun, toggleGlide, modeButtons, pickSnap,
  pickGlide, optSnap, optGlide, lockedFromAfar, hideLocked, folded, BAND_PILL, bandAttrs, applyFolds, toggleBand,
  unfoldFor, isOut, shownHeads, syncHeads, syncGroups, foldAway, mergeZonePreview, ULK_MS, unlocking, unlockBatch,
  unlockFx, relockFx, ulkMust, offScreen, carryUnlocks };
expose({ optCtx: () => optCtx, pillsMeasure: () => pillsMeasure, fitPills: () => fitPills, fitOpts: () => fitOpts,
  GLIDE_STYLES: () => GLIDE_STYLES, glideStyle: () => glideStyle, setGlideStyle: () => setGlideStyle,
  smooth01: () => smooth01, SWAP_MOTION: () => SWAP_MOTION, GLIDE_REDUCED: () => GLIDE_REDUCED, gSpring: () => gSpring,
  gLerp: () => gLerp, TOGGLE_PACE: () => TOGGLE_PACE, GLIDE_MOTION: () => GLIDE_MOTION, rimParts: () => rimParts,
  gooFilter: () => gooFilter, gRect: () => gRect, glideNow: () => glideNow, GLIDE_HANDOFF: () => GLIDE_HANDOFF,
  GLIDE_LAND: () => GLIDE_LAND, GLIDE_TAG: () => GLIDE_TAG, fillPaint: () => fillPaint,
  settledPaint: () => settledPaint, GLIDE_WAIT_MAX: () => GLIDE_WAIT_MAX, tapSlides: () => tapSlides,
  glidesBusy: () => glidesBusy, afterGlides: () => afterGlides, glideStop: () => glideStop, settled: () => settled,
  settledStyle: () => settledStyle, settledBg: () => settledBg, settledRim: () => settledRim,
  INK_STRIP: () => INK_STRIP, inkPrep: () => inkPrep, inkRun: () => inkRun, inkClear: () => inkClear,
  GLIDE_SHADE_MS: () => GLIDE_SHADE_MS, glideShade: () => glideShade, GLIDE_WORDS_FRAMES: () => GLIDE_WORDS_FRAMES,
  glideWords: () => glideWords, glideRun: () => glideRun, thumbBox: () => thumbBox, toggleGlide: () => toggleGlide,
  thumbSettle: () => thumbSettle, SW_SWELL: () => SW_SWELL, SW_GLIDE_MS: () => SW_GLIDE_MS,
  glassSwitchGlide: () => glassSwitchGlide, modeButtons: () => modeButtons, pickSnap: () => pickSnap,
  pickGlide: () => pickGlide, optFrom: () => optFrom, optSnap: () => optSnap, optGlide: () => optGlide,
  OPT_PAD: () => OPT_PAD, LCHIP_CHROME: () => LCHIP_CHROME, lockedFromAfar: () => lockedFromAfar,
  hideLocked: () => hideLocked, HEADS: () => HEADS, BANDS: () => BANDS, folded: () => folded, bandId: () => bandId,
  bandBody: () => bandBody, shownEl: () => shownEl, bandJoin: () => bandJoin, BAND_PILL: () => BAND_PILL,
  bandAttrs: () => bandAttrs, applyFolds: () => applyFolds, FOLD_STEPS: () => FOLD_STEPS, foldEase: () => foldEase,
  px: () => px, bottomRadius: () => bottomRadius, refit: () => refit, foldPlan: () => foldPlan,
  foldFrames: () => foldFrames, toggleBand: () => toggleBand, unfoldFor: () => unfoldFor, isOut: () => isOut,
  headId: () => headId, shownHeads: () => shownHeads, headBody: () => headBody, syncHeads: () => syncHeads,
  syncGroups: () => syncGroups, foldAway: () => foldAway, mergeZonePreview: () => mergeZonePreview,
  ULK_MS: () => ULK_MS, unlocking: () => unlocking, ulkBatch: () => ulkBatch, unlockBatch: () => unlockBatch,
  unlockFx: () => unlockFx, unlockPlan: () => unlockPlan, relockFx: () => relockFx, ulkMust: () => ulkMust,
  offScreen: () => offScreen, carryUnlocks: () => carryUnlocks },
  { optCtx: v => (optCtx = v), pillsMeasure: v => (pillsMeasure = v), fitPills: v => (fitPills = v),
  fitOpts: v => (fitOpts = v), glideStyle: v => (glideStyle = v), setGlideStyle: v => (setGlideStyle = v),
  gSpring: v => (gSpring = v), rimParts: v => (rimParts = v), gooFilter: v => (gooFilter = v), gRect: v => (gRect = v),
  glideNow: v => (glideNow = v), fillPaint: v => (fillPaint = v), settledPaint: v => (settledPaint = v),
  afterGlides: v => (afterGlides = v), glideStop: v => (glideStop = v), settled: v => (settled = v),
  settledStyle: v => (settledStyle = v), inkPrep: v => (inkPrep = v), inkRun: v => (inkRun = v),
  inkClear: v => (inkClear = v), glideShade: v => (glideShade = v), glideWords: v => (glideWords = v),
  glideRun: v => (glideRun = v), thumbBox: v => (thumbBox = v), toggleGlide: v => (toggleGlide = v),
  thumbSettle: v => (thumbSettle = v), glassSwitchGlide: v => (glassSwitchGlide = v),
  modeButtons: v => (modeButtons = v), pickSnap: v => (pickSnap = v), pickGlide: v => (pickGlide = v),
  optFrom: v => (optFrom = v), optSnap: v => (optSnap = v), optGlide: v => (optGlide = v),
  hideLocked: v => (hideLocked = v), bandBody: v => (bandBody = v), bandJoin: v => (bandJoin = v),
  applyFolds: v => (applyFolds = v), bottomRadius: v => (bottomRadius = v), foldPlan: v => (foldPlan = v),
  foldFrames: v => (foldFrames = v), toggleBand: v => (toggleBand = v), unfoldFor: v => (unfoldFor = v),
  headBody: v => (headBody = v), syncHeads: v => (syncHeads = v), foldAway: v => (foldAway = v),
  mergeZonePreview: v => (mergeZonePreview = v), ulkBatch: v => (ulkBatch = v), unlockBatch: v => (unlockBatch = v),
  unlockFx: v => (unlockFx = v), unlockPlan: v => (unlockPlan = v), relockFx: v => (relockFx = v),
  offScreen: v => (offScreen = v), carryUnlocks: v => (carryUnlocks = v) });
