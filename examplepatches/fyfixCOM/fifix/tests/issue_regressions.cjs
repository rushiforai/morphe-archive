// Regression tests for GitHub issues #5, #6, #7 and #5 log bonus fixes:
//   - #5 / #7: Flux dispatch/interceptor/subscriber isolation so Fifix exceptions cannot trigger
//              Discord's dispatchOrResetSocket -> CLEAR_CACHES + RESET_SOCKET (wiping GuildStore).
//   - #6:      Safer Quest defaults (Video on, desktop-spoofed Play/Activity off, matching defaultSettings()),
//              HTTP 401 / code 40001 auth-refusal pause (no terminal heartbeat or retry loop) for Quests & Badges,
//              and HTTP 403 desktop-heartbeat cooldown that leaves native Video Quests working.
//   - Bonus:   status.archive initialized to "off" (never "undefined") without spurious archive writes,
//              and Android 15-17 (API 35+) dataSync ForegroundService 4h/24h safety budget.
//   node tests/issue_regressions.cjs
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const assert = require('node:assert/strict');

const SRC = fs.readFileSync(
    path.join(__dirname, '../patches/src/main/resources/fifix/bootstrap.js'),
    'utf8'
);

function createHarness(opts = {}) {
    let now = opts.now || Date.UTC(2026, 11, 7, 8, 0, 0);
    const factories = new Map();
    const modules = new Map();
    const timers = [];
    let nextTimerId = 1;

    function __r(id) {
        if (modules.has(id)) return modules.get(id).publicModule.exports;
        const f = factories.get(id);
        const mod = { exports: {} };
        const entry = { isInitialized: false, publicModule: mod };
        modules.set(id, entry);
        if (f) {
            const impDef = (did) => {
                const e = __r(did);
                return e && e.__esModule ? e.default : e;
            };
            f(ctx, __r, impDef, __r, mod, mod.exports, null);
        }
        entry.isInitialized = true;
        return mod.exports;
    }
    __r.getModules = () => modules;

    const RealDate = Date;
    function FakeDate(...args) {
        return args.length ? new RealDate(...args) : new RealDate(now);
    }
    FakeDate.now = () => now;
    FakeDate.UTC = RealDate.UTC;
    FakeDate.parse = RealDate.parse;
    FakeDate.prototype = RealDate.prototype;

    const ctx = {
        globalThis: null,
        console,
        Object, Array, Map, Set, WeakMap, WeakSet, Promise, Error, TypeError, RangeError,
        RegExp, Date: FakeDate, Math, Number, String, Boolean, JSON, Symbol, BigInt, Proxy,
        Reflect, parseInt, parseFloat, isFinite, isNaN, encodeURIComponent, decodeURIComponent, unescape,
        setTimeout(fn, ms) {
            const id = nextTimerId++;
            timers.push({ id, fn, ms: Number(ms) || 0, at: now + Math.max(0, Number(ms) || 0), cleared: false, ran: false });
            return id;
        },
        clearTimeout(id) {
            const t = timers.find(x => x.id === id);
            if (t) t.cleared = true;
        },
        setInterval() { return 0; },
        clearInterval() {},
        __d(factory, id) { factories.set(id, factory); },
        __r,
    };
    ctx.globalThis = ctx;
    ctx.global = ctx;

    const marker = 'global.__fifixPatches = Object.freeze(';
    const probe = 'global.__fifixTest = { settings, defaultSettings, setSetting, acceptedSetting, migrateSettings, safeDecodeUri, fetchWithTimeout, backupContents, backupIsDefault, backupText, backupParse, backupApply, rearmFeatureInits, sanitizeThemeSpec, sanitizeCustomIconPack, customThemes, BUILTIN_THEMES, platformChanged, platformSubscribe, currentId, rawDeleted, debugLogStart, diagnosticsText, fifixFlux, safeStoreListen, quest, questRetryAfter, questsScan, questsSettingChanged, badges, badgeStartGame, badgeProblem, bgKeepAlive, bgDataSyncRemaining, backgroundSync, bgKeepAliveDetach, persistDeleted, staffTagKind, staffTag, autoMuteGuildState, keepScreenAwakeSync, deleted, edits, noDeleteDismiss, noDeletePruneByAge, noDeleteExportJson, noDeleteFormatAt, fixCustomHostMap, fixContent, messagePlainText, sendGuardSecrets, sendGuardReasons, textExtrasStyle, textExtrasCommand, messageLinkList, translateOutgoingParse, translateOutgoingMask, translateOutgoingFetch, textMacrosExpand, extractCodeBlocks, quoteForwardPayload, keywordAlertsMatch, callTimerState, persistDraftState, persistentDraftsLoad, typingAvatarIds, typingAvatarMax, typingAvatarsBar, TypingAvatarsSettings, TypingIndicatorUnlockSettings, viewerTarget, expandBar, expandBarCap, expandBarVisibleCap, expandBarLayout, expandBarStyle, expandBarProps, expandBarContent, expandBarSet, expandBarWrap, expandBarHeights, nativeRegistry, wakeLockState, compileWordRules, matchWordRules, cleanLocalNicknamesData, localNicknamesMap, localNicknamesRow, betterFoldersInit, betterFoldersCollapseAll, wordMuteReason, wordMuteApplyRow, wordMuteMessageRow, wordMuteRevealed, wordMuteChannelHidden, lastSeenMap, lastSeenLoad, lastSeenRecord, lastSeenSummary, lastSeenInit, initFiles };\n    ';
    const instrumented = SRC
        .replace('const features = /*__FEATURES__*/{};', 'const features = new Proxy({}, { get: (t, k) => k === "toJSON" ? undefined : true });')
        .replace(marker, probe + marker);

    vm.createContext(ctx);
    vm.runInContext(instrumented, ctx);

    async function flush(rounds = 8) {
        for (let i = 0; i < rounds; i++) await new Promise(r => setImmediate(r));
    }
    function advance(ms) {
        now += ms;
        let progressed = true;
        while (progressed) {
            progressed = false;
            const due = timers.filter(t => !t.cleared && !t.ran && t.at <= now).sort((a, b) => a.at - b.at);
            if (due.length) {
                const t = due[0];
                t.ran = true;
                t.fn();
                progressed = true;
            }
        }
    }
    return {
        ctx, __r, timers, flush, advance,
        setNow(v) { now = v; },
        getNow() { return now; },
        api: ctx.__fifixPatches,
        internal: ctx.__fifixTest,
    };
}

let passed = 0;
function ok(name) { passed++; console.log('ok  ', name); }

