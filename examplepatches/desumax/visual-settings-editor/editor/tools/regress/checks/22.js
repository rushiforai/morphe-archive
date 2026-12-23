"use strict";
const { open, ok } = require("../harness.js");

module.exports = [{
  name: "dec22-first-card-opening-is-prepared-and-back-styles-the-screen-once",
  report: "Dec 22 (Max): make Glass as responsive as the other designs: the first opening of a card, its preview and its settings",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      // the cards' previews and rows are laid out unseen while the menu rests, and nothing of it stays
      await p.addInitScript(() => {
        window.testWarm = { stage: 0, list: 0, seen: 0 };
        new MutationObserver(rs => { for (const r of rs) for (const n of r.addedNodes) if (n.className === "warmcard") {
          testWarm[r.target.id]++; if (n.style.visibility !== "hidden" || n.style.position !== "absolute") testWarm.seen++; } }).observe(document, { childList: true, subtree: true });
      });
      await p.reload();
      await p.waitForFunction(() => window.nav && nav.is("menu") && window.morpheEnter);
      await p.evaluate(() => morpheEnter());
      const want = await p.evaluate(() => GROUPS.map(openingTab).filter(id => id && id !== section).length);
      await p.waitForFunction(n => testWarm.list >= n, want, { timeout: 20000 });
      const w = await p.evaluate(() => ({ ...testWarm, left: document.querySelectorAll(".warmcard").length }));
      ok(want > 3 && w.stage >= want - 1 && !w.seen && !w.left, "preparing the cards: " + JSON.stringify({ want, ...w }));

      await p.evaluate(() => { setTheme("glass"); setGlassForce(2); applyTheme(); renderAll(); });
      // the Back arrow: the menu grows over a screen that was never hidden in between
      await p.locator("#pickGrid [data-group=g_feed]").tap();
      await p.waitForFunction(() => nav.is("screen")); await p.waitForTimeout(700);
      await p.evaluate(() => {
        window.testNav = []; const go = nav.go; nav.go = (to, why) => { testNav.push(to); return go(to, why); };
        const still = $("picker"); window.testStill = [];
        new MutationObserver(() => testStill.push("still" in still.dataset ? getComputedStyle(still).transitionProperty : "off")).observe(still, { attributes: true, attributeFilter: ["data-still"] });
      });
      await p.locator("#btnBack").tap();
      await p.waitForFunction(() => nav.is("menu")); await p.waitForTimeout(400);
      const b = await p.evaluate(() => ({ nav: testNav.join(), still: testStill, cls: document.documentElement.className, left: $("picker").hasAttribute("data-still") || $("app").hasAttribute("data-lite") }));
      ok(b.nav === "menuGrow,menu", "Back went through " + b.nav);
      ok(!b.left && !/peekreset|menupop/.test(b.cls), "left over after Back: " + JSON.stringify(b));

      // no rule for "every element" hangs on a class of <html> that comes and goes with the navigation: it makes
      // the browser style the whole page again at each step
      const wide = await p.evaluate(() => {
        const states = new Set(Object.values(NAV_CLASSES).flat().concat("peekreset")), bad = [];
        const walk = rules => { for (const r of rules) { if (r.cssRules) walk(r.cssRules); if (!r.selectorText) continue;
          let depth = 0, one = "";
          for (const ch of r.selectorText + ",") {
            if (ch === "," && !depth) {
              const root = one.match(/^\s*html((?:\.[\w-]+)+)/);
              if (root && root[1].slice(1).split(".").some(c => states.has(c)) && /(^|[\s>+~(,])\*/.test(one)) bad.push(one.trim());
              one = "";
            } else { depth += ch === "(" ? 1 : ch === ")" ? -1 : 0; one += ch; }
          } } };
        for (const s of document.styleSheets) walk(s.cssRules);
        return bad;
      });
      ok(!wide.length, "restyles the whole page: " + wide.join(" | "));
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "menu-reopen-layout",
  report: "An unchanged grouped menu should keep its fitted sizes on Back and refit after a resize.",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      await p.evaluate(async () => {
        setTheme("glass"); setGlassForce(2); applyTheme(); setPicker(true, null);
        await document.fonts.ready;
      });
      await p.waitForTimeout(750);
      const original = await p.evaluate(() => {
        const g = $("pickGrid");
        window.cardSizes = () => [...g.querySelectorAll(".gcard,.gc-tabs > span")].map(e => [e.offsetWidth, e.offsetHeight]);
        fitMenu();
        const watcher = new MutationObserver(() => {});
        watcher.observe(g, { attributes: true, attributeFilter: ["class"] });
        fitMenu(true);
        const writes = watcher.takeRecords().length;
        watcher.disconnect();
        return { writes, sizes: cardSizes() };
      });
      ok(!original.writes && original.sizes.length, "unchanged grid refitted or missing");
      await p.locator("#pickGrid [data-group=g_feed]").tap();
      await p.waitForTimeout(600);
      await p.setViewportSize({ width: 360, height: 765 });
      await p.waitForTimeout(300);
      await p.locator("#btnBack").tap();
      await p.waitForTimeout(600);
      const [rest, fresh] = await p.evaluate(() => { const first = cardSizes(); fitMenu(); return [first, cardSizes()]; });
      ok(JSON.stringify(rest) === JSON.stringify(fresh) && JSON.stringify(rest) !== JSON.stringify(original.sizes), "stale menu sizes");
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  }
}, {
  name: "preview-ring-idle",
  report: "An idle preview must stop polling geometry and wake again on preview movement.",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      await p.evaluate(() => { setPicker(false); quickSection("playback"); });
      await p.waitForTimeout(1150);
      const result = await p.evaluate(async () => {
        const frame = () => new Promise(r => requestAnimationFrame(r));
        wakeRings();
        for (let i = 0; i < 12; i++) await frame();
        const idle = !ringRAF;
        $("stage").dispatchEvent(new Event("scroll"));
        return { idle, awake: !!ringRAF };
      });
      ok(result.idle && result.awake, JSON.stringify(result));
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  }
}, {
  name: "glass-dropdown-hold",
  report: "The dropdown must open without a row hold changing its value first.",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      await p.evaluate(() => {
        setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme();
        setPicker(false); quickSection("playback");
        window.dropdown = () => document.querySelector("#list [data-selbtn=morphe_video_effect]");
        dropdown().scrollIntoView({ block: "center" });
      });
      await p.waitForTimeout(750);
      const [x, y, before] = await p.evaluate(() => {
        const r = dropdown().getBoundingClientRect();
        return [r.right - 15, r.top + r.height / 2, V(dropdown().dataset.selbtn)];
      });
      const cdp = await ctx.newCDPSession(p);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x, y }] });
      await p.waitForTimeout(620);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
      const after = await p.evaluate(() => [V(dropdown().dataset.selbtn), !!document.querySelector("#dlgBox [role=listbox]")]);
      ok(before === after[0] && after[1], JSON.stringify({ before, after }));
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  }
}, {
  name: "glass-fast-band",
  report: "The dropdown arrow should reverse a fold on every quick tap without a glass copy.",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      await p.evaluate(() => {
        setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme();
        setPicker(false); quickSection("fullscreen");
        window.testBand = [...document.querySelectorAll("#list .band")].find(h => h.offsetHeight && bandBody(h).length > 1);
        testBand.scrollIntoView({ block: "center" });
      });
      await p.waitForTimeout(700);
      for (let i = 0; i < 6; i++) {
        const xy = await p.evaluate(() => {
          const r = testBand.querySelector(".bandbtn").getBoundingClientRect();
          return [r.left + r.width / 2, r.top + r.height / 2];
        });
        await p.touchscreen.tap(...xy);
        ok(await p.evaluate(i => testBand.getAttribute("aria-expanded") === String(i % 2 === 1) &&
          !testBand.querySelector(".lqbub") && testBand.querySelector(".bandbtn").getAnimations().some(a => a.id === "glass-tap"), i), "arrow tap " + i);
        await p.waitForTimeout(85);
      }
      await p.waitForTimeout(400);
      ok(await p.evaluate(() => !testBand._fold && !testBand.classList.contains("bandshut") && !bandBody(testBand).some(x => x.classList.contains("secfold"))), "cards still folded");
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  }
}, ...[false, true].map(light => ({
  name: "glass-list-tap-release" + (light ? "-light" : ""),
  report: "A quick tap should settle sooner without speeding up holds or changing a switch twice.",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, light });
    try {
      const xy = await p.evaluate(() => {
        setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme();
        setPicker(false); quickSection("playback");
        window.testSwitch = () => document.querySelector("[data-sw=morphe_custom_speed_menu]");
        const r = testSwitch().getBoundingClientRect();
        return [r.left + r.width / 2, r.top + r.height / 2];
      });
      const initial = await p.evaluate(() => testSwitch().getAttribute("aria-checked"));
      const duration = () => p.evaluate(() => {
        const s = [...liquidSessions].find(s => s.kind.name === "switch");
        return s && [s.releaseMs, RELEASE_MS];
      });
      await p.touchscreen.tap(...xy);
      ok(await p.evaluate(() => !liquidSessions.size && testSwitch().querySelector("i").getAnimations().some(a => a.id === "glass-slide")), "missing fast thumb animation");
      await p.waitForFunction(() => !liquidSessions.size);
      ok(await p.evaluate(() => testSwitch().getAttribute("aria-checked")) !== initial, "tap lost");
      for (let i = 0; i < 4; i++) {
        await p.touchscreen.tap(...xy);
        const value = await p.evaluate(() => testSwitch().getAttribute("aria-checked"));
        ok((value === initial) === (i % 2 === 0), "lost or duplicate tap " + i);
        await p.waitForTimeout(65);
      }
      const cdp = await ctx.newCDPSession(p);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: xy[0], y: xy[1] }] });
      await p.waitForTimeout(240);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
      const hold = await duration();
      ok(hold && hold[0] === hold[1], "hold inherited quick release " + JSON.stringify(hold));
      await p.waitForFunction(() => !liquidSessions.size);
      ok(await p.evaluate(() => testSwitch().getAttribute("aria-checked")) === initial, "hold did not restore the switch");
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  }
})),
{
  name: "dec22-an-opening-card-draws-only-its-first-page-once",
  report: "Dec 22 (Max): find ways to make drawing the list cheaper when a card opens",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
    try {
      await p.evaluate(() => { setTheme("glass"); setGlassForce(2); applyTheme(); renderAll(); setPicker(true, null); });
      await p.waitForFunction(() => nav.is("menu")); await p.waitForTimeout(600);
      await p.evaluate(() => {
        const draw = renderList;
        window.renderList = function () {
          const list = $("list"), limit = $("scroller").clientHeight, ct = $("content"), add = DOMTokenList.prototype.add, get = Element.prototype.getBoundingClientRect;
          const old = new Set(list.querySelectorAll("*")), r = window.testDraw = { marked: 0, old: 0 };
          DOMTokenList.prototype.add = function (...a) { if (a.includes("painting")) r.marked++; return add.apply(this, a); };
          Element.prototype.getBoundingClientRect = function () { if (old.has(this)) r.old++; return get.call(this); };
          try { draw.apply(this, arguments); } finally { DOMTokenList.prototype.add = add; Element.prototype.getBoundingClientRect = get; }
          const cards = [...list.children].flatMap(e => e.matches(".group") ? [...e.children] : [e]);
          r.cards = cards.length; r.waiting = cards.filter(e => e.closest(".growwait")).length;
          r.past = cards.filter(e => !e.closest(".growwait") && e.offsetHeight && layoutPos(e, ct).y >= limit).map(e => e.dataset.row || cardKey(e));
          r.full = !r.waiting || cards.some(e => !e.closest(".growwait") && layoutPos(e, ct).y + e.offsetHeight >= limit - 24);
          r.shut = [...list.querySelectorAll(".kids.open")].filter(e => !/class="kids open"/.test(cardOf(e).__src)).length;
        };
      });
      // sub-settings that are open are drawn open, before the page is measured: opened after it, Watch page laid out six
      // cards below the first page (down to 2545 px on an 861 px screen)
      for (const g of ["g_watch", "g_playback", "g_player", "g_feed"]) {
        await p.locator(`#pickGrid [data-group=${g}]`).tap();
        await p.waitForFunction(() => nav.is("screen")); await p.waitForTimeout(300);
        const r = await p.evaluate(() => testDraw);
        ok(r.waiting > 0 && !r.past.length && r.full, `${g}: the first page is not what was drawn: ` + JSON.stringify(r));
        ok(!r.marked && !r.shut, `${g}: its new cards are styled twice: ` + JSON.stringify(r));
        ok(!r.old, `${g}: the list being left is measured: ` + JSON.stringify(r));
        await p.waitForFunction(() => !document.querySelector("#list .growwait"), null, { timeout: 5000 });
        await p.locator("#btnBack").tap(); await p.waitForFunction(() => nav.is("menu")); await p.waitForTimeout(300);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
},
];
