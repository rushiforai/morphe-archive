"use strict";
// ---------- The slider's glass (Glass design) ----------
// A slider's pill answers a finger as the toggles and tabs do (liquid.js, whose press, spring and wobble it uses): it
// pops up, bends the bar under it through Morphe's glass (morpheglass.js), glides after the finger, stretches with its
// speed, and the bar glows beside the finger. Let go, it settles on the value and hands back to the
// browser's own thumb. The browser still does the sliding: while the glass is there its thumb and bar are only hidden, as
// nothing can be drawn into them. Flat glass keeps the painted pill (no canvas), with the same moves and glow.
import "./liquid.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { glassGL } from "./morpheglass.js";
import { glassSample, theme, ytDark } from "./layout.js";
import { liquidPress, liquidTier, lqSpring, lzoom } from "./liquid.js";

// the pill at rest and the bar (glass.css); how much the pill grows, how much larger the bar is seen through it, how far
// the glass's round edge bends it (px), the most a fast slide stretches it, how much further blue bends than red
const KNOB_W = 34, KNOB_H = 24, BAR_H = 8, KNOB_SWELL = .42, BAR_ZOOM = .45, RIM_PX = 9, KNOB_STRETCH = .16, KNOB_SPLIT = .3;
const KNOB_PRESS = 150, KNOB_RELEASE = 480, KNOB_WAIT = 100; // ms (KNOB_WAIT: a finger may be starting to scroll the pop-up)
const SLIDER = ".ctl input[type=range]:not(.wsrc):not(:disabled)";
const knobs = new Map(); // the glass of each slider being used
let knobRaf = 0, knobWait = null, knobDown = null; // (knobDown: the finger on a slider and the value it found, in every design)
const knobShare = i => +i.max > +i.min ? (i.value - i.min) / (i.max - i.min) : 0;

