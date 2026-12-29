#!/usr/bin/env node
// run-parallel: runs the editor's checks side by side, sized to the machine, instead of one after another.
//
//   node tools/run-parallel.js                       regress (in shards) + animcheck at both phone sizes
//   node tools/run-parallel.js --equiv /tmp/eq-base  ... and the equivalence capture (tools/equiv) as well
//   node tools/run-parallel.js --only regress        one suite: regress | animcheck | equiv
//   options: --cores N (default: this machine's)  --out dir (logs and reports)  --shards N (regress shards)
//            --part i/n (regress: only the i-th of n parts, each run in this machine's shards; GitHub's jobs)
//            --reruns N (failed regress checks run again alone, N at a time; default 3)
//
// How the machine is shared: regress runs on the real clock (its checks wait in real time), so it gets
// about a third of the cores as separate shards and never more than one shard per two cores; animcheck and
// the equivalence capture run on a virtual clock, so a busy machine only slows them, never changes what
// they see, and they get the rest as browser workers. Each headless Chromium takes about 0.3 to 0.5 GB:
// the plan caps workers by memory too (free memory / 0.5 GB).
"use strict";
const os = require("os"), cp = require("child_process"), path = require("path"), fs = require("fs");
const HERE = __dirname;
const { arg } = require("./lib.js");
const CORES = Number(arg("cores", os.cpus().length));
const MEM_WORKERS = Math.max(1, Math.floor(os.freemem() / (512 * 1024 * 1024)));
const OUT = path.resolve(arg("out", path.join(os.tmpdir(), "run-parallel")));
const ONLY = arg("only") ? String(arg("only")) : null, EQUIV = arg("equiv") ? path.resolve(String(arg("equiv"))) : null;
if (ONLY && !["regress", "animcheck", "equiv"].includes(ONLY)) { console.error(`--only ${ONLY}: there is regress, animcheck, equiv`); process.exit(2); }
fs.mkdirSync(OUT, { recursive: true });

const budget = Math.max(2, Math.min(CORES, MEM_WORKERS));
// (Dec 1, Max: the PC sat at 30 % CPU through a regress run: its checks mostly wait for animations in real time.
// Run alone, regress takes half the budget; a check that fails under that load is run again by itself at the
// end, so load can make a run faster but never turns a pass into a failure)
const regressShards = Number(arg("shards", 0)) || Math.max(1, Math.min(Math.floor(budget / (ONLY === "regress" ? 2 : 3)), Math.floor(CORES / 2)));
const rest = Math.max(1, budget - regressShards);
const vtSuites = (ONLY ? [ONLY] : ["animcheck", ...(EQUIV ? ["equiv"] : [])]).filter(s => s !== "regress");
const perVt = Math.max(1, Math.floor(rest / Math.max(1, vtSuites.length * 2)));

const [PART, PARTS] = String(arg("part", "1/1")).split("/").map(Number);
const runs = [];
if (!ONLY || ONLY === "regress") for (let i = 1; i <= regressShards; i++) { const shard = `${(PART - 1) * regressShards + i}/${PARTS * regressShards}`; runs.push({ name: `regress ${shard}`, args: [path.join(HERE, "regress", "regress.js"), "--shard", shard] }); }
if (vtSuites.includes("animcheck")) for (const size of ["412x896", "360x740"]) runs.push({ name: `animcheck ${size}`, args: [path.join(HERE, "animcheck", "animcheck.js"), "--size", size, "--jobs", String(perVt), "--out", path.join(OUT, "animcheck-" + size)] });
if (vtSuites.includes("equiv")) {
  if (!EQUIV) { console.error("--only equiv needs --equiv <dir>"); process.exit(2); }
  for (const size of ["412x896", "360x740"]) runs.push({ name: `equiv ${size}`, args: [path.join(HERE, "equiv", "capture.js"), "--size", size, "--jobs", String(perVt), "--out", EQUIV] });
}

