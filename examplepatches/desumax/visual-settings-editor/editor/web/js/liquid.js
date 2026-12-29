"use strict";
// ---------- Liquid glass press (Glass design) ----------
// the Glass design's choices answer a press like HushFeed's "Liquid glass when held"
// (github.com/SysAdminDoc/HushFeed: GlassLens.java TAB_SHADER, SeeThroughBottomBar.java LIQUID_*, GlassEdgeLight.java),
// tried in a demo first and then made the only glass motion of these controls. How the glass itself is drawn (the bent
// words, the highlights, the lit rim) is Morphe's own liquid glass shader since Dec 27 (morpheglass.js; it replaced
// an SVG filter over a copy of the control).
// A press swells a glass pill over the picked part (SWELL, PRESS_MS) and it moves on to the finger from where it was
// (a spring, lqSpring); the words under it grow toward its middle (TAB_SWELL) and bend toward its rim with red and blue
// apart; its rim splits red and blue as strongly as the press; its
// fill clears 40% (CLEAR; the tabs' white pill 78% and its light at 60%, TAB_CLEAR and TAB_RIM: it reads
// clearer and less frosted while it moves). Let go (or a plain tap once the glass has reached the tapped part, ARRIVE_HOLD later),
// the part under the glass's middle is picked, and the glass shrinks back on a wobbling spring (RELEASE_MS,
// from·e^-4t·cos 2.5πt) into the part's own place and look, then hands over in one frame (at rest it is drawn
// exactly as the part). Held, it can be slid along the control.
// Controls: the two-way toggles (.lt7), the tabs, option pills, Original / Morphe, the menu's Settings design
// selector (.seg3), the top bar buttons and the dropdown pills (.selbtn; a press only: their own action runs at once).
// Device levels (glass.css data-gt, layout.js glassTierApply, lowered for good by glassJudge's frame watch): Full
// glass looks through the shader five times at the rim (red to blue apart); Light glass once (no colour split in the
// words); Flat glass keeps only what the compositor moves (the swell, the slide, the wobble, the CSS rim): no canvas.
// Reduced motion: no glass motion at all (as every glide).
import "./layout.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $ } from "./dom.js";
import { isMove } from "./motion.js";
import { GLIDE_REDUCED, TOGGLE_PACE } from "./list-glide.js";
import { glassGL, glassWarm } from "./morpheglass.js";
import { theme, GLASS_LOOK_PROPS, glassStyled, liquidSoon, glassSample, ytDark } from "./layout.js";

// (the tabs' pill swells 15 % less than the other parts' glass)
const SWELL = .3, BTN_SWELL = .22, TAB_PILL_SWELL = SWELL * .85, TAB_SWELL = .21, PRESS_MS = 150, RELEASE_MS = 480,
  CLEAR = .4, TAB_CLEAR = .78, TAB_RIM = .6, SLIDE_W = 34, ARRIVE_HOLD = 40, STEP_MAX = 25, GROW_PX = 7.5, ABERR = .9, EDGE_ZONE = 44, EDGE_SPEED = 520, EDGE_HOLD = 200, BTN_DRAG = .22;
// The rim's light: Morphe's sliding lens at full strength (LiquidGlassTabLens; the band in parts of the glass's height)
const LENS_BAND = .72, LENS_GLOSS = .92, LENS_SAT = 1.24;
// The words' bend, CSS px: sideways it grows over WARP_BAND toward the rim, counted from where the words end (lqInset),
// up and down over the whole height, WARP_Y as far; WARP_MOST: at most this share of the way it grows over (past .5 words
// read backwards). WARP_SPLIT: how much further blue goes than green, and red less.
const WARP_PX = 12, WARP_Y = .6, WARP_BAND = 30, WARP_MOST = .42, WARP_SPLIT = .2, WORD_GAP = 6, BTN_BEND = 1.5; // (the buttons' glass bends 1.5 times as far)
const LIQUID_CTL = ".lt7, .tabs7, .ctl.optgrid, .appbar .seg, .seg3, .appbar .iconbtn, #secPill, .selbtn, .kidbtn:not(.kidin)";
const LOOK_PROPS = GLASS_LOOK_PROPS;
// the device level the glass runs at: 2 Full, 1 Light, 0 Flat; -1 no liquid glass (another design, reduced motion)
const liquidTier = () => theme === "glass" && !GLIDE_REDUCED.matches ? +($("phone").dataset.gt || 0) : -1;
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
  if (box.matches(".ctl.optgrid")) { const k = box.querySelector(".opt")?.dataset.set, pop = !!box.closest("#dlgBox"); return { name: "pills", find: () => [...document.querySelectorAll(`.opt[data-set="${CSS.escape(k || "")}"]`)].map(o => o.closest(".ctl.optgrid")).find(g => g && g.offsetParent && !!g.closest("#dlgBox") === pop), items: b => [...b.querySelectorAll(":scope > .opt")], fill: b => b.querySelector(':scope > .opt[aria-pressed="true"]'), look: "unpick", inset: true }; }
  if (box.matches(".appbar .seg")) return { name: "seg", find: () => document.querySelector(".appbar .seg"), items: b => [...b.querySelectorAll(":scope > button")], fill: b => b.querySelector(':scope > button[aria-pressed="true"]'), pseudo: "::before", look: "pseudo" };
  if (box.matches(".seg3")) { const k = box.dataset.seg; return { name: "seg3", find: () => [...document.querySelectorAll(`.seg3[data-seg="${CSS.escape(k || "")}"]`)].find(e => e.offsetParent), items: b => [...b.querySelectorAll(":scope > button")], fill: b => b.querySelector(":scope > i.seg3-th"), picked: b => b.querySelector(':scope > button[aria-checked="true"]'), look: "thumb", keepSize: true }; }
  if (box.matches(".selbtn")) { const a = box.dataset.selbtn != null ? "selbtn" : box.dataset.ordbtn != null ? "ordbtn" : "txtbtn", k = box.dataset[a], scope = box.closest("#dlgBox") ? "#dlgBox" : "#list";
    return { name: "button", find: () => k != null ? document.querySelector(`${scope} .selbtn[data-${a}="${CSS.escape(k)}"]`) || box : box, items: b => [...b.children].filter(e => !e.matches(".lqbub, .lqgl")), fill: b => b, look: "clear", single: true, grow: GROW_PX }; }
  // the small numbered sub-settings pill beside a title (its lock when the setting is off): a press, as the top bar's
  // buttons ("the small one where the child settings are numbered")
  if (box.matches(".kidbtn")) { const a = box.dataset.kidtoggle != null ? "kidtoggle" : "kidpeek", k = box.dataset[a];
    return { name: "button", find: () => k != null ? document.querySelector(`#list .kidbtn[data-${a}="${CSS.escape(k)}"]`) || document.querySelector(`#list [data-row="${CSS.escape(k)}"] .kidbtn:not(.kidin)`) || box : box, items: b => [...b.children].filter(e => !e.matches(".lqbub, .lqgl")), fill: b => b, look: "clear", single: true }; }
  if (box.matches(".appbar .iconbtn, #secPill")) { const id = box.id; return { name: "button", find: () => id ? $(id) : box, items: b => [...b.children].filter(e => !e.matches(".lqbub, .lqgl")), fill: b => b, look: "clear", single: true }; }
  return null;
}
// the phone's scale at this control (the web preview scales the phone to the window): from the used width, not
// offsetWidth, whose whole pixels put the glass a fraction off across a long row; read at most every 400 ms per control
const lzCache = new WeakMap();
const lzoom = b => { const c = lzCache.get(b), now = performance.now(); if (c && now - c[0] < 400) return c[1];
  const cs = getComputedStyle(b), w = parseFloat(cs.width) + (cs.boxSizing === "border-box" ? 0 : parseFloat(cs.paddingLeft) + parseFloat(cs.paddingRight) + parseFloat(cs.borderLeftWidth) + parseFloat(cs.borderRightWidth));
  const k = b.getBoundingClientRect().width / (w || b.offsetWidth || 1) || 1; lzCache.set(b, [now, k]); return k; };
