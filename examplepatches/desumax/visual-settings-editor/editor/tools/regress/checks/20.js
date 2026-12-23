"use strict";
const { open, ok } = require("../harness.js");

function app(name, report, run) {
  return { name: "dec20-nav-" + name, report, async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 800 }, touch: true });
    try {
      await p.evaluate(async () => {
        setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); await document.fonts.ready;
        setPicker(false); quickSection("fullscreen");
      });
      await run(p);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  } };
}
module.exports = [
  app("back-during-bar-fade", "Quick Back and re-entry carried the last card's opaque bar into the next opening.", async p => {
    await p.evaluate(() => setPicker(true, null));
    await p.locator("#pickGrid [data-group=g_app]").tap();
    const before = await p.evaluate(() => {
      const fade = motion.get($("secPill"), "fade");
      if (!fade) throw Error("missing bar fade");
      fade.pause(); fade.currentTime = 145;
      const opacity = +getComputedStyle($("secPill")).opacity;
      morpheBack();
      return { opacity, state: fade.playState };
    });
    ok(before.opacity > .8 && before.state === "idle", JSON.stringify(before));
    await p.locator("#pickGrid [data-group=g_app]").tap();
    const start = await p.evaluate(() => motion.get($("secPill"), "fade")?.effect.getKeyframes()[0].opacity);
    ok(+start === 0, "the next fade started at " + start);
  }),
  app("card-lands-once", "The title and switch grew past their final size, then shrank again.", async p => {
    await p.evaluate(() => setPicker(true, null));
    await p.locator("#pickGrid [data-group=g_feed]").tap();
    const sizes = await p.evaluate(() => {
      const a = document.querySelector(".editor")._grow;
      if (!a) throw Error("no growth");
      const row = document.querySelector("[data-row=morphe_feed_glass_badges]");
      const parts = [row.querySelector(".ttl"), row.querySelector("[data-sw]")];
      a.pause();
      const widths = [];
      for (let i = 0; i <= 20; i++) {
        a.currentTime = a.effect.getTiming().duration * i / 20;
        widths.push(parts.map(el => el.getBoundingClientRect().width));
      }
      a.finish();
      return widths;
    });
    ok(sizes[0].every((w, i) => w > 0 && w < sizes.at(-1)[i]), "expected an expanding card");
    ok(sizes.every((pair, i) => !i || pair.every((w, j) => w >= sizes[i - 1][j] - .02)), JSON.stringify(sizes));
  }),
  ...["finish", "cancel"].map(end => app("resize-" + end, "A second tab interrupting a preview resize glitches the new page.", async p => {
    await p.evaluate(() => {
      const box = document.querySelector(".stagebox"), animate = box.animate.bind(box);
      box.animate = (frames, opts) => {
        const a = animate(frames, opts);
        if (frames[0]?.height) { window.__resize = a; a.pause(); }
        return a;
      };
      document.querySelector("#tabs button[data-tab=flyout]").click();
    });
    await p.waitForFunction(() => window.__resize, null, { timeout: 3000 });
    const button = "#tabs button[data-tab=miniplayer]";
    const pos = await p.locator(button).evaluate(b => {
      b.scrollIntoView({ block: "nearest", inline: "center", behavior: "instant" });
      const r = b.getBoundingClientRect();
      return [r.left + r.width / 2, r.top + r.height / 2];
    });
    await p.touchscreen.tap(...pos);
    await p.evaluate(s => document.querySelector(s).click(), button);
    ok(await p.evaluate(() => !switching && section === "flyout" && $("tabs").dataset.sel === "flyout" && $("tabs").inert), "resize allowed a new selection");
    await p.evaluate(end => __resize[end](), end);
    await p.waitForFunction(() => !$("tabs").inert && !document.querySelector(".stagebox.sizing"), null, { timeout: 2000 });
    await p.evaluate(s => document.querySelector(s).click(), button);
    await p.waitForFunction(() => section === "miniplayer", null, { timeout: 2000 });
    ok(await p.evaluate(() => !$("tabs").inert), "equal heights locked the tabs");
  })),
  app("search-landing", "Opening a result rebuilt the outgoing list. A distant destination scrolled through the whole tab.", async p => {
    await p.evaluate(() => {
      quickSection("feed");
      const list = $("list"), rows = [...list.querySelectorAll(".row[data-row]")];
      window.__deep = rows.reverse().find(r => r.offsetHeight && !r.closest(".kids,.dis") && sectionOf(r.dataset.row) === "feed" && !inlineSwOf(r.dataset.row)).dataset.row;
      window.__open = key => {
        setSearch(true); setQuery(key); renderSearch();
        if (!document.querySelector('[data-res="' + key + '"]')) throw Error("missing " + key);
        const original = renderList, draws = [];
        window.renderList = (...a) => { draws.push(section); return original(...a); };
        try { openResult(key); } finally { window.renderList = original; }
        return draws;
      };
    });
    const draws = await p.evaluate(() => __open("morphe_custom_speed_menu"));
    ok(draws.join() === "playback", "expected only Playback, drew " + draws);
    await p.waitForFunction(() => selected === "morphe_custom_speed_menu", null, { timeout: 2500 });
    ok(await p.evaluate(() => backToResults() && searching && $("q").value === "morphe_custom_speed_menu"), "Back lost results");
    const deep = await p.evaluate(() => {
      const draws = __open(__deep), sc = $("scroller"), row = document.querySelector('[data-row="' + __deep + '"]');
      return { draws, top: sc.scrollTop, distance: row.getBoundingClientRect().top - sc.getBoundingClientRect().top, height: sc.clientHeight };
    });
    ok(deep.draws.join() === "feed" && deep.top > deep.height && deep.distance <= deep.height, JSON.stringify(deep));
    await p.waitForFunction(() => selected === __deep, null, { timeout: 2500 });
    const same = await p.evaluate(() => __open("morphe_feed_glass_badges"));
    ok(same.join() === "feed", "same tab did not rebuild exactly once");
    await p.waitForFunction(() => selected === "morphe_feed_glass_badges", null, { timeout: 2500 });
    ok(await p.evaluate(() => document.activeElement !== $("q")), "late focus reopened keyboard");
  }),
];
