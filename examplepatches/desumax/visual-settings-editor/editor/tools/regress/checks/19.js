// Regression checks, part 14. Run with tools/regress/regress.js --only dec12-list.
"use strict";
const { open, ok } = require("../harness.js");
const on = (name, report, run) => ({ name: "dec12-list-" + name, report: "Dec 12 (Max, Full Glass): " + report, async run() {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
  try {
    await p.evaluate(async () => {
      setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll();
      await document.fonts.ready;
      if (!grouped || $("phone").dataset.gt !== "2") throw Error("expected grouped Full Glass");
    });
    await run(p);
    ok(!errors.length, errors.join("; "));
  } finally { await ctx.close(); }
} });
const tap = (p, selector) => p.locator(selector).tap({ timeout: 5000 });
const menuReady = p => p.waitForFunction(() => document.documentElement.classList.contains("menupage") && !$("picker")._pop);
const back = async p => {
  await tap(p, "#btnBack");
  await menuReady(p);
};

module.exports = [
  on("switches-stay-put-on-menu-and-tab-return", "Custom playback speed menu hitches after another card, Feed > Home flashes on return and after switching tabs.", async p => {
    const paths = {};
    async function enter(label, id, selector = `[data-group=g_${id}]`) {
      // Sample from before the tap through the last deferred fit. Local dimensions ignore the
      // intended card zoom. On Playback the wider switch also moved the child button to a new line.
      await p.evaluate(id => {
        const key = id === "playback" ? "morphe_custom_speed_menu" : "morphe_feed_glass_badges";
        const trace = window.__sizes = { seen: 0, sizes: [] };
        function sample() {
          const list = $("list"), sw = list.querySelector(`[data-sw="${key}"]`);
          if (section === id && !document.documentElement.classList.contains("menupage") &&
              sw?.offsetWidth && +getComputedStyle(list).opacity > .05) {
            const row = sw.closest(".row"), kid = row.querySelector(".kidbtn");
            const size = [sw.offsetWidth, row.offsetHeight, kid?.offsetLeft, kid?.offsetTop].join("/");
            if (trace.sizes.at(-1) !== size) trace.sizes.push(size);
            trace.seen++;
          }
          trace.frame = requestAnimationFrame(sample);
        }
        sample();
      }, id);
      await tap(p, selector);
      await p.waitForFunction(() => __sizes.seen >= 3 && !document.querySelector(".editor")._grow && !document.querySelector("#list .growwait"));
      paths[label] = await p.evaluate(async () => {
        await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)));
        cancelAnimationFrame(__sizes.frame);
        return __sizes.sizes;
      });
    }
    await enter("Playback", "playback"); await back(p);
    await enter("Feed", "feed"); await back(p);
    await enter("Feed again", "feed");
    await tap(p, "#tabs > button[data-tab=shorts]");
    await p.waitForFunction(() => $("list").dataset.view === "shorts" && !$("list").querySelector(".growwait"));
    await enter("Home tab", "feed", "#tabs > button[data-tab=feed]");
    await back(p); await enter("Playback again", "playback");
    const stable = (...names) => new Set(names.flatMap(name => paths[name])).size === 1;
    ok(stable("Playback", "Playback again") && stable("Feed", "Feed again", "Home tab"),
      `switch width, row height, child position changed: ${JSON.stringify(paths)}`);
  }),
  on("one-fit-for-keyboard-reveal", "a deferred long list took a full group measurement per card when needed immediately.", async p => {
    await p.evaluate(() => { setPicker(false); quickSection("shorts"); });
    await p.waitForFunction(() => section === "shorts" && !$("list").querySelector(".growwait"));
    const r = await p.evaluate(async () => {
      switchSection("feed");
      await new Promise(resolve => {
        const check = () => section === "feed" ? resolve() : requestAnimationFrame(check);
        requestAnimationFrame(check);
      });
      const list = $("list"), waiting = () => list.querySelectorAll(".growwait").length;
      const sizes = () => [...list.querySelectorAll(".row")].map(e => [e.offsetTop, e.offsetHeight, e.querySelector(".lt7")?.offsetWidth].join(",")).join("|");
      const before = waiting(), fit = fitLines;
      let calls = 0;
      window.fitLines = (...args) => { calls++; return fit(...args); };
      try {
        document.dispatchEvent(new KeyboardEvent("keydown", { key: "End", bubbles: true }));
      } finally { window.fitLines = fit; }
      const revealed = sizes();
      listQuiet(() => fitLines(list));
      return { before, left: waiting(), calls, stable: revealed === sizes() };
    });
    ok(r.before > 1 && !r.left && r.calls === 1 && r.stable, `End must reveal all cards in one fit at their final sizes: ${JSON.stringify(r)}`);
  }),
  ...["#btnBack", "#tabs > button[data-tab=shorts]"].map(target => on("no-flush-on-" + (target === "#btnBack" ? "back" : "tab"),
    "navigation hitches when a tap draws the whole list being left.", async p => {
      // Touch the navigation control in the first frame with a pending queue. Going through the
      // host between these events could let the entire queue finish before the test reaches it.
      await p.evaluate(selector => {
        function probe() {
          if (section !== "feed" || !growDrip) return requestAnimationFrame(probe);
          const el = document.querySelector(selector), r = el.getBoundingClientRect();
          const pos = { clientX: r.x + r.width / 2, clientY: r.y + r.height / 2 };
          const waiting = [...$("list").querySelectorAll(".growwait")];
          const count = () => waiting.filter(el => el.classList.contains("growwait")).length;
          const before = count();
          el.dispatchEvent(new PointerEvent("pointerdown", { ...pos, pointerType: "touch", bubbles: true }));
          const t = new Touch({ ...pos, identifier: 1, target: el });
          el.dispatchEvent(new TouchEvent("touchstart", { touches: [t], changedTouches: [t], bubbles: true, cancelable: true }));
          const touched = count();
          el.dispatchEvent(new PointerEvent("pointerup", { ...pos, pointerType: "touch", bubbles: true }));
          el.dispatchEvent(new TouchEvent("touchend", { changedTouches: [t], bubbles: true, cancelable: true }));
          el.click();
          window.__pending = { before, touched, clicked: count() };
          window.__left = count;
        }
        requestAnimationFrame(probe);
      }, target);
      await tap(p, "[data-group=g_feed]");
      await p.waitForFunction(() => window.__pending, null, { timeout: 5000 });
      const r = await p.evaluate(() => __pending);
      ok(r.before > 0 && r.touched === r.before && r.clicked === r.before, `tapping ${target} forced hidden Feed cards into layout: ${JSON.stringify(r)}`);
      if (target === "#btnBack") {
        await menuReady(p);
      } else {
        await p.waitForFunction(() => $("list").dataset.view === "shorts");
      }
      const left = await p.evaluate(() => __left());
      ok(left === r.before, `laid out ${r.before - left} deferred cards while leaving Feed`);
      await tap(p, target === "#btnBack" ? "[data-group=g_feed]" : "#tabs > button[data-tab=feed]");
      await p.waitForFunction(() => !document.documentElement.classList.contains("menupage") && $("list").dataset.view === "feed" && !$("list").querySelector(".growwait"));
    })),
];
