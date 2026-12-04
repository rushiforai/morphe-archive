#!/usr/bin/env node
// equiv/capture: the before-and-after proof for refactors that must not change anything a person sees
// (the ES modules plan). It draws the editor on a frozen, virtual clock (the same begin-frame and
// virtual-time control animcheck uses), so the frame at 250 ms is the same frame on every run, and
// records a fingerprint of every capture:
//   png   SHA-256 of the screenshot (pixels as the browser drew them)
//   dom   hash of the page's markup (scripts and styles left out)
//   anim  hash of the running animations (keyframes, timing, current time, state)
// compare.js lists every capture whose fingerprints differ between two runs.
//
//   node tools/equiv/capture.js --out /tmp/eq-base                 everything, App view and web, 412x896
//   node tools/equiv/capture.js --out dir --size 360x740 --target web --part screens
//   options: --target app|web|both  --size WxH  --part screens|cards|stories|all  --jobs N
//            --shard i/n (this process takes every n-th task, from i, 1-based)  --png (also keep the PNGs)
//            --grep text (only tasks whose name contains it)  --web dir (another copy of editor/web)
//
// Captures: for each UI design x list design x grouping, the first screen, the menu, every screen;
// every card opened (each UI design, Clean list, grouped); the restart dialog and search; the tutorial;
// and every story and demo of every option at fixed times (the jobs animcheck plays).
"use strict";
const { python } = require("../python.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process"), crypto = require("crypto");
const { routeFonts } = require("../fonts.js");
const { chromium } = require("playwright");
const HERE = __dirname, VE = path.join(HERE, "..", "..");
const arg = (n, d) => { const i = process.argv.indexOf("--" + n); return i < 0 ? d : (process.argv[i + 1] && !process.argv[i + 1].startsWith("--") ? process.argv[i + 1] : true); };
const OUT = path.resolve(arg("out", path.join(os.tmpdir(), "equiv")));
const WEB = path.resolve(arg("web", path.join(VE, "web"))), APP = path.join(path.dirname(WEB), "app");
const TARGETS = arg("target", "both") === "both" ? ["app", "web"] : [arg("target")];
const SIZE = String(arg("size", "412x896")), [VW, VH] = SIZE.split("x").map(Number);
const PART = String(arg("part", "all"));
const JOBS = Number(arg("jobs", Math.max(1, Math.min(8, os.cpus().length))));
const [SHARD, SHARDS] = String(arg("shard", "1/1")).split("/").map(Number);
const DUMP = !!arg("dump"), PNG = !!arg("png") || DUMP, GREP = arg("grep") ? String(arg("grep")).split("|") : null, grepOk = n => GREP.some(g => n.includes(g)); // --grep a|b: any of them
// story and demo frames, in ms after the card is tapped (or the option picked)
// --lite: stories at 4 moments instead of 8 (the check after each refactor step; the full set at each
// phase's end). A lite run is compared with a lite baseline: the moments shot change the clock's steps.
const LITE = process.argv.includes("--lite");
const AT = LITE ? [0, 250, 1000, 3500] : [0, 100, 250, 500, 1000, 2000, 3500, 5000];
// Between pictures the clock moves in steps of at least STEP ms, each with one frame. Every step is a round
// trip to the browser, and the run waits on those, not on the CPU (Nov 30: 20 to 25% CPU on 24 jobs).
const STEP = Number(arg("step", 100));
const { small } = require("./png.js"), CARD_SLICES = 4;
const THEMES = ["yt", "m3", "glass"], DESIGNS = ["classic", "toggles", "clean"];
const LSKEY = "morphe-visual-editor-v1";

const types = { ".html": "text/html", ".js": "text/javascript", ".mjs": "text/javascript", ".json": "application/json", ".css": "text/css", ".png": "image/png", ".svg": "image/svg+xml" };
function serve(dir) {
  const cache = new Map();
  return new Promise(res => {
    const srv = http.createServer((q, r) => {
      const u = decodeURIComponent(q.url.split("?")[0]), f = path.join(dir, u === "/" ? "index.html" : u);
      // files are read once and kept: every story loads a fresh page with all of them
      const send = d => { r.writeHead(200, { "Content-Type": (types[path.extname(f)] || "application/octet-stream") + "; charset=utf-8" }); r.end(d); };
      if (cache.has(f)) return send(cache.get(f));
      fs.readFile(f, (e, d) => { if (e) { r.writeHead(404); r.end(); return; } cache.set(f, d); send(d); });
    });
    srv.listen(0, "127.0.0.1", () => res(srv));
  });
}

