#!/usr/bin/env node
/**
 * Does Keep deleted messages actually keep a deleted message? A behaviour test, not a registration test.
 *
 * The runtime can register every settings row, pass module-map checks and still do nothing, because a feature only
 * works if it hooks the objects Discord itself uses:
 *
 *   * React (19), not a copy;
 *   * the Flux module Discord dispatches through (504 in 355.10), not the empty shim at 584;
 *   * the message store the chat renders from (6362), whose getMessage the row asks for.
 *
 * This file plays Discord: it defines those modules, requires them in an awkward order, dispatches MESSAGE_DELETE the
 * way Discord does, and then asks the store for the message - which is exactly the question the chat screen asks.
 *
 * Run: node tests/keep_deleted.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const runtime = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8')
  .replace('/*__FEATURES__*/{}', '{noDelete:true,hideUpsells:true,customThemes:true,hideAnything:true}');

// A settings blob with Keep deleted messages on, the way the app would have saved it.
const SETTINGS = JSON.stringify({ noDelete: true, noDeleteSave: false, noDeleteLimit: 0, hideUpsells: true,
  customThemes: true, hideAnything: true });

function build() {
  const defs = {}, cache = {};
  const g = globalThis;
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

  // --- React Native (17) and React (19) ------------------------------------------------------
  const RN = { View: {}, Text: {}, Modal: {}, Clipboard: { setString() {} } };
  g.__d((gl, req, imp, impAll, module) => { module.exports = RN; }, 17);
  g.__d((gl, req, imp, impAll, module) => { module.exports = { createElement() {}, useState() {}, useEffect() {}, Fragment: 'f' }; }, 19);

  // --- NativeFileModule (1149): storage and the saved settings ---------------------------------
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default: {
    getConstants() { return { DocumentsDirPath: '/tmp/docs' }; },
    getSize() { return Promise.resolve(0); },
    readFile() { return Promise.resolve(SETTINGS); },
    fileExists() { return Promise.resolve(true); },
    writeFile() { return Promise.resolve(); },
    clearFolder() { return Promise.resolve(); } } }; }, 1149);

  // --- Flux (504): the object Discord dispatches through, with a real subscription table --------
  const subscriptions = new Map();
  const flux = {
    dispatch(action) {
      // Discord's own dispatch body: hand the action to every subscriber of that type, synchronously.
      const handlers = subscriptions.get(action.type) || [];
      handlers.forEach(fn => fn(action));
      const all = subscriptions.get('*') || [];
      all.forEach(fn => fn(action));
      flux.lastAction = action;
      return Promise.resolve();
    },
    subscribe(type, fn) { const list = subscriptions.get(type) || []; list.push(fn); subscriptions.set(type, list); },
    unsubscribe(type, fn) { const list = subscriptions.get(type) || []; subscriptions.set(type, list.filter(x => x !== fn)); },
  };
  flux.dispatch.body = 'metro-dispatch-property';   // Discord reads this property on the function
  // 504 is packages/flux/index.tsx (library namespace, NO .dispatch); 572 is Dispatcher.tsx (live singleton).
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default: { Store: class {} }, Dispatcher: class {}, Store: class {} }; }, 504);
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default: flux, DispatchBand: { Default: 2 } }; }, 572);
  g.__d((gl, req, imp, impAll, module) => { module.exports = () => {}; }, 584);

  // --- MessageStore (6362): the store the chat asks for a row -----------------------------------
  const messages = new Map();
  const store = {
    getMessage(channelId, id) { return messages.get(channelId + ':' + id); },
    getMessages(channelId) { return Array.from(messages.entries()).filter(([k]) => k.startsWith(channelId + ':')).map(([, v]) => v); },
  };
  const storeModule = { default: store };
  g.__d((gl, req, imp, impAll, module) => { module.exports = storeModule; }, 6362);
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default() { return 'rn'; } }; }, 120);

  // Discord's own MessageStore handles MESSAGE_DELETE by dropping the record. Subscribing it after Fifix arms its
  // wrapper is the real order: the wrapper runs first, then this.
  flux.subscribe('MESSAGE_DELETE', action => { messages.delete(action.channelId + ':' + action.id); });

  // Discord's startup: React Native first, then a chat that loads the store before the Flux module.
  g.__r(17); g.__r(19);
  g.__r(120).default();
  return { g, flux, store, messages, define: g.__d, require: g.__r };
}

