#!/usr/bin/env node
// glassperf: proof that a glass optimisation changes nothing a person sees, and a measure of what it saves.
//
//   node tools/glassperf/glassperf.js frames --out /tmp/gp-before      every frame of scripted glass presses
//   node tools/glassperf/glassperf.js frames --out /tmp/gp-after
//   node tools/glassperf/glassperf.js compare /tmp/gp-before /tmp/gp-after   exits 1 on any differing frame
//   node tools/glassperf/glassperf.js perf [--runs 5]                   real-clock cost of the same presses
//
// frames: on the virtual clock (as tools/equiv), the Glass design at Light and at Full, dark and light YouTube,
// at deviceScaleFactor 1 (a computer: the copy is laid out larger, liquid.js ss) and 3 (a phone), on the web
// preview and the App view build. Each scenario presses a control with the mouse (down, hold, slide where the
// control slides, up) and photographs every 16 ms frame until the glass has landed. Each frame is a SHA-256 of
// the screenshot; compare lists the frames whose pixels differ.
// perf: the same presses on the real clock, a fresh page per run, Light and Full at deviceScaleFactor 3 (--dsf N for another):
// main-thread time in the glass's frame code (liquidFrame), style recalculations and layouts per frame (CDP
// Performance metrics), the area the press filter works on (filter region x device pixels x passes), and
// the frame times Chromium reached. Headless Chromium draws with SwiftShader (the GPU in software), so GPU
// work shows up as time too, but the phone's numbers come from the emulators on the PC (see README.md).
"use strict";
const { python } = require("../python.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process"), crypto = require("crypto");
const { routeFonts } = require("../fonts.js");
const zlib = require("zlib"), { decode } = require("../equiv/png.js");
// the glass's part of a screenshot (RGB), cut out at the screenshot's own density
function cut(png, crop, dsf) {
  const { w, bpp, px } = decode(png), X = Math.round(crop.x * dsf), Y = Math.round(crop.y * dsf), W = Math.round(crop.w * dsf), H = Math.round(crop.h * dsf), out = Buffer.alloc(8 + W * H * 3);
  out.writeUInt32BE(W, 0); out.writeUInt32BE(H, 4);
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) for (let c = 0; c < 3; c++) out[8 + (y * W + x) * 3 + c] = px[((Y + y) * w + X + x) * bpp + Math.min(c, bpp - 1)];
  return out;
}
const { chromium } = require("playwright");
const HERE = __dirname, VE = path.join(HERE, "..", "..");
const MODE = process.argv[2];
const arg = (n, d) => { const i = process.argv.indexOf("--" + n); return i < 0 ? d : (process.argv[i + 1] && !process.argv[i + 1].startsWith("--") ? process.argv[i + 1] : true); };
const WEB = path.resolve(arg("web", path.join(VE, "web"))), APP = path.join(path.dirname(WEB), "app");
const TARGETS = arg("target", "both") === "both" ? ["app", "web"] : [arg("target")];
const [VW, VH] = String(arg("size", "412x896")).split("x").map(Number);
const GREP = arg("grep") ? String(arg("grep")).split("|") : null;
const LSKEY = "morphe-visual-editor-v1";
const types = { ".html": "text/html", ".js": "text/javascript", ".json": "application/json", ".css": "text/css", ".png": "image/png", ".svg": "image/svg+xml" };
function serve(dir) {
  return new Promise(res => {
    const srv = http.createServer((q, r) => {
      const u = decodeURIComponent(q.url.split("?")[0]), f = path.join(dir, u === "/" ? "index.html" : u);
      fs.readFile(f, (e, d) => { if (e) { r.writeHead(404); r.end(); return; } r.writeHead(200, { "Content-Type": (types[path.extname(f)] || "application/octet-stream") + "; charset=utf-8" }); r.end(d); });
    });
    srv.listen(0, "127.0.0.1", () => res(srv));
  });
}
async function site(target) {
  let dir = WEB;
  if (target === "app") {
    dir = fs.mkdtempSync(path.join(os.tmpdir(), "glassperf-app-")); fs.rmSync(dir, { recursive: true });
    cp.execFileSync(...python([path.join(APP, "build_app_view.py"), dir]), { stdio: "ignore" });
    dir = path.join(dir, "app");
  }
  const srv = await serve(dir); return { srv, url: `http://127.0.0.1:${srv.address().port}/index.html` };
}

