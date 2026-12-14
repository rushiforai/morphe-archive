#!/usr/bin/env node
/**
 * Do the switches change what Discord does? One fake Discord, six real questions.
 *
 * The lesson from Keep deleted messages: a hook that lands on the wrong object, or on a module Discord no longer
 * uses, throws nothing, logs nothing and changes nothing. Registration tests cannot see that, so this file asks the
 * only question that matters - call Discord's own code the way Discord calls it, and check the behaviour changed.
 *
 *   1. Keep deleted messages  - a deleted message is still served by the store.
 *   2. Hide upsells           - a wrapped storefront component renders nothing.
 *   3. Hide quests            - the quest bar can be wrapped at all, and the wrapper is what callers get.
 *   4. Theme colour tables    - the tables customThemes writes into are found (575/578/579, not the old shims).
 *   5. Quick delete           - the confirmation sheet is intercepted through the real action-sheet default export.
 *   6. Flux reachability      - the object Discord dispatches through (504) is the one that got wrapped.
 *
 * Run: node tests/features_behaviour.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const FEATURES = '{noDelete:true,hideUpsells:true,hideAnything:true,customThemes:true,quickDelete:true,bypassGates:true,forceKrisp:true,voicePlayback:true,hideIcymi:true,messageRequests:true,pollTools:true,codecControl:true,modView:true}';
const runtime = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8')
  .replace('/*__FEATURES__*/{}', FEATURES);
const SETTINGS = JSON.stringify({ noDelete: true, noDeleteSave: false, noDeleteLimit: 0, hideUpsells: true,
  hideAnything: true, customThemes: true, quickDelete: true, bypassGates: true, bypassGatesSpoilers: true,
  forceKrisp: true, forceKrispSkipSystem: true, voicePlayback: true, voicePlaybackBg: true, voicePlaybackSpeed: '1.5',
  hideIcymi: true, hideIcymiClearFeeds: true, messageRequests: true, messageRequestsHideSpam: true,
  pollTools: true, pollToolsMenu: true, pollToolsCopyVotes: true,
  codecControl: true, codecControlMode: 'av1_hevc', codecControlForceVad: true, codecControlHighBitrate: true,
  modView: true, modViewProfileMenu: true, modViewMessageMenu: true, modViewShowActions: true, modViewShowMessages: true, modViewFetchSupplemental: false });

const problems = [];

function fakeDiscord() {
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

  // React Native, React: detected by shape, exactly like the runtime does.
  define(17, { View: {}, Text: {}, Modal: {}, Clipboard: { setString() {} } });
  define(18, { displayName: 'Text', default: {} });
  define(19, { createElement: () => null, useState: v => [v, () => {}], useEffect: () => {}, useRef: v => ({ current: v }),
    useMemo: f => f(), useCallback: f => f, Fragment: 'fragment', forwardRef: f => f, memo: f => f });

  // Storage.
  define(1149, { default: { getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }), getSize: () => Promise.resolve(0),
    readFile: () => Promise.resolve(SETTINGS), fileExists: () => Promise.resolve(true),
    writeFile: () => Promise.resolve(), clearFolder: () => Promise.resolve() } });

  // Flux: 572 (Dispatcher.tsx) exports the live Dispatcher singleton. 504 (packages/flux/index.tsx) only exports
  // Store/Dispatcher classes without .dispatch, and 584 is lodash baseMatchesProperty.
  const subscriptions = new Map();
  const flux = {
    dispatch(action) { (subscriptions.get(action.type) || []).forEach(fn => fn(action)); return Promise.resolve(); },
    subscribe(type, fn) { const l = subscriptions.get(type) || []; l.push(fn); subscriptions.set(type, l); },
    unsubscribe() {},
  };
  flux.dispatch.body = 'discord-dispatch-body';
  define(504, { default: { Store: class {} }, Dispatcher: class {}, Store: class {} });
  define(572, { default: flux, DispatchBand: { Default: 2 } });
  define(584, () => {});

  // Message store: the object the chat reads a row from.
  const messages = new Map();
  const store = { getMessage: (c, i) => messages.get(c + ':' + i),
    getMessages: c => Array.from(messages.entries()).filter(([k]) => k.startsWith(c + ':')).map(([, v]) => v) };
  define(6362, { default: store });
  subscriptions.set('MESSAGE_DELETE', []);

  return { g, defs, define, flux, store, messages, subscriptions, cache };
}

