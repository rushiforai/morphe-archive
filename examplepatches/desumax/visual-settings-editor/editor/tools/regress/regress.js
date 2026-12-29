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
const h = require("./harness.js");
const { fs, path, chromium, buildSite, serve } = h;
const ONLY = (() => { const i = process.argv.indexOf("--only"); return i > 0 ? process.argv[i + 1] : ""; })();
// --shard i/n: this process runs the i-th of n parts (1-based) that take about as long, so tools/run-parallel.js can
// spread the checks over several processes. times.json holds the seconds of the long ones, as GitHub took (Dec 28); any other
// counts as SHORT. (Every n-th check: the parts took 6 to 11 minutes, and a run is as long as its longest part)
const SHORT = 6, TIMES = require("./times.json");
const [SHARD, SHARDS] = (() => { const i = process.argv.indexOf("--shard"); return (i > 0 ? process.argv[i + 1] : "1/1").split("/").map(Number); })();

// ---- the checks: checks/NN.js, in the order they were written (tools/regress/split.js moved them there) ----
const CHECKS = fs.readdirSync(path.join(__dirname, "checks")).filter(f => /^\d+\.js$/.test(f)).sort().flatMap(f => require("./checks/" + f));

(async () => {
  const dir = buildSite(), srv = await serve(dir);
  h.BASE = `http://localhost:${srv.address().port}/`;
  h.browser = await chromium.launch({ args: require("../fonts.js").PHONE_TEXT });
  let fails = 0;
  const load = Array(SHARDS).fill(0), part = new Map(), secs = c => TIMES[c.name] || SHORT;
  for (const c of [...CHECKS].sort((a, b) => secs(b) - secs(a))) { const i = load.indexOf(Math.min(...load)); load[i] += secs(c); part.set(c, i + 1); }
  const picked = CHECKS.filter(c => (!ONLY || ONLY.split(",").some(o => c.name.includes(o))) && part.get(c) === SHARD);
  // (a mistyped --only or --shard ran nothing and said "all checks passed")
  if (!picked.length) { console.log("no check matches --only / --shard"); process.exit(1); }
  for (const c of picked) {
    const t0 = Date.now();
    // a check that hangs fails by name after two minutes (or its own limit), and the run goes on (on GitHub a hang
    // cancelled the whole job)
    const ms = c.limit || 120000;
    let lim; const limit = new Promise((_, no) => { lim = setTimeout(() => no(new Error(`still running after ${ms / 1000} s (hung)`)), ms); });
    h.pageErrors = [];
    try {
      await Promise.race([c.run(), limit]);
      // a page that threw fails its check, whatever the check looked at (allowErrors: a check that breaks the page itself)
      if (h.pageErrors.length && !c.allowErrors) throw new Error("the page threw: " + [...new Set(h.pageErrors)].slice(0, 3).join("; "));
      console.log(`ok   ${c.name} (${Date.now() - t0} ms)`);
    } catch (e) { fails++; console.log(`FAIL ${c.name}: ${e.message}\n     guards: ${c.report}`); }
    finally { clearTimeout(lim); }
  }
  await h.browser.close(); srv.close(); fs.rmSync(dir, { recursive: true, force: true }); fs.rmSync(dir + ".av", { recursive: true, force: true });
  console.log(fails ? `${fails} check(s) failed` : "all checks passed");
  process.exit(fails ? 1 : 0);
})();
