#!/usr/bin/env node
/**
 * Does the runtime actually register anything? Runs Fifix's real bootstrap against a small fake Metro.
 *
 * This is the check that was missing when 0.1.3, 0.4 and every build before them shipped with Settings showing no
 * Fifix entry: module 120 (React Native's initializer) had been left out of the hooked-module list, so the wrapper
 * that flips `environmentReady` never ran. Every other hook then waited forever in `deferred` - the app booted,
 * patched, verified and looked healthy while no hook did anything at all. Nothing in the test suite asked the
 * question "did any hook run?", so nothing noticed.
 *
 * Two assertions:
 *   1. with React Native's initializer (120) as Discord runs it, the settings registry ends up with Fifix nodes;
 *   2. without it, nothing registers - which is the failure this file exists to catch.
 *
 * Run: node tests/runtime_registration.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const runtime = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8')
  .replace('/*__FEATURES__*/{}', '{hideAnything:true}');

/** A Metro small enough to be honest: __d defines, __r requires once, factories get (global, require, importDefault, importAll, module). */
async function run({ withInitializer }) {
  const defs = {}, cache = {};
  const registry = { ACCOUNT: { IconComponent: null }, APPEARANCE: {} };
  const g = globalThis;
  g.__d = (factory, id) => { defs[id] = factory; };
  g.__r = id => {
    if (cache[id]) return cache[id].exports;
    const factory = defs[id];
    if (!factory) return undefined;
    const module = { exports: {} };
    cache[id] = module;
    factory.call(g, g, id => g.__r(id), id => g.__r(id), id => g.__r(id), module);
    return module.exports;
  };
  g.__DEV__ = false;
  new Function(runtime)();
  // Discord defines every module up front through __d, then requires what it needs.
  // React Native (17) and React (19): the runtime binds `RN` and `React` from these, and every settings page needs them.
  const RN = { View: {}, Text: {}, Modal: {}, Clipboard: { setString() {} } };
  g.__d((global, req, imp, impAll, module) => { module.exports = RN; }, 17);
  g.__d((global, req, imp, impAll, module) => { module.exports = { createElement() {}, useState() {}, useEffect() {}, Fragment: 'f' }; }, 19);
  // NativeFileModule (1149 on 355.10): without it `files` is null and storage, the crash screen and Export logs break.
  const nativeFiles = { default: { getConstants() { return { DocumentsDirPath: '/tmp/docs' }; },
    getSize() { return Promise.resolve(0); }, readFile() { return Promise.resolve('{"noDelete":true}'); },
    fileExists() { return Promise.resolve(true); },
    writeFile() { return Promise.resolve(); }, clearFolder() { return Promise.resolve(); } } };
  g.__d((global, req, imp, impAll, module) => { module.exports = nativeFiles; }, 1149);
  if (withInitializer) g.__d((global, req, imp, impAll, module) => { module.exports = { default() { return 'rn'; } }; }, 120);
  g.__d((global, req, imp, impAll, module) => { module.exports = { SETTING_RENDERER_CONFIG: registry }; }, 17062);
  g.__d((global, req, imp, impAll, module) => { module.exports = { SettingsList: { list: true } }; }, 17216);
  if (withInitializer) g.__r(120).default();                    // Discord's startup calls RN's initializer
  g.__r(1149);                                                  // ... and needs NativeFileModule early
  // A database-backed module library returns promises; give the microtask queue a turn so status.storage settles.
  const done = () => new Promise(resolve => setImmediate(resolve));
  await done();
  const config = g.__r(17062).SETTING_RENDERER_CONFIG;          // the Settings screen reads this module
  const nodes = Object.keys(config || {}).filter(key => key.startsWith('FIFIX'));
  const status = (g.__fifixPatches && g.__fifixPatches.status) || {};
  const storage = typeof status.storage === 'string' ? status.storage : '';
  delete g.__d; delete g.__r;
  const hooks = (g.__fifixPatches && g.__fifixPatches.patchHits) ? Object.keys(g.__fifixPatches.patchHits).length : 0;
  return { nodes, menu: !!status.menu, storage, hooks };
}

const problems = [];
(async () => {
const good = await run({ withInitializer: true });
if (good.nodes.length === 0) problems.push('no Fifix node reached SETTING_RENDERER_CONFIG even with RN initializer 120 present');
if (!good.nodes.includes('FIFIX_GENERAL')) problems.push('FIFIX_GENERAL (the settings section root) is missing');
if (!good.menu) problems.push('status.menu never turned true, so Fifix believes it has no menu');
// Storage is the other silent killer: it stays "waiting" unless NativeFileModule (1149) was instrumented, and with it
// the crash screen preview, Export logs and every settings write fail with nothing in the log.
if (good.storage !== 'ready') problems.push(`storage did not come up (status.storage = "${good.storage}"): NativeFileModule (1149) is not being picked up, so the crash screen, Export logs and every saved setting fail`);
if (!good.nodes.includes('FIFIX_HIDEANYTHING')) problems.push('a plain on-by-default feature did not get a settings row: the registry hook is not running the feature list');

// The regression guard: without module 120 nothing should register, which is exactly how the bug shipped.
const broken = await run({ withInitializer: false });
if (broken.nodes.length !== 0) problems.push('expected no registration without module 120, control run was not isolated');

if (problems.length) {
  console.error('runtime registration FAILED:\n  ' + problems.join('\n  '));
  process.exit(1);
}
console.log(`runtime registration OK: ${good.nodes.length} Fifix nodes registered (incl. ${good.nodes.filter(n=>n.startsWith('FIFIX_')).length} feature rows), status.menu true, storage "${good.storage}", ${good.hooks} feature switches wired ` +
  `(control run without RN initializer: ${broken.nodes.length}, the bug this guards)`);
process.exit(0);   // the runtime leaves timers behind; the check is done
})();
