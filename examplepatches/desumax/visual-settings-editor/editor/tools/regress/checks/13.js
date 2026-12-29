// Regression checks, part 13 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
"use strict";
const { open, ok } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } };
const APP = { viewport: { width: 360, height: 632 }, touch: true };
const on = (name, report, page, opts, run) => ({ name: "dec12-1640-" + name, report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });

module.exports = [
  on("glass-thumbnail-badges-grow-while-they-frost-over", "Dec 12 16:40 and 16:56 (Max): \"Glass thumbnail badges\" barely shows any change on or off; it should enlarge, change to frosted or unfrosted, and return. Both looks were dark, and switched in the New tab nothing moved. Dec 28: it \"is only showing 1 UI icon while listing several ... it needs a special animation to showcase all\".", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_feed_glass_badges"; quickSection(NEW_TAB); await __rt.wait(900); toggle(k);
      const sides = () => [...document.querySelectorAll("#canvas .dl7 > .side .dev")].map(d => [...d.querySelectorAll(".tgb7")].slice(0, 4)), at = e => +getComputedStyle(e).scale || 1, names = [], most = {}, white = {}; let plain = 1;
      for (const t0 = performance.now(); performance.now() - t0 < 5200 * scStretch;) { await __rt.wait(40); const [off, on] = sides(); if (!on || on.length < 4) continue;
        names[0] = [...new Set(on.map(e => e.dataset.b))].sort().join(); plain = Math.max(plain, ...off.map(at));
        for (const e of on) { const b = e.dataset.b, c = getComputedStyle(e), s = at(e); if (s > (most[b] || 0)) most[b] = s; if (s > 1.4 && /^rgba\(2\d\d, 2/.test(c.backgroundColor)) white[b] = 1; }
        if (Object.keys(white).length === 4 && on.every(e => at(e) === 1)) { const c = on.map(e => getComputedStyle(e)); return { names: names[0], plain, most, back: c.every(x => /blur\((2|0\.\d+)px\)|saturate/.test(x.backdropFilter)), off: off.every(e => getComputedStyle(e).backdropFilter === "none") }; } }
      return { names: names[0], most, white, plain }; });
    ok(r.names === "later,likes,time,views", `both phones have the four badges Morphe's text names: ${JSON.stringify(r)}`);
    ok(r.back && r.off && r.plain === 1 && Object.values(r.most).every(x => x > 1.4), `On, each badge grows, turns white frost while big and comes back as glass; Off, none moves: ${JSON.stringify(r)}`);
  }),
  on("a-preview-that-opens-never-covers-the-switched-card", "Dec 12 (found on Glass thumbnail badges): switched in the New tab, the preview opened over the card and its switch was out of reach.", "app/index.html", APP, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_feed_glass_badges"; CAT.newSince.keys.push(k); (CAT.newSince.added ||= {})[k] = new Date().toISOString().slice(0, 10); newOf = null; buildMembers(); // (reviewed Dec 28: New again for this check)
      setPicker(false); quickSection(NEW_TAB); await __rt.wait(900);
      const sw = () => document.querySelector(`[data-sw="${k}"]`).getBoundingClientRect(), bar = () => $("stick").getBoundingClientRect().bottom;
      for (let i = 0; i < 3; i++) { $("scroller").scrollTop += sw().y - innerHeight * .45; await __rt.wait(250); }
      const was = bar(); toggle(k); await __rt.wait(1500); return [was, bar(), sw().y].map(Math.round); });
    ok(r[1] > r[0] + 100 && r[2] >= r[1], `the preview opens and the switch stays below it (its edge before, after, the switch): ${r}`);
  }),
  on("scrub-thumbnails-to-preview-left-the-new-tab", "Dec 12 16:56 (Max): \"Scrub thumbnails to preview\" approved, move to correct section.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_feed_thumbnail_scrub"; quickSection(NEW_TAB); await __rt.wait(600); const inNew = !!document.querySelector(`[data-row="${k}"]`);
      goToSetting(k); await __rt.wait(1200); const row = document.querySelector(`[data-row="${k}"]`); return [inNew, section, !!row, !!(row && row.querySelector(".tag.new"))]; });
    ok(!r[0] && r[1] === "feed" && r[2] && !r[3], `in Feed, no New tag, not in the New tab (in New, its tab, shown, tagged): ${r}`);
  }),
  on("thumbnail-scrub-shows-many-pictures-and-a-smaller-hand", "Dec 12 16:40 (Max): \"Scrub thumbnails to preview\" include multiple image changes instead of just 2 as the finger swipes; finger icon 20% smaller.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { await __rt.show("morphe_feed_thumbnail_scrub"); const pics = new Set(), t0 = performance.now(); let hand = 0, last = "", open = null;
      while (performance.now() - t0 < 9000 * scStretch && !open) { await __rt.wait(16); const so = [...document.querySelectorAll("#canvas .dev .so7")].at(-1);
        if (so && +getComputedStyle(so).opacity > .5) { last = so.querySelector(".sf7").style.backgroundImage; pics.add(last); const d = so.closest(".dev"); hand = parseFloat(getComputedStyle(d.querySelector(".finger")).getPropertyValue("--fz")) / Math.min(40, Math.min(d.offsetWidth, d.offsetHeight) * .3); }
        else if (pics.size) open = document.querySelector("#canvas .dev .plv7"); }
      return [pics.size, +hand.toFixed(2), !!open && open.style.backgroundImage === last]; });
    ok(r[0] >= 6, `at least six pictures pass under the finger: ${r}`); ok(Math.abs(r[1] - .8) < .03, `the hand is 20% smaller: ${r}`); ok(r[2], `the video opens on the picture let go at: ${r}`);
  }),
];
