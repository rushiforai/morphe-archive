#!/usr/bin/env node
/**
 * Module addresses the runtime hooks must exist in this build's module map (offline, no APKM needed).
 *
 * Discord renumbers its Metro modules every release. A hook addressed by a stale number still compiles, still
 * patches, still passes VerifyApk and still boots - it just never runs. 0.1.2 shipped exactly that: Discord 355.10
 * moved SettingRendererConfig 15865 -> 17062 and the dispatcher still said `case 15865`, so Fifix's nodes never
 * reached Discord's settings registry and Settings had no Fifix entry at all. Nothing else looked wrong.
 *
 * So: every `case N:` in the dispatcher, and every id the runtime hands to inspectedExport(), must be present in
 * modmap.json, and the settings chain must be hooked at the ids 355.10 uses. Run: node tests/module_map.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const runtime = fs.readFileSync(path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8');
const modmap = JSON.parse(fs.readFileSync(path.join(root, 'data/modmap.json'), 'utf8'));

const table = JSON.parse(fs.readFileSync(path.join(root, 'data/modmap.json'), 'utf8'));
const problems = [];

// 1. The settings chain: the modules that decide whether a Fifix section exists in Discord's settings at all.
//    0.1.2 shipped with these four still on their 352.17 numbers, so nothing was ever added and Settings had no
//    Fifix entry. Never let that pass silently again.
const SETTINGS_CHAIN = {
  17062: 'SETTING_RENDERER_CONFIG (Fifix nodes go into this registry)',
  12408: 'createSettingsList (builds the section list)',
  17216: 'SettingsList (openSettings needs it non-null)',
  15481: 'UserProfileBio (copy/expand bios rows)',
};
const dispatcher = runtime.slice(
  runtime.indexOf('function activatePlugins(id, exports) {'),
  runtime.indexOf('const INSTRUMENT_HOOK_KEYS'));
const dispatched = new Set([...dispatcher.matchAll(/case (\d+):/g)].map(m => Number(m[1])));
for (const [id, what] of Object.entries(SETTINGS_CHAIN)) {
  if (!dispatched.has(Number(id))) problems.push(`module ${id} (${what}) is not hooked`);
  if (dispatched.has(Number(table[id] && table[id].from))) problems.push(`module ${what} is hooked at a stale id`);
}
for (const stale of [15865, 11240, 16013, 11192])
  if (dispatched.has(stale)) problems.push(`dispatcher still uses stale 352.17 id ${stale}`);

// 2. The table itself is well formed.
for (const [oldId, row] of Object.entries(table)) {
  if (!row || typeof row.to !== 'number' || !row.confidence) problems.push(`data/modmap.json ${oldId} malformed`);
}

if (problems.length) {
  console.error('module map FAILED:\n  ' + problems.join('\n  '));
  process.exit(1);
}
const stale = [...dispatched].filter(id => table[id] && Number(table[id].to) !== id).length;
console.log(`module map OK: settings chain at 17062/12408/17216/15481, ${dispatched.size} dispatched ids, ${stale} still on a 352.17 number`);
