#!/usr/bin/env node
// Times what a tap costs on a device: a card's opening, a tab, a switch, Back, for one or more versions of the page in
// turn. No app is built for it: the installed editor stays, and its page is given the files of each version over DevTools.
// The device needs the editor on its screen in a WebView open to DevTools (README.md), adb on the computer, Node 22.
//
//   python app/build_app_web.py /tmp/new                       the page as the app carries it, one folder for each version
//   node tools/device/open.js <adb serial> <rounds> old=/tmp/old new=/tmp/new [film=<folder>] [trace=<folder>] [theme=glass|original]
//
// first: ms from the finger's lift to the first frame the opening moves in. gap: the longest time between two frames of
// the page in the 700 ms after the lift. work: ms of script, style and layout in that time; a slow screen (an emulator without
// a graphics card) hides it in the other two. Medians, and every round behind them. trace= also records what every thread
// does in those 700 ms (a file for chrome://tracing each) and prints where it goes; the times of such a run are longer.
"use strict";
const cp = require("child_process"), fs = require("fs"), path = require("path");
const [serial, rounds, ...rest] = process.argv.slice(2), opts = rest.map(a => a.split(/=(.*)/s)), film = opts.find(o => o[0] === "film")?.[1], trace = opts.find(o => o[0] === "trace")?.[1];
const theme = opts.find(o => o[0] === "theme")?.[1] || "glass", builds = opts.filter(o => !["film", "trace", "theme"].includes(o[0]));
if (!builds.length) { console.log("usage: open.js <adb serial> <rounds> name=<page folder> [name=<page folder> ...] [film=<folder>] [trace=<folder>] [theme=glass|original]"); process.exit(1); }
const adb = (...a) => cp.execFileSync("adb", ["-s", serial, ...a], { maxBuffer: 1 << 28 }).toString();
const sleep = ms => new Promise(r => setTimeout(r, ms)), median = a => [...a].sort((x, y) => x - y)[a.length >> 1];
const ORIGIN = "https://visual-editor.morphe.local/", MIME = { ".html": "text/html", ".js": "text/javascript", ".css": "text/css", ".json": "application/json", ".svg": "image/svg+xml" };

async function page() {
  for (const s of new Set([...adb("shell", "cat /proc/net/unix").matchAll(/@(webview_devtools_remote_\d+)/g)].map(m => m[1]))) {
    const port = adb("forward", "tcp:0", "localabstract:" + s).trim();
    const list = await fetch(`http://127.0.0.1:${port}/json`, { signal: AbortSignal.timeout(2000) }).then(r => r.json()).catch(() => []);
    for (const t of list.filter(t => t.type === "page")) {
      const ws = new WebSocket(t.webSocketDebuggerUrl); await new Promise((y, n) => { ws.onopen = y; ws.onerror = n; });
      let id = 0; const waits = new Map(), on = {};
      ws.onmessage = e => { const m = JSON.parse(e.data); if (m.method) on[m.method]?.(m.params); else { waits.get(m.id)?.(m); waits.delete(m.id); } };
      const send = (method, params = {}) => new Promise(y => { const n = ++id; waits.set(n, y); ws.send(JSON.stringify({ id: n, method, params })); });
      const ev = async code => { const m = await Promise.race([send("Runtime.evaluate", { expression: code, returnByValue: true, awaitPromise: true }), sleep(6000)]); if (!m) throw new Error("no answer to: " + code.slice(0, 80)); // (a page that is just being replaced never answers)
      if (m.result?.exceptionDetails) throw new Error(m.result.exceptionDetails.exception?.description); return m.result?.result?.value; };
      if (await ev("typeof quickSection") === "function") return { ev, send, on, close: () => ws.close() };
      ws.close();
    }
  }
  throw new Error("the editor is not open on " + serial);
}
// where a trace's time goes from the lift on: for each thread its own time by the name of the work, the five biggest
function spent(events) {
  const at = events.find(e => e.name === "lift")?.ts, names = {}, threads = {};
  for (const e of events) if (e.name === "thread_name") names[e.pid + "/" + e.tid] = e.args.name;
  for (const e of events.filter(e => (e.ph === "X" || e.ph === "B" || e.ph === "E") && e.ts >= at && e.ts < at + 7e5).sort((a, b) => a.ts - b.ts || (b.dur || 0) - (a.dur || 0))) {
    const t = threads[e.pid + "/" + e.tid] ||= { stack: [], own: {} }, add = (n, us) => { t.own[n] = (t.own[n] || 0) + us / 1000; };
    while (t.stack.length && t.stack.at(-1).end <= e.ts) t.stack.pop();
    if (e.ph === "E") { const b = t.stack.pop(); if (b) { add(b.name, e.ts - b.ts); if (t.stack.length) add(t.stack.at(-1).name, b.ts - e.ts); } continue; }
    if (e.ph === "X") { add(e.name, e.dur || 0); if (t.stack.length) add(t.stack.at(-1).name, -(e.dur || 0)); }
    t.stack.push({ name: e.name, ts: e.ts, end: e.ph === "X" ? e.ts + (e.dur || 0) : Infinity });
  }
  return Object.entries(threads).map(([id, t]) => ({ name: names[id] || id, all: Object.values(t.own).reduce((a, b) => a + b, 0), top: Object.entries(t.own).sort((a, b) => b[1] - a[1]).slice(0, 5).map(([n, ms]) => `${n} ${ms.toFixed(0)}`).join(", ") }))
    .filter(t => t.all > 15).sort((a, b) => b.all - a.all).slice(0, 7).map(t => `      ${t.name} ${t.all.toFixed(0)} ms: ${t.top}`).join("\n");
}
const until = async (ev, code, what) => { for (let i = 0; i < 60; i++) { if (await ev(code).catch(() => false)) return; await sleep(250); } throw new Error("never came: " + what); };

