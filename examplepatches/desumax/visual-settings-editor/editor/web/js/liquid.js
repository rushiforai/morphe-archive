"use strict";
// ---------- Liquid glass press (Glass design) ----------
// the Glass design's choices answer a press like HushFeed's "Liquid glass when held"
// (github.com/SysAdminDoc/HushFeed: GlassLens.java TAB_SHADER, SeeThroughBottomBar.java LIQUID_*, GlassEdgeLight.java),
// tried in a demo first and then made the only glass motion of these controls (it replaces the goo glide and the
// motion lens there, layout.js lensMap/lensInstance, which now serve only the wheel and the unlock doors).
// A press swells a glass pill over the picked part (SWELL, PRESS_MS) and it moves on to the finger from where it was
// (a spring, lqSpring); the words under it
// grow toward its middle (TAB_SWELL) and bend toward its rim with red and blue apart (a displacement map, three
// passes); its rim is lit from the top left (GlassEdgeLight) and splits red and blue as strongly as the press; its
// fill clears 40% (CLEAR; the tabs' white pill 78% and its lit rim at 60%, TAB_CLEAR and TAB_RIM: it reads
// clearer and less frosted while it moves). Let go (or a plain tap once the glass has reached the tapped part, ARRIVE_HOLD later),
// the part under the glass's middle is picked, and the glass shrinks back on a wobbling spring (RELEASE_MS,
// from·e^-4t·cos 2.5πt) into the part's own place and look, then hands over in one frame (at rest it is drawn
// exactly as the part). Held, it can be slid along the control.
// Controls: the two-way toggles (.lt7), the tabs, option pills, Original / Morphe, the menu's Settings design
// selector (.seg3), the top bar buttons and the dropdown pills (.selbtn; a press only: their own action runs at once).
// Device levels (glass.css data-gt, layout.js glassTierApply, lowered for good by glassJudge's frame watch): Full
// glass bends the words in three passes, red, green and blue apart; Light glass bends them in one pass (no colour
// split); Flat glass keeps only what the compositor moves (the swell, the slide, the wobble, the lit rim): no copy
// of the words, no filter, no split rim. Reduced motion: no glass motion at all (as every glide).
// Bend maps (lqBendMap, lqCapMaps) are pictures drawn once per size and decoded while the screen is idle (liquidWarm),
// so a press only moves them; the words swap to the bent copy only once its pictures are decoded.
import "./layout.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { isMove } from "./motion.js";
import { LS } from "./core.js";
import { GLIDE_REDUCED, TOGGLE_PACE } from "./list-glide.js";
import { theme, lensDefs, lensDisp, lensOnly, lensSplit, GLASS_LOOK_PROPS, glassStyled, glassOwns, lensCopyOf,
  liquidSoon, glassSample } from "./layout.js";

// (the tabs' pill swells 15 % less than the other parts' glass)
const SWELL = .3, BTN_SWELL = .22, TAB_PILL_SWELL = SWELL * .85, BTN_BEND = 1.5, TAB_SWELL = .15, PRESS_MS = 150, RELEASE_MS = 480, WARP_PX = 6, SPREAD_PX = 2.16,
  WARP_Y = .6, RIM_BAND = 30, WORD_GAP = 6, CLEAR = .4, TAB_CLEAR = .78, TAB_RIM = .6, SLIDE_W = 34, ARRIVE_HOLD = 40, STEP_MAX = 25, GROW_PX = 7.5, ABERR = .9, EDGE_ZONE = 44, EDGE_SPEED = 520, EDGE_HOLD = 200, BTN_DRAG = .22;
const LIQUID_CTL = ".lt7, .tabs7, .ctl.optgrid, .appbar .seg, .seg3, .appbar .iconbtn, #secPill, .selbtn, .kidbtn:not(.kidin)";
const LOOK_PROPS = GLASS_LOOK_PROPS;
// the device level the glass runs at: 2 Full, 1 Light, 0 Flat; -1 no liquid glass (another design, reduced motion)
const liquidTier = () => theme === "glass" && !GLIDE_REDUCED.matches ? +($("phone").dataset.gt || 0) : -1;
// the bend maps are made ahead of time unless the preview's page turns that off (to measure the difference)
const liquidWarmOn = () => { try { return localStorage.getItem(LS + "-liquidwarm") !== "0"; } catch { return true; } };
const LR = () => Math.min(3, (window.devicePixelRatio || 1) * 1.5); // map pixels per CSS px (Skia samples it nearest)
const lsdf = (px, py, hx, hy, r) => { const qx = Math.abs(px) - (hx - r), qy = Math.abs(py) - (hy - r); return Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) + Math.min(Math.max(qx, qy), 0) - r; };
// ---- bend maps ----
// How far a point moves is a share of WARP_PX (not of the glass's size), so a long tab and a short one bend and split
// their words alike. Sideways it grows over RIM_BAND px toward the rim, counted from where the words end (inset): a tab
// or option pill keeps 14 to 20 px between its rim and its words, the toggle only 6, and the words would otherwise sit
// where the bend has faded. Up and down it grows toward the rim over the whole height, WARP_Y as far.
const liquidMaps = new Map();
const lqKeep = (key, m) => { liquidMaps.set(key, m); if (liquidMaps.size > 48) liquidMaps.delete(liquidMaps.keys().next().value); };
function lqBendMap(w, h, r, inset = 0) {
  const R = LR(), key = [Math.round(w), Math.round(h), Math.round(r), Math.round(inset), R].join(); if (liquidMaps.has(key)) return liquidMaps.get(key);
  const W = Math.max(2, Math.round(w * R)), H = Math.max(2, Math.round(h * R)), cv = document.createElement("canvas"); cv.width = W; cv.height = H;
  const cx = cv.getContext("2d"), im = cx.createImageData(W, H), P = im.data, hx = w / 2, hy = h / 2;
  // (on a part narrower than its rim bands, a toggle's half or a top bar button, the band is cut to what there is, so
  // the bend fades to nothing at the middle: it used to start there at a third of its strength, pushing left on one
  // side of the middle and right on the other, and a held glass showed a seam down its middle)
  const ins = hx - inset > 2 ? inset : 0, band = Math.max(1, Math.min(RIM_BAND, hx - ins));
  for (let Y = 0; Y < H; Y++) for (let X = 0; X < W; X++) {
    const i = (Y * W + X) * 4, px = (X + .5) / R - hx, py = (Y + .5) / R - hy, d = lsdf(px, py, hx, hy, r);
    const inside = Math.max(0, Math.min(1, .5 - d)), uy = Math.min(1, Math.abs(py) / hy);
    const fx = Math.max(0, 1 - Math.max(0, hx - Math.abs(px) - ins) / band);
    const dx = Math.sign(px) * fx * fx * inside, dy = Math.sign(py) * uy * uy * inside * WARP_Y;
    P[i] = Math.round((.5 - dx / 2) * 255); P[i + 1] = Math.round((.5 - dy / 2) * 255); P[i + 2] = 128; P[i + 3] = 255;
  }
  cx.putImageData(im, 0, 0);
  const m = { href: cv.toDataURL(), cv, ready: false };
  lqDecoded(m, [m.href]); lqKeep(key, m);
  return m;
}
// Tabs and option pills: the two ends of the bend drawn at their real size (a left and a right piece of inset +
// RIM_BAND px) over a neutral middle that alone stretches, so a glass gliding from a short tab to a long one keeps the
// same bend at its ends (one picture stretched with the glass made it weak on Controls and too strong on
// Seekbar & Gestures).
function lqCapMaps(h, r, inset) {
  const R = LR(), C = Math.round(inset + RIM_BAND), key = ["cap", Math.round(h), Math.round(r), C, R].join(); if (liquidMaps.has(key)) return liquidMaps.get(key);
  const src = lqBendMap(2 * C + 4, h, r, inset).cv, W = src.width, H = src.height, cw = Math.round(C * R);
  const cut = (sx, w) => { const cv = document.createElement("canvas"); cv.width = w; cv.height = H; cv.getContext("2d").drawImage(src, sx, 0, w, H, 0, 0, w, H); return cv.toDataURL(); };
  const set = { C: cw / R, left: cut(0, cw), mid: cut(Math.round(W / 2) - 1, 2), right: cut(W - cw, cw), ready: false };
  lqDecoded(set, [set.left, set.mid, set.right]); lqKeep(key, set);
  return set;
}
// a picture is drawn by a filter only once the browser has decoded it (drawn earlier, the bent words were blank)
function lqDecoded(m, hrefs) {
  Promise.all(hrefs.map(h => { const img = new Image(); img.src = h; return img.decode ? img.decode().catch(() => {}) : Promise.resolve(); })).then(() => { m.ready = true; });
}
// ---- the controls ----
// fill: the part that wears the glass's colour; look: how it is drawn while the glass stands in for it ("thumb":
// hidden, it is a separate thumb; "unpick": an unpicked sibling's look, so a tab keeps its border; "pseudo": the
// control's own ::before, hidden; "clear": a single button, nothing); keepSize: the glass keeps the thumb's size
// (it does not take each item's); flip: any tap flips it (two-way toggle); single: a button, no choice.
// The two-way toggle on screen that stands for box: the editor draws a toggle anew when it changes, and the glass, its
// pick and the press's own click follow the new one. Every kind of toggle is found again by what it switches
// ("Group screens into tabs" took a tap only one way; its glass held the old toggle, so the tap's own click got through
// and switched it back).
function lt7Find(box) {
  const scope = box.closest("#dlgBox") ? "#dlgBox" : box.closest("#pickGrid") ? "#pickGrid" : "#list";
  if (box.dataset.sw) { const k = box.dataset.sw; return () => document.querySelector(`${scope} .lt7[data-sw="${CSS.escape(k)}"]`); }
  if (box.closest("[data-group-toggle]")) return () => document.querySelector("#pickGrid [data-group-toggle] .lt7") || box;
  const a = ["lch", "mf"].find(x => box.dataset[x] != null);
  if (a) { const v = CSS.escape(box.dataset[a]), row = box.closest("[data-row]")?.dataset.row, inRow = row ? `[data-row="${CSS.escape(row)}"] ` : "";
    return () => document.querySelector(`${scope} ${inRow}.lt7[data-${a}="${v}"]`) || (box.isConnected ? box : null); }
  return () => box;
}
function liquidKind(box) {
  if (box.matches(".lt7")) { return { name: "switch", find: lt7Find(box), items: b => [...b.querySelectorAll(":scope > span")], fill: b => b.querySelector(":scope > i"), look: "thumb", keepSize: true, flip: true }; }
  if (box.matches(".tabs7")) { const id = box.id; return { name: "tabs", find: () => id ? $(id) : box, items: b => [...b.querySelectorAll(":scope > .tab7")], fill: b => b.querySelector(':scope > .tab7[aria-selected="true"]'), look: "unpick", inset: true, clear: TAB_CLEAR, rim: TAB_RIM, swell: TAB_PILL_SWELL, edgeScroll: true }; }
  if (box.matches(".ctl.optgrid")) { const k = box.querySelector(".opt")?.dataset.set, pop = !!box.closest("#dlgBox"); return { name: "pills", find: () => [...document.querySelectorAll(`.opt[data-set="${CSS.escape(k || "")}"]`)].map(o => o.closest(".ctl.optgrid")).find(g => g && g.offsetParent && !!g.closest("#dlgBox") === pop && !g.closest(".lenscopy")), items: b => [...b.querySelectorAll(":scope > .opt")], fill: b => b.querySelector(':scope > .opt[aria-pressed="true"]'), look: "unpick", inset: true }; }
  if (box.matches(".appbar .seg")) return { name: "seg", find: () => document.querySelector(".appbar .seg"), items: b => [...b.querySelectorAll(":scope > button")], fill: b => b.querySelector(':scope > button[aria-pressed="true"]'), pseudo: "::before", look: "pseudo" };
  if (box.matches(".seg3")) { const k = box.dataset.seg; return { name: "seg3", find: () => [...document.querySelectorAll(`.seg3[data-seg="${CSS.escape(k || "")}"]`)].find(e => e.offsetParent && !e.closest(".lenscopy")), items: b => [...b.querySelectorAll(":scope > button")], fill: b => b.querySelector(":scope > i.seg3-th"), picked: b => b.querySelector(':scope > button[aria-checked="true"]'), look: "thumb", keepSize: true }; }
  if (box.matches(".selbtn")) { const a = box.dataset.selbtn != null ? "selbtn" : box.dataset.ordbtn != null ? "ordbtn" : "txtbtn", k = box.dataset[a], scope = box.closest("#dlgBox") ? "#dlgBox" : "#list";
    return { name: "button", find: () => k != null ? document.querySelector(`${scope} .selbtn[data-${a}="${CSS.escape(k)}"]`) || box : box, items: b => [...b.children].filter(e => !e.classList.contains("lqbub")), fill: b => b, look: "clear", single: true, grow: GROW_PX }; }
  // the small numbered sub-settings pill beside a title (its lock when the setting is off): a press, as the top bar's
  // buttons ("the small one where the child settings are numbered")
  if (box.matches(".kidbtn")) { const a = box.dataset.kidtoggle != null ? "kidtoggle" : "kidpeek", k = box.dataset[a];
    return { name: "button", find: () => k != null ? document.querySelector(`#list .kidbtn[data-${a}="${CSS.escape(k)}"]`) || document.querySelector(`#list [data-row="${CSS.escape(k)}"] .kidbtn:not(.kidin)`) || box : box, items: b => [...b.children].filter(e => !e.classList.contains("lqbub")), fill: b => b, look: "clear", single: true }; }
  if (box.matches(".appbar .iconbtn, #secPill")) { const id = box.id; return { name: "button", find: () => id ? $(id) : box, items: b => [...b.children].filter(e => !e.classList.contains("lqbub")), fill: b => b, look: "clear", single: true }; }
  return null;
}
const lrgb = c => (String(c).match(/[\d.]+/g) || [0, 0, 0, 1]).map(Number);
const lmix = (a, b, k) => { const x = lrgb(a), y = lrgb(b); return `rgba(${[0, 1, 2].map(i => Math.round(x[i] + (y[i] - x[i]) * k)).join(",")},${((x[3] ?? 1) + ((y[3] ?? 1) - (x[3] ?? 1)) * k).toFixed(3)})`; };
// the phone's scale at this control (the web preview scales the phone to the window): from the used width, not
// offsetWidth, whose whole pixels put the glass a fraction off across a long row; read at most every 400 ms per control
const lzCache = new WeakMap();
const lzoom = b => { const c = lzCache.get(b), now = performance.now(); if (c && now - c[0] < 400) return c[1];
  const cs = getComputedStyle(b), w = parseFloat(cs.width) + (cs.boxSizing === "border-box" ? 0 : parseFloat(cs.paddingLeft) + parseFloat(cs.paddingRight) + parseFloat(cs.borderLeftWidth) + parseFloat(cs.borderRightWidth));
  const k = b.getBoundingClientRect().width / (w || b.offsetWidth || 1) || 1; lzCache.set(b, [now, k]); return k; };
