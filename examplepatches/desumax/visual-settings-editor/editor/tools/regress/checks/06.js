"use strict";
// Regression checks, part 6 (in the order they were written; reports from Dec 2 to Dec 2).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { sleep, open, ok } = h;

module.exports = [
  {
    name: "dialog-values-show-in-the-preview-while-edited",
    report: "Dec 2 (Max, round 10): \"Tap and hold playback speed\" ... does not update live on value change, user must accept first. not intended. this applies to any such global instances, perform a pass",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        const o = {}, k = "morphe_navigation_buttons_order", wait = __rt.wait;
        const navOrder = () => [...document.querySelectorAll('#stage [data-k$="_button"]')].filter(e => /home|shorts|create|subscriptions|library|you/.test(e.dataset.k) && !/toolbar/.test(e.dataset.k)).map(e => e.dataset.k).join(",");
        ensureMod(); setPicker(false); goToSetting(k); await wait(1400);
        const b = document.querySelector(`#list [data-ordbtn="${k}"]`); b.scrollIntoView({ block: "center" }); b.click(); await wait(700);
        o.low = $("dlg").classList.contains("low"); o.was = String(state[k] ?? ""); o.stage0 = navOrder();
        // a row dragged one place up: the bar in the preview takes the order before OK
        const l = $("ordList"); l.insertBefore(l.children[1], l.children[0]); l.dispatchEvent(new Event("ordmoved")); await wait(300);
        o.live = String(state[k] ?? ""); o.stage1 = navOrder();
        $("dBack").click(); await wait(400); o.back = String(state[k] ?? ""); o.stage2 = navOrder();
        // a text setting's dialog: the value follows the typing, Cancel puts it back, OK keeps it
        const t = "morphe_dearrow_api_url"; goToSetting(t); await wait(1400);
        const tb = document.querySelector(`#list [data-txtbtn="${t}"]`); tb.scrollIntoView({ block: "center" }); tb.click(); await wait(600);
        o.tLow = $("dlg").classList.contains("low"); const t0 = state[t], f = $("dText");
        f.value += "x"; f.dispatchEvent(new Event("input", { bubbles: true })); await wait(100); o.tLive = state[t] === t0 + "x";
        $("dBack").click(); await wait(400); o.tBack = state[t] === t0;
        tb.click(); await wait(600); $("dText").value = t0 + "y"; $("dText").dispatchEvent(new Event("input", { bubbles: true })); $("dtOk").click(); await wait(400); o.tOk = state[t] === t0 + "y";
        return o;
      });
      ok(r.low, `the buttons order dialog covers the preview instead of sitting under it: ${JSON.stringify(r)}`);
      ok(r.live && r.live !== r.was && r.stage1 !== r.stage0, `the preview did not follow the buttons order before OK: ${JSON.stringify(r)}`);
      ok(r.back === r.was && r.stage2 === r.stage0, `Cancel did not put the buttons order back: ${JSON.stringify(r)}`);
      ok(!r.tLow && r.tLive && r.tBack && r.tOk, `a text setting's dialog did not follow its typing, put it back on Cancel or keep it on OK: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "settings-menu-filter-lists-what-morphe-found",
    report: "Dec 2 (Max, round 10): \"Settings menu filter\" on my phone returns \"settings menu filter. open the standard app settings screen once to populate the list\", can't this be called automatically without asking the user?",
    async run() {
      const found = JSON.stringify([{ title: "General" }, { parent: "General", title: "Playback in feeds" }, { title: "Data saving" }, { title: "Captions" }]);
      const nav = JSON.stringify([{ id: "FEwhat_to_watch", label: "Home" }, { id: "FEshorts", label: "Shorts" }]);
      const meta = { morphe_settings_menu_filter: { type: "action", available: true, title: "Settings menu filter", screenTitle: "General" }, morphe_settings_menu_filter_strings: { type: "string", default: "" } };
      const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: { morphe_settings_menu_filter_strings: "", morphe_settings_menu_filter_discovered: found, morphe_navigation_buttons_discovered: nav }, meta }) });
      const r = await p.evaluate(async () => {
        const o = { found: typeof state.morphe_settings_menu_filter_discovered, nav: typeof state.morphe_navigation_buttons_discovered };
        menuFilterDialog(); await new Promise(r => setTimeout(r, 600));
        o.rows = [...document.querySelectorAll("#mfList .mfrow")].map(e => e.dataset.mfrow); o.text = $("dlgBox").innerText.slice(0, 160);
        return o;
      });
      ok(r.found === "string" && r.nav === "string", `the page dropped what Morphe found (no row of its own): ${JSON.stringify(r)}`);
      ok(r.rows.join("|") === "General|Playback in feeds|Data saving|Captions", `Settings menu filter did not list the items Morphe found: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "tab-tap-lays-out-the-row-a-few-times",
    report: "Dec 2 (Max, round 10): regarding card opening, it's much better now but a) continue optimizing ... c) opening \"app\" when \"snackbar\" is selected specifically has still some kind of lag, especially when switching cards (emulator trace: about 100 forced style passes in the tab ink on every tab tap)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { setTheme("glass"); applyTheme(); ensureMod(); setPicker(false); quickSection("look"); await new Promise(r => setTimeout(r, 1500)); });
      const cdp = await ctx.newCDPSession(p); await cdp.send("Performance.enable"); if (process.env.THROTTLE) await cdp.send("Emulation.setCPUThrottlingRate", { rate: +process.env.THROTTLE });
      const m = async () => Object.fromEntries((await cdp.send("Performance.getMetrics")).metrics.map(x => [x.name, x.value]));
      const out = [];
      for (const id of ["snackbar", "misc", "look"]) {
        const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id);
        const a = await m(); await p.touchscreen.tap(xy[0], xy[1]); const b = await m();
        out.push({ id, recalc: b.RecalcStyleCount - a.RecalcStyleCount, layout: b.LayoutCount - a.LayoutCount });
        await sleep(900);
      }
      ok(out.every(x => x.recalc <= 50 && x.layout <= 25), `a tab tap made the browser work out the styles and layout over and over: ${JSON.stringify(out)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-lens-swaps-words-only-once-its-picture-is-ready",
    report: "Dec 2 (Max, round 10): b) changing cards sometimes flashes the icons/text of the tabs",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { setTheme("glass"); applyTheme(); ensureMod(); setPicker(false); quickSection("look"); await new Promise(r => setTimeout(r, 1500)); });
      const xy = await p.evaluate(() => { const r = document.querySelector('#tabs [data-tab="snackbar"]').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      // every frame: are words under the glass handed to the glass before it has drawn them?
      await p.evaluate(() => { window.__lw = { frames: 0, early: 0, swapped: 0 }; const f = () => { const w = window.__lw; w.frames++; const sw = !!document.querySelector(".lensing > .lensin"); if (sw) { w.swapped++; const s = [...liquidSessions][0]; if (s && (!s.gl || s.gl.cv.style.visibility === "hidden" || !s.sig)) w.early++; } if (w.frames < 60) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(1300);
      const r = await p.evaluate(() => window.__lw);
      ok(r.swapped > 0, `setup: the glass lens never took over the tab words: ${JSON.stringify(r)}`);
      ok(r.early === 0, `the tab words were handed to the glass before it had drawn them (they vanish for a frame on a phone): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "liquid-glass-lands-on-the-part",
    report: "Dec 2 (Max, HushFeed glass demo rounds 3-5): the last frames of the glass conflicted with the static part under it (text shifts, a lighter colour, borders popping), and the glass ended a lighter shade than the part",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); document.getElementById("devTourBtn")?.remove(); await new Promise(r => setTimeout(r, 1500)); });
      // (the development tour button floats over the list's bottom corner: a glass under it gives way, by design)
      // the glass's last frame against the part it hands over to: same place and size, same fill, same rim, words in place
      await p.evaluate(() => { window.__land = []; const orig = liquidLand; window.liquidLand = s => {
        const b = s.bub.getBoundingClientRect(), f = s.kind.pseudo ? null : s.fillEl.getBoundingClientRect(), look = s.bub.firstChild.style;
        orig(s); // the part is back now
        const real = s.kind.pseudo ? getComputedStyle(s.box, s.kind.pseudo) : getComputedStyle(s.fillEl);
        window.__land.push({ kind: s.kind.name, dx: f ? Math.max(Math.abs(b.left - f.left), Math.abs(b.top - f.top), Math.abs(b.width - f.width), Math.abs(b.height - f.height)) : 0, bg: [look.backgroundColor, real.backgroundColor], p: s.p });
      }; });
      const tap = async sel => { let xy = null; for (let i = 0; i < 4 && !xy; i++) { if (i) await sleep(400); xy = await p.evaluate(sel => { const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(), x = r.x + r.width / 2, y = r.y + r.height / 2; return e.contains(document.elementFromPoint(x, y)) ? [x, y] : null; }, sel) || await p.evaluate(async sel => { const e = document.querySelector(sel); if (!e) return null; e.scrollIntoView({ block: "end" }); $("scroller").scrollTop += 60; await new Promise(r => setTimeout(r, 500)); const r = e.getBoundingClientRect(), x = r.x + r.width / 2, y = r.y + r.height / 2; return e.contains(document.elementFromPoint(x, y)) ? [x, y] : null; }, sel); } if (!xy) return false; await p.touchscreen.tap(xy[0], xy[1]); await sleep(1600); return true; }; // (only where it is in view, not under the preview)
      await tap('#tabs .tab7:not([aria-selected="true"])');
      await p.evaluate(async () => { goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); const t = document.querySelector('[data-row="morphe_hide_share_button"] .lt7'); if (t) t.id = "zT"; });
      await tap("#zT > span");
      await p.evaluate(async () => { goToSetting("morphe_shorts_player_type"); await new Promise(r => setTimeout(r, 1500)); const g = [...document.querySelectorAll("#list .ctl.optgrid")].find(e => e.offsetWidth); const o = g && g.querySelector('.opt:not([aria-pressed="true"])'); if (o) o.id = "zP"; });
      await tap("#zP"); await tap('.appbar .seg button[aria-pressed="false"]');
      const r = await p.evaluate(async () => { for (let i = 0; i < 40 && liquidSessions.size; i++) await new Promise(r => setTimeout(r, 100)); return window.__land; });
      const kinds = new Set(r.map(x => x.kind));
      for (const k of ["tabs", "switch", "pills", "seg"]) ok(kinds.has(k), `setup: no glass landed on the ${k} (${JSON.stringify(r)})`);
      const near = (a, b) => { const x = (a.match(/[\d.]+/g) || []).map(Number), y = (b.match(/[\d.]+/g) || []).map(Number); return x.length === y.length && x.every((v, i) => Math.abs(v - y[i]) <= (i === 3 ? .02 : 6)); };
      const bad = r.filter(x => x.dx > .6 || x.p !== 0 || !near(x.bg[0], x.bg[1]));
      ok(!bad.length, `the glass did not end exactly as the part it hands over to: ${JSON.stringify(bad)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "liquid-glass-answers-at-once-and-gives-way",
    report: "Dec 2 (Max, liquid glass round 1): the glass was unreasonably slow; the live preview, stories and toggles only changed after the glass ended; the search icon's glass went on over the opening search bar; a toggle's glass went to its middle instead of its sides; the bent words looked a lower resolution",
    async run() {
      // the web preview at a desktop size: the phone is scaled to the window, and a mouse presses (its :active looks)
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 800 } });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); });
      const K = "morphe_hide_share_button";
      await p.evaluate(K => { const t = document.querySelector(`#list [data-row="${K}"] .lt7`), sc = $("scroller"), st = $("stick").getBoundingClientRect(), sr = sc.getBoundingClientRect(), r = t.getBoundingClientRect(), k = sr.height / sc.clientHeight; sc.scrollTop += (r.top + r.height / 2 - (st.bottom + sr.bottom) / 2) / k; }, K); await sleep(700);
      const xy = await p.evaluate(K => { const t = document.querySelector(`#list [data-row="${K}"] .lt7`), r = t.getBoundingClientRect(); return [r.x + r.width * (t.dataset.at === "r" ? .25 : .75), r.y + r.height / 2]; }, K);
      await p.evaluate(() => { window.__lq = { land: null, t0: 0, ss: 0 }; (function f() { for (const s of liquidSessions) if (s.sig) __lq.ss = Math.max(__lq.ss, JSON.parse(s.sig)[5]); requestAnimationFrame(f); })(); const orig = liquidLand; window.liquidLand = s => { if (s.kind.name === "switch" && !__lq.land) { const b = s.bub.getBoundingClientRect(), f = s.box.querySelector(":scope > i").getBoundingClientRect(); __lq.land = { at: performance.now() - __lq.t0, d: Math.max(Math.abs(b.left - f.left), Math.abs(b.width - f.width)), min: s.minX, max: s.maxX, cw: s.box.clientWidth, ss: __lq.ss }; } orig(s); }; });
      const before = await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .lt7`).dataset.at, K);
      const aim = await p.evaluate(([K, xy]) => { const h = document.elementFromPoint(xy[0], xy[1]); return h ? h.tagName + " " + h.className + " " + h.id + " " + (h.closest(".lt7") ? h.closest("[data-row]")?.dataset.row : "-") + " " + h.outerHTML.slice(0, 80) : null; }, [K, xy]);
      ok(aim && aim.includes(` ${K} `), `setup: the press would miss the toggle: ${aim}`);
      await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await p.evaluate(() => addEventListener("pointerup", () => { __lq.t0 = performance.now(); }, { once: true, capture: true })); await sleep(80); await p.mouse.up(); // (timed from the lift: how long the press itself lasts is up to this machine, and took 80 to 170 of the 900 ms)
      const atLift = await p.evaluate(K => ({ val: document.querySelector(`#list [data-row="${K}"] .lt7`).dataset.at, glass: liquidSessions.size }), K);
      await sleep(1200);
      const r = await p.evaluate(() => __lq.land), end = await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .lt7`).dataset.at, K);
      ok(end !== before, `the toggle went back once the press's own click came: ${JSON.stringify({ before, atLift, end })}`);
      ok(atLift.glass === 1, `setup: no glass on the toggle: ${JSON.stringify(atLift)}`);
      ok(atLift.val !== before, `the toggle changed only after its glass ended, not as the finger lifted (${JSON.stringify({ before, atLift })})`);
      ok(r && r.at < 900, `the glass took too long to land: ${JSON.stringify(r)}`);
      ok(r && r.d < .8, `the glass did not land on the toggle's thumb: ${JSON.stringify(r)}`);
      ok(r && r.min < r.cw * .3 && r.max > r.cw * .7, `the toggle's glass does not reach its sides: ${JSON.stringify(r)}`);
      ok(r && r.ss >= 1.5, `the bent words are not drawn above the screen's resolution on a 1x screen: ${JSON.stringify(r)}`);
      // the search icon: its glass gives way to the search bar opening over it
      await p.evaluate(() => { $("scroller").scrollTop = 0; }); await sleep(900); // (the top bar hid while the list scrolled)
      const sb = await p.evaluate(() => { const r = $("btnSearch").getBoundingClientRect(), x = r.x + r.width / 2, y = r.y + r.height / 2; return $("btnSearch").contains(document.elementFromPoint(x, y)) ? [x, y] : null; });
      ok(sb, "setup: the search button is not in view");
      await p.mouse.move(sb[0], sb[1]); await p.mouse.down(); await sleep(60); await p.mouse.up(); await sleep(150);
      const g = await p.evaluate(() => ({ searching: $("app").classList.contains("searching"), glass: document.querySelectorAll(".appbar .lqbub, .appbar .lqgl").length }));
      ok(g.searching, `setup: the search bar did not open: ${JSON.stringify(g)}`);
      ok(g.glass === 0, `the search icon's glass goes on over the open search bar: ${JSON.stringify(g)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "spam-tapping-niconico-comments-stays-responsive",
    report: "Dec 2 (Max, liquid glass round 2): \"'Niconico comments' I was randomly spam testing this toggle in web/app view. it locks up the UI and has frequent freezes as the animation activates continuously\", then \"likely a general global problem, not specific to it\". Each tap unlocks or locks its dozen sub-settings, and the glass doors of every unlock were measured right after the last one was written: the page was laid out about 25 more times per tap",
    async run() {
      // (also on a narrower phone, where many of the sub-settings' titles wrap: each tap fitted every one of them anew, and the
      // page was laid out 62 to 69 times per tap, as on GitHub's machines with their font metrics. Dec 4)
      for (const width of [412, 360]) {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width, height: 915 }, touch: true });
      const K = "morphe_niconico_comments";
      await p.evaluate(async K => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1800)); }, K);
      const xy = await p.evaluate(K => { const t = document.querySelector(`#list [data-row="${K}"] .lt7`); if (!t) return null; const r = t.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, K);
      ok(xy, "setup: no Niconico comments toggle");
      const cdp = await ctx.newCDPSession(p); await cdp.send("Performance.enable");
      const met = async () => Object.fromEntries((await cdp.send("Performance.getMetrics")).metrics.map(m => [m.name, m.value]));
      const before = await p.evaluate(K => state[K], K), m0 = await met(), N = 12;
      for (let i = 0; i < N; i++) { await p.touchscreen.tap(xy[0], xy[1]); await sleep(110); }
      await sleep(2000);
      const m1 = await met(), after = await p.evaluate(K => state[K], K), perTap = (m1.LayoutCount - m0.LayoutCount) / N;
      ok(after === before, `setup: ${N} taps did not bring the toggle back (taps lost): ${JSON.stringify({ before, after })}`);
      // (before the fix about 62 to 69 layouts per tap, after it about 40; counted, not timed, so a slow machine passes too)
      ok(perTap < 52, `${width} px: each tap lays the page out too often (${perTap.toFixed(1)} times): the sub-settings' unlock doors are measured one by one again, or their titles fitted anew`);
      // (Max: "likely a general global problem": a :has() rule on the page's root, body:has(#app.vediting), made every
      // change anywhere in the page restyle the whole page, about 40 % of each tap on any toggle)
      const rootHas = await p.evaluate(() => { const out = [], walk = rules => { for (const r of rules) { if (r.cssRules && !r.selectorText) walk(r.cssRules); else if (r.selectorText && r.selectorText.split(",").some(x => /^\s*(html|body|:root)[^\s>+~]*:has\(/.test(x))) out.push(r.selectorText); } };
        for (const sh of document.styleSheets) { try { walk(sh.cssRules); } catch (e) { /* (another origin) */ } } return out; });
      ok(!rootHas.length, `a :has() rule on the page's root restyles the whole page on every change: ${rootHas.join(" | ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
      }
    },
  },
  {
    name: "liquid-glass-press-sets-off-from-where-it-was",
    report: "Dec 2 (Max, liquid glass round 2): \"it feels like it starts on the press instead of start to whatever position it was and then migrating. which makes it look hitchy and stuttery\". The glass slid at its fastest in its first frame (an exponential ease), and a long frame (the editor drawing the pick) made it jump ahead",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1800)); });
      const xy = await p.evaluate(() => { const t = [...document.querySelectorAll("#tabs .tab7")][2]; if (!t) return null; const r = t.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      ok(xy, "setup: no third tab");
      await p.evaluate(() => { window.__tr = []; const f = () => { const s = [...liquidSessions][0]; if (s) __tr.push([s.cx, s.tx]); if (__tr.length < 90) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await sleep(50); await p.touchscreen.tap(xy[0], xy[1]); await sleep(1500);
      const tr = await p.evaluate(() => __tr);
      ok(tr.length > 10, `setup: no glass on the tab row: ${tr.length} frames`);
      const x0 = tr[0][0], to = tr[tr.length - 1][1], dist = Math.abs(to - x0), steps = tr.slice(1).map((q, i) => Math.abs(q[0] - tr[i][0]) / dist);
      ok(dist > 100, `setup: the glass did not travel along the row: ${JSON.stringify({ x0, to })}`);
      const first = steps.find(v => v > .002) || 0, max = Math.max(...steps);
      // (before the fix the first frame went about 70 % of the way; a spring from rest goes about 11 to 25 %, the most
      // in one frame about 30 % at the longest frame it counts, 25 ms)
      ok(first < .4, `the glass sets off at full speed from the press (${Math.round(first * 100)} % of the way in its first frame), not from where it was`);
      ok(max < .4, `the glass jumps ahead in one frame (${Math.round(max * 100)} % of the way)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "liquid-glass-round-2-tabs-dropdowns-reset-and-split",
    report: "Dec 2 (Max, liquid glass round 2): the moving tab pill must be more transparent and less white; the dropdown pills must get the glass too; the Reset button on the top bar animated too quickly on press (its glass was cut off as its popup opened over it); the colour split must be 10 % weaker",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p);
      const at = sel => p.evaluate(s => { const e = document.querySelector(s); if (!e) return null; const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
      const glass = () => p.evaluate(() => { const s = [...liquidSessions][0]; if (!s) return null; const bb = s.bub.getBoundingClientRect(), xb = s.box.getBoundingClientRect(), G = s.gl; let d = null; if (G) { const w = G.draw; G.draw = u => { d = u.spread * u.warp[0] / (s.p * devicePixelRatio * lzoom(s.box)); w(u); }; lqDraw(s); G.draw = w; }
        return { kind: s.kind.name, p: s.p, fill: +getComputedStyle(s.bub.firstChild).opacity, grow: bb.width - xb.width, hgrow: bb.height - xb.height, d }; });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1800)); });
      // the tab pill, held
      const t = await at("#tabs .tab7[aria-selected=true]"); ok(t, "setup: no picked tab");
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: t[0], y: t[1] }] }); await p.waitForFunction(() => [...liquidSessions][0]?.p > .9, null, { timeout: 1500 }).catch(() => {});
      const tab = await glass();
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(1200);
      ok(tab && tab.kind === "tabs" && tab.p > .9, `setup: no pressed glass on the tabs: ${JSON.stringify(tab)}`);
      ok(tab.fill <= .3, `the moving tab pill is still mostly white (${tab.fill.toFixed(2)} of its fill)`);
      ok(tab.d > 2 && tab.d < 3.5, `the words' red and blue are not each about 2.8 px off, as before Dec 27, at the glass's ends: ${JSON.stringify(tab.d)}`);
      // a dropdown pill, held: the glass, swelling a little (it spans the row)
      await p.evaluate(async () => { goToSetting("morphe_post_translate_language"); await new Promise(r => setTimeout(r, 1500)); });
      const d = await at('#list .selbtn[data-selbtn="morphe_post_translate_language"]'); ok(d, "setup: no dropdown pill");
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: d[0], y: d[1] }] }); await sleep(260);
      const sel = await glass();
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(700);
      ok(sel && sel.kind === "button" && sel.p > .9, `the dropdown pill has no glass on press: ${JSON.stringify(sel)}`);
      ok(sel.grow <= 10, `the dropdown pill's glass swells out of the row: ${JSON.stringify(sel)}`);
      // (Max, round 3, picked "Whole pill, gentle swell": as many px in height as in width, a few)
      // (Max, round 4: 7.5 px instead of 5)
      ok(sel.hgrow >= 6.5 && sel.hgrow <= 8.5 && Math.abs(sel.hgrow - sel.grow) < 1.5, `the dropdown pill's glass does not swell evenly by 7.5 px: ${JSON.stringify(sel)}`);
      ok(await p.evaluate(() => $("dlg").classList.contains("open")), "the dropdown did not open its list after the glass");
      await p.evaluate(async () => { closeDialog(); $("scroller").scrollTop = 0; await new Promise(r => setTimeout(r, 900)); });
      // Reset: its glass plays whole, under the popup that opens from it
      await p.evaluate(async () => { toggle("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 600)); $("scroller").scrollTop = 0; await new Promise(r => setTimeout(r, 900)); });
      const r = await at("#btnReset"); ok(r && !(await p.evaluate(() => $("btnReset").disabled)), "setup: Reset is not there or has nothing to reset");
      await p.touchscreen.tap(r[0], r[1]); await sleep(250);
      const rs = await p.evaluate(() => ({ glass: [...liquidSessions].some(s => s.box.id === "btnReset"), dlg: $("dlg").classList.contains("open") }));
      ok(rs.dlg, `setup: Reset did not open its popup: ${JSON.stringify(rs)}`);
      ok(rs.glass, "the Reset button's glass was cut off as its popup opened (its press looked too quick)");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-tab-hold-slides-the-glass-and-scrolls-at-the-ends",
    report: "Dec 2 (Max, liquid glass round 3): stress testing the tabs left a ghost outline on the old tab, and pressing and holding toward the row's ends should scroll the row (PC and finger) but bugged out, the words shifting and disappearing. A hold also picked the tab up to move it (its outline), and the tabs moved under the glass",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("comments"); await new Promise(r => setTimeout(r, 1500)); });
      const st = () => p.evaluate(() => ({ sl: Math.round($("tabs").scrollLeft), sel: document.querySelector("#tabs [aria-selected=true]")?.dataset.tab, order: [...document.querySelectorAll("#tabs .tab7")].map(t => t.dataset.tab).join(","), lift: document.querySelectorAll("#tabs .lift").length, stuck: [...document.querySelectorAll("#tabs .tab7")].filter(t => /transition/.test(t.getAttribute("style") || "")).length }));
      const a = await p.evaluate(() => { const t = document.querySelector("#tabs [aria-selected=true]"), r = t.getBoundingClientRect(), br = $("tabs").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2, br.left]; });
      const s0 = await st();
      ok(s0.sl > 40, `setup: the tab row is not scrolled to its picked tab: ${JSON.stringify(s0)}`);
      const cdp = await ctx.newCDPSession(p);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: a[0], y: a[1] }] }); await sleep(600);
      const held = await st();
      for (let i = 1; i <= 10; i++) { await cdp.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: [{ x: a[0] + (a[2] + 6 - a[0]) * i / 10, y: a[1] }] }); await sleep(30); }
      await sleep(1200); const edge = await st();
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(1300); const after = await st();
      ok(!held.lift && !edge.lift && !after.lift, `a hold picked the tab up to move it (its outline) while the glass held it: ${JSON.stringify({ held, edge, after })}`);
      ok(edge.order === s0.order && after.order === s0.order, `the tabs moved under the held glass: ${JSON.stringify({ s0, edge })}`);
      ok(edge.sl < 5, `holding at the row's start did not scroll the row there: ${JSON.stringify({ s0, edge })}`);
      ok(after.sel === s0.order.split(",")[0], `letting go at the row's start did not pick its first tab: ${JSON.stringify(after)}`);
      // quick taps here and there: no tab keeps the landing's "no transition" for good
      const tabs = await p.evaluate(() => [...document.querySelectorAll("#tabs .tab7")].map(t => { const r = t.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }).filter(q => q[0] > 0 && q[0] < innerWidth));
      for (let i = 0; i < 10; i++) { const t = tabs[i % tabs.length]; await p.touchscreen.tap(t[0], t[1]); await sleep(60 + (i % 3) * 90); }
      await sleep(1500); const end = await st();
      ok(!end.stuck, `a tab kept "transition: none" after its glass landed: ${JSON.stringify(end)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-unlock-doors-split-colours-and-wait-unfiltered",
    report: "Dec 2 (Max, liquid glass round 3): the unlock animation's doors had no colour split like the liquid glass, only frosted; it must stay cheap with many settings unlocking at once",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const K = "morphe_live_chat_translate";
      await p.evaluate(async K => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1500));
        window.__u = { n: 0, split: 0, rim: 0, idle: 0, peak: 0 };
        const f = () => { for (const L of ulkLens) { __u.n = Math.max(__u.n, ulkLens.size); const ds = document.querySelectorAll(`#${L.inst.id} feDisplacementMap`).length; if (ds === 3) __u.split++; const bend = +(L.ab || 0); __u.peak = Math.max(__u.peak, bend); if (L.rim && L.rim.style.boxShadow.includes("255, 40, 40")) __u.rim++; if (!L.c.style.filter && bend === 0) __u.idle++; } if (performance.now() - __u.t0 < 2500) requestAnimationFrame(f); };
        __u.t0 = performance.now(); requestAnimationFrame(f); toggle(K); }, K);
      await sleep(2700);
      const u = await p.evaluate(() => __u);
      ok(u.n > 0, `setup: no unlock doors were drawn: ${JSON.stringify(u)}`);
      ok(u.split > 0, `the doors bend the control in one pass: no red and blue split: ${JSON.stringify(u)}`);
      ok(u.rim > 0, `the doors' rim does not split red and blue: ${JSON.stringify(u)}`);
      ok(u.idle > 0, `the doors waiting to part are filtered already (each costs a filter for nothing): ${JSON.stringify(u)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-sub-settings-pill-presses-and-wheel-splits-colours",
    report: "Dec 2 (Max, liquid glass rounds 4 and 5): the small numbered sub-settings pill (with a lock when the setting is off) did not press like the other buttons; the value wheel should get the same colour split as the liquid glass while its values turn, and warp its numbers more",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p);
      const glass = () => p.evaluate(() => { const s = [...liquidSessions][0]; return s ? { kind: s.kind.name, kid: s.box.matches(".kidbtn"), lock: s.box.matches(".kidoff"), p: s.p } : null; });
      const hold = async sel => {
        const c = await p.evaluate(async sel => { const e = document.querySelector(sel); if (!e) return null; const sc = $("scroller"); sc.scrollTop += e.getBoundingClientRect().top - innerHeight * .6; await new Promise(r => setTimeout(r, 500)); const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
        if (!c) return null;
        await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: c[0], y: c[1] }] }); await sleep(260);
        const g = (await glass()) || { none: true };
        await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(1400);
        return g;
      };
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1500)); });
      // the open pill (a setting that is on) and the lock pill (a setting that is off)
      const open1 = await hold("#list .kidbtn[data-kidtoggle]");
      ok(open1, "setup: no sub-settings pill of a setting that is on");
      ok(open1 && open1.kid && open1.kind === "button" && open1.p > .9, `the sub-settings pill has no glass on press: ${JSON.stringify(open1)}`);
      let lock = await hold("#list .kidbtn.kidoff[data-kidpeek]");
      if (!lock) { await p.evaluate(async () => { quickSection("feed"); await new Promise(r => setTimeout(r, 1500)); }); lock = await hold("#list .kidbtn.kidoff[data-kidpeek]"); }
      ok(lock, "setup: no locked sub-settings pill");
      ok(lock && lock.kid && lock.lock && lock.p > .9, `the locked sub-settings pill has no glass on press: ${JSON.stringify(lock)}`);
      const left = await p.evaluate(() => document.querySelectorAll("#list .kidbtn .lqbub, #list .kidbtn.lqhold").length);
      ok(!left, `a sub-settings pill kept its glass after the press (${left})`);
      // the wheel: three passes and a split rim while turning, none at rest
      const w = await p.evaluate(async () => { setPicker(false); quickSection("nav"); setPref("morphe_navigation_bar_glass", true); renderAll(); await new Promise(r => setTimeout(r, 900));
        const el = document.querySelector('#list .wheel[data-wheel="morphe_navigation_bar_glass_height"]'); if (!el) return null;
        el.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 700));
        const band = el.querySelector(".wlens"), out = { passes: 0, rim: 0, bent: 0 };
        let pos = +el.dataset.pos || 0;
        for (let i = 0; i < 14; i++) { pos += .25; wheelPaint(el, pos); await new Promise(r => requestAnimationFrame(r)); await new Promise(r => setTimeout(r, 16));
          if (el.classList.contains("wbend")) out.bent++; const L = el._lens; if (L && L.inst) out.passes = Math.max(out.passes, document.querySelectorAll(`#${L.inst.id} feDisplacementMap`).length); if (band.style.boxShadow.includes("255, 40, 40")) out.rim++; if (L && L.inst) { out.S = L.inst.S; const d = [...document.querySelectorAll(`#${L.inst.id} feDisplacementMap`)].map(e => +e.getAttribute("scale")); if (d.length === 3 && d[1] > 0) out.split = Math.max(out.split || 0, (d[2] - d[1]) / d[1]); } }
        await new Promise(r => setTimeout(r, 1000)); out.restRim = band.style.boxShadow; out.restBend = el.classList.contains("wbend");
        return out; });
      ok(w, "setup: no wheel for Glass navigation bar size");
      ok(w && w.bent >= 4, `setup: the wheel did not bend while turning: ${JSON.stringify(w)}`);
      ok(w && w.passes === 3, `the turning wheel bends in one pass: no red and blue split: ${JSON.stringify(w)}`);
      ok(w && w.rim > 0, `the turning wheel's band does not split red and blue at its edge: ${JSON.stringify(w)}`);
      // (Max, round 5: more warping, the numbers pulled well into the pill's edges: map strength 2 * (8.5 + 1); then softer colours: the split at 24.5%)
      ok(w && w.S >= 18.5, `the wheel's numbers warp as little as before: ${JSON.stringify(w)}`);
      ok(w && w.split > 0 && w.split <= .27, `the wheel's colour split is as strong as before: ${JSON.stringify(w)}`);
      ok(w && !w.restRim && !w.restBend, `the wheel kept its colour split at rest: ${JSON.stringify(w)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-wheel-bend-fades-into-the-resting-number",
    report: "Dec 2 (Max, liquid glass round 5): the wheel's bend ended abruptly, snapping onto the static number at the end of a turn",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("nav"); setPref("morphe_navigation_bar_glass", true); renderAll(); await new Promise(r => setTimeout(r, 1200));
        const K = "morphe_navigation_bar_glass_height", el0 = document.querySelector(`#list .wheel[data-wheel="${K}"]`); if (!el0) return null;
        el0.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 700));
        const ks = [], t0 = performance.now(); let ended = false;
        wheelGlide(el0, (+el0.dataset.pos || 0) + 4, () => { ended = true; });
        while (performance.now() - t0 < 2500) { await new Promise(r => requestAnimationFrame(r)); const el = document.querySelector(`#list .wheel[data-wheel="${K}"]`); 
          const L = el0._lens, cur = el || el0; ks.push([ended, L && L.inst && cur.classList.contains("wbend") ? L.k : 0]); }
        const after = ks.filter(x => x[0]).map(x => x[1]); let drop = 0; for (let i = 1; i < after.length; i++) drop = Math.max(drop, after[i - 1] - after[i]);
        const peak = Math.max(...ks.map(x => x[1])), fadeFrames = after.filter(k => k > 0).length;
        return { peak, drop, fadeFrames, last: after[after.length - 1] }; });
      ok(r, "setup: no wheel for Glass navigation bar size");
      ok(r.peak > .3, `setup: the wheel did not bend while turning: ${JSON.stringify(r)}`);
      ok(r.drop < .08 && r.fadeFrames >= 10, `the bend snaps off at the end of the turn instead of fading into the resting number: ${JSON.stringify(r)}`);
      ok(r.last === 0, `the wheel stayed bent at rest: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-held-glass-follows-a-finger-on-toggles-pills-and-buttons",
    report: "Dec 2 (Max, liquid glass round 6): only the tabs could be pressed and dragged; toggles and buttons must follow too (on a finger a sideways drag let the glass go, and a button's glass stayed put)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p);
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1500)); });
      const samp = () => p.evaluate(() => { const s = [...liquidSessions][0]; return s ? { tx: s.tx, cx: s.cx, held: s.held, cancel: !!s.cancel } : null; });
      const out = {};
      for (const [name, sel, extra] of [["toggle", "#list .lt7", 0], ["pills", "#list .ctl.optgrid", 0], ["button", "#btnSearch", 30]]) {
        const r = await p.evaluate(async sel => { const e = [...document.querySelectorAll(sel)].find(x => x.offsetWidth && !x.closest(".dis")); if (!e) return null; if (e.closest("#list")) { $("scroller").scrollTop += e.getBoundingClientRect().top - innerHeight * .6; await new Promise(r => setTimeout(r, 500)); } const q = e.getBoundingClientRect(); return [q.left + 12, q.y + q.height / 2, q.right - 12]; }, sel);
        ok(r, `setup: no ${name} (${sel})`);
        const x1 = r[2] + extra;
        await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: r[0], y: r[1] }] }); await sleep(250);
        const a = await samp();
        for (let i = 1; i <= 8; i++) { await cdp.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: [{ x: r[0] + (x1 - r[0]) * i / 8, y: r[1] }] }); await sleep(40); }
        await sleep(250); const b = await samp();
        await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(1300);
        out[name] = { a, b };
        if (name === "button") await p.evaluate(async () => { if ($("searchBar").classList.contains("open") || document.body.classList.contains("searching")) $("qClose").click(); await new Promise(r => setTimeout(r, 600)); });
      }
      for (const n of ["toggle", "pills"]) ok(out[n].b && out[n].b.held && !out[n].b.cancel && out[n].b.cx - out[n].a.cx > 30, `a finger dragging the held ${n} glass let it go or it did not follow: ${JSON.stringify(out[n])}`);
      ok(out.button.b && out.button.b.held && out.button.b.cx - out.button.a.cx > 6, `a button's held glass does not lean after a dragging finger: ${JSON.stringify(out.button)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-settings-are-pinned-on-top-of-their-screen",
    report: "Dec 2 (Max, round 11): the \"new\" tag is now permanent part of the code ... Instead of going at the end as \"more settings\" (this is more reserved for settings reviewed without animations), new settings get pinned to the top of the page under a \"New settings\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        // (every New setting was reviewed on Dec 9: the last fifteen reviewed are made New again for this check)
        if (!CAT.newSince.keys.length) { CAT.newSince.keys = CAT.newSince.reviewed.slice(0, 15); newOf = null; buildMembers(); renderAll(); }
        const out = {};
        // (three screens that still have New settings: one loses its last when Max approves them, Look on Dec 9)
        const secs = Object.keys(MEMBERS).filter(sec => [...MEMBERS[sec].live, ...MEMBERS[sec].misc].some(k => isNewKey(k) && !PARENT_OF[k])).slice(0, 3);
        for (const sec of secs) {
          setPicker(false); quickSection(sec); await new Promise(r => setTimeout(r, 1100));
          const seq = [...document.querySelectorAll("#list .sechead, #list .gtitle, #list .subhead, #list [data-row]")].filter(e => !e.closest(".kin")).map(e => e.dataset.row || "#" + (e.dataset.h || ""));
          const want = [...MEMBERS[sec].live, ...MEMBERS[sec].misc].filter(k => isNewKey(k) && !PARENT_OF[k] && document.querySelector(`#list [data-row="${k}"]`));
          const firstOld = seq.findIndex(x => !x.startsWith("#") && !isNewKey(x));
          out[sec] = { head: seq[0], want: want.length, lastNew: Math.max(...want.map(k => seq.indexOf(k))), firstOld, settingsHead: seq.includes("#all") };
        }
        return out;
      });
      for (const [sec, x] of Object.entries(r)) {
        ok(x.want > 0, `setup: ${sec} has no new settings: ${JSON.stringify(x)}`);
        ok(x.head === "#new" && x.lastNew < x.firstOld && x.settingsHead, `${sec}: the new settings are not pinned on top under "New settings": ${JSON.stringify(x)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-screen-can-list-settings-of-other-screens-under-their-place",
    report: "Dec 2 (Max, round 10): in our preview ONLY, allow new tab in \"App\" called \"New\" that lists all the new settings. It must mention where they are located (the editor's seams the private preview builds it on: SECTIONS keys() and byPlace)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        // (the New settings and the ones approved since: once most New settings were approved, the New ones alone were too few)
        const keys = [...new Set([...Object.keys(PREF).filter(isNewKey), ...(CAT.newSince.reviewed || []).filter(k => PREF[k] && !isNote(k) && PREF[k].type !== "screen")])], before = Object.fromEntries(keys.map(k => [k, sectionOf(k)]));
        SECTIONS.push({ id: "t_place", icon: "list", title: "Test", scopes: [], byPlace: true, keys: () => keys });
        buildMembers(); setPicker(false); quickSection("t_place"); await new Promise(r => setTimeout(r, 1200));
        const heads = [...document.querySelectorAll("#list .gtitle")].map(e => e.dataset.h);
        return { n: MEMBERS.t_place.misc.length, heads, moved: keys.filter(k => sectionOf(k) !== before[k]), rows: document.querySelectorAll("#list [data-row]").length, newHead: !!document.querySelector('#list [data-h="new"]') };
      });
      ok(r.n > 20 && r.rows >= r.n, `the screen did not list the settings it was given: ${JSON.stringify(r).slice(0, 300)}`);
      ok(r.heads.length > 3 && r.heads.every(h => / › /.test(h)), `its settings are not headed by where they live: ${JSON.stringify(r.heads)}`);
      ok(!r.moved.length && !r.newHead, `listing them there moved them off their own screen, or pinned them again: ${JSON.stringify(r).slice(0, 300)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-refresh-rate-choices-come-from-the-screen",
    report: "Dec 2 (Max, round 11): App refresh rate: I did not mean to force you to provide refresh rate toggles/options... this needs to be done automatically and dynamically based on device and morphe's code",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const r = await p.evaluate(() => { const ts = []; return new Promise(res => { const f = t => { ts.push(t); if (ts.length < 30) requestAnimationFrame(f); else { const d = ts.slice(1).map((x, i) => x - ts[i]).sort((a, b) => a - b); res({ hz: Math.round(1000 / d[d.length >> 1]), ents: entriesFor("morphe_app_refresh_rate").map(e => e.label) }); } }; requestAnimationFrame(f); }); });
      ok(r.ents[0] === "Default", `App refresh rate does not start with Default: ${JSON.stringify(r)}`);
      ok(r.ents.length <= 2 && r.ents.slice(1).every(l => Math.abs(parseInt(l) - r.hz) <= 3), `App refresh rate offers rates that are not the screen's: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "toggles-in-areas-are-the-usual-size-under-a-section-band-without-the-tree-line",
    report: "Dec 2 (Max, round 11): the toggles in \"channel page\" are not the same size/dimension as the ones in \"explore menu\". this change is global. Dec 11 (Max) replaced the Dec 2 tree line under area names: sections like \"youtube's entries\", \"toolbar\", \"on the player\" are highlighted (not a pill), the settings under them are not offset; the indent is kept for real parent and child settings.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const r = await p.evaluate(async () => {
        const sizes = new Set(), lines = [];
        for (const s of SECTIONS.filter(s => !s.keys)) {
          setPicker(false); quickSection(s.id); await new Promise(r => setTimeout(r, 200));
          document.querySelectorAll("#list .kids").forEach(k => k.classList.add("open"));
          document.querySelectorAll("#list .lt7").forEach(e => { if (e.offsetWidth) sizes.add(`${e.offsetHeight}/${getComputedStyle(e).fontSize}/${s.id}/${e.closest(".duo2, .lch2") ? "two" : "one"}`); });
          document.querySelectorAll("#list .shared[data-area] > .kin").forEach(g => { const b = getComputedStyle(g, "::before"), h = g.parentNode.querySelector(":scope > .shead"), rows = [...g.querySelectorAll(":scope > .row .ttl")].filter(t => t.offsetWidth), lr = document.getElementById("list").getBoundingClientRect().left;
            const band = h && getComputedStyle(h).backgroundColor, off = rows.length ? Math.min(...rows.map(t => t.getBoundingClientRect().left)) - lr : 16;
            if (b.content !== "none" && b.display !== "none" && parseFloat(b.width) >= 1) lines.push(s.id + ": " + g.parentNode.dataset.area + " keeps the tree line");
            if (!band || /rgba\(0, 0, 0, 0\)|transparent/.test(band)) lines.push(s.id + ": " + g.parentNode.dataset.area + " name has no band");
            if (off > 22) lines.push(s.id + ": " + g.parentNode.dataset.area + " rows offset " + Math.round(off)); });
          document.querySelectorAll("#list :is(.shared > .shead, .subhead, .gtitle)").forEach(h => { if (!h.offsetWidth) return; const cs = getComputedStyle(h); if (/rgba\(0, 0, 0, 0\)|transparent/.test(cs.backgroundColor) || parseFloat(cs.fontSize) < 14) lines.push(s.id + ": heading \"" + h.textContent.trim() + "\" is small text, not a band"); });
        }
        const by = {}; sizes.forEach(x => { const [h, f] = x.split("/"); (by[h + "/" + f] ||= []).push(x); });
        return { kinds: Object.keys(by), sample: Object.values(by).map(v => v.slice(0, 3)), lines };
      });
      ok(r.kinds.length === 1, `toggles of different sizes on the list: ${JSON.stringify(r.sample)}`);
      ok(!r.lines.length, `area sections not drawn as a band over flush rows: ${r.lines.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-list-name-pressed-marks-its-item-in-the-preview",
    report: "Dec 2 (Max, round 11): \"Comments carousel filter\" pressing on the sub settings doesn't show the UI item to be hidden...",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const keys = await p.evaluate(() => Object.keys(PREF).filter(k => { try { return isListBox(k) && listNames(k); } catch (e) { return false; } }));
      const bad = [];
      for (const k of keys) {
        const at = await p.evaluate(async k => {
          setPicker(false); const par = (PREF[k].parents || []).map(x => x.key); par.forEach(x => setPref(x, true)); quickSection(sectionOf(k)); commit();
          await new Promise(r => setTimeout(r, 700));
          const cells = [...document.querySelectorAll(`[data-lst="${k}"] .lchc`)], c = cells[Math.min(3, cells.length - 1)];
          if (!c) return null; c.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 200));
          const r = c.querySelector(".lchn").getBoundingClientRect(), x = r.x + Math.min(r.width / 2, 12), y = r.y + r.height / 2, hit = document.elementFromPoint(x, y)?.closest(".lchc")?.querySelector(".lchn")?.textContent;
          return { x, y, hit, name: c.querySelector("[data-lch], [data-sw]") && c.querySelector(".lchn").textContent };
        }, k);
        if (!at) { bad.push(k + ": no names drawn"); continue; }
        await p.touchscreen.tap(at.x, at.y);
        const m = await p.evaluate(async () => { const seen = new Set(), t0 = performance.now(); while (performance.now() - t0 < 2200) { document.querySelectorAll("#canvas .dev .mark7").forEach(e => seen.add(e.dataset.it || e.textContent.trim())); await new Promise(r => setTimeout(r, 50)); } return [...seen]; });
        const sel = await p.evaluate(() => selected);
        if (!m.some(t => t && t.toLowerCase().includes(at.name.toLowerCase()))) bad.push(`${k}: pressed ${at.name} (the finger was on ${at.hit}, selected ${sel}), marked ${JSON.stringify(m)}`);
      }
      ok(keys.length >= 4, `fewer lists of names than expected: ${keys.join(", ")}`);
      ok(!bad.length, `a pressed name is not marked in the preview: ${bad.join("; ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "top-bar-shows-when-a-swipe-hits-the-top-or-the-list-fits",
    report: "Dec 2 (Max, round 11): regarding the top bar scrolling, allow also: a) it is revealed if the user swipes and \"hits\" the top of the list and b) if the settings fit in the view",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { setPicker(false); quickSection("player"); }); await sleep(900);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
      const drag = async (a, b) => { await tp("touchStart", a); for (let i = 1; i <= 20; i++) { await tp("touchMove", a + (b - a) * i / 20); await sleep(16); } await sleep(120); await tp("touchEnd", b); await sleep(500); };
      const hidden = () => p.evaluate(() => $("app").classList.contains("barhidden"));
      await drag(850, 600); await drag(850, 600);
      ok(await hidden(), "setup: the bar did not hide while the list was swiped down");
      ok(await p.evaluate(() => $("scroller").scrollTop > 40), "setup: the list did not move");
      // a) swipes up in the list until it hits its top
      for (let i = 0; i < 6 && await p.evaluate(() => $("scroller").scrollTop > 0); i++) await drag(600, 880);
      ok(await p.evaluate(() => $("scroller").scrollTop < 8), "setup: the list did not reach its top");
      ok(!await hidden(), "a swipe that hits the top of the list left the top bar hidden");
      // b) a tab whose settings fit in the view
      await drag(850, 600); await drag(850, 600);
      ok(await hidden(), "setup: the bar did not hide the second time");
      const fits = await p.evaluate(async () => { const s = SECTIONS.filter(s => !s.keys).find(s => { quickSection(s.id); return $("scroller").scrollHeight - $("scroller").clientHeight <= 80; }); await new Promise(r => setTimeout(r, 800)); return s && s.id; });
      ok(fits, "setup: no tab whose settings fit in the view");
      ok(!await hidden(), `the top bar stays hidden on ${fits}, whose settings fit in the view`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "take-me-there-goes-to-the-setting-the-description-names",
    report: "Dec 2 (Max, round 11): \"Glass miniplayer\", \"take me there\" moves me to \"Miniplayer type\" even though the description says \"needs glass navigation bar on\" which should pop up that toggle.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 } });
      await sleep(800);
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("miniplayer"); await new Promise(r => setTimeout(r, 900));
        const row = document.querySelector('[data-row="morphe_miniplayer_glass"]'); row.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        const g = row.querySelector("[data-goto]"); if (!g) return { goto: false };
        g.click(); await new Promise(r => setTimeout(r, 900));
        return { goto: true, blocker: blockerOf("morphe_miniplayer_glass"), pop: !!document.querySelector('#dlg .inpop[data-row="morphe_navigation_bar_glass"]'), section };
      });
      ok(r.goto, "setup: Glass miniplayer has no Take me there");
      ok(r.blocker === "morphe_navigation_bar_glass" && r.pop, `Glass miniplayer does not pop up Glass navigation bar: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "docked-miniplayer-and-continue-watching-on-startup-are-animated",
    report: "Dec 2 (Max, round 11): \"Docked miniplayer\" no animation? / \"Continue watching on startup\" this is a new setting, animate.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 } });
      await sleep(800);
      const r = await p.evaluate(async () => {
        const out = {};
        for (const k of ["morphe_miniplayer_docked", "morphe_miniplayer_restore_session"]) {
          setPicker(false); quickSection("miniplayer"); await new Promise(r => setTimeout(r, 600)); select(k, "list");
          await new Promise(r => setTimeout(r, 2600));
          const devs = [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
          out[k] = { scn: !!SCN[k], toast: !!document.querySelector(".pvtoast.show"), devs: devs.length,
            bars: devs.map(d => { const m = d.querySelector(".mb7"); if (!m) return null; const a = m.getBoundingClientRect(), b = d.getBoundingClientRect(); return Math.round(a.left - b.left - d.clientLeft); }),
            mini: devs.map(d => { const m = d.querySelector(".rs7"); return !!m && getComputedStyle(m).opacity > .9 && !m.textContent.includes("Continue watching"); }) };
        }
        return out;
      });
      const d = r.morphe_miniplayer_docked, c = r.morphe_miniplayer_restore_session;
      ok(d.scn && !d.toast && d.devs === 2, `Docked miniplayer has no animation: ${JSON.stringify(d)}`);
      ok(d.bars[0] >= d.bars[1] + 5, `Docked miniplayer: Off should float off the sides, On sit against them: ${JSON.stringify(d.bars)}`);
      ok(c.scn && !c.toast && c.devs === 2, `Continue watching on startup has no animation: ${JSON.stringify(c)}`);
      // (since Dec 10 the Off phone shows YouTube's own "Continue watching" card while Resuming miniplayer is on: that card is not the miniplayer)
      ok(!c.mini[0] && c.mini[1], `Continue watching on startup: only On opens the saved video in the miniplayer: ${JSON.stringify(c.mini)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "settings-of-new-morphe-sub-screens-sit-with-their-morphe-screen",
    report: "Dec 2 (Max, round 11): since the morphe patches update added so many new settings, please check the code and verify that they have been distributed/positioned correctly across all the menus and tabs in accordance to original morphe code... if there are issues found, you must patch it so it doesn't happen again",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => {
        const bad = [];
        // every setting not on Morphe's Miscellaneous screen is on an editor screen, never in Miscellaneous by default
        for (const q of CAT.preferences) if (inVersion(q.key) && q.type !== "screen" && q.screen && q.screen !== "MISC" && q.locationConfidence !== "root" && sectionOf(q.key) === "misc") bad.push(`${q.key} (${q.screen} › ${q.subScreenTitle || "-"})`);
        // and a sub-screen no editor screen names follows its Morphe screen's root settings
        const rootOf = scr => SECTIONS.find(s => s.scopes && s.scopes.some(([a, b]) => a === scr && b === null))?.id;
        const named = new Set(SECTIONS.flatMap(s => (s.scopes || []).map(([a, b]) => a + "/" + b)));
        const off = CAT.preferences.filter(q => inVersion(q.key) && q.type !== "screen" && q.subScreen && !named.has(q.screen + "/" + q.subScreen) && rootOf(q.screen) && !A[q.key] && sectionOf(q.key) !== rootOf(q.screen)
          // (or beside the setting that unlocks it on that sub-screen, members.js: Launcher actions, new in Morphe 2.7, follows Hold gesture)
          && !(q.parents || []).some(x => PREF[x.key] && PREF[x.key].screen === q.screen && PREF[x.key].subScreen === q.subScreen && sectionOf(x.key) === sectionOf(q.key))).map(q => q.key);
        return { bad, off };
      });
      ok(!r.bad.length, `settings Morphe keeps on another screen sit in Miscellaneous: ${r.bad.slice(0, 12).join(", ")}${r.bad.length > 12 ? ` (+${r.bad.length - 12})` : ""}`);
      ok(!r.off.length, `settings of a new Morphe sub-screen are not with their Morphe screen: ${r.off.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "web-preview-taps-are-not-held-for-double-tap-zoom",
    report: "Dec 2 (Max, round 11): in this testing environment in web preview but not on my phone or app preview, navigating the tabs has a delay. fix. (PC emulator: the web page had no viewport tag, so Chrome held taps about 300 ms for double-tap zoom)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => [...document.querySelectorAll('meta[name="viewport"]')].map(m => m.content));
      ok(r.length === 1 && /width=device-width/.test(r[0]), `the web page's viewport tag: ${JSON.stringify(r)}`);
      await ctx.close();
      const a = await open("app/index.html");
      const q = await a.p.evaluate(() => [...document.querySelectorAll('meta[name="viewport"]')].map(m => m.content));
      ok(q.length === 1 && /viewport-fit=cover/.test(q[0]), `the App view page's viewport tags: ${JSON.stringify(q)}`);
      ok(!errors.length && !a.errors.length, [...errors, ...a.errors].join("; "));
      await a.ctx.close();
    },
  },
  {
    name: "morphe-answer-after-a-change-leaves-the-preview-animation-running",
    report: "Dec 2 (Max, round 11): Left/Right/Top swipe gesture: on my phone the swiping animations flash and animate the live speed/bar UI icon incorrectly. it also doesn't fill the whole bar at the end of the swipe ... changing it sometimes causes UI elements/text on the settings list to flash. (The App view now answers like Morphe: the availability of every row comes back a moment after a change.)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const out = [];
      for (const [side, val] of [["left", "SPEED"], ["right", "VOLUME"], ["top", "BRIGHTNESS"]]) {
        const k = `morphe_swipe_${side}_zone`;
        const b = await p.evaluate(async ([k, val]) => {
          setPicker(false); quickSection("fullscreen"); await new Promise(r => setTimeout(r, 800));
          const o = document.querySelector(`[data-row="${k}"] [data-val="${val}"]`); if (!o) return null; o.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
          const vis = new Set([...document.querySelectorAll("#list .row[data-row]")].filter(r => r.offsetHeight && !r.closest(".gone, .hide, .going")).map(r => r.dataset.row));
          window.__w = { ans: 0, cut: 0, last: "", grown: [], vis };
          const ma = window.morpheAvailability; window.morpheAvailability = m => { window.__w.ans++; window.morpheAvailability = ma; ma(m); };
          const t0 = performance.now(); let shown = false;
          const f = () => { const h = $("hud"), on = !!h && h.style.display === "block"; if (shown && !on && performance.now() - t0 < 1000) window.__w.cut++; shown = shown || on; window.__w.last = h ? h.style.getPropertyValue("--p") : "";
            document.querySelectorAll("#list .row[data-row]").forEach(r => { if (vis.has(r.dataset.row) && r.getAnimations().some(a => a.effect && a.effect.getKeyframes().some(f => f.opacity !== undefined && +f.opacity < .5))) window.__w.grown.includes(r.dataset.row) || window.__w.grown.push(r.dataset.row); });
            if (performance.now() - t0 < 1150) requestAnimationFrame(f); }; requestAnimationFrame(f);
          const r = o.getBoundingClientRect(); return { x: r.x + r.width / 2, y: r.y + r.height / 2 };
        }, [k, val]);
        if (!b) { out.push(`${side}: no ${val} choice`); continue; }
        await p.touchscreen.tap(b.x, b.y);
        await sleep(1300);
        const w = await p.evaluate(() => ({ ans: window.__w.ans, cut: window.__w.cut, last: window.__w.last, grown: window.__w.grown }));
        if (!w.ans) out.push(`${side}: no answer came (the App view's stand-in no longer answers like Morphe)`);
        if (w.cut) out.push(`${side} ${val}: the swipe animation was cut off and started over`);
        if (w.grown.length) out.push(`${side} ${val}: cards already on screen faded in again: ${w.grown.join(", ")}`);
      }
      ok(!out.length, out.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-tap-after-the-window-resized-redraws-only-the-tapped-card",
    report: "Dec 2 (Max, round 11): Left/Right/Top swipe gesture: changing it sometimes causes UI elements/text on the settings list to flash. I've reported these issues before, not fixed. (A window resize fitted the pills of every card again outside the draw, and a card's sub-option box opened after the draw, which counted as changes, so the next tap drew most of the list new.)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const b = await p.evaluate(async () => {
        setPicker(false); quickSection("fullscreen"); await new Promise(r => setTimeout(r, 800));
        dispatchEvent(new Event("resize")); await new Promise(r => setTimeout(r, 400));
        const o = document.querySelector('[data-row="morphe_swipe_left_zone"] [data-val="SPEED"]'); if (!o) return null; o.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        window.__cards = new Map([...document.querySelectorAll("#list .row[data-row]")].map(r => [r.dataset.row, r]));
        window.__ok0 = new Map([...window.__cards.keys()].map(k => [k, parentsOk(k)]));
        const r = o.getBoundingClientRect(); return { x: r.x + r.width / 2, y: r.y + r.height / 2 };
      });
      if (!b) { ok(false, "no Speed choice in Left swipe gesture"); await ctx.close(); return; }
      await p.touchscreen.tap(b.x, b.y);
      await sleep(250);
      // (a card the tap locked or unlocked changed: since round 14 the App view unlocks with the tap, not after Morphe's answer)
      const remade = await p.evaluate(() => [...window.__cards].filter(([k, r]) => !r.isConnected && !/swipe_(left|right|top)_zone|zone_preview/.test(k) && window.__ok0.get(k) === parentsOk(k) && !document.querySelector(`#list .row.dis[data-row="${k}"], #list .gone .row[data-row="${k}"]`)).map(([k]) => k));
      ok(!remade.length, `cards the tap did not change were drawn again: ${remade.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "swipe-overlay-text-size-locks-while-the-overlay-draws-no-text",
    report: "Dec 2 (Max, round 11): \"Swipe overlay text size\" should be omitted if \"Swipe overlay style\" toggle without text is selected, no? (Only the minimal circle draws no text in Morphe; the replay swipe preview still uses the size.)",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await sleep(600);
        const r = await p.evaluate(async () => {
          // (the App view answers like Morphe, a moment after each change)
          const k = "morphe_swipe_text_overlay_size", at = async (style, replay) => { setPref("morphe_swipe_left_zone", "VOLUME"); setPref("morphe_swipe_overlay_style", style); setPref("morphe_replay_video_button", replay); setPref("morphe_replay_video_swipe", replay); store.save(); await new Promise(r => setTimeout(r, 400)); return parentsOk(k); };
          const o = { horizontal: await at("HORIZONTAL", false), vMinimal: await at("VERTICAL_MINIMAL", false), circle: await at("CIRCULAR", false), circleMinimal: await at("CIRCULAR_MINIMAL", false), circleMinimalReplay: await at("CIRCULAR_MINIMAL", true) };
          await at("CIRCULAR_MINIMAL", false); o.need = needText(k); o.lead = blockerOf(k);
          return o;
        });
        const tag = page.startsWith("app") ? "App view" : "web";
        ok(r.horizontal && r.vMinimal && r.circle && r.circleMinimalReplay && !r.circleMinimal, `${tag}: Swipe overlay text size is not locked exactly when no text is drawn: ${JSON.stringify(r)}`);
        ok(/Swipe overlay style/.test(r.need) && r.lead === "morphe_swipe_overlay_style", `${tag}: the lock does not name Swipe overlay style: ${r.need} / ${r.lead}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "a-setting-beside-its-parent-in-morphe-sits-in-the-parents-tab",
    report: "Dec 2 (Max, round 13): I have a setting on my phone in \"App look\" called \"Glass navigation bar edge\" that appears missing on preview. (It is new in Morphe 2.5.0-dev.8 and sits beside Enable glass navigation bar on Morphe's General screen; the editor had filed it under App look while the glass bar is on the Navigation bar tab, and with the glass bar off it was hidden there.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const bad = await p.evaluate(() => CAT.preferences.filter(q => inVersion(q.key) && !A[q.key] && q.type !== "screen").flatMap(q => {
        const par = (q.parents || []).find(x => !x.covered && x.mode !== "not" && A[x.key] && PREF[x.key] && PREF[x.key].screen === q.screen && PREF[x.key].subScreen === q.subScreen);
        return par && sectionOf(q.key) !== sectionOf(par.key) ? [`${q.key} in ${sectionOf(q.key)}, its parent ${par.key} in ${sectionOf(par.key)}`] : [];
      }));
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "flying-comment-stories-round-13",
    report: "Dec 2 (Max, round 13): \"On Premieres\" and \"On ended Premieres\" the top left icon is hard to see. \"Comments that would overlap\" refine animation; no reason to add the black info pills inside the two displays when there's so much empty space underneath, fix this globally. \"Comment font size in portrait\", \"Display area in portrait\": hide/fade out the bottom part of the displays, decided automatically from what the animation shows.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const play = async k => p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900)); select(k, "list"); await new Promise(r => setTimeout(r, 2600)); }, k);
      const out = [];
      for (const k of ["morphe_niconico_comments_live_premieres", "morphe_niconico_comments_ended_premieres"]) {
        await play(k);
        const b = await p.evaluate(() => { const e = [...document.querySelectorAll("#canvas .dev span")].find(x => /PREMIERE/i.test(x.textContent)); if (!e) return null; const cs = getComputedStyle(e), m = cs.backgroundColor.match(/[\d.]+/g).map(Number); return { a: m.length > 3 ? m[3] : 1, lum: (m[0] + m[1] + m[2]) / 3, ring: cs.boxShadow !== "none" }; });
        if (!b || b.a < .85 || b.lum > 40 || !b.ring) out.push(`${k}: the corner badge is faint: ${JSON.stringify(b)}`);
      }
      await play("morphe_niconico_comments_hide_crowded");
      const crowd = await p.evaluate(() => ({ under: [...document.querySelectorAll("#canvas .side > .t7u")].map(e => e.textContent), inside: [...document.querySelectorAll("#canvas .dev .toastin")].map(e => e.textContent) }));
      if (crowd.under.length !== 2 || crowd.inside.length) out.push(`Comments that would overlap: the messages are not under the two phones: ${JSON.stringify(crowd)}`);
      for (const k of ["morphe_niconico_comments_portrait_font_size", "morphe_niconico_comments_portrait_display_area", "morphe_niconico_comments_portrait_travel_duration"]) {
        await play(k);
        const c = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => d.classList.contains("ctop7") && +d.dataset.cut > 60));
        if (!c.length || c.some(x => !x)) out.push(`${k}: the phones are not cut under the player: ${JSON.stringify(c)}`);
      }
      ok(!out.length, out.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-list-coming-in-does-not-pulse-row-by-row",
    report: "Dec 2 (Max, round 13): \"Search within channel\" the right column shows a small video list that stutters at the end of the animation, fix. (Each row faded up got the blue double pulse of a part that changes.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_channel_search"); await new Promise(r => setTimeout(r, 900)); select("morphe_channel_search", "list");
        const pulsed = new Set(), t0 = performance.now();
        while (performance.now() - t0 < 3300) {
          document.querySelectorAll("#canvas .rw7").forEach((e, i) => { if (e.getAnimations().some(a => a.effect && a.effect.getKeyframes().some(f => f.boxShadow))) pulsed.add(i); });
          await new Promise(r => requestAnimationFrame(r));
        }
        return [...pulsed];
      });
      ok(!r.length, `rows of the list coming in pulsed one by one: ${r.length}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-picked-pill-keeps-plain-words-until-the-colour-reaches-it",
    report: "Dec 2 (Max, round 13): \"Dark theme background\", \"Light theme background\" the text of the target toggle turns green before the animation transition finished. check if this issue happen in other similar settings.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      // (the theme backgrounds are colour swatches since Dec 11; the same rule is checked on another grid of pills)
      const K = "morphe_player_icon_style";
      await p.evaluate(async K => { setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1200)); }, K);
      const sample = p.evaluate(async K => {
        const t0 = performance.now(); let to = null;
        while (!to && performance.now() - t0 < 3000) { await new Promise(r => requestAnimationFrame(r)); to = document.querySelector(`#list [data-row="${K}"] .ctl .opt[data-val="BOLD"][aria-pressed="true"]`); }
        if (!to) return { err: "the tapped pill was not picked" };
        const opts = [...to.parentElement.querySelectorAll(".opt")];
        const plain = opts.find(o => o !== to && o.getAttribute("aria-pressed") !== "true" && !o.classList.contains("def")), out = [];
        for (let i = 0; i < 4; i++) { out.push([getComputedStyle(to).color, getComputedStyle(plain).color]); await new Promise(r => requestAnimationFrame(r)); }
        await new Promise(r => setTimeout(r, 900));
        return { early: out, end: [getComputedStyle(to).color, getComputedStyle(plain).color] };
      }, K);
      await p.locator(`#list [data-row="${K}"] .ctl .opt[data-val="BOLD"]`).click({ force: true });
      const r = await sample;
      ok(!r.err, r.err);
      if (!r.err) {
        ok(r.early.every(([a, b]) => a === b), `the picked pill's words changed colour before the colour reached it: ${JSON.stringify(r.early)}`);
        ok(r.end[0] !== r.end[1], `the picked pill's words never took their picked colour: ${JSON.stringify(r.end)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "startup-animation-sides-open-the-app-together",
    report: "Dec 2 (Max, round 13): \"Startup animation\" why are side to side animation timings not matched? should be influenced by \"Startup animation duration\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const K = "morphe_splash_screen_style";
        // a Lottie style beside the default Glow (Morphe 2.6 default on 21.30+): the default itself shows "Choose an option"
        setPref("morphe_splash_screen_duration", 2400); setPref(K, "MORPHE_COLOR");
        setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 900)); select(K, "list");
        const seen = [null, null], t0 = performance.now();
        while (performance.now() - t0 < 9000 && seen.some(v => v === null)) {
          document.querySelectorAll("#canvas .duo7 .dl7").forEach((c, i) => { const a = c.querySelector(".app7"); if (a && seen[i] === null && +getComputedStyle(a).opacity > .5) seen[i] = performance.now() - t0; });
          await new Promise(r => requestAnimationFrame(r));
        }
        const labels = [...document.querySelectorAll("#canvas .duo7 .dl7 > span")].map(e => e.textContent);
        return { seen, labels };
      });
      ok(r.seen.every(v => v !== null), `a side never opened the app: ${JSON.stringify(r)}`);
      if (r.seen.every(v => v !== null)) {
        ok(Math.abs(r.seen[0] - r.seen[1]) < 120, `the two sides opened the app at different times: ${JSON.stringify(r)}`);
        ok(Math.min(...r.seen) > 2400, `the app opened before the 2.4 s Startup animation duration: ${JSON.stringify(r)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "status-bar-and-loading-screen-settings-are-animated",
    report: "Dec 2 (Max, round 13): \"Status bar in tabletop mode\" no animation? \"Gradient loading screen\" no animation? \"Fix status bar covering the top bars\" no animation? \"Change foreground color\" off and on do nothing in the animation.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = {};
        for (const [K, sel] of [["morphe_hide_status_bar_tabletop", ".lo7"], ["morphe_gradient_loading_screen", ".app7"], ["morphe_fix_status_bar_layout", ".wp7"], ["morphe_theme_color_change_foreground", ".pg7"]]) {
          if (!SCN[K]) { out[K] = "no story"; continue; }
          setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 900)); select(K, "list");
          const moved = new Set(), t0 = performance.now();
          while (performance.now() - t0 < 4500) {
            document.querySelectorAll(`#canvas .dl7 ${sel}`).forEach((e, i) => { if (e.getAnimations().length) moved.add(i); });
            await new Promise(r => requestAnimationFrame(r));
          }
          out[K] = moved.size;
          stopScenario();
        }
        return out;
      });
      // (Change foreground color, Dec 24: it ends on the Home page, where only the On phone's words change colour)
      for (const [k, v] of Object.entries(r)) ok(v === (k === "morphe_theme_color_change_foreground" ? 1 : 2), `${k}: its comparison does not move on ${k === "morphe_theme_color_change_foreground" ? "the On phone" : "both phones"} (${v})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-phones-keep-light-words-in-a-light-youtube",
    report: "Dec 2 (Max, round 13): \"Layout updates\" left side black pill has black text that can't be read? check if this happens anywhere else. I wonder if light mode affect this.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        ext.ytDark = false; applyAppColors();
        const lum = c => { const m = c.match(/[\d.]+/g); if (!m) return null; const [r, g, b, a = 1] = m.map(Number); return { l: (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255, a }; };
        const bad = [];
        for (const k of ["morphe_disable_layout_updates", "morphe_copy_comments", "morphe_live_stream_dvr", "morphe_narrow_navigation_buttons"]) {
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
          for (const w of [700, 900]) {
            await new Promise(r => setTimeout(r, w));
            document.querySelectorAll("#canvas .dev *").forEach(e => {
              if (!e.offsetWidth || ![...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) return;
              let x = e, bg = null;
              while (x && !x.classList.contains("dev")) { const b = lum(getComputedStyle(x).backgroundColor); if (b && b.a > .5) { bg = b; break; } x = x.parentElement; }
              const fg = lum(getComputedStyle(e).color);
              if (bg && fg && bg.l < .25 && fg.l < .3) bad.push(k + ": " + e.textContent.trim().slice(0, 30));
            });
          }
          stopScenario();
        }
        ext.ytDark = undefined; applyAppColors();
        return [...new Set(bad)];
      });
      ok(!r.length, `dark words on dark parts of story phones in a light YouTube: ${r.join(" | ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "spoof-app-version-target-opens-on-morphes-default",
    report: "Dec 2 (Max, round 13): \"Spoof app version target\" make sure the descriptions and differential options behave correctly with the redesign code logic. (It opened on its newest choice; Morphe's patch sets 20.13.41, and its story showed the raw value 21.11.484.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const K = "morphe_spoof_app_version_target";
        const out = { def: defaults[K], story: !!SCN[K] };
        setPref("morphe_spoof_app_version", true); setPref(K, "21.11.484"); renderAll();
        setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 900)); select(K, "list");
        await new Promise(r => setTimeout(r, 2500));
        out.shown = [...document.querySelectorAll("#canvas .v7")].map(e => e.textContent);
        return out;
      });
      ok(r.def === "20.13.41", `Spoof app version target's default is not Morphe's 20.13.41: ${r.def}`);
      ok(r.story && r.shown.includes("21.11.48") && !r.shown.includes("21.11.484"), `the target's story does not show the version as Morphe names it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "series-tracker-settings-are-animated-and-its-rows-open-morphes-sheets",
    report: "Dec 2 (Max, round 13): \"Record followed-series progress\", \"Series Tracker button\", \"Series in navigation bar\", \"Use YouTube progress\", \"Mark episodes watched\" need some kind of animations, read morphe code. \"Backup and restore\" doesn't do anything in this preview and on my phone it says \"not available with the current settings\".",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = { locked: needText("morphe_series_tracker_backup") };
        setPref("morphe_series_tracker", true); renderAll();
        for (const k of ["morphe_series_tracker_show_navigation_button", "morphe_series_tracker_show_button", "morphe_series_tracker_record_followed_progress", "morphe_series_tracker_youtube_progress", "morphe_series_tracker_completion"]) {
          if (!SCN[k]) { out[k] = "no story"; continue; }
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); select(k, "list");
          let moved = 0; const t0 = performance.now();
          while (performance.now() - t0 < 4000) { document.querySelectorAll("#canvas .dev").forEach(d => { if ([...d.querySelectorAll("*")].some(e => !e.closest(".finger") && e.getAnimations().length)) moved++; }); await new Promise(r => requestAnimationFrame(r)); }
          out[k] = moved > 0 ? "moves" : "still"; stopScenario();
        }
        const pressed = [];
        for (const k of ["morphe_series_tracker_backup", "morphe_series_tracker_completion"]) {
          goToSetting(k); await new Promise(r => setTimeout(r, 700));
          const b = document.querySelector(`#list [data-row="${k}"] [data-act]`); if (!b) { pressed.push(k + ": no button"); continue; }
          b.click(); await new Promise(r => setTimeout(r, 700));
          pressed.push(k + ": " + ($("dlg").classList.contains("open") ? $("dlgTitle").textContent : "nothing opened")); closeDialog(); await new Promise(r => setTimeout(r, 500));
        }
        out.pressed = pressed;
        return out;
      });
      ok(/Series tracking/.test(r.locked || ""), `Backup and restore does not say it needs Series tracking while that is off: ${r.locked}`);
      for (const [k, v] of Object.entries(r)) if (/^morphe_/.test(k)) ok(v === "moves", `${k}: ${v}`);
      ok(r.pressed.join() === "morphe_series_tracker_backup: Backup and restore,morphe_series_tracker_completion: Mark episodes watched", `Series Tracker's rows do not open Morphe's sheets: ${r.pressed.join("; ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "car-display-settings-are-animated-and-any-display-follows-its-peers",
    report: "Dec 2 (Max, round 13): \"Automotive layout on car displays\", \"Use on any external display\", \"Auto-hide navigation bar on car displays\", \"Auto-hide delay\" needs animation. \"Use on any external display\" appears to be dependant on \"Auto-hide navigation bar on car displays\" being on and yet it spawns above it instead of below for child settings rule.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = {};
        goToSetting("morphe_change_form_factor_car_display"); await new Promise(r => setTimeout(r, 900));
        const rows = [...document.querySelectorAll("#list .row[data-row]")].map(e => e.dataset.row);
        out.order = ["morphe_change_form_factor_car_display_hide_navigation_bar", "morphe_change_form_factor_car_display_any"].map(k => rows.indexOf(k));
        for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_any", "morphe_change_form_factor_car_display_hide_navigation_bar", "morphe_change_form_factor_car_display_hide_navigation_bar_delay"]) {
          if (!SCN[k]) { out[k] = "no story"; continue; }
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); select(k, "list");
          let moved = 0; const t0 = performance.now();
          while (performance.now() - t0 < 3000) { document.querySelectorAll("#canvas .dev").forEach(d => { if ([...d.querySelectorAll("*")].some(e => !e.closest(".finger") && e.getAnimations().length)) moved++; }); await new Promise(r => requestAnimationFrame(r)); }
          out[k] = moved ? "moves" : "still"; stopScenario();
        }
        out.delayPair = duoValues("morphe_change_form_factor_car_display_hide_navigation_bar_delay").map(x => x[0]);
        return out;
      });
      // (round 14, Max: it is Automotive layout on car displays' sub-setting, so it sits under that one, above Auto-hide)
      ok(r.order[1] >= 0 && r.order[0] > r.order[1], `Use on any external display is not under Automotive layout on car displays, above Auto-hide navigation bar: ${JSON.stringify(r.order)}`);
      for (const [k, v] of Object.entries(r)) if (/^morphe_/.test(k)) ok(v === "moves", `${k}: ${v}`);
      ok(r.delayPair.every(Number.isInteger), `Auto-hide delay is compared with a value it cannot take: ${JSON.stringify(r.delayPair)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-icon-notification-and-general-settings-are-animated-with-morphes-icons",
    report: "Dec 2 (Max, round 13): \"App name\" on the preview shows a garbled first toggle. For \"App icon\" the live preview doesn't show how any of the icons look like... inspect morphe code to get the correct icons. my phone shows many more options than in the preview. \"Search within playlist\", \"Force animations\", \"Notification icon\" and \"Ungroup notifications\" needs new animation.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = {}, moves = async k => {
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); select(k, "list");
          let moved = 0; const t0 = performance.now();
          while (performance.now() - t0 < 2600) { document.querySelectorAll("#canvas .dev").forEach(d => { if ([...d.querySelectorAll("*")].some(e => !e.closest(".finger") && e.getAnimations().length)) moved++; }); await new Promise(r => requestAnimationFrame(r)); }
          return moved ? "moves" : "still";
        };
        out.names = entriesFor("morphe_custom_branding_name").map(e => e.label);
        out.icons = entriesFor("morphe_custom_branding_icon").map(e => e.value);
        for (const k of ["morphe_custom_branding_icon", "morphe_custom_branding_notification_icon", "morphe_ungroup_notifications", "morphe_force_animations", "morphe_playlist_search"]) out[k] = SCN[k] ? await moves(k) : "no story";
        // the App icon story ends on the chosen icon, drawn as that icon
        setPref("morphe_custom_branding_icon", "PLAY_BLACK"); await moves("morphe_custom_branding_icon");
        out.shown = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => [...d.querySelectorAll(".new7, .old7")].filter(e => +getComputedStyle(e).opacity > .5).map(e => e.dataset.icon).join(","));
        out.playBg = (document.querySelector('#canvas [data-icon="PLAY_BLACK"] rect') || {}).getAttribute?.("fill");
        // Match app icon takes the App icon's glyph; YouTube's own icons keep YouTube's
        out.follow = ["BLACK", "PLAY", "YOUTUBE_ICON3"].map(a => { setPref("morphe_custom_branding_icon", a); return notifGlyphOf("FOLLOW"); });
        // Ungroup notifications: one row a video, On
        for (const on of [false, true]) { setPref("morphe_ungroup_notifications", on); await moves("morphe_ungroup_notifications"); out["rows" + on] = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => [...d.querySelectorAll(".nr7")].filter(e => /Fjord/.test(e.textContent)).length); }
        stopScenario();
        return out;
      });
      ok(!r.names.some(n => /@string|^morphe_/.test(n)) && r.names[0] === "YouTube", `App name's options are not Morphe's names: ${JSON.stringify(r.names)}`);
      ok(r.icons.length === 14 && r.icons.includes("YOUTUBE_ICON7") && r.icons.includes("PLAY_BLACK"), `App icon does not list Morphe's 14 icons for YouTube 21.47: ${JSON.stringify(r.icons)}`);
      for (const [k, v] of Object.entries(r)) if (/^morphe_/.test(k)) ok(v === "moves", `${k}: ${v}`);
      // (the app once on the home screen since round 14, not in the grid and the dock: one icon a phone)
      ok(r.shown.some(s => s === "PLAY_BLACK"), `the App icon story does not end on the chosen icon: ${JSON.stringify(r.shown)}`);
      ok(/^#000000$/i.test(r.playBg || ""), `Morphe play black is not drawn on its black background: ${r.playBg}`);
      ok(JSON.stringify(r.follow) === JSON.stringify(["BLACK", "PLAY", "ORIGINAL"]), `Match app icon does not follow the App icon as Morphe resolves it: ${JSON.stringify(r.follow)}`);
      ok(r.rowsfalse.includes(1) && r.rowstrue.includes(3), `Ungroup notifications does not split the channel's row into one a video: ${JSON.stringify([r.rowsfalse, r.rowstrue])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-cards-stand-apart-in-long-lists",
    report: "Dec 2 (Max, round 13): in glass mode the contrast in long lists needs improvement, it's hard to see. for example in \"miscellaneous\" it's very obvious.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        setTheme("glass"); applyTheme(); setPicker(false); switchSection("misc"); await new Promise(r => setTimeout(r, 900));
        const rgba = c => (c.match(/[\d.]+/g) || []).map(Number), row = document.querySelector("#list .group > .row[data-row]"), cs = getComputedStyle(row);
        const [cr, cg, cb, ca = 1] = rgba(cs.backgroundColor), rim = rgba(cs.boxShadow.split("inset")[0])[3];
        const sum = rgba(getComputedStyle(document.querySelector("#list .row .sum")).color)[3];
        const on = document.querySelector("#list .sw[aria-checked=\"true\"]"), onA = on ? rgba(getComputedStyle(on).backgroundColor)[3] : null;
        return { card: [cr, cg, cb, ca], rim, sum, onA };
      });
      // the card is a dark tint, so the glows show less through it than through the gaps between cards
      ok(Math.max(...r.card.slice(0, 3)) < 40 && r.card[3] >= .3, `glass cards are clear, so the glows run through them: ${JSON.stringify(r.card)}`);
      ok(r.rim >= .15, `glass cards' rim is too faint to tell them apart: ${r.rim}`);
      ok(r.sum >= .8, `glass descriptions are too faint: ${r.sum}`);
      ok(r.onA === null || r.onA >= .85, `a chosen glass thumb lets the glows through: ${r.onA}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-miniplayer-is-drawn-as-morphes-glass",
    report: "Dec 2 (Max, round 13): \"Glass miniplayer\" but then enabling this doesn't do anything in the preview, regardless of what is enabled, read morphe code.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const look = async (navGlass, glass, type = "MINIMAL_BAR") => {
          setPref("morphe_miniplayer_type", type); setPref("morphe_navigation_bar_glass", navGlass); setPref("morphe_miniplayer_glass", glass); renderAll();
          setPicker(false); goToSetting("morphe_miniplayer_glass"); await new Promise(r => setTimeout(r, 600)); select("morphe_miniplayer_glass", "list"); await new Promise(r => setTimeout(r, 600));
          const m = document.querySelector("#stage .mini"); if (!m) return null; const cs = getComputedStyle(m);
          return { bg: cs.backgroundColor, fx: cs.backdropFilter || cs.webkitBackdropFilter || "none", rad: cs.borderTopLeftRadius };
        };
        return { off: await look(true, false), on: await look(true, true), noNav: await look(false, true), modern: await look(true, true, "MODERN_1") };
      });
      const alpha = c => { const m = (c || "").match(/[\d.]+/g) || []; return m.length > 3 ? Number(m[3]) : 1; };
      ok(r.on && r.off && r.on.fx !== "none" && r.off.fx === "none", `Glass miniplayer does not turn the bar to glass: ${JSON.stringify(r)}`);
      ok(r.on && alpha(r.on.bg) <= .5, `the glass bar is near opaque, so it looks like the plain bar (Morphe: the navigation bar's Glass opacity, 0.2 by default): ${r.on && r.on.bg}`);
      ok(r.on && r.on.rad === "16px", `the glass bar's corners are not Morphe's 16 dp: ${r.on && r.on.rad}`);
      ok(r.noNav && r.noNav.fx === "none", `Glass miniplayer draws glass without the glass navigation bar, which Morphe needs: ${JSON.stringify(r.noNav)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "speed-swipe-shows-the-speed-as-morphe-writes-it-and-the-pill-holds-still",
    report: "Dec 2 (Max, round 14): \"Left/Right/Top swipe gesture\" the animation is broken for \"speed\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        setPref("morphe_swipe_left_zone", "SPEED"); renderAll(); setPicker(false); goToSetting("morphe_swipe_left_zone");
        await new Promise(r => setTimeout(r, 900)); stopScenario && stopScenario(); select("morphe_swipe_left_zone", "list");
        const seen = [];
        for (let i = 0; i < 40; i++) { await new Promise(r => setTimeout(r, 25)); const h = $("hud"), t = h && h.querySelector(".hv"); if (t && h.style.display !== "none") seen.push([t.textContent, Math.round(h.firstElementChild.getBoundingClientRect().width)]); }
        return seen;
      });
      const texts = [...new Set(r.map(x => x[0]))], widths = [...new Set(r.map(x => x[1]))];
      ok(texts.length > 3 && texts.every(t => /^\d\.\d\d$/.test(t)), `the speed is not written as Morphe writes it (two decimals, no x) or does not climb: ${texts.join(" ")}`);
      ok(widths.length === 1, `the speed pill changes width while the number climbs: ${widths.join(", ")}`);
      ok(texts.includes("8.00"), `a zone's speed swipe should climb to 8x (Max, round 16: like the volume and brightness bars): ${texts.join(" ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "fix-status-bar-story-follows-morphes-code",
    report: "Dec 2 (Max, round 14): \"Fix status bar covering the top bars\" verify morphe code for this one..",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_fix_status_bar_layout"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 900));
        const sides = [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const covered = sides.map(d => { const sb = d.querySelector(".sb7").getBoundingClientRect(), pg = d.querySelector(".pg7").getBoundingClientRect(); return Math.round((sb.bottom - pg.top) / (sb.height / 8)); });
        await new Promise(r => setTimeout(r, 1400));
        const gaps = sides.map(d => { const w = d.querySelector(".wp7 > div"); return Math.round(parseFloat(w.style.top)); });
        stopScenario(); return { covered, gaps };
      });
      ok(r.covered[0] >= 7 && r.covered[1] <= 0, `Off should draw the window behind the status bar (top bar under it), On right below it: ${JSON.stringify(r)}`);
      ok(r.gaps[0] === 16 && r.gaps[1] === 8, `the Off player should open below the status bar's inset given twice (16), On right under the status bar (8): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "tabletop-story-folds-the-phone-onto-the-table",
    report: "Dec 2 (Max, round 14): \"Status bar in tabletop mode\" animation is not very good for this one...",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_hide_status_bar_tabletop"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 3000));
        const out = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => { const up = d.querySelector(".hu7"), lo = d.querySelector(".lo7"); if (!up || !lo) return null;
          const a = up.getBoundingClientRect(), b = lo.getBoundingClientRect(), sb = d.querySelector(".sb7").getBoundingClientRect();
          return { framed: getComputedStyle(up).borderTopWidth !== "0px" && getComputedStyle(lo).borderBottomWidth !== "0px", wider: Math.round(b.width - a.width), flat: +(b.height / lo.offsetHeight / (a.height / up.offsetHeight)).toFixed(2), bar: sb.bottom - a.top > sb.height }; });
        stopScenario(); return out;
      });
      ok(r.every(x => x && x.framed), `the two halves of the foldable should each have their frame: ${JSON.stringify(r)}`);
      ok(r.every(x => x.wider > 0 && x.flat < .7), `the lower half should lie towards you (wider near edge, foreshortened): ${JSON.stringify(r)}`);
      ok(r[0].bar === false && r[1].bar === true, `Hide should take the status bar away in the tabletop layout, Show keep it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "text-dialog-opens-where-the-keyboard-leaves-it-in-one-motion",
    report: "Dec 2 (Max, round 14): \"Music app package name and every other text box: the keyboard opens as soon as the box pops up.\" that's nice, but I noticed there are two animation, the pop up follow by the keyboard adjustment. is it not possible to open it with the same keyboard timing dynamically?",
    async run() {
      const { p, ctx, errors } = await open("index.html", { touch: true, viewport: { width: 412, height: 915 } });
      const k = "morphe_custom_music_package_name", KB = 470;
      await p.evaluate(() => { try { localStorage.setItem("morphe-visual-editor-kb-h", "470"); } catch (e) { /* none */ } });
      await p.reload(); await sleep(1500);
      const pos = await p.evaluate(async k => { setPref("morphe_override_youtube_music_buttons", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900));
        const b = document.querySelector(`[data-txtbtn="${k}"]`).getBoundingClientRect(); window.__d = []; const t0 = performance.now();
        const loop = () => { window.__d.push([performance.now() - t0, document.getElementById("dlgBox").getBoundingClientRect().top]); if (performance.now() - t0 < 1500) requestAnimationFrame(loop); }; loop();
        return { x: b.x + b.width / 2, y: b.y + b.height / 2 }; }, k);
      await p.touchscreen.tap(pos.x, pos.y);
      await sleep(330); await p.setViewportSize({ width: 412, height: 915 - KB }); await sleep(1300); // the keyboard comes (the app shrinks the page)
      const r = await p.evaluate(() => { const d = window.__d.filter(x => x[0] > 300), first = d[0][1], low = Math.min(...d.map(x => x[1])); return { first: Math.round(first), highest: Math.round(low), up: Math.round(first - low), open: document.getElementById("dlg").classList.contains("open") }; });
      ok(r.open, "the text dialog did not open");
      ok(r.up < 30, `the dialog rode up a second time when the keyboard came (${r.up} px after its pop): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "colour-picker-never-squashes-and-may-rise-over-the-preview",
    report: "Dec 2 (Max, round 14): Here I have an example of the colour adjustment pop up box being cut off at the bottom. I think this is because it tries to fit itself inside the settings screen. But these popup boxes are allowed to overlap the live preview area",
    async run() {
      const bad = [];
      for (const h of [560, 640, 896]) {
        const { p, ctx, errors } = await open("index.html", { touch: true, viewport: { width: 412, height: h } });
        const k = "morphe_live_chat_translate_color";
        const pos = await p.evaluate(async k => { (PREF[k].parents || []).forEach(x => setPref(x.key, x.mode !== "not")); const m = /S\("(\w+)"\) === "(\w+)"/.exec(PREF[k].availability || ""); if (!parentsOk(k) && m) setPref(m[1], m[2]); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1000));
          const b = document.querySelector(`[data-row="${k}"] [data-color]`); if (!b) return null; const sc = $("scroller"), S = $("stick").getBoundingClientRect(); sc.scrollTop += b.getBoundingClientRect().top - (S.bottom + 60); await new Promise(r => setTimeout(r, 400));
          const r = b.getBoundingClientRect(); return { x: r.x + r.width / 2, y: r.y + r.height / 2 }; }, k);
        if (!pos) { bad.push(`${h}: no colour pill`); await ctx.close(); continue; }
        await p.touchscreen.tap(pos.x, pos.y); await sleep(700);
        const d = await p.evaluate(() => { const b = $("dlgBox"), B = b.getBoundingClientRect(), parts = [...b.querySelectorAll(".cpk > *"), b.querySelector(".acts")].filter(Boolean).map(e => e.getBoundingClientRect());
          let overlap = 0; for (let i = 1; i < parts.length; i++) overlap = Math.max(overlap, parts[i - 1].bottom - parts[i].top);
          if (!b.querySelector(".cpsv")) return { open: false, html: b.innerHTML.slice(0, 160) }; return { open: $("dlg").classList.contains("open"), overlap: Math.round(overlap), top: Math.round(B.top), bottom: Math.round(B.bottom), vh: innerHeight, scroll: b.scrollHeight - b.clientHeight, sv: Math.round(b.querySelector(".cpsv").getBoundingClientRect().height) }; });
        if (!d.open) bad.push(`${h}: the picker did not open ${JSON.stringify(d)} at ${JSON.stringify(pos)}: ${await p.evaluate(([x, y]) => { const e = document.elementFromPoint(x, y); return e ? e.outerHTML.slice(0, 140) : "nothing"; }, [pos.x, pos.y])}`);
        else if (d.overlap > 1 || d.scroll > 1 || d.top < 0 || d.bottom > d.vh || d.sv < 90) bad.push(`${h}: squashed or cut off ${JSON.stringify(d)}`);
        if (errors.length) bad.push(errors.join("; "));
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "unrecorded-series-progress-shows-no-seekbar",
    report: "Dec 2 (Max, round 14): \"Record followed-series progress\" the off should all have no seekbar, otherwise it's just showing that the progress was recorded anyway just with a delay when off. or read morphe's code.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_series_tracker_record_followed_progress"; setPref("morphe_series_tracker", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        const read = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => ({ bars: [...d.querySelectorAll(".sr7 .sp7")].map(e => Math.round(e.getBoundingClientRect().width)), subs: [...d.querySelectorAll(".sr7 .se7")].map(e => e.textContent) }));
        await new Promise(r => setTimeout(r, 300)); const a = read();
        await new Promise(r => setTimeout(r, 4200)); const b = read();
        stopScenario(); return { a, b, vals: duoValues(k).map(x => x[0]) };
      });
      const off = r.vals.findIndex(v => v === false), onI = 1 - off;
      ok(off >= 0, `no Off side: ${JSON.stringify(r.vals)}`);
      ok([r.a[off], r.b[off]].every(s => s.bars.every(w => w === 0) && s.subs.every(t => /Episode 1 · 0:00/.test(t))), `Off should record nothing: no bar and Episode 1 at 0:00 everywhere, before and after: ${JSON.stringify([r.a[off], r.b[off]])}`);
      ok(r.b[onI].bars[0] > 0 && /7:55/.test(r.b[onI].subs[0]), `On should keep the place the episode reached: ${JSON.stringify(r.b[onI])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