(async () => {
  const { ev, send, on, close } = await page(), R = {};
  let dir = null;
  on["Fetch.requestPaused"] = ({ requestId, request }) => {
    const f = dir && path.join(dir, request.url.slice(ORIGIN.length).split("?")[0] || "index.html");
    if (!f || !fs.existsSync(f)) return send("Fetch.continueRequest", { requestId });
    send("Fetch.fulfillRequest", { requestId, responseCode: 200, responseHeaders: [{ name: "Content-Type", value: MIME[path.extname(f)] || "application/octet-stream" }], body: fs.readFileSync(f).toString("base64") });
  };
  await send("Network.enable"); await send("Network.setCacheDisabled", { cacheDisabled: true });
  await send("Performance.enable");
  const work = async () => (await send("Performance.getMetrics")).result.metrics.filter(m => /^(Script|RecalcStyle|Layout)Duration$/.test(m.name)).reduce((n, m) => n + m.value * 1000, 0);
  await send("Fetch.enable", { patterns: [{ urlPattern: ORIGIN + "*" }] });
  const [, sw, sh] = /(\d+)x(\d+)\s*$/.exec(adb("shell", "wm size").trim()).map(Number), dpr = await ev("devicePixelRatio");
  const tap = (x, y) => adb("shell", "input", "tap", String(Math.round(x)), String(Math.round(y)));
  for (let r = 0; r < +rounds; r++) for (const [name, folder] of r % 2 ? [...builds].reverse() : builds) {
    dir = folder; await ev("window.__old = 1"); await send("Page.enable"); await send("Page.reload");
    await until(ev, `!window.__old && document.readyState === "complete" && typeof quickSection === "function" && !!document.querySelector("#pickGrid > *")`, "the page of " + name);
    await sleep(1500);
    await ev(`setTheme(${JSON.stringify(theme)}); ${theme === "glass" ? "setGlassForce(2);" : ""} setDesign("clean"); setGrouped(true); applyTheme(); renderAll(); setPicker(true); if ($("dlg").classList.contains("open")) closeDialog(); addEventListener("pointerdown", e => { window.__at = [e.clientX, e.clientY]; }, true); 1`);
    // where the page's corner is on the screen: a tap on nothing, noted by the page
    await sleep(700); await ev(`for (const t of ["pointerdown", "touchstart", "click"]) addEventListener(t, e => e.stopImmediatePropagation(), { capture: true, once: true }); 1`);
    tap(sw / 2, sh * .5); await sleep(400);
    const at = await ev("__at"); if (!at) throw new Error("the tap did not reach the page");
    const ox = Math.round(sw / 2) - at[0] * dpr, oy = Math.round(sh * .5) - at[1] * dpr;
    const act = async (key, sel, wait) => {
      await sleep(wait);
      const p = await ev(`(() => { const e = [...document.querySelectorAll(${JSON.stringify(sel)})].find(e => { const r = e.getBoundingClientRect(); const y = r.top + r.height / 2; return r.width && y > 20 && y < innerHeight - 40 && e.contains(document.elementFromPoint(r.left + r.width / 2, y)); }); if (!e) return null; const r = e.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; })()`);
      if (!p) { console.log(`  ${name} ${key}: nothing to tap (${sel}): ${await ev(`[document.documentElement.className, nav.state, section, $("dlg").className, $("dlg").textContent.slice(0, 80), ...[.3, .5, .7].map(y => { const e = document.elementFromPoint(innerWidth / 2, innerHeight * y); return e && (e.id || e.className || e.tagName); })].join(" | ")`)}`); return; }
      let rec; const mp4 = film && `${name}_${key}_${r}`;
      if (mp4) { rec = cp.spawn("adb", ["-s", serial, "shell", "screenrecord", "--bit-rate", "20000000", "--time-limit", "8", `/sdcard/${mp4}.mp4`]); await sleep(1200); }
      await ev(`window.__t = new Promise(done => addEventListener("pointerup", e => {
        performance.mark("lift"); const t0 = e.timeStamp, f = [], ed = document.querySelector(".editor"); let first = null;
        const step = t => { const now = performance.now(); f.push(now - t0); if (first === null && ed.getAnimations().some(a => a.currentTime > 0)) first = now - t0; if (now - t0 < 700) requestAnimationFrame(step); else done({ first, f, at: section + (document.documentElement.matches(".menupage") ? " menu" : "") }); };
        requestAnimationFrame(step); }, { capture: true, once: true })); 1`);
      const events = []; on["Tracing.dataCollected"] = d => events.push(...d.value);
      if (trace) await send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["devtools.timeline", "disabled-by-default-devtools.timeline", "blink.user_timing", "toplevel", "cc", "viz", "gpu", "android_webview"] } });
      const w0 = await work(); tap(ox + p[0] * dpr, oy + p[1] * dpr);
      const m = await ev("__t").catch(() => null), w = await work() - w0;
      if (trace) {
        const done = new Promise(y => { on["Tracing.tracingComplete"] = y; }); await send("Tracing.end"); await Promise.race([done, sleep(20000)]);
        fs.mkdirSync(trace, { recursive: true }); fs.writeFileSync(path.join(trace, `${name}_${key}_${r}.json`), JSON.stringify({ traceEvents: events }));
        console.log(`  ${name} ${key} ${r}:\n${spent(events)}`);
      }
      if (mp4) { await sleep(500); adb("shell", "pkill -INT screenrecord || true"); await new Promise(y => rec.on("exit", y)); await sleep(300); fs.mkdirSync(film, { recursive: true }); adb("pull", `/sdcard/${mp4}.mp4`, path.join(film, mp4 + ".mp4")); adb("shell", "rm", `/sdcard/${mp4}.mp4`); }
      if (!m) { console.log(`  ${name} ${key}: the tap did not arrive`); return; }
      if (r < 1) console.log(`  ${name} ${key}: now at ${m.at}`);
      const gaps = m.f.map((t, i) => t - (i ? m.f[i - 1] : 0)); ((R[key === "tab" ? "tab " + m.at : key] ||= {})[name] ||= []).push({ work: w, first: m.first, gap: Math.max(...gaps), frames: m.f.length });
    };
    await sleep(1500); // (how many frames the device draws when nothing asks for work: the most a tap could have)
    if (!r) console.log(`  ${name}: ${await ev(`new Promise(y => { let n = 0; const t0 = performance.now(), step = () => { n++; performance.now() - t0 < 700 ? requestAnimationFrame(step) : y(n); }; requestAnimationFrame(step); })`)} frames in 700 ms at rest`);
    await act("feed", "#pickGrid [data-group=g_feed]", 2500);
    await act("switch", "#list [data-sw]", 1500);
    await act("switch_back", "#list [data-sw]", 1500); // (a real setting of the app: put back)
    await act("back", "#btnBack", 1200);
    await act("feed_quick", "#pickGrid [data-group=g_feed]", 300);
    await act("back2", "#btnBack", 1200);
    await act("player", "#pickGrid [data-group=g_player]", 2500);
    for (let i = 0; i < 2; i++) await act("tab", "#tabs [data-tab]:not([aria-selected=true])", 2500); // (there and back)
  }
  await send("Fetch.disable"); close();
  for (const key in R) for (const [name] of builds) {
    const a = R[key][name] || [], list = k => a.map(x => x[k] === null ? "-" : x[k].toFixed(0));
    console.log(`${key.padEnd(12)} ${name.padEnd(6)} work ${String(median(a.map(x => x.work))?.toFixed(0)).padStart(4)} [${list("work")}]  first ${String(median(a.map(x => x.first ?? 0))?.toFixed(0)).padStart(5)} [${list("first")}]  gap ${String(median(a.map(x => x.gap))?.toFixed(0)).padStart(5)} [${list("gap")}]  frames ${median(a.map(x => x.frames))} [${list("frames")}]`);
  }
  process.exit(0);
})().catch(e => { console.log("FAILED " + e.message); process.exit(1); });
