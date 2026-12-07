#!/usr/bin/env node
/**
 * Discord's custom typing indicator (the emoji, animation and text style) sits behind a Nitro perk: the experiment
 * reports `canSet: false` and the editor never lets you pick anything. Fifix unlocks the editor by relaxing those
 * answers, and leaves every other field of the config alone.
 *
 *   1. relaxed   - the config the bar reads comes back with canSet/canView true, the chosen emoji untouched
 *   2. editor    - the experiment object's own useConfig/getConfig/canSet agree, so the entry appears
 *   3. current   - the module the composer/editor reads (14581) is relaxed too
 *   4. off       - with the switch off, Discord's own answer comes back unchanged
 *   5. guard     - no hook threw: a throwing hook is silently answered with Discord's stock value, which is how the
 *                  perk stayed shut while every switch said it was on
 *
 * Run: node tests/typing_indicator_unlock.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const source = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8');

const problems = [];
const CUSTOM_CONFIG = { canSet: false, canView: false, emojiId: '118', emojiName: 'blob', animationType: 2, text: 'is typing' };

async function boot(features) {
  const runtime = source.replace('/*__FEATURES__*/{}', JSON.stringify(features));
  const defs = {}, cache = {}, g = globalThis;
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
  new Function(runtime)();

  const define = (id, exports) => g.__d((gl, req, imp, impAll, module) => { module.exports = exports; }, id);
  // The saved settings file: `enabled()` reads Discord's stored choice, not the compiled-in default.
  define(1149, { default: { getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
    getSize: () => Promise.resolve(0), fileExists: () => Promise.resolve(true),
    readFile: () => Promise.resolve(JSON.stringify(features)), writeFile: () => Promise.resolve(),
    clearFolder: () => Promise.resolve() } });
  define(19, { createElement: () => null, useState: v => [v, () => {}], useEffect: () => {}, useMemo: f => f(),
    useCallback: f => f, memo: f => f });
  define(17, { View: 'View', Text: 'Text' });
  define(1388, { default: { getUser: () => null } });
  define(16619, { default: () => null });
  // 14579: the custom-indicator experiment. The perk-locked answers are what Fifix relaxes.
  define(14579, {
    useCustomTypingIndicatorConfig: () => CUSTOM_CONFIG,
    getCustomTypingIndicatorConfig: () => CUSTOM_CONFIG,
    CustomTypingIndicatorExperiment: {
      useConfig: () => CUSTOM_CONFIG,
      getConfig: () => CUSTOM_CONFIG,
      canSet: () => false,
    },
  });
  // 14581: what the editor/composer reads back for the current user.
  define(14581, { useCurrentCustomTypingIndicatorConfig: () => CUSTOM_CONFIG });
  g.__r(1149);
  // The settings file is read off a promise: let it land before any hook is asked anything.
  await new Promise(resolve => setTimeout(resolve, 60));
  return g;
}

(async () => {
// ---------- 1-3. Switch on: every path the editor and the bar use answers "you can set this" ----------
{
  const g = await boot({ typingIndicatorUnlock: true });
  const m14579 = g.__r(14579);
  const unlocked = m14579.useCustomTypingIndicatorConfig();
  if (unlocked.canSet !== true || unlocked.canView !== true) problems.push('1 relaxed: useCustomTypingIndicatorConfig still says the perk is missing');
  if (unlocked.emojiId !== '118' || unlocked.animationType !== 2) problems.push('1 relaxed: the chosen emoji or animation was lost');
  const got = m14579.getCustomTypingIndicatorConfig();
  if (got.canSet !== true) problems.push('1 relaxed: the plain getter still says the perk is missing');
  const experiment = m14579.CustomTypingIndicatorExperiment;
  if (!experiment) problems.push('2 editor: the experiment object is gone');
  else {
    if (experiment.useConfig().canSet !== true) problems.push('2 editor: useConfig on the experiment still hides the editor');
    if (experiment.getConfig().canSet !== true) problems.push('2 editor: getConfig on the experiment still hides the editor');
    if (experiment.canSet() !== true) problems.push('2 editor: the perk check still says no');
  }
  const current = g.__r(14581).useCurrentCustomTypingIndicatorConfig();
  if (current.canSet !== true || current.canView !== true) problems.push('3 current: 14581 still reports the perk as missing');
  if (!g.__fifixPatches.patchHits.typingIndicatorUnlock) problems.push('the feature never reported a hit');
  // A hook that throws is answered with Discord's stock value by the guard, so the page looks fine and the perk stays
  // shut: the exact shape that shipped with 0.1.1 (userStore.getCurrentUser was not a function). No gate may throw.
  const errors = [...(g.__fifixPatches.hookErrors || new Map()).entries()];
  if (errors.length) problems.push('5 guard: a hook threw instead of answering (' + errors.map(([tag, e]) => tag + ': ' + e.last).join('; ') + ')');
}

// ---------- 4. Switch off: Discord's own answers, byte for byte ----------
{
  const g = await boot({});
  // patchHits survives a reboot in the same process, so measure the difference rather than the total.
  const hits = g.__fifixPatches.patchHits.typingIndicatorUnlock || 0;
  const m14579 = g.__r(14579);
  if (m14579.useCustomTypingIndicatorConfig() !== CUSTOM_CONFIG) problems.push('4 off: the config was replaced with the switch off');
  if (m14579.CustomTypingIndicatorExperiment.canSet() !== false) problems.push('4 off: the perk check was unlocked with the switch off');
  if (g.__r(14581).useCurrentCustomTypingIndicatorConfig() !== CUSTOM_CONFIG) problems.push('4 off: 14581 was touched with the switch off');
  if ((g.__fifixPatches.patchHits.typingIndicatorUnlock || 0) !== hits) problems.push('4 off: a hit was reported with the switch off');
}

})().then(() => {
if (problems.length) {
  console.error('typing indicator unlock FAILED:\n  ' + problems.join('\n  '));
  process.exit(1);
}
console.log('typing indicator unlock OK: the editor and the bar both see canSet/canView, the chosen emoji and animation are '
  + 'untouched, and nothing changes while the switch is off');
process.exit(0);
});