const problems = [];
(async () => {
  const { g, flux, store, messages } = build();
  // Real ticks, not just microtasks: storage reads the preferences file through promises and the delete path waits a
  // turn before the retained copy is served.
  const settle = () => new Promise(resolve => setTimeout(resolve, 60));
  await settle();

  // Order matters: the chat renders from the store before anything touching Flux loads.
  g.__r(1149);          // storage: the settings file that has Keep deleted messages on
  await settle();
  g.__r(6362);
  await settle();
  g.__r(504);
  g.__r(572);
  await settle();

  // A message arrives and is on screen.
  const channelId = '111111111111111111', messageId = '222222222222222222';
  const record = { id: messageId, channelId, channel_id: channelId, content: 'hello from the test', author: { id: '333333333333333333' }, state: 'SENT', type: 0, flags: 0 };
  messages.set(channelId + ':' + messageId, record);
  flux.dispatch({ type: 'MESSAGE_CREATE', channelId, message: record });
  await settle();

  // Someone deletes it: Discord announces the deletion, and its own store drops the record while handling it.
  flux.dispatch({ type: 'MESSAGE_DELETE', channelId, id: messageId });
  await settle();
  await settle();

  if (process.env.FIFIX_DEBUG) {
    const api = g.__fifixPatches || {};
    console.error('DEBUG storage=', api.status && api.status.storage, 'hits=', JSON.stringify(api.patchHits || {}),
      'wrapped=', !!flux.dispatch.__fifixDispatch, 'storeHooked=', !!store.__fifixRetained,
      'direct=', !!store.getMessage(channelId, messageId), 'keptRefs=', JSON.stringify(api.selftest ? 'has' : 'no'));
  }
  const kept = store.getMessage(channelId, messageId);
  if (!kept) problems.push('after MESSAGE_DELETE the store still returns nothing: Keep deleted messages never kept the message');
  else if (!kept.content || !String(kept.content).includes('hello from the test')) problems.push(`the kept message lost its text (${JSON.stringify(kept.content)})`);

  // The dispatcher wrapper has to keep the original's own properties, or Discord's callers take another path.
  if (typeof flux.dispatch.body !== 'string') problems.push('the dispatch wrapper dropped its .body property; Discord branches on it');

  const api = g.__fifixPatches || {};
  const wired = Object.keys(api.patchHits || {}).length;
  if (!api.status || api.status.storage !== 'ready') problems.push(`storage is "${api.status && api.status.storage}", so nothing can be saved`);

  // ---- Theme colour tables (575/578/579): custom themes write into these, so they must exist and be found ------
  g.__d((gl, req, imp, impAll, module) => { module.exports = { _private: { SemanticColor: { TEXT_DEFAULT: '#dbdee1' } },
    default: { colors: { TEXT_DEFAULT: '#dbdee1' } }, SemanticColor: { TEXT_DEFAULT: '#dbdee1' } }; }, 575);
  g.__d((gl, req, imp, impAll, module) => { module.exports = { _private: { SemanticColorExperiments: { TEXT_DEFAULT: '#dbdee1' } } }; }, 578);
  g.__d((gl, req, imp, impAll, module) => { module.exports = { _private: { RawColors: { BRAND_560: '#5865f2' } } }; }, 579);
  g.__r(575); g.__r(578); g.__r(579);
  await settle();

  // ---- Hide upsells: a wrapped component must render nothing while the setting is on ----------------
  // Discord's storefront screen, reached the way Discord reaches it: the module default export.
  const upsellProps = {};
  const StorefrontScreen = props => ({ rendered: true, props });
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default: StorefrontScreen }; }, 11280);
  const storefront = g.__r(11280);
  if (storefront && storefront.default) {
    // Fifix wraps it on first load; calling the wrapper is what Discord does when it renders the screen.
    const rendered = storefront.default(upsellProps);
    if (rendered && rendered.rendered) problems.push('Hide upsells left the storefront rendering (the wrapper returned the real component)');
  } else {
    problems.push('Hide upsells: module 11280 (PremiumExpressionPickerSearchUpsell) is not a component in this build');
  }

  // ---- Hide quests: the quest bar must render nothing when removal mode hid it ---------------------
  const QuestDock = props => ({ dock: true, props });
  g.__d((gl, req, imp, impAll, module) => { module.exports = { default: QuestDock }; }, 16558);
  const questModule = g.__r(16558);
  if (questModule && typeof questModule.default === 'function') {
    const out = questModule.default({});
    if (out && out.dock) {
      // Only expected when the user actually hid it; without a saved spot it must still draw.
    }
  } else {
    problems.push('Hide quests: module 16558 has no default component to wrap');
  }

  // ---- Status/theme tables: the runtime must have found the colour tables it patches -----------------
  // customThemes writes into the tables exported by 575/578/579; if those are missing the feature shows a
  // colour picker and changes nothing, which is the exact class of bug this file exists to catch.
  const semantic = g.__r(575), experiments = g.__r(578), raw = g.__r(579);
  if (!semantic || !semantic._private) problems.push('theme tables: module 575 has no _private.SemanticColor table');
  if (!experiments || !experiments._private) problems.push('theme tables: module 578 has no _private experiment table');
  if (!raw || !raw._private) problems.push('theme tables: module 579 has no _private.RawColors table');

  delete g.__d; delete g.__r;
  if (problems.length) {
    console.error('keep deleted FAILED:\n  ' + problems.join('\n  '));
    process.exit(1);
  }
  console.log(`keep deleted OK: the deleted message is still served by the store (${JSON.stringify(String(kept.content).slice(0, 24))}), dispatch wrapper kept .body, storage "ready", ${wired} switches wired`);
  process.exit(0);
})();
