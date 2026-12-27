"use strict";
const { open, ok } = require("../harness.js");
module.exports = [{
  name: "dec26-a-previews-animations-end-with-its-drawing",
  report: "Dec 26 (performance analysis, L-35): the animations a preview starts from code went on after its drawing was taken off the page, and the page drew every frame for them: the progress line for the rest of its 11 s, the Gradient loading screen's shimmer for good",
  async run() {
    // every animation started from code is noted; left(): those still running on parts that are no longer on the page
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, init: () => {
      const all = [], real = Element.prototype.animate; Element.prototype.animate = function (...a) { const x = real.apply(this, a); all.push(x); return x; };
      const going = on => all.filter(a => a.playState === "running" && a.effect.target.isConnected === on).map(a => a.effect.target);
      window.__left = () => going(false).map(e => e.className); window.__on = c => going(true).filter(e => e.classList.contains(c)).length;
    } });
    const r = await p.evaluate(async () => {
      const wait = ms => new Promise(y => setTimeout(y, ms)), frame = () => new Promise(y => requestAnimationFrame(y)), canvas = $("canvas"), out = { left: [] };
      const until = async f => { for (let i = 0; i < 400 && !f(); i++) await wait(50); return !!f(); };
      setPicker(false); await wait(300);
      // each story in the place of the one before it
      const keys = Object.keys(SCN).filter(k => PREF[k] && inVersion(k)); out.keys = keys.length;
      for (const k of keys) { playScenario(k); await frame(); const l = __left(); if (l.length) out.left.push(`${k}: ${[...new Set(l)]}`); }
      stopScenario(); await until(() => !canvas.firstChild); out.last = __left();
      // the endless ones: running while the story plays, on its new drawing in its next round, and through its fade
      goToSetting("morphe_gradient_loading_screen"); await wait(600); select("morphe_gradient_loading_screen", "list");
      out.first = [__on("sk7"), __on("prog")]; const dev = canvas.querySelector(".dev");
      out.again = await until(() => !dev.isConnected); out.round = [__on("sk7"), __on("prog")]; out.old = __left();
      stopScenario(); await wait(200); out.fade = [__on("sk7"), __on("prog"), +canvas.classList.contains("show")];
      await until(() => !canvas.firstChild); out.gone = __left(); return out;
    });
    ok(r.keys > 300, `setup: ${r.keys} stories`);
    ok(!r.left.length, `${r.left.length} of ${r.keys} stories drew over one whose animations went on: ${r.left.slice(0, 3).join(" | ")}`);
    ok(!r.last.length, `after the last story was stopped: ${r.last.length} go on (${[...new Set(r.last)]})`);
    ok(r.first[0] && r.first[1] === 1 && r.again && r.round[0] === r.first[0] && r.round[1] === 1, `Gradient loading screen: shimmer and progress line ${r.first}, in its next round (${r.again}) ${r.round}`);
    ok(!r.old.length, `its next round: ${r.old.length} of the round before go on (${[...new Set(r.old)]})`);
    ok(r.fade[0] === r.first[0] && r.fade[1] === 1 && !r.fade[2], `while it fades out: shimmer, progress line and shown ${r.fade}`);
    ok(!r.gone.length, `after it was stopped: ${r.gone.length} go on (${[...new Set(r.gone)]})`);
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];
