#!/usr/bin/env node
// bench: what a tap costs, for two builds of the editor in turn, on the real clock (Dec 25).
//
//   node tools/bench/bench.js old=<editor folder> new=<editor folder> [--rounds 5] [--slow 4] [--only value,feed]
//        [--theme glass|m3|yt] [--light] [--gpu] [--json <file>]          the ordinary run: no tracing
//   ... --trace <folder>     where the time goes: every tap traced, by thread; its times are longer, never quote them
//   ... --ends               when the motion is over: asks the page at every frame, which costs time too
//   ... --cold               each tap is the first in a new browser (--rest ms: how long the menu rests before it, 1000)
//   ... --quick              do not wait until the page has shown itself every look (half a minute): to try a scenario, not to quote
//   ... --gpu --hz <n>     on this computer's graphics card, at its screen's rate (n: that rate): what a fast screen changes
//   ... --aa                 allow two folders with the same files: what the machine alone makes of the difference
//
// Both builds stay open, each in a browser of its own, and are tapped in turn (old new, new old...), so a slow moment
// of the machine meets both. A tap counts only if what it should change has changed; a tap that did not, or that has no
// frames, is a failed sample: it is counted and left out, never a 0. All times are ms:
//   press    finger down to the end of the page's first frame after it (the page's own work; not yet on the screen)
//   tap      finger up to the end of the first frame that shows what the tap changed
//   worst    longest time between two frames of the page in the 900 ms after the finger went up
//   p95      of those times over all taps of a build together
//   missed   frame deadlines missed in a row at the worst place (60 a second, or --hz)
//   work     main thread time from finger down to the end of those 900 ms; script, style and layout are parts of it
//   after    main thread time in the second that follows (work put off is still work)
// "Frames" are requestAnimationFrame calls: when the page was asked for a frame, not when one was shown. Only --trace
// knows of frames shown (Chromium's own PipelineReporter), and headless there is no screen at all.
"use strict";
const fs = require("fs"), path = require("path"), cp = require("child_process"), os = require("os"), crypto = require("crypto");
const { chromium } = require("playwright"), { serve, arg } = require("../lib.js"), { routeFonts, robotoFound } = require("../fonts.js"), { python } = require("../python.js");
const builds = process.argv.slice(2).map(a => /^(\w+)=(.+)$/.exec(a)).filter(Boolean).map(m => ({ name: m[1], dir: path.resolve(m[2]) }));
if (builds.length !== 2) { console.log("two builds are needed: old=<editor folder> new=<editor folder>"); process.exit(2); }
const ROUNDS = +arg("rounds", 5), SLOW = +arg("slow", 4), THEME = arg("theme", "glass"), COLD = !!arg("cold"), REST = +arg("rest", 1000), ENDS = !!arg("ends"), TRACE = arg("trace"), ONLY = arg("only") && String(arg("only")).split(",");
const WINDOW = 900, AFTER = 1000, HOLD = +arg("hold", 60), GPU = !!arg("gpu"), FRAME = 1000 / +arg("hz", 60);

