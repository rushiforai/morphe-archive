#!/usr/bin/env node
// cold: what the FIRST opening of something costs after a fresh start, beside its later ones (Dec 24).
//   node tools/cold/cold.js [scenario,...] [--rest 3500]
// Every scenario runs in a new browser that draws through Skia on a software Vulkan device, and counts the drawing
// programs (pipelines) built during each step: on a phone each costs some milliseconds in the middle of the motion. A
// check that opens a thing twice in one page never sees this. --rest: how long the menu rests before the first tap
// (the rehearsal of web/js/rehearse.js runs then). Frame times here are the software device's, not a phone's.
"use strict";
const { chromium } = require("playwright"), { serve, buildSite } = require("../lib.js"), { routeFonts } = require("../fonts.js");
const card = g => `#pickGrid [data-group=g_${g}]`, tab = t => `#tabs [data-tab=${t}]`, sw = k => `#list [data-sw=morphe_${k}]`;
const S = {
  niconico: [card("watch"), tab("danmaku"), sw("niconico_comments"), sw("niconico_comments"), sw("niconico_comments")],
  sponsorblock: [card("playback"), tab("sponsorblock"), sw("sb_enabled"), sw("sb_enabled"), sw("sb_enabled")],
  feed: [card("feed"), "#btnBack", card("feed"), "#list .lt7[data-sw]", "#list .lt7[data-sw]", tab("shorts")],
  player: [card("player"), tab("seekbar"), tab("fullscreen"), "#list .bandbtn", "#list .bandbtn", tab("seekbar"), tab("fullscreen")],
  popup: [card("playback"), "#list .selbtn", "key Escape", "#list .selbtn", "key Escape"],
  pills: [card("player"), tab("miniplayer"), "#list .opt[aria-pressed=false]", "#list .opt[aria-pressed=false]"],
  search: ["#btnSearch", "key t", "key Escape", "#btnSearch"],
  menu: ["#pickGrid .seg3[data-seg=ui] button[aria-checked=false]", "#pickGrid .seg3[data-seg=ui] button:nth-of-type(3)", "#pickGrid .seg3[data-seg=design] button[aria-checked=false]"],
};
const args = process.argv.slice(2), at = args.indexOf("--rest"), rest = at < 0 ? 3500 : +args.splice(at, 2)[1], only = args[0] && args[0].split(",");
const PROGRAM = /PipelineStateBuilder::finalize|GrGLProgramBuilder::finalize/;
(async () => {
  const srv = await serve(buildSite()), url = `http://localhost:${srv.address().port}/app/index.html`;
  for (const name of Object.keys(S).filter(n => !only || only.includes(n))) {
    const b = await chromium.launch({ executablePath: process.env.CHROMIUM || chromium.executablePath(),
      ignoreDefaultArgs: ["--disable-gpu", "--use-angle=swiftshader-webgl", "--enable-unsafe-swiftshader", "--headless"],
      args: ["--headless=new", "--ignore-gpu-blocklist", "--enable-gpu-rasterization", "--use-gl=angle", "--use-angle=vulkan", "--enable-features=Vulkan", "--use-vulkan=swiftshader", "--disable-gpu-shader-disk-cache"] });
    const ctx = await b.newContext({ viewport: { width: 360, height: 744 }, deviceScaleFactor: 1.5, hasTouch: true, isMobile: true, colorScheme: "dark" }), p = await ctx.newPage(); await routeFonts(p);
    await p.addInitScript(() => { for (const x of ["torial", "t-tabs", "t-clean", "t-grouped"]) localStorage.setItem("morphe-visual-editor-v1-tu" + x, "1"); });
    const browser = await b.newBrowserCDPSession(), cdp = await ctx.newCDPSession(p), touch = (type, touchPoints) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints });
    let events = []; browser.on("Tracing.dataCollected", d => events.push(...d.value));
    await p.goto(url); await p.waitForFunction(() => typeof MEMBERS !== "undefined" && typeof setGlassForce === "function");
    await p.evaluate(() => { setGlassForce(2); setTheme("glass"); setDesign("clean"); setGrouped(true); applyTheme(); renderAll(); setPicker(true); });
    await p.waitForTimeout(rest);
    const seen = {}; let all = 0;
    for (const step of S[name]) {
      const key = step.startsWith("key ") && step.slice(4);
      const xy = key || await p.evaluate(sel => {
        const es = [...document.querySelectorAll(sel)].filter(e => e.getBoundingClientRect().width && !e.closest(".dis, .off, .trial7")), mid = e => { const r = e.getBoundingClientRect(); return [r.left + r.width * (e.matches(".lt7") ? .3 : .5), r.top + r.height / 2]; };
        const e = es.find(e => e.contains(document.elementFromPoint(...mid(e)))) || es[0]; if (!e) return null;
        if (!e.contains(document.elementFromPoint(...mid(e)))) e.scrollIntoView({ block: "center" }); return mid(e);
      }, step);
      if (!xy) { console.log(name, step, "not found"); continue; }
      await p.waitForTimeout(350); events = [];
      await browser.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["disabled-by-default-skia.shaders", "disabled-by-default-skia.gpu"] } });
      if (key) await p.keyboard.press(key); else { await touch("touchStart", [{ x: xy[0], y: xy[1] }]); await p.waitForTimeout(55); await touch("touchEnd", []); }
      await p.waitForTimeout(1400);
      const done = new Promise(r => browser.once("Tracing.tracingComplete", r)); await browser.send("Tracing.end"); await done;
      const built = events.filter(e => PROGRAM.test(e.name)), n = seen[step] = (seen[step] || 0) + 1; all += built.length;
      console.log(`${name.padEnd(13)}${step.padEnd(62)} opening ${n}: ${String(built.length).padStart(3)} programs, ${(built.reduce((a, e) => a + (e.dur || 0), 0) / 1000).toFixed(0)} ms`);
      await p.waitForTimeout(700);
    }
    console.log(`${name.padEnd(13)}in all ${all}`);
    await b.close();
  }
  process.exit(0);
})().catch(e => { console.error(e); process.exit(1); });
