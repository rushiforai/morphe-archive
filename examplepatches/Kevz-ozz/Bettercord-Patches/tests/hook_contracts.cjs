#!/usr/bin/env node
/**
 * Contract test verifying lab84 (hookExport arity) and lab85 (unconditional use* orig.apply).
 * Usage: node tests/hook_contracts.cjs [repo-root]
 */
"use strict";

const fs = require("fs");
const path = require("path");

const targetRoot = process.argv[2] ? path.resolve(process.argv[2]) : path.resolve(__dirname, "..");
const jsDir = path.join(targetRoot, "patches", "src", "main", "js");
if (!fs.existsSync(jsDir)) {
  console.error(`ERROR: JS directory not found: ${jsDir}`);
  process.exit(2);
}

const badArityRe = /\bhookExport\s*\([^;]{0,160},\s*(?:function\s*\(\s*orig\s*,\s*(?!self\b)[A-Za-z_$]|\(\s*orig\s*,\s*(?!self\b)[A-Za-z_$])/;
const useHookRe = /hookExport\s*\([^,]+,\s*["'](use[A-Z][A-Za-z0-9_]*)["']\s*,\s*(?:function\s*\([^)]*\)|\([^)]*\)\s*=>)\s*\{/g;

function extractBlock(src, openIdx) {
  let depth = 0, quote = null, esc = false, lineC = false, blockC = false;
  for (let i = openIdx; i < src.length; i++) {
    const ch = src[i], nxt = src[i + 1] || "";
    if (lineC) { if (ch === "\n") lineC = false; continue; }
    if (blockC) { if (ch === "*" && nxt === "/") { blockC = false; i++; } continue; }
    if (quote) { if (esc) esc = false; else if (ch === "\\") esc = true; else if (ch === quote) quote = null; continue; }
    if (ch === "/" && nxt === "/") { lineC = true; i++; continue; }
    if (ch === "/" && nxt === "*") { blockC = true; i++; continue; }
    if (ch === "'" || ch === '"' || ch === "`") { quote = ch; continue; }
    if (ch === "{") depth++;
    else if (ch === "}") { depth--; if (depth === 0) return src.slice(openIdx, i + 1); }
  }
  return null;
}

const issues = [];
const files = fs.readdirSync(jsDir).filter((f) => f.endsWith(".js")).sort();
let useHooksChecked = 0;

for (const file of files) {
  const src = fs.readFileSync(path.join(jsDir, file), "utf8");
  const lines = src.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    const stripped = lines[i].replace(/\/\/.*$/, "");
    if (badArityRe.test(stripped)) {
      issues.push(`${file}:${i + 1}: hookExport callback must use (orig, self, args)`);
    }
  }
  useHookRe.lastIndex = 0;
  let m;
  while ((m = useHookRe.exec(src)) !== null) {
    useHooksChecked++;
    const body = extractBlock(src, m.index + m[0].length - 1);
    if (!body) continue;
    const clean = body.replace(/\/\/[^\n]*/g, "").replace(/\/\*[\s\S]*?\*\//g, "");
    const origIdx = clean.indexOf("orig.apply(");
    const retMatch = /\breturn\b/.exec(clean);
    if (origIdx === -1 || (retMatch && retMatch.index < origIdx)) {
      const ln = src.slice(0, m.index).split("\n").length;
      issues.push(`${file}:${ln}: ${m[1]} must call orig.apply(self, args) unconditionally before returning`);
    }
  }
}

if (issues.length) {
  console.error(`FAIL: hook_contracts.cjs found ${issues.length} issue(s):`);
  for (const it of issues) console.error("  - " + it);
  process.exit(1);
}
console.log(`PASS: hook_contracts.cjs (${files.length} files, ${useHooksChecked} use* hooks checked)`);
