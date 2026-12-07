// Behavioral hook & regression suite for Bettercord bootstrap.js against frozen (Object.freeze) Metro exports.
// Run: node tests/feature_hooks.cjs
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const ROOT = path.resolve(__dirname, '..');
const BOOT_PATH = path.join(ROOT, 'patches/src/main/resources/bettercord/bootstrap.js');
const DP_PATH = path.join(ROOT, 'patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt');

const src = fs.readFileSync(BOOT_PATH, 'utf8');
const dpSrc = fs.readFileSync(DP_PATH, 'utf8');
const allFeats = [...new Set([
    ...[...dpSrc.matchAll(/bundledPlugin\(\s*"([^"]+)"/g)].map(m => m[1]),
    ...[...src.matchAll(/\bfeatures\.([a-zA-Z0-9_]+)\b/g)].map(m => m[1]),
])];
const featsLit = allFeats.map(k => `${k}:true`).join(',');

let checks = 0;
let failures = 0;
function ok(cond, name) {
    checks++;
    if (!cond) {
        failures++;
        console.error('FAIL:', name);
    } else {
        console.log('ok  ', name);
    }
}
function renderEl(node, depth = 0) {
    if (!node || typeof node !== 'object' || depth > 8) return node;
    if (Array.isArray(node)) return node.map(n => renderEl(n, depth + 1));
    if (typeof node.type === 'function') {
        try { return renderEl(node.type(node.props || {}), depth + 1); }
        catch (_) { return node; }
    }
    if (node.children && node.children.length) {
        return Object.assign({}, node, { children: node.children.map(c => renderEl(c, depth + 1)) });
    }
    if (node.props && node.props.children) {
        return Object.assign({}, node, { props: Object.assign({}, node.props, { children: renderEl(node.props.children, depth + 1) }) });
    }
    return node;
}

function createHarness(opts = {}) {
    const factories = {};
    const modObjs = {};
    const modules = new Proxy({}, { get: (_, id) => modObjs[id] && modObjs[id].exports });
    const prefsFile = opts.initialPrefs ? JSON.stringify(opts.initialPrefs) : null;
    const filesStore = { 'bettercord-settings.json': prefsFile };
    const httpCalls = { get: [], post: [] };
    const dispatched = [];
    const savedShares = [];
    const toasts = [];

    const reactMock = {
        createElement: (type, props, ...children) => ({ type, props: props || {}, children }),
        cloneElement: (el, props, ...children) => Object.assign({}, el, { props: Object.assign({}, el.props, props || {}) }),
        useState: init => [typeof init === 'function' ? init() : init, () => {}],
        useEffect: () => {},
        useMemo: fn => fn(),
        useCallback: fn => fn,
        useRef: v => ({ current: v }),
        Component: class {},
        PureComponent: class {},
    };

    const rnMock = {
        View: 'View', Text: 'Text', Modal: 'Modal', Pressable: 'Pressable', TouchableOpacity: 'TouchableOpacity',
        ScrollView: 'ScrollView', Image: 'Image', StyleSheet: { create: x => x },
        Animated: { Value: function (v) { this._v = v; }, timing: (v, c) => ({ start: () => {} }), spring: (v, c) => ({ start: () => {} }) },
        LayoutAnimation: { configureNext: () => {} },
        Share: { share: payload => { savedShares.push(payload); return Promise.resolve(); } },
        Alert: { alert: () => {} },
        Clipboard: { setString: () => {} },
        Platform: { OS: 'android', Version: 34 },
    };

    const genericComp = name => props => Object.assign({ $$type: name, props }, props && props.children ? { children: props.children } : {});
    const sandbox = {
        global: null,
        __d: (fn, id) => { factories[id] = fn; },
        __r: id => modules[id] || {
            default: () => null,
            TableRow: genericComp('TableRow'),
            TableRowGroup: genericComp('TableRowGroup'),
            TableSwitchRow: genericComp('TableSwitchRow'),
            TextInput: genericComp('TextInput'),
            Text: genericComp('Text'),
        },
        nativeModuleProxy: {},
        __turboModuleProxy: () => null,
        setTimeout: (fn, ms) => { if (ms === 0) fn(); return 1; },
        clearTimeout: () => {},
        setInterval: () => 1,
        clearInterval: () => {},
        Promise, Object, Array, Set, Map, RegExp, Error, TypeError, Number, String, Boolean, JSON, Math, Date,
        console: { log: () => {}, info: () => {}, warn: () => {}, error: () => {} },
    };
    sandbox.global = sandbox;

    const runnable = src.replace('/*__FEATURES__*/{}', `{${featsLit}}`);
    vm.runInNewContext(runnable, sandbox, { filename: 'bootstrap.test.js' });

    function reg(id, factoryFn) {
        sandbox.__d(factoryFn, id, []);
        const mod = { exports: {} };
        modObjs[id] = mod;
        factories[id](sandbox, sandbox.__r, x => x, x => x, mod, mod.exports, []);
        return mod.exports;
    }

    // Core Discord mocks before environmentReady (#120)
    reg(17, (g, r, i, a, m) => { m.exports = reactMock; });
    reg(19, (g, r, i, a, m) => { m.exports = rnMock; });
    reg(572, (g, r, i, a, m, e) => {
        e.default = {
            subscribe: (ev, fn) => { if (opts.onSubscribe) opts.onSubscribe(ev, fn); },
            unsubscribe: () => {},
            dispatch: act => { dispatched.push(act); return Promise.resolve(); },
        };
    });
    reg(1149, (g, r, i, a, m, e) => {
        const api = {
            getConstants: () => ({ DocumentsDirPath: '/docs' }),
            getSize: async () => 0,
            readFile: async (p) => (String(p).includes('bettercord-settings.json') ? (filesStore['bettercord-settings.json'] || '') : ''),
            writeFile: async (p, data) => { if (String(p).includes('bettercord-settings.json')) filesStore['bettercord-settings.json'] = data; },
            fileExists: async (p) => String(p).includes('bettercord-settings.json') && !!filesStore['bettercord-settings.json'],
        };
        e.default = api;
        Object.assign(e, api);
    });
    reg(1285, (g, r, i, a, m, e) => {
        e.HTTP = Object.freeze({
            get: Object.freeze(async req => {
                httpCalls.get.push(req);
                if (opts.onHttpGet) return opts.onHttpGet(req);
                return { body: [] };
            }),
            post: Object.freeze(async req => {
                httpCalls.post.push(req);
                if (opts.onHttpPost) return opts.onHttpPost(req);
                return { body: {} };
            }),
        });
    });
    reg(5248, (g, r, i, a, m, e) => {
        // Simulate Discord's RelationshipStore where isBlockedForMessage returns false on cloned objects (#21)
        e.default = Object.freeze({
            isBlockedForMessage: msg => false,
            isBlocked: id => id === 'blocked-user-1',
            isIgnoredForMessage: msg => false,
            isIgnored: id => id === 'ignored-user-1',
        });
    });
    reg(6005, (g, r, i, a, m, e) => {
        e.default = { show: arg => toasts.push(arg) };
    });
    reg(6362, (g, r, i, a, m, e) => {
        e.default = {
            getMessages: () => [{ id: '1', author: { username: 'Alice' }, content: 'cached hi', timestamp: '2026-12-01T12:00:00.000Z' }],
            emitChange: () => {},
        };
    });
    reg(5541, (g, r, i, a, m, e) => {
        e.timingFast = Object.freeze({ duration: 150 });
        e.timingStandard = Object.freeze({ duration: 250 });
        e.timingSlow = Object.freeze({ duration: 400 });
        e.timingFastDuration = 150;
        e.timingStandardDuration = 250;
        e.timingSlowDuration = 400;
        Object.freeze(e);
    });
    reg(5930, (g, r, i, a, m, e) => {
        e.springStandard = Object.freeze({ stiffness: 200, damping: 20, mass: 1 });
        e.springSlow = Object.freeze({ stiffness: 120, damping: 18, mass: 1 });
        e.ON_PRESS_SPRING = Object.freeze({ stiffness: 300, damping: 25, mass: 1 });
        e.SUBTLE_SPRING = Object.freeze({ stiffness: 180, damping: 22, mass: 1 });
        Object.freeze(e);
    });
    reg(7313, (g, r, i, a, m, e) => {
        e.getAssetIds = async () => []; // Force REST fallback (#18)
    });
    reg(17062, (g, r, i, a, m, e) => {
        e.SETTING_RENDERER_CONFIG = { ACCOUNT: { IconComponent: () => null } };
    });
    reg(120, (g, r, i, a, m, e) => { e.default = () => {}; });

    // Early-boot wrapper safety before environmentReady (#17)
    let earlyBootError = null;
    try {
        reg(8731, (g, req) => { req(5155); req(5238); req(999999); });
        reg(7015, (g, req) => { req(5238); req(5236); });
        reg(11156, (g, req) => { req(11157); });
    } catch (e) {
        earlyBootError = e;
    }

    // Boot environmentReady!
    modules[120].default();

    return { sandbox, factories, modules, reg, rnMock, httpCalls, dispatched, savedShares, toasts, filesStore, earlyBootError };
}

(async () => {
    // 1. Early-boot safety (#17)
    const h1 = createHarness();
    ok(h1.earlyBootError === null, 'Early-boot listImport/realImport/splitRealImport handle null/missing exports without throwing (#17)');

    // 2. Quest Completer safe defaults (#22) + hideBlocked + smoothAnimations + customRPC + chatExport + wordFilter + localNicknames + voiceOptions
    let voiceDisconnectCalled = 0;
    const h2 = createHarness({
        initialPrefs: {
            hideBlocked: true, hideBlockedBlocked: true, hideBlockedIgnored: true,
            cleanUsernames: true, wordFilter: true, wordFilterWords: 'spam, badword', wordFilterMode: 'spoiler',
            localNicknames: true, localNicknamesMap: JSON.stringify({ 'friend-1': 'Bestie' }),
            userTimezones: true, userTimezonesMap: JSON.stringify({ 'friend-1': 'UTC' }),
            smoothAnimations: true, smoothAnimationsScale: '0.5',
            tenorGifs: true, performanceBoost: true, perfNetworkSaver: true,
            voiceOptions: true, voiceOptionsExit: false,
            customRPC: true, customRPCLargeImg: 'https://cdn.discordapp.com/attachments/123/456/pic.png',
        },
    });

    // Wait for async PREFS read & smoothAnimSyncPresets()
    await new Promise(r => setTimeout(r, 25));

    // Check #21 + wordFilter + localNicknames + userTimezones on #14561
    const m14561 = h2.reg(14561, (g, r, i, a, m, e) => {
        e.default = params => {
            const seen = [];
            params.messages.forEach(msg => seen.push(msg));
            return seen;
        };
    });
    const fakeMessages = [
        { id: '1', content: 'hello spam', author: { id: 'friend-1', username: 'Bob' } },
        { id: '2', content: 'blocked msg', author: { id: 'blocked-user-1', username: 'Bad' } },
        { id: '3', content: 'ignored msg', author: { id: 'ignored-user-1', username: 'Annoying' } },
        { id: '4', content: 'id-only blocked', authorId: 'blocked-user-1' },
    ];
    const rendered = m14561.default({ messages: fakeMessages });
    ok(rendered.length === 1 && rendered[0].id === '1', 'hideBlocked filters blocked & ignored users even when isBlockedForMessage returns false (#21)');
    ok(rendered[0].content === '||hello spam||' && rendered[0].author.username === 'Bestie' && String(rendered[0].author.globalName).includes('Bestie'),
        'wordFilter (spoiler) + localNicknames + userTimezones transform remaining messages cleanly in #14561');

    // Check #23: RowGenerator (#9159) renders localNicknames + userTimezones on message.username (and reply header)
    const RowGen = function () {};
    RowGen.prototype.generate = function (row) {
        return {
            message: {
                username: row.message.author.globalName ? 'IgnoredStoreDisplayName' : 'Alice',
                authorId: row.message.author.id,
                referencedMessage: { message: { username: '@Alice', authorId: 'friend-1' } },
            },
        };
    };
    const m9159 = h2.reg(9159, (g, r, i, a, m, e) => { e.default = RowGen; });
    const rowOut = new m9159.default().generate({
        rowType: 1,
        message: { id: 'm-tz-1', author: { id: 'friend-1', username: 'alice_real', globalName: 'Alice' } },
    });
    ok(/^Bestie \u00b7 \d{2}:\d{2}$/.test(rowOut.message.username),
        'RowGenerator (#9159) applies localNicknames + userTimezones directly to rendered message.username (#23)');
    ok(/^@Bestie \u00b7 \d{2}:\d{2}$/.test(rowOut.message.referencedMessage.message.username),
        'RowGenerator (#9159) preserves @ prefix and appends timezone on reply headers (#23)');

    // Check case 6925 frozen exports.default (voiceOptions disconnect)
    const m6925 = h2.reg(6925, (g, r, i, a, m, e) => {
        e.default = Object.freeze({ disconnect: () => { voiceDisconnectCalled++; } });
        Object.freeze(e);
    });
    m6925.default.disconnect();
    ok(voiceDisconnectCalled === 1, 'case 6925 voiceOptions hook works even when exports & exports.default are frozen');

    // Check #13: all 5 smoothAnimations layers against frozen Metro exports
    const t5541 = h2.modules[5541];
    const s5930 = h2.modules[5930];
    ok(t5541.timingFast.duration === 75 && t5541.timingFastDuration === 75, 'smoothAnimations scales frozen #5541 timingFast & timingFastDuration to 0.5x (#13)');
    ok(s5930.springStandard.stiffness > 200, 'smoothAnimations scales frozen #5930 springStandard stiffness for 0.5x (#13)');

    const reanim1655 = h2.reg(1655, (g, r, i, a, m, e) => {
        e.ReduceMotion = { Always: 'always', Never: 'never', System: 'system' };
        e.useReducedMotion = () => false;
        const wt = (v, cfg) => ({ kind: 'timing', v, cfg });
        wt.__workletHash = 12345;
        e.withTiming = wt;
        e.BaseAnimationBuilder = function BaseAnimationBuilder() {};
        e.BaseAnimationBuilder.prototype.duration = function (ms) { return { dur: ms }; };
        e.BaseAnimationBuilder.prototype.delay = function (ms) { return { del: ms }; };
        Object.freeze(e);
    });
    const builderInstance = new reanim1655.BaseAnimationBuilder();
    ok(reanim1655.withTiming.__workletHash === 12345 &&
        builderInstance.duration(300).dur === 150 && builderInstance.delay(100).del === 50,
        'smoothAnimations scales #1655 BaseAnimationBuilder at 0.5x while leaving worklets untouched (#13)');

    // Verify hookExport & hookComponent refuse class components & worklets
    let workletRefused = true;
    const origClass = function MyClass() {};
    origClass.prototype.isReactComponent = {};
    const classMod = h2.reg(16481, (g, r, i, a, m, e) => {
        const w = () => 'worklet';
        w.__workletHash = 999;
        e.ContextMenuPopout = w;
        e.ClassComp = origClass;
        Object.freeze(e);
    });
    workletRefused = classMod.ContextMenuPopout() === 'worklet' && classMod.ContextMenuPopout.__workletHash === 999 && classMod.ClassComp === origClass;
    ok(workletRefused, 'hookExport/hookComponent refuse wrapping Reanimated worklets and React class components');

    const bs5560 = h2.reg(5560, (g, r, i, a, m, e) => {
        e.useBottomSheetTimingConfigs = c => c;
        e.useBottomSheetSpringConfigs = c => c;
        Object.freeze(e);
    });
    ok(bs5560.useBottomSheetTimingConfigs({ duration: 300 }).duration === 150 &&
        bs5560.useBottomSheetSpringConfigs({ stiffness: 100, damping: 10 }).stiffness > 100,
        'smoothAnimations scales @gorhom/bottom-sheet #5560 timing & spring configs at 0.5x (#13)');

    const tp7564 = h2.reg(7564, (g, r, i, a, m, e) => {
        e.DefaultTransition = { transitionSpec: { open: { animation: 'timing', config: { duration: 300 } }, close: { animation: 'timing', config: { duration: 200 } } } };
        Object.freeze(e);
    });
    ok(tp7564.DefaultTransition.transitionSpec.open.config.duration === 150 &&
        tp7564.DefaultTransition.transitionSpec.close.config.duration === 100,
        'smoothAnimations scales Stack TransitionPresets #7564 transitionSpec live (#13)');

    const hZero = createHarness({ initialPrefs: { smoothAnimations: true, smoothAnimationsScale: '0', performanceBoost: true, perfStopTrackers: true } });
    await new Promise(r => setTimeout(r, 25));
    const reZero = hZero.reg(1655, (g, r, i, a, m, e) => {
        e.useReducedMotion = () => false;
        e.BaseAnimationBuilder = function BaseAnimationBuilder() {};
        e.BaseAnimationBuilder.prototype.duration = function (ms) { return { dur: ms }; };
        Object.freeze(e);
    });
    const a11yZero = hZero.reg(5307, (g, r, i, a, m, e) => {
        e.default = { get useReducedMotion() { return false; } };
        Object.freeze(e);
    });
    let ringInitCalled = 0;
    const m1245 = hZero.reg(1245, (g, r, i, a, m, e) => {
        e.default = Object.freeze({ _initialize: () => { ringInitCalled++; } });
        Object.freeze(e);
    });
    m1245.default._initialize();
    ok(reZero.useReducedMotion() === true && a11yZero.default.useReducedMotion === true && new reZero.BaseAnimationBuilder().duration(250).dur === 0 && ringInitCalled === 0,
        'smoothAnimations 0x enables #5307/#1655 Reduced Motion & #1245 TelemetryRingLifecycle._initialize is no-oped (#13)');

    // Check #1285 frozen exports.HTTP: perfNetworkSaver + tenorGifs
    const httpMod = h2.modules[1285];
    const blockedScience = await httpMod.HTTP.post({ url: '/science', body: {} });
    ok(blockedScience && blockedScience.ok === true && h2.httpCalls.post.length === 0, 'perfNetworkSaver blocks /science even when exports.HTTP is frozen (#1285)');

    // Check #18: Custom RPC CDN attachment converted to mp:attachments/...
    const cfg = h2.modules[17062].SETTING_RENDERER_CONFIG;
    ok(cfg.BETTERCORD_HUB && cfg.BETTERCORD_GENERAL && cfg.BETTERCORD_CUSTOMWALLPAPER && cfg.BETTERCORD_CUSTOMADDONS,
        'All key Bettercord routes (Hub, General/About, Wallpapers, Add-ons) registered in SETTING_RENDERER_CONFIG');

    // Check #22: Quests defaults, Web Quest Runner UI, and zero desktop-spoof on WATCH_VIDEO
    const questPage = cfg.BETTERCORD_QUESTS.screen.getComponent();
    const questTree = JSON.stringify(renderEl(questPage()));
    ok(questTree.includes('Desktop Spoof Risk'), 'QuestSettings displays explicit Desktop Spoof Risk warnings on Play/Activity Quests (#22)');
    ok(questTree.includes('Web Quest Runner') && questTree.includes('Open Web Quest Runner') && questTree.includes('Run Web Quests simultaneously'),
        'QuestSettings exposes isolated Web Quest Runner with simultaneous & auto-enroll controls (#22)');
    const videoMatch = src.match(/async function questVideo[\s\S]*?^\s{4}\}/m);
    ok(videoMatch && !videoMatch[0].includes('isDesktopVideo') && videoMatch[0].includes('/video-progress", {timestamp}, false'),
        'questVideo never spoofs desktop headers on mobile token for WATCH_VIDEO (#22)');
    const webRunnerMatch = src.match(/const QUEST_WEB_RUNNER_SCRIPT\s*=\s*([\s\S]*?);\r?\n/);
    let webRunnerValid = false;
    let webRunnerCode = '';
    if (webRunnerMatch) {
        try {
            webRunnerCode = vm.runInNewContext(webRunnerMatch[1]);
            new vm.Script(webRunnerCode);
            webRunnerValid = true;
        } catch (_) {}
    }
    ok(webRunnerValid && ['WATCH_VIDEO', 'PLAY_ON_DESKTOP', 'STREAM_ON_DESKTOP', 'PLAY_ACTIVITY', 'WATCH_VIDEO_ON_MOBILE', 'terminal:true'].every(k => webRunnerCode.includes(k)),
        'QUEST_WEB_RUNNER_SCRIPT parses cleanly and supports all 5 Quest types (#22)');

    // Check #18 & Wallpaper PNG picker: CustomRPCSettings resolves CDN PNGs, offers gallery picker, and Wallpaper picker uses documentDirectory
    const rpcPage = cfg.BETTERCORD_CUSTOMRPC.screen.getComponent();
    const rpcTree = JSON.stringify(renderEl(rpcPage()));
    ok(rpcTree.includes('Resolved') && rpcTree.includes('Pick Large image from device'),
        'CustomRPCSettings resolves Discord CDN PNG URL and offers gallery image picker (#18)');
    const wpPickMatch = src.match(/function customWallpaperPickImage[\s\S]*?^\s{4}\}/m);
    ok(wpPickMatch && wpPickMatch[0].includes('"documentDirectory"') && !wpPickMatch[0].includes('"documentsDirectory"') && wpPickMatch[0].includes('image/png'),
        'customWallpaperPickImage uses documentDirectory (not documentsDirectory) and detects image/png MIME');

    // Check #20: ChatExportSettings shows Default export scope & Date range filter
    const exportPage = cfg.BETTERCORD_CHATEXPORT.screen.getComponent();
    const exportTree = JSON.stringify(renderEl(exportPage()));
    ok(exportTree.includes('Default export scope') && exportTree.includes('Last 7 days'),
        'ChatExportSettings renders full history scope and date range filter controls (#20)');

    // Check noBandwidthKick, guardLeaveGroup, translateOutgoing, bypassSlowmode
    const h3 = createHarness({
        initialPrefs: {
            noBandwidthKick: true,
            guardLeaveGroup: true,
            translateOutgoing: true,
            translateOutgoingMode: 'prefix',
            translateOutgoingLang: 'es',
            bypassSlowmode: true,
            bypassSlowmodeQueue: true,
        },
    });
    await new Promise(r => setTimeout(r, 25));
    let idleInitCalled = false;
    const m20194 = h3.reg(20194, (g, r, i, a, m, e) => { e.default = { _initialize: () => { idleInitCalled = true; }, initialize: () => {} }; });
    const m20195 = h3.reg(20195, (g, r, i, a, m, e) => { e.shouldDisableCallIdleDisconnect = () => false; });
    m20194.default._initialize();
    ok(!idleInitCalled && m20195.shouldDisableCallIdleDisconnect() === true,
        'noBandwidthKick hooks #20195 shouldDisableCallIdleDisconnect -> true and no-ops #20194._initialize');

    const closedIds = [];
    h3.reg(5155, (g, r, i, a, m, e) => {
        e.default = { getChannel: id => id === 'gdm1' ? { id: 'gdm1', type: 3, name: 'Squad', recipients: ['1', '2'] } : { id: 'dm1', type: 1 } };
    });
    const m8134 = h3.reg(8134, (g, r, i, a, m, e) => { e.default = { closePrivateChannel: id => { closedIds.push(id); return Promise.resolve(); } }; });
    let alertBtns = null;
    h3.rnMock.Alert.alert = (title, msg, btns) => { alertBtns = btns; };
    await m8134.default.closePrivateChannel('dm1', false, false);
    await m8134.default.closePrivateChannel('gdm1', false, false);
    ok(closedIds.length === 1 && closedIds[0] === 'dm1' && Array.isArray(alertBtns),
        'guardLeaveGroup passes plain DMs through and intercepts Group DM close with confirmation');
    if (alertBtns && alertBtns[1] && alertBtns[1].onPress) alertBtns[1].onPress();
    ok(closedIds.length === 2 && closedIds[1] === 'gdm1',
        'guardLeaveGroup confirmation proceeds cleanly through closePrivateChannel');

    const fetchUrls = [];
    h3.sandbox.fetch = async (url) => {
        fetchUrls.push(url);
        if (url.includes('translate.googleapis.com')) throw new Error('primary down');
        return { ok: true, json: async () => [[['Hola. ', 'Hello. '], ['¿Cómo estás?', 'How are you?']]] };
    };
    const sentContents = [];
    h3.reg(8792, (g, r, i, a, m, e) => { e.default = { getSlowmodeCooldownGuess: ch => ch === 'slow1' ? 1200 : 0 }; });
    const m8660 = h3.reg(8660, (g, r, i, a, m, e) => { e.default = { sendMessage: (ch, msg) => { sentContents.push(msg.content); return Promise.resolve(); } }; });
    await m8660.default.sendMessage('ch1', { content: '/tr es Hello. How are you?' });
    ok(fetchUrls.length === 2 && sentContents[0] === 'Hola. ¿Cómo estás?',
        'translateOutgoing joins all sentence chunks and falls back to secondary host');

    const queuedDelays = [];
    h3.sandbox.setTimeout = (fn, ms) => { queuedDelays.push(ms); return 1; };
    m8660.default.sendMessage('slow1', { content: 'first' });
    m8660.default.sendMessage('slow1', { content: 'second' });
    ok(queuedDelays.length >= 2 && queuedDelays[1] > queuedDelays[0],
        'bypassSlowmode staggers queued sends sequentially in per-channel FIFO order');

    // Check achievements Flux fixes (ignore optimistic, track deletes without authorId, VOICE_STATE_UPDATES) + smoothAnimations 0.25x/1.5x
    const achSubs = {};
    const h4 = createHarness({
        initialPrefs: {
            achievements: true,
            smoothAnimations: true,
            smoothAnimationsScale: '0.25',
            whoReacted: true,
        },
        onSubscribe: (ev, fn) => { (achSubs[ev] = achSubs[ev] || []).push(fn); },
    });
    h4.reg(1388, (g, r, i, a, m, e) => { e.default = { getCurrentUser: () => ({ id: 'me-123' }) }; });
    await new Promise(r => setTimeout(r, 25));
    (achSubs.MESSAGE_CREATE || []).forEach(fn => {
        fn({ optimistic: true, message: { id: 'm1', author: { id: 'me-123' } } });
        fn({ optimistic: false, message: { id: 'm1', author: { id: 'me-123' } } });
        fn({ optimistic: false, message: { id: 'm1', author: { id: 'me-123' } } });
    });
    (achSubs.MESSAGE_DELETE || []).forEach(fn => fn({ id: 'm1', channelId: 'c1' }));
    (achSubs.VOICE_STATE_UPDATES || []).forEach(fn => fn({ voiceStates: [{ userId: 'me-123', channelId: 'vc1' }] }));
    const achCfg = h4.modules[17062].SETTING_RENDERER_CONFIG;
    const achTree = JSON.stringify(renderEl(achCfg.BETTERCORD_ACHIEVEMENTS.screen.getComponent()()));
    ok(achTree.includes('1 today · 1 total'),
        'achievements counts MESSAGE_CREATE once (ignoring optimistic & duplicate gateway echo)');
    ok(achTree.includes('1 voice') && achTree.includes('1 deletes'),
        'achievements increments voiceJoins on VOICE_STATE_UPDATES and deletes on MESSAGE_DELETE without ev.authorId');
    const animTree = JSON.stringify(renderEl(achCfg.BETTERCORD_SMOOTHANIMATIONS.screen.getComponent()()));
    ok(animTree.includes('Turbo (0.25x)') && animTree.includes('Relaxed (1.5x)'),
        'SmoothAnimationsSettings exposes 0.25x Turbo and 1.5x Relaxed presets (#13)');
    ok(animTree.includes('Active') && animTree.includes('Pin to Hub') && animTree.includes('Reset options'),
        'FeaturePageShell renders sticky Active pill, Pin to Hub, and Reset options controls');

    // Check BettercordFeaturesPage with mocked #17216 (SettingsList) & BettercordHubPage Pinned Favorites
    const h5 = createHarness({ initialPrefs: { pinnedFeatures: 'noDelete,smoothAnimations' } });
    h5.reg(17216, (g, r, i, a, m, e) => { e.SettingsList = 'SettingsList'; });
    await new Promise(r => setTimeout(r, 25));
    const cfg5 = h5.modules[17062].SETTING_RENDERER_CONFIG;
    const pluginsRes = JSON.stringify(cfg5.BETTERCORD_PLUGINS.screen.getComponent()());
    const hubRes = JSON.stringify(renderEl(cfg5.BETTERCORD_HUB.screen.getComponent()()));
    ok(pluginsRes.includes('SettingsList') && hubRes.includes('Pinned Favorites') && hubRes.includes('Keep deleted messages'),
        'BettercordFeaturesPage renders without TDZ crash and Hub renders Pinned Favorites');

    // Deep HBC 355.10 audit regression tests
    // A. #14561 cache invalidation version includes full map content (not only key count)
    const fakeMgr = {};
    m14561.default({ messages: [], chatManager: fakeMgr });
    ok(typeof fakeMgr.__bettercordHideBlockedVer === 'string' && fakeMgr.__bettercordHideBlockedVer.includes('Bestie') && fakeMgr.__bettercordHideBlockedVer.includes('UTC'),
        '#14561 cache version key includes full localNicknamesMap and userTimezonesMap values');

    // B. typingNames (#14580 useTypingText object param), cleanUsernames (#9159/#9191), hideCosmetics (#9159/#9191),
    //    voiceVolumeBoost (#15762/#12408), callConfirm (#15638 function args[0]), charCounter (#13808 onSelectionOrTextChange)
    const subs6 = {};
    const h6 = createHarness({
        initialPrefs: {
            typingNames: true,
            cleanUsernames: true, cleanUsernamesTags: true, cleanUsernamesFlair: true,
            hideCosmetics: true, hideCosmeticsNameplates: true,
            voiceVolumeBoost: true, voiceVolumeBoostMax: 500,
            callConfirm: true, callConfirmMode: 'skip',
            charCounter: true,
        },
        onSubscribe: (ev, fn) => { (subs6[ev] = subs6[ev] || []).push(fn); },
    });
    h6.reg(1388, (g, r, i, a, m, e) => {
        e.default = { getUser: id => ({ id, username: 'u_' + id, globalName: 'User ' + id }) };
    });
    h6.reg(6341, (g, r, i, a, m, e) => { e.default = { getName: (gid, cid, u) => 'Nick_' + u.id }; });
    const m14580 = h6.reg(14580, (g, r, i, a, m, e) => { e.default = () => 'Several people are typing...'; });
    const m9191 = h6.reg(9191, (g, r, i, a, m, e) => {
        e.createDisplayNameStylesMobile = () => ({ color: '#ff00ff' });
        e.getDisplayNameFontIdForMobileUser = () => 7;
    });
    const m9159Clean = h6.reg(9159, (g, r, i, a, m, e) => {
        function RG() {}
        RG.prototype.generate = () => ({ message: { username: 'Alice', clanTag: 'CLAN', clanBadgeUrl: 'https://x', clanTagGuildId: 'g1', displayNameStyles: { font: 2 } } });
        e.default = RG;
    });
    const m15762 = h6.reg(15762, (g, r, i, a, m, e) => { e.TableSliderRow = p => p; });
    const m12408Slider = h6.reg(12408, (g, r, i, a, m, e) => {
        e.createList = x => x;
        e.createVolumeSlider = cfg => Object.assign({ type: 'VOLUME_SLIDER' }, cfg);
    });
    const m15638 = h6.reg(15638, (g, r, i, a, m, e) => {
        e.confirmStartCall = cb => { throw new Error('Should not open ConfirmStartCall dialog in skip mode'); };
    });
    const m13808 = h6.reg(13808, (g, r, i, a, m, e) => { e.default = p => p; });
    const m14570 = h6.reg(14570, (g, r, i, a, m, e) => {
        e.default = () => ({ type: 'View', props: { onStartShouldSetResponder: () => {}, onResponderRelease: () => {}, accessibilityElementsHidden: false, collapsable: false } });
    });
    await new Promise(r => setTimeout(r, 25));

    const typingOut = m14580.default({ channelId: 'c1', guildId: 'g1', typingUserIds: ['1', '2', '3', '4'] });
    ok(typeof typingOut === 'string' && typingOut.includes('Nick_1') && typingOut.includes('Nick_4'),
        'typingNames (#14580) handles 355.10 single-object argument { channelId, guildId, typingUserIds }');

    const cleanedRow = new m9159Clean.default().generate({ rowType: 1, message: { id: 'mc1', author: { id: 'u1' } } });
    ok(!cleanedRow.message.clanTag && !cleanedRow.message.clanBadgeUrl && !cleanedRow.message.displayNameStyles && m9191.createDisplayNameStylesMobile() === undefined && m9191.getDisplayNameFontIdForMobileUser() === undefined,
        'cleanUsernames & hideCosmetics strip clanTag + displayNameStyles on #9159 and #9191');

    const sliderProps = m15762.TableSliderRow({ label: 'User Volume', maxValue: 200, formatValue: v => v + '%' });
    const streamSliderObj = m12408Slider.createVolumeSlider({ maximum: 200 });
    ok(sliderProps.maxValue === 500 && streamSliderObj.maximum === 500,
        'voiceVolumeBoost raises maxValue on #15762 TableSliderRow and maximum on #12408 createVolumeSlider');

    let callConfirmed = 0;
    m15638.confirmStartCall(() => { callConfirmed++; });
    ok(callConfirmed === 1, 'callConfirm Skip mode invokes direct function args[0] on #15638 confirmStartCall');

    let selEventForwarded = 0;
    const wrappedInputProps = m13808.default({ onSelectionOrTextChange: () => { selEventForwarded++; } });
    wrappedInputProps.onSelectionOrTextChange({ nativeEvent: { text: 'hello world!' } });
    const counterTree = JSON.stringify(renderEl(m14570.default({})));
    ok(selEventForwarded === 1 && counterTree.includes('12 / 2000'),
        'charCounter updates live from #13808 onSelectionOrTextChange nativeEvent.text');

    // C. Zero-ghosting bounded spring scaling & expanded smoothAnimations / hideUpsells / cleanLinks coverage
    const h7 = createHarness({
        initialPrefs: {
            smoothAnimations: true,
            smoothAnimationsScale: '0.25',
            hideUpsells: true,
            cleanLinks: true,
            cleanLinksSend: true,
        },
    });
    const m18723 = h7.reg(18723, (g, r, i, a, m, e) => {
        e.SIDE_PANEL_OPEN_DURATION_MS = 300;
        e.SIDE_PANEL_CLOSE_DURATION_MS = 250;
        e.ANDROID_PANELS_ANIMATION_CONFIG = Object.freeze({
            swipeSidePanelOpen: Object.freeze({ stiffness: 400, damping: 40, mass: 1 }),
        });
        Object.freeze(e);
    });
    const m18741 = h7.reg(18741, (g, r, i, a, m, e) => {
        e.HOME_DRAWER_SETTLE_TIMING = Object.freeze({ duration: 240 });
    });
    const m5557 = h7.reg(5557, (g, r, i, a, m, e) => {
        e.ACTION_SHEET_SPRING_CONFIG = Object.freeze({ stiffness: 500, damping: 50, mass: 1 });
    });
    const m5540 = h7.reg(5540, (g, r, i, a, m, e) => {
        e.accessibilityPreferencesSharedValue = { value: false };
    });
    const m10074 = h7.reg(10074, (g, r, i, a, m, e) => { e.default = () => ({ type: 'NitroBtn' }); });
    const m15472 = h7.reg(15472, (g, r, i, a, m, e) => { e.default = () => ({ type: 'OrbsCoachmark' }); });
    const m11378 = h7.reg(11378, (g, r, i, a, m, e) => { e.default = () => 'opened'; });
    const cleanedSent = [];
    const m8660Clean = h7.reg(8660, (g, r, i, a, m, e) => {
        e.default = { sendMessage: (ch, msg) => { cleanedSent.push(msg.content); return Promise.resolve(); } };
    });
    await new Promise(r => setTimeout(r, 25));

    const swCfg = m18723.ANDROID_PANELS_ANIMATION_CONFIG.swipeSidePanelOpen;
    const expectedDamping = Math.round(40 * Math.sqrt(1800 / 400) * 100) / 100;
    ok(m18723.SIDE_PANEL_OPEN_DURATION_MS === 75 && m18723.SIDE_PANEL_CLOSE_DURATION_MS === 63 &&
        swCfg.stiffness === 1800 && swCfg.damping === expectedDamping &&
        m18741.HOME_DRAWER_SETTLE_TIMING.duration === 60 && m5557.ACTION_SHEET_SPRING_CONFIG.stiffness === 1800,
        'smoothAnimations 0.25x preserves multiple live duration getters and keeps spring damping ratio constant (stiffness <= 1800)');

    // Switch to 0x Instant through the real SmoothAnimationsSettings UI row
    function findRowOnPress(node, needle) {
        if (!node || typeof node !== 'object') return null;
        if (Array.isArray(node)) { for (const c of node) { const r = findRowOnPress(c, needle); if (r) return r; } return null; }
        if (node.props && node.props.label && String(node.props.label).includes(needle) && typeof node.props.onPress === 'function') return node.props.onPress;
        return findRowOnPress(node.children || (node.props && node.props.children), needle);
    }
    const animUiTree = renderEl(h7.modules[17062].SETTING_RENDERER_CONFIG.BETTERCORD_SMOOTHANIMATIONS.screen.getComponent()());
    const pressInstant = findRowOnPress(animUiTree, 'Instant (0x)');
    if (pressInstant) pressInstant();
    await new Promise(r => setTimeout(r, 25));
    ok(m5540.accessibilityPreferencesSharedValue.value === true && m18741.HOME_DRAWER_SETTLE_TIMING.duration === 0,
        'smoothAnimations 0x Instant syncs #5540 accessibilityPreferencesSharedValue and zeroes panel/drawer durations');

    await m8660Clean.default.sendMessage('c1', { content: 'https://www.threads.net/@u/post/1?xmt=abc123&img_index=1 https://open.spotify.com/track/1?si=xyz&dlsi=abc https://www.amazon.com/dp/B01?dib=1&tag=aff' });
    ok(m10074.default() === null && m15472.default() === null && m11378.default() === undefined &&
        cleanedSent[0] === 'https://www.threads.net/@u/post/1 https://open.spotify.com/track/1 https://www.amazon.com/dp/B01',
        'hideUpsells blocks 355.10 Nitro/Orbs/Sticker upsells and cleanLinks strips Threads/Spotify/Amazon trackers');

    // D. Custom RPC gallery image picker: normalizes file:/ URI & falls back cleanly from pomf2 -> catbox
    const rpcPickCalls = [];
    let rpcAlertTriggered = false;
    h7.reg(11113, (g, r, i, a, m, e) => {
        e.types = { images: 'image/*' };
        e.pick = () => Promise.resolve([{ uri: 'content://media/external/images/42', name: 'avatar.png', type: 'image/png', size: 2048 }]);
        e.keepLocalCopy = () => Promise.resolve([{ status: 'success', localUri: 'file:/data/user/0/com.discord.bettercord/files/avatar.png' }]);
    });
    h7.modules[19].Alert = {
        alert: (title, msg, btns) => {
            rpcAlertTriggered = true;
            const okBtn = Array.isArray(btns) && btns.find(b => b && typeof b.onPress === 'function' && b.style !== 'cancel');
            if (okBtn) okBtn.onPress();
        },
    };
    h7.sandbox.FormData = function () { this._parts = []; this.append = (k, v) => this._parts.push([k, v]); };
    h7.sandbox.fetch = async (url, init) => {
        const filePart = init && init.body && init.body._parts && init.body._parts.find(p => p[1] && typeof p[1] === 'object');
        rpcPickCalls.push({ url, uri: filePart && filePart[1].uri });
        if (url.includes('pomf2.lain.la')) return { ok: false, status: 502 };
        if (url.includes('catbox.moe')) return { ok: true, status: 200, text: async () => 'https://files.catbox.moe/test123.png' };
        throw new Error('Unexpected URL ' + url);
    };
    const rpcUiTree = renderEl(h7.modules[17062].SETTING_RENDERER_CONFIG.BETTERCORD_CUSTOMRPC.screen.getComponent()());
    const pressPickRpc = findRowOnPress(rpcUiTree, 'Pick Large image from device');
    if (pressPickRpc) pressPickRpc();
    await new Promise(r => setTimeout(r, 35));
    ok(rpcAlertTriggered && rpcPickCalls.length === 2 &&
        rpcPickCalls[0].url.includes('pomf2.lain.la') && rpcPickCalls[1].url.includes('catbox.moe') &&
        rpcPickCalls[0].uri === 'file:///data/user/0/com.discord.bettercord/files/avatar.png',
        'customRPCPickImage normalizes file:/ URI to file:/// and falls back pomf2 -> catbox');

    console.log(`\n${checks - failures}/${checks} behavioral hook checks passed`);
    if (failures > 0) process.exit(1);
})();