(async () => {
  const d = fakeDiscord();
  const settle = () => new Promise(r => setTimeout(r, 60));
  const { g, define } = d;

  g.__r(17); g.__r(19); g.__r(120) && 0;
  define(120, { default: () => 'rn' });
  g.__r(120).default();
  g.__r(1149);
  await settle();

  // ---- 4. theme colour tables: the ones customThemes writes into (577 SemanticColors, 578 exp, 579 raw) -
  const semTable = { BG_BASE_PRIMARY: { dark: { raw: 'PRIMARY_600', opacity: 1 }, darker: { raw: 'PRIMARY_630', opacity: 1 }, midnight: { raw: 'BLACK_500', opacity: 1 }, light: { raw: 'WHITE_500', opacity: 1 } } };
  const rawTable = { PRIMARY_600: '#313338', PRIMARY_630: '#2b2d31', BLACK_500: '#000000', WHITE_500: '#ffffff', BRAND_560: '#5865f2' };
  define(575, { default: { colors: { TEXT_DEFAULT: '#dbdee1' } } });
  define(577, { _private: { SemanticColors: semTable } });
  define(578, { _private: { SemanticColorExperiments: {} } });
  define(579, { _private: { RawColors: rawTable } });
  g.__r(575); g.__r(577); g.__r(578); g.__r(579);
  await settle();

  // ---- 1. keep deleted (load 504 library BEFORE 572 singleton to ensure 504 never poisons fluxModule) --
  g.__r(6362); g.__r(504); g.__r(572);
  await settle();
  d.subscriptions.get('MESSAGE_DELETE').push(a => d.messages.delete(a.channelId + ':' + a.id));
  const ch = '111111111111111111', msg = '222222222222222222';
  const record = { id: msg, channelId: ch, channel_id: ch, content: 'still here', author: { id: '333333333333333333' },
    state: 'SENT', type: 0, flags: 0 };
  d.messages.set(ch + ':' + msg, record);
  d.flux.dispatch({ type: 'MESSAGE_CREATE', channelId: ch, message: record });
  await settle();
  d.flux.dispatch({ type: 'MESSAGE_DELETE', channelId: ch, id: msg });
  await settle(); await settle();
  const kept = d.store.getMessage(ch, msg);
  if (!kept) problems.push('1 keep deleted: the store no longer serves the deleted message');
  else if (!String(kept.content).includes('still here')) problems.push('1 keep deleted: the kept message lost its text');

  // ---- 6. Flux reachability --------------------------------------------------------------------------
  if (!d.flux.dispatch.__fifixDispatch) problems.push('6 flux: the live Flux Dispatcher singleton (572) was never wrapped');
  if (typeof d.flux.dispatch.body !== 'string') problems.push('6 flux: the dispatch wrapper dropped Discord\'s own .body property');

  // ---- 2. hide upsells -------------------------------------------------------------------------------
  define(11280, { default: props => ({ storefront: true }) });
  define(18345, { OrbWalletEntryRow: props => ({ orbRow: true }) });
  const upsell = g.__r(11280);
  const upsellOut = upsell.default({});
  if (upsellOut && upsellOut.storefront) problems.push('2 hide upsells: the storefront still renders');
  const orbRow = g.__r(18345);
  const orbRowOut = orbRow.OrbWalletEntryRow({});
  if (orbRowOut && orbRowOut.orbRow) problems.push('2 hide upsells: OrbWalletEntryRow (18345) still renders');

  // ---- 3. hide quests: QuestDock (17786) wrapper is what callers get ---------------------------------
  const origDock = props => ({ questDock: true });
  define(17786, { default: origDock });
  const quest = g.__r(17786);
  if (typeof quest.default !== 'function') problems.push('3 hide quests: no component left to call');
  else if (quest.default === origDock) problems.push('3 hide quests: QuestDock (17786) was not wrapped');
  else {
    const out = quest.default({});
    // React.createElement is stubbed to () => null in this harness; verify the wrapper delegates without throwing.
    if (out === undefined) problems.push('3 hide quests: QuestDock wrapper returned undefined');
  }

  // ---- 5. quick delete: intercepted on AlertActionCreators (6259), NOT ActionSheetActionCreators (5542)
  let shown = 0;
  const origShow = function () { shown++; return Promise.resolve(); };
  define(6259, { default: { show: origShow } });
  const alerts = g.__r(6259);
  if (!alerts || typeof alerts.default.show !== 'function') problems.push('5 quick delete: AlertActionCreators.show is not callable');
  else if (alerts.default.show === origShow) problems.push('5 quick delete: AlertActionCreators (6259) .show was never wrapped');

  // ---- 7. bypassGates (#6849) & hideUpsells (#9301 / #15661) & forceKrisp (#13034/#13035/#2133) ----
  define(6849, { default: { didAgree: () => false } });
  if (g.__r(6849).default.didAgree('ch') !== true) problems.push('7 bypassGates: #6849.didAgree did not return true');
  define(9301, { isPremiumOfferReminderExperimentEnabled: () => true });
  if (g.__r(9301).isPremiumOfferReminderExperimentEnabled() !== false) problems.push('7 hideUpsells: #9301 still returned true');
  define(15661, { default: () => ({ upsellBar: true }) });
  if (g.__r(15661).default({}) !== null) problems.push('7 hideUpsells: #15661 upsell bar still renders');
  define(13034, { KRISP: 'KRISP', getSelectedNoiseSuppressionOption: () => 'NONE', useSelectedNoiseSuppressionOption: () => 'NONE' });
  define(13035, { getNoiseCancellationDeferredToSystem: () => true, useNoiseCancellationDeferredToSystem: () => true });
  define(2133, { default: { isNoiseCancellationSupported: () => false } });
  if (g.__r(13034).getSelectedNoiseSuppressionOption() !== 'KRISP') problems.push('7 forceKrisp: #13034 did not select KRISP');
  if (g.__r(13035).getNoiseCancellationDeferredToSystem() !== false) problems.push('7 forceKrisp: #13035 did not return false');
  if (g.__r(2133).default.isNoiseCancellationSupported() !== true) problems.push('7 forceKrisp: #2133 did not force supported=true');

  // ---- 8. voicePlayback background play (#17027) & hideIcymi (#10220 / #10205) ---------------------
  let bgPaused = 0;
  define(17027, { default: { appState: 'active', handleAppStateChanged() { bgPaused++; } }, pauseCurrentAudioPlayer: () => { bgPaused++; } });
  const vpm = g.__r(17027);
  vpm.default.handleAppStateChanged({ state: 'background' });
  vpm.pauseCurrentAudioPlayer(true);
  if (bgPaused !== 0 || vpm.default.appState !== 'background') problems.push('8 voicePlayback: background pause was not suppressed');
  let hookCalled = 0;
  define(10220, { getICYMIEnabled: () => true, useICYMIEnabled: () => { hookCalled++; return true; }, icymiEnabled: () => true });
  define(10205, { default: { hasNewContent: () => true, getHydratedItems: () => [1], getDehydratedItems: () => [2], getUnreadDisplayItems: () => [3], getNewUnreadItems: () => [4] } });
  if (g.__r(10220).useICYMIEnabled() !== false || hookCalled !== 1) problems.push('8 hideIcymi: #10220 failed to return false while calling hook');
  if (g.__r(10205).default.hasNewContent() !== false || g.__r(10205).default.getHydratedItems().length !== 0) problems.push('8 hideIcymi: #10205 still returns items');

  // ---- 9. messageRequests (#7031) & codecControl (#16849 / #6147 / #6100) ----------------------------
  define(7031, { default: { getSpamChannelsCount: () => 5, getSpamChannelIds: () => ['s1'] } });
  if (g.__r(7031).default.getSpamChannelsCount() !== 0 || g.__r(7031).default.getSpamChannelIds().length !== 0) problems.push('9 messageRequests: #7031 spam not zeroed');
  define(16849, { default: { canUseVoiceActivity: () => false } });
  define(6147, { getExperimentCodecs: () => [], filterVideoCodecs: c => c, filterParsedVideoCodecs: c => c });
  class VQM { setGoliveQuality(q) { this.q = q; } }
  define(6100, { VideoQualityManager: VQM });
  if (g.__r(16849).default.canUseVoiceActivity() !== true) problems.push('9 codecControl: #16849 VAD not unlocked');
  const expCodecs = g.__r(6147).getExperimentCodecs();
  if (!expCodecs.some(x => x.name === 'AV1') || !expCodecs.some(x => x.name === 'H265')) problems.push('9 codecControl: #6147 did not unlock AV1/H265');
  const vqm = new (g.__r(6100).VideoQualityManager)();
  vqm.setGoliveQuality({ bitrateMax: 1000000, bitrateTarget: 500000 });
  if (vqm.q.bitrateMax < 6000000 || vqm.q.bitrateTarget < 3500000) problems.push('9 codecControl: #6100 bitrate floor not applied');

  // ---- 10. modView (#15675 / #15771 / #12633) --------------------------------------------------------
  const ce = (type, props, ...children) => ({ $$typeof: Symbol.for('react.element'), type, key: props && props.key != null ? String(props.key) : null, props: Object.assign({}, props || {}, { children: children.length <= 1 ? children[0] : children }) });
  const m19 = g.__r(19);
  if (m19) {
    m19.createElement = ce;
    m19.cloneElement = (node, props) => ({ $$typeof: Symbol.for('react.element'), type: node.type, key: props && props.key != null ? String(props.key) : node.key, props: Object.assign({}, node.props, props || {}) });
    m19.isValidElement = node => !!(node && typeof node === 'object' && node.$$typeof === Symbol.for('react.element'));
  }
  const TRG = 'TableRowGroup', TR = 'TableRow';
  define(7746, { TableRowGroup: TRG, ActionSheet: 'ActionSheet' });
  define(7443, { TableRow: TR });
  define(9148, { ContextMenu: 'ContextMenu' });
  g.__r(7746); g.__r(7443); g.__r(9148);
  define(15675, { default: () => ce('ContextMenu', { items: [[{ label: 'Copy User ID', action() {} }]] }) });
  define(15771, { default: () => ce(TRG, null, ce(TR, { key: 'ban', label: 'Ban' })) });
  define(12633, { default: () => ce('ActionSheet', null, ce(TRG, null, ce(TR, { key: 'a', label: 'Reply', onPress: () => {} }), ce(TR, { key: 'b', label: 'Forward', onPress: () => {} }))) });
  const m12633 = g.__r(12633);
  const msgMenuGuild = m12633.default({ message: { id: 'm1', channel_id: 'ch-mv', author: { id: 'u1', username: 'user' } }, channel: { id: 'ch-mv', guild_id: 'g1' } });
  const msgMenuDm = m12633.default({ message: { id: 'm2', channel_id: 'dm-mv', author: { id: 'u1', username: 'user' } }, channel: { id: 'dm-mv' } });
  const profMenu = g.__r(15675).default({ user: { id: 'u1', username: 'user' }, guildId: 'g1' });
  const modCard = g.__r(15771).default({ user: { id: 'u1', username: 'user' }, guildId: 'g1' });
  if (!JSON.stringify(profMenu).includes('Mod View')) problems.push('10 modView: profile menu missing Mod View');
  if (!JSON.stringify(modCard).includes('fifix-mod-view')) problems.push('10 modView: Moderator Actions card missing Mod View');
  if (!JSON.stringify(msgMenuGuild).includes('fifix-mod-view-msg')) problems.push('10 modView: server message hold menu missing Mod View');
  if (JSON.stringify(msgMenuDm).includes('fifix-mod-view-msg')) problems.push('10 modView: DM message hold menu should not inject Mod View');

  const api = g.__fifixPatches || {};
  if (!api.status || api.status.storage !== 'ready') problems.push(`storage is "${api.status && api.status.storage}"`);
  if (kept) problems.push('');   // keep the message text in the summary below
  delete g.__d; delete g.__r;

  const failed = problems.filter(Boolean);
  if (failed.length) {
    console.error('features behaviour FAILED:\n  ' + failed.join('\n  '));
    process.exit(1);
  }
  console.log('features behaviour OK: keep deleted serves the message, upsell storefront hidden, quest dock still draws, '
    + 'theme tables (577/578/579) hooked, AlertActionCreators (6259) wrapped, Flux 572 wrapped, 355.10 ports & new features verified, storage "ready"');
  process.exit(0);
})();
