"use strict";
// Theme colours, tablet layout, devices and UI scale.
import "./press.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, ext, expose } from "./env.js";
import { $ } from "./dom.js";
import { I, mode, state, LS, store, design } from "./core.js";
import { lchHex, youHue, themeColor } from "./stories/misc.js";
import { listQuiet, renderBar } from "./list.js";
import { fitLines, LENS_NODES } from "./list-fit.js";
import { fitOpts, GLIDE_STYLES, glideStyle, setGlideStyle } from "./list-glide.js";
import { trial } from "./rehearse.js";
import { openDialog, closeDialog } from "./list-popups.js";
import { barStays, tabletCheck } from "./list-changes.js";
import { snack, fitSums } from "./interactions.js";
import { glassClass, glassFacts } from "./glassclass.js"; // (outside the load order: plain functions, tools/glassperf/classcheck.mjs runs them in Node)

// ------------------------------------------------------------------ theme and tablet layout
// UI design: "yt" = Original (YouTube's own settings look), "m3" = Morphe (Morphe Manager's
// Material 3), "glass" = Glass (Liquid Glass, design 1: the Morphe layout as clear glass over a colourful backdrop).
let theme = "yt";
function setTheme(v) { return (theme = v); } // set from another file
const UI_DESIGNS = [["yt", "Original"], ["m3", "Morphe"], ["glass", "Glass"]];
function applyTheme() {
  if (theme === "glass" && glassUnsupported()) theme = "m3"; // saved from a device where it ran, or pretended
  const ph = $("phone");
  ph.classList.toggle("theme-yt", theme === "yt"); ph.classList.toggle("theme-m3", theme !== "yt"); ph.classList.toggle("theme-glass", theme === "glass");
  if (theme === "glass") glassTierApply(); else { ph.removeAttribute("data-gt"); liquidSync(); }
  applyAppColors();
  // the designs differ in type size (Original's titles are larger): a list already drawn is fitted again, as on a resize
  if ($("list")?.firstChild) listQuiet(() => { fitOpts(); fitLines($("list")); fitSums(); }); // (each design has its own text size: a description that fits now loses its fade)
}
// Glass adapts to the device, after ntvien/liquid-glass's device tiers: the same design is drawn with as
// much real glass as the device can afford, so it never stutters. Only small, still things bend what is
// behind them; nothing large is sampled while the list scrolls (see the Glass notes in index.html).
//   2 Full:  the lens on the top bar, tabs, dialogs, menu and snackbar, and on up to LENS_CAP chosen
//            thumbs in the list. A fast GPU (glassclass.js), with SVG backdrop filters.
//   1 Light: the lens on the top bar, tabs, dialogs, menu and snackbar only. A mid-range GPU.
//   0 Flat:  no backdrop-filter at all (the same paint): no backdrop-filter support, reduced transparency
//            asked for, a slow GPU or software drawing, or a low-end device (2 GB or 2 cores or fewer).
// (Since Dec 3 the GPU decides, not cores and memory: nearly every phone has 8 cores; glassclass.js.)
// While glass is on, frames are timed during scrolls and menu/dialog openings (glassSample); a device
// that keeps falling behind over a longer measurement drops a tier for good (a drop that
// expired after a week meant a weak phone lagged again every week). Only a new System WebView (it may draw
// glass faster) measures again.
let glassTier = null, glassCap = null;
// the preview's own page can force a level, to see each one on any computer; the app never does
let glassForced = null; try { const f = localStorage.getItem(LS + "-glassforce"); if (f !== null && /^[012]$/.test(f)) glassForced = +f; else if (f === "x" || f === "w") glassForced = f; } catch { /* storage unavailable */ }
const GLASS_CAP_KEY = LS + "-glasscap", GLASS_WIN_KEY = LS + "-glasswin", GLASS_UP_KEY = LS + "-glassup";
const webViewMajor = () => (/\bChrome\/(\d+)/.exec(navigator.userAgent) || [])[1] || "";
// The device's class, worked out once per visit (glassclass.js; the GPU probe itself is kept per WebView build)
let glassGC = null;
function glassDevice() {
  if (!glassGC) { let f = null; try { f = glassFacts(LS, { app: ext.device || null }); glassGC = glassClass(f); } catch (e) { glassGC = { tier: 1, cls: "", flagship: false, noWarn: false, low: false, why: ["check failed: " + e.message] }; } glassGC.facts = f; }
  return glassGC;
}
// a flagship never gets the slow warning, and starts at Full (a Snapdragon 8 Gen 5 was
// warned; WebViews often don't say how much memory there is, so unknown memory counts as enough)
function glassHighEnd() { return glassDevice().noWarn; }
function glassTierDetect() {
  const gc = glassDevice();
  // an unknown GPU that ran Light glass smoothly for a long while starts at Full (glassJudge, GLASS_UP_KEY)
  if (gc.cls === "" && gc.tier === 1 && lensOK && !(gc.facts && gc.facts.reducedMotion)) { try { const u = JSON.parse(localStorage.getItem(GLASS_UP_KEY) || "null"); if (u && u.wv === webViewMajor()) return 2; } catch { /* storage unavailable */ } }
  return gc.tier;
}
function glassTierApply() {
  if (glassCap === null) {
    glassCap = 2;
    try {
      localStorage.removeItem(LS + "-glass"); // the old, permanent cap: one slow moment kept a phone down for good
      const c = JSON.parse(localStorage.getItem(GLASS_CAP_KEY) || "null");
      if (c && c.cap >= 0 && c.cap <= 2 && c.wv === webViewMajor()) glassCap = c.cap;
      else { localStorage.removeItem(GLASS_CAP_KEY); localStorage.removeItem(GLASS_WIN_KEY); }
    } catch { /* storage unavailable */ }
  }
  if (typeof glassForced === "number") glassTier = glassForced;
  else if (glassTier === null) glassTier = Math.min(glassForced === "w" ? 0 : glassTierDetect(), glassCap);
  $("phone").dataset.gt = glassTier;
  glassArtPlace(); lensR = new WeakMap(); liquidSoon();
}
const GLASS_TIER_NAMES = ["Flat glass", "Light glass", "Full glass"];
// Glass where it can't run: no backdrop-filter at all, or an Android older than
// GLASS_MIN_ANDROID. Its button in UI design is greyed out; tapping it says why (a message, not a choice).
// The preview's Glass level menu can pretend the device is one of these ("Unsupported" there).
const GLASS_MIN_ANDROID = 10;
function glassUnsupported() {
  if (glassForced === "x") return true;
  const sup = q => { try { return CSS.supports(q); } catch { return false; } };
  if (!(sup("backdrop-filter: blur(1px)") || sup("-webkit-backdrop-filter: blur(1px)"))) return true;
  const a = /Android (\d+)/.exec(navigator.userAgent);
  return !!a && +a[1] < GLASS_MIN_ANDROID;
}
const uiOff = () => glassUnsupported() ? ["glass"] : [];
// a greyed-out choice: says why and is not picked (true)
function uiNo(id) { if (id !== "glass" || !glassUnsupported()) return false; snack("Unsupported on this Android version"); return true; }
// picking a UI design, from the screen menu or the tutorial
function uiPick(id) {
  if (uiNo(id)) return false;
  theme = id; applyTheme(); renderBar(); store.save(); glassSample();
  if (theme === "glass" && glassLowEnd()) setTimeout(glassSlowWarn, 450); // after the thumb has moved
  return true;
}
// A device that is too weak for glass: found by detection (2 GB or 2 cores), or by frames that stay slow
// even in Flat glass on a device that isn't high-end (glassJudge). A popup says so, in the dialog look of
// the rest. Dropping a tier is quiet: it only means less real glass.
const GLASS_SLOW_MSG = "Your device is not powerful enough for this glass design, please switch to alternatives for best performance!";
function glassLowEnd() { if (glassForced === "w") return true; return glassDevice().low; }
function glassSlowWarn() {
  if (theme !== "glass" || typeof openDialog !== "function") return;
  if ($("dlg").classList.contains("open")) { setTimeout(glassSlowWarn, 1500); return; } // after the dialog that is open now
  openDialog(`<div class="di">${I("warning")}</div><h2 id="dlgTitle">Glass design</h2>
    <p>${GLASS_SLOW_MSG}</p>
    <div class="acts"><button class="dbtn primary" id="dOk">OK</button></div>`);
  $("dOk").onclick = closeDialog;
}
// ---------- the backdrop ----------
// The darker original glows (index.html --g-bg-img), drawn at the phone's own size in px: the phone paints
// them from its top left corner; whatever hides the list paints the same glows shifted by its own place
// (--g-art-x/-top here; --g-art-y adds the top bar in index.html), so the copies meet without a seam.
// Where el sits inside anc (its padding box), in layout px: offsets ignore transforms, so a box that is
// scaling or sliding (a screen growing from its card, the page coming in, a screen switch) is measured where
// it will rest. Scrolled boxes on the way count their scroll. null when anc is not around el.
function layoutPos(el, anc) {
  const abs = e => { let x = 0, y = 0; for (; e; ) { x += e.offsetLeft; y += e.offsetTop; const p = e.offsetParent; if (p) { x += p.clientLeft - p.scrollLeft; y += p.clientTop - p.scrollTop; } e = p; } return { x, y }; };
  if (!el || !anc || !anc.contains(el)) return null;
  const a = abs(el), b = abs(anc); return { x: a.x - b.x - anc.clientLeft, y: a.y - b.y - anc.clientTop };
}
// Places are taken from the layout (layoutPos), not from the screen: measured while the screen was still
// growing out of its menu card (scaled to 46%, off to one side) the preview's copy was put 210 px to the
// side and stayed there until the next resize, a hard-edged green block behind the tabs
// (SponsorBlock). A layout place is the same whatever moves or scales on the way.
let artW = 0, artH = 0, artKb = false;
function glassArtPlace() {
  const ph = $("phone"), app = $("app"), st = $("stick"); if (!ph || !app || theme !== "glass") return;
  // a keyboard covers the page's end: the glows keep the whole page's size until it has gone, also once its field is left
  // (kbUp, press.js, does not count the search field)
  const w = ph.clientWidth, h = ph.clientHeight; artKb = w === artW && h < artH && (artKb || !!document.activeElement?.matches("input, textarea"));
  if (!artKb) { artW = w; artH = h; ph.style.setProperty("--g-art-w", w + "px"); ph.style.setProperty("--g-art-h", h + "px"); }
  const a = layoutPos(app, ph); if (a) ph.style.setProperty("--g-art-top", Math.round(a.y) + "px");
  const p = st && st.offsetWidth && layoutPos(st, ph); if (p) ph.style.setProperty("--g-art-x", Math.round(p.x) + "px");
}
if (window.ResizeObserver) { const ro = new ResizeObserver(() => glassArtPlace()); ro.observe($("phone")); ro.observe($("stick")); }
// ---------- Liquid Glass lens (glass design 1) ----------
// Clear glass that bends what is behind it at its edges, with no frost: the web port of ntvien/liquid-glass's
// AGSL lens. For each surface size a displacement map is baked once in a canvas: inside a band B from the
// rounded edge, every point is pushed inward along the edge normal by (1 - sqrt(1 - u²)) × A, u = 1 - depth/B.
// The map feeds feDisplacementMap through backdrop-filter: url(#…), then a saturation lift. No recipe uses the
// colour fringe (chroma) any more: on a dialog it took three more displacement passes, three channel picks
// and two composites over one of the largest surfaces, every frame the preview moved under it, for a hairline
// of colour. Maps are cached by size, corner and recipe (see lensFilter). The recipes are the lab's. What bends:
//   2 Full:  top bar, tabs, dialogs, menu, snackbar, and up to LENS_CAP chosen thumbs on the screen;
//   1 Light: top bar, tabs, dialogs, menu, snackbar;
//   0 Flat:  nothing.
// Cards and tracks never bend: they scroll, and each would be sampled again on every frame of a scroll
// (that is what made Full glass slow on a flagship). Only what is on screen gets a lens.
// GLASS_K: how strong the glass reads, the same share as --g-k in glass.css (30% less):
// each lens bends GLASS_K as far, lifts colour GLASS_K as much and blurs GLASS_K as wide as its recipe says.
const GLASS_K = .7;
const LENS = Object.fromEntries(Object.entries({
  chrome: { band: 16, amount: 26, sat: 1.6, blur: 2.5 }, menu: { band: 20, amount: 30, sat: 1.6, blur: 6 },
  dlg: { band: 20, amount: 30, sat: 1.6, blur: 6 },
  ctl: { band: 8, amount: 12, sat: 1.5 }, thumb: { band: 9, amount: 14, sat: 1.8 },
}).map(([r, L]) => [r, { ...L, amount: L.amount * GLASS_K, sat: +(1 + (L.sat - 1) * GLASS_K).toFixed(3), ...(L.blur ? { blur: L.blur * GLASS_K } : {}) }]));
const LENS_ROLES = [
  { sel: ".appbar > .iconbtn, .secpill, .seg, .snack", L: "chrome", tier: 1 },
  { sel: ".dlg", L: "dlg", tier: 1 },
  { sel: "html:not(.inapp) #picker", L: "menu", tier: 1 },
  { sel: ".tab7:not([aria-selected=\"true\"])", L: "ctl", tier: 1 },
  { sel: ".tab7[aria-selected=\"true\"]", L: "thumb", tier: 1 },
  { sel: ".seg3.th > .seg3-th, .ctl .opt[aria-pressed=\"true\"]", L: "thumb", tier: 2, cap: true },
  // (toggles, tabs, option pills and the segmented choices bend while pressed: the liquid glass, liquid.js; the wheel
  // and the unlock doors bend only while they move: the motion lens, lensMap/lensInstance)
];
const LENS_CAP = 12; // (per screen in reading order, wherever they are scrolled: a screen has 12 at most)
const lensOK = (() => { try { return CSS.supports("backdrop-filter", "url(#x)") || CSS.supports("-webkit-backdrop-filter", "url(#x)"); } catch { return false; } })();
// maps by size and recipe, oldest first; at most LENS_KEEP, so resizing or many dialog sizes can't grow the
// page without end (a map an element still wears is never dropped)
const lensMaps = new Map(), LENS_KEEP = 24; let lensN = 0, lensR = new WeakMap(); // corner radius per element, read once
const lensCv = document.createElement("canvas"); // one canvas, reused for every map
function lensSd(px, py, hw, hh, r) { const qx = Math.abs(px) - hw + r, qy = Math.abs(py) - hh + r; return Math.min(Math.max(qx, qy), 0) + Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) - r; }
// the page's one hidden <svg> holding the glass's filters (made on first use)
function lensDefs() {
  let defs = $("lensDefs"); if (!defs) { document.body.insertAdjacentHTML("beforeend", '<svg id="lensDefs" width="0" height="0" style="position:absolute;width:0;height:0" aria-hidden="true" focusable="false"><defs></defs></svg>'); defs = $("lensDefs"); }
  return defs;
}
// filter primitives the lenses share: the bend (displacement by the map "m") and one colour channel kept
const lensDisp = out => `<feDisplacementMap in="SourceGraphic" in2="m" scale="0" xChannelSelector="R" yChannelSelector="G"${out ? ` result="${out}"` : ""}/>`;
const lensOnly = (inp, row, out) => `<feColorMatrix in="${inp}" type="matrix" values="${row}" result="${out}"/>`;
// the maps handed out in the deal going on (liquidSync): kept too, or a screen with many sizes of glass lost the
// maps of its first parts to its last ones, while the screen just left still held on to its own
const lensDealt = new Set();
function lensFilter(w, h, r, L) {
  w = Math.max(2, Math.round(w)); h = Math.max(2, Math.round(h)); r = Math.min(r, w / 2, h / 2);
  const key = [w, h, Math.round(r), L.band, L.amount, L.chroma || 0, L.blur || 0, L.sat].join();
  if (lensMaps.has(key)) { const id = lensMaps.get(key); lensMaps.delete(key); lensMaps.set(key, id); lensDealt.add(id); return id; } // now the newest
  const cv = lensCv; cv.width = w; cv.height = h; const cx = cv.getContext("2d", { willReadFrequently: true }), im = cx.createImageData(w, h), D = im.data;
  const hw = w / 2, hh = h / 2, gr = Math.min(r * 1.5, hw, hh), B = L.band, A = L.amount, S = 2 * (A + 1);
  for (let i = 0; i < w * h; i++) { D[i * 4] = D[i * 4 + 1] = D[i * 4 + 2] = 128; D[i * 4 + 3] = 255; }
  // only the band at the edge moves: rows and columns deeper than B are skipped
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    if (x >= B && x < w - B && y >= B && y < h - B && x >= r && x < w - r) { x = w - Math.max(B, r) - 1; continue; }
    const px = x + .5 - hw, py = y + .5 - hh, dep = -lensSd(px, py, hw, hh, r); if (dep >= B || dep <= -1) continue;
    const u = 1 - Math.max(0, dep) / B, d = (1 - Math.sqrt(Math.max(0, 1 - u * u))) * A, e = .5;
    let gx = lensSd(px + e, py, hw, hh, gr) - lensSd(px - e, py, hw, hh, gr), gy = lensSd(px, py + e, hw, hh, gr) - lensSd(px, py - e, hw, hh, gr); const l = Math.hypot(gx, gy) || 1;
    const ox = Math.max(-x, Math.min(w - 1 - x, -gx / l * d)), oy = Math.max(-y, Math.min(h - 1 - y, -gy / l * d)), i = (y * w + x) * 4;
    D[i] = Math.round((.5 + ox / S) * 255); D[i + 1] = Math.round((.5 + oy / S) * 255);
  }
  cx.putImageData(im, 0, 0);
  const id = "lens" + (lensN++), src = L.blur ? "b" : "SourceGraphic", ca = L.chroma || 0;
  let body = `<feImage href="${cv.toDataURL()}" x="0" y="0" width="${w}" height="${h}" preserveAspectRatio="none" result="m"/>` + (L.blur ? `<feGaussianBlur in="SourceGraphic" stdDeviation="${L.blur}" result="b"/>` : "");
  if (!ca) body += `<feDisplacementMap in="${src}" in2="m" scale="${S}" xChannelSelector="R" yChannelSelector="G" result="d"/>`;
  else {
    const ch = ["1 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 1 0", "0 0 0 0 0 0 1 0 0 0 0 0 0 0 0 0 0 0 1 0", "0 0 0 0 0 0 0 0 0 0 0 0 1 0 0 0 0 0 1 0"];
    [1, 1 + ca, 1 + 2 * ca].forEach((k, i) => { body += `<feDisplacementMap in="${src}" in2="m" scale="${S * k}" xChannelSelector="R" yChannelSelector="G" result="d${i}"/><feColorMatrix in="d${i}" values="${ch[i]}" result="c${i}"/>`; });
    body += `<feComposite in="c0" in2="c1" operator="arithmetic" k2="1" k3="1" result="c01"/><feComposite in="c01" in2="c2" operator="arithmetic" k2="1" k3="1" result="d"/>`;
  }
  body += `<feColorMatrix in="d" type="saturate" values="${L.sat}"/>`;
  let defs = lensDefs();
  defs.firstChild.insertAdjacentHTML("beforeend", `<filter id="${id}" x="0" y="0" width="${w}" height="${h}" filterUnits="userSpaceOnUse" primitiveUnits="userSpaceOnUse" color-interpolation-filters="sRGB">${body}</filter>`);
  lensMaps.set(key, id); lensDealt.add(id);
  if (lensMaps.size > LENS_KEEP) {
    const worn = new Set(lensOn.values().map(e => (/#(lens\d+)/.exec(e.style.backdropFilter || e.style.getPropertyValue("--lens7")) || [])[1]));
    for (const [k, v] of lensMaps) { if (lensMaps.size <= LENS_KEEP) break; if (v === id || worn.has(v) || lensDealt.has(v)) continue; lensMaps.delete(k); document.getElementById(v)?.remove(); }
  }
  return id;
}
// ---- Motion lens (the toggles' edges looked jagged and the words doubled, tabs never bent, and
// a resting wheel number was hard to read). What we learned (kube.io, Aave "Building Glass for the Web", Skia's
// SkDisplacementMapImageFilter): Skia samples the displacement map nearest-neighbour, so a map drawn at CSS
// pixels and stretched to a 3x screen shows every map pixel as a stair step. So:
//  - the map is drawn at device pixels (lensMap: devicePixelRatio, capped at 3) with a smooth rim falloff and
//    a light blur, and placed at CSS size by feImage, so no map pixel is ever larger than a screen pixel;
//  - one text-only copy of the whole control (lensCopyOf) is bent and the control's own text is hidden under
//    it while it bends, so a word is never drawn twice (the old copy sat over the real words);
//  - the bend follows the speed: the filter's scale rises with the motion and falls to 0 as it settles, so
//    nothing is bent at rest and the copy goes away (the control's own text, identical, takes over).
const LENS_DPR = () => Math.min(3, Math.max(1, Math.round((window.devicePixelRatio || 1) * 2) / 2));
const lensMapCache = new Map();
function lensMap(w, h, r, L) {
  const D = LENS_DPR(); w = Math.max(2, Math.round(w)); h = Math.max(2, Math.round(h)); r = Math.min(r, w / 2, h / 2);
  const key = [w, h, Math.round(r), L.band, L.amount, D].join(); if (lensMapCache.has(key)) return lensMapCache.get(key);
  const W = Math.round(w * D), H = Math.round(h * D), cv = document.createElement("canvas"); cv.width = W; cv.height = H;
  const cx = cv.getContext("2d", { willReadFrequently: true }), im = cx.createImageData(W, H), P = im.data; // (in memory, as in liquid.js lqBendMap)
  const hw = w / 2, hh = h / 2, gr = Math.min(r * 1.5, hw, hh), B = L.band, A = L.amount, S = 2 * (A + 1);
  for (let Y = 0; Y < H; Y++) for (let X = 0; X < W; X++) {
    const i = (Y * W + X) * 4; P[i] = P[i + 1] = P[i + 2] = 128; P[i + 3] = 255;
    const px = (X + .5) / D - hw, py = (Y + .5) / D - hh, dep = -lensSd(px, py, hw, hh, r); if (dep >= B || dep <= -1) continue;
    // a soft swell, not a step: 0 deep inside, strongest a little in from the rim, back to 0 at the rim itself, so
    // the bent words meet the unbent ones without a seam (a map that was strongest at the rim cut a hard, ragged edge)
    const u = 1 - Math.max(0, dep) / B, bell = Math.sin(Math.PI * Math.min(1, u * 1.08)) ** 2, d = bell * A, e = .5;
    const gx = lensSd(px + e, py, hw, hh, gr) - lensSd(px - e, py, hw, hh, gr), gy = lensSd(px, py + e, hw, hh, gr) - lensSd(px, py - e, hw, hh, gr), l = Math.hypot(gx, gy) || 1;
    P[i] = Math.round((.5 - gx / l * d / S) * 255); P[i + 1] = Math.round((.5 - gy / l * d / S) * 255);
  }
  cx.putImageData(im, 0, 0);
  const out = document.createElement("canvas"); out.width = W; out.height = H; const ox = out.getContext("2d", { willReadFrequently: true });
  ox.fillStyle = "rgb(128,128,128)"; ox.fillRect(0, 0, W, H); ox.filter = `blur(${(D * .6).toFixed(1)}px)`; ox.drawImage(cv, 0, 0);
  const m = { href: out.toDataURL(), S, w, h, W, ready: false }; lensMapCache.set(key, m); if (lensMapCache.size > 32) lensMapCache.delete(lensMapCache.keys().next().value);
  // the map is a picture the browser decodes in the background: a filter drawn with it before that draws nothing,
  // so the words under the glass swap to the bent copy only once it is ready (lensReady; changing tabs
  // sometimes flashed the tabs' icons and words away on the phone)
  const img = new Image(); img.src = m.href; (img.decode ? img.decode() : Promise.resolve()).then(() => { m.ready = true; }, () => { m.ready = true; });
  return m;
}
// The three passes of a bend split into colours (red, green and blue bent apart), joined back. Each carries a third
// of the words' alpha and they are added up, so where they lie on one another (all of it at rest) the words keep their
// own colour and alpha. A screen blend joined the alphas instead: grey words (alpha .76) came out .99, black, and
// flicked between grey and black as the bend came and went. Shared by the liquid glass (liquid.js),
// the glass wheel and the unlock doors (lensInstance).
function lensSplit(disp, only) {
  const add = (a, b, out) => `<feComposite in="${a}" in2="${b}" operator="arithmetic" k1="0" k2="1" k3="1" k4="0" result="${out}"/>`;
  return `${disp("dr")}${disp("dg")}${disp("db")}${only("dr", "1 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 .3333 0", "cr")}${only("dg", "0 0 0 0 0  0 1 0 0 0  0 0 0 0 0  0 0 0 .3333 0", "cg")}${only("db", "0 0 0 0 0  0 0 0 0 0  0 0 1 0 0  0 0 0 .3334 0", "cb")}${add("cr", "cg", "rg")}${add("rg", "cb", "rgb")}${only("rgb", "3 0 0 0 0  0 3 0 0 0  0 0 3 0 0  0 0 0 1 0", "lq")}`;
}
// one filter for one bending element: neutral everywhere (feFlood), the lens map where the glass is (feImage, moved
// by place()), the bend scaled by set(); remove() takes it away
let lensInstN = 0;
function lensInstance(el, map, w = el.offsetWidth, h = el.offsetHeight, o = {}) { // (w, h: its size when the caller knows it, so no layout is read)
  let defs = lensDefs();
  // (the filter's region is the element's size: one taken from an element with no size yet, hidden, falls back on its
  // parent's, so the bent copy is never cut to nothing)
  const id = "lensm" + (lensInstN++), W = (w || el.parentElement?.offsetWidth || 0) + 40, H = (h || el.parentElement?.offsetHeight || 0) + 40;
  // o.split: red and blue bent that much less and more than green (three passes, as the liquid glass), for the unlock
  // doors on Full glass (they looked only frosted); o.idle: no filter at all while there is no bend, so a
  // screen of doors waiting to part costs nothing
  const disp = lensDisp, only = lensOnly;
  const body = o.split ? lensSplit(disp, only) : disp("");
  defs.firstChild.insertAdjacentHTML("beforeend", `<filter id="${id}" x="-20" y="-20" width="${W}" height="${H}" filterUnits="userSpaceOnUse" primitiveUnits="userSpaceOnUse" color-interpolation-filters="sRGB"><feFlood flood-color="rgb(128,128,128)" result="n"/><feImage href="${map.href}" x="0" y="0" width="${map.w}" height="${map.h}" preserveAspectRatio="none" result="i"/><feComposite in="i" in2="n" operator="over" result="m"/>${body}</filter>`);
  const f = document.getElementById(id), img = f.querySelector("feImage"), ds = [...f.querySelectorAll("feDisplacementMap")], url = `url(#${id})`, sp = o.split || 0;
  let on = !o.idle; el.style.filter = on ? url : "";
  return { id, S: map.S, place(x, y) { img.setAttribute("x", x.toFixed(2)); img.setAttribute("y", y.toFixed(2)); },
    set(k) { const v = map.S * Math.max(0, k);
      if (o.idle && (v > .05) !== on) { on = v > .05; el.style.filter = on ? url : ""; }
      if (ds.length === 3) { ds[0].setAttribute("scale", (v * (1 - sp)).toFixed(2)); ds[1].setAttribute("scale", v.toFixed(2)); ds[2].setAttribute("scale", (v * (1 + sp)).toFixed(2)); }
      else ds[0].setAttribute("scale", v.toFixed(2)); },
    remove() { el.style.filter = ""; f.remove(); } };
}
// lenses that bend only in motion run from Light glass up (a phone that quietly dropped a level keeps them)
const LENS_MOTION = { band: 9, amount: 4.5 }; // the motion lens: a band of 9 px at the glass edge, words moved by at most 4.5 px (1.5 times the first, "more intense"; twice melted the words)
const LENS_WHEEL = { band: 9, amount: 8.5 }; // the wheel: the numbers pulled well into the pill's top and bottom edges ("increase text warping": 3, then 4.5, 7, 10% more, 7.7, and 10% more, 8.5); it bends only while turning, so a resting number stays readable
// ---- what the glass writes to the page is drawing, not content (liquid.js, lensCopyOf) ----
// The glass writes to the page every frame of a press: its bubble inside the part, the lens copies right after it,
// its classes, the look it takes off the part (lqUnpick) and the probes that read a plain look (also the glass wheel's and the unlock doors' lens copies, lensCopyOf). None of it changes
// what the page shows as content, so code that watches the page for changes (list.js: titles fitted again, cards
// counted as changed) must skip it, and code that reads a part's markup or siblings must read it without it.
// (Pressing the sub-options pill of Player controls background made the list fit its title again every frame
// (the title's markup held the glass), and the pill's place depended on it being its line's last child (the lens copy
// follows it): the pill jumped between three places under the finger and the tap was lost.
const GLASS_LOOK_PROPS = ["background-color", "background-image", "box-shadow", "border-color", "-webkit-backdrop-filter", "backdrop-filter"]; // (the look liquid.js takes off a part)
const GLASS_NODES = LENS_NODES; // ".lqbub, .lenscopy" (list-fit.js, which runs first)
const GLASS_CLASSES = new Set(["touchwait", "lensin", "lqhold", "lqhide", "lqsnap", "lensing", "lqbtn", "lqflat", "lqcopy"]);
const GLASS_ANY = GLASS_NODES + ", " + [...GLASS_CLASSES].map(c => "." + c).join(", ");
const glassStyled = new WeakSet(); // parts whose inline style the glass writes (liquid.js lqUnpick, the settled look)
const glassLookProp = k => GLASS_LOOK_PROPS.includes(k) || /^border-(top|right|bottom|left)-color$/.test(k);
const glassNode = n => !!n && (n._lqProbe || (n.nodeType === 1 && n.matches(GLASS_NODES)));
function glassStyleMap(css) { const d = document.createElement("i"); d.setAttribute("style", css || ""); const m = new Map();
  for (let i = 0; i < d.style.length; i++) { const k = d.style[i]; m.set(k, d.style.getPropertyValue(k) + "!" + d.style.getPropertyPriority(k)); } return m; }
// a mutation record of the glass alone (the record's target as it is now: a later change by other code is kept)
function glassOwns(r) {
  const t = r.target, el = t.nodeType === 1 ? t : t.parentElement;
  if (el && el.closest(GLASS_NODES)) return true;
  if (r.type === "childList") return [...r.addedNodes, ...r.removedNodes].every(glassNode);
  if (r.type !== "attributes") return false;
  if (r.attributeName === "class") {
    const a = new Set((r.oldValue || "").split(/\s+/).filter(Boolean)), b = new Set(t.classList);
    for (const c of a) if (!b.has(c) && !GLASS_CLASSES.has(c)) return false;
    for (const c of b) if (!a.has(c) && !GLASS_CLASSES.has(c)) return false;
    return true;
  }
  if (r.attributeName === "style" && glassStyled.has(t)) {
    const a = glassStyleMap(r.oldValue), b = glassStyleMap(t.getAttribute("style"));
    for (const k of new Set([...a.keys(), ...b.keys()])) if (a.get(k) !== b.get(k) && !glassLookProp(k)) return false;
    return true;
  }
  return false;
}
// an element's markup as it is without the glass (the bubble, lens copies, the glass's classes and the look it took
// off a part): the same during a press as before it
function glassPlain(el) {
  if (!el.querySelector(GLASS_ANY)) return el.innerHTML;
  const c = el.cloneNode(true), src = [...el.querySelectorAll("*")], dst = [...c.querySelectorAll("*")];
  src.forEach((o, i) => { const d = dst[i]; if (o._lqSaved != null) { if (o._lqSaved) d.setAttribute("style", o._lqSaved); else d.removeAttribute("style"); }
    if (d.classList.length) { GLASS_CLASSES.forEach(k => d.classList.remove(k)); if (!d.classList.length) d.removeAttribute("class"); } });
  c.querySelectorAll(GLASS_NODES).forEach(e => e.remove());
  return c.innerHTML;
}
const motionLensOK = () => theme === "glass" && +($("phone").dataset.gt || 0) >= 1;
// A text-only copy of a control laid exactly over it (its sibling, same classes, so every rule still matches), with
// every fill, border and shadow cleared: only words and icons. The control's own words are hidden (.lensing) while
// the copy bends them (the liquid glass press, liquid.js).
function lensCopyOf(box) {
  const c = box.cloneNode(true); c.removeAttribute("id"); c.querySelectorAll("[id]").forEach(e => e.removeAttribute("id"));
  c.querySelectorAll("glide-layer, .glayer").forEach(e => e.remove());
  c.classList.add("lenscopy"); c.classList.remove("gliding", "glanding"); c.setAttribute("aria-hidden", "true"); c.inert = true;
  box.after(c);
  // (all read, then all set: each read after a write laid the page out again, 5 times per copy in the first frame of a press)
  const b = box.getBoundingClientRect(), r = c.getBoundingClientRect(), w = box.offsetWidth, h = box.offsetHeight, k = b.width / (w || 1) || 1;
  const x = c.offsetLeft + (b.left - r.left) / k, y = c.offsetTop + (b.top - r.top) / k, sx = box.scrollLeft, sy = box.scrollTop;
  c.style.left = x + "px"; c.style.top = y + "px"; c.style.width = w + "px"; c.style.height = h + "px";
  if (sx) c.scrollLeft = sx; if (sy) c.scrollTop = sy; // a scrolled tab row: the copy shows the same part
  // the words' colours keep easing in the control (a tab's label turning dark as the white arrives); the copy takes
  // them from there every frame (liquid.js lqDraw), so it never shows a colour the control doesn't
  const own = el => [...el.childNodes].some(n => n.nodeType === 3 && n.textContent.trim());
  const src = [...box.querySelectorAll("*")].filter(e => !e.closest("glide-layer")), dst = [...c.querySelectorAll("*")];
  // (a tab's dark ink copies keep one colour, var(--tab-ink), in both: not read again every frame)
  c._tint = src.length === dst.length ? src.map((e, i) => [e, dst[i]]).filter(([e]) => own(e) && !e.classList.contains("inkc")) : [];
  if (own(box)) c._tint.push([box, c]);
  return c;
}
let lensOn = new Set(), lensRaf = 0, lensWaiting = null;
function lensClear(e) { e.style.backdropFilter = ""; e.style.webkitBackdropFilter = ""; e.style.removeProperty("--lens7"); }
function liquidSync(t, menuToo) {
  // A synchronous full deal before growth replaces either frame of a queued deal.
  // The Back swipe deals the menu alone and must not consume a pending screen update.
  if (!menuToo) { cancelAnimationFrame(lensRaf); lensRaf = 0; lensWaiting = null; }
  const ph = $("phone"), tier = theme === "glass" ? +(ph.dataset.gt || 0) : 0;
  if (!tier) { lensOn.forEach(lensClear); lensOn = new Set(); return; }
  const want = [], seen = new Set(), keep = new Set(), barAway = $("app").classList.contains("barhidden");
  // the top bar slid away while scrolling keeps its glass: taking it off and baking it again on every hide
  // and show was work in the middle of a swipe, and the bar came back without its glass for a moment
  // The menu and a screen changing places in the app (the menu behind a Back swipe, the frames that hand
  // over after Back, a card's screen growing out of the menu): the menu's glass stays as it is until that is
  // over. Under the swipe the menu stands to one side, so a thumb near that edge counted as off the screen,
  // lost its lens and got it back when the menu took over, as the tapped card began to grow: a lens put on
  // while the menu's layer changed cost the phone a frame of the toggle's words and thumb (the phone,
  // Nov 28). menuToo: the one deal before the swipe moves the menu (app-post.js morpheBackStart); it deals
  // the menu only and leaves the screen's glass as it is: with the menu's thumbs counted first, the screen's
  // last thumbs lost their lenses to LENS_CAP as its layer was made, and the chips of its bottom card were
  // drawn blank for a frame or two at the start of every Back swipe (the phone, same evening).
  const handing = !menuToo && document.documentElement.matches(".peekback, .peekreset, .cardgrow"), menu = $("picker");
  // Don't remove and rebuild lenses on the editor behind the menu or on the fading
  // old tab. The destination gets its normal deal as soon as it takes over.
  const outgoing = document.documentElement.matches(".inapp.menupage") ? ph.querySelector(".editor") : ph.querySelector("#list.swap-out");
  // Which parts wear a lens never depends on where they are scrolled or slid to (text and
  // controls flashed while scrolling the main menu, search results and other pages). It used to: parts were
  // dealt by whether they were in view, again 120 ms after every scroll and with each bar hide or show, and on
  // the phone a lens put on or taken off drops that part's words and thumb for a frame, right where you
  // look. Out of view a lens costs nothing (it is not drawn), so the deal now changes only when the parts
  // themselves do (redraws, choices, dialogs, the menu and the design opening or closing).
  // reads first, then writes (one layout)
  for (let i = LENS_ROLES.length - 1; i >= 0; i--) { // later roles win
    const R = LENS_ROLES[i]; if (tier < R.tier || !lensOK) continue; // backdrop lenses only where they draw
    let n = 0;
    ph.querySelectorAll(R.sel).forEach(e => {
      if (seen.has(e) || (R.cap && n >= LENS_CAP)) return; seen.add(e);
      // (the bar's parts keep their glass while the bar slides away and back: dealt as it came back, still
      // faded, they lost it and got it again 420 ms later, a flash of the bar's icons after each scroll up)
      if (lensOn.has(e) && e.closest(".appbar") && (barAway || e.checkVisibility && !e.checkVisibility({ checkOpacity: true, opacityProperty: true }))) { keep.add(e); return; }
      if (menuToo ? !menu.contains(e) : (handing && menu.contains(e)) || outgoing?.contains(e)) { if (lensOn.has(e)) keep.add(e); return; }
      const b = e.getBoundingClientRect(); if (b.width < 4 || b.height < 4) return;
      if (e.checkVisibility && !e.checkVisibility({ checkOpacity: true, checkVisibilityCSS: true, opacityProperty: true, visibilityProperty: true })) return; // a closed menu or dialog
      n++;
      const m = R.of ? e.querySelector(R.of) : e; if (!m) return;
      let r = lensR.get(m); if (r === undefined) { r = parseFloat(getComputedStyle(m).borderTopLeftRadius) || 0; lensR.set(m, r); }
      want.push([e, m.offsetWidth || b.width, m.offsetHeight || b.height, r, LENS[R.L + (tier === 2 && LENS[R.L + "Full"] ? "Full" : "")], R.prop]);
    });
  }
  const next = new Set(keep); lensDealt.clear();
  want.forEach(([e, w, h, r, L, prop]) => { const v = `url(#${lensFilter(w, h, r, L)})`; if (prop) { if (e.style.getPropertyValue(prop) !== v) e.style.setProperty(prop, v); } else if (e.style.backdropFilter !== v) { glassStyled.add(e); e.style.backdropFilter = v; e.style.webkitBackdropFilter = v; } next.add(e); });
  lensOn.difference(next).forEach(e => lensClear(e)); lensOn = next;
}
// Never while a screen grows out of its card (card opens hitch, most of all App on its Snackbar tab):
// the class changes of the open asked for a deal that then ran in the middle of the growth, 20 to 60 ms of
// layout reads and lens maps on the main thread (headless, CPU / 4). The growth deals the new screen once
// before it plays (app-post.js cardGrow); anything asked meanwhile waits for its end.
function liquidSoon() {
  if (lensRaf || lensWaiting || theme !== "glass") return;
  const g = document.querySelector(".editor")?._grow;
  if (g && g.playState !== "finished") {
    lensWaiting = g;
    const go = () => { if (lensWaiting === g) { lensWaiting = null; liquidSoon(); } };
    g.finished.then(go, go); return;
  }
  lensRaf = requestAnimationFrame(() => {
    lensRaf = requestAnimationFrame(t => {
      lensRaf = 0;
      if (document.querySelector(".editor")?._grow) liquidSoon(); else liquidSync(t);
    });
  });
}
// what can change which glass is on screen asks for one sync on the next frames: choices and redraws in the
// list and the tabs, the top bar, and dialogs, the menu and the snackbar opening. The live preview is left
// out on purpose: its animations change the page many times a second and never hold glass.
{
  const mo = new MutationObserver(l => { if (!l.every(glassOwns)) liquidSoon(); }), A = ["aria-pressed", "aria-selected", "aria-checked", "data-at"];
  ["list", "tabs", "pickGrid"].forEach(id => { const e = $(id); if (e) mo.observe(e, { childList: true, subtree: true, attributes: true, attributeFilter: A }); });
  const bar = document.querySelector(".appbar"); if (bar) mo.observe(bar, { childList: true, subtree: true, attributes: true, attributeFilter: A });
  // again once it has faded in or out; only for a class that really changed (the top bar's code wrote the
  // same classes on #app at every frame of a scroll in search, and each write dealt the glass again)
  let settle;
  const mc = new MutationObserver(l => {
    if (!l.some(m => m.oldValue !== m.target.getAttribute("class"))) return;
    liquidSoon(); clearTimeout(settle); settle = setTimeout(liquidSoon, 420);
  });
  ["dlg", "picker", "snack", "app"].forEach(id => { const e = $(id); if (e) mc.observe(e, { attributes: true, attributeFilter: ["class"], attributeOldValue: true }); });
  mo.observe($("phone"), { attributes: true, attributeFilter: ["data-gt", "class"] });
  addEventListener("resize", liquidSoon);
}
// Frame watch (rebuilt Nov 23 evening, after a Snapdragon 8 Gen 5 was told it was too slow): 90 frames
// while the list or the menu scrolls, or a menu or dialog opens, leaving out the first frames (the first
// paint of a new layer is always slow) and gaps from a hidden page. A window is slow when its median frame
// takes over 22 ms (most frames under 45 fps), whatever the display's rate: a device held at a steady 30 fps
// is slow, though it never shows a fast frame to compare with (it used to pass that way).
// The verdict takes the last GLASS_WINDOWS windows at the current level, kept across visits, so one busy
// moment never decides it: when GLASS_SLOW_OF of them were slow the level drops one step, quietly and for
// good (until the System WebView changes). Only Flat still being slow, on a device that isn't high-end, shows
// the warning (glass itself costs nothing in Flat, but the device can't keep up with this look).
// Dec 3 (no complaints from low-end phones, no weak glass on flagships, whatever the WebView):
//  - a window the phone ran in battery saver, or hot (Android's thermal status severe or worse), says nothing about
//    the glass and is not counted (MorpheApp.power(), when the app has it);
//  - a level that is far too slow from the start (its first GLASS_FAST_OF windows all under 30 fps, GLASS_CRAWL ms)
//    drops at once instead of lagging through eight windows;
//  - a flagship (glassclass.js: a known fast GPU) keeps its windows for the visit only and drops for that visit only
//    (GLASS_FLAG_OF of its last GLASS_FLAG_WIN windows slow): Full glass is back on its next visit;
//  - an unknown GPU that ran Light glass smoothly (GLASS_WINDOWS windows in a row at 60 fps or better) starts at Full
//    next time (GLASS_UP_KEY), and the usual watch takes it back down for good if Full is too much.
const GLASS_WINDOWS = 8, GLASS_SLOW_OF = 6, GLASS_SLOW_MS = 22, GLASS_CRAWL = 33, GLASS_FAST_OF = 2, GLASS_FLAG_WIN = 4, GLASS_FLAG_OF = 3, GLASS_SMOOTH_MS = 17.5;
let glassWatch = null, glassVisit = { tier: null, r: [] };
// battery saver or a hot phone, when the app can say (an older app can't: every window counts, as before)
function glassBusyPhone() {
  try { if (!window.MorpheApp || typeof MorpheApp.power !== "function") return false; const p = JSON.parse(MorpheApp.power() || "{}"); return !!p.save || (p.thermal || 0) >= 3; } catch { return false; }
}
function glassSample(ev) {
  if (ev && ev.type === "scroll") { if (ev.target !== $("scroller") && ev.target !== $("picker")) return; } // the preview's own motion isn't a scroll of the list
  else setTimeout(liquidSoon, 40); // a menu or dialog opening: its glass gets its lens once it shows (a scroll never deals the
  // glass again: liquidSync's choice does not depend on where things are scrolled)
  if (theme !== "glass" || glassWatch || trial || typeof glassForced === "number" || document.hidden) return; // (trial: rehearse.js, its slow first frames say nothing about the device)
  const dts = []; let last = 0, skip = 8;
  glassWatch = requestAnimationFrame(function f(t) {
    if (document.hidden || trial) { glassWatch = null; return; }
    if (last && --skip < 0) { const dt = t - last; if (dt < 200) dts.push(dt); }
    last = t;
    if (dts.length < 90) { glassWatch = requestAnimationFrame(f); return; }
    glassWatch = null; if (!glassBusyPhone()) glassJudge(dts);
  });
}
function glassJudge(dts) {
  if (theme !== "glass") return; // (frames counted after the design was switched away are not glass's, and were held against it)
  dts.sort((a, b) => a - b);
  const med = dts[dts.length >> 1], isSlow = med > GLASS_SLOW_MS ? 1 : 0, gc = glassDevice();
  let slow;
  if (gc.flagship) {
    // a flagship: this visit's windows only, nothing kept
    if (glassVisit.tier !== glassTier) glassVisit = { tier: glassTier, r: [] };
    glassVisit.r = [...glassVisit.r, isSlow].slice(-GLASS_FLAG_WIN);
    slow = glassVisit.r.length >= GLASS_FLAG_WIN && glassVisit.r.reduce((a, b) => a + b, 0) >= GLASS_FLAG_OF;
  } else {
    let w = { tier: glassTier, r: [], c: [] }; try { const o = JSON.parse(localStorage.getItem(GLASS_WIN_KEY) || "null"); if (o && o.tier === glassTier && Array.isArray(o.r)) w = { c: [], ...o }; } catch { /* storage unavailable */ }
    w.r = [...w.r, isSlow].slice(-GLASS_WINDOWS);
    // (c: whether each of the first GLASS_FAST_OF windows at this level crawled)
    if (w.c.length < GLASS_FAST_OF) w.c = [...w.c, med > GLASS_CRAWL ? 1 : 0];
    slow = w.r.length >= GLASS_WINDOWS && w.r.reduce((a, b) => a + b, 0) >= GLASS_SLOW_OF || w.c.length >= GLASS_FAST_OF && w.c.every(Boolean);
    // an unknown GPU at Light that never fell behind: Full from the next visit
    if (!slow && gc.cls === "" && glassTier === 1 && glassCap >= 2) {
      w.s = !isSlow && med <= GLASS_SMOOTH_MS ? (w.s || 0) + 1 : 0;
      if (w.s >= GLASS_WINDOWS) try { localStorage.setItem(GLASS_UP_KEY, JSON.stringify({ wv: webViewMajor(), t: Date.now() })); } catch { /* storage unavailable */ }
    }
    try { localStorage.setItem(GLASS_WIN_KEY, JSON.stringify(slow ? { tier: glassTier - 1, r: [], c: [] } : w)); } catch { /* storage unavailable */ }
  }
  if (!slow || theme !== "glass") return;
  if (glassTier > 0) {
    glassTier--; glassCap = glassTier;
    // (a flagship's drop is for this visit only; anything else is kept, and a level once promoted and then too slow
    // is not promoted again)
    if (!gc.flagship) try { localStorage.setItem(GLASS_CAP_KEY, JSON.stringify({ cap: glassCap, wv: webViewMajor(), t: Date.now() })); localStorage.removeItem(GLASS_UP_KEY); } catch { /* storage unavailable */ }
    $("phone").dataset.gt = glassTier;
    if (typeof renderBar === "function" && $("picker").classList.contains("open")) renderBar();
  } else if (!glassHighEnd()) glassSlowWarn();
}
document.addEventListener("scroll", glassSample, { capture: true, passive: true });
function setGlassForce(v) {
  glassForced = v === "" || v === null ? null : v === "x" || v === "w" ? v : +v; glassTier = null;
  if (glassForced === "x" && theme === "glass") theme = "m3"; // pretending glass can't run here: it can't stay on
  try { if (glassForced === null) localStorage.removeItem(LS + "-glassforce"); else localStorage.setItem(LS + "-glassforce", String(glassForced)); } catch { /* storage unavailable */ }
  applyTheme(); renderBar();
}
// Morphe's theme patch (Pure black / AMOLED, Material You, Catppuccin, custom) changes YouTube's background,
// and Morphe's own settings take the same colour (ThemeColorPatch hands it to Morphe), so the preview and
// the editor follow it in every design: Original takes it as YouTube does (page, sheets and
// raised surfaces), Glass as the ground under its glows, Morphe under its Manager-style cards.
// Every design also follows whether YouTube is light or dark right now ("All designs follow
// YouTube"; his YouTube was light and the editor dark): the light theme takes the Light theme colour
// setting and each design's light version (.phone.lite, base.css / theme-youtube.css / glass.css).
// Light or dark: in the app, YouTube's own answer (WebEditorDialog state().ytDark, app-pre.js ext.ytDark);
// on the web and in the App view, the preview's "YouTube theme" choice (Device = this computer's scheme, as
// YouTube's own "Use device theme"), shared by both pages through localStorage.
const YT_THEME_KEY = LS + "-yttheme";
const ytThemePick = () => { try { const v = localStorage.getItem(YT_THEME_KEY); return v === "dark" || v === "light" ? v : "device"; } catch { return "device"; } };
function ytDark() {
  if (typeof ext.ytDark === "boolean") return ext.ytDark;
  const v = ytThemePick();
  return v === "device" ? !(window.matchMedia && matchMedia("(prefers-color-scheme: light)").matches) : v === "dark";
}
function setYtTheme(v) {
  try { if (v === "dark" || v === "light") localStorage.setItem(YT_THEME_KEY, v); else localStorage.removeItem(YT_THEME_KEY); } catch { /* storage unavailable */ }
  ytThemeChanged();
}
function ytThemeChanged() { if (typeof ext.ytDark === "boolean") return; applyAppColors(); renderAgain(); }
// the preview pictures that draw YouTube's own light or dark (App look) are drawn again
function renderAgain() { try { window.commit && window.commit(); } catch { /* not booted yet */ } }
if (window.matchMedia) { try { matchMedia("(prefers-color-scheme: light)").addEventListener("change", () => { if (ytThemePick() === "device") ytThemeChanged(); }); } catch { /* old engine */ } }
window.addEventListener("storage", e => { if (e.key === YT_THEME_KEY) ytThemeChanged(); });
function appBg() { return themeColor(ytDark(), k => state[k]); }
function lift(hex, amt) { const n = parseInt(hex.slice(1), 16); const c = [n >> 16, (n >> 8) & 255, n & 255].map(v => Math.min(255, Math.round(v + (255 - v) * amt))); return "#" + c.map(v => v.toString(16).padStart(2, "0")).join(""); }
// the other way: towards black (raised surfaces of a light theme are a shade darker than its page)
function sink(hex, amt) { const n = parseInt(hex.slice(1), 16); const c = [n >> 16, (n >> 8) & 255, n & 255].map(v => Math.max(0, Math.round(v * (1 - amt)))); return "#" + c.map(v => v.toString(16).padStart(2, "0")).join(""); }
function mixHex(a, b, t) { const p = h => { const n = parseInt(h.slice(1), 16); return [n >> 16, (n >> 8) & 255, n & 255]; }, x = p(a), y = p(b); return "#" + x.map((v, i) => Math.round(v + (y[i] - v) * t).toString(16).padStart(2, "0")).join(""); }
const GLASS_LITE_SINK = .14; // see applyAppColors
const APP_VARS = ["--m-c", "--m-c-high", "--m-c-highest", "--m-primary", "--m-on-primary", "--m-primary-c", "--m-on-primary-c", "--m-card-edge"];
// The accent: a Material You theme colours the editor's accent (links, selection, the screen titles) from the
// phone's palette as YouTube does (primary tone 80 dark, 40 light); any other theme keeps the design's own.
function youAccent(dark, get) {
  const t = String(get(dark ? "morphe_theme_color_dark" : "morphe_theme_color_light") || "");
  if (!/^MATERIAL_YOU_/.test(t)) return null;
  const h = youHue();
  return dark ? { p: lchHex(80, 36, h), on: lchHex(20, 30, h), c: lchHex(30, 36, h), onc: lchHex(90, 16, h) }
    : { p: lchHex(40, 48, h), on: "#ffffff", c: lchHex(90, 20, h), onc: lchHex(10, 30, h) };
}
// The page's own colour is written in a rule that names the few boxes that paint it. Set on the phone, every part of the
// page took it over and was styled again (Feed 2,400 parts, a quarter of the time of Original / Morphe).
let pageRule = null;
function pageRules() {
  if (!pageRule) {
    const s = document.head.appendChild(document.createElement("style"));
    s.textContent = ".phone, .status, .appbar, .picker, .editor, .scroller, .stick {} .stick, .swc, .tut {}"; pageRule = [...s.sheet.cssRules];
  }
  return pageRule;
}
function applyAppColors() {
  const ph = $("phone"), dark = ytDark(), bg = appBg(), get = k => state[k];
  ph.classList.toggle("lite", !dark);
  document.documentElement.classList.toggle("ytlite", !dark);
  const put = (el, v, c) => { if (el.style.getPropertyValue(v) !== c) el.style.setProperty(v, c); };
  const [own, down] = pageRules();
  // Glass light: the ground a step darker than YouTube's page colour (same hue), so the white cards stand out from the
  // list behind them ("better contrast specifically between setting pills, aka background of
  // the settings list. only in the glass design"); YouTube's white page under white cards had none
  put(own, "--page", theme === "glass" && !dark ? sink(bg, GLASS_LITE_SINK) : bg); put(down, "--m-bg", bg);
  if (INAPP) put(document.documentElement, "--app-bg", bg); // the page behind the phone (app.css)
  // the YouTube pictures in the preview are drawn in YouTube's dark theme, with its dark colour, as before
  put(down, "--yt-bg", themeColor(true));
  // the app's window behind the page (seen while it comes in and goes) takes the same colour
  if (INAPP) { try { window.MorpheApp && MorpheApp.backdrop && MorpheApp.backdrop(bg); } catch { /* older app */ } }
  // (only what differs is written: cleared and set again, the same colours restyled the whole page at every tap)
  const want = appVars(dark, bg, get);
  APP_VARS.forEach(v => { if (want[v] !== undefined) put(ph, v, want[v]); else if (ph.style.getPropertyValue(v)) ph.style.removeProperty(v); });
}
// the app colours (APP_VARS) for a page colour; one left out falls back to the design's own
function appVars(dark, bg, get) {
  const want = {}, set = (v, c) => { want[v] = c; };
  const acc = youAccent(dark, get);
  if (acc) { set("--m-primary", acc.p); set("--m-on-primary", acc.on); set("--m-primary-c", acc.c); set("--m-on-primary-c", acc.onc); }
  if (theme === "glass") return want;
  const tint = acc ? acc.p : dark ? "#a4c9ff" : "#0061a4"; // (Manager's primary, base.css; no style read here)
  if (theme === "m3") {
    // Morphe Manager's cards: the surface with a little of the accent in it (Manager's cardFill), and its edge
    set("--m-c", dark ? mixHex(lift(bg, .1), tint, .07) : mixHex(sink(bg, .03), tint, .06));
    set("--m-c-high", dark ? mixHex(lift(bg, .14), tint, .07) : mixHex(sink(bg, .07), tint, .07));
    set("--m-c-highest", dark ? mixHex(lift(bg, .19), tint, .07) : mixHex(sink(bg, .11), tint, .08));
    set("--m-card-edge", dark ? mixHex(lift(bg, .32), tint, .08) : mixHex(sink(bg, .2), tint, .08));
    return want;
  }
  if (dark) {
    const [c, hi, top] = theme === "yt" ? [0, .13, .22] : [.016, .055, .1];
    set("--m-c", lift(bg, c)); set("--m-c-high", lift(bg, hi)); set("--m-c-highest", lift(bg, top));
  } else {
    // YouTube's light theme: the page white, chips and sheets #f2f2f2, raised parts #e5e5e5
    set("--m-c", bg); set("--m-c-high", sink(bg, .05)); set("--m-c-highest", sink(bg, .1));
  }
  return want;
}
// Portrait tablet: the preview sits on top and the settings fill two columns below it, on every tab.
// (This used to be limited to tabs with a 16:9 player, so Playback, Player menu, Home and the others
// fell back to one narrow column beside the preview. Every preview is at most ~420px tall, so all fit.)
function applyLayout() {
  const ed = document.querySelector(".editor"); if (!ed) return;
  const st = ed.clientWidth >= 600 && ed.clientHeight >= ed.clientWidth * 0.95;
  $("content").classList.toggle("stacked", st);
  // column widths change with the layout, so the pills are fitted again; that is how the cards are drawn at this
  // width, not a change to them (counted as one, every card was drawn again at the next tap: the list
  // flashed when a Swipe gesture was changed)
  // (only when they did: every tab switch fitted the pills it had just drawn a second time)
  const sig = [st, ed.clientWidth, theme, design, mode].join(); if (sig === fitSig) return; fitSig = sig;
  listQuiet(fitOpts);
}
let fitSig = "";
window.addEventListener("resize", applyLayout);

// ------------------------------------------------------------------ devices and UI scale
const DEVICES = [
  { id: "phone", label: "Phone", w: 400, h: 820 },
  { id: "land", label: "Phone landscape", w: 860, h: 420 },
  { id: "tablet", label: "Tablet", w: 820, h: 1100 },
  { id: "desktop", label: "Desktop", w: 1180, h: 760, desktop: true },
];
let device_ = "phone", uiScale = 100;
function setDevice_(v) { return (device_ = v); } // set from another file
function applyDevice() {
  const d = DEVICES.find(x => x.id === device_);
  const ph = $("phone");
  ph.style.width = d.w + "px"; ph.style.height = d.h + "px"; ph.classList.toggle("desktop", !!d.desktop);
  $("app").style.zoom = uiScale / 100;
  const avail = Math.min(window.innerWidth - 40, d.w), availH = window.innerHeight - 40;
  const s = Math.min(1, avail / d.w, Math.max(.45, availH / d.h));
  ph.style.transform = s < 1 ? `scale(${s})` : "";
  $("devwrap").style.width = d.w * s + "px"; $("devwrap").style.height = d.h * s + "px";
  applyLayout(); tabletCheck(); if (barStays()) $("app").classList.remove("barhidden");
  $("devBtns").innerHTML = DEVICES.map(x => `<button class="btn" data-dev="${x.id}" aria-pressed="${x.id === device_}">${x.label}</button>`).join("");
}
$("devBtns").addEventListener("click", e => { const b = e.target.closest("[data-dev]"); if (!b) return; device_ = b.dataset.dev; applyDevice(); store.save(); });
{ const gs = $("glideStyle"); if (gs) { gs.innerHTML = GLIDE_STYLES.map(([v, t]) => `<option value="${v}">${t}</option>`).join(""); gs.value = glideStyle; gs.addEventListener("change", e => setGlideStyle(e.target.value)); } }
{ const yt = $("ytTheme"); if (yt) { yt.value = ytThemePick(); yt.addEventListener("change", e => setYtTheme(e.target.value)); } }
{ const gf = $("glassForce"); if (gf) { gf.value = glassForced === null ? "" : String(glassForced); gf.addEventListener("change", e => setGlassForce(e.target.value)); } }
$("uiScale").addEventListener("input", e => { uiScale = Number(e.target.value); $("uiScaleOut").textContent = uiScale + "%"; applyDevice(); });
window.addEventListener("resize", () => { if (window.innerWidth > 860) applyDevice(); else { $("phone").style.transform = ""; $("devwrap").style.width = ""; $("devwrap").style.height = ""; $("phone").style.width = ""; $("phone").style.height = ""; } });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { theme, setTheme, UI_DESIGNS, applyTheme, glassTier, glassForced, GLASS_TIER_NAMES, uiOff, uiNo, uiPick,
  glassLowEnd, layoutPos, lensDefs, lensDisp, lensOnly, lensMap, lensSplit, lensInstance, LENS_MOTION, LENS_WHEEL,
  GLASS_LOOK_PROPS, glassStyled, glassOwns, glassPlain, motionLensOK, lensCopyOf, liquidSync, liquidSoon, glassSample,
  ytDark, applyAppColors, applyLayout, DEVICES, device_, uiScale, setDevice_, applyDevice };
expose({ theme: () => theme, setTheme: () => setTheme, UI_DESIGNS: () => UI_DESIGNS, applyTheme: () => applyTheme,
  glassTier: () => glassTier, glassCap: () => glassCap, glassForced: () => glassForced,
  GLASS_CAP_KEY: () => GLASS_CAP_KEY, GLASS_WIN_KEY: () => GLASS_WIN_KEY, GLASS_UP_KEY: () => GLASS_UP_KEY,
  webViewMajor: () => webViewMajor, glassGC: () => glassGC, glassDevice: () => glassDevice,
  glassHighEnd: () => glassHighEnd, glassTierDetect: () => glassTierDetect, glassTierApply: () => glassTierApply,
  GLASS_TIER_NAMES: () => GLASS_TIER_NAMES, GLASS_MIN_ANDROID: () => GLASS_MIN_ANDROID,
  glassUnsupported: () => glassUnsupported, uiOff: () => uiOff, uiNo: () => uiNo, uiPick: () => uiPick,
  GLASS_SLOW_MSG: () => GLASS_SLOW_MSG, glassLowEnd: () => glassLowEnd, glassSlowWarn: () => glassSlowWarn,
  layoutPos: () => layoutPos, artW: () => artW, artH: () => artH, artKb: () => artKb,
  glassArtPlace: () => glassArtPlace, GLASS_K: () => GLASS_K, LENS: () => LENS, LENS_ROLES: () => LENS_ROLES,
  LENS_CAP: () => LENS_CAP, lensOK: () => lensOK, lensMaps: () => lensMaps, LENS_KEEP: () => LENS_KEEP,
  lensN: () => lensN, lensR: () => lensR, lensCv: () => lensCv, lensSd: () => lensSd, lensDefs: () => lensDefs,
  lensDisp: () => lensDisp, lensOnly: () => lensOnly, lensDealt: () => lensDealt, lensFilter: () => lensFilter,
  LENS_DPR: () => LENS_DPR, lensMapCache: () => lensMapCache, lensMap: () => lensMap, lensSplit: () => lensSplit,
  lensInstN: () => lensInstN, lensInstance: () => lensInstance, LENS_MOTION: () => LENS_MOTION,
  LENS_WHEEL: () => LENS_WHEEL, GLASS_LOOK_PROPS: () => GLASS_LOOK_PROPS, GLASS_NODES: () => GLASS_NODES,
  GLASS_CLASSES: () => GLASS_CLASSES, GLASS_ANY: () => GLASS_ANY, glassStyled: () => glassStyled,
  glassLookProp: () => glassLookProp, glassNode: () => glassNode, glassStyleMap: () => glassStyleMap,
  glassOwns: () => glassOwns, glassPlain: () => glassPlain, motionLensOK: () => motionLensOK,
  lensCopyOf: () => lensCopyOf, lensOn: () => lensOn, lensRaf: () => lensRaf, lensWaiting: () => lensWaiting,
  lensClear: () => lensClear, liquidSync: () => liquidSync, liquidSoon: () => liquidSoon,
  GLASS_WINDOWS: () => GLASS_WINDOWS, GLASS_SLOW_OF: () => GLASS_SLOW_OF, GLASS_SLOW_MS: () => GLASS_SLOW_MS,
  GLASS_CRAWL: () => GLASS_CRAWL, GLASS_FAST_OF: () => GLASS_FAST_OF, GLASS_FLAG_WIN: () => GLASS_FLAG_WIN,
  GLASS_FLAG_OF: () => GLASS_FLAG_OF, GLASS_SMOOTH_MS: () => GLASS_SMOOTH_MS, glassWatch: () => glassWatch,
  glassVisit: () => glassVisit, glassBusyPhone: () => glassBusyPhone, glassSample: () => glassSample,
  glassJudge: () => glassJudge, setGlassForce: () => setGlassForce, YT_THEME_KEY: () => YT_THEME_KEY,
  ytThemePick: () => ytThemePick, ytDark: () => ytDark, setYtTheme: () => setYtTheme,
  ytThemeChanged: () => ytThemeChanged, renderAgain: () => renderAgain, appBg: () => appBg, lift: () => lift,
  sink: () => sink, mixHex: () => mixHex, GLASS_LITE_SINK: () => GLASS_LITE_SINK, APP_VARS: () => APP_VARS,
  youAccent: () => youAccent, pageRule: () => pageRule, pageRules: () => pageRules,
  applyAppColors: () => applyAppColors, appVars: () => appVars, applyLayout: () => applyLayout, fitSig: () => fitSig,
  DEVICES: () => DEVICES, device_: () => device_, uiScale: () => uiScale, setDevice_: () => setDevice_,
  applyDevice: () => applyDevice },
  { theme: v => (theme = v), setTheme: v => (setTheme = v), applyTheme: v => (applyTheme = v),
  glassTier: v => (glassTier = v), glassCap: v => (glassCap = v), glassForced: v => (glassForced = v),
  glassGC: v => (glassGC = v), glassDevice: v => (glassDevice = v), glassHighEnd: v => (glassHighEnd = v),
  glassTierDetect: v => (glassTierDetect = v), glassTierApply: v => (glassTierApply = v),
  glassUnsupported: v => (glassUnsupported = v), uiNo: v => (uiNo = v), uiPick: v => (uiPick = v),
  glassLowEnd: v => (glassLowEnd = v), glassSlowWarn: v => (glassSlowWarn = v), layoutPos: v => (layoutPos = v),
  artW: v => (artW = v), artH: v => (artH = v), artKb: v => (artKb = v), glassArtPlace: v => (glassArtPlace = v),
  lensN: v => (lensN = v), lensR: v => (lensR = v), lensSd: v => (lensSd = v), lensDefs: v => (lensDefs = v),
  lensFilter: v => (lensFilter = v), lensMap: v => (lensMap = v), lensSplit: v => (lensSplit = v),
  lensInstN: v => (lensInstN = v), lensInstance: v => (lensInstance = v), glassStyleMap: v => (glassStyleMap = v),
  glassOwns: v => (glassOwns = v), glassPlain: v => (glassPlain = v), lensCopyOf: v => (lensCopyOf = v),
  lensOn: v => (lensOn = v), lensRaf: v => (lensRaf = v), lensWaiting: v => (lensWaiting = v),
  lensClear: v => (lensClear = v), liquidSync: v => (liquidSync = v), liquidSoon: v => (liquidSoon = v),
  glassWatch: v => (glassWatch = v), glassVisit: v => (glassVisit = v), glassBusyPhone: v => (glassBusyPhone = v),
  glassSample: v => (glassSample = v), glassJudge: v => (glassJudge = v), setGlassForce: v => (setGlassForce = v),
  ytDark: v => (ytDark = v), setYtTheme: v => (setYtTheme = v), ytThemeChanged: v => (ytThemeChanged = v),
  renderAgain: v => (renderAgain = v), appBg: v => (appBg = v), lift: v => (lift = v), sink: v => (sink = v),
  mixHex: v => (mixHex = v), youAccent: v => (youAccent = v), pageRule: v => (pageRule = v),
  pageRules: v => (pageRules = v), applyAppColors: v => (applyAppColors = v), appVars: v => (appVars = v),
  applyLayout: v => (applyLayout = v), fitSig: v => (fitSig = v), device_: v => (device_ = v),
  uiScale: v => (uiScale = v), setDevice_: v => (setDevice_ = v), applyDevice: v => (applyDevice = v) });