// ---- a page on the virtual clock (as in animcheck) ---------------------------------------------------
const FLAGS = ["--enable-begin-frame-control", "--run-all-compositor-stages-before-draw", "--disable-threaded-animation", "--disable-threaded-scrolling", "--disable-checker-imaging", "--disable-new-content-rendering-timeout", "--disable-image-animation-resync"];
const hr = () => Number(process.hrtime.bigint() / 1000000n), sleep = ms => new Promise(r => setTimeout(r, ms));
// What the page looks like, as numbers: the markup and the running animations.
function pageSig() {
  const h = s => { let a = 0x811c9dc5; for (let i = 0; i < s.length; i++) { a ^= s.charCodeAt(i); a = Math.imul(a, 0x01000193); } return (a >>> 0).toString(16); };
  const b = document.body.cloneNode(true);
  b.querySelectorAll("script, link, style").forEach(e => e.remove());
  // time stamps the page keeps in its markup (when a comparison was first fitted): a moment, not a look,
  // and it can land a fraction of a millisecond apart from run to run
  b.querySelectorAll("[data-fit]").forEach(e => e.setAttribute("data-fit", "t"));
  const desc = el => !el ? "-" : el.id ? "#" + el.id : el.tagName ? el.tagName.toLowerCase() + "." + String(el.className && el.className.baseVal !== undefined ? el.className.baseVal : el.className).trim().split(/\s+/).join(".") : String(el);
  // An animation still waiting for its first frame (pending) is left out: when it gets its start time
  // depends on the compositor thread, on the real clock, so on a busy machine it can sit there for a few
  // frames in one run and not in another. Once it really runs it is counted, in the next capture.
  // Likewise an animation on a part that is not drawn at all (the closed menu): it changes no pixel, and
  // whether a hidden part starts a transition while loading can also depend on the real clock.
  const seen = a => { const t = a.effect && a.effect.target; return !t || !t.checkVisibility || t.checkVisibility({ opacityProperty: true, visibilityProperty: true }); };
  const anims = document.getAnimations().filter(a => !a.pending && seen(a)).map(a => {
    const e = a.effect, t = e && e.getTiming ? e.getTiming() : {};
    let kf = ""; try { kf = JSON.stringify(e.getKeyframes()); } catch (x) { kf = "?"; }
    return [a.constructor.name, a.animationName || a.transitionProperty || "", desc(e && e.target), e && e.pseudoElement || "", kf, t.duration, t.delay, t.easing, t.iterations, t.fill, a.playState, Math.round(a.currentTime || 0)].join("|");
  });
  if (window.__equivDump) { window.__equivHtml = b.innerHTML; window.__equivAnims = anims.join("\n"); }
  return { dom: h(b.innerHTML) + ":" + b.innerHTML.length, anim: h(anims.join("\n")) + ":" + anims.length, nAnim: anims.length };
}
async function openPage(browser, url, seed) {
  // one time zone and language on every machine
  const page = await browser.newPage({ viewport: { width: VW, height: VH }, deviceScaleFactor: 1, hasTouch: true, timezoneId: "Europe/Zurich", locale: "en-US", colorScheme: "dark" }); // YouTube dark (the editor follows YouTube light or dark)
  const errors = []; page.on("pageerror", e => errors.push(e.message)); page.on("console", m => { if (m.type() === "error" && !/Failed to load resource|net::ERR/.test(m.text())) errors.push(m.text()); });
  await routeFonts(page);
  await page.addInitScript(([key, seed]) => {
    try {
      localStorage.clear();
      if (seed.tutorial !== false) { localStorage.setItem(key + "-tutorial", "1"); ["tabs", "clean", "grouped"].forEach(x => localStorage.setItem(key + "-tut-" + x, "1")); }
      if (seed.save) localStorage.setItem(key, JSON.stringify(seed.save));
    } catch (e) { /* no storage */ }
  }, [LSKEY, seed]);
  // The wall clock is frozen too: the status bar shows the time of day, and a few waits measure Date.now()
  // differences, which would otherwise follow the real clock while timers follow the virtual one. Date
  // starts at a fixed moment and moves with performance.now(), the page's own (virtual) clock.
  // performance.now() and event time stamps are rounded to whole milliseconds: Chromium blurs them by up
  // to 0.1 ms with a random jitter (a timing-attack guard), so the same virtual moment read slightly
  // differently on every run, and anything computed from it (the Niconico comments' start offsets) did too.
  // The tool only ever moves the clock in whole milliseconds, so rounding gives back the exact value.
  await page.addInitScript(() => {
    const pn = performance.now.bind(performance); performance.now = () => Math.round(pn());
    // requestAnimationFrame callbacks get the page clock too: their own time stamp is the frame time the
    // tool hands Chromium, whose offset from performance.now() differs from run to run, so code that mixes
    // the two (the swipe HUD's progress) landed a little differently on every run.
    const raf = window.requestAnimationFrame.bind(window); window.requestAnimationFrame = cb => raf(() => cb(performance.now()));
    const ts = Object.getOwnPropertyDescriptor(Event.prototype, "timeStamp");
    if (ts && ts.get) Object.defineProperty(Event.prototype, "timeStamp", { configurable: true, get() { return Math.round(ts.get.call(this)); } });
  });
  await page.addInitScript(() => {
    const Real = Date, T0 = Real.UTC(2026, 10, 30, 8, 41, 0);
    const now = () => T0 + performance.now();
    function D(...a) { if (!new.target) return new Real(now()).toString(); return a.length ? new Real(...a) : new Real(now()); }
    D.prototype = Real.prototype; D.now = now; D.UTC = Real.UTC; D.parse = Real.parse;
    window.Date = D;
  });
  await page.addInitScript({ path: path.join(VE, "tools", "animcheck", "probe.js") });
  if (DUMP) await page.addInitScript(() => { window.__equivDump = true; });
  const cdp = await page.context().newCDPSession(page);
  // The page loads on the virtual clock as well, from the first byte: performance.now(), timers and frame
  // times then start from the same point on every run (a page loaded on the real clock starts its virtual
  // time wherever loading happened to end, and loops and timestamps keyed to that shift from run to run).
  // Frame times start an hour ahead of the machine's own monotonic clock: an animation whose start time is
  // taken from the real clock (a race with the compositor) then always lies far in the past and simply
  // finishes, the same way on every run, instead of sitting at its first frame until frame time catches up.
  let ticks = hr() + 3600000;
  const frame = (interval, shot) => cdp.send("HeadlessExperimental.beginFrame", { frameTimeTicks: ticks, interval, noDisplayUpdates: !shot, ...(shot ? { screenshot: { format: "png" } } : {}) });
  const grant = ms => new Promise((res, rej) => {
    const to = setTimeout(() => rej(new Error("virtual time stalled")), 20000);
    cdp.once("Emulation.virtualTimeBudgetExpired", () => { clearTimeout(to); res(); });
    cdp.send("Emulation.setVirtualTimePolicy", { policy: "pauseIfNetworkFetchesPending", budget: ms }).catch(rej);
  });
  const step = async (ms, shot) => { await grant(ms); ticks += ms; const r = await frame(ms, shot); return shot && r.screenshotData ? Buffer.from(r.screenshotData, "base64") : null; };
  await cdp.send("Emulation.setVirtualTimePolicy", { policy: "pause" });
  let loaded = false;
  const nav = page.goto(url).then(() => { loaded = true; }, e => { loaded = e; });
  const ready = () => page.evaluate(() => typeof PREF !== "undefined" && Object.keys(PREF).length > 100 && typeof MEMBERS !== "undefined" && Object.keys(MEMBERS).length > 3).catch(() => false);
  for (let t = 0; ; t += 50) {
    await step(50).catch(() => {});
    if (loaded instanceof Error) throw loaded;
    // checked at fixed moments of virtual time, never "as soon as loading finished" on the real clock,
    // so the page starts at the same virtual moment on every run
    if (t % 150 === 0 && await ready()) break;
    if (t > 20000) throw new Error("the page did not start within 20 s of virtual time");
  }
  await nav;
  for (let t = 0; t < 300; t += STEP) await step(Math.min(STEP, 300 - t));
  // run(ms, every, exact): exact keeps the given step (a story between its pictures)
  const run = async (ms, every = 50, exact = false) => { if (!exact) every = Math.max(every, STEP); for (let t = 0; t < ms; t += every) await step(Math.min(every, ms - t)); };
  const ev = (fn, a) => page.evaluate(([f, x]) => window.__animcheck[f](x), [fn, a]);
  return { page, step, run, ev, errors };
}