// ---- the scenarios: what is pressed, and how ----------------------------------------------------------
// each returns the control's box (page px) and a path for the finger: [dx, dy, ms] steps from its start point
const SCEN = [
  { name: "tabs-tap", setup: "fullscreen", find: () => { const t = [...document.querySelectorAll("#tabs .tab7")].filter(e => e.getBoundingClientRect().width > 0); const i = t.findIndex(e => e.getAttribute("aria-selected") === "true"); return t[(i + 2) % t.length]; }, path: [[0, 0, 90]] },
  { name: "tabs-hold-slide", setup: "fullscreen", find: () => { const t = [...document.querySelectorAll("#tabs .tab7")].filter(e => e.getBoundingClientRect().width > 0); return t.find(e => e.getAttribute("aria-selected") === "true") || t[0]; }, path: [[0, 0, 260], [40, 0, 200], [90, 0, 200], [90, 0, 120]] },
  { name: "switch-tap", setup: "player", design: "clean", find: () => [...document.querySelectorAll("#list .lt7:not(.dis):not([disabled])")].find(e => { const r = e.getBoundingClientRect(); return r.top > 300 && r.bottom < innerHeight - 20 && !e.closest(".dis, .off"); }), path: [[0, 0, 90]], at: "side" },
  { name: "switch-drag", setup: "player", design: "clean", find: () => [...document.querySelectorAll("#list .lt7:not(.dis):not([disabled])")].find(e => { const r = e.getBoundingClientRect(); return r.top > 300 && r.bottom < innerHeight - 20 && !e.closest(".dis, .off"); }), path: [[0, 0, 200], [30, 0, 150], [60, 0, 150]], at: "left" },
  { name: "pills-tap", setup: "playback", find: () => { const g = [...document.querySelectorAll("#list .ctl.optgrid")].find(e => !e.closest(".dis, .off")); return g && [...g.querySelectorAll(".opt")].find(o => o.getAttribute("aria-pressed") !== "true"); }, path: [[0, 0, 90]] },
  { name: "seg-tap", setup: "player", find: () => [...document.querySelectorAll(".appbar .seg > button")].find(b => b.getAttribute("aria-pressed") !== "true"), path: [[0, 0, 90]] },
  { name: "button-tap", setup: "player", find: () => document.querySelector(".appbar > .iconbtn"), path: [[0, 0, 120]] },
  { name: "button-drag", setup: "player", find: () => document.querySelector("#secPill") || document.querySelector(".appbar > .iconbtn"), path: [[0, 0, 150], [24, 6, 200], [24, 6, 100]] },
];
const LIGHT = arg("light", "both"); // dark, light or both
function variants() {
  const v = [];
  for (const gt of [1, 2]) for (const dsf of [1, 3]) for (const yt of LIGHT === "both" ? ["dark", "light"] : [LIGHT]) {
    if (dsf === 3 && yt === "light" && !arg("all")) continue; // light at a phone's density: --all
    v.push({ gt, dsf, yt });
  }
  return v;
}