// share: where the pill stands now, 0 to 1
function knobStart(input, share) {
  const tier = liquidTier(), box = input.parentElement; if (tier < 0 || !$("phone").contains(input)) return null;
  const css = getComputedStyle(input), root = document.createElement("div"); root.className = "sg"; root.setAttribute("aria-hidden", "true");
  root.innerHTML = "<div class=sgbar><i></i><u><i></i></u></div><div class=sgbar><i></i></div><div class=sgknob><b></b><b></b></div>";
  const now = performance.now(), s = { input, box, root, bar: root.firstChild, edge: root.children[1], knob: root.lastChild, gl: tier > 0 ? glassGL() : null, tier,
    fill: css.getPropertyValue("--g-fill"), rest: css.getPropertyValue("--g-ctl"), dark: ytDark(), held: true, up: false, x: null, wait: null, p: 0, from: 0, change: now, downAt: now, last: now };
  box.classList.add("sgon"); if (s.gl) root.append(s.gl.cv); box.append(root);
  const w = input.offsetWidth; root.style.cssText = `left:${input.offsetLeft}px;top:${input.offsetTop + input.offsetHeight / 2}px;width:${w}px`;
  s.w = w; s.cx = KNOB_W / 2 + share * (w - KNOB_W); knobs.set(input, s);
  knobDraw(s); if (!knobRaf) knobRaf = requestAnimationFrame(knobFrame);
  glassSample(); return s;
}
// pressed again while it still settles
function knobAgain(s) { s.held = true; s.up = false; s.from = s.p; s.change = s.downAt = performance.now(); }
function knobEnd(s) { knobs.delete(s.input); s.gl?.release(); s.root.remove(); s.box.classList.remove("sgon"); }
function knobFrame() {
  knobRaf = 0; const now = performance.now();
  for (const s of [...knobs.values()]) {
    if (!s.input.isConnected || !s.input.offsetWidth || s.input.disabled) { knobEnd(s); continue; }
    const real = now - s.last, dt = Math.min(25, real); s.last = now; s.change += real - dt; s.downAt += real - dt; // (a long frame counts as a short step, as in liquid.js)
    // under a finger the pill goes with it, between the slider's steps too; let go, to the value
    const lo = KNOB_W / 2, hi = s.w - lo, to = s.x !== null && !s.up ? Math.max(lo, Math.min(hi, (s.x - s.input.getBoundingClientRect().left) / lzoom(s.input))) : lo + (s.wait ?? knobShare(s.input)) * (hi - lo);
    lqSpring(s, "cx", to, dt);
    if (s.held && s.up && Math.abs(to - s.cx) < 1.5 && now - s.downAt >= KNOB_PRESS) { s.held = false; s.from = s.p; s.change = now; }
    s.p = liquidPress(now - s.change, s.held, s.from);
    if (!s.held && s.wait === null && now - s.change >= KNOB_RELEASE && Math.abs(to - s.cx) < .3) { knobEnd(s); continue; }
    knobDraw(s);
  }
  if (knobs.size) knobRaf = requestAnimationFrame(knobFrame);
}
function knobDraw(s) {
  const P = Math.max(0, s.p), D = devicePixelRatio, z = D * lzoom(s.box), at = s.root.getBoundingClientRect();
  const long = Math.min(KNOB_STRETCH, Math.abs(s.vcx || 0) / 5000) * P, sx = (1 + KNOB_SWELL * s.p) * (1 + long), sy = (1 + KNOB_SWELL * s.p) * (1 - long * .6), w = KNOB_W * sx, h = KNOB_H * sy;
  if (s.gl?.lost) { s.gl.release(); s.gl = null; }
  // the bar beside the pill: the pill draws the part under it (from just inside its ends, as at rest in glass.css)
  const inside = s.gl ? 1 : 3 - 2 * P, l = s.cx - w / 2 + inside, r = s.cx + w / 2 - inside;
  const hole = (l, r) => `polygon(evenodd,-30px -30px,${s.w + 30}px -30px,${s.w + 30}px 40px,-30px 40px,-30px -30px,${l}px 0,${l}px 8px,${r}px 8px,${r}px 0,${l}px 0,-30px -30px)`, open = s.gl ? 1 : Math.min(1, P * 3);
  s.bar.style.clipPath = hole(l, r); s.edge.style.clipPath = hole(s.cx - (s.cx - l) * open, s.cx + (r - s.cx) * open); // (the bar's lit edge runs on under the resting pill)
  // (nothing here changes a size or a place the page has to lay out again)
  s.bar.firstChild.style.background = `linear-gradient(90deg, var(--g-fill) ${s.cx}px, var(--g-ctl) 0)`; s.root.style.setProperty("--p", P.toFixed(3));
  const glow = s.bar.lastChild; glow.style.transform = `translateX(${s.cx}px)`; glow.firstChild.style.left = Math.max(0, 110 - s.cx) + "px";
  s.knob.style.transform = `translate(${s.cx - KNOB_W / 2}px,${-KNOB_H / 2}px) scale(${sx},${sy})`;
  const G = s.gl; s.knob.lastChild.style.opacity = G ? 0 : 1;
  if (!G) return;
  const X = at.left * D, Y = at.top * D, first = !s.sized; s.sized = true;
  const o = knobGlass(G, s, { X, Y, w, h, z, cx: s.cx, P, first });
  G.cv.style.cssText = `width:${G.cv.width / z}px;height:${G.cv.height / z}px;transform:translate(${(o.x0 - X) / z}px,${(o.y0 - Y) / z}px)`;
}
// the pill's glass over the picture of the bar under it, on the screen's own pixels: always the same look, larger as the
// pill grows. X, Y: the bar's left end and middle on the screen; cx, w, h: the pill's middle and size; P: how lit the bar is
function knobGlass(G, s, { X, Y, w, h, z, cx, P, first }) {
  const gx = X + (cx - w / 2) * z, gy = Y - h / 2 * z, x0 = Math.floor(gx) - 3, y0 = Math.floor(gy) - 3, gw = w * z, gh = h * z, k = h / (KNOB_H * (1 + KNOB_SWELL)) * z;
  const most = v => Math.ceil((v * (1 + KNOB_SWELL) * (1 + KNOB_STRETCH) * z + 8) / 32) * 32;
  G.fit(most(KNOB_W), most(KNOB_H), first);
  const c = G.ink, cw = G.cv.width, ch = G.cv.height, bx = X - x0, by = Y - y0, bh = BAR_H * z;
  if (G.pic.width !== cw || G.pic.height !== ch) { G.pic.width = cw; G.pic.height = ch; }
  const sig = [x0, y0, cx, w, h, P].join();
  if (first || sig !== s.sig) { s.sig = sig;
    c.setTransform(1, 0, 0, 1, 0, 0); c.globalAlpha = 1; c.clearRect(0, 0, cw, ch); c.save();
    c.beginPath(); c.roundRect(bx, by - bh / 2, s.w * z, bh, bh / 2); c.clip();
    c.fillStyle = s.rest; c.fillRect(0, 0, cw, ch); c.fillRect(0, 0, cw, ch); // (twice: so clear a bar is lost in the glass)
    // (the filled part ends round, and lights up as it does beside the pill)
    c.beginPath(); c.roundRect(bx - bh, by - bh / 2, cx * z + bh * 1.4, bh, bh / 2); c.globalCompositeOperation = "destination-out"; c.fill(); c.globalCompositeOperation = "source-over"; c.fillStyle = s.fill; c.fill(); c.fillStyle = `rgba(150,215,255,${.55 * Math.min(1, P)})`; c.fill();
    c.restore(); G.words(); }
  G.draw({ page: [0, 0, 1], origin: [gx - x0, gy - y0], size: [gw, gh], radius: gh / 2, warp: [0, 0, 0, 1], lens: RIM_PX * k, grow: [gx - x0 + gw / 2, gy - y0 + gh / 2, 1e4, 1 - 1 / Math.max(1, (1 + BAR_ZOOM) * k / z)],
    spread: s.tier > 1 ? KNOB_SPLIT : 0, band: .42 * gh, gloss: .92, rimScale: 1.5, saturation: 1, isDark: s.dark ? 1 : 0, density: k, split: [1.4 * k, .67, .72] });
  return { x0, y0 };
}
// The pill at rest is the browser's own thumb, which can only be painted: with a picture of the same glass, drawn once for
// each glass level, theme and screen density (glass.css, .knobpic). The bar under it looks the same at every value
let knobPic = "";
function knobPicture() {
  const ph = $("phone"), tier = theme === "glass" ? +(ph.dataset.gt || 0) : 0; if (!tier) return;
  const z = devicePixelRatio * lzoom(ph), dark = ytDark(), key = [tier, dark, z].join(); if (key === knobPic) return;
  const G = glassGL(); if (!G) return;
  const css = getComputedStyle(ph), w = 200, cx = w / 2, cv = document.createElement("canvas"); cv.width = Math.round(KNOB_W * z); cv.height = Math.round(KNOB_H * z);
  const X = 3 - (cx - KNOB_W / 2) * z, Y = 3 + KNOB_H / 2 * z;
  const o = knobGlass(G, { w, tier, dark, fill: css.getPropertyValue("--g-fill"), rest: css.getPropertyValue("--g-ctl") }, { X, Y, w: KNOB_W, h: KNOB_H, z, cx, P: 0, first: true });
  // (the shader adds the rim's colours as light, more than a picture can hold: they count as cover here)
  const gl = G.cv.getContext("webgl2"), W = cv.width, H = cv.height, px = new Uint8Array(W * H * 4), c = cv.getContext("2d"), out = c.createImageData(W, H);
  gl.readPixels(3 - o.x0, G.cv.height - (3 - o.y0) - H, W, H, gl.RGBA, gl.UNSIGNED_BYTE, px); G.release();
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) { const i = 4 * ((H - 1 - y) * W + x), j = 4 * (y * W + x), a = Math.max(px[i], px[i + 1], px[i + 2], px[i + 3]);
    for (let n = 0; n < 3; n++) out.data[j + n] = a ? px[i + n] * 255 / a : 0; out.data[j + 3] = a; }
  c.putImageData(out, 0, 0);
  ph.style.setProperty("--g-knob-pic", `url(${cv.toDataURL()})`); ph.classList.add("knobpic"); knobPic = key;
}

