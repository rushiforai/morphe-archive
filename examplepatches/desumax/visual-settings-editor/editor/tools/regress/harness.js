"use strict";
// What the regression checks share: the served site (web/ plus the App view build), a page opened on it,
// and ok() / sleep(). h.BASE and h.browser are set by regress.js once the site is served and the browser
// is up; the checks read them through h.
const { python } = require("../python.js");
const { chromium } = require("playwright");
const { routeFonts } = require("../fonts.js");
const { buildSite, serve: serveAny } = require("../lib.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process");

const VE = path.resolve(__dirname, "..", "..");

// ---- the site: web/ plus the App view build, as the preview is published (tools/lib.js) ----------------
// Chromium refuses these ports (net::ERR_UNSAFE_PORT), and Windows can hand one out (2049, Dec 29): then the next one is taken
const REFUSED = new Set([1719, 1720, 1723, 2049, 3659, 4045, 4190, 5060, 5061, 6000, 6566, 6665, 6666, 6667, 6668, 6669, 6679, 6697, 10080]);
async function serve(dir) { const srv = await serveAny(dir); if (!REFUSED.has(srv.address().port)) return srv; try { return await serve(dir); } finally { srv.close(); } }
const sleep = ms => new Promise(r => setTimeout(r, ms));
// open(page, opts): a fresh context and page with the tutorial marked as seen. Options: viewport, touch (touch + mobile),
// light (YouTube light; colorScheme overrides it, null/false leaves the context default), dpr; init / initArg: a function
// (and its argument) added as an init script after the tutorial key, so it runs before the page's own scripts (see
// fakeApp for the stand-in for the app's MorpheApp bridge).
async function open(page = "index.html", opts = {}) {
  // YouTube dark unless a check asks for light (Dec 1: the editor follows YouTube light or dark; "Device" follows the colour scheme)
  const colorScheme = "colorScheme" in opts ? opts.colorScheme : opts.light ? "light" : "dark";
  const ctx = await h.browser.newContext({ viewport: opts.viewport || { width: 412, height: 896 }, hasTouch: !!opts.touch, isMobile: !!opts.touch, ...(colorScheme ? { colorScheme } : {}), deviceScaleFactor: opts.dpr || 1 });
  const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => { errors.push(e.message); h.pageErrors?.push(e.message); });
  await routeFonts(p);
  await p.addInitScript(() => { try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ } });
  if (!opts.latest) await p.addInitScript(() => { window.MORPHE_EVERY_ROW = true; }); // (latest: only the newest Morphe's rows, as the page has them)
  await p.addInitScript(RT);
  // state: the page's own saved state, there before its scripts (planted and reloaded, a slow machine's page saved over it)
  if (opts.state) await p.addInitScript(s => { for (const k of ["", "-app"]) localStorage.setItem("morphe-visual-editor-v1" + k, s); }, JSON.stringify(opts.state));
  if (opts.init) await p.addInitScript(opts.init, opts.initArg);
  await p.goto(h.BASE + page); await sleep(page === "appview.html" ? 2500 : 1500);
  // (the unseen copy of rehearse.js holds the same cards and tabs as the page: a check counting them, or timing the page
  // at rest, saw both. A touch takes it away in use; opts.rehearse leaves it on)
  if (!opts.rehearse) for (const x of p.frames()) await x.evaluate(() => { if (typeof rehearseNext === "function") { rehearseNext = () => false; rehearseStop(); } }).catch(() => {});
  const f = page === "appview.html" ? p.frames().find(x => /app\/index/.test(x.url())) : p.mainFrame();
  return { ctx, p, f, errors };
}
// What the checks' page-side code re-typed in many places, injected into every opened page as window.__rt:
// wait(ms); swait(ms) = wait(ms * scStretch); show(k) = leave the picker, go to the setting, 300 ms, select its list
// row (the preview starts); play(k, ms) = show(k) then swait(ms).
function RT() {
  const wait = ms => new Promise(r => setTimeout(r, ms)), swait = ms => new Promise(r => setTimeout(r, ms * scStretch));
  const show = async k => { setPicker(false); goToSetting(k); await wait(300); select(k, "list"); };
  window.__rt = { wait, swait, show, play: async (k, ms) => { await show(k); await swait(ms); } };
}
// The app's MorpheApp bridge as a check stands it in: open("app/index.html", { ...fakeApp({ values, meta, version }) }).
function fakeApp(spec) {
  return { init: ({ values, meta, version }) => {
    let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values, version, meta }); } });
  }, initArg: { values: spec.values, meta: spec.meta, version: spec.version || "" } };
}
const ok = (cond, msg) => { if (!cond) throw new Error(msg); };

const h = { BASE: "", browser: null, routeFonts, fs, path, os, cp, http, VE, python, chromium, buildSite, serve, sleep, open, fakeApp, ok };
module.exports = h;
