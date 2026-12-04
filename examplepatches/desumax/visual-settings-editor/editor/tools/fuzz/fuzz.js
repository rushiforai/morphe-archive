#!/usr/bin/env node
// fuzz: random sequences of what a person does in the App view (taps on menu cards, rows, tabs and the top
// bar, Back from the app, edge swipes, scrolls, search, dialogs), each at a random moment, while the page is
// checked on every frame and once it has settled (ES modules plan, phase 7). It changes no editor code; it
// finds the moments where two things move or wait at once and nothing decides which one wins.
//
//   node tools/fuzz/fuzz.js                         seeds 1-40, 40 steps each, App view at 412x896
//   node tools/fuzz/fuzz.js --seeds 1-200 --jobs 8  more seeds, side by side
//   node tools/fuzz/fuzz.js --replay out/seed-17.json [--times 5] [--shrink]
//   options: --steps N  --size WxH  --out dir  --only <invariant>
//
// Invariants (each failure names one):
//   page-error     the page threw
//   menu-over      the menu is drawn over a screen that is neither growing out of it nor being swiped away
//                  (window.__trace's BAD line, app/app-pre.js), on any frame
//   two-motions    two running animations animate the same property of the same element at once, on any
//                  frame (one of them is a leftover nobody stopped)
//   left-classes   a motion class is still on <html> once everything has been still for 3 s
//                  (cardgrow, grown, menupop, peekreset, peekback, touchwait)
//   left-motion    a finite animation is still running once everything has been still for 3 s (outside the
//                  comparisons and live demos, which loop on purpose)
//   belief         once settled, what the page believes is on screen (menupage) is not what is drawn there
//
// A seed's actions and their times are written to out/seed-N.json, so a failure can be replayed and
// shrunk (--shrink drops actions while the same invariant still fails). The clock is the real one, so a
// replay can miss a timing-only failure: --times runs it several times.
"use strict";
const { python } = require("../python.js");
const { chromium } = require("playwright");
const { routeFonts } = require("../fonts.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process");

const VE = path.resolve(__dirname, "..", "..");
const arg = (n, d) => { const i = process.argv.indexOf("--" + n); return i < 0 ? d : (process.argv[i + 1] && !process.argv[i + 1].startsWith("--") ? process.argv[i + 1] : true); };
const [S0, S1] = String(arg("seeds", "1-40")).split("-").map(Number);
const STEPS = Number(arg("steps", 40)), JOBS = Number(arg("jobs", Math.max(1, Math.min(4, os.cpus().length - 1))));
const [VW, VH] = String(arg("size", "412x896")).split("x").map(Number);
const OUT = path.resolve(arg("out", path.join(os.tmpdir(), "fuzz")));
const ONLY = arg("only") ? String(arg("only")) : null;
const SETTLE_MS = 3000;
fs.mkdirSync(OUT, { recursive: true });