// ---- what is tapped: [section, or "menu"; what to press; what must be different afterwards] --------------
const pref = k => `prefValues[${JSON.stringify(k)}]`, sw = k => [`#list .lt7[data-sw="${k}"]`, pref(k)], opt = k => [`#list .opt[data-set="${k}"][aria-pressed=false]`, pref(k)];
const SHOWN = `[section, document.documentElement.classList.contains("menupage")].join()`;
const SCEN = {
  value_look: ["look", ...opt("morphe_searchbar_type")],
  value_mini: ["miniplayer", ...opt("morphe_miniplayer_type")],
  value_quality: ["playback", ...opt("morphe_video_quality_default_wifi")],
  value_shorts: ["shorts", ...opt("morphe_shorts_playback_speed_default")],
  value_sb: ["sponsorblock", ...opt("morphe_sb_sponsor")],
  switch_feed: ["feed", ...sw("morphe_hide_playlist_cards")],
  switch_player: ["player", ...sw("morphe_hide_collapse_button")],
  switch_seekbar: ["seekbar", ...sw("morphe_seekbar_thumbnail_preview")],
  switch_niconico: ["danmaku", ...sw("morphe_niconico_comments")],
  switch_ghost: ["ghost", ...sw("morphe_ghost_play_enabled")],
  original_player: ["player", ".appbar .seg > button[aria-pressed=false]", "mode"],
  original_feed: ["feed", ".appbar .seg > button[aria-pressed=false]", "mode"],
  dropdown: ["comments", "#list .selbtn", `$("dlg").classList.contains("open")`],
  fold: ["feed", "#list .bandbtn", "[...folded].join()"],
  tab: ["player", "#tabs [data-tab=fullscreen]", "section"],
  tab_niconico: ["comments", "#tabs [data-tab=danmaku]", "section"],
  card_feed: ["menu", "#pickGrid [data-group=g_feed]", SHOWN],
  card_player: ["menu", "#pickGrid [data-group=g_player]", SHOWN],
  back_feed: ["feed", "#btnBack", SHOWN],
  search: ["feed", "#btnSearch", "searching"],
};
const names = Object.keys(SCEN).filter(n => !ONLY || ONLY.some(o => n.startsWith(o)));
if (!names.length) { console.log("nothing to tap: " + arg("only") + ". There is " + Object.keys(SCEN).join(", ")); process.exit(2); }

const sleep = ms => new Promise(r => setTimeout(r, ms)), sorted = a => [...a].sort((x, y) => x - y);
const quant = (a, q) => { const s = sorted(a); return s.length ? s[Math.min(s.length - 1, Math.floor(q * s.length))] : NaN; };
const median = a => { const s = sorted(a), n = s.length; return n ? (s[(n - 1) >> 1] + s[n >> 1]) / 2 : NaN; };
const files = (d, at = "") => fs.readdirSync(path.join(d, at), { withFileTypes: true }).sort((a, b) => (a.name < b.name ? -1 : 1)).flatMap(e => e.isDirectory() ? files(d, path.join(at, e.name)) : [path.join(at, e.name)]);
function site(b) {
  const out = fs.mkdtempSync(path.join(os.tmpdir(), "bench-")); fs.rmSync(out, { recursive: true });
  cp.execFileSync(...python([path.join(b.dir, "app", "build_app_view.py"), out]), { stdio: "ignore" });
  const h = crypto.createHash("sha256"); for (const f of files(out)) h.update(f.replace(/\\/g, "/")).update(fs.readFileSync(path.join(out, f), "utf8").replace(/\r\n/g, "\n"));
  return Object.assign(b, { out, sha: h.digest("hex").slice(0, 12) });
}