async function run() {
    // 1. Issues #5 & #7: Flux dispatch, debugLog interceptor, experimentsEnable, fifixFlux isolation
    {
        const h = createHarness();
        const { ctx, __r, api, internal } = h;
        for (const k of Object.keys(api.settings)) {
            if (typeof api.settings[k] === 'boolean') api.settings[k] = true;
        }
        const interceptors = [];
        const subs = new Map();
        const actionHandlers = new Map();
        const delivered = [];
        const rawFlux = {
            _interceptors: interceptors,
            _subscriptions: subs,
            _actionHandlers: { getOrderedActionHandlers: ({ type }) => actionHandlers.get(type) || [] },
            addInterceptor(fn) { interceptors.push(fn); },
            subscribe(type, fn) { if (!subs.has(type)) subs.set(type, new Set()); subs.get(type).add(fn); },
            unsubscribe(type, fn) { const s = subs.get(type); if (s) s.delete(fn); },
            dispatch(action) {
                return new Promise((resolve, reject) => {
                    try {
                        for (const ic of interceptors) if (ic(action) === true) return resolve();
                        for (const ah of (actionHandlers.get(action.type) || [])) ah.actionHandler(action);
                        const ss = subs.get(action.type);
                        if (ss) ss.forEach(fn => fn(action));
                        delivered.push(action.type);
                        resolve();
                    } catch (e) {
                        reject(e);
                    }
                });
            },
        };
        const writes = [];
        const guilds = new Map([['111111111111111111', { id: '111111111111111111', name: 'Alpha' }]]);
        actionHandlers.set('OVERLAY_INITIALIZE', [
            { name: 'ExperimentStore', actionHandler() {} },
            { name: 'DeveloperExperimentStore', actionHandler() {} },
        ]);

        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                View() {}, Text() {}, Modal() {}, Alert: { alert() {} },
                AppState: { currentState: 'active', addEventListener() { return { remove() {} }; } },
                Dimensions: { addEventListener() { return { remove() {} }; } },
                NativeModules: {}, Platform: { OS: 'android', Version: 36 },
            };
        }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement() {} }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getSize: async () => 0,
                    readFile: async () => '{}',
                    writeFile: async (dir, file) => { writes.push(file); },
                    removeFile: async () => {},
                },
            };
        }, 1149, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUser: () => ({ id: '999999999999999999', flags: 0 }), getUser: () => null } }; }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getSerializedState: () => ({}), emitChange() {} } }; }, 5522, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { emitChange() {} } }; }, 8827, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { UserFlags: { STAFF: 1 }, Permissions: { VIEW_CHANNEL: 1024n, MANAGE_MESSAGES: 8192n } }; }, 1072, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: id => guilds.get(id), getGuilds: () => Object.fromEntries(guilds), getGuildsArray: () => Array.from(guilds.values()) } }; }, 5177, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: rawFlux }; }, 572, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getMessage() { throw new Error('db fail'); } } }; }, 6362, []);
        for (const id of [17, 19, 1149, 1388, 5522, 8827, 1072, 5177, 572, 6362]) __r(id);

        let socketResets = 0;
        const dispatchOrReset = async (action) => {
            const p = __r(572).default.dispatch(action);
            assert.equal(typeof p?.then, 'function', `dispatch(${action.type}) must return a thenable`);
            await p.catch(() => { socketResets++; });
        };

        await dispatchOrReset({ type: 'MESSAGE_DELETE', channelId: '333', id: '777' });
        await dispatchOrReset({ type: 'MESSAGE_DELETE_BULK', channelId: '333', ids: ['777', '778'] });
        assert.equal(socketResets, 0);
        ok('MESSAGE_DELETE / MESSAGE_DELETE_BULK swallow msgStore.getMessage throws and return a Promise');

        __r(1388).default.getCurrentUser = () => { throw new Error('userStore unready'); };
        await dispatchOrReset({ type: 'CONNECTION_OPEN', user: { id: '999999999999999999' }, guilds: [] });
        assert.equal(socketResets, 0);
        __r(1388).default.getCurrentUser = () => ({ id: '999999999999999999', flags: 0 });
        ok('CONNECTION_OPEN isolates throwing UserStore.getCurrentUser');

        __r(5522).default.getSerializedState = () => { throw new Error('exp unready'); };
        await dispatchOrReset({ type: 'CONNECTION_OPEN', user: { id: '999999999999999999' }, guilds: [] });
        assert.equal(socketResets, 0);
        __r(5522).default.getSerializedState = () => ({});
        ok('CONNECTION_OPEN isolates throwing ExperimentStore.getSerializedState');

        await dispatchOrReset({
            type: 'CONNECTION_OPEN',
            user: { id: '999999999999999999' },
            guilds: [{ id: '1', channels: { op: 'full_sync', items: [{ id: 'c1', get name() { throw new Error('bad ch'); } }] } }],
        });
        assert.equal(socketResets, 0);
        ok('CONNECTION_OPEN isolates throwing channel property getter in channelMetadataEvent');

        api.settings.debugLog = false;
        api.setSetting('debugLog', true);
        const badAction = { type: 'GUILD_UPDATE', guildId: '111111111111111111' };
        Object.defineProperty(badAction, 'tricky', { enumerable: true, get() { throw new Error('boom getter'); } });
        delivered.length = 0;
        await dispatchOrReset(badAction);
        assert.equal(socketResets, 0);
        assert.ok(delivered.includes('GUILD_UPDATE'), 'action must still reach Discord stores');
        ok('debugLog Flux interceptor isolates throwing enumerable getter and forwards action');

        // fifixFlux subscriber isolation & unsubscribe mapping
        const fd = internal.fifixFlux(rawFlux);
        const testType = 'FIFIX_UNIT_TEST_EVENT';
        const boom = () => { throw new Error('listener boom'); };
        fd.subscribe(testType, boom);
        assert.equal(subs.get(testType).size, 1);
        await dispatchOrReset({ type: testType });
        assert.equal(socketResets, 0);
        fd.unsubscribe(testType, boom);
        assert.equal(subs.get(testType).size, 0);
        ok('fifixFlux isolates throwing subscribers and preserves unsubscribe identity');

        // status.archive initialized to "off" without spurious archive writes
        const fresh = createHarness();
        assert.equal(fresh.api.status.archive, 'off');
        assert.ok(fresh.internal.diagnosticsText().includes('kept messages off'));
        assert.ok(!fresh.internal.diagnosticsText().includes('kept messages undefined'));
        const freshWrites = [];
        fresh.ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getSize: async () => 0, readFile: async () => '{}', writeFile: async (d, f) => freshWrites.push(f), removeFile: async () => {} } };
        }, 1149, []);
        fresh.__r(1149);
        fresh.api.status.storage = 'ready';
        fresh.internal.persistDeleted();
        fresh.advance(2000);
        assert.equal(freshWrites.filter(f => f.includes('deleted')).length, 0);
        ok('status.archive starts as "off" and triggers no spurious archive write');
    }

    // 2. Issue #6: Quest defaults & defaultSettings() parity + 401/40001 pause + 403 desktop cooldown
    {
        const h = createHarness();
        const { ctx, __r, api, internal, flush, advance } = h;
        const defs = internal.defaultSettings();
        assert.equal(api.settings.questsVideo, true);
        assert.equal(api.settings.questsPlay, false);
        assert.equal(api.settings.questsActivity, false);
        assert.equal(api.settings.questsEnroll, true);
        assert.equal(defs.questsVideo, true);
        assert.equal(defs.questsPlay, false);
        assert.equal(defs.questsActivity, false);
        assert.equal(defs.questsEnroll, true);
        ok('quests defaults and defaultSettings() match (Video on, Play/Activity opt-in off)');

        const requests = [];
        let nextError = null;
        const http = {
            post(req) {
                requests.push({ method: 'post', url: req.url, body: req.body });
                if (nextError) {
                    const err = nextError;
                    nextError = null;
                    return Promise.reject(err);
                }
                return Promise.resolve({ body: { quest_id: 'q1', completed_at: new Date().toISOString() } });
            },
            get(req) {
                requests.push({ method: 'get', url: req.url });
                if (nextError && req.url.startsWith('/applications/public')) {
                    const err = nextError;
                    nextError = null;
                    return Promise.reject(err);
                }
                return Promise.resolve({ body: [] });
            },
        };
        const future = new Date(h.getNow() + 2 * 3600 * 1000).toISOString();
        const enrolledAt = new Date(h.getNow() - 60 * 1000).toISOString();
        const questsMap = new Map([
            ['q-play-1', {
                id: 'q-play-1',
                config: {
                    expiresAt: future,
                    messages: { questName: 'Play Quest 1' },
                    taskConfigV2: { tasks: { PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '123456789' }] } } },
                },
                userStatus: { enrolledAt, progress: {} },
            }],
            ['q-video-1', {
                id: 'q-video-1',
                config: {
                    expiresAt: future,
                    messages: { questName: 'Video Quest 1' },
                    taskConfigV2: { tasks: { WATCH_VIDEO: { target: 30 } } },
                },
                userStatus: { enrolledAt, progress: {} },
            }],
        ]);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { View() {}, Text() {}, Modal() {}, AppState: { currentState: 'active', addEventListener() { return { remove() {} }; } }, Platform: { OS: 'android', Version: 36 } };
        }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getState: () => 'active' } }; }, 2120, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { HTTP: http }; }, 1285, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { quests: questsMap, getQuest: id => questsMap.get(id), addChangeListener() {} } }; }, 8808, []);
        for (const id of [17, 2120, 1285, 8808]) __r(id);

        // 2a. HTTP 401 on /applications/public pauses without sending any /heartbeat
        api.settings.quests = true;
        api.settings.questsVideo = false;
        api.settings.questsPlay = true;
        const e401 = new Error('HTTP 401'); e401.status = 401;
        nextError = e401;
        internal.questsScan();
        await flush(12);
        assert.equal(internal.quest.authPaused, true, 'authPaused must trip on 401');
        assert.equal(requests.filter(r => r.url.includes('/heartbeat')).length, 0, 'no heartbeat sent after 401');
        advance(60000);
        await flush(8);
        assert.equal(requests.length, 1, 'no retry loop after authPaused');
        ok('quests pauses immediately on HTTP 401 without terminal heartbeat or retries');

        // 2b. Turning questsPlay off clears authPaused so Video Quests resume
        api.settings.questsVideo = true;
        api.settings.questsPlay = false;
        internal.questsSettingChanged('questsPlay', false);
        assert.equal(internal.quest.authPaused, false, 'turning questsPlay off clears authPaused');
        ok('disabling questsPlay after auth pause clears pause state for native Video Quests');

        // 2c. HTTP 403 on PLAY_ON_DESKTOP blocks desktop tasks for 6h while allowing WATCH_VIDEO
        requests.length = 0;
        api.settings.questsPlay = true;
        api.settings.questsVideo = false;
        // Let GET /applications/public succeed (already uncached), fail POST /heartbeat with 403
        const origPost = http.post;
        http.post = (req) => {
            requests.push({ method: 'post', url: req.url, body: req.body });
            if (req.url === '/quests/q-play-1/heartbeat') {
                const e403 = new Error('HTTP 403'); e403.status = 403;
                return Promise.reject(e403);
            }
            return Promise.resolve({ body: { quest_id: 'q-video-1', completed_at: new Date().toISOString() } });
        };
        internal.questsScan();
        await flush(12);
        assert.equal(internal.quest.authPaused, false, '403 on desktop quest should not hard-pause video quests');
        assert.ok(internal.quest.desktopBlockedUntil > h.getNow(), 'desktopBlockedUntil set after 403');
        // Enable video quests and scan again -> runs video quest, skips another play quest
        questsMap.set('q-play-2', {
            id: 'q-play-2',
            config: {
                expiresAt: future,
                messages: { questName: 'Play Quest 2' },
                taskConfigV2: { tasks: { PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '987654321' }] } } },
            },
            userStatus: { enrolledAt, progress: {} },
        });
        api.settings.questsVideo = true;
        advance(5000);
        await flush();
        assert.equal(internal.quest.running && internal.quest.running.id, 'q-video-1', 'native video quest starts during desktop 403 cooldown');
        advance(10000);
        await flush();
        assert.ok(!requests.some(r => r.url.includes('q-play-2')), 'second desktop play quest skipped during 403 cooldown');
        assert.ok(requests.some(r => r.url.includes('q-video-1')), 'native video quest sends progress during desktop 403 cooldown');
        http.post = origPost;
        ok('HTTP 403 on desktop Play quest cools down desktop tasks while keeping Video Quests running');

        // 2d. Code 40001 on enroll pauses quests immediately
        requests.length = 0;
        questsMap.clear();
        internal.quest.running = null;
        internal.quest.desktopBlockedUntil = 0;
        questsMap.set('q-enroll-1', {
            id: 'q-enroll-1',
            config: {
                expiresAt: future,
                messages: { questName: 'Enroll Quest' },
                taskConfigV2: { tasks: { WATCH_VIDEO: { target: 30 } } },
            },
            userStatus: null,
        });
        const e40001 = new Error('HTTP 400'); e40001.status = 400; e40001.body = { code: 40001 };
        nextError = e40001;
        internal.questsScan();
        await flush(12);
        assert.equal(internal.quest.authPaused, true);
        assert.equal(requests.length, 1);
        ok('quests pauses immediately on Discord error code 40001 during enroll');

        // 2e. badges 401 pauses without sending closing /science request
        const badgeReqs = [];
        http.post = (req) => {
            badgeReqs.push(req.url);
            const err = new Error('HTTP 401'); err.status = 401;
            return Promise.reject(err);
        };
        api.settings.badges = true;
        internal.badges.user = '999999999999999999';
        internal.badges.current = { game: { id: '1', name: 'Test' }, generation: internal.badges.generation };
        internal.badgeProblem({ status: 401 });
        assert.equal(internal.badges.current, null);
        assert.equal(internal.badges.error, 401);
        assert.equal(badgeReqs.length, 0, 'no closing desktop request fired on badge 401');
        ok('badges pauses on HTTP 401 without firing closing /science or /activities request');
    }

    // 3. Bonus: Android 15-17 (API 35+) dataSync ForegroundService 4h/24h budget
    {
        const h = createHarness();
        const { ctx, __r, api, internal, advance } = h;
        const fgCalls = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                View() {}, Text() {}, Modal() {},
                AppState: { currentState: 'background', addEventListener() { return { remove() {} }; } },
                Platform: { OS: 'android', Version: 36 },
            };
        }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getState: () => 'background' } }; }, 2120, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    updateServiceHandler(key, opts) { fgCalls.push(['update', key, opts.type]); },
                    removeServiceHandler(key) { fgCalls.push(['remove', key]); },
                },
            };
        }, 8857, []);
        for (const id of [17, 2120, 8857]) __r(id);

        api.settings.quests = true;
        internal.quest.enrolling = true;
        internal.backgroundSync();
        assert.equal(internal.bgKeepAlive.active, true);
        assert.deepEqual(fgCalls[0], ['update', 'fifix-background', 0]);

        // Advance 4 hours -> must proactively detach before Android's 6h hard limit
        advance(4 * 3600 * 1000);
        assert.equal(internal.bgKeepAlive.active, false);
        assert.deepEqual(fgCalls[fgCalls.length - 1], ['remove', 'fifix-background']);

        // Calling backgroundSync again inside same 24h window must NOT re-attach
        const before = fgCalls.length;
        internal.backgroundSync();
        assert.equal(internal.bgKeepAlive.active, false);
        assert.equal(fgCalls.length, before);

        // After 24h rolling window resets, attaching is allowed again
        advance(20 * 3600 * 1000 + 1000);
        internal.backgroundSync();
        assert.equal(internal.bgKeepAlive.active, true);
        assert.deepEqual(fgCalls[fgCalls.length - 1], ['update', 'fifix-background', 0]);
        ok('bgKeepAlive caps Android 15+ (API 36) dataSync FGS at 4h/24h and resets after 24h');
    }

    // 4. Audit fixes: defaultSettings parity, backup/restore, rearmFeatureInits, safeDecodeUri, Store listeners, rawDeleted, debugLog net hooks, bgKeepAlive persistence
    {
        const h = createHarness();
        const { internal } = h;
        const defs = internal.defaultSettings();
        const keys = Object.keys(internal.settings);
        assert.deepEqual(Object.keys(defs), keys);
        for (const k of keys) {
            assert.equal(defs[k], internal.settings[k], `defaultSettings().${k} must match settings.${k}`);
        }
        assert.equal(defs.typingAvatarsMax, 3);
        assert.equal(defs.piDmHeader, true);
        assert.equal('saveAttachmentsAsk' in defs, false, 'unused saveAttachmentsAsk key removed');
        assert.equal(internal.backupIsDefault(), true, 'fresh install must report backupIsDefault() === true');
        assert.equal(internal.backupContents().changed, 0, 'fresh install must report 0 options changed');
        ok('defaultSettings() matches initial settings across all keys (0 drift on fresh install)');

        // Backup preserves active BUILTIN_THEMES even with empty custom list, plus pinnedFeatures
        const builtinId = internal.BUILTIN_THEMES[0].id;
        internal.customThemes.list = [];
        internal.customThemes.active = builtinId;
        internal.settings.pinnedFeatures = 'quests,noDelete';
        const rawBackup = internal.backupText();
        const parsedBackup = internal.backupParse(rawBackup);
        assert.equal(parsedBackup.themes && parsedBackup.themes.active, builtinId, 'active built-in theme preserved');
        assert.equal(parsedBackup.values.pinnedFeatures, 'quests,noDelete', 'pinnedFeatures parsed');
        internal.customThemes.active = '';
        internal.settings.pinnedFeatures = '';
        internal.backupApply(parsedBackup, false);
        assert.equal(internal.customThemes.active, builtinId, 'active built-in theme restored');
        assert.equal(internal.settings.pinnedFeatures, 'quests,noDelete', 'pinnedFeatures restored');
        ok('backupText/backupParse/backupApply preserve built-in active theme and pinnedFeatures');

        // Unguarded decodeURIComponent with literal % in theme & icon pack URLs (plus backupParse)
        const themeSpec = internal.sanitizeThemeSpec({ name: '', semanticColors: { TEXT_NORMAL: ['#fff'] } }, 'https://example.com/100%cool.json');
        assert.equal(themeSpec.name, '100%cool');
        const packSpec = internal.sanitizeCustomIconPack({ url: 'https://example.com/icons/50%pack/' });
        assert.equal(packSpec && packSpec.name, '50%pack');
        const pctBackup = JSON.stringify({
            app: 'Fifix', format: 1, settings: { customThemes: true },
            iconPacks: { active: '', custom: [{ url: 'https://example.com/icons/50%pack/' }] },
        });
        assert.equal(internal.backupParse(pctBackup).iconPacks.custom[0].name, '50%pack');
        ok('sanitizeThemeSpec, sanitizeCustomIconPack and backupParse tolerate literal % in URLs');

        // rawDeleted tolerates BigInt values and circular references
        const cyclic = { label: 'loop' };
        cyclic.self = cyclic;
        const cloned = internal.rawDeleted({
            content: 'hi',
            author: { id: '1', flags: 1n << 40n },
            embeds: [cyclic],
        }, { id: '42', channelId: '99' });
        assert.equal(cloned.author.flags, String(1n << 40n));
        assert.equal(cloned.embeds[0].label, 'loop');
        assert.equal(cloned.embeds[0].self, undefined);
        ok('rawDeleted serializes BigInt fields and drops circular refs without throwing');
    }

    // 4b. rearmFeatureInits arms all 26 Flux Init/Attach calls (matching case 572:)
    {
        const case572 = SRC.slice(SRC.indexOf('case 572:'), SRC.indexOf('case 1072:'));
        const rearm = SRC.slice(SRC.indexOf('function rearmFeatureInits('), SRC.indexOf('function rearmKeepDeleted('));
        const inCase = new Set([...case572.matchAll(/\b([a-zA-Z0-9_]+(?:Init|Attach))\s*\(/g)].map(m => m[1]));
        const inRearm = new Set([...rearm.matchAll(/\b([a-zA-Z0-9_]+(?:Init|Attach))\s*\(/g)].map(m => m[1]));
        const missing = [...inCase].filter(n => !inRearm.has(n));
        assert.deepEqual(missing, [], `rearmFeatureInits missing: ${missing.join(', ')}`);
        ok(`rearmFeatureInits covers all ${inCase.size} Flux Init/Attach hooks from case 572`);
    }

    // 4c. Store.addChangeListener isolation (platformChanged & currentId survive throwing userStore)
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getCurrentUser() { throw new Error('store reset'); } } };
        }, 1388, []);
        __r(1388);
        assert.equal(internal.currentId(), undefined);
        internal.platformSubscribe('123456789012345678', () => { throw new Error('render boom'); });
        assert.doesNotThrow(() => internal.platformChanged());
        ok('currentId() and platformChanged() isolate throws from Store.emitChange()');
    }

    // 4d. debugLogStart fetch fast-path & XHR reuse without duplicate listeners
    {
        const h = createHarness();
        const { ctx, api, internal } = h;
        let fetchCalls = 0;
        ctx.fetch = () => { fetchCalls++; return Promise.resolve({ ok: true, status: 200, headers: { get: () => null } }); };
        const listeners = new Map();
        function FakeXHR() { this.readyState = 0; this.status = 200; this.responseType = ''; this.responseText = ''; }
        FakeXHR.prototype.open = function () {};
        FakeXHR.prototype.send = function () {};
        FakeXHR.prototype.getResponseHeader = function () { return null; };
        FakeXHR.prototype.addEventListener = function (ev, fn) {
            if (!listeners.has(this)) listeners.set(this, []);
            listeners.get(this).push([ev, fn]);
        };
        ctx.XMLHttpRequest = FakeXHR;
        api.settings.debugLog = true;
        internal.debugLogStart();
        // Hostile Request object while debugLog is OFF must pass straight through untouched
        api.settings.debugLog = false;
        const hostile = {};
        Object.defineProperty(hostile, 'url', { get() { throw new Error('bad url getter'); } });
        Object.defineProperty(hostile, 'method', { get() { throw new Error('bad method getter'); } });
        await ctx.fetch(hostile);
        assert.equal(fetchCalls, 1);
        // Reusing one XHR instance must attach listeners only once
        api.settings.debugLog = true;
        const xhr = new ctx.XMLHttpRequest();
        xhr.open('GET', 'https://discord.com/api/v9/a'); xhr.send();
        const countAfterFirst = listeners.get(xhr).length;
        xhr.open('GET', 'https://discord.com/api/v9/b'); xhr.send();
        assert.equal(listeners.get(xhr).length, countAfterFirst, 'XHR reuse must not double-bind listeners');
        ok('debugLogStart fetch fast-paths hostile Requests when off and avoids duplicate XHR listeners');
    }

    // 4e. bgKeepAlive persists Android 15+ (API 36) 4h/24h dataSync rolling window across app restarts
    {
        const disk = new Map();
        const makeFiles = () => ({
            getConstants: () => ({ DocumentsDirPath: '/docs' }),
            getSize: () => Promise.resolve(0),
            fileExists: (p) => Promise.resolve(disk.has(p)),
            readFile: (p) => Promise.resolve(disk.get(p) || ''),
            writeFile: (_scope, name, data) => { disk.set('/docs/' + name, data); return Promise.resolve(); },
        });
        const wireEnv = (h, fgCalls) => {
            h.ctx.__d((g, r, id, ia, m) => {
                m.exports = {
                    View() {}, Text() {}, Modal() {},
                    AppState: { currentState: 'background', addEventListener() { return { remove() {} }; } },
                    Platform: { OS: 'android', Version: 36 },
                };
            }, 17, []);
            h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: makeFiles() }; }, 1149, []);
            h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getState: () => 'background' } }; }, 2120, []);
            h.ctx.__d((g, r, id, ia, m) => {
                m.exports = {
                    default: {
                        updateServiceHandler(key, opts) { fgCalls.push(['update', key, opts.type]); },
                        removeServiceHandler(key) { fgCalls.push(['remove', key]); },
                    },
                };
            }, 8857, []);
            for (const id of [17, 1149, 2120, 8857]) h.__r(id);
        };
        const t0 = 1_750_000_000_000;
        const fg1 = [];
        const h1 = createHarness();
        h1.setNow(t0);
        wireEnv(h1, fg1);
        await h1.flush();
        h1.api.settings.quests = true;
        h1.internal.quest.enrolling = true;
        h1.internal.backgroundSync();
        h1.advance(3 * 3600 * 1000); // consume 3h of 4h budget
        h1.internal.bgKeepAliveDetach();
        await h1.flush();
        assert.equal(disk.has('/docs/fifix-bg-budget.json'), true, 'budget file written');

        // Simulate cold restart 10 minutes later: only 1h left in the 4h/24h window
        const fg2 = [];
        const h2 = createHarness();
        h2.setNow(t0 + 3 * 3600 * 1000 + 600_000);
        wireEnv(h2, fg2);
        await h2.flush();
        h2.api.settings.quests = true;
        h2.internal.quest.enrolling = true;
        h2.internal.backgroundSync();
        assert.equal(h2.internal.bgKeepAlive.active, true);
        h2.advance(59 * 60 * 1000);
        assert.equal(h2.internal.bgKeepAlive.active, true, 'still active at 3h59m cumulative');
        h2.advance(60 * 1000);
        assert.equal(h2.internal.bgKeepAlive.active, false, 'detached right at 4h cumulative after restart');
        ok('bgKeepAlive persists Android 15+ 4h/24h dataSync budget across simulated cold restart');
    }

    // 23. #8: Metro circular ES-module poisoning (AuthenticationStore #502 -> Dispatcher #572 must NOT eagerly __r GuildStore #5177 or SelectedChannelStore #5209)
    for (const withTimers of [true, false]) {
        const loaded = [];
        const mods = new Map();
        const syncCalls = [];
        let authInProgress = false;
        const metroRequire = id => {
            if (authInProgress && id !== 502 && id !== 572) syncCalls.push(id);
            const entry = mods.get(id);
            if (!entry) return undefined;
            if (entry.isInitialized) return entry.publicModule.exports;
            // Exact Metro semantics: mark isInitialized = true BEFORE running factory!
            entry.isInitialized = true;
            entry.factory.call(c, c, metroRequire, metroImportDefault, metroRequire, entry.publicModule, entry.publicModule.exports);
            loaded.push(id);
            return entry.publicModule.exports;
        };
        const metroImportDefault = id => {
            const exp = metroRequire(id);
            return exp && exp.__esModule ? exp.default : exp;
        };
        metroRequire.getModules = () => mods;
        const pendingTimers = [];
        const c = {
            console: { log() {}, warn() {}, error() {} },
            __DEV__: false,
            Date, Math, JSON, Object, Array, Map, Set, WeakMap, Proxy, Reflect, Promise, Error, TypeError, BigInt, Number, String, Boolean, RegExp, Symbol,
            URL, URLSearchParams,
            __d(factory, id) { mods.set(id, { factory, isInitialized: false, publicModule: { exports: {} } }); },
            __r: metroRequire,
        };
        if (withTimers) {
            c.setTimeout = (fn, ms) => { pendingTimers.push({ fn, ms }); return pendingTimers.length; };
            c.clearTimeout = () => {};
        }
        c.globalThis = c; c.global = c;
        const inst = SRC.replace('const features = /*__FEATURES__*/{};', 'const features = new Proxy({}, { get: (t, k) => k === "toJSON" ? undefined : true });');
        vm.createContext(c);
        vm.runInContext(inst, c);

        const subs = new Map();
        const disp = {
            dispatch(ev) {
                const list = subs.get(ev.type) || [];
                for (const fn of list) fn(ev);
                return Promise.resolve();
            },
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            unsubscribe(t, fn) { subs.set(t, (subs.get(t) || []).filter(f => f !== fn)); },
            addInterceptor() {},
        };

        // 502: AuthenticationStore imports 572 (Dispatcher) BEFORE assigning exports.default
        c.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            authInProgress = true;
            id(572);
            authInProgress = false;
            e.default = { getId: () => '1309221226857893938' };
        }, 502, []);
        c.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = disp;
        }, 572, []);
        // 5177: GuildStore captures AuthenticationStore via importDefault(502) and reads Auth.getId() on GUILD_MEMBER_ADD
        let guildMemberAddChecks = 0;
        c.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            const Auth = id(502);
            const D = id(572);
            D.subscribe('GUILD_MEMBER_ADD', ev => {
                guildMemberAddChecks++;
                if (Auth.getId() !== ev.user.id) return false;
                return true;
            });
            e.default = { getGuild: () => null, getGuilds: () => ({ g1: { id: 'g1' } }), getGuildsArray: () => [{ id: 'g1' }] };
        }, 5177, []);
        c.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = { getVoiceChannelId: () => null, getChannelId: () => null };
        }, 5209, []);
        c.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = { requestLock() {}, releaseLock() {} };
        }, 12897, []);
        // Uninitialized lazy module that rehookNow() must skip
        let lazyLoaded = false;
        c.__d((g, r, id, ia, m) => { lazyLoaded = true; m.exports = { default: {} }; }, 14561, []);

        // Also turn on features before 502 loads to stress worst-case active-settings paths
        c.__fifixPatches.settings.autoMuteNewGuilds = true;
        c.__fifixPatches.settings.keepScreenAwake = true;
        c.__fifixPatches.settings.userNotif = true;
        c.__fifixPatches.settings.removedAlerts = true;

        metroRequire(502);
        assert.deepEqual(syncCalls, [], `no sync __r inside #502 -> #572 (withTimers=${withTimers}), got: ${syncCalls}`);

        // Now Discord naturally loads GuildStore (#5177) after #502 finished
        metroRequire(5177);
        await disp.dispatch({ type: 'GUILD_MEMBER_ADD', guildId: 'g1', user: { id: '99999' } });
        assert.equal(guildMemberAddChecks, 1, 'GuildStore GUILD_MEMBER_ADD executed cleanly without TypeError');

        // Verify rehookNow() with getModules() never initializes lazy or missing target modules
        c.__fifixPatches.rehookNow();
        assert.equal(lazyLoaded, false, 'rehookNow skips uninitialized modules in getModules()');

        // Also check #577/#579/#6058/#8857 don't synchronously pull #1192/#5323/#5248/#2120 during activation
        const extraSync = [];
        for (const [mid, label] of [[1192, 'ThemeStore'], [5323, 'ThemeContext'], [5248, 'RelStore'], [2120, 'AppState']]) {
            c.__d((g, r, id, ia, m) => { extraSync.push(`${mid}:${label}`); m.exports = { default: {} }; }, mid, []);
        }
        c.__fifixPatches.settings.customThemes = true;
        c.__fifixPatches.settings.iconPacks = true;
        c.__fifixPatches.settings.userNotifFriends = true;
        c.__d((g, r, id, ia, m) => { m.exports = { _private: { RawColors: { WHITE: '#ffffff' } } }; }, 579, []);
        c.__d((g, r, id, ia, m) => { m.exports = { _private: { SemanticColors: { BG: { dark: { raw: 'WHITE' } } } } }; }, 577, []);
        c.__d((g, r, id, ia, m) => { m.exports = { default: { getStatus: () => 'online' } }; }, 6058, []);
        c.__d((g, r, id, ia, m) => { m.exports = { default: { updateServiceHandler() {}, removeServiceHandler() {} } }; }, 8857, []);
        metroRequire(579);
        metroRequire(577);
        metroRequire(6058);
        metroRequire(8857);
        assert.deepEqual(extraSync, [], `no sync store pulls from 577/579/6058/8857 (withTimers=${withTimers}), got: ${extraSync}`);
    }
    ok('#8: case 572/577/579/6058/8857 never trigger sync circular __r() poisoning of AuthenticationStore #502');

    // 24. #8: autoMuteNewGuilds still ignores existing guilds and mutes genuinely new ones after deferred seed
    {
        const h = createHarness();
        const muted = [];
        const subs = new Map();
        const disp = {
            dispatch(ev) { for (const fn of (subs.get(ev.type) || [])) fn(ev); return Promise.resolve(); },
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            unsubscribe() {},
            addInterceptor() {},
        };
        const guildMap = { '1001': { id: '1001', name: 'Old Server' } };
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: disp }; }, 572, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: k => guildMap[k], getGuilds: () => guildMap, getGuildsArray: () => Object.values(guildMap) } }; }, 5177, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { updateGuildNotificationSettings(gid, p) { muted.push([gid, p]); } } }; }, 7883, []);

        h.__r(572);
        h.__r(5177);
        h.api.setSetting('autoMuteNewGuilds', true);
        h.advance(10);
        disp.dispatch({ type: 'CONNECTION_OPEN' });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '1001', name: 'Old Server' } });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '2002', name: 'Brand New Server' } });
        h.advance(1000);
        assert.equal(muted.length, 1, 'only the newly joined guild was muted');
        assert.equal(muted[0][0], '2002');
        assert.equal(muted[0][1].muted, true);
        ok('autoMuteNewGuilds skips existing servers and auto-mutes newly joined servers after deferred seed');
    }

    // 25. #8: keepScreenAwakeSync skips loading #12897/#5209 when disabled and idle
    {
        const h = createHarness();
        const touched = [];
        h.ctx.__d((g, r, id, ia, m) => { touched.push(12897); m.exports = { default: { requestLock() {}, releaseLock() {} } }; }, 12897, []);
        h.ctx.__d((g, r, id, ia, m) => { touched.push(5209); m.exports = { default: { getVoiceChannelId: () => null } }; }, 5209, []);
        h.api.settings.keepScreenAwake = false;
        h.internal.keepScreenAwakeSync();
        assert.deepEqual(touched, [], 'keepScreenAwake off touches zero modules');
        ok('keepScreenAwakeSync skips resolving native/store modules when disabled');
    }

    // 26. #8: staffTagKind does not cache null for 30s while guild/member/role stores are unhydrated
    {
        const h = createHarness();
        h.setNow(1_750_000_000_000);
        let guild = null, member = null, role = null, roleReads = 0;
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: () => guild } }; }, 5177, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getMember: () => member } }; }, 5218, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getRole: () => { roleReads++; return role; } } }; }, 5212, []);

        assert.equal(h.internal.staffTagKind('g1', 'u1'), null, 'null while guild unhydrated');
        guild = { id: 'g1', ownerId: 'owner1' };
        assert.equal(h.internal.staffTagKind('g1', 'u1'), null, 'null while member unhydrated');
        member = { roles: ['r1'] };
        assert.equal(h.internal.staffTagKind('g1', 'u1'), null, 'null while role unhydrated');
        role = { permissions: BigInt(16) }; // MANAGE_CHANNELS -> manager
        assert.equal(h.internal.staffTagKind('g1', 'u1'), 'manager', 'resolves immediately once hydrated (no 30s stale null)');

        // Complete negative lookup (hydrated guild + member + 0n role) IS cached for 30s
        member = { roles: ['r2'] };
        role = { permissions: BigInt(0) };
        roleReads = 0;
        assert.equal(h.internal.staffTagKind('g1', 'u2'), null);
        assert.equal(roleReads, 1);
        assert.equal(h.internal.staffTagKind('g1', 'u2'), null);
        assert.equal(roleReads, 1, 'hydrated non-staff member uses 30s cache');
        ok('staffTagKind avoids 30s negative cache until guild/member/roles hydrate');
    }

    // 27. #9: noDeleteDismiss uses unhooked dispatch so dismissed messages are never re-captured
    {
        const h = createHarness();
        const backing = new Map([['c1:m1', { id: 'm1', channel_id: 'c1', content: 'bye', state: 'SENT', flags: 0 }]]);
        let emitCount = 0;
        const rawDisp = {
            dispatch(ev) {
                if (ev && ev.type === 'MESSAGE_DELETE') backing.delete(ev.channelId + ':' + ev.id);
                return Promise.resolve();
            },
            subscribe() {},
            unsubscribe() {},
            addInterceptor() {},
        };
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: rawDisp }; }, 572, []);
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getMessage: (c, id2) => backing.get(c + ':' + id2), getMessages: () => ({ _array: Array.from(backing.values()) }), emitChange() { emitCount++; } } };
        }, 6362, []);
        h.__r(572);
        h.__r(6362);
        h.api.settings.noDelete = true;

        // Incoming delete is kept
        await rawDisp.dispatch({ type: 'MESSAGE_DELETE', channelId: 'c1', id: 'm1' });
        assert.equal(h.internal.deleted.has('c1:m1'), true, 'deleted message was kept');
        assert.equal(backing.has('c1:m1'), true, 'backing message still present while kept');

        // Dismiss removes it from BOTH deleted map AND backing store (never re-captured!)
        emitCount = 0;
        h.internal.noDeleteDismiss('c1:m1');
        assert.equal(h.internal.deleted.has('c1:m1'), false, 'dismissed message stayed dropped (not re-kept)');
        assert.equal(backing.has('c1:m1'), false, 'backing store deleted message via unhooked dispatch');
        assert.ok(emitCount >= 1, 'emitChange called to refresh archive-restored rows');
        ok('#9: noDeleteDismiss permanently removes deleted message without re-capturing it');
    }

    // 28. #10: searchMessageWeb / messagePlainText never splits surrogate pairs
    {
        const h = createHarness();
        const input = 'a' + '\uD83D\uDE02'.repeat(120);
        const plain = h.internal.messagePlainText({ content: input });
        assert.ok(plain.length <= 200);
        assert.doesNotThrow(() => encodeURIComponent(plain), 'encodeURIComponent must not throw URIError');
        assert.equal(plain.length, 199, 'drops lone trailing high surrogate at index 199');
        ok('#10: messagePlainText slices cleanly across emoji surrogate boundaries');
    }

    // 29. #10: sendGuardRail skips Discord false positives, catches 26-char tokens + sk-proj/sk-ant, restores draft on cancel
    {
        const h = createHarness();
        h.api.settings.sendGuardRail = true;
        h.api.settings.sendGuardRailTokens = true;
        h.api.settings.sendGuardRailCards = true;
        h.api.settings.sendGuardRailSecrets = true;
        h.api.settings.sendGuardRailWarn = true;

        for (const safe of [
            'hi <@123456789012345678> and <@!9876543210987654321>',
            'emoji <:pepe:123456789012345678> <a:spin:2345678901234567890>',
            'see https://discord.com/channels/123456789012345678/234567890123456789/345678901234567890',
            'time <t:1765100000:R> on 2026-12-07 or 07/12/2026 at 18:30',
            'local ip 192.168.1.1 and 192.168.100.254:8080 v1.2.3.4',
            'not a card 1234 5678 1234 5678',
        ]) {
            assert.equal(h.internal.sendGuardSecrets(safe), null, `false positive on: ${safe}`);
        }
        const fakeDiscordTok = ['MTIzNDU2Nzg5MDEyMzQ1Njc4OQ', 'AbCdEf', '1234567890abcdefghijklmnopqrs'].join('.');
        const fakeProjKey = ['sk', 'proj', 'AbCdEf1234567890_xyz', '987654'].join('-');
        const fakeAntKey = ['sk', 'ant', 'api03', 'AbCdEf1234567890_xyz'].join('-');
        assert.ok(h.internal.sendGuardSecrets('tok ' + fakeDiscordTok), '26-char Discord token');
        assert.ok(h.internal.sendGuardSecrets('key ' + fakeProjKey), 'sk-proj- key');
        assert.ok(h.internal.sendGuardSecrets('key ' + fakeAntKey), 'sk-ant- key');
        assert.ok(h.internal.sendGuardSecrets('card 4111 1111 1111 1111'), 'valid Luhn card');
        assert.ok(h.internal.sendGuardSecrets('call +1 (555) 123-4567'), 'real phone');

        // Draft restoration on "Don't send"
        const drafts = [];
        let lastAlert = null;
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = { Alert: { alert(t, b, btns) { lastAlert = btns; } }, Clipboard: { setString() {} }, View: {}, Text: {}, Modal: {} };
        }, 17, []);
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { changeDraft(c, txt, dt) { drafts.push([c, txt, dt]); }, saveDraft() {} } };
        }, 9004, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { sendMessage: () => 'SENT' } }; }, 8660, []);
        h.__r(17);
        const actions = h.__r(8660).default;
        const p = actions.sendMessage('ch9', { content: 'key ' + fakeProjKey });
        assert.ok(lastAlert, 'alert opened');
        lastAlert[0].onPress(); // Don't send
        assert.equal(await p, undefined);
        assert.deepEqual(drafts[0], ['ch9', 'key ' + fakeProjKey, 0], 'draft restored on cancel');
        ok('#10: sendGuardRail eliminates false positives, catches 26-char/sk-proj/sk-ant, restores draft on cancel');
    }

    // 30. #10: suppressLinkEmbeds & messageLinkList handle balanced parens, spoilers, bold, and >8 links
    {
        const h = createHarness();
        h.api.settings.suppressLinkEmbeds = true;
        assert.equal(
            h.internal.textExtrasStyle('see https://en.wikipedia.org/wiki/Java_(island)'),
            'see <https://en.wikipedia.org/wiki/Java_(island)>'
        );
        assert.equal(
            h.internal.textExtrasStyle('(see https://en.wikipedia.org/wiki/Java_(island))'),
            '(see <https://en.wikipedia.org/wiki/Java_(island)>)'
        );
        assert.equal(
            h.internal.textExtrasStyle('||https://example.com/a||'),
            '||<https://example.com/a>||'
        );
        assert.equal(
            h.internal.textExtrasStyle('**https://example.com/b**'),
            '**<https://example.com/b>**'
        );

        const many = Array.from({ length: 12 }, (_, i) => `https://example.com/${i}`).join(' ');
        const list = h.internal.messageLinkList({ content: `||https://en.wikipedia.org/wiki/Java_(island)|| ${many}` });
        assert.equal(list[0], 'https://en.wikipedia.org/wiki/Java_(island)');
        assert.equal(list.length, 13, 'all links returned (not truncated at 8)');
        ok('#10: suppressLinkEmbeds and messageLinkList preserve balanced parens, spoilers, bold, and all links');
    }

    // 31. #10: translateOutgoing /tr ambiguous words, <t:...:R> timestamp masking, and timeout
    {
        const h = createHarness();
        const plain = v => JSON.parse(JSON.stringify(v));
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr hi how are you', 'es', 'prefix')), { triggered: true, lang: 'es', body: 'hi how are you' });
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr no thanks', 'es', 'prefix')), { triggered: true, lang: 'es', body: 'no thanks' });
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr it works', 'es', 'prefix')), { triggered: true, lang: 'es', body: 'it works' });
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr:hi how are you', 'es', 'prefix')), { triggered: true, lang: 'hi', body: 'how are you' });
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr it: ciao', 'es', 'prefix')), { triggered: true, lang: 'it', body: 'ciao' });
        assert.deepEqual(plain(h.internal.translateOutgoingParse('/tr ja hello', 'es', 'prefix')), { triggered: true, lang: 'ja', body: 'hello' });

        const m = plain(h.internal.translateOutgoingMask('meet at <t:1765100000:R> please'));
        assert.deepEqual(m.masks, ['<t:1765100000:R>']);
        assert.equal(m.masked, 'meet at [[BC0]] please');

        // Timeout rejects when fetch hangs
        h.ctx.fetch = () => new Promise(() => {});
        let timedOut = false;
        const fp = h.internal.translateOutgoingFetch('hello world', 'es').catch(e => { timedOut = /timeout/i.test(e.message); });
        h.advance(8500);
        await fp;
        assert.equal(timedOut, true, 'hung translateOutgoingFetch rejected after timeout');
        ok('#10: translateOutgoing preserves hi/no/it words, masks <t:...:R>, and times out cleanly');
    }

    // 32. #10: mentionGuard, limitRepeats, emoticonEmoji, autoCapitalize
    {
        const h = createHarness();
        h.api.settings.mentionGuard = true;
        for (const s of ['(@everyone)', '**@everyone**', 'hey,@here', '||@everyone||']) {
            assert.ok(h.internal.sendGuardReasons('c1', s).length > 0, `mentionGuard must catch ${s}`);
        }
        assert.equal(h.internal.sendGuardReasons('c1', '\\@everyone').length, 0, 'escaped ignored');
        assert.equal(h.internal.sendGuardReasons('c1', 'bob@here.com').length, 0, 'email ignored');

        h.api.settings.limitRepeats = true;
        assert.equal(h.internal.textExtrasStyle('⭐⭐⭐⭐⭐'), '⭐⭐⭐⭐⭐', '5-star rating preserved');
        assert.equal(h.internal.textExtrasStyle('★★★★★'), '★★★★★', '5-star symbol preserved');
        assert.equal(h.internal.textExtrasStyle('code XXXXXX'), 'code XXXXXX', 'uppercase placeholder preserved');
        assert.equal(h.internal.textExtrasStyle('soooooo good!!!!!!'), 'sooo good!!!', 'expressive repeats shortened');
        assert.equal(h.internal.textExtrasStyle('NOOOOOO'), 'NOOO', 'mixed-letter shout shortened');

        h.api.settings.limitRepeats = false;
        h.api.settings.emoticonEmoji = true;
        assert.equal(h.internal.textExtrasStyle('haha :-p xD'), 'haha \uD83D\uDE1B \uD83D\uDE06');

        h.api.settings.emoticonEmoji = false;
        h.api.settings.autoCapitalize = true;
        assert.equal(h.internal.textExtrasStyle('t!daily'), 't!daily', 'bot command preserved');
        assert.equal(h.internal.textExtrasStyle('s?rank'), 's?rank', 'bot command preserved');
        assert.equal(h.internal.textExtrasStyle('hi! how are you'), 'Hi! how are you', 'normal sentence capitalized');
        ok('#10: mentionGuard, limitRepeats, emoticonEmoji, and autoCapitalize handle all edge cases');
    }

    // 33. #10: textMacros /shrug arms, /flip conflict, and /ts HH:MM roll-forward
    {
        const h = createHarness();
        h.api.settings.textMacros = true;
        h.api.settings.textMacrosBuiltin = true;
        h.api.settings.textMacrosTimestamps = true;
        assert.equal(h.internal.textMacrosExpand('/shrug'), '\u00af\\\\\\_(\u30c4)\\_/\u00af', '3 backslashes preserve left arm + shoulders');

        h.api.settings.randomTools = true;
        assert.equal(h.internal.textMacrosExpand('/flip'), '/flip', 'textMacros yields /flip when randomTools is ON');
        assert.match(h.internal.textExtrasCommand('/flip'), /^🪙 (Heads|Tails)$/);
        assert.match(h.internal.textExtrasCommand('/coin'), /^🪙 (Heads|Tails)$/);
        assert.equal(h.internal.textMacrosExpand('/tableflip'), '(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b');
        assert.equal(h.internal.textMacrosExpand('/tflip'), '(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b');
        h.api.settings.randomTools = false;
        assert.equal(h.internal.textMacrosExpand('/flip'), '(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b', '/flip table-flips when randomTools OFF');

        // /ts HH:MM matches /at HH:MM when time already passed today
        h.api.settings.timestampShortcuts = true;
        const dPast = new h.ctx.Date();
        const pastH = (dPast.getHours() + 23) % 24;
        const spec = String(pastH).padStart(2, '0') + ':00';
        const tsOut = h.internal.textMacrosExpand('/ts ' + spec);
        const atOut = h.internal.textExtrasCommand('/at ' + spec);
        assert.equal(tsOut, atOut, '/ts HH:MM rolls forward to tomorrow matching /at HH:MM');
        ok('#10: /shrug escaping, /flip vs randomTools, and /ts vs /at roll-forward all work');
    }

    // 34. #10: extractCodeBlocks handles one-line & one-word blocks without eating first word
    {
        const h = createHarness();
        const plain = v => JSON.parse(JSON.stringify(v));
        assert.deepEqual(plain(h.internal.extractCodeBlocks('```npm install```')), [{ lang: 'text', code: 'npm install' }]);
        assert.deepEqual(plain(h.internal.extractCodeBlocks('```hello```')), [{ lang: 'text', code: 'hello' }]);
        assert.deepEqual(plain(h.internal.extractCodeBlocks('```js\nconst x = 1;\n```')), [{ lang: 'js', code: 'const x = 1;' }]);
        ok('#10: extractCodeBlocks preserves one-line and one-word fenced code blocks');
    }

    // 35. #10: bypassSlowmode queue sends sequentially instead of all at once
    {
        const h = createHarness();
        let cooldown = 2000;
        const sentAt = [];
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: () => ({ rateLimitPerUser: 5 }) } }; }, 5155, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getSlowmodeCooldownGuess: () => cooldown, isChannelOnCooldown: () => cooldown > 0 } }; }, 8792, []);
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { sendMessage(cid, msg) { sentAt.push([msg.content, h.ctx.Date.now()]); cooldown = 0; return Promise.resolve('ok'); } } };
        }, 8660, []);
        h.__r(5155); h.__r(8792);
        const acts = h.__r(8660).default;
        h.api.settings.bypassSlowmode = true;
        h.api.settings.bypassSlowmodeQueue = true;

        const p1 = acts.sendMessage('c1', { content: 'first' });
        const p2 = acts.sendMessage('c1', { content: 'second' });
        await h.flush();
        cooldown = 0; // initial cooldown elapsed
        h.advance(2500);
        await h.flush();
        assert.equal(sentAt.length, 1, 'only first message sent after initial cooldown');
        assert.equal(sentAt[0][0], 'first');
        h.advance(6000);
        await h.flush();
        await Promise.all([p1, p2]);
        assert.equal(sentAt.length, 2, 'second message sent sequentially after slowmode gap');
        assert.equal(sentAt[1][0], 'second');
        assert.ok(sentAt[1][1] - sentAt[0][1] >= 5000, `expected >=5000ms gap, got ${sentAt[1][1] - sentAt[0][1]}`);
        ok('#10: bypassSlowmode queue dispatches queued messages sequentially');
    }

    // 36. #10: quoteForward dedupes embed URLs, keywordAlerts uses word boundaries, autoMute ignores outages
    {
        const h = createHarness();
        const payload = h.internal.quoteForwardPayload({
            author: { username: 'alice' },
            content: 'check https://example.com/post',
            embeds: [{ url: 'https://example.com/post' }, { url: 'https://other.example/img' }],
            attachments: [],
        }, 'Unknown');
        assert.equal((payload.match(/https:\/\/example\.com\/post/g) || []).length, 1, 'preview link not duplicated');
        assert.equal((payload.match(/https:\/\/other\.example\/img/g) || []).length, 1, 'distinct embed kept');

        h.api.settings.keywordAlertsWords = 'art, drop';
        assert.equal(h.internal.keywordAlertsMatch({ content: 'welcome to the party!' }), '', 'art must not match party');
        assert.equal(h.internal.keywordAlertsMatch({ content: 'nice art!' }), 'art', 'exact word matches');

        // autoMuteNewGuilds ignores outage recovery (GUILD_DELETE unavailable: true) & historical joined_at
        const muted = [];
        const subs = new Map();
        const disp = {
            dispatch(ev) { for (const fn of (subs.get(ev.type) || [])) fn(ev); return Promise.resolve(); },
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            unsubscribe() {}, addInterceptor() {},
        };
        const gmap = { '10': { id: '10', name: 'Existing' } };
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: disp }; }, 572, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuilds: () => gmap } }; }, 5177, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { updateGuildNotificationSettings(gid) { muted.push(gid); } } }; }, 7883, []);
        h.__r(572); h.__r(5177);
        h.api.setSetting('autoMuteNewGuilds', true);
        h.advance(10);
        disp.dispatch({ type: 'CONNECTION_OPEN', guilds: [{ id: '10' }], unavailableGuilds: ['20'] });
        disp.dispatch({ type: 'GUILD_DELETE', guild: { id: '10', unavailable: true } });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '10', name: 'Existing Back' } });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '20', name: 'Was Unavailable' } });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '30', name: 'Old Joined', joined_at: '2025-01-01T00:00:00Z' } });
        disp.dispatch({ type: 'GUILD_CREATE', guild: { id: '40', name: 'Actually New' } });
        h.advance(1000);
        assert.deepEqual(muted, ['40'], 'only genuinely new server muted');
        ok('#10: quoteForward dedupe, keywordAlerts word boundary, and autoMute outage protection work');
    }

    // 37. #10: keepScreenAwake video-only mode ignores audio-only calls
    {
        const h = createHarness();
        let locked = 0, unlocked = 0, hasVideo = false;
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { requestLock() { locked++; }, releaseLock() { unlocked++; } } }; }, 12897, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getVoiceChannelId: () => 'vc1' } }; }, 5209, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { isVideoEnabled: () => hasVideo } }; }, 2133, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUserActiveStream: () => null, getAllActiveStreams: () => [] } }; }, 6810, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getVoiceStatesForChannel: () => ({}) } }; }, 5971, []);
        h.api.settings.keepScreenAwake = true;
        h.api.settings.keepScreenAwakeVoice = false;
        h.api.settings.keepScreenAwakeVideo = true;
        h.internal.keepScreenAwakeSync();
        assert.equal(locked, 0, 'audio-only call does not trigger video-only wake lock');
        hasVideo = true;
        h.internal.keepScreenAwakeSync();
        assert.equal(locked, 1, 'video active triggers wake lock');
        hasVideo = false;
        h.internal.keepScreenAwakeSync();
        assert.equal(unlocked, 1, 'releasing video releases wake lock');
        ok('#10: keepScreenAwake video-only skips audio-only voice calls and locks when video starts');
    }

    // 38. #10: RTC stream context filter, persistentDrafts LOGOUT clear, typingAvatars single insert, Avatar #16619 memo(forwardRef), expandBar fallback
    {
        const h = createHarness();
        const subs = new Map();
        const disp = {
            dispatch(ev) { for (const fn of (subs.get(ev.type) || [])) fn(ev); return Promise.resolve(); },
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            unsubscribe() {}, addInterceptor() {},
        };
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: disp }; }, 572, []);
        h.__r(572);

        // callTimer ignores stream context events
        disp.dispatch({ type: 'RTC_CONNECTION_STATE', state: 'RTC_CONNECTED', channelId: 'vc1', context: 'default' });
        const started = h.internal.callTimerState.startedAt;
        assert.ok(started > 0);
        disp.dispatch({ type: 'RTC_CONNECTION_STATE', state: 'DISCONNECTED', channelId: 'vc1', context: 'stream' });
        assert.equal(h.internal.callTimerState.startedAt, started, 'closing stream must not reset voice call timer');

        // persistentDrafts clears on LOGOUT
        h.api.settings.persistentDrafts = true;
        disp.dispatch({ type: 'DRAFT_CHANGE', channelId: 'c1', draft: 'secret draft', draftType: 0 });
        assert.equal(h.internal.persistDraftState.map['c1'], 'secret draft');
        disp.dispatch({ type: 'LOGOUT' });
        assert.deepEqual(JSON.parse(JSON.stringify(h.internal.persistDraftState.map)), {}, 'drafts cleared on LOGOUT');

        // Avatar #16619 memo(forwardRef) component object hook
        const MEMO = Symbol.for('react.memo'), FWD = Symbol.for('react.forward_ref');
        let seenMobile = null;
        const avatarComp = { $$typeof: MEMO, type: { $$typeof: FWD, render: (props) => { seenMobile = props.isMobileOnline; return props; } } };
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: avatarComp, AvatarSizes: {} }; }, 16619, []);
        h.api.settings.platformIndicators = true;
        h.api.settings.piHideMobile = true;
        const hookedAvatar = h.__r(16619).default;
        hookedAvatar.type.render({ isMobileOnline: true });
        assert.equal(seenMobile, false, 'memo(forwardRef) Avatar strips isMobileOnline');

        // typingAvatarsBar inserts strip exactly once across nested arrays
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                createElement: (type, props, ...children) => ({ type, key: props && props.key, props: Object.assign({}, props, { children }) }),
                cloneElement: (el, props) => ({ type: el.type, key: el.key, props: Object.assign({}, el.props, props) }),
                useState: v => [v, () => {}],
            };
        }, 19, []);
        h.__r(19);
        h.api.settings.typingAvatars = true;
        const nestedTree = {
            type: 'View', $$typeof: Symbol.for('react.element'),
            props: { children: [{ type: 'View', $$typeof: Symbol.for('react.element'), props: { children: ['a', 'b'] } }, 'c'] }
        };
        const outTree = h.internal.typingAvatarsBar(() => nestedTree, null, [{ userIds: ['1', '2'] }]);
        let stripCount = 0;
        const countStrips = n => {
            if (!n || typeof n !== 'object') return;
            if (n.key === 'fifix-typing-avatars') stripCount++;
            const ch = n.props && n.props.children;
            if (Array.isArray(ch)) ch.forEach(countStrips);
        };
        countStrips(outTree);
        assert.equal(stripCount, 1, 'typingAvatars strip inserted once (not duplicated)');
        assert.deepEqual(
            JSON.parse(JSON.stringify(h.internal.typingAvatarIds({ userIds: ['1', 1, '2', '1', '3'] }))),
            ['1', '2', '3'],
            'typingAvatarIds deduplicates user IDs across string/number'
        );

        // expandBarHeights recovers via initialized 355.10 modules when closure names changed
        const kbW = Object.assign(() => ({ keyboardType: 0, keyboardHeight: 0, customKeyboardHeight: 0 }), { __workletHash: 1 });
        const winW = Object.assign(() => ({ height: 800 }), { __workletHash: 2 });
        const wtW = Object.assign((v, cfg) => ({ v, cfg }), { __workletHash: 3 });
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { makeMutable: v => ({ _v: v, get() { return this._v; }, set(x) { this._v = x; } }), withTiming: wtW, Easing: { linear: x => x } }; }, 1655, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { getKeyboardStateWorklet: kbW }; }, 13810, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { getWindowDimensionsWorklet: winW }; }, 13811, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { KeyboardTypes: { SYSTEM: 0 } }; }, 1628, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { timingFastDuration: 150 }; }, 5541, []);
        h.__r(1655); h.__r(13810); h.__r(13811); h.__r(1628); h.__r(5541);
        const origMax = Object.assign(() => 120, { __workletHash: 10, __closure: {} });
        const origTiming = Object.assign(() => ({ v: 120 }), { __workletHash: 11, __closure: {} });
        const patched13809 = h.internal.expandBarHeights({ getChatInputMaxHeightWorklet: origMax, getChatInputHeightAnimationTimingWorklet: origTiming, getChatInputMinHeight: () => 44 });
        assert.notEqual(patched13809.getChatInputMaxHeightWorklet, origMax, 'expandBarHeights hooked via module fallback');
        assert.equal(patched13809.getChatInputMaxHeightWorklet(), 120, 'collapsed delegates to origMax');
        ok('#10: RTC stream filter, draft logout clear, Avatar memo hook, single typingAvatars, and expandBar fallback');

        // 39. #11: Reanimated valueUnpacker evaluates __initData.code directly without wrapping parens
        const maxW = patched13809.getChatInputMaxHeightWorklet;
        const timingW = patched13809.getChatInputHeightAnimationTimingWorklet;
        for (const [label, wk] of [['fifixExpandMax', maxW], ['fifixExpandTiming', timingW]]) {
            assert.equal(typeof wk.__initData.code, 'string', `${label} has __initData.code`);
            const unpacked = vm.runInNewContext(wk.__initData.code);
            assert.equal(typeof unpacked, 'function', `${label} __initData.code must eval to a function without extra parens`);
            assert.equal(typeof unpacked.bind({ __closure: wk.__closure }), 'function', `${label} .bind() succeeds`);
        }
        const runMax = vm.runInNewContext(maxW.__initData.code).bind({ __closure: maxW.__closure });
        assert.equal(runMax(), 120, 'unpacked max worklet delegates to origMax when collapsed');
        maxW.__closure.shared.set(200);
        assert.equal(runMax(), 584, 'unpacked max worklet computes expanded height (800 - 0 - 16 - 200)');
        const runTiming = vm.runInNewContext(timingW.__initData.code).bind({
            __closure: Object.assign({}, timingW.__closure, { max: runMax }),
        });
        assert.equal(runTiming(44, 44).v, 584, 'unpacked timing worklet animates to expanded cap');
        assert.deepEqual(Object.keys(timingW.__closure.Easing), ['linear'], 'timing closure narrows Easing to { linear }');
        // Null-safety when keyboard/window worklets return null on UI thread
        const runMaxNull = vm.runInNewContext(maxW.__initData.code).bind({
            __closure: Object.assign({}, maxW.__closure, {
                getKeyboardStateWorklet: () => null,
                getWindowDimensionsWorklet: () => null,
            }),
        });
        assert.equal(runMaxNull(), 120, 'unpacked max worklet falls back to origMax when window dimensions are null');
        // Static guard: no bare "function ..." in any __initData code literal across bootstrap.js
        assert.equal(/__initData\s*=\s*\{\s*code\s*:\s*["']function\b/.test(SRC), false, 'every worklet __initData.code in bootstrap.js must be parenthesized');
        ok('#11: expandBar worklet __initData.code unpacks cleanly under bare eval().bind()');
    }

    // 40. fifixFlux().addInterceptor and safeStoreListen isolate throws and preserve unsubscribe
    {
        const h = createHarness();
        const interceptors = [];
        const rawFlux = {
            subscribe() {},
            unsubscribe() {},
            addInterceptor(fn) { interceptors.push(fn); },
            dispatch(action) {
                for (const fn of interceptors) {
                    if (fn(action) === true) return 'BLOCKED';
                }
                return 'DISPATCHED';
            },
        };
        const fd = h.internal.fifixFlux(rawFlux);
        fd.addInterceptor(() => { throw new Error('boom-interceptor'); });
        let secondSaw = null;
        fd.addInterceptor(a => { secondSaw = a.type; return false; });
        assert.equal(rawFlux.dispatch({ type: 'TEST_ACTION' }), 'DISPATCHED', 'throwing interceptor must not abort dispatch');
        assert.equal(secondSaw, 'TEST_ACTION', 'subsequent interceptors still run');

        const listeners = new Set();
        const fakeStore = {
            addChangeListener(fn) { listeners.add(fn); },
            removeChangeListener(fn) { listeners.delete(fn); },
            emit() { for (const fn of Array.from(listeners)) fn(); },
        };
        let healthyCalls = 0;
        const unsubBad = h.internal.safeStoreListen(fakeStore, () => { throw new Error('boom-store'); }, 'badTest');
        const unsubGood = h.internal.safeStoreListen(fakeStore, () => { healthyCalls++; }, 'goodTest');
        assert.equal(listeners.size, 2);
        fakeStore.emit();
        assert.equal(healthyCalls, 1, 'throwing store listener must not block healthy listeners');
        unsubBad();
        unsubGood();
        assert.equal(listeners.size, 0, 'safeStoreListen unsubscribe removes exact wrapped listener');
        ok('fifixFlux().addInterceptor and safeStoreListen isolate throws and unsubscribe cleanly');
    }

    // 41. DEFAULT_SETTINGS contains only primitives and stays immutable when settings mutate
    {
        const h = createHarness();
        const defs = h.internal.defaultSettings();
        assert.equal(Object.isFrozen(defs), true, 'DEFAULT_SETTINGS is frozen');
        for (const [k, v] of Object.entries(defs)) {
            const t = typeof v;
            assert.ok(t === 'boolean' || t === 'number' || t === 'string', `DEFAULT_SETTINGS.${k} must be primitive, got ${t}`);
        }
        const origLang = defs.language;
        const origMax = defs.typingAvatarsMax;
        h.internal.settings.language = 'ja';
        h.internal.settings.typingAvatarsMax = 99;
        assert.equal(h.internal.defaultSettings().language, origLang, 'mutating settings.language must not change defaultSettings()');
        assert.equal(h.internal.defaultSettings().typingAvatarsMax, origMax, 'mutating settings.typingAvatarsMax must not change defaultSettings()');
        ok('defaultSettings() holds only primitives and resists runtime mutations to settings');
    }

    // 42. bgKeepAlive resists ±6h wall-clock jumps via monotonic clock & preserves usedMs on backward fallback
    {
        const h = createHarness();
        let mono = 1000;
        h.ctx.performance = { now: () => mono };
        const fgCalls = [];
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                View() {}, Text() {}, Modal() {},
                AppState: { currentState: 'background', addEventListener() { return { remove() {} }; } },
                Platform: { OS: 'android', Version: 36 },
            };
        }, 17, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getState: () => 'background' } }; }, 2120, []);
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getVoiceChannelId: () => null } }; }, 5209, []);
        h.ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    updateServiceHandler(k, o) { fgCalls.push(['update', k, o.type]); },
                    removeServiceHandler(k) { fgCalls.push(['remove', k]); },
                },
            };
        }, 8857, []);
        h.__r(17); h.__r(2120); h.__r(5209); h.__r(8857);
        h.api.settings.quests = true;
        h.internal.quest.running = { name: 'Video Quest' };
        h.internal.backgroundSync();
        assert.equal(h.internal.bgKeepAlive.active, true);

        // Advance monotonic time by only 10 min while jumping wall clock +6h forward
        mono += 10 * 60 * 1000;
        h.setNow(h.getNow() + 6 * 3600 * 1000);
        const remForward = h.internal.bgDataSyncRemaining(h.getNow());
        assert.equal(remForward, (4 * 60 - 10) * 60 * 1000, '+6h wall-clock jump must not exhaust 4h monotonic budget');

        // Jump wall clock -12h backward (net -6h from start) while monotonic advances another 5 min
        mono += 5 * 60 * 1000;
        h.setNow(h.getNow() - 12 * 3600 * 1000);
        const remBackward = h.internal.bgDataSyncRemaining(h.getNow());
        assert.equal(remBackward, (4 * 60 - 15) * 60 * 1000, '-6h wall-clock jump must not reset or lock monotonic budget');

        h.internal.bgKeepAliveDetach();
        assert.equal(h.internal.bgKeepAlive.usedMs, 15 * 60 * 1000, 'detach accumulates monotonic elapsed (15 min)');

        // Without performance.now(), backward clock jump re-anchors windowStart without wiping usedMs
        delete h.ctx.performance;
        h.internal.bgKeepAlive.windowMono = null;
        h.internal.bgKeepAlive.windowStart = h.getNow();
        h.setNow(h.getNow() - 6 * 3600 * 1000);
        const remFallback = h.internal.bgDataSyncRemaining(h.getNow());
        assert.equal(remFallback, (4 * 60 - 15) * 60 * 1000, 'fallback backward jump preserves usedMs');
        assert.equal(h.internal.bgKeepAlive.windowStart, h.getNow(), 'fallback backward jump re-anchors windowStart');
        ok('bgKeepAlive resists +6h/-6h wall-clock jumps and preserves usedMs on fallback');
    }

    // 43. questRetryAfter honors Retry-After response headers alongside body.retry_after
    {
        const h = createHarness();
        assert.equal(h.internal.questRetryAfter({ headers: { 'retry-after': '12' } }), 12000);
        assert.equal(h.internal.questRetryAfter({ headers: { 'Retry-After': '30' } }), 30000);
        assert.equal(h.internal.questRetryAfter({ headers: { get: k => (k === 'retry-after' ? '45' : null) } }), 45000);
        assert.equal(h.internal.questRetryAfter({ body: { retry_after: 5 }, headers: { 'retry-after': '99' } }), 5000);
        assert.equal(h.internal.questRetryAfter({ status: 429 }), 60000);
        ok('questRetryAfter reads Retry-After headers and keeps body.retry_after priority');
    }

    // 44. All bcIcon/rowIcon/iconModule calls (including multiline ternaries like QuestsSettings) resolve in 355.10
    {
        const zlib = require('node:zlib');
        const idx = JSON.parse(zlib.gunzipSync(fs.readFileSync(path.join(__dirname, '../data/module_index_355.10.json.gz'))).toString('utf8'));
        const exportsMap = idx.exports;
        const bad = [];
        const re = /\b(?:bcIcon|rowIcon|iconModule)\s*\(/g;
        let m;
        while ((m = re.exec(SRC)) !== null) {
            let depth = 1, j = m.index + m[0].length;
            while (j < SRC.length && j - m.index < 450 && depth > 0) {
                if (SRC[j] === '(') depth++;
                else if (SRC[j] === ')') depth--;
                j++;
            }
            if (depth !== 0) continue;
            const body = SRC.slice(m.index + m[0].length, j - 1);
            const names = [...body.matchAll(/["']([A-Z][A-Za-z0-9_]*Icon)["']/g)].map(x => x[1]);
            if (!names.length) continue;
            const ids = [...body.matchAll(/\b(\d{3,5})\b/g)].map(x => x[1]);
            for (const id of ids) {
                const ex = exportsMap[id];
                if (!ex || !names.some(n => ex.includes(n))) bad.push(`${id}:${names.join('|')}`);
            }
        }
        assert.deepEqual(bad, [], `stale/invalid icon module IDs: ${bad.join(', ')}`);
        assert.ok(SRC.includes('quest.error ? 14885 : quest.running ? 12557 : 10562'), 'QuestsSettings uses 355.10 icon IDs');
        ok('all bcIcon/rowIcon/iconModule calls (incl. multiline ternaries) resolve in 355.10');
    }

    // 45. safeDecodeUri protects malformed % paths and localUri callers avoid raw decodeURIComponent
    {
        const h = createHarness();
        assert.equal(h.internal.safeDecodeUri('file%20name.json'), 'file name.json');
        assert.equal(h.internal.safeDecodeUri('backup%ZZbad.json'), 'backup%ZZbad.json');
        assert.ok(!/decodeURIComponent\([^)]*localUri/.test(SRC), 'no raw decodeURIComponent on localUri');
        assert.ok(!/removeFile\(decodeURIComponent\(/.test(SRC), 'no raw decodeURIComponent in serverEditRemoveFile');
        ok('safeDecodeUri handles malformed % sequences and guards file URI helpers');
    }

    // 46. fetchWithTimeout resolves normally and aborts/rejects hanging fetch calls
    {
        const h = createHarness();
        let aborted = false;
        h.ctx.AbortController = class {
            constructor() { this.signal = { aborted: false }; }
            abort() { this.signal.aborted = true; aborted = true; }
        };
        h.ctx.fetch = async (url, init) => ({ ok: true, url, hasSignal: Boolean(init && init.signal) });
        const okRes = await h.internal.fetchWithTimeout('https://example.test/ok', { method: 'GET' }, 5000);
        assert.equal(okRes.ok, true);
        assert.equal(okRes.hasSignal, true);
        assert.equal(aborted, false);

        h.ctx.fetch = () => new Promise(() => {});
        const pending = h.internal.fetchWithTimeout('https://example.test/hang', { method: 'GET' }, 250);
        let errMsg = '';
        pending.catch(e => { errMsg = String(e && e.message || e); });
        h.advance(300);
        await h.flush();
        assert.equal(aborted, true, 'AbortController.abort called on timeout');
        assert.equal(errMsg, 'timeout', 'hanging fetch rejects with timeout');
        ok('fetchWithTimeout resolves normally and aborts/rejects stalled requests');
    }

    // 47. Shared compileWordRules / matchWordRules rejects lookbehinds & ReDoS and enforces caps
    {
        const h = createHarness();
        const { compileWordRules, matchWordRules } = h.internal;
        const raw = [
            'spoiler',
            '/leak\\d+/i',
            '/(?' + '<=foo)bar/',
            '/(?' + '<!foo)bar/',
            '/(a+)+$/',
            '/[unterminated/',
            '/' + 'x'.repeat(125) + '/i',
            '   ',
        ].join('\n');
        const rules = compileWordRules(raw, 80);
        assert.equal(rules.length, 2, 'keeps valid word + regex, drops lookbehinds, nested quantifiers, bad/overlong regex');
        assert.equal(matchWordRules('Big SPOILER ahead', rules), 'spoiler');
        assert.equal(matchWordRules('see leak42 now', rules), '/leak\\d+/i');
        assert.equal(matchWordRules('foobar clean text', rules), null);

        const many = Array.from({ length: 120 }, (_, i) => `word${i}`).join('\n');
        assert.equal(compileWordRules(many, 80).length, 80, 'enforces rule count cap');
        ok('compileWordRules/matchWordRules safely rejects lookbehinds & ReDoS and enforces caps');
    }

    // 48. localNicknames formats replace/before/after on author + referencedMessage and preserves JSON settings
    {
        const h = createHarness();
        const { setSetting, settings, localNicknamesRow, localNicknamesMap, cleanLocalNicknamesData } = h.internal;
        setSetting('localNicknames', true);
        setSetting('localNicknamesData', JSON.stringify({ '11111111111111111': 'Boss', '22222222222222222': 'Buddy' }));
        assert.equal(typeof settings.localNicknamesData, 'string', 'setSetting preserves string localNicknamesData');
        assert.equal(localNicknamesMap().get('11111111111111111'), 'Boss');

        const row = {
            authorId: '11111111111111111',
            username: 'alice',
            referencedMessage: { message: { authorId: '22222222222222222', username: 'bob' } },
        };
        setSetting('localNicknamesStyle', 'replace');
        const r1 = localNicknamesRow(row, null);
        assert.equal(r1.username, 'Boss');
        assert.equal(r1.referencedMessage.message.username, 'Buddy');

        setSetting('localNicknamesStyle', 'before');
        assert.equal(localNicknamesRow(row, null).username, 'Boss (alice)');

        setSetting('localNicknamesStyle', 'after');
        assert.equal(localNicknamesRow(row, null).username, 'alice (Boss)');

        assert.equal(cleanLocalNicknamesData('{bad json'), undefined, 'corrupt JSON returns undefined so existing valid nicknames are kept');
        const over = {};
        for (let i = 0; i < 230; i++) over[String(10000000000000000n + BigInt(i))] = `nick${i}`;
        assert.equal(Object.keys(JSON.parse(cleanLocalNicknamesData(JSON.stringify(over)))).length, 200, 'caps local nicknames at 200');
        ok('localNicknames supports replace/before/after for author & replies and validates/caps data');
    }

    // 49. betterFolders accordion single-open + startup collapse without recursive dispatch loops
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const expanded = new Set(['f1', 'f2', 'f3']);
        ctx.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = { getExpandedFolders: () => new Set(expanded) };
        }, 6909, []);
        __r(6909);

        const subs = new Map();
        const dispatched = [];
        const flux = {
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            dispatch(ev) {
                dispatched.push(ev);
                if (ev.type === 'TOGGLE_GUILD_FOLDER_EXPAND') {
                    if (expanded.has(ev.folderId)) expanded.delete(ev.folderId);
                    else expanded.add(ev.folderId);
                }
                for (const fn of (subs.get(ev.type) || [])) fn(ev);
            },
        };
        internal.setSetting('betterFolders', true);
        internal.setSetting('betterFoldersSingle', true);
        internal.setSetting('betterFoldersCollapseStart', true);
        internal.betterFoldersInit(flux);

        // Opening f2 closes f1 and f3 once without looping
        for (const fn of (subs.get('TOGGLE_GUILD_FOLDER_EXPAND') || [])) {
            fn({ type: 'TOGGLE_GUILD_FOLDER_EXPAND', folderId: 'f2' });
        }
        h.advance(10);
        assert.deepEqual([...expanded], ['f2'], 'keeps only newly opened folder expanded');
        assert.equal(dispatched.length, 2, 'dispatches exactly 2 collapses with anti-recursion guard');

        // CONNECTION_OPEN collapses remaining folder when betterFoldersCollapseStart is enabled
        for (const fn of (subs.get('CONNECTION_OPEN') || [])) fn({ type: 'CONNECTION_OPEN' });
        h.advance(500);
        assert.deepEqual([...expanded], [], 'collapses all folders on startup');
        ok('betterFolders single-open accordion and startup collapse work without recursion');
    }

    // 50. wordMute collapse/hide modes, long-message limit, reveal, and own/DM exclusions
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        ctx.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = { getCurrentUser: () => ({ id: '99999999999999999' }) };
        }, 1388, []);
        ctx.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = {
                getChannel: (cid) => cid === 'dm1' ? { id: 'dm1', type: 1, guild_id: null } : { id: cid, type: 0, guild_id: 'g1' },
            };
        }, 5155, []);
        __r(1388);
        __r(5155);

        internal.setSetting('wordMute', true);
        internal.setSetting('wordMuteList', 'crypto\n/giveaway\\s+now/i');
        internal.setSetting('wordMuteMode', 'collapse');
        internal.setSetting('wordMuteMaxChars', 500);
        internal.setSetting('wordMuteOwn', true);
        internal.setSetting('wordMuteDms', true);

        const base = { id: 'm1', channel_id: 'ch1', author: { id: '12345678901234567' }, content: 'Free crypto here', embeds: [{ title: 'x' }], attachments: [{ id: 'a' }] };
        const collapsed = internal.wordMuteApplyRow(base);
        assert.ok(collapsed.content.includes('crypto') && collapsed.content.includes('Muted'), 'collapse replaces message text with reason');
        assert.equal(collapsed.embeds.length, 0, 'collapse strips embeds');
        assert.equal(collapsed.attachments.length, 0, 'collapse strips attachments');

        internal.wordMuteRevealed.add('ch1:m1');
        assert.equal(internal.wordMuteApplyRow(base), base, 'revealed message passes through unchanged');
        internal.wordMuteRevealed.delete('ch1:m1');

        // Own message and DM are ignored when toggles are on
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { author: { id: '99999999999999999' } })), null, 'ignores own message');
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { channel_id: 'dm1' })), null, 'ignores DM message');

        // Long message (>500 chars or >12 lines)
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm2', content: 'a'.repeat(501) })), 'long message');
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3', content: Array(14).fill('x').join('\n') })), 'long message');

        // Hide mode returns null and tracks hidden key
        internal.setSetting('wordMuteMode', 'hide');
        assert.equal(internal.wordMuteApplyRow(Object.assign({}, base, { id: 'm4' })), null, 'hide mode drops row');
        assert.deepEqual(Array.from(internal.wordMuteChannelHidden('ch1')), ['ch1:m4'], 'tracks hidden key per channel');
        ok('wordMute collapse/hide, long-message checks, reveal, and own/DM exclusions work');
    }

    // 51. lastSeen passive Flux recording, 15s dedup, 500 LRU cap, relative summary, zero network calls
    {
        const h = createHarness();
        const { internal } = h;
        let fetched = 0;
        h.ctx.fetch = () => { fetched++; throw new Error('unexpected network call'); };

        internal.setSetting('lastSeen', true);
        internal.setSetting('lastSeenMessages', true);
        internal.setSetting('lastSeenTyping', true);
        internal.setSetting('lastSeenVoice', false);
        internal.setSetting('lastSeenPresence', true);

        const subs = new Map();
        const flux = { subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); } };
        internal.lastSeenInit(flux);

        const emit = (type, ev) => { for (const fn of (subs.get(type) || [])) fn(ev); };
        emit('MESSAGE_CREATE', { message: { author: { id: '12345678901234567', username: 'alice' } } });
        emit('VOICE_STATE_UPDATES', { voiceStates: [{ userId: '22345678901234567', channelId: 'vc1' }] });
        internal.lastSeenRecord('not-a-snowflake', 'message', 'bad');

        assert.equal(internal.lastSeenMap.has('12345678901234567'), true, 'records MESSAGE_CREATE');
        assert.equal(internal.lastSeenMap.has('22345678901234567'), false, 'respects lastSeenVoice=false');
        assert.equal(internal.lastSeenMap.has('not-a-snowflake'), false, 'rejects non-snowflake IDs');

        const firstAt = internal.lastSeenMap.get('12345678901234567').at;
        h.advance(5000);
        emit('MESSAGE_CREATE', { message: { author: { id: '12345678901234567', username: 'alice' } } });
        assert.equal(internal.lastSeenMap.get('12345678901234567').at, firstAt, '15s dedup suppresses duplicate write');

        h.advance(120000);
        assert.ok(internal.lastSeenSummary(internal.lastSeenMap.get('12345678901234567')).includes('2 minutes ago'));

        // LRU cap 500
        for (let i = 0; i < 520; i++) {
            internal.lastSeenRecord(String(30000000000000000n + BigInt(i)), 'online', `u${i}`);
        }
        assert.equal(internal.lastSeenMap.size, 500, 'caps lastSeenMap at 500 entries');
        assert.equal(fetched, 0, 'lastSeen performs zero network calls');
        ok('lastSeen passive Flux tracker handles toggles, dedup, 500 LRU cap, summaries, zero API calls');
    }

    // 52. noDelete upgrade: age auto-prune & JSON export
    {
        const h = createHarness();
        const { internal } = h;
        const now = h.getNow();
        internal.deleted.set('c:old', { id: 'old', channelId: 'c', savedAt: new Date(now - 10 * 86400000).toISOString(), message: { id: 'old', author: { username: 'a' }, content: 'old msg', timestamp: new Date(now - 10 * 86400000).toISOString() } });
        internal.deleted.set('c:new', { id: 'new', channelId: 'c', savedAt: new Date(now - 2 * 86400000).toISOString(), message: { id: 'new', author: { username: 'b' }, content: 'new msg', timestamp: new Date(now - 2 * 86400000).toISOString() } });
        internal.edits.set('c:eold', { id: 'eold', channelId: 'c', versions: [{ content: 'v1', at: new Date(now - 12 * 86400000).toISOString() }] });
        internal.edits.set('c:enew', { id: 'enew', channelId: 'c', versions: [{ content: 'v1', at: new Date(now - 1 * 86400000).toISOString() }] });

        internal.setSetting('noDeleteMaxDays', 0);
        assert.equal(internal.noDeletePruneByAge(false), 0, 'noDeleteMaxDays=0 keeps all entries');

        internal.setSetting('noDeleteMaxDays', 7);
        assert.equal(internal.settings.noDeleteMaxDays, 7, 'setSetting preserves numeric noDeleteMaxDays');
        assert.equal(internal.deleted.has('c:old'), false, 'setSetting auto-prunes old deleted message immediately');
        assert.equal(internal.deleted.has('c:new'), true);
        assert.equal(internal.edits.has('c:eold'), false, 'setSetting auto-prunes old edit history immediately');
        assert.equal(internal.edits.has('c:enew'), true);

        // Explicit prune removes subsequently injected stale items
        internal.deleted.set('c:old2', { id: 'old2', channelId: 'c', savedAt: new Date(now - 9 * 86400000).toISOString(), message: { id: 'old2', author: { username: 'a' }, content: 'stale', timestamp: new Date(now - 9 * 86400000).toISOString() } });
        assert.equal(internal.noDeletePruneByAge(false), 1, 'explicit noDeletePruneByAge removes stale item');

        let copied = '';
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { Clipboard: { setString: s => { copied = s; } } }; }, 7946, []);
        h.__r(7946);
        internal.noDeleteExportJson();
        const exported = JSON.parse(copied);
        assert.equal(exported.deleted.length, 1);
        assert.equal(exported.deleted[0].id, 'new');
        assert.equal(exported.edits.length, 1);
        assert.equal(exported.edits[0].id, 'enew');
        ok('noDelete age auto-prune and JSON export work accurately');
    }

    // 53. fixEmbeds upgrade: custom proxy host validation and spoiler link skipping
    {
        const h = createHarness();
        const { internal } = h;
        internal.setSetting('fixEmbeds', true);
        internal.setSetting('fixEmbedsCustomHosts', 'x=https://my.fx.example/path, bad=../evil, noproxy=localhost, instagram=instagramez.com');
        const hostMap = internal.fixCustomHostMap();
        assert.equal(hostMap.x, 'my.fx.example', 'strips scheme/path on valid custom host');
        assert.equal(hostMap.instagram, 'instagramez.com');
        assert.equal(hostMap.bad, undefined, 'rejects invalid domain with path traversal');
        assert.equal(hostMap.noproxy, undefined, 'rejects dotless hostname');

        const plain = internal.fixContent('look https://x.com/user/status/12345');
        assert.equal(plain, 'look https://my.fx.example/user/status/12345', 'uses validated custom host');

        internal.setSetting('fixEmbedsSkipSpoilers', true);
        const mixed = internal.fixContent('||https://x.com/u/status/1|| and https://x.com/u/status/2');
        assert.ok(mixed.startsWith('||https://x.com/u/status/1||'), 'skips link inside ||spoiler||');
        assert.ok(mixed.endsWith('https://my.fx.example/u/status/2'), 'still rewrites link outside spoiler');
        ok('fixEmbeds validates custom proxy domains and skips links inside spoiler tags');
    }

    // 54. sendGuardRail custom patterns, localBookmarks export/copy-link, and build.py multiline icon scanner
    {
        const h = createHarness();
        const { internal } = h;
        internal.setSetting('sendGuardRail', true);
        internal.setSetting('sendGuardRailCustom', 'secret-project\n/internal-\\d{3}/i\n/(?' + '<=no)lookbehind/');
        assert.equal(typeof internal.settings.sendGuardRailCustom, 'string', 'setSetting preserves string sendGuardRailCustom');

        const hit1 = internal.sendGuardSecrets('sharing secret-project notes');
        assert.ok(hit1 && hit1.includes('a blocked pattern'), 'warns on custom blocked word');
        const hit2 = internal.sendGuardSecrets('ref INTERNAL-404 please');
        assert.ok(hit2 && hit2.includes('a blocked pattern'), 'warns on custom /regex/i pattern');
        const clean = internal.sendGuardSecrets('ordinary harmless message');
        assert.equal(clean, null, 'passes non-matching text cleanly');
        const lbMiss = internal.sendGuardSecrets('nolookbehind');
        assert.equal(lbMiss, null, 'drops lookbehind custom pattern safely');

        // Non-boolean persistence for remaining new settings keys
        internal.setSetting('wordMuteList', 'foo');
        internal.setSetting('wordMuteMode', 'hide');
        internal.setSetting('wordMuteMaxChars', 800);
        assert.equal(internal.settings.wordMuteList, 'foo');
        assert.equal(internal.settings.wordMuteMode, 'hide');
        assert.equal(internal.settings.wordMuteMaxChars, 800);

        // localBookmarks upgrade wiring
        assert.ok(SRC.includes('tr("Copy message link")'), 'localBookmarks offers Copy message link');
        assert.ok(SRC.includes('"Export bookmarks"'), 'localBookmarks offers Export bookmarks');
        assert.ok(SRC.includes('tr("View edit history")'), 'noDelete offers View edit history');
        ok('sendGuardRail custom rules, localBookmarks export/copy-link, and non-boolean settings pass');
    }

    // 55. wordMute works on real non-Array ChannelMessages (#14561 forEach) and #9159 AST rows, preserving MessageRecord prototypes
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const seen = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default(params) {
                    seen.length = 0;
                    params.messages.forEach(msg => seen.push(msg.id));
                    return params;
                },
            };
        }, 14561, []);
        const stream = __r(14561).default;

        internal.setSetting('wordMute', true);
        internal.setSetting('wordMuteList', 'spamword');
        internal.setSetting('wordMuteMode', 'hide');

        // Simulated Discord ChannelMessages (non-Array object with .forEach)
        const cm = {
            _array: [
                { id: '1', channel_id: 'c1', content: 'buy spamword now', author: { id: '11111111111111111' } },
                { id: '2', channel_id: 'c1', content: 'hello friend', author: { id: '22222222222222222' } },
            ],
            forEach(fn, thisArg) { this._array.forEach(fn, thisArg); },
        };
        stream({ messages: cm, chatManager: {} });
        assert.deepEqual(seen, ['2'], 'ChannelMessages non-Array forEach drops muted row in hide mode');
        assert.deepEqual(Array.from(internal.wordMuteChannelHidden('c1')), ['c1:1'], 'records hidden key from ChannelMessages');

        // Collapse mode via #9159 RowGenerator AST without mutating raw MessageRecord
        internal.setSetting('wordMuteMode', 'collapse');
        assert.deepEqual(Array.from(internal.wordMuteChannelHidden('c1')), [], 'switching mode clears stale wordMuteHiddenKeys');
        const raw = { id: '1', channel_id: 'c1', content: 'buy spamword now', author: { id: '11111111111111111' } };
        const rendered = { id: '1', channelId: 'c1', content: [{ type: 'text', content: 'buy spamword now' }], embeds: [{}], attachments: [{}], stickerItems: [{}], components: [{}] };
        const out = internal.wordMuteMessageRow(rendered, raw);
        assert.equal(out.content[0].type, 'subtext', 'replaces AST array with subtext notice node');
        assert.ok(out.content[0].content[0].content.includes('spamword'), 'AST notice includes matched reason');
        assert.equal(out.embeds.length, 0);
        assert.equal(out.attachments.length, 0);
        assert.equal(out.stickerItems.length, 0);
        assert.equal(out.components.length, 0);
        assert.equal(raw.content, 'buy spamword now', 'preserves original raw content for long-press reveal check');

        // wordMuteApplyRow preserves MessageRecord class prototype
        class FakeRecord {
            constructor(data) { Object.assign(this, data); }
            hasFlag() { return true; }
        }
        const rec = new FakeRecord(raw);
        const cloned = internal.wordMuteApplyRow(rec);
        assert.equal(typeof cloned.hasFlag, 'function', 'preserves MessageRecord prototype');
        assert.equal(cloned.hasFlag(), true);
        ok('wordMute handles non-Array ChannelMessages, #9159 AST collapse, and MessageRecord prototypes');
    }

    // 56. lastSeen 2-arg RTNFileManager.readFile persistence, 500 trim on merge, PRESENCE_UPDATES batch & invisible skip
    {
        const h = createHarness();
        const { internal } = h;
        const readCalls = [];
        const stored = Array.from({ length: 495 }, (_, i) => ({
            id: String(40000000000000000n + BigInt(i)),
            name: `old${i}`,
            kind: 'message',
            at: h.getNow() - 60000 - i * 1000,
        }));
        internal.initFiles({
            getConstants: () => ({ DocumentsDirPath: '/data/user/0/com.discord/files/' }),
            fileExists: async (p) => p.endsWith('/fifix-lastseen.json'),
            readFile: async (...args) => {
                readCalls.push(args);
                if (args[0].endsWith('/fifix-lastseen.json')) return JSON.stringify(stored);
                return '{}';
            },
            writeFile: async () => {},
        });
        internal.setSetting('lastSeen', true);
        internal.setSetting('lastSeenPresence', true);

        // Live events arriving before async file read resolves (10 live + 495 stored -> trimmed to 500)
        for (let i = 0; i < 10; i++) {
            internal.lastSeenRecord(String(50000000000000000n + BigInt(i)), 'typing', `live${i}`);
        }
        internal.lastSeenLoad();
        await h.flush();

        const lsRead = readCalls.find(a => typeof a[0] === 'string' && a[0].endsWith('/fifix-lastseen.json'));
        assert.ok(lsRead, 'lastSeenLoad called readFile with DocumentsDirPath + /fifix-lastseen.json');
        assert.equal(lsRead.length, 2, 'uses 2-arg RTNFileManager.readFile(path, "utf8") signature');
        assert.equal(lsRead[1], 'utf8');
        assert.equal(internal.lastSeenMap.size, 500, 'trims merged disk+live entries to 500 max');
        assert.equal(internal.lastSeenMap.has('50000000000000009'), true, 'keeps newest live entry after trim');

        // PRESENCE_UPDATES batch + invisible/offline exclusion
        const subs = new Map();
        internal.lastSeenInit({ subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); } });
        for (const fn of (subs.get('PRESENCE_UPDATES') || [])) {
            fn({
                updates: [
                    { user: { id: '60000000000000001', username: 'vis' }, status: 'dnd' },
                    { user: { id: '60000000000000002', username: 'off' }, status: 'offline' },
                    { user: { id: '60000000000000003', username: 'inv' }, status: 'invisible' },
                ],
            });
        }
        assert.equal(internal.lastSeenMap.has('60000000000000001'), true, 'records active user from PRESENCE_UPDATES');
        assert.equal(internal.lastSeenMap.has('60000000000000002'), false, 'skips offline status');
        assert.equal(internal.lastSeenMap.has('60000000000000003'), false, 'skips invisible status');
        ok('lastSeen uses 2-arg readFile, trims merged LRU to 500, and handles PRESENCE_UPDATES batches');
    }

    // 57. noDelete numeric epoch-ms edit versions, Moment-like timestamp + BigInt export safety, deferred sheet open
    {
        const h = createHarness();
        const { internal } = h;
        const now = h.getNow();
        internal.edits.set('c:numOld', { id: 'numOld', channelId: 'c', versions: [{ content: 'old', at: now - 10 * 86400000 }] });
        internal.edits.set('c:numNew', { id: 'numNew', channelId: 'c', versions: [{ content: 'new', at: now - 2 * 86400000 }] });
        internal.deleted.set('c:mom', {
            id: 'mom',
            channelId: 'c',
            savedAt: now - 1 * 86400000,
            message: { id: 'mom', author: { username: 'm' }, content: 'hi', timestamp: { toISOString: () => '2026-12-06T08:00:00.000Z', valueOf: () => now - 86400000 } },
        });
        internal.setSetting('noDeleteMaxDays', 7);
        assert.equal(internal.edits.has('c:numOld'), false, 'prunes numeric epoch-ms edit timestamp older than 7d');
        assert.equal(internal.edits.has('c:numNew'), true, 'keeps recent numeric epoch-ms edit timestamp');
        assert.ok(internal.noDeleteFormatAt(now).startsWith('2026-12-07'), 'formats numeric epoch-ms timestamp cleanly');

        let copied = '';
        h.ctx.__d((g, r, id, ia, m) => { m.exports = { Clipboard: { setString: s => { copied = s; } } }; }, 7946, []);
        h.__r(7946);
        internal.noDeleteExportJson();
        const parsed = JSON.parse(copied);
        assert.equal(parsed.deleted[0].timestamp, '2026-12-06T08:00:00.000Z', 'normalizes Moment-like timestamp in export');
        assert.ok(SRC.includes('later(() => noDeleteViewHistory(key, message), 60)'), 'defers edit history sheet open after hideActionSheet');
        ok('noDelete handles numeric edit timestamps, Moment-like export normalization, and deferred sheet open');
    }

    // 58. betterFolders defers mid-dispatch collapse, guards non-iterable store return, and resets startup flag on LOGOUT
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        let ret = { weird: true };
        ctx.__d((g, r, id, ia, m, e) => {
            Object.defineProperty(e, '__esModule', { value: true });
            e.default = { getExpandedFolders: () => ret };
        }, 6909, []);
        __r(6909);

        let dispatching = true;
        const dispatched = [];
        const subs = new Map();
        const flux = {
            isDispatching: () => dispatching,
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            dispatch(ev) {
                if (dispatching) throw new Error('Cannot dispatch in the middle of a dispatch');
                dispatched.push(ev);
                if (ret instanceof Set) ret.delete(ev.folderId);
            },
        };
        internal.setSetting('betterFolders', true);
        internal.setSetting('betterFoldersCollapseStart', true);
        internal.betterFoldersInit(flux);

        // Non-iterable store return does not throw
        assert.equal(internal.betterFoldersCollapseAll(null), 0, 'guards non-iterable getExpandedFolders return');

        // Mid-dispatch defers safely
        ret = new Set(['a', 'b']);
        internal.betterFoldersCollapseAll(null);
        assert.equal(dispatched.length, 0, 'does not dispatch synchronously while isDispatching() is true');
        dispatching = false;
        h.advance(10);
        assert.equal(dispatched.length, 2, 'flushes deferred collapse once dispatch completes');

        // LOGOUT resets started flag so next account's CONNECTION_OPEN collapses again
        ret = new Set(['c']);
        for (const fn of (subs.get('CONNECTION_OPEN') || [])) fn({ type: 'CONNECTION_OPEN' });
        h.advance(500);
        assert.equal(ret.size, 0, 'first CONNECTION_OPEN collapses');
        for (const fn of (subs.get('LOGOUT') || [])) fn({ type: 'LOGOUT' });
        ret = new Set(['d']);
        for (const fn of (subs.get('CONNECTION_OPEN') || [])) fn({ type: 'CONNECTION_OPEN' });
        h.advance(500);
        assert.equal(ret.size, 0, 'second CONNECTION_OPEN after LOGOUT collapses again');
        ok('betterFolders defers mid-dispatch calls, guards non-iterables, and resets on LOGOUT');
    }

    // 59. Static RTNFileManager signature check, stronger ReDoS rejection, and escaped-pipe spoilers in fixEmbeds
    {
        const h = createHarness();
        const { internal } = h;
        assert.equal(/files\.readFile\(\s*["']documents["']/.test(SRC), false, 'no invalid 3-arg files.readFile("documents", ...) calls remain');
        assert.equal(/files\.writeFile\(\s*path\s*,/.test(SRC), false, 'no invalid 3-arg files.writeFile(path, ...) calls remain');

        const redos = [
            '/(a{1,5}){1,5}/i',
            '/((a+))+$/i',
            '/(foo)\\1+/i',
            '/safe\\d+/i',
        ].join('\n');
        const rules = internal.compileWordRules(redos, 80);
        assert.equal(rules.length, 1, 'rejects curly nested quantifiers, nested group quantifiers, and quantified backrefs');
        assert.equal(rules[0].label, '/safe\\d+/i');

        internal.setSetting('fixEmbeds', true);
        internal.setSetting('fixEmbedsSkipSpoilers', true);
        const s1 = internal.fixContent('||part1 \\| https://x.com/u/status/1|| and https://x.com/u/status/2');
        assert.ok(s1.startsWith('||part1 \\| https://x.com/u/status/1||'), 'escaped pipe inside spoiler keeps spoiler intact');
        assert.ok(s1.includes('fixupx.com/u/status/2') || s1.includes('fxtwitter.com/u/status/2'), 'still rewrites link outside spoiler');
        ok('RTNFileManager call signatures, ReDoS guard, and escaped-pipe spoiler scanning pass');
    }

    // 60. typingAvatarsMax stays numeric (0..6), heals legacy booleans, 0 = Infinity, and TypingAvatarsSettings switches sync
    {
        const h = createHarness();
        const { internal, ctx, __r } = h;
        const defineMod = (id, exp) => ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id);
        const el = (type, props, ...children) => ({
            type, props: Object.assign({}, props || {}, { children: children.length <= 1 ? children[0] : children }),
        });
        defineMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' });
        defineMod(19, {
            createElement: el, useState: v => [v, () => {}], useEffect: () => {},
            useMemo: f => f(), useCallback: f => f, useRef: v => ({ current: v }),
        });
        defineMod(7746, { TableRowGroup: 'TableRowGroup' });
        defineMod(7954, { TableSwitchRow: 'TableSwitchRow' });
        __r(17);
        __r(19);

        internal.setSetting('typingAvatars', true);
        // Legacy boolean recovery in migrateSettings
        assert.equal(internal.migrateSettings({ typingAvatarsMax: false }).typingAvatarsMax, 0, 'false recovers to 0 (unlimited)');
        assert.equal(internal.migrateSettings({ typingAvatarsMax: true }).typingAvatarsMax, 3, 'true recovers to default 3');
        // Invalid values rejected
        assert.equal(internal.setSetting('typingAvatarsMax', true), false);
        assert.equal(internal.setSetting('typingAvatarsMax', false), false);
        assert.equal(internal.setSetting('typingAvatarsMax', -1), false);
        assert.equal(internal.setSetting('typingAvatarsMax', 7), false);
        assert.equal(internal.setSetting('typingAvatarsMax', 2.5), false);
        assert.equal(internal.settings.typingAvatarsMax, 3);

        const findSwitches = tree => {
            const out = [];
            const walk = n => {
                if (!n || typeof n !== 'object') return;
                if (Array.isArray(n)) { n.forEach(walk); return; }
                const p = n.props || {};
                if (n.type === 'TableSwitchRow') out.push(p);
                if (p.child) walk(p.child);
                if (p.children) walk(p.children);
            };
            walk(tree);
            return out;
        };

        // Turn ON "Show every avatar that fits" -> 0 (Infinity)
        let rows = findSwitches(internal.TypingAvatarsSettings());
        const autoRow = rows.find(r => r.label === 'Show every avatar that fits');
        assert.ok(autoRow && rows.length === 7, 'renders 1..6 avatar switches plus Show every avatar that fits');
        autoRow.onValueChange(true);
        assert.strictEqual(internal.settings.typingAvatarsMax, 0);
        assert.strictEqual(internal.typingAvatarMax(), Infinity);

        // Tap each 1..6 switch: turns auto OFF and activates exact n (singular "1 avatar", plural "2..6 avatars")
        for (const n of [1, 2, 3, 4, 5, 6]) {
            const label = n === 1 ? '1 avatar' : `${n} avatars`;
            rows = findSwitches(internal.TypingAvatarsSettings());
            const pick = rows.find(r => r.label === label);
            assert.ok(pick, `row ${label} exists`);
            pick.onValueChange(true);
            assert.strictEqual(internal.settings.typingAvatarsMax, n);
            assert.strictEqual(internal.typingAvatarMax(), n);
            const after = findSwitches(internal.TypingAvatarsSettings());
            const active = after.filter(r => r.value === true).map(r => r.label);
            assert.equal(JSON.stringify(active), JSON.stringify([label]), `only ${label} is active`);
            // Toggling active n OFF cleanly reverts to 0 ("Show every avatar that fits")
            after.find(r => r.label === label).onValueChange(false);
            assert.strictEqual(internal.settings.typingAvatarsMax, 0);
        }
        // Toggling auto OFF returns to default 3
        rows = findSwitches(internal.TypingAvatarsSettings());
        rows.find(r => r.label === 'Show every avatar that fits').onValueChange(false);
        assert.strictEqual(internal.settings.typingAvatarsMax, 3);
        ok('typingAvatarsMax stays numeric 0..6, heals booleans, honors 0=Infinity, and switches sync cleanly');
    }

    // 61. Every single settings key preserves its primitive type through setSetting() (no silent boolean coercion)
    {
        const h = createHarness();
        const { internal } = h;
        const defs = internal.defaultSettings();
        const numCands = [0, 1, 2, 3, 4, 5, 6, 7, 10, 15, 20, 30, 45, 50, 60, 90, 100, 120, 300, 500, 800, 1200];
        for (const [k, def] of Object.entries(defs)) {
            if (typeof def === 'number') {
                let changed = false;
                for (const c of numCands) {
                    if (c === def) continue;
                    internal.setSetting(k, c);
                    assert.equal(typeof internal.settings[k], 'number', `numeric setting ${k} coerced on value ${c}`);
                    if (internal.settings[k] !== def) changed = true;
                }
                assert.ok(changed, `numeric setting ${k} accepts at least one non-default number`);
                internal.setSetting(k, def);
            } else if (typeof def === 'string') {
                internal.setSetting(k, def === '' ? 'probe' : def + '_x');
                assert.equal(typeof internal.settings[k], 'string', `string setting ${k} coerced to non-string`);
                internal.setSetting(k, '');
                assert.equal(typeof internal.settings[k], 'string', `string setting ${k} coerced on empty string`);
                internal.setSetting(k, def);
            }
        }
        ok(`all ${Object.keys(defs).length} settings keys preserve their primitive type in setSetting()`);
    }

    // 62. Interactive toggle audit across all zero-arg *Settings() screens (switches + radios)
    {
        const screenNames = [...SRC.matchAll(/^    function ([A-Z][A-Za-z0-9_]*Settings[A-Za-z0-9_]*)\(\)\s*\{/gm)].map(m => m[1]);
        assert.ok(screenNames.length >= 100, 'discovered all *Settings screens');
        const defs = {}, cache = {};
        const el = (type, props, ...children) => ({
            type, props: Object.assign({}, props || {}, { children: children.length <= 1 ? children[0] : children }),
        });
        const uiCtx = {
            console: { log() {}, warn() {}, error() {}, info() {}, debug() {} },
            setTimeout: () => 0, clearTimeout: () => {}, setInterval: () => 0, clearInterval: () => {},
            Promise, Map, Set, WeakMap, WeakSet, Symbol, Proxy, Reflect,
            Object, Array, Function, Boolean, Number, String, RegExp, Date, Error, TypeError, RangeError, JSON, Math,
            parseInt, parseFloat, isNaN, isFinite, encodeURIComponent, decodeURIComponent,
            Uint8Array, ArrayBuffer, DataView, URL, URLSearchParams,
            __d: (f, id) => { defs[id] = f; },
            __r: id => {
                if (cache[id]) return cache[id].exports;
                if (!defs[id]) return undefined;
                const m = { exports: {} }; cache[id] = m;
                defs[id].call(uiCtx, uiCtx, uiCtx.__r, uiCtx.__r, uiCtx.__r, m);
                return m.exports;
            },
        };
        uiCtx.globalThis = uiCtx; uiCtx.global = uiCtx;
        vm.createContext(uiCtx);
        const modSrc = SRC
            .replace('const features = /*__FEATURES__*/{};', 'const features = new Proxy({}, { get: (t, k) => k === "toJSON" ? undefined : true });')
            .replace('global.__fifixPatches = Object.freeze(', `global.__screens = { ${screenNames.join(', ')}, defaultSettings, settings }; global.__fifixPatches = Object.freeze(`);
        vm.runInContext(modSrc, uiCtx);
        const defMod = (id, exp) => { uiCtx.__d((g, r, i, ia, m) => { m.exports = exp; }, id); };
        defMod(17, {
            View: 'View', Text: 'Text', ScrollView: 'ScrollView', Pressable: 'Pressable',
            TouchableOpacity: 'TouchableOpacity', TextInput: 'TextInput', Image: 'Image',
            Switch: 'Switch', Modal: 'Modal', FlatList: 'FlatList',
            StyleSheet: { create: x => x, hairlineWidth: 1, flatten: x => x },
            Platform: { OS: 'android', Version: 35 },
            Dimensions: { get: () => ({ width: 360, height: 800, scale: 2, fontScale: 1 }) },
            LayoutAnimation: { configureNext: () => {}, Presets: { easeInEaseOut: {} } },
            Vibration: { vibrate: () => {} }, Clipboard: { setString: () => {} },
            Alert: { alert: () => {} }, Linking: { openURL: () => Promise.resolve() }, NativeModules: {},
        });
        defMod(19, {
            createElement: el, useState: v => [typeof v === 'function' ? v() : v, () => {}],
            useEffect: () => {}, useLayoutEffect: () => {}, useMemo: f => f(), useCallback: f => f,
            useRef: v => ({ current: v }), Fragment: 'Fragment', memo: f => f,
        });
        defMod(7746, { TableRowGroup: 'TableRowGroup' });
        defMod(7954, { TableSwitchRow: 'TableSwitchRow' });
        defMod(7443, { TableRow: 'TableRow' });
        defMod(7745, { TableRadioGroup: 'TableRadioGroup' });
        defMod(7747, { TableRadioRow: 'TableRadioRow' });
        uiCtx.__r(17); uiCtx.__r(19);
        const s = uiCtx.__screens;
        const defaults = s.defaultSettings();
        for (const [k, v] of Object.entries(defaults)) if (typeof v === 'boolean') s.settings[k] = true;
        const assertTypes = ctxLabel => {
            for (const [k, def] of Object.entries(defaults)) {
                assert.equal(typeof s.settings[k], typeof def, `${ctxLabel}: settings.${k} type changed to ${typeof s.settings[k]}`);
            }
        };
        let toggles = 0;
        for (const name of screenNames) {
            const walk = (n, d = 0) => {
                if (!n || typeof n !== 'object' || d > 25) return;
                if (Array.isArray(n)) { n.forEach(x => walk(x, d)); return; }
                const p = n.props || {};
                if (n.type === 'TableSwitchRow' && typeof p.onValueChange === 'function' && !p.disabled) {
                    p.onValueChange(!p.value); assertTypes(`${name}:${p.label}`);
                    p.onValueChange(p.value); assertTypes(`${name}:${p.label}:restore`);
                    toggles++;
                }
                if (n.type === 'TableRadioGroup' && typeof p.onChange === 'function') {
                    const ch = Array.isArray(p.children) ? p.children : [p.children];
                    for (const r of ch) if (r && r.props && 'value' in r.props) { p.onChange(r.props.value); assertTypes(`${name}:${p.title}`); toggles++; }
                }
                if (p.child) walk(p.child, d + 1);
                if (p.children) walk(p.children, d + 1);
            };
            walk(s[name]());
        }
        assert.ok(toggles >= 350, `exercised ${toggles} switch/radio controls across ${screenNames.length} screens`);
        ok(`interactive audit passed: ${toggles} switches/radios across ${screenNames.length} screens preserved all types`);
    }

    // 63. Single-feature module selection includes UserStore (#1388) and Perk proto (#1401) for all Nitro gate unlocks
    {
        for (const feat of ['freeNitro', 'appIcons', 'nitroThemes', 'unlockStreamQuality', 'unlockSoundboard', 'typingIndicatorUnlock']) {
            const re = new RegExp(`if \\(features\\.${feat}\\) selectModules\\(\\[([^\\]]+)\\]\\)`);
            const m = SRC.match(re);
            assert.ok(m, `selectModules entry found for ${feat}`);
            const ids = m[1].split(',').map(x => Number(x.trim()));
            assert.ok(ids.includes(1388), `${feat} selects UserStore #1388`);
            assert.ok(ids.includes(1401), `${feat} selects Perk proto #1401`);
            assert.ok(ids.includes(10081) && ids.includes(10082), `${feat} selects #10081 and #10082`);
        }
        const mTi = SRC.match(/if \(features\.typingIndicatorUnlock\) selectModules\(\[([^\]]+)\]\)/);
        const tiIds = mTi[1].split(',').map(x => Number(x.trim()));
        for (const id of [1394, 2110, 2174, 14579, 14581, 14584, 14596, 17136, 17981, 17982, 17985, 17986, 17987, 17988, 18033]) {
            assert.ok(tiIds.includes(id), `typingIndicatorUnlock selects #${id}`);
        }
        ok('all Nitro perk unlock features select #1388/#1401/#10081/#10082 and typingIndicatorUnlock selects all 355.10 modules');
    }

    // 64. #12: Expanded message bar clamps DCDChatInput height & maxHeight to visible cap so long drafts scroll natively
    {
        const h = createHarness({ expandBar: true });
        const defMod = (id, exp) => { h.ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id); return h.ctx.__r(id); };
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        defMod(19, {
            Fragment: 'Fragment', createElement: ce,
            cloneElement: (el, patch) => ({ type: el.type, props: Object.assign({}, el.props, patch) }),
            useState: v => [typeof v === 'function' ? v() : v, () => {}],
            useEffect: () => {}, useMemo: f => f(), useCallback: f => f, useRef: v => ({ current: v }),
        });
        defMod(17, {
            View: 'View', Text: 'Text', Modal: 'Modal', Pressable: 'Pressable',
            Dimensions: { get: () => ({ width: 412, height: 915 }) },
            StyleSheet: { flatten: s => (Array.isArray(s) ? Object.assign({}, ...s.filter(Boolean)) : (s || {})) },
        });
        h.internal.setSetting('expandBar', true);
        const eb = h.internal.expandBar;
        let lastTarget = 0;
        eb.live = {
            textFieldMinHeight: { get: () => 44 },
            textFieldHeight: { set: v => { lastTarget = v; } },
        };
        eb.worklets = {
            cap: r => (r > 0 ? 460 : 140),
            withTiming: v => v, duration: 150, easing: x => x,
        };
        eb.pill = true;

        // Open bar with a SHORT draft (90dp < 460dp cap): top-aligned, hugs 90dp, never sets hardcoded maxHeight: 4000
        h.internal.expandBarContent({ nativeEvent: { height: 90 } });
        h.internal.expandBarSet(true);
        assert.equal(lastTarget, 460, 'expanded bar animates to worklet cap 460');
        const shortProps = h.internal.expandBarProps({ maxHeight: 140, onChangeContentSize: () => {} }, true);
        assert.equal(shortProps.maxHeight, 460, 'expanded maxHeight uses visible cap (not 4000)');
        assert.equal(shortProps.scrollEnabled, true, 'expanded bar enables native scroll');
        assert.equal(shortProps.nestedScrollEnabled, true, 'expanded bar enables nestedScrollEnabled');
        const shortStyle = h.internal.expandBarStyle({ flex: 1 }, true);
        assert.equal(shortStyle.minHeight, 90, 'short draft stays at content height so it sits at the top');
        assert.equal(shortStyle.height, undefined, 'short draft does not force full box height');
        assert.equal(shortStyle.maxHeight, 460, 'short draft caps maxHeight at 460');
        assert.equal(shortStyle.flexShrink, 1, 'expanded text view allows flexShrink');

        // Shrink-wrap guard: small onLayout (60dp) matching short draft must NOT trap typing OR pasting a 1200dp draft before next onLayout
        eb.content = 60;
        h.internal.expandBarLayout({ nativeEvent: { layout: { height: 60 } } });
        assert.equal(h.internal.expandBarVisibleCap(), 460, 'shrink-wrap guard keeps full cap for short draft');

        // LONG overflowing draft (1200dp > 460dp cap — issue #12): even with stale 60dp box, falls back to 460 so it grows & scrolls
        h.internal.expandBarContent({ nativeEvent: { height: 1200 } });
        const longStyle = h.internal.expandBarStyle({ flex: 1 }, true);
        assert.equal(longStyle.minHeight, 460, 'overflowing draft clamps minHeight to cap');
        assert.equal(longStyle.height, 460, 'overflowing draft sets exact height so Android EditText scrolls');
        assert.equal(longStyle.maxHeight, 460, 'overflowing draft caps maxHeight at cap');

        // Keyboard opens while expanded: wrapper onLayout shrinks to 280dp → cap & style follow immediately
        h.internal.expandBarLayout({ nativeEvent: { layout: { height: 280 } } });
        assert.equal(h.internal.expandBarVisibleCap(), 280, 'onLayout shrink updates visible cap to 280');
        const kbStyle = h.internal.expandBarStyle({ flex: 1 }, true);
        const kbProps = h.internal.expandBarProps({ maxHeight: 140 }, true);
        assert.equal(kbStyle.height, 280, 'height follows keyboard-shrunk wrapper');
        assert.equal(kbProps.maxHeight, 280, 'native maxHeight prop follows keyboard-shrunk wrapper');

        // Wrapper view passes onLayout and clips overflow while open
        const wrapped = h.internal.expandBarWrap(p => ce('DCDChatInput', { style: { flex: 1 }, maxHeight: p.maxHeight }));
        const frag = wrapped({ maxHeight: 140, onChangeContentSize: () => {} });
        const boxView = Array.isArray(frag.props.children) ? frag.props.children[0] : frag.props.children;
        assert.equal(typeof boxView.props.onLayout, 'function', 'fifix-expand-text attaches onLayout');
        assert.equal(boxView.props.style.overflow, 'hidden', 'open wrapper clips overflow');
        assert.equal(boxView.props.style.maxHeight, '100%', 'open wrapper caps maxHeight to 100%');
        assert.equal(boxView.props.children.props.maxHeight, 280, 'child DCDChatInput receives clamped maxHeight');

        // Collapsing resets measured box height and leaves stock maxHeight alone
        h.internal.expandBarSet(false);
        assert.equal(eb.box, 0, 'closing expanded bar resets measured box height');
        const closedProps = h.internal.expandBarProps({ maxHeight: 140 }, false);
        assert.equal(closedProps.maxHeight, 140, 'collapsed bar preserves stock maxHeight');
        assert.equal(closedProps.scrollEnabled, undefined, 'collapsed bar does not override scrollEnabled');
        ok('#12: expanded message bar clamps overflowing height/maxHeight to visible cap and tracks onLayout');
    }

    // 65. SS #2: TypingIndicatorUnlockSettings uses subLabel (not dropped description) + static check across all Row/Switch elements
    {
        const h = createHarness({ typingIndicatorUnlock: true });
        const defMod = (id, exp) => { h.ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id); return h.ctx.__r(id); };
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        defMod(19, { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f });
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' });
        defMod(7746, { TableRowGroup: 'TableRowGroup' });
        defMod(7443, { TableRow: 'TableRow' });
        h.internal.setSetting('typingIndicatorUnlock', true);
        const tree = h.internal.TypingIndicatorUnlockSettings();
        const rows = [];
        const walk = n => {
            if (!n || typeof n !== 'object') return;
            if (Array.isArray(n)) { n.forEach(walk); return; }
            if (n.type === 'TableRow' && n.props) rows.push(n.props);
            if (n.props && n.props.children) walk(n.props.children);
        };
        walk(tree);
        assert.equal(rows.length, 2, 'TypingIndicatorUnlockSettings renders both info rows');
        for (const r of rows) {
            assert.ok(typeof r.subLabel === 'string' && r.subLabel.length > 10, `row "${r.label}" has visible subLabel`);
            assert.equal(r.description, undefined, `row "${r.label}" does not use dropped description prop`);
        }
        // Static guard: no el(Row|Switch, { ... description: ... }) anywhere in bootstrap.js
        const badRows = [];
        const re = /el\(\s*(?:Row|ui\.TableRow|Switch|ui\.TableSwitchRow)\s*,\s*\{([\s\S]{0,400}?)\}\s*[,)]/g;
        let m;
        while ((m = re.exec(SRC))) {
            if (/\bdescription\s*:/.test(m[1])) badRows.push(SRC.slice(0, m.index).split('\n').length);
        }
        assert.deepEqual(badRows, [], `no TableRow/TableSwitchRow may pass dropped description prop (found at lines: ${badRows.join(',')})`);
        ok('TypingIndicatorUnlockSettings uses subLabel and zero TableRow/TableSwitchRow elements use description:');
    }

    // 66. Bug-hunt hardening: viewerTarget rejects id-less objects, persistentDraftsLoad checks fileExists first, fetchWithTimeout suppresses loser AbortError
    {
        const h = createHarness({ persistentDrafts: true });
        const defMod = (id, exp) => { h.ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id); return h.ctx.__r(id); };
        const meNoId = {};
        let cur = meNoId;
        defMod(1388, { default: { getCurrentUser: () => cur } });
        assert.equal(h.internal.viewerTarget({}), false, 'distinct id-less object never matches id-less current user');
        assert.equal(h.internal.viewerTarget(meNoId), true, 'exact same current user reference matches');
        cur = { id: '42' };
        assert.equal(h.internal.viewerTarget({}), false, 'id-less object does not match user with id');
        assert.equal(h.internal.viewerTarget({ id: '42' }), true, 'matching id matches viewer');
        assert.equal(h.internal.viewerTarget({ id: '99' }), false, 'other user id rejected');

        // persistentDraftsLoad calls fileExists before readFile
        let existsCalls = 0, readCalls = 0;
        const fm = {
            getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
            fileExists: () => { existsCalls++; return Promise.resolve(false); },
            readFile: () => { readCalls++; return Promise.reject(new Error('ENOENT')); },
            writeFile: () => Promise.resolve(),
        };
        h.internal.initFiles(fm);
        h.internal.persistDraftState.loaded = false;
        h.internal.persistentDraftsLoad();
        await new Promise(r => setTimeout(r, 30));
        assert.ok(existsCalls >= 1, 'persistentDraftsLoad checked fileExists');
        assert.equal(readCalls, 0, 'persistentDraftsLoad skipped readFile when file does not exist');

        // fetchWithTimeout: when timeout wins and fetch later rejects (AbortError), no unhandled rejection escapes
        const unhandled = [];
        const onRej = e => unhandled.push(e);
        process.on('unhandledRejection', onRej);
        try {
            let rejectFetch;
            h.ctx.fetch = () => new Promise((_, rej) => { rejectFetch = rej; });
            let errMsg = '';
            const pending = h.internal.fetchWithTimeout('https://example.invalid', {}, 10);
            pending.catch(e => { errMsg = String(e && e.message || e); });
            h.advance(20);
            await h.flush();
            assert.equal(errMsg, 'timeout', 'fetchWithTimeout rejected with timeout');
            rejectFetch(new Error('AbortError'));
            await h.flush();
            await new Promise(r => setTimeout(r, 25));
            assert.equal(unhandled.length, 0, 'losing fetch rejection is swallowed after timeout');
        } finally {
            process.removeListener('unhandledRejection', onRej);
        }
        ok('viewerTarget id-less guard, persistentDraftsLoad fileExists guard, and fetchWithTimeout loser rejection handling');
    }

    console.log(`\nissue regressions OK: ${passed}/${passed} passed`);
    process.exit(0);
}

run().catch(err => {
    console.error(err);
    process.exit(1);
});