// ---- the site: web/ plus the App view build, as the preview is published --------------------------
function buildSite() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "fuzz-site-"));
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
const sleep = ms => new Promise(r => setTimeout(r, ms));
// a small seeded random source (mulberry32), so a seed always makes the same actions
function rng(seed) { let a = seed >>> 0; return () => { a = (a + 0x6D2B79F5) >>> 0; let t = a; t = Math.imul(t ^ (t >>> 15), t | 1); t ^= t + Math.imul(t ^ (t >>> 7), t | 61); return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }

// ---- what runs inside the page: the frame checks --------------------------------------------------------
function installChecks() {
  const fz = (window.__fz = { dup: [], seen: new Set(), navc: [] });
  if (window.__trace && !__trace.on) __trace.start();
  const SKIP = new Set(["offset", "easing", "composite", "computedOffset"]);
  const name = el => el ? (el.id ? "#" + el.id : el.tagName.toLowerCase() + (el.className && typeof el.className === "string" ? "." + el.className.trim().split(/\s+/).slice(0, 2).join(".") : "")) : "?";
  const frame = () => {
    const by = new Map();
    for (const a of document.getAnimations()) {
      if (a.playState !== "running" || !a.effect || !a.effect.target || a.effect.composite && a.effect.composite !== "replace") continue;
      if (a instanceof CSSTransition) continue; // a transition replaces its own predecessor on the same property
      let props = [];
      try { props = [...new Set(a.effect.getKeyframes().flatMap(k => Object.keys(k).filter(p => !SKIP.has(p))))]; } catch (e) { /* none */ }
      for (const p of props) {
        const key = (a.effect.pseudoElement || "") + p, t = a.effect.target; // (::after is an element of its own)
        if (!by.has(t)) by.set(t, new Map());
        const m = by.get(t); m.set(key, (m.get(key) || []).concat(a));
      }
    }
    for (const [t, m] of by) for (const [p, list] of m) if (list.length > 1) {
      const id = name(t) + " " + p + " x" + list.length;
      if (!fz.seen.has(id)) { fz.seen.add(id); fz.dup.push({ t: Math.round(performance.now()), what: id, anims: list.map(a => a.id || (a.animationName ? "css:" + a.animationName : "waapi")).join(", ") }); }
    }
    // the navigation's classes are the ones its state shows (app/nav.js, since phase 8)
    if (window.nav && window.NAV_CLASSES) {
      const c = document.documentElement.classList, own = [...new Set(Object.values(NAV_CLASSES).flat())];
      const want = NAV_CLASSES[nav.state] || [], have = own.filter(x => c.contains(x));
      if (want.length !== have.length || want.some(x => !c.contains(x))) {
        const id = nav.state + ": " + have.join(" ");
        if (!fz.seen.has(id)) { fz.seen.add(id); fz.navc.push(`${Math.round(performance.now())} ms: state ${nav.state} shows [${want.join(" ")}], <html> has [${have.join(" ")}]`); }
      }
    }
    requestAnimationFrame(frame);
  };
  requestAnimationFrame(frame);
}
function settledState() {
  const root = document.documentElement, c = root.classList;
  const left = ["cardgrow", "grown", "menupop", "peekreset", "peekback", "touchwait"].filter(x => c.contains(x));
  // (comparisons and live demos play over and over on purpose: #canvas, #stage)
  const looping = t => !!(t && t.closest && t.closest("#canvas, #stage"));
  const motion = document.getAnimations().filter(a => a.playState === "running" && a.effect && a.effect.getTiming().iterations !== Infinity && !looping(a.effect.target))
    .map(a => (a.effect.target ? (a.effect.target.id || a.effect.target.className || a.effect.target.tagName) : "?") + (a.animationName ? " css:" + a.animationName : a instanceof CSSTransition ? " transition:" + a.transitionProperty : " waapi"));
  const pk = document.getElementById("picker"), ed = document.querySelector(".editor"), dlg = document.getElementById("dlg");
  const dlgOpen = dlg && dlg.classList.contains("open"), searching = document.getElementById("app").classList.contains("searching");
  const at = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
  const inMenu = !!(at && pk && pk.contains(at)), inEd = !!(at && ed && ed.contains(at));
  const pOp = pk ? +getComputedStyle(pk).opacity : 0;
  let belief = null;
  if (!dlgOpen && !searching && !(document.getElementById("tut") && document.getElementById("tut").classList.contains("on"))) {
    if (c.contains("menupage") && !(inMenu && pOp > .98)) belief = `the page believes the menu is shown, but ${inMenu ? "it is faded (" + pOp.toFixed(2) + ")" : "the centre shows " + (at ? at.id || at.className || at.tagName : "nothing")}`;
    if (!c.contains("menupage") && (pOp > .02 || inMenu)) belief = `the page believes a screen is shown, but the menu is drawn (opacity ${pOp.toFixed(2)})`;
    if (!c.contains("menupage") && !inEd && !inMenu && !belief) belief = `the page believes a screen is shown, but the centre shows ${at ? at.id || at.className || at.tagName : "nothing"}`;
  }
  const bad = window.__trace ? __trace.dump().split("\n").filter(l => l.split("\t")[1] === "BAD") : [];
  return { left, motion, belief, bad, dup: window.__fz ? window.__fz.dup : [], navc: window.__fz ? window.__fz.navc : [], menupage: c.contains("menupage"), state: window.nav ? nav.state : null };
}

// ---- actions --------------------------------------------------------------------------------------------
// Each action is data ({ kind, ... }), drawn from the seed, then played; the same data replays it.
const TAPS = ["#picker .pick", "#picker [data-group]", "#list [data-row]", "#list .row button", "#list .seg button", "[data-sec]", "#btnBack", "#btnSearch", "#qClose", "#dlg button", "#dlg .opt", ".snack button"];
function draw(r) {
  const pick = a => a[Math.floor(r() * a.length)], u = r();
  if (u < .40) return { kind: "tap", sel: pick(TAPS), n: r(), gap: Math.round(r() * r() * 900) };
  if (u < .50) return { kind: "back", gap: Math.round(r() * r() * 900) };
  // the Back key: the app sends its start, then Back itself (on the phone 104 ms apart), maybe a tap between
  if (u < .56) return { kind: "key", mid: Math.round(30 + r() * 170), tap: r() < .5 ? pick(TAPS) : null, n: r(), cancel: r() < .15, gap: Math.round(r() * r() * 900) };
  if (u < .66) return { kind: "edge", to: Math.round(40 + r() * 300), ms: Math.round(80 + r() * 500), cancel: r() < .3, gap: Math.round(r() * r() * 900) };
  // the system's Back gesture, as the app passes it on (Android 14+: start, the finger's place, Back or cancel)
  if (u < .72) return { kind: "swipe", edge: r() < .8 ? 0 : 1, to: Math.round(40 + r() * 300), ms: Math.round(80 + r() * 500), cancel: r() < .3, gap: Math.round(r() * r() * 900) };
  if (u < .86) return { kind: "scroll", dy: Math.round((r() - .5) * 1200), ms: Math.round(60 + r() * 400), gap: Math.round(r() * r() * 600) };
  if (u < .91) return { kind: "search", q: pick(["speed", "shorts", "hide", "glass", "seek", "comments"]), gap: Math.round(r() * 600) };
  return { kind: "wait", gap: Math.round(r() * 1500) };
}
async function touchDrag(cdp, x0, y0, x1, y1, ms) {
  const n = Math.max(3, Math.round(ms / 16));
  await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: x0, y: y0 }] });
  for (let i = 1; i <= n; i++) {
    await sleep(ms / n);
    await cdp.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: [{ x: x0 + (x1 - x0) * i / n, y: y0 + (y1 - y0) * i / n }] });
  }
  await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
}
async function play(ctx, a) {
  const { p, f, cdp, off } = ctx;
  if (a.kind === "tap") {
    // a visible element the finger can reach (the topmost thing at its centre is it or inside it)
    const xy = await f.evaluate(([sel, n]) => {
      const els = [...document.querySelectorAll(sel)].filter(e => {
        const r = e.getBoundingClientRect(); if (r.width < 4 || r.height < 4 || r.bottom < 0 || r.top > innerHeight || r.right < 0 || r.left > innerWidth) return false;
        const x = Math.min(innerWidth - 2, Math.max(2, r.left + r.width / 2)), y = Math.min(innerHeight - 2, Math.max(2, r.top + r.height / 2)), at = document.elementFromPoint(x, y);
        return at && (at === e || e.contains(at));
      });
      if (!els.length) return null;
      const e = els[Math.floor(n * els.length)], r = e.getBoundingClientRect();
      return [Math.min(innerWidth - 2, Math.max(2, r.left + r.width / 2)), Math.min(innerHeight - 2, Math.max(2, r.top + r.height / 2))];
    }, [a.sel, a.n]);
    if (xy) await p.touchscreen.tap(off.x + xy[0], off.y + xy[1]);
    return !!xy;
  }
  if (a.kind === "back") { await f.evaluate(() => window.morpheBack && window.morpheBack()); return true; }
  if (a.kind === "key") {
    await f.evaluate(() => window.morpheBackStart && window.morpheBackStart(2));
    await sleep(a.mid / 2);
    if (a.tap) await play(ctx, { kind: "tap", sel: a.tap, n: a.n });
    await sleep(a.mid / 2);
    await f.evaluate(c => { const fn = c ? window.morpheBackCancel : window.morpheBack; if (fn) fn(); }, a.cancel);
    return true;
  }
  if (a.kind === "swipe") {
    const x0 = a.edge ? off.w - 2 : 2, x1 = a.edge ? off.w - a.to : a.to, n = Math.max(3, Math.round(a.ms / 16));
    await f.evaluate(([e, x]) => window.morpheBackStart && window.morpheBackStart(e, x), [a.edge, x0]);
    let p = 0;
    for (let i = 1; i <= n; i++) {
      await sleep(a.ms / n);
      const x = x0 + (x1 - x0) * i / n; p = Math.min(1, Math.abs(x - x0) / (off.w * .45));
      await f.evaluate(([q, xx]) => window.morpheBackProgress && window.morpheBackProgress(q, xx), [p, x]);
    }
    await f.evaluate(back => { const fn = back ? window.morpheBack : window.morpheBackCancel; if (fn) fn(); }, !a.cancel && p > .33);
    return true;
  }
  if (a.kind === "edge") {
    // the App view turns a touch from the left edge into the app's Back gesture (app-post.js)
    const y = off.y + off.h * .5, x0 = off.x + 6, x1 = off.x + Math.min(a.to, off.w - 10);
    await touchDrag(cdp, x0, y, a.cancel ? x0 + 30 : x1, y, a.ms);
    return true;
  }
  if (a.kind === "scroll") {
    const x = off.x + off.w * .6, y0 = off.y + off.h * .6, y1 = Math.max(off.y + 60, Math.min(off.y + off.h - 20, y0 - a.dy));
    await touchDrag(cdp, x, y0, x, y1, a.ms);
    return true;
  }
  if (a.kind === "search") {
    const ok = await play(ctx, { kind: "tap", sel: "#btnSearch", n: 0 });
    if (ok) { await sleep(250); await p.keyboard.type(a.q, { delay: 20 }); }
    return ok;
  }
  return true;
}