// el's box in b's own coordinates (its padding box, scrolled), where the glass is placed
const lrel = (b, el) => { const k = lzoom(b), br = b.getBoundingClientRect(), r = el.getBoundingClientRect(); return { x: (r.left - br.left) / k - b.clientLeft + b.scrollLeft, y: (r.top - br.top) / k - b.clientTop + b.scrollTop, w: r.width / k, h: r.height / k }; };
// how far the words of a tab or an option pill end from its rim, the closest one's (one glass serves the whole row)
const lqWordInset = its => { let g = Infinity; for (const e of its) { const rg = document.createRange(); rg.selectNodeContents(e); const a = e.getBoundingClientRect(), t = rg.getBoundingClientRect(), k = a.width / (e.offsetWidth || 1) || 1; if (t.width) g = Math.min(g, (t.left - a.left) / k, (a.right - t.right) / k); } return g === Infinity ? 0 : Math.max(0, g - WORD_GAP); };
const lmid = q => q.x + q.w / 2;
const ltxt = el => [el, ...el.querySelectorAll("*")].find(x => [...x.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) || el;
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
function lqRects(s) { const now = performance.now(); if (!s.rects || now - s.rectsAt > 250) { s.rects = s.items.map(e => lrel(s.box, e)); s.rectsAt = now; s.words = []; } return s.rects; }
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
  const look = LOOK_PROPS.map(p => cs ? cs.getPropertyValue(p) : p === "background-color" || p === "border-color" ? "transparent" : "none"); // (all read before the first is set: a computed style is live, each read after a write worked the page's styles out again)
  p0?.remove();
  LOOK_PROPS.forEach((p, i) => el.style.setProperty(p, look[i], "important"));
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
// ---- the words' picture ----
// The shader bends a picture of the words: text and icons alone, no fills (the glass lies over the control's own). It is
// drawn on the screen's own pixels, so unbent words look exactly as the control's, and only again when something in it
// changed. Under the glass, and only there, the control's own words are hidden (.lensin).
// how large the page's own whole pixel is, in the screen's: 1 on a phone (it lays text out in screen pixels), the
// device scale where the page is only drawn larger (Playwright's phones). Text starts on whole ones, its ascent is whole too
let lqUnitAt = [0, 1];
function lqUnit() {
  const D = devicePixelRatio; if (lqUnitAt[0] === D) return lqUnitAt[1];
  const e = document.createElement("i"); e.style.cssText = `position:fixed;visibility:hidden;border-top:${(D + 1) / D}px solid`; document.body.append(e);
  const u = parseFloat(getComputedStyle(e).borderTopWidth) === 1 ? D : 1; e.remove(); lqUnitAt = [D, u]; return u;
}
// A card with a layer of its own (will-change: transform) is drawn from the nearest whole pixel, everything in it moved
// along: how far, down and across, in the screen's pixels (else the glass's words stood a pixel above the control's)
function lqSnap(s, D) {
  if (s.layer === undefined) { let e = s.box; while (e && !getComputedStyle(e).willChange.includes("transform")) e = e.parentElement; s.layer = e; }
  if (!s.layer) return [0, 0];
  const r = s.layer.getBoundingClientRect(), u = lqUnit(), off = v => Math.round(v * D / u) * u - v * D; return [off(r.left), off(r.top)];
}
// what item i shows: its lines of text and its icons' shapes, each with a live style to read its colour from
function lqWords(s, e) {
  const D = devicePixelRatio, br = s.box.getBoundingClientRect(), z = D * lzoom(s.box), ox = br.left * D - s.box.scrollLeft * z, oy = br.top * D - s.box.scrollTop * z, out = [];
  // (kept from the first reading: the glass hides the icons it draws by their opacity)
  const alpha = el => { let a = s.alphas.get(el); if (a === undefined) { a = +getComputedStyle(el).opacity; if (el !== e) a *= alpha(el.parentElement); s.alphas.set(el, a); } return a; };
  const w = document.createTreeWalker(e, NodeFilter.SHOW_TEXT | NodeFilter.SHOW_ELEMENT, n => n.nodeType === 1 && n.matches("glide-layer, .glayer, .lk7, defs, clipPath, mask") ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_ACCEPT);
  for (let n = w.currentNode; n; n = w.nextNode()) {
    if (n.nodeType === 1) {
      if (!(n instanceof SVGGeometryElement)) continue;
      const cs = getComputedStyle(n), num = k => n[k].baseVal.value; let path;
      if (n.tagName === "path") path = new Path2D(n.getAttribute("d"));
      else { path = new Path2D(); if (n.tagName === "circle") path.arc(num("cx"), num("cy"), num("r"), 0, 7); else if (n.tagName === "rect") path.roundRect(num("x"), num("y"), num("width"), num("height"), num("rx")); else continue; }
      out.push({ n, path, cs, a: alpha(n) }); continue;
    }
    if (!n.data.trim()) continue;
    const el = n.parentElement, cs = getComputedStyle(el), rg = document.createRange(), lines = [];
    rg.selectNodeContents(n);
    if (rg.getClientRects().length < 2) lines.push([n.data, rg.getBoundingClientRect()]);
    else for (let i = 0; i < n.length; i++) { // (a label on two lines: cut where its letters step down)
      rg.setStart(n, i); rg.setEnd(n, i + 1); const r = rg.getBoundingClientRect(), l = lines[lines.length - 1]; if (!r.width) continue;
      if (l && Math.abs(l[1].top - r.top) < 2) l[0] += n.data[i]; else lines.push([n.data[i], r]); }
    const cut = cs.textOverflow === "ellipsis" && el.scrollWidth > el.clientWidth ? el.getBoundingClientRect().right : 0;
    for (const [t, r] of lines) if (r.width) { const str = t.replace(/\s+/g, " ").trim();
      out.push({ str: cs.textTransform === "uppercase" ? str.toUpperCase() : str, x: r.left * D - ox, y: r.top * D - oy, max: cut ? (cut - r.left) * D : 0, cs, a: alpha(el),
        fs: parseFloat(cs.fontSize) * D, font: [`${cs.fontStyle} ${cs.fontWeight}`, cs.fontFamily], ls: (parseFloat(cs.letterSpacing) || 0) * D + "px" }); }
  }
  return out;
}
// draws the words of the items in show into the glass's picture, if they changed; returns where the picture starts, its
// scale and, for words on their way to another colour (cols: from, to), where the picture holds them in
// that one, a second time: the shader mixes the two, so a fade needs no new picture. F: this frame's numbers (lqDraw)
function lqPaint(s, show, cols, F) {
  const { D, z, X, Y } = F, G = s.gl, c = G.ink;
  let x0 = Infinity, y0 = Infinity, x1 = -Infinity, y1 = -Infinity;
  for (const i of show) { const q = F.R[i]; x0 = Math.min(x0, q.x); y0 = Math.min(y0, q.y); x1 = Math.max(x1, q.x + q.w); y1 = Math.max(y1, q.y + q.h); }
  x0 = Math.floor(x0 * z) - 6; y0 = Math.floor(y0 * z) - 6; const w = Math.ceil(x1 * z) + 6 - x0, h = Math.ceil(y1 * z) + 6 - y0;
  // (bent words on a computer's coarse pixels: drawn twice as fine)
  const ss = D < 2 && s.p > .3 ? 2 : 1, fx = X - Math.floor(X), fy = Y - Math.floor(Y), u = lqUnit();
  const inks = show.map(i => s.words[i].map(p => p.path ? [p.cs.color, p.cs.fill, p.cs.stroke, F.ctm.get(p)] : cols[i]?.[0] || p.cs.color));
  const to = show.map(i => cols[i]?.[1]), rows = to.some(Boolean) ? Math.ceil(h * ss / 32) * 32 : 0;
  const sig = JSON.stringify([show, x0, y0, w, h, ss, Math.round(fx * 50), Math.round(fy * 50), Math.floor(Y) % u, s.wordsN, inks, to]);
  if (sig !== s.sig) {
    s.sig = sig;
    const pw = Math.ceil(w * ss / 32) * 32, ph = rows * 2 || Math.ceil(h * ss / 32) * 32;
    if (G.pic.width < pw || G.pic.height < ph) { G.pic.width = Math.max(G.pic.width, pw); G.pic.height = Math.max(G.pic.height, ph); }
    else { c.setTransform(1, 0, 0, 1, 0, 0); c.clearRect(0, 0, G.pic.width, G.pic.height); }
    for (const down of rows ? [0, rows] : [0]) show.forEach((i, j) => s.words[i].forEach((p, m) => {
      c.globalAlpha = p.a;
      if (p.path) {
        const [, fill, stroke, t] = inks[j][m], paint = v => v.startsWith("url") ? p.cs.color : v; if (!t) return;
        c.setTransform(t[0] * ss, t[1] * ss, t[2] * ss, t[3] * ss, (t[4] + fx - x0) * ss, (t[5] + fy - y0) * ss + down);
        if (fill !== "none") { c.fillStyle = paint(fill); c.fill(p.path, p.cs.fillRule); }
        if (stroke !== "none") { c.strokeStyle = paint(stroke); c.lineWidth = parseFloat(p.cs.strokeWidth); c.lineCap = p.cs.strokeLinecap; c.lineJoin = p.cs.strokeLinejoin; c.stroke(p.path); }
        return;
      }
      const k = z / D; c.setTransform(k * ss, 0, 0, k * ss, (p.x + fx - x0) * ss, (Math.round((p.y + Y) / u) * u - Math.floor(Y) - y0) * ss + down);
      if (p.up === undefined) { c.font = `${p.font[0]} ${p.fs / u}px ${p.font[1]}`; p.up = Math.round(c.measureText("x").fontBoundingBoxAscent) * u; }
      c.font = `${p.font[0]} ${p.fs}px ${p.font[1]}`; c.letterSpacing = p.ls; c.fillStyle = down && to[j] || inks[j][m];
      if (p.max && c.measureText(p.str).width * k > p.max) { let t = p.str; while (t && c.measureText(t + "…").width * k > p.max) t = t.slice(0, -1); p.str = t + "…"; p.max = 0; }
      c.fillText(p.str, 0, p.up);
    }));
    G.words();
  }
  return [x0, y0, ss, rows];
}
// how tall item i's words are together, in screen pixels
function lqTall(s, i) { const l = (s.words[i] || []).filter(p => p.str); return l.length ? Math.max(...l.map(p => p.y + p.fs)) - Math.min(...l.map(p => p.y)) : 0; }
// The colour of item i's words, the one they rest in: a pick makes them ease to their new colour (CSS, .3 s) while the
// glass flies over them, and mixed with the glass's own fade both words of a toggle passed through the ground's shade,
// so in light mode the text went out and came back on every quick tap.
function lqInk(s, i) {
  let t = s.txts.get(s.items[i]); if (!t) s.txts.set(s.items[i], t = ltxt(s.items[i]));
  let c = getComputedStyle(t).color;
  if (c !== s.seen[i]) { for (const a of s.items[i].getAnimations({ subtree: true })) if (a.transitionProperty === "color") a.finish(); c = s.seen[i] = getComputedStyle(t).color; }
  return c;
}
// the glass in the control and the part drawn unpicked under it; from Light glass up, Morphe's glass over both
function lqBind(s) {
  const b = s.box; b.classList.add("lqhold"); if (s.kind.single) b.classList.add("lqbtn"); b.classList.toggle("lqflat", !s.gl);
  const fill = s.kind.fill(b); s.fillEl = fill; s.cleared = null; lqUnpick(s, fill);
  if (s.bub.parentElement !== b) b.appendChild(s.bub);
  s.items = s.kind.items(b); s.rects = null; s.layer = undefined; s.words = []; s.wordsN = (s.wordsN || 0) + 1; s.on = s.items.map(() => false); s.txts = new Map(); s.seen = [];
  if (!s.gl) return;
  // (the picked words' colour is noted before the pick changes it)
  if (!s.kind.single) { const i = s.kind.name === "switch" ? +(b.dataset.at === "r") : s.items.indexOf(lqPicked(s)); if (i >= 0) { s.inks[i] = lqInk(s, i); s.lit ??= i; } }
  // (a row that scrolls: the canvas never reaches past its tabs, or the row would scroll further)
  if (s.kind.edgeScroll) { const l = s.items[s.items.length - 1], q = l && lrel(b, l); s.room = q ? [Math.max(b.clientWidth, q.x + q.w), b.clientHeight] : null; }
  s.at = ""; s.gl.cv.style.visibility = "hidden"; b.appendChild(s.gl.cv); b.classList.add("lensing");
}
// the graphics side took the canvas away in the middle of a press: the glass goes on as Flat
function lqGLGone(s) { s.gl.release(); s.gl = null; s.box.classList.remove("lensing"); s.items.forEach(e => e.classList.remove("lensin")); s.box.classList.add("lqflat"); }
// ---- sessions: one glass per control ----
const liquidSessions = new Set();
let liquidRaf = 0;
function lqSessionOf(box, kind) { for (const s of liquidSessions) if (s.box === box || (s.kind.name === kind.name && s.kind.find() === box)) return s; return null; }
function liquidStart(box, kind, from) {
  const tier = liquidTier(), fill = kind.fill(box); if (!fill) return null;
  const s = { box, kind, tier, gl: tier > 0 ? glassGL() : null, alphas: new Map(), inks: [], held: true, change: performance.now(), from: 0, p: 0, last: performance.now(), done: [], items: [], lookN: 0, goneN: 2 };
  const rest = lqFillRect(s, fill), r0 = from || rest;
  const bub = s.bub = document.createElement("div"); bub.className = "lqbub"; bub.setAttribute("aria-hidden", "true"); bub.innerHTML = "<b></b><b class=lqrim></b>";
  Object.assign(s, { cx: lmid(r0), cy: r0.y + r0.h / 2, w: r0.w, h: r0.h, tx: lmid(r0), ty: r0.y + r0.h / 2, tw: r0.w, th: r0.h });
  lqStyle(s, fill); s.radius = Math.min(s.radius, rest.w / 2, rest.h / 2); s.mw = rest.w; s.mh = rest.h;
  lqBind(s);
  const its = s.items; s.inset = kind.inset ? lqWordInset(its) : 0;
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
  if (b.inert) return false; // (the tabs take no tap while the preview grows to its new height, select.js, and are in view all the time: the tapped tab's glass was cut short there)
  // covered: its middle and both ends, kept inside the control's own box (a long tab row clips its far tabs), all
  // under something else (a small floating button over one end leaves it). A dialog does not count (its scrim, or the popup
  // growing out of the button): the glass of a button that opened one plays on under it (the Reset
  // button's glass was cut short as its popup opened, and its press looked too quick)
  const br = b.getBoundingClientRect(), k = lzoom(b), cl = (v, lo, hi) => Math.max(lo + 2, Math.min(hi - 2, v));
  const y = cl(br.top + (s.cy - b.scrollTop + b.clientTop) * k, br.top, br.bottom);
  for (const dx of [0, -.35, .35]) {
    const x = cl(br.left + (s.cx + dx * s.w - b.scrollLeft + b.clientLeft) * k, br.left, br.right);
    if (x < 0 || y < 0 || x >= innerWidth || y >= innerHeight) return false;
    const hit = document.elementFromPoint(x, y); if (!hit || b.contains(hit) || hit.closest("#dlg")) return false;
  }
  return true;
}
function liquidPress(el, held, from) {
  if (held) { if (el >= PRESS_MS) return 1; const rest = 1 - Math.max(0, el) / PRESS_MS; return from + (1 - from) * (1 - rest * rest); }
  if (el >= RELEASE_MS) return 0; const t = Math.max(0, el) / RELEASE_MS; return from * Math.exp(-4 * t) * Math.cos(2.5 * Math.PI * t);
}
// The glass moves on a critically damped spring (it jumped toward the finger on the press, the fastest
// at its very start, and read as starting there): it sets off from where it was, at rest, speeds up and settles
// without overshooting. SLIDE_W: its stiffness (about 240 ms across a tab row, as quick as the round 1 slide).
function lqSpring(s, k, to, dt) {
  let x = s[k], v = s["v" + k] || 0;
  for (let r = dt; r > 0; r -= 4) { const h = Math.min(4, r) / 1000; v += (SLIDE_W * SLIDE_W * (to - x) - 2 * SLIDE_W * v) * h; x += v * h; }
  if (Math.abs(to - x) < .001 && Math.abs(v) < .05) { x = to; v = 0; } // (at rest exactly: a glass held still then needs no drawing)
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
    s.p = liquidPress((now - s.change) * pace, s.held, s.from);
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
    if (!s.held && now - s.change >= RELEASE_MS / pace && Math.abs(s.tx - s.cx) < .3 && Math.abs(s.ty - s.cy) < .3 && Math.abs(s.tw - s.w) < .3 && (!s.redrawnAt || now - s.redrawnAt > 200)) liquidLand(s);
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
  if (s.gl?.lost) lqGLGone(s);
  const G = s.gl; let F = null, show = null, cols = null, pic = null, fade = 0;
  if (G) {
    const D = devicePixelRatio, z = D * lzoom(b), br = b.getBoundingClientRect();
    // only the words the glass is over are drawn by it; the others stay the control's own (Nov 30: the next and previous
    // tabs changed too when a whole row went through the filter)
    // (X, Y: where the control's content starts on the screen, R: its items, both in the units of their names)
    const [ox, oy] = lqSnap(s, D);
    F = { D, z, X: br.left * D + ox - b.scrollLeft * z, Y: br.top * D + oy - b.scrollTop * z, R: lqRects(s), ctm: new Map(), cl: b.clientLeft, ct: b.clientTop, bw: b.clientWidth, dark: ytDark() };
    const x0 = s.cx - w * sx / 2 - 2, x1 = s.cx + w * sx / 2 + 2, y0 = s.cy - h * sy / 2 - 2, y1 = s.cy + h * sy / 2 + 2, { cl, ct } = F;
    F.R = F.R.map(q => ({ x: q.x + cl, y: q.y + ct, w: q.w, h: q.h }));
    show = s.items.map((e, i) => i).filter(i => { const q = s.rects[i]; return s.kind.single || q.x < x1 && q.x + q.w > x0 && q.y < y1 && q.y + q.h > y0; });
    for (const i of show) { s.words[i] ||= lqWords(s, s.items[i]);
      for (const p of s.words[i]) if (p.path) { const m = p.n.getScreenCTM(); F.ctm.set(p, m && [m.a * D, m.b * D, m.c * D, m.d * D, m.e * D + ox - F.X, m.f * D + oy - F.Y].map(v => +v.toFixed(2))); } }
    // the words under the resting glass wear the picked colour, and fade to the plain one as the glass is pressed (its
    // fill clears) or leaves them; the words it comes to stay plain until it settles on them. Every colour is read from
    // the control itself each frame, so after a pick the words already carry the new state's colours.
    // (the picture is painted here, before the writes: it reads the words' colours)
    cols = [];
    if (!s.kind.single) { for (const i of show) lqInk(s, i);
      const pk = s.kind.name === "switch" ? +(b.dataset.at === "r") : s.items.indexOf(lqPicked(s)), pl = s.items.findIndex((e, i) => i !== pk), near = i => Math.min(1, 1.1 - Math.abs(lmid(s.rects[i]) - s.cx) / (w * sx) - Math.abs(s.rects[i].y + s.rects[i].h / 2 - s.cy) / (h * sy));
      if (show.length && pk >= 0 && pl >= 0) { s.inks[pk] = lqInk(s, pk); const plain = lqInk(s, pl);
        const at = show.reduce((a, i) => near(i) > near(a) ? i : a, show[0]);
        // (s.lit: the word that wears the picked colour, the next one only once the press lets go over it)
        if (P < s.wasP) s.lit = at; s.wasP = P; fade = 1 - (1 - P) * Math.max(0, near(at));
        for (const i of show) { const to = i === pk ? plain : lqInk(s, i), from = i === at && i === s.lit && s.inks[i] || to; if (from !== to || i === pk) cols[i] = [from, to]; } } }
    pic = lqPaint(s, show, cols, F);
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
  // Flat glass: the glass alone, its lit rim (CSS, at the glass's real size) as strong as the press, so at rest the glass
  // is exactly the part
  if (!G) { bub.lastChild.style.opacity = Math.min(1, P * 1.4 * (s.kind.rim ?? 1)).toFixed(3); return; }
  s.items.forEach((e, i) => { const on = show.includes(i); if (on !== s.on[i]) { s.on[i] = on; e.classList.toggle("lensin", on); } });
  // the canvas: the glass and the words it shows, on whole screen pixels
  const { D, z, X, Y, R, cl, ct, bw } = F, [px, py, ss, rows] = pic, gx = (s.cx + cl - w * sx / 2) * z, gy = (s.cy + ct - h * sy / 2) * z, gw = w * sx * z, gh = h * sy * z;
  let x0 = gx - 3, y0 = gy - 3, x1 = gx + gw + 3, y1 = gy + gh + 3;
  for (const i of show) { const q = R[i]; x0 = Math.min(x0, q.x * z); y0 = Math.min(y0, q.y * z); x1 = Math.max(x1, (q.x + q.w) * z); y1 = Math.max(y1, (q.y + q.h) * z); }
  const fx = X - Math.floor(X), fy = Y - Math.floor(Y), room = s.room && [Math.floor(s.room[0] * z), Math.floor(s.room[1] * z)]; // (whole pixels of the screen are whole numbers plus -fx, -fy here)
  x0 = Math.floor(x0 + fx); y0 = Math.floor(y0 + fy); let cw = Math.ceil((x1 + fx - x0) / 32) * 32, ch = Math.ceil((y1 + fy - y0) / 32) * 32;
  // (as large from its first frame as the press will need it: the whole control and the full swell)
  const full = v => (g || sw * v) * z / 2 + 3, right = (cl + bw) * z + full(w);
  const first = !s.sized; s.sized = true;
  if (first) { cw = Math.max(cw, Math.ceil((bw * z + 2 * full(w)) / 32) * 32); ch = Math.max(ch, Math.ceil((h * z + 2 * full(h)) / 32) * 32); }
  if (room) { cw = Math.min(cw, room[0]); ch = Math.min(ch, room[1]); }
  G.fit(cw, ch, first);
  if (right > x1) x0 = Math.min(x0, Math.ceil(right) - G.cv.width);
  if (room) { x0 = Math.max(0, Math.min(x0, room[0] - G.cv.width)); y0 = Math.max(0, Math.min(y0, room[1] - G.cv.height)); }
  const k = s.kind.rim ?? 1, split = 1.6 * ABERR * P * z;
  // the words' bend, and how much the word the glass goes to grows about its own middle as the glass reaches it
  const ins = w / 2 - s.inset > 2 ? s.inset * sx * z : 0, band = Math.min(WARP_BAND * sc * z, gw / 2 - ins), far = WARP_PX * (s.kind.single ? BTN_BEND : 1) * sc * z;
  const warp = [Math.min(far, WARP_MOST * band) * P, Math.min(far * WARP_Y, WARP_MOST * gh / 2) * P, ins, band];
  let grow = [gx + gw / 2 + fx - x0, gy + gh / 2 + fy - y0, 1e4, P], growY = 1e4;
  if (!s.kind.single) { const off = q => Math.hypot(lmid(q) - cl - s.cx, q.y + q.h / 2 - ct - s.cy), [i, k] = R.map((q, i) => i).sort((a, b) => off(R[a]) - off(R[b])), q = R[i], d = off(q), e = k === undefined ? Infinity : off(R[k]);
    // (the word nearest the glass; halfway to the next one neither grows, so a slow drag passes from one to the other
    // without a step: Dec 28, "it appears to snap into a larger size")
    grow = [lmid(q) * z + fx - x0, (q.y + q.h / 2) * z + fy - y0, q.w / 2 * z, P * (e === Infinity ? 1 : (e - d) / (e + d || 1))]; growY = q.h / 2 * z;
    // two lines of words fill their pill: they grow and bend only as far as the glass has room for them
    const tall = lqTall(s, i) * z / D; if (tall > gh * .5) { warp[1] = Math.min(warp[1], Math.max(0, gh - tall) / 4 * P); grow[3] = Math.min(grow[3], Math.max(0, (gh - 2 * warp[1] - 4 * z) / tall - 1) / TAB_SWELL); } }
  grow[3] = 1 - 1 / (1 + TAB_SWELL * grow[3]);
  G.draw({ fade: rows && fade === 1 ? [0, rows, rows] : [rows && fade, rows, 0], page: [x0 - px, y0 - py, ss], origin: [gx + fx - x0, gy + fy - y0], size: [gw, gh], radius: Math.min(r * sc * z, gw / 2, gh / 2),
    warp, grow, growY, spread: s.tier > 1 ? WARP_SPLIT : 0, band: LENS_BAND * gh, gloss: LENS_GLOSS * k * P, rimScale: 1.5, saturation: LENS_SAT,
    isDark: F.dark ? 1 : 0, density: z, split: [split, .75 * ABERR * P, .8 * ABERR * P] });
  // (written only when it changed: most frames move the glass inside its canvas, not the canvas)
  const at = `width:${G.cv.width / z}px;height:${G.cv.height / z}px;transform:translate(${(x0 - fx) / z - cl}px,${(y0 - fy) / z - ct}px)`;
  if (at !== s.at) { s.at = at; G.cv.style.cssText = at; }
}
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
  const b = s.box; lqRestore(s.fillEl); s.bub.remove(); s.gl?.release(); s.gl = null;
  b.classList.remove("lqhold", "lensing", "lqbtn", "lqflat"); b.querySelectorAll(":scope > .lensin").forEach(e => e.classList.remove("lensin")); b.querySelectorAll(".lqhide").forEach(e => e.classList.remove("lqhide"));
  if (lqPressed && lqPressed.s === s) lqPressed = null;
  s.done.forEach(d => { try { d && d(false); } catch (e) { console.error(e); } });
}
// A change glideRun would glide (list-glide.js): in the Glass design these controls move by the glass instead. A change made
// by a press already has its glass (it carries on to the new part); a change from elsewhere (a key, the tutorial, the
// app) presses and lets go at once, from the old place. true: the glass took it.
function liquidGlide(box, f, t, o) {
  if (liquidTier() < 0 || !box.isConnected) return false;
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
  if (!box || box.closest("[disabled]") || !box.matches(".kidbtn") && box.closest(".dis, .off") || !$("phone").contains(box)) return;
  const kind = liquidKind(box); if (!kind) return;
  // a press on an option grid's empty room (the cell after its last pill, the gaps) is no press on a pill: the glass
  // stays where it is (Swipe overlay style: pressed to scroll in the empty fourth row's second cell, the
  // glass went there)
  if (kind.name === "pills" && !kind.items(box).some(i => i.contains(e.target))) return;
  const p = { box, kind, id: e.pointerId, x: e.clientX, y: e.clientY };
  // A finger on a setting's toggle or pills may be starting a scroll of the list: the glass waits TAP_SLOP_MS (Android's
  // tap timeout) before it shows, and a scroll in that time never wakes it (pressing and scrolling over
  // choice pills, the glass briefly went to the pill under the finger and came back). A lift in that time is a tap: the
  // glass starts then and plays it as usual.
  // The tab row scrolls sideways under the finger the same way: its glass waits until the finger has held still long
  // enough to drive the glass along the row (TAB_GLASS_HOLD, as press.js lets the row scroll until then), and a sideways
  // move in that time is the row's scroll (swiping the tab row, the glass jumped to the tab under the finger and
  // followed it for a moment, as if the tab were changing)
  const wait = e.pointerType === "mouse" ? 0 : kind.name === "tabs" ? TAB_GLASS_HOLD : kind.name === "pills" || kind.name === "switch" ? TAP_SLOP_MS : 0;
  if (wait) { lqWaitStop(); lqWait = { ...p, axis: kind.name === "tabs" ? "x" : "y", t: setTimeout(() => { const w = lqWait; lqWait = null; if (w) lqBegin(w); }, wait) }; return; }
  lqBegin(p);
}, true);
const TAP_SLOP_MS = 100, TAB_GLASS_HOLD = 200; // ms before a held finger drives the glass instead of scrolling the tab row
// a move along the way the finger's surroundings scroll (up and down for the list; sideways for the tab row)
const lqScrolls = (e, p) => { const a = Math.abs(e.clientX - p.x), b = Math.abs(e.clientY - p.y), [m, o] = p.axis === "x" ? [a, b] : [b, a]; return m > (p.axis === "x" ? 8 : 10) && m > o * 1.2; };
let lqWait = null;
function lqWaitStop() { if (lqWait) { clearTimeout(lqWait.t); lqWait = null; } }
function lqBegin({ box, kind, id, x, y }) {
  if (!box.isConnected) return;
  if (lqPressed && lqPressed.id !== id) liquidCancel(); // a second finger: the first one's glass lets go (only one is followed)
  let s = lqSessionOf(box, kind);
  if (s && !s.held && !s.settling) s = null;
  if (s) { s.held = true; s.from = s.p; s.change = performance.now(); s.letGo = false; s.picked = false; s.cancel = false; s.settling = false; s.downAt = performance.now(); s.moved = false; s.arrived = null; }
  else { s = liquidStart(box, kind); if (!s) return; }
  s.downX = x; lqPressed = { s, id, x, y };
  liquidMove(s, x, y);
}
addEventListener("pointermove", e => {
  if (lqWait && e.pointerId === lqWait.id) {
    if (lqScrolls(e, lqWait)) { lqWaitStop(); return; }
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
// ---- the shader, made ready while the screen is idle ----
let liquidWarmT = 0;
// something on screen is still moving (the glass, a fold, a screen growing in; the preview's own animation and endless
// ones do not count): work for later waits until it has landed (liquidWarm, app-post.js getReady)
const stillMoving = () => liquidSessions.size > 0 || $("phone").getAnimations({ subtree: true }).some(a =>
  a.playState === "running" && isFinite(a.effect?.getComputedTiming().endTime) && !a.effect.target?.closest("#stage"));
function liquidWarm() {
  if (liquidWarmT || liquidTier() < 1 || !window.requestIdleCallback) return;
  const step = () => {
    liquidWarmT = 0; if (liquidTier() < 1) return;
    if (document.querySelector(".editor")?._grow || document.documentElement.matches(".peekback, .cardgrow") || stillMoving()) { liquidWarmT = setTimeout(() => { liquidWarmT = requestIdleCallback(step, { timeout: 2000 }); }, 150); return; }
    glassWarm();
  };
  liquidWarmT = requestIdleCallback(step, { timeout: 2000 });
}
new MutationObserver(liquidWarm).observe($("phone"), { attributes: true, attributeFilter: ["data-gt"] });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { ABERR, liquidTier, liquidKind, liquidSessions, liquidStart, liquidEnd, liquidGlide, TAB_GLASS_HOLD,
  liquidCancel, stillMoving };
expose({ SWELL: () => SWELL, BTN_SWELL: () => BTN_SWELL, TAB_PILL_SWELL: () => TAB_PILL_SWELL,
  TAB_SWELL: () => TAB_SWELL, PRESS_MS: () => PRESS_MS, RELEASE_MS: () => RELEASE_MS, CLEAR: () => CLEAR,
  TAB_CLEAR: () => TAB_CLEAR, TAB_RIM: () => TAB_RIM, SLIDE_W: () => SLIDE_W, ARRIVE_HOLD: () => ARRIVE_HOLD,
  STEP_MAX: () => STEP_MAX, GROW_PX: () => GROW_PX, ABERR: () => ABERR, EDGE_ZONE: () => EDGE_ZONE,
  EDGE_SPEED: () => EDGE_SPEED, EDGE_HOLD: () => EDGE_HOLD, BTN_DRAG: () => BTN_DRAG, LENS_BAND: () => LENS_BAND,
  LENS_GLOSS: () => LENS_GLOSS, LENS_SAT: () => LENS_SAT, WARP_PX: () => WARP_PX, WARP_Y: () => WARP_Y,
  WARP_BAND: () => WARP_BAND, WARP_MOST: () => WARP_MOST, WARP_SPLIT: () => WARP_SPLIT, WORD_GAP: () => WORD_GAP,
  BTN_BEND: () => BTN_BEND, LIQUID_CTL: () => LIQUID_CTL, LOOK_PROPS: () => LOOK_PROPS, liquidTier: () => liquidTier,
  lt7Find: () => lt7Find, liquidKind: () => liquidKind, lzCache: () => lzCache, lzoom: () => lzoom, lrel: () => lrel,
  lqWordInset: () => lqWordInset, lmid: () => lmid, ltxt: () => ltxt, lqFillRect: () => lqFillRect,
  lqRects: () => lqRects, lqRightNow: () => lqRightNow, lqPicked: () => lqPicked, lqUnpick: () => lqUnpick,
  lqRestore: () => lqRestore, lqLookMemo: () => lqLookMemo, lqLookSig: () => lqLookSig, lqRealLook: () => lqRealLook,
  lqStyle: () => lqStyle, lqUnitAt: () => lqUnitAt, lqUnit: () => lqUnit, lqSnap: () => lqSnap, lqWords: () => lqWords,
  lqPaint: () => lqPaint, lqTall: () => lqTall, lqInk: () => lqInk, lqBind: () => lqBind, lqGLGone: () => lqGLGone,
  liquidSessions: () => liquidSessions, liquidRaf: () => liquidRaf, lqSessionOf: () => lqSessionOf,
  liquidStart: () => liquidStart, liquidMove: () => liquidMove, lqHome: () => lqHome, liquidUp: () => liquidUp,
  lqPick: () => lqPick, lqRelease: () => lqRelease, lqRebind: () => lqRebind, lqSettle: () => lqSettle,
  lqGone: () => lqGone, liquidPress: () => liquidPress, lqSpring: () => lqSpring, lqEdgeScroll: () => lqEdgeScroll,
  liquidFrame: () => liquidFrame, lqDraw: () => lqDraw, liquidLand: () => liquidLand, lqFinish: () => lqFinish,
  liquidEnd: () => liquidEnd, liquidGlide: () => liquidGlide, lqPressed: () => lqPressed,
  liquidClickOk: () => liquidClickOk, TAP_SLOP_MS: () => TAP_SLOP_MS, TAB_GLASS_HOLD: () => TAB_GLASS_HOLD,
  lqScrolls: () => lqScrolls, lqWait: () => lqWait, lqWaitStop: () => lqWaitStop, lqBegin: () => lqBegin,
  liquidCancel: () => liquidCancel, liquidHold: () => liquidHold, liquidWarmT: () => liquidWarmT,
  stillMoving: () => stillMoving, liquidWarm: () => liquidWarm },
  { lt7Find: v => (lt7Find = v), liquidKind: v => (liquidKind = v), lqFillRect: v => (lqFillRect = v),
  lqRects: v => (lqRects = v), lqPicked: v => (lqPicked = v), lqUnpick: v => (lqUnpick = v),
  lqRestore: v => (lqRestore = v), lqLookSig: v => (lqLookSig = v), lqRealLook: v => (lqRealLook = v),
  lqStyle: v => (lqStyle = v), lqUnitAt: v => (lqUnitAt = v), lqUnit: v => (lqUnit = v), lqSnap: v => (lqSnap = v),
  lqWords: v => (lqWords = v), lqPaint: v => (lqPaint = v), lqTall: v => (lqTall = v), lqInk: v => (lqInk = v),
  lqBind: v => (lqBind = v), lqGLGone: v => (lqGLGone = v), liquidRaf: v => (liquidRaf = v),
  lqSessionOf: v => (lqSessionOf = v), liquidStart: v => (liquidStart = v), liquidMove: v => (liquidMove = v),
  lqHome: v => (lqHome = v), liquidUp: v => (liquidUp = v), lqPick: v => (lqPick = v), lqRelease: v => (lqRelease = v),
  lqRebind: v => (lqRebind = v), lqSettle: v => (lqSettle = v), lqGone: v => (lqGone = v),
  liquidPress: v => (liquidPress = v), lqSpring: v => (lqSpring = v), lqEdgeScroll: v => (lqEdgeScroll = v),
  liquidFrame: v => (liquidFrame = v), lqDraw: v => (lqDraw = v), liquidLand: v => (liquidLand = v),
  lqFinish: v => (lqFinish = v), liquidEnd: v => (liquidEnd = v), liquidGlide: v => (liquidGlide = v),
  lqPressed: v => (lqPressed = v), liquidClickOk: v => (liquidClickOk = v), lqWait: v => (lqWait = v),
  lqWaitStop: v => (lqWaitStop = v), lqBegin: v => (lqBegin = v), liquidCancel: v => (liquidCancel = v),
  liquidHold: v => (liquidHold = v), liquidWarmT: v => (liquidWarmT = v), liquidWarm: v => (liquidWarm = v) });
