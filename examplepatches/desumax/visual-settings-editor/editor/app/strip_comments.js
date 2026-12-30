#!/usr/bin/env node
// Takes the comments out of the scripts and styles that are packed into the patch (build_web_assets.py, between
// build_app_web.py and gen_web_assets.py); the repository's files keep theirs. Line breaks stay, so a line number in a
// phone's error is the repository's. Licence comments stay. Each result is parsed again and must give what the input gave.
//
// Usage: node strip_comments.js <app_web_dir>   (a folder the build made: it is rewritten in place)
"use strict";
const fs = require("fs"), path = require("path");
const need = name => {
  try { return require(name); }
  catch (e) { console.error(`strip_comments: ${name} can't be loaded: run "npm install" in the repository's root\n${e.message}`); process.exit(1); }
};
const acorn = need("acorn"), { tokenize, tokenTypes } = need("css-tree/tokenizer");

const LICENCE = /^!|@license|@preserve|SPDX|Copyright|\bGPL|\bApache\b|\bMIT\b|\b[Ll]icen[cs]ed?\b/;
const breaksIn = s => (s.match(/\r\n|[\r\n\f\u2028\u2029]/g) || []).join("");
const isBreak = c => c === undefined || /[\r\n\f\u2028\u2029]/.test(c);
// src with each cut ({ start, end, gap }) replaced by its gap; spaces left at the end of a line go too
function cut(src, cuts) {
  let out = "", at = 0;
  for (const { start, end, gap } of cuts) {
    let from = start;
    if (isBreak(src[end]) || gap && isBreak(gap[0])) while (from > at && (src[from - 1] === " " || src[from - 1] === "\t")) from--;
    out += src.slice(at, from) + gap;
    at = end;
  }
  return out + src.slice(at);
}
const same = (a, b) => { if (a !== b) throw new Error("without its comments it no longer parses to the same tree"); };

// ---- scripts: acorn finds the comments, and the tree without positions must not change ----
const parse = (src, sourceType, onComment) => acorn.parse(src, { ecmaVersion: "latest", sourceType, onComment });
const shape = tree => JSON.stringify(tree, (k, v) => k === "start" || k === "end" ? undefined : typeof v === "bigint" ? String(v) : v);
function stripJs(src, sourceType) {
  const comments = [], tree = parse(src, sourceType, comments);
  // // lines one under another are one comment: a licence in any line of it keeps all of it
  const blocks = [];
  for (const c of comments) {
    const b = blocks.at(-1), last = b?.at(-1);
    if (c.type === "Line" && last?.type === "Line" && /^(\r\n|[\r\n])[ \t]*$/.test(src.slice(last.end, c.start))) b.push(c);
    else blocks.push([c]);
  }
  const out = cut(src, blocks.filter(b => !b.some(c => LICENCE.test(c.value))).flat().map(({ start, end }) => {
    // a comment keeps its line breaks (they can end a statement); inside a line, the space that kept two words apart
    const breaks = breaksIn(src.slice(start, end));
    return { start, end, gap: breaks || (start === 0 || end === src.length || /\s/.test(src[start - 1]) || /\s/.test(src[end]) ? "" : " ") };
  }));
  same(shape(tree), shape(parse(out, sourceType)));
  return out;
}

// ---- styles: css-tree's tokenizer (CSS has no parse errors: its tree is built from these tokens) ----
const cssTokens = src => { const t = []; tokenize(src, (type, start, end) => t.push({ type, start, end })); return t; };
// what the parser gets: the tokens without comments, any run of white space as one space
const cssShape = src => JSON.stringify(cssTokens(src).filter(t => t.type !== tokenTypes.Comment)
  .map(t => [t.type, t.type === tokenTypes.WhiteSpace ? " " : src.slice(t.start, t.end)])
  .filter((t, i, all) => !(t[0] === tokenTypes.WhiteSpace && all[i - 1]?.[0] === tokenTypes.WhiteSpace)));
function stripCss(src) {
  const comments = cssTokens(src).filter(t => t.type === tokenTypes.Comment && !LICENCE.test(src.slice(t.start + 2, t.end)));
  const out = cut(src, comments.map(({ start, end }) => {
    const breaks = breaksIn(src.slice(start, end));
    // in CSS a comment is no space (a/**/.b is one selector): one with code on both sides stays, emptied
    const free = start === 0 || end === src.length || /\s/.test(src[start - 1]) || /\s/.test(src[end]);
    return { start, end, gap: free ? breaks : `/*${breaks}*/` };
  }));
  same(cssShape(src), cssShape(out));
  return out;
}

// ---- the page: the text of its <style> and <script> elements (an HTML comment naming a tag is passed over) ----
function stripHtml(src) {
  const open = /<!--[\s\S]*?-->|<(script|style)\b([^>]*)>/g;
  let out = "", at = 0, m;
  while ((m = open.exec(src))) {
    const [, tag, attrs] = m;
    if (!tag) continue;
    const from = open.lastIndex, end = src.indexOf(`</${tag}`, from);
    if (end < 0) throw new Error(`<${tag}> is never closed`);
    const body = src.slice(from, end), type = /\btype="([^"]*)"/.exec(attrs)?.[1];
    out += src.slice(at, from) + (tag === "style" ? stripCss(body) : !type ? stripJs(body, "script") : type === "module" ? stripJs(body, "module") : body);
    at = open.lastIndex = end;
  }
  return out + src.slice(at);
}

const STRIP = { ".js": src => stripJs(src, "module"), ".css": stripCss, ".html": stripHtml };

function stripFolder(dir) {
  if (!fs.existsSync(path.join(dir, ".made-by-visual-editor"))) throw new Error(`${dir} was not made by the build: files are rewritten in place`);
  let n = 0, before = 0, after = 0;
  for (const rel of fs.readdirSync(dir, { recursive: true })) {
    const file = path.join(dir, rel), strip = STRIP[path.extname(file)];
    if (!strip) continue;
    const src = fs.readFileSync(file, "utf8");
    let out;
    try { out = strip(src); } catch (e) { throw new Error(`${rel}: ${e.message}`); }
    fs.writeFileSync(file, out);
    n++; before += Buffer.byteLength(src); after += Buffer.byteLength(out);
  }
  console.log(`comments taken out of ${n} files: ${before} -> ${after} bytes`);
}

module.exports = { stripFolder, stripJs, stripCss, stripHtml };
if (require.main === module) {
  try { stripFolder(process.argv[2]); }
  catch (e) { console.error("strip_comments: " + e.message); process.exit(1); }
}