// ---- a page on the virtual clock ------------------------------------------------------------------------
const FLAGS = ["--enable-begin-frame-control", "--run-all-compositor-stages-before-draw", "--disable-threaded-animation", "--disable-threaded-scrolling", "--disable-checker-imaging", "--disable-new-content-rendering-timeout", "--disable-image-animation-resync"];
const hr = () => Number(process.hrtime.bigint() / 1000000n);
async function initPage(page, v) {
  await routeFonts(page);
  await page.addInitScript(([key, v]) => {
    try {
      localStorage.clear();
      localStorage.setItem(key + "-tutorial", "1"); ["tabs", "clean", "grouped"].forEach(x => localStorage.setItem(key + "-tut-" + x, "1"));
      localStorage.setItem(key, JSON.stringify({ theme: "glass", design: v.design || "toggles", grouped: true, lv: 2 }));
      localStorage.setItem(key + "-glassforce", String(v.gt));
      localStorage.setItem(key + "-yttheme", v.yt);
    } catch (e) { /* no storage */ }
  }, [LSKEY, v]);
}
async function openVirtual(browser, url, v) {
  const page = await browser.newPage({ viewport: { width: VW, height: VH }, deviceScaleFactor: v.dsf, hasTouch: false, timezoneId: "Europe/Zurich", locale: "en-US", colorScheme: "dark" });
  const errors = []; page.on("pageerror", e => errors.push(e.message)); page.on("console", m => { if (m.type() === "error" && !/Failed to load resource|net::ERR/.test(m.text())) errors.push(m.text()); });
  await initPage(page, v);
  await page.addInitScript(() => {
    const pn = performance.now.bind(performance); performance.now = () => Math.round(pn());
    const raf = window.requestAnimationFrame.bind(window); window.requestAnimationFrame = cb => raf(() => cb(performance.now()));
    const ts = Object.getOwnPropertyDescriptor(Event.prototype, "timeStamp");
    if (ts && ts.get) Object.defineProperty(Event.prototype, "timeStamp", { configurable: true, get() { return Math.round(ts.get.call(this)); } });
    const Real = Date, T0 = Real.UTC(2026, 10, 30, 8, 41, 0), now = () => T0 + performance.now();
    function D(...a) { if (!new.target) return new Real(now()).toString(); return a.length ? new Real(...a) : new Real(now()); }
    D.prototype = Real.prototype; D.now = now; D.UTC = Real.UTC; D.parse = Real.parse; window.Date = D;
    // the live preview is hidden: its stories raster a level or two apart from run to run (seen in the preview only, never
    // in the glass), which would hide a real difference among them (as app-pre.js's debug flag noscn)
    document.addEventListener("DOMContentLoaded", () => { const st = document.createElement("style"); st.textContent = "#stage, #canvas, .pvtoast { visibility: hidden !important; }"; document.head.appendChild(st); });
  });
  const cdp = await page.context().newCDPSession(page);
  let ticks = hr() + 3600000;
  const frame = (interval, shot) => cdp.send("HeadlessExperimental.beginFrame", { frameTimeTicks: ticks, interval, noDisplayUpdates: !shot, ...(shot ? { screenshot: { format: "png" } } : {}) });
  const grant = ms => new Promise((res, rej) => {
    const to = setTimeout(() => rej(new Error("virtual time stalled")), 30000);
    cdp.once("Emulation.virtualTimeBudgetExpired", () => { clearTimeout(to); res(); });
    cdp.send("Emulation.setVirtualTimePolicy", { policy: "pauseIfNetworkFetchesPending", budget: ms }).catch(rej);
  });
  const step = async (ms, shot) => { await grant(ms); ticks += ms; const r = await frame(ms, shot); return shot && r.screenshotData ? Buffer.from(r.screenshotData, "base64") : null; };
  await cdp.send("Emulation.setVirtualTimePolicy", { policy: "pause" });
  let loaded = false;
  const nav = page.goto(url).then(() => { loaded = true; }, e => { loaded = e; });
  const ready = () => page.evaluate(() => typeof PREF !== "undefined" && Object.keys(PREF).length > 100 && typeof MEMBERS !== "undefined").catch(() => false);
  for (let t = 0; ; t += 50) {
    await step(50).catch(() => {});
    if (loaded instanceof Error) throw loaded;
    if (t % 150 === 0 && await ready()) break;
    if (t > 20000) throw new Error("the page did not start");
  }
  await nav;
  const run = async ms => { for (let t = 0; t < ms; t += 100) await step(Math.min(100, ms - t)); };
  await run(1500);
  // The finger is made of synthetic pointer events dispatched in the page (CDP input reaches the page on the real
  // clock, at whichever frame it happens to arrive, so two runs pressed at different frames). They are what liquid.js
  // listens to. No click follows: a choice's click is held back by the glass anyway, and a button's own action (a menu, the
  // search bar) would only cover the glass with a motion whose start comes from the compositor's real clock.
  let down = false;
  const fire = (type, x, y) => page.evaluate(([type, x, y, down]) => {
    const t = window.__gpTarget && type !== "pointerdown" ? window.__gpTarget : document.elementFromPoint(x, y); if (!t) return;
    if (type === "pointerdown") window.__gpTarget = t;
    const o = { bubbles: true, cancelable: true, composed: true, clientX: x, clientY: y, pointerId: 1, pointerType: "mouse", isPrimary: true, button: type === "pointermove" ? -1 : 0, buttons: down ? 1 : 0 };
    t.dispatchEvent(new PointerEvent(type, o));
    if (type === "pointerup") { const box = t.closest && t.closest(LIQUID_CTL), k = box && liquidKind(box); window.__gpTarget = null; }
  }, [type, x, y, down]);
  const mouse = (type, x, y) => fire("pointermove", x, y);
  const press = (x, y) => { down = true; return fire("pointerdown", x, y); }, release = (x, y) => { down = false; return fire("pointerup", x, y); };
  return { page, cdp, step, run, mouse, press, release, errors };
}
// put the page where the scenario starts, and return the finger's start point
async function prepare(P, sc) {
  const r = await P.page.evaluate(([setup, findSrc, at]) => {
    if (document.documentElement.classList.contains("menupage") || document.getElementById("picker")?.classList.contains("open")) setPicker(false);
    if (section !== setup && typeof switchSection === "function") switchSection(setup);
    const sc = document.getElementById("scroller"); if (sc) sc.scrollTop = 0;
    const el = (0, eval)("(" + findSrc + ")")(); if (!el) return null;
    el.scrollIntoView({ block: "center" });
    const b = el.getBoundingClientRect();
    const x = at === "side" ? (el.dataset.at === "r" ? b.left + b.width * .25 : b.left + b.width * .75) : at === "left" ? (el.dataset.at === "r" ? b.right - 8 : b.left + 8) : b.left + b.width / 2;
    // the part of the screen the glass can reach: the control with room for the swell, the drag and the bend around it
    const c = (el.closest(LIQUID_CTL) || el).getBoundingClientRect(), M = el.closest(".tabs7") ? 12 : 36; // (a tab row: the screen under it changes with the pick)
    const crop = { x: Math.max(0, Math.floor(c.left - M)), y: Math.max(0, Math.floor(c.top - M)) }; crop.w = Math.min(innerWidth, Math.ceil(c.right + M)) - crop.x; crop.h = Math.min(innerHeight, Math.ceil(c.bottom + M)) - crop.y;
    return { x, y: b.top + b.height / 2, crop };
  }, [sc.setup, sc.find.toString(), sc.at || ""]);
  return r;
}
// the bend maps are made at idle time ahead of a press (liquidWarm); the virtual clock gives no idle time,
// so they are made here, the same way, before the press
const warm = P => P.page.evaluate(() => {
  const ph = document.getElementById("phone"), seen = new Set();
  for (const box of ph.querySelectorAll(LIQUID_CTL)) {
    if (!box.isConnected || !box.offsetWidth || box.closest(".lenscopy")) continue;
    const kind = liquidKind(box); if (!kind) continue; const fill = kind.fill(box); if (!fill) continue;
    const s = { box, kind }, r = lqFillRect(s, fill), rad = Math.min(parseFloat(getComputedStyle(kind.pseudo ? box : fill, kind.pseudo || null).borderTopLeftRadius) || 0, r.w / 2, r.h / 2);
    const key = [kind.name, Math.round(r.w), Math.round(r.h)].join(); if (seen.has(key)) continue; seen.add(key);
    if (kind.inset) lqCapMaps(r.h, rad, lqWordInset(kind.items(box))); else lqBendMap(r.w, r.h, rad, 0);
  }
});

