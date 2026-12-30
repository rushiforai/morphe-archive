// Regression checks, part 54 (the bug hunt of Dec 29: what the installed patch carries). Run them with tools/regress/regress.js.
// These need acorn and css-tree ("npm install" at the repository's root, or both on NODE_PATH).
"use strict";
const h = require("../harness.js");
const { fs, path, os, cp, VE, python, ok, sleep } = h;
const zlib = require("zlib");
const check = (name, report, run) => ({ name: "bughunt-1229-" + name, report: "Bug hunt, Dec 29: " + report, run });
const STRIP = path.join(VE, "app", "strip_comments.js");
const tmp = () => fs.mkdtempSync(path.join(os.tmpdir(), "pack-"));
const lines = s => s.split(/\r\n|[\r\n]/).length;

// the files as the patch carries them: WebAssets.java, built the way a release builds it, unpacked again
function unpack(dir) {
  cp.execFileSync(...python([path.join(VE, "app", "build_web_assets.py"), path.join(dir, "java")]), { stdio: "pipe" });
  const java = fs.readFileSync(path.join(dir, "java", "app/morphe/extension/youtube/visualeditor/WebAssets.java"), "utf8");
  const parts = new Map([...java.matchAll(/private static String\[\] (f\d+)\(\) \{([^}]*)\{([^}]*)\}/g)].map(m => [m[1], (m[3].match(/"[^"]*"/g) || []).map(s => s.slice(1, -1)).join("")]));
  for (const [, rel, fn] of java.matchAll(/FILES\.put\("([^"]+)", (f\d+)\(\)\);/g)) {
    const file = path.join(dir, "packed", rel); fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, zlib.gunzipSync(Buffer.from(parts.get(fn), "base64")));
  }
  return path.join(dir, "packed");
}
// every comment left in a file's scripts and styles
function commentsIn(rel, src) {
  const acorn = require("acorn"), { tokenize, tokenTypes } = require("css-tree/tokenizer"), out = [];
  const js = (s, sourceType) => acorn.parse(s, { ecmaVersion: "latest", sourceType, onComment: (block, text) => out.push(text) });
  const css = s => tokenize(s, (type, a, b) => { if (type === tokenTypes.Comment) out.push(s.slice(a + 2, b - 2)); });
  if (rel.endsWith(".js")) js(src, "module");
  else if (rel.endsWith(".css")) css(src);
  else for (const [, tag, body] of src.replace(/<!--[\s\S]*?-->/g, "").matchAll(/<(script|style)\b[^>]*>([\s\S]*?)<\/\1/g)) tag === "style" ? css(body) : js(body, "script");
  return out;
}
// the in-app page from a folder, with the app's bridge stood in for: what Chrome read of it, and a card tapped
async function look(dir) {
  const srv = await h.serve(dir), base = h.BASE;
  h.BASE = `http://localhost:${srv.address().port}/`;
  let ctx;
  try {
    const page = await h.open("index.html", { touch: true, init: () => {
      window.MorpheApp = { preview: true, state: () => JSON.stringify({ values: {}, version: "" }), set() {}, vibrate() {}, close() {}, restart() {}, disableEditor() {}, pending: () => "{}", savePending() {}, resetPending() {},
        ready: () => setTimeout(() => window.morpheEnter && window.morpheEnter(), 0) };
    } });
    ctx = page.ctx; const { p, errors } = page;
    const read = await p.evaluate(() => ({ names: Object.getOwnPropertyNames(window).sort().join(), css: [...document.styleSheets].map(s => [...s.cssRules].map(r => r.cssText).join("\n")).join("\n") }));
    await p.getByText("Watch page", { exact: true }).tap(); await sleep(1500);
    const rows = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetHeight).map(e => e.dataset.row).join());
    return { ...read, rows, errors };
  } finally { await ctx?.close(); h.BASE = base; srv.close(); }
}

