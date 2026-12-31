"use strict";
const { open, ok } = require("../harness.js");
const phone = async (o = {}) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...o });
  await r.p.evaluate(() => { setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(true, null); morpheEnter(); });
  await r.p.waitForTimeout(600); return r;
};
const REPORT = "Dec 24 (Max): \"I want more refinement of timings, frame drops, etc. especially at the heaviest glass\"";
const HUNT = "Dec 24 (Max): \"navigate around the UI, enabling disabling things, testing animations, hunting edge cases\"";

module.exports = [{
  name: "dec24-a-group-folding-never-redraws-its-glass-rim",
  report: REPORT + " (the rim was one box as tall as the card group, so it was drawn anew at every frame of a fold)",
  async run() {
    const bad = [], { p, ctx, errors } = await phone();
    try {
      for (const sec of ["comments", "ambient"]) {
        await p.evaluate(s => { setPicker(false); quickSection(s); }, sec); await p.waitForTimeout(1200);
        for (const step of ["first tap", "second tap"]) {
          const r = await p.evaluate(async () => {
            const row = window.foldRow = window.foldRow || [...document.querySelectorAll("#list .group > .unit > .row:not(.dis)")].find(r => r.querySelector(":scope > .side > .lt7")).dataset.row;
            const now = () => document.querySelector(`#list .row[data-row="${row}"]`), unit = () => now().closest(".unit"), rim = new Set(), high = new Set(); let scrolls = 0;
            now().querySelector(":scope > .side > .lt7").click();
            for (const t0 = performance.now(); performance.now() - t0 < 1500;) {
              const u = unit(); high.add(u.offsetHeight); rim.add(["::before", "::after"].map(s => getComputedStyle(u, s).height).join()); scrolls = Math.max(scrolls, u.scrollTop, u.scrollHeight - u.clientHeight > 1 && getComputedStyle(u).overflowY === "hidden" ? 1 : 0);
              await new Promise(requestAnimationFrame);
            }
            return { rim: [...rim], high: high.size, scrolls };
          });
          ok(r.high > 2, `${sec}, ${step}: setup: the group did not change its height`);
          if (r.rim.length > 1) bad.push(`${sec}, ${step}: the rim had ${r.rim.length} sizes in ${r.high} heights`);
          if (r.scrolls) bad.push(`${sec}, ${step}: the group can scroll inside itself`);
        }
        await p.evaluate(() => { delete window.foldRow; });
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-work-for-later-waits-until-the-motion-has-landed",
  report: REPORT + " (screens drawn ahead and glass maps made ahead ran in the tail of the tap's own motion)",
  async run() {
    const { p, ctx, errors } = await phone(); let r;
    try {
      await p.evaluate(() => { setPicker(false); quickSection("player"); }); await p.waitForTimeout(1500);
      r = await p.evaluate(async () => {
        // page work (elements read or written) done in idle time while something the tap set off still moves
        let idle = false, work = 0, held = 0, after = 0;
        const moving = () => liquidSessions.size > 0 || ["list", "tabs"].some(id => $(id).getAnimations({ subtree: true }).some(a => a.playState === "running" && isFinite(a.effect.getComputedTiming().endTime)));
        const ric = window.requestIdleCallback; window.requestIdleCallback = (f, o) => ric(d => { idle = true; const m = moving(), was = work; try { f(d); } finally { idle = false; if (m) held += work - was; else after += work - was; } }, o);
        for (const [o, k] of [[Element.prototype, "getBoundingClientRect"], [Element.prototype, "insertAdjacentHTML"], [window, "getComputedStyle"]]) { const f = o[k]; o[k] = function (...a) { if (idle) work++; return f.apply(this, a); }; }
        // one long motion in the list, as a fold's, with the cards drawn anew at its start
        readyClear(); renderList(); const a = $("list").animate([{ opacity: .99 }, { opacity: 1 }], 2200);
        $("app").dispatchEvent(new Event("scroll")); await a.finished; const during = held; await new Promise(y => setTimeout(y, 2500));
        return { during, after };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!r.during, `${r.during} reads and writes in idle time while the list still moved`);
    ok(r.after > 0, "setup: nothing was made ahead at rest");
  },
}, {
  name: "dec24-a-value-wheel-at-rest-is-part-of-its-card",
  report: REPORT + " (each wheel was a layer of its own at rest, with more for the cards around it: a tap that drew the group again waited on the graphics chip for all of them)",
  async run() {
    const { p, ctx, errors } = await phone(); let r;
    try {
      await p.evaluate(() => { setPicker(false); quickSection("danmaku"); const t = document.querySelector("#list .mainsw .lt7[aria-checked=false]"); if (t) t.click(); }); await p.waitForTimeout(2200);
      r = await p.evaluate(async () => {
        const w = [...document.querySelectorAll("#list .row:not(.dis) .wheel:not(.off)")][0]; $("scroller").scrollTop += w.getBoundingClientRect().top - 500; await new Promise(y => setTimeout(y, 300));
        const b = w.getBoundingClientRect(); return { rest: [...document.querySelectorAll("#list .wheel .wtrack")].filter(e => getComputedStyle(e).willChange !== "auto").length, x: b.x + b.width / 2, y: b.y + b.height / 2 };
      });
      await p.mouse.move(r.x, r.y); await p.mouse.down(); for (let i = 1; i < 5; i++) { await p.mouse.move(r.x, r.y - i * 8); await p.waitForTimeout(30); }
      r.turning = await p.evaluate(() => { const t = document.querySelector("#list .wheel.turning .wtrack"); return t && getComputedStyle(t).willChange; });
      await p.mouse.up(); await p.waitForTimeout(900);
      r.after = await p.evaluate(() => [...document.querySelectorAll("#list .wheel .wtrack")].filter(e => getComputedStyle(e).willChange !== "auto").length);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r.turning === "transform", `a wheel being turned has no layer of its own (${r.turning})`);
    ok(!r.rest && !r.after, `${r.rest} wheels at rest and ${r.after} after a turn keep a layer of their own`);
  },
}, {
  name: "dec24-a-tap-styles-only-what-it-changed",
  report: REPORT + " (three style rules ending in \"any part\", and a second pass over the new cards, had whole cards and groups styled again at every tap)",
  async run() {
    const { p, ctx, errors } = await phone(), n = {};
    try {
      const cdp = await ctx.newCDPSession(p);
      for (const sec of ["feed", "sponsorblock"]) {
        await p.evaluate(s => { setPicker(false); quickSection(s); }, sec); await p.waitForTimeout(1500); await p.evaluate(() => growRelease()); await p.waitForTimeout(700);
        const ev = [], on = e => ev.push(...e.value); cdp.on("Tracing.dataCollected", on);
        await cdp.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["devtools.timeline"] } });
        const r = await p.evaluate(async () => {
          const t = [...document.querySelectorAll("#list .row:not(.dis) .lt7[data-sw]")].find(e => e.offsetParent && !SCN[e.dataset.sw]) /* (a story's phones are drawn anew too) */, row = t.closest(".row").dataset.row, on = () => document.querySelector(`#list .row[data-row="${row}"] .lt7`).getAttribute("aria-checked"), was = on(), old = new Set(document.querySelectorAll("#list *"));
          t.click(); void document.body.offsetHeight; await new Promise(y => requestAnimationFrame(y)); const all = document.querySelectorAll("#list *");
          return { moved: on() !== was, fresh: [...all].filter(e => !old.has(e)).length, all: all.length };
        });
        const done = new Promise(y => cdp.once("Tracing.tracingComplete", y)); await cdp.send("Tracing.end"); await done; cdp.off("Tracing.dataCollected", on);
        n[sec] = { ...r, styled: ev.filter(e => e.name === "UpdateLayoutTree").reduce((s, e) => s + (e.args.elementCount || 0), 0) };
        await p.waitForTimeout(900);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(n));
    for (const [s, r] of Object.entries(n)) ok(r.fresh > 0 && r.fresh < r.all, `${s}: setup: ${r.fresh} of ${r.all} parts drawn anew`);
    // (a fixed limit, as a tap may draw next to nothing anew: 402 and 495 parts now, 983 and 1247 with the report's bug)
    const bad = Object.entries(n).filter(([, r]) => r.styled > 700).map(([s, r]) => `${s}: ${r.styled} parts styled for ${r.fresh} new ones`);
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-a-change-of-many-settings-glides-only-the-toggles-on-screen",
  report: REPORT + " (every toggle of the list glided, 18 on Feed, most of them off the screen)",
  async run() {
    const { p, ctx, errors } = await phone(); let r;
    try {
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await p.waitForTimeout(1500); await p.evaluate(() => growRelease()); await p.waitForTimeout(700);
      r = await p.evaluate(async () => {
        const at = () => Object.fromEntries([...document.querySelectorAll("#list [data-sw]")].map(x => [x.dataset.sw, x.getAttribute("aria-checked")])), before = at();
        const glided = new Set(), anim = Element.prototype.animate; Element.prototype.animate = function (...a) { const x = this.closest("#list [data-sw]"); if (x) glided.add(x); return anim.apply(this, a); };
        const ks = Object.keys(at()).filter(k => typeof state[k] === "boolean").filter((k, i) => i % 4 === 0), flip = () => { setPrefs(Object.fromEntries(ks.map(k => [k, !state[k]]))); commit(); }; // (Original / Morphe no longer changes the list)
        flip(); await new Promise(y => setTimeout(y, 1500)); // (once to learn which toggles differ, then back with one of them in view)
        const now = at(), k = Object.keys(now).find(k => before[k] !== undefined && before[k] !== now[k] && document.querySelector(`#list [data-sw="${k}"]`).offsetWidth); document.querySelector(`#list [data-sw="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(y => setTimeout(y, 400));
        glided.clear(); flip();
        await new Promise(y => setTimeout(y, 60)); const moving = [...document.querySelectorAll("#list [data-sw]")].filter(x => x.matches(".gliding, .still, .lqhold") || x.getAnimations({ subtree: true }).length || glided.has(x));
        const seen = x => { const b = x.getBoundingClientRect(); return b.bottom > -80 && b.top < innerHeight + 80; }, out = moving.filter(x => !seen(x)).length, inn = moving.length - out;
        await new Promise(y => setTimeout(y, 1500)); const after = at();
        return { out, inn, changed: Object.keys(after).filter(k => now[k] !== undefined && now[k] !== after[k]).length };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(r));
    ok(r.changed > 3 && r.inn > 0, `setup: ${r.changed} toggles changed, ${r.inn} glided in view`);
    ok(!r.out, `${r.out} toggles off the screen glided (${r.inn} on it)`);
  },
}, {
  name: "dec24-a-long-group-below-the-page-comes-card-by-card",
  report: REPORT + " (Feed's 89 cards below its first page came in one frame, the longest after its card opened)",
  async run() {
    const { p, ctx, errors } = await phone({ viewport: { width: 360, height: 744 } }); /* (the group's name just below the first page: it waits whole) */ let r;
    try {
      r = await p.evaluate(async () => {
        const steps = [], hidden = () => new Set([...document.querySelectorAll("#list .row")].filter(e => e.closest(".growwait"))); let last = null;
        document.querySelector('#pickGrid [data-group="g_feed"]').click();
        for (const t0 = performance.now(); performance.now() - t0 < 6000;) { await new Promise(requestAnimationFrame); const h = hidden(); if (last) { const n = [...last].filter(e => e.isConnected && !h.has(e)).length; if (n) steps.push(n); } if (last && last.size && !h.size) break; last = h; }
        return { steps, most: Math.max(0, ...steps), all: steps.reduce((a, b) => a + b, 0) };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(r));
    ok(r.all > 60, `setup: ${r.all} cards waited below the page`);
    ok(r.most <= 24, `${r.most} cards came in one frame`);
  },
}, {
  name: "dec24-closing-search-brings-a-long-screen-back-first-page-first",
  report: HUNT + " (closing search drew all of Feed in one step, also when only the menu came back over it)",
  async run() {
    const { p, ctx, errors } = await phone(); const r = {};
    try {
      for (const from of ["screen", "menu"]) {
        await p.evaluate(m => { quickSection("feed"); setPicker(m, null); }, from === "menu"); await p.waitForTimeout(1500); await p.evaluate(() => growRelease());
        await p.evaluate(() => $("btnSearch").click()); await p.waitForTimeout(700);
        r[from] = await p.evaluate(async () => {
          $("qClose").click(); const list = $("list"), waiting = () => [...list.querySelectorAll(".row")].filter(e => e.closest(".growwait")).length;
          const at = { view: list.dataset.view, menu: pickerOpen, waits: waiting() }; setPicker(false); await new Promise(y => setTimeout(y, 3000)); return { ...at, left: waiting() }; // (behind the menu they wait until it closes)
        });
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(r));
    for (const [from, x] of Object.entries(r)) {
      ok(x.view === "feed" && x.menu === (from === "menu"), `setup, from the ${from}: ${JSON.stringify(x)}`);
      ok(x.waits > 60, `from the ${from}: only ${x.waits} cards waited for the first page`);
      ok(!x.left, `from the ${from}: ${x.left} cards never came`);
    }
  },
}, {
  name: "dec24-folding-a-section-leaves-the-other-toggles-their-width",
  report: HUNT + " (Fullscreen: with \"On the player\" folded, the next tap made seven other toggles 22 px narrower)",
  async run() {
    const { p, ctx, errors } = await phone(); let r;
    try {
      await p.evaluate(() => { setPicker(false); quickSection("fullscreen"); }); await p.waitForTimeout(1500); await p.evaluate(() => growRelease()); await p.waitForTimeout(500);
      r = await p.evaluate(async () => {
        const wide = () => Object.fromEntries([...document.querySelectorAll("#list .row > .side > .lt7")].filter(e => e.offsetWidth).map(e => [e.closest(".row").dataset.row, e.offsetWidth]));
        const before = wide(); document.querySelector("#list .bandbtn").click(); await new Promise(y => setTimeout(y, 1000));
        fitLinesSoon(); await new Promise(y => setTimeout(y, 300)); const after = wide();
        return { left: Object.keys(after).length, folded: Object.keys(before).length - Object.keys(after).length, moved: Object.keys(after).filter(k => before[k] !== after[k]).map(k => `${k} ${before[k]} to ${after[k]}`) };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(r));
    ok(r.left > 3 && r.folded > 0, `setup: ${r.left} toggles left, ${r.folded} folded`);
    ok(!r.moved.length, `toggles changed width: ${r.moved.join(", ")}`);
  },
}, {
  name: "dec24-a-switch-draws-only-the-cards-it-changed",
  report: "Dec 24 (Max): \"Continue to next speed target\" (one switch on Feed made 30 cards new and one on Player 9, with 1 changed: every heading and locked card, and area boxes whose rows had been put in another order)",
  async run() {
    const { p, ctx, errors } = await phone(), out = {};
    try {
      for (const sec of ["feed", "player", "misc"]) {
        await p.evaluate(s => { setPicker(false); quickSection(s); }, sec); await p.waitForTimeout(1500); await p.evaluate(() => growRelease()); await p.waitForTimeout(700);
        out[sec] = await p.evaluate(async () => {
          const cards = () => [...document.querySelectorAll("#list > :not(.group), #list > .group > *")], row = [...document.querySelectorAll("#list .row:not(.dis) .lt7[data-sw]")].find(e => e.offsetParent).closest(".row").dataset.row;
          const tap = async () => { const was = new Map(cards().map(c => [srcKey(c.__src), c])); document.querySelector(`#list .row[data-row="${row}"] .lt7`).click(); const now = cards(), fresh = now.filter(c => was.get(srcKey(c.__src)) !== c); await new Promise(y => setTimeout(y, 1600)); return { fresh: fresh.length, same: fresh.filter(c => was.get(srcKey(c.__src))?.__src === c.__src).map(c => srcKey(c.__src)) }; };
          await tap(); const r = await tap(); // (the first tap also draws what opening the screen had touched)
          return { ...r, heads: document.querySelectorAll("#list :is(.subhead, .gtitle)").length, counted: document.querySelectorAll("#list .gn").length, locked: document.querySelectorAll("#list .group > .row.dis, #list .unit > .row.dis:first-child").length };
        });
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(out));
    const all = Object.values(out), sum = k => all.reduce((a, r) => a + r[k], 0);
    ok(all.every(r => r.fresh > 0) && sum("heads") > 5 && sum("counted") > 0 && sum("locked") > 3, `setup: ${JSON.stringify(out)}`);
    const bad = Object.entries(out).filter(([, r]) => r.same.length).map(([s, r]) => `${s}: ${r.same.length} unchanged cards drawn anew (${r.same.slice(0, 5).join(", ")})`);
    ok(!bad.length, bad.join(" | "));
  },
}];
