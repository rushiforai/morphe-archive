// Regression checks, part 50 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// The bug hunt of Dec 29: touch, two fingers, the glass, and pop-ups on small screens.
"use strict";
const { open, ok, sleep } = require("../harness.js");
const REPORT = "Bug hunt, Dec 29";
// run on the App view with a touch screen, in the design named
const check = (name, run, { theme = "yt", w = 360, h = 632, page = "app/index.html" } = {}) => ({ name: "dec29-" + name, report: REPORT, async run() {
  const { p, ctx, errors } = await open(page, { viewport: { width: w, height: h }, touch: true });
  try { await p.evaluate(t => { setTheme(t); applyTheme(); setPicker(false); }, theme); await sleep(500); await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
// fingers on the screen, as the browser gets them: down([x, y, id], ...), move(...), up(those that stay)
const fingers = async (p, ctx) => { const c = await ctx.newCDPSession(p), go = type => (...at) => c.send("Input.dispatchTouchEvent", { type, touchPoints: at.map(([x, y, id]) => ({ x, y, id })) }); return { down: go("touchStart"), move: go("touchMove"), up: go("touchEnd") }; };
const mid = (p, sel, n = 0) => p.evaluate(async ([sel, n]) => { const e = [...document.querySelectorAll(sel)].filter(e => e.offsetParent)[n]; e.scrollIntoView({ block: "center" }); await __rt.wait(500); const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, [sel, n]);

module.exports = [
  // In the Glass design the glass picks as the finger lifts; the tap's own click then came to the toggle drawn anew and flipped it back.
  check("one-tap-flips-a-glass-toggle-once", async (p) => {
    for (const k of ["morphe_external_downloader_name", "morphe_custom_font_file"]) {
      const b = await p.evaluate(async k => { closeDialog(); await __rt.wait(500); quickSection(sectionOf(k)); await __rt.wait(600); borrowPopup(k, blockerOf(k)); await __rt.wait(1000); return document.querySelector("#dlgBox [data-one]")?.dataset.one; }, k);
      ok(b, k + ": no toggle in its pop-up"); const was = await p.evaluate(b => state[b], b);
      await p.touchscreen.tap(...await mid(p, "#dlgBox [data-one]")); await sleep(1500);
      const r = await p.evaluate(([k, b]) => [state[b], parentsOk(k)], [k, b]);
      ok(r[0] !== was && r[1], `${k}: ${b} ${was} -> ${r[0]}, unlocked ${r[1]}`);
    }
    await p.evaluate(async () => { closeDialog(); await __rt.wait(500); captionDialog(); await __rt.wait(1000); });
    const on = i => p.evaluate(i => document.querySelectorAll("#dlgBox [data-captg]")[i].getAttribute("aria-checked"), i);
    for (const i of [1, 0]) { // (the first is Android style: on, it takes the others away)
      const was = await on(i), at = await mid(p, "#dlgBox [data-captg]", i);
      await p.touchscreen.tap(...at); await sleep(900); const one = await on(i);
      // a second real tap at the same place counts too, also a quick one
      await p.touchscreen.tap(...at); await sleep(150); await p.touchscreen.tap(...at); await sleep(900);
      ok(one !== was && await on(i) === one, `captions toggle ${i}: ${was}, after one tap ${one}, after two more ${await on(i)}`);
    }
  }, { theme: "glass" }),
  // A second finger on another wheel (or tab) took over, and the first one's turn was neither finished nor saved.
  check("a-second-finger-leaves-the-wheel-in-hand-alone", async (p, ctx) => {
    await p.evaluate(async () => { for (const id of new Set(Object.keys(PREF).map(sectionOf).filter(Boolean))) { quickSection(id); await __rt.wait(80); if ([...document.querySelectorAll("#list .wheel:not(.off)")].filter(e => e.offsetParent && !e.closest(".dis")).length > 1) break; } await __rt.wait(600); });
    const sel = "#list .row:not(.dis) .wheel:not(.off)", [x, y] = await mid(p, sel), f = await fingers(p, ctx);
    const val = n => p.evaluate(([s, n]) => { const w = [...document.querySelectorAll(s)].filter(e => e.offsetParent)[n], k = w.dataset.wheel; return { k, v: state[k], turning: !!w._turning, unsaved: changedPrefs.has(k) }; }, [sel, n]);
    const was = await val(0); await f.down([x, y, 1]); for (let i = 1; i <= 6; i++) { await f.move([x, y - i * 8, 1]); await sleep(30); }
    const [x2, y2] = await p.evaluate(s => { const r = [...document.querySelectorAll(s)].filter(e => e.offsetParent)[1].getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
    ok(y2 > 0 && y2 < 632, "the second wheel is not on screen: " + y2);
    await f.down([x, y - 48, 1], [x2, y2, 2]); await sleep(60); await f.up([x, y - 48, 1]); await sleep(60); await f.up(); await sleep(1500);
    const r = await val(0); ok(r.k === was.k && r.v !== was.v && !r.turning && !r.unsaved, JSON.stringify([was, r]));
  }),
  check("a-second-finger-leaves-the-lifted-tab-alone", async (p, ctx) => {
    await p.evaluate(async () => { quickSection("feed"); await __rt.wait(600); });
    const at = await p.evaluate(() => [...document.querySelectorAll("#tabs .tab7")].slice(0, 3).map(e => { const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; })), f = await fingers(p, ctx);
    const [[ax, y], [bx], [cx]] = at, to = bx + 15; await f.down([ax, y, 1]); await sleep(650);
    for (let i = 1; i <= 8; i++) { await f.move([ax + (to - ax) * i / 8, y, 1]); await sleep(30); }
    const row = () => p.evaluate(() => ({ lifted: document.querySelectorAll("#tabs .tab7.lift").length, shown: [...document.querySelectorAll("#tabs .tab7")].map(b => b.dataset.tab).join(), kept: (tabOrder[groupOf(section).id] || []).join() }));
    ok((await row()).lifted === 1, "holding a tab did not lift it");
    await f.down([to, y, 1], [cx, y, 2]); await sleep(80); await f.up([to, y, 1]); await sleep(50); await f.up(); await sleep(900);
    const r = await row(); ok(!r.lifted && r.kept === r.shown, JSON.stringify(r));
  }),
  // The glass's rim is a very tall part of each card, cut off by it; two balanced columns counted its whole height.
  check("glass-lists-end-at-their-last-card-on-a-tablet", async p => {
    for (const tab of ["flyout", "fullscreen", "nav"]) {
      const r = await p.evaluate(async tab => { quickSection(tab); await __rt.wait(900); const c = document.querySelector(".content"), cards = [...document.querySelectorAll("#list .group > *")].filter(e => e.offsetHeight).map(e => e.getBoundingClientRect());
        const s = $("scroller");
        return { section, stacked: c.classList.contains("stacked"), columns: new Set(cards.map(r => Math.round(r.x))).size, blank: Math.round(s.scrollHeight - (Math.max(...cards.map(r => r.bottom)) - s.getBoundingClientRect().top + s.scrollTop)), tall: s.scrollHeight }; }, tab);
      ok(r.section === tab && r.stacked && r.columns > 1 && r.blank < 400 && r.tall < 12000, JSON.stringify(r));
    }
  }, { theme: "glass", w: 800, h: 1200 }),
  // The list to put in order gave up all of its height under a tall preview: a title, OK and Cancel, no rows.
  ...["m3", "yt"].map(theme => check("an-order-list-shows-rows-on-a-small-phone-" + theme, async p => {
    for (const k of ["morphe_navigation_buttons_order", "morphe_toolbar_buttons_order"]) {
      await p.evaluate(async k => { closeDialog(); await __rt.wait(400); goToSetting(k); await __rt.wait(1200); }, k);
      await p.touchscreen.tap(...await mid(p, `#list [data-ordbtn="${k}"]`)); await sleep(1100);
      const r = await p.evaluate(() => { const l = document.querySelector("#dlgBox .ordlist"), b = dlgBox.getBoundingClientRect(); return { list: l && l.clientHeight, whole: l && l.scrollHeight, top: Math.round(b.top), end: Math.round(b.bottom) }; });
      ok(r.list >= Math.min(190, r.whole) && r.top >= 0 && r.end <= 632, k + ": " + JSON.stringify(r));
    }
  }, { theme })),
  // Pop-ups too tall for the page scrolled as a whole, with Save and Cancel below the edge.
  ...[["small-phone", 320, 568, "pick series"], ["phone-on-its-side", 740, 360, "pick series caption theme restart"], ["phone-with-its-keyboard", 360, 632, "series", 270]].flatMap(([where, w, h, which, kb]) => ["yt", "glass"].map(theme =>
    check(`a-pop-ups-buttons-stay-in-view-on-a-${where}-${theme}`, async p => {
      const OPEN = { caption: () => captionDialog(), theme: () => themeDialog(), series: () => seriesCompletionDialog(),
        pick: () => choicesDialog({ title: "Known languages", message: "Pick languages you know", searchHint: "Search", noMatches: "None", choices: [..."ABCDEFGHIJKLMNOPQR"].map(t => ({ value: t, label: "Lang " + t })), picked: ["A"], extras: [{ label: "Show recent", checked: true }, { label: "Auto translate additional languages", checked: false }] }, () => {}),
        restart: () => { setPrefs(Object.fromEntries(Object.keys(PREF).filter(k => PREF[k].rebootApp && PREF[k].type === "boolean").slice(0, 25).map(k => [k, !state[k]]))); restartDialog(); } };
      for (const n of which.split(" ")) {
        await p.evaluate(OPEN[n]); await sleep(1100);
        if (kb) { await p.tap("#scSec"); await p.setViewportSize({ width: w, height: h - kb }); await sleep(900); }
        const r = await p.evaluate(kb => {
          const b = dlgBox.getBoundingClientRect(), part = dlgBox.querySelector(".chlist, .dbody, .capscroll, ul"), f = document.activeElement.getBoundingClientRect(), acts = dlgBox.querySelector(".acts").getBoundingClientRect();
          const hidden = [...dlgBox.querySelectorAll(".acts button")].filter(e => { const q = e.getBoundingClientRect(), at = document.elementFromPoint(q.x + q.width / 2, q.y + q.height / 2); return q.bottom > Math.min(b.bottom, innerHeight) + .5 || !at || at.closest("button") !== e; }).map(e => e.textContent);
          return { hidden, box: [b.top, b.bottom].map(Math.round), page: innerHeight, part: part ? Math.round(part.getBoundingClientRect().height) : null, field: !kb || f.top > b.top && f.bottom <= acts.top + 1 }; }, kb);
        ok(!r.hidden.length && r.box[0] >= 0 && r.box[1] <= r.page && (r.part ?? 70) >= 70 && r.field, n + ": " + JSON.stringify(r));
        // what the buttons cover can be scrolled to
        const end = await p.evaluate(() => { dlgBox.scrollTop = 1e5; const a = dlgBox.querySelector(".acts"), q = a.previousElementSibling.getBoundingClientRect(); return Math.round(q.bottom - a.getBoundingClientRect().top); });
        ok(end <= 1, `${n}: its end stays ${end} px under the buttons`);
        await p.evaluate(() => { document.activeElement.blur(); closeDialog(); }); if (kb) await p.setViewportSize({ width: w, height: h }); await sleep(600);
      }
    }, { theme, w, h }))),
  // The buttons went from one under the other to side by side in one frame as the keyboard came, and back as it went; what
  // was typed in jumped once more at its end; and the list a search narrows down was all under the buttons.
  ...["m3", "glass"].map(theme => check("a-pop-ups-buttons-do-not-jump-with-the-keyboard-" + theme, async p => {
    const OPEN = { pick: () => choicesDialog({ title: "Known languages", message: "Pick languages you know", searchHint: "Search", noMatches: "None", choices: [..."ABCDEFGHIJKLMNOPQR"].map(t => ({ value: t, label: "Lang " + t })), picked: ["A"], extras: [{ label: "Show recent", checked: true }, { label: "Auto translate additional languages", checked: false }] }, () => {}), iex: () => importExportDialog() };
    for (const [n, sel] of [["pick", "#chQ"], ["iex", "#iexText"]]) {
      await p.evaluate(OPEN[n]); await sleep(300); await p.evaluate(() => document.activeElement.blur()); await sleep(1000);
      const at = await p.evaluate(async sel => { const f = dlgBox.querySelector(sel); f.scrollIntoView({ block: "nearest" }); await __rt.wait(100);
        const F = window.__film = []; (function step() { const r = [...dlgBox.querySelectorAll(".acts button")].map(e => e.getBoundingClientRect()), q = f.getBoundingClientRect(); F.push({ m: window.__mark, w: r.map(r => Math.round(r.width)).join(), y: [r[0].top, r.at(-1).top, q.top] }); if (window.__mark !== "end") requestAnimationFrame(step); })();
        const q = f.getBoundingClientRect(); return [q.x + 30, q.y + 12]; }, sel);
      const mark = m => p.evaluate(m => { window.__mark = m; }, m);
      await p.touchscreen.tap(...at); await sleep(60); await p.evaluate(() => morpheKeyboard(270)); await sleep(750);
      await mark("stands"); await p.setViewportSize({ width: 360, height: 362 }); await sleep(400); await p.keyboard.type("L"); await sleep(300);
      const r = await p.evaluate(() => { const l = dlgBox.querySelector(".chlist"), a = dlgBox.querySelector(".acts").getBoundingClientRect(); return { typed: dlgBox.contains(document.activeElement), list: !l || l.getBoundingClientRect().bottom <= a.top + 1, end: a.bottom <= innerHeight }; });
      await mark("goes"); await p.setViewportSize({ width: 360, height: 632 }); await sleep(800); await mark("end"); await sleep(60);
      const film = await p.evaluate(() => { const F = window.__film; window.__mark = undefined; return F; }), still = film.filter(x => x.m === "stands");
      const moved = Math.max(...[0, 1, 2].map(i => Math.max(...still.map(x => x.y[i])) - Math.min(...still.map(x => x.y[i])))), widths = [...new Set(film.map(x => x.w))];
      ok(film.length > 40 && still.length > 10 && widths.length === 1 && moved <= 1.5 && r.typed && r.list && r.end, n + ": " + JSON.stringify({ frames: film.length, widths, moved, ...r }));
      await p.evaluate(() => { document.activeElement.blur(); closeDialog(); }); await sleep(700);
    }
  }, { theme })),
  // Customize captions asked "Reset?" below the edge of a small phone, and pushed its own OK and Reset off it.
  ...[["yt", 360, 632], ["glass", 320, 568]].map(([theme, w, h]) => check("the-captions-reset-question-is-in-view-" + theme, async p => {
    await p.evaluate(() => captionDialog()); await sleep(1100); await p.touchscreen.tap(...await mid(p, '[data-captg="automatic_width"]')); await sleep(500); await p.touchscreen.tap(...await mid(p, "#capReset")); await sleep(700);
    const seen = () => p.evaluate(() => [...dlgBox.querySelectorAll("#capAsk button, .acts button")].filter(e => e.offsetParent).map(e => { const q = e.getBoundingClientRect(), at = document.elementFromPoint(q.x + q.width / 2, q.y + q.height / 2); return [e.textContent, !!at && at.closest("button") === e && q.bottom <= dlgBox.getBoundingClientRect().bottom + .5]; }));
    const asked = await seen(); ok(asked.length === 4 && asked.every(x => x[1]), "asked: " + JSON.stringify(asked));
    await p.touchscreen.tap(...await mid(p, '[data-capreset=""]')); await sleep(500);
    const after = await seen(); ok(after.length === 2 && after.every(x => x[1]), "after Cancel: " + JSON.stringify(after));
  }, { theme, w, h })),
  // Button label's text field, under its picture, was cut to half its height.
  check("a-text-field-under-the-preview-keeps-its-height", async p => {
    const r = await p.evaluate(async () => { textDialog(Object.keys(PREF).find(k => PREF[k].type === "string" && drawsPicture(k) && !isColor(k))); await __rt.wait(1100); const t = dlgBox.querySelector("textarea"), b = dlgBox.getBoundingClientRect(); return { low: $("dlg").classList.contains("low"), field: t.clientHeight, text: t.scrollHeight, top: b.top, end: b.bottom, page: innerHeight }; });
    ok(r.low && r.field >= r.text && r.top >= 0 && r.end <= r.page, JSON.stringify(r));
  }, { theme: "m3", w: 320, h: 568 }),
  // The picked rows of Launcher actions were a frame of their own, cut off by the list around it: held at the edge, a row went no further.
  check("a-held-row-scrolls-a-pick-list-to-its-end", async (p, ctx) => {
    await p.evaluate(async () => { choicesDialog({ ...pickModel("morphe_hold_gesture_launcher_actions"), picked: "SCREEN_LOCK,LOOP,SCREENSHOT,WATCH_LATER,TIMESTAMP_URL,TRANSCRIPT_SEARCH".split(",") }, () => {}); await __rt.wait(900); });
    const f = await fingers(p, ctx), [x, y] = await mid(p, "#chPicked .ordh"), end = await p.evaluate(() => $("chPicked").closest(".chlist").getBoundingClientRect().bottom - 18), id = await p.evaluate(() => $("chPicked").children[0].dataset.id);
    await f.down([x, y, 1]); for (let i = 1; i <= 10; i++) { await f.move([x, y + (end - y) * i / 10, 1]); await sleep(30); }
    await sleep(2500); await f.up(); const r = await p.evaluate(() => [...$("chPicked").children].map(e => e.dataset.id));
    ok(r.length === 6 && r[5] === id, `${id} is not last: ${r}`);
  }, { w: 632, h: 360 }),
  check("a-row-held-as-its-pop-up-closes-saves-nothing", async (p, ctx) => {
    const k = "morphe_navigation_buttons_order", was = await p.evaluate(async k => { orderDialog(k); await __rt.wait(900); return state[k]; }, k), f = await fingers(p, ctx), [x, y] = await mid(p, "#ordList .ordh");
    await f.down([x, y, 1]); for (let i = 1; i <= 6; i++) { await f.move([x, y + i * 10, 1]); await sleep(30); }
    ok(await p.evaluate(k => state[k], k) !== was, "setup: the held row did not move"); await p.evaluate(() => closeDialog()); await sleep(100); await f.move([x, y + 120, 1]); await f.up(); await sleep(700);
    const now = await p.evaluate(k => state[k], k); ok(now === was, `saved without OK: ${JSON.stringify(was)} -> ${JSON.stringify(now)}`);
  }),
];
