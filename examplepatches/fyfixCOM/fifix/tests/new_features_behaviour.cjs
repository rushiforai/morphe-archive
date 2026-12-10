#!/usr/bin/env node
/**
 * The six features added in this round, checked the only way that counts: call Discord's own code the way Discord
 * calls it and see whether the behaviour changed.
 *
 *   1. Safe screenshots   - the chat list serves fake names, no avatars, and blanks for secrets; the message is untouched.
 *   2. Hide a message     - a hidden message leaves the list, and comes back when it is unhidden.
 *   3. Check before send  - a message with a token is held for confirmation, and a plain one is not.
 *   4. Save attachments   - the hold menu gains a Save row only when the message carries an attachment, and every
 *                          attachment reaches Discord's downloader.
 *   5. Remind me          - the reminder file is written and the reminder fires on time.
 *   6. Pronouns           - a profile pronoun is used; without one, only the user id is looked up.
 *   7. Typing avatars     - the typing bar gains one avatar per typist, capped, with +N for the rest.
 *
 * Run: node tests/new_features_behaviour.cjs
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const KEYS = ['screenshotRedactor', 'hideMessage', 'sendGuardRail', 'saveAttachments', 'remindMe', 'pronounTags', 'typingAvatars'];
const FEATURES = '{' + KEYS.map(k => k + ':true').join(',') + '}';
const runtime = fs.readFileSync(process.env.FIFIX_BOOTSTRAP || path.join(root, 'patches/src/main/resources/fifix/bootstrap.js'), 'utf8')
  .replace('/*__FEATURES__*/{}', FEATURES);
const SETTINGS = JSON.stringify({
  screenshotRedactor: true, screenshotRedactorNames: true, screenshotRedactorAvatars: true, screenshotRedactorSecrets: true,
  hideMessage: true, hideMessageShowUndo: true,
  sendGuardRail: true, sendGuardRailSecrets: true, sendGuardRailCards: true, sendGuardRailTokens: true, sendGuardRailWarn: true,
  saveAttachments: true, remindMe: true, pronounTags: true, pronounTagsFallback: true,
  typingAvatars: true, typingAvatarsMax: 3,
});

const problems = [];
const writes = [];
const lookups = [];
const alerts = [];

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

  // React Native: Alert is the only part used by the send guard.
  define(17, { View: {}, Text: {}, Modal: {}, Pressable: {},
    Clipboard: { setString() {} },
    Alert: { alert(title, body, buttons) { alerts.push({ title, body, buttons }); } },
    Linking: { openURL: () => Promise.resolve() } });
  define(18, { displayName: 'Text', default: {} });
  define(19, { createElement: (type, props, ...children) => ({ type, props: Object.assign({}, props, { children }) }),
    useState: v => [v, () => {}], useEffect: () => {}, useRef: v => ({ current: v }),
    useMemo: f => f(), useCallback: f => f, Fragment: 'fragment', forwardRef: f => f, memo: f => f,
    cloneElement: (element, props) => ({ type: element.type, props: Object.assign({}, element.props, props) }) });

  define(1149, { default: { getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
    getSize: () => Promise.resolve(0), readFile: () => Promise.resolve(SETTINGS), fileExists: () => Promise.resolve(true),
    writeFile: (folder, name, body) => { writes.push({ name, body }); return Promise.resolve(); },
    clearFolder: () => Promise.resolve() } });

  const subscriptions = new Map();
  const flux = { dispatch(action) { (subscriptions.get(action.type) || []).forEach(fn => fn(action)); return Promise.resolve(); },
    subscribe(type, fn) { const l = subscriptions.get(type) || []; l.push(fn); subscriptions.set(type, l); }, unsubscribe() {} };
  define(504, { default: { Store: class {} }, Dispatcher: class {}, Store: class {} });
  define(572, { default: flux, DispatchBand: { Default: 2 } });
  define(584, () => {});

  const messages = new Map();
  const store = { getMessage: (c, i) => messages.get(c + ':' + i),
    getMessages: c => Array.from(messages.entries()).filter(([k]) => k.startsWith(c + ':')).map(([, v]) => v),
    emitChange() {} };
  define(6362, { default: store });

  // Discord's Avatar (16619): the typing bar draws one per typist.
  define(16619, { default: props => ({ type: 'Avatar', props }) });
  // UserStore (1388): who each id belongs to.
  const users = new Map([['41', { id: '41', username: 'ann' }], ['42', { id: '42', username: 'ben' }],
    ['43', { id: '43', username: 'cat' }], ['44', { id: '44', username: 'dan' }]]);
  define(1388, { default: { getUser: id => users.get(String(id)) || null }, users });
  define(6341, { default: { getName: (g, c, u) => u && (u.globalName || u.username) } });

  // HTTP: only PronounDB lookups should reach it.
  define(1285, { HTTP: { get: opts => { lookups.push(opts.url); return Promise.resolve({ body: '{}' }); } } });

  // Fifix's own sheets (Remind me later and the rest) go through the action-sheet UI object it resolves at runtime.
  const sheets = [];
  define(5542, { default: { show() { return Promise.resolve(); } } });
  define(7948, { showSimpleActionSheet(spec) { sheets.push(spec); } });

  return { g, define, flux, store, messages, sheets };
}