// ---- in the page: the clock of one tap ----------------------------------------------------------------------
function PAGE() {
  window.__bench = {
    arm(proof, ms, ends) {
      const B = { ev: {}, f: [], done: null }, was = JSON.stringify((0, eval)(proof)), on = t => addEventListener(t, e => { if (!(t in B.ev)) B.ev[t] = [e.timeStamp, performance.now()]; if (t === "pointerup") stop = e.timeStamp + ms; }, { capture: true, passive: true, signal: off.signal });
      const off = new AbortController(), ch = new MessageChannel(); let stop = Infinity, moved = null;
      ["pointerdown", "pointerup", "click"].forEach(on);
      ch.port1.onmessage = e => { B.f[e.data][1] = performance.now(); }; // (runs once the frame's style, layout and paint are done)
      B.done = new Promise(res => {
        const step = t => {
          const now = performance.now(); if (now < stop) { B.f.push([now, null]); ch.port2.postMessage(B.f.length - 1); if (ends && (stillMoving() || document.querySelector(".editor")._grow)) moved = now; requestAnimationFrame(step); return; }
          off.abort(); res({ ev: B.ev, f: B.f, moved, changed: JSON.stringify((0, eval)(proof)) !== was });
        };
        requestAnimationFrame(step);
      });
      window.__tap = B;
    },
  };
}
async function open(b) {
  const br = await chromium.launch(GPU ? { channel: "chromium", ignoreDefaultArgs: ["--disable-gpu", "--use-angle=swiftshader-webgl", "--enable-unsafe-swiftshader"], args: ["--ignore-gpu-blocklist", "--enable-gpu-rasterization", "--use-angle=d3d11"] } : {});
  const ctx = await br.newContext({ viewport: { width: 360, height: 744 }, deviceScaleFactor: 3, hasTouch: true, isMobile: true, colorScheme: arg("light") ? "light" : "dark" }), p = await ctx.newPage(), errors = [];
  p.on("pageerror", e => errors.push(e.message)); await routeFonts(p); await p.addInitScript(PAGE);
  await p.addInitScript(() => { for (const x of ["torial", "t-tabs", "t-clean", "t-grouped"]) localStorage.setItem("morphe-visual-editor-v1-tu" + x, "1");
    // (app-post.js simWatch: a loop the page in a browser runs in every frame, and the app never; it kept a resting page busy)
    const raf = requestAnimationFrame; window.requestAnimationFrame = f => f.name === "simWatch" ? 0 : raf(f); });
  const cdp = await ctx.newCDPSession(p), browser = await br.newBrowserCDPSession(); await cdp.send("Performance.enable");
  await p.goto(b.url + "/app/index.html"); await p.waitForFunction(() => typeof MEMBERS !== "undefined" && typeof setGlassForce === "function");
  await p.evaluate(theme => { setGlassForce(2); setTheme(theme); setDesign("clean"); setGrouped(true); applyTheme(); renderAll(); setPicker(true); }, THEME);
  const work = async () => { const m = Object.fromEntries((await cdp.send("Performance.getMetrics")).metrics.map(m => [m.name, m.value])); return { work: m.TaskDuration * 1000, script: m.ScriptDuration * 1000, style: m.RecalcStyleDuration * 1000, layout: m.LayoutDuration * 1000, styles: m.RecalcStyleCount, layouts: m.LayoutCount, heap: m.JSHeapUsedSize / 1048576, nodes: m.Nodes, listeners: m.JSEventListeners }; };
  return { b, br, p, cdp, browser, errors, work, slow: n => cdp.send("Emulation.setCPUThrottlingRate", { rate: n }) };
}
// the page as a person finds it after a while: every look shown once (web/js/rehearse.js), so no build is measured warmer
const rested = P => P.p.evaluate(async () => { if (typeof rehearsed === "undefined") return; let n = -1, same = 0; for (let i = 0; i < 90 && same < 4; i++) { await new Promise(r => setTimeout(r, 700)); same = rehearsed.size === n && !trial ? same + 1 : 0; n = rehearsed.size; } });

