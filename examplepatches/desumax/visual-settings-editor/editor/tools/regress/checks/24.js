"use strict";
const { open, ok } = require("../harness.js");
const REPORT = "Dec 23 (Max), told that drawing the preview is about 15% of the work when Feed opens: \"Something is seriously wrong if this is why the UI navigation is so laggy.\"";
const opened = async (o = {}, light = true) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, light });
  await r.p.evaluate(({ theme = "glass", design = "clean" }) => { setTheme(theme); if (theme === "glass") setGlassForce(2); setDesign(design); applyTheme(); renderAll(); setPicker(true, null); morpheEnter(); }, o);
  return r;
};
// the parts the browser worked out the look of (UpdateLayoutTree) while do_ ran
async function styled(p, cdp, do_) {
  const ev = [], on = e => ev.push(...e.value); cdp.on("Tracing.dataCollected", on);
  await cdp.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["devtools.timeline"] } });
  await do_();
  const done = new Promise(y => cdp.once("Tracing.tracingComplete", y)); await cdp.send("Tracing.end"); await done; cdp.off("Tracing.dataCollected", on);
  return ev.filter(e => e.name === "UpdateLayoutTree").reduce((n, e) => n + (e.args.elementCount || 0), 0);
}

module.exports = [{
  name: "dec23-a-change-of-one-part-styles-that-part-and-not-the-screen",
  report: REPORT,
  async run() {
    const { p, ctx, errors } = await opened();
    try {
      await p.waitForTimeout(700); const cdp = await ctx.newCDPSession(p), now = fn => () => p.evaluate(fn), got = {};
      const look = async (what, most, fn) => { await p.evaluate(() => { void document.body.offsetHeight; }); await p.waitForTimeout(150); got[what] = [await styled(p, cdp, fn), most]; };
      await p.locator("#pickGrid [data-group=g_feed]").tap(); await p.waitForFunction(() => nav.is("screen")); await p.waitForTimeout(400);
      await p.evaluate(() => growRelease()); await p.waitForTimeout(400);
      // (the corners of an opening screen: a rule with [style*="..."] > * hung everything on it from any inline style)
      await look("a style of the screen's frame", 40, now(() => { document.querySelector(".editor").style.borderRadius = "20px"; void document.body.offsetHeight; }));
      await look("its end", 40, now(() => { document.querySelector(".editor").style.borderRadius = ""; void document.body.offsetHeight; }));
      // (#list:has(...) > * did it for every part put into the list or taken out)
      await look("a part put into a card", 80, now(() => { document.querySelector("#list .group .row").appendChild(document.createElement("i")); void document.body.offsetHeight; }));
      await look("a part taken out of it", 80, now(() => { document.querySelector("#list .group .row").lastChild.remove(); void document.body.offsetHeight; }));
      // (html:not(.touchwait) ...:active: every card and button of the page as a finger came down, and again as it lifted)
      const xy = await p.evaluate(() => { const h = document.createElement("div"); h.className = "sechead"; h.textContent = "A plain heading"; $("list").prepend(h); const r = h.getBoundingClientRect(); return { x: r.x + 60, y: r.y + r.height / 2 }; }); await p.waitForTimeout(200); // (Feed has none since its New settings were reviewed. In a group a press also restyles its switch thumbs: ledger L-49)
      await look("a finger on the list", 80, async () => { await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [xy] }); await p.waitForTimeout(40); await cdp.send("Input.dispatchTouchEvent", { type: "touchCancel", touchPoints: [] }); await p.waitForTimeout(40); });
      // (--dir, set on #content and handed down to everything in it)
      await look("a tab's tap", 120, now(() => { switchSection(tabsOf(groupOf(section)).map(([id]) => id).find(id => id !== section)); void document.body.offsetHeight; }));
      const bad = Object.entries(got).filter(([, [n, most]]) => n > most).map(([k, [n, most]]) => `${k}: ${n} parts, at most ${most}`);
      ok(!bad.length, bad.join("; ")); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "dec23-a-screen-drawn-ahead-is-the-one-its-tap-would-draw",
  report: REPORT + " Screens are drawn ahead while the page rests (web/js/ready.js); each must be the very screen its tap would have drawn, and drawing it must not touch the one on show.",
  async run() {
    for (const [theme, design] of [["glass", "clean"], ["original", "toggles"]]) {
      const { p, ctx, errors } = await opened({ theme, design });
      try {
        await p.waitForTimeout(900);
        const bad = await p.evaluate(async () => {
          const wait = ms => new Promise(y => setTimeout(y, ms)), ids = SECTIONS.map(s => s.id), out = [];
          // (attributes in one order: a preview taken over has its data-* written in another)
          const text = e => { const c = e.cloneNode(true); [c, ...c.querySelectorAll("*")].forEach(x => { const a = [...x.attributes].map(q => [q.name, q.value]).sort(); a.forEach(q => x.removeAttribute(q[0])); a.forEach(q => q[1] && x.setAttribute(...q)); }); return c.outerHTML; };
          const now = () => { const waits = document.querySelectorAll("#list .growwait").length; growRelease(); const b = $("list").getBoundingClientRect();
            return { waits, list: text($("list")), stage: text($("stage")), places: [...$("list").querySelectorAll("*")].map(e => { const r = e.getBoundingClientRect(); return [r.x - b.x, r.y - b.y, r.width, r.height].map(v => Math.round(v * 2)).join(); }).join(" "),
              notes: JSON.stringify([areasState(), lastVis.sec, [...lastVis.keys], [...lastOpen], [...lastDis.keys], [...lastGone.keys], posCache]) }; };
          const go = id => { setGrowArm($("scroller").clientHeight); quickSection(id); };
          for (const id of ids) {
            const from = ids[(ids.indexOf(id) + 5) % ids.length];
            setPicker(true, null); quickSection(from); ready.clear(); go(id); await wait(20); const tap = now();
            quickSection(from); await wait(20); ready.clear(); const was = now(), places = $("scroller").scrollTop;
            readyDraw(id); const is = now();
            for (const k in was) if (was[k] !== is[k]) out.push(`${from} on show changed (${k}) as ${id} was drawn ahead`);
            if ($("scroller").scrollTop !== places || section !== from || document.querySelectorAll("#list").length > 1 || document.querySelectorAll("#stage").length > 1) out.push(`left over from drawing ${id} ahead`);
            if (!ready.has(id)) { out.push(id + " was not drawn ahead"); continue; }
            const first = ready.get(id).list.firstElementChild; go(id); const used = !ready.has(id) && $("list").contains(first); await wait(20); const ahead = now();
            if (!used) out.push(id + ": not used");
            for (const k in tap) if (tap[k] !== ahead[k]) { let i = 0; const a = String(tap[k]), b = String(ahead[k]); while (a[i] === b[i]) i++; out.push(`${id} (${k}): ${a.slice(Math.max(0, i - 40), i + 60)} | ${b.slice(Math.max(0, i - 40), i + 60)}`); }
          }
          return out;
        });
        ok(!bad.length, `${theme} ${design}: ` + bad.slice(0, 6).join(" || ")); ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
  },
}, {
  name: "dec23-screens-are-drawn-ahead-while-the-page-rests-and-never-shown-stale",
  report: REPORT + " A tap puts the finished screen in place; after a change of any setting it must show the new value.",
  async run() {
    const { p, ctx, errors } = await opened();
    try {
      const there = () => p.evaluate(() => [...ready.keys()]);
      const rest = (want, what) => p.waitForFunction(w => w.every(id => readyValid(ready.get(id))), want, { timeout: 15000 }).catch(async () => ok(false, `${what}: drawn ahead ${await there()} of ${want}`));
      await p.evaluate(() => { window.testLists = []; const f = renderList; renderList = (...a) => { if (!document.querySelectorAll("#list")[1]) testLists.push(section); return f(...a); }; });
      const cards = () => p.evaluate(() => GROUPS.map(openingTab).filter(id => id && id !== section)), tabs = () => p.evaluate(() => tabsOf(groupOf(section)).map(([id]) => id).filter(id => id !== section));
      await rest(await cards(), "the menu at rest");
      // the card's tap draws no list, and the parts below the first page still wait for the growth's end
      await p.evaluate(() => { testLists.length = 0; });
      await p.locator("#pickGrid [data-group=g_feed]").tap();
      ok(await p.evaluate(() => section === "feed" && document.querySelectorAll("#list .growwait, #list .growwait > .row").length > 50), "Feed's lower cards did not wait");
      await p.waitForFunction(() => nav.is("screen")); await p.waitForFunction(() => !document.querySelector("#list .growwait"), null, { timeout: 8000 });
      ok(!(await p.evaluate(() => testLists.length)), "Feed was drawn in its tap");
      // on the screen, its other tabs; a tab's tap draws no list either
      await p.evaluate(() => { $("scroller").scrollTop = 900; }); await rest(await tabs(), "Feed at rest");
      ok(await p.evaluate(() => $("scroller").scrollTop === 900), "the screen scrolled as its tabs were drawn");
      const tab = (await tabs())[0]; await p.evaluate(() => { $("scroller").scrollTop = 0; testLists.length = 0; }); await p.waitForTimeout(100);
      await p.locator(`#tabs [data-tab=${tab}]`).tap(); await p.waitForFunction(t => $("list").dataset.view === t, tab); await p.waitForTimeout(900);
      ok(!(await p.evaluate(() => testLists.length)), tab + " was drawn in its tap"); ok(!(await p.evaluate(() => document.querySelector("#list .growwait, #list .growlater"))), tab + ": cards left undrawn");
      // a change made without a word (Morphe's own rows, an import): what was drawn ahead is not used
      const stale = await p.evaluate(async () => {
        const k = MEMBERS.feed.live.find(k => PREF[k].type === "boolean" && !PARENT_OF[k] && parentsOk(k)), out = [];
        for (const how of ["set", "commit"]) {
          readyDraw("feed"); if (!ready.has("feed")) out.push(how + ": Feed not drawn ahead");
          setPref(k, !prefValues[k]); if (how === "commit") { commit(); if (readyValid(ready.get("feed"))) out.push("kept over a change of its own"); readyDraw("feed"); }
          const here = section; quickSection("feed"); growRelease();
          const sw = document.querySelector(`#list [data-row="${k}"] :is(.sw, .lt7)`), on = sw.getAttribute("aria-checked");
          const fresh = document.createElement("div"); fresh.innerHTML = rowHTML(k, true); const want = fresh.querySelector(".sw, .lt7").getAttribute("aria-checked");
          if (on !== want) out.push(`${how}: ${k} shows ${on}, is ${want}`);
          quickSection(here);
        }
        return out;
      });
      ok(!stale.length, stale.join("; ")); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "dec30-a-changed-setting-keeps-the-other-screens-drawn-ahead",
  report: "Max: some cards of the main menu wait between the tap and the start of the animation. Any changed setting threw away every screen drawn ahead, so the next card was drawn in its tap; only the screens that read the setting may go.",
  async run() {
    const { p, ctx, errors } = await opened({ theme: "glass" });
    try {
      const out = await p.evaluate(() => {
        const bad = [], k = MEMBERS.feed.live.find(k => PREF[k].type === "boolean" && !PARENT_OF[k] && !KIDS[k] && parentsOk(k));
        quickSection("discord"); rehearseNext = () => false; readyNext = () => false; ready.clear();
        for (const id of ["feed", "sponsorblock", "captions"]) readyDraw(id);
        setPref(k, !prefValues[k]); commit();
        let drawn = 0; const f = renderList; renderList = (...a) => { drawn++; return f(...a); };
        const inTap = id => { drawn = 0; quickSection(id); return drawn > 0; };
        if (!inTap("feed")) bad.push(k + ": Feed kept with the old value");
        for (const id of ["sponsorblock", "captions"]) if (inTap(id)) bad.push(`${k}: ${id} thrown away, it does not show it`);
        quickSection("discord"); readyDraw("feed"); buildMembers();
        if (!inTap("feed")) bad.push("Feed kept after the tabs' settings were worked out anew");
        return bad;
      });
      ok(!out.length, out.join("; ")); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "dec30-a-lock-from-morphe-drops-only-the-screens-that-show-it",
  report: "Max: \"if a change makes Morphe lock or unlock other settings, all screens are prepared again [...] Possible to fix?\" A screen that shows the lock, or the reason for it, is still drawn anew.",
  async run() {
    const { p, ctx, errors } = await opened({ theme: "glass" });
    try {
      const out = await p.evaluate(async () => {
        const bad = [], wait = ms => new Promise(y => setTimeout(y, ms)), ids = ["feed", "sponsorblock", "captions"];
        const [k, by] = MEMBERS.feed.live.filter(k => PREF[k].type === "boolean" && !PARENT_OF[k] && !KIDS[k] && parentsOk(k) && ext.liveAvail[k]);
        quickSection("discord"); rehearseNext = () => false; readyNext = () => false; ready.clear();
        let drawn = 0; const f = renderList; renderList = (...a) => { drawn++; return f(...a); };
        const inTap = id => { drawn = 0; quickSection(id); return drawn > 0; };
        for (const [what, map, why] of [["a lock", { [k]: false }, {}], ["the reason of a lock", { [k]: false }, { [k]: { [by]: true } }], ["an unlock", { [k]: true }, {}]]) {
          quickSection("discord"); ids.forEach(readyDraw); morpheAvailability(map, why); await wait(400);
          if (!inTap("feed")) bad.push(what + ": Feed kept as it was");
          for (const id of ids.slice(1)) if (inTap(id)) bad.push(`${what}: ${id} thrown away, it does not show it`);
        }
        return bad;
      });
      ok(!out.length, out.join("; ")); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "dec23-a-tap-paints-each-part-once",
  report: REPORT + " On an emulator the graphics thread was busy for the whole of every tap: opening a card and Back painted the menu and the screen two or three times.",
  async run() {
    const bad = [];
    for (const theme of ["glass", "original"]) {
      const { p, ctx, errors } = await opened({ theme });
      try {
        // (the Back arrow's shade fades by painting its own small piece once a frame: 13 times on a fast machine, fewer on a slow one. It
        // comes at once here, so the count is the same at any speed)
        await p.addStyleTag({ content: "#btnBack, #btnBack * { transition: none !important; }" });
        await p.waitForTimeout(1500); const cdp = await ctx.newCDPSession(p);
        for (const [what, sel, most] of [["opening Feed", "#pickGrid [data-group=g_feed]", 8], ["Back from it", "#btnBack", 22], ["opening Player", "#pickGrid [data-group=g_player]", 8], ["Back from it", "#btnBack", 22]]) {
          const ev = [], on = e => ev.push(...e.value); cdp.on("Tracing.dataCollected", on);
          await cdp.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["cc", "devtools.timeline", "disabled-by-default-devtools.timeline"] } });
          await p.locator(sel).tap(); await p.waitForTimeout(900);
          const done = new Promise(y => cdp.once("Tracing.tracingComplete", y)); await cdp.send("Tracing.end"); await done; cdp.off("Tracing.dataCollected", on);
          await p.waitForTimeout(700);
          // (tiles of a layer painted in another frame than the one that painted most of it)
          const by = {}; for (const e of ev) if (e.name === "RasterTask" && e.ph === "X") { const { layerId: l, sourceFrameNumber: f } = e.args.tileData; by[l] ||= {}; by[l][f] = (by[l][f] || 0) + 1; }
          const counts = Object.values(by).map(f => Object.values(f)), again = counts.reduce((n, v) => n + v.reduce((a, b) => a + b) - Math.max(...v), 0);
          ok(counts.length > 3, "no painting seen: the check no longer sees what it counts");
          if (again > most) bad.push(`${theme}, ${what}: ${again} pieces painted again, at most ${most}`);
        }
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
    ok(!bad.length, bad.join("; "));
  },
}, {
  name: "dec23-the-menu-stays-in-view-beside-the-opening-screens-round-corners",
  report: REPORT + " (found in the pictures compared for it, one corner of 0.1.42 too: the browser took the menu for covered by the solid parts of the opening screen, and its corners were black at full size)",
  async run() {
    const bad = [];
    for (const [theme, light] of [["glass", true], ["glass", false], ["original", true]]) { // (Original dark: menu and page are both black)
     const { p, ctx, errors } = await opened({ theme }, light);
     try {
      await p.waitForTimeout(1500);
      await p.evaluate(() => { window.held = 0; const look = () => { const g = document.querySelector(".editor")._grow; if (g && g.playState === "running") { document.getAnimations().forEach(a => a.pause()); held = 1; } else requestAnimationFrame(look); }; requestAnimationFrame(look); });
      await p.locator("#pickGrid [data-group=g_feed]").tap(); await p.waitForFunction(() => held);
      const at = await p.evaluate(() => { const e = document.querySelector(".editor"); let r; // (as it reaches the page's size: the spring takes it past, with square corners)
        for (let t = 100; t < 300 && !(r && r.left < .5); t++) { document.getAnimations().forEach(a => { a.currentTime = t; }); r = e.getBoundingClientRect(); } return { x: Math.round(r.left), y: Math.round(r.top), right: Math.round(r.right), radius: parseFloat(e.style.borderRadius) }; });
      ok(at.radius > 8 && at.x === 0, "the held screen is not full size with round corners: " + JSON.stringify(at));
      const corner = async () => { // (the whole page is drawn: a small clip does not leave the menu out)
        await p.waitForTimeout(100); const png = (await p.screenshot()).toString("base64");
        return p.evaluate(async ([png, x, y]) => { const i = new Image(); i.src = "data:image/png;base64," + png; await i.decode(); const c = document.createElement("canvas"); c.width = i.width; c.height = i.height; const g = c.getContext("2d"); g.drawImage(i, 0, 0); const k = i.width / innerWidth; return x.map(x => [...g.getImageData(Math.round(x * k), Math.round((y + 1) * k), 1, 1).data].slice(0, 3)); }, [png, [at.x + 1, at.right - 2], at.y]);
      };
      const seen = await corner(); await p.evaluate(() => { document.querySelector(".editor").style.visibility = "hidden"; });
      const menu = await corner();
      seen.forEach((c, i) => { if (c.some((v, j) => Math.abs(v - menu[i][j]) > 3)) bad.push(`${theme} ${light ? "light" : "dark"}, ${i ? "right" : "left"} corner: ${c}, the menu there ${menu[i]}`); });
      ok(!errors.length, errors.join("; "));
     } finally { await ctx.close(); }
    }
    ok(!bad.length, bad.join("; "));
  },
}, {
  name: "dec23-drawing-a-screen-ahead-leaves-the-list-in-view-where-it-is",
  report: REPORT + " (found by list-stretches-past-its-end-without-jumping-back on GitHub: a list pulled at its end jumped from 1655 to 398 as another screen was drawn ahead)",
  async run() {
    const { p, ctx, errors } = await opened();
    try {
      await p.evaluate(() => setPicker(false)); await p.waitForTimeout(600);
      const bad = await p.evaluate(async () => {
        const out = [], sc = $("scroller"), frames = () => new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r))), wait = ms => new Promise(r => setTimeout(r, ms));
        for (const here of ["flyout", "feed", "player"]) {
          quickSection(here); await wait(500); growRelease(); await wait(400);
          for (const at of [60, 1e5]) for (const { id } of SECTIONS) {
            if (id === here) continue;
            sc.scrollTop = at; await frames(); const was = sc.scrollTop; if (was < 40) { out.push(`${here}: setup: it does not scroll`); break; }
            readyClear(); readyDraw(id); const now = sc.scrollTop; await frames();
            if (!ready.has(id)) out.push(`${here}: setup: ${id} was not drawn ahead`);
            if (Math.abs(now - was) > 1 || Math.abs(sc.scrollTop - was) > 1) out.push(`${here} at ${Math.round(was)}, ${id} drawn ahead: ${Math.round(now)}, then ${Math.round(sc.scrollTop)}`);
          }
        }
        return out;
      });
      ok(!bad.length, `${bad.length}: ` + bad.slice(0, 6).join("; ")); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}];