// The checks are tuned on the Playwright GitHub Actions pins (Dec 1: Max's PC had 1.61.1, whose Chromium lays a page
// without a viewport tag out 980 px wide on a phone and redraws text at a glide's end, and 2 checks failed only there)
try {
  const pin = (/playwright@([\d.]+)/.exec(fs.readFileSync(path.join(HERE, "..", "..", ".github", "workflows", "editor-checks.yml"), "utf8")) || [])[1];
  const have = require("playwright/package.json").version, { robotoFound } = require("./fonts.js");
  if (pin && have !== pin) console.log(`WARNING: Playwright ${have} here, the checks are tuned on ${pin} (npm install --prefix <dir> playwright@${pin} @fontsource/roboto@5.1.0, then NODE_PATH=<dir>/node_modules)`);
  if (!robotoFound()) console.log("WARNING: @fontsource/roboto not found: the checks draw in this machine's fallback font");
} catch (e) { /* no workflow file or no playwright: the runs report that themselves */ }
console.log(`${CORES} cores, ${(os.totalmem() / 2 ** 30).toFixed(1)} GB (${(os.freemem() / 2 ** 30).toFixed(1)} GB free): ${regressShards} regress shard(s), ${perVt} browser worker(s) per virtual-clock run, ${runs.length} runs at once`);
const t0 = Date.now();
Promise.all(runs.map(r => new Promise(res => {
  const log = path.join(OUT, r.name.replace(/[^\w]+/g, "-") + ".log"), fd = fs.openSync(log, "w"), s = Date.now();
  const p = cp.spawn(process.execPath, r.args, { cwd: path.join(HERE, ".."), stdio: ["ignore", fd, fd] });
  p.on("exit", code => { fs.closeSync(fd); const tail = fs.readFileSync(log, "utf8").trim().split("\n").slice(-3).join(" | "); console.log(`${code === 0 ? "ok  " : "FAIL"} ${r.name} (${((Date.now() - s) / 1000).toFixed(0)} s): ${tail}`); res({ ...r, code, log }); });
}))).then(async rs => {
  // the regress checks that failed under load, each run again alone: only one that fails alone too fails the run.
  // (Three at a time, Dec 1: one by one, 7 reruns took 194 s of a 450 s run; three is far below the load that
  // made them fail)
  const fails = r => [...fs.readFileSync(r.log, "utf8").matchAll(/^FAIL (\S+?):/gm)].map(m => m[1]);
  const failed = rs.filter(r => r.code !== 0 && r.name.startsWith("regress")).flatMap(fails);
  const rerun = name => new Promise(res => {
    let out = ""; const p = cp.spawn(process.execPath, [path.join(HERE, "regress", "regress.js"), "--only", name], { cwd: path.join(HERE, ".."), stdio: ["ignore", "pipe", "pipe"] });
    p.stdout.on("data", d => { out += d; }); p.stderr.on("data", () => {});
    p.on("exit", code => { const okAlone = code === 0; console.log(`${okAlone ? "flaky" : "FAIL "} ${name}: ${okAlone ? "passes when run alone" : out.split("\n").find(l => l.startsWith("FAIL")) || "fails alone"}`); res(okAlone); });
  });
  const RERUNS = Number(arg("reruns", 3)), alone = new Array(failed.length); let next = 0;
  await Promise.all(Array.from({ length: Math.min(RERUNS, failed.length) }, async () => { while (next < failed.length) { const i = next++; alone[i] = await rerun(failed[i]); } }));
  if (PARTS > 1) for (const r of rs) console.log(`\n${r.name}\n${fs.readFileSync(r.log, "utf8")}`); // (GitHub keeps only what is printed)
  // a shard is let off only for its own failed checks, each passing alone (one that stopped without naming a check
  // is a failure: it was let off whenever another shard's flaky check passed alone)
  const bad = rs.filter(r => r.code !== 0 && !(r.name.startsWith("regress") && fails(r).length && fails(r).every(n => alone[failed.indexOf(n)])));
  console.log(`${rs.length} runs in ${((Date.now() - t0) / 1000).toFixed(0)} s, ${bad.length} failed${failed.length ? ` (${alone.filter(Boolean).length} of ${failed.length} regress failures passed alone)` : ""}. Logs: ${OUT}`);
  process.exit(bad.length ? 1 : 0);
});
