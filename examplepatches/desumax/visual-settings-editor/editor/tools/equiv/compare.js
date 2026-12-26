#!/usr/bin/env node
// equiv/compare: lists every capture whose fingerprints differ between two capture folders (capture.js).
//
//   node tools/equiv/compare.js <before dir> <after dir>      exits 1 on any difference
//
// A capture counts as different when its screenshot (png), its markup (dom) or its running animations
// (anim) differ, or when it exists on one side only. Page errors on the after side are listed too.
"use strict";
const fs = require("fs"), path = require("path"), { smallDiff, TOL } = require("./png.js");
// --save-unstable <file>: on two captures of the SAME code, write every differing capture to <file>.
// --unstable <file>: such a list (several can be joined); differences on those captures are listed apart and
// do not fail the comparison. They are captures whose timing still depends on the machine (measured Nov 30
// on the PC: 495 of 21,476, in cards, stories, the tutorial and the web preview's screens).
const opt = n => { const i = process.argv.indexOf("--" + n); return i < 0 ? null : process.argv[i + 1]; };
const [A, B] = process.argv.slice(2).filter((x, i, all) => !x.startsWith("--") && !(all[i - 1] || "").startsWith("--"));
if (!A || !B) { console.error("usage: compare.js <before dir> <after dir> [--unstable <file>] [--save-unstable <file>]"); process.exit(2); }
const UNSTABLE = new Set(opt("unstable") ? fs.readFileSync(opt("unstable"), "utf8").split("\n").map(x => x.trim()).filter(Boolean) : []);
const load = dir => {
  const caps = {}, problems = [], machines = new Set();
  for (const f of fs.readdirSync(dir).filter(f => /^captures-.*\.json$/.test(f))) {
    const j = JSON.parse(fs.readFileSync(path.join(dir, f), "utf8"));
    // a folder can hold both phone sizes, and capture names do not carry the size
    for (const k in j.captures) caps[`${j.size} ${k}`] = j.captures[k];
    problems.push(...j.problems); machines.add(`${j.machine || "?"} / playwright ${j.playwright || "?"}`);
  }
  return { caps, problems, machines };
};
const a = load(A), b = load(B);
if (!Object.keys(a.caps).some(k => k in b.caps)) { console.error(`nothing to compare: ${Object.keys(a.caps).length} captures before, ${Object.keys(b.caps).length} after, none on both sides`); process.exit(2); }
// pixels are only comparable from the same browser build on the same kind of machine (fonts and rasterizing differ)
if ([...a.machines].join() !== [...b.machines].join()) console.log(`WARNING: captured on different machines (${[...a.machines].join(", ")} vs ${[...b.machines].join(", ")}): pixel differences may come from the machine, not the code`);
const diff = { png: [], dom: [], anim: [], onlyBefore: [], onlyAfter: [] };
// Pictures are compared within a tolerance: a screenshot that is not byte-identical still matches when its
// small picture (4x4 blocks, png.js) has no block more than TOL levels apart. Markup and animations must
// match exactly.
const smallOf = (dir, k) => { const f = path.join(dir, "small", k.replace(/[^\w.-]+/g, "_") + ".bin"); return fs.existsSync(f) ? fs.readFileSync(f) : null; };
let within = 0, worst = 0;
for (const k of Object.keys(a.caps)) {
  if (!(k in b.caps)) { diff.onlyBefore.push(k); continue; }
  for (const f of ["dom", "anim"]) if (a.caps[k][f] !== b.caps[k][f]) diff[f].push(k);
  if (a.caps[k].png !== b.caps[k].png) {
    const x = smallOf(A, k), y = smallOf(B, k), d = x && y ? smallDiff(x, y) : null;
    if (d && !d.over) { within++; worst = Math.max(worst, d.max); } else diff.png.push(d ? `${k} (${d.over} blocks over ${TOL} levels, up to ${d.max})` : `${k} (no small picture)`);
  }
}
for (const k of Object.keys(b.caps)) if (!(k in a.caps)) diff.onlyAfter.push(k);
const n = Object.keys(a.caps).length, all = new Set([...diff.png.map(x => x.split(" (")[0]), ...diff.dom, ...diff.anim, ...diff.onlyBefore, ...diff.onlyAfter]);
if (opt("save-unstable")) { fs.writeFileSync(opt("save-unstable"), [...new Set([...UNSTABLE, ...all])].sort().join("\n") + "\n"); console.log(`unstable list: ${all.size} captures written to ${opt("save-unstable")}`); }
const known = [...all].filter(k => UNSTABLE.has(k)), bad = new Set([...all].filter(k => !UNSTABLE.has(k)));
for (const kind in diff) diff[kind] = diff[kind].filter(x => !UNSTABLE.has(x.split(" (")[0]));
const newProblems = b.problems.filter(p => !a.problems.includes(p));
console.log(`${n} captures before, ${Object.keys(b.caps).length} after: ${bad.size} differ (pixels ${diff.png.length}, markup ${diff.dom.length}, animations ${diff.anim.length}, only before ${diff.onlyBefore.length}, only after ${diff.onlyAfter.length}); ${newProblems.length} new page errors; ${within} pictures not byte-identical but within tolerance (up to ${worst} levels)${UNSTABLE.size ? `; ${known.length} more on the unstable list, not counted` : ""}`);
for (const [kind, ks] of Object.entries(diff)) if (ks.length) { console.log(`\n${kind} (${ks.length}):`); for (const k of ks.slice(0, 60)) console.log("  " + k); if (ks.length > 60) console.log(`  ... ${ks.length - 60} more`); }
if (newProblems.length) { console.log(`\nnew page errors (${newProblems.length}):`); for (const p of newProblems.slice(0, 40)) console.log("  " + p); }
process.exit(bad.size || newProblems.length ? 1 : 0);
