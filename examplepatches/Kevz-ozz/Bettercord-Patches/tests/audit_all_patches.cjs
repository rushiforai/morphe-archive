"use strict";
const fs = require("fs");
const path = require("path");
const vm = require("vm");
const assert = require("assert");

const ROOT = path.resolve(__dirname, "..");
const BS_PATH = path.join(ROOT, "patches/src/main/resources/bettercord/bootstrap.js");
const DP_PATH = path.join(ROOT, "patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt");
const FH_PATH = path.join(ROOT, "tests/feature_hooks.cjs");

const bs = fs.readFileSync(BS_PATH, "utf8");
const dp = fs.readFileSync(DP_PATH, "utf8");
const fh = fs.readFileSync(FH_PATH, "utf8");

const VALID_CATEGORIES = new Set(["appearance", "messages", "sending", "people", "servers", "quests", "advanced"]);
const failures = [];

function check(cond, msg) {
    if (!cond) failures.push(msg);
}

// 1. Parse offline patch_contracts.json
const patchContracts = JSON.parse(fs.readFileSync(path.join(ROOT, "tests", "patch_contracts.json"), "utf8"));
const contractKeys = Object.keys(patchContracts);
assert(contractKeys.length >= 170, `Expected >=170 patch_contracts.json entries, got ${contractKeys.length}`);

// 2. Check activatePlugins(id, exports) for duplicate numeric cases
const apStart = bs.indexOf("function activatePlugins(id, exports)");
assert(apStart >= 0, "function activatePlugins not found");
const apEnd = bs.indexOf("\n    const INSTRUMENT_HOOK_KEYS", apStart);
assert(apEnd > apStart, "activatePlugins end marker not found");
const apBody = bs.slice(apStart, apEnd);
const seenCases = new Map();
for (const m of apBody.matchAll(/\bcase\s+(\d+)\s*:/g)) {
    const id = m[1];
    if (seenCases.has(id)) {
        failures.push(`Duplicate case ${id}: inside activatePlugins() (first at offset ${seenCases.get(id)}, repeat at ${m.index})`);
    } else {
        seenCases.set(id, m.index);
    }
}