module.exports = [
  check("the-patch-carries-no-comments-and-the-page-is-the-same", "comments are about 380 KB of what the patch packs", async () => {
    const dir = tmp();
    try {
      const packed = unpack(dir), plain = path.join(dir, "plain");
      cp.execFileSync(...python([path.join(VE, "app", "build_app_web.py"), plain]), { stdio: "pipe" });
      let n = 0, saved = 0; const left = [];
      for (const rel of fs.readdirSync(plain, { recursive: true }).filter(f => /\.(js|css|html)$/.test(f))) {
        const a = fs.readFileSync(path.join(plain, rel), "utf8"), b = fs.readFileSync(path.join(packed, rel), "utf8");
        ok(lines(a) === lines(b), `${rel}: ${lines(a)} lines became ${lines(b)}, so a phone's error names another line`);
        const c = commentsIn(rel, b).join("\n");
        // the two licence headers stay
        if (!/morpheglass|iconstyles/.test(rel) && c) left.push(rel + ": " + c.slice(0, 80));
        n++; saved += a.length - b.length;
      }
      ok(!left.length, `comments packed in ${left.length} of ${n} files, such as ${left[0]}`);
      ok(n > 80 && saved > 500000, `${saved} characters left out of ${n} files`);
      ok(/Copyright 2026 Morphe/.test(fs.readFileSync(path.join(packed, "js/morpheglass.js"), "utf8")), "Morphe's copyright line is gone");
      ok(/Apache 2\.0/.test(fs.readFileSync(path.join(packed, "js/iconstyles.js"), "utf8")), "the icons' licence line is gone");
      const a = await look(plain), b = await look(packed);
      ok(!b.errors.length, "the packed page threw: " + b.errors.slice(0, 3).join("; "));
      ok(a.names === b.names, "the names on window differ");
      ok(a.css === b.css, "Chrome reads other style rules");
      ok(a.rows.length && a.rows === b.rows, "a tapped card shows other rows");
    } finally { fs.rmSync(dir, { recursive: true, force: true }); }
  }),
  check("only-comments-leave-the-scripts-and-styles", "what looks like a comment in a string, a pattern, a template or an address stays", async () => {
    const { stripJs, stripCss } = require(STRIP);
    const js = (src, want) => { const got = stripJs(src, "module"); ok(got === want, `${JSON.stringify(src)} became ${JSON.stringify(got)}`); };
    js('const s = "/* no */ // no", r = /\\/\\/*x/; // yes\n', 'const s = "/* no */ // no", r = /\\/\\/*x/;\n');
    js("const t = `// no ${ /* yes */ 1 } /* no */`;", "const t = `// no ${  1 } /* no */`;");
    js("x = typeof/*a*/y;", "x = typeof y;");
    js("function f() {\r\n  return /*\r\n  */ 1;\r\n}\r\n", "function f() {\r\n  return\r\n 1;\r\n}\r\n");
    js("  // goes\n\n  // Copyright 2026 Someone:\n  //   stays with its first line\nx = 1; /* goes */\n", "\n\n  // Copyright 2026 Someone:\n  //   stays with its first line\nx = 1;\n");
    const css = (src, want) => { const got = stripCss(src); ok(got === want, `${JSON.stringify(src)} became ${JSON.stringify(got)}`); };
    css('.a { content: "/* no */"; background: url(a/*no*/b) } /* yes */\n', '.a { content: "/* no */"; background: url(a/*no*/b) }\n');
    // no space where there was none: .a/**/.b is one selector, and two words stay two
    css(".a/* x */.b { margin: 1px/* y */2px }", ".a/**/.b { margin: 1px/**/2px }");
    css("/*! stays */\n.a {\n  /* two\n     lines */\n  top: 0;\n}\n", "/*! stays */\n.a {\n\n\n  top: 0;\n}\n");
  }),
  check("a-build-that-cannot-check-its-result-stops", "the release must fail loudly, not ship broken files", async () => {
    const dir = tmp(), site = path.join(dir, "site");
    // deps: the repository's own packages, or wherever NODE_PATH has them
    const deps = [path.join(VE, "..", "node_modules"), process.env.NODE_PATH].filter(Boolean).join(path.delimiter);
    const run = (script, env) => cp.spawnSync(process.execPath, [script, site], { encoding: "utf8", env: { ...process.env, NODE_PATH: env } });
    const put = (name, text) => { fs.rmSync(site, { recursive: true, force: true }); fs.mkdirSync(site); fs.writeFileSync(path.join(site, ".made-by-visual-editor"), ""); fs.writeFileSync(path.join(site, name), text); };
    try {
      const code = fs.readFileSync(STRIP, "utf8"), copy = path.join(dir, "strip_comments.js");
      fs.writeFileSync(copy, code);
      put("a.js", "x = 1; // c\n");
      const none = run(copy, "");
      ok(none.status === 1 && /npm install/.test(none.stderr), "without the parser: " + none.status + " " + none.stderr);
      // a stripper with a fault in it (it adds to what it was given) is caught by the comparison
      const faulty = code.replace("return out + src.slice(at);", "return out + src.slice(at) + ';y';");
      ok(faulty !== code, "the fault was not planted");
      fs.writeFileSync(copy, faulty);
      for (const [name, text] of [["a.js", "x = 1; // c\n"], ["a.css", "a { top: 0 } /* c */\n"], ["a.html", "<style>a { top: 0 } /* c */</style>"]]) {
        put(name, text);
        const r = run(copy, deps);
        ok(r.status === 1 && r.stderr.includes(name) && /same tree/.test(r.stderr), `${name} from a faulty stripper: ${r.status} ${r.stderr}`);
      }
      put("a.js", "x = ;\n");
      const bad = run(STRIP, deps);
      ok(bad.status === 1 && bad.stderr.includes("a.js"), "a script that does not parse: " + bad.status + " " + bad.stderr);
      put("a.js", "x = 1; // c\n"); fs.rmSync(path.join(site, ".made-by-visual-editor"));
      const own = run(STRIP, deps);
      ok(own.status === 1 && /\/\/ c/.test(fs.readFileSync(path.join(site, "a.js"), "utf8")), "a folder the build did not make was rewritten");
    } finally { fs.rmSync(dir, { recursive: true, force: true }); }
  }),
];
