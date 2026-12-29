"use strict";
const { open, ok } = require("../harness.js");
// Max, Dec 25: "group screens into tabs toggle doesn't have an animation when toggled...needs to be smoothed out. See if
// any other setting doesn't have an animation." Each part is read in the first frame drawn after the tap (or after the
// later redraw that moved it): a change that eases is still where it was then, one without an animation is at its end.
const SAID = "Dec 25 (Max): \"group screens into tabs toggle doesn't have an animation when toggled ... See if any other setting doesn't have an animation\"";
const phone = async (o = {}) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...o });
  await r.p.evaluate(() => {
    window.twait = ms => new Promise(y => setTimeout(y, ms));
    window.tcard = k => document.querySelector(`#list .row[data-row="${k}"]`);
    window.tframeH = () => document.querySelector(".stagebox").offsetHeight;
    window.tat = async (sec, k) => { setPicker(false); switchSection(sec); await twait(900); growRelease(); tcard(k).scrollIntoView({ block: "center" }); await twait(900); };
    window.ttap = k => tcard(k).querySelector(":scope > .side > .lt7, :scope > .side > .sw").click();
    // after each frame's layout and scroll corrections
    window.tdrawn = () => new Promise(y => requestAnimationFrame(() => { const c = new MessageChannel(); c.port1.onmessage = y; c.port2.postMessage(0); }));
  });
  return r;
};
const run = async (o, fn) => { const { p, ctx, errors } = await phone(o); try { const r = await p.evaluate(fn); ok(!errors.length, errors.join("; ")); return r; } finally { await ctx.close(); } };

