// Regression checks, part 59 (the slider's glass, Dec 29). Run them with tools/regress/regress.js.
"use strict";
const { open, ok, sleep } = require("../harness.js");
const REPORT = "Dec 29 (Max): \"One glass effect you forgot to enrich and update is the slider pill, it doesn't pop up on use, it doesn't animate or bend light, doesn't make the bar glow on use\"; then: \"the glow is next to the finger and fade in/out, not the whole bar\" and \"the static pill (when you don't tap and hold) does not get the new design\"";
// Customize captions' Size slider on the App view with a touch screen; d: the finger, the slider's box and what its glass is doing
const check = (name, run, { tier = 2, motion = null, design = "glass" } = {}) => ({ name: "dec29-slider-" + name, report: REPORT, async run() {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 740 }, touch: true, dpr: 3 });
  try {
    if (motion) await p.emulateMedia({ reducedMotion: motion });
    const box = await p.evaluate(async ([t, design]) => { setTheme(design); applyTheme(); setPicker(false); await __rt.wait(400); if (design === "glass") $("phone").dataset.gt = t; captionDialog(); await __rt.wait(900);
      window.sizeIn = () => document.querySelector("[data-caprange=size]"); const r = sizeIn().getBoundingClientRect(); return { x: r.x, y: r.y + r.height / 2, w: r.width }; }, [String(tier), design]);
    const c = await ctx.newCDPSession(p), touch = (type, x, y = box.y) => c.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y }] });
    const see = () => p.evaluate(() => { const s = window.knobs?.get(sizeIn()), g = document.querySelector(".sgknob")?.getBoundingClientRect(); return { value: +sizeIn().value, scroll: document.querySelector(".capscroll").scrollTop, on: !!s, cx: s?.cx, p: s?.p, w: g?.width, h: g?.height, canvas: !!document.querySelector(".sg canvas"), glow: +getComputedStyle(document.querySelector(".sgbar > u") || document.body).opacity }; });
    // a picture of the slider as rows of [r, g, b]: px(x, y) in CSS px from the slider's left and middle
    const shot = async () => { const clip = { x: box.x - 12, y: box.y - 24, width: box.w + 24, height: 48 }, b = (await p.screenshot({ clip })).toString("base64");
      const [w, h, d] = await p.evaluate(async b => { const i = new Image(); i.src = "data:image/png;base64," + b; await i.decode(); const c = document.createElement("canvas"); c.width = i.width; c.height = i.height; const g = c.getContext("2d"); g.drawImage(i, 0, 0); return [i.width, i.height, [...g.getImageData(0, 0, i.width, i.height).data]]; }, b);
      return { d, w, at: (x, y) => { const o = 4 * (Math.round((y + 24) * h / 48) * w + Math.round((x + 12) * w / clip.width)); return [d[o], d[o + 1], d[o + 2]]; }, blue: x => { let n = 0; for (let y = 0; y < h; y++) { const o = 4 * (y * w + Math.round((x + 12) * w / clip.width)); if (d[o + 2] > 170 && d[o + 2] - d[o] > 70) n++; } return n * 48 / h; } }; };
    await run({ p, box, touch, see, shot }); ok(!errors.length, errors.join("; "));
  } finally { await ctx.close(); }
} });
const at = (box, share) => box.x + 17 + share * (box.w - 34);