// ---- recording ----------------------------------------------------------------------------------------
const results = {}, problems = [];
let BROWSER = "", SEQ = 0; // seq: the order captures were taken in (for finding where two runs part)
async function shoot(P, name, settle = 50) {
  // The picture is taken with the running animations held still for its last 3 ms (1 ms for stories). Moving text (the
  // Niconico comments) was drawn a fraction of a pixel apart from run to run although the page reported
  // the same markup and animation times to a ten-thousandth of a millisecond; holding still before the
  // picture made that rarer (19 of 57 to 14 of 57 cards) but not gone. recheck.js treats such cards by
  // markup and animations only (see there).
  const hold = Math.min(3, settle); // stories shoot 1 ms after their moment
  if (settle > hold) await P.step(settle - hold);
  await P.page.evaluate(() => { window.__equivHeld = document.getAnimations().filter(a => a.playState === "running" && !a.pending); window.__equivHeld.forEach(a => a.pause()); });
  for (let i = 1; i < hold; i++) await P.step(1);
  const png = await P.step(1, true);
  await P.page.evaluate(() => { (window.__equivHeld || []).forEach(a => a.play()); window.__equivHeld = null; });
  const sig = await P.page.evaluate(pageSig);
  results[name] = { seq: ++SEQ, png: png ? crypto.createHash("sha256").update(png).digest("hex").slice(0, 32) : "none", dom: sig.dom, anim: sig.anim };
  // the small picture compare.js checks within a tolerance (png.js)
  if (png) fs.writeFileSync(path.join(OUT, "small", `${SIZE} ${name}`.replace(/[^\w.-]+/g, "_") + ".bin"), small(png));
  if (PNG && png) { const f = path.join(OUT, "png", name.replace(/[^\w.-]+/g, "_") + ".png"); fs.writeFileSync(f, png); }
  if (DUMP) fs.writeFileSync(path.join(OUT, "png", name.replace(/[^\w.-]+/g, "_") + ".html"), (await P.page.evaluate(() => window.__equivHtml || "")).replace(/></g, ">\n<"));
  if (DUMP) fs.writeFileSync(path.join(OUT, "png", name.replace(/[^\w.-]+/g, "_") + ".anims"), await P.page.evaluate(() => window.__equivAnims || ""));
  for (const e of new Set(P.errors)) problems.push(`${name}: ${e}`);
  P.errors.length = 0;
}
// The page's own calls used to move around (the same ones the regression checks use).
const go = {
  closeMenu: () => { const pk = document.getElementById("picker"); if (document.documentElement.classList.contains("menupage") || (pk && pk.classList.contains("open"))) setPicker(false); },
  openMenu: () => { if (typeof setPicker === "function") setPicker(true); },
  screen: id => { const pk = document.getElementById("picker"); if (document.documentElement.classList.contains("menupage") || (pk && pk.classList.contains("open"))) setPicker(false); selected = null; if (section !== id) switchSection(id); document.getElementById("scroller") && (document.getElementById("scroller").scrollTop = 0); },
  scrollEnd: () => { const s = document.getElementById("scroller"); if (s) s.scrollTop = s.scrollHeight; },
  screens: () => Object.keys(MEMBERS).filter(s => SECTIONS.some(x => x.id === s) || (typeof GROUPS !== "undefined" && GROUPS.some(g => g.tabs.some(t => t[0] === s)))),
  keys: sec => { const m = MEMBERS[sec]; return (m ? [...m.live, ...m.misc] : []).filter(k => PREF[k] && PREF[k].type !== "screen" && inVersion(k) && document.querySelector(`#list [data-k="${k}"]`)); },
};
const call = (P, fn, a) => P.page.evaluate(([src, x]) => (0, eval)("(" + src + ")")(x), [fn.toString(), a]);

