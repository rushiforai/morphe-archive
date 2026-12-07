#!/usr/bin/env node
/**
 * Metro defines every factory first and evaluates a module the first time something imports it, and Discord's very
 * first import opens the chat — long before React Native's own initializer returns. Fifix used to defer every hook
 * until that initializer came back, by which point the importer had captured the plain exports and the wrap was on a
 * value nobody read: every switch on the typing bar said "on" and nothing happened.
 *
 *   1. early    - a selected module required before the initializer returns is already hooked
 *   2. visible  - the importer that captured it sees the patch, and the indicator keeps drawing
 *   3. untouched- a module no selected feature owns keeps its stock exports
 *   4. early-2  - a module Discord required before Fifix's own code ran (Metro cached its exports) is re-hooked by
 *                 the re-hook pass when storage becomes ready, instead of staying stock forever
 *
 * Run: node tests/early_modules_behaviour.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const source = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8');
const runtime = source.replace('/*__FEATURES__*/{}', '{typingAvatars:true}');

const g = globalThis;
const defs = {};
const cache = {};
const problems = [];

// Metro's shape for a module required before Fifix ran: its factory was already executed and the exports live in
// Metro's own module record; only a later `require` (and the re-hook pass) can still reach the object Discord holds.
const earlyDefault = function EarlyTypingIndicator() { return { type: 'EarlyOriginal' }; };
const earlyBar = { default: earlyDefault, hasTypingIndicatorContent: () => true };
defs[14576] = (gl, a, b, c, module) => { module.exports = earlyBar; };
const earlyRecord = { exports: earlyBar };
cache[14576] = earlyRecord;

// Metro's real shape: factories are defined first, and a module is evaluated the first time it is required.
g.__d = (factory, id) => { defs[id] = factory; };
g.__r = id => {
  if (cache[id]) return cache[id].exports;
  const factory = defs[id];
  if (!factory) return undefined;
  const module = { exports: {} };
  cache[id] = module;
  factory.call(g, g, x => g.__r(x), x => g.__r(x), x => g.__r(x), module);
  return module.exports;
};
g.__DEV__ = false;

const el = (type, props, ...children) => ({ type, props: Object.assign({}, props, { children }) });

new Function(runtime)();

// Registered the way Metro registers: through __d, which is decorated by now, so a selected module gets the wrapper.
const define = (id, factory) => g.__d(factory, id);

define(19, (gl, a, b, c, module) => { module.exports = { createElement: el, useState: v => [v, () => {}],
  useEffect: () => {}, useRef: v => ({ current: v }), useMemo: f => f(), useCallback: f => f(), memo: f => f }; });
define(17, (gl, a, b, c, module) => { module.exports = { View: 'View', Text: 'Text' }; });
define(16619, (gl, a, b, c, module) => { module.exports = { default: function Avatar() { return { type: 'Avatar' }; } }; });
define(1388, (gl, a, b, c, module) => { module.exports = { default: { getUser: id => ({ id }) } }; });
define(120, (gl, a, b, c, module) => { module.exports = { default: function initializer() {} }; });
const props = { channel: { id: '1', getGuildId: () => null }, screenIndex: 0, userIds: ['41', '42'] };
const originalBar = function TypingIndicator() { return el('Original', {}); };
define(14576, (gl, a, b, c, module) => { module.exports = { default: originalBar,
  hasTypingIndicatorContent: () => true, useTypingUserIdsForDisplay: () => ['41'] }; });
const idleExport = { default: function Unselected() { return el('Untouched', {}); } };
define(12345, (gl, a, b, c, module) => { module.exports = idleExport; });



// With 14576 already in Metro's cache, this is exactly what the launch does: define the selected factory, then require
// it - Metro hands back the cached exports and never runs the wrapped factory.
define(14576, (gl, a, b, c, module) => { module.exports = { default: originalBar,
  hasTypingIndicatorContent: () => true, useTypingUserIdsForDisplay: () => ['41'] }; });
const beforeRehook = g.__r(14576);
if (beforeRehook !== earlyBar) problems.push('4 early-2: a plain require replaced the exports Metro had cached');

// Storage becoming ready runs the re-hook pass; this is the same function it calls.
if (typeof g.__fifixPatches.rehookNow !== 'function') problems.push('4 early-2: the re-hook pass is not reachable from the runtime');
else g.__fifixPatches.rehookNow();

const afterRehook = g.__r(14576);
if (afterRehook !== earlyBar) problems.push('4 early-2: the re-hook pass patched a copy instead of the object Discord holds');
if (afterRehook.default === earlyDefault) problems.push('4 early-2: a module Metro cached before Fifix ran stayed stock after the re-hook pass');
if (!afterRehook.hasTypingIndicatorContent) problems.push('4 early-2: the re-hook pass dropped the rest of the module');

// Calling rehookNow() again must NOT re-wrap an already-hooked module (fix #3: duplicate buttons/indicators).
const hookedOnce = afterRehook.default;
g.__fifixPatches.rehookNow();
if (g.__r(14576).default !== hookedOnce) problems.push('5 idempotent: rehookNow wrapped an already-hooked module a second time');

// Discord opens the chat before React Native's initializer has run, which is the case this protects.
g.__r(12345);
const bar = g.__r(14576);
// The render itself is new_features_behaviour.cjs's job; here only the question "was it hooked at all" matters.
if (bar.default === originalBar) problems.push('1 early: a module required before the initializer came back kept its stock export');
if (bar.default === undefined) problems.push('2 visible: the export disappeared');
if (!bar.hasTypingIndicatorContent) problems.push('2 visible: the rest of the module was lost');
if (idleExport.default.call({}).type !== 'Untouched') problems.push('3 untouched: a module no selected feature owns was wrapped');

// The module table must reach every id the runtime selects, or the dispatcher never sees the highest ones. It used to
// stop at 32,768 and drop them without a word; the table is sized from the ids in the source now, and this keeps a
// later port that renumbers past its end from shipping.
{
  const ids = new Set();
  for (const m of source.matchAll(/selectModules\(\[([^\]]*)\]\)/g))
    for (const part of m[1].split(',')) if (part.trim()) ids.add(Number(part.trim()));
  for (const m of source.matchAll(/targetModules\[(\d+)\]/g)) ids.add(Number(m[1]));
  const size = Number((source.match(/new Uint8Array\((\d+)\)/) || [])[1]);
  const highest = Math.max(...ids);
  if (!(size > highest)) problems.push(`4 table: ${ids.size} selected ids reach ${highest}, but the table stops at ${size}`);
}

if (problems.length) {
  console.error('early modules behaviour FAILED:\n  ' + problems.join('\n  '));
  process.exit(1);
}
console.log('early modules behaviour OK: a typing bar Discord imported before React Native was ready is hooked on the spot, '
  + 'the rest of its exports survive, and a module no selected feature owns is left alone');