async function runSeed(browser, base, seed, actions) {
  const ctx = await browser.newContext({ viewport: { width: VW + 80, height: VH + 160 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
  const p = await ctx.newPage(), errors = [];
  p.on("pageerror", e => errors.push(e.message));
  await routeFonts(p);
  await p.addInitScript(() => { try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); localStorage.removeItem("appview-pending"); } catch (e) { /* none */ } });
  await p.goto(base + "appview.html"); await sleep(2500);
  const f = p.frames().find(x => /app\/index/.test(x.url()));
  if (!f) { await ctx.close(); return { seed, error: "no App view frame" }; }
  const box = await (await f.frameElement()).boundingBox();
  const cdp = await ctx.newCDPSession(p);
  const c = { p, f, cdp, off: { x: box.x, y: box.y, w: box.width, h: box.height } };
  f.on && f.page().on("frameattached", () => {});
  await f.evaluate(installChecks);
  const r = rng(seed), log = [];
  const list = actions || Array.from({ length: STEPS }, () => draw(r));
  const t0 = Date.now();
  for (const a of list) {
    await sleep(a.gap || 0);
    let did = false;
    try { did = await play(c, a); } catch (e) { did = false; }
    log.push({ ...a, did, at: Date.now() - t0 });
  }
  await sleep(SETTLE_MS);
  let st;
  try { st = await f.evaluate(settledState); } catch (e) { st = { left: [], motion: [], belief: "the page could not be read: " + e.message, bad: [], dup: [] }; }
  const trace = await f.evaluate(() => window.__trace ? __trace.dump() : "").catch(() => "");
  await ctx.close();
  const fails = [];
  if (errors.length) fails.push({ inv: "page-error", detail: errors.slice(0, 3).join(" | ") });
  if (st.bad.length) fails.push({ inv: "menu-over", detail: st.bad.slice(0, 2).join(" | ") });
  if (st.dup.length) fails.push({ inv: "two-motions", detail: st.dup.slice(0, 3).map(d => `${d.what} (${d.anims}) at ${d.t} ms`).join(" | ") });
  if (st.left.length) fails.push({ inv: "left-classes", detail: st.left.join(", ") });
  if (st.motion.length) fails.push({ inv: "left-motion", detail: st.motion.slice(0, 4).join(", ") });
  if (st.belief) fails.push({ inv: "belief", detail: st.belief });
  if (st.navc && st.navc.length) fails.push({ inv: "nav-classes", detail: st.navc.slice(0, 3).join(" | ") });
  if (st.state && !["menu", "screen"].includes(st.state)) fails.push({ inv: "left-state", detail: `the navigation is still ${st.state} 3 s after the last action` });
  const res = { seed, steps: list.length, fails: ONLY ? fails.filter(x => x.inv === ONLY) : fails, actions: log };
  if (res.fails.length) res.trace = trace.split("\n").slice(-200).join("\n");
  return res;
}

(async () => {
  const site = buildSite(), srv = await serve(site), base = `http://127.0.0.1:${srv.address().port}/`;
  const browser = await chromium.launch();
  const REPLAY = arg("replay") ? String(arg("replay")) : null;
  if (REPLAY) {
    const rec = JSON.parse(fs.readFileSync(REPLAY, "utf8")), times = Number(arg("times", 3));
    const want = (rec.fails[0] || {}).inv;
    const told = new Set();
    const fails = async acts => {
      let n = 0;
      for (let i = 0; i < times; i++) {
        const r = await runSeed(browser, base, rec.seed, acts), hit = r.fails.filter(x => !want || x.inv === want);
        if (hit.length) n++;
        // each failure's details once, so a replay says what failed, not only how often
        for (const x of hit) { const line = `  ${x.inv}: ${x.detail || ""}`; if (!told.has(line)) { told.add(line); console.log(line); } }
      }
      return n;
    };
    let acts = rec.actions.map(({ did, at, ...a }) => a);
    console.log(`replay seed ${rec.seed}: ${await fails(acts)}/${times} fail (${want || "any"})`);
    if (arg("shrink")) {
      // drop chunks of actions while the failure still comes back at least once
      for (let size = Math.ceil(acts.length / 2); size >= 1; size = Math.floor(size / 2)) {
        for (let i = 0; i < acts.length;) {
          const tryActs = acts.slice(0, i).concat(acts.slice(i + size));
          if (tryActs.length && await fails(tryActs) > 0) acts = tryActs; else i += size;
        }
      }
      const out = REPLAY.replace(/\.json$/, "") + "-min.json";
      fs.writeFileSync(out, JSON.stringify({ ...rec, actions: acts }, null, 1));
      console.log(`shrunk to ${acts.length} actions: ${out}`);
    }
  } else {
    const seeds = []; for (let s = S0; s <= S1; s++) seeds.push(s);
    const results = [];
    let next = 0;
    await Promise.all(Array.from({ length: JOBS }, async () => {
      while (next < seeds.length) {
        const seed = seeds[next++];
        let r; try { r = await runSeed(browser, base, seed); } catch (e) { r = { seed, error: e.message, fails: [] }; }
        results.push(r);
        fs.writeFileSync(path.join(OUT, `seed-${seed}.json`), JSON.stringify(r, null, 1));
        console.log(`seed ${seed}: ${r.error ? "error " + r.error : r.fails.length ? r.fails.map(x => x.inv).join(", ") : "ok"}`);
      }
    }));
    const by = {};
    for (const r of results) for (const x of r.fails || []) (by[x.inv] = by[x.inv] || []).push(r.seed);
    const lines = [`# fuzz: seeds ${S0}-${S1}, ${STEPS} steps, App view ${VW}x${VH}`, ""];
    for (const [inv, s] of Object.entries(by)) {
      lines.push(`## ${inv}: ${s.length} seeds (${s.sort((a, b) => a - b).join(", ")})`);
      const ex = results.filter(r => (r.fails || []).some(x => x.inv === inv)).slice(0, 5);
      for (const r of ex) lines.push(`- seed ${r.seed}: ${r.fails.find(x => x.inv === inv).detail}`);
      lines.push("");
    }
    if (!Object.keys(by).length) lines.push("No invariant failed.");
    fs.writeFileSync(path.join(OUT, "REPORT.md"), lines.join("\n"));
    console.log(lines.join("\n"));
    process.exitCode = Object.keys(by).length ? 1 : 0;
  }
  await browser.close(); srv.close();
})();
