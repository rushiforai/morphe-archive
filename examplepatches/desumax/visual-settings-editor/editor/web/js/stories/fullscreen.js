"use strict";
// Stories: fullscreen gestures.
import "./sponsorblock.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, V } from "../core.js";
import { scen, DEV_SIZE, devBand, device, playerArea, setOrient, rotate, fitScale, inPair, MOVE_MS, setPairMs, pairSnap,
  fitDev, devScale, scStretch, turnsPhone, SCN_TURNS, situation, later, at, fingerTo, miniVideo } from "./kit.js";
import { inVersion } from "./version.js";
import { toast7 } from "../demos/more.js";

// ------------------------------------------------------------------ fullscreen gestures (scenarios)
const gestureScen = (key, orient, from, to, label, result) => (turnsPhone(result) && SCN_TURNS.add("morphe_" + key), scen("fullscreen", key, (box, disabled) => {
  situation(label);
  box.innerHTML = device(orient, orient === "land" ? miniVideo(6) : playerArea(6));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(100, () => fingerTo(f, W * from[0], H * from[1])); at(350, () => fingerTo(f, W * to[0], H * to[1], 700));
  at(1100, () => {
    if (disabled) { dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:40%">Nothing happens</div>`); return; }
    result(dev);
  });
  return disabled ? `${label}: ignored` : `${label}: ${result.text}`;
}));
// A message pill inside a phone always stays inside it: one that would run past the bottom (a long
// message, or a phone drawn small) moves up just enough. Watches the scenario canvas, so it covers
// every scenario's pills however they were added.
function keepPillIn(t) {
  const dev = t.closest(".dev"); if (!dev || !t.isConnected || getComputedStyle(t).position !== "absolute") return;
  // inside the part of the phone that is shown (a faded half phone keeps only part of it: devBand)
  const [B0, B1] = devBand(dev), h = t.offsetHeight, mid = /-50%/.test(t.style.translate || "");
  const top = t.offsetTop - (mid ? h / 2 : 0);
  let dy = top + h > B1 - 3 ? B1 - 3 - (top + h) : 0;
  if (top + dy < B0 + 2) dy = B0 + 2 - top;
  if (dy) { t.style.top = (t.offsetTop + dy) + "px"; t.style.bottom = "auto"; }
}
// A message never sits on the words it is about. A scenario gives its pill a place ("top:40%",
// "bottom:8px") that was right for the screen its author had in mind; with a longer row, a smaller
// phone or one more line of content the same place lands on a title, a comment or a menu row, and the
// two texts read as one (the audit of Nov 24 found this in a dozen stories). One rule for every
// story, run from the observer below before the pill is first drawn: when the pill covers text or a
// marked part of its phone, it moves up or down to the nearest place where it covers none. In a phone
// with no clear place it stays where the story put it.
// data-stay on a pill keeps it where it was put.
function pillOffText(t) {
  const dev = t.closest(".dev"); if (!dev || !t.isConnected || t._offText || t.dataset.stay !== undefined || getComputedStyle(t).position !== "absolute") return;
  t._offText = true;
  keepPillIn(t); // first into the part of the phone that is shown, then off the words there
  const k = devScale(dev), D0 = dev.getBoundingClientRect(), [B0, B1] = devBand(dev), y0 = D0.top + dev.clientTop * k;
  // the phone as far as it is shown (a faded half phone: only its kept part counts, and the pill stays in it)
  const D = { left: D0.left, right: D0.right, top: B0 ? y0 + B0 * k : D0.top, bottom: B1 < dev.clientHeight ? y0 + B1 * k : D0.bottom }, r = t.getBoundingClientRect(), w = t.offsetWidth * k, h = t.offsetHeight * k; if (!w || !h) return;
  // where it is drawn at rest (its pop-in animation scales it around its middle)
  const a = { l: (r.left + r.right) / 2 - w / 2, r: (r.left + r.right) / 2 + w / 2, t: (r.top + r.bottom) / 2 - h / 2, b: (r.top + r.bottom) / 2 + h / 2 };
  const shown = e => { for (let x = e; x && x !== dev; x = x.parentElement) { const cs = getComputedStyle(x); if (cs.visibility === "hidden" || parseFloat(cs.opacity) < .05) return false; } return true; };
  const boxes = [], add = (q, wt) => { const l = Math.max(q.left, D.left), rr = Math.min(q.right, D.right), tp = Math.max(q.top, D.top), bt = Math.min(q.bottom, D.bottom); if (rr - l > 1 && bt - tp > 1) boxes.push([l, rr, tp, bt, wt]); };
  const walk = document.createTreeWalker(dev, NodeFilter.SHOW_TEXT), range = document.createRange();
  for (let n = walk.nextNode(); n; n = walk.nextNode()) {
    const e = n.parentElement; if (!n.nodeValue.trim() || !e || e.closest(".toastin, .badge7, .check7") || !shown(e)) continue;
    range.selectNodeContents(n); add(range.getBoundingClientRect(), 1);
  }
  dev.querySelectorAll(".new7, .chg7").forEach(e => { if (!e.contains(t) && !e.closest(".toastin, .badge7, .check7") && shown(e)) add(e.getBoundingClientRect(), 1); });
  if (!boxes.length) return;
  const pad = 1.5 * k, cost = dy => { let c = 0; for (const [l, rr, tp, bt, wt] of boxes) { const ox = Math.min(a.r + pad, rr) - Math.max(a.l - pad, l), oy = Math.min(a.b + dy + pad, bt) - Math.max(a.t + dy - pad, tp); if (ox > 0 && oy > 0) c += ox * oy * wt; } return c; };
  const here = cost(0); if (here < 4 * k * k) return;
  const edge = 3 * k + dev.clientTop * k, lo = D.top + edge - a.t, hi = D.bottom - edge - a.b;
  let best = 0, least = here;
  for (let step = 2 * k, d = step; d <= Math.max(-lo, hi); d += step) for (const dy of [-d, d]) {
    if (dy < lo || dy > hi) continue;
    const c = cost(dy); if (c < least - 1) { least = c; best = dy; }
    if (!least) break;
  }
  if (!best || least > here * .1) return; // no clear place in this phone: it stays (moving it from one text onto another helps nobody)
  t.style.top = (t.offsetTop + best / k) + "px"; t.style.bottom = "auto";
}
// Two pills in one phone never sit on each other. Pills keep one size on screen, so in a phone drawn
// small they are bigger next to it, and two that fit side by side (or one under the other) in a large
// phone would overlap: then the later one moves down just clear of the other, so a readout in the right
// corner drops under the one in the left corner. One rule for every scenario, run from the observer
// below. Only pills placed in the same box are compared (a readout riding on a sliding Short is not).
function pillsApart(dev) {
  if (!dev.isConnected) return;
  const k = devScale(dev), gap = 2, D = dev.getBoundingClientRect(), edge = 3 * k + dev.clientLeft * k;
  // where a pill is drawn, without the growth of a pulse that may be running: its middle, and its laid-out size
  const box = e => { const r = e.getBoundingClientRect(), w = e.offsetWidth * k, h = e.offsetHeight * k, x = (r.left + r.right) / 2, y = (r.top + r.bottom) / 2; return { l: x - w / 2, r: x + w / 2, t: y - h / 2, b: y + h / 2 }; };
  // a pill fading in (its pop animation) counts already; only one hidden on purpose does not
  const pills = [...dev.querySelectorAll(".toastin, .badge7")].filter(e => !e.classList.contains("dyn") && e.offsetWidth && getComputedStyle(e).position === "absolute" && getComputedStyle(e).visibility !== "hidden" && parseFloat(e.style.opacity || "1") > .5)
    .map((e, i) => { const o = { e, i, q: box(e), old: !!e._apart }; e._apart = true; return o; }).sort((a, b) => Math.round((a.q.t - b.q.t) / k) || a.i - b.i); // top to bottom, and in a row the first one stays
  // pills in the same screen (their boxes coincide), not one riding on a Short that slides over the other
  const sameBox = (x, y) => { if (x.offsetParent === y.offsetParent) return true; const p = x.offsetParent && x.offsetParent.getBoundingClientRect(), q = y.offsetParent && y.offsetParent.getBoundingClientRect(); return !!p && !!q && Math.abs(p.left - q.left) < 1 && Math.abs(p.top - q.top) < 1 && Math.abs(p.width - q.width) < 1 && Math.abs(p.height - q.height) < 1; };
  // a pill already on screen that moves glides there (a quarter second), so nothing jumps; a new one is
  // placed before it is first drawn (this runs in the frame it was added)
  const glide = (o, dx, dy) => { if (o.old && (dx || dy)) o.e.animate([{ translate: `${-dx / k}px ${-dy / k}px` }, { translate: "0px 0px" }], { duration: 250, easing: "cubic-bezier(.4,0,.2,1)", composite: "add" }); };
  let pair = [];
  const hits = (q, but) => pills.some(o => o !== but && !pair.includes(o) && Math.min(o.q.r, q.r) - Math.max(o.q.l, q.l) > 1 && Math.min(o.q.b, q.b) - Math.max(o.q.t, q.t) > 1);
  for (let j = 1; j < pills.length; j++) for (let i = 0; i < j; i++) {
    const a = pills[i], b = pills[j]; if (!sameBox(a.e, b.e) || a.e.contains(b.e) || b.e.contains(a.e)) continue;
    if (Math.min(a.q.r, b.q.r) - Math.max(a.q.l, b.q.l) <= 1 || Math.min(a.q.b, b.q.b) - Math.max(a.q.t, b.q.t) <= 1) continue;
    pair = [a, b];
    // under the other one, if the phone has the room; else beside it (right, then left), at its own height
    const down = a.q.b - b.q.t + gap * k;
    if (b.q.b + down <= D.bottom - edge) { b.e.style.top = (b.e.offsetTop + down / k) + "px"; b.e.style.bottom = "auto"; b.q.t += down; b.q.b += down; glide(b, 0, down); continue; }
    const w = b.q.r - b.q.l, tries = [a.q.r + gap * k, a.q.l - gap * k - w].map(l => ({ l, r: l + w, t: b.q.t, b: b.q.b })).filter(q => q.l >= D.left + edge && q.r <= D.right - edge && !hits(q, b));
    const shift = (o, q) => { const dx = q.l - o.q.l; o.e.style.left = (o.e.offsetLeft + dx / k) + "px"; o.e.style.right = "auto"; o.q = q; glide(o, dx, 0); };
    if (tries.length) { shift(b, tries[0]); continue; }
    // or both side by side around the middle of the phone (two centred messages)
    const wa = a.q.r - a.q.l, mid = (D.left + D.right) / 2, l0 = mid - (wa + gap * k + w) / 2;
    const qa = { l: l0, r: l0 + wa, t: a.q.t, b: a.q.b }, qb = { l: qa.r + gap * k, r: qa.r + gap * k + w, t: b.q.t, b: b.q.b };
    if (qa.l >= D.left + edge && qb.r <= D.right - edge && !hits(qa, a) && !hits(qb, b)) { shift(a, qa); shift(b, qb); continue; }
    b.e.style.top = (b.e.offsetTop + down / k) + "px"; b.e.style.bottom = "auto"; b.q.t += down; b.q.b += down;
    if (b.e.matches(".toastin")) keepPillIn(b.e);
  }
}
// A small part of a scenario that changes (a corner readout such as "1.5×" or "720p", or anything marked
// .chg7) flashes twice so the eye finds it: one shared rule for every animation, run from the observer
// below, so a scenario only has to change the text. The first drawing of a phone never flashes, except
// for .new7: a small part the setting itself adds or changes that is there from the first frame (the
// Auto button of Autoplay control, a Translate link, the 4K row): it flashes once the phones are up, so
// the eye finds what differs even when nothing in the story changes it later.
const CHG_SEL = ".badge7, .chg7", NEW_SEL = ".new7", NEW_FLASH_MS = 380;
// A part the story's hand is on (or about to press) doesn't flash: the flash and the tap read as two taps
// (Download post images). The story's first step comes within LEAD_MS of the phones appearing, so a hand can be on a
// new part before its flash is due; calmFlash (kit-more.js fingerOn) quiets a flash the hand arrives during.
function handOn(el) {
  const f = el.closest(".dev")?.querySelector("#scFinger.show"); if (!f) return false;
  const a = f.getBoundingClientRect(), b = el.getBoundingClientRect(), m = 4;
  return a.left < b.right + m && a.right > b.left - m && a.top < b.bottom + m && a.bottom > b.top - m;
}
function flash7(el) {
  if (!el || !el.isConnected || el._flashAt && performance.now() - el._flashAt < 300 || handOn(el)) return;
  el._flashAt = performance.now();
  const cs = getComputedStyle(el);
  if (cs.borderTopLeftRadius === "0px") el.style.borderRadius = ".35em"; // plain text (a time readout): a rounded ring
  // Grow around the part's own middle. A pill centred with transform: translateX(-50%) (every message
  // pill) would otherwise grow around the box it was moved out of and slide sideways: so the scale is
  // added after its own transform, not as the separate scale property (which applies before it).
  // The scale is added onto whatever moves the part at that moment (composite "add"): copying its computed
  // transform froze a part caught in its own move at that frame for the whole flash, and it jumped to its place at
  // the end (App name, the label rising in had a hitch at the end of the animation).
  const moved = cs.transform && cs.transform !== "none";
  const k = s => moved ? { transform: `scale(${s})` } : { scale: s };
  // It grows by 30%, or by less when that would take it past the edge of its phone or of the preview
  // box: a readout in a corner (3px from the edge) was cut on that side every time it pulsed.
  // The room is measured to whatever clips the part (the phone's screen, a scrolling sheet), not only to
  // the phone: a menu sheet sitting on the screen's bottom edge lost its bottom and side ring
  // (Open Advanced quality menu). With no room for the ring on some side, it is drawn inside the part.
  let big = 1.3, ring = "0 0 0 .2em", half = "0 0 0 .1em";
  const host = el.closest(".dev") || el.closest("#stage, #canvas");
  if (host) {
    const r = el.getBoundingClientRect(); let clip = host;
    for (let a = el.parentElement; a && a !== host; a = a.parentElement) { const o = getComputedStyle(a); if (o.overflowX !== "visible" || o.overflowY !== "visible") { clip = a; break; } }
    const h = clip.getBoundingClientRect(), bz = clip.clientLeft * (h.width / (clip.offsetWidth || 1));
    const roomX = Math.min(r.left - h.left, h.right - r.right) - bz, roomY = Math.min(r.top - h.top, h.bottom - r.bottom) - bz;
    if (r.width && r.height) big = Math.max(1.04, Math.min(1.3, 1 + 2 * Math.max(0, roomX - 1) / r.width, 1 + 2 * Math.max(0, roomY - 1) / r.height));
    const ringPx = .2 * parseFloat(cs.fontSize) * (r.width / (el.offsetWidth || r.width || 1));
    if (Math.min(roomX, roomY) < ringPx + (big - 1) * Math.min(r.width, r.height) / 2) {
      big = 1; ring = "inset 0 0 0 .2em"; half = "inset 0 0 0 .1em";
      // a part flush with a rounded edge of what clips it (a sheet on the screen's bottom edge) takes that
      // edge's rounding for the flash, so the inside ring follows the corners instead of being cut there
      const sc = (el.offsetWidth || 1) / (r.width || 1), oc = getComputedStyle(clip), near = 1.5;
      const inner = c => Math.max(0, parseFloat(oc[`border${c}Radius`]) - clip.clientLeft) * (h.width / (clip.offsetWidth || 1)) * sc;
      const edge = { Top: r.top - h.top, Bottom: h.bottom - r.bottom, Left: r.left - h.left, Right: h.right - r.right };
      const saved = {};
      for (const [v, hz] of [["Top", "Left"], ["Top", "Right"], ["Bottom", "Left"], ["Bottom", "Right"]]) {
        if (edge[v] - bz > near || edge[hz] - bz > near) continue;
        const prop = `border${v}${hz}Radius`, want = inner(v + hz);
        if (want > parseFloat(cs[prop])) { saved[prop] = el.style[prop]; el.style[prop] = want + "px"; }
      }
      if (Object.keys(saved).length) setTimeout(() => Object.assign(el.style, saved), 950);
    }
  }
  const off = ring.startsWith("inset") ? "inset 0 0 0 0" : "0 0 0 0";
  const T = { duration: 900, easing: "ease-in-out" };
  el._flash7 = el.animate([{ boxShadow: `${off} rgba(62,166,255,0)` }, { boxShadow: `${ring} rgba(62,166,255,.95)`, offset: .25 },
    { boxShadow: `${half} rgba(62,166,255,.5)`, offset: .5 }, { boxShadow: `${ring} rgba(62,166,255,.95)`, offset: .75 },
    { boxShadow: `${off} rgba(62,166,255,0)` }], T);
  el._flash7k = { big, moved };
  el._flash7s = el.animate([k(1), { ...k(big), offset: .25 }, { ...k(1), offset: .5 }, { ...k(big), offset: .75 }, k(1)], { ...T, composite: moved ? "add" : "replace" });
}
// Parts that differ between the two phones from the first frame flash once the phones are up, on both
// sides (the audio track badge of Force original audio language never flashed, after the
// Auto button and the Translate link had to be marked by hand). Every small part of one phone (a label,
// an icon, a readout, a menu line: under a fifth of the phone, messages left out) is paired with the
// same part in the other phone (same place in the drawing, same order); a different text, colour or
// icon, or a part only one phone has, flashes. When more than 8 parts differ the whole drawing differs
// (a waveform, a different screen): nothing flashes then. One rule for every comparison, no marks needed.
const DIFF_MAX = 8;
// .ctx7 marks a stock part a picture leaves out on one side only because the change takes its place (the
// views badge where the like row continues it): it never flashes on the other side
function smallPart(e, dev, da) {
  if (e.closest(".toastin, .ctx7")) return false;
  const r = e.getBoundingClientRect();
  return r.width > 0 && r.width * r.height <= da * .2;
}
function diffFlash(box) {
  const devs = [...box.querySelectorAll(".dl7 .dev")]; if (devs.length !== 2) return;
  const parts = d => {
    const m = new Map(), dr = d.getBoundingClientRect(), da = dr.width * dr.height;
    d.querySelectorAll("*").forEach(e => {
      const own = [...e.childNodes].filter(n => n.nodeType === 3).map(n => n.textContent).join("").trim();
      if (e.children.length && !own && e.tagName !== "svg") return; // a container: its parts are compared
      if (own.length > 40) return; // a sentence of a text card is not a part
      if (e.closest("svg") && e.tagName !== "svg") return; // an icon is compared whole
      if (!smallPart(e, d, da)) return;
      const path = []; for (let x = e; x && x !== d; x = x.parentElement) path.unshift(x.tagName + "." + [...x.classList].filter(c => c !== "new7" && c !== "sel").join("."));
      const st = (e.getAttribute("style") || "").replace(/(^|;)\s*(left|top|right|bottom|width|height|transform|transition|animation|opacity|margin[a-z-]*|inset)\s*:[^;]*/g, "");
      const sig = (e.tagName === "svg" ? e.innerHTML.slice(0, 120) : own) + "|" + st;
      const key = path.join(">"); if (!m.has(key)) m.set(key, []); m.get(key).push({ e, sig });
    });
    return m;
  };
  const [a, b] = devs.map(parts), hits = [[], []];
  new Set([...a.keys(), ...b.keys()]).forEach(k => {
    // parts the same on both phones pair up first, wherever they sit in the order, so one part that only
    // one phone has does not shift every part after it out of step (Feed thumbnail like
    // position flashed the duration, the title and the views badge when only the like badge moved)
    let x = a.get(k) || [], y = b.get(k) || [];
    const ys = y.slice(); x = x.filter(p => { const i = ys.findIndex(q => q.sig === p.sig); if (i < 0) return true; ys.splice(i, 1); return false; }); y = ys;
    for (let i = 0; i < Math.max(x.length, y.length); i++) {
      if (!x[i] || !y[i]) hits[x[i] ? 0 : 1].push((x[i] || y[i]).e);
      else if (x[i].sig !== y[i].sig) { hits[0].push(x[i].e); hits[1].push(y[i].e); }
    }
  });
  if (hits[0].length > DIFF_MAX || hits[1].length > DIFF_MAX) return;
  // three or more differing lines of one box (a menu, a text card) flash as that box, once
  hits.forEach((side, i) => {
    const by = new Map(); side.forEach(e => { const p = e.parentElement; if (!by.has(p)) by.set(p, []); by.get(p).push(e); });
    const da = devs[i].offsetWidth * devs[i].offsetHeight * devScale(devs[i]) ** 2;
    // and two or more inside one small drawn box (a card or a carousel page, with its own background): that box, once
    // (Dec 11, Max: Comments carousel filter flashed a page's title and the line under it as two blue boxes, "a bit
    // much": one outline round the page, like the red outline round the parts a setting hides)
    const card = e => { for (let x = e.parentElement; x && x !== devs[i]; x = x.parentElement) { const cs = getComputedStyle(x), r = x.getBoundingClientRect(); if (r.width * r.height > da * .2) return null; if (cs.backgroundColor !== "rgba(0, 0, 0, 0)" && cs.backgroundColor !== "transparent") return x; } return null; };
    const byCard = new Map(); side.forEach(e => { const c = card(e); if (c) { if (!byCard.has(c)) byCard.set(c, []); byCard.get(c).push(e); } });
    byCard.forEach((es, c) => { if (es.length >= 2) { hits[i] = hits[i].filter(e => !es.includes(e)).concat(c); es.forEach(e => by.delete(e.parentElement)); } });
    by.forEach((es, p) => { const r = p.getBoundingClientRect(); if (es.length >= 3 && p !== devs[i] && r.width * r.height <= da * .45) hits[i] = hits[i].filter(e => !es.includes(e)).concat(p); });
  });
  // a part inside another flashing part flashes with it, not on its own
  const all = hits.flat(), top = all.filter(e => !all.some(o => o !== e && o.contains(e)));
  top.forEach(e => { if (!e.matches(NEW_SEL)) setTimeout(() => flash7(e), NEW_FLASH_MS); });
}
// A small part the story brings in later by fading it up from nothing (a voice line, a label) flashes as
// it appears, like a part added later; messages and taps are left out.
function revealFlash(e) {
  const d = e.closest(".dev"); if (!d || e.closest(".toastin") || e.matches("[class*='tap'], [class*='finger'], [class*='ripple']")) return;
  const dr = d.getBoundingClientRect();
  if (!smallPart(e, d, dr.width * dr.height)) return;
  flash7(e);
}
// Parts faded up together (the rows of a list coming in, one after the other) are the list arriving, not one part
// changing: none of them flashes. Each flashing on its own made the list pulse and jump as it settled
// (Search within channel's video list stuttered at the end of the animation).
const revealing = new Set(); let revealRaf = 0;
function revealSoon(e) {
  revealing.add(e);
  if (!revealRaf) revealRaf = requestAnimationFrame(() => {
    revealRaf = 0; const batch = [...revealing]; revealing.clear();
    const by = new Map(); batch.forEach(x => { const p = x.parentElement; by.set(p, (by.get(p) || 0) + 1); });
    batch.forEach(x => { if (by.get(x.parentElement) > 1 || listEntering(x)) return; revealFlash(x); });
  });
}
// a part whose siblings are still faded out and fading in on a delay (a staggered list): part of a list arriving
const listEntering = x => x.parentElement && x.parentElement.children.length > 1 && [...x.parentElement.children].filter(c => c !== x).every(c => c.style.opacity !== "" && /opacity/.test(c.style.transition || "")) && /opacity/.test(x.style.transition || "");
new MutationObserver(ms => {
  const hit = new Set(), devs = new Set(), PILLS = ".toastin, .badge7";
  ms.forEach(m => {
    if (m.type === "attributes") { // style: faded up from opacity 0 (see revealFlash)
      const was = /(^|;)\s*opacity\s*:\s*0(\s*[;!]|\s*$)/.test(m.oldValue || ""), now = m.target.style.opacity;
      if (was && now !== "" && +now > 0) revealSoon(m.target);
      return;
    }
    const t = m.target.nodeType === 1 ? m.target : m.target.parentElement, own = t && t.closest && t.closest(CHG_SEL);
    if (own && own.closest(".dev")) hit.add(own); // its text or content changed
    const pill = t && t.closest && t.closest(PILLS); if (pill && pill.closest(".dev")) devs.add(pill.closest(".dev")); // a pill's text changed: its size did too
    m.addedNodes.forEach(n => {
      if (n.nodeType !== 1) return;
      [...(n.matches(".toastin, .check7") ? [n] : []), ...n.querySelectorAll(".toastin, .check7")].forEach(t => { pillOffText(t); if (t.matches(".toastin")) requestAnimationFrame(() => keepPillIn(t)); });
      if (n.matches(PILLS) || n.querySelector(PILLS)) [...(n.closest(".dev") ? [n.closest(".dev")] : n.querySelectorAll(".dev"))].forEach(d => devs.add(d));
      if (n.matches(CHG_SEL) && m.target.closest && m.target.closest(".dev")) hit.add(n); // a readout appearing later
      [...(n.matches(NEW_SEL) ? [n] : []), ...n.querySelectorAll(NEW_SEL)].forEach(e => setTimeout(() => flash7(e), NEW_FLASH_MS));
    });
  });
  hit.forEach(flash7);
  // at once (a pill added inside a frame callback is drawn in that frame), and again after keepPillIn
  if (devs.size) { devs.forEach(pillsApart); requestAnimationFrame(() => devs.forEach(pillsApart)); }
}).observe(document.getElementById("canvas"), { childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ["style"], attributeOldValue: true }); // $() is defined later, in list.js
// swap what the device shows (fullscreen video vs portrait watch page) as it turns
// The new screen goes in underneath, fully drawn, and the old one fades off the top of it. (Both used to
// fade at once, old out and new in a little later, so the screen dipped to black in between: the flicker
// at the end of every turn: force landscape, the fullscreen swipe gestures, anything using turn().)
function devContent(dev, html) {
  const old = [...dev.children].filter(c => !c.classList.contains("waves") && !c.classList.contains("finger"));
  const tmp = document.createElement("div"); tmp.innerHTML = html;
  [...tmp.children].reverse().forEach(c => dev.insertBefore(c, dev.firstChild));
  old.forEach(c => { c.style.transition = "opacity .25s"; requestAnimationFrame(() => { c.style.opacity = "0"; }); later(() => c.remove(), 260); });
}
// Turn the phone and show what the app shows in the new orientation. The new screen crossfades in
// while the phone is still turning, so it is fully there before the phone settles: swapping after the
// turn showed the old layout re-laid out for a moment (the watch page's lower half flashing under the
// fullscreen video). Every turn that changes the screen goes through here.
function turnTo(dev, orient, html) {
  const cur = dev.classList.contains("land") ? "land" : "port";
  if (cur === orient) return devContent(dev, html);
  turn(dev, orient); later(() => devContent(dev, html), 180);
}
// the phone turns visibly (its screen rotates with it), then the app lays out for the new orientation
function turn(dev, orient, then, ms = MOVE_MS) {
  const cur = dev.classList.contains("land") ? "land" : "port";
  if (cur === orient) { if (then) then(); return; }
  const gen = dev.closest(".duo7.gen"); if (gen) return turnInPair(gen, dev, cur, orient, then, ms);
  // while it turns, the phone is scaled so its rotated outline still fits the preview
  const [w, h] = DEV_SIZE[cur];
  dev.querySelectorAll(".finger").forEach(f => f.classList.remove("show"));
  dev.style.transition = `transform ${ms}ms var(--ease), scale ${ms}ms var(--ease)`; dev.style.transform = `rotate(${orient === "land" ? -90 : 90}deg)`;
  const inPair = !!dev.closest(".duo7.gen"); // in a pair the turning phone shrinks to stay inside its own slot
  dev.style.scale = (inPair ? Math.min(w, h) / Math.max(w, h) : Math.min(parseFloat(dev.style.scale) || 1, fitScale(h, w))).toFixed(3);
  later(() => {
    // the phone is re-laid out for the new orientation; it starts from exactly the box the turned
    // phone had and eases into its new size, so the swap doesn't jump
    const b = dev.getBoundingClientRect();
    dev.style.transition = "none"; dev.style.transform = ""; if (inPair) dev.style.scale = ""; rotate(dev, orient);
    const a = dev.getBoundingClientRect(), s = parseFloat(getComputedStyle(dev).scale) || 1;
    if (a.width && a.height && b.width) {
      dev.style.transform = `translate(${((b.left + b.width / 2) - (a.left + a.width / 2)) / s}px, ${((b.top + b.height / 2) - (a.top + a.height / 2)) / s}px) scale(${b.width / a.width}, ${b.height / a.height})`;
      void dev.offsetWidth; dev.style.transition = "transform .28s var(--ease)"; dev.style.transform = "";
    }
    if (then) then();
  }, ms + 20);
}
// In a pair everything moves as one, on the same .5 s curve, started on the same frame: the phone turns
// with its screen while its slot takes the new shape at once, so the pair re-lays out and rescales, and
// the other phone, the labels and the captions glide to their new places (fitDev) as it turns. It ends
// exactly in the box of the new orientation, where it is re-laid out for it and nothing jumps.
function turnInPair(gen, dev, cur, orient, then, ms = MOVE_MS) {
  const slot = dev.parentElement, [w0, h0] = DEV_SIZE[cur], [w1, h1] = DEV_SIZE[orient];
  dev.querySelectorAll(".finger").forEach(f => f.classList.remove("show"));
  gen.querySelectorAll(":scope > .dl7 > .sf7").forEach(c => { if (!c._gliding) c._pos = inPair(gen, c); });
  gen._was = pairSnap(gen); gen._turn = true;
  dev.getAnimations().filter(a => a.id === "turn").forEach(a => a.cancel());
  slot.style.width = w1 + "px"; slot.style.height = h1 + "px";
  Object.assign(dev.style, { position: "absolute", left: "50%", top: "50%", translate: "-50% -50%", scale: "", transform: "" });
  // Each glide captures the duration when laid out. Leaving the preview cancels later(),
  // so the next comparison must already have its usual clock before this turn finishes.
  setPairMs(ms);
  try { fitDev(orient); } finally { setPairMs(MOVE_MS); }
  // turned a quarter, the old phone's width becomes the new height and its height the new width
  const R = orient === "land" ? -90 : 90, a = h1 / w0, b = w1 / h0;
  dev.animate([{ transform: "none" }, { transform: `rotate(${R}deg) scale(${a.toFixed(4)}, ${b.toFixed(4)})` }], { id: "turn", duration: ms, easing: "cubic-bezier(.4,0,.2,1)", fill: "forwards" });
  later(() => {
    dev.style.transition = "none";
    dev.getAnimations().filter(x => x.id === "turn").forEach(x => x.cancel());
    Object.assign(dev.style, { position: "", left: "", top: "", translate: "" }); slot.style.width = slot.style.height = "";
    setOrient(dev, orient); void dev.offsetWidth; dev.style.transition = "";
    if (then) then();
  }, ms);
}
const r1 = dev => turnTo(dev, "port", playerArea(6)); r1.text = "leaves fullscreen";
gestureScen("disable_fullscreen_dragged_down_gesture", "land", [.5, .25], [.5, .85], "Swipe down in fullscreen", r1);
const r2 = dev => turnTo(dev, "land", miniVideo(6)); r2.text = "enters fullscreen";
gestureScen("disable_fullscreen_pulled_up_gesture", "port", [.5, .3], [.5, .08], "Swipe up on the player", r2);
// Morphe's gesture type for this one is MAXIMIZED_TO_FULLSCREEN_SLIDING: pulling the portrait player
// down slides it into fullscreen (not down to the miniplayer)
const r3 = dev => { const v = dev.querySelector(".dv-video"); if (v) { v.style.transition = "transform .3s var(--ease)"; v.style.transformOrigin = "50% 0"; v.style.transform = "scaleY(1.25)"; } later(() => turnTo(dev, "land", miniVideo(6)), 260); }; r3.text = "slides into fullscreen";
gestureScen("disable_fullscreen_sliding_down_gesture", "port", [.5, .1], [.5, .45], "Swipe down on the player", r3);
// Two fingers on the fullscreen video, one shared story for both pinch settings (Disable
// pinch-to-zoom showed the snap, not the zoom Restore pinch to zoom already drew). mode: "zoom" (the
// video scales with the fingers, in and out, with its zoom readout), "snap" (a pinch only jumps from
// fitted to filled) or "none" (nothing happens).
function pinchStory(box, mode, art) {
  box.innerHTML = device("land", `<div class="zv" style="position:absolute;left:10%;right:10%;top:0;bottom:0;background:${ART[art]};transform-origin:50% 50%"></div><div class="zr7 toastin" style="top:8px;opacity:0;transition:opacity .2s">1.0x</div>`);
  const dev = box.querySelector(".dev"), f1 = box.querySelector("#scFinger"), zv = box.querySelector(".zv"), zr = box.querySelector(".zr7"); const W = dev.clientWidth, H = dev.clientHeight;
  const f2 = f1.cloneNode(true); f2.id = ""; dev.appendChild(f2);
  const spread = (d, ms) => { fingerTo(f1, W * (.5 - d), H * (.5 + d * .55), ms); fingerTo(f2, W * (.5 + d), H * (.5 - d * .55), ms); };
  const zoomTo = (sc, ms) => { zv.style.transition = `transform ${ms}ms var(--ease)`; zv.style.transform = `scale(${sc})`; zr.textContent = sc.toFixed(1) + "x"; };
  at(150, () => spread(.06, 0));
  at(380, () => {
    spread(.3, 900 * scStretch);
    if (mode === "zoom") { zr.style.opacity = "1"; zoomTo(2.4, 900 * scStretch); }
  });
  if (mode === "snap") at(700, () => { zv.style.transition = "left .22s var(--ease), right .22s var(--ease)"; zv.style.left = zv.style.right = "0"; });
  if (mode === "none") { at(1150, () => { f1.classList.remove("show"); f2.classList.remove("show"); toast7(dev, "Nothing happens", "40%"); }); return; }
  at(1450, () => { spread(.2, 500 * scStretch); if (mode === "zoom") zoomTo(1.7, 500 * scStretch); });
  at(2200, () => { f1.classList.remove("show"); f2.classList.remove("show"); });
}
scen("fullscreen", "disable_fullscreen_zoom_gesture", (box, disabled) => {
  situation("Fullscreen, two fingers spread, then pinch back a little");
  // (allowed, the pinch does what YouTube 21.36+ does: it snaps from fitted to filled, unless Restore pinch to zoom is on,
  // which makes it follow the fingers: DisableFullscreenGesturesPatch.onPinchScale returns unless RESTORE_PINCH_TO_ZOOM)
  // (before 21.36 there is no Restore setting and YouTube's own pinch follows the fingers)
  const zoom = !inVersion("morphe_restore_pinch_to_zoom") || V("morphe_restore_pinch_to_zoom");
  pinchStory(box, disabled ? "none" : zoom ? "zoom" : "snap", 6);
  return disabled ? "Pinch does nothing: the video stays fitted" : zoom ? "Pinch: the video zooms with your fingers" : "Pinch: the video only snaps from fitted to filled";
});

scen("fullscreen", "restore_pinch_to_zoom", (box, on) => {
  situation("Fullscreen, two fingers spread, then pinch back a little");
  // Morphe's restore scales the video with the fingers, smoothly, anywhere from 1x up to 8x; without it
  // (YouTube 21.36+) a pinch only snaps between fitted and filled
  pinchStory(box, on ? "zoom" : "snap", 0);
  return on ? "Pinch: the zoom follows your fingers, in and out (up to 8x)" : "Pinch: the video only snaps from fitted to filled";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { keepPillIn, flash7, diffFlash, devContent, turnTo, turn };
expose({ gestureScen: () => gestureScen, keepPillIn: () => keepPillIn, pillOffText: () => pillOffText,
  pillsApart: () => pillsApart, CHG_SEL: () => CHG_SEL, NEW_SEL: () => NEW_SEL, NEW_FLASH_MS: () => NEW_FLASH_MS,
  handOn: () => handOn, flash7: () => flash7, DIFF_MAX: () => DIFF_MAX, smallPart: () => smallPart,
  diffFlash: () => diffFlash, revealFlash: () => revealFlash, revealing: () => revealing, revealRaf: () => revealRaf,
  revealSoon: () => revealSoon, listEntering: () => listEntering, devContent: () => devContent, turnTo: () => turnTo,
  turn: () => turn, turnInPair: () => turnInPair, r1: () => r1, r2: () => r2, r3: () => r3,
  pinchStory: () => pinchStory },
  { keepPillIn: v => (keepPillIn = v), pillOffText: v => (pillOffText = v), pillsApart: v => (pillsApart = v),
  handOn: v => (handOn = v), flash7: v => (flash7 = v), smallPart: v => (smallPart = v),
  diffFlash: v => (diffFlash = v), revealFlash: v => (revealFlash = v), revealRaf: v => (revealRaf = v),
  revealSoon: v => (revealSoon = v), devContent: v => (devContent = v), turnTo: v => (turnTo = v),
  turn: v => (turn = v), turnInPair: v => (turnInPair = v), pinchStory: v => (pinchStory = v) });
