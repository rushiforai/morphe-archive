#!/usr/bin/env node
// esm/convert: Phase 2 of the ES modules plan. Writes the generated parts of every editor file, so the
// files load as ES modules and still run exactly as the classic scripts did:
//
//   - at the top, after the file's description: the imports. The first one is the file before it in the
//     old load order (import "./layout.js"), then the names the file uses from other files.
//   - at the end: export { ... } for the names other files use, and expose(...), which gives the window
//     access to each of the file's top-level names (as globals of classic scripts, the checks, the
//     console and the device tools read and set them by name; web/js/env.js).
//
// Why the first import keeps the old order: a module runs after everything it imports, depth first. The
// page loads only the last file (boot.js; app-post.js in the app), whose first import is the file before
// it, and so on down to env.js. So when a file is reached, every later file is already waiting higher up
// the chain, and an import of a later file (core.js uses functions from list.js) does not run that file
// early: the files run env, hooks, core, ... boot, as before.
//
//   node tools/esm/convert.js           rewrites the generated parts (running it again changes nothing)
//   node tools/esm/convert.js --check   exits 1 if any file's generated parts are out of date (CI)
//
// After a change that makes a file use a name from another file (or stop using one), run it again.
"use strict";
const fs = require("fs"), path = require("path");
const { analyze, classic, GEN_TAIL, FILES, VE } = require("./xref.js");

