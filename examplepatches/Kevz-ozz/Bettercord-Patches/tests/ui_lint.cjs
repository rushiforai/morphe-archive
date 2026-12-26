#!/usr/bin/env node
/**
 * All-phones UI ratchet lint for patches/src/main/js/*.js.
 * Blocks NEW regressions (sub-12sp fontSize literals and raw #2b2d31 dark backgrounds)
 * without failing on untouched legacy lines recorded in BASELINE.
 */
const fs = require("fs");
const path = require("path");

const ROOT = path.resolve(__dirname, "..");
const JS_DIR = path.join(ROOT, "patches", "src", "main", "js");

const SUB12_RE = /\bfontSize\s*:\s*([0-9]+(?:\.[0-9]+)?)\b/g;
const RAW_DARK_HEX_RE = /["']#2[bB]2[dD]31["']/g;

function scanFile(filePath) {
  const src = fs.readFileSync(filePath, "utf8");
  let sub12 = 0;
  let darkHex = 0;
  for (const m of src.matchAll(SUB12_RE)) {
    const val = parseFloat(m[1]);
    if (val > 0 && val < 12) sub12++;
  }
  for (const _ of src.matchAll(RAW_DARK_HEX_RE)) darkHex++;
  return { sub12, darkHex };
}

function scanAll() {
  const out = {};
  for (const name of fs.readdirSync(JS_DIR).filter(f => f.endsWith(".js")).sort()) {
    out[name] = scanFile(path.join(JS_DIR, name));
  }
  return out;
}

const baselinePath = path.join(__dirname, "ui_lint_baseline.json");
const current = scanAll();

if (process.argv.includes("--write-baseline")) {
  fs.writeFileSync(baselinePath, JSON.stringify(current, null, 2) + "\n", "utf8");
  console.log("Wrote baseline:", baselinePath);
  process.exit(0);
}

const baseline = JSON.parse(fs.readFileSync(baselinePath, "utf8"));
const failures = [];
let totalSub12 = 0;
let totalDarkHex = 0;

for (const [name, counts] of Object.entries(current)) {
  totalSub12 += counts.sub12;
  totalDarkHex += counts.darkHex;
  const base = baseline[name] || { sub12: 0, darkHex: 0 };
  if (counts.sub12 > base.sub12) {
    failures.push(`${name}: sub-12sp fontSize increased ${base.sub12} -> ${counts.sub12}`);
  }
  if (counts.darkHex > base.darkHex) {
    failures.push(`${name}: raw #2b2d31 increased ${base.darkHex} -> ${counts.darkHex}`);
  }
}

if (failures.length) {
  console.error("FAIL: ui_lint.cjs detected new UI regressions:\n  - " + failures.join("\n  - "));
  process.exit(1);
}
console.log(`PASS: ui_lint.cjs ratchet clean (sub12=${totalSub12}, raw#2b2d31=${totalDarkHex})`);