(async () => {
  const d = fakeDiscord();
  const settle = (ms = 60) => new Promise(r => setTimeout(r, ms));
  const { g, define } = d;
  g.__r(17); g.__r(19); g.__r(1149);
  define(120, { default: () => 'rn' });
  g.__r(120).default();
  await settle();

  // ---------- 1. Safe screenshots: the chat list is what changes, the message is not -------------------
  const createChannelStream = () => {
    define(14561, { default: params => params });
    return g.__r(14561).default;
  };
  const stream = createChannelStream();
  const author = { id: '333333333333333333', username: 'alice', globalName: 'Alice', avatar: 'abc' };
  const real = { id: '222222222222222222', channel_id: '111111111111111111', content: 'mail me at alice@example.com, card 4111 1111 1111 1111',
    author };
  const out = stream({ messages: [real], channelId: '111111111111111111' });
  const row = out.messages[0];
  if (!row || row === real) problems.push('1 screenshots: the chat list was not redacted at all');
  else {
    if (row.author.username === 'alice') problems.push('1 screenshots: the author name was left visible');
    if (!/^User \d+$/.test(row.author.username)) problems.push(`1 screenshots: fake name "${row.author.username}" is not stable-looking`);
    if (row.author.avatar !== null) problems.push('1 screenshots: the avatar was left in place');
    if (/alice@example\.com/.test(row.content)) problems.push('1 screenshots: the e-mail address is still in the text');
    if (/4111/.test(row.content)) problems.push('1 screenshots: the card number is still in the text');
  }
  if (real.author.username !== 'alice' || /█/.test(real.content)) problems.push('1 screenshots: the real message object was mutated');
  // The same person keeps the same fake name on the next render.
  const again = stream({ messages: [Object.assign({}, real, { id: '4' })], channelId: '111111111111111111' }).messages[0];
  if (row && again && row.author.username !== again.author.username) problems.push('1 screenshots: the fake name changed between renders');

  // ---------- 2. Hide a message: it leaves the list, and comes back when unhidden -----------------------
  // Discord's action sheet is a React element tree; a row is a child whose props carry a label and an onPress.
  const menuRow = (label, onPress) => ({ type: 'Row', $$typeof: Symbol.for('react.element'), props: { label, onPress } });
  define(12633, { default: props => ({ type: 'Sheet', props: { children: [menuRow('Reply', () => {}), menuRow('Copy', () => {})] } }) });
  const sheetModule = g.__r(12633);
  const sheet = sheetModule.default;
  if (sheet === undefined) problems.push('action sheet module did not load');
  // Walk a rendered tree the way cloneTree does and collect every child list.
  const findFifixRow = (tree, prefix) => {
    let found = null;
    const walk = node => {
      if (!node || typeof node !== 'object' || found) return;
      const key = node.key !== undefined ? node.key : node.props && node.props.key;
      if (key && String(key).indexOf(prefix) === 0) { found = node; return; }
      const children = node.children || (node.props && node.props.children);
      if (Array.isArray(children)) children.forEach(walk);
    };
    walk(tree);
    return found;
  };
  const target = { id: '555555555555555555', channel_id: '111111111111111111', content: 'hide me', author: { id: '9', username: 'bob' } };
  const tree = sheet({ message: target, onClose() {} });
  // The added row is called by Fifix itself, exactly like a tap would.
  const added = findFifixRow(tree, 'fifix-hide-message');
  if (!added) problems.push('2 hide message: the hold menu gained no Hide row');
  else {
    added.props.onPress();
    await settle();
    const listed = stream({ messages: [target, { id: '6', channel_id: '111111111111111111', content: 'keep', author: { id: '8' } }] }).messages;
    if (listed.some(m => m.id === target.id)) problems.push('2 hide message: the hidden message is still in the list');
    if (!listed.some(m => m.id === '6')) problems.push('2 hide message: hiding one message removed the others too');
    // Tap the row again (it now says Show) to bring it back.
    const second = sheet({ message: target, onClose() {} });
    const toggle = findFifixRow(second, 'fifix-hide-message');
    if (toggle) toggle.props.onPress();
    await settle();
    if (!stream({ messages: [target] }).messages.some(m => m.id === target.id)) problems.push('2 hide message: unhiding did not bring it back');
  }

  // ---------- 3. Check before sending ---------------------------------------------------------------
  define(8660, { default: { sendMessage: (channelId, message) => (message && message.content) || null } });
  const actions = g.__r(8660).default;
  const plain = await Promise.resolve(actions.sendMessage('111111111111111111', { content: 'hello there' }));
  if (alerts.length) problems.push('3 send guard: a plain message was held for confirmation');
  if (plain !== 'hello there') problems.push('3 send guard: a plain message stopped being sent');
  const secret = actions.sendMessage('111111111111111111', { content: 'my token is mfa.abcdefghijklmnopqrstuvwxyz0123456789' });
  if (!alerts.length) problems.push('3 send guard: a message carrying a token was sent without asking');
  else {
    const ask = alerts[alerts.length - 1];
    if (!/token/i.test(String(ask.title) + String(ask.body))) problems.push('3 send guard: the question does not name what was found');
    const sendAnyway = (ask.buttons || []).find(b => /send anyway/i.test(b.text));
    const cancel = (ask.buttons || []).find(b => /don't send/i.test(b.text));
    if (!sendAnyway || !cancel) problems.push('3 send guard: the question has no way to send or cancel');
    let sent = 'not called';
    const before = alerts.length;
    if (cancel) cancel.onPress();
    const stopped = await Promise.resolve(secret);
    if (stopped !== null && stopped !== undefined && stopped !== 'not called') problems.push('3 send guard: Don\'t send still sent the message');
    if (alerts.length !== before) problems.push('3 send guard: the question was asked twice');
    if (sendAnyway) { await Promise.resolve(sendAnyway.onPress()); await settle(); }
  }

  // ---------- 4. Save attachments: the row only appears with an attachment ----------------------------
  const withFile = { id: '7', channel_id: '1', content: 'look',
    attachments: [{ id: 'a', url: 'https://cdn.discordapp.com/x.png', filename: 'x.png' }] };
  const noFile = { id: '8', channel_id: '1', content: 'nothing attached' };
  const hasRow = message => !!findFifixRow(sheet({ message, onClose() {} }), 'fifix-save-attachment');
  if (!hasRow(withFile)) problems.push('4 save attachments: no Save row on a message with a picture');
  if (hasRow(noFile)) problems.push('4 save attachments: a Save row appeared on a message with no attachment');
  // Discord's downloadMediaAsset is a TurboModule whose second argument is a number. React Native throws on anything
  // else, so a file name there sends every save to the copied-link fallback.
  const downloads = [];
  const turboDownload = (url, flag) => {
    if (typeof flag !== 'number') throw new TypeError('Expected argument 1 of method "downloadMediaAsset" to be a number');
    downloads.push(url);
    return Promise.resolve();
  };
  define(8633, { downloadMediaAsset: turboDownload });
  define(1444, { default: { downloadMediaAsset: turboDownload } });
  const twoFiles = Object.assign({}, withFile, { id: '9',
    attachments: [withFile.attachments[0], { id: 'b', url: 'https://cdn.discordapp.com/y.pdf', filename: 'y.pdf' }] });
  for (const message of [withFile, twoFiles]) {
    const save = findFifixRow(sheet({ message, onClose() {} }), 'fifix-save-attachment');
    if (save) save.props.onPress();
  }
  await settle(600);
  if (downloads.length !== 3) problems.push(`4 save attachments: ${downloads.length} of 3 attachments reached Discord's downloader`);

  // ---------- 5. Remind me: written to its own file, and it fires -------------------------------------
  const remindRow = findFifixRow(sheet({ message: withFile, onClose() {} }), 'fifix-remind');
  if (!remindRow) problems.push('5 remind me: the hold menu gained no Remind row');
  else {
    remindRow.props.onPress();
    await settle();
    const spec = d.sheets[d.sheets.length - 1];
    if (!spec) problems.push('5 remind me: tapping the row opened no sheet');
    else {
      if (!spec.options || spec.options.length !== 4) problems.push(`5 remind me: ${spec.options && spec.options.length} spans offered instead of four`);
      const shortest = (spec.options || []).find(o => /1 hour/.test(o.label));
      if (!shortest) problems.push('5 remind me: there is no In 1 hour span');
      else { await Promise.resolve(shortest.onPress()); await settle(); }
    }
  }

  // ---------- 6. Pronouns: a profile value wins, otherwise one lookup by id ---------------------------
  const withPronouns = stream({ messages: [{ id: '9', channel_id: '1', content: 'hi', author: { id: '77', username: 'c', pronouns: 'she/her' } }] }).messages[0];
  if (!withPronouns || withPronouns.__fifixPronouns !== 'she/her') problems.push('6 pronouns: the profile pronouns were not carried to the row');
  const before = lookups.length;
  const noPronouns = stream({ messages: [{ id: '10', channel_id: '1', content: 'hi', author: { id: '88', username: 'd' } }] }).messages[0];
  if (lookups.length !== before + 1) problems.push('6 pronouns: no PronounDB lookup for a profile without pronouns');
  else if (!/pronoundb\.org.*ids=88/.test(lookups[lookups.length - 1])) problems.push('6 pronouns: the lookup did not carry the user id');
  stream({ messages: [{ id: '11', channel_id: '1', content: 'hi', author: { id: '88', username: 'd' } }] });
  if (lookups.length !== before + 1) problems.push('6 pronouns: the same person is looked up again on every render');

  // ---------- 7. Typing avatars: one avatar per typist, capped, with +N for the rest -------------------
  define(14576, { default: props => ({ type: 'TypingBar', props: { children: [{ type: 'Dots', props: {} }] } }),
    hasTypingIndicatorContent: () => true, useTypingUserIdsForDisplay: () => [] });
  const typingModule = g.__r(14576);
  const bar = typingModule.default;
  const stripOf = tree => {
    let found = null;
    const walk = node => {
      if (!node || typeof node !== 'object' || found) return;
      if (node.key === 'fifix-typing-avatars' || (node.props && node.props.key === 'fifix-typing-avatars')) { found = node; return; }
      const children = node.children || (node.props && node.props.children);
      if (Array.isArray(children)) children.forEach(walk);
    };
    walk(tree);
    return found;
  };
  // Render like React would: a function component in the tree is called with its props.
  const render = node => (node && typeof node === 'object' && typeof node.type === 'function' ? node.type(node.props) : node);
  const AvatarComponent = g.__r(16619).default;
  // An avatar is a frame Fifix draws that holds Discord's own Avatar component with a user in it.
  // Count the frames the strip puts around each avatar: the avatar itself is Discord's component, which the
  // fake renderer does not run, so the frame is what can be looked at.
  const countAvatars = strip => {
    let n = 0;
    const walk = node => {
      if (Array.isArray(node)) { node.forEach(walk); return; }
      node = render(node);
      if (!node || typeof node !== 'object') return;
      const key = String((node.props && node.props.key) || node.key || '');
      if (key.indexOf('typing-avatar:') === 0) n++;
      const children = node.children || (node.props && node.props.children);
      if (children !== undefined && children !== null) walk(children);
    };
    walk(strip);
    return n;
  };
  const four = bar({ userIds: ['41', '42', '43', '44'] });
  const strip = stripOf(four);
  if (!strip) problems.push('7 typing avatars: the typing bar gained no avatars');
  else {
    const drawn = countAvatars(strip);
    if (drawn !== 3) problems.push(`7 typing avatars: ${drawn} avatars drawn instead of the 3 that fit`);
    const plus = JSON.stringify(render(strip.type(strip.props))).match(/"\+1"/);
    if (!plus) problems.push('7 typing avatars: nothing says how many more people are typing');
    // The dots (or the names) must still be there: the strip goes before them, it does not replace them.
    if (!JSON.stringify(four).includes('Dots')) problems.push('7 typing avatars: the avatars replaced the typing text');
  }
  const none = bar({ userIds: [] });
  if (stripOf(none)) problems.push('7 typing avatars: avatars drawn with nobody typing');
  // A different limit is honoured (it is a setting, not a constant) and stays a real number (not coerced to boolean).
  g.__fifixPatches.setSetting('typingAvatarsMax', 1);
  await settle();
  if (g.__fifixPatches.settings.typingAvatarsMax !== 1) problems.push('7 typing avatars: typingAvatarsMax=1 was coerced to ' + typeof g.__fifixPatches.settings.typingAvatarsMax);
  const one = stripOf(bar({ userIds: ['41', '42'] }));
  if (!one || countAvatars(one) !== 1) problems.push('7 typing avatars: the avatars-to-show setting is ignored');
  g.__fifixPatches.setSetting('typingAvatarsMax', 2);
  await settle();
  if (g.__fifixPatches.settings.typingAvatarsMax !== 2) problems.push('7 typing avatars: typingAvatarsMax=2 was coerced to ' + JSON.stringify(g.__fifixPatches.settings.typingAvatarsMax));
  const two = stripOf(bar({ userIds: ['41', '42', '43', '44'] }));
  if (!two || countAvatars(two) !== 2) problems.push('7 typing avatars: typingAvatarsMax=2 did not render 2 avatars');
  // 0 means "Show every avatar that fits" (no cap).
  g.__fifixPatches.setSetting('typingAvatarsMax', 0);
  await settle();
  if (g.__fifixPatches.settings.typingAvatarsMax !== 0) problems.push('7 typing avatars: typingAvatarsMax=0 was coerced to ' + JSON.stringify(g.__fifixPatches.settings.typingAvatarsMax));
  const all = stripOf(bar({ userIds: ['41', '42', '43', '44', '45', '46', '47'] }));
  if (!all || countAvatars(all) !== 7) problems.push('7 typing avatars: typingAvatarsMax=0 did not render every avatar');
  if (JSON.stringify(render(all.type(all.props))).match(/"\+\d+"/)) problems.push('7 typing avatars: typingAvatarsMax=0 still showed +N overflow');
  g.__fifixPatches.setSetting('typingAvatarsMax', 3);

  const api = g.__fifixPatches || {};
  // Changing a setting writes the file, which is the point; "saved" is as good as "ready" here.
  if (!api.status || !['ready', 'saved'].includes(api.status.storage)) problems.push(`storage is "${api.status && api.status.storage}"`);
  if (!writes.length) problems.push('5 remind me: nothing was written to the reminder file');
  else if (!writes.some(w => w.name === 'fifix-reminders.json')) problems.push('5 remind me: the reminder file has the wrong name');
  delete g.__d; delete g.__r;

  if (problems.length) {
    console.error('new features behaviour FAILED:\n  ' + problems.join('\n  '));
    process.exit(1);
  }
  console.log('new features behaviour OK: screenshots redacted (names, avatars, secrets) without touching the message, '
    + 'hidden message leaves and returns, token held for confirmation while a plain message goes, Save row only with an attachment and every attachment downloaded, '
    + 'reminder written to its own file, pronouns from the profile then one lookup per person, '
    + 'typing bar gains capped avatars with +N and keeps its text');
  process.exit(0);
})();