// el's box in b's own coordinates (its padding box, scrolled), where the glass is placed
const lrel = (b, el) => { const k = lzoom(b), br = b.getBoundingClientRect(), r = el.getBoundingClientRect(); return { x: (r.left - br.left) / k - b.clientLeft + b.scrollLeft, y: (r.top - br.top) / k - b.clientTop + b.scrollTop, w: r.width / k, h: r.height / k }; };
const lmid = q => q.x + q.w / 2;
const ltxt = el => [el, ...el.querySelectorAll("*")].find(x => [...x.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) || el;
// how much further in from the rim the words start than on the toggle (WORD_GAP px): the smallest gap of the items
const lqWordInset = its => { let g = Infinity; for (const e of its) { const rg = document.createRange(); rg.selectNodeContents(e); const a = e.getBoundingClientRect(), t = rg.getBoundingClientRect(), k = a.width / (e.offsetWidth || 1) || 1; if (t.width) g = Math.min(g, (t.left - a.left) / k, (a.right - t.right) / k); } return g === Infinity ? 0 : Math.max(0, g - WORD_GAP); };
// where the fill rests: the part itself, or Original / Morphe's sliding ::before (its resting slot, not where its own
// slide is now)
function lqFillRect(s, f) {
  if (s.kind.pseudo) { const b = s.box, cs = getComputedStyle(b, s.kind.pseudo), H = b.offsetHeight, t = parseFloat(cs.top) || 0, l = parseFloat(cs.left) || 0, w = parseFloat(cs.width) || b.offsetWidth / 2, h = H - t - (parseFloat(cs.bottom) || 0), i = s.kind.items(b).indexOf(f);
    return { x: l + Math.max(0, i) * w, y: t, w, h }; }
  // a two-way toggle's thumb rests exactly under the word of its side: read there (the thumb itself stretches and
  // shifts under a pressing mouse, and the glass aimed at the toggle's middle instead of its sides)
  if (s.kind.name === "switch") { const sp = s.kind.items(s.box)[s.box.dataset.at === "r" ? 1 : 0]; if (sp) { const q = lrel(s.box, sp); return { x: q.x, y: f.offsetTop, w: q.w, h: f.offsetHeight }; } }
  // (a thumb slides to its new place by its own transition, hidden under the glass: read where it rests. Whatever moves
  // it: Customize captions' Single / Bilingual thumb slides by left and width, and read mid-slide (still on the old
  // option) the glass went back to the old option on every quick tap and only came over once the hidden slide ended)
  if (s.kind.look === "thumb") f.getAnimations().forEach(a => { if (isMove(a)) a.finish(); });
  return lrel(s.box, f);
}
// the items' places in the control (they don't move in it while the glass is there; a scrolled tab row is counted in
// lrel): read once per binding and every quarter second, not every frame (quick taps froze the page)
function lqRects(s) { const now = performance.now(); if (!s.rects || now - s.rectsAt > 250) { s.rects = s.items.map(e => lrel(s.box, e)); s.rectsAt = now; } return s.rects; }
// which side a two-way toggle is on now: its own state (data-at), not where its thumb is (mid-slide after a quick
// earlier tap it read the wrong side, and that tap was lost)
const lqRightNow = s => { const b = s.kind.find() || s.box; return b.dataset.at ? b.dataset.at === "r" : lmid(lrel(s.box, s.fillEl)) > s.box.clientWidth / 2; };
function lqPicked(s) {
  const b = s.box, its = s.kind.items(b);
  if (s.kind.picked) return s.kind.picked(b);
  if (s.kind.single) return null;
  if (s.kind.name === "switch") { const f = lrel(b, s.kind.fill(b)); return its.find(e => Math.abs(lmid(lrel(b, e)) - lmid(f)) < f.w / 2) || its[0]; }
  const f = s.kind.fill(b); return its.find(e => e === f || e.contains(f));
}
// ---- the filter: the words' copy bent by the map; Full glass three passes (red, green, blue apart), Light one ----
let liquidN = 0;
function liquidFilter(copy, tier, caps) {
  let defs = lensDefs();
  const id = "liq" + liquidN++, W = copy.offsetWidth + 120, H = copy.offsetHeight + 120;
  const disp = lensDisp, only = lensOnly;
  const img = (r, w) => `<feImage href="" x="0" y="0" width="${w}" height="1" preserveAspectRatio="none" result="${r}"/>`;
  const map = `<feFlood flood-color="rgb(128,128,128)" result="n"/>${img("i", 1)}<feComposite in="i" in2="n" operator="over" result="${caps ? "m0" : "m"}"/>`
    + (caps ? `${img("il", 0)}<feComposite in="il" in2="m0" operator="over" result="m1"/>${img("ir", 0)}<feComposite in="ir" in2="m1" operator="over" result="m"/>` : "");
  const body = tier >= 2 ? lensSplit(disp, only) : disp(""); // (the three passes joined without darkening the words: layout.js lensSplit)
  defs.firstChild.insertAdjacentHTML("beforeend", `<filter id="${id}" x="-60" y="-60" width="${W}" height="${H}" filterUnits="userSpaceOnUse" primitiveUnits="userSpaceOnUse" color-interpolation-filters="sRGB">${map}${body}</filter>`);
  const f = document.getElementById(id), ims = [...f.querySelectorAll("feImage")];
  return { f, id, img: ims[0], capL: ims[1], capR: ims[2], d: [...f.querySelectorAll("feDisplacementMap")], full: [-60, -60, W, H], remove() { f.remove(); } };
}
// ---- the part's own look while the glass stands in for it ----
function lqUnpick(s, el) {
  if (!el || el._lqSaved != null) return;
  el._lqSaved = el.getAttribute("style") || ""; glassStyled.add(el);
  if (s.kind.look === "thumb") { el._lqThumb = true; el.classList.add("lqhide"); return; } // (only hidden: its own style is left alone, lqRestore)
  if (s.kind.look === "pseudo") return; // (.seg.lqhold::before, glass.css)
  const ref = s.kind.look === "unpick" ? s.kind.items(s.box).find(e => e !== el && !e.contains(el)) : null;
  // (the sibling's plain look, read from a hidden copy of it: the tapped sibling itself is :active, and its pressed
  // shade copied onto the old pick left it, and then the glass, a lighter shade until the landing)
  let cs = null, p0 = null;
  if (ref) { p0 = ref.cloneNode(false); p0._lqProbe = true; if (ref._lqSaved) p0.setAttribute("style", ref._lqSaved); else p0.removeAttribute("style"); p0.style.position = "absolute"; p0.style.visibility = "hidden"; p0.style.pointerEvents = "none"; p0.style.transition = "none"; ref.parentNode.appendChild(p0); cs = getComputedStyle(p0); }
  for (const p of LOOK_PROPS) el.style.setProperty(p, cs ? cs.getPropertyValue(p) : (p === "background-color" || p === "border-color" ? "transparent" : "none"), "important");
  p0?.remove();
}
function lqRestore(el) {
  if (!el || el._lqSaved == null) return;
  el.classList.remove("lqhide");
  // a thumb was only hidden: its style may have moved on meanwhile (Customize captions' Single / Bilingual thumb was
  // placed on the new pick during the press, and putting back the style saved at the press put it on the old one)
  if (el._lqThumb) delete el._lqThumb;
  else if (el._lqSaved) el.setAttribute("style", el._lqSaved); else el.removeAttribute("style");
  delete el._lqSaved;
}
// the fill's real look, read from a hidden copy of it (the fill itself is drawn unpicked meanwhile)
// The copy's answer depends only on the part's own markup and what is around it (its classes, states and style, its
// parents', the theme), so it is kept and asked again only when one of those changed: made at every frame of the last
// wobble, the copy (added, its styles worked out, taken away) was a quarter of the press's main-thread time.
const lqLookMemo = new WeakMap();
function lqLookSig(fill) {
  const at = el => { let t = el.tagName; for (const n of el.getAttributeNames()) if (el !== fill || n !== "style") t += " " + n + "=" + el.getAttribute(n); return t; };
  let sig = at(fill) + "|" + fill._lqSaved + "|" + (fill.parentNode ? fill.parentNode.childElementCount : 0);
  for (let e = fill.parentElement, i = 0; e && i < 4; e = e.parentElement, i++) sig += "|" + at(e);
  const ph = $("phone"), de = document.documentElement;
  return sig + "|" + de.className + "|" + (de.getAttribute("style") || "") + "|" + (ph ? ph.className + (ph.getAttribute("style") || "") : "");
}
function lqRealLook(s, fill) {
  if (s.kind.pseudo) return getComputedStyle(s.box, s.kind.pseudo);
  if (fill._lqSaved == null || fill.classList.contains("lqhide")) return getComputedStyle(fill);
  const sig = lqLookSig(fill), memo = lqLookMemo.get(fill);
  if (memo && memo.sig === sig) {
    // (the copy added and taken away also told the page's watchers that the control's insides changed, and the glass
    // surfaces were dealt again on the next frames: the newly picked tab got its lens then. They are told the same, so
    // that happens exactly when it always did)
    if (fill.closest("#list, #tabs, #pickGrid, .appbar")) queueMicrotask(liquidSoon);
    if (fill.closest("#list, #tabs, #pickGrid, #dlgBox, .appbar")) queueMicrotask(liquidWarm);
    return memo.o;
  }
  const p = fill.cloneNode(false); p._lqProbe = true; if (fill._lqSaved) p.setAttribute("style", fill._lqSaved); else p.removeAttribute("style");
  p.style.position = "absolute"; p.style.visibility = "hidden"; p.style.pointerEvents = "none"; p.style.transition = "none";
  fill.parentNode.appendChild(p); const cs = getComputedStyle(p), o = {}; ["backgroundColor", "backgroundImage", "boxShadow", "borderTopLeftRadius", "borderTopWidth", "borderTopStyle", "borderTopColor"].forEach(k => o[k] = cs[k]); p.remove(); lqLookMemo.set(fill, { sig, o }); return o;
}
function lqStyle(s, fill) {
  const cs = lqRealLook(s, fill), bg = s.bub.firstChild;
  // A computed style is live. Snapshot the source before touching the bubble.
  const { backgroundColor, backgroundImage, boxShadow, borderTopWidth, borderTopStyle, borderTopColor, borderTopLeftRadius } = cs;
  s.radius = Math.min(parseFloat(borderTopLeftRadius) || 0, 999);
  bg.style.backgroundColor = backgroundColor; bg.style.backgroundImage = backgroundImage;
  bg.style.boxShadow = boxShadow || "none";
  bg.style.boxSizing = "border-box"; bg.style.border = [borderTopWidth || "0px", borderTopStyle || "none", borderTopColor || "transparent"].join(" ");
}
// the glass in the control, the part drawn unpicked under it, and (Light glass and up) a copy of the words laid
// exactly over the control, to the fraction of a pixel (a half pixel off showed as the words stepping as the copy took
// over); the copy carries no fill of its own (cloned while the pick is drawn unpicked, it would draw that look above
// the glass)
// the copy exactly over its control (its left and top count SS times under its zoom)
function lqPlace(s) {
  const b = s.box;
  for (const [c, z] of [[s.copy, s.zoomed && !s.zc ? s.ss : 1], ...(s.zc ? [[s.zc.el, s.ss]] : [])])
    for (let i = 0; i < 2; i++) { const k = lzoom(b) * z, br = b.getBoundingClientRect(), cr = c.getBoundingClientRect(); c.style.left = (parseFloat(c.style.left) + (br.left - cr.left) / k) + "px"; c.style.top = (parseFloat(c.style.top) + (br.top - cr.top) / k) + "px"; }
}
// a copy laid out SS times larger and scaled back (or plain again); its place on screen stays
const lqZoomEl = (c, z0, z) => { c.style.left = parseFloat(c.style.left) * z0 / z + "px"; c.style.top = parseFloat(c.style.top) * z0 / z + "px";
  c.style.zoom = z > 1 ? z : ""; c.style.transformOrigin = z > 1 ? "0 0" : ""; c.style.transform = z > 1 ? `scale(${1 / z})` : ""; };
const ZOOM_ON = .6, ZOOM_OFF = .4; // the bend (lqDraw's base) above which the copy is zoomed; below the other, plain again
// (a single button: its one copy zooms; a control of several parts: the target's words move to the zoomed copy, zc)
function lqZoom(s, on) {
  const c = s.copy, z0 = s.zoomed ? s.ss : 1, z = on ? s.ss : 1; s.zoomed = on;
  lqZoomEl(c, z0, z); c.scrollLeft = s.box.scrollLeft; lqPlace(s);
}
function lqBind(s) {
  const b = s.box; b.classList.add("lqhold"); if (s.kind.single) b.classList.add("lqbtn"); b.classList.toggle("lqflat", s.tier < 1);
  const fill = s.kind.fill(b); s.fillEl = fill; s.cleared = null; lqUnpick(s, fill);
  if (s.bub.parentElement !== b) b.appendChild(s.bub);
  s.copy?.remove(); s.copy = null; s.zc?.el.remove(); s.zc = null; s.items = s.kind.items(b); s.twins = []; s.rects = null;
  if (s.tier < 1) return;
  b.classList.add("lensing");
  const mk = () => { const c = lensCopyOf(b); c.classList.remove("lqhold", "lensing", "lqbtn", "lqflat");
    c.querySelector(".lqbub")?.remove(); c.querySelectorAll(".lqhide").forEach(e => e.classList.remove("lqhide"));
    if (s.kind.look === "unpick") c.querySelectorAll("*").forEach(e => { for (const p of LOOK_PROPS) e.style.removeProperty(p); });
    c.classList.add("lqcopy"); return c; };
  const twinsOf = c => { const t = s.kind.items(c); t.forEach(e => { e.style.transformOrigin = "50% 50%"; }); return t; };
  const tintsOf = (c, tw) => tw.map(t => (c._tint || []).filter(([, d]) => t.contains(d) || t === d).map(([, d]) => d));
  // The bend moves whole pixels of the words, which made their edges step (they looked a lower resolution): the copy
  // is laid out SS times larger (zoom, which takes the filter's numbers along) and scaled back, so the filter works on
  // about 3 screen pixels per CSS px. A phone (3x and up) has them already. Only while the words bend well (lqZoom):
  // the zoomed words are drawn up to a pixel lower than the control's own, so the whole line sank as the glass came
  // and rose as it went (the toggle's line "shifts down, then up after the animation finishes").
  // A control of several parts (Hide | Show, tabs, pills) has a second copy, always zoomed, that draws only the part
  // the glass goes to, and only while zoomed: the words the glass leaves stay put ("it should only do this
  // for 1 toggle option at a time, the target, not both"). A single button's one copy zooms whole (lqZoom).
  const ss = Math.max(1, Math.min(2, 3 / ((window.devicePixelRatio || 1) * lzoom(b))));
  s.ss = ss > 1.05 ? ss : 1; s.zoomed = false;
  if (s.ss > 1 && !s.kind.single) { const z = mk(); if (!s.zf) s.zf = liquidFilter(z, s.tier, s.kind.inset); lqZoomEl(z, 1, s.ss); const tw = twinsOf(z); s.zc = { el: z, f: s.zf, twins: tw, tints: tintsOf(z, tw), on: [] }; }
  const c = s.copy = mk(); if (!s.filter) s.filter = liquidFilter(c, s.tier, s.kind.inset); s.mkey = null; // (the plain copy right after the control: the checks find it there)
  lqPlace(s); s.cwh = [c.offsetWidth, c.offsetHeight]; // (its size, fixed: read once)
  s.twins = twinsOf(c);
  // (found once per binding, not every frame: which parts of each twin take the words' colour, and where each item's
  // words are)
  s.tints = tintsOf(c, s.twins); s.txts = new Map();
  s.armed = false; // the words swap to the copy once its maps are decoded (lqDraw)
}
// ---- sessions: one glass per control ----
const liquidSessions = new Set();
let liquidRaf = 0;
function lqSessionOf(box, kind) { for (const s of liquidSessions) if (s.box === box || (s.kind.name === kind.name && s.kind.find() === box)) return s; return null; }
function liquidStart(box, kind, from) {
  const tier = liquidTier(), fill = kind.fill(box); if (!fill) return null;
  const s = { box, kind, tier, held: true, change: performance.now(), from: 0, p: 0, last: performance.now(), done: [], items: [], twins: [], lookN: 0, goneN: 2 };
  const rest = lqFillRect(s, fill), r0 = from || rest;
  const bub = s.bub = document.createElement("div"); bub.className = "lqbub"; bub.setAttribute("aria-hidden", "true"); bub.innerHTML = "<b></b><b class=lqab></b><b class=lqrim></b>";
  Object.assign(s, { cx: lmid(r0), cy: r0.y + r0.h / 2, w: r0.w, h: r0.h, tx: lmid(r0), ty: r0.y + r0.h / 2, tw: r0.w, th: r0.h });
  lqStyle(s, fill); s.radius = Math.min(s.radius, rest.w / 2, rest.h / 2); s.mw = rest.w; s.mh = rest.h; s.mr = s.radius;
  lqBind(s);
  const its = s.items, picked = lqPicked(s);
  s.inset = kind.inset ? lqWordInset(its) : 0;
  const mids = its.map(e => lmid(lrel(box, e))); s.minX = Math.min(...mids); s.maxX = Math.max(...mids);
  if (kind.name === "switch") { const inset = Math.min(rest.x, box.clientWidth - rest.x - rest.w); s.minX = inset + rest.w / 2; s.maxX = box.clientWidth - inset - rest.w / 2; }
  if (kind.single) { s.minX = s.maxX = s.restX = lmid(rest); s.restY = rest.y + rest.h / 2; }
  s.downAt = performance.now(); s.moved = false;
  liquidSessions.add(s); if (!liquidRaf) liquidRaf = requestAnimationFrame(liquidFrame);
  glassSample(); // the frame watch times the press too: a device that can't keep up drops a level (layout.js)
  return s;
}
// the finger in page px: the glass follows it, kept inside the control (and on the row of pills the finger is on)
function liquidMove(s, fx, fy) {
  const b = s.box, br = b.getBoundingClientRect(), k = lzoom(b); s.px = fx; s.py = fy;
  if (s.downX != null && Math.abs(fx - s.downX) > 6) s.moved = true;
  const lx = (fx - br.left) / k - b.clientLeft + b.scrollLeft;
  s.tx = Math.max(s.minX, Math.min(s.maxX, lx));
  if (fy != null) s.fy = (fy - br.top) / k - b.clientTop + b.scrollTop;
  // a button's glass leans after a dragging finger, held back like a rubber band (at most BTN_DRAG of its size), and
  // springs home on letting go ("enable for toggles, buttons too")
  if (s.kind.single && s.restX != null && !s.letGo && !s.cancel) {
    const rub = (d, m) => Math.sign(d) * m * (1 - Math.exp(-Math.abs(d) / m));
    s.tx = s.restX + rub(lx - s.restX, Math.max(4, s.mw * BTN_DRAG)); if (fy != null) s.ty = s.restY + rub(s.fy - s.restY, Math.max(3, s.mh * BTN_DRAG));
  }
}
function lqHome(s) { if (s.kind.single && s.restX != null) { s.tx = s.restX; s.ty = s.restY; } }
function liquidUp(s) {
  if (!s.held || s.letGo) return;
  if (s.kind.flip && !s.moved) { // a tap anywhere on a two-way toggle flips it
    const wasRight = lqRightNow(s);
    s.tx = wasRight ? s.minX : s.maxX; // (a tap right on the middle counts too)
  }
  // A quick list tap keeps the normal press and travel. Only the bounce after
  // arrival is shorter, so it settles before the next tap more often.
  if (!s.moved && performance.now() - s.pressStart < TAP_SLOP_MS &&
      (s.kind.name === "switch" || s.box.matches(".bandbtn")) && s.box.closest("#list")) s.releaseMs = 260;
  s.letGo = true; lqHome(s);
  lqPick(s); // the choice is made as the finger lifts: the preview, a story or the setting answer with the glass, not after it
}
// the part where the finger let go is picked, as a tap on it does (the editor's click; its glide is this glass, which
// then travels there and lets go on arrival)
function lqPick(s) {
  if (s.kind.single || s.picked || s.cancel) return; // (a button's own action has run; a change from elsewhere is made)
  if (!lqRebind(s)) return; // (the editor may have drawn the control anew since the press: the click goes to the one on screen)
  // the row the finger is on, read from where it let go: a quick tap ends before a frame has worked out the row (s.row),
  // and the pick then went by x alone across every row (a tap on a card's second line of pills picked the pill above it:
  // "selecting option pills in settings cards that have multiple lines is still very broken", Max, Dec 10)
  const all = s.items.map(e => [e, lrel(s.box, e)]), mid = q => q[1].y + q[1].h / 2;
  let row = s.row; if (s.fy != null && all.length) row = mid(all.reduce((a, q) => Math.abs(mid(q) - s.fy) < Math.abs(mid(a) - s.fy) ? q : a));
  const x = s.tx, items = all.filter(q => row == null || Math.abs(mid(q) - row) < 2);
  // (the one under the finger; between two, the nearer: by the middles alone, a tap near a long tab's end picked the short one beside it)
  let best = items.find(q => x >= q[1].x && x <= q[1].x + q[1].w) || items[0]; if (!(x >= best[1].x && x <= best[1].x + best[1].w)) for (const q of items) if (Math.abs(lmid(q[1]) - x) < Math.abs(lmid(best[1]) - x)) best = q;
  s.picked = true; liquidClickOk = true;
  try {
    if (s.kind.flip) { const onRight = x > s.box.clientWidth / 2, wasRight = lqRightNow(s); if (onRight !== wasRight) s.box.click(); }
    else if (best && best[0] !== lqPicked(s)) best[0].click();
  } finally { liquidClickOk = false; }
  s.resettle = true; // (aimed at the new pick in the next frame: measuring it inside the tap made the browser lay out again)
}
function lqRelease(s) {
  s.letGo = false; s.from = s.p; s.held = false; s.change = performance.now();
  lqSettle(s);
}
// after a pick the editor may draw the control anew: the glass moves over to the new one, and the newly picked part is
// drawn unpicked under the glass until the landing (no colour or border popping in under it)
function lqRebind(s) {
  const nb = s.kind.find();
  if (nb && nb !== s.box) { const old = s.box; old.classList.remove("lqhold", "lensing", "lqbtn", "lqflat"); s.box = nb; lqBind(s); s.redrawnAt = performance.now(); return true; }
  if (!s.box.isConnected) return false;
  // the control kept but its insides drawn anew (a tab row repainted for the new pick): glass and words go back in
  if (s.bub.parentElement !== s.box || s.items.some(e => !e.isConnected)) { lqBind(s); s.redrawnAt = performance.now(); return true; }
  const f = s.kind.fill(s.box); if (f !== s.fillEl) { lqRestore(s.fillEl); s.fillEl = f; s.cleared = null; lqUnpick(s, f); if (s.settling && f) lqStyle(s, f); }
  return true;
}
function lqSettle(s) {
  if (!lqRebind(s)) { liquidEnd(s); return; }
  const f = s.kind.fill(s.box); if (!f) return;
  const r = lqFillRect(s, f); s.tx = lmid(r); s.ty = r.y + r.h / 2; s.tw = r.w; s.th = r.h; s.settling = true; lqStyle(s, f); s.radius = Math.min(s.radius, r.w / 2, r.h / 2);
}
// The glass gives way to what the app does next (the search icon's glass went on over the opening search
// bar): once its control is hidden, made untouchable or covered where the glass is, it is gone in that frame.
function lqGone(s) {
  const b = s.box; if (!b.offsetParent) return true;
  const cs = getComputedStyle(b); if (cs.visibility === "hidden" || cs.pointerEvents === "none" || +cs.opacity < .5) return true;
  // covered: its middle and both ends, kept inside the control's own box (a long tab row clips its far tabs), all
  // under something else (a small floating button over one end leaves it). A dialog does not count (its scrim, or the popup
  // growing out of the button): the glass of a button that opened one plays on under it (the Reset
  // button's glass was cut short as its popup opened, and its press looked too quick)
  const br = b.getBoundingClientRect(), k = lzoom(b), cl = (v, lo, hi) => Math.max(lo + 2, Math.min(hi - 2, v));
  const y = cl(br.top + (s.cy - b.scrollTop + b.clientTop) * k, br.top, br.bottom);
  for (const dx of [0, -.35, .35]) {
    const x = cl(br.left + (s.cx + dx * s.w - b.scrollLeft + b.clientLeft) * k, br.left, br.right);
    if (x < 0 || y < 0 || x >= innerWidth || y >= innerHeight) return false;
    const hit = document.elementFromPoint(x, y); if (!hit || b.contains(hit) || hit.closest(".lenscopy, #dlg")) return false;
  }
  return true;
}
function liquidPress(el, held, from, release = RELEASE_MS) {
  if (held) { if (el >= PRESS_MS) return 1; const rest = 1 - Math.max(0, el) / PRESS_MS; return from + (1 - from) * (1 - rest * rest); }
  if (el >= release) return 0; const t = Math.max(0, el) / release; return from * Math.exp(-4 * t) * Math.cos(2.5 * Math.PI * t);
}
// The glass moves on a critically damped spring (it jumped toward the finger on the press, the fastest
// at its very start, and read as starting there): it sets off from where it was, at rest, speeds up and settles
// without overshooting. SLIDE_W: its stiffness (about 240 ms across a tab row, as quick as the round 1 slide).
function lqSpring(s, k, to, dt) {
  let x = s[k], v = s["v" + k] || 0;
  for (let r = dt; r > 0; r -= 4) { const h = Math.min(4, r) / 1000; v += (SLIDE_W * SLIDE_W * (to - x) - 2 * SLIDE_W * v) * h; x += v * h; }
  s[k] = x; s["v" + k] = v;
}
// Held near either end of a row that scrolls (the tabs), the row scrolls that way, faster the closer the finger is to
// the end, and the glass goes on following the finger over the tabs coming in (on a PC and with a finger)
function lqEdgeScroll(s, dt) {
  const b = s.box, max = b.scrollWidth - b.clientWidth; if (max < 1 || s.px == null) return;
  const br = b.getBoundingClientRect(), k = lzoom(b), zone = EDGE_ZONE * k;
  const into = s.px < br.left + zone ? -(br.left + zone - s.px) / zone : s.px > br.right - zone ? (s.px - (br.right - zone)) / zone : 0;
  if (!into) return;
  const was = b.scrollLeft; b.scrollLeft = Math.max(0, Math.min(max, was + Math.sign(into) * Math.min(1, Math.abs(into)) * EDGE_SPEED * dt / 1000));
  if (b.scrollLeft !== was) liquidMove(s, s.px, s.py);
}
function liquidFrame() {
  liquidRaf = 0; const now = performance.now();
  for (const s of [...liquidSessions]) {
    if ((!s.box.isConnected || s.bub.parentElement !== s.box) && !lqRebind(s)) { liquidEnd(s); continue; }
    if (!(++s.goneN % 3) && lqGone(s)) { lqFinish(s); continue; }
    if (s.resettle) { s.resettle = false; lqSettle(s); if (!liquidSessions.has(s)) continue; }
    // a long frame (the editor drawing the pick) counts as one short step: the glass carries on from where it was
    // instead of jumping ahead to catch up with the clock (it looked hitchy)
    const real = now - s.last, dt0 = Math.min(STEP_MAX, real); s.last = now; if (real > dt0) { s.change += real - dt0; s.downAt += real - dt0; }
    // a setting's toggle changes at TOGGLE_PACE once the finger has let go (list.js; too fast); the press
    // under the finger keeps its speed
    const pace = (!s.held || s.letGo) && (s.kind.name === "switch" || s.kind.name === "pills") ? TOGGLE_PACE : 1, dt = dt0 * pace;
    s.p = liquidPress((now - s.change) * pace, s.held, s.from, s.releaseMs);
    if (s.kind.edgeScroll && s.held && !s.letGo && !s.cancel && now - s.downAt >= EDGE_HOLD) lqEdgeScroll(s, dt);
    lqSpring(s, "cx", s.tx, dt);
    if (s.held && !s.letGo && !s.kind.keepSize && !s.kind.single && s.fy != null) {
      // held: the glass is as wide and tall as the item under it, blended between two neighbours on the finger's row
      const all = lqRects(s); let row = all[0]; for (const q of all) if (Math.abs(q.y + q.h / 2 - s.fy) < Math.abs(row.y + row.h / 2 - s.fy)) row = q;
      s.row = row.y + row.h / 2; const sl = all.filter(q => Math.abs(q.y + q.h / 2 - s.row) < 2).sort((p, q) => p.x - q.x);
      let A = sl[0], B = sl[0], t = 0;
      if (s.cx >= lmid(sl[sl.length - 1])) A = B = sl[sl.length - 1];
      else for (let i = 0; i < sl.length - 1; i++) if (s.cx >= lmid(sl[i]) && s.cx <= lmid(sl[i + 1])) { A = sl[i]; B = sl[i + 1]; t = (s.cx - lmid(A)) / (lmid(B) - lmid(A)); break; }
      s.tw = A.w + (B.w - A.w) * t; s.th = A.h + (B.h - A.h) * t; lqSpring(s, "w", s.tw, dt); lqSpring(s, "h", s.th, dt); s.ty = A.y + A.h / 2 + (B.y + B.h / 2 - A.y - A.h / 2) * t;
    } else { lqSpring(s, "w", s.tw, dt); lqSpring(s, "h", s.th, dt); }
    lqSpring(s, "cy", s.ty, dt);
    if (s.letGo) { if (Math.abs(s.tx - s.cx) > 1.5 || Math.abs(s.ty - s.cy) > 1.5 || now - s.downAt < PRESS_MS / pace) s.arrived = null; else if (!s.arrived) s.arrived = now; if (s.arrived && (now - s.arrived >= ARRIVE_HOLD || s.moved)) lqRelease(s); }
    lqDraw(s);
    // the landing: once the spring has settled on the part's own place and size
    if (!s.held && now - s.change >= (s.releaseMs ?? RELEASE_MS) / pace && Math.abs(s.tx - s.cx) < .3 && Math.abs(s.ty - s.cy) < .3 && Math.abs(s.tw - s.w) < .3 && (!s.redrawnAt || now - s.redrawnAt > 200)) liquidLand(s);
  }
  if (liquidSessions.size) liquidRaf = requestAnimationFrame(liquidFrame);
}
function lqDraw(s) {
  if (Math.abs(s.p) < .012) s.p = 0; // (the spring's last tail: a 0.1 px swell left the glass and the words a hair off the part)
  const sw = s.kind.swell ?? (s.kind.single ? BTN_SWELL : SWELL), b = s.box, bub = s.bub, w = s.w, h = s.h, r = Math.min(s.radius, w / 2, h / 2), P = Math.max(0, s.p);
  // (a wide part, a dropdown pill across the row, swells by the same GROW_PX in width and in height, a gentle even swell:
  // a fifth of its width spilled out of the list, and 8 px read as stretching up and down; 5 px was too little, 7.5 px)
  const g = s.kind.grow, sx = 1 + (g ? g / w : sw) * s.p, sy = 1 + (g ? g / h : sw) * s.p, sc = (sx + sy) / 2;
  // Everything this frame needs from the page is read first, while its layout and styles are still the ones the browser
  // has just drawn; the writes follow. (Each read that came after a write made the browser lay out the page, or work out
  // its styles, once more in the middle of the frame: the row's scroll read after the glass was resized, the words'
  // colours read after the copy changed, the press's main-thread cost on the phone.)
  const c = s.copy, bsl = b.scrollLeft, bst = b.scrollTop;
  let csl = 0, off = false, F = null, R = null, on = null, cols = null;
  if (c) {
    csl = c.scrollLeft;
    // the copy follows the control itself: the tabs sit under the preview, which grows or shrinks to the new screen while
    // the glass moves (the copy of the row stood over the preview, Nov 30)
    { const br = b.getBoundingClientRect(), cr = c.getBoundingClientRect(); off = Math.abs(br.left - cr.left) > .25 || Math.abs(br.top - cr.top) > .25; }
    // the maps, handed to the filter once per size (handing a picture over every frame stalled frames)
    F = s.filter; const mk = [s.mw, s.mh, s.mr, s.inset].map(Math.round).join();
    if (s.mkey !== mk) { s.mkey = mk;
      for (const G of s.zc ? [F, s.zc.f] : [F]) {
        if (G.capL) { s.maps = lqCapMaps(s.mh, s.mr, s.inset); G.img.setAttribute("href", s.maps.mid); G.capL.setAttribute("href", s.maps.left); G.capR.setAttribute("href", s.maps.right); }
        else { s.maps = lqBendMap(s.mw, s.mh, s.mr, s.inset); G.img.setAttribute("href", s.maps.href); } } }
    if (!s.armed && s.maps.ready) { s.armed = true; s.on = s.items.map(() => false); }
    if (s.armed) {
      // only the words the glass is over go to the copy; the others stay the control's own (Nov 30: the next and previous
      // tabs changed too when a whole row went through the filter)
      R = lqRects(s); on = [];
      { const x0 = s.cx - w * sx / 2 - 2, x1 = s.cx + w * sx / 2 + 2, y0 = s.cy - h * sy / 2 - 2, y1 = s.cy + h * sy / 2 + 2;
        s.items.forEach((e, i) => { const q = R[i]; on[i] = q.x < x1 && q.x + q.w > x0 && q.y < y1 && q.y + q.h > y0; }); }
      // the picked words fade to the plain colour as the glass is pressed (its fill clears), and back once let go; every
      // colour is read from the control itself each frame, so after a pick the words already carry the new state's colours.
      // Read for the words the copy shows only (the others are hidden in it, and get theirs in the frame they show)
      if (!s.kind.single) { const show = s.items.map((e, i) => on[i] && s.twins[i] && s.tints[i].length ? i : -1).filter(i => i >= 0);
        if (show.length) { const k = Math.max(0, Math.min(1, s.p)), pk = lqPicked(s), plainEl = s.items.find(e => e !== pk), txt = e => { let t = s.txts.get(e); if (!t) s.txts.set(e, t = ltxt(e)); return t; };
          const plain = plainEl && show.some(i => s.items[i] === pk) ? getComputedStyle(txt(plainEl)).color : null;
          cols = show.map(i => { const e = s.items[i], real = getComputedStyle(txt(e)).color; return [i, e === pk && plain ? lmix(real, plain, k) : real]; }); } }
    }
  }
  // the part's look, read again now and then while the glass settles and at every frame of its last wobble (the part's
  // own state may still change after the pick: its tone, a colour it eases to), so the glass hands over to exactly it
  if (s.settling && (Math.abs(s.p) < .1 || !(++s.lookN % 6))) { const f = s.kind.fill(b); if (f) lqStyle(s, f); }
  // ---- writes ----
  bub.style.width = w + "px"; bub.style.height = h + "px"; bub.style.borderRadius = r + "px";
  bub.style.transform = `translate(${s.cx - w / 2}px,${s.cy - h / 2}px) scale(${sx},${sy})`;
  // once the glass rests on the pick, the tab or pill under it is drawn clear: the glass alone carries its look
  if (s.kind.look === "unpick" && s.settling && Math.abs(s.p) < .03 && s.fillEl && s.cleared !== s.fillEl) { s.cleared = s.fillEl; glassStyled.add(s.fillEl); for (const p of LOOK_PROPS) s.fillEl.style.setProperty(p, p === "background-color" || p === "border-color" ? "transparent" : "none", "important");
 }
  bub.firstChild.style.opacity = 1 - (s.kind.clear ?? CLEAR) * P;
  // the lit rim (GlassEdgeLight, CSS at the glass's real size) shows as strongly as the press, so at rest the glass is
  // exactly the part; from Light glass up the rim also splits, red up and left, blue down and right
  bub.lastChild.style.opacity = Math.min(1, P * 1.4 * (s.kind.rim ?? 1)).toFixed(3);
  // (the colour split, here and in the words' bend, SPREAD_PX: ABERR = 0.9 of round 1's)
  if (s.tier >= 1) { const o = (1.6 * ABERR * P).toFixed(2); bub.children[1].style.boxShadow = P > .01 ? `inset ${o}px ${o}px 0 0 rgba(255,40,40,${(.75 * ABERR * P).toFixed(2)}), inset -${o}px -${o}px 0 0 rgba(40,120,255,${(.8 * ABERR * P).toFixed(2)})` : "none"; }
  if (!c) return; // Flat glass: the glass alone
  if (csl !== bsl) { c.scrollLeft = bsl; if (s.zc) s.zc.el.scrollLeft = bsl; } // (a tapped tab scrolls its row into view)
  if (off) lqPlace(s);
  if (!s.armed) return; // (the words swap to the copy once its maps are decoded)
  const base = 2 * sc * P;
  // zoomed only while the words bend well: the switch, a pixel at most, is lost in the bend and the swell, and the
  // words come and go plain, exactly over the control's own
  if (s.ss > 1 && (s.zoomed ? base < ZOOM_OFF : base > ZOOM_ON)) { if (s.zc) s.zoomed = !s.zoomed; else lqZoom(s, !s.zoomed); }
  // the part the glass goes to (its words alone move to the zoomed copy)
  let ti = -1; if (s.zc && s.zoomed) { let best = Infinity; R.forEach((q, i) => { const d = Math.abs(lmid(q) - s.tx); if (d < best) { best = d; ti = i; } }); }
  const shows = [[], []]; // (the parts each copy draws: the plain one, the zoomed one)
  s.items.forEach((e, i) => { const z = on[i] && i === ti, pl = on[i] && !z; if (pl) shows[0].push(i); if (z) shows[1].push(i);
    if (on[i] !== s.on[i]) { s.on[i] = on[i]; e.classList.toggle("lensin", on[i]); }
    if (s.twins[i] && s.twins[i].classList.contains("lensin") !== pl) s.twins[i].classList.toggle("lensin", pl);
    if (s.zc && s.zc.twins[i] && s.zc.on[i] !== z) { s.zc.on[i] = z; s.zc.twins[i].classList.toggle("lensin", z); } });
  // the words under the glass grow toward its middle: only the part it goes to (the target alone moves;
  // the words a tap leaves kept up to 4 % of the swell while the glass slid off them, so their ink rose and sank a
  // pixel with Roboto's ink on GitHub's runners), and that part as the glass reaches it
  s.items.forEach((e, i) => { const q = R[i], near = s.kind.single ? 1 : Math.max(0, 1 - Math.abs(lmid(q) - s.cx) / (w * sx)) * Math.max(0, 1 - Math.abs(lmid(q) - s.tx) / Math.max(1, q.w)), g = 1 + TAB_SWELL * P * near; const tf = g > 1.0005 ? `scale(${g})` : ""; for (const t of [s.twins[i], s.zc?.twins[i]]) if (t && t.style.transform !== tf) t.style.transform = tf; });
  if (cols) for (const [i, col] of cols) for (const d of s.zc ? [...s.tints[i], ...s.zc.tints[i]] : s.tints[i]) d.style.color = col;
  // the words bend toward the glass's rim, red and blue apart
  const W = w * sx, H = h * sy, X0 = s.cx - W / 2 - bsl, Y0 = s.cy - H / 2 - bst;
  // (the zoomed copy's filter takes the same numbers: they count in its own, zoomed, units)
  const FS = s.zc ? [[F, c], [s.zc.f, s.zc.el]] : [[F, c]];
  // The filter works only where the glass can show something: the glass with the reach of its bend around it, and the
  // words the copy shows (grown, with room for their ink). It used to work on the whole control plus 60 px all round
  // (a tab row 530 px wide, a grid of pills, in three passes on Full glass, every frame of a press); outside the glass
  // the map moves nothing and the copy shows nothing, so the picture is the same. Each copy counts its own words, and a
  // copy whose words are all clear of the glass has no filter (the zoomed copy draws the target alone, and only while
  // zoomed; the plain one, once the glass has left the old pick, nothing the bend reaches).
  // (the buttons' glass, the top bar's icons and the pills that open or run something, bends 1.5 times as far)
  const bk = s.kind.single ? BTN_BEND : 1, reach = bk * base * (WARP_PX + SPREAD_PX) / 2 + 4;
  FS.forEach(([G, e], ci) => {
    // (and none while its words are all clear of the glass and its bend: there the map moves nothing)
    const idx = s.zc ? shows[ci] : shows[0], near = i => { const q = R[i], x = q.x - bsl, y = q.y - bst; return x < X0 + W + reach && x + q.w > X0 - reach && y < Y0 + H + reach && y + q.h > Y0 - reach; };
    const live = base > .05 && (!!s.kind.single || idx.some(near));
    // (no filter while there is no bend: filtered words are drawn a shade differently from the plain ones)
    const fl = live ? `url(#${G.id})` : "none"; if (e.style.filter !== fl) e.style.filter = fl;
    if (!live) return;
    // Only update displacement maps actually attached to a visible copy.
    lqAttrs(G.img, X0, Y0, W, H);
    if (G.capL) { const cw = Math.min(s.maps.C * sy, W / 2); lqAttrs(G.capL, X0, Y0, cw, H); lqAttrs(G.capR, X0 + W - cw, Y0, cw, H); }
    let l = X0 - reach, t = Y0 - reach, rr = X0 + W + reach, btm = Y0 + H + reach;
    const add = (x, y, ww, hh, gg) => { const px = ww * (gg - 1) / 2 + 8, py = hh * (gg - 1) / 2 + 8; l = Math.min(l, x - px); t = Math.min(t, y - py); rr = Math.max(rr, x + ww + px); btm = Math.max(btm, y + hh + py); };
    if (s.kind.single) add(0, 0, s.cwh[0], s.cwh[1], 1 + sw); // (a button's copy may hold words of its own, outside any item)
    idx.forEach(i => { const q = R[i]; add(q.x - bsl, q.y - bst, q.w, q.h, 1 + TAB_SWELL); });
    const [fx, fy, fw, fh] = G.full, x = Math.max(fx, Math.floor(l)), y = Math.max(fy, Math.floor(t));
    lqAttrs(G.f, x, y, Math.min(fx + fw, Math.ceil(rr)) - x, Math.min(fy + fh, Math.ceil(btm)) - y, 0);
    if (G.d.length === 3) { lqAttr(G.d[0], "scale", (bk * base * (WARP_PX - SPREAD_PX)).toFixed(2)); lqAttr(G.d[1], "scale", (bk * base * WARP_PX).toFixed(2)); lqAttr(G.d[2], "scale", (bk * base * (WARP_PX + SPREAD_PX)).toFixed(2)); }
    else lqAttr(G.d[0], "scale", (bk * base * WARP_PX).toFixed(2));
  });
}
// An attribute of the filter is written only when it changes: every write makes the browser draw the filter again,
// so a glass held still (the same numbers frame after frame) cost a full filter pass each frame
function lqAttr(el, k, v) { const m = el._lqA || (el._lqA = {}); if (m[k] !== v) { m[k] = v; el.setAttribute(k, v); } }
function lqAttrs(el, x, y, w, h, dp = 2) { lqAttr(el, "x", x.toFixed(dp)); lqAttr(el, "y", y.toFixed(dp)); lqAttr(el, "width", w.toFixed(dp)); lqAttr(el, "height", h.toFixed(dp)); }
// The landing: the part's own look goes back under the glass in this very frame (no transition), and the glass and
// the copy go in one frame (at rest the glass is drawn exactly as the part; a fade stacked two see-through fills and
// flashed brighter)
function liquidLand(s) { lqFinish(s); }
function lqFinish(s) {
  const el = s.fillEl; lqRestore(el);
  // (a class, not an inline style: a press in between saved the inline "transition: none" as the part's own style and
  // put it back for good, so that tab never eased its colour again)
  if (el && !el.classList.contains("lqhide")) { el.classList.add("lqsnap"); void getComputedStyle(el).backgroundColor; requestAnimationFrame(() => requestAnimationFrame(() => el.classList.remove("lqsnap"))); }
  liquidEnd(s);
}
function liquidEnd(s) {
  if (!liquidSessions.delete(s)) return;
  const b = s.box; lqRestore(s.fillEl); s.bub.remove(); s.copy?.remove(); s.filter?.remove(); s.zc?.el.remove(); s.zf?.remove();
  b.classList.remove("lqhold", "lensing", "lqbtn", "lqflat"); b.querySelectorAll(":scope > .lensin").forEach(e => e.classList.remove("lensin")); b.querySelectorAll(".lqhide").forEach(e => e.classList.remove("lqhide"));
  if (lqPressed && lqPressed.s === s) lqPressed = null;
  s.done.forEach(d => { try { d && d(false); } catch (e) { console.error(e); } });
}
// A change glideRun would glide (list-glide.js): in the Glass design these controls move by the glass instead. A change made
// by a press already has its glass (it carries on to the new part); a change from elsewhere (a key, the tutorial, the
// app) presses and lets go at once, from the old place. true: the glass took it.
function liquidGlide(box, f, t, o) {
  if (liquidTier() < 0 || !box.isConnected || box.closest(".lenscopy")) return false;
  const kind = liquidKind(box); if (!kind) return false;
  let s = lqSessionOf(box, kind);
  if (!s) {
    // a change off screen (Original / Morphe turning a whole list) just happens: no glass that nobody sees
    const r = box.getBoundingClientRect(), ph = $("phone").getBoundingClientRect();
    if (!r.width || r.bottom < ph.top || r.top > ph.bottom) { if (o && o.done) o.done(false); return true; }
    s = liquidStart(box, kind, f && f.w > 1 ? { x: f.x, y: f.y, w: f.w, h: f.h } : null); if (!s) return false;
    s.picked = true; s.letGo = true;
  }
  if (o && o.done) s.done.push(o.done);
  if (!s.held || s.picked) s.resettle = true; else lqRebind(s); // (aimed in the next frame, outside the editor's redraw)
  if (!liquidRaf) liquidRaf = requestAnimationFrame(liquidFrame);
  return true;
}
// ---- the finger ----
// A press on one of these controls holds its glass. The editor's own press handlers still see it; its click (the
// choice) is held back and made when the glass lets go on the part under its middle (lqRelease). A scroll that takes
// the finger lets the glass go without a choice. A button's click runs at once (its glass only plays the press).
let lqPressed = null, liquidClickOk = false;
addEventListener("pointerdown", e => {
  if (e.button > 0 || liquidTier() < 0) return;
  // (a press anywhere on a section band plays on its arrow pill, the band's own control: Dec 11 16:50, Max: the bands
  // should follow "our glass design reactivity")
  const box = e.target.closest && (e.target.closest(LIQUID_CTL) || e.target.closest(".band")?.querySelector(":scope > .bandbtn"));
  // (the sub-settings pill opens its list on a locked card too)
  if (!box || box.closest(".lenscopy, [disabled]") || !box.matches(".kidbtn") && box.closest(".dis, .off") || !$("phone").contains(box)) return;
  const kind = liquidKind(box); if (!kind) return;
  // a press on an option grid's empty room (the cell after its last pill, the gaps) is no press on a pill: the glass
  // stays where it is (Swipe overlay style: pressed to scroll in the empty fourth row's second cell, the
  // glass went there)
  if (kind.name === "pills" && !kind.items(box).some(i => i.contains(e.target))) return;
  const p = { box, kind, start: performance.now(), id: e.pointerId, x: e.clientX, y: e.clientY };
  // A finger on a setting's toggle or pills may be starting a scroll of the list: the glass waits TAP_SLOP_MS (Android's
  // tap timeout) before it shows, and a scroll in that time never wakes it (pressing and scrolling over
  // choice pills, the glass briefly went to the pill under the finger and came back). A lift in that time is a tap: the
  // glass starts then and plays it as usual.
  // The tab row scrolls sideways under the finger the same way: its glass waits until the finger has held still long
  // enough to drive the glass along the row (TAB_GLASS_HOLD, as press.js lets the row scroll until then), and a sideways
  // move in that time is the row's scroll (swiping the tab row, the glass jumped to the tab under the finger and
  // followed it for a moment, as if the tab were changing)
  p.quick = e.pointerType === "touch" && e.isPrimary && !!box.closest("#list") &&
    box.matches(".bandbtn, .selbtn, .lt7[data-sw]");
  const wait = e.pointerType === "mouse" ? 0 : kind.name === "tabs" ? TAB_GLASS_HOLD : p.quick || kind.name === "pills" || kind.name === "switch" ? TAP_SLOP_MS : 0;
  if (wait) { lqWaitStop(); lqWait = { ...p, axis: kind.name === "tabs" ? "x" : "y", t: setTimeout(() => { const w = lqWait; lqWait = null; if (w) lqBegin(w); }, wait) }; return; }
  lqBegin(p);
}, true);
const TAP_SLOP_MS = 100, TAB_GLASS_HOLD = 200; // ms before a held finger drives the glass instead of scrolling the tab row
// a move along the way the finger's surroundings scroll (up and down for the list; sideways for the tab row)
const lqScrolls = (e, p) => { const a = Math.abs(e.clientX - p.x), b = Math.abs(e.clientY - p.y), [m, o] = p.axis === "x" ? [a, b] : [b, a]; return m > (p.axis === "x" ? 8 : 10) && m > o * 1.2; };
let lqWait = null;
function lqWaitStop() { if (lqWait) { clearTimeout(lqWait.t); lqWait = null; } }
// Short stationary touches need no lens copy or frame loop. Keep the button's
// native click. Switches still commit at lift, suppressing the matching click.
let quickSwitch = null;
function liquidTapSwitch(box) {
  return quickSwitch != null && box.dataset.sw === quickSwitch && box.matches("#list .lt7");
}
function lqQuickTap(w, e) {
  const { box, kind } = w;
  if (!w.quick || w.dragged || lqPressed || !box.isConnected || liquidTier() < 0 ||
      Math.abs(e.clientX - w.x) > 6 || Math.abs(e.clientY - w.y) > 10 ||
      performance.now() - w.start >= TAP_SLOP_MS || lqSessionOf(box, kind)) return false;
  if (kind.single) {
    box.getAnimations().forEach(a => { if (a.id === "glass-tap") a.cancel(); });
    box.animate([{ scale: "1" }, { scale: "1.09 1.13", offset: .32 }, { scale: ".99", offset: .78 }, { scale: "1" }],
      { id: "glass-tap", duration: 260, easing: "ease-out" });
  } else {
    quickSwitch = box.dataset.sw;
    try { box.click(); } finally { quickSwitch = null; }
    liquidHold = { s: w, t: performance.now() };
  }
  return true;
}
function lqBegin({ box, kind, start, id, x, y }) {
  if (!box.isConnected) return;
  if (lqPressed && lqPressed.id !== id) liquidCancel(); // a second finger: the first one's glass lets go (only one is followed)
  let s = lqSessionOf(box, kind);
  if (s && !s.held && !s.settling) s = null;
  if (s) { s.held = true; s.from = s.p; s.change = performance.now(); s.letGo = false; s.picked = false; s.cancel = false; s.settling = false; s.downAt = performance.now(); s.moved = false; s.arrived = null; }
  else { s = liquidStart(box, kind); if (!s) return; }
  s.pressStart = start; s.releaseMs = RELEASE_MS;
  s.downX = x; lqPressed = { s, id, x, y };
  liquidMove(s, x, y);
}
addEventListener("pointermove", e => {
  if (lqWait && e.pointerId === lqWait.id) {
    if (lqScrolls(e, lqWait)) { lqWaitStop(); return; }
    if (Math.abs(e.clientX - lqWait.x) > 6) lqWait.dragged = true;
    lqWait.mx = e.clientX; lqWait.my = e.clientY;
    return;
  }
  if (!lqPressed || e.pointerId !== lqPressed.id) return; const s = lqPressed.s;
  // a mostly vertical move is a scroll of the list: the glass lets go, nothing is picked
  if (lqScrolls(e, lqPressed)) { liquidCancel(); return; }
  liquidMove(s, e.clientX, e.clientY);
}, true);
function liquidCancel() { if (!lqPressed) return; const s = lqPressed.s; lqPressed = null; s.cancel = true; s.letGo = false; lqHome(s); lqRelease(s); }
addEventListener("pointerup", e => {
  if (lqWait && e.pointerId === lqWait.id) {
    const w = lqWait; lqWaitStop();
    if (lqQuickTap(w, e)) return;
    lqBegin(w);
    if (lqPressed && w.mx != null) liquidMove(lqPressed.s, w.mx, w.my);
  }
  if (!lqPressed || e.pointerId !== lqPressed.id) return;
  const s = lqPressed.s;
  liquidUp(s);
  if (!s.kind.single) liquidHold = { s, t: performance.now() };
  lqPressed = null;
}, true);
addEventListener("pointercancel", e => { if (lqWait && e.pointerId === lqWait.id) lqWaitStop(); if (lqPressed && e.pointerId === lqPressed.id) liquidCancel(); }, true);
// the press's own click: held back for a choice (the glass makes it on letting go)
let liquidHold = null;
addEventListener("click", e => {
  if (liquidClickOk || !e.isTrusted) return;
  // (the editor may have drawn the control anew with the pick: the click lands on the new one)
  const h = liquidHold, now = h && (h.s.kind.find() || h.s.box); if (!h || performance.now() - h.t > 800 || !(now.contains(e.target) || h.s.box.contains(e.target))) return;
  liquidHold = null; e.stopImmediatePropagation(); e.preventDefault();
}, true);
// ---- the maps, made while the screen is idle ----
// Every control of these kinds on screen gets its maps drawn and decoded ahead (by size, so a few pictures serve a
// whole list): a press then only moves them. The preview's page can turn this off (LS-liquidwarm "0") to measure it.
let liquidWarmT = 0;
function liquidWarm() {
  if (liquidWarmT || liquidTier() < 1 || !liquidWarmOn() || !window.requestIdleCallback) return;
  // (a few controls at a time, only while the page is really idle: done in one go it took 50 ms or more right
  // after a card opened, often as Back began)
  const ph = $("phone"), seen = new Set(); let todo = null;
  const step = dl => {
    liquidWarmT = 0; if (liquidTier() < 1) return;
    // (nor while cards unlock: it took 3.5 ms of every frame of the doors opening, Dec 7)
    if (document.querySelector(".editor")?._grow || document.documentElement.matches(".peekback, .cardgrow") || document.querySelector("#list .lk7.go")) { liquidWarmT = requestIdleCallback(step, { timeout: 2000 }); return; }
    if (!todo) todo = [...ph.querySelectorAll(LIQUID_CTL)];
    while (todo.length && (dl.didTimeout || dl.timeRemaining() > 4)) {
      const box = todo.shift(); if (!box.isConnected || !box.offsetWidth || box.closest(".lenscopy")) continue;
      const kind = liquidKind(box); if (!kind || kind.single && seen.has("b" + box.offsetWidth)) continue;
      const fill = kind.fill(box); if (!fill) continue;
      const s = { box, kind }, r = lqFillRect(s, fill), rad = Math.min(parseFloat(getComputedStyle(kind.pseudo ? box : fill, kind.pseudo || null).borderTopLeftRadius) || 0, r.w / 2, r.h / 2);
      const key = [kind.name, Math.round(r.w), Math.round(r.h)].join(); if (seen.has(key)) continue; seen.add(key); seen.add("b" + box.offsetWidth);
      if (kind.inset) lqCapMaps(r.h, rad, lqWordInset(kind.items(box))); else lqBendMap(r.w, r.h, rad, 0);
      if (dl.didTimeout) break; // (a timeout gives no idle time: one control, then wait again)
    }
    if (todo.length) liquidWarmT = requestIdleCallback(step, { timeout: 2000 });
  };
  liquidWarmT = requestIdleCallback(step, { timeout: 2000 });
}
{
  // (not for what the glass itself adds and removes on a press (the bubble, the lens copies), nor for a value wheel
  // turning: neither adds a control, and the walk only draws maps by control size)
  const wheelIn = r => { const e = r.target.nodeType === 1 ? r.target : r.target.parentElement; return !!e && !!e.closest(".wheel"); };
  const mo = new MutationObserver(recs => { if (!recs.every(r => glassOwns(r) || wheelIn(r))) liquidWarm(); });
  ["list", "tabs", "pickGrid", "dlgBox"].forEach(id => { const e = $(id); if (e) mo.observe(e, { childList: true, subtree: true }); });
  const bar = document.querySelector(".appbar"); if (bar) mo.observe(bar, { childList: true, subtree: true });
  mo.observe($("phone"), { attributes: true, attributeFilter: ["data-gt", "class"] });
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ABERR, liquidTier, liquidGlide, TAB_GLASS_HOLD, liquidTapSwitch, liquidCancel };
expose({ SWELL: () => SWELL, BTN_SWELL: () => BTN_SWELL, TAB_PILL_SWELL: () => TAB_PILL_SWELL, BTN_BEND: () => BTN_BEND,
  TAB_SWELL: () => TAB_SWELL, PRESS_MS: () => PRESS_MS, RELEASE_MS: () => RELEASE_MS, WARP_PX: () => WARP_PX,
  SPREAD_PX: () => SPREAD_PX, WARP_Y: () => WARP_Y, RIM_BAND: () => RIM_BAND, WORD_GAP: () => WORD_GAP,
  CLEAR: () => CLEAR, TAB_CLEAR: () => TAB_CLEAR, TAB_RIM: () => TAB_RIM, SLIDE_W: () => SLIDE_W,
  ARRIVE_HOLD: () => ARRIVE_HOLD, STEP_MAX: () => STEP_MAX, GROW_PX: () => GROW_PX, ABERR: () => ABERR,
  EDGE_ZONE: () => EDGE_ZONE, EDGE_SPEED: () => EDGE_SPEED, EDGE_HOLD: () => EDGE_HOLD, BTN_DRAG: () => BTN_DRAG,
  LIQUID_CTL: () => LIQUID_CTL, LOOK_PROPS: () => LOOK_PROPS, liquidTier: () => liquidTier,
  liquidWarmOn: () => liquidWarmOn, LR: () => LR, lsdf: () => lsdf, liquidMaps: () => liquidMaps, lqKeep: () => lqKeep,
  lqBendMap: () => lqBendMap, lqCapMaps: () => lqCapMaps, lqDecoded: () => lqDecoded, lt7Find: () => lt7Find,
  liquidKind: () => liquidKind, lrgb: () => lrgb, lmix: () => lmix, lzCache: () => lzCache, lzoom: () => lzoom,
  lrel: () => lrel, lmid: () => lmid, ltxt: () => ltxt, lqWordInset: () => lqWordInset, lqFillRect: () => lqFillRect,
  lqRects: () => lqRects, lqRightNow: () => lqRightNow, lqPicked: () => lqPicked, liquidN: () => liquidN,
  liquidFilter: () => liquidFilter, lqUnpick: () => lqUnpick, lqRestore: () => lqRestore, lqLookMemo: () => lqLookMemo,
  lqLookSig: () => lqLookSig, lqRealLook: () => lqRealLook, lqStyle: () => lqStyle, lqPlace: () => lqPlace,
  lqZoomEl: () => lqZoomEl, ZOOM_ON: () => ZOOM_ON, ZOOM_OFF: () => ZOOM_OFF, lqZoom: () => lqZoom,
  lqBind: () => lqBind, liquidSessions: () => liquidSessions, liquidRaf: () => liquidRaf,
  lqSessionOf: () => lqSessionOf, liquidStart: () => liquidStart, liquidMove: () => liquidMove, lqHome: () => lqHome,
  liquidUp: () => liquidUp, lqPick: () => lqPick, lqRelease: () => lqRelease, lqRebind: () => lqRebind,
  lqSettle: () => lqSettle, lqGone: () => lqGone, liquidPress: () => liquidPress, lqSpring: () => lqSpring,
  lqEdgeScroll: () => lqEdgeScroll, liquidFrame: () => liquidFrame, lqDraw: () => lqDraw, lqAttr: () => lqAttr,
  lqAttrs: () => lqAttrs, liquidLand: () => liquidLand, lqFinish: () => lqFinish, liquidEnd: () => liquidEnd,
  liquidGlide: () => liquidGlide, lqPressed: () => lqPressed, liquidClickOk: () => liquidClickOk,
  TAP_SLOP_MS: () => TAP_SLOP_MS, TAB_GLASS_HOLD: () => TAB_GLASS_HOLD, lqScrolls: () => lqScrolls,
  lqWait: () => lqWait, lqWaitStop: () => lqWaitStop, quickSwitch: () => quickSwitch,
  liquidTapSwitch: () => liquidTapSwitch, lqQuickTap: () => lqQuickTap, lqBegin: () => lqBegin,
  liquidCancel: () => liquidCancel, liquidHold: () => liquidHold, liquidWarmT: () => liquidWarmT,
  liquidWarm: () => liquidWarm },
  { lqBendMap: v => (lqBendMap = v), lqCapMaps: v => (lqCapMaps = v), lqDecoded: v => (lqDecoded = v),
  lt7Find: v => (lt7Find = v), liquidKind: v => (liquidKind = v), lqFillRect: v => (lqFillRect = v),
  lqRects: v => (lqRects = v), lqPicked: v => (lqPicked = v), liquidN: v => (liquidN = v),
  liquidFilter: v => (liquidFilter = v), lqUnpick: v => (lqUnpick = v), lqRestore: v => (lqRestore = v),
  lqLookSig: v => (lqLookSig = v), lqRealLook: v => (lqRealLook = v), lqStyle: v => (lqStyle = v),
  lqPlace: v => (lqPlace = v), lqZoom: v => (lqZoom = v), lqBind: v => (lqBind = v), liquidRaf: v => (liquidRaf = v),
  lqSessionOf: v => (lqSessionOf = v), liquidStart: v => (liquidStart = v), liquidMove: v => (liquidMove = v),
  lqHome: v => (lqHome = v), liquidUp: v => (liquidUp = v), lqPick: v => (lqPick = v), lqRelease: v => (lqRelease = v),
  lqRebind: v => (lqRebind = v), lqSettle: v => (lqSettle = v), lqGone: v => (lqGone = v),
  liquidPress: v => (liquidPress = v), lqSpring: v => (lqSpring = v), lqEdgeScroll: v => (lqEdgeScroll = v),
  liquidFrame: v => (liquidFrame = v), lqDraw: v => (lqDraw = v), lqAttr: v => (lqAttr = v),
  lqAttrs: v => (lqAttrs = v), liquidLand: v => (liquidLand = v), lqFinish: v => (lqFinish = v),
  liquidEnd: v => (liquidEnd = v), liquidGlide: v => (liquidGlide = v), lqPressed: v => (lqPressed = v),
  liquidClickOk: v => (liquidClickOk = v), lqWait: v => (lqWait = v), lqWaitStop: v => (lqWaitStop = v),
  quickSwitch: v => (quickSwitch = v), liquidTapSwitch: v => (liquidTapSwitch = v), lqQuickTap: v => (lqQuickTap = v),
  lqBegin: v => (lqBegin = v), liquidCancel: v => (liquidCancel = v), liquidHold: v => (liquidHold = v),
  liquidWarmT: v => (liquidWarmT = v), liquidWarm: v => (liquidWarm = v) });