module.exports = [
  ...[[2, "full"], [1, "light"], [0, "flat"]].map(([tier, name]) => check("pops-up-and-glows-" + name, async ({ p, box, touch, see, shot }) => {
    const lit = (q, x) => q.at(x, 0)[0], rest = await shot(), x = at(box, .583); await touch("touchStart", x); await touch("touchMove", x + 30); await sleep(500);
    const s = await see(), cx = x + 30 - box.x; ok(s.on && s.p === 1 && s.w > 44 && s.h > 31, "the held pill did not grow: " + JSON.stringify(s));
    ok(Math.abs(s.cx - cx) < 1, "the pill is not under the finger: " + s.cx + ", finger " + cx); ok(s.canvas === tier > 0, "canvas: " + s.canvas);
    const g = await shot(), near = lit(g, cx - 34) - lit(rest, cx - 60), far = lit(g, 20) - lit(rest, 20); ok(s.glow === 1 && near > 25 && Math.abs(far) < 4, "the bar does not glow beside the finger only: " + JSON.stringify([s.glow, near, far]));
    if (tier) { const bar = g.blue(40), lens = g.blue(cx - 8); ok(bar > 6 && bar < 13 && lens > 10, "the bar is not larger seen through the glass: " + JSON.stringify([bar, lens])); }
    // (the glow is read on every frame in the page, so a slow computer sees its fade too)
    await p.evaluate(() => { window.glows = []; const f = () => { const u = document.querySelector(".sgbar > u"); if (!u) return; glows.push(+getComputedStyle(u).opacity); requestAnimationFrame(f); }; f(); });
    await touch("touchEnd");
    await sleep(1200); const e = await see(), glows = await p.evaluate(() => window.glows); ok(!e.on && !e.canvas && e.value > 100, "after letting go: " + JSON.stringify(e)); ok(glows.some(v => v > .05 && v < .95), "the glow went out at once: " + glows);
  }, { tier })),
  // the pill nobody touches: the same rim (red light above, blue below) and the bar, larger, inside it
  ...[[2, null, "full"], [1, null, "light"], [2, "reduce", "reduced-motion"]].map(([tier, motion, name]) => check("rests-as-glass-" + name, async ({ p, shot }) => {
    const cx = await p.evaluate(() => 17 + (sizeIn().offsetWidth - 34) * parseFloat(sizeIn().style.getPropertyValue("--pf"))), q = await shot(), top = q.at(cx, -11.5), low = q.at(cx, 11.5), bar = q.blue(cx - 8);
    ok(!(await p.evaluate(() => window.knobs.size)) && top[0] - top[2] > 15 && low[2] - low[0] > 25 && bar > 8 && bar < 16, "the resting pill is not the glass: " + JSON.stringify([top, low, bar]));
  }, { tier, motion })),
  // the hand-over from the glass to the browser's own thumb and bar must not be seen
  check("glass-rests-as-the-slider-itself", async ({ p, shot }) => {
    const own = await shot(); await p.evaluate(() => { knobStart(sizeIn(), knobShare(sizeIn())); cancelAnimationFrame(knobRaf); }); const glass = await shot(); await p.evaluate(() => knobEnd(knobs.get(sizeIn())));
    // (the glass sits between the screen's pixels, the browser's thumb on them: a value counts when no neighbour within a pixel has it: about 200, and 10000 for the painted pill it had before)
    const { d, w } = own; let n = 0; for (let k = 0; k < d.length; k++) { let least = 255; for (const y of [0, -w, w]) for (const x of [0, -1, 1]) { const v = glass.d[k + 4 * (x + y)]; if (v !== undefined) least = Math.min(least, Math.abs(d[k] - v)); } if (least > 24) n++; }
    ok(n < 600, "the glass at rest differs from the slider: " + n + " values");
  }),
  // a finger on the bar away from the pill: the pill was drawn under it, then back at its old place, then glided there
  check("a-press-far-away-never-jumps", async ({ p, box, touch }) => {
    await p.evaluate(() => { window.seen = []; const i = sizeIn(), f = () => { const s = knobs.get(i); seen.push(s ? s.cx : 17 + (i.offsetWidth - 34) * parseFloat(i.style.getPropertyValue("--pf"))); if (seen.length < 60) requestAnimationFrame(f); }; f(); });
    await sleep(60); await touch("touchStart", at(box, .95)); await sleep(1200); await touch("touchEnd");
    const seen = await p.evaluate(() => window.seen.map(Math.round)); ok(seen[seen.length - 1] > seen[0] + 50, "the pill did not go to the finger: " + seen);
    ok(seen.every((v, k) => !k || (v >= seen[k - 1] - 1 && v - seen[k - 1] < 70)), "the pill jumped: " + seen);
  }),
  // the same scroll with a finger that rested first: the pill was held already, and goes back to its value
  check("a-slow-scroll-keeps-the-value", async ({ p, box, touch, see }) => {
    const x = at(box, .2); await touch("touchStart", x); await sleep(250); const held = await see(); for (let i = 1; i < 8; i++) { await touch("touchMove", x, box.y - i * 8); await sleep(8); } await touch("touchEnd"); await sleep(1300);
    const e = await see(), said = await p.evaluate(() => sizeIn().closest(".capsl").querySelector(".capv").textContent); ok(held.on && e.scroll > 5, "nothing scrolled: " + JSON.stringify([held, e])); ok(!e.on && e.value === 100 && said === "100%", "the scroll changed the setting: " + e.value + ", " + said);
  }),
  // the browser's own sliders moved with such a scroll too, begun at once or after a rest
  ...[["glass", "reduce", "reduced-motion"], ["yt", null, "original"], ["m3", null, "morphe"]].map(([design, motion, name]) => check("a-scroll-keeps-the-value-" + name, async ({ p, box, touch, see }) => {
    ok(await p.evaluate(d => theme === d, design), "not in this design");
    for (const rest of [0, 250]) {
      const x = at(box, .2); await p.evaluate(() => { document.querySelector(".capscroll").scrollTop = 0; }); await touch("touchStart", x); await sleep(rest); for (let i = 1; i < 8; i++) { await touch("touchMove", x, box.y - i * 8); await sleep(8); } await touch("touchEnd"); await sleep(400);
      const e = await see(), said = await p.evaluate(() => sizeIn().closest(".capsl").querySelector(".capv").textContent); ok(e.scroll > 5, "nothing scrolled: " + JSON.stringify([rest, e])); ok(e.value === 100 && said === "100%", "the scroll changed the setting: " + JSON.stringify([rest, e.value, said]));
    }
    await p.evaluate(() => { document.querySelector(".capscroll").scrollTop = 0; }); await touch("touchStart", at(box, .2)); await touch("touchMove", at(box, .3)); await touch("touchEnd"); await sleep(300); ok((await see()).value < 80, "a slide no longer moves the slider");
  }, { design, motion })),
  // the graphics taken back by the system (Android does it to an app in the background) left the pill at rest invisible
  check("rests-as-glass-after-lost-graphics", async ({ p }) => {
    const seen = await p.evaluate(async () => { const G = glassGL(); G.cv.getContext("webgl2").getExtension("WEBGL_lose_context").loseContext(); glassFree.push(G); knobPic = ""; knobPicture();
      const i = new Image(); i.src = $("phone").style.getPropertyValue("--g-knob-pic").slice(4, -1).replace(/"/g, ""); await i.decode(); const c = document.createElement("canvas"); c.width = i.width; c.height = i.height; const g = c.getContext("2d"); g.drawImage(i, 0, 0);
      return g.getImageData(0, 0, i.width, i.height).data.filter((v, k) => k % 4 === 3 && v > 40).length / (i.width * i.height); });
    ok(seen > .5, "the resting pill is drawn empty: " + seen);
  }),
  check("a-tap-glides-from-the-old-place", async ({ p, box, see }) => {
    await p.evaluate(() => { window.seen = []; const go = () => { const s = window.knobs?.get(sizeIn()); if (s) seen.push([s.cx, s.p]); requestAnimationFrame(go); }; go(); });
    await p.touchscreen.tap(at(box, .15), box.y); await sleep(1500); const seen = await p.evaluate(() => seen), e = await see(), a = 17 + .583 * (box.w - 34), b = 17 + (e.value - 30) / 120 * (box.w - 34);
    ok(e.value < 60 && !e.on, JSON.stringify(e)); ok(seen.length > 5 && Math.abs(seen[0][0] - a) < 12 && seen.some(q => q[0] < a - 30 && q[0] > b + 30) && Math.max(...seen.map(q => q[1])) > .9, "no glide: " + JSON.stringify(seen.slice(0, 8)));
  }),
  check("a-scroll-does-not-wake-it", async ({ box, touch, see }) => {
    const x = at(box, .3); await touch("touchStart", x); for (let i = 1; i < 6; i++) { await touch("touchMove", x, box.y - i * 8); await sleep(8); } await sleep(250); const s = await see(); await touch("touchEnd"); await sleep(300);
    const e = await see(); ok(s.scroll > 5 && !s.on && !e.on, JSON.stringify([s, e])); ok(e.value === 100, "the scroll changed the setting: " + e.value);
  }),
  check("stays-plain-with-reduced-motion", async ({ box, touch, see }) => {
    await touch("touchStart", at(box, .5)); await touch("touchMove", at(box, .7)); await sleep(300); const s = await see(); await touch("touchEnd"); ok(!s.on && s.value > 100, JSON.stringify(s));
  }, { motion: "reduce" }),
];
