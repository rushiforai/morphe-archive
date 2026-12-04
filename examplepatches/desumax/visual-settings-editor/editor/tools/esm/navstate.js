#!/usr/bin/env node
// esm/navstate: Phase 8 of the ES modules plan. The App view's navigation is one state in app/nav.js, and
// the <html> classes of that state are written only there. This exits 1 when
//   - another file adds, removes or toggles one of those classes (it would draw a moment the state does not
//     know about: the classes and the state would disagree), or
//   - NAV_TABLE has a state without a row, a row without a verb for every input, or a verb it doesn't know.
//
//   node tools/esm/navstate.js
"use strict";
const fs = require("fs"), path = require("path"), vm = require("vm");
const VE = path.join(__dirname, "..", "..");
const NAV = path.join(VE, "app", "nav.js");
const src = fs.readFileSync(NAV, "utf8").replace(/\r\n/g, "\n"); // (a Windows checkout has CRLF line ends)
const bad = [];

// the table, the states and their classes, read from nav.js itself
const lit = name => {
  const m = new RegExp(`^const ${name} = ([\\s\\S]*?);\\n`, "m").exec(src);
  if (!m) { bad.push(`app/nav.js: ${name} not found`); return null; }
  return vm.runInNewContext("(" + m[1].replace(/^new Set\((.*)\)$/s, "$1") + ")");
};
const STATES = lit("NAV_STATES"), CLASSES = lit("NAV_CLASSES"), INPUTS = lit("NAV_INPUTS"), TABLE = lit("NAV_TABLE");
const VERBS = new Set(["run", "finish", "hurry", "queue", "ignore"]);
if (STATES && CLASSES && INPUTS && TABLE) {
  for (const s of Object.keys(STATES)) {
    if (!CLASSES[s]) bad.push(`app/nav.js: state ${s} has no classes (NAV_CLASSES)`);
    if (!TABLE[s]) bad.push(`app/nav.js: state ${s} has no row in NAV_TABLE`);
  }
  for (const [s, row] of Object.entries(TABLE)) {
    if (s !== "dialog" && !STATES[s]) bad.push(`app/nav.js: NAV_TABLE row ${s} is not a state`);
    if (row.length !== INPUTS.length) bad.push(`app/nav.js: NAV_TABLE row ${s} has ${row.length} verbs for ${INPUTS.length} inputs`);
    row.forEach((v, i) => { if (!VERBS.has(v)) bad.push(`app/nav.js: NAV_TABLE ${s} / ${INPUTS[i]}: no verb "${v}"`); });
  }
}

// the classes nav.js owns, and every file that could write them
const OWNED = new Set(Object.values(CLASSES || {}).flat().concat("peekreset"));
const files = [];
const walk = d => { for (const e of fs.readdirSync(d, { withFileTypes: true })) { const p = path.join(d, e.name); if (e.isDirectory()) walk(p); else if (e.name.endsWith(".js")) files.push(p); } };
walk(path.join(VE, "web", "js"));
for (const f of fs.readdirSync(path.join(VE, "app"))) if (f.endsWith(".js")) files.push(path.join(VE, "app", f));
for (const f of files) {
  if (f === NAV) continue;
  const lines = fs.readFileSync(f, "utf8").split(/\r?\n/);
  lines.forEach((l, i) => {
    for (const m of l.matchAll(/classList\.(?:add|remove|toggle)\(([^)]*)\)/g)) {
      const hit = [...m[1].matchAll(/["'`]([\w-]+)["'`]/g)].map(x => x[1]).filter(c => OWNED.has(c));
      if (hit.length) bad.push(`${path.relative(VE, f)}:${i + 1}: writes ${hit.join(", ")} (only app/nav.js writes the navigation's classes)`);
    }
  });
}

if (bad.length) { console.log(bad.join("\n")); process.exit(1); }
console.log(`navigation: ${Object.keys(STATES).length} states, ${INPUTS.length} inputs, every cell a verb; its ${OWNED.size} classes written only by app/nav.js`);
