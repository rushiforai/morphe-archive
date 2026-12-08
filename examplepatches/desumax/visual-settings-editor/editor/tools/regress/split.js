#!/usr/bin/env node
// regress/split: moves the checks out of regress.js into checks/NN.js, in their order, so the runner stays
// short and each file holds about PER checks. The page helpers (open, ok, sleep, the served site's BASE
// and the browser) move to harness.js. A pure move: the checks run in the same order, so --shard picks
// the same ones. Checks still written into regress.js's CHECKS list (a branch from before the split) are
// moved into new files after the last one when this runs again.
//
//   node tools/regress/split.js
"use strict";
const fs = require("fs"), path = require("path");
const espree = require("espree"), eslintScope = require("eslint-scope");
const DIR = __dirname, RUNNER = path.join(DIR, "regress.js"), CHECKS_DIR = path.join(DIR, "checks"), PER = 46;
const src = fs.readFileSync(RUNNER, "utf8");
const code = src.replace(/^#!.*/, m => " ".repeat(m.length));
const ast = espree.parse(code, { ecmaVersion: "latest", sourceType: "script", range: true });
const decl = ast.body.find(n => n.type === "VariableDeclaration" && n.declarations[0].id.name === "CHECKS");
const list = decl && decl.declarations[0].init;
if (!list || list.type !== "ArrayExpression" || !list.elements.length) { console.log("split: nothing to do"); process.exit(0); }

// the module-level names a check reads that are reassigned later (the site's address and the browser): read
// through the harness object, so a check sees the value the run set
const LIVE = ["BASE", "browser"];
const sm = eslintScope.analyze(ast, { ecmaVersion: 2024 }), edits = [];
const inList = r => { const [a, b] = r.identifier.range; return a >= list.range[0] && b <= list.range[1]; };
// (declared in regress.js before the split, or already read from h once the runner was rewritten)
const liveRefs = [...sm.globalScope.variables.filter(v => LIVE.includes(v.name)).flatMap(v => v.references), ...sm.globalScope.through.filter(r => LIVE.includes(r.identifier.name))];
for (const r of liveRefs) if (inList(r)) edits.push([...r.identifier.range, "h." + r.identifier.name]);
// a check that found files next to regress.js: the same files from the editor's folder
const DIRNAME = [['path.join(__dirname, "../../web/js")', 'path.join(VE, "web", "js")'], ['require("path").join(__dirname, "..", "extract_catalogue.py")', 'require("path").join(VE, "tools", "extract_catalogue.py")']];
const textOf = (a, b) => {
  let t = "", at = a;
  for (const [x, y, s] of edits.filter(e => e[0] >= a && e[1] <= b).sort((p, q) => p[0] - q[0])) { t += code.slice(at, x) + s; at = y; }
  t += code.slice(at, b);
  for (const [x, y] of DIRNAME) t = t.split(x).join(y);
  if (/__dirname/.test(t)) throw new Error("a check uses __dirname in a way split.js does not know");
  return t;
};
// each check with the comment lines above it (from the end of the one before)
const pieces = list.elements.map((el, i) => {
  const from = i ? code.indexOf(",", list.elements[i - 1].range[1]) + 1 : code.indexOf("[", list.range[0]) + 1;
  return textOf(from, el.range[1]).replace(/^\s*\n/, "") + ",";
});
fs.mkdirSync(CHECKS_DIR, { recursive: true });
const have = fs.readdirSync(CHECKS_DIR).filter(f => /^\d+\.js$/.test(f)).sort();
let n = have.length;
const dateOf = p => (/report: "((?:Nov|Dec) \d+)/.exec(p) || [])[1];
for (let i = 0; i < pieces.length; i += PER) {
  const part = pieces.slice(i, i + PER), dates = part.map(dateOf).filter(Boolean);
  const name = String(++n).padStart(2, "0") + ".js";
  fs.writeFileSync(path.join(CHECKS_DIR, name), [
    `"use strict";`,
    `// Regression checks, part ${n} (in the order they were written; reports from ${dates[0] || "?"} to ${dates[dates.length - 1] || "?"}).`,
    `// See ../regress.js for how they run and ../README.md for how to add one.`,
    `const h = require("../harness.js");`,
    `const { routeFonts, fs, path, VE, sleep, open, ok } = h;`,
    ``,
    `module.exports = [`,
    part.join("\n"),
    `];`,
    ``].join("\n"));
  console.log(`checks/${name}: ${part.length} checks`);
}
// the runner: the list is now read from checks/
const files = fs.readdirSync(CHECKS_DIR).filter(f => /^\d+\.js$/.test(f)).sort();
fs.writeFileSync(RUNNER, src.slice(0, decl.range[0]) +
  `const CHECKS = fs.readdirSync(path.join(__dirname, "checks")).filter(f => /^\\d+\\.js$/.test(f)).sort().flatMap(f => require("./checks/" + f));` +
  src.slice(decl.range[1] + (src[decl.range[1]] === ";" ? 1 : 0)));
console.log(`split: ${pieces.length} checks into checks/ (${files.length} files)`);
