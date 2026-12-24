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
  on("glass-thumbnail-badges-grow-while-they-frost-over", "Dec 12 16:40 and 16:56 (Max): \"Glass thumbnail badges\" barely shows any change on or off; it should enlarge, change to frosted or unfrosted, and return. Both looks were dark, and switched in the New tab nothing moved.", "index.html", WEB, async p => {
    // (not while the selection pulse of the preview runs, 1.12 times at about 3 s: the last sample could meet it)
    const r = await p.evaluate(async () => { const k = "morphe_feed_glass_badges", out = {};
      setPref("morphe_feed_watch_later_button", true); setPref(k, false); commit(); quickSection(NEW_TAB); await __rt.wait(900);
      const els = () => [document.querySelector(`#stage [data-k="${k}"].dur`), document.querySelector("#stage .tbb7")];
      const tone = c => { const [r, , , a = 1] = c.match(/[\d.]+/g).map(Number); return (r / 255) * a + (r ? 0 : -a); }; // -1 black, 1 white
      for (const v of [true, false]) { toggle(k); const rows = [], t0 = performance.now();
        while (performance.now() - t0 < 3200) { await __rt.wait(40); if (els().every(e => e && !e.getAnimations().some(a => a.id === "flash" || a.animationName === "flash"))) rows.push(els().map(e => { const c = getComputedStyle(e); return [e.getBoundingClientRect().width / e.offsetWidth, +(/blur\(([\d.]+)px/.exec(c.backdropFilter) || [0, 0])[1], tone(c.backgroundColor)]; })); }
        out[v] = [0, 1].map(i => { const s = rows.map(q => q[i]), big = s.filter(q => q[0] > 2); return [Math.max(...s.map(q => q[0])), Math.min(...big.map(q => q[2])), Math.max(...big.map(q => q[2])), ...s.at(-1).slice(0, 2)]; }); }
      const g = document.createElement("span"); g.className = "gb7"; document.body.append(g); out.ghost = getComputedStyle(g).backgroundColor; g.remove();
      return out; });
    for (const v of ["true", "false"]) for (const [max, dark, light, end, blur] of r[v]) ok(max > 2 && dark < -.9 && light > .3 && Math.abs(end - 1) < .02 && blur === (v === "true" ? 8 : 0), `each badge grows, goes between black and white frost while big and comes back to its size (${v}: largest, darkest and lightest while big, size and blur after): ${JSON.stringify(r)}`);
    ok(r.ghost === "rgba(0, 0, 0, 0)", `the Ghost mode button of the stories (.gb7) takes nothing of the badges' look: ${r.ghost}`);
  }),
  on("a-preview-that-opens-never-covers-the-switched-card", "Dec 12 (found on Glass thumbnail badges): switched in the New tab, the preview opened over the card and its switch was out of reach.", "app/index.html", APP, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_feed_glass_badges"; setPicker(false); quickSection(NEW_TAB); await __rt.wait(900);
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