// 3. Parse addSettings() toggle/withOptions/flag declarations (category + key)
const fmStart = bs.indexOf("function toggle(group, key, title, hint)");
assert(fmStart >= 0, "addSettings toggle() block not found");
const fmEnd = bs.indexOf("\n    }", fmStart + 500);
const fmBody = bs.slice(fmStart, fmEnd > fmStart ? fmEnd : bs.length);
const metaEntries = new Map();
for (const m of fmBody.matchAll(/\b(?:toggle|withOptions|flag)\(\s*"([^"]+)"\s*,\s*"([^"]+)"/g)) {
    const cat = m[1], key = m[2];
    if (key === "key" || cat === "group") continue;
    check(VALID_CATEGORIES.has(cat), `Invalid addSettings category ${cat} for ${key}`);
    check(!metaEntries.has(key), `Duplicate addSettings key ${key}`);
    metaEntries.set(key, cat);
}

// 4. Parse FEATURE_ICONS keys
const fiMatch = /const FEATURE_ICONS\s*=\s*\{([\s\S]*?)\n\s*\};/.exec(bs);
assert(fiMatch, "FEATURE_ICONS block not found");
const iconKeys = new Set([...fiMatch[1].matchAll(/([A-Za-z0-9_]+)\s*:\s*\[/g)].map(m => m[1]));

// 5. Parse all DiscordPatches.kt registered features (bundledPlugin + knownRuntimeFeatures + special toggles)
const dpKeys = new Set([
    ...[...dp.matchAll(/bundledPlugin\(\s*"([^"]+)"/g)].map(m => m[1]),
    ...[...dp.matchAll(/additionalSelections\s*\+=\s*"([^"]+)"/g)].map(m => m[1]),
    ...(() => {
        const km = /knownRuntimeFeatures\s*=\s*linkedSetOf\(([\s\S]*?)\)/.exec(dp);
        return km ? [...km[1].matchAll(/"([^"]+)"/g)].map(m => m[1]) : [];
    })(),
    "picker", "voice", "copyBios", "favouriteAnything", "freeNitro",
]);
const kmOnly = /knownRuntimeFeatures\s*=\s*linkedSetOf\(([\s\S]*?)\)/.exec(dp);
const krfKeys = kmOnly ? [...kmOnly[1].matchAll(/"([^"]+)"/g)].map(m => m[1]) : [];
check(new Set(krfKeys).size === krfKeys.length, "DiscordPatches.kt knownRuntimeFeatures contains duplicate keys");
const recMatch = /recommendedDefaults\s*=\s*setOf\(([\s\S]*?)\)/.exec(dp);
const recKeys = recMatch ? [...recMatch[1].matchAll(/"([^"]+)"/g)].map(m => m[1]) : [];
check(new Set(recKeys).size === recKeys.length, "DiscordPatches.kt recommendedDefaults contains duplicate keys");
const knownRuntimeSet = new Set([
    ...(dp.includes("knownRuntimeFeatures += key") ? [...dp.matchAll(/bundledPlugin\(\s*"([^"]+)"/g)].map(m => m[1]) : []),
    ...krfKeys,
    "picker", "voice", "copyBios", "favouriteAnything", "freeNitro",
]);
for (const k of contractKeys) {
    check(knownRuntimeSet.has(k), `PATCH_CONTRACTS key "${k}" missing from DiscordPatches.kt knownRuntimeFeatures/special5 (risk of undefined when deselected in Morphe)`);
    check(metaEntries.has(k), `PATCH_CONTRACTS key "${k}" missing from addSettings()`);
    check(iconKeys.has(k), `PATCH_CONTRACTS key "${k}" missing from FEATURE_ICONS`);
}
for (const [k] of metaEntries) {
    check(dpKeys.has(k), `addSettings key "${k}" missing from DiscordPatches.kt bundledPlugin()`);
    check(iconKeys.has(k), `addSettings key "${k}" missing from FEATURE_ICONS`);
}
const plPath = path.join(ROOT, "patches-list.json");
if (fs.existsSync(plPath)) {
    const plDoc = JSON.parse(fs.readFileSync(plPath, "utf8"));
    const plNames = new Set((plDoc.patches || []).map(p => p && p.name).filter(Boolean));
    check(plNames.has("Bettercord settings") && plNames.has("Custom branding") && plNames.has("Disable Play Store updates"), "patches-list.json missing core Bettercord settings / Custom branding / Disable Play Store updates");
    for (const m of dp.matchAll(/bundledPlugin\(\s*"[^"]+"\s*,\s*"((?:[^"\\]|\\.)+)"/g)) {
        const patchTitle = m[1].replace(/\\"/g, '"');
        check(plNames.has(patchTitle), `bundledPlugin "${patchTitle}" missing from patches-list.json`);
    }
}

// 6. Verify settings & defaultSettings parity + non-empty settings screen coverage via feature_hooks
let renderedPages = 0;
try {
    const settingsBlock = bs.slice(bs.indexOf("const settings = {"), bs.indexOf("function defaultSettings()"));
    const defBlock = bs.slice(bs.indexOf("function defaultSettings()"), bs.indexOf("const NEW_FEATURES ="));
    for (const k of contractKeys) {
        check(new RegExp(`\\b${k}\\s*:`).test(settingsBlock), `settings.${k} missing`);
        check(new RegExp(`\\b${k}\\s*:`).test(defBlock), `defaultSettings().${k} missing`);
    }
    const routeCountMatch = bs.match(/\bwithOptions\(/g);
    renderedPages = routeCountMatch ? routeCountMatch.length : 0;
    check(renderedPages >= 55, `Expected >=55 withOptions custom settings routes, got ${renderedPages}`);
    // Enforce live useLanguage() subscription across all settings screens that render settingsBody()
    for (const sm of bs.matchAll(/function\s+([A-Za-z0-9_]+Settings)\(\)\s*\{([\s\S]{0,2800})/g)) {
        if (sm[2].includes("settingsBody(") && !sm[2].slice(0, 500).includes("useLanguage")) {
            failures.push(`Settings UI ${sm[1]} uses settingsBody() without useLanguage() live reactivity`);
        }
    }
    // Check selectModules/targetModules covers every numeric case in activatePlugins()
    const bootSelect = bs.slice(0, bs.indexOf("const revision ="));
    const selectedIds = new Set([
        ...[...bootSelect.matchAll(/selectModules\(\[([\d,\s]+)\]\)/g)].flatMap(m => m[1].split(",").map(s => s.trim())),
        ...[...bootSelect.matchAll(/targetModules\[(\d+)\]\s*=\s*1/g)].map(m => m[1]),
    ].filter(Boolean));
    for (const [cid] of seenCases) {
        check(selectedIds.has(cid), `activatePlugins case ${cid}: missing from selectModules/targetModules`);
    }
    // Check resetFeatureRow default keys match settings and defaultSettings()
    for (const rm of bs.matchAll(/resetFeatureRow\(\s*ui\s*,\s*\{([^}]+)\}\s*\)/g)) {
        for (const km of rm[1].matchAll(/\b([A-Za-z0-9_]+)\s*:/g)) {
            const rk = km[1];
            check(new RegExp(`\\b${rk}\\s*:`).test(settingsBlock), `resetFeatureRow key "${rk}" missing from settings`);
            check(new RegExp(`\\b${rk}\\s*:`).test(defBlock), `resetFeatureRow key "${rk}" missing from defaultSettings()`);
        }
    }
} catch (e) {
    failures.push(`Settings parity error: ${e && e.message}`);
}

// 8. Verify tests/feature_hooks.cjs tests all Better X keys too
for (const k of ["betterMessageMenu", "betterMediaViewer", "betterComposer", "betterProfile", "betterVoicePanel", "betterChannelMenu", "betterServerMenu", "betterSettingsNav"]) {
    check(fh.includes(k), `tests/feature_hooks.cjs missing test coverage for "${k}"`);
}

// 9. Repo privacy & anti-leakage gate (scans tracked + un-ignored files; respects .git/info/exclude and .gitignore)
let leakedChecked = 0;
try {
    if (fs.existsSync(path.join(ROOT, ".git"))) {
        const {execFileSync} = require("child_process");
        const secretRx = new RegExp([
            ["gh[pousr]", "_[A-Za-z0-9]{12,}"].join(""),
            ["github", "_pat_[A-Za-z0-9_]{12,}"].join(""),
            ["GH_", "TOKEN=[^$\\s\"']{8,}"].join(""),
            ["GITHUB_", "TOKEN=[^$\\s\"']{8,}"].join(""),
            ["xoxb", "-[0-9A-Za-z-]{10,}"].join(""),
            ["AIza", "[0-9A-Za-z_-]{20}"].join(""),
            ["BEGIN\\s+\\w*\\s*PRIVATE", "\\s+KEY-----\\s+[A-Za-z0-9+/]{24,}"].join(""),
            ["hosts", "\\.yml"].join(""),
            ["C:\\\\", "Users\\\\"].join(""),
            ["AppData", "\\\\+Local\\\\+GitHub\\sCLI"].join(""),
            ["\\.(?:gemini|claude|cursor", "|agents)[\\\\/]"].join("")
        ].join("|"), "i");
        const macHomeRx = new RegExp(["file://", "/Users/[A-Za-z0-9._-]+"].join(""));
        const rawStatus = execFileSync("git", ["status", "--porcelain"], {cwd: ROOT, encoding: "utf8"});
        for (const line of rawStatus.split(/\r?\n/)) {
            if (!line.trim()) continue;
            const fp = line.slice(3).trim();
            if (/(?:hosts\.yml|morphe-signing\.key|\.env(?:\.|$)|\.(?:pem|key|keystore|jks|token|hbc)$)/i.test(fp)) {
                failures.push(`Sensitive or private artifact visible in git status: ${fp}`);
            }
        }
        const tracked = execFileSync("git", ["ls-files"], {cwd: ROOT, encoding: "utf8"}).split(/\r?\n/).filter(Boolean);
        const untracked = execFileSync("git", ["ls-files", "--others", "--exclude-standard"], {cwd: ROOT, encoding: "utf8"}).split(/\r?\n/).filter(Boolean);
        for (const rel of new Set([...tracked, ...untracked])) {
            if (rel === ".gitignore" || /\.(png|jpg|jpeg|webp|jar|ttf|otf|mpp|mpe|apk|apkm|hbc|pyc)$/i.test(rel)) continue;
            if (rel.startsWith("patches/src/main/resources/bettercord/i18n/") || rel.startsWith("scripts/i18n_overrides/")) continue;
            if (/(?:hosts\.yml|morphe-signing\.key|\.env(?:\.|$)|\.(?:pem|key|keystore|jks|token)$)/i.test(rel)) {
                failures.push(`Sensitive file present in repo index or un-ignored tree: ${rel}`);
            }
            const full = path.join(ROOT, rel);
            if (!fs.existsSync(full) || fs.statSync(full).isDirectory()) continue;
            leakedChecked++;
            const txt = fs.readFileSync(full, "utf8");
            if (secretRx.test(txt) || macHomeRx.test(txt)) {
                failures.push(`Disallowed secret/CLI/local-path pattern found in file: ${rel}`);
            }
        }
    }
} catch (_) { /* git unavailable in minimal tarball builds */ }

if (failures.length) {
    console.error(`[FAIL] audit_all_patches (${failures.length} issues):`);
    for (const f of failures) console.error("  - " + f);
    process.exit(1);
}
console.log(
    `[PASS] audit_all_patches: ${contractKeys.length} PATCH_CONTRACTS, ${seenCases.size} activatePlugins cases (0 dupes), ` +
    `${metaEntries.size} addSettings rows, ${dpKeys.size} bundledPlugins, ${renderedPages} Settings subpages, ${leakedChecked} tracked files leak-free`
);