// The file each one imports first (the one that ran before it). In the app, app-pre.js runs between
// tutorial.js and boot.js, and app-post.js (the app's entry) pulls in app-pre.js, then boot.js.
// a file's path as the page serves it, under js/ (the app layer is copied there by app/build_app_web.py)
const served = f => f.startsWith("app/") ? path.basename(f, ".js") : f.replace(/^web\/js\//, "").replace(/\.js$/, "");
const name = served;
// the import specifier of file `to` from file `from`
const spec = (from, to) => { let r = path.posix.relative(path.posix.dirname(served(from)), served(to)); if (!r.startsWith(".")) r = "./" + r; return r + ".js"; };
const CHAIN = {};
{
  const web = FILES.filter(f => f.startsWith("web/"));
  web.forEach((f, i) => { if (i) CHAIN[f] = [name(web[i - 1])]; });
  if (FILES.includes("app/app-pre.js")) CHAIN["app/app-pre.js"] = [name(web[web.length - 2])]; // the file before boot.js
  if (FILES.includes("app/app-post.js")) CHAIN["app/app-post.js"] = ["app-pre", "boot"];
}
const ENV = "web/js/env.js";

// "a, b, c" on one line when it fits in 120 characters, else one name per line: a new name is a one-line diff.
const list = (head, items, tail) => {
  const line = head + " " + items.join(", ") + " " + tail;
  return line.length <= 120 ? line : head + "\n" + items.map(it => `  ${it},\n`).join("") + tail;
};
// Names are sorted plainly (not by locale), so every machine writes the same order.
const sorted = names => [...names].sort((a, b) => (a < b ? -1 : a > b ? 1 : 0));

// The functions that the checks, the device tools and the private preview tools put a stand-in for, by name
// (`commit = () => {}`): only these, and names declared with let, can be set from the window. Setting another
// one throws "Assignment to constant variable", and its name belongs in this list.
const REPLACED = new Set(`commit fingerShow fitLines glassDevice glassGL growDripStep liquidFrame liquidLand liquidSync packCols
  pillProbe pillsApart pillsMatch placePill readyNext rehearseNext renderList select shown startCollected`.split(/\s+/));

// Where the imports go: after "use strict" and the file's description (the comment lines it starts with).
function headerEnd(lines) {
  let i = 0;
  if (/^"use strict";/.test(lines[0])) i = 1;
  if (/^\s*\/\*/.test(lines[i] || "")) { while (i < lines.length && !/\*\//.test(lines[i])) i++; return i + 1; }
  while (i < lines.length && /^\/\//.test(lines[i])) i++;
  return i;
}

function generate() {
  const r = analyze();
  const out = {};
  // what each file uses from each other file, and what each file must export
  const imports = {}, exports = {};
  for (const { file, name: n, owner } of r.refs) {
    ((imports[file] = imports[file] || {})[owner] = imports[file][owner] || new Set()).add(n);
    (exports[owner] = exports[owner] || new Set()).add(n);
  }
  for (const { f, sm } of r.parsed) if (f !== ENV && sm.globalScope.variables.some(v => v.defs.length)) {
    ((imports[f] = imports[f] || {})[ENV] = imports[f][ENV] || new Set()).add("expose");
    (exports[ENV] = exports[ENV] || new Set()).add("expose");
  }
  for (const { f, code, sm } of r.parsed) {
    const top = [], settable = new Set();
    for (const v of sm.globalScope.variables) {
      if (!v.defs.length) continue;
      top.push(v.name);
      const d = v.defs[0];
      if (REPLACED.has(v.name) || (d.type === "Variable" && d.parent.kind !== "const")) settable.add(v.name);
    }
    const head = [];
    if (CHAIN[f]) head.push(CHAIN[f].map(p => `import "${spec(f, FILES.find(x => served(x) === p))}";`).join(" ") + ` // ${CHAIN[f].length > 1 ? "run" : "runs"} first: the files keep their old order (tools/esm/convert.js)`);
    const order = f2 => FILES.indexOf(f2);
    for (const [owner, set] of Object.entries(imports[f] || {}).sort((a, b) => order(a[0]) - order(b[0]))) {
      head.push(list("import {", sorted(set), `} from "${spec(f, owner)}";`));
    }
    // imports of files outside the load order (plain libraries such as glassclass.js, which Node runs too) are the
    // file's own: kept as written, after the generated ones
    const raw0 = fs.readFileSync(path.join(VE, f), "utf8").replace(/\r\n/g, "\n");
    for (const m of raw0.matchAll(/^import\b[^;]*from "(\.[^"]+)";.*$/gm)) {
      const t = path.posix.normalize(path.posix.join(path.posix.dirname(served(f)), m[1])).replace(/\.js$/, "");
      if (!FILES.some(x => served(x) === t)) head.push(m[0]);
    }
    const lines = code.split("\n");
    const at = headerEnd(lines);
    let body = lines.slice(0, at).concat(head.length ? head.join("\n").split("\n") : [], lines.slice(at)).join("\n");
    const ex = sorted(exports[f] || []), names = sorted(top);
    let tail = !ex.length && !names.length ? "" : `${GEN_TAIL} to this file's names as when it was a classic script (the checks and the\n// console use them, web/js/env.js). Generated by tools/esm/convert.js.\n`;
    if (ex.length) tail += list("export {", ex, "};") + "\n";
    if (names.length) {
      const get = names.map(n => `${n}: () => ${n}`), set = names.filter(n => settable.has(n)).map(n => `${n}: v => (${n} = v)`);
      tail += set.length ? list("expose({", get, "},") + list(" {", set, "});") + "\n" : list("expose({", get, "});") + "\n";
    }
    if (!body.endsWith("\n")) body += "\n";
    out[f] = body + tail;
  }
  return out;
}
const out = generate();
const check = process.argv.includes("--check");
let stale = 0;
for (const [f, text] of Object.entries(out)) {
  // a Windows checkout has CRLF line ends: compared without them, and written back with them
  const p = path.join(VE, f), raw = fs.readFileSync(p, "utf8"), crlf = raw.includes("\r\n"), now = raw.replace(/\r\n/g, "\n");
  if (now === text) continue;
  stale++;
  if (check) console.log(`${f}: generated imports or exports are out of date`);
  else fs.writeFileSync(p, crlf ? text.replace(/\n/g, "\r\n") : text);
}
if (check) {
  if (stale) { console.log("run: node tools/esm/convert.js"); process.exit(1); }
  console.log(`${FILES.length} files: imports and exports up to date`);
} else console.log(stale ? `${stale} files written` : "nothing to change");
