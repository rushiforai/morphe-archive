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
const APEX_CONFIG = { enabled: false, canSet: false, canView: false };
const ME_PERKS = { tag: 'me-perks' };
const FRIEND_PERKS = { tag: 'friend-perks' };
const ME = { id: '111111111111111111', premiumType: 0, perks: ME_PERKS };
const FRIEND = { id: '222222222222222222', premiumType: 0, perks: FRIEND_PERKS };
const PERK_TYPING = 42;
const PERK_OTHER = 99;

async function boot(features, opts = {}) {
  const runtime = source.replace('/*__FEATURES__*/{}', JSON.stringify(features));
  const defs = {}, cache = {}, g = globalThis;
  delete g.__fifixPatches;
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
    readFile: () => Promise.resolve(JSON.stringify(Object.assign({}, features, opts.saved || {}))), writeFile: () => Promise.resolve(),
    clearFolder: () => Promise.resolve() } });
  define(19, { createElement: () => null, useState: v => [v, () => {}], useEffect: () => {}, useMemo: f => f(),
    useCallback: f => f, memo: f => f });
  define(17, { View: 'View', Text: 'Text' });
  define(1388, { default: { getCurrentUser: () => ME, getUser: id => (id === ME.id ? ME : id === FRIEND.id ? FRIEND : null) } });
  define(1401, { Perk: { CUSTOM_TYPING_INDICATOR: PERK_TYPING, APP_ICONS: PERK_OTHER } });
  define(1394, { hasPerk: () => false, hasUnrestrictedPerk: () => false });
  define(10082, { canUserUse: () => false });
  define(10081, { canUsePremiumProfileCustomization: () => false });
  const hookCalls = { useTier2: 0, useSub: 0, useAnim: 0 };
  define(2110, { isPremium: () => false, isPremiumAtLeast: () => false, isPremiumExactly: () => false,
    default: { isPremium: () => false, isPremiumAtLeast: () => false, isPremiumExactly: () => false } });
  define(2174, { TIER_0: 3, TIER_1: 1, TIER_2: 2, isPremium: () => false, isPremiumAtLeast: () => false, isPremiumExactly: () => false,
    hasPremiumSubscriptionToDisplay: () => false,
    useHasPremiumSubscriptionToDisplay: () => { hookCalls.useSub++; return false; },
    useHasTier2Premium: () => { hookCalls.useTier2++; return false; },
    isNitroLockedState: () => true });
  define(14596, { default: () => { hookCalls.useAnim++; return false; } });
  define(16619, { default: () => null });
  const cfg = opts.config || CUSTOM_CONFIG;
  // 14579: the custom-indicator experiment. The perk-locked answers are what Fifix relaxes.
  define(14579, {
    useCustomTypingIndicatorConfig: () => cfg,
    getCustomTypingIndicatorConfig: () => cfg,
    CustomTypingIndicatorExperiment: {
      useConfig: () => cfg,
      getConfig: () => cfg,
      canSet: () => false,
    },
  });
  define(17982, {
    useCustomTypingIndicatorNewPresetsConfig: () => ({ enabled: false }),
    CustomTypingIndicatorNewPresetsExperiment: { useConfig: () => ({ enabled: false }), getConfig: () => ({ enabled: false }) },
  });
  // 14581: what the editor/composer reads back for the current user.
  define(14581, {
    useCurrentCustomTypingIndicatorConfig: () => cfg,
    getViewableCustomTypingIndicatorConfig: u => (g.__r(2110).isPremium(u, 2) ? { visible: true } : null),
  });
  define(17981, { default: { usePredicate: () => false, useTrailingDecoration: () => g.__r(2174).isNitroLockedState() } });
  define(17985, { default: ({ shouldThrow } = {}) => {
    if (shouldThrow) throw new Error('boom');
    return {
      isPrem2110: g.__r(2110).isPremium(ME, 2),
      isPremFriend: g.__r(2110).isPremium(FRIEND, 2),
      atLeast: g.__r(2110).isPremiumAtLeast(0, 2),
      exactTier2: g.__r(2110).isPremiumExactly(ME, 2),
      exactTier0: g.__r(2110).isPremiumExactly(ME, 3),
      exactFriend: g.__r(2110).isPremiumExactly(FRIEND, 2),
      exact2174Tier2: g.__r(2174).isPremiumExactly(ME, 2),
      exact2174Tier1: g.__r(2174).isPremiumExactly(ME, 1),
      hasSubMe: g.__r(2174).hasPremiumSubscriptionToDisplay(ME),
      hasSubFriend: g.__r(2174).hasPremiumSubscriptionToDisplay(FRIEND),
      useHasSub: g.__r(2174).useHasPremiumSubscriptionToDisplay(),
      tier2: g.__r(2174).useHasTier2Premium(),
      locked: g.__r(2174).isNitroLockedState(),
      animEmoji: g.__r(14596).default(),
      profGate: g.__r(10081).canUsePremiumProfileCustomization(ME),
    };
  } });
  for (const sheetId of [14584, 17986, 17987, 17988]) {
    define(sheetId, { default: () => ({
      tier2: g.__r(2174).useHasTier2Premium(),
      exact2: g.__r(2110).isPremiumExactly(ME, 2),
      locked: g.__r(2174).isNitroLockedState(),
      anim: g.__r(14596).default(),
    }) });
  }
  g.__hookCalls = hookCalls;
  g.__r(1149);
  g.__r(1388);
  g.__r(1401);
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
  // 3b. ProductCatalog (#10082) & PerksStateUtils (#1394): unlocked for ME only, never FRIEND or other perks.
  const cat = g.__r(10082);
  if (cat.canUserUse(PERK_TYPING, ME) !== true) problems.push('3b 10082: canUserUse still false for viewer');
  if (cat.canUserUse(PERK_TYPING) !== true) problems.push('3b 10082: canUserUse still false with omitted viewer');
  if (cat.canUserUse(PERK_TYPING, FRIEND) !== false) problems.push('3b 10082: canUserUse leaked to another user');
  if (cat.canUserUse(PERK_OTHER, ME) !== false) problems.push('3b 10082: canUserUse leaked to another perk');
  const perks = g.__r(1394);
  if (perks.hasPerk(ME, PERK_TYPING) !== true) problems.push('3b 1394: hasPerk(ME) still false');
  if (perks.hasPerk(ME_PERKS, PERK_TYPING) !== true) problems.push('3b 1394: hasPerk(ME.perks) still false');
  if (perks.hasUnrestrictedPerk(ME_PERKS, PERK_TYPING) !== true) problems.push('3b 1394: hasUnrestrictedPerk(ME.perks) still false');
  if (perks.hasPerk(FRIEND, PERK_TYPING) !== false) problems.push('3b 1394: hasPerk leaked to FRIEND');
  if (perks.hasPerk(FRIEND_PERKS, PERK_TYPING) !== false) problems.push('3b 1394: hasPerk leaked to FRIEND.perks');
  if (perks.hasPerk(ME, PERK_OTHER) !== false) problems.push('3b 1394: hasPerk leaked to another perk');
  // 3c. New presets experiment (#17982) unlocked.
  if (g.__r(17982).useCustomTypingIndicatorNewPresetsConfig().enabled !== true) problems.push('3c 17982: new presets stay disabled');
  if (g.__r(17982).CustomTypingIndicatorNewPresetsExperiment.getConfig().enabled !== true) problems.push('3c 17982: experiment.getConfig stays disabled');
  // 3d. Setting visibility (#17981) & scoped Tier-2 checks inside EditScreen (#17985) ONLY.
  if (g.__r(17981).default.usePredicate() !== true) problems.push('3d 17981: TypingIndicatorSetting predicate stayed hidden');
  if (g.__r(17981).default.useTrailingDecoration() !== false) problems.push('3d 17981: trailing decoration stayed locked');
  if (g.__r(2110).isPremium(ME, 2) !== false) problems.push('3d 2110: isPremium leaked outside typing indicator screen');
  if (g.__r(2174).useHasTier2Premium() !== false) problems.push('3d 2174: useHasTier2Premium leaked outside typing indicator screen');
  if (g.__r(10081).canUsePremiumProfileCustomization(ME) !== false) problems.push('3d 10081: profile gate leaked outside typing indicator screen');
  const rendered = g.__r(17985).default();
  if (!rendered.isPrem2110 || rendered.isPremFriend || !rendered.atLeast || !rendered.tier2 || rendered.locked || !rendered.profGate)
    problems.push('3d 17985: scoped editor gates wrong: ' + JSON.stringify(rendered));
  try { g.__r(17985).default({ shouldThrow: true }); } catch (_) {}
  if (g.__r(2110).isPremium(ME, 2) !== false) problems.push('3d 17985: throwing render leaked typingIndicatorScope');
  // 3e. getViewableCustomTypingIndicatorConfig scoped to viewer only.
  if (!g.__r(14581).getViewableCustomTypingIndicatorConfig(ME)) problems.push('3e 14581: viewable config stayed null for viewer');
  if (g.__r(14581).getViewableCustomTypingIndicatorConfig(FRIEND) !== null) problems.push('3e 14581: viewable config leaked to FRIEND');
  if (!g.__fifixPatches.patchHits.typingIndicatorUnlock) problems.push('the feature never reported a hit');
  // A hook that throws is answered with Discord's stock value by the guard, so the page looks fine and the perk stays
  // shut: the exact shape that shipped with 0.1.1 (userStore.getCurrentUser was not a function). No gate may throw.
  const errors = [...(g.__fifixPatches.hookErrors || new Map()).entries()];
  if (errors.length) problems.push('5 guard: a hook threw instead of answering (' + errors.map(([tag, e]) => tag + ': ' + e.last).join('; ') + ')');

  // 3g. Extended Tier-2 gates (isPremiumExactly, hasPremiumSubscriptionToDisplay, useHasPremiumSubscriptionToDisplay, #14596) + child editor sheets
  const snap = g.__r(17985).default();
  if (snap.exactTier2 !== true || snap.exactTier0 !== false || snap.exactFriend !== false)
    problems.push('3g 2110.isPremiumExactly wrong: ' + JSON.stringify(snap));
  if (snap.exact2174Tier2 !== true || snap.exact2174Tier1 !== false)
    problems.push('3g 2174.isPremiumExactly wrong: ' + JSON.stringify(snap));
  if (snap.hasSubMe !== true || snap.hasSubFriend !== false || snap.useHasSub !== true || snap.animEmoji !== true)
    problems.push('3g 2174 sub / 14596 anim wrong: ' + JSON.stringify(snap));
  if (!(g.__hookCalls.useTier2 > 0 && g.__hookCalls.useSub > 0 && g.__hookCalls.useAnim > 0))
    problems.push('3g Rules of Hooks: orig hook was skipped before return');
  for (const sheetId of [14584, 17986, 17987, 17988]) {
    const s = g.__r(sheetId).default();
    if (!s.tier2 || !s.exact2 || s.locked !== false || !s.anim)
      problems.push(`3g sheet #${sheetId} stayed locked: ` + JSON.stringify(s));
  }
  // Outside scoped render, extended gates stay untouched (zero global Nitro leak)
  if (g.__r(2110).isPremiumExactly(ME, 2) !== false) problems.push('3g leak: 2110.isPremiumExactly leaked outside scope');
  if (g.__r(2174).isPremiumExactly(ME, 2) !== false) problems.push('3g leak: 2174.isPremiumExactly leaked outside scope');
  if (g.__r(2174).hasPremiumSubscriptionToDisplay(ME) !== false) problems.push('3g leak: hasPremiumSubscriptionToDisplay leaked outside scope');
  if (g.__r(2174).useHasPremiumSubscriptionToDisplay() !== false) problems.push('3g leak: useHasPremiumSubscriptionToDisplay leaked outside scope');
  if (g.__r(14596).default() !== false) problems.push('3g leak: 14596 useCanPlayAnimatedEmoji leaked outside scope');
}