async function frames() {
  const OUT = path.resolve(arg("out", path.join(os.tmpdir(), "glassperf")));
  const PNGS = !!arg("png"); fs.mkdirSync(path.join(OUT, "png"), { recursive: true }); fs.mkdirSync(path.join(OUT, "cuts"), { recursive: true });
  const res = {}, problems = [];
  const tasks = [];
  for (const target of TARGETS) for (const v of variants()) for (const sc of SCEN) {
    const name = `${target}/gt${v.gt}-x${v.dsf}-${v.yt}/${sc.name}`;
    if (!GREP || GREP.some(g => name.includes(g))) tasks.push({ target, v, sc, name });
  }
  const sites = {}; for (const t of TARGETS) sites[t] = await site(t);
  const JOBS = Number(arg("jobs", Math.max(1, Math.min(4, os.cpus().length))));
  let done = 0; const t0 = Date.now();
  await Promise.all(Array.from({ length: JOBS }, async () => {
    for (let task; (task = tasks.shift());) {
      const browser = await chromium.launch({ args: FLAGS });
      try {
        const P = await openVirtual(browser, sites[task.target].url, { ...task.v, design: task.sc.design });
        const start = await prepare(P, task.sc); await P.run(900);
        if (!start) { problems.push(`${task.name}: control not found`); continue; }
        await warm(P); await P.run(300);
        const shots = [], cuts = [];
        const shoot = async () => { const png = await P.step(16, true); shots.push(png ? crypto.createHash("sha256").update(png).digest("hex").slice(0, 24) : "none"); if (png) cuts.push(cut(png, start.crop, task.v.dsf)); if (PNGS && png) fs.writeFileSync(path.join(OUT, "png", `${task.name}#${String(shots.length).padStart(3, "0")}.png`.replace(/[^\w.#-]+/g, "_")), png); };
        await shoot();
        await shoot();
        await P.press(start.x, start.y);
        let x = start.x, y = start.y;
        for (const [dx, dy, ms] of task.sc.path) {
          const n = Math.max(1, Math.round(ms / 16)), x0 = x, y0 = y;
          for (let i = 1; i <= n; i++) { if (dx || dy) { x = x0 + (start.x + dx - x0) * i / n; y = y0 + (start.y + dy - y0) * i / n; await P.mouse("mouseMoved", x, y); } await shoot(); }
        }
        await P.release(x, y);
        for (let i = 0; i < 70; i++) await shoot(); // the glass travels, wobbles and lands (RELEASE_MS 480) and the part settles
        res[task.name] = shots;
        fs.writeFileSync(path.join(OUT, "cuts", task.name.replace(/[^\w.-]+/g, "_") + ".bin"), zlib.deflateSync(Buffer.concat(cuts.map(b => { const n = Buffer.alloc(4); n.writeUInt32BE(b.length); return Buffer.concat([n, b]); }))));
        for (const e of new Set(P.errors)) problems.push(`${task.name}: ${e}`);
      } catch (e) { problems.push(`${task.name}: CRASH ${String(e.message).split("\n")[0]}`); }
      finally { await browser.close().catch(() => {}); }
      if (++done % 10 === 0) process.stderr.write(`  ${done} scenarios\n`);
    }
  }));
  Object.values(sites).forEach(s => s.srv.close());
  const commit = (() => { try { return cp.execFileSync("git", ["rev-parse", "--short", "HEAD"], { cwd: VE }).toString().trim(); } catch (e) { return ""; } })();
  const file = path.join(OUT, "frames.json");
  fs.writeFileSync(file, JSON.stringify({ commit, chromium: (await (async () => { const b = await chromium.launch(); const v = b.version(); await b.close(); return v; })()), problems, frames: Object.fromEntries(Object.keys(res).sort().map(k => [k, res[k]])) }, null, 1));
  const n = Object.values(res).reduce((a, s) => a + s.length, 0);
  console.log(`${Object.keys(res).length} scenarios, ${n} frames in ${((Date.now() - t0) / 1000).toFixed(0)} s, ${problems.length} problems -> ${file}`);
  problems.slice(0, 20).forEach(p => console.log("  " + p));
}

// Two runs of the same code differ by a level or two here and there in the glass (the software rasterizer's rounding),
// and the list below a tab can redraw with a motion whose start comes from the compositor's real clock. So the verdict
// is taken on the glass's part of each frame (cut), and a pixel counts as different only beyond NOISE levels.
const NOISE = 2;
function readCuts(f) {
  const b = zlib.inflateSync(fs.readFileSync(f)), out = [];
  for (let p = 0; p < b.length;) { const n = b.readUInt32BE(p); out.push(b.subarray(p + 4, p + 4 + n)); p += 4 + n; }
  return out;
}
// A few motions outside the glass start on the compositor's real clock (a card's row redrawn after its toggle flips), so
// a frame can catch them a step apart from run to run. Each side may be several runs (comma-separated folders): a
// frame passes when some run before and some run after agree on it.
function compare(a, b) {
  const As = a.split(","), Bs = b.split(",");
  const load = d => ({ d, j: JSON.parse(fs.readFileSync(path.join(d, "frames.json"))) });
  const A = As.map(load), B = Bs.map(load);
  const near = (p, q) => { if (!p || !q || p.length !== q.length) return { n: Infinity, m: 255 }; let n = 0, m = 0; for (let j = 8; j < p.length; j++) { const d = Math.abs(p[j] - q[j]); if (d > m) m = d; if (d > NOISE) n++; } return { n, m }; };
  let bad = 0, same = 0, frames = 0, exact = 0, worst = 0, skipped = 0;
  // (scenarios in every run on both sides: a run limited with --grep adds samples for those only)
  const keys = [...new Set([...A, ...B].flatMap(r => Object.keys(r.j.frames)))], common = keys.filter(k => [...A, ...B].every(r => r.j.frames[k]));
  const onlySome = keys.filter(k => !common.includes(k) && A.some(r => r.j.frames[k]) && B.some(r => r.j.frames[k]));
  for (const k of keys) {
    const fn = k.replace(/[^\w.-]+/g, "_") + ".bin";
    const As = A.filter(r => r.j.frames[k]), Bs = B.filter(r => r.j.frames[k]);
    if (!As.length || !Bs.length) { skipped++; continue; } // (a side ran a --grep subset without it)
    const ca = As.map(r => readCuts(path.join(r.d, "cuts", fn))), cb = Bs.map(r => readCuts(path.join(r.d, "cuts", fn))), diff = [];
    const len = Math.max(...ca.map(c => c.length), ...cb.map(c => c.length)); void onlySome;
    for (let i = 0; i < len; i++) {
      frames++; if (As.some(r => Bs.some(t => r.j.frames[k][i] === t.j.frames[k][i]))) exact++;
      let best = { n: Infinity, m: 255 };
      for (const p of ca) for (const q of cb) { const r = near(p[i], q[i]); if (r.n < best.n || (r.n === best.n && r.m < best.m)) best = r; }
      if (!best.n) { if (best.m > worst) worst = best.m; } else diff.push(`${i}(${best.n} px, up to ${best.m})`);
    }
    if (diff.length) { bad++; console.log(`DIFFERENT ${k}: frames ${diff.slice(0, 8).join(", ")}${diff.length > 8 ? " …" : ""} of ${len}`); } else same++;
  }
  const c = r => [...new Set(r.map(x => x.j.commit))].join("+");
  console.log(`${same} scenarios identical, ${bad} different: ${frames} frames, ${exact} also identical as whole screenshots, the rest within ${worst} levels in the glass (${c(A)} vs ${c(B)})${skipped ? `; ${skipped} scenarios on one side only, skipped` : ""}`);
  const pr = [...A, ...B].flatMap(r => r.j.problems); if (pr.length) console.log(`problems:\n  ` + [...new Set(pr)].slice(0, 10).join("\n  "));
  process.exit(bad ? 1 : 0);
}

// ---- perf: the real clock ------------------------------------------------------------------------------
async function perf() {
  const RUNS = Number(arg("runs", 5)), out = {};
  const target = TARGETS[0], st = await site(target);
  const browser = await chromium.launch({ args: ["--enable-gpu-rasterization", "--ignore-gpu-blocklist"] });
  for (const gt of [1, 2]) for (const sc of SCEN) {
    if (GREP && !GREP.some(g => sc.name.includes(g))) continue;
    const rows = [];
    for (let r = 0; r < RUNS; r++) {
      const page = await browser.newPage({ viewport: { width: VW, height: VH }, deviceScaleFactor: Number(arg("dsf", 3)), colorScheme: "dark" });
      await initPage(page, { gt, yt: "dark", design: sc.design });
      await page.addInitScript(() => {
        // instruments: time in the glass's frame code, its filter's working area, the frame times
        window.__gp = { js: 0, frames: 0, area: 0, dts: [], last: 0 };
        const tick = t => { const g = window.__gp; if (g.on) { if (g.last) g.dts.push(t - g.last); g.last = t; } requestAnimationFrame(tick); }; requestAnimationFrame(tick);
      });
      await page.goto(st.url); await page.waitForFunction(() => typeof liquidFrame === "function" && typeof PREF !== "undefined", null, { timeout: 30000 });
      await page.waitForTimeout(1200);
      const P = { page, run: ms => page.waitForTimeout(ms) };
      const start = await prepare(P, sc); await page.waitForTimeout(900);
      if (!start) continue;
      await page.evaluate(() => {
        const real = liquidFrame, dpr = devicePixelRatio;
        window.liquidFrame = function () { const t = performance.now(); const r = real.apply(this, arguments); const g = window.__gp; g.js += performance.now() - t; g.frames++;
          for (const s of liquidSessions) for (const [F, c] of [[s.filter, s.copy], ...(s.zc ? [[s.zc.f, s.zc.el]] : [])]) { const f = F && F.f; if (!f || !c || c.style.filter === "none" || !c.style.filter) continue; const k = lzoom(s.box) * dpr, w = +f.getAttribute("width") * k, h = +f.getAttribute("height") * k; g.area += w * h * (F.d.length === 3 ? 9 : 2); } // (the target's zoomed copy, s.zc, counts too)
          return r; };
      });
      await warm(P); await page.waitForTimeout(400);
      const cdp = await page.context().newCDPSession(page); await cdp.send("Performance.enable");
      const m0 = Object.fromEntries((await cdp.send("Performance.getMetrics")).metrics.map(m => [m.name, m.value]));
      if (arg("profile")) { await cdp.send("Profiler.enable"); await cdp.send("Profiler.setSamplingInterval", { interval: 100 }); await cdp.send("Profiler.start"); }
      await page.evaluate(() => { window.__gp.on = true; });
      await page.mouse.move(start.x, start.y); await page.mouse.down();
      let x = start.x, y = start.y;
      for (const [dx, dy, ms] of sc.path) { const n = Math.max(1, Math.round(ms / 16)); for (let i = 1; i <= n; i++) { if (dx || dy) { x = start.x + dx * i / n; y = start.y + dy * i / n; await page.mouse.move(x, y); } await page.waitForTimeout(16); } }
      await page.mouse.up(); await page.waitForTimeout(1100);
      const g = await page.evaluate(() => { window.__gp.on = false; return window.__gp; });
      if (arg("profile")) {
        const { profile } = await cdp.send("Profiler.stop"), self = new Map(), dt = {};
        profile.samples.forEach((id, i) => { dt[id] = (dt[id] || 0) + (profile.timeDeltas[i] || 0); });
        for (const n of profile.nodes) { const k = `${n.callFrame.functionName || "(anon)"} ${n.callFrame.url.split("/").pop()}:${n.callFrame.lineNumber + 1}`; self.set(k, (self.get(k) || 0) + (dt[n.id] || 0) / 1000); }
        console.log([...self].sort((a, b) => b[1] - a[1]).slice(0, 18).map(([k, v]) => `   ${v.toFixed(1).padStart(6)} ms  ${k}`).join("\n"));
        // the lines of the glass's own code that the samples landed on
        const lines = new Map(); for (const n of profile.nodes) if (/liquid\.js$/.test(n.callFrame.url) && n.positionTicks) for (const t of n.positionTicks) lines.set(t.line, (lines.get(t.line) || 0) + t.ticks);
        console.log("   liquid.js lines (samples): " + [...lines].sort((a, b) => b[1] - a[1]).slice(0, 14).map(([l, t]) => `${l}:${t}`).join("  "));
      }
      const m1 = Object.fromEntries((await cdp.send("Performance.getMetrics")).metrics.map(m => [m.name, m.value]));
      const d = k => (m1[k] || 0) - (m0[k] || 0);
      const dts = g.dts.slice().sort((a, b) => a - b);
      rows.push({ jsMs: g.js, glassFrames: g.frames, jsPerFrame: g.js / Math.max(1, g.frames), filterMpx: g.area / 1e6, recalcs: d("RecalcStyleCount"), recalcMs: d("RecalcStyleDuration") * 1000, layouts: d("LayoutCount"), layoutMs: d("LayoutDuration") * 1000, scriptMs: d("ScriptDuration") * 1000, taskMs: d("TaskDuration") * 1000, p50: dts[dts.length >> 1] || 0, p90: dts[Math.floor(dts.length * .9)] || 0, worst: dts[dts.length - 1] || 0 });
      await page.close();
    }
    const med = k => { const v = rows.map(r => r[k]).sort((a, b) => a - b); return v[v.length >> 1]; };
    const keys = rows[0] ? Object.keys(rows[0]) : [];
    out[`gt${gt}/${sc.name}`] = Object.fromEntries(keys.map(k => [k, +med(k).toFixed(2)]));
    console.log(`gt${gt} ${sc.name.padEnd(16)} ` + keys.map(k => `${k} ${med(k).toFixed(1)}`).join("  "));
  }
  await browser.close(); st.srv.close();
  const f = arg("out"); if (f) { fs.mkdirSync(path.dirname(path.resolve(f)), { recursive: true }); fs.writeFileSync(path.resolve(f), JSON.stringify(out, null, 1)); }
}

(async () => {
  if (MODE === "frames") await frames();
  else if (MODE === "compare") compare(process.argv[3], process.argv[4]);
  else if (MODE === "perf") await perf();
  else { console.error("usage: glassperf.js frames|compare|perf (see the top of the file)"); process.exit(2); }
})().catch(e => { console.error(e); process.exit(2); });