module.exports = [{
  name: "dec25-group-screens-into-tabs-fades-between-its-two-menus",
  report: SAID + ": the menu's cards changed in one frame, and on a tall screen the rows under them jumped",
  async run() {
    const tapMenu = async () => {
      setPicker(true); await twait(900);
      const tog = () => document.querySelector("#pickGrid [data-group-toggle]"), out = [];
      for (let i = 0; i < 2; i++) {
        const y = tog().getBoundingClientRect().top, n = document.querySelectorAll("#pickGrid .pick").length; tog().click();
        const old = document.querySelector(".pgout"), now = document.querySelector("#pickGrid .pg");
        out.push({ old: old ? old.querySelectorAll(".pick").length === n && +getComputedStyle(old).opacity > .8 : false, now: +getComputedStyle(now).opacity, moved: Math.abs(tog().getBoundingClientRect().top - y) });
        await twait(700); out[i].left = document.querySelectorAll(".pgout").length;
      }
      if (grouped) { tog().click(); await twait(700); }
      setCustomOrder(SECTIONS.map(s => s.id).reverse()); applyOrder(); renderBar(); await twait(300); askOrderReset(); document.querySelector("[data-dlg-ok]").click(); out.reset = document.querySelectorAll(".pgout").length;
      return { taps: out, reset: out.reset };
    };
    for (const viewport of [{ width: 395, height: 860 }, { width: 1200, height: 1900 }]) {
      const r = await run({ viewport }, tapMenu), on = `${viewport.width}x${viewport.height}`;
      r.taps.forEach((t, i) => { ok(t.old, `${on} tap ${i + 1}: the old cards are gone at once`); ok(t.now < .2, `${on} tap ${i + 1}: the new cards are there at once (opacity ${t.now})`); ok(t.moved < 12, `${on} tap ${i + 1}: the row jumped ${Math.round(t.moved)} px`); ok(!t.left, `${on} tap ${i + 1}: the old cards stayed`); });
      ok(r.reset === 1, `${on}: Reset order changes the cards at once`);
    }
  },
}, {
  name: "dec25-the-preview-area-eases-open-and-shut-in-tabs-without-one",
  report: SAID + ": Discord Rich Presence, Ghost mode and Player button action opened a 320 px preview in one frame and closed it the same way; Glass thumbnail badges in the New tab too",
  async run() {
    const r = await run({}, async () => {
      const out = {}, gh = "morphe_ghost_play_enabled";
      await tat("ghost", gh); ttap(gh); await tdrawn(); out.open = tframeH(); await twait(1300); out.opened = tframeH();
      stopScenario(); await tdrawn(); out.shut = tframeH(); await twait(900); out.gone = tframeH();
      const k = "morphe_feed_glass_badges"; CAT.newSince.keys.push(k); (CAT.newSince.added ||= {})[k] = new Date().toISOString().slice(0, 10); newOf = null; buildMembers(); // (reviewed Dec 28: New again for this check)
      await tat("new", k); ttap(k); await tdrawn(); await tdrawn(); out.tab = tframeH(); await twait(900); out.tabbed = tframeH();
      return out;
    });
    ok(r.opened > 300 && r.tabbed > 300 && r.gone === 0, `setup: the preview did not open and close: ${JSON.stringify(r)}`);
    ok(r.open < 160, `opened to ${r.open} px at once`); ok(r.shut > 160, `closed to ${r.shut} px at once`); ok(r.tab < 200, `New tab: opened to ${r.tab} px at once`);
  },
}, {
  name: "dec25-a-card-that-locks-again-does-not-jump-taller-first",
  report: SAID + ": Glass player controls tint (and others whose switch went off) grew by the \"Needs ...\" line in one frame",
  async run() {
    const r = await run({}, async () => {
      const out = [];
      for (const [sec, k, x] of [["new", "morphe_glass_player_control_buttons", "morphe_glass_player_control_buttons_tint"], ["feed", "morphe_hide_keyword_content_home", "morphe_hide_keyword_content_phrases"]]) {
        await tat(sec, k); if (!V(k)) { ttap(k); await twait(1500); }
        const h = tcard(x).offsetHeight; ttap(k); await tdrawn(); out.push({ x, h, now: tcard(x).offsetHeight, locked: tcard(x).classList.contains("dis") }); await twait(1500);
      }
      return out;
    });
    for (const c of r) { ok(c.h > 60 && c.locked, `setup: ${JSON.stringify(c)}`); ok(Math.abs(c.now - c.h) < 8, `${c.x}: ${c.h} to ${c.now} px at once`); }
  },
}, {
  name: "dec25-toggles-in-two-columns-glide-to-one-and-back",
  report: SAID + ": DeArrow's title toggles changed between two columns and one in one frame",
  async run() {
    const r = await run({}, async () => {
      delete MERGED.morphe_dearrow_titles_icon; buildMembers(); renderAll(); // (the switch Morphe 2.9 made into a list has its row again: no group of today changes its columns on a tap)
      const k = "morphe_dearrow_titles_home", all = ["home", "subscription", "search", "player", "library"].map(x => "morphe_dearrow_titles_" + x), out = [];
      await tat("dearrow", k);
      const read = () => all.map(x => { const b = tcard(x).getBoundingClientRect(); return [b.left, b.top, b.width]; });
      for (let i = 0; i < 2; i++) {
        let was = read(), jump = 0, turned = 0; ttap(k);
        for (const t0 = performance.now(); performance.now() - t0 < 1500;) { await tdrawn(); const now = read(); // (the frame the widths change in: the toggles are still where they were)
          if (now.some((n, j) => Math.abs(n[2] - was[j][2]) > 20)) { turned++; jump = Math.max(jump, ...now.map((n, j) => Math.max(Math.abs(n[0] - was[j][0]), Math.abs(n[1] - was[j][1])))); } was = now; }
        out.push({ turned, jump });
      }
      return out;
    });
    r.forEach((t, i) => { ok(t.turned, `setup: tap ${i + 1} changed no columns`); ok(t.jump < 45, `tap ${i + 1}: a toggle jumped ${Math.round(t.jump)} px`); });
  },
}, {
  name: "dec25-a-groups-notice-unfolds-and-folds",
  report: SAID + ": the notice in Player controls background's group came and went in one frame, 72 px",
  async run() {
    const r = await run({}, async () => {
      const k = "morphe_hide_player_control_buttons_background", out = [], note = () => document.querySelector(`#list .kids.open[data-kids-of="${k}"] > .kin > .kidnote`)?.getBoundingClientRect().height || 0;
      await tat("player", k);
      for (let i = 0; i < 2; i++) { let was = note(), jump = 0; const from = was; ttap(k); for (const t0 = performance.now(); performance.now() - t0 < 1500;) { await tdrawn(); const now = note(); if (!was || !now) jump = Math.max(jump, Math.abs(now - was)); was = now; } out.push({ from, to: was, jump }); }
      return out;
    });
    r.forEach((t, i) => { ok((t.from > 40) !== (t.to > 40), `setup: tap ${i + 1} ${JSON.stringify(t)}`); ok(t.jump < 30, `tap ${i + 1}: the notice changed by ${Math.round(t.jump)} px at once`); });
  },
}];