function tasksFor(target) {
  const t = [];
  if (PART === "all" || PART === "screens") {
    for (const th of THEMES) for (const de of DESIGNS) for (const gr of [true, false]) t.push({ kind: "screens", target, th, de, gr, name: `${target}/screens/${th}-${de}-${gr ? "grouped" : "flat"}` });
    for (const th of THEMES) t.push({ kind: "tutorial", target, th, name: `${target}/tutorial/${th}` });
  }
  // the cards of one design are walked in CARD_SLICES jobs (every 4th screen each), so no single long walk
  // keeps the run going while the other workers wait
  if (PART === "all" || PART === "cards") for (const th of THEMES) for (let sl = 0; sl < CARD_SLICES; sl++) t.push({ kind: "cards", target, th, sl, name: `${target}/cards/${th}` });
  if (PART === "all" || PART === "stories") t.push({ kind: "stories", target, name: `${target}/stories` });
  return t;
}
const open = async url => { const browser = await chromium.launch({ args: FLAGS }); return { browser, ...await openPage(browser, url, { save: { theme: "yt", design: "clean", grouped: true, lv: 2 } }) }; };
// Screens, cards and the tutorial each get a browser of their own: pages of one browser share its
// virtual clock, and the worker's own page must not move while another page is driven.
async function runTask(P, task, url) {
  if (task.kind === "story") return runStory(P, task, url);
  const browser = await chromium.launch({ args: FLAGS });
  try { await runPageTask(task, url, browser); } finally { await browser.close().catch(() => {}); }
}
async function runPageTask(task, url, browser) {
  const save = th => ({ theme: th, design: task.de || "clean", grouped: task.gr !== undefined ? task.gr : true, lv: 2 });
  if (task.kind === "screens") {
    const Q = await openPage(browser, url, { save: save(task.th) });
    try {
      await Q.run(1500, 100); await shoot(Q, `${task.name}/start`);
      await call(Q, go.openMenu); await Q.run(900, 100); await shoot(Q, `${task.name}/menu`);
      await call(Q, go.closeMenu); await Q.run(900, 100);
      for (const s of await call(Q, go.screens)) {
        await call(Q, go.screen, s); await Q.run(1200, 100); await shoot(Q, `${task.name}/${s}`);
        await call(Q, go.scrollEnd); await Q.run(600, 100); await shoot(Q, `${task.name}/${s}@end`);
      }
      if (task.de === "clean" && task.gr) {
        await call(Q, () => restartDialog()); await Q.run(700, 100); await shoot(Q, `${task.name}/dialog-restart`);
        await call(Q, () => closeDialog()); await Q.run(700, 100);
        await call(Q, () => setSearch(true)); await Q.run(700, 100); await shoot(Q, `${task.name}/search`);
      }
    } finally { await Q.page.close(); }
    return;
  }
  if (task.kind === "tutorial") {
    const Q = await openPage(browser, url, { save: save(task.th), tutorial: false });
    try { let t = 0; for (const at of [300, 1000, 2000, 3500]) { await Q.run(at - t, 50); t = at; await shoot(Q, `${task.name}/${at}`); } }
    finally { await Q.page.close(); }
    return;
  }
  if (task.kind === "cards") {
    const Q = await openPage(browser, url, { save: save(task.th) });
    try {
      await call(Q, go.closeMenu); await Q.run(900, 100);
      for (const s of (await call(Q, go.screens)).filter((x, i) => i % CARD_SLICES === task.sl)) {
        await call(Q, go.screen, s); await Q.run(1000, 100);
        for (const k of await call(Q, go.keys, s)) {
          if (GREP && !grepOk(`${task.name}/${s}/${k}`)) continue;
          await Q.ev("prepare", { key: k }); await Q.run(600, 100);
          await Q.ev("tap", { key: k }); await Q.run(400, 50);
          await shoot(Q, `${task.name}/${s}/${k.replace(/^morphe_/, "")}`);
        }
      }
    } finally { await Q.page.close(); }
    return;
  }
}
// Each story starts on a freshly loaded page, so what it shows never depends on which stories the same
// worker happened to play before it (workers take tasks in whatever order they finish).
async function runStory(P, task, url) {
  {
    await P.page.close().catch(() => {});
    Object.assign(P, await openPage(P.browser, url, { save: { theme: "yt", design: "clean", grouped: true, lv: 2 } }));
    const { job } = task;
    await P.ev("prepare", job); await P.run(1300, 100);
    await P.ev("rest", job); await P.run(900, 100);
    if (String(job.value) === String(job.def)) await P.ev("tap", job);
    else { await P.ev("tap", job); await P.run(700); await P.ev("pick", job); }
    let t = 0;
    for (const at of AT) { if (at > t) await P.run(at - t, 50, true); t = at; await shoot(P, `${task.name}@${at}`, 1); }
    // no "leave": the next story gets a fresh page anyway
  }
}

