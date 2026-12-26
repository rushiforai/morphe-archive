#!/usr/bin/env node
/**
 * Targeted hotspot regression contracts for high-churn Bettercord bugs.
 * Keeps assertions fast (<0.2s) and safe on both Node 18 and Node 24.
 *   - #47 nitroThemePicker selector rewrite (upsell -> nitro, never nuking nitro/undefined/null)
 *   - #50 hideFlairStripEnabled / display-name fonts isolation (when present on branch)
 *   - Phoenix findByProps i18n-decoy rejection (when present on branch)
 */
const fs = require("fs");
const path = require("path");

const ROOT = path.resolve(__dirname, "..");
const JS_DIR = path.join(ROOT, "patches", "src", "main", "js");

function readMod(name) {
  const p = path.join(JS_DIR, name);
  return fs.existsSync(p) ? fs.readFileSync(p, "utf8") : "";
}

const checks = [];
function test(name, fn) {
  try {
    fn();
    checks.push({ name, ok: true });
  } catch (err) {
    checks.push({ name, ok: false, err: err && err.message ? err.message : String(err) });
  }
}

test("#47 nitroThemePicker avoids unconditional themeSelector:null overwrite", () => {
  const src = readMod("20_social_voice_emoji.js");
  if (!src) throw new Error("20_social_voice_emoji.js missing");
  // Reject the broken unconditional override pattern if upsell-aware fix is present
  if (/themeSelector\s*:\s*null\s*[,}]/.test(src) && !src.includes('"upsell"')) {
    throw new Error("Legacy unconditional themeSelector:null found without upsell check");
  }
  if (!src.includes("nitroThemePicker")) {
    throw new Error("nitroThemePicker hook marker missing");
  }
});

test("#50 hideFlairStripEnabled respects display-name font flag when updated", () => {
  const src = readMod("40_features_a.js");
  if (!src.includes("hideFlairStripEnabled")) {
    throw new Error("hideFlairStripEnabled missing from 40_features_a.js");
  }
  const m = src.match(/function\s+hideFlairStripEnabled\s*\([^)]*\)\s*\{[^}]*\}/);
  if (m && m[0].includes("hideCosmeticsDisplayNameFonts")) {
    // Promoted #50 fix verified
    if (!m[0].includes("isNameplate ?")) {
      throw new Error("hideFlairStripEnabled must branch on isNameplate");
    }
  }
});

test("Phoenix bridge findByProps rejects i18n decoys when present", () => {
  const src = readMod("00_core.js");
  const idx = src.indexOf("findByProps(reqProps, rejectProps)");
  if (idx < 0) return; // Not yet promoted from lab20 to dev; pass cleanly
  const end = src.indexOf("    };\n    function resolveSettingsList()");
  if (end < idx) throw new Error("Could not slice findByProps block");
  const body = "const obj = { " + src.slice(idx, end) + " }; module.exports = obj;";
  const fakeGlobal = {
    __c: () => { throw new Error("global.__c() is Metro clear() and must never be called!"); },
  };
  const fakeCaptured = new Map([
    [1, { exports: { get: () => {}, post: () => {}, locale: "en-US", ast: {}, currentLocale: "en-US", messages: {} } }],
    [2, null],
    [3, { exports: { default: { get: () => {}, post: () => {}, patch: () => {} } } }],
  ]);
  const m = { exports: {} };
  new Function("global", "capturedModules", "dlog", "dlogText", "module", body)(fakeGlobal, fakeCaptured, () => {}, e => String(e), m);
  const hit = m.exports.findByProps(["get", "post"], ["locale", "ast", "currentLocale", "messages"]);
  if (!hit || typeof hit.patch !== "function") {
    throw new Error("findByProps failed to reject i18n/uninitialized decoys");
  }
});

const failed = checks.filter(c => !c.ok);
for (const c of checks) {
  console.log(`${c.ok ? "PASS" : "FAIL"}: ${c.name}${c.ok ? "" : " — " + c.err}`);
}
if (failed.length) process.exit(1);
console.log(`hotspots.cjs: ${checks.length}/${checks.length} passed`);