async function tap(P, name) {
  const [where, sel, proof] = SCEN[name], { p, cdp } = P;
  await p.evaluate(async ([where, proof]) => {
    if (proof !== "mode" && mode === "orig") setMode("mod"); // (in Original the preview shows YouTube's own values: a tap on a setting changes nothing in it)
    if ($("dlg").classList.contains("open")) closeDialog(); if (searching) setSearch(false);
    if (where === "menu") { if (!document.documentElement.classList.contains("menupage")) setPicker(true); } else { setPicker(false); if (section !== where) switchSection(where); }
  }, [where, proof]);
  await sleep(1100);
  const find = () => p.evaluate(sel => {
    const mid = e => { const r = e.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, free = e => e.contains(document.elementFromPoint(...mid(e)));
    const es = [...document.querySelectorAll(sel)].filter(e => e.getBoundingClientRect().width && !e.closest(".dis, .off, .trial7, .lenscopy")), e = es.find(free) || es[0]; if (!e) return null;
    if (free(e)) return mid(e); $("scroller").scrollTop += mid(e)[1] - innerHeight * .75; return null; // (below the preview, which stays at the top)
  }, sel);
  await find(); await sleep(500); const xy = await find(); if (!xy) return { failed: "nothing to tap" };
  let events = null;
  if (TRACE) { events = []; P.browser.removeAllListeners("Tracing.dataCollected"); P.browser.on("Tracing.dataCollected", d => events.push(...d.value)); await P.browser.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["devtools.timeline", "disabled-by-default-devtools.timeline", "disabled-by-default-devtools.timeline.invalidationTracking", "disabled-by-default-v8.cpu_profiler", "blink.user_timing", "toplevel", "cc", "viz", "gpu"] } }); }
  await p.evaluate(([proof, ms, ends]) => __bench.arm(proof, ms, ends), [proof, WINDOW, ENDS]);
  const w0 = await P.work(), at = { x: xy[0], y: xy[1] };
  await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [at] }); await sleep(HOLD); await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
  const r = await Promise.race([p.evaluate(() => __tap.done), sleep(15000)]), w1 = await P.work();
  if (TRACE) { const done = new Promise(y => P.browser.once("Tracing.tracingComplete", y)); await P.browser.send("Tracing.end"); await done; fs.mkdirSync(TRACE, { recursive: true }); fs.writeFileSync(path.join(TRACE, `${name}_${P.b.name}_${P.n = (P.n || 0) + 1}.json`), JSON.stringify({ traceEvents: events })); }
  else await sleep(AFTER);
  const w2 = await P.work();
  if (!r) return { failed: "no answer" };
  if (!r.changed) return { failed: "changed nothing" };
  const { pointerdown: d, pointerup: u, click: c } = r.ev; if (!d || !u) return { failed: "the finger did not arrive" };
  const end = t => r.f.find(f => f[0] >= t && f[1])?.[1], press = end(d[1]), shown = end((c || u)[1]), T = r.f.map(f => f[0]).filter(t => t >= d[0]);
  const gaps = T.map((t, i) => [t, i ? t - T[i - 1] : t - d[0]]).filter(([t]) => t > u[0]).map(g => g[1]);
  if (!press || !shown || gaps.length < 3) return { failed: `only ${gaps.length} frames` };
  const worst = Math.max(...gaps), o = { press: press - d[0], tap: shown - u[0], worst, missed: Math.max(0, Math.round(worst / FRAME) - 1), gaps, after: w2.work - w1.work, heap: w2.heap, nodes: w2.nodes, listeners: w2.listeners };
  for (const k of ["work", "script", "style", "layout", "styles", "layouts"]) o[k] = w1[k] - w0[k];
  if (ENDS) { if (r.moved === null) return { failed: "nothing moved" }; o.ends = r.moved - u[0]; }
  return o;
}

