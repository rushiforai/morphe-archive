#!/usr/bin/env node
// Regression checks: one per bug Max reported, so a fixed bug that comes back fails here before it
// reaches the phone (Max, Nov 24: "every reported bug gets a regression check"). The animation and
// layout rules live in tools/animcheck (probe.js); these are the behaviours a frame check can't see:
// scrolling, menus, gestures, dialogs, search. Each check names the report it guards.
//
//   node tools/regress/regress.js            all checks, web preview and App view build
//   node tools/regress/regress.js --only bar  checks whose name contains "bar"
//
// Exits 1 when a check fails. Adding a check: write it so it fails on the code that had the bug and
// passes on the fix (try both), give it the date and the words of the report.
"use strict";
const { python } = require("../python.js");
const { chromium } = require("playwright");
const { routeFonts } = require("../fonts.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process");

const VE = path.resolve(__dirname, "..", "..");
const ONLY = (() => { const i = process.argv.indexOf("--only"); return i > 0 ? process.argv[i + 1] : ""; })();
// --shard i/n: this process runs every n-th check from the i-th (1-based), so tools/run-parallel.js can
// spread the checks over several processes
const [SHARD, SHARDS] = (() => { const i = process.argv.indexOf("--shard"); return (i > 0 ? process.argv[i + 1] : "1/1").split("/").map(Number); })();

// ---- the site: web/ plus the App view build, as the preview is published --------------------------
function buildSite() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "regress-"));
  fs.cpSync(path.join(VE, "web"), dir, { recursive: true });
  const av = dir + ".av";
  cp.execFileSync(...python([path.join(VE, "app", "build_app_view.py"), av]), { stdio: "ignore" });
  fs.copyFileSync(path.join(av, "appview.html"), path.join(dir, "appview.html"));
  fs.cpSync(path.join(av, "app"), path.join(dir, "app"), { recursive: true });
  return dir;
}
const types = { ".html": "text/html", ".js": "text/javascript", ".json": "application/json", ".css": "text/css", ".png": "image/png", ".svg": "image/svg+xml" };
function serve(dir) {
  return new Promise(res => {
    const srv = http.createServer((q, r) => {
      const u = decodeURIComponent(q.url.split("?")[0]), f = path.join(dir, u === "/" ? "index.html" : u);
      fs.readFile(f, (e, d) => { if (e) { r.writeHead(404); r.end(); return; } r.writeHead(200, { "Content-Type": (types[path.extname(f)] || "application/octet-stream") + "; charset=utf-8" }); r.end(d); });
    });
    srv.listen(0, () => res(srv));
  });
}
let BASE = "", browser = null;
const sleep = ms => new Promise(r => setTimeout(r, ms));
async function open(page = "index.html", opts = {}) {
  // YouTube dark unless a check asks for light (Dec 1: the editor follows YouTube light or dark; "Device" follows the colour scheme)
  const ctx = await browser.newContext({ viewport: opts.viewport || { width: 412, height: 896 }, hasTouch: !!opts.touch, isMobile: !!opts.touch, colorScheme: opts.light ? "light" : "dark", deviceScaleFactor: opts.dpr || 1 });
  const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message));
  await routeFonts(p);
  await p.addInitScript(() => { try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ } });
  await p.goto(BASE + page); await sleep(page === "appview.html" ? 2500 : 1500);
  const f = page === "appview.html" ? p.frames().find(x => /app\/index/.test(x.url())) : p.mainFrame();
  return { ctx, p, f, errors };
}
const ok = (cond, msg) => { if (!cond) throw new Error(msg); };

// ---- the checks -------------------------------------------------------------------------------------
const CHECKS = [
  {
    name: "top-bar-returns-at-top",
    report: "Nov 24: after Show on Mute button the top bar stayed hidden at the top of the list",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_mute_video_button"); }); await sleep(900);
      await p.mouse.move(206, 600);
      for (let i = 0; i < 12; i++) { await p.mouse.wheel(0, 120); await sleep(40); }
      await p.evaluate(() => document.querySelector('[data-row="morphe_mute_video_button"]').scrollIntoView({ block: "center" })); await sleep(400);
      for (let i = 0; i < 3; i++) { await p.mouse.wheel(0, 60); await sleep(40); } await sleep(400);
      ok(await p.evaluate(() => $("app").classList.contains("barhidden")), "setup: the bar did not hide while scrolling down");
      const xy = await p.evaluate(() => { const r = document.querySelector('[data-row="morphe_mute_video_button"]'); const b = [...r.querySelectorAll("button, span, b")].find(x => x.textContent.trim() === "Show") || r.querySelector(".lt7"); const q = b.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; });
      await p.mouse.click(xy[0], xy[1]); await sleep(150);
      for (let i = 0; i < 30; i++) { await p.mouse.wheel(0, -400); await sleep(16); }
      await sleep(1500);
      const [hid, top] = await p.evaluate(() => [$("app").classList.contains("barhidden"), $("scroller").scrollTop]);
      ok(top < 8, `setup: the list did not reach its top (${top})`);
      ok(!hid, "the top bar is still hidden at the top of the list");
      await ctx.close();
    },
  },
  {
    name: "card-opens-without-old-screen",
    report: "Nov 24: Player, back, App flashed the Player preview's frame before App (every card)",
    async run() {
      const { f, ctx } = await open("appview.html", { viewport: { width: 900, height: 1000 } });
      const openCard = async t => {
        await f.evaluate(() => { window.__fr = []; const t0 = performance.now(); const step = () => { const st = $("stage"); window.__fr.push([document.documentElement.classList.contains("menupage"), st.dataset.sec || "", st.classList.contains("swap-out")]); if (performance.now() - t0 < 400) requestAnimationFrame(step); }; requestAnimationFrame(step); });
        await f.locator("#pickGrid .pick", { hasText: t }).first().click(); await sleep(600);
        return f.evaluate(() => window.__fr);
      };
      await openCard("Player");
      await f.evaluate(() => $("btnBack").click()); await sleep(500);
      const fr = await openCard("App");
      const shown = fr.filter(x => !x[0]);
      ok(shown.length, "setup: the App screen never showed");
      const first = shown[0][1], last = shown[shown.length - 1][1];
      ok(first === last && !shown.some(x => x[2]), `the previous screen showed first (${first}, sliding out) before ${last}`);
      await ctx.close();
    },
  },
  {
    name: "back-swipe-cancel-clean",
    report: "Nov 24: a back swipe started then cancelled flashed the screen, and a see-through menu faded over it",
    async run() {
      const { f, ctx } = await open("appview.html", { viewport: { width: 900, height: 1000 } });
      await f.locator("#pickGrid .pick", { hasText: "Player" }).first().click(); await sleep(800);
      const fr = await f.evaluate(async () => {
        morpheBackStart(0, 0);
        for (let x = 0; x <= 120; x += 10) { morpheBackProgress(x / 400, x); await new Promise(r => requestAnimationFrame(r)); }
        const out = [], t0 = performance.now(); morpheBackCancel();
        await new Promise(res => { const step = () => { const pk = $("picker"), cs = getComputedStyle(pk); out.push([+cs.zIndex, +cs.opacity, document.querySelector(".editor").getBoundingClientRect().left, document.documentElement.classList.contains("peekback")]); if (performance.now() - t0 < 900) requestAnimationFrame(step); else res(); }; requestAnimationFrame(step); });
        return out;
      });
      ok(!fr.some(x => x[2] < -.5), `the screen sprang past its place (${Math.min(...fr.map(x => x[2])).toFixed(1)}px), showing the menu at the other edge`);
      ok(!fr.some(x => !x[3] && x[1] > .01), "the menu was still visible over the screen after the swipe was cancelled");
      await ctx.close();
    },
  },
  {
    name: "popup-grows-from-button",
    report: "Nov 24: popups spawned from the top in the web view, then were too slow (350 ms open, 200 ms close)",
    async run() {
      const { p, ctx } = await open("index.html", { touch: true });
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_pref_import_export"); }); await sleep(1500);
      const b = await p.evaluate(() => { const r = document.querySelector("[data-act]").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      await p.touchscreen.tap(b[0], b[1]); await sleep(20);
      // where the popup is drawn at the start of its animation (paused at 0)
      const a = await p.evaluate(() => { const an = $("dlgBox").getAnimations()[0]; if (!an) return null; an.pause(); an.currentTime = 0; const r = $("dlgBox").getBoundingClientRect(), ms = an.effect.getTiming().duration; an.play(); return { ms, from: [r.x + r.width / 2, r.y + r.height / 2] }; });
      ok(a && a.from, "the popup did not animate from the tapped button");
      ok(Math.hypot(a.from[0] - b[0], a.from[1] - b[1]) < 30, `the popup starts ${Math.round(Math.hypot(a.from[0] - b[0], a.from[1] - b[1]))}px away from the tapped button`);
      ok(a.ms <= 360, `opening takes ${a.ms} ms (asked: 350)`);
      await sleep(500); await p.evaluate(() => closeDialog());
      const c = await p.evaluate(() => $("dlgBox").getAnimations().map(x => x.effect.getTiming().duration)[0]);
      ok(c && c <= 210, `closing takes ${c} ms (asked: 200)`);
      await ctx.close();
    },
  },
  {
    name: "app-view-action-pill",
    report: "Nov 24: Import / Export's Open pill was unstyled in the App view, and Open only said to update the patch",
    async run() {
      const { f, ctx } = await open("appview.html", { viewport: { width: 900, height: 1000 } });
      await f.locator("#pickGrid .pick", { hasText: "App" }).first().click(); await sleep(800);
      await f.evaluate(() => goToSetting("morphe_pref_import_export")); await sleep(1500);
      const s = await f.evaluate(() => { const b = document.querySelector("[data-act]"), c = getComputedStyle(b); return [c.display, c.borderRadius, c.height]; });
      ok(/flex/.test(s[0]) && parseFloat(s[1]) > 100 && parseFloat(s[2]) <= 40, `the Open pill is not styled (${s.join(", ")})`);
      await f.evaluate(() => document.querySelector("[data-act]").click()); await sleep(700);
      ok(await f.evaluate(() => $("dlg").classList.contains("open") && !!$("iexText")), "Open did not show the Import / Export dialog");
      await ctx.close();
    },
  },
  {
    name: "glide-end-no-pop",
    report: "Nov 24: at the end of a tab glide the tab's own fill popped in (grey, then white) and labels flashed (Dec 2: the glide in Glass is the liquid glass, .lqhold)",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { theme = "glass"; applyTheme(); setPicker(false); renderAll(); }); await sleep(800);
      // a phone's pace. The original slip (a finished animation's event ran before the frame's rAF, so the
      // tab's transitions came back too early) depended on frame timing and does not show in headless
      // frames: this guards the end state (nothing changes once the glide is over), not that exact race.
      const cdp = await ctx.newCDPSession(p); await cdp.send("Emulation.setCPUThrottlingRate", { rate: 6 });
      const r = await p.evaluate(async () => {
        const tabs = document.querySelectorAll("#tabs .tab7"); tabs[1].click();
        const box = $("tabs"), out = [];
        await new Promise(res => { const t0 = performance.now(); const step = () => { const s = box.querySelector('[aria-selected="true"]'); out.push([box.classList.contains("gliding") || box.classList.contains("lqhold"), getComputedStyle(s).backgroundColor, getComputedStyle(s.querySelector(".tx") || s).color]); if (performance.now() - t0 < 4000) requestAnimationFrame(step); else res(); }; requestAnimationFrame(step); });
        return out;
      });
      const after = r.slice(r.findIndex((x, i) => i && !x[0] && r[i - 1][0]));
      ok(after.length > 2, "setup: the glide never ended");
      const fin = r[r.length - 1];
      const bad = after.filter(x => x[1] !== fin[1] || x[2] !== fin[2]);
      ok(!bad.length, `after the glide the tab still changed for ${bad.length} frame(s) (${bad[0] && bad[0][1]} / ${bad[0] && bad[0][2]})`);
      await ctx.close();
    },
  },
  {
    name: "glass-rim-travels",
    report: "Nov 24: a glass toggle's travelling pill lost its reflective edge until the glide ended (Dec 2: the travelling glass is the liquid glass, its lit rim .lqrim)",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { theme = "glass"; applyTheme(); setPicker(false); renderAll(); }); await sleep(800);
      const r = await p.evaluate(async () => { document.querySelectorAll("#tabs .tab7")[1].click(); let lit = 0, seen = 0;
        for (let i = 0; i < 10; i++) { await new Promise(res => setTimeout(res, 40)); const rim = document.querySelector("#tabs > .lqbub > .lqrim"); if (!rim) continue; seen++; if (+getComputedStyle(rim).opacity > .3) lit++; }
        return { seen, lit }; });
      ok(r.seen >= 5, `no travelling glass on the tabs (${r.seen} samples)`);
      ok(r.lit >= 3, `the travelling glass had no lit rim (${r.lit} of ${r.seen} samples)`);
      await ctx.close();
    },
  },
  {
    name: "search-gesture-words",
    report: "Nov 24: 'Pull up to fullscreen' and 'Slide down to fullscreen' found nothing",
    async run() {
      const { p, ctx } = await open();
      for (const q of ["pull up to fullscreen", "slide down to fullscreen", "pinch to zoom"]) {
        // the editor's own search: the results it draws for these words
        const n = await p.evaluate(q => { query = q; renderSearch(); const l = $("list"), n = l.querySelectorAll("[data-res], [data-row], [data-open]").length; return l.querySelector(".shint") && !n ? 0 : n; }, q).catch(() => -1);
        ok(n > 0, `search for "${q}" finds nothing${n < 0 ? " (search helpers changed: update this check)" : ""}`);
      }
      await ctx.close();
    },
  },
  {
    name: "rubber-band-half",
    report: "Nov 24: reduce the bounce at the list ends by 50%",
    async run() {
      const { p, ctx } = await open("index.html", { touch: true });
      await p.evaluate(() => { setPicker(false); $("scroller").scrollTop = 0; }); await sleep(400);
      const cdp = await ctx.newCDPSession(p); let mx = 0;
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
      await tp("touchStart", 500);
      for (let y = 500; y <= 800; y += 15) { await tp("touchMove", y); await sleep(16); mx = Math.max(mx, await p.evaluate(() => parseFloat(($("content").style.translate || "0 0").split(" ")[1]) || 0)); }
      await tp("touchEnd", 800);
      ok(mx > 10, "setup: pulling past the top did not stretch the list");
      ok(mx < 80, `a 300px pull stretches ${mx.toFixed(0)}px (half of the earlier 136 is about 68)`);
      await ctx.close();
    },
  },
  {
    name: "menu-cards-compact",
    report: "Nov 24: with Group screens into tabs off, the menu cards took two or more lines with empty space",
    async run() {
      const { f, ctx } = await open("appview.html", { viewport: { width: 900, height: 1000 } });
      const r = await f.evaluate(() => { grouped = false; renderBar(); setPicker(true); paintPicker(); const cs = [...document.querySelectorAll("#pickGrid .pg.pvis .pick")]; return { h: Math.max(...cs.map(c => c.offsetHeight)), order: cs.map(c => c.dataset.sec), want: SECTIONS.map(x => x.id) }; }); /* every screen, Miscellaneous too, in one grid (Nov 30) */
      ok(r.h <= 86, `a screen card is ${r.h}px tall`); /* one line of title: 80 before the titles grew 20% (Nov 30) */
      ok(r.order.join() === r.want.join(), "the cards are not in Morphe's order");
      await ctx.close();
    },
  },
  {
    name: "comparison-layout-settles-first",
    report: "Nov 24 (second report): Play next in queue type opened with its labels beside the phones while it waited for a choice, and on top once one was picked; the waiting outline was a whole phone beside a half phone",
    async run() {
      const { p, ctx } = await open();
      // the Home tab: a tall preview, where the wrong shape shows (a short one can make labels beside right)
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(400);
      const keys = await p.evaluate(() => Object.keys(SCN).filter(k => PREF[k]));
      const bad = [];
      for (const k of keys) {
        await p.evaluate(k => { stopScenario(); pairMemo = null; playScenario(k); }, k); await sleep(260);
        const r = await p.evaluate(() => {
          const g = document.querySelector("#canvas .scbox .duo7.gen"); if (!g || !g.dataset.lay) return null;
          // the layout a pair with these contents gets (fitDev's rule), against the one it is drawn in
          g._measured = null; const m = measurePair(g), f = wh => wh ? fitScale(wh[0], wh[1], true) : 0;
          const S = { side: f(m.sideWH), row: f(m.rowWH), column: f(m.colWH), top: f(m.topWH) };
          let best = S.side >= Math.max(S.row, S.column) * 1.04 ? "side" : S.row >= S.column || scTurns ? "row" : "column";
          if (S.top >= S[best] * 1.06) best = "top";
          const a = g.querySelector(".ask7"), side = g.querySelector(".dl7 > .side");
          return { lay: g.dataset.lay, best, gain: S[best] / (S[g.dataset.lay] || 1), ask: a ? [a.offsetHeight, side.offsetHeight] : null };
        });
        if (!r) continue;
        if (r.lay !== r.best && r.gain > 1.07) bad.push(`${k}: drawn ${r.lay}, ${r.best} is ${((r.gain - 1) * 100).toFixed(0)}% larger`);
        if (r.ask && Math.abs(r.ask[0] - r.ask[1]) > 1) bad.push(`${k}: waiting outline ${r.ask[0]}px tall beside a ${r.ask[1]}px phone`);
      }
      await p.evaluate(() => stopScenario());
      ok(keys.length > 100, `setup: only ${keys.length} comparisons found`);
      ok(!bad.length, `${bad.length} comparison(s) start in the wrong shape:\n       ` + bad.slice(0, 12).join("\n       "));
      await ctx.close();
    },
  },
  {
    name: "scroll-less-sensitive",
    report: "Nov 24 evening: make the scrolling 20% less sensitive (a drag moves the list 80% of the finger's way, a fling goes on and stops, a drag taps nothing)",
    async run() {
      const { p, ctx } = await open("index.html", { touch: true });
      await p.evaluate(() => { setPicker(false); $("scroller").scrollTop = 600; window.__clicks = 0; document.addEventListener("click", () => window.__clicks++, true); }); await sleep(400);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
      const s0 = await p.evaluate(() => $("scroller").scrollTop);
      await tp("touchStart", 700);
      for (let y = 700; y >= 400; y -= 10) { await tp("touchMove", y); await sleep(16); }
      await sleep(120); // stand still: no fling
      await tp("touchEnd", 400); await sleep(300);
      const moved = await p.evaluate(() => $("scroller").scrollTop) - s0;
      ok(Math.abs(moved - 300 * .8 + 8 * .8) < 12, `a 300px drag moved the list ${moved.toFixed(0)}px (80% is about 234)`);
      ok(await p.evaluate(() => window.__clicks) === 0, "the drag tapped what was under the finger");
      // a quick flick goes on after the finger lifts, then stops
      const f0 = await p.evaluate(() => $("scroller").scrollTop);
      await tp("touchStart", 700);
      for (let y = 700; y >= 460; y -= 40) { await tp("touchMove", y); await sleep(8); }
      await tp("touchEnd", 460);
      const f1 = await p.evaluate(() => $("scroller").scrollTop); await sleep(1500);
      const f2 = await p.evaluate(() => $("scroller").scrollTop); await sleep(300);
      const f3 = await p.evaluate(() => $("scroller").scrollTop);
      ok(f2 - f1 > 100, `the fling carried the list only ${(f2 - f1).toFixed(0)}px after the finger lifted`);
      ok(Math.abs(f3 - f2) < 1, "the fling had not stopped after 1.5 s");
      await ctx.close();
    },
  },
  {
    name: "fling-never-jumps-to-the-top",
    report: "Nov 30 (Max, phone; found on the PC emulator): scrolling search results, toggles and other pages flashed: a fling's first frame came with a frame time just before the fling began, its position was not a number, and the list showed its top for one frame",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx } = await open(page, { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(() => { setPicker(false); $("scroller").scrollTop = 900;
          // frame times as the phone gives them: the start of the frame, before the touch that started the fling
          const raf = window.requestAnimationFrame.bind(window); window.requestAnimationFrame = cb => raf(t => cb(t - 30)); }); await sleep(400);
        const cdp = await ctx.newCDPSession(p);
        const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
        const runs = [];
        for (let k = 0; k < 3; k++) {
          await p.evaluate(() => { $("scroller").scrollTop = 300; }); await sleep(300);
          await p.evaluate(() => { const sc = $("scroller"); window.__min = Infinity; window.__on = true; const f = () => { if (!window.__on) return; window.__min = Math.min(window.__min, sc.scrollTop); requestAnimationFrame(f); }; f(); });
          const f0 = await p.evaluate(() => $("scroller").scrollTop);
          await tp("touchStart", 700); for (let y = 700; y >= 460; y -= 40) { await tp("touchMove", y); await sleep(8); } await tp("touchEnd", 460); await sleep(900);
          const r = await p.evaluate(() => { window.__on = false; return { min: window.__min, end: $("scroller").scrollTop }; });
          runs.push({ f0: Math.round(f0), min: Math.round(r.min), end: Math.round(r.end) });
        }
        ok(runs.every(r => r.end > r.f0 + 100), `${page}: setup: the flings did not carry the list: ${JSON.stringify(runs)}`);
        ok(runs.every(r => r.min >= r.f0 - 2), `${page}: a fling put the list at its top for a frame: ${JSON.stringify(runs)}`);
        await ctx.close();
      }
    },
  },
  {
    name: "search-results-show-titles-as-written",
    report: "Nov 30 (seen on the PC emulator): a search result's title showed \"Help &amp;amp; feedback\" instead of \"Help & feedback\" (marking the typed words went into the escaped text)",
    async run() {
      const { p, ctx } = await open();
      const bad = [];
      for (const q of ["hide m", "help amp", "p", "a", "hide & m"]) {
        await p.evaluate(q => { setSearch(true); const e = $("q"); e.value = q; e.dispatchEvent(new Event("input", { bubbles: true })); }, q); await sleep(500);
        bad.push(...await p.evaluate(q => [...document.querySelectorAll("#list .sres .ttl")].map(t => { const k = t.closest(".sres").dataset.res, want = shownTitle(k), got = t.textContent.trim();
          return got === want ? null : `"${q}": "${got}" (shown title "${want}")`; }).filter(Boolean), q));
      }
      ok(!bad.length, `${bad.length} result titles were not shown as written: ${bad.slice(0, 4).join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "ghost-leaves-no-line",
    report: "Nov 24: going from a hidden part's setting (Create new segment button, hidden) to another (Use compact Skip button), the part narrowed away and left a red dashed line before it went (every hidden part)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_sb_create_new_segment", other = "morphe_sb_compact_skip_button";
      await p.evaluate(k => { setPicker(false); goToSetting(k); }, k); await sleep(900);
      // hide it (whichever value does), then select it: it shows as a ghost
      const ok1 = await p.evaluate(async k => {
        const els = () => [...document.querySelectorAll(`#stage [data-k="${k}"]`)];
        for (const v of [false, true]) { setPref(k, v); commit(); await new Promise(r => setTimeout(r, 400)); if (els().some(e => e.classList.contains("off"))) break; }
        select(k, "list"); await new Promise(r => setTimeout(r, 600));
        return els().some(e => e.classList.contains("ghost"));
      }, k);
      ok(ok1, "setup: the hidden part did not show as a ghost");
      await p.evaluate(o => select(o, "list"), other);
      const seen = [];
      for (const t of [160, 260, 360]) {
        await sleep(t === 160 ? 160 : 100);
        seen.push(await p.evaluate(k => [...document.querySelectorAll(`#stage [data-k="${k}"].leaving`)].map(e => {
          const a = c => { const m = /rgba?\(([^)]+)\)/.exec(c); if (!m) return 0; const v = m[1].split(",").map(Number); return v.length > 3 ? v[3] : 1; };
          const cs = getComputedStyle(e), b = getComputedStyle(e, "::before");
          return Math.max(cs.outlineStyle !== "none" && parseFloat(cs.outlineWidth) ? a(cs.outlineColor) * parseFloat(cs.opacity) : 0, b.outlineStyle !== "none" && parseFloat(b.outlineWidth) ? a(b.outlineColor) * parseFloat(cs.opacity) : 0);
        }), k));
      }
      ok(seen.some(x => x.length), "setup: the part did not fold away");
      const worst = Math.max(0, ...seen.flat());
      ok(worst < .05, `the folding part's dashed ring is still drawn (strength ${worst.toFixed(2)})`);
      await ctx.close();
    },
  },
  {
    name: "app-menu-search-and-marks",
    report: "Nov 24: closing search opened from the menu went into the last card's screen; on first open a card was already marked as selected",
    async run() {
      const { f, ctx } = await open("appview.html", { viewport: { width: 900, height: 1000 } });
      ok(await f.evaluate(() => document.documentElement.classList.contains("menupage")), "setup: the app did not open on the menu");
      ok(await f.evaluate(() => !document.querySelector('#pickGrid [aria-current="true"]')), "a card is marked as selected on first open");
      await f.evaluate(() => $("btnSearch").click()); await sleep(400);
      await f.evaluate(() => $("qClose").click()); await sleep(400);
      ok(await f.evaluate(() => document.documentElement.classList.contains("menupage")), "closing search did not go back to the menu");
      // after a card was opened and left, that card is the marked one
      await f.evaluate(() => document.querySelector("#pickGrid [data-group], #pickGrid [data-sec]").click()); await sleep(500);
      await f.evaluate(() => $("btnBack").click()); await sleep(500);
      ok(await f.evaluate(() => !!document.querySelector('#pickGrid [aria-current="true"]')), "the card just used is not marked");
      await ctx.close();
    },
  },
  {
    name: "app-menu-fills-screen",
    report: "Nov 24: with screens grouped, the menu was a little longer than a 6.8 inch screen; it should fill any screen without scrolling; Reset order moved into the top bar",
    async run() {
      for (const [w, h] of [[360, 640], [384, 760], [412, 860], [412, 915], [480, 1000]]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: w, height: h } });
        await p.evaluate(() => { grouped = true; renderBar(); }); await sleep(300);
        const r = await p.evaluate(() => {
          const pk = $("picker"), last = [...$("pickGrid").children].pop(), cut = [...document.querySelectorAll("#pickGrid .gc-t, #pickGrid .gc-tabs span")].filter(e => e.scrollWidth > e.clientWidth + 1).length;
          const bar = document.querySelector(".appbar .barord");
          return { over: pk.scrollHeight - pk.clientHeight, gap: pk.getBoundingClientRect().bottom - last.getBoundingClientRect().bottom, hint: /Hold a screen to move it/.test($("pickGrid").textContent), bar: !!bar && bar.offsetWidth > 0, cut };
        });
        ok(r.over <= 1, `${w}x${h}: the menu scrolls by ${r.over}px`);
        ok(r.gap < 30, `${w}x${h}: ${Math.round(r.gap)}px left empty under the menu`);
        ok(!r.hint && r.bar, `${w}x${h}: Reset order is not in the top bar (or the hint line is back)`);
        await ctx.close();
      }
    },
  },
  {
    name: "web-menu-like-app",
    report: "Nov 24: Reset order and the menu fit had changed only in App view, not in the web view",
    async run() {
      for (const [w, h] of [[1280, 900], [412, 860]]) {
        const { p, ctx } = await open("index.html", { viewport: { width: w, height: h } });
        await p.evaluate(() => { grouped = true; renderBar(); setPicker(true); }); await sleep(600);
        const r = await p.evaluate(() => { const pk = $("picker"), b = $("barOrd"); return { over: pk.scrollHeight - pk.clientHeight, bar: !!b && b.offsetWidth > 0, row: !!document.querySelector("#pickGrid .ordrow"), marked: !!document.querySelector('#pickGrid [aria-current="true"]') }; });
        ok(r.over <= 1, `${w}x${h}: the web menu scrolls by ${r.over}px`);
        ok(r.bar && !r.row, `${w}x${h}: Reset order is not in the top bar of the web view`);
        ok(!r.marked, `${w}x${h}: a card is marked before any was opened`);
        await p.evaluate(() => $("btnSearch").click()); await sleep(300);
        await p.evaluate(() => $("qClose").click()); await sleep(300);
        ok(await p.evaluate(() => pickerOpen), `${w}x${h}: closing search did not go back to the menu`);
        await ctx.close();
      }
    },
  },
  {
    name: "ryd-off-shows-its-part",
    report: "Nov 24: Return YouTube Dislike off left a small green square instead of the red outline and the dislike count",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_ryd_enabled";
      const r = await p.evaluate(async k => { setPicker(false); quickSection("watch"); await new Promise(r => setTimeout(r, 500)); setPref(k, false); commit(); renderStage(); select(k, "list"); await new Promise(r => setTimeout(r, 900));
        const e = document.querySelector(`#stage [data-k="${k}"]`); if (!e) return null; const b = e.getBoundingClientRect(); return { ghost: e.classList.contains("ghost"), w: b.width, text: e.textContent.trim() }; }, k);
      ok(r, "the dislike count is not in the preview at all");
      ok(r.ghost && r.text && r.w > 12, `off, the dislike count is not drawn as a hidden part (ghost ${r.ghost}, "${r.text}", ${Math.round(r.w)}px wide)`);
      await ctx.close();
    },
  },
  {
    name: "preview-scrolls-to-where-a-setting-acts",
    report: "Nov 24: scrolled down on the video page, Video action bar layout (and its options) and Like and Subscribe glow didn't bring the preview to the action bar; Nov 25: it should go to the very top",
    async run() {
      const { p, ctx } = await open();
      for (const k of ["morphe_video_action_bar_layout", "morphe_disable_like_subscribe_glow"]) {
        const r = await p.evaluate(async k => {
          setPicker(false); quickSection("watch"); await new Promise(r => setTimeout(r, 500));
          const sc = document.querySelector("#stage .inner-scroll"); sc.scrollTop = sc.scrollHeight; await new Promise(r => setTimeout(r, 200));
          select(k, "list"); await new Promise(r => setTimeout(r, 1300));
          return sc.scrollTop;
        }, k);
        ok(r < 2, `${k}: the video page is ${Math.round(r)}px down instead of at its top (Nov 25: scroll to the very top)`);
      }
      await ctx.close();
    },
  },
  {
    name: "fitted-ghost-pulses-only-its-part",
    report: "Nov 24: 'Create a Short' button hidden and selected: the whole line glowed instead of the button (the outline was right)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_comments_create_a_short_button";
      const r = await p.evaluate(async k => { setPicker(false); quickSection("comments"); await new Promise(r => setTimeout(r, 500)); setPref(k, true); commit(); renderStage(); select(k, "list"); await new Promise(r => setTimeout(r, 1600));
        const e = document.querySelector(`#stage [data-k="${k}"]`); return { fit: e.classList.contains("fit"), ghost: e.classList.contains("ghost"), anim: getComputedStyle(e).animationName }; }, k);
      ok(r.ghost && r.fit, "setup: the hidden button is not a fitted ghost");
      ok(r.anim !== "ghostpulse", "the whole line pulses (the pulse belongs on the button's ring)");
      await ctx.close();
    },
  },
  {
    name: "story-lines-as-asked",
    report: "Nov 24: Search comments: no On sentence (Dec 2: Off has no sentence either, a red X instead); Minimal comments button and Sanitize highlighted search links: no white sentences",
    async run() {
      const { p, ctx } = await open();
      const lines = k => p.evaluate(async k => { setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, 1500));
        return [...document.querySelectorAll("#canvas .dl7")].map(c => [...c.querySelectorAll(".sf7")].map(e => e.offsetHeight ? e.textContent.trim() : "").join("")); }, k);
      const sc = await lines("morphe_comment_search");
      ok(sc.length === 2 && sc.every(x => !x), `Search comments lines: ${JSON.stringify(sc)}`);
      for (const k of ["morphe_hide_comments_preview_comment_cards", "morphe_sanitize_comments_highlighted_search_links"]) { const l = await lines(k); ok(l.length === 2 && l.every(x => !x), `${k} still has white lines: ${JSON.stringify(l)}`); }
      await ctx.close();
    },
  },
  {
    name: "flying-comment-settings-no-whole-flash",
    report: "Nov 24: every setting under Niconico comments flashed the whole preview; ten of them get their own animation instead",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_niconico_comments", true); commit(); quickSection("danmaku"); await new Promise(r => setTimeout(r, 600));
        const out = [];
        for (const x of ["max_refresh_rate", "font_size", "portrait_font_size", "opacity"]) {
          const k = "morphe_niconico_comments_" + x; select(k, "list"); await new Promise(r => setTimeout(r, 450));
          const s = $("stage").getBoundingClientRect();
          if ([...document.querySelectorAll("#stage .flash")].some(e => { const b = e.getBoundingClientRect(); return b.width * b.height > s.width * s.height * .6; }) || document.querySelector(".stagebox.changed")) out.push(x);
        }
        const own = ["ended_premieres", "hide_crowded", "live_premieres", "live_streams", "max_length", "pip", "portrait", "separate_portrait", "timed_comments", "timed_comments_with_replay"].filter(x => !SCN["morphe_niconico_comments_" + x]);
        return { out, own };
      });
      ok(!r.out.length, `the whole preview flashes for: ${r.out.join(", ")}`);
      ok(!r.own.length, `no animation of its own: ${r.own.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "portrait-settings-under-their-parent",
    report: "Nov 24: Display area / Comment font size / Travel duration in portrait appeared above Separate settings for portrait, which also had no lock pill",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_niconico_comments", true); setPref("morphe_niconico_comments_separate_portrait", false); commit(); quickSection("danmaku"); await new Promise(r => setTimeout(r, 700));
        const row = k => document.querySelector(`#list [data-row="morphe_niconico_comments_${k}"]`);
        const lock = !!row("separate_portrait")?.querySelector(".kidbtn.kidoff");
        toggle("morphe_niconico_comments_separate_portrait"); await new Promise(r => setTimeout(r, 900));
        const rows = [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetParent).map(e => e.dataset.row);
        const at = x => rows.indexOf("morphe_niconico_comments_" + x);
        return { lock, below: ["portrait_display_area", "portrait_font_size", "portrait_travel_duration"].every(x => at(x) > at("separate_portrait")) };
      });
      ok(r.lock, "Separate settings for portrait has no lock pill while its settings are hidden");
      ok(r.below, "the portrait settings are not below Separate settings for portrait");
      await ctx.close();
    },
  },
  {
    name: "disable-choice-last-and-grey",
    report: "Nov 24: SponsorBlock: Disable sat first in Hook / Greetings (last elsewhere) and showed dark green when chosen instead of grey",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("sponsorblock"); await new Promise(r => setTimeout(r, 600));
        const bad = [];
        document.querySelectorAll("#list .ctl").forEach(c => { const o = [...c.querySelectorAll(".opt")]; const i = o.findIndex(e => /^disable$/i.test(e.textContent.trim())); if (i >= 0 && i !== o.length - 1) bad.push(c.closest("[data-row]")?.dataset.row); });
        const k = Object.keys(PREF).find(k => /^morphe_sb_.*(hook|greeting|intro)/i.test(k) && entriesFor(k).some(e => /^disable$/i.test(e.label)));
        let grey = null;
        if (k) { const v = entriesFor(k).find(e => /^disable$/i.test(e.label)).value; setPref(k, v); commit(); renderList(); await new Promise(r => setTimeout(r, 300));
          const b = [...document.querySelectorAll(`#list [data-row="${k}"] .opt`)].find(e => /^disable$/i.test(e.textContent.trim()));
          grey = b && b.classList.contains("offw") && !/\(4[34], 9[02], 5[02]\)/.test(getComputedStyle(b).backgroundColor) ? true : getComputedStyle(b).backgroundColor; }
        return { bad, k, grey };
      });
      ok(!r.bad.length, `Disable is not the last choice in: ${r.bad.join(", ")}`);
      ok(r.k && r.grey === true, `a chosen Disable is not grey (${r.k}: ${r.grey})`);
      await ctx.close();
    },
  },
  {
    name: "ryd-and-alert-settings-do-something",
    report: "Nov 25: Estimated likes, Feed thumbnail like position / count / percentage and Connection error alerts did nothing",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_ryd_enabled", true); setPref("morphe_sb_enabled", true); commit();
        const bad = [];
        for (const k of ["morphe_ryd_estimated_like", "morphe_ryd_feed_counts_position", "morphe_ryd_feed_like_count", "morphe_ryd_feed_like_ratio", "morphe_ryd_toast_on_connection_error", "morphe_sb_toast_on_connection_error"]) {
          quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400));
          if (k === "morphe_ryd_feed_counts_position") { const b = state[k]; setPref(k, "MIDDLE_RIGHT"); afterChange(k, b); } else select(k, "list");
          await new Promise(r => setTimeout(r, 1800));
          const devs = [...document.querySelectorAll("#canvas.show .dev")];
          if (devs.length !== 2 || devs[0].innerHTML === devs[1].innerHTML) bad.push(k);
          select("morphe_ryd_enabled", "list"); await new Promise(r => setTimeout(r, 300));
        }
        return bad;
      });
      ok(!r.length, `no difference drawn for: ${r.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "slider-comparison-follows-slider",
    report: "Nov 25: adjusting the Quick actions top margin slider did not change its animation live; its white and blue lines go",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_quick_actions_top_margin";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, 1200));
        const sl = document.querySelector(`#list input[type="range"][data-set="${k}"]`); if (!sl) return { err: "no slider" };
        for (const v of [6, 10, 14]) { sl.value = v; sl.dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => setTimeout(r, 120)); }
        await new Promise(r => setTimeout(r, 200));
        const labels = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim());
        const lines = [...document.querySelectorAll("#canvas .sf7, #canvas .sit")].filter(e => e.offsetHeight && e.textContent.trim()).map(e => e.textContent.trim());
        return { labels, lines };
      });
      ok(!r.err, r.err);
      ok(r.labels.includes("14 dp"), `the comparison still shows ${JSON.stringify(r.labels)} after the slider moved to 14`);
      ok(!r.lines.length, `white or blue lines remain: ${JSON.stringify(r.lines)}`);
      await ctx.close();
    },
  },
  {
    name: "comments-stories-as-asked",
    report: "Nov 25: Search comments should find 2 comments and be 10% faster; Comments carousel filter: no blue line, and show it takes carousel pages out",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_hide_comments_carousel", true); commit();
        const go = async (k, ms) => { quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, ms)); };
        await go("morphe_comment_search", 3300);
        const found = document.querySelectorAll("#canvas .dev")[1]?.querySelectorAll(".cl7 .cm7").length;
        const hold = SCN_HOLD.morphe_comment_search;
        await go("morphe_hide_comments_carousel", 400);
        const sit = document.querySelector("#canvas .sit")?.textContent.trim() || "";
        await new Promise(r => setTimeout(r, 1500));
        const moved = [...document.querySelectorAll("#canvas .crt7")].map(t => t.style.transform);
        return { found, hold, sit, moved };
      });
      ok(r.found === 2, `Search comments finds ${r.found} comments, not 2`);
      ok(r.hold <= 3100, `Search comments still runs ${r.hold} ms (was 3400, 10% faster is 3060)`);
      ok(!r.sit, `Comments carousel filter still has the blue line "${r.sit}"`);
      ok(r.moved.length === 2 && r.moved.every(t => /translateX\(-\d/.test(t)), `the carousel never swipes to another page: ${JSON.stringify(r.moved)}`);
      await ctx.close();
    },
  },
  {
    name: "flying-comment-stories-as-asked",
    report: "Nov 25: flying comment stories keep their blue lines, ignore the Display area slider, the portrait sliders do nothing, Separate settings for portrait turns too slowly",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_niconico_comments", true); setPref("morphe_niconico_comments_display_area", 40); commit(); quickSection("danmaku"); await new Promise(r => setTimeout(r, 600));
        const blue = [], area = [], low = [];
        for (const x of ["live_streams", "live_premieres", "ended_premieres", "hide_crowded", "max_length", "pip", "portrait", "separate_portrait", "timed_comments_with_replay"]) {
          const k = "morphe_niconico_comments_" + x; select(k, "list"); await new Promise(r => setTimeout(r, 1200));
          if (document.querySelector("#canvas .sit")?.textContent.trim()) blue.push(x);
          const a = document.querySelector("#canvas .dev .na7"), h = a && a.parentElement.clientHeight ? a.clientHeight / a.parentElement.clientHeight : 1;
          if (Math.abs(h - .4) > .05) area.push(`${x} ${Math.round(h * 100)}%`);
          if (/live|premieres/.test(x)) { const d = document.querySelectorAll("#canvas .dev")[0], t = d.querySelector(".toastin, .toast7"); if (t) { const b = t.getBoundingClientRect(), q = d.getBoundingClientRect(); if ((b.top + b.height / 2 - q.top) / q.height < .65) low.push(x); } }
        }
        const portrait = ["portrait_font_size", "portrait_travel_duration", "portrait_display_area"].filter(x => !SCN["morphe_niconico_comments_" + x]);
        select("morphe_niconico_comments_separate_portrait", "list"); let turnMs = 0;
        for (let i = 0; i < 40 && !turnMs; i++) { await new Promise(r => setTimeout(r, 60)); for (const d of document.querySelectorAll("#canvas .dev")) for (const a of d.getAnimations()) if (a.id === "turn") turnMs = a.effect.getTiming().duration; }
        return { blue, area, low, portrait, turnMs };
      });
      ok(!r.blue.length, `blue lines remain on: ${r.blue.join(", ")}`);
      ok(!r.area.length, `comments ignore Display area 40%: ${r.area.join(", ")}`);
      ok(!r.low.length, `the message sits too high on: ${r.low.join(", ")}`);
      ok(!r.portrait.length, `no animation for: ${r.portrait.join(", ")}`);
      ok(r.turnMs && r.turnMs <= 400, `Separate settings for portrait turns in ${r.turnMs} ms (500 before, 20% faster is 400)`);
      await ctx.close();
    },
  },
  {
    name: "ryd-stories-no-lines-no-stray-flash",
    report: "Nov 25: Estimated likes and the feed like stories had white and blue sentences; selecting Feed thumbnail like count / percentage / position flashed the dislike count in the preview",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_ryd_enabled", true); commit();
        const lines = [], flash = [];
        for (const k of ["morphe_ryd_estimated_like", "morphe_ryd_feed_like_count", "morphe_ryd_feed_like_ratio", "morphe_ryd_feed_counts_position"]) {
          quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400)); select(k, "list"); await new Promise(r => setTimeout(r, 250));
          if (k !== "morphe_ryd_estimated_like" && document.querySelector('#stage .flash[data-k="morphe_ryd_enabled"], #stage [data-k="morphe_ryd_enabled"] .flash')) flash.push(k);
          await new Promise(r => setTimeout(r, 1600));
          const t = [...document.querySelectorAll("#canvas .sit, #canvas .sf7")].filter(e => e.offsetHeight && e.textContent.trim()).map(e => e.textContent.trim());
          if (t.length) lines.push(`${k}: ${t.join(" / ")}`);
        }
        return { lines, flash };
      });
      ok(!r.lines.length, `stories still have sentences: ${r.lines.join("; ")}`);
      ok(!r.flash.length, `selecting these flashes the dislike count: ${r.flash.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "margin-slider-glides-from-example",
    report: "Nov 25: dragging Quick actions top margin from 0 cut from the 24 dp example to the new value (the animation clipped at the start)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_quick_actions_top_margin";
      await p.evaluate(async k => { setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, 2000)); }, k);
      const gap = () => p.evaluate(() => document.querySelectorAll("#canvas .gap7")[1]?.getBoundingClientRect().height ?? -1);
      const g0 = await gap();
      await p.evaluate(k => { const t = document.querySelector(`#list input[type=range][data-set="${k}"]`); t.value = 4; t.dispatchEvent(new Event("input", { bubbles: true })); }, k);
      // sampled through the glide (a busy machine may show its first frame late): some frame lies between
      const seen = []; for (let i = 0; i < 12; i++) { await p.waitForTimeout(25); seen.push(await gap()); }
      await p.waitForTimeout(300); const end = await gap(), mid = seen.find(v => v > end + 1 && v < g0 - 1);
      ok(g0 > end + 3, `the example side doesn't start wider than 4 dp (${g0} vs ${end})`);
      ok(mid !== undefined, `the first slider step cuts instead of gliding: ${g0} → ${seen.map(v => v.toFixed(1)).join(" ")} → ${end}`);
      await ctx.close();
    },
  },
  {
    name: "button-families-in-two-columns",
    report: "Nov 25: Fullscreen's Action bar sub-settings: titled Action bar buttons, the word button dropped from each, title and toggle two to a line",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("fullscreen"); await new Promise(r => setTimeout(r, 900));
        const par = document.querySelector('#list [data-row="morphe_hide_quick_actions"] .ttl')?.textContent.trim();
        const kin = document.querySelector('#list [data-kids-of="morphe_hide_quick_actions"] .kin');
        const rows = kin ? [...kin.querySelectorAll(":scope > .row:not(.hide)")] : [];
        const titles = rows.map(x => x.querySelector(".ttl").textContent.trim());
        const tops = rows.slice(0, 2).map(x => Math.round(x.getBoundingClientRect().top)), lefts = rows.slice(0, 2).map(x => Math.round(x.getBoundingClientRect().left));
        return { par, duo: !!kin?.classList.contains("duo2"), titles, tops, lefts };
      });
      ok(/^Action bar buttons/.test(r.par || ""), `the parent reads "${r.par}"`);
      ok(r.duo && r.tops[0] === r.tops[1] && r.lefts[1] > r.lefts[0], `sub-settings aren't two to a line: ${JSON.stringify(r)}`);
      ok(r.titles.length > 4 && r.titles.every(t => !/button/i.test(t)) && r.titles.includes("Live chat"), `titles: ${r.titles.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "carousel-filter-names-as-toggles",
    report: "Nov 25: Comments carousel filter asked to type names; every name Morphe lists is a toggle now, the value stays Morphe's newline list",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_comments_carousel_filter_strings";
      await p.evaluate(async k => { setPicker(false); setPref("morphe_hide_comments_carousel", true); setPref(k, "my own"); commit(); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 900)); }, k);
      const names = await p.evaluate(k => [...document.querySelectorAll(`#list [data-lst="${k}"] [data-lch]`)].map(x => x.dataset.lch), k);
      const typing = await p.evaluate(k => !!document.querySelector(`#list [data-lin="${k}"]`), k);
      ok(!typing, "the card still has a field to type into");
      ok(["Ask", "Community", "Hype", "Listen", "my own"].every(n => names.includes(n)), `toggles: ${names.join(", ")}`);
      if (names.includes("Hype")) { await p.locator(`#list [data-lst="${k}"] [data-lch="Hype"]`).click(); await p.waitForTimeout(400); }
      const v = await p.evaluate(k => V(k), k);
      ok(v === "Hype\nmy own", `after Hide on Hype the value is ${JSON.stringify(v)}`);
      await ctx.close();
    },
  },
  {
    name: "area-boxes-group-by-location",
    report: "Nov 25: Player → Controls had 19 button cards; split by area (Top, Middle, Bottom) with the plain switches boxed two to a line, cards with sub-settings after their area's box, the same for Shorts, Comments, Player menu, Description, Channel, Seekbar",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false);
        const bad = [], out = {};
        // every key in the tables is one of Morphe's (a typo or a renamed key would silently drop out)
        for (const [tab, spec] of Object.entries(AREAS)) for (const [, ks] of spec) ks.forEach(x => { if (!PREF["morphe_" + x]) bad.push(`${tab}: morphe_${x} is not in Morphe's settings`); });
        for (const tab of Object.keys(AREAS)) {
          quickSection(tab); renderList(); await new Promise(r => setTimeout(r, 500));
          const m = MEMBERS[tab], want = [...m.live, ...m.misc].filter(k => !PARENT_OF[k]);
          const seen = [...document.querySelectorAll("#list .row[data-row]")].filter(r => !r.closest(".kids")).map(r => r.dataset.row);
          want.forEach(k => { const n = seen.filter(x => x === k).length; if (n !== 1) bad.push(`${tab}: ${k} is listed ${n} times`); });
          const boxes = [...document.querySelectorAll("#list .shared[data-area]")];
          boxes.forEach(b => {
            const spec = AREAS[tab].find(([n]) => n === b.dataset.area);
            [...b.querySelectorAll(":scope > .kin > .row")].forEach(r => {
              const k = r.dataset.row;
              if (!spec || !spec[1].includes(k.replace(/^morphe_/, ""))) bad.push(`${tab}: ${k} is in ${b.dataset.area} but not in its table`);
              if (PREF[k].type !== "boolean" || KIDS[k]) bad.push(`${tab}: ${k} (not a plain switch) is in a box`);
              const sum = r.querySelector(".sum"); if (sum && sum.offsetHeight) bad.push(`${tab}: ${k} shows its description in a box`);
              if (/\bbutton$/i.test(r.querySelector(".ttl").textContent.trim())) bad.push(`${tab}: ${k} still says button`);
            });
          });
          out[tab] = boxes.map(b => b.dataset.area);
        }
        // Player: the three areas in order, a card with sub-settings right after its area's box
        quickSection("player"); renderList(); await new Promise(r => setTimeout(r, 500));
        const seq = [...document.querySelectorAll("#list .shared[data-area], #list .unit")].map(e => e.dataset.area || e.querySelector(".row").dataset.row);
        return { bad, out, seq, cast: document.querySelector('#list [data-area="Top area"] [data-row="morphe_hide_cast_button"] .ttl')?.textContent.trim() };
      });
      ok(!r.bad.length, r.bad.slice(0, 8).join("; "));
      ok(JSON.stringify(r.out.player) === '["Top area","Middle area","Bottom area"]', `Player boxes: ${r.out.player}`);
      ok(r.cast === "Cast", `Cast button reads "${r.cast}" in the Top area box`);
      const at = x => r.seq.indexOf(x);
      // (Nov 25, 12:49: Player controls background comes after the three area boxes)
      ok(at("Middle area") < at("Bottom area") && at("Bottom area") < at("morphe_copy_video_link_button") && at("Bottom area") < at("morphe_hide_player_control_buttons_background"), `order: ${r.seq.join(", ")}`);
      ok(r.out.shorts.includes("Right side") && r.out.comments.includes("Comment box") && r.out.seekbar.includes("Haptics"), JSON.stringify(r.out));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "area-box-rows-still-work",
    report: "Nov 25: the area boxes must not break what a card does: its toggle, the preview tap that selects it, the hidden part's collapse, Morphe's value",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(async () => { setPicker(false); quickSection("player"); renderList(); await new Promise(r => setTimeout(r, 600)); });
      // the Hide half of Cast's toggle, in the Top area box
      await p.locator('#list [data-area="Top area"] [data-row="morphe_hide_cast_button"] .lt7 > span').first().click(); await p.waitForTimeout(500);
      const v1 = await p.evaluate(() => ({ v: V("morphe_hide_cast_button"), shown: shown("morphe_hide_cast_button") }));
      ok(v1.v === true && v1.shown === false, `Hide on Cast in its box: ${JSON.stringify(v1)}`);
      // tapping Captions in the preview selects its row inside the box
      await p.evaluate(() => { const e = document.querySelector('#stage [data-k="morphe_hide_captions_button"]'); e.scrollIntoView({ block: "center" }); });
      await p.locator('#stage [data-k="morphe_hide_captions_button"]').first().click(); await p.waitForTimeout(700);
      const sel = await p.evaluate(() => ({ selected, rowSel: !!document.querySelector('#list [data-area="Top area"] [data-row="morphe_hide_captions_button"].sel') }));
      ok(sel.selected === "morphe_hide_captions_button" && sel.rowSel, `preview tap: ${JSON.stringify(sel)}`);
      // the switches design: the box's switch flips Morphe's boolean
      await p.evaluate(async () => { design = "toggles"; renderBar(); renderList(); await new Promise(r => setTimeout(r, 400)); });
      await p.locator('#list [data-area="Bottom area"] [data-sw="morphe_mute_video_button"]').click(); await p.waitForTimeout(500);
      const v2 = await p.evaluate(() => V("morphe_mute_video_button"));
      ok(v2 === true, `Mute's switch in the Bottom area box: ${v2}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "long-toggle-titles-fade-and-slide",
    report: "Nov 25: Comments carousel filter cut \"Community\" beside its toggle; a title that doesn't fit fades out with an ellipsis, and pressing its toggle slides it right to left",
    async run() {
      const { p, ctx } = await open("index.html", { viewport: { width: 290, height: 740 }, touch: true });
      const k = "morphe_hide_comments_carousel_filter_strings";
      // (packCols, Nov 30, now gives Community its room: columns kept equal here so the name is still too long)
      // (and the names held to a width Community doesn't fit in any font: with Roboto it fit at every width the
      // screen was narrowed to, as the list goes to one column)
      await p.addStyleTag({ content: `#list [data-lst="${k}"] .lchn { max-width: 48px; }` });
      await p.evaluate(async k => { packCols = () => {}; setPicker(false); setPref("morphe_hide_comments_carousel", true); commit(); quickSection(sectionOf(k)); renderList(); await new Promise(r => setTimeout(r, 900)); document.querySelector(`#list [data-lst="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300)); }, k);
      const name = `#list [data-lst="${k}"] .lchc:has([data-lch="Community"]) .lchn`;
      // (a narrower screen until the name is too long: Community fit at 290 px in a narrower fallback font, on a PC without Roboto)
      let st = null, w = 290;
      for (; w >= 210; w -= 20) {
        if (w < 290) { await p.setViewportSize({ width: w, height: 740 }); await p.evaluate(async k => { renderList(); await new Promise(r => setTimeout(r, 500)); document.querySelector(`#list [data-lst="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300)); }, k); }
        st = await p.evaluate(sel => { const e = document.querySelector(sel); return e && { ovf: e.classList.contains("ovf"), over: e.scrollWidth - e.clientWidth }; }, name);
        if (st && st.over > 1) break;
      }
      ok(st && st.over > 1 && st.ovf, `Community at ${w} px: ${JSON.stringify(st)}`);
      await p.evaluate(sel => { window.__slid = []; const o = Element.prototype.animate; Element.prototype.animate = function (k, t) { if (Array.isArray(k) && k.some(f => "textIndent" in f)) window.__slid.push(this.textContent); return o.call(this, k, t); }; }, name);
      await p.locator(`#list [data-lst="${k}"] .lchc:has([data-lch="Community"]) [data-lch]`).tap(); await p.waitForTimeout(600); // a real touch, scrolled into view
      const slid = await p.evaluate(() => window.__slid);
      ok(slid.includes("Community"), `pressing its toggle doesn't slide the title (slid: ${slid.join(", ")})`);
      await ctx.close();
    },
  },
  {
    name: "estimated-likes-label-has-room",
    report: "Nov 25: Estimated likes: \"Hidden by owner\" was clipped",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_ryd_enabled", true); commit(); quickSection(sectionOf("morphe_ryd_estimated_like")); await new Promise(r => setTimeout(r, 500));
        select("morphe_ryd_estimated_like", "list"); await new Promise(r => setTimeout(r, 1500));
        return [...document.querySelectorAll("#canvas .lkc7")].map(l => l.closest('div[style*="background:#272727"]')).map(pl => {
          let c = pl.parentElement; while (c && getComputedStyle(c).overflow === "visible") c = c.parentElement;
          const a = pl.getBoundingClientRect(), z = c.getBoundingClientRect(), l = pl.querySelector(".lkc7"), sp = l.parentElement.parentElement.getBoundingClientRect(), lr = l.getBoundingClientRect();
          return { text: l.textContent, room: z.right - a.right, gap: sp.right - lr.right, shrinks: [...pl.children].some(x => getComputedStyle(x).flexShrink !== "0") };
        });
      });
      ok(r.length === 2, `like pills: ${JSON.stringify(r)}`);
      // nothing in the pill may shrink (a squeezed label ran into the divider), and the pill fits with room to spare
      r.forEach(x => ok(x.room >= 8 && x.gap >= 3 && !x.shrinks, `"${x.text}" has no room: ${JSON.stringify(x)}`));
      await ctx.close();
    },
  },
  {
    name: "feed-like-position-flashes-only-the-badge",
    report: "Nov 25: changing Feed thumbnail like position flashed the duration, the title and the views badge",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_ryd_feed_counts_position";
      const r = await p.evaluate(async k => {
        setPicker(false); setPref("morphe_ryd_enabled", true); commit(); quickSection(sectionOf(k)); renderList(); await new Promise(r => setTimeout(r, 500));
        select(k, "list"); await new Promise(r => setTimeout(r, 1800));
        const before = V(k); setPref(k, "MIDDLE_RIGHT"); commit(); playScenario(k, before); await new Promise(r => setTimeout(r, 900));
        const hit = new Set();
        for (const a of document.getAnimations()) { const t = a.effect?.target; if (!t || !t.closest || !t.closest("#canvas")) continue; if (a.effect.getKeyframes().some(f => "boxShadow" in f && "scale" in f)) hit.add(t); }
        return [...hit].filter(t => !t.closest(".fb7")).map(t => (t.textContent || t.className.baseVal || t.tagName).trim().slice(0, 20));
      }, k);
      ok(!r.length, `unrelated parts flash: ${r.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "every-popup-grows-from-its-button",
    report: "Nov 25: the Reset dialog's popup grows out of its button; the screen menu and the preview's tray of buttons that are off did not",
    async run() {
      const { p, ctx } = await open();
      const centre = sel => p.evaluate(sel => { const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(); return { x: r.left + r.width / 2, y: r.top + r.height / 2, w: r.width }; }, sel);
      const pill = await centre("#secPill");
      // the first frame, measured in the same task as the tap (a busy machine let the spring run on before a later read)
      const tapNow = (btn, sel) => p.evaluate(([btn, sel]) => { const b = document.querySelector(btn); b.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); b.click(); const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(); return { x: r.left + r.width / 2, y: r.top + r.height / 2, w: r.width }; }, [btn, sel]);
      const m0 = await tapNow("#secPill", "#picker"); await p.waitForTimeout(500); const m1 = await centre("#picker");
      ok(m0 && Math.hypot(m0.x - pill.x, m0.y - pill.y) < 60 && m0.w < m1.w * .5, `the screen menu doesn't start at its button: ${JSON.stringify({ pill, m0, m1 })}`);
      await p.evaluate(() => setPicker(false)); await p.waitForTimeout(400);
      await p.evaluate(async () => { quickSection("player"); await new Promise(r => setTimeout(r, 600)); });
      const tp = await centre("#stage [data-tray]");
      const t0 = await tapNow("#stage [data-tray]", "#stage .tray"); await p.waitForTimeout(500); const t1 = await centre("#stage .tray");
      ok(t0 && Math.hypot(t0.x - tp.x, t0.y - tp.y) < 60 && t0.w < t1.w * .6, `the tray doesn't start at its pill: ${JSON.stringify({ tp, t0, t1 })}`);
      await p.click("#stage [data-tray]"); await p.waitForTimeout(80);
      const c0 = await centre("#stage .tray");
      ok(c0 && c0.w < t1.w, `the tray doesn't shrink back into its pill: ${JSON.stringify(c0)}`);
      await ctx.close();
    },
  },
  {
    name: "tab-fill-passes-over-pressed-tab",
    report: "Nov 25 (phone): the tapped tab's grey was drawn over the moving white fill until it landed",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(async () => { setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 700)); });
      const tab = '#tabs .tab7[data-tab="flyout"]';
      await p.evaluate(sel => document.querySelector(sel).scrollIntoView({ inline: "center" }), tab); await p.waitForTimeout(400);
      const b = await p.locator(tab).boundingBox();
      await p.mouse.move(b.x + b.width / 2, b.y + b.height / 2); await p.mouse.down(); await p.waitForTimeout(250); await p.mouse.up();
      await p.waitForTimeout(40);
      // a phone keeps the press (:active scale, glass brightness) on the tab for a moment after the tap, while
      // the fill already moves; here the press is put back by hand, as the phone has it
      const r = await p.evaluate(sel => { const t = document.querySelector(sel); t.style.transform = "scale(.96)"; t.style.filter = "brightness(1.18)"; const cs = getComputedStyle(t); return { gliding: t.parentElement.classList.contains("gliding"), transform: cs.transform, filter: cs.filter }; }, tab);
      ok(r.gliding, `no glide ran: ${JSON.stringify(r)}`);
      ok(r.transform === "none" && (r.filter === "none" || !r.filter), `the tapped tab paints over the fill: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "flash-glow-never-clipped",
    report: "Nov 25: hiding and showing a Navigation bar button began with a green glow cut off at its top and bottom",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(async () => { setPicker(false); quickSection("nav"); await new Promise(r => setTimeout(r, 700)); });
      for (const k of ["morphe_hide_home_button", "morphe_hide_subscriptions_button"]) {
        await p.locator(`#list [data-row="${k}"]`).first().scrollIntoViewIfNeeded(); await p.waitForTimeout(300);
        // switch the setting and read the first frames of the flash: every flashing part's glow (2 px around it)
        // must fit in the boxes that clip it, or be drawn on the ring layer instead
        await p.evaluate(() => {
          window.__glow = [];
          const tick = n => {
            const layer = $("ringLayer");
            for (const e of document.querySelectorAll("#stage .c.flash:not(.flat)")) {
              const q = e.getBoundingClientRect(); if (q.width < 2 || q.height < 2) continue;
              let t = -1e9, b = 1e9, l = -1e9, rr = 1e9;
              for (let a = e; a && a !== $("stage").parentElement; a = a.parentElement) { const cs = getComputedStyle(a); if (cs.overflowX !== "visible" || cs.overflowY !== "visible") { const c = a.getBoundingClientRect(); t = Math.max(t, c.top); b = Math.min(b, c.bottom); l = Math.max(l, c.left); rr = Math.min(rr, c.right); } }
              const cut = q.top - 2 < t - .5 || q.bottom + 2 > b + .5 || q.left - 2 < l - .5 || q.right + 2 > rr + .5;
              const own = getComputedStyle(e, "::after").display !== "none";
              __glow.push({ n, k: e.dataset.k, cut, own, layer: !!layer.querySelector("i.flash") });
            }
            if (n < 30) requestAnimationFrame(() => tick(n + 1));
          };
          requestAnimationFrame(() => tick(0));
        });
        await p.locator(`#list [data-row="${k}"] .lt7, #list [data-row="${k}"] .sw`).first().click();
        await p.waitForTimeout(700);
        const seen = await p.evaluate(() => __glow);
        const r = seen.filter(g => g.cut && (g.own || !g.layer)).map(g => `frame ${g.n} ${g.k}: ${g.own ? "own glow cut off" : "no glow on the ring layer"}`);
        ok(seen.length, `${k}: no flash seen`);
        ok(!r.length, `${k}: ${r.join("; ")}`);
        await p.waitForTimeout(700);
      }
      await ctx.close();
    },
  },
  {
    name: "caret-hidden-under-preview",
    report: "Nov 25: with the cursor in a text field, scrolling it up under the preview drew the blinking cursor over the preview",
    async run() {
      const { p, ctx } = await open();
      // (a text setting opens a dialog since Dec 1: a list's Add field is the text field in the list, Channel speed whitelist)
      await p.evaluate(async () => { setPicker(false); goToSetting("morphe_playback_speed_channel_whitelist"); await new Promise(r => setTimeout(r, 1200)); });
      // a text field in the list: focus it in view, then scroll it up under the pinned preview
      const r = await p.evaluate(async () => {
        const f = [...document.querySelectorAll("#list input[type=text], #list input:not([type]), #list input[type=number], #list textarea")].find(x => x.offsetParent && !x.closest(".typing7"));
        if (!f) return { none: true };
        // (pressed on: since Dec 1 only a press on the box gives it the keyboard, and its card then rides under the top bar)
        const sc = $("scroller"); f.scrollIntoView({ block: "end" }); await new Promise(r => setTimeout(r, 200)); f.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); f.focus({ preventScroll: true });
        await new Promise(r => setTimeout(r, 100));
        const shown = getComputedStyle(f).caretColor;
        const st = $("stick").getBoundingClientRect(), fr = f.getBoundingClientRect();
        sc.scrollTop += fr.top - st.bottom + 30; // the field's top now under the preview
        sc.dispatchEvent(new Event("scroll")); await new Promise(r => setTimeout(r, 100));
        const under = f.getBoundingClientRect().top < $("stick").getBoundingClientRect().bottom;
        // (a card being typed in is lifted above the preview since Dec 1, so its caret is drawn on the card, over the preview)
        const lifted = !!f.closest(".typing7") && +getComputedStyle(f.closest(".typing7")).zIndex > +getComputedStyle($("stick")).zIndex;
        return { shown, under: under && !lifted, hidden: getComputedStyle(f).caretColor, lifted };
      });
      ok(!r.none, "no text field on the Channel speed whitelist screen");
      // either the field stays clear of the preview (a text box's card is lifted over it while typing) or its caret hides
      ok(r.shown !== "rgba(0, 0, 0, 0)" && (!r.under || r.hidden === "rgba(0, 0, 0, 0)"), `the caret stays drawn under the preview: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "buttons-without-labels-in-preview",
    report: "Nov 25: Navigation buttons without labels did nothing in the preview, with or without the Glass navigation bar",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(async () => { setPicker(false); quickSection("nav"); await new Promise(r => setTimeout(r, 700)); });
      const tap = async k => { const t = p.locator(`#list [data-row="${k}"] .lt7, #list [data-row="${k}"] .sw`).first(); await t.scrollIntoViewIfNeeded(); await t.click(); await p.waitForTimeout(700); };
      const labels = () => p.evaluate(() => [...document.querySelectorAll('#stage .navbar [data-k="morphe_hide_navigation_button_labels"]')].filter(e => e.offsetHeight).length);
      const K = "morphe_disable_icon_only_navigation_buttons", G = "morphe_navigation_bar_glass";
      const steps = [];
      steps.push(["start", await labels()]);
      await tap(K); steps.push(["icon only", await labels()]);
      await tap(G); steps.push(["icon only, glass", await labels()]);
      await tap(K); steps.push(["labels, glass", await labels()]);
      await tap(K); steps.push(["icon only, glass again", await labels()]);
      await tap(G); steps.push(["icon only, glass off", await labels()]);
      await tap(K); steps.push(["labels, glass off", await labels()]);
      const want = [true, false, false, true, false, false, true];
      ok(steps.every(([, n], i) => (n > 0) === want[i]), `labels drawn: ${JSON.stringify(steps)}`);
      await ctx.close();
    },
  },
  {
    name: "tour-steps-one-by-one",
    report: "Nov 25: the animation tour reset to random numbers and didn't cycle through the animations in order",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); document.getElementById("devTourBtn").click(); });
      const seen = [];
      for (let n = 0; n < 24; n++) {
        await p.click("#devTour .dt-go[data-d=\"1\"]"); await p.waitForTimeout(n % 3 ? 150 : 900); // quick taps and settled ones
        seen.push(await p.evaluate(() => document.querySelector("#devTour .dt-n").textContent.split(" / ")[0] | 0));
      }
      ok(seen.every((x, i) => x === i + 1), `tour numbers: ${seen.join(",")}`);
      await ctx.close();
    },
  },
  {
    name: "value-wheel-turns-and-types",
    report: "Nov 25: number settings (Glass navigation bar size) get a turning wheel; a tap on its middle opens a field on top of the keyboard and the top bar hides so the preview stays in view",
    async run() {
      const { p, ctx } = await open();
      const K = "morphe_navigation_bar_glass_height";
      await p.evaluate(async () => { setPicker(false); quickSection("nav"); setPref("morphe_navigation_bar_glass", true); renderAll(); await new Promise(r => setTimeout(r, 700)); });
      const w = p.locator(`#list .wheel[data-wheel="${K}"]`); ok(await w.count(), "no wheel for Glass navigation bar size");
      // in the free part of the screen, below the pinned preview
      await p.evaluate(k => { const el = document.querySelector(`#list .wheel[data-wheel="${k}"]`), sc = $("scroller"); sc.scrollTop += el.getBoundingClientRect().bottom - innerHeight + 120; }, K); await p.waitForTimeout(400);
      const bb = await w.boundingBox(), y = bb.y + bb.height / 2, v0 = await p.evaluate(k => state[k], K);
      // an upward drag (the mouse here; a finger on the phone) turns it to larger values (Nov 25 14:35: upright)
      const x = bb.x + bb.width / 2; let yy = bb.y + bb.height * .8; await p.mouse.move(x, yy); await p.mouse.down();
      for (let i = 0; i < 6; i++) { yy -= 6; await p.mouse.move(x, yy); await p.waitForTimeout(16); }
      await p.mouse.up(); await p.waitForTimeout(1200);
      const v1 = await p.evaluate(k => state[k], K);
      ok(v1 > v0, `dragging the wheel up didn't raise the value: ${v0} -> ${v1}`);
      const bb2 = await w.boundingBox(); // (the top bar may have moved the list meanwhile)
      await p.mouse.click(bb2.x + bb2.width / 2, bb2.y + bb2.height / 2); await p.waitForTimeout(600);
      const r = await p.evaluate(() => ({ pill: !!document.querySelector(".vpill"), focus: document.activeElement.className, bar: $("app").classList.contains("barhidden") }));
      ok(r.pill && r.focus === "vpin" && r.bar, `tapping the middle value: ${JSON.stringify(r)}`);
      await p.keyboard.press("Control+A"); await p.keyboard.type("120"); await p.waitForTimeout(150);
      const live = await p.evaluate(k => state[k], K);
      await p.keyboard.press("Enter"); await p.waitForTimeout(500);
      const end = await p.evaluate(k => ({ v: state[k], pill: !!document.querySelector(".vpill"), pos: document.querySelector(`.wheel[data-wheel="${k}"]`).dataset.pos }), K);
      ok(live === 120 && end.v === 120 && !end.pill, `typing 120: live ${live}, after Enter ${JSON.stringify(end)}`);
      await ctx.close();
    },
  },
  {
    name: "value-wheel-upright-beside-the-title",
    report: "Nov 25 (14:35): the value wheel made every number setting's card taller; it should stand upright at the right side, almost the card's height, and turn slower for a smaller range (0-50 half as fast as 0-100)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("nav"); setPref("morphe_navigation_bar_glass", true); renderAll(); await new Promise(r => setTimeout(r, 700));
        const out = [];
        for (const w of document.querySelectorAll("#list .wheel")) {
          const row = w.closest(".row"), ttl = row.querySelector(".ttl"), ctl = w.closest(".ctl");
          // the card without the wheel, its words kept at the width they have beside the wheel: a long title (or one
          // with a New tag) wraps beside a wheel as beside a switch, which is not the wheel making the card taller
          const col = ttl.parentElement, cw = col.style.width;
          const h = row.offsetHeight; col.style.width = col.getBoundingClientRect().width + "px"; ctl.style.display = "none"; const bare = row.offsetHeight; ctl.style.display = ""; col.style.width = cw;
          const wb = w.getBoundingClientRect(), tb = ttl.getBoundingClientRect();
          out.push({ k: w.dataset.wheel, beside: wb.left >= tb.right - 1 && wb.top < tb.bottom, taller: h - bare, fill: +(wb.height / h).toFixed(2), upright: wb.height > wb.width });
        }
        return { out, ratio: wheelPx({ n: 50 }) / wheelPx({ n: 100 }) };
      });
      ok(r.out.length >= 2, `no wheels in Navigation: ${JSON.stringify(r)}`);
      for (const w of r.out) ok(w.beside && w.upright && w.taller <= 1 && w.fill >= .7, `${w.k}: ${JSON.stringify(w)}`);
      ok(Math.abs(r.ratio - 2) < .01, `a 0-50 wheel isn't half as fast as a 0-100 one (${r.ratio})`);
      await ctx.close();
    },
  },
  {
    name: "disable-new-design-pill-fits",
    report: "Nov 25 (14:35): the 'Disable new design' pill in the main menu had empty space at its right side; it should be a slightly faded red",
    async run() {
      for (const th of ["yt", "glass"]) {
        const { p, ctx } = await open("app/index.html");
        const r = await p.evaluate(async th => {
          theme = th; applyTheme(); setPicker(true); await new Promise(r => setTimeout(r, 500));
          const b = document.querySelector("[data-editor-off]"), bb = b.getBoundingClientRect(), cs = getComputedStyle(b);
          const words = [...b.querySelectorAll(".ofl")].map(s => { const rg = document.createRange(); rg.selectNodeContents(s); return rg.getBoundingClientRect().right; });
          const m = /rgba?\(([\d.]+), ([\d.]+), ([\d.]+)/.exec(cs.color);
          return { gap: Math.round(bb.right - Math.max(...words) - parseFloat(cs.paddingRight) - parseFloat(cs.borderRightWidth)), rgb: m ? m.slice(1).map(Number) : null };
        }, th);
        ok(r.gap <= 2, `${th}: ${r.gap}px of empty space at the pill's right`);
        ok(r.rgb && r.rgb[0] > r.rgb[1] + 40 && r.rgb[0] > r.rgb[2] + 40, `${th}: the pill isn't red: ${r.rgb}`);
        await ctx.close();
      }
    },
  },
  {
    name: "menu-settings-design-rows-nov30",
    report: "Nov 30 (10:26): Disable new design to the top bar as one line 'Disable redesign'; Group screens into tabs without its description and with the Off/On toggle; UI design and Settings design alike and together; the Settings design sample opens with the change, growing from the toggle, not after a delay; Miscellaneous not set apart under 'No preview · standard settings'; card titles 20% larger",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {};
          setPicker(true); await W(700);
          const off = document.querySelector("#barOff"), bk = $("btnBack");
          const shown = [...document.querySelector(".appbar").children].filter(x => x.offsetWidth);
          out.offNext = shown[shown.indexOf(bk) + 1] === off;
          out.offText = off ? off.textContent.trim() : "";
          out.offLines = off ? (() => { const rg = document.createRange(); rg.selectNodeContents(off.querySelector(".ofl")); return rg.getClientRects().length; })() : 0;
          out.offInMenu = !!document.querySelector("#pickGrid [data-editor-off]");
          const bar = document.querySelector(".appbar").getBoundingClientRect();
          out.barFits = shown.every(x => { const q = x.getBoundingClientRect(); return q.right <= bar.right + 1 && q.left >= bar.left - 1; });
          out.rows = [...document.querySelectorAll("#pickGrid .themerow .tt")].map(t => t.firstChild.textContent.trim());
          const tog = document.querySelector("#pickGrid [data-group-toggle]");
          out.togDesc = !!tog.querySelector("small"); out.togLt7 = !!tog.querySelector(".lt7") && !tog.querySelector(".sw");
          const ui = document.querySelector("#pickGrid [data-ui]").closest(".themerow"), de = document.querySelector("#pickGrid [data-design]").closest(".themerow");
          out.sameLook = ui.className === de.className && ui.nextElementSibling === de;
          const tx = parseFloat(getComputedStyle($("app")).getPropertyValue("--tx")) || 1;
          out.gct = parseFloat(getComputedStyle(document.querySelector("#pickGrid .gc-t")).fontSize) / tx;
          // the sample: open in the same click, growing out of the picked option
          const cur = design, pick = LIST_DESIGNS.map(d => d[0]).find(d => d !== cur);
          const b = document.querySelector(`#pickGrid [data-design="${pick}"]`), br = b.getBoundingClientRect();
          b.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, clientX: br.x + 5, clientY: br.y + 5 })); b.click();
          out.dlgNow = $("dlg").classList.contains("open");
          await W(40); const q = $("dlgBox").getBoundingClientRect();
          out.fromBtn = Math.abs((q.top + q.bottom) / 2 - (br.top + br.bottom) / 2) < 140;
          await W(900); closeDialog && closeDialog(); await W(500);
          // ungrouped: every screen in one grid, no "No preview" heading
          if (tog.getAttribute("aria-checked") === "true") document.querySelector("#pickGrid [data-group-toggle]").click(); await W(700);
          out.plain = !!document.querySelector("#pickGrid .plaincard") || /No preview/.test($("pickGrid").textContent);
          out.misc = [...document.querySelectorAll("#pickGrid .pg.pvis > .pick .pt")].some(t => /Miscellaneous/.test(t.textContent));
          out.pt = parseFloat(getComputedStyle(document.querySelector("#pickGrid .pick .pt")).fontSize) / tx;
          out.ptWant = document.documentElement.classList.contains("inapp") ? 17.4 : 16.8;
          return out;
        });
        ok(r.offNext && r.offText === "Disable" && r.offLines === 1 && !r.offInMenu, `${page}: Disable isn't one line right of the back arrow (${JSON.stringify([r.offNext, r.offText, r.offLines, r.offInMenu])})`);
        ok(r.barFits, `${page}: the menu's top bar runs past the phone`);
        ok(JSON.stringify(r.rows) === JSON.stringify(["UI design", "Settings design", "Group screens into tabs"]), `${page}: rows ${r.rows}`);
        ok(!r.togDesc && r.togLt7, `${page}: Group screens into tabs has a description or not the Off/On toggle`);
        ok(r.sameLook, `${page}: UI design and Settings design aren't alike and together`);
        ok(Math.abs(r.gct - 18) < .2, `${page}: group card title ${r.gct}px, not 18px`);
        ok(r.dlgNow && r.fromBtn, `${page}: the Settings design sample didn't open at once from the toggle (${r.dlgNow}, ${r.fromBtn})`);
        ok(!r.plain && r.misc, `${page}: Miscellaneous set apart under a "No preview" heading`);
        ok(Math.abs(r.pt - r.ptWant) < .2, `${page}: screen card title ${r.pt}px, not ${r.ptWant}px`);
        await ctx.close();
      }
    },
  },
  {
    name: "menu-fits-and-orders-nov30-1216",
    report: "Nov 30 (12:16): 'Seekbar & Gestures' cut in the grouped menu (now Seekbar&Gestures, tab lines the largest size that fits); the menu must fit one page with no scrolling on common phone sizes; Settings design toggle not the size of UI design; Group screens into tabs toggle 1.5x longer; ungrouped menu not in Morphe's order (Miscellaneous first); Miscellaneous split over two lines in App view; the top bar's screen icon sat in a round pill that looked pressable",
    async run() {
      // common phone screens (CSS px): small, 6.1-6.7 inch, large
      for (const [w, h] of [[360, 640], [360, 740], [393, 852], [412, 896], [412, 915], [430, 932], [480, 1040]]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: w, height: h } });
        await p.evaluate(() => { grouped = true; renderBar(); }); await sleep(500);
        const r = await p.evaluate(() => {
          const pk = $("picker"), pr = pk.getBoundingClientRect();
          const els = [...document.querySelectorAll("#pickGrid .gc-t, #pickGrid .gc-tabs span, #pickGrid .themerow .tt, #pickGrid .seg3 button")].filter(e => e.offsetWidth);
          return { over: pk.scrollHeight - pk.clientHeight, cut: els.filter(e => e.scrollWidth > e.clientWidth + 1).map(e => e.textContent.trim()),
            below: els.filter(e => e.getBoundingClientRect().bottom > pr.bottom + 1).map(e => e.textContent.trim()),
            seek: [...document.querySelectorAll("#pickGrid .gc-tabs span")].some(e => e.textContent.trim() === "Seekbar&Gestures") };
        });
        ok(r.over <= 1, `${w}x${h}: the menu scrolls by ${r.over}px`);
        ok(!r.cut.length && !r.below.length, `${w}x${h}: cut or below the screen: ${r.cut.concat(r.below)}`);
        ok(r.seek, `${w}x${h}: no Seekbar&Gestures tab line`);
        await ctx.close();
      }
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {};
          setPicker(true); await W(700);
          const seg = [...document.querySelectorAll("#pickGrid .themerow.uirow .seg3")].map(e => [e.offsetWidth, e.offsetHeight]);
          out.seg = seg; out.segSame = seg.length === 2 && Math.abs(seg[0][0] - seg[1][0]) <= 1 && Math.abs(seg[0][1] - seg[1][1]) <= 1;
          const lt = document.querySelector("#pickGrid [data-group-toggle] .lt7"); out.lt7 = lt ? lt.offsetWidth : 0;
          const tog = document.querySelector("#pickGrid [data-group-toggle]");
          if (tog.getAttribute("aria-checked") === "true") tog.click(); await W(700);
          out.order = [...document.querySelectorAll("#pickGrid .pg.pvis > .pick")].map(b => b.dataset.sec);
          // no word broken over two lines (two words on two lines are fine)
          out.split = [];
          document.querySelectorAll("#pickGrid .pick .pt, #pickGrid .themerow .tt").forEach(t => {
            const tn = [...t.childNodes].find(n => n.nodeType === 3); if (!tn) return;
            const re = /\S+/g; let m; while ((m = re.exec(tn.data))) { const rg = document.createRange(); rg.setStart(tn, m.index); rg.setEnd(tn, m.index + m[0].length); const tops = new Set([...rg.getClientRects()].map(q => Math.round(q.top))); if (tops.size > 1) out.split.push(m[0]); }
          });
          setPicker(false); await W(900);
          const sp = $("secPill"), cs = getComputedStyle(sp);
          out.pill = [cs.backgroundColor, cs.boxShadow, sp.offsetWidth > 0];
          out.inapp = document.documentElement.classList.contains("inapp");
          return out;
        });
        ok(r.segSame, `${page}: UI design and Settings design toggles differ in size ${JSON.stringify(r.seg)}`);
        ok(r.lt7 >= 100, `${page}: Group screens into tabs toggle ${r.lt7}px, not about 1.5x its old 72px`);
        const want = ["ads", "dearrow", "feed", "channel", "explore", "look", "nav", "snackbar", "misc", "endscreen", "behaviour", "watch", "ambient", "captions", "comments", "flyout", "miniplayer", "danmaku", "player", "description", "seekbar", "shorts", "sponsorblock", "fullscreen", "playback"];
        const got = r.order.filter(x => want.includes(x)), exp = want.filter(x => r.order.includes(x));
        ok(got.length > 15 && JSON.stringify(got) === JSON.stringify(exp), `${page}: ungrouped menu not in Morphe's order: ${r.order}`);
        ok(!r.split.length, `${page}: words split over two lines: ${r.split}`);
        if (r.inapp) ok(r.pill[2] && /rgba\(0, 0, 0, 0\)|transparent/.test(r.pill[0]) && r.pill[1] === "none", `${page}: the screen icon still sits in a pill (${r.pill})`);
        await ctx.close();
      }
    },
  },
  {
    name: "lists-and-menu-nov30-1259",
    report: "Nov 30 (12:59): Volume steps read only 'Default' (Morphe shows the phone's levels, 'Default (160)'); Seekbar&Gestures broken in the web menu with grouping off (its mark on a line of its own, the card overrun); glass tabs and option pills use version 1 Deeper; Custom filter's add field jumped sideways when an entry was added; Comments carousel filter's Reset not centred under its toggle; Community cut in the two-column toggles although the left column had room",
    async run() {
      // Volume steps, both views, with Morphe's own catalogue label
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
          setPref("morphe_swipe_left_zone", "VOLUME"); renderList(); goToSetting("morphe_swipe_volume_steps"); await W(1500);
          out.vol = [...document.querySelectorAll('#list [data-row="morphe_swipe_volume_steps"] .opt')].filter(e => e.offsetWidth).map(e => e.textContent.trim());
          out.lens = [!!(liquidKind(document.querySelector("#tabs")) || {}).inset, !!document.getElementById("pillLens")];
          // Comments carousel filter: Reset centred under the toggle
          setPref("morphe_hide_comments_carousel", true); renderList(); goToSetting("morphe_hide_comments_carousel"); await W(1500);
          const sr = [...document.querySelectorAll(".sreset")].find(t => t.offsetWidth);
          if (sr) { const a = sr.querySelector(".resetbtn").getBoundingClientRect(), g = sr.parentElement.querySelector(".lt7, .sw").getBoundingClientRect(); out.rc = Math.abs((a.left + a.right) / 2 - (g.left + g.right) / 2); }
          // Custom filter: the add field keeps its place across, only moves down
          setPref("morphe_custom_filter", true); listSet("morphe_custom_filter_strings", ["video_action_bar", "shorts_shelf"]); renderList(); goToSetting("morphe_custom_filter_strings"); await W(1500);
          const f0 = document.querySelector('[data-lst="morphe_custom_filter_strings"] .ladd').getBoundingClientRect();
          listAdd("morphe_custom_filter_strings", "comments_entry_point"); await W(1200);
          const f1 = document.querySelector('[data-lst="morphe_custom_filter_strings"] .ladd').getBoundingClientRect();
          out.field = [Math.round(f0.left), Math.round(f1.left), f1.top >= f0.top];
          // the menu with screens not grouped: no card overrun, a title's last word keeps its mark
          grouped = false; renderBar(); setPicker(true); await W(1000);
          out.over = [...document.querySelectorAll("#pickGrid .pick:not(.gcard)")].filter(c => c.offsetWidth && c.scrollWidth > c.clientWidth + 1).map(c => c.textContent.slice(0, 20));
          out.split = [...document.querySelectorAll("#pickGrid .pick .pt .wmark")].filter(w => w.getClientRects().length > 1).map(w => w.textContent);
          out.marks = document.querySelectorAll("#pickGrid .pick .pt .wmark").length;
          return out;
        });
        ok(r.vol[0] === "Default (160)", `${page}: Volume steps first option reads ${JSON.stringify(r.vol[0])}, not "Default (160)"`);
        ok(r.lens[0] && !r.lens[1], `${page}: tabs don't bend from their words' ends, the liquid glass only (${JSON.stringify(r.lens)})`);
        ok(r.rc !== undefined && r.rc < 1.5, `${page}: Reset is ${r.rc}px off its toggle's centre`);
        ok(Math.abs(r.field[0] - r.field[1]) < 1.5 && r.field[2], `${page}: Custom filter's add field moved sideways ${JSON.stringify(r.field)}`);
        ok(!r.over.length, `${page}: menu cards overrun: ${r.over}`);
        ok(!r.split.length, `${page}: a mark broke from its word: ${r.split}`);
        await ctx.close();
      }
      // two-column toggles: a short left column gives the right one room (narrow phone)
      const { p, ctx } = await open("app/index.html", { viewport: { width: 360, height: 900 } });
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)); setPicker(false); await W(300);
        setPref("morphe_hide_comments_carousel", true); renderList(); goToSetting("morphe_hide_comments_carousel"); await W(1800);
        const g = document.querySelector(".ctl.lch2"); g.scrollIntoView({ block: "center" }); await W(300);
        return [...g.querySelectorAll(".lchn")].filter(n => n.scrollWidth > n.clientWidth + 1).map(n => n.textContent);
      });
      ok(!r.length, `360 px: Comments carousel filter names cut: ${r}`);
      await ctx.close();
    },
  },
  {
    name: "list-cards-nov30-1112",
    report: "Nov 30 (11:12): Comments carousel filter kept a description line about typing that no longer applies; Downloads sat apart from the Library / You bottom menu filter's toggles; Volume steps read 'Device default (160)' with narrow number pills",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
        out.sum = summaryFor("morphe_hide_comments_carousel");
        setPref("morphe_hide_account_menu", true); renderList(); goToSetting("morphe_hide_account_menu_filter_strings"); await W(1500);
        const box = document.querySelector('[data-lst="morphe_hide_account_menu_filter_strings"]');
        out.cells = box ? [...box.querySelectorAll(".lchc .lchn")].map(e => e.textContent) : [];
        out.dlRow = !!document.querySelector('#list [data-row="morphe_hide_account_menu_downloads"]');
        // Morphe 2.5.0-dev.8 took Downloads out from under the menu switch: drawn among the list's toggles only while it shares its parents
        out.shared = (PREF.morphe_hide_account_menu_filter_strings.parents || []).every(p => (PREF.morphe_hide_account_menu_downloads.parents || []).some(q => q.key === p.key));
        const b = box && box.querySelector('[data-sw="morphe_hide_account_menu_downloads"]'); const was = V("morphe_hide_account_menu_downloads");
        if (b) { b.click(); await W(600); } out.dlFlip = V("morphe_hide_account_menu_downloads") !== was; out.sel = selected;
        PREF.morphe_swipe_volume_steps.entries[0].label = "Device default (160)";
        setPref("morphe_swipe_left_zone", "VOLUME"); setPref("morphe_swipe_right_zone", "VOLUME"); renderList(); goToSetting("morphe_swipe_volume_steps"); await W(1500);
        const o = [...document.querySelectorAll('#list [data-row="morphe_swipe_volume_steps"] .opt')].filter(e => e.offsetWidth);
        out.vol = o.map(e => [e.textContent.trim(), e.offsetWidth]);
        return out;
      });
      ok(!/Enter a keyword/.test(r.sum) && /Hiding all items/.test(r.sum) && !/^\s*\u2022/.test(r.sum), `Comments carousel filter description: ${JSON.stringify(r.sum)}`);
      if (r.shared) {
        ok(r.cells[1] === "Downloads" && !r.dlRow, `Downloads is not among the menu filter's toggles in its place: ${r.cells.slice(0, 3)} (own row: ${r.dlRow})`);
        ok(r.dlFlip && r.sel === "morphe_hide_account_menu_filter_strings", `the Downloads toggle didn't switch Hide Downloads from the filter's card (${r.dlFlip}, ${r.sel})`);
      } else ok(!r.cells.includes("Downloads") && r.dlRow, `Downloads no longer hangs under the menu switch, so it needs its own row and no toggle in the filter: ${r.cells.slice(0, 3)} (own row: ${r.dlRow})`);
      const nums = r.vol.slice(1).map(x => x[1]);
      ok(r.vol[0] && r.vol[0][0] === "Default (160)", `Volume steps' first pill reads ${r.vol[0] && r.vol[0][0]}`);
      ok(nums.length === 6 && Math.max(...nums) - Math.min(...nums) <= 1 && r.vol[0][1] < nums[0] * 3, `Volume steps' number pills aren't given the room: ${JSON.stringify(r.vol)}`);
      await ctx.close();
    },
  },
  {
    name: "ambient-light-blur-and-dim-duration-nov30",
    report: "Nov 30 (11:12): Light blur in Ambient mode didn't follow Morphe's light (the whole picture blurred top to bottom); Dim duration set off no scroll when the wheel turned, and its loop carried on through a change",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
        setPref("morphe_enhanced_ambient_mode", true);
        const near = b => { setPref("morphe_enhanced_ambient_mode_blur", b); quickSection("ambient"); renderStage(); const e = document.querySelector("#stage .amb-near"), f = document.querySelector("#stage .amb-soft"); return e && f ? [parseFloat(/blur\(([\d.]+)px/.exec(e.style.filter)[1]), parseFloat(/blur\(([\d.]+)px/.exec(f.style.filter)[1])] : null; };
        out.b0 = near(0); out.b100 = near(100);
        renderList(); goToSetting("morphe_enhanced_ambient_mode_dim_duration"); await W(1500);
        const row = document.querySelector('[data-row="morphe_enhanced_ambient_mode_dim_duration"]'); row.click(); await W(2500);
        const y = () => { const c = document.querySelector("#canvas .acn7"); return c ? new DOMMatrix(getComputedStyle(c).transform).f : null; };
        const wh = row.querySelector(".wheel"), w = wheelOf(wh), cur = (V("morphe_enhanced_ambient_mode_dim_duration") - w.min) / w.step;
        wheelSet(wh, cur + 3, false); await W(80); out.y0 = y(); await W(1500); out.y1 = y(); wheelSet(wh, cur + 3, true);
        return out;
      });
      ok(r.b0 && Math.abs(r.b0[0] - 360 / 32) < .2 && Math.abs(r.b0[1] - 36) < .2, `Light blur 0: next to the film W/32, far W/10 (${r.b0})`);
      ok(r.b100 && Math.abs(r.b100[0] - 360 / 32 * 4) < .2, `Light blur 100: next to the film four times W/32 (${r.b100})`);
      ok(r.y0 !== null && Math.abs(r.y0) < 1 && r.y1 < -40, `a turn of the Dim duration wheel doesn't start one scroll (page at ${r.y0} then ${r.y1})`);
      await ctx.close();
    },
  },
  {
    name: "list-editor-entries-move-nov30",
    report: "Nov 30 (11:12): Custom filter, adding words and using the entry box had no animation",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}, K = "morphe_custom_filter_strings"; setPicker(false); await W(300);
        if (PREF.morphe_custom_filter) setPref("morphe_custom_filter", true); setPref(K, "^video_lockup"); renderList(); goToSetting(K); await W(1500);
        let box = document.querySelector(`[data-lst="${K}"]`), inp = box.querySelector(".lin"); const w0 = inp.offsetWidth;
        inp.focus(); inp.value = "channel_bar"; inp.dispatchEvent(new Event("input", { bubbles: true })); await W(600);
        out.grow = inp.offsetWidth > w0 + 20 && box.querySelector(".ladd").classList.contains("has");
        inp.dispatchEvent(new KeyboardEvent("keydown", { key: "Enter", bubbles: true })); await W(20);
        box = document.querySelector(`[data-lst="${K}"]`); const c = box.querySelector('.lchip[data-t="channel_bar"]');
        out.addMoves = !!c && c.getAnimations().length > 0; await W(700);
        box.querySelector(".lin").value = "channel_bar"; box.querySelector(".lin").dispatchEvent(new KeyboardEvent("keydown", { key: "Enter", bubbles: true })); await W(20);
        out.nope = box.querySelector(".ladd").getAnimations().some(a => a.effect && a.effect.getKeyframes().some(k => /translateX/.test(k.transform || ""))); await W(700);
        box.querySelector('.lchip[data-t="^video_lockup"] .lx').click(); await W(20);
        out.ghost = !!document.querySelector(`[data-lst="${K}"] .lghost`); await W(500); out.gone = !document.querySelector(`[data-lst="${K}"] .lghost`);
        return out;
      });
      ok(r.grow, "the entry field doesn't widen or light up while typed in");
      ok(r.addMoves, "a new entry doesn't grow out of the field");
      ok(r.nope, "a repeated entry doesn't shake the field");
      ok(r.ghost && r.gone, `a removed entry doesn't shrink away (${r.ghost}, ${r.gone})`);
      await ctx.close();
    },
  },
  {
    name: "landscape-popups-and-menu-fit",
    report: "Nov 25 (landscape): the card menu was poorly laid out, popups were cut off at the top and bottom, and card lists cut off their longest line",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 915, height: 412 } });
      const menu = await p.evaluate(() => { const pg = document.querySelector("#pickGrid .pg.pgroups"); return { cols: getComputedStyle(pg).gridTemplateColumns.split(" ").length, cut: [...document.querySelectorAll(".gc-tabs span, .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent) }; });
      ok(menu.cols === 3 && !menu.cut.length, `landscape menu: ${JSON.stringify(menu)}`);
      // a tall popup: the box that previews a setting from another screen, and a list dialog
      const r = await p.evaluate(async () => {
        const out = [];
        for (const open of [() => borrowPopup("morphe_hide_shorts_button", "morphe_hide_navigation_bar"), () => restartDialog && openDialog(`<h2 id="dlgTitle">T</h2>${"<p>line</p>".repeat(30)}<div class="acts"><button class="dbtn" data-x>OK</button></div>`)]) {
          open(); await new Promise(r => setTimeout(r, 700));
          const b = $("dlgBox").getBoundingClientRect(), app = $("app").getBoundingClientRect();
          out.push({ top: Math.round(b.top - app.top), bottom: Math.round(app.bottom - b.bottom) });
          closeDialog(); await new Promise(r => setTimeout(r, 400));
        }
        return out;
      });
      ok(r.every(x => x.top >= 0 && x.bottom >= 0), `popups run past the screen: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-lists-never-cut",
    report: "Nov 25: the Player card cut off \"Seekbar & ge…\" and Watch page \"Flying comm…\" in the main menu",
    async run() {
      for (const vp of [{ width: 360, height: 740 }, { width: 384, height: 832 }, { width: 412, height: 915 }]) {
        const { p, ctx } = await open("app/index.html", { viewport: vp });
        await p.waitForTimeout(800);
        const cut = await p.evaluate(() => [...document.querySelectorAll(".gc-tabs span, .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent));
        ok(!cut.length, `${vp.width}x${vp.height}: cut off ${cut.join(", ")}`);
        await ctx.close();
      }
      // the web view (Max, 14:35: "doesn't happen in web view"): the menu opened from its button grows with
      // a scale, and the fit measured the words mid-growth
      for (const vp of [{ width: 1280, height: 900 }, { width: 412, height: 860 }]) {
        const { p, ctx } = await open("index.html", { viewport: vp });
        await p.evaluate(() => { grouped = true; renderBar(); setPicker(false); }); await p.waitForTimeout(400);
        await p.evaluate(() => { $("pickGrid").style.removeProperty("--gz"); $("secPill").click(); }); await p.waitForTimeout(900);
        const cut = await p.evaluate(() => [...document.querySelectorAll("#pickGrid .gc-tabs span, #pickGrid .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent));
        ok(!cut.length, `web ${vp.width}x${vp.height}: cut off ${cut.join(", ")}`);
        await ctx.close();
      }
    },
  },
  {
    name: "area-order-as-asked-nov25",
    report: "Nov 25 (12:49): Player controls background after the three area boxes; 'New posts' with the suggested actions (bottom), copied without \"button\"; Player menu without top/bottom boxes",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 600));
        const bgRow = document.querySelector('#list [data-row="morphe_hide_player_control_buttons_background"]'), box = document.querySelector('#list [data-area="Bottom area"]');
        out.bg = bgRow ? 1 : -1; out.bottom = box ? 0 : -1; if (bgRow && box) out.bg = box.compareDocumentPosition(bgRow) & Node.DOCUMENT_POSITION_FOLLOWING ? 1 : -2;
        quickSection("shorts"); await new Promise(r => setTimeout(r, 600));
        const np = document.querySelector('#list [data-row="morphe_hide_shorts_new_posts_button"]');
        out.npBox = np && np.closest("[data-area]")?.dataset.area; out.npTitle = np && np.querySelector(".ttl").textContent;
        quickSection("flyout"); await new Promise(r => setTimeout(r, 600));
        out.flyout = [...document.querySelectorAll("#list [data-area]")].map(e => e.dataset.area);
        return out;
      });
      ok(r.bottom >= 0 && r.bg > r.bottom, `Player controls background not after the Bottom area box: ${JSON.stringify(r)}`);
      ok(r.npBox === "Bottom area" && !/button/i.test(r.npTitle || "x button"), `'New posts': ${JSON.stringify(r)}`);
      ok(!r.flyout.some(a => /Top of|Bottom of/.test(a)), `Player menu boxes: ${JSON.stringify(r.flyout)}`);
      await ctx.close();
    },
  },
  {
    name: "shorts-icon-style-draws-its-icons",
    report: "Nov 25 (12:49): 'Shorts icon style' did nothing in the preview",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        for (const st of ["AUTO", "FLUENT", "PHOSPHOR"]) {
          setPref("morphe_shorts_icon_style", st); commit(); renderStage(); await new Promise(r => setTimeout(r, 100));
          const like = document.querySelector('#stage [data-k="morphe_hide_shorts_like_button"] svg');
          out[st] = like ? like.outerHTML : "";
        }
        return out;
      });
      ok(r.AUTO && r.FLUENT && r.PHOSPHOR, `no like button: ${JSON.stringify(r).slice(0, 200)}`);
      ok(r.FLUENT !== r.AUTO && r.PHOSPHOR !== r.AUTO && r.FLUENT !== r.PHOSPHOR, "the like icon is the same in every Shorts icon style");
      await ctx.close();
    },
  },
  {
    name: "shorts-menu-opens-once",
    report: "Nov 25 (12:49): Audio track, Captions and Playback speed in the Shorts menu restarted the menu's opening animation; Download in Shorts menu was a different drawing",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = { slides: [], download: null };
        setPref("morphe_download_mode", "EXTERNAL"); commit();
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        for (const k of ["morphe_hide_shorts_flyout_captions", "morphe_shorts_playback_speed_flyout_button", "morphe_hide_shorts_flyout_audio_track", "morphe_shorts_download_flyout_button"]) {
          select(k, "list"); await new Promise(r => setTimeout(r, 40));
          out.slides.push(document.getAnimations().filter(a => a.animationName === "sheetup" && a.effect?.target?.closest?.("#stage")).length);
          await new Promise(r => setTimeout(r, 400));
        }
        out.download = !!document.querySelector('#stage [data-k="morphe_shorts_download_flyout_button"]');
        return out;
      });
      ok(r.slides[0] === 1, `the Shorts menu did not slide up when it opened: ${JSON.stringify(r)}`);
      ok(r.slides.slice(1).every(n => n === 0), `the Shorts menu slid up again while open: ${JSON.stringify(r)}`);
      ok(r.download, "Download in Shorts menu is not in the Shorts menu");
      await ctx.close();
    },
  },
  {
    name: "about-is-not-a-shorts-setting",
    report: "Nov 25 (12:49): 'About' was listed in Shorts and did nothing (Morphe's About row sits above every screen)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        return { row: !!document.querySelector('#list [data-row="morphe_settings_screen_00_about"]'), anywhere: Object.keys(MEMBERS).filter(s => [...MEMBERS[s].live, ...MEMBERS[s].misc].includes("morphe_settings_screen_00_about")) };
      });
      ok(!r.row && !r.anywhere.length, `About is listed: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "back-swipe-shows-menu-once",
    report: "Nov 25 (14:35, severe, recurring): a Back swipe from the right in Navigation showed the menu, then the menu popped in again; sometimes a ghost popup, sometimes the menu's text resized",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      for (const sec of ["nav", "player", "misc"]) {
        const r = await p.evaluate(async sec => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setPicker(false); quickSection(sec); await wait(700);
          // the system's Back swipe starts as a press on whatever is under the finger at the right edge, then takes it over
          const btn = [...document.querySelectorAll("#list button")].filter(b => b.getBoundingClientRect().right > innerWidth - 80 && b.getBoundingClientRect().top > 300)[0] || $("btnSearch");
          const bb = btn.getBoundingClientRect(), at = { bubbles: true, clientX: bb.right - 4, clientY: bb.top + 4, pointerId: 7, pointerType: "touch" };
          btn.dispatchEvent(new PointerEvent("pointerdown", at)); btn.dispatchEvent(new PointerEvent("pointercancel", at));
          const zoom = () => $("pickGrid").style.getPropertyValue("--gz") + "/" + $("pickGrid").style.getPropertyValue("--gch");
          morpheBackStart(1, innerWidth - 4); await wait(30);
          for (let x = innerWidth - 20; x > 120; x -= 30) { morpheBackProgress(0, x); await wait(16); }
          const during = zoom();
          const seen = new Set(document.getAnimations());
          morpheBack(); await wait(900);
          const pops = document.getAnimations().filter(a => !seen.has(a) && a.effect?.target?.closest?.("#picker") && JSON.stringify(a.effect.getKeyframes()).includes("scale")).length;
          // animations that started and ended in the 900 ms: count by watching instead
          return { menupage: document.documentElement.classList.contains("menupage"), during, after: zoom(), pops, popKind: $("picker")._pop ? "running" : "none" };
        }, sec);
        // pops that ran and finished: popFrom leaves _pop set while running; sample it right after the swipe ends too
        ok(r.menupage, `${sec}: the Back swipe did not end on the menu`);
        ok(r.during === r.after, `${sec}: the menu's text resized after the swipe (${r.during} → ${r.after})`);
        ok(!r.pops && r.popKind === "none", `${sec}: the menu popped in again after the swipe`);
      }
      // and the same with the pop caught while it runs
      const again = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); quickSection("nav"); await wait(700);
        const btn = [...document.querySelectorAll("#list button")].filter(b => b.getBoundingClientRect().right > innerWidth - 80)[0];
        const bb = btn.getBoundingClientRect(), at = { bubbles: true, clientX: bb.right - 4, clientY: bb.top + 4, pointerId: 8, pointerType: "touch" };
        btn.dispatchEvent(new PointerEvent("pointerdown", at)); btn.dispatchEvent(new PointerEvent("pointercancel", at));
        let popped = false; const orig = Element.prototype.animate;
        Element.prototype.animate = function (k, o) { if (this.id === "picker") popped = true; return orig.call(this, k, o); };
        morpheBackStart(1, innerWidth - 4); for (let x = innerWidth - 20; x > 120; x -= 30) { morpheBackProgress(0, x); await wait(16); }
        morpheBack(); await wait(800); Element.prototype.animate = orig;
        return popped;
      });
      ok(!again, "the menu grew from a button after the Back swipe (a second pop-in)");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "leaving-fades-out-first",
    report: "Nov 25 (14:35): leaving the redesign for YouTube's settings was abrupt; the window turned white the moment Back was triggered, then animated",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const out = {}; let closedAt = null, t0 = 0;
        window.MorpheApp = Object.assign(window.MorpheApp || {}, { close() { closedAt = { t: performance.now() - t0, o: +getComputedStyle($("app")).opacity }; } });
        // a Back swipe on the menu page: the editor follows the finger, smaller with round corners
        morpheBackStart(1, innerWidth - 4); for (let x = innerWidth - 20; x > 200; x -= 30) { morpheBackProgress(0, x); await wait(16); }
        const m = getComputedStyle($("app")); out.peek = { t: m.transform, r: m.borderRadius };
        t0 = performance.now(); morpheBack(); await wait(500);
        out.closed = closedAt;
        return out;
      });
      ok(/matrix/.test(r.peek.t) && parseFloat(r.peek.r) > 4, `the editor did not follow a Back swipe on the menu page: ${JSON.stringify(r.peek)}`);
      ok(r.closed && r.closed.t > 120 && r.closed.o < .2, `the editor closed before it faded out: ${JSON.stringify(r.closed)}`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-grows-into-screen",
    report: "Nov 25 (14:35): a menu card opens its screen with a pop-in from the card (morph); the menu from the Back arrow is 50% less bouncy",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      await p.waitForTimeout(500);
      const gid = await p.evaluate(() => groupOf("nav").id);
      const card = await p.$(`#pickGrid [data-group="${gid}"]`); await card.tap(); await p.waitForTimeout(40);
      const r = await p.evaluate(() => { const e = document.querySelector(".editor"), a = e.getAnimations().find(x => !x.animationName && !x.transitionProperty); return a ? { kf: JSON.stringify(a.effect.getKeyframes()[0]) + (a._clip ? JSON.stringify(a._clip.effect.getKeyframes()[0]) : ""), corners: getComputedStyle(e).borderTopLeftRadius, dur: a.effect.getTiming().duration } : null; });
      ok(r && /scale/.test(r.kf) && (/border-?[Rr]adius|inset\(.*round/.test(r.kf) || parseFloat(r.corners) > 0), `the screen did not grow from its card (with the card's round corners: held still since Dec 2, so they are drawn once): ${JSON.stringify(r)}`);
      await p.waitForTimeout(800);
      const easing = await p.evaluate(async () => { let e = null; const orig = Element.prototype.animate; Element.prototype.animate = function (k, o) { if (this.id === "picker") e = o && o.easing; return orig.call(this, k, o); }; $("btnBack").click(); await new Promise(r => setTimeout(r, 50)); Element.prototype.animate = orig; return e; });
      const peak = easing && Math.max(...(easing.match(/[\d.]+/g) || []).map(Number));
      ok(easing && peak > 1.01 && peak < 1.03, `the menu from the Back arrow overshoots ${peak} (the spring peaks at 1.054; half is about 1.027): ${String(easing).slice(0, 60)}`);
      await ctx.close();
    },
  },
  {
    name: "code-values-never-chips",
    report: "Nov 25 (14:35, regression in 0.1.14): 'Edit video effects' in Miscellaneous showed hundreds of removable pills with garbled code text",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(() => {
        const out = {};
        const code = '[\n  {"effect": "blur", "radius": 4},\n  {"effect": "tint", "color": "#ff0000"}\n]';
        const js = Array.from({ length: 200 }, (_, i) => `const fx${i} = applyEffect(frame, ${i});`).join("\n");
        for (const [k, v] of [["morphe_video_effects_filter", code], ["morphe_video_effects_script", js]]) {
          PREF[k] = { key: k, title: "Edit video effects", type: "string", widget: "TextPreference", default: v, parents: [] }; setPref(k, v);
          const html = controlFor(k, "");
          out[k] = { chips: (html.match(/class="lchip"/g) || []).length, field: /type="text"|data-txtbtn=/.test(html) }; // (a text box, or since Dec 1 the box that opens its dialog)
          delete PREF[k];
        }
        // a real word list keeps its chips
        out.words = (controlFor("morphe_custom_playback_speeds", "").match(/class="lchip"/g) || []).length;
        return out;
      });
      for (const k of ["morphe_video_effects_filter", "morphe_video_effects_script"]) ok(!r[k].chips && r[k].field, `${k}: ${JSON.stringify(r[k])}`);
      ok(r.words > 2, `Custom playback speeds lost its chips (${r.words})`);
      await ctx.close();
    },
  },
  {
    name: "top-bar-follows-only-the-finger",
    report: "Nov 25 (14:35): in Miscellaneous on the phone, a swipe made the top bar appear and then disappear, again on each swipe and sometimes at the top",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      await p.evaluate(async () => { setPicker(false); quickSection("misc"); await new Promise(r => setTimeout(r, 900)); });
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
      let y = 700; await tp("touchStart", y); for (let i = 0; i < 14; i++) { y -= 20; await tp("touchMove", y); await sleep(16); } await tp("touchEnd", y); await sleep(700);
      const r = await p.evaluate(async () => {
        const app = $("app"), sc = $("scroller"), out = { hidden: app.classList.contains("barhidden") };
        // the page moving the list by itself (a card above changing height): no finger, no bar change
        const flips = []; const mo = new MutationObserver(() => flips.push(app.classList.contains("barhidden"))); mo.observe(app, { attributes: true, attributeFilter: ["class"] });
        for (const d of [-60, -40, 50, -70]) { sc.scrollTop += d; await new Promise(r => setTimeout(r, 120)); }
        mo.disconnect(); out.flips = flips.filter((v, i, a) => i === 0 || v !== a[i - 1]).length; out.after = app.classList.contains("barhidden");
        return out;
      });
      ok(r.hidden, "a swipe down the list did not hide the top bar");
      ok(r.after && !r.flips, `the top bar flipped when the list moved by itself: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "areas-as-asked-nov25-pm",
    report: "Nov 25 (14:35): Player controls background straight after the three area boxes (asked twice); Player menu's hide switches two to a line in a box; Shorts menu toggles in the order the preview's sheet shows them",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = () => new Promise(r => setTimeout(r, 600)), out = {};
        const seq = () => [...document.querySelectorAll("#list .group > *, #list > :not(.group)")].map(e => e.dataset.area ? "@" + e.dataset.area : (e.querySelector("[data-row]") || e).dataset.row || "");
        setPicker(false); quickSection("player"); await wait();
        const s1 = seq(); out.afterBottom = s1[s1.indexOf("@Bottom area") + 1];
        quickSection("flyout"); await wait();
        out.flyBox = [...document.querySelectorAll('#list [data-area="YouTube\'s entries"] [data-row]')].map(x => x.dataset.row);
        quickSection("shorts"); await wait();
        out.shortsMenu = [...document.querySelectorAll('#list [data-area="Shorts menu"] [data-row]')].map(x => x.dataset.row.replace("morphe_", ""));
        return out;
      });
      ok(r.afterBottom === "morphe_hide_player_control_buttons_background", `after the Bottom area box comes ${r.afterBottom}`);
      ok(r.flyBox.length >= 8 && r.flyBox.includes("morphe_hide_player_flyout_speed"), `Player menu hide switches aren't boxed: ${r.flyBox.join(", ")}`);
      ok(JSON.stringify(r.shortsMenu) === JSON.stringify(["shorts_playback_speed_flyout_button", "shorts_download_flyout_button", "hide_shorts_flyout_captions", "hide_shorts_flyout_audio_track"]), `Shorts menu order: ${r.shortsMenu.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "snackbar-story-three-times-unclipped",
    report: "Nov 25 (14:35): Show messages in YouTube snackbar: loop it 3 times, 10% faster, and the right column's snackbar was clipped / broken (it hung half under the navigation bar)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_native_snackbar";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 600)); select(k, "list");
        const devs = () => [...document.querySelectorAll("#canvas .dev")];
        const seen = [0, 0], was = [false, false], bad = [];
        for (let t = 0; t < 9200; t += 100) {
          await new Promise(r => setTimeout(r, 100));
          devs().forEach((d, i) => {
            const m = d.querySelector(".msg7"), vis = !!m && +getComputedStyle(m).opacity > .9;
            if (vis && !was[i]) seen[i]++;
            was[i] = vis;
            if (vis) {
              const mb = m.getBoundingClientRect(), db = d.getBoundingClientRect(), nav = [...d.children].find(c => c !== m && c.getBoundingClientRect().bottom >= db.bottom - 8 && c.getBoundingClientRect().height < db.height / 4);
              if (mb.bottom > db.bottom - 1 || (nav && mb.bottom > nav.getBoundingClientRect().top + 1) || m.scrollWidth > m.clientWidth + 1) bad.push(`${i ? "On" : "Off"} at ${t}ms`);
            }
          });
        }
        return { seen, bad: [...new Set(bad)].slice(0, 4), hold: SCN_HOLD[k] };
      });
      ok(r.seen[0] === 3 && r.seen[1] === 3, `messages shown ${r.seen.join(" / ")} times (3 each)`);
      ok(!r.bad.length, `the message is clipped or under the navigation bar: ${r.bad.join(", ")}`);
      ok(r.hold <= 9000, `three loops take ${r.hold} ms (10% faster than 3 x 3.2 s)`);
      await ctx.close();
    },
  },
  {
    name: "pills-keep-their-side",
    report: "Nov 25 (14:35): Copy timestamp by default (severe): the black pill with the link and the time switched sides, left to right, as the story looped; fix it and make sure no story does this",
    async run() {
      const { p, ctx } = await open();
      // every story, its steps run in order without waiting: a message pill that one side shows while the
      // other shows a second pill, and later the other way round, has swapped sides
      const r = await p.evaluate(() => {
        let cur = null; const real = window.startCollected, bad = [];
        window.startCollected = list => { cur = list; };
        const texts = () => [...document.querySelectorAll("#canvas .dev")].slice(0, 2).map(d => [...d.querySelectorAll(".toastin")].filter(e => e.style.opacity !== "0").map(e => e.textContent.trim()).join("|"));
        let n = 0;
        try {
          for (const k of Object.keys(SCN)) {
            cur = null; try { setPicker(false); select(k, "list"); } catch (e) { continue; }
            if (!cur) continue; n++;
            const pairs = new Set();
            for (const [, f, side] of cur.slice().sort((a, b) => a[0] - b[0])) {
              const was = scSide; scSide = side; try { f(); } catch (e) {} finally { scSide = was; }
              const [a, c] = texts();
              if (a && c && a !== c) { if (pairs.has(c + "\n" + a)) bad.push(`${k.replace("morphe_", "")}: "${a}" / "${c}"`); pairs.add(a + "\n" + c); }
            }
          }
        } finally { window.startCollected = real; }
        return { n, bad: [...new Set(bad)].slice(0, 6) };
      });
      ok(r.n > 100, `stories run: ${r.n}`);
      ok(!r.bad.length, `pills that change sides: ${r.bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "time-clear-of-the-seekbar",
    report: "Nov 25 (14:35): Copy timestamp by default: the timestamp still overlapped the seekbar (it wasn't the black pill)",
    async run() {
      const { p, ctx } = await open();
      // every story with a mini seekbar: a time like 3:12 / 18:42 never touches the bar, at any step
      const r = await p.evaluate(() => {
        let cur = null; const real = window.startCollected, bad = []; let n = 0;
        window.startCollected = list => { cur = list; };
        const look = k => document.querySelectorAll("#canvas .dev").forEach(d => {
          const bar = d.querySelector(".msk"); if (!bar) return; const b = bar.getBoundingClientRect();
          [...d.querySelectorAll("*")].filter(e => !e.children.length && /\d:\d\d\s*\/\s*\d/.test(e.textContent)).forEach(e => {
            const t = e.getBoundingClientRect(); n++;
            if (t.width && t.bottom > b.top - 1 && t.top < b.bottom + 1 && t.right > b.left && t.left < b.right) bad.push(`${k.replace("morphe_", "")} (${Math.round(t.bottom - b.top)}px into the bar)`);
          });
        });
        try {
          for (const k of Object.keys(SCN)) {
            cur = null; try { setPicker(false); select(k, "list"); } catch (e) { continue; }
            if (!cur) continue; look(k);
            for (const [, f, side] of cur.slice().sort((a, b) => a[0] - b[0])) { const was = scSide; scSide = side; try { f(); } catch (e) {} finally { scSide = was; } look(k); }
          }
        } finally { window.startCollected = real; }
        return { n, bad: [...new Set(bad)].slice(0, 6) };
      });
      ok(r.n > 0, `time labels found: ${r.n}`);
      ok(!r.bad.length, `times on the seekbar: ${r.bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "setting-never-hides-itself",
    report: "Nov 25 (15:17): Navigation bar style broke and disappeared when Opaque was chosen (Opaque makes the glass bar unavailable, and the style row sat in the glass bar's card)",
    async run() {
      const { p, ctx } = await open();
      // every switch and every option of every setting with a parent: picking a value never hides the row
      // it was picked on
      const r = await p.evaluate(() => {
        const bad = []; let n = 0;
        for (const k of Object.keys(PARENT_OF)) {
          const pr = PREF[k]; if (!pr) continue;
          const vals = pr.type === "boolean" ? [true, false] : (pr.entries || []).map(e => e.value);
          if (!vals.length) continue;
          const was = state[k];
          for (const v of vals) {
            setPref(k, v === undefined ? was : v);
            if (!kidVisible(k)) continue; // hidden for another reason before the pick
            for (const w of vals) { if (w === v) continue; setPref(k, w); n++; if (!kidVisible(k)) bad.push(`${k.replace("morphe_", "")} = ${w}`); setPref(k, v); }
          }
          setPref(k, was);
        }
        return { n, bad: [...new Set(bad)].slice(0, 8) };
      });
      ok(r.n > 100, `picks tried: ${r.n}`);
      ok(!r.bad.length, `rows that hide themselves: ${r.bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "stories-as-asked-nov25-1517",
    report: "Nov 25 (15:17): Navigation bar animations loops 4 times; Narrow navigation buttons, Long press to reorder playlist videos, Search within channel without white sentences; Search within channel half-faded with Morphe's channel search icon; Open Shorts with reviewed; Subscribed channels bar shows 4 icons like Subscribed channel names; Dim while scrolling actually scrolls",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const go = async k => { setPicker(false); quickSection(sectionOf(k)); await wait(400); select(k, "list"); };
        const words = () => [...document.querySelectorAll("#canvas .sit, #canvas .sf7")].filter(e => e.offsetHeight && e.textContent.trim()).map(e => e.textContent.trim());
        const out = { lines: [], runs: 0, tapped: false, icon: false, crop: false, avatars: [], scrolled: false, dimOn: 1, dimOff: 0 };
        for (const k of ["morphe_narrow_navigation_buttons", "morphe_playlist_long_press_drag", "morphe_channel_search", "morphe_shorts_player_type", "morphe_enhanced_ambient_mode_dim_while_scrolling"]) {
          await go(k);
          const seen = new Set();
          for (let t = 0; t < 2600; t += 130) {
            await wait(130); words().forEach(w => seen.add(w));
            const devs = [...document.querySelectorAll("#canvas .dev")];
            if (k === "morphe_channel_search") { if (devs.some(d => d.innerHTML.includes("M3,11a8,8"))) out.icon = true; if (devs.length && devs.every(d => d.classList.contains("crop7"))) out.crop = true; }
            if (k === "morphe_enhanced_ambient_mode_dim_while_scrolling") devs.forEach((d, i) => {
              const c = d.querySelector(".acn7"), l = d.querySelector(".aml7"); if (!c || !l) return;
              if (new DOMMatrix(getComputedStyle(c).transform).m42 < -20) out.scrolled = true;
              const o = +getComputedStyle(l).opacity; if (i) out.dimOn = Math.min(out.dimOn, o); else out.dimOff = Math.max(out.dimOff, o);
            });
          }
          if (seen.size) out.lines.push(`${k.replace("morphe_", "")}: ${[...seen].join(" / ")}`);
        }
        const nk = "morphe_navigation_bar_animations"; const L = SCN_HOLD[nk] || SC_HOLD; out.runs = Math.floor(SC_TOTAL / (L * 1.45));
        await go(nk);
        for (let t = 0; t < 1500 && !out.tapped; t += 40) { await wait(40); if (document.querySelector("#canvas .tap, #scFinger.tap")) out.tapped = true; }
        for (const k of ["morphe_hide_subscribed_channels_bar", "morphe_hide_subscribed_channels_bar_names"]) {
          await go(k); await wait(300);
          const d = document.querySelector("#canvas .dev");
          out.avatars.push(d ? [...d.querySelectorAll('span[style*="border-radius:50%"]')].filter(e => e.style.width === "13px").length : -1);
        }
        return out;
      });
      ok(!r.lines.length, `stories still have sentences: ${r.lines.join("; ")}`);
      ok(r.runs >= 4, `Navigation bar animations plays ${r.runs} times per loop (4)`);
      ok(r.tapped, "Navigation bar animations: the finger never taps the tab");
      ok(r.icon, "Search within channel does not draw Morphe's channel search icon");
      ok(r.crop, "Search within channel phones are not half phones");
      ok(r.avatars[0] === 4 && r.avatars[1] === 4, `subscribed channels bar icons ${r.avatars.join(" / ")} (4 / 4)`);
      ok(r.scrolled, "Dim while scrolling: the page never scrolls");
      ok(r.dimOn < .4 && r.dimOff > .6, `Dim while scrolling: light on ${r.dimOn.toFixed(2)} (dims), off ${r.dimOff.toFixed(2)} (stays)`);
      await ctx.close();
    },
  },
  {
    name: "nav-style-own-card-opaque-hides-nothing",
    report: "Nov 25 (16:12): with Navigation bar style on Opaque, Narrow navigation buttons and Glass navigation bar hid; Navigation bar style should be its own card above Glass navigation bar",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_navigation_bar_style";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, 500));
        document.querySelector(`[data-set="${k}"][data-val="OPAQUE"]`).click(); await new Promise(r => setTimeout(r, 1200));
        const row = x => document.querySelector(`#list .row[data-k="${x}"]`);
        const vis = x => { const e = row(x); return !!e && !e.classList.contains("hide") && e.offsetHeight > 0; };
        const top = x => row(x) ? row(x).getBoundingClientRect().top : NaN;
        return { parent: DIRECT_PARENT[k] || "", glass: vis("morphe_navigation_bar_glass"), narrow: vis("morphe_narrow_navigation_buttons"), style: vis(k), above: top(k) < top("morphe_navigation_bar_glass") };
      });
      ok(r.parent !== "morphe_navigation_bar_glass", "Navigation bar style is still inside the Glass navigation bar card");
      ok(r.style && r.glass && r.narrow, `with Opaque: style ${r.style}, glass ${r.glass}, narrow ${r.narrow} (all shown)`);
      ok(r.above, "Navigation bar style is not above Glass navigation bar");
      await ctx.close();
    },
  },
  {
    name: "channel-search-off-leaves-the-channel",
    report: "Nov 25 (16:12): Search within channel: the Off animation was not correct (YouTube's results showed inside the channel page)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_channel_search";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400)); select(k, "list");
        await new Promise(r => setTimeout(r, 2900));
        const off = document.querySelector("#canvas .dev");
        return { banner: !!off && [...off.querySelectorAll("b")].some(b => /Fjord/.test(b.textContent) && +getComputedStyle(b.closest("div")).opacity > .5), results: !!off && !!off.querySelector(".res7") };
      });
      ok(r.results, "the Off phone never shows YouTube's results page");
      ok(!r.banner, "the Off phone still shows the channel page under the results");
      await ctx.close();
    },
  },
  {
    name: "playlist-drag-finger-on-the-row",
    report: "Nov 25 (16:12): Long press to reorder playlist videos: on the On side the finger was not on the row it dragged",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_playlist_long_press_drag";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400)); select(k, "list");
        const worst = [];
        for (let t = 0; t < 2600; t += 60) {
          await new Promise(r => setTimeout(r, 60));
          const d = document.querySelectorAll("#canvas .dev")[1]; if (!d) continue;
          const f = d.parentElement.querySelector("#scFinger.hold, .finger.hold") || document.querySelectorAll("#canvas #scFinger")[1];
          const row = d.querySelector(".pi7"); if (!f || !row || !f.classList.contains("hold") || row.style.background !== "rgb(51, 51, 51)") continue;
          const fr = f.getBoundingClientRect(), rr = row.getBoundingClientRect(), z = d.getBoundingClientRect().width / d.clientWidth;
          const tip = fr.top; // the finger box is 0 x 0 at the touch point
          worst.push(Math.abs(tip - (rr.top + rr.height / 2)) / z);
        }
        return { n: worst.length, max: worst.length ? Math.max(...worst) : 0 };
      });
      ok(r.n > 3, `drag frames seen: ${r.n}`);
      ok(r.max < 9, `the finger is ${r.max.toFixed(1)} px off the dragged row`);
      await ctx.close();
    },
  },
  {
    name: "entering-is-leaving-reversed",
    report: "Nov 26: leaving the redesign is smooth; entering was clunky with a hitch: make it the same animation in reverse, equally smooth. Dec 5 (Max): the animation in and out matches the timing of the official YouTube app navigation (Android's screen motion: 450 ms fast_out_extra_slow_in, fade 83 ms from 50 ms in, out from 35 ms in)",
    async run() {
      const ctx = await browser.newContext({ viewport: { width: 412, height: 896 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
      const p = await ctx.newPage();
      await routeFonts(p);
      await p.addInitScript(() => {
        try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
        window.__anims = []; const real = Element.prototype.animate;
        Element.prototype.animate = function (kf, o) { if (this.id === "app") window.__anims.push({ kf: JSON.parse(JSON.stringify(kf)), d: typeof o === "number" ? o : o && o.duration, delay: (o && o.delay) || 0, e: o && o.easing }); return real.call(this, kf, o); };
      });
      await p.goto(BASE + "app/index.html"); await sleep(1500);
      const r = await p.evaluate(async () => {
        const enter = window.__anims.slice();
        window.MorpheApp = Object.assign(window.MorpheApp || {}, { close() {} });
        morpheBack(); await new Promise(r => setTimeout(r, 700));
        return { enter, leave: window.__anims.slice(enter.length) };
      });
      const mv = l => l.find(a => a.kf.some(k => k.transform)), fd = l => l.find(a => a.kf.every(k => "opacity" in k && !k.transform));
      const em = mv(r.enter), ef = fd(r.enter), lm = mv(r.leave), lf = fd(r.leave);
      ok(em && ef && lm && lf, `entering or leaving did not animate the editor: ${JSON.stringify(r)}`);
      const a = em.kf, b = lm.kf, last = b[b.length - 1];
      ok(/scale\(\.9\)|scale\(0\.9\)/.test(a[0].transform) && a[0].borderRadius === last.borderRadius && a[0].transform === last.transform, `entering does not start where leaving ends: ${JSON.stringify(a[0])} vs ${JSON.stringify(last)}`);
      ok(/scale\(1\)/.test(a[a.length - 1].transform) && +ef.kf[0].opacity === 0 && +ef.kf[ef.kf.length - 1].opacity === 1, `entering does not end on the editor: ${JSON.stringify([a[a.length - 1], ef.kf])}`);
      ok(em.d === 450 && lm.d === 450, `the move is not Android's 450 ms: enter ${em.d}, leave ${lm.d}`);
      ok(/^linear\(/.test(em.e) && em.e === lm.e, `the move is not on fast_out_extra_slow_in both ways: ${em.e} / ${lm.e}`);
      // fast_out_extra_slow_in passes 0.4 at 16.7% and is near its end by half way
      const pts = em.e.slice(7, -1).split(",").map(x => x.trim().split(" ").map(parseFloat)), at = x => { for (let i = 1; i < pts.length; i++) if (pts[i][1] >= x * 100) { const [y0, x0] = pts[i - 1], [y1, x1] = pts[i]; return y0 + (y1 - y0) * (x * 100 - x0) / ((x1 - x0) || 1); } return 1; };
      ok(Math.abs(at(.166666) - .4) < .02 && at(.5) > .9, `the curve is not fast_out_extra_slow_in: ${at(.166666).toFixed(3)} at 16.7%, ${at(.5).toFixed(3)} at 50%`);
      ok(ef.d === 83 && ef.delay === 50 && lf.d === 83 && lf.delay === 35, `fades are not Android's: in ${ef.d} ms from ${ef.delay}, out ${lf.d} ms from ${lf.delay}`);
      await ctx.close();
    },
  },
  {
    name: "entering-shows-youtubes-background-not-black",
    report: "Dec 5 (Max): in light mode there's a black screen flash when entering the redesign menu; it should adapt to the theme so it's seamless",
    async run() {
      // native code (no headless run): the settings screen hidden before the editor comes in shows its window's
      // background, which must take YouTube's colour, and the editor's first backdrop is that same colour
      const J = path.join(VE, "..", "extensions", "visualeditor", "src", "main", "java", "app", "morphe", "extension", "youtube", "visualeditor");
      const entry = fs.readFileSync(path.join(J, "VisualEditorEntry.java"), "utf8"), dlg = fs.readFileSync(path.join(J, "WebEditorDialog.java"), "utf8");
      const pre = entry.slice(entry.indexOf("private static void preHide"), entry.indexOf("static View takePreHidden"));
      ok(/setVisibility\(View\.INVISIBLE\)/.test(pre) && /getDecorView\(\)[\s\S]*setBackgroundColor\(WebEditorDialog\.themeBackground\(activity\)\)/.test(pre), "preHide hides the settings screen without giving the window behind it YouTube's background");
      ok(/backdrop = themeBackground\(activity\);/.test(dlg), "the editor's first backdrop is not YouTube's background");
      ok(/decor\.setBackground\(preHiddenOldBg\)/.test(entry), "the window's own background is not put back when no editor opens");
      // the page: in a light YouTube everything behind the editor while it comes in is light
      const { p, ctx } = await open("app/index.html", { light: true });
      const bg = await p.evaluate(() => [getComputedStyle(document.documentElement).backgroundColor, getComputedStyle(document.body).backgroundColor]);
      ok(bg.every(c => { const m = c.match(/\d+/g).map(Number); return m[0] + m[1] + m[2] > 600; }), `behind the editor in a light YouTube: ${bg.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-opens-without-a-flash",
    report: "Nov 26: every card on the main menu animates open and then pops/flashes",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const g of ["g_playback", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
        await p.evaluate(() => { const ed = document.querySelector(".editor"), pk = $("picker"), out = window.__cg = [], t0 = performance.now();
          const f = () => { if (performance.now() - t0 > 1200) return; const es = getComputedStyle(ed), m = /matrix\(([\d.]+)/.exec(es.transform);
            out.push({ grow: document.documentElement.classList.contains("cardgrow"), op: +es.opacity, sc: m ? +m[1] : 1, pk: +getComputedStyle(pk).opacity, open: pk.classList.contains("open") }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1300);
        const fr = await p.evaluate(() => window.__cg), i = fr.findIndex(x => x.grow && x.op > .05);
        ok(i >= 0, `${g}: the screen did not grow out of its card`);
        ok(fr[i].sc < .6, `${g}: the first frame of the growth already shows the screen at ${Math.round(fr[i].sc * 100)}% of its size (it jumped past the card)`);
        const after = fr.slice(i).filter(x => !x.grow && !x.open);
        ok(after.length, `${g}: the growth never ended`);
        const flash = after.find(x => x.pk > .02);
        ok(!flash, `${g}: once the screen had grown, the menu showed over it again (opacity ${flash && flash.pk.toFixed(2)}) and faded out`);
      }
      await ctx.close();
    },
  },
  {
    name: "menu-is-put-away-once-the-growing-screen-covers-it",
    report: "Nov 29 (Max's phone, recorded): a card tapped within ~0.6 s of a Back showed the whole main menu for one frame near the end of its growth",
    // The phone's frame came from the WebView drawing the screen without its clip's new mask (not ready yet),
    // which a headless browser never does. What is checked is the cure: late in the growth the menu under the
    // screen is no longer drawn, so nothing can show through; early on it still shows around the card.
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const c of [{ g: "g_browse", back: false }, { g: "g_feed", back: true }]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        if (c.back) { await p.evaluate(() => { quickSection("misc"); setPicker(false); }); await sleep(900); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, c.g);
        await p.evaluate(() => { const ed = document.querySelector(".editor"), pk = $("picker"), out = window.__pa = [], t0 = performance.now();
          const f = () => { if (performance.now() - t0 > 1500) return; const a = ed._grow, ps = getComputedStyle(pk);
            out.push({ grow: document.documentElement.classList.contains("cardgrow"), t: a && a.playState === "running" ? a.currentTime : null, shown: ps.visibility !== "hidden" && +ps.opacity > .02 }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        if (c.back) { await p.evaluate(() => { morpheBackStart(2, 0); morpheBack(); }); await sleep(150); }
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1500);
        const fr = (await p.evaluate(() => window.__pa)).filter(x => x.grow && x.t != null);
        ok(fr.length > 3, `${c.g}${c.back ? " after a Back" : ""}: the screen did not grow out of its card`);
        const early = fr.filter(x => x.t < 100), late = fr.filter(x => x.t > .75 * 380);
        ok(early.length && early.every(x => x.shown), `${c.g}${c.back ? " after a Back" : ""}: the menu was not shown around the card as the growth began`);
        ok(late.length && late.every(x => !x.shown), `${c.g}${c.back ? " after a Back" : ""}: the menu was still drawn under the screen late in its growth (it shows through when the phone draws a frame without the screen)`);
      }
      await ctx.close();
    },
  },
  {
    name: "quick-tab-taps-land-on-the-last-tab-without-flipping",
    report: "Nov 30 (Max, phone): switching between Fullscreen and Seekbar & gestures, fast or slow, back and forth, the tabs' labels and sizes flipped between them",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("fullscreen"); setPicker(false); }); await sleep(1500);
      const tapSeq = async (ids, gap) => {
        await p.evaluate(() => { const out = window.__ts = [], t0 = performance.now(); const f = () => { if (performance.now() - t0 > 2200) return; const s = document.querySelector('#tabs [aria-selected="true"]'); const id = s && s.dataset.tab; if (out[out.length - 1] !== id) out.push(id); requestAnimationFrame(f); }; requestAnimationFrame(f); });
        for (const id of ids) { const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id); await p.touchscreen.tap(xy[0], xy[1]); await sleep(gap); }
        await sleep(2300 - gap * ids.length);
        return p.evaluate(() => ({ seq: window.__ts, section }));
      };
      // there and back within the old screen's slide-out: the second tap counts, and nothing flips afterwards
      let r = await tapSeq(["seekbar", "fullscreen"], 60);
      ok(r.section === "fullscreen" && r.seq[r.seq.length - 1] === "fullscreen", `Seekbar then Fullscreen 60 ms apart ended on ${r.section} (tabs: ${r.seq.join(" > ")})`);
      ok(r.seq.length <= 3, `Seekbar then Fullscreen 60 ms apart: the tabs flipped ${r.seq.join(" > ")}`);
      // three tabs in a row: the selection only moves forward
      r = await tapSeq(["seekbar", "flyout", "fullscreen"], 70);
      ok(r.section === "fullscreen", `three quick taps ended on ${r.section}`);
      ok(r.seq.join(">") === "fullscreen>seekbar>flyout>fullscreen", `three quick taps: the tabs went ${r.seq.join(" > ")} (a queued switch re-marked its own tab)`);
      await ctx.close();
    },
  },
  {
    name: "moving-tab-labels-stay-on-the-tab-row",
    report: "Nov 30 (Max, phone): Fullscreen to Player menu resizes the preview, and the whole tab row's text lingered and was clipped over the preview for a moment",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1200);
      await p.evaluate(() => { if ($("phone").dataset.gt !== "2") { glassForced = 2; glassTierApply(); } quickSection("fullscreen"); setPicker(false); }); await sleep(1500);
      for (const id of ["flyout", "fullscreen"]) {
        await p.evaluate(() => { const out = window.__lc = { n: 0, off: 0, h: [] }, t0 = performance.now();
          // read after the frame's other callbacks, as the frame is drawn (the copy is placed in one of them)
          const look = () => { const c = document.querySelector(".tabs7.lenscopy"), b = $("tabs").getBoundingClientRect(); out.h.push(Math.round(document.querySelector(".stagebox").getBoundingClientRect().height));
            if (c) { const r = c.getBoundingClientRect(); out.n++; out.off = Math.max(out.off, Math.abs(r.top - b.top), Math.abs(r.left - b.left)); } };
          const f = () => { if (performance.now() - t0 > 900) return; setTimeout(look, 0); requestAnimationFrame(f); }; requestAnimationFrame(f); });
        const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1100);
        const r = await p.evaluate(() => window.__lc);
        ok(new Set(r.h).size > 2, `setup: the preview did not change size going to ${id}`);
        ok(r.n > 0, `setup: no moving copy of the tab labels going to ${id} (glass motion lens)`);
        ok(r.off < 1.5, `going to ${id}: the moving copy of the tab labels stood ${r.off.toFixed(1)}px away from the tab row (over the preview)`);
      }
      await ctx.close();
    },
  },
  {
    name: "tab-labels-stay-on-one-line-while-the-fill-glides",
    report: "Nov 30 (Max, phone): going from Miniplayer to Player menu, Player menu showed on two lines inside its pill during the glide, one line again at its end; also Flying comments, not Ambient mode",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const ui of ["glass", "m3"]) {
        await p.evaluate(u => { uiPick(u); setPicker(false); }, ui); await sleep(1200);
        // every tab label of every screen: its dark copies (list.js inkPrep) are one line, as wide as the label
        const bad = [];
        for (const g of await p.evaluate(() => GROUPS.map(g => g.tabs.map(t => t[0])))) {
          await p.evaluate(id => quickSection(id), g[0]); await sleep(700);
          bad.push(...await p.evaluate(() => { const box = $("tabs"), out = [];
            if (!inkPrep(box, [[{ x: 0, w: 0, h: 0 }], [{ x: 0, w: 0, h: 0 }]], { x: -1e4, w: 1 })) return ["no dark copies were made"];
            box.querySelectorAll(":scope > .tab7 > .ol > .tx:not(.inkc)").forEach(tx => { const R = tx.getBoundingClientRect();
              tx.parentNode.querySelectorAll(".inkc").forEach(c => { const r = c.getBoundingClientRect();
                if (r.height > R.height + 1 || r.width < R.width - .5) out.push(`${tx.textContent}: label ${R.width.toFixed(2)}x${R.height.toFixed(1)}, copy ${r.width.toFixed(2)}x${r.height.toFixed(1)}`); }); });
            inkClear(box); return [...new Set(out)]; }));
        }
        ok(!bad.length, `${ui}: dark copies of tab labels broke onto two lines: ${bad.slice(0, 6).join("; ")}`);
        // and the reported glide itself, Miniplayer to Player menu, frame by frame
        await p.evaluate(() => quickSection("miniplayer")); await sleep(900);
        await p.evaluate(() => { const box = $("tabs"), out = window.__wrap = []; window.__wrapOn = true;
          const f = () => { if (!window.__wrapOn) return; box.querySelectorAll(".inkc").forEach(c => { const tx = c.parentNode.querySelector(".tx:not(.inkc)"); if (c.getBoundingClientRect().height > tx.getBoundingClientRect().height + 1) out.push(tx.textContent); }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        const xy = await p.evaluate(() => { const r = document.querySelector('#tabs [data-tab="flyout"]').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(900);
        const w = await p.evaluate(() => { window.__wrapOn = false; return [...new Set(window.__wrap)]; });
        ok(!w.length, `${ui}: Miniplayer to Player menu: labels on two lines during the glide: ${w.join(", ")}`);
      }
      await ctx.close();
    },
  },
  {
    name: "new-tab-label-is-dark-when-its-fill-lands",
    report: "Nov 30 (Max, phone): switching tabs quickly, the tapped tab's text stayed white and popped to black at the end of the transition; the phone recording: labels white on the white fill at 60 to 350 ms between taps",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      // (Glass moves its tabs by the liquid glass since Dec 2, which takes every label's colour from the tab itself each frame)
      for (const ui of ["m3"]) {
        await p.evaluate(u => { uiPick(u); quickSection("fullscreen"); setPicker(false); }, ui); await sleep(1500);
        // every frame: each label's darkness against how much of it the moving fill covers
        await p.evaluate(() => { const box = $("tabs"), out = window.__ink = [];
          const lum = c => { const m = /rgba?\(([\d.]+), ([\d.]+), ([\d.]+)/.exec(c); return m ? (0.3 * m[1] + 0.59 * m[2] + 0.11 * m[3]) / 255 : 0; };
          // (read after the frame's own callbacks, as it is painted: inkFollow sets the colours in a frame callback too)
          const f = () => setTimeout(g, 0), g = () => { if (!window.__inkOn) return;
            if (box.classList.contains("gliding")) {
              // the moving fill and the landing copy that takes over from it
              const blobs = [...box.querySelectorAll(".glayer > i")].filter(i => box._glide && (i.parentNode === box._glide.layer || i.parentNode === box._glide.settle)).map(i => ({ r: i.getBoundingClientRect(), o: +getComputedStyle(i).opacity * +getComputedStyle(i.parentNode).opacity })).filter(b => b.r.width > 1);
              box.querySelectorAll(":scope > .tab7 > .ol > .tx:not(.inkc)").forEach(tx => { const R = tx.getBoundingClientRect();
                // what is seen over the label's middle part: the label, and the dark copy's strip there at its strength (list.js inkPrep)
                const cs = [...tx.parentNode.querySelectorAll(".inkc")], n = Math.max(1, cs.length), m = Math.floor(n / 2), c = cs[m];
                const r = cs.length ? { left: R.left + R.width * m / n, right: R.left + R.width * (m + 1) / n, width: R.width / n } : R;
                const cov = r.width ? Math.min(1, blobs.reduce((k, b) => k + Math.max(0, Math.min(b.r.right, r.right) - Math.max(b.r.left, r.left)) / r.width * b.o, 0)) : 0;
                const op = c ? +getComputedStyle(c).opacity : 0, l = lum(getComputedStyle(tx).color) * (1 - op) + (c ? lum(getComputedStyle(c).color) * op : 0);
                out.push({ tab: tx.closest(".tab7").dataset.tab, cov, l }); });
            }
            requestAnimationFrame(f); };
          window.__inkOn = true; requestAnimationFrame(f); });
        const tap = async id => { const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id); await p.touchscreen.tap(xy[0], xy[1]); };
        for (const gap of [60, 120, 200, 350]) for (const [x, y] of [["seekbar", "flyout"], ["fullscreen", "seekbar"]]) { await tap(x); await sleep(gap); await tap(y); await sleep(700); }
        const fr = await p.evaluate(() => { window.__inkOn = false; return window.__ink; });
        const ink = Math.min(...fr.map(x => x.l)), plain = Math.max(...fr.map(x => x.l));
        const bad = fr.filter(x => x.cov > .85 && x.l > ink + .6 * (plain - ink) || x.cov < .15 && x.l < ink + .4 * (plain - ink));
        ok(fr.length > 20, `${ui}: no glide frames were seen (${fr.length})`);
        ok(!bad.length, `${ui}: ${bad.length} label frames had the wrong colour for the fill under them, e.g. ${JSON.stringify(bad.slice(0, 4))}`);
      }
      await ctx.close();
    },
  },
  {
    name: "top-bar-leaves-with-the-screen-on-back",
    report: "Nov 30: the top bar animates with the right timing when a card opens, but not when leaving the card back to the main menu",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { if (pickerOpen) setPicker(false); }); await sleep(900);
      // a swipe Back: the screen's bar parts fade with the slide, not after it
      const r = await p.evaluate(async () => {
        const parts = () => [...document.querySelectorAll(".appbar .secpill, .appbar #btnReset, .appbar .seg")].filter(x => x.offsetWidth);
        const f = () => new Promise(r => requestAnimationFrame(r));
        const before = parts().map(x => +getComputedStyle(x).opacity);
        const sx = () => $("btnSearch").getBoundingClientRect().left, x0 = sx();
        morpheBackStart(0, 0); const ops = [], xs = [];
        for (let i = 1; i <= 8; i++) { morpheBackProgress(i / 16, i * 20); await f(); await f(); ops.push(parts().map((x, j) => +getComputedStyle(x).opacity / before[j]).reduce((a, b) => Math.max(a, b))); xs.push(sx() - x0); }
        morpheBackCancel(); await new Promise(r => setTimeout(r, 600));
        return { n: parts().length, ops, xs, before, after: parts().map((x, j) => +getComputedStyle(x).opacity / before[j]).reduce((a, b) => Math.min(a, b)) };
      });
      ok(r.n > 0, "no bar parts on the screen");
      ok(r.ops.every(v => v <= 1.01), `a bar part grew brighter than its own look during the slide (a greyed Reset lit up): ${JSON.stringify(r.ops)}`);
      ok(r.ops[r.ops.length - 1] < .5 && r.ops[0] > r.ops[r.ops.length - 1], `the bar did not fade with the slide: ${JSON.stringify(r.ops)}`);
      ok(r.after > .99, `cancelled Back left the bar faded: ${JSON.stringify(r)}`);
      ok(r.xs[r.xs.length - 1] > 4 && r.xs[0] < r.xs[r.xs.length - 1], `search did not move toward its menu place with the slide: ${JSON.stringify(r.xs)}`);
      // the whole Back slide: the menu's bar, once it takes over, is where the slide left it (no jump)
      const j = await p.evaluate(async () => {
        const f = () => new Promise(r => requestAnimationFrame(r)), sx = () => $("btnSearch").getBoundingClientRect().left, out = [];
        morpheBackStart(0, 0); for (let i = 1; i <= 4; i++) { morpheBackProgress(i / 10, i * 30); await f(); }
        morpheBack(); for (let i = 0; i < 40; i++) { await f(); out.push(sx()); }
        return out;
      });
      const steps = j.slice(1).map((x, i) => Math.abs(x - j[i])), end = j[j.length - 1];
      ok(Math.max(...steps) < 90 && Math.abs(end - j[j.length - 2]) < 1, `search jumped ${Math.max(...steps).toFixed(1)} px in one frame on Back: ${j.map(x => x.toFixed(0))}`);
      await p.evaluate(() => { const c = document.querySelector('#pickGrid [data-group]'); c && c.click(); }); await sleep(1200);
      // the Back arrow: the screen stays drawn under the menu growing out of the arrow, no empty frame
      const a = await p.evaluate(async () => {
        const ed = document.querySelector(".editor"), out = [], ops = [], xs = [], pill = $("secPill"), x0 = $("btnSearch").getBoundingClientRect().left, rb = +getComputedStyle($("btnReset")).opacity;
        $("btnBack").click();
        for (let i = 0; i < 12; i++) { await new Promise(r => requestAnimationFrame(r)); out.push(getComputedStyle(ed).visibility); ops.push(Math.min(...[pill, $("btnReset"), document.querySelector(".appbar .seg")].map(e => e.offsetWidth ? +getComputedStyle(e).opacity / (e.id === "btnReset" ? Math.max(.01, rb) : 1) : 0))); xs.push($("btnSearch").getBoundingClientRect().left - x0); }
        await new Promise(r => setTimeout(r, 700));
        return { out, ops, xs, end: getComputedStyle(ed).visibility, open: pickerOpen };
      });
      ok(a.open, "the arrow did not open the menu");
      ok(a.out.slice(0, 3).every(v => v === "visible"), `the screen vanished before the menu grew over it: ${a.out}`);
      ok(a.end === "hidden", `the screen stayed drawn under the open menu: ${a.end}`);
      ok(a.ops.some(v => v > .05 && v < .95), `the arrow: the screen's bar parts (icon, Reset, Original/Morphe) went in one step: ${a.ops.map(v => v.toFixed(2))}`);
      const ax = a.xs.slice(1).map((x, i) => Math.abs(x - a.xs[i]));
      ok(Math.max(...ax, Math.abs(a.xs[0])) < 90, `the arrow: search jumped to its menu place: ${a.xs.map(x => x.toFixed(0))}`);
      await ctx.close();
    },
  },
  {
    name: "back-swipe-on-the-app-card-starts-without-restyling-the-page",
    report: "Nov 30: the Back gesture on the App card hitches at its very start (also when swiping slowly); other cards are fine",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
      await p.evaluate(() => document.querySelector('#pickGrid [data-group="g_app"]').click()); await sleep(1400);
      const r = await p.evaluate(async () => {
        const f = () => new Promise(r => requestAnimationFrame(r)), root = document.documentElement, sr = $("btnSearch"), o = $("barOrd"), bar = document.querySelector(".appbar");
        // where the menu itself puts search and the Reset order (measured once, with the swipe not running)
        const had = ["menupage", "pickopen"].map(c => root.classList.contains(c));
        root.classList.add("menupage", "pickopen"); const b = bar.getBoundingClientRect(), off = $("barOff"), want = { s: sr.getBoundingClientRect().left, o: o.getBoundingClientRect(), f: off.getBoundingClientRect(), b };
        root.classList.toggle("menupage", had[0]); root.classList.toggle("pickopen", had[1]); void root.offsetWidth;
        // (peekback, the one class every card's Back has always set, is allowed; trying the menu's layout on the
        // page, html.menupage and pickopen, also hid and showed the whole screen, which then painted again)
        const mo = new MutationObserver(() => {}); mo.observe(root, { attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        morpheBackStart(0, 0); const cls = v => new Set((v || "").split(/\s+/).filter(Boolean)), atStart = [];
        mo.takeRecords().forEach((m, i, l) => { const a = cls(m.oldValue), b = cls(i + 1 < l.length ? l[i + 1].oldValue : root.className);
          [...a].filter(c => !b.has(c)).concat([...b].filter(c => !a.has(c))).filter(c => c !== "peekback").forEach(c => atStart.push(c)); }); morpheBackProgress(1, 9999); await f(); await f();
        const got = { s: sr.getBoundingClientRect().left, o: o.getBoundingClientRect(), f: off.getBoundingClientRect(), fo: +getComputedStyle(off).opacity };
        morpheBackCancel(); await new Promise(r => setTimeout(r, 600)); mo.disconnect();
        return { atStart, ds: got.s - want.s, dox: got.o.left - want.o.left, doy: (got.o.top + got.o.height / 2) - (want.o.top + want.o.height / 2), ow: want.o.width,
          dfx: got.f.left - want.f.left, dfy: (got.f.top + got.f.height / 2) - (want.f.top + want.f.height / 2), fw: want.f.width, fo: got.fo };
      });
      ok(r.atStart.length === 0, `Back's first frame changed the page's own classes, which restyles every row of a long screen (the hitch): ${r.atStart.join(", ")}`);
      ok(r.ow > 0, "the Reset order is not in the menu's bar");
      ok(Math.abs(r.ds) < 1.5, `at the end of the swipe search is ${r.ds.toFixed(1)} px off its place in the menu`);
      ok(Math.abs(r.dox) < 1.5 && Math.abs(r.doy) < 1.5, `at the end of the swipe the Reset order is ${r.dox.toFixed(1)}, ${r.doy.toFixed(1)} px off its place in the menu`);
      /* Disable redesign moved into the menu's bar (Nov 30): it fades in at its place there with the swipe */
      ok(r.fw > 0 && r.fo > .9 && Math.abs(r.dfx) < 1.5 && Math.abs(r.dfy) < 1.5, `at the end of the swipe Disable redesign is ${r.dfx.toFixed(1)}, ${r.dfy.toFixed(1)} px off its place in the menu (opacity ${r.fo})`);
      await ctx.close();
    },
  },
  {
    name: "scrolling-the-long-main-menu-keeps-its-glass",
    report: "Nov 30 (Max, phone): scrolling the main page with Group screens into tabs off flashes text and controls, like the flash fixed before (a lens put on or taken off drops a toggle's words and thumb for a frame)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); }); await sleep(900);
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
      await p.evaluate(() => { const t = document.querySelector("#pickGrid [data-group-toggle]"); if (t.getAttribute("aria-checked") === "true") t.click(); }); await sleep(1200);
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); $("picker").scrollTop = 0; }); await sleep(1000);
      const r = await p.evaluate(async () => {
        const pk = $("picker"), f = () => new Promise(r => requestAnimationFrame(r)), seen = [];
        const key = () => [...lensOn].filter(e => pk.contains(e)).map(e => e.className).sort().join(",");
        const room = pk.scrollHeight - pk.clientHeight; let prev = key(); const first = prev;
        let on = true; (async () => { while (on) { const k = key(); if (k !== prev) { seen.push(`at ${Math.round(pk.scrollTop)}: [${k}]`); prev = k; } await f(); } })();
        for (const [a, b] of [[0, room], [room, 0], [0, room / 2], [room / 2, 0]]) { for (let i = 1; i <= 20; i++) { pk.scrollTop = a + (b - a) * i / 20; await f(); } await new Promise(r => setTimeout(r, 600)); }
        on = false; return { room, first, seen, gt: $("phone").dataset.gt, grouped: document.querySelector("#pickGrid [data-group-toggle]").getAttribute("aria-checked") };
      });
      ok(r.gt === "2" && r.grouped === "false", `setup: ${JSON.stringify(r)}`);
      ok(r.room > 100, `setup: the menu does not scroll (${r.room})`);
      ok(!r.seen.length, `the menu's glass changed as it scrolled (each change drops a toggle's words and thumb for a frame on the phone): ${r.seen.join("; ")}`);
      ok(r.first.length > 0, "the menu's toggles have no glass at all");
      await ctx.close();
    },
  },
  {
    name: "scrolling-any-page-never-changes-the-glass",
    report: "Nov 30 (Max, phone): scrolling search results flashes text again, and the same text and control flash shows on other pages of the redesign: a lens put on or taken off as parts scroll in or out, or as the top bar slides back, drops their words for a frame",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); }); await sleep(900);
      const scroll = () => p.evaluate(async () => {
        const sc = $("scroller"), f = () => new Promise(r => requestAnimationFrame(r)), seen = [];
        const ids = new WeakMap(); let nid = 0; const id = e => { if (!ids.has(e)) ids.set(e, ++nid); return ids.get(e); };
        const name = e => String(e.className || e.tagName).split(" ")[0] + "#" + id(e) + ":" + (e.firstChild && e.firstChild.textContent || "").replace(/\s+/g, " ").trim().slice(0, 12);
        const key = () => [...lensOn].map(name).sort().join("|");
        const room = sc.scrollHeight - sc.clientHeight; let prev = key(), on = true, deals = 0;
        const real = liquidSync; window.liquidSync = (...a) => { deals++; return real(...a); };
        (async () => { while (on) { const k = key(); if (k !== prev) { seen.push(`[${prev}] -> [${k}] at ${Math.round(sc.scrollTop)}`); prev = k; } await f(); } })();
        // down and back up again, the top bar sliding away and back (barFollow follows the scroll events)
        for (const [a, c] of [[0, room], [room, 0]]) { for (let i = 1; i <= 30; i++) { sc.scrollTop = a + (c - a) * i / 30; await f(); } await new Promise(r => setTimeout(r, 700)); }
        on = false; window.liquidSync = real; return { room, seen, deals };
      });
      const bad = [];
      await p.evaluate(() => setSearch(true)); await sleep(600);
      await p.evaluate(() => { const q = $("q"); q.value = "button"; q.dispatchEvent(new Event("input", { bubbles: true })); q.blur(); }); await sleep(1200);
      const s = await scroll();
      if (s.room < 1000) bad.push(`setup: search results do not scroll (${s.room})`);
      if (s.deals > 2) bad.push(`search results: the glass was dealt ${s.deals} times during one scroll (a class written at every frame)`);
      if (s.seen.length) bad.push(`search results: ${s.seen[0]}`);
      await p.evaluate(() => setSearch(false)); await sleep(800);
      for (const id of await p.evaluate(() => GROUPS.flatMap(g => g.tabs.map(t => t[0])))) {
        await p.evaluate(id => { setPicker(false); quickSection(id); }, id); await sleep(800);
        await p.waitForFunction(() => !document.querySelector(".gliding, .inkc")); await sleep(600); // the tab change itself is over
        const r = await scroll(); if (r.seen.length) bad.push(`${id}: ${r.seen[0]}`);
      }
      ok(!bad.length, `the glass changed while scrolling (${bad.length} pages): ${bad.slice(0, 5).join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "main-menu-has-no-title-and-no-rule-under-its-bar",
    report: "Nov 30: remove the light grey line between the main menu's top bar and the cards (it lingered when the top two cards opened), and the Visual settings title",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(t => uiPick(t), theme); await sleep(1200);
        await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
        const r = await p.evaluate(() => { const pk = $("picker"), cs = getComputedStyle(pk), t = document.querySelector(".menutitle");
          return { shadow: cs.boxShadow, border: cs.borderBottomWidth, title: t ? t.textContent.trim() : "" }; });
        ok(r.title === "", `${theme}: the main menu still has the title "${r.title}"`);
        ok((r.shadow === "none" || !/inset/.test(r.shadow)) && parseFloat(r.border || 0) === 0, `${theme}: a rule is still drawn under the main menu's bar: ${JSON.stringify(r)}`);
        await ctx.close();
      }
    },
  },
  {
    name: "growing-preview-stays-inside-its-frame",
    report: "Nov 30: switching from Fullscreen to Player menu, the text of the tab row lingered and clipped over the live preview (the phone: the preview's text was drawn through the tab row for about 80 ms)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const pairs = [["fullscreen", "flyout"], ["flyout", "fullscreen"], ["player", "flyout"], ["flyout", "player"]];
      let grew = 0;
      for (const [a, b] of pairs) {
        await p.evaluate(a => { quickSection(a); setPicker(false); }, a); await sleep(1300);
        const r = await p.evaluate(async b => {
          const box = document.querySelector(".stagebox"), tabs = $("tabs"), h0 = box.offsetHeight, out = { hits: [], h0, frames: 0 };
          tabs.querySelector(`[data-tab="${b}"]`).click();
          const t0 = performance.now();
          while (performance.now() - t0 < 700) {
            await new Promise(r => requestAnimationFrame(r));
            if (!box.getAnimations().length) continue; out.frames++;
            // (the preview's own parts take no touches, so this is measured, not hit-tested)
            const bx = box.getBoundingClientRect(), tr = tabs.getBoundingClientRect(), cut = /clip|hidden/.test(getComputedStyle(box).overflow);
            const over = Math.max(...[$("stage"), $("canvas")].map(e => e.getBoundingClientRect().bottom)) - bx.bottom;
            if (over > 1 && bx.bottom + over > tr.top && !cut) out.hits.push(Math.round(over));
          }
          out.h1 = box.offsetHeight; return out;
        }, b);
        if (r.h1 > r.h0 + 2 && r.frames) grew++;
        ok(!r.hits.length, `${a} to ${b}: the preview was drawn over the tab row in ${r.hits.length} frame(s) while its frame grew (${r.h0} to ${r.h1} px)`);
      }
      ok(grew > 0, "no switch grew the preview, nothing was checked");
      await ctx.close();
    },
  },
  {
    name: "glass-backdrop-stays-behind-the-preview",
    report: "Nov 26: opening SponsorBlock showed a hard-edged green block behind the tabs, gone after Behaviour and back",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1200);
      for (const g of ["g_playback", "g_feed", "g_player"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1000);
        const r = await p.evaluate(() => { const ph = $("phone"), pr = ph.getBoundingClientRect(), k = pr.width / ph.offsetWidth;
          return { got: getComputedStyle(ph).getPropertyValue("--g-art-x").trim(), want: Math.round(($("stick").getBoundingClientRect().left - pr.left) / k - ph.clientLeft) }; });
        ok(Math.abs(parseFloat(r.got) - r.want) <= 1, `${g}: the preview's copy of the glass backdrop is placed for ${r.got}, but the preview sits at ${r.want}px`);
      }
      await ctx.close();
    },
  },
  {
    name: "top-bar-and-list-follow-only-the-finger",
    report: "Nov 25/26: scrolling down or up hid and showed the top bar on one swipe; the list stuttered and text doubled up",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 600; }); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 300, y }] });
      // a swipe down; halfway, a card above the screen grows and the page keeps what you read in place (as
      // scroll anchoring does: the card's growth is added to the scroll position in the same frame)
      await p.evaluate(() => { const sc = $("scroller"), top = sc.getBoundingClientRect().top + sc.clientHeight / 2;
        const ref = [...document.querySelectorAll("#list [data-row]")].find(r => r.getBoundingClientRect().top > top);
        const out = window.__sw = { shows: 0, back: 0, ref, last: ref.getBoundingClientRect().top, hid: $("app").classList.contains("barhidden") };
        const f = () => { const y = ref.getBoundingClientRect().top, h = $("app").classList.contains("barhidden"); if (y > out.last + 2) out.back = Math.max(out.back, y - out.last); if (out.hid && !h) out.shows++; out.last = y; out.hid = h; if (!out.stop) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await tp("touchStart", 800);
      for (let i = 1; i <= 24; i++) {
        await tp("touchMove", 800 - i * 12); await sleep(16);
        if (i === 12) await p.evaluate(() => { const sc = $("scroller"), st = sc.getBoundingClientRect().top + $("stick").offsetHeight;
          const above = [...document.querySelectorAll("#list [data-row]")].filter(r => r.getBoundingClientRect().bottom < st - 20).pop(); above.style.paddingBottom = "90px"; sc.scrollTop += 90; });
      }
      await sleep(60); const s = await p.evaluate(() => { window.__sw.stop = true; const o = window.__sw; return { shows: o.shows, back: o.back, hid: $("app").classList.contains("barhidden") }; });
      await tp("touchEnd"); await sleep(600);
      ok(s.hid, "setup: the top bar did not hide on the swipe down");
      ok(!s.shows, "the top bar came back during a swipe down (the page's own adjustment read as scrolling up)");
      ok(s.back < 3, `the list jumped back ${Math.round(s.back)}px under the finger during a swipe down`);
      // a finger that rolls back a little as it lifts: the list does not fling back the other way
      await tp("touchStart", 800); for (let i = 1; i <= 15; i++) { await tp("touchMove", 800 - i * 18); await sleep(16); }
      await sleep(90); const y0 = await p.evaluate(() => $("scroller").scrollTop);
      for (let i = 1; i <= 4; i++) { await tp("touchMove", 530 + i * 3); await sleep(8); }
      const y1 = await p.evaluate(() => $("scroller").scrollTop); await tp("touchEnd"); await sleep(700);
      const y2 = await p.evaluate(() => $("scroller").scrollTop);
      ok(y1 - y2 < 2, `after a finger rolled back ${Math.round(y0 - y1)}px as it lifted, the list flung back another ${Math.round(y1 - y2)}px`);
      await ctx.close();
    },
  },
  {
    name: "hiding-the-top-bar-restyles-little",
    report: "Nov 26: stutters while scrolling; every top bar hide or show restyled the whole page (~650 elements) mid-swipe",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1000);
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      const cdp = await ctx.newCDPSession(p), ev = []; cdp.on("Tracing.dataCollected", d => ev.push(...d.value));
      const done = new Promise(r => cdp.once("Tracing.tracingComplete", r));
      await cdp.send("Tracing.start", { categories: "devtools.timeline", transferMode: "ReportEvents" });
      await p.evaluate(() => { for (let i = 0; i < 4; i++) { void document.body.offsetHeight; $("app").classList.toggle("barhidden"); getComputedStyle($("list")).color; void document.body.offsetHeight; } });
      await cdp.send("Tracing.end"); await done;
      const n = Math.max(0, ...ev.filter(e => e.name === "UpdateLayoutTree").map(e => (e.args && e.args.elementCount) || 0));
      ok(n < 200, `hiding or showing the top bar restyled ${n} elements`);
      await ctx.close();
    },
  },
  {
    name: "swipe-start-shows-no-hold-flash",
    report: "Nov 26: ghost text flashing while scrolling (a swipe that began slowly popped a quarter of the hold, and of a hidden part in the preview, into view)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      // (a scroll lets the preview above the list settle first: the row is read where it ends up)
      await p.evaluate(() => document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]').scrollIntoView({ block: "center" })); await sleep(600);
      const xy = await p.evaluate(() => { const q = document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]').getBoundingClientRect(); return [q.x + q.width * .3, q.y + q.height / 2]; });
      // how far the hold has run in the first frame it shows
      await p.evaluate(() => { const r = document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]');
        new MutationObserver((ms, o) => { if (!r.classList.contains("pressing")) return; o.disconnect();
          requestAnimationFrame(() => { const a = r.getAnimations({ subtree: true }).find(x => x.animationName === "bar"); window.__hold = a ? a.effect.getComputedTiming().progress : -1; }); }).observe(r, { attributes: true, attributeFilter: ["class"] }); });
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: xy[0], y }] });
      await tp("touchStart", xy[1]); await sleep(250);
      const pr = await p.evaluate(() => window.__hold);
      await tp("touchEnd"); await sleep(300);
      ok(pr !== undefined && pr >= 0, "setup: holding still did not show the hold");
      ok(pr < .12, `the hold line shows already ${Math.round(pr * 100)}% of the way in on its first frame (it pops in when a swipe begins slowly)`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-grows-from-its-own-edges",
    report: "Nov 26 evening: the top two cards began their pop-in at the top edge of the main menu instead of the card's own top edge",
    async run() {
      for (const grouped of [true, false]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        if (!grouped) { await p.evaluate(() => { grouped = false; renderBar(); }); await sleep(600); }
        const n = await p.evaluate(() => document.querySelectorAll("#pickGrid .pick").length), bad = [];
        for (let i = 0; i < n; i += grouped ? 1 : 3) {
          if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
          const c = await p.evaluate(i => { const e = document.querySelectorAll("#pickGrid .pick")[i]; e.scrollIntoView({ block: "nearest" }); const r = e.getBoundingClientRect();
            return { x: r.x + r.width / 2, y: r.y + r.height / 2, r: [r.left, r.top, r.right, r.bottom], name: (e.dataset.group || e.dataset.sec) }; }, i);
          if (c.r[1] < 60 || c.r[3] > 900) continue; // (scrolled under the bar: not tappable as it is)
          await p.touchscreen.tap(c.x, c.y); await sleep(20);
          // the growth's first frame (it waits there for the new screen to be drawn)
          const g = await p.evaluate(() => { const ed = document.querySelector(".editor"), a = ed.getAnimations().find(x => x === ed._grow); if (!a) return null;
            // (the card's shape: the screen's own box, cut by its content's clip, #scroller, which moves with the growth's
            // twin animations a._clip and a._inner; the window is where the two meet, less any clip-path on either)
            const tw = [a, a._clip, a._inner].filter(Boolean); tw.forEach(x => { x.pause(); x.currentTime = 0; });
            const inset = (el, b) => { const k = b.height / el.offsetHeight || 1, cs = getComputedStyle(el).clipPath;
              const v = ((/inset\(([^)]*?)(?: round|\))/.exec(cs) || [])[1] || "0").trim().split(/\s+/).map(parseFloat), q = [v[0], v[1] ?? v[0], v[2] ?? v[0], v[3] ?? v[1] ?? v[0]];
              return [b.left + q[3] * k, b.top + q[0] * k, b.right - q[1] * k, b.bottom - q[2] * k]; };
            const e1 = inset(ed, ed.getBoundingClientRect()), e2 = inset($("scroller"), $("scroller").getBoundingClientRect());
            tw.forEach(x => x.play()); return [Math.max(e1[0], e2[0]), Math.max(e1[1], e2[1]), Math.min(e1[2], e2[2]), Math.min(e1[3], e2[3])]; });
          await sleep(900);
          if (!g) { bad.push(`${c.name}: no growth`); continue; }
          const off = Math.max(...g.map((v, j) => Math.abs(v - c.r[j])));
          if (off > 3) bad.push(`${c.name}: starts ${Math.round(off)}px off the card (top ${Math.round(g[1])} vs ${Math.round(c.r[1])}, bottom ${Math.round(g[3])} vs ${Math.round(c.r[3])})`);
        }
        await ctx.close();
        ok(!bad.length, (grouped ? "grouped menu: " : "plain menu: ") + bad.join("; "));
      }
    },
  },
  {
    name: "drag-and-drop-settles-in-a-corner",
    report: "Nov 28: Drag and drop's animation doesn't actually snap to a corner, as the description says",
    async run() {
      const { p, ctx } = await open("index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_miniplayer_disable_drag_and_drop"); }); await sleep(2900);
      const r = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev")].map(d => { const m = d.querySelector(".mp2"); if (!m) return null; const k = d.getBoundingClientRect().width / d.clientWidth, a = d.getBoundingClientRect(), b = m.getBoundingClientRect();
        return { l: (b.left - a.left) / k - d.clientLeft, t: (b.top - a.top) / k - d.clientTop, r: (a.right - b.right) / k - d.clientLeft, b: (a.bottom - b.bottom) / k - d.clientTop }; }));
      ok(r.length === 2 && r.every(Boolean), `setup: expected two phones with a miniplayer, got ${JSON.stringify(r)}`);
      const corner = q => Math.min(q.l, q.r) <= 12 && Math.min(q.t, q.b) <= 12, home = q => q.r <= 12 && q.b <= 40;
      ok(r.some(q => corner(q) && !home(q)), `no phone shows the miniplayer let go in a corner of the screen: ${r.map(q => `left ${Math.round(q.l)} top ${Math.round(q.t)}`).join(" / ")}`);
      ok(r.some(home), "the phone with drag and drop off should keep the miniplayer in its corner");
      await ctx.close();
    },
  },
  {
    name: "prevents-descriptions-read-as-allows",
    report: "Nov 28: remove the \"Off\" tag from Drag and drop and Horizontal drag gesture",
    async run() {
      const { p, ctx } = await open("index.html");
      const r = await p.evaluate(() => { design = "clean"; return ["morphe_miniplayer_disable_drag_and_drop", "morphe_miniplayer_disable_horizontal_drag", "morphe_disable_notification_media_seekbar"].map(k => [k, summaryFor(k)]); });
      // (Dec 4, review 1 of the clean design words: Max approved words for these three that name what On keeps, in
      // place of "Allows ..."; the guard stays: no Off tag, no "Prevents" under the On of the toggle)
      for (const [k, t] of r) ok(!/^Off:/.test(t) && !/^prevents\b/i.test(t) && /^(Allows |Dragging |Closing )/.test(t), `${k}: the description reads "${t}"`);
      await ctx.close();
    },
  },
  {
    name: "morphe-design-uses-manager-colours",
    report: "Nov 28: the Morphe design's colours should match exactly what Morphe Manager uses",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        await p.evaluate(() => { uiPick("m3"); setPicker(false); quickSection("miniplayer"); }); await sleep(1200);
        const c = await p.evaluate(() => { const g = (sel, pr) => { const e = document.querySelector(sel); return e ? getComputedStyle(e)[pr] : "none"; };
          return { bar: g(".appbar", "backgroundColor"), card: g("#list .group > .row", "backgroundColor"), edge: g("#list .group > .row", "boxShadow"), title: g("#list .row .ttl", "color"), sum: g("#list .row .sum", "color"), primary: getComputedStyle($("phone")).getPropertyValue("--m-primary").trim() }; });
        // (Dec 1: Max picked "All designs follow YouTube": the page takes the theme's colour, Pure black by default,
        // and Manager's cards are drawn from it with a little of the accent, as Manager's cardFill is)
        const want = { bar: "rgb(0, 0, 0)", card: "rgb(36, 38, 42)", title: "rgb(227, 226, 230)", sum: "rgb(195, 198, 207)" };
        for (const [k, v] of Object.entries(want)) ok(c[k] === v, `${page}: ${k} is ${c[k]}, Manager draws ${v}`);
        ok(/rgb\(89, 92, 96\)/.test(c.edge), `${page}: cards have no Manager edge (${c.edge})`);
        ok(/^#a4c9ff$/i.test(c.primary), `${page}: primary is ${c.primary}`);
        await ctx.close();
      }
    },
  },
  {
    name: "designs-follow-youtube-light-and-dark",
    report: "Dec 1: the redesign does not follow my YouTube accent colours: my YouTube looks stock (light), but the redesign is dark/black (Max picked: all designs follow YouTube)",
    async run() {
      const lum = c => { const m = /(\d+), (\d+), (\d+)/.exec(c); return m ? (0.2126 * m[1] + 0.7152 * m[2] + 0.0722 * m[3]) / 255 : -1; };
      const look = f => f.evaluate(async () => {
        const out = {}, wait = ms => new Promise(r => setTimeout(r, ms)), g = (sel, pr) => { const e = document.querySelector(sel); return e ? getComputedStyle(e)[pr] : "none"; };
        setPicker(false); quickSection("miniplayer"); await wait(900);
        for (const t of ["yt", "m3", "glass"]) {
          uiPick(t); await wait(500);
          const ph = $("phone"), cs = getComputedStyle(ph);
          out[t] = { lite: ph.classList.contains("lite"), bg: cs.getPropertyValue("--m-bg").trim(), ytbg: cs.getPropertyValue("--yt-bg").trim(), title: g("#list .row .ttl", "color"), icon: g("#btnSearch .ico, #btnSearch svg", "fill"), primary: cs.getPropertyValue("--m-primary").trim() };
        }
        setPref("morphe_theme_color_light", "MATERIAL_YOU_PRIMARY"); setPref("morphe_theme_color_dark", "MATERIAL_YOU_PRIMARY"); commit(); await wait(300);
        out.you = getComputedStyle($("phone")).getPropertyValue("--m-primary").trim();
        return out;
      });
      // the web preview and the App view with YouTube light (Device, on a computer set to light; or chosen)
      for (const [page, opts] of [["index.html", { light: true }], ["appview.html", { light: true }]]) {
        const { p, f, ctx } = await open(page, opts); const r = await look(f);
        for (const t of ["yt", "m3", "glass"]) {
          const x = r[t];
          ok(x.lite, `${page} ${t}: YouTube is light but the editor has no light look`);
          if (t !== "glass") ok(x.bg === "#ffffff", `${page} ${t}: the page takes the Light theme colour (White), not ${x.bg}`);
          ok(lum(x.title) < .3, `${page} ${t}: setting titles are not dark on the light page (${x.title})`);
          ok(lum(x.icon) < .3, `${page} ${t}: the top bar's icons are not dark (${x.icon})`);
          ok(x.ytbg === "#000000", `${page} ${t}: the YouTube pictures keep YouTube's dark colour (${x.ytbg})`);
        }
        ok(r.you && r.you !== r.yt.primary && r.you !== r.glass.primary, `${page}: a Material You theme does not colour the accent (${r.you})`);
        await ctx.close();
      }
      // dark stays dark, and the app's own answer wins over the device's (WebEditorDialog state().ytDark)
      { const { f, ctx } = await open("index.html"); const r = await look(f);
        for (const t of ["yt", "m3", "glass"]) ok(!r[t].lite && lum(r[t].title) > .6, `index.html ${t}: YouTube dark, yet the editor is light (${r[t].title})`);
        await ctx.close(); }
      { const ctx = await browser.newContext({ viewport: { width: 412, height: 896 }, colorScheme: "dark" }); const p = await ctx.newPage();
        await routeFonts(p);
        await p.addInitScript(() => { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); window.__ytDark = false; });
        await p.goto(BASE + "app/index.html"); await sleep(2000);
        const lite = await p.evaluate(() => $("phone").classList.contains("lite"));
        ok(lite, "app: YouTube said light (ytDark false) on a dark phone, but the editor stayed dark");
        await ctx.close(); }
    },
  },
  {
    name: "outlines-follow-the-parts-shape",
    report: "Nov 28: Action bar: the green outline doesn't curve to the element, rounded elements get a rounded-square outline; for all UI elements",
    async run() {
      const { p, ctx } = await open();
      // the ring's corner radius against the shape it surrounds: half the height for a pill or a round button
      const ring = k => p.evaluate(async k => {
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900));
        const e = document.querySelector(`#stage [data-k="${k}"]`); if (!e) return null;
        const fit = e.classList.contains("fit"), st = getComputedStyle(e, fit ? "::before" : null), r = e.getBoundingClientRect();
        const h = fit ? r.height - parseFloat(e.style.getPropertyValue("--ft")) - parseFloat(e.style.getPropertyValue("--fb")) : r.height;
        const w = fit ? r.width - parseFloat(e.style.getPropertyValue("--fl")) - parseFloat(e.style.getPropertyValue("--fr")) : r.width;
        return { rad: parseFloat(st.borderTopLeftRadius), half: Math.min(w, h) / 2, glow: getComputedStyle(e, "::after").borderTopLeftRadius };
      }, k);
      const want = { morphe_hide_channel_bar: "the channel pill", morphe_hide_channel_profile_subscribe_button: "the Subscribe pill", morphe_hide_like_dislike_button: "the Like and Dislike pill", morphe_hide_cast_button: "the round Cast button", morphe_hide_autoplay_button: "the Autoplay switch" };
      const bad = [];
      for (const [k, what] of Object.entries(want)) {
        const r = await ring(k);
        if (!r) { bad.push(`${k}: not in the preview`); continue; }
        if (r.rad < r.half * .85) bad.push(`${what} (${k}): ring corners ${r.rad}px on a ${(r.half * 2).toFixed(0)}px tall shape`);
      }
      ok(!bad.length, "the outline doesn't follow the part's shape:\n       " + bad.join("\n       "));
      await ctx.close();
    },
  },
  {
    name: "hidden-parent-locks-what-it-contains",
    report: "Nov 28: Action bar > Subscribe button does not work when Channel and Subscribe button is hidden; Join button appears as if it were in the Action bar; Channel bar being hidden just hides the profile picture",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_channel_profile_subscribe_button"); await new Promise(r => setTimeout(r, 700));
        const out = {};
        setPref("morphe_hide_channel_profile_button", true); commit();
        out.subLocked = !parentsOk("morphe_hide_channel_profile_subscribe_button");
        setPref("morphe_hide_channel_profile_button", false); setPref("morphe_hide_channel_bar", true); commit();
        out.profLocked = !parentsOk("morphe_hide_channel_profile_button");
        // Hide channel bar removes the whole channel element: avatar, name and Subscribe
        const sub = document.querySelector('#stage [data-k="morphe_hide_channel_profile_subscribe_button"]');
        out.subShown = !!(sub && sub.getClientRects().length);
        setPref("morphe_hide_channel_bar", false); setPref("morphe_hide_join_membership_button", false); commit();
        const join = document.querySelector('#stage [data-k="morphe_hide_join_membership_button"]');
        out.joinInChannel = !!(join && join.closest('[data-k="morphe_hide_channel_profile_button"]') && join.closest('[data-k="morphe_hide_channel_profile_subscribe_button"]'));
        return out;
      });
      ok(r.subLocked, "Subscribe button is not locked while Channel and Subscribe button is hidden");
      ok(r.profLocked, "Channel and Subscribe button is not locked while Channel bar is hidden");
      ok(!r.subShown, "Hide channel bar left the Subscribe button (and name) in the preview");
      ok(r.joinInChannel, "the Join button is not part of the channel element next to Subscribe");
      await ctx.close();
    },
  },
  {
    name: "feed-like-badge-fits-its-thumbnail",
    report: "Nov 28: Feed thumbnail like position: black pill 10% smaller, elements centred in it, a larger YouTube window so the pill's place reads clearly",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_ryd_feed_counts_position"); await new Promise(r => setTimeout(r, 1600));
        const b = document.querySelector("#canvas .fb7"); if (!b) return null;
        const th = b.closest(".th7"), dev = b.closest(".dev"), q = b.getBoundingClientRect(), t = th.getBoundingClientRect(), d = dev.getBoundingClientRect();
        const dur = [...th.querySelectorAll(":scope > span")].find(s => /12:04/.test(s.textContent)).getBoundingClientRect();
        const row = b.firstElementChild.getBoundingClientRect(), k = d.width / dev.offsetWidth;
        return { fs: parseFloat(getComputedStyle(b).fontSize), ratio: t.width / t.height, full: (t.width / k) / dev.clientWidth, over: q.right - dur.left, side: Math.abs((row.left - q.left) - (q.right - row.right)) / k };
      });
      ok(r, "no like badge drawn");
      ok(r.fs <= 4.55, `the badge text is ${r.fs}px (10% smaller than 5px is 4.5px)`);
      ok(r.ratio > 1.7 && r.full > .99, `the thumbnail is ${r.ratio.toFixed(2)}:1 and ${(r.full * 100).toFixed(0)}% of the screen wide`);
      ok(r.over < 0, `the badge runs ${r.over.toFixed(1)}px into the duration badge`);
      ok(r.side < .6, `the badge's contents are ${r.side.toFixed(1)}px off its middle`);
      await ctx.close();
    },
  },
  {
    name: "story-hands-sized-per-story",
    report: "Nov 28: Rolling number animations: finger icon 20% smaller; Open system share sheet: finger icon 10% smaller",
    async run() {
      const { p, ctx } = await open();
      const size = k => p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); const d = document.querySelector("#canvas .dev"); return d ? [parseFloat(d.style.getPropertyValue("--fz7")), ...DEV_SIZE[d.classList.contains("land") ? "land" : "port"]] : null; }, k);
      for (const [k, f] of [["morphe_disable_rolling_number_animations", .8], ["morphe_open_system_share_sheet", .9]]) {
        const s = await size(k); ok(s, `${k}: no phone`);
        const base = Math.min(40, Math.min(s[1], s[2]) * .3);
        ok(Math.abs(s[0] - base * f) < .2, `${k}: hand ${s[0]}px, want ${(base * f).toFixed(1)}px (${f * 100}% of ${base.toFixed(1)}px)`);
      }
      await ctx.close();
    },
  },
  {
    name: "discretion-dialog-tap-lands-on-its-button",
    report: "Nov 28: Remove viewer discretion dialog: the area to press is faded, and the finger spawns at the wrong part instead of pressing I understand",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        stopScenario(); setPicker(false); goToSetting("morphe_remove_viewer_discretion_dialog");
        const t0 = performance.now(); let hit = null;
        while (performance.now() - t0 < 4000 && !hit) {
          await new Promise(r => requestAnimationFrame(r));
          const f = document.querySelector("#canvas .dev #scFinger.tap");
          if (f) { const dev = f.closest(".dev"), b = dev.querySelector(".ok7").getBoundingClientRect(), q = f.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / dev.offsetWidth, band = devBand(dev);
            hit = { inside: q.left >= b.left - 1 && q.left <= b.right + 1 && q.top >= b.top - 1 && q.top <= b.bottom + 1, below: (b.bottom - d.top) / k - band[1] }; }
        }
        return hit;
      });
      ok(r, "the hand never tapped");
      ok(r.inside, "the hand tapped outside the I understand button");
      ok(r.below <= 0, `the I understand button reaches ${r.below.toFixed(0)}px into the faded cut`);
      await ctx.close();
    },
  },
  {
    name: "comparisons-keep-their-place-as-the-preview-resizes",
    report: "Nov 28: Remove viewer discretion dialog: on the second loop the preview moves up when it should stay put; may happen everywhere, bug pass",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("watch"); }); await new Promise(r => setTimeout(r, 400));
      const keys = await p.evaluate(() => Object.keys(SCN).filter(k => PREF[k]));
      const bad = [];
      for (const k of keys) {
        const r = await p.evaluate(async k => {
          stopScenario(); pairMemo = null; playScenario(k); await new Promise(r => setTimeout(r, 120));
          const top = () => { const d = document.querySelector("#canvas .scbox"); return d ? d.getBoundingClientRect().top : null; };
          if (scTurns) return null; // a story that turns a phone stays in the middle (its turn sweeps past both ends) and is laid out again mid-story anyway
          const c = $("canvas"), a = top();
          // the preview area still opening (or closing) while a round is on screen: the canvas grows
          c.style.bottom = "-60px"; await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)));
          const b = top(); c.style.bottom = ""; return a === null ? null : b - a;
        }, k);
        if (r !== null && Math.abs(r) > 1) bad.push(`${k}: moved ${r.toFixed(0)}px`);
      }
      await p.evaluate(() => stopScenario());
      ok(keys.length > 100, `setup: only ${keys.length} comparisons found`);
      ok(!bad.length, `${bad.length} comparison(s) move when the preview's height changes:\n       ` + bad.slice(0, 12).join("\n       "));
      await ctx.close();
    },
  },
  {
    name: "wheel-flashes-only-on-first-press",
    report: "Nov 28: at the end of the wheel animation the UI element flashes green every time; for sliders the flash must happen only on the first press or a press on the setting's card, not after every adjustment",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_caption_scale", wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); goToSetting(k); await wait(1800);
        let n = 0; const mo = new MutationObserver(ms => ms.forEach(m => { if (m.target.classList && m.target.classList.contains("flash") && !(m.oldValue || "").includes("flash")) n++; }));
        mo.observe(document.getElementById("app"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        const wh = () => document.querySelector(`#list .wheel[data-wheel="${k}"]`);
        const press = el => { const b = el.getBoundingClientRect(), o = { bubbles: true, pointerId: 7, clientX: b.left + b.width / 2, clientY: b.top + b.height / 2, button: 0, isPrimary: true, pointerType: "touch" }; el.dispatchEvent(new PointerEvent("pointerdown", o)); el.dispatchEvent(new PointerEvent("pointercancel", o)); };
        const out = {};
        // a turn that comes to rest, then a second press on the same wheel
        wheelGlide(wh(), Number(wh().dataset.pos) + 2); await wait(1200);
        press(wh()); await wait(700);
        out.adjust = n;
        // pressing the wheel of a setting that is not selected yet: its first press flashes
        setPicker(false); goToSetting("morphe_hide_captions_button"); await wait(1800); n = 0;
        setPicker(false); quickSection("captions"); await wait(600);
        const w2 = wh(); if (w2) { w2.scrollIntoView({ block: "center" }); await wait(300); press(w2); await wait(900); }
        out.first = w2 ? n : -1; mo.disconnect();
        return out;
      });
      ok(r.adjust === 0, `the preview flashed ${r.adjust} time(s) after the wheel came to rest or was pressed again`);
      ok(r.first !== -1, "setup: the wheel was not in the list");
      ok(r.first > 0, "the first press on the wheel did not flash its part");
      await ctx.close();
    },
  },
  {
    name: "wheel-fills-its-card-height",
    report: "Nov 28 (14:15): revert the 20% shorter wheels; a wheel runs the full height of its card again",
    async run() {
      const { p, ctx } = await open();
      const m = k => p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); const w = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!w) return null; return [w.getBoundingClientRect().height, w.parentElement.getBoundingClientRect().height]; }, k);
      for (const k of ["morphe_caption_scale", "morphe_enhanced_ambient_mode_dim_duration"]) {
        const r = await m(k); ok(r, `setup: ${k} wheel not found`);
        ok(Math.abs(r[0] - r[1]) < 1.5, `${k}: the wheel is ${r[0].toFixed(0)}px in a ${r[1].toFixed(0)}px control (it should fill it)`);
      }
      await ctx.close();
    },
  },
  {
    name: "wheel-fling-overshoots-a-little",
    report: "Nov 28: make the wheel overshoot slightly more than it does from flings",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_enhanced_ambient_mode_blur", wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); goToSetting(k); await wait(900);
        const el = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!el) return null;
        if (el.classList.contains("off")) { el.classList.remove("off"); }
        const b = el.getBoundingClientRect(), x = b.left + b.width / 2; let y = b.top + b.height / 2;
        const ev = (t, y) => el.dispatchEvent(new PointerEvent(t, { bubbles: true, pointerId: 9, clientX: x, clientY: y, button: 0, isPrimary: true, pointerType: "touch" }));
        ev("pointerdown", y); for (let i = 0; i < 6; i++) { await new Promise(r => requestAnimationFrame(r)); y -= 14; ev("pointermove", y); } ev("pointerup", y);
        const p0 = Number(el.dataset.pos), seen = []; const t0 = performance.now();
        while (performance.now() - t0 < 1400) { await new Promise(r => requestAnimationFrame(r)); seen.push(Number(el.dataset.pos)); }
        const to = seen[seen.length - 1], dir = Math.sign(to - p0) || 1;
        return { over: Math.max(...seen.map(v => (v - to) * dir)), moved: Math.abs(to - p0) };
      });
      ok(r, "setup: wheel not found");
      ok(r.moved >= 1, `setup: the fling moved the wheel only ${r.moved.toFixed(2)} values`);
      ok(r.over > .1, `the fling overshot by only ${r.over.toFixed(2)} of a value`);
      ok(r.over < .5, `the fling overshot by ${r.over.toFixed(2)}: it would tick on to the next value`);
      await ctx.close();
    },
  },
  {
    name: "light-strength-is-the-lights-opacity",
    report: "Nov 28: Light strength doesn't appear to do anything (AmbientLightController: the light's paint alpha is the strength)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_enhanced_ambient_mode_strength"); await new Promise(r => setTimeout(r, 600));
        const at = v => { setPrefs({ morphe_enhanced_ambient_mode: true, morphe_enhanced_ambient_mode_strength: v }); const d = document.createElement("div"); d.innerHTML = SCENES.ambient(); const l = d.querySelector('[data-k="morphe_enhanced_ambient_mode"] > div'); return l ? Number(l.style.opacity) : null; };
        return [at(10), at(100)];
      });
      ok(r[0] != null, "setup: light layer not found");
      ok(Math.abs(r[0] - .1) < .01 && Math.abs(r[1] - 1) < .01, `the light's opacity is ${r[0]} at 10% and ${r[1]} at 100% (Morphe: 0.1 and 1)`);
      await ctx.close();
    },
  },
  {
    name: "player-overlay-opacity-dims-the-video-not-the-buttons",
    report: "Nov 28 correctness pass: Player overlay opacity is the dark scrim (CustomPlayerOverlayOpacityPatch), Control buttons background opacity the round backgrounds behind the buttons (HidePlayerOverlayButtonsPatch)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_player_overlay_opacity"); await new Promise(r => setTimeout(r, 600));
        const alpha = c => { const m = /rgba?\(([^)]+)\)/.exec(c || ""); if (!m) return 0; const a = m[1].split(",").map(Number); return a.length > 3 ? a[3] : 1; };
        const at = v => { setPrefs(v); renderStage(); const st = document.getElementById("stage"), ctrls = st.querySelector(".ctrls"), btn = st.querySelector('.ctrls [data-k="morphe_hide_cast_button"] .pbtn'), scrim = st.querySelector(".pscrim");
          return { ctrls: ctrls ? Number(getComputedStyle(ctrls).opacity) : null, btn: btn ? alpha(getComputedStyle(btn).backgroundColor) : null, scrim: scrim ? alpha(getComputedStyle(scrim).backgroundColor) : null }; };
        return { clear: at({ morphe_player_overlay_opacity: 0, morphe_player_control_buttons_background_opacity: 90, morphe_hide_player_control_buttons_background: false }),
          full: at({ morphe_player_overlay_opacity: 100, morphe_player_control_buttons_background_opacity: 90 }),
          hidden: at({ morphe_hide_player_control_buttons_background: true }) };
      });
      ok(r.clear.ctrls === 1, `the buttons fade to ${r.clear.ctrls} at overlay opacity 0 (Morphe keeps them, only the scrim goes)`);
      ok(r.clear.scrim != null && r.clear.scrim < .01 && r.full.scrim > .3, `the scrim is ${r.clear.scrim} at 0% and ${r.full.scrim} at 100%`);
      ok(r.clear.btn != null && Math.abs(r.clear.btn - .9) < .02, `a control button's round background is ${r.clear.btn} at 90% (Morphe: 0.9)`);
      ok(r.hidden.btn != null && r.hidden.btn < .01, `with the backgrounds hidden a button still has ${r.hidden.btn}`);
      await ctx.close();
    },
  },
  {
    name: "sliders-move-over-morphes-range",
    report: "Nov 28 correctness pass: the wheels and previews used guessed ranges (caption size up to 300%, Morphe stops at 150%); SeekBarConfig ranges and clampToRange are the truth",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        for (const k of ["morphe_caption_scale", "morphe_enhanced_ambient_mode_strength", "morphe_niconico_comments_font_size", "morphe_swipe_speed_zone_height"]) {
          setPicker(false); goToSetting(k); await wait(500);
          const w = document.querySelector(`#list .wheel[data-wheel="${k}"]`); out[k] = w ? [+w.dataset.min, +w.dataset.max, +w.dataset.step] : null;
        }
        setPrefs({ morphe_caption_scale: 300 }); const d = document.createElement("div"); d.innerHTML = SCENES.captions();
        out.capPx = parseFloat(d.querySelector("#capLine").style.fontSize);
        return out;
      });
      const want = { morphe_caption_scale: [30, 150, 5], morphe_enhanced_ambient_mode_strength: [10, 100, 5], morphe_niconico_comments_font_size: [12, 40, 1], morphe_swipe_speed_zone_height: [5, 75, 1] };
      for (const k in want) ok(r[k] && r[k].join() === want[k].join(), `${k} wheel runs ${r[k]} (Morphe: ${want[k]})`);
      ok(Math.abs(r.capPx - 21) < .2, `a caption size of 300% draws ${r.capPx}px captions (Morphe clamps to 150%: 21px)`);
      await ctx.close();
    },
  },
  {
    name: "material-you-themes-colour-new-content-indicators",
    report: "Nov 28 correctness pass: Material You (Pure black) looked the same as Pure black; Morphe colours the new content dot and the notification count from the Material You palette (ThemeColorPatch.getIndicatorColor)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_theme_color_dark"); await new Promise(r => setTimeout(r, 600));
        const at = v => { setPrefs({ morphe_theme_color_dark: v }); const d = document.createElement("div"); d.innerHTML = SCENES.look(); const n = d.querySelector(".ncount7"); const d2 = document.createElement("div"); d2.innerHTML = SCENES.nav(); const dot = d2.querySelector('[data-k="morphe_hide_navigation_new_content_dot"] > span');
          return [n ? n.style.background : null, dot ? dot.style.background : null]; };
        return { black: at("PURE_BLACK"), you: at("MATERIAL_YOU_PURE_BLACK") };
      });
      ok(r.black[0] && r.you[0], "setup: no notification count on the bell");
      ok(r.black[0] !== r.you[0], `the count is ${r.you[0]} with Material You (Pure black), the same as Pure black`);
      ok(r.black[1] && r.black[1] !== r.you[1], `the Subscriptions dot is ${r.you[1]} with Material You (Pure black) and ${r.black[1]} with Pure black`);
      await ctx.close();
    },
  },
  {
    name: "story-pills-stay-off-dialogs-and-sheets",
    report: "Nov 28 (14:35): Remove viewer discretion dialog, the black pill overlaps the dialog in the animation; the same rule for every story that opens a dialog or a sheet",
    async run() {
      const { p, ctx } = await open();
      const keys = await p.evaluate(() => Object.keys(SCN).filter(k => inVersion(k) && /sheet7\(|dlg7/.test(String(SCN[k]))));
      ok(keys.includes("morphe_remove_viewer_discretion_dialog"), "setup: the discretion story was not found");
      const bad = [];
      for (const k of keys) {
        const r = await p.evaluate(async k => {
          setPicker(false); goToSetting(k); const out = new Set(), t0 = performance.now();
          const box = e => e.getBoundingClientRect(), op = e => { let o = 1; for (let x = e; x && !x.classList.contains("dev"); x = x.parentElement) o *= parseFloat(getComputedStyle(x).opacity); return o; };
          while (performance.now() - t0 < 3600) {
            await new Promise(r => setTimeout(r, 60));
            for (const dev of document.querySelectorAll("#canvas .dev")) {
              const panels = [...dev.querySelectorAll(".dlg7, .sh7")].filter(e => op(e) > .6).map(box);
              for (const t of dev.querySelectorAll(".toastin")) {
                if (op(t) < .6 || t.getAnimations().some(a => a.playState === "running")) continue;
                const a = box(t);
                for (const b of panels) { const w = Math.min(a.right, b.right) - Math.max(a.left, b.left), h = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top); if (w > 2 && h > 2) out.add(`"${t.textContent.trim()}" on a ${b.height > 0 ? "panel" : ""} by ${Math.round(h)}px`); }
              }
            }
          }
          return [...out];
        }, k);
        if (r.length) bad.push(`${k.slice(7)}: ${r.join(", ")}`);
      }
      ok(!bad.length, `pills drawn over a dialog or sheet: ${bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "discretion-pills-sit-under-the-dialog",
    report: "Nov 28 (14:55, 15:05): Remove viewer discretion dialog, move the pills on both sides to the bottom part (the first fix moved them above the dialog), then even lower",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_remove_viewer_discretion_dialog"); await new Promise(r => setTimeout(r, 1500));
        return [...document.querySelectorAll("#canvas .dev")].map(d => { const t = d.querySelector(".t7"), g = d.querySelector(".dlg7"), k = d.getBoundingClientRect().height / d.offsetHeight, b = d.getBoundingClientRect();
          return { k, pill: t && t.getBoundingClientRect().top, pillB: t && t.getBoundingClientRect().bottom, dlg: g && g.getBoundingClientRect().bottom, bandB: b.top + (d.clientTop + devBand(d)[1]) * k }; });
      });
      ok(r.length === 2 && r.every(x => x.pill != null), "setup: two phones with a pill");
      for (const x of r) ok(x.pill >= x.dlg + 1 && x.pillB <= x.bandB + .5 && x.bandB - x.pillB < 12, `a pill sits at ${Math.round(x.pill)}-${Math.round(x.pillB)}px; it belongs under the dialog (${Math.round(x.dlg)}px) at the bottom of the shown phone (${Math.round(x.bandB)}px)`);
      for (const x of r) ok((x.pill - x.dlg) / x.k >= 18, `a pill is only ${((x.pill - x.dlg) / x.k).toFixed(0)} phone px under the dialog (it belongs well below it, 18 or more)`);
      ok(Math.abs(r[0].pillB - r[1].pillB) < 1, `the two pills end at ${Math.round(r[0].pillB)}px and ${Math.round(r[1].pillB)}px (the same height on both phones)`);
      await ctx.close();
    },
  },
  {
    name: "toggle-glides-land-without-a-jump",
    report: "Nov 28: at the end of the toggles' colour glide the round colour turned into the resting pill abruptly, like a dropped frame (every toggle style and design)",
    async run() {
      // Each kind of toggle in each UI design: near its end the glide plays at a tenth of its speed (DevTools'
      // animation speed) and is filmed; from 60 ms before the end to 200 ms after it no frame may change much
      // from the one before. The old end swapped the merged, rounder colour for the resting pill in one go.
      // (Glass's toggles, pills and Original / Morphe move by the liquid glass since Dec 2: liquid-glass-lands-on-the-part)
      const CASES = [["lt7", "yt"], ["sw", "m3"], ["sw", "glass"], ["opt", "m3"], ["seg", "yt"]];
      const LIMIT = 8, bad = [];
      for (const [k, th] of CASES) {
        const { p, ctx } = await open();
        await p.evaluate(([th, k]) => {
          theme = th; applyTheme(); if (k === "sw") design = "toggles"; setPicker(false); renderAll();
          goToSetting(k === "opt" ? "morphe_shorts_player_type" : "morphe_hide_share_button");
          document.head.insertAdjacentHTML("beforeend", "<style>#stick{visibility:hidden!important}</style>"); // the list under the preview
        }, [th, k]);
        await sleep(1000);
        const cdp = await ctx.newCDPSession(p); await cdp.send("Animation.enable");
        const err = await p.evaluate(k => {
          const row = document.querySelector('[data-row="morphe_hide_share_button"]'); let el;
          if (k === "lt7") { const x = row.querySelector(".lt7"), sp = [...x.querySelectorAll(":scope > span")]; el = x.dataset.at === "l" ? sp[sp.length - 1] : sp[0]; }
          else if (k === "sw") el = row.querySelector(".sw");
          else if (k === "opt") { const g = [...document.querySelectorAll("#list .ctl.optgrid")].find(e => e.offsetParent); el = g && g.querySelector('.opt:not([aria-pressed="true"])'); }
          else el = document.querySelector('.appbar .seg button[aria-pressed="false"]');
          if (!el) return "no " + k;
          el.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, isPrimary: true, pointerType: "mouse" })); el.click();
          // (a glass switch moves its own thumb since Dec 1, swelling past the track: no glide copy, so its own motion is filmed)
          const swn = k === "sw" && [el, ...document.querySelectorAll(".sw")].find(e => e._swAnim);
          if (swn) { const r = swn.getBoundingClientRect(); window.__gl = { a: swn._swAnim, clip: [r.left - 14, r.top - 14, r.width + 28, r.height + 28] }; window.__gl.dur = swn._swAnim.effect.getTiming().duration; return ""; }
          const box = document.querySelector(".gliding > .glayer")?.parentElement; if (!box || !box._glide) return "no glide for " + k;
          const r = box.getBoundingClientRect(); window.__gl = { a: box._glide.anims[0], clip: [r.left - 4, r.top - 4, r.width + 8, r.height + 8] };
          window.__gl.dur = window.__gl.a.effect.getTiming().duration; return "";
        }, k);
        if (err) { bad.push(`${k}/${th}: setup: ${err}`); await ctx.close(); continue; }
        const now = () => p.evaluate(() => /finished|idle/.test(window.__gl.a.playState) ? null : window.__gl.a.currentTime);
        const [dur, c] = await p.evaluate(() => [window.__gl.dur, window.__gl.clip]);
        for (let i = 0; i < 300; i++) { const t = await now(); if (t === null || t >= dur - 150) break; await sleep(5); }
        await cdp.send("Animation.setPlaybackRate", { playbackRate: .1 });
        const shots = [], times = []; let endAt = 0;
        for (let i = 0; i < 400; i++) {
          const t = await now(); shots.push((await p.screenshot({ clip: { x: c[0], y: c[1], width: c[2], height: c[3] } })).toString("base64")); times.push(t);
          if (t === null && !endAt) endAt = Date.now();
          if (endAt && Date.now() - endAt > 2000) break; // 200 ms of glide time after the end
        }
        const diffs = await p.evaluate(async list => {
          const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const cv = document.createElement("canvas"); cv.width = imgs[0].width; cv.height = imgs[0].height; const cx = cv.getContext("2d", { willReadFrequently: true });
          const px = imgs.map(i => { cx.clearRect(0, 0, cv.width, cv.height); cx.drawImage(i, 0, 0); return cx.getImageData(0, 0, cv.width, cv.height).data; });
          return px.slice(1).map((q, i) => { const a = px[i]; let n = 0; for (let j = 0; j < a.length; j += 4) if (Math.max(Math.abs(a[j] - q[j]), Math.abs(a[j + 1] - q[j + 1]), Math.abs(a[j + 2] - q[j + 2])) > 24) n++; return n; });
        }, shots);
        const late = diffs.map((d, i) => [d, times[i]]).filter(([, t]) => t === null || t >= dur - 60);
        ok(late.length > 4 && times.includes(null), `${k}/${th}: setup: the glide's end was not filmed (${shots.length} frames)`);
        const worst = late.reduce((m, x) => x[0] > m[0] ? x : m, [0, 0]);
        if (worst[0] > LIMIT) bad.push(`${k}/${th}: ${worst[0]} pixels changed in one frame at ${worst[1] === null ? "the end" : Math.round(worst[1]) + " of " + Math.round(dur) + " ms"}`);
        await ctx.close();
      }
      ok(!bad.length, "a glide ends with a jump: " + bad.join("; "));
    },
  },
  {
    name: "two-way-toggle-label-turns-with-the-glide",
    report: "Nov 28: on a two-way toggle (Hide | Show) the new label only changed colour after the colour glide had ended",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_hide_share_button"); }); await sleep(900);
      const lbl = () => p.evaluate(() => { const x = document.querySelector('[data-row="morphe_hide_share_button"] .lt7'); const sp = [...x.querySelectorAll(":scope > span:not(.glayer)")]; return { at: x.dataset.at, gliding: x.classList.contains("gliding"), c: sp.map(e => getComputedStyle(e).color) }; });
      const before = await lbl();
      // tap the other side: its label takes the picked colour while the colour still travels (.3 s)
      await p.evaluate(() => { const x = document.querySelector('[data-row="morphe_hide_share_button"] .lt7'), sp = [...x.querySelectorAll(":scope > span")]; (x.dataset.at === "l" ? sp[sp.length - 1] : sp[0]).click(); });
      await sleep(420);
      const mid = await lbl();
      await sleep(1200);
      const fin = await lbl();
      ok(fin.at !== before.at, `setup: the toggle did not change (${before.at} -> ${fin.at})`);
      ok(mid.gliding, "setup: the glide was already over when the label was read");
      const i = fin.at === "l" ? 0 : 1;
      ok(mid.c[i] === fin.c[i], `the picked label is ${mid.c[i]} during the glide and ${fin.c[i]} only after it`);
      await ctx.close();
    },
  },
  {
    name: "sub-settings-pill-never-blinks",
    report: "Nov 28: hiding/unhiding the locked settings dropdown flashes while the parent is Off (fixed earlier only for a parent that is On)",
    async run() {
      const { p, ctx } = await open();
      // the pill of a parent, watched every frame through a tap on it: it must stay, and never be fainter than both
      // of its resting looks (swapped out and faded in from nothing, it blinked)
      const watch = (k, on) => p.evaluate(async ([k, on]) => {
        setPicker(false); peekPar = null; collapsed.clear(); setPref(k, on); commit(); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 800));
        document.querySelector(`#list [data-row="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
        const pill = () => document.querySelector(`#list [data-row="${k}"] .ttl .kidbtn`), out = [];
        for (const step of ["show", "hide"]) {
          const b = pill(); if (!b) return { err: "no sub-settings pill on " + k };
          const kind = b.matches("[data-kidpeek]") ? "lock" : b.matches("[data-kidtoggle]") ? "count" : "other", from = +getComputedStyle(b).opacity;
          let low = 9, gone = 0; const t0 = performance.now(); b.click();
          await new Promise(res => { const f = () => { const x = pill(); if (!x) gone++; else low = Math.min(low, +getComputedStyle(x).opacity); if (performance.now() - t0 < 700) requestAnimationFrame(f); else res(); }; requestAnimationFrame(f); });
          out.push({ step, kind, from, to: +getComputedStyle(pill()).opacity, low, gone });
        }
        return { out };
      }, [k, on]);
      for (const [k, on, kind] of [["morphe_niconico_comments", false, "lock"], ["morphe_niconico_comments", true, "count"], ["morphe_enhanced_ambient_mode", false, "lock"]]) {
        const r = await watch(k, on); ok(!r.err, "setup: " + r.err);
        for (const s of r.out) {
          ok(s.kind === kind, `setup: ${k} ${on ? "On" : "Off"} shows a ${s.kind} pill, expected a ${kind} pill`);
          ok(!s.gone, `${k} ${on ? "On" : "Off"}, ${s.step}: the pill was missing for ${s.gone} frames`);
          ok(s.low >= Math.min(s.from, s.to) - .03, `${k} ${on ? "On" : "Off"}, ${s.step}: the pill dropped to ${s.low.toFixed(2)} between ${s.from} and ${s.to} (a blink)`);
        }
      }
      await ctx.close();
    },
  },
  {
    name: "ambient-fullscreen-lights-only-the-bars",
    report: "Nov 28: inspect code and animation for Ambient mode in fullscreen (the glow was drawn all around a small video; Morphe only blackens the fullscreen player's background, seen in the bars beside the video)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("ambient"); await new Promise(r => setTimeout(r, 500)); select("morphe_disable_fullscreen_ambient_mode", "list"); await new Promise(r => setTimeout(r, 1400));
        return [...document.querySelectorAll("#canvas .dev")].map(dev => {
          const d = dev.getBoundingClientRect(), v = dev.querySelector(".fsv7")?.getBoundingClientRect(), g = dev.querySelector(".am7");
          return v && g ? { land: dev.classList.contains("land"), top: (v.top - d.top) / d.height, bottom: (d.bottom - v.bottom) / d.height, left: (v.left - d.left) / d.width, right: (d.right - v.right) / d.width, glow: +getComputedStyle(g).opacity, words: dev.querySelectorAll(".toastin").length } : null;
        });
      });
      ok(r.length === 2 && r.every(Boolean), "setup: the story did not draw two fullscreen phones with a video and a light");
      for (const d of r) {
        ok(d.land, "the phone is not in fullscreen (landscape)");
        ok(d.top < .06 && d.bottom < .06, `the video does not fill the screen's height (gaps ${d.top.toFixed(2)} / ${d.bottom.toFixed(2)}): fullscreen has no light above or below it`);
        ok(d.left > .04 && d.right > .04 && d.left < .2 && d.right < .2, `the bars beside the video are ${d.left.toFixed(2)} / ${d.right.toFixed(2)} of the screen`);
        ok(!d.words, "a sentence is drawn on the phone (no sentences in redrawn animations)");
      }
      const glow = r.map(d => d.glow).sort();
      ok(glow[0] < .05 && glow[1] > .4, `one phone should have black bars and the other lit bars, the lights are ${glow.join(" and ")}`);
      await ctx.close();
    },
  },
  {
    name: "light-smoothing-and-dim-duration-play-live-over-a-film",
    report: "Nov 28: Light smoothing and Dim duration need a good animation that changes live, with a sample video on repeat",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); setPref("morphe_enhanced_ambient_mode", true); commit(); quickSection("ambient"); await wait(500);
        const devs = () => [...document.querySelectorAll("#canvas .dev")], rgb = s => (s.match(/rgb\((\d+), ?(\d+), ?(\d+)\)/) || []).slice(1).map(Number);
        const gap = dev => { const a = rgb(dev.querySelector(".apl7 > div").style.background), b = rgb(dev.querySelector(".aml7").style.backgroundImage); return a.length && b.length ? Math.max(...a.map((x, i) => Math.abs(x - b[i]))) : -1; };
        // Light smoothing: the film cuts on, the light of the 0 s phone is on it, the other one trails
        const SM = "morphe_enhanced_ambient_mode_smoothing"; select(SM, "list"); await wait(900);
        if (!SCN[SM] || devs().length !== 2) return { err: "Light smoothing has no comparison of its own" };
        const shots = new Set(), gaps = [[], []], labels = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim());
        for (let i = 0; i < 40; i++) { devs().forEach((d, n) => { shots.add(d.querySelector(".apl7 > div").style.background); gaps[n].push(gap(d)); }); await wait(100); }
        // live: the slider goes to 0 and the trailing phone's light closes in on its film, the film carrying on
        const film0 = devs()[1].querySelector(".apl7 > div").style.background;
        const src = document.querySelector(`#list input.wsrc[data-set="${SM}"]`); src.value = "1"; src.dispatchEvent(new Event("input", { bubbles: true })); await wait(450);
        const liveLabel = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()), liveGap = gap(devs()[1]);
        // Dim duration: the page is scrolled, the light dims on both, comes back early with 0 s and late with 3 s
        const DD = "morphe_enhanced_ambient_mode_dim_duration"; setPref(SM, 0); commit(); select(DD, "list"); await wait(600);
        if (!SCN[DD] || devs().length !== 2) return { err: "Dim duration has no comparison of its own" };
        const dl = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()), op = [[], []], moved = new Set(), dshots = new Set(), finger = new Set();
        for (let i = 0; i < 62; i++) { devs().forEach((d, n) => { op[n].push(+getComputedStyle(d.querySelector(".aml7")).opacity); if (!n) { moved.add(Math.round(new DOMMatrix(getComputedStyle(d.querySelector(".acn7")).transform).m42)); dshots.add(d.querySelector(".apl7 > div").style.background); finger.add(getComputedStyle(d.querySelector(".finger")).opacity > .5); } }); await wait(100); }
        return { shots: shots.size, gaps, labels, film0, liveLabel, liveGap, dl, op, moved: moved.size, dshots: dshots.size, finger: finger.size };
      });
      ok(!r.err, r.err);
      ok(r.shots >= 3, `the sample film showed ${r.shots} shots in 4 s, it does not play on repeat`);
      ok(r.labels[0] === "0 s" && r.labels[1] === "1.5 s", `the phones are labelled ${r.labels.join(" | ")}, expected 0 s | 1.5 s (Morphe shows the stored 15 as 1.5 s)`);
      ok(Math.max(...r.gaps[0]) <= 2, `with 0 s the light is up to ${Math.max(...r.gaps[0])} levels off its film: it should follow it closely`);
      ok(Math.max(...r.gaps[1]) > 40 && Math.min(...r.gaps[1]) < Math.max(...r.gaps[1]) - 20, `with 1.5 s the light does not trail the film and close in (gaps ${Math.min(...r.gaps[1])} to ${Math.max(...r.gaps[1])})`);
      ok(r.liveLabel[1] === "0.1 s", `moving the slider did not redraw the comparison (label ${r.liveLabel[1]})`);
      ok(r.dl.join("|") === "3 s|0 s", `Dim duration's phones are labelled ${r.dl.join(" | ")}, expected 3 s | 0 s`);
      ok(r.moved >= 5 && r.finger === 2, "Dim duration: the page is not scrolled by a finger");
      ok(r.dshots >= 3, "Dim duration: the sample film does not play on repeat");
      const low = r.op.map(o => Math.min(...o)), hi = r.op.map(o => Math.max(...o)), dimmed = r.op.map(o => o.filter(x => x < .3).length);
      ok(low.every(x => x < .3) && hi.every(x => x > .7), `Dim duration: the light should dim to a quarter and come back on both phones (lowest ${low.join(" / ")}, highest ${hi.join(" / ")})`);
      ok(dimmed[0] > dimmed[1] + 15, `Dim duration: with 3 s the light stayed dim for ${dimmed[0] / 10} s, with 0 s for ${dimmed[1] / 10} s: the wait is not shown`);
      await ctx.close();
    },
  },
  {
    name: "comments-stories-fit-and-point",
    report: "Nov 28: Copy comments' finger icon is offset; Search comments' search box is cut off; Comments section in Home feed refined from Morphe's code",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), go = async (k, ms) => { quickSection(sectionOf(k)); await wait(500); select(k, "list"); await wait(ms); };
        setPicker(false);
        await go("morphe_copy_comments", 800);
        const hold = [...document.querySelectorAll("#canvas .dev")].map(dev => { const f = dev.querySelector(".finger").getBoundingClientRect(), c = dev.querySelector(".cm7").getBoundingClientRect(); return { in: (f.top - c.top) / c.height, x: (f.left - c.left) / c.width, held: dev.querySelector(".finger").classList.contains("hold") }; });
        // every dialog a story draws inside a phone stays inside it, with all it holds
        const dialogs = {};
        for (const [k, ms] of [["morphe_comment_search", 1300], ["morphe_copy_select_text", 1300], ["morphe_remove_viewer_discretion_dialog", 300]]) {
          await go(k, ms);
          const out = []; document.querySelectorAll("#canvas .dev").forEach(dev => dev.querySelectorAll(".dlg7").forEach(d => { const b = dev.getBoundingClientRect(), q = d.getBoundingClientRect(); const far = Math.max(q.right, ...[...d.querySelectorAll("*")].map(e => e.getBoundingClientRect().right)); out.push({ over: far - (b.right - dev.clientLeft * b.width / dev.offsetWidth), left: q.left - b.left }); }));
          dialogs[k] = out;
        }
        await go("morphe_hide_comments_section_in_home_feed", 300);
        const home = [...document.querySelectorAll("#canvas .dev")].map(dev => { const t = dev.querySelector(".tgt7"); return { teaser: !!t?.querySelector(".hfc7"), count: /Comments\s*1\.2K/.test(t?.textContent || ""), dots: t?.querySelectorAll("i").length || 0, video: !!t?.previousElementSibling?.querySelector(".th7"), sit: document.querySelector("#canvas .sit")?.textContent.trim() || "" }; });
        await wait(1500);
        const after = [...document.querySelectorAll("#canvas .dev")].map(dev => ({ gone: dev.querySelector(".tgt7").getBoundingClientRect().height < 2, videos: [...dev.querySelectorAll(".th7")].filter(e => e.getBoundingClientRect().height > 5).length }));
        return { hold, dialogs, home, after };
      });
      ok(r.hold.length === 2, "setup: Copy comments did not draw two phones");
      for (const h of r.hold) ok(h.held && h.in > .25 && h.in < .75 && h.x > .1 && h.x < .9, `Copy comments: the finger holds ${(h.in * 100).toFixed(0)}% down the comment (${(h.x * 100).toFixed(0)}% across), not its middle`);
      for (const [k, ds] of Object.entries(r.dialogs)) { ok(ds.length, `setup: ${k} drew no dialog`); for (const d of ds) ok(d.over <= .5 && d.left >= 0, `${k}: the dialog runs ${d.over.toFixed(1)}px out of the phone's right side`); }
      ok(r.home.length === 2 && r.home.every(h => h.teaser && h.count && h.dots >= 2 && h.video), `Comments section in Home feed is not drawn as the teaser attached to a video's card: ${JSON.stringify(r.home)}`);
      ok(r.home.every(h => !h.sit), "Comments section in Home feed still has a blue line");
      ok(r.after.filter(a => a.gone).length === 1 && r.after.every(a => a.videos === 2), `only the teaser should go on the Hide phone, both videos stay: ${JSON.stringify(r.after)}`);
      await ctx.close();
    },
  },
  {
    name: "morphe-questions-and-dialogs-in-the-editors-design",
    report: "Nov 28: \"Videos hidden, all time\" opened a plain white box that doesn't follow the redesign; do a pass for similar boxes (Morphe's confirmations before a change, its rows' own simple dialogs). Dec 2 (Max, round 13): settings like \"App icon\" which bring a warning on any toggles choice ... only trigger the warning window if the user a) leaves the card/changes tab or b) taps on another setting card. This avoids the spam while the user is deciding on the toggle.",
    async run() {
      // 1. a setting Morphe asks about before it leaves its default: asked in the editor's dialog, web and App view
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page, { touch: page !== "index.html" });
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms)), K = "morphe_spoof_video_streams", F = "morphe_change_form_factor";
          const calls = []; let native = 0; window.confirm = () => { native++; return true; }; window.alert = () => { native++; };
          if (window.MorpheApp) { Object.assign(window.MorpheApp, { set: (k, v) => calls.push(["set", k, v]), setConfirmed: (k, v) => calls.push(["setConfirmed", k, v]) }); LIVE.values[K] = true; LIVE.values[F] = defaults[F]; }
          setPicker(false); if (state[K] !== true) return { err: "setup: Spoof video streams is not on by default" };
          goToSetting(K); await wait(1200);
          const sw = () => document.querySelector(`#list [data-row="${K}"] [data-sw], #list [data-row="${K}"] .lt7`), on = () => sw()?.getAttribute("aria-checked");
          const open = () => $("dlg").classList.contains("open") && $("dlgBox").dataset.confirm === K, out = { was: on() };
          // the question waits until the card is left (Max, Dec 2, App icon): a tap draws the choice at once, sends nothing
          const leaveCard = async () => { select("morphe_change_form_factor", "list"); await wait(500); };
          toggle(K); await wait(500);
          out.askedAtTap = open(); out.drawnBeforeLeaving = on(); out.sentBeforeLeaving = calls.length;
          await leaveCard();
          out.asked = open(); out.text = $("dlgBox").textContent; out.design = $("dlgBox").querySelectorAll(".dbtn.primary[data-dlg-ok], .dbtn.tonal[data-dlg-cancel]").length; out.sentWhileAsking = calls.length;
          $("dlgBox").querySelector("[data-dlg-cancel]").click(); await wait(500);
          out.afterCancel = [state[K], on(), $("dlg").classList.contains("open"), calls.length];
          toggle(K); await wait(300); await leaveCard(); $("dlg").click(); await wait(500); // left by a tap beside it
          out.afterLeave = [state[K], on(), $("dlg").classList.contains("open")];
          toggle(K); await wait(300); toggle(K); await wait(300); await leaveCard(); // decided back on the default: nothing to ask
          out.backAndForth = [state[K], $("dlg").classList.contains("open")];
          toggle(K); await wait(300); await leaveCard(); $("dlgBox").querySelector("[data-dlg-ok]").click(); await wait(700);
          out.afterOk = [state[K], on(), $("dlg").classList.contains("open")]; out.calls = calls.slice();
          toggle(K); await wait(300); await leaveCard(); out.backToDefault = [state[K], $("dlg").classList.contains("open")]; // to its default: Morphe does not ask
          // a list setting: its option pills ask too, once, about the choice the card is left on
          goToSetting(F); await wait(1200);
          const pills = [...document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)].filter(b => b.getAttribute("aria-pressed") !== "true");
          if (pills.length > 1) { pills[0].click(); await wait(400); out.pillAskedAtTap = $("dlg").classList.contains("open"); document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)[[...document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)].indexOf(document.querySelector(`#list [data-row="${F}"] button.opt[data-val="${pills[1].dataset.val}"]`))].click(); await wait(400);
            select(K, "list"); await wait(500); out.pillAsked = $("dlg").classList.contains("open") && $("dlgBox").dataset.confirm === F; out.list = $("dlgBox").querySelectorAll(".dbody li").length; $("dlgBox").querySelector("[data-dlg-cancel]").click(); await wait(400); out.pillBack = sameVal(state[F], defaults[F]); }
          out.native = native; return out;
        });
        ok(!r.err, r.err); const at = page === "index.html" ? "web" : "App view";
        ok(!r.askedAtTap && r.drawnBeforeLeaving !== r.was && r.sentBeforeLeaving === 0, `${at}: the question came at the tap, or the choice was not drawn or was sent before the card was left (${r.askedAtTap}, ${r.drawnBeforeLeaving}, ${r.sentBeforeLeaving})`);
        ok(r.asked && r.design === 2, `${at}: leaving the card after turning Spoof video streams off did not ask in the editor's dialog (OK and Cancel in its buttons)`);
        ok(/may cause playback issues/.test(r.text) && /proceed/i.test(r.text), `${at}: the dialog does not carry Morphe's question and text: "${r.text.slice(0, 80)}"`);
        ok(r.sentWhileAsking === 0, `${at}: the change was sent before it was confirmed`);
        ok(r.afterCancel[0] === true && r.afterCancel[1] === r.was && !r.afterCancel[2] && r.afterCancel[3] === 0, `${at}: Cancel did not put the setting back (${JSON.stringify(r.afterCancel)})`);
        ok(r.afterLeave[0] === true && !r.afterLeave[2], `${at}: leaving the dialog did not put the setting back (${JSON.stringify(r.afterLeave)})`);
        ok(r.backAndForth[0] === true && !r.backAndForth[1], `${at}: a card left on its default still asked (${JSON.stringify(r.backAndForth)})`);
        ok(r.afterOk[0] === false && r.afterOk[1] !== r.was && !r.afterOk[2], `${at}: OK did not make the change (${JSON.stringify(r.afterOk)})`);
        if (page !== "index.html") ok(r.calls.length === 1 && r.calls[0][0] === "setConfirmed", `App view: the confirmed change should be saved once, without the app asking again: ${JSON.stringify(r.calls)}`);
        ok(r.backToDefault[0] === true && !r.backToDefault[1], `${at}: going back to the default asked, Morphe does not`);
        ok(!r.pillAskedAtTap && r.pillAsked && r.list >= 3 && r.pillBack, `${at}: Change form factor's options asked at the tap, did not ask with Morphe's list of changes on leaving, or Cancel kept the choice (${r.pillAskedAtTap}, ${r.pillAsked}, ${r.list}, ${r.pillBack})`);
        ok(!r.native, `${at}: a browser dialog was used`);
        ok(!errors.length, `${at}: page errors: ${errors.join("; ")}`);
        await ctx.close();
      }
      // 2. a simple dialog of Morphe's own, handed over by the app: drawn as the editor's dialog, answered through the app
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), calls = [];
        Object.assign(window.MorpheApp, { dialogButton: (id, i, typed) => calls.push(["button", id, i, typed]), dialogCancel: id => calls.push(["cancel", id]) });
        const out = {};
        out.handled = morpheNativeDialog({ id: 7, title: "Reset the count of videos hidden?", texts: [], inputs: [], buttons: [{ label: "Cancel", primary: false }, { label: "OK", primary: true }] }); await wait(500);
        const box = $("dlgBox"), btns = () => [...box.querySelectorAll(".acts .dbtn")].map(b => [b.textContent, b.classList.contains("primary")]);
        out.open = $("dlg").classList.contains("open"); out.title = box.querySelector("h2")?.textContent; out.btns = btns(); out.bg = getComputedStyle(box).backgroundColor; out.radius = parseFloat(getComputedStyle(box).borderRadius);
        box.querySelector(".dbtn.primary").click(); await wait(400);
        out.afterOk = [$("dlg").classList.contains("open"), calls.slice()]; calls.length = 0;
        // one with a text to type, left by a tap beside it; then one Morphe closes itself
        morpheNativeDialog({ id: 8, title: "Change API URL", texts: ["The address to use"], inputs: [{ value: "https://a", hint: "URL", multi: false, number: false }], buttons: [{ label: "Reset", primary: false }, { label: "Cancel", primary: false }, { label: "OK", primary: true }] }); await wait(450);
        const inp = box.querySelector("input.ndin"); out.input = inp && inp.value; if (inp) inp.value = "https://b"; out.msg = box.querySelector(".dbody p")?.textContent; out.btns3 = btns();
        [...box.querySelectorAll(".dbtn")].find(b => b.textContent === "Reset").click(); await wait(400); out.typed = calls.slice(); calls.length = 0;
        morpheNativeDialog({ id: 9, title: "A", texts: ["b"], inputs: [], buttons: [{ label: "OK", primary: true }] }); await wait(400); $("dlg").click(); await wait(400); out.left = [$("dlg").classList.contains("open"), calls.slice()]; calls.length = 0;
        morpheNativeDialog({ id: 10, title: "A", texts: ["b"], inputs: [], buttons: [{ label: "OK", primary: true }] }); await wait(400); morpheNativeDialogClosed(10); await wait(400); out.closed = [$("dlg").classList.contains("open"), calls.length];
        out.bad = morpheNativeDialog({ id: 11, title: "x", buttons: [] });
        return out;
      });
      ok(r.handled === true && r.open && r.title === "Reset the count of videos hidden?", "a dialog handed over by the app is not shown as the editor's dialog");
      ok(r.btns.length === 2 && r.btns[0][0] === "OK" && r.btns[0][1] && !r.btns[1][1], `its buttons are not the editor's (main action first): ${JSON.stringify(r.btns)}`);
      ok(r.radius >= 12 && !/255, 255, 255/.test(r.bg), `it is a plain white box (${r.bg}, radius ${r.radius})`);
      ok(!r.afterOk[0] && JSON.stringify(r.afterOk[1]) === JSON.stringify([["button", 7, 1, "[]"]]), `OK should close it and press Morphe's own button 1: ${JSON.stringify(r.afterOk)}`);
      ok(r.input === "https://a" && r.msg === "The address to use" && r.btns3.length === 3, "a dialog with a field does not show its text, value and three buttons");
      ok(JSON.stringify(r.typed) === JSON.stringify([["button", 8, 0, '["https://b"]']]), `the typed text is not passed on with the button: ${JSON.stringify(r.typed)}`);
      ok(!r.left[0] && JSON.stringify(r.left[1]) === JSON.stringify([["cancel", 9]]), `leaving the dialog should cancel Morphe's: ${JSON.stringify(r.left)}`);
      ok(!r.closed[0] && r.closed[1] === 0, "a dialog Morphe closed itself stays open in the editor, or is cancelled a second time");
      ok(r.bad === false, "a dialog without buttons must be left to Morphe");
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "card-opens-with-its-growth-right-after-back",
    report: "Nov 28: App > Miscellaneous, Back, then Browsing quickly: the main menu flashed over the new screen, or the opening animation was skipped",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p), bad = [];
      await p.evaluate(() => { lastTab.g_app = "misc"; if (!pickerOpen) setPicker(true); }); await sleep(800);
      // where each card rests on the still menu page: a quick tap aims there, wherever the menu is on its way in
      const rest = await p.evaluate(() => Object.fromEntries(["g_browse", "g_app"].map(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [g, [r.left, r.top, r.right, r.bottom]]; })));
      const mid = g => [(rest[g][0] + rest[g][2]) / 2, (rest[g][1] + rest[g][3]) / 2];
      const cases = [];
      for (const back of ["swipe", "arrow", "key"]) for (const wait of [0, 60, 150, 300]) for (const to of ["g_browse", "g_app"]) cases.push({ back, wait, to });
      // the finger goes down while the Back motion is still finishing and lifts after it (what Max's quick taps do)
      cases.push({ back: "swipe", wait: 120, to: "g_browse", hold: 250 }, { back: "swipe", wait: 120, to: "g_app", hold: 250 }, { back: "arrow", wait: 40, to: "g_browse", hold: 250 });
      // Max's phone, test 19 (recorded with the trace): the finger is down for a few frames, all of them within
      // the Back slide. The slide was ended at the press, and the plain menu, with its own top bar, was drawn
      // until the finger lifted: one frame of the main menu between the sliding screen and the growing one.
      cases.push({ back: "swipe", wait: 20, to: "g_browse", hold: 60, direct: true }, { back: "swipe", wait: 20, to: "g_app", hold: 60, direct: true }, { back: "swipe", wait: 60, to: "g_browse", hold: 45, direct: true });
      // The phone's Back key (the system sends a gesture start and Back at once: the screen slides away from
      // its place, 300 ms). Recorded: the screen was a quarter of the way off at the tap and gone in one step.
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 60, direct: true }, { back: "system", wait: 50, to: "g_app", hold: 60, direct: true }, { back: "system", wait: 150, to: "g_browse", hold: 60, direct: true },
        { back: "system", wait: 60, to: "g_browse", hold: 260, direct: true }); // a slow tap: the slide is over while the finger is still down
      // Second phone run: the click came 30 to 45 ms after the press, before the hurried slide had shown: the
      // old screen was 40% away (Back key) or 70% (swipe) and gone in one step.
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 30, direct: true }, { back: "system", wait: 20, to: "g_app", hold: 35, direct: true }, { back: "swipe", wait: 20, to: "g_browse", hold: 30, direct: true }, { back: "swipe", wait: 50, to: "g_app", hold: 40, direct: true }, { back: "system", wait: 0, to: "g_browse", direct: true });
      // Fourth phone run: a slow frame (46 to 75 ms) as the hurried slide began; the slide started late, its
      // clock ran out first, and the last 4 to 9% of the old screen went in one step (2 of 6 Back key runs).
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 30, direct: true, stall: 70 }, { back: "system", wait: 50, to: "g_app", hold: 35, direct: true, stall: 60 }, { back: "swipe", wait: 20, to: "g_browse", hold: 30, direct: true, stall: 60 });
      // Fifth phone run: the key's Back arrived 104 ms after its start (two slow frames); the tap fell between
      // the two and was a plain tap on the old screen: the card never opened (1 of 13 Back key runs).
      cases.push({ back: "late", gap: 110, wait: 20, to: "g_browse", hold: 25, direct: true }, { back: "late", gap: 110, wait: 40, to: "g_app", hold: 30, direct: true }, { back: "late", gap: 60, wait: 10, to: "g_browse", hold: 120, direct: true });
      // Back while the screen is still growing out of its card, then the next card at once
      cases.push({ back: "arrow", wait: 80, to: "g_browse", early: 90 }, { back: "swipe", wait: 80, to: "g_browse", early: 90 }, { back: "key", wait: 0, to: "g_app", early: 150 });
      // a mouse (the App view in a browser): the press and the release can land on different parts of a moving menu
      cases.push({ back: "arrow", wait: 60, to: "g_browse", mouse: true }, { back: "key", wait: 0, to: "g_browse", mouse: true });
      for (const c of cases) {
        const tag = (c.stall ? `a ${c.stall} ms slow frame as the slide hurries, ` : "") + `${c.back === "late" ? "Back key whose Back comes " + c.gap + " ms after its start" : c.back + " back"}, ${c.to === "g_app" ? "same" : "other"} card after ${c.wait} ms${c.hold ? ", finger down " + c.hold + " ms" : ""}${c.early ? ", Back " + c.early + " ms into the growth" : ""}${c.mouse ? ", mouse" : ""}`;
        if (await p.evaluate(() => document.documentElement.classList.contains("menupage"))) { await p.touchscreen.tap(...mid("g_app")); await sleep(c.early || 900); }
        else if (await p.evaluate(() => section !== "misc")) { await p.evaluate(() => { setPicker(true); }); await sleep(700); await p.touchscreen.tap(...mid("g_app")); await sleep(c.early || 900); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), pk = $("picker"), root = document.documentElement, out = window.__nav = { fr: [], tap: -1, first: null, gone: null, bar: null, x: 0 }, t0 = performance.now();
          const f = () => {
            if (window.__nav !== out || performance.now() - t0 > 2500) return;
            const es = getComputedStyle(ed), m = /matrix\(([\d.]+)/.exec(es.transform);
            if (root.classList.contains("peekback")) { const q = /matrix\(([^)]+)\)/.exec(es.transform); out.x = q ? Math.abs(+q[1].split(",")[4]) / ed.offsetWidth : 0; } // how far the old screen has slid
            if (!out.first && ed._grow && out.tap >= 0) { out.gone = out.x; out.bar = +getComputedStyle($("secPill")).opacity; out.kept = !!window.__card && window.__card.isConnected; }
            if (!out.first && ed._grow && out.tap >= 0) { // the growth's first frame: it waits there, as the card
              // (the window: the screen's box where it meets its content's clip, #scroller, less any clip-path on either)
              const win = el => { const b = el.getBoundingClientRect(), k = b.height / el.offsetHeight || 1, v = ((/inset\(([^)]*?)(?: round|\))/.exec(getComputedStyle(el).clipPath) || [])[1] || "0").trim().split(/\s+/).map(parseFloat), q = [v[0], v[1] ?? v[0], v[2] ?? v[0], v[3] ?? v[1] ?? v[0]];
                return [b.left + q[3] * k, b.top + q[0] * k, b.right - q[1] * k, b.bottom - q[2] * k]; };
              const e1 = win(ed), e2 = win($("scroller"));
              out.first = [Math.max(e1[0], e2[0]), Math.max(e1[1], e2[1]), Math.min(e1[2], e2[2]), Math.min(e1[3], e2[3])];
            }
            out.fr.push({ x: root.classList.contains("peekback") ? out.x : root.classList.contains("menupage") ? 1 : 0, grow: root.classList.contains("cardgrow"), page: root.classList.contains("menupage"), menu: root.classList.contains("menupage") || root.classList.contains("peekback"), op: +es.opacity, sc: m ? +m[1] : 1, pk: +getComputedStyle(pk).opacity });
            requestAnimationFrame(f);
          };
          requestAnimationFrame(f);
        });
        if (c.back === "arrow") { const b = await p.evaluate(() => { const r = $("btnBack").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }); if (c.mouse) await p.mouse.click(b[0], b[1]); else await p.touchscreen.tap(b[0], b[1]); }
        else if (c.back === "key") await p.evaluate(() => morpheBack());
        else if (c.back === "system") await p.evaluate(() => { morpheBackStart(2, 0); morpheBack(); });
        else if (c.back === "late") await p.evaluate(g => { morpheBackStart(2, 0); setTimeout(() => morpheBack(), g); }, c.gap);
        else { await p.evaluate(() => morpheBackStart(0, 0)); for (let i = 1; i <= 6; i++) { await p.evaluate(i => morpheBackProgress(i / 12, i * 30), i); await sleep(16); } await p.evaluate(() => morpheBack()); }
        await sleep(c.wait);
        const xy = mid(c.to);
        await p.evaluate(g => { __trace.clear(); window.__nav.tap = window.__nav.fr.length; window.__card = document.querySelector(`#pickGrid [data-group="${g}"]`); }, c.to);
        // the slow frame comes right after the hurried slide is set off, before its first frame (wherever else
        // it fell, it hid the growth's first frames from this check's own watching, now and then)
        if (c.stall) await p.evaluate(ms => { const real = __trace.mark; __trace.mark = (k, t) => { real(k, t); if (k === "peek" && /^slides away/.test(t)) { __trace.mark = real; Promise.resolve().then(() => { const t0 = performance.now(); while (performance.now() - t0 < ms); }); } }; }, c.stall);
        if (c.hold) { await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: xy[0], y: xy[1] }] }); await sleep(c.hold); await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); }
        else if (c.mouse) await p.mouse.click(xy[0], xy[1]);
        else await p.touchscreen.tap(xy[0], xy[1]);
        await sleep(1100);
        const r = await p.evaluate(() => ({ ...window.__nav, trace: __trace.dump(), menu: document.documentElement.classList.contains("menupage"), group: groupOf(section).id }));
        if (r.menu) { bad.push(`${tag}: the tap was lost, the menu is still the page`); continue; }
        if (r.group !== c.to) { bad.push(`${tag}: opened ${r.group}, not the card under the finger`); continue; }
        const fr = r.fr.slice(r.tap);
        if (!fr.some(x => x.grow && x.op > .05 && x.sc < .7)) bad.push(`${tag}: the opening animation was skipped`);
        else if (!r.first || Math.max(...r.first.map((v, j) => Math.abs(v - rest[c.to][j]))) > 4) bad.push(`${tag}: the screen grew from ${r.first ? Math.round(Math.max(...r.first.map((v, j) => Math.abs(v - rest[c.to][j])))) + "px beside" : "somewhere other than"} its card`);
        if (r.kept === false) bad.push(`${tag}: the menu was built again on the tap that left it`);
        if (r.bar > .2) bad.push(`${tag}: the top bar's new buttons stood at full strength (${r.bar.toFixed(2)}) while the screen was still unseen`);
        if (c.stall && r.gone < .97) bad.push(`${tag}: the old screen was only ${Math.round(r.gone * 100)}% away when it was cut`);
        else if (c.direct && r.gone < .85) bad.push(`${tag}: the old screen was only ${Math.round(r.gone * 100)}% away when it was cut`);
        // the wait for the old screen is no longer than the way it still has to go (the phone: with the full
        // time whatever was left, the menu stood still for 5 to 8 frames before the card grew)
        if (c.direct) {
          const at = k => { const l = r.trace.split("\n").find(l => l.split("\t")[1] === k[0] && l.split("\t")[2].startsWith(k[1])); return l ? parseFloat(l) : NaN; };
          const took = at(["nav", "the menu takes over"]) - at(["press", ""]), left = 1 - ((r.fr[Math.max(0, r.tap - 1)] || {}).x ?? 0), most = Math.max(Math.max(40, 90 * left) + 45, (c.hold || 0) + 60) + (c.stall || 0) + (c.gap || 0); // (or when the finger lifts, if that is later)
          if (took > most) bad.push(`${tag}: the old screen had ${Math.round(left * 100)}% of its way to go at the tap, and the menu took over only ${Math.round(took)} ms after the press (at most ${Math.round(most)})`);
        }
        if (c.direct && fr.some(x => x.page)) bad.push(`${tag}: the plain menu page was drawn for ${fr.filter(x => x.page).length} frame(s) between the sliding screen and the growing one`);
        const flash = fr.find(x => !x.grow && !x.menu && x.pk > .02);
        if (flash) bad.push(`${tag}: the main menu showed over the new screen (opacity ${flash.pk.toFixed(2)})`);
      }
      await ctx.close();
      ok(!bad.length, bad.join("; "));
    },
  },
  {
    name: "menu-glass-is-complete-before-a-card-opens-after-a-back-swipe",
    report: "Nov 28 (phone recordings): after a Back swipe and a quick tap on a card, the menu's UI design toggle was drawn without its words and thumb for one frame of the growth",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); }); await sleep(1200);
      await p.evaluate(() => { if ($("phone").dataset.gt !== "2") { glassForced = 2; glassTierApply(); } lastTab.g_app = "misc"; design = "clean"; renderBar(); renderList(); if (!pickerOpen) setPicker(true); }); await sleep(900);
      ok(await p.evaluate(() => $("phone").dataset.gt === "2" && /lens/.test(document.querySelector("#picker .uirow .seg3-th").style.backdropFilter)), "Full glass could not be switched on for this check (the toggle's thumb wears no lens on the open menu)");
      const xy = g => p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
      const app = await xy("g_app"), browse = await xy("g_browse");
      // from either edge: under the swipe the menu starts 30% to the side, so a thumb near that edge was
      // off the screen when the glass was dealt (the recordings swiped from the right, UI design on Glass)
      for (const [wait, edge] of [[1500, 1], [300, 1], [1500, 0], [300, 0]]) { // the menu drawn again while hidden (900 ms after its card was tapped), and not yet
        await p.touchscreen.tap(...app); await sleep(wait);
        await p.evaluate(() => {
          const out = window.__lens = { fr: [], tap: -1 }, t0 = performance.now(), root = document.documentElement;
          const f = () => { if (window.__lens !== out || performance.now() - t0 > 2200) return;
            const segs = [...document.querySelectorAll("#picker .seg3")];
            out.fr.push({ scr: [...document.querySelectorAll("#scroller .lt7, #scroller .ctl .opt")].map(e => e.style.backdropFilter || e.style.getPropertyValue("--lens7") ? 1 : 0).join(""), lens: segs.map(s => s.querySelector(".seg3-th").style.backdropFilter).join(" | "), th: segs.every(s => s.classList.contains("th")), peek: root.classList.contains("peekback"), grow: root.classList.contains("cardgrow") }); requestAnimationFrame(f); };
          requestAnimationFrame(f);
        });
        const worn = await p.evaluate(() => [...document.querySelectorAll("#scroller .lt7, #scroller .ctl .opt")].map(e => e.style.backdropFilter || e.style.getPropertyValue("--lens7") ? 1 : 0).join(""));
        // toggles bend only while they move since Nov 29 (17:11): at rest only option pills wear a lens, so 3 of them
        ok(wait < 1000 || (worn.match(/1/g) || []).length >= 3, `swipe from the ${edge ? "right" : "left"}, card opened ${wait} ms before: the screen under the swipe has only ${(worn.match(/1/g) || []).length} glass thumbs (${worn}), too few to meet the limit together with the menu's`);
        await p.evaluate(e => morpheBackStart(e, e ? innerWidth : 0), edge); for (let i = 1; i <= 8; i++) { await p.evaluate(([e, i]) => morpheBackProgress(i / 12, e ? innerWidth - i * 30 : i * 30), [edge, i]); await sleep(30); }
        await p.evaluate(() => morpheBack()); await sleep(50);
        await p.evaluate(() => { window.__lens.tap = window.__lens.fr.length; });
        await p.touchscreen.tap(...browse); await sleep(900);
        const r = await p.evaluate(() => ({ ...window.__lens, group: groupOf(section).id }));
        const tag = `swipe from the ${edge ? "right" : "left"}, card opened ${wait} ms before`, swipe = r.fr.slice(0, r.tap).filter(x => x.peek), grow = r.fr.slice(r.tap).filter(x => x.grow);
        ok(r.group === "g_browse", `${tag}: the tap opened ${r.group}`);
        ok(swipe.length > 4 && grow.length > 4, `${tag}: the swipe (${swipe.length} frames) or the growth (${grow.length}) was not seen`);
        const bare = x => !x.th || x.lens.split(" | ").some(v => !/lens/.test(v)), late = swipe.filter(bare).length;
        ok(!late, `${tag}: under the swipe a three-way toggle of the menu had no ${swipe.some(x => !x.th) ? "thumb" : "lens on its thumb"} for ${late} of ${swipe.length} frames (it arrives when a card is tapped, in the growth's first frames)`);
        // the screen's own glass is not dealt again as the swipe starts (the phone: the chips of its bottom card blank for a frame or two)
        const lost = wait < 1000 ? -1 : swipe.findIndex(x => x.scr !== worn); // (a screen opened a moment ago still gets its first glass)
        ok(lost < 0, `${tag}: the screen's glass thumbs changed in frame ${lost + 1} of the swipe (${worn} to ${lost >= 0 ? swipe[lost].scr : ""}): its chips blank for a frame`);
        const last = swipe[swipe.length - 1], turn = grow.findIndex(x => x.lens !== last.lens || x.th !== last.th);
        ok(turn < 0, `${tag}: the toggles' glass changed in frame ${turn + 1} of the growth ("${last.lens}" to "${turn >= 0 ? grow[turn].lens : ""}")`);
        await p.evaluate(() => { setPicker(true); }); await sleep(900);
      }
      await ctx.close();
    },
  },
  {
    name: "colour-settings-picked-in-the-editor-with-the-preview-live",
    report: "Nov 29: Translated text color opened the phone's plain white colour box, and the preview vanished so the colour could not be followed",
    async run() {
      const bad = [];
      for (const page of ["index.html", "appview.html"]) {
        const { p, f, ctx, errors } = await open(page, { touch: true });
        const keys = await f.evaluate(() => Object.keys(PREF).filter(k => PREF[k].type === "string" && /color/.test(k) && /^#[0-9a-f]{6}([0-9a-f]{2})?$/i.test(String(PREF[k].default))));
        ok(keys.length >= 11, `setup: only ${keys.length} colour settings found`);
        // Morphe offers a theme's custom colour only while that theme is on Custom (ThemeColorCustomAvailability)
        if (page === "index.html" && await f.evaluate(() => V("morphe_theme_color_dark") !== "CUSTOM" && parentsOk("morphe_theme_color_dark_custom"))) bad.push("Dark theme custom colour can be picked while the theme is not on Custom (it changes nothing there)");
        for (const k of page === "index.html" ? keys : ["morphe_live_chat_translate_color", "morphe_custom_snackbar_stroke_color"]) {
          // its parents on (and the theme on its custom colour), so the row can be used
          await f.evaluate(k => {
            setPicker(false);
            const on = x => { for (const q of PREF[x].parents || []) { on(q.key); setPref(q.key, q.mode !== "not"); } };
            on(k);
            // an availability rule (S("x") === "Y"): its first choice
            const m = /S\("(\w+)"\) === "(\w+)"/.exec(PREF[k].availability || "");
            if (!parentsOk(k) && m) setPref(m[1], m[2]);
            commit(); goToSetting(k);
          }, k);
          await sleep(1200);
          const tag = `${page.replace(".html", "")}: ${k.replace("morphe_", "")}`;
          const pill = await f.evaluate(k => { const r = document.querySelector(`[data-row="${k}"]`); if (!r) return { none: "no row" }; const b = r.querySelector("[data-color]"); if (!b) return { none: r.querySelector("input[type=color]") ? "the phone's own colour box (input type=color)" : "no colour control" }; if (b.disabled) return { none: "its control is disabled" };
            // the row just under the preview (which stays on top of the list as it scrolls)
            const sc = $("scroller"), S = $("stick").getBoundingClientRect(), R = b.getBoundingClientRect(); sc.scrollTop += R.top - (S.bottom + 60); return {}; }, k);
          if (pill.none) { bad.push(`${tag}: ${pill.none}`); continue; }
          await sleep(400);
          const box = await f.evaluate(k => { const r = document.querySelector(`[data-row="${k}"] [data-color]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, k);
          const off = page === "appview.html" ? await p.evaluate(() => { const r = document.querySelector("iframe").getBoundingClientRect(); return [r.x, r.y]; }) : [0, 0];
          await p.touchscreen.tap(off[0] + box[0], off[1] + box[1]); await sleep(500);
          const d = await f.evaluate(() => {
            const dlg = $("dlg"), b = $("dlgBox"), sv = b.querySelector(".cpsv"), S = $("stick").getBoundingClientRect(), B = b.getBoundingClientRect(), L = $("list").getBoundingClientRect();
            const side = L.left >= S.right - 1, dark = parseFloat(getComputedStyle(dlg, "::before").top) || 0;
            return { open: dlg.classList.contains("open"), sv: !!sv, under: side ? B.left >= S.right - 1 : B.top >= S.bottom - 1, undimmed: side ? (parseFloat(getComputedStyle(dlg, "::before").left) || 0) >= S.right - dlg.getBoundingClientRect().left - 2 : dark >= S.bottom - dlg.getBoundingClientRect().top - 2, svr: sv && (r => [r.x + r.width * .8, r.y + r.height * .25])(sv.getBoundingClientRect()), stage: S.height };
          });
          if (!d.open || !d.sv) { bad.push(`${tag}: the editor's colour picker did not open (${await f.evaluate(([x, y]) => { const e = document.elementFromPoint(x, y); return e ? e.outerHTML.slice(0, 120) : "nothing"; }, box)})`); continue; }
          if (!d.under) bad.push(`${tag}: the picker covers the preview`);
          if (!d.undimmed) bad.push(`${tag}: the preview is dimmed under the picker`);
          // a drag on the colour square: the preview draws the colour while the finger is still down
          const sx = off[0] + d.svr[0], sy = off[1] + d.svr[1];
          const cdp = await ctx.newCDPSession(p);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: sx - 30, y: sy + 20 }] }); await sleep(60);
          for (let i = 1; i <= 5; i++) { await cdp.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: [{ x: sx - 30 + i * 6, y: sy + 20 - i * 4 }] }); await sleep(40); }
          await sleep(450); // a background eases to its colour (.3 s)
          const live = await f.evaluate(k => {
            const v = String(V(k)), m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(v), n = parseInt(m[2], 16), rgb = `${n >> 16}, ${(n >> 8) & 255}, ${n & 255}`;
            const seen = [...document.querySelectorAll("#stage *, #canvas *")].some(e => { const r = e.getBoundingClientRect(); if (r.width < 1 || r.height < 1) return false; const c = getComputedStyle(e); return [c.color, c.backgroundColor, c.borderTopColor, c.fill, c.stroke, c.backgroundImage, c.boxShadow].some(x => x && x.includes(rgb)); });
            const pill = getComputedStyle(document.querySelector(`[data-row="${k}"] [data-color]`)).backgroundImage.includes(rgb);
            return { v, seen, pill, alpha: m[1] || "" };
          }, k);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(100);
          if (!live.seen) bad.push(`${tag}: the preview does not show the colour while it is picked (${live.v})`);
          if (!live.pill) bad.push(`${tag}: the row's pill does not follow the colour`);
          if (live.alpha === "00") bad.push(`${tag}: the picked colour stays fully see-through (${live.v})`);
          // Cancel puts it back
          const before = await f.evaluate(k => { const b = document.querySelector("#dlgBox .cpsw").style.getPropertyValue("--c"); $("dBack").click(); return b; }, k);
          await sleep(400);
          const after = await f.evaluate(k => [String(V(k)), $("dlg").classList.contains("open")], k);
          if (after[1]) bad.push(`${tag}: Cancel did not close the picker`);
          if (await f.evaluate(([k, b]) => colCss(V(k)) !== b, [k, before])) bad.push(`${tag}: Cancel did not put the colour back (${after[0]})`);
          await cdp.detach();
        }
        ok(!errors.length, `${page}: page errors: ${errors.slice(0, 3).join(" | ")}`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "menu-filters-are-toggles-of-the-real-menu-items",
    report: "Nov 29: Library / You bottom menu filter and Feed flyout menu filter still had a box to type names in",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        for (const [k, sw] of [["morphe_hide_account_menu_filter_strings", "morphe_hide_account_menu"], ["morphe_hide_feed_flyout_menu_filter_strings", "morphe_hide_feed_flyout_menu"]]) {
          setPicker(false); setPref(sw, true); setPref(k, ""); commit(); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
          const row = document.querySelector(`[data-row="${k}"]`);
          const names = [...row.querySelectorAll(".lchn")].map(e => e.textContent.trim());
          const box = !!row.querySelector("input.lin");
          // hide one item with its toggle: the value holds its name and the menu drawn in the preview loses it
          const t = [...row.querySelectorAll("[data-lch]")].find(b => b.dataset.lch === (k.includes("account") ? "Time watched" : "Share"));
          t && t.click(); await new Promise(r => setTimeout(r, 1500));
          const shown = [...document.querySelectorAll("#stage .dev div, #canvas .dev div")].filter(e => e.getBoundingClientRect().height > 2 && !e.closest(".gone7") && e.children.length <= 2).map(e => e.textContent.trim());
          out[k] = { names, box, value: String(V(k)), title: row.querySelector(".ttl")?.textContent.trim(), stillDrawn: shown.includes(k.includes("account") ? "Time watched" : "Share") };
        }
        return out;
      });
      const bad = [];
      for (const [k, x] of Object.entries(r)) {
        const want = k.includes("account") ? ["Your videos", "Time watched", "Get YouTube Premium"] : ["Save to Watch later", "Share", "Not interested", "Report"];
        if (x.box) bad.push(`${k}: still has a box to type in`);
        if (!want.every(n => x.names.includes(n))) bad.push(`${k}: toggles ${JSON.stringify(x.names)} miss some of ${want.join(", ")}`);
        if (!/Time watched|Share/.test(x.value)) bad.push(`${k}: the toggle did not write the name (${JSON.stringify(x.value)})`);
        if (x.stillDrawn) bad.push(`${k}: the hidden item is still drawn in the preview`);
        if (/filter/i.test(x.title || "")) bad.push(`${k}: titled "${x.title}" like the switch above it`);
      }
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, bad.join("\n"));
      await ctx.close();
    },
  },
  {
    name: "feed-home-grouped-without-raw-or-repeated-titles",
    report: "Nov 29: Feed > Home seemed to repeat items and was grouped poorly",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_youtube_doodles"); await new Promise(r => setTimeout(r, 1500));
        const heads = [...document.querySelectorAll("#list .subhead")].map(e => e.textContent.trim());
        const rows = [...document.querySelectorAll("#list [data-row]")].filter(r => !r.closest(".kids:not(.open)"));
        const titles = rows.map(r => { const sh = r.closest(".shared")?.querySelector(".shead")?.textContent.trim() || r.querySelector(".over")?.textContent.trim() || ""; return [sh, r.querySelector(".ttl")?.textContent.replace(/\d+$/, "").trim()]; });
        const raw = titles.filter(([, t]) => /^(hide|show|disable|enable) [a-z_ ]+$/.test(t || "") && t === t.toLowerCase());
        const seen = new Map(), dup = [];
        for (const [sh, t] of titles) { const key = sh + "|" + t; if (seen.has(key)) dup.push(key); seen.set(key, 1); }
        return { heads, raw, dup };
      });
      ok(r.heads.length >= 8, `Feed > Home has only ${r.heads.length} headings: ${r.heads.join(", ")}`);
      ok(!r.raw.length, `rows titled with a raw setting name: ${r.raw.map(x => x[1]).join(", ")}`);
      ok(!r.dup.length, `titles repeated in the same group: ${r.dup.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "editor-text-larger-controls-same-size",
    report: "Nov 29: text of the redesign 10% larger, controls not larger; live previews keep their sizes",
    async run() {
      const bad = [];
      for (const th of ["clean", "glass", "yt"]) {
        const { p, ctx } = await open();
        const r = await p.evaluate(async th => {
          if (th !== "clean") { theme = th; applyTheme(); }
          setPicker(false); goToSetting("morphe_hide_cast_button"); await new Promise(r => setTimeout(r, 1500));
          const app = $("app"), m = () => {
            const t = document.querySelector("#list .row .ttl"), tg = document.querySelector("#list .lt7, #list .sw"), tab = document.querySelector("#tabs .tab7"), st = document.querySelector("#stage [style*='font-size']");
            return { t: parseFloat(getComputedStyle(t).fontSize), tg: tg.getBoundingClientRect().width, tgh: tg.getBoundingClientRect().height, tab: tab.getBoundingClientRect().height, st: st ? parseFloat(getComputedStyle(st).fontSize) : 0 };
          };
          const now = m(); app.style.setProperty("--tx", "1"); await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r))); const base = m(); app.style.removeProperty("--tx");
          return { now, base };
        }, th);
        const { now, base } = r;
        if (Math.abs(now.t / base.t - 1.1) > .02) bad.push(`${th}: a card title is ${now.t}px, ${base.t}px at the old size (not 10% larger)`);
        if (Math.abs(now.tg - base.tg) > 1.5 || Math.abs(now.tgh - base.tgh) > .5) bad.push(`${th}: a toggle changed size with the text (${base.tg.toFixed(1)} to ${now.tg.toFixed(1)}px wide)`);
        if (Math.abs(now.tab - base.tab) > .5) bad.push(`${th}: the tabs got taller`);
        if (now.st !== base.st) bad.push(`${th}: text in the live preview changed size (${base.st} to ${now.st}px)`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "colour-picker-buttons-one-size",
    report: "Nov 29: Translated text color: OK, Cancel and Default were not the same size",
    async run() {
      const bad = [];
      for (const th of ["clean", "glass", "yt"]) {
        const { p, ctx } = await open();
        const r = await p.evaluate(async th => {
          if (th !== "clean") { theme = th; applyTheme(); }
          setPicker(false); setPref("morphe_live_chat_translate", true); setPref("morphe_live_chat_translate_use_color", true); commit(); goToSetting("morphe_live_chat_translate_color"); await new Promise(r => setTimeout(r, 1200));
          colorPop("morphe_live_chat_translate_color"); await new Promise(r => setTimeout(r, 600));
          return [...document.querySelectorAll("#dlgBox .acts .dbtn")].map(b => { const q = b.getBoundingClientRect(), cs = getComputedStyle(b); return [b.textContent.trim(), Math.round(q.width), Math.round(q.height), cs.backgroundColor]; });
        }, th);
        if (r.length !== 3) { bad.push(`${th}: ${r.length} buttons`); continue; }
        const [w, h] = [r.map(x => x[1]), r.map(x => x[2])];
        if (Math.max(...w) - Math.min(...w) > 2 || Math.max(...h) - Math.min(...h) > 1) bad.push(`${th}: ${r.map(x => `${x[0]} ${x[1]}x${x[2]}`).join(", ")}`);
        if (th !== "yt" && new Set(r.slice(1).map(x => x[3])).size > 1) bad.push(`${th}: Cancel and Default look different (${r.map(x => x[3]).join(" / ")})`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "snackbar-both-themes-and-locks-say-what-unlocks",
    report: "Nov 29: the light snackbar colour and the locked theme custom colours were confusing next to the other options",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_custom_snackbar_theme", true); setPref("morphe_custom_snackbar_color_dark", "#123456"); setPref("morphe_custom_snackbar_color_light", "#FFD6E0"); commit();
        goToSetting("morphe_custom_snackbar_corner_radius"); await new Promise(r => setTimeout(r, 1500));
        const bgs = [...document.querySelectorAll('#stage [data-k="morphe_hide_snackbar"] > div, #stage [data-k="morphe_hide_snackbar"]')].map(e => getComputedStyle(e).backgroundColor);
        setPref("morphe_theme_color_dark", "PURE_BLACK"); commit(); goToSetting("morphe_theme_color_dark_custom"); await new Promise(r => setTimeout(r, 1500));
        const need = document.querySelector('[data-row="morphe_theme_color_dark_custom"] .need3')?.textContent.trim() || "";
        return { bgs, need };
      });
      ok(r.bgs.some(b => b.includes("18, 52, 86")) && r.bgs.some(b => b.includes("255, 214, 224")), `the snackbar preview does not show both theme colours at once: ${r.bgs.join(" | ")}`);
      ok(/Custom/.test(r.need), `the locked custom dark colour does not say it needs Custom: "${r.need}"`);
      await ctx.close();
    },
  },
  {
    name: "menu-filter-items-drawn-where-they-sit",
    report: "Nov 29 (14:01): the menu filter toggles had no animation of the item leaving, and no picture of where each item sits; their cards carried a wordy line",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        for (const [k, sw] of [["morphe_hide_account_menu_filter_strings", "morphe_hide_account_menu"], ["morphe_hide_feed_flyout_menu_filter_strings", "morphe_hide_feed_flyout_menu"]]) {
          setPicker(false); setPref(sw, true); setPref(k, ""); commit(); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
          const row = () => document.querySelector(`[data-row="${k}"]`);
          const sum = row().querySelector(".sum")?.textContent.trim() || "";
          const miss = [];
          for (const name of LIST_NAMES[k]) {
            const t = [...row().querySelectorAll("[data-lch]")].find(b => b.dataset.lch === name); if (!t) { miss.push(name + " (no toggle)"); continue; }
            t.click(); await new Promise(r => setTimeout(r, 450));
            const m = [...document.querySelectorAll("#canvas .dev .tgt7")].filter(e => e.classList.contains("mark7") || e.classList.contains("gone7"));
            const hit = m.find(e => (e.dataset.it || "").toLowerCase().includes(name.toLowerCase()) && !e.classList.contains("instant7"));
            const dev = document.querySelector("#canvas .dev"), d = dev && dev.getBoundingClientRect(), h = hit && hit.getBoundingClientRect();
            if (!hit) miss.push(name + " (not marked)"); else if (h.height > 2 && (h.bottom > d.bottom + 1 || h.top < d.top - 1)) miss.push(name + " (outside the phone)");
            [...row().querySelectorAll("[data-lch]")].find(b => b.dataset.lch === name)?.click(); await new Promise(r => setTimeout(r, 250));
          }
          out[k] = { sum, miss };
        }
        return out;
      });
      const bad = [];
      for (const [k, x] of Object.entries(r)) {
        if (/exactly this name|contains the name/.test(x.sum)) bad.push(`${k}: still says "${x.sum}"`);
        if (x.miss.length) bad.push(`${k}: ${x.miss.join(", ")}`);
      }
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, bad.join("\n"));
      await ctx.close();
    },
  },
  {
    name: "queue-pages-load-three-without-sentences",
    report: "Nov 29 (14:01): Load queue pages on scroll had white sentences and only 2 videos came in",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_native_queue_fetch_on_scroll"); await new Promise(r => setTimeout(r, 400));
        select("morphe_native_queue_fetch_on_scroll", "list"); await new Promise(r => setTimeout(r, 2600));
        const feet = [...document.querySelectorAll("#canvas .sf7, #canvas .foot")].map(e => e.textContent.trim()).filter(Boolean);
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => [...c.querySelectorAll(".q7 > div")].filter(d => /Up next/.test(d.textContent)).length);
        return { feet, sides };
      });
      ok(!r.feet.length, `sentences under the phones: ${r.feet.join(" | ")}`);
      ok(r.sides.includes(3) && r.sides.includes(0), `new videos per side: ${JSON.stringify(r.sides)} (want 0 Off, 3 On)`);
      await ctx.close();
    },
  },
  {
    name: "glass-lens-bends-only-while-moving",
    report: "Nov 29 (14:01, 15:14, 17:11), Nov 30: Glass words never warped; then jagged edges, doubled words, unchanged tabs and a wheel bent at rest; then the lens also touched tabs the glide never reached. Dec 2: the liquid glass press (HushFeed) replaces the motion lens: three passes in Full glass, one in Light, none in Flat",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const passes = c => { const id = (getComputedStyle(c).filter.match(/#([^"')]+)/) || [])[1], f = id && document.getElementById(id); return f ? f.querySelectorAll("feDisplacementMap").length : 0; };
        const scaleOf = c => { const id = (getComputedStyle(c).filter.match(/#([^"')]+)/) || [])[1], f = id && document.getElementById(id); return f ? Math.max(...[...f.querySelectorAll("feDisplacementMap")].map(d => +d.getAttribute("scale"))) : -1; };
        const gx = sp => { const g = document.createRange(); g.selectNodeContents(sp); const q = g.getBoundingClientRect(); return q.left + q.width / 2; }; // (the middle: the words under the glass grow toward it)
        // the map is drawn at the screen's own pixels at least (Skia samples it nearest-neighbour: a CSS-pixel map stretched to the phone showed stair steps)
        out.mapPx = lqBendMap(60, 30, 15).cv.width / 60; out.dpr = window.devicePixelRatio || 1;
        for (const tier of [1, 2, 0]) {
          theme = "glass"; applyTheme(); glassForced = tier; glassTierApply(); design = "clean"; setPicker(false); renderAll(); await wait(800);
          goToSetting("morphe_mute_video_button"); await wait(1500);
          let t = document.querySelector('[data-row="morphe_mute_video_button"] .lt7'); t.scrollIntoView({ block: "center" }); await wait(700);
          t = document.querySelector('[data-row="morphe_mute_video_button"] .lt7');
          const o = out[tier] = { restCopy: !!document.querySelector(".lenscopy"), restLensing: !!document.querySelector(".lensing") };
          t.click(); let peak = 0, seen = 0, doubled = 0, drift = 0, glass = 0, np = 0;
          for (let i = 0; i < 16; i++) {
            await wait(30); if (document.querySelector(".lqbub")) glass++;
            const c = document.querySelector(".lenscopy"); if (!c) continue; seen++;
            peak = Math.max(peak, scaleOf(c)); np = Math.max(np, passes(c));
            const tg = c.previousElementSibling; // the toggle itself: each word is hidden while the copy shows it, never both
            const ws = [...tg.children].filter(e => e.tagName === "SPAN"), cw = [...c.children].filter(e => e.tagName === "SPAN");
            if (!tg.classList.contains("lensing") || ws.some((e, k) => cw[k] && getComputedStyle(cw[k]).visibility !== "hidden" && e.textContent.trim() && getComputedStyle(e).webkitTextFillColor !== "rgba(0, 0, 0, 0)")) doubled++;
            ws.forEach((sp, k) => { if (cw[k]) drift = Math.max(drift, Math.abs(gx(sp) - gx(cw[k]))); });
          }
          Object.assign(o, { seen, peak, doubled, drift, glass, np });
          await wait(1500); o.afterCopy = !!document.querySelector(".lenscopy"); o.afterLensing = !!document.querySelector(".lensing"); o.afterGlass = !!document.querySelector(".lqbub");
        }
        // a tab row scrolled to the side (Full glass): the copy shows the same tabs in the same places, and the tabs the
        // glass never reaches keep their own words
        glassForced = 2; glassTierApply(); await wait(300);
        const row = [...document.querySelectorAll(".tabs7")].find(e => e.offsetWidth && !e.classList.contains("lenscopy"));
        if (row) {
          row.scrollIntoView({ block: "center" }); await wait(500); const ts = [...row.querySelectorAll(".tab7")], cur = ts.findIndex(e => e.getAttribute("aria-selected") === "true");
          const nx = (cur + 1) % ts.length, far = ts.map((e, i) => i).filter(i => i !== cur && i !== nx && Math.abs(i - cur) > 1 && Math.abs(i - nx) > 1).map(i => ts[i].dataset.tab || ts[i].textContent);
          ts[nx].click(); let tabOff = 0, tabSeen = 0, tabPeak = 0, farHit = 0;
          for (let i = 0; i < 14; i++) { await wait(35); const c = document.querySelector(".tabs7.lenscopy"); if (!c) continue; tabSeen++; tabPeak = Math.max(tabPeak, scaleOf(c)); const o = c.previousElementSibling; o.querySelectorAll(":scope > .tab7").forEach(e => { const tx = e.querySelector(".tx") || e; if (far.includes(e.dataset.tab || e.textContent) && getComputedStyle(tx).webkitTextFillColor === "rgba(0, 0, 0, 0)") farHit++; }); const A = o.querySelectorAll(".tab7"), B = c.querySelectorAll(".tab7"); const mx = e => { const q = e.getBoundingClientRect(); return q.left + q.width / 2; }; A.forEach((e, k) => { if (B[k]) tabOff = Math.max(tabOff, Math.abs(mx(e) - mx(B[k]))); }); }
          Object.assign(out, { tabSeen, tabOff, tabPeak, farHit, farN: far.length });
        }
        // the wheel keeps the motion lens: crisp at rest, bent only while it turns
        glassForced = 1; glassTierApply(); await wait(300);
        const w = [...document.querySelectorAll("#list .wheel")].find(e => e.offsetWidth && !e.classList.contains("off"));
        if (w) {
          w.scrollIntoView({ block: "center" }); await wait(700); out.wRest = w.classList.contains("wbend") || getComputedStyle(w.querySelector(".wmag")).visibility !== "hidden"; // (the bent copy rests laid out but unseen, so its lens has its size: round 14)
          let pos = +w.dataset.pos || 0, bent = 0;
          for (let i = 0; i < 12; i++) { pos += .25; wheelPaint(w, pos); await new Promise(r => requestAnimationFrame(r)); await wait(16); if (w.classList.contains("wbend")) bent++; }
          out.wBent = bent; await wait(900); out.wAfter = w.classList.contains("wbend");
        }
        return out;
      });
      ok(r.mapPx >= r.dpr - .01, `the bend map is drawn at ${r.mapPx} px per CSS px on a ${r.dpr}x screen`);
      for (const [tier, want] of [[2, 3], [1, 1]]) {
        const o = r[tier];
        ok(!o.restCopy && !o.restLensing, `level ${tier}: a lens copy is on screen at rest`);
        ok(o.seen >= 4 && o.peak > 1, `level ${tier}: the toggle's words did not bend under the glass (${o.seen} samples, peak ${o.peak})`);
        ok(o.np === want, `level ${tier}: the words bend in ${o.np} passes (want ${want}: Full splits red, green and blue, Light bends once)`);
        ok(o.doubled === 0, `level ${tier}: the toggle's own words showed under the bent copy (${o.doubled} samples)`);
        ok(o.drift < 1, `level ${tier}: the copy's words sat ${o.drift.toFixed(1)} px off the toggle's words`);
        ok(!o.afterCopy && !o.afterLensing && !o.afterGlass, `level ${tier}: the glass stayed after the toggle settled`);
      }
      ok(r[0].glass > 3 && r[0].seen === 0, `Flat glass: the glass should swell with no copy of the words (${r[0].glass} glass samples, ${r[0].seen} copies)`);
      ok(!r[0].afterGlass, "Flat glass: the glass stayed after the toggle settled");
      if (r.tabSeen !== undefined) { ok(r.tabSeen >= 3 && r.tabPeak > 1, `the tabs did not bend under the glass (${r.tabSeen} samples, peak ${r.tabPeak})`); ok(r.tabOff < 1, `the tab copy sat ${r.tabOff.toFixed(1)} px off the tabs`); ok(r.farN > 0, "setup: no tab away from the glass"); ok(!r.farHit, `tabs the glass never reached went through the copy (${r.farHit} samples)`); }
      if (r.wRest !== undefined) { ok(!r.wRest, "the wheel is bent at rest"); ok(r.wBent >= 4, `the wheel did not bend while turning (${r.wBent} frames)`); ok(!r.wAfter, "the wheel stayed bent after it stopped"); }
      await ctx.close();
    },
  },
  {
    name: "locks-name-the-setting-they-need",
    report: "Nov 29 (14:01): the snackbar colours were locked while Custom snackbar was off, with only \"Parent setting must be On\"",
    async run() {
      const { p, ctx } = await open();
      const t = await p.evaluate(async () => { setPicker(false); setPref("morphe_custom_snackbar_theme", false); commit(); goToSetting("morphe_custom_snackbar_color_light"); await new Promise(r => setTimeout(r, 1500)); return document.querySelector('[data-row="morphe_custom_snackbar_color_light"]')?.textContent || ""; });
      ok(/Custom snackbar/.test(t) && !/Parent setting must be/.test(t), `the lock does not name Custom snackbar: ${t.slice(0, 200)}`);
      await ctx.close();
    },
  },
  {
    name: "stories-drawn-where-morphe-acts-nov29",
    report: "Nov 29 (14:01): another story was on the wrong screen (Help & feedback); a pass against Morphe's code found about 20 more",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const html = async (k, ms = 1600) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms)); return document.querySelector("#canvas")?.innerHTML || ""; };
        const out = {};
        out.album = /Artist ·/.test(await html("morphe_hide_album_cards")) && !/midnight tapes<\/div>/.test(await html("morphe_hide_album_cards", 200));
        out.youMay = /You may like/.test(await html("morphe_hide_you_may_like_section"));
        out.history = /Recent searches/.test(await html("morphe_settings_search_history"));
        out.series = /Series/.test(await html("morphe_series_tracker"));
        out.notif = /New Short from/.test(await html("morphe_hide_shorts_notifications"));
        out.desc = /Description/.test(await html("morphe_hide_shorts_video_description"));
        out.loop = /Loop \d of/.test(await html("morphe_loop_count", 3200)) === false;
        out.vot = !/voice-over|Привет/.test(await html("morphe_vot_enabled"));
        out.chapters = (await html("morphe_disable_chapter_skip_double_tap", 300), document.querySelectorAll("#canvas .dl7")[0]?.querySelectorAll(".finger, [class*=finger]").length >= 2);
        setPref("morphe_speed_tap_and_hold", 0); commit(); const sp = await html("morphe_speed_tap_and_hold", 1200); out.speed0 = !/0x ▸▸/.test(sp);
        out.mini = /Lo-fi beats/.test(await html("morphe_miniplayer_swipe_up_expand", 300));
        return out;
      });
      const bad = Object.entries(r).filter(([, v]) => !v).map(([k]) => k);
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, `stories still drawn the old way: ${bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "stories-fixed-nov29-pm",
    report: "Nov 29 (15:14): faded half phones hid the shown parts, chapter skip fingers on one side, haptic pill over the level bar, the two navigation animations looked the same, an empty grey page under the opened player, an invented 'Live Short skipped' toast",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const go = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms)); return [...document.querySelectorAll("#canvas .dl7 .dev")]; };
        const out = {};
        // half phones: the fade is short, and the three stories Max named draw a whole phone
        out.fade = CROP_FADE <= 12;
        // and the parts they show sit clear of the fade (a whole phone, or above the fade of a half one)
        const clear = d => { if (!d.classList.contains("crop7")) return true; const b = d.getBoundingClientRect(), k = b.height / d.offsetHeight, H = d.clientHeight, cut = +d.dataset.cut || CROP_CUT, top = d.classList.contains("ctop7"), edge = top ? b.top + (H - cut - CROP_FADE) * k : b.top + (cut + CROP_FADE) * k; return [...d.querySelectorAll(".tgt7:not(.gone7), .new7, .pd7, .show7")].every(e => { const r = e.getBoundingClientRect(); return r.height < 2 || (top ? r.bottom <= edge + 2 : r.top >= edge - 2); }); };
        for (const k of ["morphe_post_image_download", "morphe_shorts_autoplay_background", "morphe_hide_album_cards", "morphe_hide_shorts_notifications"]) out[k] = (await go(k, 1600)).every(clear);
        // chapter skip: one finger on each side
        { const d = (await go("morphe_disable_chapter_skip_double_tap", 500))[0], b = d.getBoundingClientRect(); const xs = [...d.querySelectorAll(".finger")].map(f => (f.getBoundingClientRect().left + f.getBoundingClientRect().width / 2 - b.left) / b.width); out.fingers = xs.length >= 2 && Math.min(...xs) < .35 && Math.max(...xs) > .65; }
        // haptic: the buzz pill and the level bar never overlap
        { const d = (await go("morphe_swipe_haptic_feedback", 1700))[1]; const v = d.querySelector(".vib7"), l = d.querySelector(".lvl7"); const a = v && v.getBoundingClientRect(), c = l && l.getBoundingClientRect(); out.haptic = !!a && !!c && (a.right <= c.left || c.right <= a.left || a.bottom <= c.top || c.bottom <= a.top); }
        // navigation animations: Off swaps the page at once, On eases it in
        { const ds = await go("morphe_navigation_bar_animations", 0); await new Promise(r => setTimeout(r, 1)); let off = 0, on = 0; for (let i = 0; i < 40; i++) { await new Promise(r => setTimeout(r, 25)); const o = ds.map(d => +getComputedStyle(d.querySelector(".pg2") || d).opacity); if (o[0] > .99) off++; if (o[1] > .05 && o[1] < .95) on++; } out.nav = off > 0 && on > 0; }
        // swipe up: a watch page under the opened player
        { const ds = await go("morphe_miniplayer_swipe_up_expand", 2600); const w = ds[1] && ds[1].querySelector(".wp7"); out.watch = !!w && +getComputedStyle(w).opacity > .9 && /Subscribe/.test(w.textContent); }
        // live Shorts: no toast
        { const ds = await go("morphe_hide_shorts_live_streams", 2400); out.live = !/skipped/i.test(ds.map(d => d.textContent).join(" ")); }
        return out;
      });
      const bad = Object.entries(r).filter(([, v]) => !v).map(([k]) => k);
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, `still drawn the old way: ${bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "swipe-zone-preview-flashes-dimming",
    report: "Nov 29 (15:14, then 17:11): Press for Swipe zone preview flashed in a loop and its fade out was never complete; then: flash faster, and dim rather than fade out completely",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_swipe_zone_preview"); await new Promise(r => setTimeout(r, 300)); select("morphe_swipe_zone_preview", "list");
        const o = []; for (let i = 0; i < 70; i++) { await new Promise(r => setTimeout(r, 50)); const zs = [...document.querySelectorAll("#stage .zones")]; o.push(zs.length ? Math.max(...zs.map(z => +getComputedStyle(z).opacity)) : 0); }
        return o;
      });
      const low = Math.min(...r.slice(4)), mids = r.filter(v => v > .45 && v < .9).length;
      let peaks = 0; for (let i = 1; i < r.length; i++) if (r[i] > .95 && r[i - 1] <= .95) peaks++;
      ok(low > .2, `the zones fade out completely between flashes (down to ${low.toFixed(2)})`);
      ok(low < .5, `the zones do not dim between flashes (lowest ${low.toFixed(2)})`);
      ok(peaks >= 4, `the zones flash only ${peaks} times in 3.5 s`);
      ok(mids >= 4, `the zones snap instead of easing (${mids} mid samples)`);
      await ctx.close();
    },
  },
  {
    name: "stories-fixed-nov29-eve",
    report: "Nov 29 (17:11), Nov 30: Double-tap chapter skip lost its two taps, Auto hide skip button hid at once (then stayed 4.5 s, Max wants 1 s and the loop), Skip live Shorts moved on as slowly as a finger, Autoplay in background was incomplete, Push notifications ran off the phone",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const play = async k => { setPicker(false); goToSetting(k); await wait(300); select(k, "list"); };
        const out = {};
        // two fingers, each tapping twice (a tap restarts the finger's "tap" class)
        await play("morphe_disable_chapter_skip_double_tap");
        const taps = new Map(), obs = new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (e.classList.contains("finger") && e.classList.contains("tap") && !(m.oldValue || "").includes("tap")) taps.set(e, (taps.get(e) || 0) + 1); }));
        obs.observe(document.querySelector("#canvas"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        await wait(1600); obs.disconnect(); out.taps = [...taps.values()].filter(n => n >= 2).length;
        // the skip button stays up a while on the On phone before it fades (frame timeline)
        await play("morphe_sb_auto_hide_skip_button");
        const t0 = performance.now(); let gone = null, offGone = false;
        for (let i = 0; i < 50 && gone == null; i++) { await wait(150); const sk = [...document.querySelectorAll("#canvas .sk")]; if (sk.length === 2) { if (+getComputedStyle(sk[1]).opacity < .5) gone = performance.now() - t0; if (+getComputedStyle(sk[0]).opacity < .5) offGone = true; } }
        let back = null; for (let i = 0; i < 30 && gone != null && back == null; i++) { await wait(100); const sk = [...document.querySelectorAll("#canvas .sk")]; if (sk.length === 2 && +getComputedStyle(sk[1]).opacity > .9) back = performance.now() - t0; }
        out.skipShown = gone; out.offGone = offGone; out.skipBack = back;
        // Hide live streams (2.5.0-dev.8 took live streams out of the Shorts sequence): the swipe brings the live Short
        // Off and a regular one On
        await play("morphe_hide_shorts_live_streams"); await wait(1800);
        // read by each phone's label (a Hide setting puts Hide first in the clean design)
        out.liveShorts = [...document.querySelectorAll("#canvas .dev")].map(d => [d.closest(".dl7")?.querySelector(":scope > span")?.textContent.trim(), /LIVE/.test([...d.querySelectorAll(".sv7")].pop()?.textContent || "")]);
        // Autoplay in background: On shows the next Shorts' names, Off keeps the same one and shows the loop mark
        await play("morphe_shorts_autoplay_background"); let names = new Set(), loop = false;
        for (let i = 0; i < 45; i++) { await wait(130); const ps = document.querySelectorAll("#canvas .pip7"); if (ps.length === 2) { ps[1].querySelectorAll(".pv8 b").forEach(b => names.add(b.parentElement.textContent)); if (ps[0].querySelector(".lp7")) loop = true; if (ps[0].querySelectorAll(".pv8").length !== 1) loop = "two"; } }
        out.apNames = names.size; out.apLoop = loop;
        // Push notifications: the cards stay inside the phone
        await play("morphe_hide_shorts_notifications"); await wait(1300);
        const d = document.querySelector("#canvas .dev"), R = d.getBoundingClientRect();
        out.notifOver = Math.max(...[...d.querySelectorAll("b")].map(b => b.parentElement.parentElement.getBoundingClientRect().right - R.right));
        return out;
      });
      ok(r.taps >= 2, `the chapter skip's fingers did not both tap twice (${r.taps} of 2)`);
      ok(r.skipShown != null && r.skipShown > 800 && r.skipShown < 1700, `the On phone's Skip button hid after ${r.skipShown == null ? "never" : Math.round(r.skipShown) + " ms"} (Max, Nov 30: it stays 1 s, then the loop begins)`);
      ok(r.skipBack != null && r.skipBack - r.skipShown < 2000, `the Skip button's next round came ${r.skipBack == null ? "never" : Math.round(r.skipBack - r.skipShown) + " ms"} after it hid`);
      ok(!r.offGone, "the Off phone's Skip button hid");
      ok(r.liveShorts.length === 2 && r.liveShorts.every(([l, live]) => live === /^(Off|Show)$/.test(l)), `Hide live streams: the live Short should come in Off only: ${JSON.stringify(r.liveShorts)}`);
      ok(r.apNames >= 3, `Autoplay in background On did not move through the next Shorts (${r.apNames} names)`);
      ok(r.apLoop === true, `Autoplay in background Off did not loop the same Short under a loop mark (${r.apLoop})`);
      ok(r.notifOver <= 1, `the push notification cards run ${r.notifOver.toFixed(0)} px past the phone`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "no-code-after-line-comments",
    report: "Nov 29 (17:11): Double-tap chapter skip's taps were written after a // comment on the same line and never ran",
    async run() {
      const fs = require("fs"), path = require("path"), dir = path.join(__dirname, "../../web/js"), bad = [];
      for (const f of fs.readdirSync(dir, { recursive: true }).filter(f => f.endsWith(".js"))) fs.readFileSync(path.join(dir, f), "utf8").split("\n").forEach((l, i) => {
        const c = l.search(/(^|[\s;)}])\/\/ /); if (c < 0) return; const tail = l.slice(c);
        // a step or call written after the comment: "at(350, () => {", "fingerTo(f, ...);"
        if (/\b(at|later|dT|setTimeout|fingerTo|tapF)\(\d*[^)]*\)\s*=>|\);\s*(at|later|dT|fingerTo|tapF)\(/.test(tail) && /=> \{[^}]*\}\);/.test(tail)) bad.push(`${f}:${i + 1}`);
      });
      ok(!bad.length, `code after a // comment never runs: ${bad.join(", ")}`);
    },
  },
  {
    name: "every-story-keeps-its-parts-clear-of-the-fade",
    limit: 900000, // (plays every story: minutes, not a hang)
    report: "Nov 29 (17:11), Nov 30: Push notifications sat in a half phone's faded end; Max asked for a check that covers every story made later, and Skip live Shorts was cropped though its swipe runs top to bottom",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), bad = new Set(), swiped = [];
        setPicker(false); quickSection("feed"); await wait(300);
        // every story drawn as a half phone (all of them come from CROP7), so one added later is checked
        // without being listed here
        for (const k of Object.keys(SCN).filter(k => PREF[k] && CROP7[k])) {
          stopScenario(); pairMemo = null; playScenario(k);
          for (const t of [450, 1100, 1900]) {
            await wait(t === 450 ? 450 : t === 1100 ? 650 : 800);
            for (const d of document.querySelectorAll("#canvas .dev.crop7.port")) {
              if (d.querySelector(".sv7") && !swiped.includes(k)) swiped.push(k); // a whole Short swiping: never a half phone
              const b = d.getBoundingClientRect(), kk = b.height / (d.offsetHeight || 1), H = d.clientHeight, cut = +d.dataset.cut || CROP_CUT, top = d.classList.contains("ctop7");
              const edge = top ? b.top + (H - cut - CROP_FADE + d.clientTop) * kk : b.top + (cut + CROP_FADE + d.clientTop) * kk;
              for (const e of d.querySelectorAll(".tgt7:not(.gone7), .new7, .pd7, .show7")) {
                const q = e.getBoundingClientRect(); if (q.height < 2 || q.width < 2 || getComputedStyle(e).visibility === "hidden") continue;
                const over = top ? q.bottom - Math.max(edge, q.top) : Math.min(edge, q.bottom) - q.top;
                if (over > 2) bad.add(`${k} (${over.toFixed(0)} px)`);
              }
            }
          }
        }
        stopScenario(); return { bad: [...bad], swiped };
      });
      ok(!r.bad.length, `a shown part reaches into a half phone's faded end: ${r.bad.join(", ")}`);
      ok(!r.swiped.length, `a story that swipes whole Shorts is drawn as a half phone: ${r.swiped.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "sole-list-reset-sits-under-the-toggle",
    report: "Nov 30: Comments carousel filter's Reset took a row of its own in the drop-down; Max wants it under the Off / On toggle, sliding in with the drop-down while the toggle rises, on every such card",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = { cards: [] };
        setPicker(false);
        for (const par of ["morphe_hide_comments_carousel", "morphe_hide_feed_flyout_menu", "morphe_hide_account_menu"].filter(k => PREF[k])) {
          setPref(par, true); commit(); goToSetting(par); await wait(1300);
          const q = s => document.querySelector(`[data-row="${par}"] ${s}`), kids = () => document.querySelector(`[data-kids-of="${par}"]`);
          if (q(".kidbtn") && q(".kidbtn").getAttribute("aria-expanded") !== "true") { q(".kidbtn").click(); await wait(600); }
          // (a sub-options pill moved above the toggle, .tpill: the toggle keeps its place under it, Dec 4 card-title fit)
          const c = { par, under: !!q(".side > .sreset .lreset"), ownRow: !!kids()?.querySelector(".lreset, .ttlrow"), pillUp: !!q(".ttl.tpill") };
          const t0 = q(".lt7").getBoundingClientRect().top; c.open = Math.round(q(".sreset").getBoundingClientRect().height);
          q(".kidbtn").click(); const mid = []; for (let i = 0; i < 5; i++) { await wait(45); mid.push([q(".sreset").getBoundingClientRect().height, kids().getBoundingClientRect().height]); }
          await wait(400); c.closed = Math.round(q(".sreset").getBoundingClientRect().height); c.rise = Math.round(q(".lt7").getBoundingClientRect().top - t0);
          c.together = mid.filter(([a, b]) => a > 1 && a < c.open - 1 && b > 1).length; // both part way at the same moments: one clock
          q(".kidbtn").click(); await wait(600); setPref(par, false); commit(); await wait(800);
          const sr = q(".sreset"); c.off = sr ? Math.round(sr.getBoundingClientRect().height) : 0;
          out.cards.push(c);
        }
        return out;
      });
      ok(r.cards.length >= 3, `setup: ${r.cards.length} cards`);
      for (const c of r.cards) {
        ok(c.under && !c.ownRow, `${c.par}: Reset is not under the toggle (${c.under}) or still has its own row (${c.ownRow})`);
        ok(c.open > 20 && c.closed < 2, `${c.par}: Reset does not open and close with the drop-down (${c.open} / ${c.closed} px)`);
        if (c.pillUp) ok(Math.abs(c.rise) < 1, `${c.par}: under the sub-options pill the toggle should keep its place (${c.rise} px)`);
        else ok(c.rise > 4 && c.rise < 24, `${c.par}: the toggle did not rise to centre the pair (${c.rise} px)`);
        ok(c.together >= 2, `${c.par}: Reset and the drop-down do not move together (${c.together} shared frames)`);
        ok(c.off < 2, `${c.par}: Reset shows with the switch off (${c.off} px)`);
      }
      await ctx.close();
    },
  },
  {
    name: "twin-rows-name-their-bar",
    report: "Nov 29 (15:14): Navigation showed Create, Notifications, Search and Settings button twice with the same titles (navigation bar and toolbar)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_toolbar_create_button"); await new Promise(r => setTimeout(r, 1500));
        // (rows in a row with the same caption share one heading over them: shareCards, .shared)
        const txt = k => { const row = document.querySelector(`[data-row="${k}"]`); return row ? (row.closest(".card, .unit, .shared") || row).textContent : ""; };
        return { bar: txt("morphe_hide_create_button"), tool: txt("morphe_hide_toolbar_create_button") };
      });
      ok(/Navigation bar/.test(r.bar), `the navigation bar's Create button row does not say so: ${r.bar.slice(0, 120)}`);
      ok(/Toolbar/.test(r.tool), `the toolbar's Create button row does not say so: ${r.tool.slice(0, 120)}`);
      await ctx.close();
    },
  },
  {
    name: "gesture-hint-not-stuck",
    report: "Nov 25 (12:49): the 'Pull up for precise seeking' pill stayed on screen in Slide to seek, Precise seeking gesture and others",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const vis = () => { const h = document.querySelector('#stage [data-k="morphe_hide_player_gesture_hints"]'); return !!h && getComputedStyle(h).visibility !== "hidden" && h.getBoundingClientRect().height > 0; };
        setPicker(false); quickSection("seekbar"); await new Promise(r => setTimeout(r, 500));
        const out = { rest: vis() };
        for (const k of ["morphe_slide_to_seek", "morphe_disable_precise_seeking_gesture", "morphe_tap_to_seek"]) { select(k, "list"); await new Promise(r => setTimeout(r, 600)); out[k] = vis(); }
        select("morphe_hide_player_gesture_hints", "list"); await new Promise(r => setTimeout(r, 600)); out.own = vis();
        return out;
      });
      const stuck = Object.entries(r).filter(([k, v]) => k !== "own" && v).map(([k]) => k);
      ok(!stuck.length, `the gesture hint pill shows in: ${stuck.join(", ")}`);
      ok(r.own, "the gesture hint pill does not show for its own setting");
      await ctx.close();
    },
  },
  {
    name: "demo-finger-follows-scrolled-page",
    report: "Nov 25 (14:58): Video action bar layout, started from another setting, spawned the finger at the very top of the screen, almost clipped, and it did not come back after the first round",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); quickSection("watch"); await wait(500);
        select("morphe_hide_player_related_videos", "list"); await wait(1500); // scrolls the watch page down
        select("morphe_video_action_bar_layout", "list");
        const bad = [], seen = []; let shown = 0;
        for (let i = 0; i < 70; i++) {
          await wait(50);
          const f = document.querySelector("#stage .finger.show svg"), row = document.querySelector("#stage .abrow"); if (!f || !row) continue;
          const fr = f.getBoundingClientRect(), rr = row.getBoundingClientRect(), tip = fr.top + fr.height * .3125; shown++;
          seen.push(Math.round(tip - rr.top));
          if (tip < rr.top - 12 || tip > rr.bottom + 12) bad.push(Math.round(tip - rr.top));
        }
        return { bad, shown, seen: seen.slice(0, 40) };
      });
      ok(r.shown > 5, `the finger hardly shows (${r.shown} samples)`);
      ok(!r.bad.length, `the finger is off the action bar row by ${r.bad.slice(0, 5).join(", ")} px; ${r.seen.join(" ")}`);
      await ctx.close();
    },
  },
  {
    name: "feed-like-badge-stacked-fits",
    report: "Nov 25 (14:58): Feed thumbnail like position, the right side black pill: its bottom border is too large (the like bar had no width, and the badge covered the duration)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        setPicker(false); setPref("morphe_ryd_enabled", true);
        for (const v of ["MIDDLE_RIGHT", "TOP_LEFT"]) {
          setPref("morphe_ryd_feed_counts_position", v); goToSetting("morphe_ryd_feed_counts_position"); await wait(1800);
          const b = [...document.querySelectorAll("#canvas .fb7")].pop(); if (!b) { out[v] = "no badge"; continue; }
          const bar = b.querySelector("i"), br = b.getBoundingClientRect(), th = b.parentElement;
          const others = [...th.querySelectorAll(":scope > span")].map(e => e.getBoundingClientRect());
          const hit = others.some(o => Math.min(o.right, br.right) - Math.max(o.left, br.left) > 1 && Math.min(o.bottom, br.bottom) - Math.max(o.top, br.top) > 1);
          out[v] = { bar: bar ? Math.round(bar.getBoundingClientRect().width / br.width * 100) : -1, hit, dbg: JSON.stringify([br, ...others].map(o => [o.left, o.top, o.right, o.bottom].map(Math.round))) };
        }
        return out;
      });
      for (const [v, x] of Object.entries(r)) {
        ok(typeof x === "object", `${v}: ${x}`);
        ok(x.bar > 60, `${v}: the like bar is ${x.bar}% of the badge's width`);
        ok(!x.hit, `${v}: the badge covers another thumbnail badge ${x.dbg}`);
      }
      await ctx.close();
    },
  },
  {
    name: "long-title-slide-shows-the-end",
    report: "Nov 25 (14:58): Course progress, the scrolling animation for a title that is too long is broken universally (it stopped with the last letters still under the fade)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_hide_course_progress_section";
        packCols = () => {}; // (equal columns, so Course progress is still too long: packCols, Nov 30, gives it room)
        setPicker(false); quickSection(sectionOf(k)); await wait(700);
        const row = document.querySelector(`#list .kin.duo2 > [data-row="${k}"]`); if (!row) return "no pair cell";
        row.scrollIntoView({ block: "center" }); await wait(300);
        const t0 = row.querySelector(".ttl"), over = t0.scrollWidth - t0.clientWidth;
        row.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true }));
        let min = 0, ran = false;
        for (let i = 0; i < 70; i++) { await wait(40); const t = document.querySelector(`#list .kin.duo2 > [data-row="${k}"] .ttl`); if (!t) continue; if (t.classList.contains("mq")) ran = true; min = Math.min(min, parseFloat(getComputedStyle(t).textIndent) || 0); (window.tr7 ||= []).push(Math.round(parseFloat(getComputedStyle(t).textIndent)) + (t.classList.contains("mq") ? "m" : "") + t.getAnimations().length); }
        return { over, min, ran, tr: (window.tr7 || []).join(" ") };
      });
      ok(typeof r === "object", String(r));
      ok(r.over > 1, `the title fits (${r.over}px over), nothing to slide`);
      ok(r.ran, "the press didn't start the slide");
      ok(-r.min >= r.over + 10, `the slide went ${-r.min}px for ${r.over}px of overflow, so the end stayed under the 10px fade ${r.tr}`);
      await ctx.close();
    },
  },
  {
    name: "info-cards-section-holds-its-parts",
    report: "Nov 25 (14:58): are the sub settings under Info cards section correct? (Morphe's sub-settings sit inside YouTube's infocards section, but the preview drew them outside it, so hiding the section left them all showing)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_info_cards_section";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900)); }, k);
      await p.click(`#list [data-sw="${k}"]`); await sleep(1500);
      const left = await p.evaluate(() => ["featured_videos_section", "featured_playlists_section", "featured_channels_section", "featured_links_section", "channel_links_section", "subscribe_button"]
        .filter(x => [...document.querySelectorAll(`[data-k="morphe_hide_${x}"]`)].some(e => !e.closest("#list") && e.getBoundingClientRect().height > 1)));
      ok(!left.length, `Info cards section hidden, but these still show: ${left.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "wheel-turn-stays-light",
    report: "Nov 25 (14:58): in web view, the Quick actions top margin wheel is very laggy (every value redrew the covered preview and measured the comparison from scratch)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_quick_actions_top_margin";
        setPicker(false); goToSetting(k); await wait(1500);
        const src = document.querySelector(`#list [data-wheel="${k}"]`)?.parentElement.querySelector(".wsrc"); if (!src) return "no wheel";
        if (!$("canvas").classList.contains("show")) return "no comparison";
        const r0 = renderCount; let probes = 0;
        const mo = new MutationObserver(rs => rs.forEach(x => x.addedNodes.forEach(n => { if (n.classList && n.classList.contains("probe7")) probes++; })));
        mo.observe($("canvas"), { childList: true, subtree: true });
        for (let i = 1; i <= 10; i++) { src.value = String(i); src.dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => requestAnimationFrame(() => setTimeout(r, 0))); }
        mo.disconnect();
        return { renders: renderCount - r0, probes };
      });
      ok(typeof r === "object", String(r));
      ok(r.renders === 0, `the covered preview was redrawn ${r.renders} times for 10 values`);
      ok(r.probes <= 16, `the comparison was measured from scratch ${r.probes / 4} times for 10 values`);
      await ctx.close();
    },
  },
  {
    name: "theme-backgrounds-as-morphe",
    report: "Nov 25 (14:58): the look must react to Dark theme background, Custom dark background and Light theme background as the Morphe code expects; Light theme background did nothing",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const look = async (sel, prefs) => { for (const [k, v] of Object.entries(prefs)) setPref(k, v); commit(); goToSetting(sel); await wait(900); const e = document.querySelector("#stage .look7"); return e ? getComputedStyle(e).backgroundColor : "none"; };
        const ed = () => getComputedStyle($("phone")).getPropertyValue("--m-bg").trim();
        setPicker(false);
        out.light = await look("morphe_theme_color_light", { morphe_theme_color_light: "LIGHT_GREEN" });
        out.custom = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark: "CUSTOM", morphe_theme_color_dark_custom: "#80123456" });
        out.customEd = ed();
        out.bad = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark_custom: "not a colour" });
        out.named = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark_custom: "Navy" });
        out.dark = await look("morphe_theme_color_dark", { morphe_theme_color_dark: "DARK_RED" });
        for (const t of ["m3", "glass"]) { theme = t; applyTheme(); out["ed_" + t] = ed(); }
        return out;
      });
      ok(r.light === "rgb(204, 255, 204)", `Light theme background Light green: the App look preview shows ${r.light}`);
      ok(r.custom === "rgb(18, 52, 86)", `Custom dark background #80123456 (made opaque, as Morphe does): ${r.custom}`);
      ok(r.customEd === "#123456", `the editor's background with a custom dark theme: ${r.customEd}`);
      ok(r.bad === "rgb(15, 15, 15)", `a custom colour that isn't one falls back to #0F0F0F: ${r.bad}`);
      ok(r.named === "rgb(0, 0, 128)", `a colour name (Navy), as Android reads it: ${r.named}`);
      ok(r.dark === "rgb(41, 0, 0)", `Dark theme background Dark red: ${r.dark}`);
      // (Dec 1: every design follows the theme again, Morphe included: Max picked "All designs follow YouTube")
      ok(r.ed_glass === "#290000", `the Glass design follows the dark theme: ${r.ed_glass}`);
      ok(r.ed_m3 === "#290000", `the Morphe design follows the dark theme: ${r.ed_m3}`);
      await ctx.close();
    },
  },
  {
    name: "startup-animation-plays",
    report: "Nov 25 (14:58): Startup animation doesn't do anything: fix and animate it, based on the Morphe code",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_splash_screen_style", out = { def: defaults[k] };
        setPicker(false);
        for (const v of ["FPS_60_ONE_SECOND", "MORPHE_MONOCHROME", "DISABLED"]) {
          setPref(k, v); commit(); goToSetting(k); await wait(2600);
          const sides = [...document.querySelectorAll("#canvas .dl7")];
          out[v] = sides.map(c => { const s = c.querySelector(".spl7"); return !s ? "none" : s.querySelector(".ytl7") ? "yt" : s.querySelector("span > .mark7") ? "icon" : s.querySelector(".mark7") ? (s.querySelector(".pl7").getAttribute("fill") === "#1e5aa8" ? "morphe" : "morphe-mono") : s.innerHTML.trim() ? "icon" : "empty"; }).join("|");
        }
        return out;
      });
      ok(r.def === "MORPHE_COLOR", `Morphe's own default here is Morphe Color, the editor starts on ${r.def}`);
      ok(r.FPS_60_ONE_SECOND === "morphe|yt", `Color: ${r.FPS_60_ONE_SECOND}`);
      ok(r.MORPHE_MONOCHROME === "morphe|morphe-mono", `Morphe Monochrome: ${r.MORPHE_MONOCHROME}`);
      ok(r.DISABLED === "morphe|icon", `Disabled: ${r.DISABLED}`);
      await ctx.close();
    },
  },
  {
    name: "font-picker-takes-fonts",
    report: "Nov 25 (16:32): Custom font file says Choose image and only lets you pick images",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_custom_font_file";
        setPicker(false); setPref("morphe_custom_font_type", "CUSTOM"); commit(); goToSetting(k); await wait(900);
        const l = document.querySelector(`#list label.filepick:has([data-file="${k}"])`), inp = l && l.querySelector("input");
        const t = document.querySelector(`#list label.filepick:has([data-file="morphe_custom_seekbar_thumb_file"]) input`);
        return l ? { text: l.textContent.trim(), accept: inp.accept, thumb: t ? t.accept : "image/*" } : "no picker";
      });
      ok(typeof r === "object", String(r));
      ok(/font/i.test(r.text) && !/image/i.test(r.text), `the font picker reads "${r.text}"`);
      ok(/\.ttf/.test(r.accept) && /\.otf/.test(r.accept) && !/image/.test(r.accept), `the font picker takes "${r.accept}"`);
      ok(r.thumb === "image/*", `the seekbar thumb picker takes "${r.thumb}"`);
      const f = p.locator('#list input[data-file="morphe_custom_font_file"]');
      await f.setInputFiles({ name: "photo.png", mimeType: "image/png", buffer: Buffer.from([137, 80, 78, 71]) }); await sleep(300);
      const v1 = await p.evaluate(() => state.morphe_custom_font_file);
      ok(!v1, `a picture was taken as the font (${v1})`);
      await f.setInputFiles({ name: "Inter.ttf", mimeType: "font/ttf", buffer: Buffer.from([0, 1, 0, 0]) }); await sleep(300);
      ok(await p.evaluate(() => state.morphe_custom_font_file) === "Inter.ttf", "a .ttf font was not taken");
      await ctx.close();
    },
  },
  {
    name: "back-twice-leaves-once",
    report: "Dec 1 (tools/fuzz, phase 7): Back twice in quick succession on the menu started a second shrink of the editor over the first and told the app to close twice",
    async run() {
      const { f, ctx, errors } = await open("appview.html", { touch: true });
      const r = await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        let closes = 0; const close = MorpheApp.close; MorpheApp.close = () => { closes++; };
        const before = document.documentElement.classList.contains("menupage");
        window.morpheBack(); await wait(40); window.morpheBack(); await wait(20);
        const running = document.getElementById("app").getAnimations().filter(a => a.playState === "running" && a.effect.getKeyframes().some(k => k.transform)).length; // (a leave is one move and its fade, Dec 5)
        await wait(400); MorpheApp.close = close;
        return { before, running, closes };
      });
      ok(r.before, "setup: the App view did not start on the menu page");
      ok(r.running <= 1, `the editor shrinks ${r.running} times at once`);
      ok(r.closes === 1, `the app was told to close ${r.closes} times`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "tap-during-spring-back",
    report: "Dec 1 (phase 8, found while writing the navigation's table, app/nav.js): a Back swipe on a screen was cancelled and the Back arrow tapped while the screen sprang back: the menu was believed to be the page but the spring's end closed it, so the screen showed under the menu page's top bar",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const box = await (await f.frameElement()).boundingBox();
      const at = async sel => { const xy = await f.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, sel); return [box.x + xy[0], box.y + xy[1]]; };
      await p.touchscreen.tap(...await at("#picker .pick")); await sleep(900);
      const opened = await f.evaluate(() => !document.documentElement.classList.contains("menupage"));
      // a Back swipe a fifth of the way, cancelled, then the arrow while the screen springs back
      await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        window.morpheBackStart(0, 2);
        for (let i = 1; i <= 6; i++) { await wait(16); window.morpheBackProgress(i / 30, 2 + i * 14); }
        window.morpheBackCancel(); await wait(40);
      });
      await p.touchscreen.tap(...await at("#btnBack")); await sleep(1200);
      const r = await f.evaluate(() => {
        const c = document.documentElement.classList, pk = document.getElementById("picker");
        const mid = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
        return { menupage: c.contains("menupage"), open: pk.classList.contains("open"), drawn: !!(mid && pk.contains(mid)), peek: c.contains("peekback") };
      });
      ok(opened, "setup: the card's screen did not open");
      ok(!r.peek, "the Back swipe's look is still on the page");
      ok(r.menupage === r.open && r.menupage === r.drawn, `the page believes the ${r.menupage ? "menu" : "screen"} is shown, but the menu is ${r.open ? "open" : "closed"} and the centre shows ${r.drawn ? "the menu" : "the screen"}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "second-finger-during-back-swipe",
    report: "Dec 1 (phase 8, found while writing the navigation's table, app/nav.js): while a Back swipe held a screen, a tap on the Back arrow (a second finger) made the menu the page under the finger: the screen vanished mid-swipe once the menu's growth ended",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const box = await (await f.frameElement()).boundingBox();
      const at = async sel => { const xy = await f.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, sel); return [box.x + xy[0], box.y + xy[1]]; };
      await p.touchscreen.tap(...await at("#picker .pick")); await sleep(900);
      const opened = await f.evaluate(() => !document.documentElement.classList.contains("menupage"));
      // the swipe holds the screen a quarter of the way while another finger taps the arrow
      await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        window.morpheBackStart(0, 2);
        for (let i = 1; i <= 6; i++) { await wait(16); window.morpheBackProgress(i / 24, 2 + i * 17); }
      });
      await p.touchscreen.tap(...await at("#btnBack")); await sleep(700);
      const held = await f.evaluate(() => getComputedStyle(document.querySelector(".editor")).visibility);
      await f.evaluate(() => window.morpheBack()); await sleep(1000);
      const r = await f.evaluate(() => {
        const c = document.documentElement.classList, pk = document.getElementById("picker");
        const mid = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
        return { menupage: c.contains("menupage"), drawn: !!(mid && pk.contains(mid)), peek: c.contains("peekback") };
      });
      ok(opened, "setup: the card's screen did not open");
      ok(held === "visible", `the screen under the held swipe is ${held}`);
      ok(r.menupage && r.drawn && !r.peek, `after the swipe went through: menu page ${r.menupage}, menu drawn ${r.drawn}, swipe look ${r.peek}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "a-track-run-ends-everything-it-started",
    report: "Dec 1 (phase 9): a story's or a demo's run is a lifetime: its timers, frames, listeners and cleanups all end when the track stops or starts again, so no late callback of the old run reaches the next one",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const fired = [], life = clock.life("regress");
        clock.after("regress", 30, () => fired.push("after"));
        clock.every("regress", 20, () => fired.push("every"));
        life.frame(() => fired.push("frame"));
        life.timeout(() => fired.push("timeout"), 30);
        const tgt = new EventTarget(); life.listen(tgt, "x", () => fired.push("listener"));
        let undone = 0; life.defer(() => { undone++; });
        clock.stop("regress");
        tgt.dispatchEvent(new Event("x"));
        await wait(120);
        const fresh = []; clock.after("regress", 10, () => fresh.push("new run")); await wait(60);
        // a motion slot: a new motion replaces the old one and starts where it is
        const el = document.createElement("div"); document.body.appendChild(el);
        const a = motion.play(el, "fade", [{ opacity: 0 }, { opacity: 1 }], 400); a.currentTime = 200;
        const b = motion.play(el, "fade", [{ opacity: 0 }, { opacity: 1 }], 400);
        const start = +b.effect.getKeyframes()[0].opacity, aState = a.playState, running = el.getAnimations().length;
        const done = await Promise.race([motion.done(el, "fade").then(x => x), wait(800).then(() => "timeout")]);
        el.remove();
        return { fired, undone, over: life.over, fresh, start, aState, running, done };
      });
      ok(!r.fired.length, `callbacks of a stopped run still ran: ${r.fired.join(", ")}`);
      ok(r.undone === 1 && r.over, "the stopped run's cleanups did not run once");
      ok(r.fresh.length === 1, "the track's next run did not run its timer");
      ok(r.aState === "idle" && r.running === 1, `the replaced motion still runs (${r.aState}, ${r.running} on the element)`);
      ok(Math.abs(r.start - .5) < .1, `the new motion starts at ${r.start}, not where the old one was (0.5)`);
      ok(r.done === true, `motion.done gave ${r.done}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "modern-js-swaps-match-the-old-code",
    report: "Dec 1 (phase 10): each ES2023-2025 helper that replaced hand-written code gives exactly what the old code gave, in the same order, on the whole catalogue",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => {
        const bad = [], same = (what, a, b) => { if (JSON.stringify(a) !== JSON.stringify(b)) bad.push(what); };
        // tabsOf (core.js): toSorted for [...base].sort, with each group's own order and with it reversed
        for (const g of GROUPS) {
          const keep = tabOrder[g.id];
          for (const o of [keep, g.tabs.map(([t]) => t).reverse(), g.tabs.map(([t]) => t).slice(1)]) {
            if (o) tabOrder[g.id] = o; else delete tabOrder[g.id];
            const base = g.tabs.filter(([t]) => SECTIONS.some(s => s.id === t)), pos = id => { const i = o ? o.indexOf(id) : -1; return i < 0 ? 1e3 + base.findIndex(([t]) => t === id) : i; };
            same("tabsOf " + g.id, tabsOf(g), o ? [...base].sort((a, b) => pos(a[0]) - pos(b[0])) : base);
          }
          if (keep) tabOrder[g.id] = keep; else delete tabOrder[g.id];
        }
        // the unplaced settings' groups (list.js): Object.groupBy for the hand-written loop, on every setting
        const keys = Object.keys(PREF), name = k => (PREF[k].screenTitle || "Unplaced") + (PREF[k].subScreenTitle ? " › " + PREF[k].subScreenTitle : "");
        const old = {}; for (const k of keys) (old[name(k)] = old[name(k)] || []).push(k);
        const now = Object.groupBy(keys, name);
        same("groupBy keys", Object.keys(now), Object.keys(old)); same("groupBy groups", Object.values(now), Object.values(old));
        // the installed version's layout (app-pre.js): toSorted for slice().sort
        const cmpV = (a, b) => { const x = String(a).split(".").map(Number), y = String(b).split(".").map(Number); for (let i = 0; i < Math.max(x.length, y.length); i++) { const d = (x[i] || 0) - (y[i] || 0); if (d) return d; } return 0; };
        const vs = (CAT && CAT.youtubeVersions) || [];
        same("toSorted versions", vs.toSorted((a, b) => cmpV(b.version, a.version)), vs.slice().sort((a, b) => cmpV(b.version, a.version)));
        // the glass lenses (layout.js): Set difference and an iterator's map, on the page's elements
        const els = [...document.querySelectorAll("*")].slice(0, 400), a = new Set(els.filter((e, i) => i % 3)), b = new Set(els.filter((e, i) => i % 5));
        const oldDiff = []; a.forEach(e => { if (!b.has(e)) oldDiff.push(e); });
        same("Set difference", [...a.difference(b)].map(e => els.indexOf(e)), oldDiff.map(e => els.indexOf(e)));
        same("iterator map", [...new Set(a.values().map(e => e.tagName))], [...new Set([...a].map(e => e.tagName))]);
        return { bad, groups: GROUPS.length, keys: keys.length, versions: vs.length };
      });
      ok(r.keys > 100 && r.groups > 1, `setup: ${r.keys} settings, ${r.groups} groups`);
      ok(!r.bad.length, `the new code differs from the old: ${r.bad.join(", ")}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "screen-bar-fades-in-once",
    report: "Dec 1 (tools/fuzz, phase 7): a card's screen opened and the menu was closed again right after (as a tab tap does): the top bar's parts faded in a second time, dropping back to nothing halfway",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const xy = await f.evaluate(() => { const c = document.querySelector("#picker .pick"); const r = c.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; });
      const box = await (await f.frameElement()).boundingBox();
      await p.touchscreen.tap(box.x + xy[0], box.y + xy[1]); await sleep(60);
      const r = await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const page = document.documentElement.classList.contains("menupage");
        const parts = [...document.querySelectorAll(".appbar .secpill, .appbar #btnReset, .appbar .seg")].filter(x => x.offsetWidth);
        const n0 = parts.map(x => x.getAnimations().length);
        setPicker(false); await wait(16);
        const n1 = parts.map(x => x.getAnimations().filter(a => a.playState === "running").length);
        return { page, n0, n1 };
      });
      ok(!r.page, "setup: the card's screen did not open");
      ok(r.n1.every(n => n <= 1), `the top bar's parts fade in more than once at a time (${r.n1.join(", ")})`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "ghost-leaves-with-one-fade",
    report: "Dec 1 (tools/fuzz, PC phase 7 check): a hidden part shown as a ghost for the selected row, and another row tapped right after: the ghost's fade-in kept running beside its fade-out, two motions of its opacity at once",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => setPicker(false)); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        // a part hidden on the first screen; one is hidden for the check when Morphe's defaults hide none
        // (2.5.0-dev.8 made Hide Autoplay button Off by default)
        if (!document.querySelector("#stage .c.off[data-k]")) { const c = [...document.querySelectorAll("#stage .c[data-k]")].find(e => A[e.dataset.k]?.kind === "vis" && PREF[e.dataset.k]?.type === "boolean" && e.offsetWidth); if (c) { setPref(c.dataset.k, true); renderAll(); await wait(900); } }
        const el = document.querySelector("#stage .c.off[data-k]"); if (!el) return null;
        const k = el.dataset.k, op = a => { try { return a.effect.getKeyframes().some(f => "opacity" in f); } catch (e) { return false; } };
        ghost(k); await wait(40);
        const on = el.classList.contains("ghost");
        unghost(k); await wait(20);
        return { k, on, n: el.getAnimations().filter(a => a.playState === "running" && !(a instanceof CSSTransition) && op(a)).length };
      });
      ok(r, "setup: no hidden part on the first screen");
      ok(r.on, `setup: ${r.k} did not become a ghost`);
      ok(r.n <= 1, `${r.k}: ${r.n} motions of its opacity run at once while the ghost leaves`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "text-swap-runs-once-at-a-time",
    report: "Dec 1 (tools/fuzz, PC phase 7 check): the section label changed twice in quick succession (a group opened, Back, another card): its first fade-in ran on under the second, two motions of the same text at once",
    async run() {
      const { p, ctx, errors } = await open();
      const n = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const el = $("secLabel"), was = el.textContent;
        el.textContent = was + " A"; textSwap(el, was); await wait(60);
        el.textContent = was + " B"; textSwap(el, was + " A"); await wait(16);
        return el.getAnimations().filter(a => a.playState === "running").length;
      });
      ok(n <= 1, `the section label runs ${n} fade-ins at once`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "switches-design-has-a-glass-look",
    report: "Dec 1 (Max, 0.1.23): the Switches settings design doesn't have a glass version (Morphe's switch, with its cross and tick icons, sat on the clear glass track); round 3: the glass effect was too weak to see",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass", design: "toggles" })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_mute_video_button"); }); await sleep(900);
        // one switch on and one off, then each thumb's look
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          const sws = () => [...document.querySelectorAll("#list .sw")];
          const off = sws().find(x => x.getAttribute("aria-checked") === "false");
          // round 3 (Max, Dec 1: "effect insufficient, you can't see any effect happening"): the thumb travels as a lens
          // that swells past the track and settles back
          let swell = 1, moved = 0; const x0 = off && parseFloat(getComputedStyle(off, "::after").left);
          const cur = () => document.querySelector(`#list .sw[data-sw="${off.dataset.sw}"]`) || off; // (the list may be drawn again)
          if (off) { off.click(); const t0 = performance.now(); while (performance.now() - t0 < 700) { const a = getComputedStyle(cur(), "::after"), m = a.transform && a.transform !== "none" ? new DOMMatrixReadOnly(a.transform) : null; if (m) { swell = Math.max(swell, Math.hypot(m.a, m.b)); moved = Math.max(moved, Math.abs(m.e)); } await new Promise(r => requestAnimationFrame(r)); } }
          window.__swGlide = { swell, moved, x0, x1: off && parseFloat(getComputedStyle(cur(), "::after").left) };
          await wait(300);
          return sws().map(x => { const a = getComputedStyle(x, "::after"); return { on: x.getAttribute("aria-checked"), img: a.backgroundImage, w: parseFloat(a.width), h: parseFloat(a.height), rim: a.boxShadow }; });
        });
        ok(r.length > 2, `${page}: setup: no switches drawn in the Switches design (${r.length})`);
        ok(r.some(x => x.on === "true") && r.some(x => x.on === "false"), `${page}: setup: no switch on and off`);
        const g = await p.evaluate(() => window.__swGlide);
        ok(g.swell > 1.3, `${page}: the glass thumb did not swell into a lens as it moved: ${JSON.stringify(g)}`);
        ok(g.moved > 8, `${page}: the glass thumb did not travel itself: ${JSON.stringify(g)}`);
        for (const x of r) {
          ok(!/svg/.test(x.img), `${page}: a glass switch (${x.on === "true" ? "on" : "off"}) still shows Morphe's icon`);
          ok(/gradient/.test(x.img) && x.w > x.h && /inset/.test(x.rim), `${page}: a switch (${x.on === "true" ? "on" : "off"}) has no glass thumb: ${JSON.stringify(x)}`);
        }
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "menu-design-toggles-move-only-the-one-tapped",
    report: "Dec 4 (Max): in main menu, when switching \"settings\" or \"ui\" design in glass mode, both pills jump around/react when only one is interacted with",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass", design: "clean", grouped: true })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(900);
        for (const [tap, other] of [["design", "ui"], ["ui", "design"]]) {
          const xy = await p.evaluate(tap => {
            const b = [...document.querySelectorAll(`#pickGrid .seg3[data-seg="${tap}"] button`)].find(x => x.getAttribute("aria-checked") !== "true" && !x.getAttribute("aria-disabled") && x.dataset.ui !== "glass");
            b.scrollIntoView({ block: "center" }); const r = b.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2];
          }, tap);
          await sleep(300);
          // watch the other toggle while the tapped one moves
          await p.evaluate(other => { window.__other = { glass: 0, glide: 0 }; const t0 = performance.now(); const tick = () => {
            const seg = document.querySelector(`#pickGrid .seg3[data-seg="${other}"]`);
            if (seg) { if ([...(window.liquidSessions || [])].some(s => s.box === seg)) window.__other.glass++; if (seg._glide || seg.querySelector(".glayer")) window.__other.glide++; }
            if (performance.now() - t0 < 1200) requestAnimationFrame(tick); }; requestAnimationFrame(tick); }, other);
          await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await sleep(60); await p.mouse.up(); await sleep(1300);
          await p.evaluate(() => { if ($("dlg").classList.contains("open")) closeDialog(); }); await sleep(500);
          const o = await p.evaluate(() => window.__other);
          ok(!o.glass && !o.glide, `${page}: tapping ${tap === "ui" ? "UI design" : "Settings design"} moved ${other === "ui" ? "UI design" : "Settings design"} too (${JSON.stringify(o)})`);
          if (tap === "ui") break; // (the editor left Glass)
        }
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "group-screens-toggle-taps-both-ways-on-one-line",
    report: "Dec 4 (Max): the \"group screens into tabs\" toggle is broken. I have to swipe to disable but not to enable. also, reduce the text size of this sentence dynamically so it always takes 1 line instead of 2",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "m3"]) for (const [w, h] of [[412, 896], [360, 740]]) {
        const { p, ctx, errors } = await open(page, { touch: true, viewport: { width: w, height: h } });
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t, grouped: true })); localStorage.setItem(LS + "-tut-groups", "1"); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(900);
        const lines = await p.evaluate(() => { const t = document.querySelector("#pickGrid [data-group-toggle] .tt"), rg = document.createRange(); rg.selectNodeContents(t.firstChild); return rg.getClientRects().length; });
        ok(lines === 1, `${page} ${theme} ${w}px: Group screens into tabs takes ${lines} lines`);
        const seen = [];
        for (let i = 0; i < 4; i++) {
          const xy = await p.evaluate(i => { const t = document.querySelector("#pickGrid [data-group-toggle] .lt7"); t.scrollIntoView({ block: "center" }); const r = t.getBoundingClientRect(); return [r.x + r.width * [.5, .25, .75, .5][i], r.y + r.height / 2]; }, i);
          await sleep(300);
          const before = await p.evaluate(() => grouped);
          await p.touchscreen.tap(xy[0], xy[1]); await sleep(1100);
          seen.push(`${before}->${await p.evaluate(() => grouped)}`);
        }
        ok(seen.every(x => x.split("->")[0] !== x.split("->")[1]), `${page} ${theme} ${w}px: a tap did not switch Group screens into tabs every time: ${seen.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "menu-cards-follow-the-finger-when-held-and-keep-their-place",
    report: "Dec 4 (Max): press and hold on the card of the main menu (grouped or not) does not work properly/is broken. they snap unpredictably, don't follow finger correctly, stutter, etc. should be nice and smooth",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "m3"]) for (const grouped of [true, false]) {
        const { p, ctx, errors } = await open(page, { touch: true });
        await p.evaluate(([t, g]) => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t, grouped: g })); }, [theme, grouped]);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(1000);
        const cdp = await ctx.newCDPSession(p);
        const touch = (type, x, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y, id: 1 }] });
        const ids = () => p.evaluate(() => [...document.querySelectorAll("#pickGrid .pg.pvis .pick")].map(c => c.dataset.group || c.dataset.sec));
        const before = await ids(), tag = `${page} ${theme} ${grouped ? "groups" : "screens"}`;
        const [x0, y0, x1, y1] = await p.evaluate(() => { const cs = [...document.querySelectorAll("#pickGrid .pg.pvis .pick")]; const a = cs[0].getBoundingClientRect(), c = cs[3].getBoundingClientRect(); return [a.x + a.width / 2, a.y + a.height / 2, c.x + c.width / 2, c.y + c.height / 2]; });
        await touch("touchStart", x0, y0); await sleep(650);
        let worst = 0; const N = 24;
        for (let i = 1; i <= N; i++) {
          const x = x0 + (x1 - x0) * i / N, y = y0 + (y1 - y0) * i / N; await touch("touchMove", x, y); await sleep(34);
          const c = await p.evaluate(() => { const l = document.querySelector("#pickGrid .pick.lifted"); if (!l) return null; const r = l.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
          ok(c, `${tag}: the card let go of the finger at step ${i}`);
          worst = Math.max(worst, Math.hypot(c[0] - x, c[1] - y));
        }
        ok(worst < 3, `${tag}: the held card was up to ${worst.toFixed(1)} px off the finger`);
        // let go: it settles into its slot without a jump back
        await p.evaluate(() => { const c = document.querySelector("#pickGrid .pick.lifted"); window.__settle = []; const t0 = performance.now(); const f = () => { const r = c.getBoundingClientRect(); window.__settle.push(Math.hypot(r.x, r.y)); if (performance.now() - t0 < 600) requestAnimationFrame(f); }; requestAnimationFrame(f); });
        await touch("touchEnd"); await sleep(800);
        const st = await p.evaluate(() => window.__settle), D = st.map((v, i) => i ? Math.abs(v - st[i - 1]) : 0);
        ok(Math.max(...D) < 40, `${tag}: the card jumped as it settled (${Math.max(...D).toFixed(0)} px in one frame)`);
        const after = await ids();
        ok(after[0] !== before[0], `${tag}: the card did not move to its new place: ${after.join(",")}`);
        await p.reload(); await sleep(1500); await p.evaluate(() => setPicker(true)); await sleep(1000);
        const kept = await ids();
        ok(JSON.stringify(kept) === JSON.stringify(after), `${tag}: the new order was not kept: ${kept.join(",")} vs ${after.join(",")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "editor-text-cannot-be-selected",
    report: "Dec 4 (Max): main menu allows text to be selectable by long press, this then a) breaks selection of things and b) when text is selected and you open a card, the selection handles show through in front of the card. c) it doesn't clear until you leave the redesign menu. text selection is to be forbidden",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const grouped of [true, false]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(g => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass", grouped: g })); }, grouped);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(1000);
        // a double click selects a word wherever selecting is allowed (a long press does the same on a phone)
        const spots = await p.evaluate(() => [...document.querySelectorAll("#pickGrid .gc-t, #pickGrid .pt, #pickGrid .themerow .tt, #pickGrid .gc-tabs > span")].filter(e => e.offsetWidth).slice(0, 4).map(e => { const r = document.createRange(); r.selectNodeContents(e.firstChild || e); const q = r.getClientRects()[0] || e.getBoundingClientRect(); return [q.x + Math.min(12, q.width / 2), q.y + q.height / 2, e.textContent.trim().slice(0, 20)]; }));
        ok(spots.length, `${page}: setup: no menu text found`);
        for (const [x, y, t] of spots) {
          await p.evaluate(() => getSelection().removeAllRanges());
          await p.mouse.dblclick(x, y); await sleep(150);
          const sel = await p.evaluate(() => getSelection().toString());
          ok(!sel.trim(), `${page} ${grouped ? "groups" : "screens"}: "${t}" in the main menu could be selected ("${sel}")`);
          await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(700);
        }
        // the settings list and its cards: nothing selectable either (fields excepted)
        const free = await p.evaluate(async () => { setPicker(false); await new Promise(r => setTimeout(r, 900));
          return [...document.querySelectorAll("#phone *")].filter(e => e.offsetWidth && [...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim()) && !e.closest("input, textarea, #json") && getComputedStyle(e).userSelect !== "none").slice(0, 5).map(e => e.className || e.tagName); });
        ok(!free.length, `${page}: text that can still be selected: ${free.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "two-list-designs-morphe-is-the-switches-one",
    report: "Dec 4 (Max): list design \"morphe\" is to be scrapped/removed along with it's code. \"Switches\" is changed to \"Morphe\" in just name/title. Make sure the toggle in main menu does not change it's lenght, for symmetry",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "yt"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t, design: "classic", grouped: true })); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(900);
        const r = await p.evaluate(() => {
          const de = document.querySelector('#pickGrid .seg3[data-seg="design"]'), ui = document.querySelector('#pickGrid .seg3[data-seg="ui"]');
          const bs = [...de.querySelectorAll("button")];
          // the length the toggle had with its three choices, laid out the same way
          const ghost = de.cloneNode(true); ghost.style.cssText = "position:absolute;visibility:hidden;width:auto"; ghost.innerHTML = ["Morphe", "Switches", "Clean"].map(t => `<button>${t}</button>`).join(""); de.after(ghost); const three = ghost.offsetWidth; ghost.remove();
          return { design, names: bs.map(b => b.textContent.trim()), ids: bs.map(b => b.dataset.design), w: de.offsetWidth, uiw: ui.offsetWidth, three, halves: bs.map(b => b.offsetWidth), chips: document.querySelectorAll("#list .state").length };
        });
        ok(r.design === "toggles", `${page} ${theme}: a saved press-and-hold design did not open as the switch design (${r.design})`);
        ok(JSON.stringify(r.names) === '["Morphe","Clean"]' && JSON.stringify(r.ids) === '["toggles","clean"]', `${page} ${theme}: Settings design offers ${r.names} (${r.ids})`);
        ok(Math.abs(r.w - r.uiw) <= 1 && Math.abs(r.w - r.three) <= 1, `${page} ${theme}: Settings design is ${r.w} px long, UI design ${r.uiw}, with three choices it was ${r.three}`);
        ok(Math.abs(r.halves[0] - r.halves[1]) <= 1, `${page} ${theme}: the two choices aren't even halves (${r.halves})`);
        ok(!r.chips, `${page} ${theme}: ${r.chips} Shown / Hidden chips are still drawn`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "glass-unlock-is-glass-not-grey",
    report: "Dec 1 (Max, 0.1.23): in Glass, the unlocking animation should have the glass effect instead of grey (Submitter name under Add report entry to video menu)",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass", design: "clean" })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_aislist_submit_username"); }); await sleep(900);
        const r = await p.evaluate(() => {
          const lk = document.querySelector('[data-row="morphe_aislist_submit_username"] .lk7');
          if (!lk) return null;
          const s = getComputedStyle(lk.classList.contains("go") ? lk.querySelector(".lkh") : lk);
          return { img: s.backgroundImage, rim: s.boxShadow, bg: s.backgroundColor };
        });
        ok(r, `${page}: setup: Submitter name has no lock while its parent is off`);
        ok(/gradient/.test(r.img) && /inset/.test(r.rim), `${page}: the glass lock is still a flat grey cover: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "card-side-gaps-and-sub-setting-indent-halved",
    report: "Dec 1 (Max, 0.1.23): for all list settings, reduce the left and right settings pill borders by half; sub-settings' shift to the right from the parent setting reduced by half",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t, design: "clean" })); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_aislist_submit_username"); }); await sleep(900);
        const r = await p.evaluate(() => {
          const g = document.querySelector("#list .group"), kid = document.querySelector('.kids [data-row="morphe_aislist_submit_username"]') || document.querySelector(".kids .row");
          const lr = document.getElementById("list").getBoundingClientRect(), gr = g.getBoundingClientRect();
          return { left: gr.left - lr.left, right: lr.right - gr.right, pad: kid ? parseFloat(getComputedStyle(kid).paddingLeft) : null };
        });
        ok(r.left <= 7 && r.right <= 7, `${theme}: cards still sit ${r.left}/${r.right}px from the list's sides (want about half of 10-12)`);
        ok(r.pad !== null && r.pad <= 26, `${theme}: a sub-setting is still indented ${r.pad}px (was 34, want half the shift)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "a-setting-spawns-under-the-setting-that-unlocks-it",
    report: "Dec 1 (Max, 0.1.23): DeepL API key should spawn under Translation provider, the setting it depends on (it sat under Translate live chat)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_live_chat_translate_provider"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPref("morphe_live_chat_translate", true); setPref("morphe_live_chat_translate_provider", "DEEPL"); renderList(); await wait(700);
        const rows = [...document.querySelectorAll("#list [data-row]")].map(x => x.dataset.row);
        return { up: DIRECT_PARENT.morphe_live_chat_translate_deepl_api_key, after: rows[rows.indexOf("morphe_live_chat_translate_deepl_api_key") - 1] };
      });
      ok(r.up === "morphe_live_chat_translate_provider", `DeepL API key hangs under ${r.up}, not Translation provider`);
      ok(r.after === "morphe_live_chat_translate_provider", `DeepL API key is drawn after ${r.after}, not right under Translation provider`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-shows-the-designs-own-titles",
    report: "Dec 1 (Max, 0.1.23): searching \"compact banners\" showed \"Hide compact banners\"; the Clean design should show its own titles and descriptions, Morphe's titles only in the Switches and Morphe designs",
    async run() {
      for (const [design, want] of [["clean", "Compact banners"], ["toggles", "Hide compact banners"], ["classic", "Hide compact banners"]]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(d => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass", design: d })); }, design);
        await p.reload(); await sleep(1500);
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setSearch(true); await wait(200); const q = document.getElementById("q"); q.value = "compact banners"; q.dispatchEvent(new Event("input")); await wait(300);
          const hit = document.querySelector('#list [data-res="morphe_hide_compact_banner"]');
          return hit ? { t: hit.querySelector(".ttl").textContent.trim(), s: hit.querySelector(".sum")?.textContent || "", row: summaryFor("morphe_hide_compact_banner") } : null;
        });
        ok(r, `${design}: setup: no result for Compact banners`);
        ok(r.t === want, `${design}: the result reads "${r.t}", not "${want}"`);
        ok(r.s === r.row, `${design}: the result's description differs from its row's: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dropdown-popup-grows-from-its-pill",
    report: "Dec 1 (Max, 0.1.23): the Post translation language popup spawns from the bottom of the screen instead of from the dropdown pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_post_translate_language", sel = `#list [data-row="${k}"] [data-selbtn]`;
      await p.evaluate(k => { setPicker(false); setPref("morphe_post_translate", true); goToSetting(k); }, k); await sleep(1200);
      // the pill low on the screen, where the popup's first frame showed most
      await p.evaluate(s => { const b = document.querySelector(s); b.scrollIntoView({ block: "center" }); const sc = document.getElementById("scroller"); sc.scrollTop -= 780 - b.getBoundingClientRect().top; }, sel); await sleep(500);
      const bb = await p.locator(sel).boundingBox();
      await p.touchscreen.tap(bb.x + bb.width / 2, bb.y + bb.height / 2);
      const r = await p.evaluate(() => {
        const box = document.getElementById("dlgBox"), a = box.getAnimations()[0]; if (!a) return null;
        a.pause(); a.currentTime = 0; const q = box.getBoundingClientRect(); return { cy: q.top + q.height / 2, h: q.height };
      });
      ok(r, "setup: the popup has no opening motion");
      const pc = bb.y + bb.height / 2;
      ok(Math.abs(r.cy - pc) < 20, `the popup starts ${Math.round(r.cy - pc)}px from the pill's middle`);
      ok(r.h <= bb.height * 3.5, `the popup starts ${Math.round(r.h)}px tall around a ${Math.round(bb.height)}px pill (reads as rising from the bottom)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "keyword-filter-works-and-is-animated",
    report: "Dec 1 (Max, 0.1.23): the Keyword filter section in Home has no animations; Comments by keywords and its setting appear broken (Keywords to hide hung under Comments by keywords alone); Match whole words showed its description's HTML and had no toggle",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_hide_keyword_content_home"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const K = "morphe_hide_keyword_content_", ks = ["home", "subscriptions", "search", "comments", "phrases", "about_whole_words"].map(x => K + x);
        const stories = ks.filter(k => !SCN[k]);
        // (the App view unlocks when Morphe answers, after the switch's glide, as on the phone)
        setPref(K + "home", true); setPref(K + "comments", false); renderList(); await wait(1000);
        const kw = document.querySelector(`[data-row="${K}phrases"]`);
        const ww = () => document.querySelector(`[data-row="${K}about_whole_words"]`);
        const sum = ww().querySelector(".sum").innerHTML;
        setPref(K + "phrases", "cats\nai"); renderList(); await wait(300);
        ww().querySelector("[data-sw]").click(); await wait(500);
        const quoted = V(K + "phrases"), on = ww().querySelector("[data-sw]").getAttribute("aria-checked");
        return { stories, nested: DIRECT_PARENT[K + "phrases"] || null, kwLocked: kw ? kw.classList.contains("dis") : "missing", sum, quoted, on };
      });
      ok(!r.stories.length, `no story for ${r.stories.join(", ")}`);
      ok(!r.nested, `Keywords to hide still hangs under ${r.nested}`);
      ok(r.kwLocked === false, `Keywords to hide stays locked with Home videos by keywords on (${r.kwLocked})`);
      ok(!/&lt;|<br/.test(r.sum) && /<b>/.test(r.sum), `Match whole words' description is drawn wrong: ${r.sum.slice(0, 120)}`);
      ok(r.quoted === '"cats"\n"ai"' && r.on === "true", `Match whole words' toggle did not put the keywords in quotes: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "flying-comment-and-chat-stories-as-asked-dec1",
    report: "Dec 1 (Max, 0.1.23): Translation style had no animation, it only flashed the preview; Comments that would overlap was animated wrong (dropped comments flew as ghosts); Max comment length and the three portrait sliders restarted at every step instead of changing live; Max refresh rate stuttered the preview though nothing can be shown",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_niconico_comments", true); setPref("morphe_live_chat_translate", true); goToSetting("morphe_niconico_comments_hide_crowded"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        out.style = !!SCN.morphe_live_chat_translate_style;
        // overlap: On draws only one comment a lane, Off draws more comments than lanes
        let k = "morphe_niconico_comments_hide_crowded"; select(k); playScenario(k); await wait(1300);
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => ({ on: c.querySelector("span").textContent, n: c.querySelectorAll(".nc7").length, faint: [...c.querySelectorAll(".nc7")].filter(e => /opacity/.test(e.style.cssText)).length }));
        out.crowd = sides;
        // a slider step: the comments keep flying from where they are
        for (k of ["morphe_niconico_comments_max_length", "morphe_niconico_comments_portrait_font_size", "morphe_niconico_comments_portrait_travel_duration", "morphe_niconico_comments_portrait_display_area"]) {
          select(k); playScenario(k); await wait(1100);
          const t = () => [...document.querySelectorAll("#canvas .nc7")].map(e => e.getAnimations()[0]?.currentTime || 0);
          const a = Math.max(...t()); const was = V(k); setPref(k, was + (k.includes("area") ? -20 : 2)); liveScenario(k, was); await wait(60);
          out[k] = { before: Math.round(a), after: Math.round(Math.max(...t())) };
        }
        // Max refresh rate: its wheel steps redraw no preview
        k = "morphe_niconico_comments_max_refresh_rate"; stopScenario(); select(k); await wait(300);
        const st = document.getElementById("stage"); let muts = 0; const mo = new MutationObserver(m => { muts += m.length; }); mo.observe(st, { childList: true, subtree: true });
        const src = document.querySelector(`[data-row="${k}"] .wsrc`) || document.querySelector(`[data-set="${k}"]`);
        if (src) { src.dataset.before = JSON.stringify(V(k)); src.value = 60; src.dispatchEvent(new Event("input", { bubbles: true })); src.value = 90; src.dispatchEvent(new Event("input", { bubbles: true })); }
        await wait(200); mo.disconnect(); out.refresh = { src: !!src, muts };
        return out;
      });
      ok(r.style, "Translation style has no story");
      const on = r.crowd.find(s => s.on === "Hide"), off = r.crowd.find(s => s.on === "Show");
      ok(on && off, `setup: overlap sides ${JSON.stringify(r.crowd)}`);
      ok(off.n > on.n && on.faint === 0, `Comments that would overlap: dropped comments still drawn or none overlap: ${JSON.stringify(r.crowd)}`);
      for (const k of Object.keys(r).filter(x => x.startsWith("morphe_"))) ok(r[k].after >= r[k].before, `${k}: the comments started over at a slider step (${r[k].before} -> ${r[k].after} ms into their flight)`);
      ok(r.refresh.src && r.refresh.muts === 0, `Max refresh rate's wheel redrew the preview (${JSON.stringify(r.refresh)})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "live-avatar-story-presses-the-avatar",
    report: "Dec 1 (Max, 0.1.23): Open channel from live avatar: the animation is not pressing the avatar",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_open_channel_of_live_avatar"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_open_channel_of_live_avatar";
        select(k); playScenario(k); await wait(560);
        return [...document.querySelectorAll("#canvas .dl7")].map(c => {
          const f = c.querySelector(".finger, #scFinger"), av = c.querySelector(".th7")?.nextElementSibling?.firstElementChild;
          if (!f || !av) return null; const a = f.getBoundingClientRect(), b = av.getBoundingClientRect();
          return { dx: Math.round(a.left + a.width / 2 - (b.left + b.width / 2)), dy: Math.round(a.top + a.height / 2 - (b.top + b.height / 2)), w: b.width };
        });
      });
      ok(r.length === 2 && r.every(Boolean), `setup: no finger or avatar in the story: ${JSON.stringify(r)}`);
      for (const s of r) ok(Math.abs(s.dx) <= s.w && Math.abs(s.dy) <= s.w, `the finger presses ${s.dx}, ${s.dy} px off the avatar's middle`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "feed-playback-and-queue-swap-stories",
    report: "Dec 1 (Max, 0.1.23): Playback in feeds sat in \"Tapping a video\" though tapping opens the video, and its animation was confusing; Swap thumbnail queue actions had no animation",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_native_queue_thumbnail_button", true); goToSetting("morphe_playback_in_feeds"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const head = [...document.querySelectorAll("#list .subhead")].find(h => { let n = h.nextElementSibling; while (n && !n.classList.contains("subhead")) { if (n.querySelector?.('[data-row="morphe_playback_in_feeds"]') || n.dataset?.row === "morphe_playback_in_feeds") return true; n = n.nextElementSibling; } return false; });
        let k = "morphe_playback_in_feeds"; setPref(k, 1); select(k); playScenario(k, 2); await wait(1600);
        const moved = [...document.querySelectorAll("#canvas .fd7")].map(e => e.style.transform);
        k = "morphe_native_queue_thumbnail_swap_actions"; select(k); playScenario(k); await wait(1000);
        // (round 5, Max: "check morphe code": Morphe's snackbar says "Added to queue" for both actions, so the queue under
        // the feed shows what each one did)
        const q = () => [...document.querySelectorAll("#canvas .dl7")].map(c => [...c.querySelectorAll(".ql7 .qr7")].map(e => e.textContent.replace("▶", "").trim().split(" ")[0]).join(","));
        const toasts = q();
        // (round 4, Max: "the animation is incomplete as it has 2 actions": the hold follows the tap)
        await wait(3200 * scStretch - 1000);
        const held = q();
        return { group: head?.textContent || null, moved, toasts, held };
      });
      ok(r.group && !/Tapping/.test(r.group), `Playback in feeds is under "${r.group}"`);
      ok(r.moved.length === 2 && r.moved.every(t => /translateY\(-/.test(t)), `Playback in feeds: the feed is not scrolled in its story: ${JSON.stringify(r.moved)}`);
      ok(r.toasts.length === 2 && r.toasts[0] && r.toasts[1] && r.toasts[0] !== r.toasts[1], `Swap thumbnail queue actions: a tap does the same on both sides: ${JSON.stringify(r.toasts)}`);
      ok(r.held.length === 2 && r.held.every((t, i) => t && t !== r.toasts[i]) && r.held[0] !== r.held[1], `Swap thumbnail queue actions: the hold is not shown after the tap: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "home-screen-previews-share-one-home-screen",
    report: "Dec 1 (Max, 0.1.23): Background play showed \"Home screen\" on a plain box; the home screen of Autoplay in background is to be used in every home screen preview",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_shorts_disable_background_playback"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        for (const k of ["morphe_shorts_autoplay_background", "morphe_shorts_disable_background_playback", "morphe_splash_screen_style"]) {
          select(k); playScenario(k); await wait(1500);
          const devs = [...document.querySelectorAll("#canvas .dev")];
          out[k] = devs.map(d => ({ widget: /Mon, Nov 30/.test(d.textContent), plain: /Home screen/.test(d.textContent) }));
        }
        return out;
      });
      for (const [k, devs] of Object.entries(r)) {
        ok(devs.length > 0, `${k}: setup: no phone drawn`);
        for (const d of devs) ok(d.widget && !d.plain, `${k}: a phone without the shared home screen: ${JSON.stringify(d)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "channel-whitelist-takes-a-link-and-fullscreen-ad-outline",
    report: "Dec 1 (Max, 0.1.23): Channel ad whitelist (Ads) had no way to add to the whitelist; Fullscreen ads' red outline needed improving (it ran round the text in the ad's middle)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_ads_channel_whitelist"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_ads_channel_whitelist";
        const field = !!document.querySelector(`[data-row="${k}"] input.lin`);
        const e1 = listAdd(k, "https://www.youtube.com/channel/UCabcdefghijklmnopqrstuv?si=x"); await wait(400);
        const e2 = listAdd(k, "hello"); await wait(200);
        const v = V(k);
        const f = "morphe_hide_fullscreen_ads"; select(f); playScenario(f); await wait(450);
        const marked = [...document.querySelectorAll("#canvas .mark7")].map(e => { const d = e.closest(".dev").getBoundingClientRect(), r = e.getBoundingClientRect(), own = getComputedStyle(e).outlineStyle; return { cover: r.width / d.width, own }; });
        return { field, e1, e2, v, marked };
      });
      ok(r.field, "Channel ad whitelist has no field to add a channel");
      ok(r.e1 === null && r.v === '[{"id":"UCabcdefghijklmnopqrstuv","name":""}]', `a pasted channel link was not added as Morphe stores it: ${JSON.stringify(r)}`);
      ok(typeof r.e2 === "string", "a text without a channel ID was added");
      ok(r.marked.length > 0 && r.marked.every(m => m.cover > .85 && m.own === "dashed"), `Fullscreen ads: the red outline is not round the whole ad: ${JSON.stringify(r.marked)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-bar-keeps-search-on-screen-with-large-text",
    report: "Dec 1 (Max, phone): on the main menu the search button was pushed off the screen to the right (Reset order and Disable redesign too wide with the phone's text); Disable redesign is now just Disable",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx, errors } = await open(page, { viewport: { width: 360, height: 780 } });
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setPicker(true); await wait(800);
          document.documentElement.style.setProperty("--tx", "1.5"); await wait(300); // the phone's larger text
          const s = document.getElementById("btnSearch").getBoundingClientRect(), bar = document.querySelector(".appbar").getBoundingClientRect();
          return { right: Math.round(s.right), w: Math.round(s.width), edge: Math.round(Math.min(innerWidth, bar.right)), off: document.querySelector("#barOff .ofl")?.textContent };
        });
        ok(r.off === "Disable", `${page}: the menu bar's button reads "${r.off}"`);
        ok(r.right <= r.edge && r.w >= 36, `${page}: search is pushed off the bar with large text (right ${r.right} of ${r.edge}, ${r.w}px wide)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "top-bar-parts-take-turns-on-back",
    report: "Dec 1 (Max, 0.1.23): top bar animation is broken when leaving a card back to main menu (the emulator, recorded: Disable redesign faded in over the half-faded screen pill, Reset order over Original / Morphe, three labels stacked for 5 frames)",
    async run() {
      for (const mode of ["swipe", "key", "arrow"]) {
        const { p, ctx, errors } = await open("app/index.html", { touch: true });
        const gid = await p.evaluate(() => groupOf("player").id);
        await p.locator(`#pickGrid [data-group="${gid}"]`).tap(); await sleep(1200);
        const r = await p.evaluate(async mode => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          const op = s => { const e = document.querySelector(s); return e && e.offsetWidth && getComputedStyle(e).display !== "none" ? +getComputedStyle(e).opacity : 0; };
          const olds = [".appbar .secpill", "#btnReset", ".appbar .seg"], fresh = ["#barOrd", "#barOff"];
          const both = []; let frames = 0, run = true;
          const loop = () => { if (!run) return; frames++; const o = Math.max(...olds.map(op)), n = Math.max(...fresh.map(op)); if (o > .04 && n > .04) both.push(`${o.toFixed(2)}/${n.toFixed(2)}`); requestAnimationFrame(loop); }; loop();
          if (mode === "swipe") { morpheBackStart(0, 4); for (let x = 20; x < 260; x += 30) { morpheBackProgress(0, x); await wait(16); } morpheBack(); }
          else if (mode === "key") { morpheBackStart(2, 0); await wait(30); morpheBack(); }
          else document.querySelector("#btnBack").click();
          await wait(900); run = false;
          return { both, frames, menu: document.documentElement.classList.contains("menupage") };
        }, mode);
        ok(r.menu, `${mode}: setup: Back did not end on the menu`);
        ok(r.frames > 20, `${mode}: setup: only ${r.frames} frames sampled`);
        ok(!r.both.length, `${mode}: the screen's top bar parts and the menu's were drawn together in ${r.both.length} frames (old/new opacity: ${r.both.slice(0, 4).join(", ")})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "card-open-does-no-glass-or-menu-work-while-it-grows",
    report: "Dec 3 (Max): card opens still hitch, most of all in and out of App on its Snackbar tab, more after other cards were opened in between (headless, CPU / 4: the glass was dealt in the middle of the growth, 20 to 60 ms, and the unseen menu was drawn whole again after every open, 55 to 70 ms plus 26 ms fitting it, often as Back began)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player", "g_app", "g_watch", "g_app"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), real = liquidSync, grid = $("pickGrid"); window.__w = { mid: 0, menu: 0 };
          window.liquidSync = (...a) => { const gr = ed._grow; if (gr && gr.playState === "running") window.__w.mid++; return real(...a); }; window.__real = real;
          window.__mo = new MutationObserver(l => { if (l.some(m => m.type === "childList")) window.__w.menu++; }); window.__mo.observe(grid, { childList: true });
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(2600); // the growth, then the quiet time the menu used to be drawn in
        const w = await p.evaluate(() => { window.liquidSync = window.__real; window.__mo.disconnect(); return window.__w; });
        if (w.mid) bad.push(`${g}: the glass was dealt ${w.mid} times while the screen grew`);
        if (w.menu) bad.push(`${g}: the unseen menu was drawn again after the open (only its current card changed)`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "growing-screen-shows-no-round-corners-at-the-page-edges",
    report: "Dec 3 (Max): the top two corners of the live preview flash twice or so, right next to where the window is rounded at the top (the emulator, recorded: the soft spring takes the growing screen past the page and back, so its round corners came into view twice at the top bar, and after the menu was put away they showed the black page under it; squared corners, no flash)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player", "g_app"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), w = window.__cw = { full: 0, grown: 0, seen: 0 }; let b0 = null;
          const f = () => { const a = ed._grow; if (a) { w.seen++; if (!b0) b0 = { w: ed.offsetWidth }; const r = ed.getBoundingClientRect(), round = parseFloat(getComputedStyle(ed).borderTopLeftRadius) > 0;
            if (round && r.width >= b0.w - 1) w.full++; if (round && document.documentElement.classList.contains("grown")) w.grown++; }
            if (a || !w.seen) requestAnimationFrame(f); };
          requestAnimationFrame(f);
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1300);
        const w = await p.evaluate(() => window.__cw);
        if (!w.seen) bad.push(`${g}: no growth seen`);
        if (w.full) bad.push(`${g}: the screen kept its round corners for ${w.full} frames at the page's full width`);
        if (w.grown) bad.push(`${g}: the screen kept its round corners for ${w.grown} frames after the menu behind it was put away`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-growth-scales-evenly-and-stretches-nothing",
    report: "Dec 3 (Max): card opens still hitch, most of all App on its Snackbar tab after other cards; the emulator: the long frames were GPU work, and the same App screen made 2.5 times more GPU images on a later open (headless: the content stretched back by up to twice its size, #scroller scaleY, made the WebView draw it again at new sizes all through the growth, about twice the raster work)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(60);
        const r = await p.evaluate(() => {
          const ed = document.querySelector(".editor"), a = ed._grow; if (!a) return null;
          const out = [];
          for (const x of document.getAnimations()) { const t = x.effect?.target; if (!t || !(t === ed || ed.contains(t))) continue; if (x.playState !== "running" && x.playState !== "paused") continue;
            for (const k of x.effect.getKeyframes()) { const tf = String(k.transform || "");
              // a scale on one axis, or two different scales, stretches what it moves
              for (const m of tf.matchAll(/scale([XYZ]?)\(([^)]*)\)/g)) { const v = m[2].split(",").map(parseFloat);
                if (m[1] && Math.abs(v[0] - 1) > .001 || v.length > 1 && Math.abs(v[0] - v[1]) > .001) out.push(`${t.id || t.className}: ${m[0]}`); } } }
          return out;
        });
        if (!r) bad.push(`${g}: no growth`); else if (r.length) bad.push(`${g}: the growth stretches ${[...new Set(r)].slice(0, 2).join(", ")}`);
        await sleep(1000); await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-open-draws-its-screen-once-while-it-grows",
    report: "Dec 3 (Max): \"229 drawings per open sounds extreme ... animation/smoothness has priority, other things can load immediately after it ends\" (headless: a new screen's open sub-options unfolded from nothing while the card grew, the list changing height at every frame, Watch page 1900 to 3600 px, and the list below the first screen was drawn too)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_watch", "g_player", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), w = window.__dw = { hs: new Set(), moving: new Set(), shownBelow: 0, frames: 0, later: 0 }; let seen = false;
          const f = () => { const a = ed._grow; if (a && a.playState === "running") { seen = true; w.frames++; w.hs.add($("content").offsetHeight);
              for (const x of document.getAnimations()) { const t = x.effect?.target; if (t && $("list").contains(t) && x.playState === "running") w.moving.add((t.className || t.tagName) + ":" + (x.transitionProperty || x.animationName || "animation")); }
              const lim = $("scroller").clientHeight, ct = $("content");
              for (const el of $("list").querySelectorAll(":scope > *, :scope > .group > *")) { const pos = layoutPos(el, ct); if (pos && el.offsetHeight && pos.y >= lim && getComputedStyle(el).visibility !== "hidden") w.shownBelow++; } }
            if (!seen || a) requestAnimationFrame(f); else w.later = document.querySelectorAll("#list .growlater").length; };
          requestAnimationFrame(f);
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1300);
        const w = await p.evaluate(() => ({ ...window.__dw, hs: [...window.__dw.hs], moving: [...window.__dw.moving] }));
        if (!w.frames) { bad.push(`${g}: no growth seen`); }
        else {
          if (w.hs.length > 1) bad.push(`${g}: the screen changed height ${w.hs.length - 1} times while it grew (${Math.min(...w.hs)} to ${Math.max(...w.hs)} px)`);
          if (w.moving.length) bad.push(`${g}: parts of the list moved while it grew: ${w.moving.slice(0, 3).join(", ")}`);
          if (w.shownBelow) bad.push(`${g}: parts of the list below the screen were drawn while it grew (${w.shownBelow} part-frames)`);
          if (w.later) bad.push(`${g}: ${w.later} parts of the list stayed hidden after the growth`);
        }
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-tap-lays-out-only-the-first-page-of-its-screen",
    report: "Dec 3 (Max): \"I don't understand why there are dropped frames at all. you see it even at low-end normal speed\" (the tap drew and laid out the whole new screen, several times, before the growth's first frame: Feed about 1 s of script and layout at a quarter of the speed, whatever the opening level)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      const fits = () => p.evaluate(() => { const L = $("list"); return [...L.querySelectorAll(".ctl.optgrid, .ctl.lst")].map(x => x.style.gridTemplateColumns + "|" + x.className).join(";") + "#" + L.querySelectorAll(".sum.long").length + "#" + L.querySelectorAll(".ovf").length + "#" + L.querySelectorAll(".one").length; });
      // a new screen each time (Feed, Player, App), then the screen shown last again (it is not drawn again)
      for (const g of ["g_feed", "g_player", "g_app", "g_feed", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => { window.__lo = null; const f = () => { const a = document.querySelector(".editor")._grow; if (!a) return requestAnimationFrame(f);
          const lim = $("scroller").clientHeight, ct = $("content"); let below = 0, parts = 0;
          for (const el of $("list").querySelectorAll(":scope > *, :scope > .group > *")) { if (!el.getClientRects().length) continue; parts++; const pos = layoutPos(el, ct); if (pos && pos.y >= lim + 1) below++; }
          window.__lo = { below, parts }; }; requestAnimationFrame(f); });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1400);
        const r = await p.evaluate(() => window.__lo), left = await p.evaluate(() => $("list").querySelectorAll(".growwait").length);
        if (!r) bad.push(`${g}: no growth seen`);
        else if (r.below) bad.push(`${g}: ${r.below} of ${r.parts} laid-out list parts started below the first page while the card grew`);
        if (left) bad.push(`${g}: ${left} list parts still waited after the growth`);
        // the parts drawn after the growth are fitted as if drawn at once
        const was = await fits(); await p.evaluate(() => { fitOpts($("list")); fitSums($("list")); fitLines($("list")); }); const now = await fits();
        if (was !== now) bad.push(`${g}: the parts drawn after the growth were not fitted like the rest`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-opening-follows-the-glass-level",
    report: "Dec 3 (Max): cheaper card openings on lower-end devices, tied to the automatic glass level (he chose all levels: Light rests the glass lenses while the card grows, Flat a shorter growth without overshoot, a low-end device a short fade)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const want = { 2: ["full", 380], 1: ["light", 380], 0: ["flat", 260], w: ["low", 200] }, bad = [];
      for (const f of [2, 1, 0, "w"]) {
        await p.evaluate(f => { uiPick("glass"); setGlassForce(f); }, f); await sleep(1200);
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.locator(`#pickGrid [data-group="g_player"]`).tap(); await sleep(150);
        const r = await p.evaluate(() => { const a = document.querySelector(".editor")._grow; if (!a) return null;
          const lens = [...document.querySelectorAll(".editor *, .appbar *")].filter(e => { const c = getComputedStyle(e); return c.backdropFilter && c.backdropFilter !== "none"; }).length;
          return { lvl: $("app").dataset.grow, D: a.effect.getComputedTiming().duration, lens, first: String(a.effect.getKeyframes()[0].transform) }; });
        await sleep(1300);
        const after = await p.evaluate(() => ({ lvl: $("app").dataset.grow || "", lens: [...document.querySelectorAll(".editor *, .appbar *")].filter(e => { const c = getComputedStyle(e); return c.backdropFilter && c.backdropFilter !== "none"; }).length }));
        const [lv, D] = want[f];
        if (!r) { bad.push(`level ${f}: no opening motion`); }
        else {
          if (r.lvl !== lv || Math.abs(r.D - D) > 1) bad.push(`level ${f}: opened as ${r.lvl} in ${r.D} ms (want ${lv}, ${D} ms)`);
          if (lv === "light" && r.lens) bad.push(`Light: ${r.lens} glass lenses bent the moving screen while it grew`);
          if (lv === "light" && !after.lens) bad.push("Light: the glass lenses did not come back after the growth");
          if (lv === "low" && /translate\(/.test(r.first)) bad.push(`low-end: the screen still grew out of its card (${r.first})`);
        }
        if (after.lvl) bad.push(`level ${f}: the opening's level mark stayed after it ended`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-growth-moves-only-transform-and-opacity",
    report: "Dec 1 (Max, 0.1.23): opening most of the cards in the main menu appears sluggish, frame times not smooth or drops (the emulator, measured: the growth's rounded clip-path was drawn again at every frame, 33 to 50 ms frames; without it nearly 60 fps)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const bad = [];
      for (const sec of ["player", "watch", "feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const gid = await p.evaluate(s => groupOf(s).id, sec);
        await p.locator(`#pickGrid [data-group="${gid}"]`).tap(); await sleep(120);
        const r = await p.evaluate(() => {
          const ed = document.querySelector(".editor"), a = ed._grow; if (!a) return null;
          // the growth's motions (on the screen and on its content, #scroller): only what the GPU moves by itself
          // (transform, opacity) and the round corners on the moving screen; no clip that changes shape
          const props = new Set(), sc = $("scroller");
          for (const x of document.getAnimations()) { const t = x.effect?.target; if (t !== ed && t !== sc) continue; if (x.playState !== "running" && x.playState !== "paused") continue;
            for (const k of x.effect.getKeyframes()) for (const q of Object.keys(k)) if (!["offset", "computedOffset", "easing", "composite"].includes(q)) props.add(q); }
          return { props: [...props], clip: getComputedStyle($("scroller")).clipPath + " " + getComputedStyle(ed).clipPath };
        });
        if (!r) { bad.push(`${sec}: no growth`); continue; }
        const extra = r.props.filter(x => !["transform", "opacity", "borderRadius"].includes(x));
        if (extra.length) bad.push(`${sec}: the growth also animates ${extra.join(", ")}`);
        if (/inset|path|polygon|circle|ellipse/.test(r.clip)) bad.push(`${sec}: a clip-path is drawn while the screen grows (${r.clip})`);
        await sleep(900);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "typing-lifts-the-card-over-the-preview-and-enter-puts-the-keyboard-away",
    report: "Dec 1 (Max): when typing in text boxes the keyboard covers the box; move the whole pill to the top, over the live preview, under the top bar, animated (e.g. Custom filter's Filter). After Enter the cursor returned and the keyboard opened again; typing must take a new press. Add report entry to video menu opened the keyboard on Submitter name",
    async run() {
      // (a text setting's box such as Submitter name opens a dialog since Dec 1 round 3: text-settings-open-a-dialog-...)
      const cases = [["morphe_custom_filter_strings", "[data-lin=morphe_custom_filter_strings]", "morphe_custom_filter"]];
      for (const [k, sel, par] of cases) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(([k, par]) => { setPref(par, true); renderAll(); setPicker(false); goToSetting(k); }, [k, par]); await sleep(1500);
        const xy = await p.evaluate(s => { const e = document.querySelector(s); e.scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); await sleep(400);
        const xy2 = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
        await p.touchscreen.tap(xy2[0], xy2[1]); await sleep(1500); // (no keyboard here: the card waits for one, then goes under the top bar)
        const up = await p.evaluate(s => { const e = document.querySelector(s), card = e.closest(".group > *") || e.closest(".row"), cr = card.getBoundingClientRect(), bar = document.querySelector(".appbar").getBoundingClientRect(), st = $("stick").getBoundingClientRect();
          const hit = document.elementFromPoint(e.getBoundingClientRect().x + 10, e.getBoundingClientRect().y + 5);
          return { focus: document.activeElement === e, top: cr.top - bar.bottom, overPreview: e.getBoundingClientRect().top < st.bottom, onTop: hit === e || e.contains(hit) }; }, sel);
        ok(up.focus, `${k}: setup: the tap did not give the box the keyboard`);
        ok(up.top > 0 && up.top < 24, `${k}: the card did not move up under the top bar while typing (${Math.round(up.top)} px below it)`);
        ok(up.overPreview && up.onTop, `${k}: the box is not drawn over the preview while typing: ${JSON.stringify(up)}`);
        await p.keyboard.type("abc"); await p.keyboard.press("Enter"); await sleep(1000);
        const after = await p.evaluate(([s, k]) => ({ active: document.activeElement && document.activeElement.matches("#list input"), lifted: !!document.querySelector("#list .typing7"), val: String(state[k]) }), [sel, k]);
        ok(!after.active, `${k}: after Enter the box still has the keyboard`);
        ok(!after.lifted, `${k}: after Enter the card did not go back to its place`);
        ok(/abc/.test(after.val), `${k}: the typed text was not kept (${after.val})`);
        // a box given the keyboard without a press on it (a box that appeared under the finger, a hold) does not keep it
        const stray = await p.evaluate(async s => { document.querySelector("#list .row .ttl")?.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); const e = document.querySelector(s); e.focus(); await new Promise(r => setTimeout(r, 100)); return document.activeElement === e; }, sel);
        ok(!stray, `${k}: a box took the keyboard without a press on it`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dearrow-time-adjustment-step-story-moves-by-the-step",
    report: "Dec 1 (Max): \"Time adjustment step\" in DeArrow, animation possible?",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_dearrow_vote_time_step", 250); renderAll(); goToSetting("morphe_dearrow_vote_time_step"); }); await sleep(3500);
      // (Dec 1, round 4, Max: "is the animation introduced in accordance with morphe code?": Morphe's New thumbnail
      // dialog, DeArrowVoteDialog: -1 s, -step, +step, +1 s, labelled in seconds, the time in its question)
      const r = await p.evaluate(() => ({ kind: A.morphe_dearrow_vote_time_step && A.morphe_dearrow_vote_time_step.kind, times: [...document.querySelectorAll("#stage .tq7, #canvas .tq7")].map(e => e.textContent), btns: [...document.querySelectorAll("#canvas .dev")].map(d => [...d.querySelectorAll(".ta7")].map(e => e.textContent)).find(b => b.includes("+0.25 s")) || [] }));
      ok(r.kind === "scenario", `Time adjustment step has no story: ${JSON.stringify(r)}`);
      ok(JSON.stringify(r.btns) === JSON.stringify(["-1 s", "-0.25 s", "+0.25 s", "+1 s"]), `the buttons are not Morphe's (-1 s, -step, +step, +1 s): ${JSON.stringify(r)}`);
      ok(r.times.some(t => t.includes("1:30.25")), `two taps on + and one on - did not move the frame by one step of 250 ms: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "info-rows-are-plain-notes-not-setting-cards",
    report: "Dec 1 (Max): \"Guidelines\" cards like this, that are informative rather than having a function, cannot be displayed inside a settings pill as that's reserved for functions (Still video captures, About this screen too)",
    async run() {
      for (const theme of ["m3", "glass", "yt"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t })); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_dearrow_guidelines"); }); await sleep(1200);
        const r = await p.evaluate(() => {
          const look = k => { const e = document.querySelector(`#list [data-row="${k}"]`); if (!e) return null; const cs = getComputedStyle(e); return { note: e.classList.contains("note"), inGroup: !!e.closest(".group"), bg: cs.backgroundColor, shadow: cs.boxShadow, icon: !!e.querySelector(".noteico") }; };
          return { notes: ["morphe_dearrow_guidelines", "morphe_dearrow_thumbnail_stills_about", "morphe_dearrow_about"].map(k => [k, look(k)]), setting: look("morphe_dearrow_api_url") };
        });
        for (const [k, x] of r.notes) {
          ok(x && x.note && x.icon, `${theme}: ${k} is not drawn as a note: ${JSON.stringify(x)}`);
          ok(x && !x.inGroup && /rgba\(0, 0, 0, 0\)|transparent/.test(x.bg) && x.shadow === "none", `${theme}: ${k} still sits in a card: ${JSON.stringify(x)}`);
        }
        ok(r.setting && !r.setting.note && r.setting.inGroup, `${theme}: API endpoint is no longer a setting card: ${JSON.stringify(r.setting)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "text-settings-open-a-dialog-that-rides-up-for-the-keyboard",
    report: "Dec 1 (Max): API endpoint should open the animated pop up when the box is pressed, apply to any other such instances, and work with the snap to top when the keyboard is shown. Dec 2 (Max, round 13): boxes like \"Music app package name\" should open the keyboard automatically when pressed ... we can save a click. this applies to other such instances, make a global pass.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_aislist_submit_username";
      await p.evaluate(k => { setPref("morphe_aislist_submit_flyout_menu", true); renderAll(); setPicker(false); goToSetting(k); }, k); await sleep(1500);
      const kinds = await p.evaluate(() => Object.keys(PREF).filter(k => PREF[k].type === "string" && document.querySelector(`#list [data-row="${k}"] input[type=text][data-set]`)));
      ok(!kinds.length, `text settings still drawn as a bare box: ${kinds.join(", ")}`);
      const sel = `[data-txtbtn="${k}"]`;
      await p.evaluate(s => document.querySelector(s).scrollIntoView({ block: "center" }), sel); await sleep(400);
      const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); // (read once the list has settled)
      // the dialog grows out of the box (its first frame is small and sits on the box)
      await p.evaluate(() => { window.__dlgFrames = []; const box = $("dlgBox"); let n = 0; const f = () => { const r = box.getBoundingClientRect(); if ($("dlg").classList.contains("open")) window.__dlgFrames.push([r.width, r.y + r.height / 2]); if (window.__dlgFrames.length < 30 && n++ < 400) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(800);
      const grow = await p.evaluate(s => { const b = document.querySelector(s).getBoundingClientRect(), fr = window.__dlgFrames.filter(x => x[0] > 0), full = $("dlgBox").getBoundingClientRect().width; return { open: $("dlg").classList.contains("open"), field: !!document.querySelector("#dlgBox .dtext"), first: fr[0], full, boxY: b.y + b.height / 2, focus: document.activeElement && document.activeElement.matches("#dlgBox .dtext") }; }, sel);
      ok(grow.open && grow.field, `pressing the box did not open its dialog with a text field: ${JSON.stringify(grow)}`);
      ok(grow.first && grow.first[0] < grow.full * .8, `the dialog did not grow from the box: ${JSON.stringify(grow)}`);
      // (Max, Dec 2: the field takes the keyboard as the dialog opens, "we can save a click"; it used to wait for a press)
      ok(grow.focus, "the dialog's field did not take the keyboard as the dialog opened");
      await sleep(1000); // (no keyboard here: the dialog waits for one, then goes under the top bar)
      const up = await p.evaluate(() => ({ focus: document.activeElement === $("dText"), top: $("dlgBox").getBoundingClientRect().top - document.querySelector(".appbar").getBoundingClientRect().bottom }));
      ok(up.top > 0 && up.top < 24, `the dialog did not ride up under the top bar while typing (${Math.round(up.top)} px below it)`);
      await p.keyboard.type("abc"); await p.keyboard.press("Enter"); await sleep(900);
      const after = await p.evaluate(k => ({ open: $("dlg").classList.contains("open"), val: String(state[k]), shown: document.querySelector(`[data-txtbtn="${k}"]`)?.textContent || "", lift: $("dlgBox").classList.contains("dtyping") }), k);
      ok(!after.open, "Enter did not close the dialog");
      ok(/abc/.test(after.val) && /abc/.test(after.shown), `the typed text was not kept: ${JSON.stringify(after)}`);
      ok(!after.lift, "the dialog's lift was not cleared after it closed");
      // the field gives the keyboard back without closing (a press on the dialog's text): the dialog glides back down
      // to where it rests, and a press on the field takes it up again
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(1600);
      const t2 = await p.evaluate(() => { const r = $("dlgTitle").getBoundingClientRect(); return [r.x + 4, r.y + r.height / 2]; });
      await p.touchscreen.tap(t2[0], t2[1]); await sleep(900);
      const back = await p.evaluate(() => ({ top: $("dlgBox").getBoundingClientRect().top, lift: $("dlgBox").classList.contains("dtyping"), focus: document.activeElement === $("dText") }));
      ok(!back.focus && !back.lift && back.top > up.top + 40, `the dialog did not glide back when its field lost the keyboard: ${JSON.stringify(back)}`);
      const f2 = await p.evaluate(() => { const r = $("dText").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      await p.touchscreen.tap(f2[0], f2[1]); await sleep(300);
      ok(await p.evaluate(() => document.activeElement === $("dText")), "a press on the dialog's field did not give it the keyboard again");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "sub-setting-toggles-keep-their-right-gap",
    report: "Dec 1 (Max, round 4): the toggles shown in sub settings lists, their right side gets cutoff slightly and has no spacing; this doesn't happen for standalone settings cards with a single toggle",
    async run() {
      for (const theme of ["glass", "m3", "yt"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t })); }, theme); await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_bold"); }); await sleep(1200);
        const r = await p.evaluate(() => {
          const gap = row => { const t = row && row.querySelector(":scope > .side > :is(.lt7, .sw)"); if (!t) return null; return row.getBoundingClientRect().right - t.getBoundingClientRect().right; };
          const kid = [...document.querySelectorAll("#list :is(.kids, .shared) > .kin.duo2 > .row")].find(r => r.querySelector(":scope > .side > :is(.lt7, .sw)"));
          const lone = [...document.querySelectorAll("#list .group > .row, #list .group > .unit > .row")].find(r => r.querySelector(":scope > .side > :is(.lt7, .sw)"));
          return { kid: gap(kid), lone: gap(lone) };
        });
        ok(r.kid != null && r.lone != null, `${theme}: setup: no sub-setting or lone toggle found: ${JSON.stringify(r)}`);
        ok(r.kid >= r.lone - 1.5, `${theme}: a sub-setting's toggle sits ${r.kid.toFixed(1)} px from its card's right edge, a lone card's ${r.lone.toFixed(1)} px`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "unlock-doors-bend-like-glass",
    report: "Dec 1 (Max, round 4): the glass effect on setting unlock doesn't have glass like refraction on the animation, just looks frosted; we want a similar glass effect as for toggles and tabs",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass" })); }); await p.reload(); await sleep(1500);
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", false); renderAll(); goToSetting("morphe_live_chat_translate"); }); await sleep(1200);
      const r = await p.evaluate(async () => {
        const seen = { copies: 0, lens: false }; const obs = new MutationObserver(() => { const c = document.querySelectorAll("#list .lk7.go .lkh .lkcopy"); seen.copies = Math.max(seen.copies, c.length); if ([...c].some(e => /url\(/.test(getComputedStyle(e).filter) || e.querySelector("[style*='url(']"))) seen.lens = true; });
        obs.observe($("list"), { subtree: true, childList: true, attributes: true });
        touchSel("morphe_live_chat_translate"); toggle("morphe_live_chat_translate");
        // (the App view unlocks when Morphe answers, after the switch's glide, as on the phone)
        await new Promise(r => setTimeout(r, 1600)); obs.disconnect();
        return { ...seen, ok: motionLensOK() };
      });
      ok(!r.ok || r.copies >= 2, `the unlock doors carry no glass copy to bend: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "selection-pill-fades-in-and-out",
    report: "Dec 1 (Max, round 4): a settings pill changes colour on selection but it pops in and out; a very fast fade in on selection and fade out when selection is changed to another setting",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_bold"); }); await sleep(1200);
      const r = await p.evaluate(async () => {
        const A = "morphe_live_chat_translate_bold", B = "morphe_live_chat_translate_use_color";
        select(A, "list"); await new Promise(r => setTimeout(r, 400));
        const sel = k => parseFloat(getComputedStyle(document.querySelector(`#list [data-row="${k}"]`)).getPropertyValue("--sel"));
        select(B, "list");
        const mid = { in: [], out: [] }, t0 = performance.now();
        while (performance.now() - t0 < 350) { mid.in.push(sel(B)); mid.out.push(sel(A)); await new Promise(r => requestAnimationFrame(r)); }
        const between = v => v.some(x => x > .05 && x < .95);
        return { mid: { in: between(mid.in), out: between(mid.out), seen: mid }, end: { in: sel(B), out: sel(A) } };
      });
      ok(r.mid.in && r.mid.out, `the selection did not fade: ${JSON.stringify(r.mid.seen)}`);
      ok(r.end.in === 1 && r.end.out === 0, `the selection did not settle: ${JSON.stringify(r.end)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "option-pills-one-line-and-glide-lands-inside-the-pill",
    report: "Dec 1 (Max, round 4): Translation provider: \"Google Translate\" should be a single line; at the end of the glide the bubble expands over the borders of the static pill, which breaks the motion (global glass effect)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: "glass" })); }); await p.reload(); await sleep(1500);
      const k = "morphe_live_chat_translate_provider";
      await p.evaluate(k => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting(k); }, k); await sleep(1200);
      const r = await p.evaluate(async k => {
        const opts = [...document.querySelectorAll(`#list [data-row="${k}"] .opt`)], h = opts.map(o => o.getBoundingClientRect().height), lines = opts.map(o => { const t = o.querySelector(".ol, span") || o; return Math.round(t.getBoundingClientRect().height / parseFloat(getComputedStyle(t).lineHeight || 16)); });
        const val = opts.find(o => o.getAttribute("aria-pressed") !== "true").dataset.val;
        // the Glass design answers with the liquid glass: its last frame must be the pill's own shape
        const land = new Promise(res => { const orig = liquidLand; window.liquidLand = s => { const b = s.bub.getBoundingClientRect(); orig(s); window.liquidLand = orig; res({ b: [b.top, b.left, b.width, b.height], p: s.p }); }; setTimeout(() => res(null), 4000); });
        opts.find(o => o.dataset.val === val).click();
        const l = await land;
        const t = document.querySelector(`#list [data-row="${k}"] .opt[data-val="${val}"]`).getBoundingClientRect();
        return { h, lines, l, pill: [t.top, t.left, t.width, t.height] };
      }, k);
      ok(Math.max(...r.h) - Math.min(...r.h) < 1, `the options are not one line each: heights ${JSON.stringify(r.h)}`);
      ok(r.l, `the moving glass never landed on the pill: ${JSON.stringify(r)}`);
      ok(r.l.b.every((v, i) => Math.abs(v - r.pill[i]) < 1.5) && r.l.p === 0, `the glass's last frame is not the pill's own shape: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "translation-styles-move-differently",
    report: "Dec 1 (Max, round 4): \"Translation style\" first and last button, the animation looks the same",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_style"); }); await sleep(1000);
      const r = await p.evaluate(async () => {
        const out = {};
        for (const v of ["ORIGINAL_AND_TRANSLATED", "TRANSLATED_AND_ORIGINAL", "TRANSLATED_ONLY"]) {
          const box = document.createElement("div"); document.body.appendChild(box);
          let list = []; const real = window.startCollected; window.startCollected = l => { list = l; };
          setScCollect([]); setScKey("morphe_live_chat_translate_style"); SCN.morphe_live_chat_translate_style(box, v); const l = scCollect; setScCollect(null); setScKey(null); window.startCollected = real;
          (l || []).sort((a, b) => a[0] - b[0]).forEach(([, f]) => f());
          const tt = [...box.querySelectorAll(".lt8")].map(e => e.getAnimations().map(a => a.effect.getKeyframes()[0].left || a.effect.getKeyframes()[0].top || "")).flat();
          out[v] = { ghosts: box.querySelectorAll(".lg8").length, from: [...new Set(tt)] };
          box.remove();
        }
        return out;
      });
      ok(JSON.stringify(r.ORIGINAL_AND_TRANSLATED) !== JSON.stringify(r.TRANSLATED_AND_ORIGINAL), `"Original (translated)" and "(Translated) original" move the same: ${JSON.stringify(r)}`);
      ok(r.TRANSLATED_ONLY.ghosts > 0 && r.ORIGINAL_AND_TRANSLATED.ghosts === 0, `the words don't leave as each style says: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "wheel-taken-again-does-not-restart-its-story",
    report: "Dec 1 (Max, round 4): Max comment length and the three portrait sliders update live, but once I let go of the slider and click again to adjust, the animation resets",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_niconico_comments_max_length";
      await p.evaluate(k => { setPicker(false); PREF[k].parents.forEach(x => setPref(x.key, x.mode !== "not")); renderAll(); goToSetting(k); }, k); await sleep(1500);
      await p.evaluate(k => { const e = document.querySelector(`#list [data-row="${k}"] .wheel`); $("scroller").scrollTop += e.getBoundingClientRect().top - 560; select(k, "list"); }, k); await sleep(800);
      const xy = await p.evaluate(k => { const r = document.querySelector(`#list [data-row="${k}"] .wheel`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, k);
      await p.evaluate(() => { document.querySelector("#canvas .scbox")._mark = 1; });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: xy[0], y: xy[1] }] }); await sleep(120);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(400);
      const kept = await p.evaluate(() => { const b = document.querySelector("#canvas .scbox"); return !!(b && b._mark); });
      ok(kept, "a press on the wheel of the setting already playing started its comparison over");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-forgives-typos-and-knows-other-words",
    report: "Dec 1 (Max, round 4): searching \"wap thumbnail queue actions\" (the first S forgotten) found nothing; it should bring in the correct setting. Also \"volume\" vs \"sound\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const find = q => p.evaluate(async q => { setSearch(true); $("q").value = q; $("q").dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => setTimeout(r, 50)); return [...document.querySelectorAll("#list .sres")].map(e => e.dataset.res); }, q);
      const swap = await find("wap thumbnail queue actions");
      ok(swap[0] === "morphe_native_queue_thumbnail_swap_actions", `"wap thumbnail queue actions" did not bring Swap thumbnail queue actions first: ${swap.slice(0, 3)}`);
      const typo = await find("swap thumbnial queue");
      ok(typo.includes("morphe_native_queue_thumbnail_swap_actions"), `a typo ("thumbnial") found nothing: ${typo.slice(0, 3)}`);
      const sound = await find("sound"), volume = await find("volume");
      ok(volume.some(k => sound.includes(k) && /volume/.test(k)), `"sound" does not find the volume settings: ${sound.slice(0, 5)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "match-whole-words-plays-three-times-a-round",
    report: "Dec 1 (Max, round 4): \"Match whole words\" make this loop 3 times, it loops none",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const k = "morphe_hide_keyword_content_about_whole_words";
      await p.evaluate(k => { setPicker(false); PREF[k].parents.forEach(x => setPref(x.key, x.mode !== "not")); renderAll(); goToSetting(k); }, k); await sleep(1000);
      const n = await p.evaluate(async k => {
        let draws = 0; const box = () => document.querySelector("#canvas .scbox"); let last = null;
        select(k, "list"); const t0 = performance.now();
        while (performance.now() - t0 < SC_TOTAL - 300) { const b = box(), d = b && b.firstElementChild; if (d && d !== last) { draws++; last = d; } await new Promise(r => setTimeout(r, 100)); }
        return draws;
      }, k);
      ok(n >= 3, `Match whole words played ${n} time(s) in a round`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "background-play-short-leaves-slowly-and-plays-in-a-pill",
    report: "Dec 1 (Max, round 4): Background play: the initial animation of the short going background is too fast, double it; for the On animation, show the short kind of playing in the notification as a pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const k = "morphe_shorts_disable_background_playback";
      await p.evaluate(k => { setPicker(false); goToSetting(k); select(k, "list"); }, k); await sleep(500);
      const r = await p.evaluate(async () => {
        await new Promise(r => setTimeout(r, 2600));
        const devs = [...document.querySelectorAll("#canvas .dev")].slice(0, 2);
        const leave = devs.map(d => { const sv = d.querySelector(".sv7"), a = sv && sv.getAnimations()[0]; return a ? a.effect.getTiming().duration : null; });
        return { leave, pills: devs.map(d => !!d.querySelector(".np7")), bars: devs.map(d => d.querySelectorAll(".np7 .eq7 i").length) };
      });
      ok(r.leave.every(ms => ms >= 700), `the Short leaves the screen in ${JSON.stringify(r.leave)} ms (was 380, to be doubled)`);
      ok(r.pills.filter(Boolean).length === 1 && r.bars.some(n => n === 3), `the side that keeps playing shows no playing pill: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "typing-card-keeps-its-own-colours",
    report: "Dec 1 (Max, round 4): \"speed whitelist\" or other input animations: when the animation goes to the top bar, the settings card changes colour background and pill, why?",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(t => { localStorage.setItem(LS, JSON.stringify({ lv: 2, theme: t })); }, theme); await p.reload(); await sleep(1500);
        const k = "morphe_playback_speed_channel_whitelist", sel = `[data-lin="${k}"]`;
        await p.evaluate(k => { setPicker(false); goToSetting(k); }, k); await sleep(1400);
        await p.evaluate(s => { const e = document.querySelector(s); e.scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; }, sel); await sleep(500);
        const before = await p.evaluate(s => { const c = getComputedStyle(document.querySelector(s).closest(".row")); return { img: c.backgroundImage, col: c.backgroundColor, rad: c.borderTopLeftRadius }; }, sel);
        const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(900);
        const up = await p.evaluate(s => { const row = document.querySelector(s).closest(".row"), c = getComputedStyle(row), ph = getComputedStyle(row.closest(".phone")); return { lifted: row.classList.contains("typing7"), img: c.backgroundImage, rad: c.borderTopLeftRadius, phone: ph.backgroundImage }; }, sel);
        ok(up.lifted, `${theme}: setup: the card did not ride up`);
        ok(before.img === "none" || up.img.startsWith(before.img), `${theme}: the lifted card lost its own fill: ${up.img.slice(0, 120)}`);
        ok(up.img.includes(`linear-gradient(${before.col}, ${before.col})`), `${theme}: the lifted card is not drawn in its own colour (${before.col})`);
        ok(up.phone === "none" || up.img.includes(up.phone.split("),")[0]), `${theme}: the lifted card does not carry the background it rests on`);
        ok(up.rad === before.rad, `${theme}: the lifted card's corners changed (${before.rad} to ${up.rad})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "text-dialog-field-wraps-long-values",
    report: "Dec 1 (Max, round 4): API endpoint: the link gets cut off because only 1 line is allowed in the input box, allow more; boxes like these and Submitter name animate correctly with the keyboard as it opens",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_dearrow_api_url";
      await p.evaluate(k => { setPicker(false); goToSetting(k); }, k); await sleep(1400);
      const r = await p.evaluate(async k => {
        textDialog(k); await new Promise(r => setTimeout(r, 600));
        const f = $("dText"), cs = getComputedStyle(f), line = parseFloat(cs.fontSize) * 1.2, pad = parseFloat(cs.paddingTop) + parseFloat(cs.paddingBottom);
        const one = { tag: f.tagName, h: f.clientHeight - pad, sh: f.scrollHeight - pad, line, val: f.value };
        return { one };
      }, k);
      // the keyboard resizes the page while the dialog rides up: it carries on from where it is seen
      await p.evaluate(() => { dlgTypeLift($("dText")); window.__tops = []; const t0 = performance.now(); const f = () => { window.__tops.push($("dlgBox").getBoundingClientRect().top); if (performance.now() - t0 < 900) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await sleep(120); await p.setViewportSize({ width: 412, height: 560 }); await sleep(900);
      const tops = await p.evaluate(() => window.__tops);
      r.jump = Math.max(...tops.slice(1).map((y, i) => Math.abs(y - tops[i])));
      ok(r.one.tag === "TEXTAREA", `the field is a one-line box: ${JSON.stringify(r.one)}`);
      ok(r.one.h >= r.one.sh - 1 && r.one.h > r.one.line * 1.5, `the link does not show on more lines: ${JSON.stringify(r.one)}`);
      ok(r.jump < 45, `the dialog jumped ${r.jump.toFixed(1)} px in one frame when the page was resized (the keyboard opening)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dearrow-opens-with-about-and-api-endpoint",
    report: "Dec 1 (Max, round 4): move \"About this screen\" of \"DeArrow\" to the top, along with its API endpoint",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_dearrow_casual_mode"); }); await sleep(1400);
      // (settings Morphe added that are not reviewed yet are pinned above, under New settings: Max, Dec 2)
      const rows = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].map(e => e.dataset.row).filter(k => !isNewKey(k)).slice(0, 2));
      ok(JSON.stringify(rows) === JSON.stringify(["morphe_dearrow_about", "morphe_dearrow_api_url"]), `DeArrow starts with ${rows.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "sponsorblock-opens-with-about-card",
    report: "Dec 1 (Max, round 5): \"About this screen\" in SponsorBlock: convert to a non-pill card and move it to the very top, like DeArrow",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("sponsorblock"); }); await sleep(1400);
      const r = await p.evaluate(() => { const e = document.querySelector("#list [data-row]"); return { k: e && e.dataset.row, note: !!e && e.classList.contains("note") }; });
      ok(r.k === "morphe_sb_about_api", `SponsorBlock starts with ${r.k}`);
      ok(r.note, "About this screen is not drawn as an information card");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "spoofing-side-effects-has-text",
    report: "Dec 1 (Max, round 5): \"Spoofing side effects\" information text is empty",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_spoof_video_streams_about"); }); await sleep(1400);
      const t = await p.evaluate(() => (document.querySelector('[data-row="morphe_spoof_video_streams_about"] .sum') || {}).textContent || "");
      ok(/•/.test(t) && t.length > 30, `the side effects text is "${t.slice(0, 60)}"`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "miscellaneous-headings-do-not-repeat-the-screen",
    report: "Dec 1 (Max, round 5): Miscellaneous repeats its own name (\"Miscellaneous › PoToken provider\"); we are already in that screen",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_external_potoken_provider_about"); }); await sleep(1400);
      const heads = await p.evaluate(() => [...document.querySelectorAll("#list .gtitle")].map(e => e.textContent.trim()));
      ok(heads.length > 1, `setup: Miscellaneous has headings: ${heads.join(" | ")}`);
      ok(!heads.some(h => /^Miscellaneous\b/.test(h)), `a heading repeats the screen's name: ${heads.join(" | ")}`);
      // round 6: settings Morphe places on no screen have no "Unplaced" heading
      ok(!heads.some(h => /^Unplaced\b/.test(h)), `an "Unplaced" heading is shown: ${heads.join(" | ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "pothelper-download-is-a-link",
    report: "Dec 1 (Max, round 5): \"PotHelper\" info card has a \"tap here to download pothelper\" link that is not a link",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_external_potoken_provider_about"); }); await sleep(1400);
      const hrefs = await p.evaluate(() => [...document.querySelectorAll('[data-row="morphe_external_potoken_provider_about"] a[href]')].map(a => a.href));
      ok(hrefs.some(h => /github\.com\/MorpheApp\/PotHelper/.test(h)), `the card links to ${JSON.stringify(hrefs)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-finger-waits-for-the-new-part-flash",
    report: "Dec 1 (Max, round 5): \"Download post images\" animation flashes the UI icon and the finger icon, making it seem like it's a double tap",
    async run() {
      const { p, ctx, errors } = await open();
      // when the new button flashes and when the hand taps it: the two must be well apart (or no flash), or they read as two taps
      await p.evaluate(() => {
        window.__ev = []; const t0 = performance.now(), anim = Element.prototype.animate;
        Element.prototype.animate = function (...a) { if (this.classList && this.classList.contains("pd7")) window.__ev.push(["flash", performance.now() - t0]); return anim.apply(this, a); };
        new MutationObserver(ms => ms.forEach(m => { if (m.target.id === "scFinger" && m.target.classList.contains("tap") && !/\btap\b/.test(m.oldValue || "") && document.querySelector("#canvas .pd7")) window.__ev.push(["tap", performance.now() - t0]); }))
          .observe(document.body, { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
      });
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => { window.__ev.length = 0; select("morphe_post_image_download", "list"); });
      await sleep(3000);
      const ev = await p.evaluate(() => window.__ev);
      const taps = ev.filter(e => e[0] === "tap").map(e => e[1]), flashes = ev.filter(e => e[0] === "flash").map(e => e[1]);
      ok(taps.length, `setup: the hand never tapped the download button: ${JSON.stringify(ev)}`);
      const gap = flashes.length ? Math.min(...taps.flatMap(t => flashes.map(f => Math.abs(t - f)))) : Infinity; // (no flash under the hand at all is fine)
      ok(gap > 600, `the button flashed ${gap.toFixed(0)} ms from the tap: ${JSON.stringify(ev.map(e => [e[0], Math.round(e[1])]))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-finger-sizes-follow-finger-scale",
    report: "Dec 1 (Max, round 5): \"Widen playlist drag handles\" and \"Search within channel\": reduce the finger icon by 20%",
    async run() {
      const { p, ctx, errors } = await open();
      // the hand's size against the size every story's hand has on a phone that size (min(40, 30% of its short side))
      const size = async (sec, k) => { await p.evaluate(sec => { setPicker(false); quickSection(sec); }, sec); await sleep(1200); await p.evaluate(k => select(k, "list"), k); await sleep(900);
        return p.evaluate(() => { const d = document.querySelector("#canvas .dev"); if (!d) return 0; const w = parseFloat(d.style.width), h = parseFloat(d.style.height); return parseFloat(getComputedStyle(d).getPropertyValue("--fz7")) / Math.min(40, Math.min(w, h) * .3); }); };
      for (const [sec, k] of [["feed", "morphe_playlist_wide_drag_handles"], ["channel", "morphe_channel_search"]]) {
        const s = await size(sec, k);
        ok(Math.abs(s - .8) < .03, `${k}: the hand is ${(s * 100).toFixed(0)}% of the usual size`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "shown-again-part-flashes-itself-not-its-neighbour",
    report: "Dec 1 (Max, round 5): \"Explore button\": when changing items, the previously selected one flashes green instead of the new one",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("explore"); }); await sleep(1200);
      await p.evaluate(() => { window.__fl = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (!e.classList.contains("flash") || /\bflash\b/.test(m.oldValue || "") || !e.dataset.k) return; const q = e.getBoundingClientRect(); window.__fl.push({ k: e.dataset.k, h: q.height, w: q.width }); })).observe($("stage"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        // the glow itself: a full-width item against the frame edge glows on the ring layer, and it must glow there
        window.__rg = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (!e.classList.contains("flash") || /\bflash\b/.test(m.oldValue || "")) return; const q = e.getBoundingClientRect(); window.__rg.push({ t: q.top, b: q.bottom }); })).observe($("ringLayer"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); });
      const tap = async k => { const t = await p.$(`[data-row="${k}"] .lt7, [data-row="${k}"] .sw`); await t.scrollIntoViewIfNeeded(); await t.click(); await sleep(1300); };
      const k = "morphe_hide_music_menu";
      await tap(k); const hiding = await p.evaluate(() => window.__fl.splice(0));
      await p.evaluate(() => window.__rg.splice(0));
      await tap(k); const showing = await p.evaluate(() => window.__fl.splice(0)), glows = await p.evaluate(() => window.__rg.splice(0));
      const at = await p.evaluate(k => { const q = document.querySelector(`#stage [data-k="${k}"]`).getBoundingClientRect(); return { t: q.top, b: q.bottom }; }, k);
      ok(glows.some(g => g.t < at.b && g.b > at.t), `the item brought back lit up no glow of its own: item ${JSON.stringify(at)}, glows ${JSON.stringify(glows)}`);
      ok(!glows.some(g => g.b <= at.t || g.t >= at.b), `a glow lit up away from the item brought back: item ${JSON.stringify(at)}, glows ${JSON.stringify(glows)}`);
      ok(!hiding.some(f => f.h < 2 || f.w < 2), `a folded part flashed when it was hidden: ${JSON.stringify(hiding)}`);
      ok(showing.some(f => f.k === k && f.h >= 2), `the part shown again did not flash: ${JSON.stringify(showing)}`);
      ok(!showing.some(f => f.h < 2 || f.w < 2), `a folded part flashed: ${JSON.stringify(showing)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ring-follows-a-part-while-it-unfolds",
    report: "Dec 1 (Max, rounds 5 to 7): \"Search button\" hidden and selected: the red outline snaps to the shape at the end of the pop-in (also Settings button); Watch later button works well, copy its behaviour",
    async run() {
      for (const k of ["morphe_show_search_button", "morphe_show_settings_button"]) {
        const { p, ctx, errors } = await open();
        await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
        await p.evaluate(k => document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }), k); await sleep(400);
        // picked while hidden: the button pops in as a ghost; its ring keeps one shape through the motion
        await p.evaluate(k => {
          window.__w = []; const t0 = performance.now();
          const f = () => { const e = document.querySelector(`#stage [data-k="${k}"]`), ring = $("ringLayer").firstElementChild; if (e && ring) window.__w.push([Math.round(performance.now() - t0), e.getBoundingClientRect().width, ring.getBoundingClientRect().width, e.classList.contains("fit")]); if (performance.now() - t0 < 900) requestAnimationFrame(f); };
          requestAnimationFrame(f);
          select(k, "list");
        }, k);
        await sleep(1100);
        const w = await p.evaluate(() => window.__w.filter(x => x[1] > 2 && x[2] > 2));
        ok(w.length > 10, `setup: no frames for ${k}: ${JSON.stringify(w)}`);
        // the ring never jumps more than the button moves: at the end it snapped from the button's box to its fitted shape
        const jumps = w.slice(1).map((x, i) => [x[0], Math.abs(x[2] - w[i][2]) - Math.abs(x[1] - w[i][1])]).filter(j => j[1] > 6);
        ok(!jumps.length, `${k}: the ring jumped while the button popped in (ms, px): ${JSON.stringify(jumps)}; frames ${JSON.stringify(w)}`);
        // round 7 (Max: "Watch later button works well, copy the behaviour"): the outline stays on the button's box
        // the whole way, as Watch later button's does, never hugging the icon and label
        ok(!w.some(x => x[3]), `${k}: the outline hugged the button's content on some frames: ${JSON.stringify(w.filter(x => x[3]).map(x => x[0]))}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "navigation-cards-do-not-repeat-their-parent-title",
    report: "Dec 1 (Max, round 5): \"Notifications button\" has a small \"navigation bar\" line over its title, needed? If not, omit it; same for Settings button and others",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const over = await p.evaluate(() => Object.fromEntries(["morphe_hide_notifications_button", "morphe_show_settings_button", "morphe_hide_toolbar_notification_button"].map(k => [k, (document.querySelector(`[data-row="${k}"] .over`) || {}).textContent || ""])));
      ok(!over.morphe_hide_notifications_button && !over.morphe_show_settings_button, `"Navigation bar" is repeated under the Navigation bar card: ${JSON.stringify(over)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "swapped-create-button-stays-centred-and-both-buttons-flash",
    report: "Dec 1 (Max, round 5): \"Swap Create button with Notifications button\": Create is not centred in the nav bar; the setting should also flash the top item it changes",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_swap_create_with_notifications_button";
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      // starts On, whatever Morphe's default (2.5.0-dev.8 made it Off), so the switch turns it Off
      await p.evaluate(k => { setPref(k, true); renderAll(); document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }); select(k, "list"); }, k); await sleep(600);
      await p.evaluate(() => { window.__fl = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (e.classList.contains("flash") && !/\bflash\b/.test(m.oldValue || "") && e.dataset.k) window.__fl.push(e.dataset.k); })).observe($("stage"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); });
      const sw = async () => { const t = await p.$(`[data-row="${k}"] .lt7, [data-row="${k}"] .sw`); await t.click(); await sleep(1300); };
      await sw(); // Off: the Create circle in the middle of the bar
      const c = await p.evaluate(() => { const e = document.querySelector('#stage [data-k="morphe_hide_create_button"]'), b = e.parentElement.getBoundingClientRect(), r = e.firstElementChild.getBoundingClientRect(); return { circle: r.left + r.width / 2, bar: b.left + b.width / 2 }; });
      const fl = await p.evaluate(() => window.__fl.splice(0));
      ok(Math.abs(c.circle - c.bar) < 2, `the Create button is ${(c.circle - c.bar).toFixed(1)}px off the middle of the navigation bar`);
      ok(fl.includes("morphe_hide_create_button") && fl.includes("morphe_hide_toolbar_notification_button"), `a swap flashed ${JSON.stringify(fl)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-has-drag-handles",
    report: "Dec 1 (Max, round 5): \"Navigation buttons order\" and \"Toolbar buttons order\" descriptions mention dragging buttons, but there are none",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      const k = "morphe_navigation_buttons_order";
      const b = await p.$(`[data-ordbtn="${k}"]`); ok(!!b, "the card has no button for the order");
      await b.scrollIntoViewIfNeeded(); await b.click(); await sleep(700);
      const h = await p.$$("#ordList .ordh"); ok(h.length >= 5, `the dialog has ${h.length} drag handles`);
      const bb = await h[0].boundingBox(); await p.mouse.move(bb.x + 24, bb.y + 24); await p.mouse.down();
      for (let i = 1; i <= 8; i++) { await p.mouse.move(bb.x + 24, bb.y + 24 + i * 9); await sleep(16); }
      await p.mouse.up(); await sleep(300);
      const ids = await p.evaluate(() => [...document.querySelectorAll("#ordList .ordrow")].map(r => r.dataset.id));
      ok(ids[1] === "FEwhat_to_watch", `dragging Home down one row gave ${ids.join(",")}`);
      await p.click("#odOk"); await sleep(900);
      const bar = await p.evaluate(() => [...document.querySelectorAll("#stage .navbar > .ntab")].filter(e => e.offsetWidth).map(e => e.dataset.k || "you"));
      ok(bar[0] === "morphe_hide_shorts_button" && bar[1] === "morphe_hide_home_button", `the navigation bar is drawn as ${bar.join(",")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-opens-the-editors-dialog-in-the-app",
    report: "Dec 2 (Max, round 8): \"Navigation buttons order\" and \"Toolbar buttons order\" opened Morphe's own white dialog on the phone, not the redesign's",
    async run() {
      // the app hands over its rows; Morphe flags the order rows "custom" (a format of its own), like any row that opens Morphe's editor
      const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
      const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message)); await routeFonts(p);
      await p.addInitScript(() => {
        try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
        const meta = { morphe_navigation_buttons_order: { type: "string", custom: true, default: "" }, morphe_toolbar_buttons_order: { type: "string", custom: true, default: "" }, morphe_test_custom_row: { type: "string", custom: true, default: "" } };
        let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values: { morphe_navigation_buttons_order: "", morphe_toolbar_buttons_order: "", morphe_test_custom_row: "" }, version: "", meta }); } });
      });
      await p.goto(BASE + "app/index.html"); await sleep(1500);
      const r = await p.evaluate(() => ({ acts: [...__liveActions], order: PREF.morphe_navigation_buttons_order?.type, tool: PREF.morphe_toolbar_buttons_order?.type }));
      ok(r.acts.includes("morphe_test_custom_row"), `setup: a custom row of Morphe's did not become a row that opens Morphe's editor: ${JSON.stringify(r)}`);
      ok(!r.acts.some(k => /_buttons_order$/.test(k)) && r.order === "string" && r.tool === "string", `a buttons order row opens Morphe's own dialog in the app: ${JSON.stringify(r)}`);
      await p.evaluate(async () => { setPicker(false); goToSetting("morphe_navigation_buttons_order"); await new Promise(r => setTimeout(r, 1400)); });
      const b = await p.$('[data-ordbtn="morphe_navigation_buttons_order"]'); ok(!!b, "the Navigation buttons order card has no button for the editor's dialog in the app");
      await b.scrollIntoViewIfNeeded(); await b.tap(); await sleep(800);
      ok(await p.evaluate(() => document.querySelectorAll("#ordList .ordrow").length >= 4), "the editor's buttons order dialog did not open in the app");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "hide-descriptions-leave-hide-to-the-toggle",
    report: "Dec 2 (Max, round 8): \"Live streams: Hides videos that are live now in the home feed and search results\": in the clean design the toggle already says Hide, so descriptions should not repeat it",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(() => { design = "clean"; const bad = [], seen = [];
        for (const k of Object.keys(PREF)) { const raw = PREF[k].summary || ""; if (PREF[k].type !== "boolean" || PREF[k].summaryOn || PREF[k].summaryOff || !/^hides\s/i.test(raw) || !cleanOf(k)?.labels.includes("Hide")) continue; // (a toggle that reads On / Off keeps "Hides")
          const s = String(summaryFor(k) || ""); seen.push(k); if (/^(hides|shows)\s/i.test(s)) bad.push(`${shownTitle(k)}: ${s.slice(0, 60)}`); }
        return { bad, seen: seen.length, live: summaryFor("morphe_hide_live_streams"), title: shownTitle("morphe_hide_live_streams") }; });
      ok(r.seen > 10, `setup: only ${r.seen} descriptions start with Hides`);
      ok(/^Videos that are live now/.test(r.live), `Live streams reads ${JSON.stringify(r.live)}`);
      ok(!r.bad.length, `descriptions still say what the toggle says: ${r.bad.slice(0, 6).join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "channel-buttons-story-keeps-name-and-pill-apart",
    report: "Dec 2 (Max, round 8): \"Channel buttons\": the channel's name ran over the Subscribe pill in the animation on the phone (Android drew the small text at 8 px)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_channel_buttons";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200)); select(k, "list"); await new Promise(r => setTimeout(r, 2200)); }, k);
      const r = await p.evaluate(async () => {
        // Android WebView's 8 px minimum font size, as the phone drew it before 0.1.25
        document.querySelectorAll("#canvas *").forEach(e => { if ([...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim()) && parseFloat(getComputedStyle(e).fontSize) < 8) e.style.fontSize = "8px"; });
        await new Promise(r => setTimeout(r, 200));
        return [...document.querySelectorAll("#canvas .dev")].map(d => { const pill = [...d.querySelectorAll("span")].find(e => e.textContent.trim() === "Subscribe"); if (!pill) return null;
          const name = pill.closest(".tgt7, span").parentElement.closest("div[style*='display:flex']")?.querySelector("div[style*='flex:1']") || pill.parentElement.previousElementSibling;
          const P = pill.getBoundingClientRect(), N = name.getBoundingClientRect(), clips = getComputedStyle(name).overflow === "hidden";
          return { pillFits: pill.scrollWidth <= pill.clientWidth + 1, nameRight: (clips ? N.right : N.left + name.scrollWidth * (N.width / (name.offsetWidth || 1))) - P.left, shown: P.width > 1 }; }).filter(Boolean);
      });
      ok(r.length && r.some(x => x.shown), `setup: no Subscribe pill drawn: ${JSON.stringify(r)}`);
      for (const x of r.filter(x => x.shown)) ok(x.pillFits && x.nameRight <= 1, `the channel's name runs ${x.nameRight.toFixed(1)} px over the Subscribe pill (pill holds its word: ${x.pillFits})`);
      await ctx.close();
    },
  },
  {
    name: "card-growth-holds-its-corners-still",
    report: "Dec 2 (Max, round 8): opening a card from the main menu stutters; the round corners were animated, which redrew the whole screen every frame, and the menu was repainted during the growth",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { window.__kf = []; const real = Element.prototype.animate; Element.prototype.animate = function (kf, o) { if (this.classList && this.classList.contains("editor")) window.__kf.push(JSON.stringify(kf)); return real.call(this, kf, o); }; });
      await sleep(1500); // (past the menu's own fits after the page loads)
      const gid = await p.evaluate(() => groupOf("feed").id);
      await p.evaluate(() => { window.__mut = 0; window.__growing = false; new MutationObserver(ms => { ms = ms.filter(m => !(m.type === "attributes" && m.target.classList.contains("gcard"))); /* (the tapped card's own press state) */ if (document.querySelector(".editor")?._grow) ms.forEach(m => (window.__mutl ||= []).push(m.type + ":" + (m.attributeName || "") + ":" + (m.target.className || m.target.id || m.target.tagName) + ":" + String(m.oldValue ?? "").slice(0, 40))), window.__mut += ms.length; }).observe($("pickGrid"), { childList: true, subtree: true, attributes: true, attributeFilter: ["class", "style"] }); });
      const card = await p.$(`#pickGrid [data-group="${gid}"]`); await card.tap();
      const corners = await p.evaluate(async () => { await new Promise(r => setTimeout(r, 60)); return getComputedStyle(document.querySelector(".editor")).borderTopLeftRadius; });
      await sleep(1400);
      const r = await p.evaluate(() => ({ kf: window.__kf, mut: window.__mut, l: window.__mutl }));
      ok(r.kf.length, "setup: the card did not grow into its screen");
      ok(!r.kf.some(k => /border-?[Rr]adius/.test(k)), `the growth animates the round corners (redrawn every frame): ${String(r.kf.find(k => /border-?[Rr]adius/.test(k))).slice(0, 160)}`);
      ok(parseFloat(corners) > 0, `the growing screen has no round corners (${corners})`);
      ok(r.mut === 0, `the main menu was repainted ${r.mut} times while the card grew ${JSON.stringify(r.l)}`);
      await ctx.close();
    },
  },
  {
    name: "toggles-keep-their-glide-when-the-app-answers-late",
    report: "Dec 2 (Max, round 9): \"Custom playback speed menu\" and App refresh rate (Default to a rate) had no animation and no glass effect on the phone, while \"Speed change notifications\" did; only settings that unlock others were hit",
    async run() {
      for (const d of ["clean", "toggles"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        const K = "morphe_custom_speed_menu", KID = "morphe_restore_old_speed_menu";
        await p.evaluate(async ([d, K]) => { theme = "glass"; applyTheme(); glassForced = 1; glassTierApply(); design = d; setPicker(false); renderAll(); goToSetting(K); await new Promise(r => setTimeout(r, 1400)); }, [d, K]);
        // Morphe's availability for the setting it unlocks, as the app keeps it; its answer to a change comes a moment later
        await p.evaluate(KID => { __liveAvail[KID] = true; window.__mv = 0; const t0 = performance.now(); const f = () => { if (performance.now() - t0 > 1500) return;
          if (document.querySelector("#list .glayer, #list glide-layer, #list .lqhold") || [...document.querySelectorAll("#list .sw")].some(x => x._swAnim && x._swAnim.playState === "running")) window.__mv++; requestAnimationFrame(f); }; requestAnimationFrame(f); }, KID);
        const t = await p.$(`#list [data-row="${K}"] .lt7, #list [data-row="${K}"] .sw`); ok(!!t, `${d}: setup: no toggle on Custom playback speed menu`);
        await t.tap(); await sleep(90);
        await p.evaluate(KID => morpheAvailability({ [KID]: false }), KID); await sleep(1600);
        const r = await p.evaluate(([K, KID]) => ({ frames: window.__mv, val: state[K], avail: __liveAvail[KID] }), [K, KID]);
        ok(r.val === false && r.avail === false, `${d}: setup: the change or Morphe's answer did not land: ${JSON.stringify(r)}`);
        ok(r.frames >= 12, `${d}: the toggle's glide was cut off by Morphe's answer (${r.frames} frames of motion)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "top-bar-comes-back-only-from-the-preview",
    report: "Dec 2 (Max, round 9): scrolling up in the settings list no longer brings the top bar back; a swipe down on the live preview does, and a preview window that scrolls by itself takes the first swipe for the bar, the next one for itself",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 900; }); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, x, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y }] });
      const swipe = async (x, y0, dy) => { await tp("touchStart", x, y0); for (let i = 1; i <= 12; i++) { await tp("touchMove", x, y0 + dy * i / 12); await sleep(16); } await tp("touchEnd"); await sleep(700); };
      const hid = () => p.evaluate(() => $("app").classList.contains("barhidden"));
      const listY = await p.evaluate(() => Math.round($("scroller").getBoundingClientRect().bottom - 120));
      await swipe(300, listY, -240); ok(await hid(), "setup: the top bar did not hide on a swipe up in the list");
      await swipe(300, listY - 300, 160);
      const r1 = await p.evaluate(() => ({ hid: $("app").classList.contains("barhidden"), y: $("scroller").scrollTop }));
      ok(r1.y > 8, `setup: the list reached its top (${r1.y})`);
      ok(r1.hid, "scrolling up in the list brought the top bar back");
      const st = await p.evaluate(() => { const r = $("stick").getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + r.height * .4)]; });
      await swipe(st[0], st[1], 120);
      ok(!(await hid()), "a swipe down on the live preview did not bring the top bar back");
      // a window in the preview that scrolls by itself (a scene's .inner-scroll): the first swipe down brings the
      // bar, the next scrolls the window
      await p.evaluate(() => { quickSection("feed"); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 900; }); await sleep(300);
      await swipe(300, listY, -240); ok(await hid(), "setup: the top bar did not hide again");
      const w0 = await p.evaluate(() => { const w = [...document.querySelectorAll("#stick .inner-scroll")].find(e => e.scrollHeight > e.clientHeight + 40 && e.offsetHeight > 60); if (!w) return null; w.id = "__scr"; w.scrollTop = 40; const r = w.getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + Math.min(30, r.height / 4)), w.scrollTop]; });
      ok(w0, "setup: no scrolling window in the Feed preview");
      await swipe(w0[0], w0[1], 80);
      const r2 = await p.evaluate(() => ({ hid: $("app").classList.contains("barhidden"), w: $("__scr").scrollTop }));
      ok(!r2.hid, "the first swipe down on a scrolling preview window did not bring the top bar back");
      ok(r2.w === w0[2], `the first swipe down scrolled the preview window instead (${w0[2]} to ${r2.w})`);
      const w1 = await p.evaluate(() => { const r = $("__scr").getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + Math.min(30, r.height / 4))]; }); // (the bar moved it down)
      await swipe(w1[0], w1[1], 80);
      ok(await p.evaluate(() => $("__scr").scrollTop) < w0[2], "the second swipe down did not scroll the preview window");
      await ctx.close();
    },
  },
  {
    name: "glass-light-has-contrast-and-shaded-controls",
    report: "Dec 2 (Max, round 9): Glass in light mode had very poor contrast (cards, menus, separation); the tabs' shading in light mode appeared at once instead of with the glide; every toggle, pill and button in Glass should carry a shading",
    async run() {
      for (const light of [true, false]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, light });
        await p.evaluate(async light => { window.__ytDark = !light; theme = "glass"; applyTheme(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1400)); }, light);
        const r = await p.evaluate(() => {
          const rgba = c => { const m = /rgba?\(([\d.]+),\s*([\d.]+),\s*([\d.]+)(?:,\s*([\d.]+))?\)/.exec(c) || []; return m.length ? [+m[1], +m[2], +m[3], m[4] === undefined ? 1 : +m[4]] : null; };
          const drop = e => getComputedStyle(e).boxShadow.split(/,(?![^(]*\))/).some(x => !/inset/.test(x) && /px/.test(x) && !/^\s*none/.test(x));
          const els = ["#list .lt7", "#list .ctl .opt", ".tabs7 .tab7", ".appbar .iconbtn", "#list .kidbtn"].map(q => [q, document.querySelector(q)]).filter(([, e]) => e && e.offsetWidth);
          const card = document.querySelector("#list .group > .row, #list .group > .unit");
          return { lite: $("phone").classList.contains("lite"), shaded: els.map(([q, e]) => [q, drop(e)]), card: rgba(getComputedStyle(card).backgroundColor), track: rgba(getComputedStyle(document.querySelector("#list .lt7")).backgroundColor), line: rgba(getComputedStyle(document.querySelector("#phone")).getPropertyValue("--g-line")) };
        });
        const tag = light ? "light" : "dark";
        ok(r.lite === light, `${tag}: setup: the page is not in YouTube ${tag}`);
        ok(r.shaded.length >= 4 && r.shaded.every(x => x[1]), `${tag}: controls without a shading: ${JSON.stringify(r.shaded.filter(x => !x[1]).map(x => x[0]))}`);
        if (light) {
          ok(r.card && r.card[3] >= .6, `light: the setting cards are too see-through to stand off the ground: ${JSON.stringify(r.card)}`);
          ok(r.track && r.track[0] < 128 && r.track[3] >= .05, `light: toggles are not a step darker than their card: ${JSON.stringify(r.track)}`);
          ok(r.line && r.line[3] >= .12, `light: lines between settings are too faint: ${JSON.stringify(r.line)}`);
        }
        // the picked tab's shading moves with the glide: under way while the colour travels
        const t = await p.$('.tabs7 .tab7[aria-selected="false"]'); await t.tap(); await sleep(120);
        const sh = await p.evaluate(() => { const n = document.querySelector('.tabs7 .tab7[aria-selected="true"]'); const bub = n.parentElement.querySelector(":scope > .lqbub > b"); return { moving: n.getAnimations().some(a => a.playState === "running" && (a.transitionProperty === "box-shadow" || (a.effect?.getKeyframes() || []).some(k => "boxShadow" in k))) || !!(bub && n.parentElement.classList.contains("lqhold") && getComputedStyle(bub).boxShadow !== "none"), gliding: n.parentElement.classList.contains("gliding") || n.parentElement.classList.contains("lqhold") }; });
        ok(sh.moving, `${tag}: the picked tab's shading does not fade in with the glide (${JSON.stringify(sh)})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "post-image-pills-sit-under-the-post",
    report: "Dec 1 (Max, round 6): \"Download post images\": lower the black pills to the bottom, the black part of the preview",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => select("morphe_post_image_download", "list")); await sleep(2600);
      // each phone's pill is under the post's buttons (the lowest icons), not over them
      const devs = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev")].map(d => {
        const t = d.querySelector(".t7"), icons = [...d.querySelectorAll("svg")].filter(s => !s.closest(".t7, #scFinger")).map(s => s.getBoundingClientRect().bottom);
        return { pill: t && t.getBoundingClientRect().top, row: Math.max(...icons), text: t && t.textContent };
      }));
      ok(devs.length === 2 && devs.every(d => d.pill), `setup: two phones with a pill: ${JSON.stringify(devs)}`);
      ok(devs.every(d => d.pill >= d.row + 2), `a pill sits over the post: ${JSON.stringify(devs)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "flying-frame-lands-with-the-thumbnail-corners",
    report: "Dec 1 (Max, rounds 6 and 7): \"Extract video frame from\": at the end there's a stutter as the shape adjusts; the colour inside the square still shifts in the last frames",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("dearrow"); }); await sleep(1200);
      // the copy's drawn corners on its last frame against the thumbnail's: they must match, or the shape snaps
      await p.evaluate(() => {
        window.__c = []; const t0 = performance.now();
        const f = () => { document.querySelectorAll("#canvas .dev").forEach((d, n) => { const fl = [...d.children].find(c => c.style && c.style.transformOrigin === "0px 0px"), th = d.querySelector(".th8"); if (fl && th) { const cs = getComputedStyle(fl), m = new DOMMatrix(cs.transform), [rx, ry = rx] = cs.borderTopLeftRadius.split(" ").map(parseFloat); window.__c[n] = [rx * m.a, ry * m.d, parseFloat(getComputedStyle(th).borderTopLeftRadius), fl.offsetWidth - th.offsetWidth, fl.offsetHeight - th.offsetHeight]; } }); if (performance.now() - t0 < 2600) requestAnimationFrame(f); };
        requestAnimationFrame(f); select("morphe_dearrow_thumbnail_stills_time", "list");
      });
      await sleep(2800);
      const c = (await p.evaluate(() => window.__c)).filter(Boolean);
      ok(c.length, "setup: no flying copy seen");
      ok(c.every(([x, y, r]) => Math.abs(x - r) < 1 && Math.abs(y - r) < 1), `the copy's corners (x, y) end unlike the thumbnail's (r): ${JSON.stringify(c.map(a => a.map(v => +v.toFixed(1))))}`);
      // round 7: the copy draws its picture at the thumbnail's own size, so the picture doesn't shift when the thumbnail takes over
      ok(c.every(a => Math.abs(a[3]) < 1 && Math.abs(a[4]) < 1), `the copy is drawn at another size than the thumbnail (w, h px off): ${JSON.stringify(c.map(a => a.slice(3)))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "channel-search-hand-sits-low-and-little-fade",
    report: "Dec 1 (Max, round 6): \"Search within channel\": finger icon lower, less fade on the bottom",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("channel"); }); await sleep(1200);
      await p.evaluate(() => { window.__t = []; new MutationObserver(ms => ms.forEach(m => { const f = m.target; if (f.id === "scFinger" && f.classList.contains("tap") && !/\btap\b/.test(m.oldValue || "")) { const d = f.closest(".dev"), hit = d.querySelector(".chb7") || d.querySelector(".ysb7"), a = f.getBoundingClientRect(), b = hit.getBoundingClientRect(); window.__t.push({ y: (a.top - b.top) / b.height, cut: +d.dataset.cut || 44 }); } })).observe(document.body, { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); select("morphe_channel_search", "list"); });
      await sleep(1800);
      const t = await p.evaluate(() => window.__t);
      ok(t.length, "setup: the hand never tapped");
      // the hand's point on the button's lower edge (it was on its middle, the hand over the button)
      ok(t.every(x => x.y >= .8), `the hand points too high on the button (share of its height): ${JSON.stringify(t)}`);
      ok(t.every(x => x.cut <= 20), `the phone's bottom is cut and faded by ${JSON.stringify(t.map(x => x.cut))} px`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "toolbar-cards-sit-outside-the-navigation-bar-group",
    report: "Dec 1 (Max, round 6): \"Notifications button\" in Navigation says \"Toolbar\" (the top bar's card sat inside the Navigation bar group)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const rows = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].map(r => ({ k: r.dataset.row, inNav: !!r.closest('.kids[data-kids-of="morphe_hide_navigation_bar"]') })));
      const at = k => rows.findIndex(r => r.k === k);
      for (const k of ["morphe_hide_toolbar_notification_button", "morphe_hide_toolbar_create_button"]) {
        ok(at(k) >= 0, `setup: no card ${k}`);
        ok(!rows[at(k)].inNav, `${k} sits inside the Navigation bar group`);
      }
      ok(Math.abs(at("morphe_hide_toolbar_notification_button") - at("morphe_hide_toolbar_create_button")) === 1, `the top bar's Notifications and Create cards are apart: ${rows.map(r => r.k.replace("morphe_", "")).join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-pill-fits-its-buttons",
    report: "Dec 1 (Max, round 6): \"Navigation buttons order\": make the pill not as long, the empty space makes it look awkward",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const g = await p.evaluate(() => [...document.querySelectorAll("[data-ordbtn]")].map(b => { const ic = b.querySelector(".ordic").getBoundingClientRect(), h = b.querySelector(":scope > svg").getBoundingClientRect(); return { k: b.dataset.ordbtn, space: Math.round(h.left - ic.right) }; }));
      ok(g.length >= 1, "setup: no order card");
      // the handle comes right after the buttons, not at the far end of a full-width pill
      ok(g.every(x => x.space <= 20), `empty space inside the pill (px): ${JSON.stringify(g)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "post-buttons-fit-inside-the-post",
    report: "Dec 1 (Max, round 7): \"Download post images\": the preview's items are not centred (Share ran past the phone's edge)",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => select("morphe_post_image_download", "list")); await sleep(2400);
      // every button of the post's row sits within the post's width (the image above sets it)
      const g = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev")].map(d => {
        const img = [...d.querySelectorAll(".pg7 div")].find(e => e.style.height === "38px").getBoundingClientRect();
        const row = [...d.querySelectorAll(".pg7 span")].filter(s => s.style.borderRadius === "5px").map(s => s.getBoundingClientRect());
        return { l: Math.round(Math.min(...row.map(r => r.left)) - img.left), r: Math.round(img.right - Math.max(...row.map(r => r.right))), n: row.length };
      }));
      ok(g.length === 2 && g[1].n === 5, `setup: ${JSON.stringify(g)}`);
      ok(g.every(x => x.l >= -1 && x.r >= -1 && Math.abs(x.l - x.r) <= 2), `the row is not lined up with the post (px left, right): ${JSON.stringify(g)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-disable-button-asks-and-turns-the-editor-off",
    report: "Dec 1 (Max, round 7): \"Disable redesign\" button on 0.1.23 is not working, I press and nothing happens",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { window.__off = 0; window.MorpheApp = Object.assign(window.MorpheApp || {}, { disableEditor() { window.__off++; } }); setPicker(true); }); await sleep(900);
      await p.click("#barOff"); await sleep(500);
      const asked = await p.evaluate(() => !!document.querySelector("#dlgBox [data-dlg-ok]") && /Disable/.test($("dlgBox").textContent));
      ok(asked, "pressing Disable opened no dialog");
      if (asked) { await p.click("#dlgBox [data-dlg-ok]"); await sleep(400); }
      ok(await p.evaluate(() => window.__off === 1), "confirming did not turn the editor off");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "reset-buttons-do-nothing-when-nothing-to-reset",
    report: "Dec 1 (Max, round 7): when any reset button is pressed with nothing to reset (already default), no popup and the button does nothing; Navigation buttons order and Toolbar buttons order Reset red as in other menus",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      // the top bar's Reset with every setting at its default: no popup, no message
      const top = await p.evaluate(async () => { $("btnReset").disabled = false; $("btnReset").click(); await new Promise(r => setTimeout(r, 400)); return { dlg: $("dlg").classList.contains("open"), snack: ($("snack")?.classList.contains("show") || false) }; });
      ok(!top.dlg && !top.snack, `Reset with nothing to reset still answered: ${JSON.stringify(top)}`);
      // the order dialog: Reset greyed out (and red) at Morphe's order, live once a button is moved
      const ord = await p.evaluate(async () => { orderDialog("morphe_navigation_buttons_order"); await new Promise(r => setTimeout(r, 500)); const b = $("odReset"), red = getComputedStyle(b).color;
        const l = $("ordList"); l.insertBefore(l.children[1], l.children[0]); l.dispatchEvent(new Event("ordmoved")); const after = b.disabled; closeDialog(); return { dis: b.disabled, before: true, red, neg: b.classList.contains("neg"), after }; });
      ok(ord.neg && /^rgb\((1[5-9]\d|2\d\d),/.test(ord.red), `the order dialog's Reset is not red: ${JSON.stringify(ord)}`);
      ok(!ord.after, `Reset stayed greyed out after a button was moved: ${JSON.stringify(ord)}`);
      const ord0 = await p.evaluate(async () => { orderDialog("morphe_toolbar_buttons_order"); await new Promise(r => setTimeout(r, 500)); const d = $("odReset").disabled; closeDialog(); return d; });
      ok(ord0, "the order dialog's Reset can be pressed with the buttons in Morphe's order");
      // a text dialog's Default: greyed out while the field holds the default
      const k = "morphe_aislist_submit_username";
      const txt = await p.evaluate(async k => { setPref(k, defaults[k]); textDialog(k); await new Promise(r => setTimeout(r, 400)); const b = $("dtDef"); if (!b) return null; const d0 = b.disabled; const f = $("dText"); f.value += "x"; f.dispatchEvent(new Event("input")); const d1 = b.disabled; closeDialog(); return { d0, d1 }; }, k);
      ok(txt && txt.d0 && !txt.d1, `the text dialog's Default does not follow the field: ${JSON.stringify(txt)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "option-pills-glide-on-a-busy-phone",
    report: "Dec 2 (Max, round 8): certain toggles have no animation at all, glass or not, like \"Left swipe gesture\", \"Fullscreen video scale\"",
    async run() {
      // (the phone is slower than this computer: at 6x CPU the redraw after a press took over 400 ms, and the glide
      // gave up waiting for it)
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p); const out = {};
      for (const k of ["morphe_swipe_left_zone", "morphe_fullscreen_video_scale"]) {
        await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500)); document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400)); }, k);
        await cdp.send("Emulation.setCPUThrottlingRate", { rate: 6 });
        out[k] = await p.evaluate(k => {
          const o = document.querySelector(`#list .opt[data-set="${k}"]:not([aria-pressed="true"])`); if (!o) return { none: true };
          const t0 = performance.now(), before = state[k]; ensureMod(); optSnap(o); setPref(k, coerce(k, o.dataset.val)); afterChange(k, before); const ms = Math.round(performance.now() - t0); optGlide();
          const g = document.querySelector(`#list .opt[data-set="${k}"]`)?.closest(".optgrid"); return { ms, glide: !!(g && g._glide) };
        }, k);
        await cdp.send("Emulation.setCPUThrottlingRate", { rate: 1 }); await sleep(800);
      }
      for (const [k, r] of Object.entries(out)) ok(r.glide, `${k}: the pick did not glide after a slow redraw: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "controls-tray-pill-does-not-light-up-the-whole-preview",
    report: "Dec 2 (Max, round 8): in Player > Controls, pressing the little UI icon that enlarges into its list conflicts with the whole live preview green outline; not the press area, some kind of bug",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1200)); select("morphe_hide_player_control_buttons_background", "list"); await new Promise(r => setTimeout(r, 1200));
        window.__fl = 0; new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) window.__fl++; }).observe(document.getElementById("app"), { attributes: true, attributeFilter: ["class"], subtree: true }); });
      const xy = await p.evaluate(() => { const b = document.querySelector("#stage [data-tray]"); if (!b) return null; const q = b.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; });
      ok(xy, "setup: no tray pill in the Controls preview");
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(700);
      const r = await p.evaluate(() => ({ tray: trayOpen, flashes: window.__fl }));
      ok(r.tray, `the tray pill did not open the tray: ${JSON.stringify(r)}`);
      ok(r.flashes === 0, `opening the tray lit up the preview (${r.flashes} flashes)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-morphe-settings-are-tagged-new-and-say-preview-unsupported",
    report: "Dec 2 (Max, round 8): \"Feed card layout\" offers 2 more toggles on the phone; new things not processed yet must get their position and pressing must show a clear large toast on the live preview \"Preview unsupported yet\". Dec 2 01:26: update to 2.5.0-dev.8 and add a green \"new\" tag to the brand new settings or toggles",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        const out = { src: CAT.source, since: CAT.newSince && CAT.newSince.keys.length };
        setPicker(false); quickSection("feed"); await new Promise(r => setTimeout(r, 1200));
        const tags = [...document.querySelectorAll("#list .tag.new")];
        out.valTags = tags.filter(t => t.closest(".opt")).map(t => t.closest(".opt").dataset.val);
        out.rowTags = tags.filter(t => !t.closest(".opt")).map(t => t.closest("[data-row]").dataset.row);
        out.green = tags[0] ? getComputedStyle(tags[0]).color === getComputedStyle(document.body).getPropertyValue("--m-success").trim() || /rgb\(14[0-9], 2[01][0-9], 1[34][0-9]\)/.test(getComputedStyle(tags[0]).color) : false;
        const toast = () => { const t = document.querySelector(".pvtoast"); return !!t && t.classList.contains("show") && t.textContent; };
        const o = document.querySelector('#list .opt[data-set="morphe_feed_card_layout"][data-val="CARDS_WITH_AVATAR_GLOW"]'); o.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        let fl = 0; const mo = new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) fl++; }); mo.observe($("app"), { attributes: true, attributeFilter: ["class"], subtree: true });
        o.click(); await new Promise(r => setTimeout(r, 300)); out.valueToast = toast(); out.valueFlash = fl;
        mo.disconnect(); await new Promise(r => setTimeout(r, 2600)); // (the toast has gone)
        // (a new setting that has an animation of its own shows it instead: 23b9aa9)
        const rk = out.rowTags.find(k => parentsOk(k) && !SCN[k] && !A[k] && document.querySelector(`#list [data-row="${k}"]`)?.offsetParent); out.rowKey = rk;
        document.querySelector(`#list [data-row="${rk}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 500));
        return out;
      });
      // a finger's tap on the new setting's title
      const xy = await p.evaluate(k => { const b = document.querySelector(`#list [data-row="${k}"] .ttl`).getBoundingClientRect(); window.__fl = 0; new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) window.__fl++; }).observe($("app"), { attributes: true, attributeFilter: ["class"], subtree: true }); return [b.x + 12, b.y + b.height / 2]; }, r.rowKey);
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(300);
      Object.assign(r, await p.evaluate(() => { const t = document.querySelector(".pvtoast"); return { rowToast: !!t && t.classList.contains("show") && t.textContent, rowFlash: window.__fl, rowSel: selected }; }));

      ok(/morphe-patches@/.test(r.src) && !/ff240eb/.test(r.src) && r.since > 50, `the settings list is not Morphe 2.5.0-dev.8 or newer with its new settings listed: ${JSON.stringify(r).slice(0, 200)}`);
      ok(["CARDS_WITH_AVATAR_GLOW", "CARDS_WITH_ACTION_BUTTONS_AND_AVATAR_GLOW"].every(v => r.valTags.includes(v)), `Feed card layout's new choices carry no New tag: ${r.valTags}`);
      ok(r.rowTags.length > 0 && r.green, `new Home feed settings carry no green New tag: ${JSON.stringify(r.rowTags)} green=${r.green}`);
      ok(r.valueToast === "Preview unsupported yet" && r.rowToast === "Preview unsupported yet", `pressing a new choice or setting did not say "Preview unsupported yet": ${r.valueToast} / ${r.rowToast} (${r.rowKey}, ${r.rowSel})`);
      ok(!r.valueFlash && !r.rowFlash, `pressing a new choice or setting flashed the preview: ${r.valueFlash} / ${r.rowFlash}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tag-keeps-the-choice-name-centred",
    report: "Dec 2 (Max, round 10): \"Auto captions visibility\" a) \"default\" text is not centered to the pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        const out = [];
        for (const k of ["morphe_auto_captions_style", "morphe_feed_card_layout"]) {
          setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
          for (const b of document.querySelectorAll(`#list .opt[data-set="${k}"]`)) {
            const tag = b.querySelector(".tag.new"); if (!tag || !b.offsetWidth) continue;
            const rg = document.createRange(); rg.selectNodeContents(b.querySelector(".ol").firstChild);
            const t = rg.getBoundingClientRect(), br = b.getBoundingClientRect(), tr = tag.getBoundingClientRect();
            out.push({ k, v: b.dataset.val, off: Math.round(((t.left + t.right) / 2 - (br.left + br.right) / 2) * 10) / 10, tagIn: tr.left >= br.left && tr.right <= br.right && tr.bottom <= br.bottom + .5 });
          }
        }
        return out;
      });
      ok(r.some(x => x.v === "DEFAULT") && r.length >= 3, `no new choices found: ${JSON.stringify(r)}`);
      const bad = r.filter(x => Math.abs(x.off) > 1.5 || !x.tagIn);
      ok(!bad.length, `a new choice's name is not centred in its pill, or its New tag leaves the pill: ${JSON.stringify(bad)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "unsupported-toast-leaves-when-a-drawn-choice-is-picked",
    report: "Dec 2 (Max, round 10): \"Auto captions visibility\" b) switching from \"default\" to any other pill does not destroy the \"preview not supported yet\" warning pill, it just stays on screen, covering an existing animation",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_auto_captions_style";
      await p.evaluate(async k => { SCN_KNOWS[k]?.delete("DEFAULT"); ensureMod(); setPref(k, "BOTH_ENABLED"); commit(); setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
        document.querySelector(`#list .opt[data-set="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400)); }, k);
      const tap = async v => { const xy = await p.evaluate(([k, v]) => { const b = document.querySelector(`#list .opt[data-set="${k}"][data-val="${v}"]`).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; }, [k, v]); await p.touchscreen.tap(xy[0], xy[1]); };
      const shown = () => p.evaluate(() => { const t = document.querySelector(".pvtoast"); return !!t && t.classList.contains("show"); });
      await tap("DEFAULT"); await sleep(400); const onDefault = await shown();
      await tap("BOTH_DISABLED"); await sleep(150); const afterOther = await shown();
      await tap("DEFAULT"); await sleep(400); const again = await shown();
      await tap("WITH_VOLUME_ONLY"); await sleep(150); const afterThird = await shown();
      // Dec 2 (Max, round 13): "if it's centered aka known, why does it show the unsupported then...support it": its
      // story draws Default, so it says nothing (above, the story was told it does not know it, as before)
      await p.evaluate(k => SCN_KNOWS[k].add("DEFAULT"), k);
      await tap("DEFAULT"); await sleep(400); const known = await shown();
      ok(onDefault && again, `picking a new choice no story draws did not say "Preview unsupported yet": ${onDefault} ${again}`);
      ok(!known, `Auto captions visibility's Default is drawn, yet says "Preview unsupported yet"`);
      ok(!afterOther && !afterThird, `the "Preview unsupported yet" toast stayed over the preview after picking a choice that has a picture: ${afterOther} ${afterThird}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "number-wheels-follow-the-value-while-they-turn",
    report: "Dec 2 (Max, round 10): \"Tap and hold playback speed\" I tested and it does not update live on value change, user must accept first. not intended. this applies to any such global instances, perform a pass",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const out = {};
      for (const k of ["morphe_speed_tap_and_hold", "morphe_quick_actions_top_margin"]) {
        out[k] = await p.evaluate(async k => {
          closeDialog(); ensureMod(); setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
          const el = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!el) return { missing: true };
          el.scrollIntoView({ block: "center" }); select(k, "list"); await new Promise(r => setTimeout(r, 1500));
          const src = el.parentElement.querySelector(".wsrc"), r = { type: src.type, start: scPlaying };
          // a finger turning it: the hidden input takes each value (input), and rests later (change)
          el._turning = true; const p0 = Math.round(Number(el.dataset.pos)); for (let i = 1; i <= 20; i++) wheelSet(el, p0 + i, false);
          await new Promise(r => setTimeout(r, 400)); r.value = state[k]; r.turning = scPlaying;
          el._turning = false; wheelSet(el, p0 + 20, true); return r;
        }, k);
      }
      const t = out.morphe_speed_tap_and_hold;
      ok(t && t.type === "number", `setup: Tap and hold playback speed's wheel is not open-ended: ${JSON.stringify(t)}`);
      for (const [k, r] of Object.entries(out)) {
        if (r.missing) continue;
        ok(String(r.turning).includes(JSON.stringify(r.value)), `${k} (${r.type} wheel): the comparison did not follow the wheel while it turned: value ${r.value}, comparison ${r.turning}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dialog-values-show-in-the-preview-while-edited",
    report: "Dec 2 (Max, round 10): \"Tap and hold playback speed\" ... does not update live on value change, user must accept first. not intended. this applies to any such global instances, perform a pass",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        const o = {}, k = "morphe_navigation_buttons_order", wait = ms => new Promise(r => setTimeout(r, ms));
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
      const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
      const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message)); await routeFonts(p);
      await p.addInitScript(() => {
        try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
        const found = JSON.stringify([{ title: "General" }, { parent: "General", title: "Playback in feeds" }, { title: "Data saving" }, { title: "Captions" }]);
        const nav = JSON.stringify([{ id: "FEwhat_to_watch", label: "Home" }, { id: "FEshorts", label: "Shorts" }]);
        const meta = { morphe_settings_menu_filter: { type: "action", available: true, title: "Settings menu filter", screenTitle: "General" }, morphe_settings_menu_filter_strings: { type: "string", default: "" } };
        let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values: { morphe_settings_menu_filter_strings: "", morphe_settings_menu_filter_discovered: found, morphe_navigation_buttons_discovered: nav }, version: "", meta }); } });
      });
      await p.goto(BASE + "app/index.html"); await sleep(1500);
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
      const xy = await p.evaluate(() => { liquidMaps.clear(); const r = document.querySelector('#tabs [data-tab="misc"]').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      // every frame: are words under the glass handed to the copy while a lens picture is still being decoded?
      await p.evaluate(() => { window.__lw = { frames: 0, early: 0, swapped: 0 }; const f = () => { const w = window.__lw; w.frames++; const sw = !!document.querySelector(".lensing > .lensin"); if (sw) { w.swapped++; const s = [...liquidSessions][0]; if (s && s.maps && !s.maps.ready) w.early++; } if (w.frames < 60) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(1300);
      const r = await p.evaluate(() => window.__lw);
      ok(r.swapped > 0, `setup: the glass lens never took over the tab words: ${JSON.stringify(r)}`);
      ok(r.early === 0, `the tab words were handed to the glass copy before its lens picture was ready (they vanish for a frame on a phone): ${JSON.stringify(r)}`);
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
      await p.evaluate(() => { window.__lq = { land: null, t0: 0 }; const orig = liquidLand; window.liquidLand = s => { if (s.kind.name === "switch" && !__lq.land) { const b = s.bub.getBoundingClientRect(), f = s.box.querySelector(":scope > i").getBoundingClientRect(); __lq.land = { at: performance.now() - __lq.t0, d: Math.max(Math.abs(b.left - f.left), Math.abs(b.width - f.width)), min: s.minX, max: s.maxX, cw: s.box.clientWidth, ss: s.ss }; } orig(s); }; });
      const before = await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .lt7`).dataset.at, K);
      const aim = await p.evaluate(([K, xy]) => { const h = document.elementFromPoint(xy[0], xy[1]); return h ? h.tagName + " " + h.className + " " + h.id + " " + (h.closest(".lt7") ? h.closest("[data-row]")?.dataset.row : "-") + " " + h.outerHTML.slice(0, 80) : null; }, [K, xy]);
      ok(aim && aim.includes(` ${K} `), `setup: the press would miss the toggle: ${aim}`);
      await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await p.evaluate(() => { __lq.t0 = performance.now(); }); await sleep(80); await p.mouse.up();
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
      const g = await p.evaluate(() => ({ searching: $("app").classList.contains("searching"), glass: document.querySelectorAll(".appbar .lqbub, .appbar .lqcopy, .appbar .lenscopy").length }));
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
      const glass = () => p.evaluate(() => { const s = [...liquidSessions][0]; if (!s) return null; const bb = s.bub.getBoundingClientRect(), xb = s.box.getBoundingClientRect(), d = s.filter ? s.filter.d.map(e => +e.getAttribute("scale")) : [];
        return { kind: s.kind.name, p: s.p, fill: +getComputedStyle(s.bub.firstChild).opacity, grow: bb.width - xb.width, hgrow: bb.height - xb.height, d }; });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1800)); });
      // the tab pill, held
      const t = await at("#tabs .tab7[aria-selected=true]"); ok(t, "setup: no picked tab");
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: t[0], y: t[1] }] }); await sleep(320);
      const tab = await glass();
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(1200);
      ok(tab && tab.kind === "tabs" && tab.p > .9, `setup: no pressed glass on the tabs: ${JSON.stringify(tab)}`);
      ok(tab.fill <= .3, `the moving tab pill is still mostly white (${tab.fill.toFixed(2)} of its fill)`);
      ok(tab.d.length === 3 && (tab.d[2] - tab.d[1]) / tab.d[1] < .38, `the colour split is not 10 % weaker: ${JSON.stringify(tab.d)}`);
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
      const K = "morphe_niconico_comments";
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
        const out = {};
        for (const sec of ["feed", "look", "behaviour"]) {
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
        const keys = Object.keys(PREF).filter(isNewKey), before = Object.fromEntries(keys.map(k => [k, sectionOf(k)]));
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
    name: "toggles-in-areas-hang-on-a-tree-line-at-the-usual-size",
    report: "Dec 2 (Max, round 11): Why does channel page list sub settings like \"top area\" a) without the tree-like separation like \"explore button\" and b) the toggles in \"channel page\" are not the same size/dimension as the ones in \"explore menu\". this change is global.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await sleep(800);
      const r = await p.evaluate(async () => {
        const sizes = new Set(), lines = [];
        for (const s of SECTIONS.filter(s => !s.keys)) {
          setPicker(false); quickSection(s.id); await new Promise(r => setTimeout(r, 200));
          document.querySelectorAll("#list .kids").forEach(k => k.classList.add("open"));
          document.querySelectorAll("#list .lt7").forEach(e => { if (e.offsetWidth) sizes.add(`${e.offsetHeight}/${getComputedStyle(e).fontSize}/${s.id}/${e.closest(".duo2, .lch2") ? "two" : "one"}`); });
          document.querySelectorAll("#list .shared[data-area] > .kin").forEach(g => { const b = getComputedStyle(g, "::before"); if (b.content === "none" || parseFloat(b.width) < 1) lines.push(s.id + ": " + g.parentNode.dataset.area); });
        }
        const by = {}; sizes.forEach(x => { const [h, f] = x.split("/"); (by[h + "/" + f] ||= []).push(x); });
        return { kinds: Object.keys(by), sample: Object.values(by).map(v => v.slice(0, 3)), lines };
      });
      ok(r.kinds.length === 1, `toggles of different sizes on the list: ${JSON.stringify(r.sample)}`);
      ok(!r.lines.length, `area boxes without the tree line: ${r.lines.join(", ")}`);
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
          const devs = [...document.querySelectorAll("#canvas .dev")];
          out[k] = { scn: !!SCN[k], toast: !!document.querySelector(".pvtoast.show"), devs: devs.length,
            bars: devs.map(d => { const m = d.querySelector(".mb7"); if (!m) return null; const a = m.getBoundingClientRect(), b = d.getBoundingClientRect(); return Math.round(a.left - b.left - d.clientLeft); }),
            mini: devs.map(d => { const m = d.querySelector(".rs7"); return !!m && getComputedStyle(m).opacity > .9; }) };
        }
        return out;
      });
      const d = r.morphe_miniplayer_docked, c = r.morphe_miniplayer_restore_session;
      ok(d.scn && !d.toast && d.devs === 2, `Docked miniplayer has no animation: ${JSON.stringify(d)}`);
      ok(d.bars[0] >= d.bars[1] + 5, `Docked miniplayer: Off should float off the sides, On sit against them: ${JSON.stringify(d.bars)}`);
      ok(c.scn && !c.toast && c.devs === 2, `Continue watching on startup has no animation: ${JSON.stringify(c)}`);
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
        const off = CAT.preferences.filter(q => inVersion(q.key) && q.type !== "screen" && q.subScreen && !named.has(q.screen + "/" + q.subScreen) && rootOf(q.screen) && !A[q.key] && sectionOf(q.key) !== rootOf(q.screen)).map(q => q.key);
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
        const c = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev")].map(d => d.classList.contains("ctop7") && +d.dataset.cut > 60));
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
      const K = "morphe_theme_color_dark";
      await p.evaluate(async K => { setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1200)); }, K);
      const sample = p.evaluate(async K => {
        const t0 = performance.now(); let to = null;
        while (!to && performance.now() - t0 < 3000) { await new Promise(r => requestAnimationFrame(r)); to = document.querySelector(`#list [data-row="${K}"] .ctl .opt[data-val="MATERIAL_YOU_PURE_BLACK"][aria-pressed="true"]`); }
        if (!to) return { err: "the tapped pill was not picked" };
        const opts = [...to.parentElement.querySelectorAll(".opt")];
        const plain = opts.find(o => o !== to && o.getAttribute("aria-pressed") !== "true" && !o.classList.contains("def")), out = [];
        for (let i = 0; i < 4; i++) { out.push([getComputedStyle(to).color, getComputedStyle(plain).color]); await new Promise(r => requestAnimationFrame(r)); }
        await new Promise(r => setTimeout(r, 900));
        return { early: out, end: [getComputedStyle(to).color, getComputedStyle(plain).color] };
      }, K);
      await p.locator(`#list [data-row="${K}"] .ctl .opt[data-val="MATERIAL_YOU_PURE_BLACK"]`).click({ force: true });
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
        setPref("morphe_splash_screen_duration", 2400); setPref(K, "RIVE_GLOW_MORPHE");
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
        for (const [K, sel] of [["morphe_hide_status_bar_tabletop", ".lo7"], ["morphe_gradient_loading_screen", ".app7"], ["morphe_fix_status_bar_layout", ".wp7"], ["morphe_theme_color_change_foreground", ".yu7"]]) {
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
      for (const [k, v] of Object.entries(r)) ok(v === 2, `${k}: its comparison does not move on both phones (${v})`);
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
        window.__ytDark = false; applyAppColors();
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
        window.__ytDark = undefined; applyAppColors();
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
        out.shown = [...document.querySelectorAll("#canvas .dev")].map(d => [...d.querySelectorAll(".new7, .old7")].filter(e => +getComputedStyle(e).opacity > .5).map(e => e.dataset.icon).join(","));
        out.playBg = (document.querySelector('#canvas [data-icon="PLAY_BLACK"] rect') || {}).getAttribute?.("fill");
        // Match app icon takes the App icon's glyph; YouTube's own icons keep YouTube's
        out.follow = ["BLACK", "PLAY", "YOUTUBE_ICON3"].map(a => { setPref("morphe_custom_branding_icon", a); return notifGlyphOf("FOLLOW"); });
        // Ungroup notifications: one row a video, On
        for (const on of [false, true]) { setPref("morphe_ungroup_notifications", on); await moves("morphe_ungroup_notifications"); out["rows" + on] = [...document.querySelectorAll("#canvas .dev")].map(d => [...d.querySelectorAll(".nr7")].filter(e => /Fjord/.test(e.textContent)).length); }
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
        const sides = [...document.querySelectorAll("#canvas .dev")];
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
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => { const up = d.querySelector(".hu7"), lo = d.querySelector(".lo7"); if (!up || !lo) return null;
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
        const read = () => [...document.querySelectorAll("#canvas .dev")].map(d => ({ bars: [...d.querySelectorAll(".sr7 .sp7")].map(e => Math.round(e.getBoundingClientRect().width)), subs: [...d.querySelectorAll(".sr7 .se7")].map(e => e.textContent) }));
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
  {
    name: "series-nav-button-off-shows-a-red-x-in-its-place",
    report: "Dec 2 (Max, round 14): \"Series in navigation bar\" hide should just show a red X mark where it would be, not opening something else.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_series_tracker_show_navigation_button"; setPref("morphe_series_tracker", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 2200));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => { const x = d.querySelector(".x7"), slot = d.querySelector(".sn7"); let at = false;
          if (x && slot) { const a = x.getBoundingClientRect(), b = slot.getBoundingClientRect(); at = Math.abs((a.left + a.right) / 2 - (b.left + b.right) / 2) < 3; }
          const pg = d.querySelector(".pg2"); return { x: !!x, at, opened: !!pg && +getComputedStyle(pg).opacity > .5 }; });
        stopScenario(); return { out, vals: duoValues(k).map(v => v[0]) };
      });
      const off = r.vals.findIndex(v => v === false), on = 1 - off;
      ok(r.out[off].x && r.out[off].at && !r.out[off].opened, `Off should mark the Series button's place with a red X and open nothing: ${JSON.stringify(r)}`);
      ok(!r.out[on].x && r.out[on].opened, `On should open the Series page: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-setting-morphe-names-after-one-of-its-any-parents-sits-under-it",
    report: "Dec 2 (Max, round 14): \"Use on any external display\" depends on \"Automotive layout on car displays\", so why is it not under it as a child setting. ... patch it so something similar doesn't happen in the future with new settings.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => {
        // every setting with several "any" parents whose key extends one of theirs hangs under that one
        const named = Object.keys(PREF).filter(k => { const a = (PREF[k].parents || []).filter(x => x.mode === "any").map(x => x.key); return a.length > 1 && a.some(x => k.startsWith(x + "_")); });
        const wrong = named.filter(k => !k.startsWith(DIRECT_PARENT[k] + "_")).map(k => k + " under " + DIRECT_PARENT[k]);
        const car = "morphe_change_form_factor_car_display_any";
        setPref("morphe_change_form_factor_car_display", false); setPref("morphe_change_form_factor_car_display_hide_navigation_bar", false);
        const need = shortNeed(car);
        setPref("morphe_change_form_factor_car_display_hide_navigation_bar", true); const ok2 = parentsOk(car) && kidVisible(car);
        setPref("morphe_change_form_factor_car_display_hide_navigation_bar", false);
        return { named, wrong, parent: DIRECT_PARENT[car], need, ok2, keywords: DIRECT_PARENT.morphe_hide_keyword_content_phrases || null };
      });
      ok(r.named.length >= 2 && !r.wrong.length, `settings Morphe names after a parent are not under it: ${JSON.stringify(r)}`);
      ok(r.parent === "morphe_change_form_factor_car_display", `Use on any external display is not under Automotive layout on car displays: ${JSON.stringify(r)}`);
      ok(/Automotive layout/.test(r.need) && /Auto-hide navigation bar/.test(r.need) && / or /.test(r.need), `its lock should name both settings that unlock it: ${r.need}`);
      ok(r.ok2, `the other parent alone should still unlock it, and it should show: ${JSON.stringify(r)}`);
      ok(r.keywords === null, `Keywords to hide (several equal parents) should still hang under none of them: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-miniplayer-lock-names-both-minimal-bars-and-its-popup-offers-them",
    report: "Dec 2 (Max, round 14): \"Glass miniplayer\" clearly depends also on \"minimal 2\" or \"minimal\" being selected. a) the yellow text says only \"minimal 2\" is needed. b) the pop up window should show the \"minimal\" or \"minimal 2\" options, on top of the \"glass navigation bar\". c) ... in the pop up window, there's no spacing between \"glass navigation bar\" pill and \"done\" pill.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_glass"; setPref("morphe_miniplayer_type", "MODERN_4"); setPref("morphe_navigation_bar_glass", false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200)); stopScenario();
        const need = shortNeed(k), g = document.querySelector(`[data-row="${k}"] [data-goto]`); if (!g) return { need, none: true };
        g.click(); await new Promise(r => setTimeout(r, 900));
        const box = $("dlgBox"), rows = [...box.querySelectorAll(".dlglist [data-row]")].map(e => e.dataset.row), list = box.querySelector(".dlglist"), acts = box.querySelector(".acts"), done = box.querySelector("#dDone");
        const gap = Math.round(done.getBoundingClientRect().top - list.getBoundingClientRect().bottom), minis = [...box.querySelectorAll('[data-set="morphe_miniplayer_type"]')].map(e => e.textContent.trim());
        closeDialog(); return { need, rows, gap, minis };
      });
      ok(/“Minimal”/.test(r.need) && /“Minimal 2”/.test(r.need), `the lock should name Minimal and Minimal 2: ${r.need}`);
      ok(r.rows && r.rows[0] === "morphe_miniplayer_type" && r.rows.includes("morphe_navigation_bar_glass"), `the popup should offer Miniplayer type first, then the glass navigation bar: ${JSON.stringify(r)}`);
      ok(r.minis.includes("Minimal") && r.minis.includes("Minimal 2"), `the popup should show Minimal and Minimal 2: ${JSON.stringify(r)}`);
      ok(r.gap >= 10, `Done should not touch the settings above it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "any-external-display-story-is-a-monitor-plugged-into-the-phone",
    report: "Dec 2 (Max, round 14): \"Use on any external display\" this animation is not right.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_change_form_factor_car_display_any"; setPref("morphe_change_form_factor_car_display", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 1400));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => ({ monitor: !!d.querySelector(".scr7"), phone: !!d.querySelector(".mph7"), lit: +getComputedStyle(d.querySelector(".cs7")).opacity, auto: !!d.querySelector(".scr7 .cpg7 b") && /Home/.test(d.querySelector(".scr7 .cpg7").textContent.slice(0, 8)) }));
        stopScenario(); return { out, vals: duoValues(k).map(v => v[0]) };
      });
      const off = r.vals.findIndex(v => v === false), on = 1 - off;
      ok(r.out.every(x => x.monitor && x.phone && x.lit > .9), `both sides should be a monitor on a cable from the phone, lit: ${JSON.stringify(r)}`);
      ok(r.out[on].auto && !r.out[off].auto, `On should give the monitor the automotive layout, Off the phone layout: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-player-only-phone-keeps-its-cut-when-a-wheel-redraws-it",
    report: "Dec 2 (Max, round 14): Comment font size in portrait, Travel duration, Display area: in portrait they still shift their fade a bit when scrolling the wheel. (PC emulator: each redraw showed the phones whole, then the cut slid back over 0.5 s.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = {};
        for (const k of ["morphe_niconico_comments_portrait_font_size", "morphe_niconico_comments_portrait_display_area"]) {
          ["morphe_niconico_comments", "morphe_niconico_comments_portrait", "morphe_niconico_comments_separate_portrait"].forEach(x => setPref(x, true)); renderAll();
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list"); await new Promise(r => setTimeout(r, 1200));
          const cuts = () => [...document.querySelectorAll("#canvas .dev.crop7")].map(d => parseFloat(getComputedStyle(d).getPropertyValue("--cut7")) || 0);
          const before = cuts(), seen = [];
          for (const step of [1, 2, 3]) {
            const was = V(k), e = PREF[k]; setPref(k, (+was || 0) + step * (k.endsWith("font_size") ? 1 : -5)); liveScenario(k, was);
            for (let f = 0; f < 12; f++) { await new Promise(r => requestAnimationFrame(r)); seen.push(...cuts()); }
          }
          out[k] = { before, seen, phones: document.querySelectorAll("#canvas .dev.crop7").length };
          stopScenario(); setPref(k, defaults[k]);
        }
        return out;
      });
      for (const [k, v] of Object.entries(r)) {
        ok(v.phones > 0 && v.before.every(c => c > 40), `${k}: its phones should be cut under the player: ${JSON.stringify(v)}`);
        const low = Math.min(...v.seen);
        ok(low >= Math.min(...v.before) - 1, `${k}: a wheel step redraws the phones and their cut should stay put, not grow back from nothing (lowest cut seen ${low} px, settled ${Math.min(...v.before)} px)`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-list-keeps-its-columns-while-its-lock-opens",
    report: "Dec 2 (Max, round 14): Comments carousel filter: there is a glitch when toggling it on, the toggle animation restarts or there's a weird effect mid animation. Channel tab filter doesn't have it. (PC emulator: under the opening doors the names fell back to equal columns, \"Community\" cut short, and jumped back once the lock had gone.)",
    async run() {
      const { p, ctx, errors } = await open("index.html", { touch: true });
      const k = "morphe_hide_comments_carousel_filter_strings", par = "morphe_hide_comments_carousel";
      const pos = await p.evaluate(async ([k, par]) => {
        theme = "glass"; applyTheme(); setPref(par, false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
        const row = document.querySelector(`[data-row="${par}"]`), s = row.querySelector(".lt7, .sw"); s.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        const b = s.getBoundingClientRect(); return { x: b.x + b.width * .7, y: b.y + b.height / 2 };
      }, [k, par]);
      // (Glass: its doors hold copies of the names; and the list is laid out again mid-opening, as the app's answer does)
      await p.evaluate(k => { window.__cols = []; const t0 = performance.now(); let fitted = false; const loop = () => { const g = document.querySelector(`[data-row="${k}"] .ctl.lch2`); if (g) { window.__cols.push([Math.round(performance.now() - t0), g.style.gridTemplateColumns, !!g.querySelector(".lk7")]); if (!fitted && g.querySelector(".lkcopy")) { fitted = true; fitLines(document.getElementById("list")); } } if (performance.now() - t0 < 2600) requestAnimationFrame(loop); }; loop(); }, k);
      await p.touchscreen.tap(pos.x, pos.y);
      await new Promise(r => setTimeout(r, 2900));
      const cols = await p.evaluate(() => window.__cols);
      const end = cols[cols.length - 1], locked = cols.filter(c => c[2]);
      ok(end && end[1], `the carousel filter's names should end in their own (unequal) columns: ${JSON.stringify(end)}`);
      ok(locked.length > 3, `the lock should have been seen opening: ${locked.length} frames`);
      const changed = [...new Set(cols.filter(c => cols.indexOf(c) > 0 && c[1] !== end[1] && cols.slice(0, cols.indexOf(c)).some(x => x[1] === end[1])).map(c => c[0] + ":" + (c[1] || "equal")))];
      ok(!changed.length, `once the names had their columns they should keep them through the unlock: ${changed.slice(0, 6).join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-view-unlocks-a-child-with-the-tap-not-after-morphes-answer",
    report: "Dec 2 (Max, round 14): Channel tab filter: for some reason only in the app view, it doesn't do the animation as fast as in the web preview. It seems to wait for the toggle to finish before showing the list. (PC: the redraw waited for Morphe's answer, then for the toggle's glide to land, about 0.6 s.)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_hide_channel_tab_filter_strings", par = "morphe_hide_channel_tab";
      const pos = await p.evaluate(async ([k, par]) => {
        setPref(par, false); renderAll(); store.save(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const s = document.querySelector(`[data-row="${par}"]`).querySelector(".lt7, .sw"); s.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
        const sc = document.getElementById("scroller"); for (let i = 0; i < 20; i++) { const b = s.getBoundingClientRect(), e = document.elementFromPoint(b.x + b.width * .7, b.y + b.height / 2); if (e && s.contains(e)) break; sc.scrollTop -= 40; await new Promise(r => setTimeout(r, 120)); }
        const b = s.getBoundingClientRect(); return { x: b.x + b.width * .7, y: b.y + b.height / 2 };
      }, [k, par]);
      await p.evaluate(k => { window.__h = []; window.__draws = 0; const t0 = performance.now(); const loop = () => { const r = document.querySelector(`[data-row="${k}"]`); window.__h.push([Math.round(performance.now() - t0), r ? Math.round(r.getBoundingClientRect().height) : -1, !!(r && r.matches(".dis"))]); if (performance.now() - t0 < 1800) requestAnimationFrame(loop); }; loop(); }, k);
      await p.touchscreen.tap(pos.x, pos.y);
      await new Promise(r => setTimeout(r, 2000));
      const r = await p.evaluate(par => ({ on: V(par), h: window.__h }), par);
      ok(r.on === true, "the tap should turn Hide Channel tab on");
      const h0 = r.h[0][1], moved = r.h.find(x => Math.abs(x[1] - h0) > 2), unl = r.h.find(x => !x[2]);
      ok(unl && unl[0] < 300, `Channel tab filter should unlock with the tap, as in the web preview (unlocked at ${unl && unl[0]} ms)`);
      ok(moved && moved[0] < 300, `its row should start changing with the tap, not after the toggle has landed (first movement at ${moved && moved[0]} ms)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-story-shows-the-name-and-custom-types-one-in",
    report: "Dec 2 (Max, round 14): \"App name\" choosing Custom doesn't seem to do anything. shouldn't it open a custom input box or something? read morphe code. (Morphe: Custom is the name given in the App name patch option while patching; the launcher shows it. The story had nothing for App name at all.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", out = {};
        for (const v of [3, 5]) {
          setPref(k, v); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
          await new Promise(r => setTimeout(r, 3200));
          out[v] = { vals: duoValues(k).map(x => String(x[0])), names: [...document.querySelectorAll("#canvas .dev .anm7")].map(e => e.textContent), crop: [...document.querySelectorAll("#canvas .dev")].map(d => d.classList.contains("crop7")) };
        }
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      const three = r[3], five = r[5], i3 = three.vals.indexOf("3"), i5 = five.vals.indexOf("5");
      ok(three.names[i3] === "YT Morphe" && three.names[1 - i3] === "YouTube", `the name under the icon should be each side's App name: ${JSON.stringify(three)}`);
      ok(five.names[i5] && !/^custom$/i.test(five.names[i5]) && five.names[i5] !== five.names[1 - i5], `Custom should show a name of the user's own typed in, not the word Custom or nothing: ${JSON.stringify(five)}`);
      ok([...three.crop, ...five.crop].every(Boolean), `the home screen shows only its top part (faded half phone): ${JSON.stringify([three.crop, five.crop])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-icon-story-shows-the-app-once-bigger-on-a-faded-half-phone",
    report: "Dec 2 (Max, round 14): App icon: use the faded crop to only show the top or bottom, and make the icon bigger; it doesn't need to show both the dock and the app grid.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_icon"; setPref(k, "DARK"); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 2000));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => { const k7 = d.getBoundingClientRect().width / d.offsetWidth; return { crop: d.classList.contains("crop7"), apps: d.querySelectorAll(".aic7, .dic7").length, tile: Math.round(d.querySelector(".aic7").getBoundingClientRect().width / k7) }; });
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      ok(r.length === 2 && r.every(d => d.crop), `both phones should be faded half phones: ${JSON.stringify(r)}`);
      ok(r.every(d => d.apps === 1), `the app should be on the home screen once, not in the grid and the dock: ${JSON.stringify(r)}`);
      ok(r.every(d => d.tile >= 20), `the icon should be bigger (was 16 px of the phone's 92): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "notification-icon-shade-opens-in-half-the-time",
    report: "Dec 2 (Max, round 14): Notification icon: reduce the animation time to show the notification shade by half.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_notification_icon", e = entriesFor(k); setPref(k, e[e.length - 1].value); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        const st = scStretch; await new Promise(r => setTimeout(r, 1250 * st));
        const a = [...document.querySelectorAll("#canvas .sh7n")].flatMap(s => s.getAnimations()).map(x => x.effect.getTiming().duration / st);
        stopScenario(); setPref(k, defaults[k]); return a;
      });
      ok(r.length && r.every(d => d <= 215), `the shade should slide down in about 210 ms (was 420): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-wheels-keep-their-numbers-while-they-turn",
    report: "Dec 2 (Max, round 14): \"Glass navigation bar bottom margin\" when scrolling this in web preview, the numbers on the wheel disappear. this is what I reported a while ago seeing on my phone. (Every wheel in the glass design: the bent copy's filter was 40 px across.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const out = [];
      for (const k of ["morphe_navigation_bar_glass_bottom_margin", "morphe_niconico_comments_portrait_font_size"]) {
        const r = await p.evaluate(async k => {
          theme = "glass"; applyTheme(); ["morphe_navigation_bar_glass", "morphe_niconico_comments", "morphe_niconico_comments_portrait", "morphe_niconico_comments_separate_portrait"].forEach(x => setPref(x, true)); setPref("morphe_hide_navigation_bar", false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1000));
          const w = document.querySelector(`[data-wheel="${k}"]`); w.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
          const sc = document.getElementById("scroller"); for (let i = 0; i < 20; i++) { const b = w.getBoundingClientRect(), e = document.elementFromPoint(b.x + b.width / 2, b.y + b.height / 2); if (e && w.contains(e)) break; sc.scrollTop += 40; await new Promise(r => setTimeout(r, 120)); }
          const b = w.getBoundingClientRect(); return { x: b.x + b.width / 2, y: b.y + b.height / 2, gt: $("phone").dataset.gt };
        }, k);
        await p.mouse.move(r.x, r.y); await p.mouse.down();
        const seen = [];
        for (let i = 1; i <= 16; i++) {
          await p.mouse.move(r.x, r.y - 12 * i); await sleep(30);
          seen.push(await p.evaluate(k => { const w = document.querySelector(`[data-wheel="${k}"]`); if (!w.classList.contains("wbend")) return null; const m = w.querySelector(".wmag"), id = (m.style.filter.match(/#(\w+)/) || [])[1], f = id && document.getElementById(id); return { fw: f ? +f.getAttribute("width") : 0, fh: f ? +f.getAttribute("height") : 0, w: m.offsetWidth, h: m.offsetHeight, shown: getComputedStyle(m).visibility }; }, k));
        }
        await p.mouse.up(); await sleep(600);
        out.push([k, r.gt, seen.filter(Boolean)]);
      }
      for (const [k, gt, bent] of out) {
        ok(bent.length > 0, `${k}: the wheel should bend while it turns in the glass design (gt ${gt})`);
        ok(bent.every(b => b.shown === "visible" && b.fw >= b.w && b.fh >= b.h && b.w > 0), `${k}: the bent copy of the numbers should be shown whole, its filter at least the drum's size: ${JSON.stringify(bent.slice(0, 2))}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-nav-bar-edge-and-bottom-margin-change-the-preview-live",
    report: "Dec 2 (Max, round 14): \"Glass navigation bar edge\" you said this has a preview but nothing happens except the \"preview unsupported yet\". \"glass navigation bar bottom margin\" changing this setting does not update live.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        setPref("morphe_navigation_bar_glass", true); setPref("morphe_hide_navigation_bar", false); renderAll(); setPicker(false);
        const bar = () => document.querySelector("#stage .navbar.glassnav"), out = {};
        const k = "morphe_navigation_bar_glass_bottom_margin"; goToSetting(k); await new Promise(r => setTimeout(r, 900)); select(k, "list"); await new Promise(r => setTimeout(r, 600));
        const y0 = bar().getBoundingClientRect().bottom; const src = document.querySelector(`[data-row="${k}"] .wsrc`); src.dataset.before = src.value; src.value = "40"; src.dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => setTimeout(r, 900)); const y1 = bar().getBoundingClientRect().bottom;
        out.margin = { y0, y1, k: bar().getBoundingClientRect().width / bar().offsetWidth }; setPref(k, 0);
        const e = "morphe_navigation_bar_glass_edge";
        setPref(e, true); renderAll(); await new Promise(r => setTimeout(r, 300)); const on = getComputedStyle(bar()).borderTopColor;
        setPref(e, false); renderAll(); await new Promise(r => setTimeout(r, 300)); const off = getComputedStyle(bar()).borderTopColor;
        out.edge = { on, off }; setPref(e, true);
        out.known = ["morphe_navigation_bar_glass_edge", k].map(x => !unsupported(x));
        return out;
      });
      ok(r.margin.y0 - r.margin.y1 >= 30 * r.margin.k, `bottom margin 40 should lift the glass bar by 40 dp in the live preview: ${JSON.stringify(r.margin)}`);
      ok(r.edge.on !== r.edge.off && /, 0\)$|transparent/.test(r.edge.off), `Glass navigation bar edge Off should draw no light edge: ${JSON.stringify(r.edge)}`);
      ok(r.known.every(Boolean), `both settings should have a preview, not \"Preview unsupported yet\": ${JSON.stringify(r.known)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "device-pills-sit-in-one-even-grid",
    report: "Dec 2 (Max, round 14): screenshot 1 shows issues with the preview pills being a) poorly organized and b) poorly spaced/overlapped. (Phone, Phone landscape, Tablet on a row, Desktop alone, App view touching it.)",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1400, height: 900 } });
      const r = await p.evaluate(() => [...document.querySelectorAll("#inspector .devices .btn")].filter(b => b.offsetWidth).map(b => { const x = b.getBoundingClientRect(); return { t: b.textContent.trim(), l: Math.round(x.left), r: Math.round(x.right), top: Math.round(x.top), b: Math.round(x.bottom), w: Math.round(x.width) }; }));
      ok(r.length === 5 && r.some(x => x.t === "App view"), `the four devices and App view: ${JSON.stringify(r.map(x => x.t))}`);
      const rows = [...new Set(r.map(x => x.top))].sort((a, b) => a - b), gaps = rows.slice(1).map((t, i) => t - r.find(x => x.top === rows[i]).b);
      ok(gaps.every(g => g >= 6), `rows should have a gap between them, not touch: ${JSON.stringify(gaps)}`);
      ok(new Set(r.map(x => x.w)).size === 1, `the pills should be one width, in columns: ${JSON.stringify(r.map(x => x.t + " " + x.w))}`);
      ok(r.every(a => r.every(b => a === b || a.r <= b.l || b.r <= a.l || a.b <= b.top || b.b <= a.top)), "no pill overlaps another");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "series-hide-side-cross-flashes",
    report: "Dec 2 (Max, round 15): \"Series in navigation bar\" make the cross on the \"hide\" side flash. (Show Series in navigation bar, Off side: the red X blinks.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_series_tracker_show_navigation_button"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1100 * scStretch));
        const xs = [...document.querySelectorAll("#canvas .x7")];
        const out = { xs: xs.length, blinks: xs.map(x => x.getAnimations().filter(a => (a.effect.getTiming().iterations || 1) >= 2 && a.effect.getKeyframes().some(f => +f.opacity < .5)).length) };
        stopScenario(); return out;
      });
      ok(r.xs >= 1, `the Off side should mark the missing Series button with an X: ${JSON.stringify(r)}`);
      ok(r.blinks.every(n => n > 0), `the X should blink a few times once it is in: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "any-external-display-on-shows-the-monitor-as-a-car-display",
    report: "Dec 2 (Max, round 15): \"Use on any external display\" it shows a Tv...not a car and it's not made clear what the ON option does in the animation. (Morphe CAR_DISPLAY_ANY: every other display, a TV or monitor too, counts as a car display: a car badge on the On side only.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_change_form_factor_car_display_any"; if (PREF.morphe_change_form_factor_car_display) setPref("morphe_change_form_factor_car_display", true); renderAll();
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1400 * scStretch));
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => ({ label: c.querySelector("span").textContent.trim(), badge: [...c.querySelectorAll(".mcar7")].map(b => +getComputedStyle(b).opacity) }));
        stopScenario(); return sides;
      });
      const off = r.find(s => /off/i.test(s.label)), on = r.find(s => /on/i.test(s.label) && s !== off);
      ok(off && on, `both sides should be drawn: ${JSON.stringify(r)}`);
      ok(!off.badge.length, `Off: the monitor is not a car display, no car badge: ${JSON.stringify(r)}`);
      ok(on.badge.length === 1 && on.badge[0] > .9, `On: the monitor gets a car badge, Morphe counts it as a car display: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-home-screen-has-three-columns-and-custom-says-what-it-needs",
    report: "Dec 2 (Max, round 15): \"App name\" reduce the homescreen to 3 columns instead of 4 to fit more text and better visibility. Custom: \"this must be made clear when pressing but patching was not done, otherwise it silently does nothing and users get confused.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), custom = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 900 * scStretch));
        const grids = [...document.querySelectorAll("#canvas .anm7")].map(n => { const g = n.closest("[style*='grid-template-columns']"); return g ? getComputedStyle(g).gridTemplateColumns.split(" ").length : 0; });
        const fs = [...document.querySelectorAll("#canvas .anm7")].map(n => parseFloat(getComputedStyle(n).fontSize));
        stopScenario();
        const sumOf = () => (document.querySelector(`[data-row="${k}"] .sum`) || {}).textContent || "";
        setPref(k, defaults[k]); renderAll(); const plain = sumOf();
        setPref(k, custom.value); renderAll(); const onCustom = sumOf();
        setPref(k, defaults[k]); renderAll();
        return { grids, fs, custom: custom.label, plain, onCustom };
      });
      ok(r.grids.length && r.grids.every(n => n === 3), `the home screen should have 3 columns: ${JSON.stringify(r.grids)}`);
      ok(r.fs.every(f => f > 5.4), `the names under the icons should read larger than before (5.4 px): ${JSON.stringify(r.fs)}`);
      ok(/^custom$/i.test(r.custom), `the last App name choice should be Custom: ${r.custom}`);
      ok(/patch option/i.test(r.onCustom) && !/patch option/i.test(r.plain), `Custom without a name given while patching should say what it needs: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "hidden-parts-leave-soon-after-the-tap",
    report: "Dec 2 (Max, rounds 15-16): \"Channel tab filter\" choosing to hide has a delay in terms of the UI icon disappearing. Then: why is there a delay at all? remove it, this is not how other UI element toggles work in other screens. copy the behaviour. (Every outline-then-remove story.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_hide_channel_tab_filter_strings"; setPref("morphe_hide_channel_tab", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300));
        let gone = 0; const t0 = performance.now(); select(k, "list");
        await new Promise(res => { const loop = () => { if (document.querySelector("#canvas .gone7")) { gone = performance.now() - t0; return res(); } if (performance.now() - t0 > 4000) return res(); requestAnimationFrame(loop); }; loop(); });
        const st = scStretch; stopScenario(); setPref("morphe_hide_channel_tab", defaults.morphe_hide_channel_tab); return { gone, st };
      });
      ok(r.gone > 0, `the filtered tabs should be removed in the story: ${JSON.stringify(r)}`);
      ok(r.gone < 200, `the tabs should start going at once, as a toggle hides a part in the main preview (was about 600 ms, before that 900): gone at ${Math.round(r.gone)} ms, stretch ${r.st}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-light-cards-stand-out-from-the-list",
    report: "Dec 2 (Max, round 15): in light mode I need better contrast specifically between setting pills, aka background of the settings list. only in the glass design",
    async run() {
      const { p, ctx, errors } = await open("index.html", { light: true });
      const r = await p.evaluate(async () => {
        theme = "glass"; applyTheme(); setYtTheme("light"); await new Promise(r => setTimeout(r, 300));
        const cs = getComputedStyle($("phone")), card = cs.getPropertyValue("--g-card").trim(), bg = cs.getPropertyValue("--g-bg").trim();
        const probe = document.createElement("i"); document.body.appendChild(probe); const rgb = c => { probe.style.color = ""; probe.style.color = c; return getComputedStyle(probe).color.match(/[\d.]+/g).map(Number); };
        const b = rgb(bg), c = rgb(card); probe.remove(); const a = c[3] === undefined ? 1 : c[3];
        const mix = c.slice(0, 3).map((v, i) => v * a + b[i] * (1 - a));
        const lum = x => { const l = x.map(v => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; }); return .2126 * l[0] + .7152 * l[1] + .0722 * l[2]; };
        return { card, bg, ratio: (lum(mix) + .05) / (lum(b.slice(0, 3)) + .05), lite: $("phone").classList.contains("lite") };
      });
      ok(r.lite, "setup: the phone should be in light mode");
      ok(r.ratio >= 1.3, `a card should stand out from the list ground in Glass light (contrast ${r.ratio.toFixed(2)}, was 1.00): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "docked-miniplayer-does-not-start-over-on-a-toggle",
    report: "Dec 2 (Max, round 15): \"Docked miniplayer\" why does the animation restart/reset every toggle...there's no use for it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", wait = ms => new Promise(r => setTimeout(r, ms));
        setPref("morphe_miniplayer_type", "MINIMAL_BAR"); renderAll(); setPicker(false); goToSetting(k); await wait(300);
        const ok0 = parentsOk(k);
        const pos = () => [...document.querySelectorAll("#canvas .mb7")].map(m => { const b = m.getBoundingClientRect(); return Math.round(b.width) + "/" + Math.round(b.bottom); }).join(" ");
        select(k, "list"); await wait(120); const opened = pos(); await wait(1600 * scStretch); const settled = pos();
        const seen = [];
        for (const round of [0, 1]) { const b = V(k); setPref(k, !b); afterChange(k, b, true); for (const gap of [40, 260, 400]) { await wait(gap); seen.push(pos()); } } // 40, 300 and 700 ms after each toggle
        await wait(6000); seen.push(pos());
        stopScenario(); setPref(k, false); setPref("morphe_miniplayer_type", defaults.morphe_miniplayer_type); renderAll();
        return { ok0, opened, settled, seen };
      });
      ok(r.ok0, "setup: Docked miniplayer should be available with the Minimal miniplayer");
      ok(r.opened !== r.settled, `selecting the card should still show the glide once: ${JSON.stringify(r)}`);
      ok(r.seen.every(s => s === r.settled), `a toggle (or the next round) should not put the bars back and glide again: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "zone-speed-swipe-fills-the-bar-to-8x",
    report: "Dec 2 (Max, round 16): \"Left/Right/Top swipe gesture\" then the animation must reach 8x...to reach the bar, like on the others.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_swipe_right_zone"; setPref(k, "SPEED"); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        let p = 0, txt = ""; const t0 = performance.now();
        while (performance.now() - t0 < 1400) { const h = $("hud"), v = h && parseFloat(h.style.getPropertyValue("--p")); if (v > p) { p = v; txt = (h.querySelector(".hv") || {}).textContent; } await new Promise(r => setTimeout(r, 25)); }
        setPref(k, defaults[k]); renderAll(); return { p, txt };
      });
      ok(r.p >= 99 && r.txt === "8.00", `the speed swipe should run up to 8x and fill the bar, as volume and brightness fill theirs: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "keep-player-below-display-cutout-is-animated",
    report: "Dec 2 (Max, round 16): \"Keep player below display cutout\" make animation.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_hide_status_bar_avoid_cutout"; setPref("morphe_hide_status_bar", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1600 * scStretch));
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => { const d = c.querySelector(".dev"), v = c.querySelector(".wv7"), cam = c.querySelector(".cam7"); return { label: c.querySelector("span").textContent.trim(), top: v ? Math.round(v.getBoundingClientRect().top - d.getBoundingClientRect().top - d.clientTop) : null, cam: !!cam, bar: c.querySelector(".sb7") ? +getComputedStyle(c.querySelector(".sb7")).opacity : null }; });
        stopScenario(); setPref("morphe_hide_status_bar", defaults.morphe_hide_status_bar); return { story: !!SCN[k], sides };
      });
      ok(r.story, "the setting should have a story");
      const off = r.sides.find(s => /off/i.test(s.label)), on = r.sides.find(s => s !== off);
      ok(off && on && off.cam && on.cam, `both phones should have the camera cutout: ${JSON.stringify(r)}`);
      ok(off.bar < .1 && on.bar < .1, `the status bar should be hidden on both: ${JSON.stringify(r)}`);
      ok(on.top - off.top >= 5 && off.top < on.top / 3, `Off: the video under the cutout at the top; On: below it, an empty bar left: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-names-fit-their-column",
    report: "Dec 2 (Max, round 16): \"App name\" improve spacing usage of the three columns, as on the preview \"youtube\" appears cut off on the second column.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", out = []; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300));
        for (const e of entriesFor(k)) { setPref(k, e.value); select(k, "list"); playScenario(k); await new Promise(r => setTimeout(r, 1800 * scStretch));
          document.querySelectorAll("#canvas .anm7").forEach(n => out.push({ v: e.label, t: n.textContent, w: [n.scrollWidth, n.clientWidth], h: [n.scrollHeight, n.clientHeight] })); }
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      const cut = r.filter(x => x.w[0] > x.w[1] || x.h[0] > x.h[1]);
      ok(r.length >= 4 && !cut.length, `every app name should show whole under its icon: ${JSON.stringify(cut.length ? cut : r.slice(0, 2))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "take-me-lands-high-and-brings-you-back-centred",
    report: "Dec 2 (Max, round 16): \"Docked miniplayer\" locked: the \"take me there\" button. a) change text to \"Take me\"; b) when the target of \"take me\" is present on screen, center it to the upper center area, instead of the center. c) when the target is on the same page, after taking the user there, if the user enables that dependency setting, the user is brought back to centering the setting that got unlocked from it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", par = "morphe_miniplayer_type", w = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const mid = key => { const row = document.querySelector(`[data-row="${key}"]`), s = $("scroller").getBoundingClientRect(), st = $("stick").getBoundingClientRect(), b = row.getBoundingClientRect(); return Math.round(((b.top + b.bottom) / 2 - st.bottom) / (s.bottom - st.bottom) * 100); };
        setPref(par, defaults[par]); renderAll(); setPicker(false); goToSetting(k); await w(1500);
        const g = document.querySelector(`[data-row="${k}"] .goto`); out.text = g && g.textContent.trim(); g.click(); await w(1500);
        out.sel1 = selected; out.mid1 = mid(par);
        const mo = [...document.querySelectorAll(`[data-row="${par}"] .opt`)].find(o => o.textContent.trim() === "Minimal"); mo.click(); await w(2500);
        out.sel2 = selected; out.mid2 = mid(k); out.ok = parentsOk(k);
        setPref(par, defaults[par]); renderAll(); return out;
      });
      ok(r.text === "Take me", `the button should read "Take me": ${JSON.stringify(r)}`);
      ok(r.sel1 === "morphe_miniplayer_type" && r.mid1 >= 20 && r.mid1 <= 40, `Take me should land its target in the upper middle of the list (about 30%), not the middle: ${JSON.stringify(r)}`);
      ok(r.ok && r.sel2 === "morphe_miniplayer_docked" && r.mid2 >= 42 && r.mid2 <= 58, `unlocking should bring you back to the unlocked card, centred: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-flash-on-a-moving-part-ends-without-a-jump",
    report: "Dec 2 (Max, round 17): \"App name\" opening animation when \"custom\" is chosen has regressed, it has a hitch at the end of it. (A part's flash copied its moving transform and held it, then jumped at the end; every flashed part.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), cust = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const opt = [...document.querySelectorAll(`[data-row="${k}"] .opt`)].find(o => o.textContent.trim() === cust.label);
        const ys = []; const t0 = performance.now(); opt.click();
        await new Promise(res => { const f = () => { const ls = [...document.querySelectorAll("#canvas .anm7")]; ys.push(ls.map(n => { n._id = n._id || Math.random(); const c = getComputedStyle(n); return [n._id, new DOMMatrix(c.transform).m42, +c.opacity]; })); if (performance.now() - t0 < 2400) requestAnimationFrame(f); else res(); }; f(); });
        stopScenario(); setPref(k, defaults[k]); renderAll();
        let jump = 0; for (let i = 1; i < ys.length; i++) for (const [id, y] of ys[i]) { const was = ys[i - 1].find(x => x[0] === id); if (was && was[2] > .5 && Math.abs(y - was[1]) > 1.5) (window.__j = window.__j || []).push([i, was[1], y]); if (was && was[2] > .5) jump = Math.max(jump, Math.abs(y - was[1])); } // the same label, frame to frame, while it can be seen (a redraw brings new ones; a name swaps while faded out)
        return { frames: ys.length, jump, at: window.__j };
      });
      ok(r.frames > 20, `setup: ${JSON.stringify(r)}`);
      ok(r.jump < 1.5, `a name label jumps ${r.jump.toFixed(2)} px in one frame while it rises in (the flash held its moving place, then let go): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "the-way-back-after-take-me-cannot-be-interrupted",
    report: "Dec 2 (Max, round 17): when user is animated back to the setting after enabling the dependency, do not allow that to be interruptible. the user can't cancel this action, they must be directed back.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", par = "morphe_miniplayer_type";
        setPref(par, defaults[par]); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        document.querySelector(`[data-row="${k}"] .goto`).click(); await new Promise(r => setTimeout(r, 1500));
        [...document.querySelectorAll(`[data-row="${par}"] .opt`)].find(o => o.textContent.trim() === "Minimal").click();
      });
      // the user tries to scroll away and pick another card on the way back
      for (const t of [150, 500, 900, 1300]) { await sleep(t === 150 ? 150 : 350); await p.mouse.move(206, 700); await p.mouse.wheel(0, -400); await p.mouse.click(206, 650); }
      await sleep(1600);
      const r = await p.evaluate(() => {
        const k = "morphe_miniplayer_docked", row = document.querySelector(`[data-row="${k}"]`), s = $("scroller").getBoundingClientRect(), st = $("stick").getBoundingClientRect(), b = row.getBoundingClientRect();
        const out = { sel: selected, mid: Math.round(((b.top + b.bottom) / 2 - st.bottom) / (s.bottom - st.bottom) * 100), ok: parentsOk(k), free: !document.documentElement.classList.contains("guided") };
        setPref("morphe_miniplayer_type", defaults.morphe_miniplayer_type); renderAll(); return out;
      });
      ok(r.ok && r.sel === "morphe_miniplayer_docked" && r.mid >= 40 && r.mid <= 60, `the way back should end on the unlocked card, centred, whatever the user does on the way: ${JSON.stringify(r)}`);
      ok(r.free, `input should be let through again once the card is in place: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-card-whose-description-grows-grows-once-without-a-jump",
    report: "Dec 2 (Max, round 17 then 'not fixed'): App name: picking Custom opens the card with a hitch at the end (the card grew to its folded height, then jumped the rest when the longer description had unfolded)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), cust = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const opt = [...document.querySelector(`#list [data-row="${k}"]`).querySelectorAll(".opt")].find(o => o.textContent.trim() === cust.label);
        const hs = []; const t0 = performance.now();
        await new Promise(done => { const f = () => { const row = document.querySelector(`#list [data-row="${k}"]`); hs.push(row ? row.getBoundingClientRect().height : 0); if (performance.now() - t0 < 900) requestAnimationFrame(f); else done(); }; opt.click(); requestAnimationFrame(f); });
        const steps = hs.slice(1).map((h, i) => h - hs[i]);
        return { first: hs[0], last: hs[hs.length - 1], maxStep: Math.max(...steps), dips: steps.filter(d => d < -.5).length, hs: hs.map(Math.round).join(",") };
      });
      ok(r.last - r.first > 20, `the card should grow (its description gets longer): ${JSON.stringify(r)}`);
      ok(r.maxStep < 25, `the card jumps ${Math.round(r.maxStep)} px in one frame: ${r.hs}`);
      ok(!r.dips, `the card shrinks back on the way: ${r.hs}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "speed-swipe-sensitivity-changes-how-far-the-speed-bar-fills",
    report: "Dec 2 (Max, round 11): the speed swipe sensitivity does not adjust animation? possible to implement?",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => { const at = s => { setPref("morphe_swipe_speed_sensitivity", s); return [speedFill(1), speedAt(1)]; }; const o = { s5: at(5), s10: at(10), s40: at(40) }; setPref("morphe_swipe_speed_sensitivity", 10); return o; });
      ok(r.s5[0] > r.s10[0] && r.s10[0] > r.s40[0] && r.s5[1] !== r.s40[1], `the speed bar does not follow the sensitivity: ${JSON.stringify(r)}`);
      ok(Math.abs(r.s10[0] - (2 - .25) / 7.75) < .01, `the speed bar is not filled as Morphe fills it (speed between 0.25x and 8x): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "renamed-morphe-settings-keep-their-previews",
    report: "Dec 2 (Max): update the settings list to Morphe 2.5.0-dev.8 (14 settings were renamed upstream: their previews follow the new names)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => ["morphe_comment_search", "morphe_hide_comments_preview_comment_cards", "morphe_hide_shorts_live_streams", "morphe_hide_live_chat_gift_button", "morphe_hide_live_chat_timed_reactions", "morphe_hide_comments_none_yet", "morphe_hide_live_chat_donators_bar"]
        .filter(k => !PREF[k] || !(A[k] || (typeof SCN !== "undefined" && SCN[k])) || isNewKey(k)));
      ok(!r.length, `renamed settings without their preview (or tagged New): ${r.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "custom-font-file-names-what-it-needs",
    report: "Dec 2 (Max, round 8): \"Custom font file\" reports a yellow \"not available with the current settings\" and pressing reveals \"not available right now\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => ({ ok: parentsOk("morphe_custom_font_file"), need: needText("morphe_custom_font_file").replace(/<[^>]*>/g, ""), blocker: blockerOf("morphe_custom_font_file") }));
      ok(!r.ok && r.blocker === "morphe_custom_font_type" && /Font/.test(r.need) && /Custom/i.test(r.need), `Custom font file does not say it needs Font set to Custom font file: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-webview-draws-small-text-at-its-size",
    report: "Dec 2 (Max, round 8): \"Settings search history\": on the phone the pill that says \"search settings\" is cut in two lines, while in the app/web preview it doesn't happen",
    async run() {
      // (Android's WebView draws text under 8 px at 8 px unless its minimum font size is lowered: the preview's
      // small story text came out wider on the phone; a headless browser has no such minimum, so this reads the app's code)
      const java = fs.readFileSync(path.join(VE, "..", "extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor/WebEditorDialog.java"), "utf8");
      ok(/setMinimumFontSize\(1\)/.test(java) && /setMinimumLogicalFontSize\(1\)/.test(java), "the editor's WebView keeps Android's 8 px minimum font size");
    },
  },
  {
    name: "settings-menu-filter-opens-the-editors-own-dialog",
    report: "Dec 2 (Max, round 8): \"Settings menu filter\" doesn't open in the preview; on the phone it opens a menu that doesn't follow our design language",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 } });
      await p.evaluate(async () => { setPicker(false); goToSetting("morphe_settings_menu_filter"); await new Promise(r => setTimeout(r, 1500)); });
      const pill = await p.$('#list [data-act="morphe_settings_menu_filter"]'); ok(pill, "setup: Settings menu filter has no button");
      await pill.click(); await sleep(700);
      const r1 = await p.evaluate(() => ({ open: $("dlg").classList.contains("open"), rows: document.querySelectorAll("#dlgBox .mfrow").length, sw: document.querySelectorAll("#dlgBox .mfrow .lt7").length, reset: $("mfReset")?.disabled }));
      ok(r1.open && r1.rows > 5 && r1.sw === r1.rows, `the filter did not open as a dialog of rows with switches: ${JSON.stringify(r1)}`);
      ok(r1.reset === true, "Reset is not greyed out while nothing is filtered");
      await (await p.$("#dlgBox .mfrow.cat .lt7")).click(); await sleep(500);
      const r2 = await p.evaluate(() => ({ dim: document.querySelectorAll("#dlgBox .mfrow.dim").length, reset: $("mfReset").disabled }));
      ok(r2.dim > 0 && !r2.reset, `hiding a group did not lock its items or enable Reset: ${JSON.stringify(r2)}`);
      await (await p.$("#mfOk")).click(); await sleep(500);
      const r3 = await p.evaluate(() => ({ v: state.morphe_settings_menu_filter_strings, pend: pendingRestart() }));
      ok(r3.v && r3.pend.includes("morphe_settings_menu_filter_strings"), `OK did not keep the filter for the restart: ${JSON.stringify(r3)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "colour-picker-fits-the-room-it-has",
    report: "Dec 2 (Max, round 8): the colour pickers spawn with UI items cut off if there's not enough bottom space but fine if there's sufficient; make the boxes adjust correctly based on space",
    async run() {
      for (const h of [600, 540]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: h }, touch: true });
        const r = await p.evaluate(async () => {
          ensureMod(); setPref("morphe_custom_snackbar_theme", true); commit();
          const k = "morphe_custom_snackbar_stroke_color"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1300));
          select(k, "list"); colorPop(k); await new Promise(r => setTimeout(r, 900));
          const b = $("dlgBox"), a = b.querySelector(".acts").getBoundingClientRect();
          return { open: $("dlg").classList.contains("open"), over: b.scrollHeight - b.clientHeight, actsBottom: Math.round(a.bottom), vh: innerHeight, boxTop: Math.round(b.getBoundingClientRect().top) };
        });
        ok(r.open, `${h}: setup: the colour picker did not open`);
        ok(r.over <= 0 && r.actsBottom <= r.vh && r.boxTop >= 0, `${h} px tall screen: the colour picker is cut off: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "typing-follows-the-keyboard-and-drops-when-it-closes",
    report: "Dec 2 (Max, round 8): for all the UI items where you type: a) they don't go back down automatically on keyboard close, just stay floating near the top bar; b) adjust them to the keyboard top edge instead, dynamically for any keyboard app and height",
    async run() {
      const kbOpen = (p, px) => p.setViewportSize({ width: 412, height: 915 - px }); // (the app shrinks the page to end at the keyboard)
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const tapSel = async s => { const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, s); await p.touchscreen.tap(xy[0], xy[1]); };
      // a list's Add field
      const sel = "[data-lin=morphe_custom_filter_strings]";
      await p.evaluate(() => { setPref("morphe_custom_filter", true); renderAll(); setPicker(false); goToSetting("morphe_custom_filter_strings"); }); await sleep(1500);
      await p.evaluate(s => { document.querySelector(s).scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; }, sel); await sleep(500);
      const card = () => p.evaluate(s => { const e = document.querySelector(s), c = e.closest(".group > *") || e.closest(".row"), r = c.getBoundingClientRect(); return { bottom: Math.round(r.bottom), vh: innerHeight, focus: document.activeElement === e, lifted: c.classList.contains("typing7") }; }, sel);
      await tapSel(sel); await sleep(150);
      for (const px of [330, 380]) { await kbOpen(p, px); await sleep(900); const c = await card(); ok(c.focus && c.lifted && Math.abs(c.vh - 8 - c.bottom) <= 2, `list box, ${px} px keyboard: the card does not sit on the keyboard's top edge: ${JSON.stringify(c)}`); }
      await kbOpen(p, 0); await sleep(900);
      const gone = await card(); ok(!gone.focus && !gone.lifted, `list box: the card stayed up after the keyboard closed: ${JSON.stringify(gone)}`);
      // a text setting's dialog
      const k = "morphe_aislist_submit_username";
      await p.evaluate(k => { setPref("morphe_aislist_submit_flyout_menu", true); renderAll(); setPicker(false); goToSetting(k); }, k); await sleep(1500);
      await p.evaluate(k => document.querySelector(`[data-txtbtn="${k}"]`).scrollIntoView({ block: "center" }), k); await sleep(400);
      await tapSel(`[data-txtbtn="${k}"]`); await sleep(800); await tapSel("#dText"); await sleep(150);
      await kbOpen(p, 330); await sleep(900);
      const d = await p.evaluate(() => ({ bottom: Math.round($("dlgBox").getBoundingClientRect().bottom), vh: innerHeight, focus: document.activeElement === $("dText") }));
      ok(d.focus && Math.abs(d.vh - 8 - d.bottom) <= 2, `text dialog: it does not sit on the keyboard's top edge: ${JSON.stringify(d)}`);
      await kbOpen(p, 0); await sleep(900);
      const d2 = await p.evaluate(() => ({ focus: document.activeElement === $("dText"), lifted: $("dlgBox").classList.contains("dtyping") }));
      ok(!d2.focus && !d2.lifted, `text dialog: it stayed up after the keyboard closed: ${JSON.stringify(d2)}`);
      await p.evaluate(() => closeDialog()); await sleep(600);
      // the colour picker's hex box: the picker ends above the keyboard, whole
      await p.evaluate(async () => { ensureMod(); setPref("morphe_seekbar_custom_color", true); commit(); select("morphe_seekbar_custom_color_accent", "list"); colorPop("morphe_seekbar_custom_color_accent"); await new Promise(r => setTimeout(r, 800)); });
      await tapSel("#cpHex"); await sleep(150); await kbOpen(p, 330); await sleep(900);
      const c = await p.evaluate(() => ({ bottom: Math.round($("dlgBox").getBoundingClientRect().bottom), vh: innerHeight, over: $("dlgBox").scrollHeight - $("dlgBox").clientHeight }));
      ok(c.bottom <= c.vh && c.over <= 0, `colour picker: cut off by the keyboard: ${JSON.stringify(c)}`);
      await kbOpen(p, 0); await sleep(900);
      ok(await p.evaluate(() => document.activeElement !== $("cpHex")), "colour picker: the hex box kept the keyboard after it closed");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-comments-off-marks-the-missing-button",
    report: "Dec 2 (Max, engine review): Search comments: \"Not searchable\" can be removed and a simple flashing red cross can substitute it in the position where the icon would be expected when ON.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_comment_search", 1100);
        const xs = [...side(0).querySelectorAll(".x7")], out = { xs: xs.length, blinks: xs.map(x => x.getAnimations().filter(a => (a.effect.getTiming().iterations || 1) >= 2).length), words: /Not searchable/.test(document.getElementById("canvas").textContent) };
        stopScenario(); return out;
      });
      ok(r.xs === 1 && r.blinks[0] > 0, `the Off side should get one blinking red X where the button would be: ${JSON.stringify(r)}`);
      ok(!r.words, `"Not searchable" should be gone: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "select-text-selection-takes-in-pine",
    report: "Dec 2 (Max, engine review): Select text of descriptions and posts: the text copy simulation does not happen to the second word \"pine.\" even though the finger gets guided that direction over it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_copy_select_text", 2700);
        const w = side(1).querySelector(".dlg7 .w8"), out = { text: w && w.textContent, size: w && getComputedStyle(w).backgroundSize };
        stopScenario(); return out;
      });
      ok(r.text && r.text.includes("pine."), `the second word with its full stop should be selectable: ${JSON.stringify(r)}`);
      ok(r.size && r.size.startsWith("100%"), `" pine." should be selected once the hand has dragged over it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "copy-video-title-no-underline-and-off-opens-the-description",
    report: "Dec 2 (Max, engine review): Copy video title: the text underline is offset downwards, and shouldn't be on the before side; the animation starts with text selected instead of the finger selecting it; the before animation is supposed to show a description opening up but it doesn't.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const clear = e => /rgba\(0, 0, 0, 0\)|transparent/.test(getComputedStyle(e).backgroundColor);
        await play("morphe_copy_video_title", 250);
        const t0 = [0, 1].map(i => side(i).querySelector(".tt7")), lines = [0, 1].map(i => [...side(i).querySelectorAll(".dv-below i")]);
        const over = [0, 1].some(i => lines[i].some(l => { const a = t0[i].getBoundingClientRect(), b = l.getBoundingClientRect(); return Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top) > 0 && Math.min(a.right, b.right) - Math.max(a.left, b.left) > 0; }));
        const start = t0.map(clear);
        await new Promise(r => setTimeout(r, 1100 * scStretch));
        const out = { over, start, onSel: !clear(side(1).querySelector(".tt7")), offSel: !clear(side(0).querySelector(".tt7")), sheet: !!side(0).querySelector(".sh7") && /Description/.test(side(0).querySelector(".sh7").textContent) };
        stopScenario(); return out;
      });
      ok(!r.over, `the title should not lie over the placeholder lines (they read as an underline): ${JSON.stringify(r)}`);
      ok(r.start.every(Boolean), `neither title should be selected when the story starts: ${JSON.stringify(r)}`);
      ok(r.onSel && !r.offSel, `only the On title should be selected, after the hold: ${JSON.stringify(r)}`);
      ok(r.sheet, `Off: the description panel should open: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dont-remember-loop-video-has-no-sentence-on-top",
    report: "Dec 2 (Max, engine review): Don't remember loop video: the blue sentence is redundant and not necessary.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_do_not_remember_loop_video", 600);
        const out = { sit: (document.querySelector("#canvas .sit") || {}).textContent || "" };
        stopScenario(); return out;
      });
      ok(!r.sit.trim(), `no sentence should show above the phones: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "widen-playlist-drag-handles-glow-blue-when-on",
    report: "Dec 2 (Max, engine review): Widen playlist drag handles: the larger handles should also glow blue outline when ON.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_playlist_wide_drag_handles", 400);
        const glow = i => [...side(i).querySelectorAll(".hd7")].map(h => /62, 166, 255/.test(getComputedStyle(h).boxShadow));
        const out = { off: glow(0), on: glow(1) };
        stopScenario(); return out;
      });
      ok(r.on.length && r.on.every(Boolean), `every wide handle should glow blue on the On side: ${JSON.stringify(r)}`);
      ok(!r.off.some(Boolean), `the thin handles of the Off side should not glow: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "navigation-bar-animations-draw-only-what-morphe-does",
    report: "Dec 2 (Max, engine review): Enable navigation bar animations: animation should be refined based on Morphe's code (Morphe only turns on YouTube's animated tabs flag 45680008: no ring, tilt or page slide of its own).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_navigation_bar_animations", 700);
        const pg = side(1).querySelector(".pg2"), out = { ring: !!document.querySelector("#canvas .nr7"), slide: pg && pg.style.transform && pg.style.transform !== "none", pop: [...side(1).querySelectorAll(".dev *")].some(e => e.getAnimations().some(a => JSON.stringify(a.effect.getKeyframes()).includes("scale"))) };
        stopScenario(); return out;
      });
      ok(!r.ring && !r.slide, `no made-up ring or page slide: ${JSON.stringify(r)}`);
      ok(r.pop, `On: the tapped icon still animates: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "settings-done-partly-by-a-missing-patch-say-so",
    report: "Dec 3 (Max): \"Movies section\" in Feed > Home was set to hide, but movies still showed on Home (YouTube 21.47.483). Most of that hiding runs in the \"Hide ads\" patch; a build without it showed the switch as if it did everything",
    async run() {
      const movies = "morphe_hide_movies_section";
      const once = async withAds => {
        const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
        const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message)); await routeFonts(p);
        await p.addInitScript(withAds => {
          try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
          const rows = { morphe_hide_movies_section: true, morphe_hide_youtube_doodles: false, morphe_hide_surveys: true, morphe_hide_horizontal_shelves: true };
          if (withAds) rows.morphe_hide_general_ads = true;
          const meta = {}; for (const k in rows) meta[k] = { type: "boolean", default: rows[k] };
          let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values: rows, version: "21.47.483", meta }); } });
        }, withAds);
        await p.goto(BASE + "app/index.html"); await sleep(1500);
        const r = await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1400));
          const row = document.querySelector(`.row[data-row="${k}"]`), line = row && row.querySelector(".sum.part");
          return { row: !!row, miss: PREF[k] && PREF[k].partMissing, line: line ? line.textContent : "", surveys: PREF.morphe_hide_surveys && PREF.morphe_hide_surveys.partMissing }; }, movies);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
        return r;
      };
      const no = await once(false);
      ok(no.row, "setup: the Movies section card is not drawn in the app");
      ok(/Hide ads/.test(no.line), `without the Hide ads patch the Movies section card does not say it works only in part: ${JSON.stringify(no)}`);
      ok(JSON.stringify(no.surveys) === JSON.stringify(["Hide Shorts components"]), `Surveys should name the missing Hide Shorts components patch: ${JSON.stringify(no.surveys)}`);
      const yes = await once(true);
      ok(yes.row && !yes.line && !yes.miss, `with the Hide ads patch in the build the Movies section card still warns: ${JSON.stringify(yes)}`);
    },
  },
  {
    name: "values-morphe-refuses-are-refused-with-its-message",
    report: "Dec 3 (Max, engine review page): \"All toasts morphe settings natively shows should show in our redesign menus too\". Morphe's own rows refuse a Time adjustment step of 0 or a bad SponsorBlock API URL with a message; the redesign saved them silently",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {}, snackText = () => document.getElementById("snack").classList.contains("show") ? document.getElementById("snackMsg").textContent : "";
        const tryVal = async (k, v) => { const before = state[k]; setPref(k, v); afterChange(k, before, true); await new Promise(r => setTimeout(r, 120)); return { now: state[k], before, snack: snackText() }; };
        out.step = await tryVal("morphe_dearrow_vote_time_step", 0);
        out.url = await tryVal("morphe_sb_api_url", "https://sponsor.ajay.app/api/");
        out.urlOk = await tryVal("morphe_sb_api_url", "https://sb.example.org");
        out.id = await tryVal("morphe_sb_private_user_id_Do_Not_Share", "short");
        out.sbStep = await tryVal("morphe_sb_create_new_segment_step", -50);
        out.checks = Object.values(PREF).filter(p => p.onChange).length;
        return out;
      });
      ok(r.checks >= 5, `setup: only ${r.checks} settings carry Morphe's row messages (catalogue onChange)`);
      ok(String(r.step.now) === String(r.step.before) && /positive number/.test(r.step.snack), `Time adjustment step 0 was kept or said nothing: ${JSON.stringify(r.step)}`);
      ok(r.url.now === r.url.before && /API URL is invalid/.test(r.url.snack), `a SponsorBlock API URL with a path was kept or said nothing: ${JSON.stringify(r.url)}`);
      ok(r.urlOk.now === "https://sb.example.org" && /API URL changed/.test(r.urlOk.snack), `a good SponsorBlock API URL did not say it changed: ${JSON.stringify(r.urlOk)}`);
      ok(r.id.now === r.id.before && /at least 30/.test(r.id.snack), `a short private user ID was kept or said nothing: ${JSON.stringify(r.id)}`);
      ok(String(r.sbStep.now) === "-50", `a negative SponsorBlock step (Morphe takes it) was refused: ${JSON.stringify(r.sbStep)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-wheel-landing-on-a-value-morphe-refuses-is-refused-too",
    report: "Dec 4 (review of the merged card-opening and glass work): Time adjustment step's wheel goes down to 0, and a wheel's change skipped the check Morphe's row makes (Value must be a positive number), so 0 was saved silently while a typed 0 was refused",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const snackText = () => document.getElementById("snack").classList.contains("show") ? document.getElementById("snackMsg").textContent : "";
        // the wheel's own source input, as the wheel drives it (list.js: an integer without a stated range)
        const wheel = async (k, v) => {
          const before = state[k], t = document.createElement("input");
          t.className = "wsrc"; t.type = "number"; t.dataset.set = k; t.value = String(v);
          document.getElementById("list").appendChild(t); t.dispatchEvent(new Event("change", { bubbles: true })); t.remove();
          await new Promise(res => setTimeout(res, 120)); return { now: state[k], before, snack: snackText() };
        };
        return { step: await wheel("morphe_dearrow_vote_time_step", 0), ok: await wheel("morphe_dearrow_vote_time_step", 250) };
      });
      ok(String(r.step.now) === String(r.step.before) && /positive number/.test(r.step.snack), `Time adjustment step's wheel at 0 was kept or said nothing: ${JSON.stringify(r.step)}`);
      ok(String(r.ok.now) === "250", `Time adjustment step's wheel at 250 was refused: ${JSON.stringify(r.ok)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-frame-watch-keeps-flagships-full-and-drops-slow-phones",
    report: "Dec 3 (Max): I don't want reports from low end devices complaining on performance or high end devices on not having a strong enough glass effect, as well as how it behaves with all the different webviews it must support",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const r = await p.evaluate(() => {
        const K = LS, keys = ["-glasscap", "-glasswin", "-glassup"].map(x => K + x), clear = () => keys.forEach(k => localStorage.removeItem(k));
        const real = glassDevice, fake = d => { window.glassDevice = () => ({ tier: 2, cls: "", flagship: false, noWarn: false, low: false, why: [], ...d }); };
        const win = ms => Array.from({ length: 90 }, () => ms), out = {};
        theme = "glass"; applyTheme();
        const at = (t, c = 2) => { glassTier = t; glassCap = c; $("phone").dataset.gt = t; };
        // a flagship that falls behind (battery saver, a hot phone): down for this visit only, nothing kept
        clear(); fake({ cls: "high", flagship: true, noWarn: true }); at(2);
        glassJudge(win(30)); glassJudge(win(30)); out.flagAfter2 = glassTier;
        glassJudge(win(30)); glassJudge(win(30)); out.flagAfter4 = glassTier; out.flagKept = keys.map(k => localStorage.getItem(k)).filter(Boolean).length;
        // a mid phone that crawls from the start: down after two windows, and kept
        clear(); fake({ cls: "mid", tier: 1 }); at(1);
        glassJudge(win(40)); out.crawl1 = glassTier; glassJudge(win(40)); out.crawl2 = glassTier; out.crawlCap = JSON.parse(localStorage.getItem(K + "-glasscap") || "null")?.cap;
        // a phone only somewhat slow: eight windows decide, as before (six of them slow)
        clear(); fake({ cls: "mid", tier: 1 }); at(1);
        for (let i = 0; i < 2; i++) glassJudge(win(25)); out.some2 = glassTier;
        for (let i = 0; i < 4; i++) glassJudge(win(25)); glassJudge(win(14)); out.some7 = glassTier; glassJudge(win(25)); out.some8 = glassTier;
        // an unknown GPU at Light, smooth for eight windows: Full from the next visit
        clear(); fake({ cls: "", tier: 1 }); at(1);
        for (let i = 0; i < 8; i++) glassJudge(win(16.6)); out.up = !!localStorage.getItem(K + "-glassup"); out.upTier = glassTierDetect();
        // battery saver: the window is not counted
        const mp = window.MorpheApp; window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: true, thermal: 0 }) }; out.busy = glassBusyPhone();
        window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: false, thermal: 4 }) }; out.hot = glassBusyPhone();
        window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: false, thermal: 1 }) }; out.cool = glassBusyPhone();
        window.MorpheApp = mp; window.glassDevice = real; clear();
        // the probe runs once (at the first look at the device) and is kept
        real(); out.probe = JSON.parse(localStorage.getItem(K + "-glassprobe") || "null");
        return out;
      });
      ok(r.flagAfter2 === 2 && r.flagAfter4 === 1, `a flagship dropped too soon or never (after 2 slow windows: ${r.flagAfter2}, after 4: ${r.flagAfter4})`);
      ok(r.flagKept === 0, "a flagship's drop was kept for later visits");
      ok(r.crawl1 === 1 && r.crawl2 === 0 && r.crawlCap === 0, `a phone crawling from the start did not drop at once (${r.crawl1}, ${r.crawl2}, cap ${r.crawlCap})`);
      ok(r.some2 === 1 && r.some7 === 1 && r.some8 === 0, `a somewhat slow phone: ${r.some2}, ${r.some7}, ${r.some8} (2 windows: no drop, 7 windows: no drop, 8 with 7 slow: drop)`);
      ok(r.up && r.upTier === 2, `an unknown GPU smooth at Light did not get Full next time (${r.up}, ${r.upTier})`);
      ok(r.busy && r.hot && !r.cool, `battery saver or a hot phone was counted (${r.busy}, ${r.hot}, ${r.cool})`);
      ok(r.probe && typeof r.probe.gpu === "string", `the GPU probe was not kept: ${JSON.stringify(r.probe)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "comment-search-cross-blinks-until-the-round-ends",
    report: "Dec 2 (Max, engine review round 3): Search comments: good but the red X should keep flashing until the loop ends.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_comment_search", 1100);
        const x = side(0).querySelector(".x7"), out = { x: !!x, its: x ? x.getAnimations().map(a => String(a.effect.getTiming().iterations)) : [] };
        // late in the round (the X of this round, still there)
        await new Promise(r => setTimeout(r, 1800 * scStretch)); out.later = x && x.isConnected ? x.getAnimations().filter(a => a.playState === "running").length : -1;
        stopScenario(); return out;
      });
      ok(r.x && r.its.includes("Infinity"), `the red X should blink with no end: ${JSON.stringify(r)}`);
      ok(r.later > 0, `it should still be blinking late in the round: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "timed-comments-several-fly-at-their-times",
    report: "Dec 2 (Max, engine review round 3): Show timed comments: show more comments flying, not just one; a single comment flying is almost no different from the left column.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_niconico_comments_timed_comments", 0);
        const seen = new Set(); let off = 0;
        for (let i = 0; i < 30; i++) { await new Promise(r => setTimeout(r, 100 * scStretch)); side(1)?.querySelectorAll(".nc7").forEach(e => seen.add(e.textContent.trim())); off += side(0)?.querySelectorAll(".nc7").length || 0; }
        const out = { on: [...seen], off, labels: [...document.querySelectorAll("#canvas .duo7.gen > .dl7")].map(e => e.textContent.slice(0, 40)), caption: (document.querySelector("#canvas .sf7")?.textContent || "").trim() };
        stopScenario(); return out;
      });
      ok(r.on.length >= 3, `On: at least three comments should fly: ${JSON.stringify(r)}`);
      ok(r.off === 0, `Off: none fly: ${JSON.stringify(r)}`);
      ok(!r.caption, `no sentence under it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "comments-carousel-shows-more-than-one-page",
    report: "Dec 2 (Max, cut-off words review): Hide comments carousel: maybe make them smaller so more than 1 can fit.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_hide_comments_carousel", 300);
        const row = side(0).querySelector(".crs7").getBoundingClientRect(), pages = [...side(0).querySelectorAll(".cpg7")].map(e => e.getBoundingClientRect());
        const out = { whole: pages.filter(b => b.left >= row.left - 1 && b.right <= row.right + 1).length, cut: [...side(0).querySelectorAll(".cpg7 b")].filter(e => e.scrollWidth > e.clientWidth + .5).map(e => e.textContent) };
        stopScenario(); return out;
      });
      ok(r.whole >= 2, `two pages whole side by side: ${JSON.stringify(r)}`);
      ok(!r.cut.length, `page titles whole: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-pills-centre-their-words",
    report: "Dec 2 (Max, cut-off words review): the text needs better centering to the pills (filter bar chips; the same for the icon badges Auto, Battery saver, Muted).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        // the space over a pill's first line (icon or capitals) against the space under its baseline
        const gaps = el => { const q = el.getBoundingClientRect(), svg = el.querySelector(":scope > svg"), t = [...el.childNodes].find(n => n.nodeType === 3 && n.nodeValue.trim());
          const C = document.createElement("canvas").getContext("2d"); C.font = getComputedStyle(el).font; const rg = document.createRange(); rg.selectNodeContents(t); const tr = rg.getBoundingClientRect(), m = C.measureText(t.nodeValue);
          const base = tr.top + (tr.height - (m.fontBoundingBoxAscent + m.fontBoundingBoxDescent)) / 2 + m.fontBoundingBoxAscent, top = svg ? svg.getBoundingClientRect().top : base - C.measureText("H").actualBoundingBoxAscent;
          return Math.abs((top - q.top) - (q.bottom - base)) / (q.height || 1); };
        const out = {};
        await play("morphe_bypass_ambient_mode_restrictions", 900); out.battery = side(1).querySelector(".badge7") && gaps(side(1).querySelector(".badge7"));
        await play("morphe_autoplay_control", 900); out.auto = side(1).querySelector(".ap7 .new7") && gaps(side(1).querySelector(".ap7 .new7"));
        await play("morphe_hide_filter_bar_in_search", 300); const c = [...document.querySelectorAll("#canvas .dev .pl7")].filter(e => !e.querySelector("svg") && e.textContent.trim()); out.chips = c.length; out.chip = c.length ? Math.max(...c.map(gaps)) : 1;
        stopScenario(); return out;
      });
      ok(r.battery < .06 && r.auto < .06, `icon badges: as much room over the icon as under the words: ${JSON.stringify(r)}`);
      ok(r.chips > 0 && r.chip < .12, `filter chips: their words in the middle: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "stories-words-fit-their-boxes",
    report: "Dec 2 (Max, cut-off words review): Search within channel: \"yes that entire bar has pills and text cut off\"; Hide Help & feedback: \"It would be nice to fit it into view\"; car display: the video title was cut.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const cutWords = root => { const out = []; const tw = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
          for (let n; (n = tw.nextNode());) { const t = n.nodeValue.trim(); if (t.length < 2) continue; const rg = document.createRange(); rg.selectNodeContents(n); const r = rg.getBoundingClientRect(); if (r.width < 1) continue;
            for (let e = n.parentElement; e; e = e.parentElement) { const c = getComputedStyle(e); if (c.textOverflow === "ellipsis" || +c.opacity === 0) break;
              if (c.overflowX !== "visible" || c.overflowY !== "visible") { const b = e.getBoundingClientRect(); if (r.left < b.left - 1 || r.right > b.right + 1) out.push(t); break; }
              if (e.classList.contains("dev")) break; } }
          return out; };
        const out = {};
        for (const [k, ms] of [["morphe_channel_search", 600], ["morphe_hide_help_feedback_menu", 200], ["morphe_change_form_factor_car_display", 2600]]) { await play(k, ms); out[k] = [0, 1].flatMap(i => side(i) ? cutWords(side(i).querySelector(".dev")) : []); }
        stopScenario(); return out;
      });
      for (const [k, cut] of Object.entries(r)) ok(!cut.length, `${k}: words cut by their box: ${JSON.stringify(cut)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-filter-stories-open-the-menu-first",
    report: "Dec 2 (Max, cut-off words review): Enable Library / You bottom menu filter: \"I do not understand what this is supposed to show\"; Enable feed flyout menu filter: \"I don't know what it's supposed to show.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const has = (i, t) => [...side(i).querySelectorAll(".dev .item7, .dev [data-it], .dev div")].some(e => e.textContent.trim() === t && !e.closest(".gone7") && e.getBoundingClientRect().height > 2 && e.getBoundingClientRect().bottom <= side(i).querySelector(".dev").getBoundingClientRect().bottom - 14);
        const out = {};
        await play("morphe_hide_account_menu", 80); out.youFirst = !side(1).querySelector(".dev").textContent.includes("Time watched") && !!side(1).querySelector(".op7");
        await new Promise(r => setTimeout(r, 1400 * scStretch)); out.youOff = has(0, "Time watched"); out.youOn = has(1, "Time watched");
        await play("morphe_hide_feed_flyout_menu", 80); out.flyFirst = !side(1).querySelector(".fm7") && !!side(1).querySelector(".op7");
        await new Promise(r => setTimeout(r, 1400 * scStretch)); out.flyOff = has(0, "Not interested"); out.flyOn = has(1, "Not interested"); out.sheet = !!side(1).querySelector(".fm7");
        stopScenario(); return out;
      });
      ok(r.youFirst && r.flyFirst, `each starts before its menu is open, with the button a finger taps: ${JSON.stringify(r)}`);
      ok(r.youOff && !r.youOn, `You tab: Time watched in view on Off, gone on On: ${JSON.stringify(r)}`);
      ok(r.sheet && r.flyOff && !r.flyOn, `the ⋮ menu slides up; Not interested stays on Off, leaves on On: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "on-the-go-ends-on-morphes-panel",
    report: "Dec 2 (Max, cut-off words review): Enable Morphe on-the-go: \"I'm not sure what's being shown.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        let toasts = 0; const seen = new MutationObserver(() => { toasts = Math.max(toasts, document.querySelectorAll("#canvas .dev .t7, #canvas .t7u").length); }); seen.observe(document.getElementById("canvas"), { childList: true, subtree: true });
        await play("morphe_on_the_go", 3000);
        const dev = side(1).querySelector(".dev").getBoundingClientRect(), pp = side(1).querySelector(".og8 .pp8"), b = pp && pp.getBoundingClientRect();
        const out = { toasts, panel: !!pp, playWhole: !!b && b.bottom <= dev.bottom + .5 && b.top >= dev.top - .5, caption: (document.querySelector("#canvas .sf7")?.textContent || "").trim(), offer: /Premium/.test(side(0).textContent) };
        seen.disconnect(); stopScenario(); return out;
      });
      ok(r.toasts === 0 && !r.caption, `no toasts and no caption: ${JSON.stringify(r)}`);
      ok(r.panel && r.playWhole, `On ends on the panel with its big play button whole: ${JSON.stringify(r)}`);
      ok(r.offer, `Off: the Premium offer: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-hands-tap-what-is-seen",
    report: "Dec 2 (Max, round 4): Copy timestamp by default: \"What is the finger icon even pressing\"; Disable double-tap chapter skip: \"why two finger icons on opposite ends?\"; the engine's hidden-tap check: Enable navigation bar animations (the hand hid the icon's pop).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const hands = i => [...side(i).querySelectorAll(".finger.show")];
        const out = {};
        await play("morphe_copy_video_link_with_timestamp_button", 250); out.copyEarly = hands(1).length;
        await wait(1150); out.copyAfter = hands(1).length;
        await play("morphe_navigation_bar_animations", 800); out.navAfter = hands(1).length;
        await play("morphe_disable_chapter_skip_double_tap", 300);
        const d = side(1).querySelector(".dev").getBoundingClientRect();
        out.fingers = hands(1).map(f => { const b = (f.querySelector("svg") || f).getBoundingClientRect(); return Math.round((b.left + b.width / 2 - d.left) / d.width * 100); });
        stopScenario(); return out;
      });
      ok(r.copyEarly === 0, `Copy timestamp: the button is seen before the hand comes: ${JSON.stringify(r)}`);
      ok(r.copyAfter === 0, `Copy timestamp: the hand lifts after its tap: ${JSON.stringify(r)}`);
      ok(r.navAfter === 0, `navigation bar animations: the hand lifts before the icon pops: ${JSON.stringify(r)}`);
      ok(r.fingers.length === 2 && Math.min(...r.fingers) < 35 && Math.max(...r.fingers) > 65, `double tap: one finger on each side (Max, round 5: Morphe says two fingers, so one per side as on Nov 29): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-pills-short-and-off-the-seekbar",
    report: "Dec 2 (Max, round 4): Autoplay control and Bypass Ambient mode restrictions pills in the faded bottom; the engine's pill checks: pills over two lines (Autoplay control, Separate portrait size), a pill on the seekbar (Show skip notification).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const lines = e => { const rg = document.createRange(); rg.selectNodeContents(e); return new Set([...rg.getClientRects()].filter(b => b.width > 1).map(b => Math.round(b.top))).size; };
        const pills = () => [...document.querySelectorAll("#canvas .dev .toastin, #canvas .t7u")].filter(e => e.textContent.trim() && +getComputedStyle(e).opacity > .3);
        const out = {};
        for (const [k, ms] of [["morphe_autoplay_control", 1800], ["morphe_niconico_comments_separate_portrait", 3500]]) { await play(k, ms); out[k] = pills().map(lines); }
        await play("morphe_sb_toast_on_skip", 1700);
        const side = document.querySelectorAll("#canvas .duo7.gen > .dl7")[1], t = side.querySelector(".toastin"), bar = side.querySelector(".msk");
        out.sb = t && bar ? Math.round(bar.getBoundingClientRect().top - t.getBoundingClientRect().bottom) : null;
        stopScenario(); return out;
      });
      for (const k of ["morphe_autoplay_control", "morphe_niconico_comments_separate_portrait"]) ok(r[k] && r[k].length && r[k].every(n => n <= 2), `${k}: every pill on two lines at most: ${JSON.stringify(r)}`);
      ok(r.sb !== null && r.sb >= 0, `Show skip notification: the notice sits above the seekbar: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "info-rows-are-not-new-settings",
    report: "Dec 3 (Max): the New tab listed \"About Duration filter\" and \"About View count filter\" as new settings; info sections belong with the settings they explain",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(() => {
        const notes = (CAT.newSince?.keys || []).filter(k => PREF[k] && isNote(k));
        return { notes, tagged: notes.filter(isNewKey), settings: (CAT.newSince?.keys || []).filter(k => PREF[k] && !isNote(k) && !isNewKey(k)) };
      });
      ok(r.notes.length >= 2, `setup: only ${r.notes.length} new info rows in the catalogue: ${r.notes}`);
      ok(!r.tagged.length, `info rows still count as new settings: ${r.tagged}`);
      ok(!r.settings.length, `new settings no longer count as new: ${r.settings.slice(0, 5)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-stories-follow-morphe",
    report: "Dec 2 (Max, round 4): Enable press to swipe gesture: \"I think is wrong, inspect morphe code\"; the engine's weak check, agreed by Max: Don't remember loop video and Swap thumbnail queue actions differed only in the words of their pills.",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        await play("morphe_swipe_press_to_engage", 850);
        const vol = i => { const v = side(i).querySelector(".vl7"); return v && +getComputedStyle(v).opacity > .3 ? v.textContent.trim() : ""; };
        out.plainOff = vol(0); out.plainOn = vol(1);
        await wait(1700); out.heldOn = vol(1);
        await play("morphe_do_not_remember_loop_video", 2600);
        const end = i => side(i).querySelector(".le7"); out.loopEnds = [end(0), end(1)].map(e => e ? e.innerHTML.length : 0); out.loopSame = !!(end(0) && end(1) && end(0).innerHTML === end(1).innerHTML);
        await play("morphe_native_queue_thumbnail_swap_actions", 3300);
        const q = i => [...side(i).querySelectorAll(".ql7 .qr7")].map(e => e.textContent.replace("▶", "").trim().split(" ")[0]);
        out.queueOff = q(0); out.queueOn = q(1);
        stopScenario(); return out;
      });
      ok(/%/.test(r.plainOff) && !r.plainOn, `press to swipe: a plain swipe changes the volume only on Off: ${JSON.stringify(r)}`);
      ok(/75%/.test(r.heldOn), `press to swipe: On changes it after a press and hold: ${JSON.stringify(r)}`);
      ok(r.loopEnds.every(n => n > 0) && !r.loopSame, `loop video: the end differs, replay on On, loop on Off: ${JSON.stringify(r)}`);
      ok(JSON.stringify(r.queueOn) === JSON.stringify(["Lo-fi", "Building", "Aurora", "Night"]) && JSON.stringify(r.queueOff) === JSON.stringify(["Lo-fi", "Night", "Aurora", "Building"]), `queue actions: the queue shows where each video landed: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ghost-mode-has-its-tab-and-its-buttons-sit-where-they-show",
    report: "Dec 3 (Max, decision card): Ghost mode gets its own tab; its buttons go to the tabs that show them, locked by Enable Ghost mode",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(() => {
        const tabOf = k => Object.keys(MEMBERS).find(s => [...MEMBERS[s].live, ...MEMBERS[s].misc].includes(k));
        const keys = CAT.preferences.filter(x => /^morphe_ghost_play_/.test(x.key) && x.type !== "screen").map(x => x.key);
        return { tabs: Object.fromEntries(keys.map(k => [k, tabOf(k)])), inGroup: GROUPS.find(g => g.id === "g_app").tabs.some(([t]) => t === "ghost") };
      });
      ok(r.inGroup, "no Ghost mode tab on the App card");
      const want = { morphe_ghost_play_flyout_button: "feed", morphe_ghost_play_toolbar_button: "nav", morphe_ghost_play_player_button: "player" };
      for (const [k, t] of Object.entries(r.tabs)) ok(t === (want[k] || "ghost"), `${k} is in ${t}, not ${want[k] || "ghost"}`);
      // a button's card shows Enable Ghost mode's lock while Ghost mode is off
      await p.evaluate(() => goToSetting("morphe_ghost_play_toolbar_button")); await sleep(900);
      const row = await p.evaluate(() => { const el = document.querySelector('#list [data-row="morphe_ghost_play_toolbar_button"]'); return el ? el.textContent : null; });
      ok(row !== null, "the top bar button has no card in the Navigation tab");
      ok(/Needs “Ghost mode”/.test(row), `the top bar button has no lock naming Enable Ghost mode: ${row.slice(0, 400)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-5-pills-match-and-the-seekbar-stays-clear",
    report: "Dec 2 (Max, round 5): Autoplay control: \"it would be nice if the box on the right was the same size, even if it has less text\"; Copy timestamp by default: \"the link icon continues to be on the seekbar\"; Swap thumbnail queue actions: \"check morphe code\" (Morphe's snackbar is \"Added to queue\" for both actions).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        ENGINE.pills = true;
        await play("morphe_autoplay_control", 2200);
        out.pills = [...document.querySelectorAll("#canvas .duo7.gen .side > .t7u")].map(e => [e.offsetWidth, e.offsetHeight]);
        ENGINE.pills = false;
        // the story places its button where the player shows it (anchor): switched on, the big player's button row
        // is under its seekbar, which put the story's button on the mini seekbar
        setPref("morphe_copy_video_link_button", true); await new Promise(r => setTimeout(r, 400));
        await play("morphe_copy_video_link_with_timestamp_button", 600);
        const b = side(1).querySelector(".cpb").getBoundingClientRect(), bar = side(1).querySelector(".msk").getBoundingClientRect();
        out.gap = Math.round(bar.top - b.bottom);
        const seen = new Set(); const obs = new MutationObserver(() => document.querySelectorAll("#canvas .dev .toastin").forEach(t => seen.add(t.textContent.trim()))); obs.observe(document.getElementById("canvas"), { childList: true, subtree: true });
        await play("morphe_native_queue_thumbnail_swap_actions", 3300); obs.disconnect(); out.toasts = [...seen];
        stopScenario(); return out;
      });
      ok(r.pills.length === 2 && Math.abs(r.pills[0][0] - r.pills[1][0]) <= 1 && Math.abs(r.pills[0][1] - r.pills[1][1]) <= 1, `Autoplay control: the two pills under the phones are one size: ${JSON.stringify(r)}`);
      ok(r.gap >= 2, `Copy timestamp: the link button sits above the seekbar: ${JSON.stringify(r)}`);
      ok(r.toasts.length && r.toasts.every(t => t === "Added to queue"), `queue actions: Morphe's own snackbar, "Added to queue", for the tap and the hold: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-7-5-pills-read-well-and-hold-still",
    report: "Dec 3 (Max, round 7.5): most \"after\" films showed nothing moved (the review switch never ran); Don't remember loop video: \"make it the same size as the title of the video\"; Hide comments that would overlap: 2 lines is better than 1 or 3; Show on ended Premieres: \"Premiered 2 days ago\" larger; Disable pinch-to-zoom gesture: the pill overlaps the words under the phone, \"cannot happen\"; Remove viewer discretion dialog: the Off pill grows to two lines as the story plays; Widen playlist drag handles: use the empty faded bottom, with the outline. The engine's record then found more pills over words (Select text of descriptions and posts, Show copy message button, Playback in feeds).",
    limit: 240000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const lines = e => new Set([...(() => { const g = document.createRange(); g.selectNodeContents(e); return g.getClientRects(); })()].filter(x => x.width > .5).map(x => Math.round(x.top / 2))).size;
        // every 150 ms for ms: what fn sees
        const watch = async (k, ms, fn) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 150) { await wait(150); const v = fn(); if (v) seen.push(v); } return seen; };
        const under = () => [...document.querySelectorAll("#canvas .duo7.gen .side > .t7u:not([data-probe], .pf7m)")];
        const out = {};
        // the review switch moves every pill (it never ran: only ENGINE.pills opened the way)
        ENGINE.pillsAll = true;
        out.all = (await watch("morphe_autoplay_control", 2600, () => under().filter(e => e.classList.contains("pu7m")).length || 0)).reduce((a, b) => Math.max(a, b), 0);
        ENGINE.pillsAll = false; ENGINE.pills = true;
        // as large as the video title
        // (under the phone or in its empty faded bottom: round 9 keeps a pill there when the faded bottom has room)
        out.loop = (await watch("morphe_do_not_remember_loop_video", 4200, () => { const u = document.querySelector("#canvas .duo7.gen .side > .t7u:not([data-probe])"); if (!u) return null; const g = u.closest(".duo7.gen");
          const t = Math.max(...[...g.querySelectorAll(".dev *")].filter(e => !e.closest(".toastin, .t7u, .badge7, .nc7, .finger") && [...e.childNodes].some(n => n.nodeType === 3 && n.nodeValue.trim().length > 3) && +getComputedStyle(e).fontWeight >= 600).map(e => parseFloat(getComputedStyle(e).fontSize)), 7);
          return [parseFloat(getComputedStyle(u).fontSize), t]; })).pop();
        // the fewest lines, in proportion: never 3
        out.crowded = (await watch("morphe_niconico_comments_hide_crowded", 5200, () => { const u = under(); return u.length ? u.map(lines) : null; })).reduce((a, b) => a.concat(b), []);
        // the readouts in the corner are larger
        out.badge = (await watch("morphe_niconico_comments_ended_premieres", 2400, () => { const b = document.querySelector("#canvas .dev .nb7"); return b ? parseFloat(getComputedStyle(b).fontSize) : null; })).pop();
        // one box per place while the story plays, kept in the empty faded bottom
        out.vd = await watch("morphe_remove_viewer_discretion_dialog", 5200, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m:not([data-probe])")].filter(e => getComputedStyle(e).visibility !== "hidden"); return f.length ? f.map(e => e.offsetWidth + "x" + e.offsetHeight + ":" + getComputedStyle(e).backgroundColor) : null; });
        out.vdUnder = under().length;
        out.wd = (await watch("morphe_playlist_wide_drag_handles", 2600, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m:not([data-probe])")]; return f.length === 2 ? f.map(e => [e.offsetWidth, e.offsetHeight, lines(e)]) : null; })).pop();
        // a pill in a phone never covers its words: one that would goes under a faded phone, or slides to free room
        const covered = () => [...document.querySelectorAll("#canvas .duo7.gen .dev")].flatMap(dev => [...dev.querySelectorAll(".toastin, .check7, .badge7")].filter(pl => getComputedStyle(pl).visibility !== "hidden" && +getComputedStyle(pl).opacity > .5 && !pl.dataset.probe).filter(pl => {
          const P = pl.getBoundingClientRect(), w = document.createTreeWalker(dev, NodeFilter.SHOW_TEXT);
          for (let n; (n = w.nextNode());) { const el = n.parentElement; if (pl.contains(el) || n.nodeValue.trim().length < 2 || el.closest(".toastin, .check7, .badge7, .t7u, .nc7, .finger")) continue;
            let o = 1; for (let e = el; e && e !== dev; e = e.parentElement) o *= +getComputedStyle(e).opacity; if (o < .3) continue;
            const g = document.createRange(); g.selectNodeContents(n); for (const r of g.getClientRects()) { const ix = Math.min(r.right, P.right) - Math.max(r.left, P.left), iy = Math.min(r.bottom, P.bottom) - Math.max(r.top, P.top); if (ix > 1 && iy > 1 && ix * iy > r.width * r.height * .2 && !hidBehind(el, (Math.max(r.left, P.left) + Math.min(r.right, P.right)) / 2, (Math.max(r.top, P.top) + Math.min(r.bottom, P.bottom)) / 2, pl)) return true; } }
          return false; }).map(pl => pl.textContent.trim()));
        out.cover = [];
        for (const [k, ms] of [["morphe_copy_select_text", 6200], ["morphe_live_chat_translate_copy_button", 1800], ["morphe_playback_in_feeds", 4200]]) out.cover.push(...(await watch(k, ms, () => { const c = covered(); return c.length ? k + ": " + c.join(", ") : null; })));
        ENGINE.pills = false;
        // a story's own pill under its phone never covers the words under the phone
        out.zoom = (await watch("morphe_disable_fullscreen_zoom_gesture", 2600, () => { const u = under()[0]; if (!u) return null; const c = u.closest(".dl7").querySelector(".sf7"); return Math.round(c.getBoundingClientRect().top - u.getBoundingClientRect().bottom); })).reduce((a, b) => Math.min(a, b), 99);
        stopScenario(); return out;
      });
      ok(r.all >= 1, `with the review switch (ENGINE.pillsAll) a pill goes under its phone: ${JSON.stringify(r)}`);
      ok(r.loop && r.loop[0] >= r.loop[1] - .01, `Don't remember loop video: the pill under the phone is as large as the video title: ${JSON.stringify(r)}`);
      ok(r.crowded.length && r.crowded.every(n => n <= 2), `Hide comments that would overlap: pills of 1 or 2 lines, never 3 (1 and 1 where the font is narrower, as on GitHub): ${JSON.stringify(r)}`);
      ok(r.badge >= 9.5, `Show on ended Premieres: the "Premiered" badge is larger (9.5 px): ${JSON.stringify(r)}`);
      ok(r.vd.length > 10 && new Set(r.vd.flat().map(v => v.split(":")[0])).size === 1 && r.vd.flat().every(v => /rgb\(0, 0, 0\)/.test(v)) && !r.vdUnder, `Remove viewer discretion dialog: the pills stay in the faded bottom, black, one box for both phones through the whole story: ${JSON.stringify(r)}`);
      ok(r.wd && r.wd[0][0] === r.wd[1][0] && r.wd[0][1] === r.wd[1][1] && Math.max(r.wd[0][2], r.wd[1][2]) === 2, `Widen playlist drag handles: the pills stay in the faded bottom, one box, two lines at most: ${JSON.stringify(r)}`);
      ok(!r.cover.length, `Select text of descriptions and posts, Show copy message button, Playback in feeds: no pill covers the phone's words: ${JSON.stringify(r.cover)}`);
      ok(r.zoom >= 0, `Disable pinch-to-zoom gesture: "Nothing happens" sits above the words under the phone: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-8-phones-fill-the-preview-and-pills-read-well",
    report: "Dec 3 (Max, round 8): Show in picture-in-picture / Show connection error alerts / Search within channel: smaller phones are forbidden; Copy comments, Auto captions style, Docked miniplayer and others: use the bottom black margin; Copy video title: \"title copied\" should have an outline; Disable horizontal drag gesture: single line for the left side; Download post images: \"saved to pictures\" not converted to a pill; Widen playlist drag handles: \"in between\"; Disable layout updates: \"I can't see the pills\"; Autoplay Shorts: \"repeats\" too small and confusing; App icon: 3 columns, less fade; like count / percentage: centring; Voice over translation: as Morphe's code; Spoof app version target: top pills cut off.",
    limit: 300000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const go = async (k, ms) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const watch = async (k, ms, fn) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 150) { await wait(150); const v = fn(); if (v) seen.push(v); } return seen; };
        const lines = e => new Set([...(() => { const g = document.createRange(); g.selectNodeContents(e); return g.getClientRects(); })()].filter(x => x.width > .5).map(x => Math.round(x.top / 2))).size;
        const scale = () => { const g = document.querySelector("#canvas .duo7.gen"); return g ? +g.style.scale : 0; };
        // black under the pair against black above it
        const gaps = () => { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen"); if (!g) return null;
          const els = [...g.querySelectorAll(".dev, .ask7, .side > .t7u, .dl7 > span")].filter(e => e.offsetWidth && getComputedStyle(e).visibility !== "hidden").map(e => e.getBoundingClientRect());
          return [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom)))]; };
        const out = {};
        // smaller phones are never the price of the engine's framing
        out.size = [];
        for (const k of ["morphe_niconico_comments_pip", "morphe_sb_toast_on_connection_error", "morphe_channel_search"]) {
          ENGINE.framing = false; await go(k, 1500); const a = scale(); ENGINE.framing = true; await go(k, 1500); const b = scale(); ENGINE.framing = false;
          out.size.push([k, a, b]); }
        // the pair reaches as close to the bottom as to the top
        out.gaps = [];
        for (const k of ["morphe_copy_comments", "morphe_auto_captions_style", "morphe_miniplayer_docked", "morphe_continue_watching_prompt"]) { await go(k, 1500); out.gaps.push([k, gaps()]); }
        ENGINE.pills = true;
        out.title = (await watch("morphe_copy_video_title", 3000, () => { const t = [...document.querySelectorAll("#canvas .dev .toastin")].find(e => /Title copied/.test(e.textContent)); return t ? getComputedStyle(t).boxShadow : null; })).pop();
        out.drag = (await watch("morphe_miniplayer_disable_horizontal_drag", 3000, () => { const u = [...document.querySelectorAll("#canvas .side > .t7u")].find(e => /Stays open/.test(e.textContent)); return u ? lines(u) : null; })).pop();
        out.post = (await watch("morphe_post_image_download", 3600, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m")].map(e => e.textContent.trim()); return f.length === 2 ? f : null; })).pop() || null;
        // low in the faded part: below where the fade starts, above the phone's cut edge
        out.handles = (await watch("morphe_playlist_wide_drag_handles", 2600, () => { const f = document.querySelector("#canvas .side > .t7u.pf7m"); if (!f) return null; const dev = f.parentElement.querySelector(".dev"), k = devScale(dev), d = dev.getBoundingClientRect(), b = f.getBoundingClientRect(), [, B1] = devBand(dev);
          const y0 = d.top + dev.clientTop * k; return [Math.round(b.bottom - (y0 + B1 * k)), Math.round(y0 + (dev.clientHeight - cropCut(dev)) * k - b.bottom)]; })).pop();
        out.layout = (await watch("morphe_disable_layout_updates", 3000, () => { const u = [...document.querySelectorAll("#canvas .side > .t7u")].find(e => /Layout stays the same/.test(e.textContent)); if (!u) return null; return Math.round($("canvas").getBoundingClientRect().bottom - u.getBoundingClientRect().bottom); })).pop();
        ENGINE.pills = false;
        out.shorts = (await watch("morphe_shorts_autoplay", 2400, () => { const d = document.querySelector("#canvas .dl7 .dev"); return d ? [!!d.querySelector(".lp7"), [...d.querySelectorAll(".toastin")].map(e => e.textContent)] : null; })).find(v => v[0]) || null;
        await go("morphe_custom_branding_icon", 900);
        { const d = document.querySelector("#canvas .dl7 .dev"), gr = d && [...d.querySelectorAll("div")].find(e => getComputedStyle(e).display === "grid" && /repeat|px/.test(e.style.gridTemplateColumns)); out.icon = d ? [gr ? getComputedStyle(gr).gridTemplateColumns.split(" ").length : 0, cropCut(d)] : null; }
        // the badge's words in its middle: as far from its top as from what is under them (its bottom, or the like bar)
        out.badge = [];
        for (const k of ["morphe_ryd_feed_like_count", "morphe_ryd_feed_like_ratio"]) { const seen = await watch(k, 1500, () => { const b = document.querySelector("#canvas .fb7"); if (!b) return null; const B = b.getBoundingClientRect(), w = [...b.querySelectorAll("span")].filter(s => !s.children.length && s.textContent.trim()).map(s => s.getBoundingClientRect()), bar = b.querySelector("i"), lo = bar ? bar.getBoundingClientRect().top : B.bottom;
          // (measured on the words' capitals: their boxes trimmed to cap height and baseline, or the line's empty room above the capitals reads as centred)
          const trimmed = [...b.querySelectorAll("span")].filter(s => !s.children.length && s.textContent.trim()).every(s => getComputedStyle(s).textBoxTrim === "trim-both");
          return trimmed ? Math.max(...w.map(r => Math.abs((r.top - B.top) - (lo - r.bottom)))) / devScale(b.closest(".dev")) : 99; }); out.badge.push([k, seen.length ? +seen.pop().toFixed(2) : null]); }
        out.vot = await (async () => { await go("morphe_vot_enabled", 600); const d = [...document.querySelectorAll("#canvas .dl7 .dev")].find(x => x.querySelector(".vb7")); if (!d) return null; const b = d.querySelector(".vb7"), ic = b.querySelector("svg"), th = b.closest("[style*='aspect-ratio'], .th7") || d;
          const a = +getComputedStyle(ic).opacity; await wait(1400); return { below: b.getBoundingClientRect().top > d.getBoundingClientRect().top + 30, before: a, after: +getComputedStyle(ic).opacity, bg: getComputedStyle(b).backgroundColor }; })();
        await go("morphe_spoof_app_version_target", 900);
        out.spoof = [...document.querySelectorAll("#canvas .dl7 > span")].map(s => [s.textContent, s.scrollWidth > s.clientWidth + 1]);
        stopScenario(); return out;
      });
      ok(r.size.every(([, a, b]) => b >= a - .005), `Show in picture-in-picture, Show connection error alerts, Search within channel: the engine's framing never draws the phones smaller: ${JSON.stringify(r.size)}`);
      ok(r.gaps.every(([, g]) => g && g[1] <= g[0] + 1), `Copy comments, Auto captions style, Docked miniplayer, Continue watching prompt: no more black under the phones than above them: ${JSON.stringify(r.gaps)}`);
      ok(r.title && r.title !== "none", `Copy video title: "Title copied" has the outline: ${JSON.stringify(r)}`);
      ok(r.drag === 1, `Disable horizontal drag gesture: "Stays open" on one line: ${JSON.stringify(r)}`);
      ok(r.post && r.post.length === 2 && r.post.some(t => /Saved to Pictures/.test(t)), `Download post images: "Saved to Pictures" is drawn as the faded-bottom pill like its pair: ${JSON.stringify(r)}`);
      ok(r.handles && r.handles[0] > 0 && r.handles[1] >= 0, `Widen playlist drag handles: the pills sit low in the faded part, at the phone's edge: ${JSON.stringify(r)}`);
      ok(r.layout !== undefined && r.layout >= 0, `Disable layout updates: "Layout stays the same" goes under the phone and is whole inside the preview: ${JSON.stringify(r)}`);
      ok(r.shorts && r.shorts[0] && !r.shorts[1].some(t => /Repeats/.test(t)), `Autoplay Shorts: Off shows the Short replaying (the loop sign), no small "Repeats" pill: ${JSON.stringify(r)}`);
      ok(r.icon && r.icon[0] === 3 && r.icon[1] <= 16, `App icon: 3 columns, a shallow fade: ${JSON.stringify(r)}`);
      ok(r.badge.every(([, d]) => d !== null && d < .6), `Show feed thumbnail like count / like percentage: the words sit in the middle of the badge: ${JSON.stringify(r.badge)}`);
      ok(r.vot && r.vot.below && r.vot.before < .6 && r.vot.after > .95 && !/62, 166, 255/.test(r.vot.bg), `Voice over translation: the button sits in the bottom row, its icon at half strength until the tap (Morphe's setImageAlpha), no blue: ${JSON.stringify(r)}`);
      ok(r.spoof.length && r.spoof.every(([t, cut]) => !/ - /.test(t) && !cut), `Spoof app version target: the labels name the version and are never cut off: ${JSON.stringify(r.spoof)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-9-pills-sit-midway-and-stories-follow-the-code",
    report: "Dec 3 (Max, round 9): Disable layout updates: pill \"further to the top, on the area where the fading ends\", \"weird flashing and some mysterious pills ... in the first frame\"; Translated text color: \"the top pills, the background should be their colour code and text in black/white\"; Widen playlist drag handles: \"in between ... not too high, not too low. adjust the engine for cases where there's so much space\"; Download post images: \"position it the same as the off before\"; Play next in queue type: \"bottom black bar margin empty space can be recovered\"; Autoplay Shorts: \"make the info pills slightly smaller and with outline\"; Voice over translation: \"difficult to see the finger icon ... side to side faded would be better\". Round 10 film: \"Layout stays the same\" smaller and on two lines under \"Server: try layout B\". Round 10, Autoplay Shorts: \"still the issue of the bottom black bar margin empty space not being utilized\"; Autoplay control: found by reading Morphe's code, the button belongs in the player's bottom row.",
    limit: 300000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const go = async (k, ms) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const watch = async (k, ms, fn) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 100) { await wait(100); const v = fn(); if (v) seen.push(v); } return seen; };
        const shown = dev => { const d = dev.getBoundingClientRect(), k = d.height / dev.offsetHeight, cut = parseFloat(getComputedStyle(dev).getPropertyValue("--cut7")) || 0; const c = dev.matches(".crop7") ? cut : 0; return dev.matches(".cbot7") ? { top: d.top + c * k, bottom: d.bottom, k, from: d.top } : { top: d.top, bottom: d.top + (dev.offsetHeight - c) * k, k, from: d.top }; };
        const gaps = () => { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen"); if (!g) return null;
          const els = [...g.querySelectorAll(".dev, .ask7, .side > .t7u, .dl7 > span")].filter(e => e.offsetWidth && getComputedStyle(e).visibility !== "hidden").map(e => e.matches(".dev.crop7") ? shown(e) : e.getBoundingClientRect());
          return [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom)))]; };
        const out = {};
        // a colour code as a pair label is drawn in that colour, its words black or white
        await go("morphe_live_chat_translate_color", 900);
        out.colour = [...document.querySelectorAll("#canvas .dl7 > span")].map(s => [s.textContent.trim(), getComputedStyle(s).backgroundColor, getComputedStyle(s).color]);
        // the outcome under each Short is an info pill: the outline, smaller than a caption's words
        await go("morphe_shorts_autoplay", 900);
        out.shorts = [...document.querySelectorAll("#canvas .dl7 > .sf7")].map(f => { const pl = f.querySelector(".fp7"); return pl ? [getComputedStyle(pl).boxShadow, parseFloat(getComputedStyle(pl).fontSize), parseFloat(getComputedStyle(f).fontSize)] : null; });
        // the server's message is on screen long enough to read (it showed for 1/20 s)
        out.server = (await watch("morphe_disable_layout_updates", 1600, () => [...document.querySelectorAll("#canvas .dev .toastin")].some(t => /try layout B/.test(t.textContent) && +getComputedStyle(t).opacity > .5 && getComputedStyle(t).visibility !== "hidden") || [...document.querySelectorAll("#canvas .side > .t7u")].some(t => /try layout B/.test(t.textContent)) ? 1 : 0)).length * 100;
        ENGINE.framing = true; ENGINE.pills = true;
        // a pill kept in the empty faded bottom: midway between the lowest drawn part and the end of what is shown,
        // level with its pair
        out.mid = [];
        for (const [k, word] of [["morphe_playlist_wide_drag_handles", /Easy to grab/], ["morphe_post_image_download", /Saved to Pictures/], ["morphe_disable_layout_updates", /Layout stays the same/]]) {
          const seen = await watch(k, 3600, () => { const fs = [...document.querySelectorAll("#canvas .side > .t7u.pf7m")], f = fs.find(e => word.test(e.textContent)); if (!f) return null;
            const dev = f.parentElement.querySelector(":scope > .dev"), s = shown(dev), low = (typeof PLAN_FADE_LOW === "undefined" ? {} : PLAN_FADE_LOW)[dev.dataset.pills] ?? NaN, b = f.getBoundingClientRect();
            return [Math.round(((b.top + b.bottom) / 2 - (s.from + low * s.k + s.bottom) / 2) * 10) / 10, Math.round(b.bottom - s.bottom), fs.length === 2 ? Math.round(Math.abs(fs[0].getBoundingClientRect().top - fs[1].getBoundingClientRect().top)) : 0]; });
          out.mid.push([k, seen.pop() || null]); }
        // the pills one faded bottom keeps through a story are one size: a check pill (icon and words) as large as the
        // message before it
        out.sizes = {}; await watch("morphe_disable_layout_updates", 3600, () => { for (const f of document.querySelectorAll("#canvas .side > .t7u.pf7m")) out.sizes[f.textContent.trim()] = parseFloat(getComputedStyle(f).fontSize); return null; });
        // a pair as wide as the preview: no more black under it than above it
        // (as filmed: both phones drawn, the other choice picked)
        await go("morphe_queue_type", 700); { const o = [...document.querySelectorAll('#list button.opt[data-set="morphe_queue_type"]')].find(o => o.dataset.val === "DEFAULT"); if (o) o.click(); const ok = document.querySelector("#dlgBox[data-confirm] [data-dlg-ok]"); if (ok) ok.click(); } await wait(1500); out.queue = gaps();
        // a pill under each phone is as wide as its phone, so the phones fill the height (round 10: the pair was held as wide
        // as the preview by the caption's width and left black under it)
        await go("morphe_shorts_autoplay", 1200); { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen");
          const els = [...g.querySelectorAll(".dev, .dl7 > span, .dl7 > .sf7")].filter(e => e.offsetWidth).map(e => e.getBoundingClientRect());
          out.shortsGap = [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom))), ...[...g.querySelectorAll(".fp7")].map(f => Math.round(f.getBoundingClientRect().height / (parseFloat(getComputedStyle(f).lineHeight) * f.getBoundingClientRect().height / f.offsetHeight) - .3))]; }
        // the autoplay button sits where Morphe adds it: the player's bottom row
        await go("morphe_autoplay_control", 600); { const pick = [...document.querySelectorAll("#canvas .dev .new7")][0], pl = pick && pick.closest(".dev").querySelector(".plv7");
          out.apRow = pick && pl ? Math.round(((pick.getBoundingClientRect().top + pick.getBoundingClientRect().bottom) / 2 - pl.getBoundingClientRect().top) / pl.getBoundingClientRect().height * 100) : null; }
        // the hand on the Voice over translation button stays where it can be seen
        out.vot = (await watch("morphe_vot_enabled", 2200, () => { const f = [...document.querySelectorAll("#canvas .dl7 .finger.show")][0]; if (!f) return null; const dev = f.closest(".dev"), s = shown(dev), b = f.getBoundingClientRect(); return [Math.round(s.bottom - 12 * s.k - b.bottom), document.querySelector("#canvas .duo7.gen").dataset.lay]; })).pop() || null;
        ENGINE.framing = false; ENGINE.pills = false;
        stopScenario(); return out;
      });
      const hex = h => { const n = parseInt(h.slice(1), 16); return `rgb(${n >> 16}, ${n >> 8 & 255}, ${n & 255})`; };
      ok(r.colour.length === 2 && r.colour.every(([t, bg, ink]) => /^#[0-9A-F]{6}$/i.test(t) && bg === hex(t) && /^rgb\((0, 0, 0|255, 255, 255)\)$/.test(ink)), `Translated text color: each label is drawn in its own colour with black or white words: ${JSON.stringify(r.colour)}`);
      ok(r.shorts.length === 2 && r.shorts.every(x => x && x[0] !== "none" && x[1] < x[2]), `Autoplay Shorts: the outcome under each phone is a pill with the outline, smaller than a caption: ${JSON.stringify(r.shorts)}`);
      ok(r.server >= 600, `Disable layout updates: "Server: try layout B" stays at least 0.6 s (it flashed for 1/20 s): ${r.server} ms`);
      ok(r.mid.every(([, m]) => m && Math.abs(m[0]) <= 3 && m[1] < 0 && m[2] <= 1), `Widen playlist drag handles, Download post images, Disable layout updates: the pill sits midway in the empty faded bottom, inside the shown phone, level with its pair: ${JSON.stringify(r.mid)}`);
      ok(Object.keys(r.sizes).length >= 2 && new Set(Object.values(r.sizes)).size === 1, `Disable layout updates: "Layout stays the same" is as large as "Server: try layout B": ${JSON.stringify(r.sizes)}`);
      ok(r.queue && r.queue[1] <= r.queue[0] + 2, `Play next in queue type: no more black under the phones than above them: ${JSON.stringify(r.queue)}`);
      ok(r.shortsGap && r.shortsGap[1] <= r.shortsGap[0] + 2, `Autoplay Shorts: no more black under the phones than above them: ${JSON.stringify(r.shortsGap)}`);
      ok(r.apRow > 50, `Autoplay control: the button is in the bottom half of the player (Morphe's bottom row), at ${r.apRow}% of its height`);
      ok(r.vot && r.vot[0] >= 0 && r.vot[1] !== "column", `Voice over translation: the phones side by side, the hand above the fade: ${JSON.stringify(r.vot)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ghost-tab-option-pick-keeps-comparison-and-player-button-tap",
    report: "Dec 3 (Max, New tab review): Show Ghost mode button: \"not only the hold action is shown... not the press action. also in the begining you can't even see the ghost icon\"; and picking an option of Videos opened from other apps (a tab without a preview) folded the comparison to 0 px",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        await play("morphe_ghost_play_player_button"); await wait(120);
        const b = () => side(1) && side(1).querySelector(".gb7");
        out.marked = !!(b() && b().classList.contains("new7")); out.iconW = b() ? b().getBoundingClientRect().width : 0; out.iconW0 = b() ? b().offsetWidth : 0;
        out.offAtStart = b() ? b().innerHTML.includes("M3.5 20.5L20.5 3.5") : false;
        await wait(1700); out.tapped = !!(side(1) && /Ghost mode ON/.test(side(1).textContent)); out.onAfterTap = b() ? !b().innerHTML.includes("M3.5 20.5L20.5 3.5") : false;
        stopScenario();
        // the preview redrawn while the comparison plays (a picked option redraws it; the engine's films caught it folding
        // the comparison away in a tab without a preview)
        await play("morphe_ghost_play_external_links"); await wait(400);
        out.opt = true; renderStage(); await wait(300);
        out.canvasH = document.getElementById("canvas").getBoundingClientRect().height; out.noscene = document.getElementById("stick").classList.contains("noscene");
        stopScenario(); return out;
      });
      ok(r.marked && r.iconW0 >= 10 && r.offAtStart, `Show Ghost mode button: the button is marked and drawn at the row's size from the first frame, crossed out (off): ${JSON.stringify(r)}`);
      ok(r.tapped && r.onAfterTap, `Show Ghost mode button: a tap turns Ghost mode on (filled ghost, its snackbar) before the hold: ${JSON.stringify(r)}`);
      ok(r.opt && r.canvasH > 100 && !r.noscene, `Videos opened from other apps: a preview redraw while the comparison plays keeps it on screen: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "approved-new-settings-lose-the-new-tag-and-stay-reviewed",
    report: "Dec 4 (Max, New tab review: all approved): approved settings leave the New tab; catalogue newSince.reviewed keeps them reviewed when tools/extract_catalogue.py runs again from the older baseline",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => { const ns = CAT.newSince || {}, rev = ns.reviewed || [];
        return { rev: rev.length, both: rev.filter(k => (ns.keys || []).includes(k)), tagged: rev.filter(isNewKey), ghost: rev.includes("morphe_ghost_play_player_button") }; });
      ok(r.rev >= 57 && r.ghost && !r.both.length && !r.tagged.length, `approved New tab settings are listed as reviewed and carry no New tag: ${JSON.stringify(r)}`);
      const src = require("fs").readFileSync(require("path").join(__dirname, "..", "extract_catalogue.py"), "utf8");
      ok(/pn\.get\("reviewed"/.test(src) && /"reviewed": reviewed/.test(src), "extract_catalogue.py carries newSince.reviewed forward and leaves those settings out of New");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-4-ghost-button-small-buzz-low-snackbar-hold-pill",
    report: "Dec 3 (Max, New tab review 4): Show Ghost mode button \"Blue vibration icon on the right phone continues being huge/unchanged. the press action after should also have a black info pill. the first black info pill should go even lower.\"",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        setPicker(false); goToSetting("morphe_ghost_play_player_button"); await new Promise(r => setTimeout(r, 300)); select("morphe_ghost_play_player_button", "list");
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")][1];
        const out = { vibShare: 0, snack: null, holdPill: false };
        for (let i = 0; i < 70; i++) { await wait(80); const d = on(); if (!d) continue; const D = d.getBoundingClientRect(), k = D.width / d.offsetWidth;
          const v = d.querySelector(".vib7"); if (v) out.vibShare = Math.max(out.vibShare, v.getBoundingClientRect().width / D.width);
          const t = d.querySelector(".toastin.t7"); if (t) { /* its place at rest: the last sample before it goes */ const R = t.getBoundingClientRect(), [, B1] = devBand(d); out.snack = { bottom: (R.bottom - D.top) / k, band: B1 }; }
          if (d.querySelector(".dlg7") && [...d.querySelectorAll(".toastin")].some(x => x.textContent.trim() && getComputedStyle(x).opacity > .5)) out.holdPill = true; }
        stopScenario(); return out;
      });
      ok(r.vibShare > 0 && r.vibShare <= .18, `Show Ghost mode button: the vibrate icon is a small mark, at most 18 % of the phone's width: ${JSON.stringify(r)}`);
      ok(r.snack && r.snack.band - r.snack.bottom <= 6, `Show Ghost mode button: the snackbar sits at the very bottom of what the phone shows: ${JSON.stringify(r)}`);
      ok(r.holdPill, `Show Ghost mode button: the press and hold has its black info pill too: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-3-ghost-button-sequence-and-even-speed-drag",
    report: "Dec 3 (Max, New tab review 3): Show Ghost mode button \"a) the black pill spawns at the top ... should be at the bottom. b) the vibration icon is now gigantic. c) the initial wait and press, then wait and press and hold still doesn't happen\"; Drag sideways to change the speed \"drag to the left animation is shorter than to the right in duration\"",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")][1];
        const out = { runs: [] };
        for (const eng of [false, true]) { // today's framing, and the engine's (its pill rules moved the snackbar up)
          ENGINE.framing = eng; ENGINE.pills = eng;
          await play("morphe_ghost_play_player_button"); const t0 = performance.now(), run = { eng, firstFinger: 0, pill: null, holdSeen: false, holdCovered: false, vib: 0, tapBeforeHold: false };
          let tapped = false;
          for (let i = 0; i < 70; i++) { await wait(80); const d = on(); if (!d) continue; const f = d.querySelector("#scFinger"), b = d.querySelector(".gb7"), t = d.querySelector(".toastin.t7");
            const ms = (performance.now() - t0) / scStretch;
            if (!run.firstFinger && f && f.classList.contains("show")) run.firstFinger = ms;
            if (t && !run.pill) { const D = d.getBoundingClientRect(), k = D.width / d.offsetWidth, R = t.getBoundingClientRect(), [, B1] = devBand(d); run.pill = { top: (R.top - D.top) / k, bottom: (R.bottom - D.top) / k, band: B1 }; }
            if (b && b.innerHTML.includes("M3.5 20.5L20.5 3.5") === false) tapped = true;
            if (f && f.classList.contains("hold") && b) { run.holdSeen = true; run.tapBeforeHold = tapped; const q = b.getBoundingClientRect(), e = document.elementFromPoint(q.left + q.width / 2, q.top + q.height / 2); if (e && e.closest(".toastin")) run.holdCovered = true; }
            const v = d.querySelector(".vib7"); if (v) run.vib = Math.max(run.vib, v.getBoundingClientRect().width); }
          stopScenario(); out.runs.push(run);
        }
        ENGINE.framing = false; ENGINE.pills = false;
        await play("morphe_hold_gesture_speed_swipe"); const t0 = performance.now(), seen = [];
        for (let i = 0; i < 90; i++) { await wait(70); const h = on() && on().querySelector(".hg7"); const v = h ? parseFloat(h.textContent) : null; if (v && (!seen.length || seen[seen.length - 1][1] !== v)) seen.push([(performance.now() - t0) / scStretch, v]); }
        stopScenario();
        const top = Math.max(...seen.map(x => x[1])), iTop = seen.findIndex(x => x[1] === top), first = seen.find(x => x[1] > seen[0][1]), downs = seen.slice(iTop + 1);
        out.up = first ? seen[iTop][0] - first[0] : 0; out.down = downs.length ? downs[downs.length - 1][0] - downs[0][0] : 0; out.seen = seen.map(x => x[1]);
        return out;
      });
      for (const x of r.runs) {
        ok(x.pill && x.pill.top > x.pill.band * .4 && x.pill.bottom <= x.pill.band + 1, `Show Ghost mode button${x.eng ? " (engine)" : ""}: the snackbar sits at the bottom of what the phone shows: ${JSON.stringify(x)}`);
        ok(x.vib > 0 && x.vib <= 34, `Show Ghost mode button${x.eng ? " (engine)" : ""}: the vibrate icon stays small on screen (at most 34 px): ${JSON.stringify(x)}`);
        ok(x.firstFinger >= 600 && x.tapBeforeHold && x.holdSeen && !x.holdCovered, `Show Ghost mode button${x.eng ? " (engine)" : ""}: a wait, the tap, then the press and hold in view: ${JSON.stringify(x)}`);
      }
      ok(r.up > 0 && r.down > 0 && Math.abs(r.up - r.down) / r.up < .25, `Drag sideways to change the speed: the way left takes as long as the way right: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-2-menus-fit-pills-lock-and-sideways-drag",
    report: "Dec 3 (Max, New tab review 2): Videos opened from other apps \"the menu shown is cut off\"; Keep local Ghost history \"menu elements are cut off\"; Open local Ghost history \"UI elements cut off\"; Show Ghost mode button \"the black info pill is gigantic ... empty space is not being utilized\"; Drag down to lock the speed \"make the Release to lock pill linger longer, make the small lock icon larger\"; Drag sideways to change the speed \"the description does not match the animation\"; Local Ghost history limit, Minimum and Maximum video length: \"no animation needed\"",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")], all = () => [...document.querySelectorAll("#canvas .dev")];
        const inside = (el, d) => { const a = el.getBoundingClientRect(), b = d.getBoundingClientRect(); return a.bottom <= b.bottom + 1 && a.right <= b.right + 1 && a.left >= b.left - 1; };
        const over = el => [...el.querySelectorAll("*")].some(e => e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).overflow === "visible" && e.children.length === 0);
        const out = {};
        out.plain = ["morphe_ghost_play_history_limit", "morphe_hide_videos_by_duration_minimum", "morphe_hide_videos_by_duration_maximum"].map(k => (A[k] || {}).kind);
        setPref("morphe_ghost_play_external_links", "ASK"); commit();
        await play("morphe_ghost_play_external_links"); let sd = null;
        for (let i = 0; i < 30 && !sd; i++) { await wait(100); sd = all().find(d => d.querySelector(".sh7")); } await wait(400);
        const sh = sd && sd.querySelector(".sh7");
        out.sheet = !!sh && inside(sh, sd) && [...sh.querySelectorAll("b")].every(b => b.scrollWidth <= b.clientWidth + 1 && inside(b, sd)); stopScenario();
        for (const k of ["morphe_ghost_play_local_history", "morphe_ghost_play_view_history"]) {
          await play(k); let d = null;
          for (let i = 0; i < 30 && !d; i++) { await wait(100); d = all().find(d => d.querySelector(".dlg7 .hl8")); } await wait(400);
          const g = d && d.querySelector(".dlg7");
          out[k] = !!g && inside(g, d) && [...g.children].every(c => inside(c, d)); stopScenario();
        }
        await play("morphe_ghost_play_player_button"); await wait(1900); // the tap comes after a wait (review 3)
        const pd = devs()[1], t = pd && pd.querySelector(".toastin"); out.crop = !!pd && pd.classList.contains("ctop7");
        out.pillShare = t ? t.getBoundingClientRect().height / pd.getBoundingClientRect().height : 1; stopScenario();
        await play("morphe_hold_gesture_lock"); let seen = 0;
        out.badgePx = 0;
        for (let i = 0; i < 30; i++) { await wait(100); const d = devs()[1]; if (d && /Release to lock/.test(d.textContent)) seen++; const hb = d && d.querySelector(".hb7"); if (hb) out.badgePx = parseFloat(getComputedStyle(hb).fontSize); }
        out.releaseMs = seen * 100; stopScenario();
        await play("morphe_hold_gesture_speed_swipe"); const speeds = [];
        for (let i = 0; i < 36; i++) { await wait(100); const h = devs()[1] && devs()[1].querySelector(".hg7"); if (h && speeds[speeds.length - 1] !== h.textContent) speeds.push(h.textContent); }
        out.speeds = speeds; stopScenario(); return out;
      });
      ok(r.plain.every(k => k === "list"), `Local Ghost history limit, Minimum and Maximum video length are plain rows: ${JSON.stringify(r.plain)}`);
      ok(r.sheet, `Videos opened from other apps: the Ask sheet fits the phone: ${JSON.stringify(r)}`);
      ok(r.morphe_ghost_play_local_history && r.morphe_ghost_play_view_history, `Keep / Open local Ghost history: the history dialog fits the phone, Close included: ${JSON.stringify(r)}`);
      ok(r.crop && r.pillShare < .3, `Show Ghost mode button: the phones use the room (top kept, larger) and the snackbar is a small share of the phone: ${JSON.stringify(r)}`);
      ok(r.releaseMs >= 1000 && r.badgePx >= 12, `Drag down to lock the speed: "Release to lock" stays 1 s or more, the lock badge is large: ${JSON.stringify(r)}`);
      const n = r.speeds.map(x => parseFloat(x)), top = Math.max(...n);
      ok(n.length >= 5 && top >= 4 && n[n.length - 1] < top && n.indexOf(top) < n.length - 1, `Drag sideways to change the speed: faster to the right (on to Fastest speed by itself), slower to the left: ${JSON.stringify(r.speeds)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "seekbar-stories-zoomed-with-jump-and-speed-readouts",
    report: "Dec 3 (Max, New tab review): seekbar stories \"hard to see the difference\", Replay slower stories \"appear almost the same\"; Max chose all three: zoom in on the seekbar (all seekbar settings), far-apart values, large readouts of the jump and the speed",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")];
        const out = {};
        await play("morphe_replay_video_seconds"); await wait(150);
        out.zoom = devs().map(d => d.classList.contains("crop7") && d.classList.contains("cbot7"));
        out.jumps = []; out.speed = [];
        for (let i = 0; i < 40 && out.jumps.filter(Boolean).length < 2; i++) { await wait(100);
          out.jumps = devs().map(d => (d.querySelector(".jr7") || {}).textContent || "");
        }
        await wait(400); out.speed = devs().map(d => { const e = d.querySelector(".sr7"); return e && getComputedStyle(e).opacity > .5 ? e.textContent : ""; });
        stopScenario();
        await play("morphe_hide_in_this_video_button"); await wait(150);
        out.zoomChip = devs().map(d => d.classList.contains("crop7") && d.classList.contains("cbot7"));
        stopScenario(); return out;
      });
      ok(r.zoom.length === 2 && r.zoom.every(Boolean) && r.zoomChip.length === 2 && r.zoomChip.every(Boolean), `seekbar stories (Rewind duration, Hide "In this video" button) zoom in on the seekbar: ${JSON.stringify(r)}`);
      ok(r.jumps.length === 2 && r.jumps.every(Boolean) && r.jumps[0] !== r.jumps[1], `Rewind duration: each phone shows its own jump readout, far apart: ${JSON.stringify(r)}`);
      ok(r.speed.some(t => /x$/.test(t)), `Rewind duration: the slowed speed shows as a readout: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-1-holds-and-paused-restore",
    report: "Dec 3 (Max, New tab review): Show Ghost mode button: \"the settings describes also a hold action to open quick controls which is not animated\"; Continue watching on startup: \"comes back in the miniplayer but paused or playing?\"",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        for (const k of ["morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button"]) {
          await play(k); let held = false, t0 = performance.now();
          while (performance.now() - t0 < (SCN_HOLD[k] || 3500) * scStretch) { const f = side(1) && side(1).querySelector(".finger"); if (f && f.classList.contains("hold")) held = true; await wait(50); }
          out[k] = { held, menu: !!(side(1) && /Timed Ghost mode/.test(side(1).textContent)), offMenu: !!(side(0) && side(0).querySelector(".dlg7")) };
        }
        await play("morphe_miniplayer_restore_session"); await wait(1900);
        const pp = () => side(1) && side(1).querySelector(".rs7 .pp7 path");
        out.paused = pp() ? pp().getAttribute("d") : ""; await wait(1600); out.playing = pp() ? pp().getAttribute("d") : "";
        out.play = P.play; out.pause = P.pause;
        stopScenario(); return out;
      });
      for (const k of ["morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button"]) ok(r[k].held && r[k].menu && !r[k].offMenu, `${k}: the hand holds the button and the quick controls open on On only: ${JSON.stringify(r[k])}`);
      ok(r.paused === r.play && r.playing === r.pause, `Continue watching on startup: the miniplayer comes back paused, then a tap plays it: ${JSON.stringify({ paused: r.paused === r.play, playing: r.playing === r.pause })}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-2d-copy-transcript-alignment-and-video-effects",
    report: "Dec 4 (New tab, batch 2d; Max on Video effect: \"what do you mean some effects can't be shown?\", chose Morphe's real shaders): Copy transcript, Include timestamps, Show in Shorts menus, Fullscreen video alignment, Show video alignment button, Video effect, Show Video effect menu, Edit video effects get stories drawn from Morphe's code",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const out = {};
        await play("morphe_copy_transcript", 2600);
        out.copy = devs().map(d => ({ btn: !!d.querySelector(".cpt7"), clip: !!d.querySelector(".clp7") }));
        await play("morphe_copy_transcript_timestamps", 2600);
        out.stamps = devs().map(d => (d.querySelector(".clp7") || {}).textContent || "");
        await play("morphe_copy_transcript_shorts_flyout", 1200);
        out.shorts = devs().map(d => { const t = [...d.querySelectorAll(".tgt7")].find(e => /Copy transcript/.test(e.textContent)); return !!t && !t.classList.contains("gone7"); });
        await play("morphe_fullscreen_video_alignment_button", 300);
        const tops = new Set(); for (let i = 0; i < 40; i++) { const d = devs().find(x => x.querySelector(".alb7")); if (d) tops.add(d.querySelector(".alv7").style.top); await wait(80); }
        out.align = { tops: tops.size, withButton: devs().filter(d => d.querySelector(".alb7")).length };
        setPref("morphe_fullscreen_video_alignment", "TOP"); commit(); await play("morphe_fullscreen_video_alignment", 600);
        out.alignSet = devs().map(d => d.querySelector(".alv7").style.top); setPref("morphe_fullscreen_video_alignment", "CENTER"); commit();
        const ents = entriesFor("morphe_video_effect");
        out.effects = { n: ents.length, first: ents[0], other: duoValues("morphe_video_effect").map(s => s[0]) };
        setPref("morphe_video_effect", "Black and white"); commit(); await play("morphe_video_effect", 600);
        // the picture each phone shows: how colourful it is (Black and white: none), read from its canvas or its plain video
        out.filters = devs().map(d => { const cv = d.querySelector("canvas"); if (!cv) return { canvas: false };
          const c = document.createElement("canvas"); c.width = 48; c.height = 27; const x = c.getContext("2d"); x.drawImage(cv, 0, 0, 48, 27);
          const px = x.getImageData(0, 0, 48, 27).data; let sat = 0, lit = 0; for (let i = 0; i < px.length; i += 4) { sat = Math.max(sat, Math.max(px[i], px[i + 1], px[i + 2]) - Math.min(px[i], px[i + 1], px[i + 2])); lit = Math.max(lit, px[i]); }
          return { canvas: true, sat, lit }; });
        setPref("morphe_video_effect", ""); commit();
        // every effect's own shader code compiles and draws (Max, Dec 4: Morphe's real shaders, no effect left plain)
        out.compiled = vfxEffects().filter(e => { const h = document.createElement("div"); h.style.cssText = "position:fixed;left:0;top:0;width:184px;height:102px"; const v = document.createElement("div"); v.style.cssText = "position:absolute;inset:0;background:" + ART[0]; h.appendChild(v); document.body.appendChild(h); const okd = vfxDraw(v, e.name); h.remove(); return okd; }).length;
        await play("morphe_video_effect_button_flyout", 4000);
        out.flyout = devs().map(d => ({ item: !!d.querySelector(".vfi7"), sheet: !!d.querySelector(".vfs7"), ticked: !!d.querySelector('.vfr7[data-v="Vivid colors"] svg') }));
        await play("morphe_video_effects_custom", 3200);
        const d = devs(), D = d[0].getBoundingClientRect(), btns = [...d[0].querySelectorAll(".dlg7 span")].filter(s => /^(Copy code|Cancel|Save)$/.test(s.textContent));
        out.custom = { phones: d.length, editor: /Edit effect/.test(d[0].textContent), btns: btns.length, inside: btns.every(b => { const R = b.getBoundingClientRect(); return R.left >= D.left - 1 && R.right <= D.right + 1 && R.bottom <= D.bottom + 1; }) };
        stopScenario(); return out;
      });
      ok(r.copy.filter(x => x.btn && x.clip).length === 1 && r.copy.filter(x => !x.btn && !x.clip).length === 1, `Copy transcript: only On has the copy button, and its tap shows the clipboard card: ${JSON.stringify(r.copy)}`);
      ok(r.stamps.some(t => t.includes("[00:04] Today: the roof")) && r.stamps.some(t => t && !t.includes("[")), `Include timestamps: the copied lines start with [mm:ss] on On only: ${JSON.stringify(r.stamps)}`);
      ok(r.shorts.filter(Boolean).length === 1, `Show in Shorts menus: Copy transcript is in the Short's menu on one side only: ${JSON.stringify(r.shorts)}`);
      ok(r.align.withButton === 1 && r.align.tops >= 3, `Show video alignment button: the taps move the film through Top, Center and Bottom: ${JSON.stringify(r.align)}`);
      ok(new Set(r.alignSet).size === 2, `Fullscreen video alignment: Center and Top place the film differently: ${JSON.stringify(r.alignSet)}`);
      ok(r.effects.n === 36 && r.effects.first.value === "" && r.effects.other[1] === "Black and white", `Video effect: Off and Morphe's 35 effects, compared with Black and white: ${JSON.stringify(r.effects)}`);
      ok(r.filters.filter(f => f.canvas && f.lit > 40 && f.sat <= 6).length === 1 && r.filters.filter(f => !f.canvas).length === 1, `Video effect: Black and white is drawn by its own shader code, grey: ${JSON.stringify(r.filters)}`);
      ok(r.compiled === r.effects.n - 1, `Video effect: all ${r.effects.n - 1} effects draw through Morphe's shader code: ${r.compiled}`);
      ok(r.flyout.filter(x => x.sheet && x.ticked).length === 1 && r.flyout.filter(x => !x.item && !x.sheet).length === 1, `Show Video effect menu: the item opens the Video effect sheet and Vivid colors gets ticked, on one side only: ${JSON.stringify(r.flyout)}`);
      ok(r.custom.phones === 1 && r.custom.editor && r.custom.btns === 3 && r.custom.inside, `Edit video effects: one phone, the effect editor opens with Copy code, Cancel and Save inside the phone: ${JSON.stringify(r.custom)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "haptic-switch-governs-every-buzz-of-its-feature",
    report: "Dec 4 (Max, New tab review): \"Enable haptic feedback\" one must influence the other animations. almost all the other related ones I approved showcase the animation WITH vibration as default but they all depend on this setting",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const marks = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = new Set(); const t0 = performance.now();
          while (performance.now() - t0 < ms * scStretch) { document.querySelectorAll("#canvas .vib7").forEach(v => seen.add(v.classList.contains("on") ? "on" : "off")); await wait(60); } return [...seen].sort(); };
        const out = {};
        for (const [gate, k, ms] of [["morphe_hold_gesture_haptic_feedback", "morphe_hold_gesture_lock", 3400], ["morphe_hold_gesture_haptic_feedback", "morphe_hold_gesture_speed_swipe", 4000], ["morphe_swipe_haptic_feedback", "morphe_swipe_press_to_engage", 2400]]) {
          setPref(gate, true); commit(); const on = await marks(k, ms);
          setPref(gate, false); commit(); const off = await marks(k, ms);
          out[k] = { on, off, own: await marks(gate, 2600) };
          setPref(gate, true); commit();
        }
        stopScenario(); return out;
      });
      for (const [k, v] of Object.entries(r)) {
        ok(v.on.join() === "on" && !v.off.length, `${k}: buzzes while its feature's haptic switch is on, and shows no vibrate mark at all while it is off: ${JSON.stringify(v)}`);
        ok(v.own.includes("on") && v.own.includes("off"), `${k}: the haptic switch's own story still compares a buzz with none: ${JSON.stringify(v.own)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "youtube-app-setting-dependency-locks-and-stays-shown",
    report: "Dec 4 (Max): Hide end screen suggested video works only while YouTube's own Autoplay next video is off: lock it like other locked settings, but keep it shown; detect this kind of dependency (on a YouTube app setting, not a Morphe one)",
    async run() {
      const { p, ctx, errors } = await open();
      const K = "morphe_hide_end_screen_suggested_video";
      const r = await p.evaluate(async K => {
        const row = () => document.querySelector(`#list .row[data-row="${K}"]`), wait = ms => new Promise(r => setTimeout(r, ms));
        // found from Morphe's description, not from a list of keys
        const found = Object.keys(PREF).filter(k => SHOWS_NOTHING_UNLESS[k]?.yt);
        goToSetting(K); await wait(1400);
        const out = { found, dis: !!row()?.classList.contains("dis"), short: row()?.querySelector(".need3")?.textContent || "", btn: !!row()?.querySelector("[data-ytapp]") };
        select("morphe_hide_end_screen_cards"); await wait(900);
        const u = row(); out.shownAfter = !!u && !u.closest(".gone") && u.offsetHeight > 0;
        out.upNextBefore = !!document.querySelector('#stage [data-k="morphe_hide_autoplay_preview"]');
        // "Take me" leads to YouTube's own setting (Max, Dec 5: "there's no button to take the user to the correct setting");
        // the web can only say where it is (the app opens YouTube's settings)
        const tk = row().querySelectorAll(".side button[data-ytgo]"); out.take = tk.length; tk[0]?.click(); await wait(400);
        out.said = document.querySelector("#snack, .snack")?.textContent || "";
        return out;
      }, K);
      ok(r.found.includes(K), `the YouTube app dependency was not found from Morphe's description: ${JSON.stringify(r.found)}`);
      ok(r.dis && /YouTube/.test(r.short) && /Autoplay next video/.test(r.short), `the card is not locked on YouTube's Autoplay next video: ${JSON.stringify(r)}`);
      ok(r.shownAfter, "the locked card was hidden once another setting was selected (it stays shown)");
      ok(r.upNextBefore, "with YouTube's autoplay on (its default) the end screen should show Up next");
      ok(r.take === 1 && /Autoplay next video/.test(r.said), `the lock's "Take me" should lead to YouTube's Autoplay next video (here: say where it is): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "watch-later-thumbnail-button-story-shows-every-action",
    report: "Dec 4 (Max): Show Watch later button on thumbnails: double check the completeness of its animation, since it does several things (button on thumbnails, check mark once saved, tap saves or removes, hold opens Save to playlist)",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_feed_watch_later_button");
        const seen = { icons: [], sheet: false, offButtons: -1 }, t0 = performance.now();
        while (performance.now() - t0 < 7000) {
          await new Promise(r => setTimeout(r, 50));
          const devs = [...document.querySelectorAll("#canvas .dev")]; if (devs.length < 2) continue;
          seen.offButtons = Math.max(seen.offButtons, devs[0].querySelectorAll(".wb7").length);
          const b = devs[1].querySelector(".wb7"); if (!b) continue;
          const ic = b.innerHTML.includes("M9 16.17") ? "check" : "clock"; if (seen.icons[seen.icons.length - 1] !== ic) seen.icons.push(ic);
          if (/Save video to/.test(devs[1].querySelector(".sh7")?.textContent || "")) seen.sheet = true;
        }
        return seen;
      });
      ok(r.offButtons === 0, `the Off phone shows a Watch later button: ${JSON.stringify(r)}`);
      ok(r.icons.join() .startsWith("clock,check,clock"), `the button should go clock, check mark (saved), clock (removed): ${JSON.stringify(r)}`);
      ok(r.sheet, "a hold on the button should open Save to playlist");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-titles-take-the-room-beside-them",
    report: "Dec 4 (Max, clean-design review): \"the title should however be a single line, there is space, instead of double line\" (Resolution on Quality button, locked; Automotive layout on car displays and Auto-hide navigation bar on car displays \"even with the extra (new) icon and lock icon\"; Remember playback speed on Shorts). \"elements cannot overlap but there is space. When settings are locked, there might not be space, but unlocking them might make new space which may need to animation of the title adjustment\"",
    limit: 180000,
    async run() {
      // the words of a card's title on one line (the lock, New tag and sub-options pill may go under them), and nothing
      // of the title over the toggle, the lock or the "Needs ..." line beside it (not the one-line titles of two-column
      // cells, cut with a fade and sliding, FIT_LINE)
      const probe = () => {
        window.__ttl = row => {
          const t = row.querySelector(":scope > .txt > .ttl"), ends = [];
          const walk = n => n.childNodes.forEach(c => { if (c.nodeType === 3) { const re = /\S+/g; let m; while ((m = re.exec(c.data))) { const g = document.createRange(); g.setStart(c, m.index); g.setEnd(c, m.index + m[0].length); ends.push(g.getBoundingClientRect().top); } } else if (c.nodeType === 1 && !c.classList.contains("tico") && c.tagName !== "svg") walk(c); });
          walk(t);
          const rg = document.createRange(); rg.selectNodeContents(t); const p = t.querySelector(".tico"), pb = p && getComputedStyle(p).display === "block" && p.getBoundingClientRect();
          const ink = [...rg.getClientRects()].filter(q => q.width > 0 && q.height > 0 && !(pb && q.left === pb.left && q.right === pb.right && q.top === pb.top));
          const pill = t.classList.contains("tpill") ? t.querySelector(".tico > .kidbtn:last-child") : null, cb = pill && pill.getBoundingClientRect();
          const parts = [...row.querySelectorAll(":scope > .side > *")].flatMap(c => { if (!c.matches(".need3")) return [c.getBoundingClientRect()]; const g = document.createRange(); g.selectNodeContents(c); return [...g.getClientRects()]; }).filter(q => q.width > 0 && q.height > 0);
          const hit = (a, q) => q.left < a.right && q.right > a.left && q.top < a.bottom && q.bottom > a.top;
          const inPill = q => cb && q.left >= cb.left - .5 && q.right <= cb.right + .5 && q.top >= cb.top - .5 && q.bottom <= cb.bottom + .5;
          const words = ink.filter(q => !inPill(q));
          return { oneLine: ends.length > 0 && Math.max(...ends) - Math.min(...ends) < 4, lines: Math.round(t.offsetHeight / parseFloat(getComputedStyle(t).lineHeight)), pillUp: !!cb,
            overlap: words.some(i => parts.some(q => hit(i, q)) || (cb && hit(i, cb))) || (!!cb && parts.some(q => hit(cb, q))) };
        };
      };
      for (const page of ["index.html", "appview.html"]) {
        const { f, ctx, errors } = await open(page, page === "appview.html" ? { viewport: { width: 900, height: 1000 } } : {});
        await f.evaluate(probe);
        const r = await f.evaluate(async () => {
          const out = { named: {}, overlap: [] };
          for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_hide_navigation_bar", "morphe_shorts_remember_playback_speed", "morphe_video_quality_dialog_button_resolution"]) {
            setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1100));
            const row = document.querySelector(`#list [data-row="${k}"]`); out.named[k] = row ? { ...__ttl(row), locked: row.classList.contains("dis") } : null;
            // (wrapped only where one line would come within the 6 px gap of the toggle: a machine's font metrics can leave
            // Remember playback speed on Shorts 1 px short, as on GitHub's runners, Dec 4)
            if (row) { const t = row.querySelector(":scope > .txt > .ttl"), c = row.querySelector(":scope > .side > :is(.lt7, .sw)"), g = document.createRange(); g.selectNodeContents(t); const p = t.querySelector(".tico"); if (p) g.setEndBefore(p);
              const n = t.cloneNode(true); n.querySelectorAll(".tico").forEach(e => e.remove()); n.style.cssText = "position:absolute;visibility:hidden;white-space:nowrap;width:max-content"; t.parentNode.appendChild(n); const w = n.getBoundingClientRect().width; n.remove();
              out.named[k].tight = !!c && t.getBoundingClientRect().left + w + 6 > c.getBoundingClientRect().left;
              const kb = t.querySelector(".tico > .kidbtn:last-child"); out.named[k].tightPill = !!c && !!kb && t.getBoundingClientRect().left + w + 6 > c.getBoundingClientRect().right - kb.offsetWidth; }
            if (row && row.classList.contains("dis")) {
              // one lock (the control's cover), and the "Needs ..." line and Take me centred under the control
              const sd = row.querySelector(":scope > .side"), c = sd.querySelector(":scope > .lt7, :scope > .sw"), cx = q => (q.left + q.right) / 2, h = c.getBoundingClientRect(), rr = row.getBoundingClientRect();
              out.named[k].titleLocks = row.querySelectorAll(":scope > .txt > .ttl .lk").length;
              out.named[k].offAxis = [...sd.querySelectorAll(":scope > .need3, :scope > .goto")].map(e => { const q = e.getBoundingClientRect(); return q.right >= rr.right - 5 ? 0 : Math.round(Math.abs(cx(q) - cx(h)) * 10) / 10; });
            }
          }
          for (const s of SECTIONS.filter(s => !s.keys)) {
            quickSection(s.id); await new Promise(r => setTimeout(r, 350));
            document.querySelectorAll("#list .row").forEach(row => { if (row.offsetWidth && !row.closest(".kin.duo2") && row.querySelector(":scope > .txt > .ttl") && row.querySelector(":scope > .side") && __ttl(row).overlap) out.overlap.push(s.id + ": " + row.dataset.row); });
          }
          return out;
        });
        // (the App view's page asks for no web font, so headless it draws in this machine's own sans-serif, wider than the
        // phone's Roboto: Remember playback speed on Shorts, and Auto-hide navigation bar on car displays beside its corner pill,
        // are a few px too long there, and are checked on the web page only)
        for (const [k, v] of Object.entries(r.named)) if (page === "index.html" || k !== "morphe_shorts_remember_playback_speed") ok(v && (v.oneLine || (k === "morphe_shorts_remember_playback_speed" && v.tight)) && !v.overlap, `${page}: ${k}: the title's words fit on one line beside its toggle, clear of it: ${JSON.stringify(v)}`);
        ok(r.named.morphe_video_quality_dialog_button_resolution.locked, `${page}: setup: Resolution on Quality button is shown locked`);
        // Dec 4 (Max, 16:33): "the 2 lock icons, redundant. remove the one inside the title"; "the orange/yellow text is poorly
        // positioned/alligned"; the sub-options pill "should move too" (the card one line shorter, not the pill on a line of its own;
        // unless the words would come within the gap of the corner pill, as with GitHub's font metrics)
        const res = r.named.morphe_video_quality_dialog_button_resolution;
        ok(res.titleLocks === 0, `${page}: a locked card shows its lock on its control only, not again in the title: ${JSON.stringify(res)}`);
        ok(res.offAxis.every(d => d <= 1.5), `${page}: the "Needs ..." line and Take me are centred under the locked control: ${JSON.stringify(res)}`);
        for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_hide_navigation_bar"]) if (page === "index.html" || k === "morphe_change_form_factor_car_display") ok((r.named[k].lines === 1 && r.named[k].pillUp) || (r.named[k].tightPill && !r.named[k].overlap), `${page}: ${k}: the sub-options pill moves up with the title (top right, above the toggle), no line of its own: ${JSON.stringify(r.named[k])}`);
        ok(!r.overlap.length, `${page}: no card title runs over its toggle, lock or "Needs ..." line: ${r.overlap.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
      // unlocking: on a narrow phone the locked card's title takes two lines; once its parent is on, the lock column's
      // room lets it lay out anew, its words gliding to their places
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 340, height: 800 } });
      await p.evaluate(probe);
      const u = await p.evaluate(async () => {
        const K = "morphe_video_quality_dialog_button_resolution", P = "morphe_video_quality_dialog_button";
        setPicker(false); setPref(P, false); commit(); goToSetting(K); await new Promise(r => setTimeout(r, 1100));
        const row0 = document.querySelector(`#list [data-row="${K}"]`), t0 = row0 && row0.querySelector(".txt > .ttl"), was = t0 && { locked: row0.classList.contains("dis"), h: t0.offsetHeight };
        const b = state[P]; setPref(P, true); afterChange(P, b);
        await new Promise(r => setTimeout(r, 60));
        const row = document.querySelector(`#list [data-row="${K}"]`), t = row.querySelector(".txt > .ttl");
        const gliding = t.getAnimations({ subtree: true }).filter(a => a.effect.target.classList.contains("twm")).length;
        await new Promise(r => setTimeout(r, 1200));
        const r1 = document.querySelector(`#list [data-row="${K}"]`);
        const t1 = r1.querySelector(".txt > .ttl"), words = s => s.replace(/\s+/g, " ").trim();
        return { was, gliding, after: { locked: r1.classList.contains("dis"), ...__ttl(r1), h: t1.offsetHeight, text: words(t1.textContent) === words(rowTitle(K)), left: r1.querySelectorAll(".ttl .tw, .ttl .twm").length } };
      });
      ok(u.was && u.was.locked && !u.after.locked, `setup: Resolution on Quality button starts locked and unlocks: ${JSON.stringify(u)}`);
      ok(u.gliding > 0, `unlocking Resolution on Quality button: the title's words glide to their new places: ${JSON.stringify(u)}`);
      ok(u.after.h <= u.was.h && !u.after.overlap && !u.after.left && u.after.text, `unlocked, the title takes no more lines than locked, clear of the toggle, and the glide leaves the title as it was drawn: ${JSON.stringify(u)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "player-buttons-sit-where-morphe-adds-them",
    report: "Dec 3 (Max, engine+ round 1): Loop video, Picture-in-Picture, Reload video, Save to Watch later, Playlist, Play all, the external download button and SponsorBlock's two buttons are added by Morphe with addTopControl, in the top row beside the video title; the preview drew them in the bottom row. Video delay's button shows the delay as its text, the preview showed a fixed \"ms\".",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const keys = ["loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button", "video_delay_button_overlay"];
        keys.forEach(k => setPref("morphe_" + k, true)); setPref("morphe_sb_enabled", true); setPref("morphe_sb_create_new_segment", true); setPref("morphe_sb_voting_button", true); commit();
        const where = (scene, k) => { const e = document.querySelector(`#stage [data-k="morphe_${k}"]`), v = e && e.closest(".video"); if (!e || !v) return null; const b = e.getBoundingClientRect(), q = v.getBoundingClientRect(); return Math.round(((b.top + b.bottom) / 2 - q.top) / q.height * 100); };
        const out = {};
        goToSetting("morphe_loop_video_button"); await wait(500); for (const k of keys) out[k] = where("player", k);
        out.delayText = (document.querySelector('#stage [data-k="morphe_video_delay_button_overlay"]') || {}).textContent?.trim();
        goToSetting("morphe_sb_voting_button"); await wait(500); for (const k of ["sb_create_new_segment", "sb_voting_button"]) out[k] = where("sponsorblock", k);
        return out;
      });
      const top = ["loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button", "sb_create_new_segment", "sb_voting_button"];
      ok(top.every(k => r[k] != null && r[k] < 50), `addTopControl buttons sit in the top half of the player: ${JSON.stringify(top.map(k => [k, r[k]]))}`);
      ok(r.video_delay_button_overlay > 50, `Video delay's button stays in the bottom row (addPlayerBottomButton): ${r.video_delay_button_overlay}`);
      ok(r.delayText === "0", `the Video delay button shows the delay (0 at the default), not "ms": ${JSON.stringify(r.delayText)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "storied-settings-stay-listed-and-their-story-stays-open",
    report: "Dec 3 (Max, engine+ round 2): stories approved for Quick download on tap, Show in-app notification for patch updates and Change share links to youtu.be. Given a story, the two Miscellaneous ones left the list, and picking Stable releases closed the preview under the story (Miscellaneous has no live preview).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const keys = ["morphe_external_downloader_quick_menu", "morphe_patches_update_notice", "morphe_replace_links_with_shortener"];
        const out = { stories: keys.filter(k => typeof SCN[k] === "function") };
        goToSetting("morphe_patches_update_notice"); await wait(800);
        out.sec = section; out.listed = ["morphe_patches_update_notice", "morphe_replace_links_with_shortener"].filter(k => document.querySelector(`#list [data-row="${k}"]`));
        const opt = [...document.querySelectorAll('#list button.opt[data-set="morphe_patches_update_notice"]')].find(o => o.dataset.val === "STABLE");
        if (opt) opt.click(); await wait(900);
        const stick = document.getElementById("stick"), dlg = document.querySelector("#canvas .pun7");
        out.open = { picked: !!opt, hidden: stick.hidden, noscene: stick.classList.contains("noscene"), shown: document.getElementById("canvas").classList.contains("show"), h: Math.round(stick.getBoundingClientRect().height) };
        await wait(2500); out.dialog = !!document.querySelector("#canvas .pun7");
        stopScenario(); return out;
      });
      ok(r.stories.length === 3, `the three approved settings have a story: ${JSON.stringify(r.stories)}`);
      ok(r.sec === "misc" && r.listed.length === 2, `Miscellaneous still lists both storied settings: ${JSON.stringify(r)}`);
      ok(r.open.picked && !r.open.hidden && !r.open.noscene && r.open.shown && r.open.h > 150, `picking Stable releases keeps the story's preview open: ${JSON.stringify(r.open)}`);
      ok(r.dialog, "the New patches available dialog shows in the story");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "video-delay-button-shows-in-the-playback-preview",
    report: "Dec 3 (Max, engine+ round 2): Video delay is in the Playback tab, whose preview drew nothing for it; approved: while its card is open the player shows Morphe's Video delay button with the delay as its text, in the bottom row.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const part = () => { const e = document.querySelector('#stage [data-k="morphe_video_delay"]'), v = e && e.closest(".video"); if (!e || !v || !e.offsetWidth) return null; const b = e.getBoundingClientRect(), q = v.getBoundingClientRect(); return { text: e.textContent.trim(), at: Math.round(((b.top + b.bottom) / 2 - q.top) / q.height * 100), right: Math.round(q.right - b.right) }; };
        const out = {};
        goToSetting("morphe_video_delay"); await wait(600); out.sec = section; out.open = part();
        setPref("morphe_video_delay", 250); commit(); await wait(400); out.changed = part();
        goToSetting("morphe_playback_speed_default"); await wait(600); out.other = part();
        return out;
      });
      ok(r.sec === "playback", `Video delay's card is in the Playback tab: ${r.sec}`);
      ok(r.open && r.open.text === "0" && r.open.at > 50 && r.open.right < 40, `with its card open, the player shows the Video delay button at the bottom right, reading 0: ${JSON.stringify(r.open)}`);
      ok(r.changed && r.changed.text === "250", `the button reads the new delay: ${JSON.stringify(r.changed)}`);
      ok(r.other === null, `another card open: no Video delay button: ${JSON.stringify(r.other)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "clean-design-words-follow-the-text-plan",
    report: "Dec 4 (Max, engine+ text check): in the clean design \"Layout updates\" (Disable layout updates) read \"Off: prevents the server from updating the app layout\" under its On | Off toggle, a double negative with an Off tag in both states. Every card gets ONE description that reads true under both positions, by one shared form per class (Hide/Show: the part and where; Disable: what On keeps, no negation; others: what On does), never one per state. The plan applies only in the clean design, and a rewrite shows only once approved (TEXT.proposed shows the proposals for review).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const k = "morphe_disable_layout_updates";
        const read = key => [false, true].map(v => { setPref(key, v); return summaryFor(key); });
        const row = key => { const e = document.querySelector(`#list [data-row="${key}"] .sum`); return e && e.textContent.trim(); };
        const out = { planned: !!TEXT_PLAN[k], normDefault: TEXT.norm }; const norm0 = TEXT.norm; TEXT.norm = false;
        out.perState = Object.keys(TEXT_PLAN).filter(x => TEXT_PLAN[x].on != null || TEXT_PLAN[x].off != null);
        TEXT.proposed = false; { const u = "morphe_disable_haptic_feedback_precise_seeking", had = TEXT_PLAN[u]; TEXT_PLAN[u] = { s: 0, summary: "A proposal not yet approved" }; // (every rewrite is approved now: a stand-in proposal)
          out.unapproved = read(u); TEXT.proposed = true; out.proposedShown = read(u); TEXT.proposed = false; if (had) TEXT_PLAN[u] = had; else delete TEXT_PLAN[u]; } out.approved = read(k);
        TEXT.proposed = true; out.clean = read(k);
        out.bad = Object.keys(TEXT_PLAN).filter(x => PREF[x] && PREF[x].type === "boolean").map(x => [x, summaryFor(x)]).filter(([x, t]) => /^(On|Off|Hide|Show):/.test(t || "") || (stateWord(x, false) === "On" && /^(prevents?|disables?|stops?|keeps?|allows?)\b|\b(not|never)\b/i.test(t || "")));
        goToSetting(k); await wait(500); out.row = row(k);
        setDesign("classic"); out.classic = read(k); setDesign("clean");
        TEXT.proposed = false;
        const nk = ["morphe_disable_playlist_autoplay", "morphe_disable_rolling_number_animations", "morphe_show_settings_button_type", "morphe_video_quality_dialog_button_resolution", "morphe_hold_gesture_lock_badge_always", "morphe_miniplayer_disable_horizontal_drag"];
        const sumOf = x => { setPref(x, false); return summaryFor(x); };
        const saved = Object.fromEntries(nk.map(x => [x, TEXT_PLAN[x]])); nk.forEach(x => delete TEXT_PLAN[x]); // the rule alone, as for a new setting
        out.normOff = nk.map(sumOf); TEXT.norm = true; out.norm = nk.map(sumOf); TEXT.norm = false;
        nk.forEach(x => { if (saved[x]) TEXT_PLAN[x] = saved[x]; });
        out.normWant = ["Playlists automatically advancing to the next video", "The counting animation on like counts and view counts", "Tap opens Morphe settings and long press opens YouTube settings, disable to swap", "Show the resolution, such as 1080, instead of a label such as FHD",
          "Shows the badge of a locked speed also when the player controls are not shown. When off, the badge shows together with the player controls", "Closing the miniplayer by swiping it sideways off-screen"];
        { const sh = "morphe_hide_horizontal_shelves", tp = TEXT_PLAN[sh]; delete TEXT_PLAN[sh]; TEXT.norm = true; goToSetting(sh); renderList(); await wait(400);
          const ul = document.querySelector(`#list [data-row="${sh}"] .sum ul.cols2`), cols = ul ? [...ul.querySelectorAll(":scope > li.col")] : [];
          const items = c => [...c.querySelectorAll("li")], lh = ul ? parseFloat(getComputedStyle(ul).lineHeight) : 0;
          out.shelves = ul && { packed: ul.classList.contains("packed"), cols: cols.length, n: cols.reduce((a, c) => a + items(c).length, 0),
            narrowFirst: cols.length === 2 && cols[0].getBoundingClientRect().width < cols[1].getBoundingClientRect().width,
            shortFirst: cols.length === 2 && (() => { const g = document.createElement("canvas").getContext("2d"), wd = x => (g.font = getComputedStyle(x).font, g.measureText(x.textContent).width);
              return Math.max(...items(cols[0]).map(wd)) <= Math.min(...items(cols[1]).map(wd)); })(),
            inOrder: cols.every(c => items(c).every((x, i, a) => !i || +a[i - 1].dataset.i < +x.dataset.i)),
            wraps: cols.reduce((a, c) => a + items(c).filter(x => x.getBoundingClientRect().height > lh * 1.5).length, 0),
            h: Math.round(ul.getBoundingClientRect().height), lh };
          if (ul) { // review 1's layout: even CSS columns beside the toggle
            const row = ul.closest(".row"), sum = ul.closest(".sum"); row.classList.remove("listUnder"); sum.style.marginRight = sum.style.marginTop = ""; ul.classList.remove("packed");
            ul.innerHTML = [...ul.querySelectorAll("li:not(.col)")].sort((a, b) => a.dataset.i - b.dataset.i).map(x => x.outerHTML).join("");
            out.shelvesEven = [Math.round(ul.getBoundingClientRect().height), [...ul.children].filter(x => x.getBoundingClientRect().height > lh * 1.5).length]; }
          TEXT.norm = false; if (tp) TEXT_PLAN[sh] = tp; renderList(); }
        { const cs = "morphe_disable_chapter_skip_double_tap", tp = TEXT_PLAN[cs]; delete TEXT_PLAN[cs]; TEXT.norm = true; out.chapter = sumOf(cs); TEXT.norm = false; if (tp) TEXT_PLAN[cs] = tp; }
        { const ft = "morphe_show_full_video_title"; TEXT.norm = true; out.fullTitle = [normSum(ft), sumOf(ft)]; TEXT.norm = false; }
        { const es = "morphe_hide_end_screen_suggested_video", had = SHOWS_NOTHING_UNLESS[es], tp = TEXT_PLAN[es]; delete TEXT_PLAN[es]; TEXT.norm = true;
          delete SHOWS_NOTHING_UNLESS[es]; out.esFree = sumOf(es); // no lock for YouTube's setting: Morphe's sentence stays (the lock is on main since bwpxk2, so taken off here)
          if (had && had.yt) SHOWS_NOTHING_UNLESS[es] = had; else SHOWS_NOTHING_UNLESS[es] = { rule: "true", yt: "yt:autoplay_next_video", want: false, short: "Needs YouTube's “Autoplay next video” off" };
          out.esLocked = sumOf(es); // the lock (core.js ytAppRules) names YouTube's setting: the sentence goes
          if (had) SHOWS_NOTHING_UNLESS[es] = had; else delete SHOWS_NOTHING_UNLESS[es]; TEXT.norm = false; if (tp) TEXT_PLAN[es] = tp; }
        TEXT.norm = norm0; return out;
      });
      ok(r.esLocked === "The suggested video overlay that appears after the video ends", `Hide end screen suggested video: once its lock names YouTube's "Autoplay next video", the clean description drops Morphe's "only works if autoplay is turned off" sentence: ${JSON.stringify(r.esLocked)}`);
      ok(/only works if autoplay/.test(r.esFree || ""), `without that lock the sentence stays (nothing else would say it): ${JSON.stringify(r.esFree)}`);
      ok(r.normDefault === true, "the shared form is on in the clean design (Max reviewed every card it changes, text reviews 1-3)");
      ok(r.planned, "the text plan has an entry for Disable layout updates");
      ok(!r.perState.length, `no card gets one description per state: ${JSON.stringify(r.perState)}`);
      ok(r.unapproved.every(t => t !== "A proposal not yet approved") && r.proposedShown.every(t => t === "A proposal not yet approved"), `a proposed rewrite does not show until approved, and shows for review: ${JSON.stringify([r.unapproved, r.proposedShown])}`);
      ok(r.approved.every(t => t === "App layout updates from the server"), `an approved rewrite (Disable layout updates, review 1) shows in the clean design: ${JSON.stringify(r.approved)}`);
      ok(r.clean[0] === r.clean[1] && r.clean[0] === "App layout updates from the server", `Layout updates: one description in both states, no Off: tag, no double negative: ${JSON.stringify(r.clean)}`);
      ok(r.row === r.clean[0], `the card in the list shows it: ${JSON.stringify(r.row)}`);
      ok(!r.bad.length, `no planned card shows a state tag, or a negation under a Disable card's On: ${JSON.stringify(r.bad)}`);
      ok(r.classic.every(t => t !== r.clean[0]), `the Morphe (classic) design keeps Morphe's own words: ${JSON.stringify(r.classic)}`);
      ok(JSON.stringify(r.norm) === JSON.stringify(r.normWant), `the shared form converts cards with no written words, keeps Morphe's Off-state details, keeps the verb in a comparison, uses plain words (review 1), keeps Morphe's own phrasing where it reads fine: ", disable to swap", "off-screen" (review 2): ${JSON.stringify(r.norm)}`);
      ok(r.normOff.every(t => /^Off:|^Prevents|^When enabled|^Show the|^Shows the|^Allows/.test(t)), `with the shared form off, cards keep their old words: ${JSON.stringify(r.normOff)}`);
      const sh = r.shelves || {};
      ok(sh.packed && sh.cols === 2 && sh.n === 11, `Hide horizontal shelves: all 11 shelves listed as bullets in two columns packed by width: ${JSON.stringify(r.shelves)}`);
      ok(sh.narrowFirst && sh.shortFirst && sh.inOrder, `the shortest shelves fill a narrower first column, the longer ones a wider second, each in Morphe's order (review 2): ${JSON.stringify(r.shelves)}`);
      ok(sh.h < r.shelvesEven[0] && sh.wraps < r.shelvesEven[1], `packing makes the list shorter with fewer shelves on two lines than review 1's even columns beside the toggle (${JSON.stringify(r.shelvesEven)} px, wrapped): ${JSON.stringify(r.shelves)}`);
      ok(r.chapter === "The two-finger double-tap gesture that skips chapters. May be accidentally triggered with one finger", `Double-tap chapter skip: the warning after "which may" is its own sentence (review 3): ${JSON.stringify(r.chapter)}`);
      ok(r.fullTitle[0] === null && r.fullTitle[1] === "Long video titles below the player on two lines instead of one", `Show full video title: a comparison keeps today's clean words, without "Shows" put back (review 2): ${JSON.stringify(r.fullTitle)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "turning-on-a-button-card-shows-the-button",
    report: "Dec 6 (Max): Show Replay slower button turned on (or off) only played its story and the button was nowhere in the preview; turned on, the story should stop and the player show the button, and a tap on the card or turning it off should play the story again",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const out = [];
      // (and the other cards that add a button on a screen their tab's preview draws: Max chose that scope, Dec 6)
      for (const K of ["morphe_replay_video_button", "morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button", "morphe_comment_search"]) {
        await p.evaluate(async K => { setPicker(false); setPref("morphe_ghost_play_enabled", true); setPref(K, false); commit(); goToSetting(K); await new Promise(r => setTimeout(r, 1500)); }, K);
        const st = () => p.evaluate(K => ({ story: $("canvas").classList.contains("show"), btn: !!document.querySelector(`#stage [data-k="${K}"]`), on: !!state[K] }), K);
        const sw = async () => { await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .side > :is(.sw, .lt7)`).click(), K); await sleep(900); };
        const card = async () => { const xy = await p.evaluate(K => { const q = document.querySelector(`#list [data-row="${K}"] .sum`).getBoundingClientRect(); return [q.x + 20, q.y + q.height / 2]; }, K); await p.touchscreen.tap(xy[0], xy[1]); await sleep(900); };
        const s0 = await st(); if (!s0.story) out.push(`${K}: setup: its story does not play when its card is chosen`);
        await sw(); const s1 = await st();
        if (!s1.on) out.push(`${K}: setup: did not turn on`);
        else if (s1.story || !s1.btn) out.push(`${K}: turned on, the preview ${s1.story ? "still plays the story" : ""}${!s1.btn ? " and the player has no such button" : ""}`);
        await card(); const s2 = await st(); if (!s2.story) out.push(`${K}: a tap on its card again does not play the story`);
        await sw(); const s3 = await st(); if (s3.on || !s3.story) out.push(`${K}: turned off, the story does not play`);
      }
      ok(!out.length, out.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "pressed-glass-moves-nothing-under-it",
    report: "Dec 6 (Max): pressing the sub-options pill of Player controls background (sub-options unfolded) made the pill flicker between three places, and the tap did nothing; the glass's own drawing made the list fit the title again every frame",
    async run() {
      // The glass draws into the page every frame of a press (its bubble, its lens copies after the part, its classes):
      // the list must not take that for a change (it fitted the title again every frame, and the pill's corner place
      // needed it to be its line's last child, which the lens copy following it broke). Held on the pill, the pill stays
      // where it is and the tap folds the sub-options; held on a toggle, the list sees no change but the glass's.
      const K = "morphe_hide_player_control_buttons_background", out = [];
      for (const width of [384, 360]) {
        const { p, ctx, errors } = await open("app/index.html", { touch: true, viewport: { width, height: 896 } });
        await p.evaluate(async K => { uiPick("glass"); setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1500));
          const b = () => document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`);
          if (b() && b().getAttribute("aria-expanded") !== "true") { b().click(); await new Promise(r => setTimeout(r, 900)); }
          document.querySelector(`#list [data-row="${K}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 900)); }, K);
        const xy = await p.evaluate(K => { const k = document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`); if (!k || k.getAttribute("aria-expanded") !== "true") return null; const q = k.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; }, K);
        if (!xy) { out.push(`${width}: setup: the sub-options pill is missing or folded`); await ctx.close(); continue; }
        // where the pill is in its card each frame, and every change the list sees that is not the glass's own
        await p.evaluate(K => { const W = window; W.__pl = []; W.__rec = [];
          W.__mo = new MutationObserver(rs => rs.forEach(r => { if (!(typeof glassOwns === "function" && glassOwns(r))) W.__rec.push(r.type + ":" + (r.attributeName || "") + ":" + (r.target.className || r.target.nodeName)); }));
          W.__mo.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true });
          const t0 = performance.now(), f = () => { const r = document.querySelector(`#list [data-row="${K}"]`), k = r && r.querySelector(".kidbtn:not(.kidin)"); if (k) { const q = k.getBoundingClientRect(), rr = r.getBoundingClientRect(); W.__pl.push([Math.round(q.x - rr.x), Math.round(q.y - rr.y)].join()); } if (performance.now() - t0 < 600) requestAnimationFrame(f); }; requestAnimationFrame(f); }, K);
        await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await sleep(500);
        const held = await p.evaluate(() => { __mo.disconnect(); return { places: [...new Set(__pl)], glass: liquidSessions.size, rec: __rec.slice(0, 6) }; });
        await p.mouse.up(); await sleep(1200);
        const exp = await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`)?.getAttribute("aria-expanded"), K);
        if (!held.glass) out.push(`${width}: setup: no glass on the held pill`);
        if (held.places.length > 1) out.push(`${width}: the held sub-options pill of Player controls background moved between ${held.places.join(" / ")}`);
        if (held.rec.length) out.push(`${width}: the list took the pill's glass for a change: ${held.rec.join(", ")}`);
        if (exp !== "false") out.push(`${width}: the tap on the sub-options pill did not fold the sub-options (aria-expanded ${exp})`);
        // a toggle held: the list sees no change but the glass's
        if (width === 384) {
          const t = await p.evaluate(async K => { const e = document.querySelector(`#list [data-row="${K}"] .side > .lt7`); if (!e) return null; e.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 600)); const q = e.getBoundingClientRect(); return [q.x + q.width * .25, q.y + q.height / 2]; }, K);
          if (!t) out.push("setup: no toggle on Player controls background");
          else {
            await p.evaluate(() => { window.__rec = []; __mo.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true }); });
            await p.mouse.move(t[0], t[1]); await p.mouse.down(); await sleep(450);
            const r = await p.evaluate(() => { __mo.disconnect(); return { glass: liquidSessions.size, rec: __rec.slice(0, 6) }; });
            await p.mouse.up(); await sleep(900);
            if (!r.glass) out.push("setup: no glass on the held toggle");
            if (r.rec.length) out.push(`the list took a held toggle's glass for a change: ${r.rec.join(", ")}`);
          }
        }
        if (errors.length) out.push(`${width}: ${errors.join("; ")}`);
        await ctx.close();
      }
      ok(!out.length, out.join("; "));
    },
  },
  {
    name: "big-moving-parts-keep-their-layer",
    report: "Dec 6 (Max): in Watch page, switching to Ambient mode flashed everything in the settings list (one blank frame on the phone as the list's slide-in ended and its layer was dropped); other cards may be affected",
    async run() {
      // every card with tabs, every tab: during the slide-in and once it has ended, the list stays promoted (will-change),
      // so the end of the slide-in never makes the browser draw the whole list again into the page
      const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true });
      await p.evaluate(async () => { uiPick("glass"); setPicker(false); quickSection("watch"); await new Promise(r => setTimeout(r, 900)); });
      const bad = await p.evaluate(async () => { const out = [], wait = ms => new Promise(r => setTimeout(r, ms));
        const promoted = () => /opacity/.test(getComputedStyle($("list")).willChange) && /transform/.test(getComputedStyle($("list")).willChange);
        for (const g of GROUPS.filter(g => g.tabs && g.tabs.length > 1)) for (const [id] of g.tabs) {
          if (!SECTIONS.some(s => s.id === id)) continue;
          switchSection(id); let mid = null; await wait(200); mid = promoted(); await wait(700);
          if (section !== id) { out.push(`${id}: setup: not shown`); continue; }
          if (!mid || !promoted()) out.push(`${g.title} > ${id}: the list has no layer of its own ${mid ? "after" : "during"} its slide-in`); }
        // (Dec 6 code review) the other big parts that move keep theirs at rest too, on the menu and on a screen: the
        // screen (card growth, Back swipe), the card menu (its growth out of the Back arrow) and the preview (tab slides)
        const big = where => { for (const [sel, need] of [[".editor", /transform/], ["#picker", /transform/], ["#stage", /transform/]]) { const e = document.querySelector(sel); if (!e || !need.test(getComputedStyle(e).willChange)) out.push(`${where}: ${sel} has no layer of its own at rest (will-change ${e && getComputedStyle(e).willChange})`); } };
        big("a screen"); setPicker(true); await wait(1500); big("the card menu"); setPicker(false); await wait(1500); big("back on a screen");
        return out; });
      ok(!bad.length, bad.slice(0, 10).join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-held-has-no-seam-and-tabs-swell-less",
    report: "Dec 5 (Max): pressing and holding Glass toggles and the top bar's icon buttons showed a vertical line down the middle of the glass (not on tabs, Original / Morphe or the menu's toggles); the tabs' pill should swell 15% less on a press; then buttons and icons bend 1.5 times as much (not toggles or tabs)",
    async run() {
      // The seam: a part narrower than its two rim bands (RIM_BAND each side, a toggle's half, an icon button) had its
      // sideways bend start at a third of its strength right at the middle, pushing left on one side and right on the
      // other. Every width a glass can have: the bend's two columns either side of the middle stay together.
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 800 } });
      const seams = await p.evaluate(() => { const out = [];
        for (const h of [28, 32, 36, 40, 48]) for (let w = 20; w <= 200; w += 3) {
          const cv = lqBendMap(w, h, h / 2, 0).cv, W = cv.width, H = cv.height, d = cv.getContext("2d").getImageData(0, Math.floor(H / 2), W, 1).data, m = Math.floor(W / 2);
          const jump = Math.abs(d[(m - 2) * 4] - d[(m + 1) * 4]); if (jump > 8) out.push(`${w}x${h}: ${jump}`); }
        return out; });
      ok(!seams.length, `the glass's bend jumps at its middle (a seam down a held glass) at ${seams.length} sizes: ${seams.slice(0, 8).join(", ")}`);
      // and the glass held on a toggle and on the search button really uses such a map, with no jump at its middle
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); });
      const hold = async (sel, fx, read) => {
        const xy = await p.evaluate(([sel, fx]) => { const t = document.querySelector(sel); if (!t) return null; if ($("list").contains(t)) { const sc = $("scroller"), st = $("stick").getBoundingClientRect(), sr = sc.getBoundingClientRect(), q = t.getBoundingClientRect(), k = sr.height / sc.clientHeight; sc.scrollTop += (q.top + q.height / 2 - (st.bottom + sr.bottom) / 2) / k; } else t.scrollIntoView({ block: "center" }); const r = t.getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        if (!xy) return { miss: sel }; await sleep(700);
        const xy2 = await p.evaluate(([sel, fx]) => { const r = document.querySelector(sel).getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        const hit = await p.evaluate(([sel, xy]) => document.querySelector(sel).contains(document.elementFromPoint(xy[0], xy[1])), [sel, xy2]);
        if (!hit) return { miss: sel, xy: xy2 };
        await p.mouse.move(xy2[0], xy2[1]); await p.mouse.down(); await sleep(450);
        const r = await p.evaluate(read); await p.mouse.up(); await sleep(1200); return r; };
      const mapJump = () => { const s = [...liquidSessions].at(-1); if (!s) return { none: true, n: liquidSessions.size }; const all = [...liquidSessions].map(x => x.kind.name).join(); const m = s.maps; if (!m || !m.cv) return { kind: s.kind.name, caps: true, all };
        const cv = m.cv, W = cv.width, H = cv.height, d = cv.getContext("2d").getImageData(0, Math.floor(H / 2), W, 1).data, k = Math.floor(W / 2);
        // (and how far it bends for its swell: the warp pass's scale over 2 x swell x press x WARP_PX)
        const b = s.bub.getBoundingClientRect(), f = s.fillEl.getBoundingClientRect(), sc = (b.width / f.width + b.height / f.height) / 2, dm = s.filter.d, ws = +dm[dm.length === 3 ? 1 : 0].getAttribute("scale");
        return { kind: s.kind.name, all, w: s.mw, jump: Math.abs(d[(k - 2) * 4] - d[(k + 1) * 4]), bend: +(ws / (2 * sc * Math.max(0, s.p) * WARP_PX)).toFixed(2) }; };
      const tg = await hold('#list [data-row="morphe_hide_share_button"] .lt7', .5, mapJump);
      ok(tg.kind && tg.jump <= 8, `a toggle's held glass bends with a jump at its middle: ${JSON.stringify(tg)}`);
      await p.evaluate(() => { $("scroller").scrollTop = 0; }); await sleep(900);
      const ic = await hold("#btnSearch", .5, mapJump);
      ok(ic.kind && ic.jump <= 8, `the search button's held glass bends with a jump at its middle: ${JSON.stringify(ic)}`);
      // the buttons' glass bends 1.5 times as far as a toggle's (Max, Dec 5: pills like buttons and icons, not toggles or tabs)
      ok(Math.abs(tg.bend - 1) < .12, `a toggle's held glass no longer bends as far as before: ${JSON.stringify(tg)}`);
      ok(Math.abs(ic.bend - 1.5) < .15, `the search button's held glass does not bend 1.5 times as far as a toggle's: ${JSON.stringify(ic)}`);
      await p.keyboard.press("Escape"); await sleep(600);
      // the tabs' pill: 15% less swell than the other parts' glass (SWELL .3 -> .255), measured on the held glass
      const swellOf = () => { const s = [...liquidSessions].at(-1); if (!s) return null; const b = s.bub.getBoundingClientRect(), f = s.fillEl.getBoundingClientRect(); return { kind: s.kind.name, p: s.p, k: s.p > .5 ? (b.width / f.width - 1) / s.p : null }; };
      const tab = await p.evaluate(() => { const row = [...document.querySelectorAll(".tabs7")].find(e => e.offsetWidth && !e.classList.contains("lenscopy")); if (!row) return null; const t = row.querySelector('.tab7[aria-selected="true"]'); t.id = t.id || "rgTabHeld"; return "#" + t.id; });
      ok(tab, "setup: no tab row in view");
      const ts = await hold(tab, .5, swellOf);
      ok(ts && ts.kind === "tabs" && ts.k !== null && Math.abs(ts.k - .3 * .85) < .02, `the tabs' held pill does not swell 15% less than SWELL (.3 x .85 = .255): ${JSON.stringify(ts)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-lens-words-keep-their-colour-and-place",
    report: "Dec 5 (Max, Original/Morphe GIF): in Glass a toggle's words turned black, flashed grey then black, and the whole line shifted down, then up after the glass had gone; then (Dec 5, 17:13) the words the tap leaves shifted with the target",
    async run() {
      // Light mode, a 2x screen (the README films; a phone of 3x and more draws the words unzoomed anyway), Full and
      // Light glass: a tap on Hide | Show, filmed frame by frame. The words the glass's copy draws must keep the toggle's
      // own grey (the three colour passes were joined with a screen blend, which joins their alphas: .76 grey came out
      // black) and, once the glass is calm, its own place (the copy zoomed for sharpness drew them a pixel lower).
      const bad = [];
      for (const tier of [2, 1]) {
        const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true, dpr: 2 });
        await p.evaluate(() => { for (const k of ["tut-tabs", "tut-clean", "tut-grouped", "tut-groups"]) localStorage.setItem("morphe-visual-editor-v1-" + k, "1"); });
        await p.evaluate(t => { uiPick("glass"); glassForced = t; glassTierApply(); design = "clean"; setPicker(false); renderAll(); }, tier); await sleep(800);
        await p.evaluate(() => goToSetting("morphe_hide_cast_button")); await sleep(1500);
        const sel = '#list .lt7[data-sw="morphe_hide_cast_button"]';
        await p.evaluate(s => document.querySelector(s)?.scrollIntoView({ block: "center" }), sel); await sleep(700);
        const geo = await p.evaluate(([s, t]) => { const b = document.querySelector(s); if (!b || $("phone").dataset.gt !== String(t) || !document.querySelector(".theme-glass")) return null;
          const r = b.getBoundingClientRect(), sp = [...b.querySelectorAll(":scope > span")], txt = e => { const q = document.createRange(); q.selectNodeContents(e); const x = q.getBoundingClientRect(); return [x.left - r.left, x.right - r.left]; };
          return { clip: { x: r.left, y: r.top - 6, width: r.width, height: r.height + 12 }, words: sp.map(txt), at: b.dataset.at, tap: [r.left + r.width * (b.dataset.at === "r" ? .27 : .73), r.top + r.height / 2] }; }, [sel, tier]);
        if (!geo) { bad.push(`tier ${tier}: setup: no Glass toggle at that level`); await ctx.close(); continue; }
        const shot = async () => (await p.screenshot({ clip: geo.clip })).toString("base64");
        const before = await shot();
        // each frame: the picture, whether the copy draws each word, how pressed the glass is, where it is
        const look = () => p.evaluate(s => { const b = document.querySelector(s), c = document.querySelector(".lenscopy.lqcopy"), ss = [...liquidSessions][0], r = b && b.getBoundingClientRect(), q = document.querySelector(".lqbub")?.getBoundingClientRect();
          return { st: ss ? `${ss.zoomed ? "zoomed" : "plain"} p${ss.p.toFixed(2)} copy:${ss.twins.map(t => t.classList.contains("lensin") ? 1 : 0).join("")}${c && c.style.filter && c.style.filter !== "none" ? "+filter" : ""}${ss.zc ? ` zoomed copy:${ss.zc.twins.map(t => t.classList.contains("lensin") ? 1 : 0).join("")}${ss.zc.el.style.filter && ss.zc.el.style.filter !== "none" ? "+filter" : ""}` : ""}` : "", copy: !!c, lensin: b ? [...b.querySelectorAll(":scope > span")].map(e => e.classList.contains("lensin")) : [], p: ss ? ss.p : null, glass: q && r ? [q.left - r.left, q.right - r.left] : null }; }, sel);
        await p.touchscreen.tap(geo.tap[0], geo.tap[1]);
        const frames = [];
        for (let i = 0; i < 60; i++) { const st = await look(), img = await shot(); frames.push({ ...st, img }); if (!st.copy && !st.glass && i > 4) break; }
        await sleep(600); const after = await shot();
        // per picture: the darkest pixel, and each word's ink centre (device pixels), read in the page
        const m = await p.evaluate(async ([list, words]) => {
          const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const W = imgs[0].width, H = imgs[0].height, k = W / (words[1][1] + 8), cv = document.createElement("canvas"); cv.width = W; cv.height = H; const cx = cv.getContext("2d", { willReadFrequently: true });
          return imgs.map(im => { cx.clearRect(0, 0, W, H); cx.drawImage(im, 0, 0); const d = cx.getImageData(0, 0, W, H).data; let min = 255;
            const L = i => .299 * d[i] + .587 * d[i + 1] + .114 * d[i + 2];
            for (let i = 0; i < d.length; i += 4) min = Math.min(min, L(i));
            const cy = words.map(([a, b]) => { let sw = 0, sy = 0; for (let y = 0; y < H; y++) for (let x = Math.floor(a * k); x < Math.ceil(b * k); x++) { const v = L((y * W + x) * 4); if (v < 200) { sw += 200 - v; sy += (200 - v) * y; } } return sw ? sy / sw : -1; });
            // (and each word's ink column by column, CSS px: the words the tap leaves are measured only where the glass is not)
            const col = words.map(([a, b]) => { const out = []; for (let x = Math.floor(a * k); x < Math.ceil(b * k); x++) { let sw = 0, sy = 0; for (let y = 0; y < H; y++) { const v = L((y * W + x) * 4); if (v < 200) { sw += 200 - v; sy += (200 - v) * y; } } out.push([(x + .5) / k, sw, sy]); } return out; });
            return { min, cy, col }; }); }, [[before, after, ...frames.map(f => f.img)], geo.words]);
        const [mb, ma] = m, fm = m.slice(2), rest = Math.min(mb.min, ma.min);
        if (!frames.some(f => f.copy)) bad.push(`tier ${tier}: setup: the glass's copy of the words never showed (${frames.length} frames)`);
        // colour: no frame darker than the words at rest (the glass's rim and the thumb are lighter than the grey words)
        const dark = fm.map((x, i) => [Math.round(x.min), i]).filter(([v]) => v < rest - 25);
        if (dark.length) bad.push(`tier ${tier}: the words went darker than their own grey (${Math.round(rest)} at rest) in ${dark.length} frames: ${dark.slice(0, 6).map(([v, i]) => `frame ${i}: ${v}`).join(", ")}`);
        // place: a word the copy draws while the glass is calm and clear of that word sits where it rests
        const moved = [];
        frames.forEach((f, i) => { if (!f.copy || f.p === null || Math.abs(f.p) > .15) return;
          geo.words.forEach(([a, b], w) => { if (!f.lensin[w] || f.glass && f.glass[1] > a - 2 && f.glass[0] < b + 2) return;
            const ref = ma.cy[w], d = fm[i].cy[w] - ref; if (ref > 0 && fm[i].cy[w] > 0 && Math.abs(d) > .75) moved.push(`frame ${i} word ${w + 1}: ${d > 0 ? "+" : ""}${d.toFixed(2)} px`); }); });
        // and the words the tap leaves keep their place all along, while the glass is away from them: only the part the
        // glass goes to may move (Max, Dec 5: "it should only do this for 1 toggle option at a time, the target, not both")
        // (measured on the columns of the word the glass is not over, its rim and 3 px around it left out: a rim over
        // the first letter hides that letter's top and moved the whole word's ink centre down by 2 px on GitHub's runners)
        const left = geo.at === "r" ? 1 : 0;
        const cyOn = (cols, keep) => { let sw = 0, sy = 0; cols.forEach((c, j) => { if (keep[j]) { sw += c[1]; sy += c[2]; } }); return sw ? sy / sw : -1; };
        frames.forEach((f, i) => { if (!f.copy || !f.lensin[left]) return;
          const keep = ma.col[left].map(([x]) => !f.glass || x < f.glass[0] - 3 || x > f.glass[1] + 3), n = keep.filter(Boolean).length;
          if (n < keep.length * .5) return; // (the glass is over most of it: there it bends it)
          const ref0 = cyOn(ma.col[left], keep), now = cyOn(fm[i].col[left], keep), d = now - ref0;
          if (ref0 > 0 && now > 0 && Math.abs(d) > .75) moved.push(`frame ${i} word ${left + 1} (the one left): ${d > 0 ? "+" : ""}${d.toFixed(2)} px [${f.st}]`); });
        const calm = frames.filter(f => f.copy && f.p !== null && Math.abs(f.p) <= .15).length;
        if (!calm) bad.push(`tier ${tier}: setup: no frame with a calm glass and its copy (${frames.length} frames)`);
        if (moved.length) bad.push(`tier ${tier}: words drawn by the glass's copy sit off their own place: ${moved.slice(0, 6).join(", ")}`);
        if (errors.length) bad.push(`tier ${tier}: ${errors.join("; ")}`);
        await ctx.close();
      }
      // the same three-pass split bends the glass wheel's numbers and the unlock doors (layout.js lensInstance, split):
      // grey words bent by it by next to nothing keep their own grey
      { const { p, ctx } = await open("app/index.html", { light: true, dpr: 2 });
        const clip = await p.evaluate(() => { const e = document.createElement("div"); e.id = "lsTest"; e.style.cssText = "position:fixed;left:20px;top:200px;width:160px;height:44px;line-height:44px;font:600 26px sans-serif;color:rgba(20,24,34,.76);background:transparent;z-index:2147483647";
          e.textContent = "Show 12"; const w = document.createElement("div"); w.style.cssText = "position:fixed;left:0;top:180px;width:220px;height:90px;background:#fff;z-index:2147483646"; document.body.append(w, e); return { x: 10, y: 190, width: 190, height: 66 }; });
        await sleep(200); const plain = (await p.screenshot({ clip })).toString("base64");
        await p.evaluate(() => { const e = $("lsTest"); window.__ls = lensInstance(e, lensMap(160, 44, 12, LENS_MOTION), 160, 44, { split: .3 }); window.__ls.place(0, 0); window.__ls.set(.0001); });
        await sleep(200); const bent = (await p.screenshot({ clip })).toString("base64");
        const mins = await p.evaluate(async list => { const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const cv = document.createElement("canvas"); cv.width = imgs[0].width; cv.height = imgs[0].height; const cx = cv.getContext("2d", { willReadFrequently: true });
          return imgs.map(im => { cx.clearRect(0, 0, cv.width, cv.height); cx.drawImage(im, 0, 0); const d = cx.getImageData(0, 0, cv.width, cv.height).data; let m = 255; for (let i = 0; i < d.length; i += 4) m = Math.min(m, .299 * d[i] + .587 * d[i + 1] + .114 * d[i + 2]); return Math.round(m); }); }, [plain, bent]);
        if (mins[1] < mins[0] - 12) bad.push(`the split bend (glass wheel, unlock doors) draws grey words darker: darkest ${mins[1]} against ${mins[0]} unbent`);
        await ctx.close(); }
      ok(!bad.length, "Hide Cast button toggle, light mode: " + bad.join("; "));
    },
  },
  {
    name: "locked-card-shows-no-value-as-chosen",
    report: "Dec 5 (Max): \"in the demo the locked setting is set to show which makes no sense\" (End screen suggested video, locked: its Hide/Show toggle sat on Show under the see-through Glass lock); the same for every locked card",
    async run() {
      const { p, ctx, errors } = await open();
      const bad = [];
      for (const d of ["glass", "yt"]) {
        const r = await p.evaluate(async d => {
          uiPick(d); await new Promise(r => setTimeout(r, 700));
          const out = []; let rows = 0;
          for (const sec of SECTIONS.map(x => x.id)) {
            switchSection(sec); await new Promise(r => setTimeout(r, 120));
            for (const row of document.querySelectorAll("#list .row.dis[data-row]")) {
              rows++;
              const lit = [...row.querySelectorAll(".side > .lt7 > i, .seg3-th")].filter(e => getComputedStyle(e).visibility !== "hidden");
              const sw = row.querySelector(".side > .sw[aria-checked=true]"), swOn = sw && getComputedStyle(sw, "::after").visibility !== "hidden";
              const opt = [...row.querySelectorAll(".ctl .opt[aria-pressed=true]")].filter(e => !/rgba\(0, 0, 0, 0\)|transparent/.test(getComputedStyle(e).backgroundColor));
              if (lit.length || swOn || opt.length) out.push(row.dataset.row);
            }
          }
          return { rows, out: [...new Set(out)] };
        }, d);
        if (!r.rows) bad.push(`${d}: no locked card seen`);
        if (r.out.length) bad.push(`${d}: ${r.out.length} locked cards show a value as chosen: ${r.out.slice(0, 6).join(", ")}`);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];

(async () => {
  const dir = buildSite(), srv = await serve(dir);
  BASE = `http://localhost:${srv.address().port}/`;
  browser = await chromium.launch();
  let fails = 0;
  for (const c of CHECKS.filter((c, i) => (!ONLY || ONLY.split(",").some(o => c.name.includes(o))) && i % SHARDS === SHARD - 1)) {
    const t0 = Date.now();
    // a check that hangs fails by name after two minutes (or its own limit), and the run goes on (on GitHub a hang
    // cancelled the whole job)
    const ms = c.limit || 120000;
    let lim; const limit = new Promise((_, no) => { lim = setTimeout(() => no(new Error(`still running after ${ms / 1000} s (hung)`)), ms); });
    try { await Promise.race([c.run(), limit]); console.log(`ok   ${c.name} (${Date.now() - t0} ms)`); }
    catch (e) { fails++; console.log(`FAIL ${c.name}: ${e.message}\n     guards: ${c.report}`); }
    finally { clearTimeout(lim); }
  }
  await browser.close(); srv.close(); fs.rmSync(dir, { recursive: true, force: true }); fs.rmSync(dir + ".av", { recursive: true, force: true });
  console.log(fails ? `${fails} check(s) failed` : "all checks passed");
  process.exit(fails ? 1 : 0);
})();