(async () => {
  fs.mkdirSync(path.join(OUT, "small"), { recursive: true }); if (PNG) fs.mkdirSync(path.join(OUT, "png"), { recursive: true });
  const t0 = Date.now();
  // One queue for both targets, longest tasks first (screens and card walks, then stories): a worker that
  // finishes its share takes the next task of either target instead of idling while the other half runs on
  // (Nov 30 on the PC: the web stories ran alone for 10 minutes at 6 to 16% CPU).
  const servers = [], urls = {}, firsts = [];
  let tasks = [];
  for (const target of TARGETS) {
    let dir = WEB;
    if (target === "app") {
      dir = fs.mkdtempSync(path.join(os.tmpdir(), "equiv-app-"));
      fs.rmSync(dir, { recursive: true });
      cp.execFileSync(...python([path.join(APP, "build_app_view.py"), dir]), { stdio: "ignore" });
      dir = path.join(dir, "app");
    }
    const srv = await serve(dir); servers.push(srv); urls[target] = `http://127.0.0.1:${srv.address().port}/index.html`;
    let t = tasksFor(target);
    const first = await open(urls[target]); firsts.push(first); BROWSER = first.browser.version();
    if (t.some(x => x.kind === "stories")) {
      const info = await first.ev("info");
      const defs = await first.page.evaluate(() => Object.fromEntries(Object.keys(PREF).map(k => [k, defaults[k]])));
      t = t.filter(x => x.kind !== "stories").concat(info.jobs.map(j => ({ kind: "story", target, job: { ...j, def: defs[j.key] }, name: `${target}/stories/${j.key.replace(/^morphe_/, "")}=${String(j.value)}` })));
    }
    tasks.push(...t);
  }
  if (GREP) tasks = tasks.filter(t => grepOk(t.name) || t.kind === "cards");
  tasks = tasks.filter((t, i) => i % SHARDS === SHARD - 1);
  const rank = { cards: 0, screens: 1, tutorial: 2, story: 3 };
  const queue = tasks.slice().sort((a, b) => rank[a.kind] - rank[b.kind]), n = Math.min(JOBS, Math.max(1, tasks.length));
  const workers = [...firsts.slice(0, n), ...await Promise.all(Array.from({ length: Math.max(0, n - firsts.length) }, () => open(urls[TARGETS[0]])))];
  await Promise.all(firsts.slice(n).map(P => P.browser.close().catch(() => {})));
  let done = 0;
  await Promise.all(workers.map(async P => {
    for (let task; (task = queue.shift());) {
      try { await runTask(P, task, urls[task.target]); }
      catch (e) {
        problems.push(`${task.name}: CRASH ${String(e.message).split("\n")[0]}`);
        // a broken tool must not run on for an hour: stop once crashes pile up
        if (problems.filter(p => p.includes(": CRASH ")).length >= 20) { console.error("stopped: 20 tasks crashed\n  " + problems.slice(-5).join("\n  ")); process.exit(3); }
        try { await P.browser.close(); } catch (x) { /* gone */ }
        Object.assign(P, await open(urls[task.target]));
      }
      if (++done % 100 === 0) process.stderr.write(`  ${done}/${tasks.length} tasks\n`);
    }
  }));
  await Promise.all(workers.map(P => P.browser.close().catch(() => {})));
  servers.forEach(s => s.close());
  const file = path.join(OUT, `captures-${SIZE}-${TARGETS.join("+")}-${PART}${SHARDS > 1 ? `-shard${SHARD}of${SHARDS}` : ""}.json`);
  const sorted = Object.fromEntries(Object.keys(results).sort().map(k => [k, results[k]]));
  fs.writeFileSync(file, JSON.stringify({ machine: `${os.platform()}-${os.arch()} chromium ${BROWSER}`, playwright: require("playwright/package.json").version, commit: (() => { try { return cp.execFileSync("git", ["rev-parse", "--short", "HEAD"], { cwd: VE }).toString().trim(); } catch (e) { return ""; } })(), size: SIZE, targets: TARGETS, part: PART, shard: `${SHARD}/${SHARDS}`, problems, captures: sorted }, null, 1));
  console.log(`${Object.keys(results).length} captures (${TARGETS.join(" + ")}, ${SIZE}, ${PART}) in ${((Date.now() - t0) / 1000).toFixed(1)} s, ${problems.length} page errors -> ${file}`);
  for (const p of problems.slice(0, 20)) console.log("  " + p);
})().catch(e => { console.error(e); process.exit(2); });