// ---- the finger ----
// The browser moves the value the moment a finger touches the bar, also when the finger is only about to scroll the pop-up.
// So a touch waits (knobWait): the glass stands where the pill was (s.wait), nobody hears of the new value, and a scroll
// puts the old one back. A sideways move, KNOB_WAIT ms or letting go mean it: the pill glides to the finger
function knobHold(w) {
  const s = knobs.get(w.input) || knobStart(w.input, knobShare(w.input)); if (!s) return;
  s.wait = null; s.up = false; if (!s.held) knobAgain(s); s.id = w.id; s.x = w.x;
}
function knobTell(input) { input.dispatchEvent(new Event("input", { bubbles: true })); }
function knobWaitStop() { if (knobWait) { clearTimeout(knobWait.t); knobWait = null; } }
function knobGo(w) { knobWaitStop(); knobHold(w); if (w.input.value !== w.value) knobTell(w.input); }
addEventListener("pointerdown", e => {
  const input = e.target.closest?.(SLIDER); if (e.isPrimary) knobDown = input ? { input, id: e.pointerId, value: input.value } : null;
  if (!input || e.button > 0 || liquidTier() < 0 || knobWait || [...knobs.values()].some(s => s.x !== null && !s.up)) return;
  const w = { input, id: e.pointerId, x: e.clientX, x0: e.clientX, y0: e.clientY, value: input.value, share: knobShare(input) }; // (before the browser moves its own thumb to the finger)
  if (e.pointerType === "mouse") { knobHold(w); return; }
  knobWait = w; w.t = setTimeout(() => knobGo(w), KNOB_WAIT);
}, true);
addEventListener("pointermove", e => {
  const w = knobWait;
  if (w && w.id === e.pointerId) { const a = Math.abs(e.clientX - w.x0), b = Math.abs(e.clientY - w.y0); w.x = e.clientX;
    if (b > 10 && b > a) clearTimeout(w.t); else if (a > 6) knobGo(w); return; }
  for (const s of knobs.values()) if (s.id === e.pointerId && !s.up) s.x = e.clientX;
}, true);
addEventListener("pointerup", e => {
  const w = knobWait; if (w?.id === e.pointerId) { if (w.input.value !== w.value) knobGo(w); else knobWaitStop(); }
  for (const s of knobs.values()) if (s.id === e.pointerId) s.up = true;
}, true);
// the finger scrolls the pop-up, or the system took it: the slider keeps the value it had, in every design
addEventListener("pointercancel", e => {
  const w = knobWait; if (w?.id === e.pointerId) { knobWaitStop(); w.input.value = w.value; const s = knobs.get(w.input); if (s) { s.wait = null; if (!s.p) knobEnd(s); } }
  for (const s of knobs.values()) if (s.id === e.pointerId) s.up = true;
  const d = knobDown; if (d?.id === e.pointerId && d.input.value !== d.value) { d.input.value = d.value; knobTell(d.input); }
}, true);
// a key: the value has changed with no finger on the pill (--pf still says where it stood)
addEventListener("input", e => {
  const input = e.target.closest?.(SLIDER); if (!input || liquidTier() < 0) return;
  let s = knobs.get(input);
  if (knobWait?.input === input) { e.stopImmediatePropagation(); if (!s && (s = knobStart(input, knobWait.share))) s.held = false; if (s) s.wait = knobWait.share; return; }
  if (s && s.held && !s.up) return;
  if (s) { if (!s.held) knobAgain(s); } else s = knobStart(input, parseFloat(input.style.getPropertyValue("--pf")) || 0);
  if (s) s.up = true;
}, true);
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { knobPic, knobPicture };
expose({
  BAR_H: () => BAR_H,
  BAR_ZOOM: () => BAR_ZOOM,
  KNOB_H: () => KNOB_H,
  KNOB_PRESS: () => KNOB_PRESS,
  KNOB_RELEASE: () => KNOB_RELEASE,
  KNOB_SPLIT: () => KNOB_SPLIT,
  KNOB_STRETCH: () => KNOB_STRETCH,
  KNOB_SWELL: () => KNOB_SWELL,
  KNOB_W: () => KNOB_W,
  KNOB_WAIT: () => KNOB_WAIT,
  RIM_PX: () => RIM_PX,
  SLIDER: () => SLIDER,
  knobAgain: () => knobAgain,
  knobDown: () => knobDown,
  knobDraw: () => knobDraw,
  knobEnd: () => knobEnd,
  knobFrame: () => knobFrame,
  knobGlass: () => knobGlass,
  knobGo: () => knobGo,
  knobHold: () => knobHold,
  knobPic: () => knobPic,
  knobPicture: () => knobPicture,
  knobRaf: () => knobRaf,
  knobShare: () => knobShare,
  knobStart: () => knobStart,
  knobTell: () => knobTell,
  knobWait: () => knobWait,
  knobWaitStop: () => knobWaitStop,
  knobs: () => knobs,
}, {
  knobDown: v => (knobDown = v),
  knobPic: v => (knobPic = v),
  knobRaf: v => (knobRaf = v),
  knobWait: v => (knobWait = v),
});
