// Regression checks, part 11 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
"use strict";
const { open, ok } = require("../harness.js");
const APP = { viewport: { width: 395, height: 860 }, touch: true };
// one check: the App view opened, run(p) and no page error
const on = (name, report, run, opts = {}) => ({ name: "dec12-speed-" + name, report: `Dec 12 (Max: "300ms+ delay sounds extreme"): ${report}`, async run() {
  const { p, ctx, errors } = await open("app/index.html", { ...APP, ...opts });
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
// the places of every card of the list, and whether any still waits to be drawn
const PLACES = () => { window.__places = () => { const t = $("list").getBoundingClientRect().top; return [...document.querySelectorAll("#list [data-row]")].map(e => { const r = e.getBoundingClientRect(); return `${e.dataset.row} ${Math.round(r.top - t)} ${Math.round(r.height)}`; }).join("\n"); };
  window.__waiting = () => document.querySelectorAll("#list .growwait").length;
  window.__drawn = id => new Promise(r => { const mo = new MutationObserver(() => { if ($("list").dataset.view === id) { mo.disconnect(); r(); } }); mo.observe($("list"), { attributes: true, attributeFilter: ["data-view"] }); }); };

module.exports = [
  on("a-long-tab-shows-its-first-page-first", "Player to Feed drew all of Feed's cards before it showed any.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); quickSection("feed"); await __rt.wait(1200); const whole = __places();
      quickSection("player"); await __rt.wait(600);
      const d = __drawn("feed"); switchSection("feed"); await d; const first = __waiting(); await __rt.wait(2500);
      return { first, left: __waiting(), same: __places() === whole, cards: whole.split("\n").length };
    });
    ok(r.first > 0, `the switch drew the whole tab at once: ${JSON.stringify(r)}`);
    ok(r.left === 0 && r.same, `the rest is drawn after it, every card where it was: ${JSON.stringify(r)}`);
  }, { init: PLACES }),
  on("a-touch-or-a-trip-finds-the-whole-tab", "with Feed drawn in two steps, a finger or Take me there must not meet a list that ends early.", async p => {
    const r = await p.evaluate(async () => {
      const out = {}; setPicker(false); quickSection("player"); await __rt.wait(600);
      let d = __drawn("feed"); switchSection("feed"); await d; out.held = __waiting(); { const at = $("scroller"), t = new Touch({ identifier: 1, target: at, clientX: 200, clientY: 700 }); for (const type of ["touchstart", "touchend"]) at.dispatchEvent(new TouchEvent(type, { touches: type === "touchstart" ? [t] : [], changedTouches: [t], bubbles: true, cancelable: true })); }
      // (since Dec 23 the touch itself does not draw the rest in its own frame, that stuck the first scroll; a finger that comes near the end of what is drawn still finds all of it)
      { const sc = $("scroller"); sc.scrollTop = sc.scrollHeight; sc.dispatchEvent(new Event("scroll")); } out.touched = __waiting();
      const last = [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetHeight && !e.closest(".kids, .dis")).at(-1).dataset.row;
      quickSection("player"); await __rt.wait(600);
      // (since Dec 25 a trip draws the tab as far as its card and a screen more, the rest once it is there: a card near the top, and the last)
      const keys = [...MEMBERS.feed.live, ...MEMBERS.feed.misc].filter(x => PREF[x] && parentsOk(x) && PREF[x].type === "boolean");
      out.trips = [];
      for (const k of [keys.at(-1), last]) {
        d = __drawn("feed"); goToSetting(k); await d; const row = () => document.querySelector(`#list [data-row="${k}"]`), there = !!row()?.offsetHeight; await __rt.wait(2500);
        const r = row().getBoundingClientRect(), sc = $("scroller").getBoundingClientRect(); out.trips.push({ k, there, left: __waiting(), seen: r.top >= sc.top - 1 && r.bottom <= sc.bottom + 1, sel: selected === k });
        quickSection("player"); await __rt.wait(600);
      }
      quickSection("player"); await __rt.wait(300); switchSection("feed"); await __rt.wait(140); switchSection("player"); await __rt.wait(60); switchSection("feed"); await __rt.wait(2500); out.quick = __waiting(); out.at = $("list").dataset.view;
      return out; });
    ok(r.held > 0 && r.touched === 0, `a finger near the end of what is drawn finds the rest there: ${JSON.stringify(r)}`);
    ok(r.trips.every(t => t.there && !t.left && t.seen && t.sel), `a trip to a card has it in place at once, lands on it and draws the rest: ${JSON.stringify(r.trips)}`);
    ok(r.quick === 0 && r.at === "feed", `quick switches leave nothing undrawn: ${JSON.stringify(r)}`);
  }, { init: PLACES }),
  on("one-tap-draws-the-preview-once", "Feed card layout drew the preview twice per tap.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); quickSection("feed"); await __rt.wait(1200);
      const n = renderCount; document.querySelector('.opt[data-set=morphe_feed_card_layout]:not([aria-pressed="true"])').click(); const draws = renderCount - n, held = selected;
      const was = $("stage")._scene, now = SCENES.feed(); return { draws, held, same: was === now }; });
    ok(r.draws === 1, `drawn ${r.draws} times`); ok(r.same && r.held === "morphe_feed_card_layout", `the one picture is the one for the new value and selection: ${JSON.stringify(r)}`);
  }),
  on("a-tap-does-not-restyle-the-page", "every tap cleared and set the app colours again, and the browser restyled the whole page.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); quickSection("player"); await __rt.wait(1200); const ph = $("phone"), vars = () => APP_VARS.map(v => ph.style.getPropertyValue(v)).join();
      const mo = new MutationObserver(() => {}); mo.observe(ph, { attributes: true, attributeFilter: ["style"] }); mo.observe(document.documentElement, { attributes: true, attributeFilter: ["style"] });
      const a = vars(); applyAppColors(); const writes = mo.takeRecords().length, same = a === vars();
      // another design and back: the colours one design sets and the other does not must go
      const t = theme, seen = {}; for (const d of ["m3", "glass", "yt", t]) { setTheme(d); applyAppColors(); seen[d] = vars(); APP_VARS.forEach(v => ph.style.removeProperty(v)); applyAppColors(); if (vars() !== seen[d]) return { d, got: seen[d], want: vars() }; }
      return { writes, same }; });
    ok(r.writes === 0 && r.same, `nothing is written for the same colours, and a design leaves none behind: ${JSON.stringify(r)}`);
  }),
  on("cards-left-alone-keep-their-fit", "only the cards a tap drew are fitted in it; the others must look as a full fit leaves them.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); const bad = [];
      for (const s of ["player", "feed", "comments"]) { if (!MEMBERS[s]) continue; quickSection(s); await __rt.wait(900);
        for (let i = 0; i < 4; i++) { const b = [...document.querySelectorAll("#list .row:not(.dis) [data-sw]")].filter(x => x.offsetParent)[i * 2]; if (!b) break; b.click();
          await new Promise(r => requestAnimationFrame(() => setTimeout(r, 0))); await __rt.wait(900); const a = __places(); listQuiet(() => fitLines($("list"))); if (__places() !== a) bad.push(s + " " + b.dataset.sw); } }
      return bad; });
    ok(!r.length, `a full fit moved cards after: ${r.join(", ")}`);
  }, { init: PLACES }),
];