// ---- the result ---------------------------------------------------------------------------------------------------
// 95 in 100 of the medians of pairs drawn again at random: a difference counts only if they are all on one side of 0
function spread(d) { let s = 7; const rnd = () => (s = (s * 16807) % 2147483647) / 2147483647, m = Array.from({ length: 2000 }, () => median(d.map(() => d[Math.floor(rnd() * d.length)]))); return [quant(m, .025), quant(m, .975)]; }
function table(R) {
  const [A, B] = builds.map(b => b.name), keys = [...(ENDS ? ["ends"] : []), "press", "tap", "worst", "work", "script", "style", "layout", "styles", "layouts", "after"], num = x => (Math.abs(x) < 9.95 ? x.toFixed(1) : x.toFixed(0));
  for (const n of names) {
    const pairs = R[n].filter(r => !r[A].failed && !r[B].failed), bad = R[n].flatMap(r => [A, B].filter(b => r[b].failed).map(b => `${b}: ${r[b].failed}`));
    console.log(`\n${n}  ${pairs.length} pairs${bad.length ? `, ${bad.length} FAILED samples left out (${[...new Set(bad)].join("; ")})` : ""}`); if (!pairs.length) continue;
    for (const k of keys) {
      const a = pairs.map(r => r[A][k]), b = pairs.map(r => r[B][k]), d = b.map((x, i) => x - a[i]), [lo, hi] = spread(d), ma = median(a), mb = median(b);
      const sure = pairs.length >= 5 && (lo > 0 || hi < 0);
      console.log(`  ${k.padEnd(8)}${num(ma).padStart(7)} → ${num(mb).padEnd(7)} ${((mb - ma) / (ma || 1) * 100).toFixed(0).padStart(4)}%   of pairs ${num(median(d)).padStart(6)} [${num(lo)}, ${num(hi)}]  range ${num(Math.min(...a))}-${num(Math.max(...a))} | ${num(Math.min(...b))}-${num(Math.max(...b))}  ${sure ? (median(d) < 0 ? "less" : "MORE") : "no clear difference"}`);
    }
    const all = x => pairs.flatMap(r => r[x].gaps); console.log(`  frames  ${[A, B].map(x => { const g = all(x); return `${x}: n ${g.length}, median ${num(median(g))}, p95 ${num(quant(g, .95))}${g.length >= 300 ? `, p99 ${num(quant(g, .99))}` : ""}, most missed in a row ${Math.max(...pairs.map(r => r[x].missed))}`; }).join("  |  ")}`);
  }
}

(async () => {
  for (const b of builds) { site(b); const srv = await serve(b.out); b.url = `http://localhost:${srv.address().port}`; }
  console.log(`${builds.map(b => `${b.name} ${b.sha}`).join(", ")} · ${THEME}${arg("light") ? " light" : ""} · CPU ${SLOW}x slower · ${GPU ? "drawn by the graphics card at the screen's own rate" : "drawn in software at 60 Hz"} · ${COLD ? `first tap in a new browser, ${REST} ms after start` : "warm"}${TRACE ? " · TRACED: times not to be quoted" : ""}${ENDS ? " · asked at every frame: only `ends` to be quoted" : ""}${robotoFound() ? "" : " · NO ROBOTO"}`);
  if (builds[0].sha === builds[1].sha && !arg("aa")) { console.log("both folders hold the same page: nothing to compare (--aa to measure the machine)"); process.exit(2); }
  const R = Object.fromEntries(names.map(n => [n, []])), errors = [];
  const pages = COLD ? null : await Promise.all(builds.map(open)); if (pages) { if (!arg("quick")) await Promise.all(pages.map(rested)); for (const P of pages) await P.slow(SLOW); }
  if (pages) for (const n of names) for (const P of pages) await tap(P, n); // (once each uncounted: the first tap of a kind compiles its code)
  for (let r = 0; r < ROUNDS; r++) for (const n of names) {
    const row = {}; R[n].push(row);
    for (const i of r % 2 ? [1, 0] : [0, 1]) {
      let P = pages && pages[i]; if (COLD) { P = await open(builds[i]); await P.slow(SLOW); await sleep(REST); }
      row[builds[i].name] = await tap(P, n); if (COLD) { errors.push(...P.errors); await P.br.close(); }
    }
  }
  for (const P of pages || []) { errors.push(...P.errors); await P.br.close(); }
  table(R); if (errors.length) console.log("\nPAGE ERRORS: " + [...new Set(errors)].join("; "));
  if (arg("json")) fs.writeFileSync(arg("json"), JSON.stringify({ builds: builds.map(({ name, sha }) => ({ name, sha })), slow: SLOW, theme: THEME, cold: COLD, R }));
  for (const b of builds) fs.rmSync(b.out, { recursive: true, force: true });
  process.exit(errors.length ? 1 : 0);
})().catch(e => { console.error(e); process.exit(1); });
