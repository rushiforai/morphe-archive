#!/usr/bin/env node
// esm/xref: which top-level names each editor script declares, and which other scripts read or write them.
// A real parser and scope analysis (acorn via espree and eslint-scope), so a local variable that happens
// to share a global's name is not counted.
//
//   node tools/esm/xref.js [--check] [--json out.json] [--name n]
//   --check exits 1 when any top-level name is written from another file (Phase 1 removed all of them:
//   an ES module cannot assign another module's binding, so a new one would break Phase 2).
//
// Needs espree and eslint-scope: found next to the global ESLint install, or set NODE_PATH.
"use strict";
const fs = require("fs"), path = require("path");
const req = n => { try { return require(n); } catch (e) { return require(path.join("/opt/node-tools/node_modules", n)); } };
const espree = req("espree"), eslintScope = req("eslint-scope");
const VE = path.join(__dirname, "..", "..");
// the load order: web/index.html (its modulepreload links, then the entry), with the app layer around
// boot.js (app/build_app_web.py)
const WEB = [...fs.readFileSync(path.join(VE, "web", "index.html"), "utf8").matchAll(/<(?:link rel="modulepreload" href|script type="module" src)="js\/([\w\/-]+)\.js"/g)].map(m => m[1]).filter(f => f !== "boot");
const FILES = WEB.map(f => `web/js/${f}.js`).concat(["app/app-pre.js", "web/js/boot.js", "app/nav.js", "app/app-post.js"]).filter(f => fs.existsSync(path.join(VE, f)));
// A file as a classic script: since Phase 2 every file starts with the import lines and ends with the
// exports block that tools/esm/convert.js writes; both are left out, so the analysis sees what the file
// itself declares and uses.
const GEN_TAIL = "// Exports, and window access";
function classic(code) {
  const t = code.indexOf("\n" + GEN_TAIL);
  if (t >= 0) code = code.slice(0, t + 1);
  return code.replace(/^import\b[^;]*;.*\n/gm, "");
}
// analyze(): { files, decl: name -> file, uses: name -> { file: { reads, writes, lines } }, refs: [cross-file references] }
function analyze(files = FILES) {
  const decl = {}, uses = {}, refs = [], parsed = [];
  for (const f of files) {
    const code = classic(fs.readFileSync(path.join(VE, f), "utf8").replace(/\r\n/g, "\n")); // (CRLF on a Windows checkout)
    const ast = espree.parse(code, { ecmaVersion: "latest", sourceType: "script", loc: true, range: true });
    const sm = eslintScope.analyze(ast, { ecmaVersion: 2025, sourceType: "script" });
    for (const v of sm.globalScope.variables) if (v.defs.length) { if (decl[v.name] && decl[v.name] !== f) console.error(`note: ${v.name} declared in ${decl[v.name]} and ${f}`); decl[v.name] = decl[v.name] || f; }
    parsed.push({ f, code, ast, sm });
  }
  for (const { f, sm } of parsed) for (const scope of sm.scopes) for (const r of scope.references) {
    const v = r.resolved;
    if (v && v.scope.type !== "global") continue; // a local
    const n = r.identifier.name, owner = decl[n];
    if (!owner || owner === f) continue;
    const u = ((uses[n] = uses[n] || {})[f] = uses[n][f] || { reads: 0, writes: 0, lines: [] });
    if (r.isWrite()) { u.writes++; u.lines.push(r.identifier.loc.start.line); }
    if (r.isRead()) u.reads++;
    refs.push({ file: f, name: n, owner, ref: r });
  }
  return { files, decl, uses, refs, parsed };
}
module.exports = { analyze, classic, GEN_TAIL, FILES, VE, espree, eslintScope };
if (require.main !== module) return;
const { decl, uses } = analyze();
const arg = n => { const i = process.argv.indexOf("--" + n); return i < 0 ? null : (process.argv[i + 1] || true); };
if (arg("name")) { console.log(arg("name"), "declared in", decl[arg("name")], JSON.stringify(uses[arg("name")] || {}, null, 1)); process.exit(0); }
const names = Object.keys(uses).sort();
console.log(`${Object.keys(decl).length} top-level names in ${FILES.length} files; ${names.length} used from another file`);
const writes = names.filter(n => Object.values(uses[n]).some(u => u.writes));
console.log(`${writes.length} written from another file:`);
for (const n of writes) console.log(`  ${n} (${decl[n]}) <- ` + Object.entries(uses[n]).filter(([, u]) => u.writes).map(([f, u]) => `${f}:${u.lines.join(",")}`).join("  "));
if (arg("check") && writes.length) process.exit(1);
if (arg("json")) fs.writeFileSync(arg("json"), JSON.stringify({ files: FILES, decl, uses }, null, 1));
