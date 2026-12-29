"use strict";
// Morphe's Liquid glass in the live preview and the stories bends the page at its edges, as LiquidGlassEngine's shader does
// (Max, Dec 28: "liquid glass in the live preview is NOT displayed/processing/rendering correctly": it was a clear tint, and
// whatever lay behind it ran straight through). A part drawn as liquid glass says so in its style, --bend: "<kind> <contrast>
// <blur>" (scenes/nav.js bendAs), next to the plain glass it had. Here it gets an SVG lens of its size over that.
// A bar says its tint and its edge too, and gets its light (tint, shine and edge as the shader draws them) as one picture, with
// the selected tab's bubble in both (Max, Dec 28: "exactly as in the live app when applied").
// shortcut: a glass inside another glass has nothing to bend.
// LiquidGlassEngine.Style at Morphe's fixed refraction and dispersion (90 %), in dp: how far the very edge is bent, how wide
// the bent edge is (most, and as a part of the height), how much further blue and less far red is bent, and how much the whole
// glass magnifies. (blurred glass is not split into colours: it cannot be seen there)
import "./liquid.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { GLASS_DP } from "./stories/playback-more.js";
import { glassBend } from "./morpheglass.js";
import { lensOK, lensDefs } from "./layout.js";
const BENDS = {
  bar: { amount: 19.4, band: 30.8, part: .44, split: .076, pull: .088 }, button: { amount: 12.3, band: 17.4, part: .44, split: .088, pull: .022 },
  badge: { amount: 7.3, band: 11.6, part: .44, split: 0, pull: .022 }, menu: { amount: 15.6, band: 30.8, part: .3, split: 0, pull: .002 },
  sheet: { amount: 15.6, band: 30.8, part: .3, split: 0, pull: .002, docked: true }, // (goes on below the screen: its bottom edge does not bend)
};
const BEND_TABLE = Float32Array.from({ length: 256 }, (_, i) => glassBend(i / 255));
const bendMaps = new Map(), bendLenses = new Map(), BEND_KEEP = 24; let bendN = 0; // oldest first; a lens in use is never dropped
const bendTrim = (m, keep) => { for (const k of m.keys()) { if (m.size <= BEND_KEEP) return; if (!keep(k, m.get(k))) m.delete(k); } };
const bendKey = (kind, w, h, r, ind) => [kind, w, h, r, ...(ind || [])].join();
// how deep inside the edge of a rounded box a point is, and the way out from there: round a corner, else to the nearest side
function sideAt(x, y, hw, hh, r) {
  const qx = Math.abs(x) - hw + r, qy = Math.abs(y) - hh + r, round = qx > 0 && qy > 0 && Math.hypot(qx, qy), sx = Math.sign(x), sy = Math.sign(y);
  return round ? [r - round, sx * qx / round, sy * qy / round] : hh - Math.abs(y) > hw - Math.abs(x) ? [hw - Math.abs(x), sx, 0] : [hh - Math.abs(y), 0, sy];
}
// where each point of a glass of this size takes its picture from. The page hands every map to the graphics side anew with
// each frame, once for each step that reads it, also while only the list scrolls: at the screen's own pixels that took
// longer than a frame (Max, Dec 28: "it only affects this tab"). Drawn at BEND_PX it looks the same and costs next to nothing
const BEND_PX = 1.5;
function bendMap(kind, w, h, r, k, ind) {
  const key = bendKey(kind, w, h, r, ind); if (bendMaps.has(key)) return bendMaps.get(key);
  const B = BENDS[kind], D = BEND_PX * (k < 1 ? 2 : 1), W = Math.round(w * D), H = Math.round(h * D), hw = w / 2, hh = (B.docked ? h + 2 * r + B.band * k : h) / 2;
  const band = Math.min(h * B.part, B.band * k), A = B.amount * k, S = 2 * (A + B.pull * hh + 1), px = B.pull * Math.min(1, hh * 1.45 / hw);
  const cv = document.createElement("canvas"); cv.width = W; cv.height = H; const cx = cv.getContext("2d"), im = cx.createImageData(W, H), P = new Uint32Array(im.data.buffer);
  for (let Y = 0; Y < H; Y++) for (let X = 0; X < W / 2; X++) { // (the right half is the left one mirrored)
    const x = (X + .5) / D - hw, y = (Y + .5) / D - hh, qx = hw - r + x < 0 ? r - hw - x : 0, qy = Math.abs(y) - hh + r; let dx = -x * px, dy = -y * B.pull;
    // how deep inside the edge the point is, and the way out from there: round a corner, else to the nearest side
    const round = qx > 0 && qy > 0 ? Math.hypot(qx, qy) : 0, side = hh - Math.abs(y) > hw + x, deep = round ? r - round : side ? hw + x : hh - Math.abs(y);
    if (deep < band) {
      const b = BEND_TABLE[Math.round((1 - Math.max(0, deep) / band) * 255)] * A;
      dx += (round ? qx / round : side ? 1 : 0) * b; dy -= Math.sign(y) * (round ? qy / round : side ? 0 : 1) * b;
    }
    const G = Math.round((.5 + dy / S) * 255), put = (i, v) => { P[i] = 0xff800000 | G << 8 | Math.round((.5 + v / S) * 255); };
    put(Y * W + X, dx); put(Y * W + W - 1 - X, -dx);
  }
  if (ind) { // the bubble (indZoom): the page a little larger, bent at the bubble's own edge
    const [l, t, iw, ih, ir] = ind, wide = Math.min(iw, ih) / 2 * .85;
    for (let Y = Math.floor(t * D); Y < (t + ih) * D; Y++) for (let X = Math.floor(l * D); X < (l + iw) * D; X++) {
      const x = (X + .5) / D - l - iw / 2, y = (Y + .5) / D - t - ih / 2, [deep, nx, ny] = sideAt(x, y, iw / 2, ih / 2, ir); if (deep < 0) continue;
      const b = BEND_TABLE[Math.round((1 - Math.min(1, deep / wide)) * 255)] * A * 1.28 / 1.48;
      P[Y * W + X] = 0xff800000 | Math.round((.5 - (y * .072 + ny * b) / S) * 255) << 8 | Math.round((.5 - (x * .072 + nx * b) / S) * 255);
    }
  }
  cx.putImageData(im, 0, 0);
  const m = { href: cv.toDataURL(), S, kind, ready: false }, img = new Image(); img.src = m.href;
  const done = () => { m.ready = true; bendAll(); }; img.decode().then(done, done); // (a filter whose map is not decoded yet draws nothing)
  bendMaps.set(key, m); bendTrim(bendMaps, (_, o) => o === m); return m;
}
function bendLens(m, w, h, blur) {
  const key = [m.href.length, m.kind, w, h, blur].join() + m.href.slice(-40); if (bendLenses.has(key)) return bendLenses.get(key);
  const id = "bend" + bendN++, split = blur > 1 ? 0 : BENDS[m.kind].split, from = blur ? "b" : "SourceGraphic", box = `x="0" y="0" width="${w + .5}" height="${h + .5}"`;
  const bend = (s, out) => `<feDisplacementMap in="${from}" in2="m" scale="${(m.S * s).toFixed(2)}" xChannelSelector="R" yChannelSelector="G" result="${out}"/>`, only = (n, row) => `<feColorMatrix in="d${n}" values="${row} 0 0 0 1 0" result="c${n}"/>`;
  const add = (a, b, out) => `<feComposite in="${a}" in2="${b}" operator="arithmetic" k2="1" k3="1" result="${out}"/>`;
  let body = `<feImage href="${m.href}" ${box} preserveAspectRatio="none" result="m"/>` + (blur ? `<feGaussianBlur in="SourceGraphic" stdDeviation="${blur}" edgeMode="duplicate" result="b"/>` : "");
  body += split ? bend(1 - split, "d0") + bend(1, "d1") + bend(1 + split, "d2") + only(0, "1 0 0 0 0 0 0 0 0 0 0 0 0 0 0") + only(1, "0 0 0 0 0 0 1 0 0 0 0 0 0 0 0") + only(2, "0 0 0 0 0 0 0 0 0 0 0 0 1 0 0") + add("c0", "c1", "c") + add("c", "c2", "d") : bend(1, "d");
  body += `<feColorMatrix in="d" type="saturate" values="1.24"/>`;
  lensDefs().firstChild.insertAdjacentHTML("beforeend", `<filter id="${id}" ${box} filterUnits="userSpaceOnUse" primitiveUnits="userSpaceOnUse" color-interpolation-filters="sRGB">${body}</filter>`);
  bendLenses.set(key, id); bendTrim(bendLenses, (_, o) => { if (o === id || document.querySelector(`[style*='#${o}"']`)) return true; document.getElementById(o)?.remove(); });
  return id;
}
// (in the bubble the tint is 35 % as strong)
function bendMask(w, h, [l, t, iw, ih, ir]) {
  const cv = document.createElement("canvas"); cv.width = Math.round(w); cv.height = Math.round(h); const cx = cv.getContext("2d");
  cx.fillRect(0, 0, w, h); cx.globalCompositeOperation = "destination-out"; cx.globalAlpha = .65; cx.beginPath(); cx.roundRect(l, t, iw, ih, ir); cx.fill(); return cv.toDataURL();
}
// contrastTint, a filter of its own after the lens (inside it, every step before it was worked out twice): darker only
// where the page is as bright as the words on the glass (smoothstep .35 to .9 of its brightness)
function bendContrast(c, w, h, ind) {
  const key = ["contrast", c, w, h, ...(ind || [])].join(), box = `x="0" y="0" width="${w + .5}" height="${h + .5}"`; if (bendLenses.has(key)) return bendLenses.get(key);
  const id = "bend" + bendN++, body = `<feColorMatrix in="SourceGraphic" values="0 0 0 0 .1 0 0 0 0 .11 0 0 0 0 .13 .2126 .7152 .0722 0 0" result="l"/><feComponentTransfer in="l" result="t"><feFuncA type="table" tableValues="${Array.from({ length: 21 }, (_, i) => { const x = Math.min(1, Math.max(0, (i / 20 - .35) / .55)); return +(x * x * (3 - 2 * x) * c).toFixed(3); }).join(" ")}"/></feComponentTransfer>${ind ? `<feImage href="${bendMask(w, h, ind)}" ${box} preserveAspectRatio="none" result="k"/><feComposite in="t" in2="k" operator="in" result="t"/>` : ""}<feComposite in="t" in2="SourceGraphic" operator="over"/>`;
  lensDefs().firstChild.insertAdjacentHTML("beforeend", `<filter id="${id}" ${box} filterUnits="userSpaceOnUse" primitiveUnits="userSpaceOnUse" color-interpolation-filters="sRGB">${body}</filter>`);
  bendLenses.set(key, id); return id;
}
// What the shader draws over the bent page of a bar, in its order and strengths (main, from adaptiveTint on; the page taken as
// about a third as bright as white): the tint, the bubble's shadow, tint, shine and edge, then the bar's shine, its light from
// below and its edge, brightest at the top left and the bottom right
const LIGHTS = new Map(), DARKNESS = .87, GLOSS = .874, TINT = [26, 28, 34], WHITE = [255, 255, 255], SHEEN = [250, 252, 255];
const mixed = (a, b) => a + (b - a) * DARKNESS, unit = v => Math.min(1, Math.max(0, v)), smooth = (a, b, x) => { x = unit((x - a) / (b - a)); return x * x * (3 - 2 * x); };
function bendLight(w, h, r, k, tint, rim, ind, slot, moving) {
  const key = [w, h, r, k, tint, rim, moving, ...(ind || [])].join(); if (LIGHTS.has(key)) return LIGHTS.get(key);
  const D = (k < 1 ? 4 : 2) / (moving ? 2 : 1), W = Math.round(w * D), H = Math.round(h * D), cv = document.createElement("canvas"); cv.width = W; cv.height = H;
  const cx = cv.getContext("2d"), im = cx.createImageData(W, H), hw = w / 2, hh = h / 2; let p;
  const lay = (c, a) => { for (let i = 0; i < 3; i++) p[i] += (c[i] - p[i]) * a; p[3] += (1 - p[3]) * a; }; // (colour times cover, and cover)
  // the bright line along an edge: how wide, how deep inside, and how strong all round, from above, from below and at the ends
  const line = (deep, nx, ny, wide, at, base, top, bottom, end) => (1 - smooth(0, wide * k, Math.abs(at * k - deep))) * (base + top * unit(-.34 * nx - .94 * ny) ** 2 + bottom * unit(.32 * nx + .95 * ny) ** 2 + end * nx * nx);
  const facing = (nx, ny) => [unit((-.28 * nx - .96 * ny) * .5 + .5), unit(.28 * nx + .96 * ny)];
  for (let Y = 0; Y < H; Y++) {
    let row = null;
    for (let X = 0; X < W; X++) {
      const x = (X + .5) / D - hw, y = (Y + .5) / D - hh, [deep, nx, ny] = sideAt(x, y, hw, hh, r), i = (Y * W + X) * 4, rel = (Y + .5) / H;
      const bx = ind && x + hw - ind[0] - ind[2] / 2, near = ind && Math.abs(bx) < ind[2] / 2 + 12 * k, flat = deep > 6 * k && !near;
      if (flat && row) { im.data.set(row, i); continue; } // (between the edges a row is one colour)
      p = [0, 0, 0, 0]; lay(TINT, tint);
      if (near) {
        const [, t, iw, ih, ir] = ind, by = y + hh - t - ih / 2, [id, inx, iny] = sideAt(bx, by, iw / 2, ih / 2, ir), [shade] = sideAt(bx, by - 1.8 * k, iw / 2, ih / 2, ir);
        if (id < k) lay([0, 0, 0], (1 - smooth(-1.5 * k, 8.5 * k, -shade)) * mixed(.08, .2));
        const cover = 1 - smooth(-.75 * k, .65 * k, -id);
        if (cover > 0) {
          const bar = p, [up, down] = facing(inx, iny); p = [0, 0, 0, 0]; lay(TINT, tint * .35); lay([246, 248, 252], mixed(.08, .05));
          lay(WHITE, (1 - smooth(0, .38, (by + ih / 2) / ih)) ** 2 * mixed(.22, .14) * GLOSS);
          lay(WHITE, Math.min(.72, line(id, inx, iny, 1.25, .85, .14, .62, .44, .18) * mixed(.76, .54) * GLOSS * rim));
          lay(SHEEN, Math.min(.22, (1 - smooth(0, 3.6 * k, id)) * (.12 + .35 * up + .25 * down) * mixed(.16, .11) * GLOSS * rim));
          p = p.map((v, j) => bar[j] + (v - bar[j]) * cover);
        }
      }
      const low = smooth(.7, 1, rel) ** 2 * mixed(.17, .095) * GLOSS; lay(WHITE, (1 - smooth(0, .36, rel)) ** 2 * mixed(.22, .13) * GLOSS);
      p = [p[0] + 236 * low, p[1] + 241 * low, p[2] + 250 * low, p[3]]; p[3] = Math.max(p[3], p[2] / 255); // (added light, not a colour laid over)
      if (rim) {
        const e = 1 - unit(Math.max(0, deep) / Math.min(h * .44, 30.8 * k)), s = e / Math.max(Math.sqrt(1 - e * e), .24), cos = Math.sqrt(1 - Math.min(.96, s / Math.hypot(1, s)) ** 2), fresnel = .04 + .96 * (1 - cos) ** 5, [up, down] = facing(nx, ny);
        lay(WHITE, Math.min(.78, line(deep, nx, ny, 1.35, .95, .12 + fresnel * .55, .64, .44, .16) * mixed(.8, .56) * GLOSS * rim));
        lay(SHEEN, Math.min(.28, ((1 - smooth(0, 4.2 * k, deep)) * (.1 + .34 * up + .24 * down + fresnel * .45) * mixed(.18, .12) + unit(.32 * nx + .95 * ny) ** 2 * fresnel * mixed(.28, .18)) * GLOSS * rim));
      }
      const px = [...p.slice(0, 3).map(v => v / (p[3] || 1)), p[3] * 255]; im.data.set(px, i); if (flat) row = px;
    }
  }
  cx.putImageData(im, 0, 0); const o = { url: cv.toDataURL(), ready: false }, img = new Image(), done = () => { o.ready = true; bendWas.set(slot, o); bendAll(); }; img.src = o.url; img.decode().then(done, done);
  LIGHTS.set(key, o); bendTrim(LIGHTS, (_, l) => l === o); return o;
}
// the bubble of the bar's selected tab (GlassCapsuleDrawable getIndicatorBounds, fitIndicatorToLabel): 4 dp inside the bar and
// its button, 96 dp at the most, wider where its round corners would cut the label. [left, top, width, height, corner]
function bubbleOf(bar, w, h, r, k) {
  const tab = bar.querySelector(".gsel"); if (!tab || !tab.offsetWidth) return null;
  const B = bar.getBoundingClientRect(), z = B.width / w || 1, box = e => { const R = e.getBoundingClientRect(); return [(R.left - B.left) / z, (R.right - B.left) / z, (R.top - B.top) / z, (R.bottom - B.top) / z]; };
  const n = 4 * k, ih = h - 2 * n, ir = Math.max(0, Math.min(ih / 2, r - n)), [a, b] = box(tab), half = Math.min((b - a) / 2 - n, 48 * k);
  let left = Math.max(n, (a + b) / 2 - half), right = Math.min(w - n, (a + b) / 2 + half);
  const label = tab.querySelector('[data-k="morphe_hide_navigation_button_labels"]');
  if (label && label.offsetWidth) {
    const [from, to, top, bottom] = box(label), into = Math.min(ir, Math.max(n + ir - top, bottom - (h - n - ir))), cut = into > 0 ? ir - Math.sqrt(ir * ir - into * into) : 0;
    left = Math.max(n, Math.min(left, from - n - cut)); right = Math.min(w - n, Math.max(right, to + n + cut));
  }
  return right - left < 8 * k ? null : [left, n, right - left, ih, ir].map(v => Math.round(v * 2) / 2);
}
const BEND_PARTS = '[style*="--bend:"]:not(.ctrls), .ctrls[style*="--bend:"] :is(.pbtn:not(.nobg), .time)'; // (the player's controls share one, scenes/player.js)
const bendBox = document.querySelector(".stagebox"), bendWas = new Map(); // the last map of each kind, stretched while the next one is made
let bendRest = 0;
function bendOne(e, now) {
  const cs = getComputedStyle(e), [kind, contrast, blur, tint, rim] = cs.getPropertyValue("--bend").trim().split(/\s+/), w = e.offsetWidth, h = e.offsetHeight; if (!BENDS[kind] || w < 4 || h < 4 || cs.backdropFilter === "none") return;
  const k = e.closest(".dev") ? GLASS_DP : 1, r = Math.min(parseFloat(cs.borderTopLeftRadius) || 0, w / 2, h / 2), ind = kind === "bar" ? bubbleOf(e, w, h, r, k) : null, same = kind + k + !!ind, was = bendWas.get(same);
  // (a size on its way somewhere, a slider dragged: its map is made once it stands still)
  const known = bendMaps.get(bendKey(kind, w, h, r, ind)); if (!known && was && !now) { clearTimeout(bendRest); bendRest = setTimeout(bendAll, 90, true); }
  const m = known || (was && !now ? null : bendMap(kind, w, h, r, k, ind)), use = m && m.ready ? m : was;
  if (m && m.ready) bendWas.set(same, m);
  const v = use && `url("#${bendLens(use, w, h, +blur ? +(blur * k).toFixed(2) : k < 1 ? 0 : .35)}")` + (+contrast ? ` url("#${bendContrast(+contrast, w, h, ind)}")` : "") /* (the bend reads single pixels of the page: a trace of blur keeps thin lines from breaking up) */;
  if (v && e.style.backdropFilter !== v) e.style.backdropFilter = v;
  if (!tint) return;
  // (until its picture is read a bar keeps the plain look its style gives it, or the picture before; while its size changes it
  // gets a coarser one each frame, so the bubble moves with its button. The shadow falls off as the shader's cube does: full
  // at the edge, half of it 3 dp out)
  const slot = "light" + same, l = bendLight(w, h, r, k, +tint, +rim, ind, slot, !known && !!was && !now), light = l.ready ? l : bendWas.get(slot); if (!light) return;
  bendWas.set(slot, light); if (e._light === light && e.style.background.includes("data:")) return;
  e._light = light; e.style.setProperty("--bub", "none"); e.style.background = `url("${light.url}") 0 0 / 100% 100% no-repeat`; e.style.boxShadow = `0 ${3 * k}px ${4 * k}px ${2.8 * k}px rgba(0,0,0,${+blur ? .16 : .22})`;
}
const bendSize = new ResizeObserver(l => l.forEach(({ target: e }) => e.isConnected ? bendOne(e.closest(BEND_PARTS)) : bendSize.unobserve(e)));
function bendAll(now) { bendBox.querySelectorAll(BEND_PARTS).forEach(e => { bendSize.observe(e); const tab = e.querySelector(".gsel"); if (tab) bendSize.observe(tab); bendOne(e, now === true); }); }
// (both run before the change is painted; of the styles that stories write all the time, only a glass's own counts)
if (lensOK) new MutationObserver(l => { if (l.some(m => m.type === "childList" ? m.addedNodes.length : m.target.style.getPropertyValue("--bend") && !m.target.style.backdropFilter.includes("#bend"))) bendAll(); })
  .observe(bendBox, { childList: true, subtree: true, attributes: true, attributeFilter: ["style"] });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ BENDS: () => BENDS, BEND_TABLE: () => BEND_TABLE, bendMaps: () => bendMaps, bendLenses: () => bendLenses,
  BEND_KEEP: () => BEND_KEEP, bendN: () => bendN, bendTrim: () => bendTrim, bendKey: () => bendKey,
  sideAt: () => sideAt, BEND_PX: () => BEND_PX, bendMap: () => bendMap, bendLens: () => bendLens,
  bendMask: () => bendMask, bendContrast: () => bendContrast, LIGHTS: () => LIGHTS, DARKNESS: () => DARKNESS,
  GLOSS: () => GLOSS, TINT: () => TINT, WHITE: () => WHITE, SHEEN: () => SHEEN, mixed: () => mixed, unit: () => unit,
  smooth: () => smooth, bendLight: () => bendLight, bubbleOf: () => bubbleOf, BEND_PARTS: () => BEND_PARTS,
  bendBox: () => bendBox, bendWas: () => bendWas, bendRest: () => bendRest, bendOne: () => bendOne,
  bendSize: () => bendSize, bendAll: () => bendAll },
  { bendN: v => (bendN = v), sideAt: v => (sideAt = v), bendMap: v => (bendMap = v), bendLens: v => (bendLens = v),
  bendMask: v => (bendMask = v), bendContrast: v => (bendContrast = v), bendLight: v => (bendLight = v),
  bubbleOf: v => (bubbleOf = v), bendRest: v => (bendRest = v), bendOne: v => (bendOne = v),
  bendAll: v => (bendAll = v) });