// ---------- 3f. Apex {enabled:false} + reduceAnimationsTyping=true must NOT lock typingIndicatorUnlock ----------
{
  const g = await boot({ typingIndicatorUnlock: true, reduceAnimations: true }, {
    config: APEX_CONFIG,
    saved: { typingIndicatorUnlock: true, reduceAnimations: true, reduceAnimationsTyping: true },
  });
  const cfg = g.__r(14579).useCustomTypingIndicatorConfig();
  if (cfg.enabled !== true || cfg.canSet !== true || cfg.canView !== true)
    problems.push('3f apex+reduceAnimations: config stayed locked: ' + JSON.stringify(cfg));
  const got = g.__r(14579).getCustomTypingIndicatorConfig();
  if (got.enabled !== true || got.canSet !== true)
    problems.push('3f apex+reduceAnimations: getCustomTypingIndicatorConfig stayed locked');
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
  if (g.__r(10082).canUserUse(PERK_TYPING, ME) !== false) problems.push('4 off: 10082 opened with the switch off');
  if (g.__r(1394).hasPerk(ME, PERK_TYPING) !== false) problems.push('4 off: 1394 opened with the switch off');
  if (g.__r(17982).useCustomTypingIndicatorNewPresetsConfig().enabled !== false) problems.push('4 off: 17982 opened with the switch off');
  if (g.__r(17981).default.usePredicate() !== false) problems.push('4 off: 17981 opened with the switch off');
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
