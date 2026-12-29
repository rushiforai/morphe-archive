// Regression checks, part 10 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
"use strict";
const { sleep, open, fakeApp, ok } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } }, APP = { viewport: { width: 395, height: 860 }, touch: true };
const R = (n, t) => `Dec 12 (Codex bug hunt #${n}): ${t}`;
// one check: a page opened, run(p) and no page error
const on = (name, n, report, page, opts, run) => ({ name: "dec12-" + name, report: R(n, report), async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const touches = async (p, ctx) => { const c = await ctx.newCDPSession(p); return (type, ...pts) => c.send("Input.dispatchTouchEvent", { type: "touch" + type, touchPoints: pts.map(([x, y], id) => ({ x, y, id: id + 1 })) }); };
const SLOW_CAT = ms => () => { const f = window.fetch; window.fetch = (u, o) => /catalogue/.test(String(u)) ? new Promise((yes, no) => setTimeout(() => window.__catFail ? no(new Error("no catalogue")) : yes(f(u, o)), window.__catWait)) : f(u, o); };

module.exports = [
  on("quoted-keywords-stay-two-entries", 1, "with Match whole words on, two keywords became one entry when one was edited.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); quickSection("feed"); setPref("morphe_hide_keyword_content_home", true); setPref(KW_LIST, "cats\nai"); commit(); await __rt.wait(400);
      document.querySelector(`[data-sw="${WHOLE_WORDS}"]`).click(); await __rt.wait(400);
      const box = isListBox(KW_LIST), items = listItems(KW_LIST).length;
      textDialog(KW_LIST); const t = $("dText"); t.value = '"dogs"\n"ai"'; t.dispatchEvent(new Event("input", { bubbles: true })); $("dtOk").click(); await __rt.wait(300);
      return { box, items, after: state[KW_LIST] }; });
    ok(r.box && r.items === 2, `quoted keywords are a list of two: ${JSON.stringify(r)}`);
    ok(r.after === '"dogs"\n"ai"', `the text field keeps its lines: ${JSON.stringify(r.after)}`);
  }),
  on("menu-filter-choices-survive-a-reload", 2, "hiding a second menu entry after a reload dropped the first one.", "index.html", WEB, async p => {
    const pick = n => p.evaluate(async n => { setPicker(false); menuFilterDialog(); await __rt.wait(200); document.querySelector(`[data-mf=${n}]`).click(); $("mfOk").click(); await __rt.wait(300); return String(state[MF_LIST]); }, n);
    await pick("Privacy"); await p.reload(); await sleep(1500);
    const v = await pick("Downloads"); ok(/Privacy/.test(v) && /Downloads/.test(v), `both choices are saved: ${v}`);
  }),
  on("a-pasted-backup-uses-the-builds-own-names", 3, "a backup pasted in an older build reset settings that build has under another name.", "index.html", WEB, async p => {
    const r = await p.evaluate(() => { const k = "morphe_hide_general_ads", v = !defaults[k];
      ext.morpheKey = x => x === k ? "old_name" : x; ext.editorKey = x => x === "old_name" ? k : x;
      importText(`{"old_name":${v}}`); return { got: state[k], v, out: exportText() }; });
    ok(r.got === r.v, "the value under the build's name is taken"); ok(/"old_name"/.test(r.out), `the text has the build's name: ${r.out}`);
  }),
  on("caption-size-is-reset-and-backed-up", 4, "Caption size was left out of Reset Everything and of text backups.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); quickSection("captions"); captionDialog(); await __rt.wait(300);
      const s = document.querySelector("[data-caprange=size]"); s.value = 135; s.dispatchEvent(new Event("input", { bubbles: true })); $("capOk").click(); await __rt.wait(400);
      const o = { v: state.morphe_caption_scale, off: $("btnReset").disabled, text: exportText() }; importText('"morphe_caption_scale":110'); o.after = state.morphe_caption_scale; return o; });
    ok(!r.off && /morphe_caption_scale/.test(r.text), `Reset and the backup know it: ${JSON.stringify(r)}`); ok(Number(r.after) === 110, `an import restores it: ${r.after}`);
  }),
  on("a-reset-is-sent-as-one-batch", 5, "a reset sent each value as a tap of its own, so a setting whose parent went first could be refused.", "app/index.html",
    { ...APP, ...fakeApp({ values: { morphe_hide_general_ads: true }, meta: { morphe_hide_general_ads: { type: "boolean", default: true } } }) }, async p => {
    const r = await p.evaluate(async () => { const a = "morphe_hide_general_ads", sent = []; for (const m of ["set", "setConfirmed", "setBulk"]) MorpheApp[m] = k => sent.push(m + " " + k);
      setPref(a, false); commit(); await __rt.wait(300); setPrefs({ [a]: true }); commit(); await __rt.wait(300); return sent; });
    ok(r.length === 2 && !/Bulk/.test(r[0]) && r[1] === "setBulk morphe_hide_general_ads", `a tap goes through set, a batch through setBulk: ${r}`);
  }),
  on("an-imported-quoted-false-is-off", 7, "a pasted \"false\" showed its switch as on.", "index.html", WEB, async p => {
    const r = await p.evaluate(() => { const k = "morphe_hide_general_ads"; importText(`{"${k}":"false"}`); const a = state[k]; importText(`{"${k}":"banana"}`); return [a, state[k]]; });
    ok(r[0] === false && r[1] === false, `off, and a value that is no switch changes nothing: ${JSON.stringify(r)}`);
  }),
  on("a-playback-speed-under-the-minimum-is-refused", 8, "0.01 was taken although the message says 0.05.", "index.html", WEB, async p => {
    const r = await p.evaluate(() => { const k = "morphe_custom_playback_speeds", b = state[k]; return [listAdd(k, "0.01"), listAdd(k, "0.00000001"), state[k] === b]; });
    ok(/between/.test(r[0]) && /between/.test(r[1]) && r[2], JSON.stringify(r));
  }),
  ...[["index.html", WEB], ["app/index.html", APP]].map(([page, o]) => on("a-search-result-in-a-folded-section-unfolds-it-" + page.split(/\W/)[0], "9 and #23", "a result in a folded section was selected at 0 px; reopened options kept labels on two lines.", page, o, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_fullscreen_video_scale", w = __rt.wait; setPicker(false); quickSection("fullscreen"); await w(800);
      const row = () => document.querySelector(`#list [data-row="${k}"]`), hs = () => [...row().querySelectorAll(".opt")].map(e => e.offsetHeight).join(), h0 = hs();
      const band = [...document.querySelectorAll("#list .band")].find(h => bandBody(h).some(e => e.contains(row()))); band.click(); await w(600); const shut = row().offsetHeight;
      renderList(); await w(200); openResult(k); await w(1400); const b = row().getBoundingClientRect(); return { shut, h: b.height, on: b.top > -5 && b.top < innerHeight, h0, h1: hs() }; });
    ok(r.shut === 0 && r.h > 20 && r.on, `the card shows: ${JSON.stringify(r)}`); ok(r.h0 === r.h1, `its options fit as before: ${JSON.stringify(r)}`);
  })),
  on("a-dismissed-comparison-stops-drawing", 10, "a dismissed comparison kept rebuilding its strip 60 times a second.", "index.html", WEB, async p => {
    const n = await p.evaluate(async () => { await __rt.play("morphe_enhanced_ambient_mode_battery_saving", 1500); stopScenario(); await __rt.wait(900);
      let n = 0; const o = new MutationObserver(r => n += r.length); o.observe($("canvas"), { childList: true, subtree: true, attributes: true }); await __rt.wait(1000); return n; });
    ok(n === 0, `${n} changes in a second after it was dismissed`);
  }),
  on("all-search-results-can-be-reached", "18 and #19", "188 results, 120 shown and no way to the rest; \"s\" and \"-\" matched every setting.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setSearch(true); await __rt.wait(500); const q = t => { $("q").value = t; $("q").dispatchEvent(new Event("input", { bubbles: true })); return [parseInt(document.querySelector("#list .sechead")?.textContent) || 0, document.querySelectorAll("#list .sres").length]; };
      const s = q("s"), dash = q("-"), e = q("e"); document.querySelector("[data-resall]")?.click(); return { s, dash, e, all: document.querySelectorAll("#list .sres").length, n: Object.keys(PREF).length }; });
    ok(r.e[0] > 120 && r.all === r.e[0], `every result shows on request: ${JSON.stringify(r)}`); ok(r.dash[0] === 0 && r.s[0] < r.n * .95, `"-" finds nothing, "s" not everything: ${JSON.stringify(r)}`);
  }),
  on("enter-opens-the-focused-result", 20, "Enter on a focused search result did nothing.", "index.html", WEB, async p => {
    await p.evaluate(async () => { setSearch(true); await __rt.wait(500); $("q").value = "doodles"; $("q").dispatchEvent(new Event("input", { bubbles: true })); document.querySelector("#list [data-res]").focus(); });
    const k = await p.evaluate(() => document.activeElement.dataset.res); await p.keyboard.press("Enter"); await sleep(900);
    const r = await p.evaluate(() => [searching, selected]); ok(k && !r[0] && r[1] === k, JSON.stringify([k, r]));
  }),
  on("a-fold-starts-and-turns-round-where-it-is", "21 and #22", "a fold in the scaled tablet preview jumped from 352 to 211 px; a second tap half way snapped it shut.", "index.html", { viewport: { width: 1440, height: 700 } }, async p => {
    const r = await p.evaluate(async () => { const w = __rt.wait, f = () => new Promise(r => requestAnimationFrame(r)); document.querySelector("[data-dev=tablet]").click(); await w(600); setPicker(false); quickSection("player"); await w(900);
      const list = $("list"), bands = [...list.querySelectorAll(".band")].filter(b => b.offsetHeight), h = bands.find((b, i) => i < bands.length - 1 && bandBody(b).reduce((s, e) => s + e.offsetHeight, 0) > 150), next = bands[bands.indexOf(h) + 1];
      const z = h.getBoundingClientRect().width / h.offsetWidth, gap = () => Math.round(next.getBoundingClientRect().top - h.getBoundingClientRect().bottom);
      const full = gap(); h.click(); const an = document.getAnimations().filter(a => a.effect.target && (a.effect.target === h || list.contains(a.effect.target))); an.forEach(a => { a.pause(); a.currentTime = 0; }); const start = gap();
      an.forEach(a => a.play()); await w(110); const mid = gap(); h.click(); await f(); const turn = gap(); await w(700); return { z, full, start, mid, turn, end: gap(), shut: h.classList.contains("bandshut") }; });
    ok(Math.abs(r.z - 1) > .03, `the preview is scaled: ${r.z}`); ok(Math.abs(r.start - r.full) <= 3, `the fold starts at its height: ${JSON.stringify(r)}`);
    ok(r.mid < r.full && Math.abs(r.turn - r.mid) < r.full * .3, `a second tap turns round where it is: ${JSON.stringify(r)}`); ok(!r.shut && Math.abs(r.end - r.full) <= 2, `and opens again: ${JSON.stringify(r)}`);
  }),
  on("a-caption-reset-ends-at-the-defaults", 24, "after a reset Width mode was 1, not its default, and Reset still offered itself.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); captionDialog(); await __rt.wait(250); const s = document.querySelector("[data-caprange=size]"); s.value = 135; s.dispatchEvent(new Event("input", { bubbles: true }));
      $("capReset").click(); await __rt.wait(100); document.querySelector("[data-capreset=profile]").click(); await __rt.wait(300); return [capRaw(capMode()), capDef(capMode()), $("capReset").disabled]; });
    ok(String(r[0]) === String(r[1]) && r[2], JSON.stringify(r));
  }),
  on("the-app-view-keeps-its-own-settings", 28, "opening the App view erased the settings changed on the web page.", "index.html", WEB, async p => {
    const k = "morphe_hide_general_ads"; const v = await p.evaluate(k => { setPref(k, !defaults[k]); commit(); return state[k]; }, k); const web = p.url();
    await p.goto(web.replace("index.html", "app/index.html")); await sleep(1500); await p.evaluate(() => { setPref("morphe_hide_youtube_doodles", !state.morphe_hide_youtube_doodles); commit(); }); await sleep(300);
    await p.goto(web); await sleep(1500); ok(await p.evaluate(k => state[k], k) === v, "the web page's change is still there");
  }),
  on("a-comparison-rests-behind-the-menu", 31, "a comparison went on drawing behind the menu.", "app/index.html", APP, async p => {
    const r = await p.evaluate(async () => { const w = __rt.wait, k = "morphe_feed_thumbnail_scrub"; await __rt.show(k); await w(1500); const was = $("canvas").classList.contains("show"); setPicker(true); await w(2600);
      let n = 0; const o = new MutationObserver(r => n += r.length); o.observe($("canvas"), { childList: true, subtree: true, attributes: true }); await w(4000); o.disconnect();
      setPicker(false); await w(1500); return { was, n, sel: selected === k, back: $("canvas").classList.contains("show") }; });
    ok(r.was && r.n === 0, `${r.n} changes behind the menu ${JSON.stringify(r)}`); ok(!r.sel || r.back, `it plays again when its screen comes back: ${JSON.stringify(r)}`);
  }),
  on("a-tap-in-a-long-tab-picks-that-tab", "32 and #33", "a touch 4 px inside a long tab opened its short neighbour; two touches left the first switch's glass held.", "app/index.html", APP, async (p, ctx) => {
    const t = await touches(p, ctx);
    const pt = await p.evaluate(async () => { const w = __rt.wait; setPicker(false); uiPick("glass"); setGlassForce(1); quickSection("fullscreen"); await w(900); document.querySelector(".tabs7").scrollLeft = 0; await w(450); const r = document.querySelector(".tab7[data-tab=seekbar]").getBoundingClientRect(); return [r.x + 4, r.y + 16]; });
    await t("Start", pt); await t("End"); await sleep(1200); const s = await p.evaluate(() => section); ok(s === "seekbar", `opened ${s}`);
    const sw = await p.evaluate(() => [...document.querySelectorAll("#list .lt7[data-sw]:not([disabled])")].map(b => { const r = b.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2, b]; }).filter(([x, y, b]) => b.contains(document.elementFromPoint(x, y))).slice(0, 2).map(a => a.slice(0, 2)));
    ok(sw.length === 2, "two switches on screen"); await t("Start", sw[0]); await sleep(240); await t("Start", sw[0], sw[1]); await sleep(300); await t("Cancel"); await sleep(1800);
    const held = await p.evaluate(() => [...liquidSessions].filter(x => x.held).length); ok(!held, `${held} still held after both fingers left`);
  }),
  on("the-glass-cache-stays-within-its-limit", 34, "42 rims left 66 entries in a cache of 48.", "index.html", WEB, async p => {
    const n = await p.evaluate(() => { Array.from({ length: 6 }, () => glassGL()).forEach(G => G.release()); return glassFree.length; }); ok(n >= 1 && n <= 2, `${n} canvases kept after six at once`); // (until Dec 27: bend maps; now the shader's canvases, each a WebGL context)
  }),
  on("a-pressed-glass-draws-only-what-changes", "Dec 28", "Morphe's glass painted its words again in most frames of a press and drew a glass held still over and over.", "app/index.html", APP, async (p, ctx) => {
    const t = await touches(p, ctx);
    const at = await p.evaluate(async () => { const w = __rt.wait; setPicker(false); uiPick("glass"); setGlassForce(2); quickSection("player"); await w(1200);
      const b = [...document.querySelectorAll("#list .lt7[data-sw]:not([disabled])")].find(b => { const r = b.getBoundingClientRect(); return !b.closest(".dis, .off") && b.contains(document.elementFromPoint(r.x + r.width / 2, r.y + r.height / 2)); }), r = b.getBoundingClientRect();
      const n = window.__n = { draws: 0, words: 0, sizes: new Set() }, real = glassGL;
      window.glassGL = () => { const G = real(); if (G && !G.seen) { G.seen = true; const gl = G.cv.getContext("webgl2"), d = gl.drawArrays, x = gl.texImage2D; gl.drawArrays = (...a) => { n.draws++; n.sizes.add(G.cv.width + "x" + G.cv.height); d.apply(gl, a); }; gl.texImage2D = (...a) => { n.words++; x.apply(gl, a); }; } return G; };
      return [r.x + r.width * (b.dataset.at === "r" ? .75 : .25), r.y + r.height / 2]; });
    await t("Start", at); await sleep(900);
    const press = await p.evaluate(() => ({ draws: __n.draws, words: __n.words, sizes: [...__n.sizes] })); await sleep(400);
    const held = await p.evaluate(() => ({ draws: __n.draws, on: liquidSessions.size })); await t("End"); await sleep(1200);
    ok(held.on === 1 && press.draws > 3, `setup: a held glass ${JSON.stringify([press, held])}`); ok(held.draws === press.draws, `${held.draws - press.draws} drawings of a glass held still`);
    ok(press.words <= 2, `the words painted ${press.words} times while the glass swelled`); ok(press.sizes.length === 1, `the canvas changed its size during the press: ${press.sizes}`);
    // (and keeps its drawing area for the next press: made anew for each, it cost milliseconds of the first and last frame)
    const kept = await p.evaluate(() => glassFree.map(G => G.cv.width + "x" + G.cv.height)); ok(kept.includes(press.sizes[0]), `the drawing area of a press (${press.sizes[0]}) was thrown away: ${kept}`);
    await p.evaluate(() => { __n.sizes.clear(); }); const tab = await p.evaluate(() => { const r = document.querySelector('.tab7[aria-selected="true"]').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
    await t("Start", tab); await sleep(500); await t("End"); await sleep(1200); await t("Start", at); await sleep(500); await t("End"); await sleep(1000);
    const sizes = await p.evaluate(() => [...__n.sizes]); ok(sizes.length === 2 && sizes[1] === press.sizes[0], `a tab's press, then the toggle's again, each in the size it needs: ${sizes}, not ${press.sizes[0]}`);
  }),
  on("a-late-arrival-does-not-play-over-another-tab", 35, "tapping Seekbar just after a setting's screen drew played that setting over it.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const w = __rt.wait; setPicker(false); quickSection("player"); await w(700); goToSetting("morphe_feed_thumbnail_scrub");
      for (let i = 0; i < 300 && section !== "feed"; i++) await w(5); await w(30); switchSection("seekbar"); await w(1500); return [section, selected, $("canvas").classList.contains("show")]; });
    ok(r[0] === "seekbar" && !r[2], JSON.stringify(r));
  }),
  on("a-dismissed-slider-demo-stays-closed", 36, "a slider's update still waiting for its frame reopened the demo.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_quick_actions_top_margin"; setPicker(false); quickSection("fullscreen"); await __rt.wait(600); select(k, "list"); liveScenario(k, 3); stopScenario(); await __rt.wait(400); return $("canvas").classList.contains("show"); });
    ok(!r, "the demo came back");
  }),
  on("a-second-finger-ends-the-edge-swipe", 37, "an edge swipe interrupted by a second finger left the menu half way.", "app/index.html", APP, async (p, ctx) => {
    const t = await touches(p, ctx); const s0 = await p.evaluate(() => nav.state);
    await t("Start", [9, 500]); await sleep(80); await t("Move", [94, 500]); await sleep(80); await t("Move", [152, 510]); await sleep(100); const mid = await p.evaluate(() => nav.state);
    await t("Start", [152, 510], [260, 390]); await sleep(60); await t("End"); await sleep(1000);
    const s1 = await p.evaluate(() => nav.state); ok(mid !== s0, `the swipe began: ${mid}`); ok(s1 === s0, `back at ${s0}: ${s1}`);
  }),
  { name: "dec12-a-late-entry-does-not-stop-back", report: R(38, "Back before the app had shown the editor left it exiting for good."), async run() {
    const fa = fakeApp({ values: { morphe_hide_general_ads: true }, meta: { morphe_hide_general_ads: { type: "boolean" } } });
    // (Back at ready, before the page's own 600 ms entry; the app's entry arrives in the same turn)
    const { p, ctx, errors } = await open("app/index.html", { ...APP, init: `(() => { window.__closes = 0; (${fa.init})(${JSON.stringify(fa.initArg)}); const d = Object.getOwnPropertyDescriptor(window, "MorpheApp");
      Object.defineProperty(window, "MorpheApp", { configurable: true, get: d.get, set: o => { d.set(o); o.close = () => { __closes++; }; o.ready = () => { morpheBack(); window.__at = nav.state; morpheEnter(); }; } }); })()` });
    await sleep(1500); const r = await p.evaluate(() => [__closes, __at, nav.state]); await ctx.close();
    ok(r[1] === "exiting" && r[0] === 1, `closed once: ${JSON.stringify(r)}`); ok(!errors.length, errors.join("; "));
  } },
  { name: "dec12-ready-waits-for-the-settings", report: R(39, "the app was told the editor is ready before its settings had loaded, also when they never did."), async run() {
    for (const fail of [false, true]) {
      const fa = fakeApp({ values: { morphe_hide_general_ads: true }, meta: { morphe_hide_general_ads: { type: "boolean" } } });
      const { p, ctx } = await open("app/index.html", { ...APP, init: `(() => { window.__catWait = 2500; window.__catFail = ${fail}; window.__calls = []; (${fa.init})(${JSON.stringify(fa.initArg)}); (${SLOW_CAT()})();
        const d = Object.getOwnPropertyDescriptor(window, "MorpheApp"); Object.defineProperty(window, "MorpheApp", { configurable: true, get: d.get, set: o => { d.set(o); o.ready = () => __calls.push("ready " + Object.keys(window.PREF || {}).length); o.fallback = () => __calls.push("fallback"); } }); })()` });
      const early = await p.evaluate(() => __calls.slice()); await sleep(2500); const late = await p.evaluate(() => __calls.slice());
      ok(!early.length, `nothing before the settings are there: ${early}`);
      ok(fail ? late.includes("fallback") : late.some(c => /^ready [1-9]/.test(c)), `${fail ? "Morphe's list instead" : "ready with its settings"}: ${late}`);
      await ctx.close();
    }
  } },
  on("the-series-tracker-saves-on-the-web", 40, "Mark episodes watched did not save on the web page.", "index.html", WEB, async p => {
    const set = () => p.evaluate(() => SERIES_KEYS.map(k => state[k]).join());
    const before = await set(); await p.evaluate(async () => { setPicker(false); quickSection("comments"); seriesCompletionDialog(); $("scPct").value = "75"; $("scOk").click(); await __rt.wait(400); });
    const a = await set(); await p.reload(); await sleep(1500); const b = await set(); ok(a !== before && /75/.test(a) && a === b, `saved and kept: ${before} / ${a} / ${b}`);
  }),
  on("the-app-view-exports-with-the-browser", 41, "Export in the App view asked for a newer patch.", "app/index.html", APP, async p => {
    const r = await p.evaluate(async () => { setPref("morphe_hide_general_ads", !defaults.morphe_hide_general_ads); commit(); importExportDialog(); let n = 0; const c = HTMLAnchorElement.prototype.click; HTMLAnchorElement.prototype.click = function () { if (this.download) n++; else c.call(this); }; $("iexOut").click(); await __rt.wait(500); return [n, $("snack").textContent]; });
    ok(!/patch/i.test(r[1]), JSON.stringify(r));
  }),
  on("a-tablet-preview-lists-a-tablets-settings", 42, "switching the preview to Tablet kept the phone's list.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const have = () => ["morphe_fullscreen_playlist_panel", "morphe_video_action_bar_layout"].map(k => Object.values(MEMBERS).some(m => [...m.live, ...m.misc].includes(k))); const a = have(); document.querySelector("[data-dev=tablet]").click(); await __rt.wait(600); return [a, have()]; });
    ok(JSON.stringify(r[0]) !== JSON.stringify(r[1]) && r[1][0] && !r[1][1], JSON.stringify(r));
  }),
  on("a-pick-list-keeps-its-place-and-its-cancel", "43 to #45", "Cancel within 140 ms still saved the language; the list jumped to its top; Shift+Tab left the dialog.", "index.html", WEB, async p => {
    const k = "morphe_post_translate_language";
    const a = await p.evaluate(async k => { setPref(k, entriesFor(k)[60].value); choiceDialog(k); const a = document.querySelector(".chlist").scrollTop; await __rt.wait(450); return [a, document.querySelector(".chlist").scrollTop]; }, k);
    ok(a[0] > 500 && Math.abs(a[0] - a[1]) < 5, `the picked language stays in view: ${a}`);
    for (const key of ["Shift+Tab", "Tab", "Tab", "Shift+Tab"]) { await p.keyboard.press(key); ok(await p.evaluate(() => !!document.activeElement.closest("#dlg")), `${key} left the dialog`); }
    const r = await p.evaluate(async k => { const b = state[k]; document.querySelectorAll("#dlg .chopt")[2].click(); closeDialog(); await __rt.wait(500); return state[k] === b; }, k); ok(r, "a cancelled pick was saved");
  }),
  on("escape-closes-one-layer", 46, "Escape in a search opened from the menu closed the menu too.", "index.html", WEB, async p => {
    await p.evaluate(async () => { setPicker(true); await __rt.wait(500); setSearch(true); await __rt.wait(300); }); await p.keyboard.press("Escape"); await sleep(500);
    const r = await p.evaluate(() => [pickerOpen, searching]); ok(r[0] && !r[1], JSON.stringify(r));
  }),
  on("a-long-replay-ends-and-counts-what-it-rewinds", "54 and #55", "a slow part of 60 s at 0.05x never ended; a 60 s rewind moved 34 s.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const box = document.createElement("div"); document.body.appendChild(box); replay7(box, { rewind: 60 }); const t = box.textContent; box.remove(); return t; });
    const m = /(\d+):(\d\d) \/ (\d+):(\d\d)/.exec(r); ok(m && +m[1] * 60 + +m[2] >= 60, `a 60 s rewind starts past 1:00: ${r}`);
  }),
];
