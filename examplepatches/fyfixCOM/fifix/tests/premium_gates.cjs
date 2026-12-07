#!/usr/bin/env node
/**
 * Every Nitro gate a switch opens must answer "yes" for the signed-in user and for nobody else.
 *
 * Fifix relaxes Discord's own capability checks (canUseEmojisEverywhere, canUsePremiumAppIcons, canUseClientThemes,
 * canStreamQuality, canUseSoundboardEverywhere, isSpotifyPremium, ...) instead of rewriting the screens that read them.
 * Two ways that can be wrong, and both happened:
 *
 *   * the caller is the signed-in user but the check still says no - the switch is on and nothing opens;
 *   * the caller is somebody else (or the argument is missing) and the check says yes - a capability reported for an
 *     account that does not have it, which is exactly what a Nitro gate must never do.
 *
 * This plays Discord: a UserStore with you and a friend, PremiumPerkGates with every gate false, then asks each gate
 * the three ways Discord asks it (your user object, no argument, the other user's id).
 *
 * Run: node tests/premium_gates.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const source = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8');

const ME = { id: '111111111111111111', premiumType: 0 };
const FRIEND = { id: '222222222222222222', premiumType: 0 };
const GATED = ['canUseEmojisEverywhere', 'canUseAnimatedEmojis', 'canUsePremiumAppIcons', 'canUseClientThemes',
  'canStreamQuality', 'canUseSoundboardEverywhere'];

const problems = [];

async function boot(features) {
  const runtime = source.replace('/*__FEATURES__*/{}', JSON.stringify(features));
  const g = globalThis;
  const defs = {}, cache = {};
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
  define(1149, { default: { getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
    getSize: () => Promise.resolve(0), fileExists: () => Promise.resolve(true),
    readFile: () => Promise.resolve(JSON.stringify(features)), writeFile: () => Promise.resolve(),
    clearFolder: () => Promise.resolve() } });
  define(19, { createElement: () => null, useState: v => [v, () => {}], useEffect: () => {}, useMemo: f => f(),
    useCallback: f => f, memo: f => f });
  define(17, { View: 'View', Text: 'Text' });
  // 1388: UserStore. getCurrentUser() is who the gates are asked about.
  define(1388, { default: { getCurrentUser: () => ME, getUser: id => (id === ME.id ? ME : id === FRIEND.id ? FRIEND : null) } });
  // 10081: PremiumPerkGates. Every gate answers Discord's real answer: no, nobody owns anything.
  const gates = { default: {} };
  GATED.forEach(key => { gates.default[key] = () => false; });
  define(10081, gates);
  g.__r(1149);
  g.__r(1388);
  // The settings file lands off a promise: let it before anything is asked.
  await new Promise(resolve => setTimeout(resolve, 60));
  return { g, gate: g.__r(10081).default };
}

(async () => {
  // ---------- 1. Every switch on: yes for you, no for anyone else ----------
  {
    // The sub-options are the switches inside each feature (Free Nitro has emojis, stickers and links), so a gate is
    // only supposed to open when the feature AND its option are on - exactly like the settings page.
    const { gate } = await boot({ freeNitro: true, emojis: true, stickers: true, hyperlinks: true, appIcons: true,
      nitroThemes: true, unlockStreamQuality: true, unlockSoundboard: true, unlockSpotifyFree: true });
    const cases = [
      ['canUseEmojisEverywhere', 'freeNitro'], ['canUseAnimatedEmojis', 'freeNitro'],
      ['canUsePremiumAppIcons', 'appIcons'], ['canUseClientThemes', 'nitroThemes'],
      ['canStreamQuality', 'unlockStreamQuality'], ['canUseSoundboardEverywhere', 'unlockSoundboard']
    ];
    for (const [key, feature] of cases) {
      if (typeof gate[key] !== 'function') { problems.push(`1 ${key}: the gate disappeared`); continue; }
      if (gate[key](ME) !== true) problems.push(`1 ${key}: still says no for the signed-in user (${feature} is on)`);
      if (gate[key]() !== true) problems.push(`1 ${key}: still says no when asked with no user`);
      if (gate[key](FRIEND) !== false) problems.push(`1 ${key}: says yes for somebody else`);
      if (gate[key](FRIEND.id) !== false) problems.push(`1 ${key}: says yes for somebody else's id`);
    }
  }

  // ---------- 2. Every switch off: Discord's own answers, byte for byte ----------
  {
    const { gate } = await boot({});
    for (const key of GATED) {
      if (gate[key](ME) !== false) problems.push(`2 ${key}: opened with the switch off`);
      if (gate[key]() !== false) problems.push(`2 ${key}: opened with no user and the switch off`);
    }
  }
})().then(() => {
  if (problems.length) {
    console.error('premium gates FAILED:\n  ' + problems.join('\n  '));
    process.exit(1);
  }
  console.log('premium gates OK: opened for the signed-in user (with and without an argument), never for anyone else, '
    + 'and untouched while the switches are off');
  process.exit(0);
});
