// Regression checks, part 49 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Bug hunt, Dec 29: how the settings list is drawn (list-render.js, list-fit.js).
"use strict";
const { open, ok, sleep } = require("../harness.js");
const HUNT = "Bug hunt, Dec 29: ";
// the App view in one design; tall enough to hold a whole tab when both cards of a check must be on screen
const app = async (design, run, height = 632) => {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height }, touch: true });
  try { await p.evaluate(d => { setTheme(d); applyTheme(); setPicker(false); }, design); await sleep(500); await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
};
const tab = async (p, id) => { await p.evaluate(id => quickSection(id), id); await sleep(1200); };
const tap = async (p, sel) => { const [x, y] = await p.evaluate(s => { const r = document.querySelector("#list " + s).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, sel); await p.touchscreen.tap(x, y); };
const show = (p, sel) => p.evaluate(s => { document.querySelector("#list " + s).scrollIntoView({ block: "center" }); return __rt.wait(300); }, sel);
// the names on screen in an area's box, and how many are cut
const names = (p, area) => p.evaluate(a => { const t = [...document.querySelectorAll(`#list .shared[data-area="${a}"] > .kin.duo2 > .row:not(.dis) .ttl`)].filter(e => e.offsetWidth); return { n: t.length, cut: t.filter(e => e.scrollWidth > e.clientWidth + 1).length }; }, area);

module.exports = [{
  name: "dec29-a-box-with-a-locked-card-shows-whole-names",
  report: HUNT + "with Ghost mode off, Navigation's Toolbar box stayed in two columns and cut names to 'Comp...', 'Notifi...'; with it on too, each time the tab was opened (Shorts > Right side the same)",
  async run() {
    for (const d of ["yt", "m3", "glass"]) await app(d, async p => {
      const whole = async (sec, area, when) => { await tab(p, sec); const r = await names(p, area); ok(r.n > 5, `${d}, ${area}: ${r.n} names`); ok(r.cut * 3 < r.n, `${d}, ${area}, ${when}: ${r.cut} of ${r.n} names cut`); };
      await whole("nav", "Toolbar", "Ghost mode off"); await whole("shorts", "Right side", "one card locked");
      await tab(p, "ghost"); await show(p, '[data-sw="morphe_ghost_play_enabled"]'); await tap(p, '[data-sw="morphe_ghost_play_enabled"]'); await sleep(900);
      ok(await p.evaluate(() => state.morphe_ghost_play_enabled === true), "setup: Ghost mode is not on");
      await whole("nav", "Toolbar", "Ghost mode on");
    });
  },
}, {
  name: "dec29-a-box-with-a-hidden-locked-card-keeps-its-one-column-through-a-redraw",
  report: HUNT + "a card nobody sees kept the Toolbar box in two columns: with the box one to a line, it went back to two for a frame when a card in it locked",
  async run() {
    await app("yt", async p => {
      await p.evaluate(() => { ensureMod(); setPref("morphe_ghost_play_enabled", true); afterChange("morphe_ghost_play_enabled", false); }); await tab(p, "nav");
      const r = await p.evaluate(async () => {
        const k = "morphe_ghost_play_enabled", box = () => document.querySelector('#list .shared[data-area="Toolbar"] > .kin.duo2'), out = [box().className];
        setPref(k, false); afterChange(k, true); // (its switch is on another tab)
        for (const t0 = performance.now(); performance.now() - t0 < 1400;) { await new Promise(requestAnimationFrame); if (out.at(-1) !== box().className) out.push(box().className); }
        return out;
      });
      ok(r.every(c => /\bone\b/.test(c)), "the box changed its columns: " + r.join(" > "));
    });
  },
}, {
  name: "dec29-a-lock-does-not-cut-off-the-next-tap",
  report: HUNT + "a toggle, a sub-settings pill or a heading tapped under a second after a switch locked other cards jumped to the end of its motion when the list was drawn anew",
  async run() {
    const A = "morphe_restore_home_feed";
    // the part that moves, and whether it still does
    const PARTS = [
      ["toggle", '[data-sw="morphe_expand_feed_post_text"]', '[data-sw="morphe_expand_feed_post_text"]', "gliding"],
      ["sub-settings fold", '[data-row="morphe_queue_type"] .kidbtn', '[data-kids-of="morphe_queue_type"]', "grid"],
      ["section fold", '.subhead[data-h="Tapping a video"]', '.subhead[data-h="Tapping a video"]', "fold"],
    ];
    await app("yt", async p => {
      await tab(p, "feed");
      for (const [what, press, part, kind] of PARTS) {
        let met = false;
        for (const wait of [760, 720, 800]) { // (again when nothing moved while the redraw was to come)
          await p.evaluate(k => { setPref(k, true); quickSection("nav"); quickSection("feed"); }, A); await sleep(700);
          await tap(p, `[data-sw="${A}"]`); await sleep(wait - 40);
          await p.evaluate(([part, kind]) => { window.__cut = (async () => {
            const q = () => document.querySelector("#list " + part), moves = { gliding: e => e.matches(".gliding, .glanding"), grid: e => e.getAnimations().some(a => a.playState === "running"), fold: e => !!e._fold && e._fold.anims[0].playState === "running" }[kind];
            let e = q(), was = false, cut = false, pending = false, moved = false;
            for (const t0 = performance.now(); performance.now() - t0 < 1500 && !(moved && !was && !relockRedraw);) {
              await new Promise(requestAnimationFrame);
              if (was && !e.isConnected) cut = true;
              e = q(); was = moves(e); if (was && !moved) { moved = true; pending = !!relockRedraw; }
            }
            return { cut, met: moved && pending };
          })(); }, [part, kind]);
          await tap(p, press); const r = await p.evaluate(() => window.__cut);
          ok(!r.cut, `${what}: drawn anew in the middle of its motion (tapped about ${wait} ms after the lock)`);
          if (met = r.met) break;
        }
        ok(met, `setup: no ${what} moved while the redraw was to come`);
      }
    }, 4300);
  },
}, {
  name: "dec29-reduced-motion-changes-cards-at-once",
  report: HUNT + "with the system's reduced motion on, cards and preview parts still folded, grew and faded when a toggle changed what is shown",
  async run() {
    await app("yt", async p => {
      await p.emulateMedia({ reducedMotion: "reduce" }); ok(await p.evaluate(() => GLIDE_REDUCED.matches), "setup: reduced motion is not on");
      for (const [sec, k] of [["explore", "morphe_hide_explore_button"], ["behaviour", "morphe_autoplay_control"], ["feed", "morphe_restore_home_feed"]]) {
        await tab(p, sec); await show(p, `[data-sw="${k}"]`);
        for (let i = 0; i < 2; i++) {
          const was = await p.evaluate(k => {
            window.__ran = (async () => { const seen = new Set();
              for (const t0 = performance.now(); performance.now() - t0 < 1300;) { await new Promise(requestAnimationFrame);
                for (const a of document.getAnimations()) { const e = a.effect.target, d = a.effect.getComputedTiming().duration; if (d > 20 && a.playState === "running" && a.constructor === Animation && (e.closest("#list") || a.effect.getKeyframes().some(f => "height" in f || "width" in f))) seen.add(`${e.getAttribute("class") || e.tagName} ${Math.round(d)} ms`); } }
              return [...seen]; })(); return state[k]; }, k);
          await tap(p, `[data-sw="${k}"]`); const ran = await p.evaluate(() => window.__ran);
          ok(await p.evaluate(k => state[k], k) !== was, `setup: ${k} was not changed`); ok(!ran.length, `${k}: still animated: ${ran.slice(0, 6).join(", ")}`);
          ok(await p.evaluate(() => !document.querySelector("#list .sidefade, #list .sizing, #list .going")), `${k}: something of a motion stayed behind`);
        }
      }
      // (another tab: the preview's frame grows or shrinks to the new screen's)
      const grew = await p.evaluate(async () => { const seen = [], h = new Set(), box = document.querySelector(".stagebox"); switchSection("player");
        for (const t0 = performance.now(); performance.now() - t0 < 900;) { await new Promise(requestAnimationFrame); h.add(box.offsetHeight); for (const a of box.getAnimations()) { const d = a.effect.getComputedTiming().duration; if (d > 20 && a.playState === "running") seen.push(Math.round(d)); } } return { ran: seen[0], h: h.size }; });
      ok(grew.h > 1, "setup: the preview has one height on both tabs"); ok(!grew.ran, `the preview's frame still grows over ${grew.ran} ms on a change of tab`);
    }, 1100);
  },
}, {
  name: "dec29-a-box-stays-one-to-a-line-while-a-found-locked-card-folds-away",
  report: HUNT + "a locked card found by a search, shown through a redraw (Morphe's late answer), then left: its box went to two columns while the card folded away, and back",
  async run() {
    await app("yt", async p => {
      const K = "morphe_hide_toolbar_create_button";
      await p.evaluate(() => { setPref("morphe_ghost_play_enabled", true); quickSection("misc"); setSearch(true); const q = $("q"); q.value = "create button"; q.dispatchEvent(new Event("input", { bubbles: true })); }); await sleep(900);
      await show(p, `[data-res="${K}"]`); await tap(p, `[data-res="${K}"] .ttl`); await sleep(1200);
      ok(await p.evaluate(K => section === "nav" && !!document.querySelector(`#list .row.dis[data-row="${K}"]`)?.offsetHeight, K), "setup: the locked card is not shown");
      await p.evaluate(() => commitAnswer()); await sleep(500);
      const sw = '[data-sw="morphe_hide_toolbar_cast_button"]'; await show(p, sw);
      await p.evaluate(() => { window.__cls = (async () => { const out = []; let went = false;
        for (const t0 = performance.now(); performance.now() - t0 < 1200;) { await new Promise(requestAnimationFrame); const b = document.querySelector('#list .shared[data-area="Toolbar"] > .kin'); if (out.at(-1) !== b.className) out.push(b.className); if (b.querySelector(".going")) went = true; }
        return { out, went }; })(); });
      await tap(p, sw); const r = await p.evaluate(() => window.__cls);
      ok(r.went, "setup: the locked card did not fold away"); ok(r.out.every(c => /\bone\b/.test(c)), "the box changed its columns: " + r.out.join(" > "));
    }, 1400);
  },
}, {
  name: "dec29-the-captions-and-theme-dialogs-change-at-once-with-reduced-motion",
  report: HUNT + "with reduced motion on, the parts of Customize captions and Theme colors still grew, slid and folded",
  async run() {
    await app("m3", async p => {
      await p.emulateMedia({ reducedMotion: "reduce" });
      const r = await p.evaluate(async () => {
        const slow = [], real = Element.prototype.animate; let taps = 0;
        Element.prototype.animate = function (k, o) { const d = typeof o === "number" ? o : o?.duration; if (d > 1 && this.closest("#dlgBox")) slow.push((this.id || this.className) + " " + d); return real.call(this, k, o); };
        const tap = async q => { for (const b of [...document.querySelectorAll("#dlgBox " + q)]) if (b.isConnected && b.offsetWidth) { b.click(); taps++; await __rt.wait(60); } };
        captionDialog(); await __rt.wait(300); await tap(".captabs button"); await tap("[data-captg]"); await tap("[data-captg]"); closeDialog(); await __rt.wait(300);
        const caps = taps; themeDialog(); await __rt.wait(300); await tap("[data-throle]"); closeDialog(); await __rt.wait(300);
        Element.prototype.animate = real; return { slow, caps, theme: taps - caps };
      });
      ok(r.caps > 5 && r.theme > 1, `setup: ${r.caps} and ${r.theme} taps`); ok(!r.slow.length, "still moving: " + [...new Set(r.slow)].slice(0, 6).join(", "));
    });
  },
}];
