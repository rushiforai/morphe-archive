#!/usr/bin/env node
// esm/seams: Phase 1 of the ES modules plan, as a script so it can be replayed on a newer commit.
// Every top-level name written from another file gets a setter in its owner file, and the writers call it:
//   other file:  selected = k;        ->  setSelected(k);
//   owner file:  let selected = null; ->  let selected = null; function setSelected(v) { return (selected = v); }
// (an ES module can read another module's binding but never assign it). The functions the in-app layer
// replaces (HOOKED) are registered with hook() in their owner, and the app calls override() instead.
// Re-running it on its own output finds nothing left to change.
//
//   node tools/esm/seams.js [--dry]
"use strict";
const fs = require("fs"), path = require("path");
const { analyze, VE } = require("./xref.js");
const estraverse = (() => { try { return require("estraverse"); } catch (e) { return require("/opt/node-tools/node_modules/estraverse"); } })();
const HOOKED = ["setPicker", "openResult", "classicParentsOk", "screenMark", "newFresh"]; // keep in step with HOOK_NAMES in web/js/hooks.js
const DRY = process.argv.includes("--dry");
// The rest of the step: env.js and hooks.js load first, and the names that exist only in the app become
// env.js slots (INAPP always defined, ext.adaptCatalogue). [file, old, new]; skipped when new is there.
const HAND = [
  ["web/index.html", '<script src="js/core.js"></script>', '<script src="js/env.js"></script><script src="js/hooks.js"></script><script src="js/core.js"></script>'],
  ["app/app-pre.js", 'const INAPP = typeof window.MorpheApp !== "undefined";', 'setInApp(typeof window.MorpheApp !== "undefined"); // env.js'],
  ["app/app-pre.js", "window.adaptCatalogue = cat =>", "ext.adaptCatalogue = cat =>"],
  ["web/js/boot.js", 'if (typeof adaptCatalogue === "function") adaptCatalogue(CAT);', "if (ext.adaptCatalogue) ext.adaptCatalogue(CAT);"],
  ["web/js/boot.js", 'if (typeof INAPP !== "undefined" && INAPP && seenTut) {', "if (INAPP && seenTut) {"],
  ["web/js/list.js", 'const realApp = typeof INAPP !== "undefined" && INAPP && !(', "const realApp = INAPP && !("],
  ["tools/captions.js", 'const files = "core iconstyles', 'const files = "env hooks core iconstyles'],
];
for (const [f, a, b] of HAND) {
  const file = path.join(VE, f), src = fs.readFileSync(file, "utf8");
  if (src.includes(a) && (b === "" || !src.includes(b))) { if (!DRY) fs.writeFileSync(file, src.replace(a, b)); console.log(`${f}: ${b ? "patched" : "line removed"}`); }
  else if (b ? !src.includes(b) : false) console.log(`${f}: hand edit no longer applies (the code moved on), skipped: ${a.slice(0, 60)}`);
}
if (DRY && HAND.some(([f, a]) => fs.readFileSync(path.join(VE, f), "utf8").includes(a))) console.log("(dry run: the hand edits are not applied, so the analysis below sees the old app-pre.js)");
// setX, except where that name is taken (press.js has setMode(m), which also redraws: mode's plain setter is setModeValue)
const TAKEN = { mode: "setModeValue" };
const { decl, refs, parsed } = analyze();
const setterOf = n => TAKEN[n] || "set" + n[0].toUpperCase() + n.slice(1);
const edits = {}; // file -> [{ start, end, text }]
const add = (f, start, end, text) => (edits[f] = edits[f] || []).push({ start, end, text });
const need = {}; // owner file -> Set of names that need a setter or a hook
const have = {}; // owner file -> Set of names whose setter is there already
const parents = new Map();
for (const { ast } of parsed) estraverse.traverse(ast, { enter(node, parent) { parents.set(node, parent); }, fallback: "iteration" });
const codeOf = f => parsed.find(p => p.f === f).code;
for (const { file, name, owner, ref } of refs) {
  if (!ref.isWrite()) continue;
  const id = ref.identifier, p = parents.get(id), code = codeOf(file);
  (need[owner] = need[owner] || new Set()).add(name);
  if (HOOKED.includes(name)) {
    if (p.type !== "AssignmentExpression" || p.operator !== "=" || parents.get(p).type !== "ExpressionStatement") throw new Error(`${file}:${id.loc.start.line}: ${name} must be replaced in a statement of its own`);
    add(file, p.range[0], p.range[1], `override("${name}", ${code.slice(p.right.range[0], p.right.range[1])})`);
    continue;
  }
  const set = setterOf(name);
  // a setter made by an earlier run (the writer was in the same file then) is used as it is
  if (decl[set] && !(decl[set] === owner && new RegExp(`function ${set}\\(v\\) \\{ return \\(${name} = v\\); \\}`).test(codeOf(owner)))) throw new Error(`${set} already exists (${decl[set]})`);
  if (decl[set]) (have[owner] = have[owner] || new Set()).add(name);
  if (p.type === "AssignmentExpression" && p.left === id) {
    const rhs = code.slice(p.right.range[0], p.right.range[1]);
    const value = p.operator === "=" ? rhs : `${name} ${p.operator.slice(0, -1)} (${rhs})`;
    add(file, p.range[0], p.range[1], `${set}(${value})`);
  } else if (p.type === "UpdateExpression" && parents.get(p).type === "ExpressionStatement") {
    add(file, p.range[0], p.range[1], `${set}(${name} ${p.operator[0]} 1)`);
  } else throw new Error(`${file}:${id.loc.start.line}: unexpected write to ${name} (${p.type})`);
}
// the owners: a setter (or a hook) right after the statement that declares the name
for (const [owner, names] of Object.entries(need)) {
  const { sm, code } = parsed.find(p => p.f === owner), after = new Map();
  for (const n of names) {
    if (have[owner] && have[owner].has(n)) continue;
    const v = sm.globalScope.set.get(n), def = v.defs[0];
    const stmt = def.type === "Variable" ? def.parent : def.node; // VariableDeclaration or FunctionDeclaration
    const eol = code.indexOf("\n", stmt.range[1]), at = eol < 0 ? code.length : eol, line = HOOKED.includes(n) ? `hook("${n}", f => { ${n} = f; });` : `function ${setterOf(n)}(v) { return (${n} = v); }`;
    after.set(at, (after.get(at) || []).concat(line));
  }
  for (const [at, lines] of after) add(owner, at, at, "\n" + lines.map(l => l + " // set from another file").join("\n"));
}
let total = 0;
for (const [f, es] of Object.entries(edits)) {
  let code = codeOf(f);
  for (const e of es.sort((a, b) => b.start - a.start || b.end - a.end)) code = code.slice(0, e.start) + e.text + code.slice(e.end);
  total += es.length;
  console.log(`${f}: ${es.length} edits`);
  if (!DRY) fs.writeFileSync(path.join(VE, f), code);
}
console.log(total ? `${total} edits${DRY ? " (dry run)" : ""}` : "nothing to change");
