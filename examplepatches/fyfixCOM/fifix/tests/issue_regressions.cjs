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
    const probe = 'global.__fifixTest = { reminders, reactionFaces, WhoReactedSheet, soundOff, callWatch, autoLeaveState, sleepTimerState, voiceSleepStart, BookmarkNoteSheet, AI_DRAFT_PRESETS, aiDraftUndoable, FreeNitroSettings, FEATURE_ICONS, PAGE_SWITCHES, activeFeatureKeys, exitSafeMode, hiddenFeatureKeys, featureSummary, enabled, settingsSections, status, hubBackgroundColor, hubBackgroundValue, HubBackgroundControls, FifixHubPage, hubSearchRows, serverNativeExperiment, serverNativePrepare, serverNativeStop, serverNativeOpen, ImageZoomSheet, imageZoomClamp, imageZoomFit, imageZoomBound, imageZoomAt, imageZoomAttachment, favouriteTagsClean, favouriteTagsSet, favouriteTags, favouriteGifKey, favouriteFilter, favouriteTagSheet, FavouriteGifTagsEditor, favouriteGifEvent, favouriteGifInit, favouriteGifSearch, favouriteGifNoResults, translateScopeTargetsClean, translateScopeSet, translateScopeTarget, translateTarget, translateRow, translateReply, translateBatch, translate, translateScopeBlocked, translateToggleScope, bookmarkCleanTags, localBookmarkSetTags, serverSettingsOverview, serverSettingsRequestMembers, serverSettingsCopySnapshot, sessionKeeper, sessionKeeperHold, sessionKeeperState, hookAuthStore, aiTextRequest, aiTextAnswer, aiDraftButtons, composerBars, composerField, AiDraftButton, sharpEmojiCornersHook, roundedStyle, AiTextHelperSettings, featureSearch, featureMatches, draftPreviewParts, serverHiddenBarProps, sentHistory, sentHistoryLoad, sentHistoryRecord, sentHistoryKey, sentHistoryData, serverEdits, serverEditSet, serverEditClean, serverEditData, serverSettingsSnapshot, serverInfoMenu, localBookmarksImportJson, persistentDraftsInit, listeners, notify, localBookmarkSetNote, localBookmarksSanitize, localBookmarksMap, reopenDiscord, settingsSnapshot, nitroThemeSet, nitroTheme, settings, defaultSettings, setSetting, acceptedSetting, migrateSettings, featureFor, safeDecodeUri, fetchWithTimeout, backupContents, backupIsDefault, backupText, backupParse, backupApply, rearmFeatureInits, sanitizeThemeSpec, sanitizeCustomIconPack, customThemes, BUILTIN_THEMES, platformChanged, platformSubscribe, currentId, rawDeleted, debugLogStart, diagnosticsText, fifixFlux, safeStoreListen, quest, questRetryAfter, questTask, questDesktopOnly, questDesktopOnlyQuest, questsScan, questsSettingChanged, badges, badgeStartGame, badgeProblem, badgeGrantHours, BadgeGrantPanel, badgeNowCard, attentionState, attentionLine, attentionDetails, attentionCopyDetails, questsTryAgain, badgesStart, badgesSettingChanged, badgeTryAgain, badgePresence, bgKeepAlive, bgDataSyncRemaining, backgroundSync, bgKeepAliveDetach, persistDeleted, staffTagKind, staffTag, autoMuteGuildState, keepScreenAwakeSync, deleted, edits, noDeleteDismiss, noDeletePruneByAge, noDeleteExportJson, noDeleteFormatAt, fixCustomHostMap, fixContent, messagePlainText, sendGuardSecrets, sendGuardReasons, textExtrasStyle, textExtrasCommand, messageLinkList, translateOutgoingParse, translateOutgoingMask, translateOutgoingFetch, textMacrosExpand, extractCodeBlocks, quoteForwardPayload, keywordAlertsMatch, callTimerState, persistDraftState, persistentDraftsLoad, typingAvatarIds, typingAvatarMax, typingAvatarsBar, TypingAvatarsSettings, TypingIndicatorUnlockSettings, typingIndicatorUnlockConfig, viewerTarget, expandBar, expandBarCap, expandBarVisibleCap, expandBarLayout, expandBarStyle, expandBarProps, expandBarContent, expandBarSet, expandBarWrap, expandBarHeights, expandBarScale, expandBarSyncScale, nativeRegistry, wakeLockState, compileWordRules, matchWordRules, cleanLocalNicknamesData, localNicknamesMap, localNicknamesRow, localNicknamesMergeJson, localNicknameSet, betterFoldersInit, betterFoldersCollapseAll, wordMuteReason, wordMuteApplyRow, wordMuteMessageRow, wordMuteSheet, wordMuteHiddenKeys, wordMuteCollapsedKeys, chatRowPass, hideBlockedChannelStream, wordMuteRevealed, wordMuteChannelHidden, wordMuteMergeRules, lastSeenMap, lastSeenLoad, lastSeenRecord, lastSeenSummary, lastSeenInit, LastSeenSettings, initFiles, cleanSnowflakeList, channelIsDm, noTypingShouldBlock, noMosaicHook, silentReadOrig, silentReadState, silentReadBlocksChannel, silentReadMarkChannel, silentReadInit, silentReadChannelSheet, withSilentReadBypass, channelNotesMap, channelNotesState, channelNotesLoad, channelNoteSet, channelNotesExportJson, channelNotesMergeJson, channelNotesClear, channelNotesChannelSheet, ChannelNoteSheet, ChannelNotesSettings, readingAnchorMap, readingAnchorState, readingAnchorLoad, readingAnchorSet, readingAnchorClearOne, readingAnchorClearAll, readingAnchorJump, readingAnchorExportJson, readingAnchorMergeJson, readingAnchorMessageSheet, readingAnchorChannelSheet, ReadingAnchorSettings, hideCosmeticsMessageRow, hideCosmeticsReturnNull, hideCosmeticsReturnFalse, reduceStickerAnim, reduceGifAnim, reduceProfileEffectAnim, ReduceAnimationsSettings, NoTypingSettings, NoMosaicSettings, SilentReadSettings, swipeGuardReplyUseHook, swipeGuardMembersUseHook, swipeGuardMembersFnHook, SwipeGuardsSettings, hideReactionsFilterBurst, hideReactionsMessageRow, hideReactionsTransformHook, HideReactionsSettings, unreadDigestInit, unreadDigestCollect, unreadDigestJump, unreadDigestMarkRead, UnreadDigestSettings, linkSafetyState, cleanDomainList, linkSafetyAnalyze, linkSafetyOpenUrl, linkSafetyMaskedClick, linkSafetyMessageRow, LinkSafetySettings, PrivacyQuickPanelSettings, revealMaskedLinksRow, isDiscordExpressionCdn, shareLink, emojiMessage, sendStickers, reviewJson, translateRequest, isOnWifiNetwork, FullImagesSettings, OriginalQualitySettings, HideSystemMessagesSettings, hideSystemMessageShouldDropMsg, collapseCategoriesInit, collapseCategoriesToggleGuild, collapseCategoriesServerMenu, collapseCategoriesChannelSheet, CollapseCategoriesSettings, quickPinsOpen, quickPinsHeader, quickPinsChannelSheet, quickPinsThreadSheet, QuickPinsSettings, redactorMessage, ScreenshotRedactorSettings, NoVoiceCancelSettings, ForceKrispSettings, forceKrispApplyNow, VoicePlaybackSettings, HideIcymiSettings, messageRequestsCollect, messageRequestsAct, messageRequestsRejectBatch, MessageRequestsSettings, pollToolsFormat, pollToolsOpenModal, PollToolsSettings, CodecControlSettings, modViewCollectSnapshot, modViewBuildSummaryText, modViewInvokeAction, openModView, ModViewSheet, ModViewSettings, questIntercept, questExecutable, badgesConnected, badgesLoaded, badgeActivity, aiEndpointExposesKey, aiRequestProblem, aiDraftRun, debugLog };\n    ';
    const instrumented = SRC
        .replace('const features = /*__FEATURES__*/{};', 'const features = new Proxy({}, { get: (t, k) => k === "toJSON" ? undefined : ' + JSON.stringify(opts.without || []) + '.indexOf(k) < 0 });')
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

        // #22: exercise Fifix's dispatcher hooks on an ordinary foreground/background round trip.
        // This is a mocked Flux-level check, not an Android lifecycle or server-authentication test.
        delivered.length = 0;
        const beforeResets = socketResets;
        for (const state of ['inactive', 'background', 'active']) {
            await dispatchOrReset({ type: 'APP_STATE_UPDATE', state });
        }
        assert.deepEqual(delivered, ['APP_STATE_UPDATE', 'APP_STATE_UPDATE', 'APP_STATE_UPDATE'],
            'a mocked lifecycle round trip must forward events without synthesizing LOGOUT');
        assert.equal(socketResets, beforeResets, 'mocked lifecycle events must not reject dispatch');
        delivered.length = 0;
        await dispatchOrReset({ type: 'LOGOUT' });
        assert.equal(delivered.filter(type => type === 'LOGOUT').length, 1, 'an intentional LOGOUT must still reach Discord once');
        ok('#22 mocked app-state events are forwarded, and intentional logout is not blocked');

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
        assert.equal(api.settings.questsSkipDesktop, false);
        assert.equal(defs.questsVideo, true);
        assert.equal(defs.questsPlay, false);
        assert.equal(defs.questsActivity, false);
        assert.equal(defs.questsEnroll, true);
        assert.equal(defs.questsSkipDesktop, false);
        ok('quests defaults and defaultSettings() match (Video on, Play/Activity opt-in off, desktop-only skip off)');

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

        // 2f. #25: a 401 on a desktop-spoofed Play Quest turns Play and Activity off before it pauses, so switching
        //     Quests back on cannot send the same request that can end in a sign-out.
        requests.length = 0;
        questsMap.clear();
        internal.quest.running = null;
        internal.quest.authPaused = false;
        internal.quest.desktopBlockedUntil = 0;
        questsMap.set('q-play-25', {
            id: 'q-play-25',
            config: {
                expiresAt: future,
                messages: { questName: 'Play Quest 25' },
                taskConfigV2: { tasks: { PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '555444333' }] } } },
            },
            userStatus: { enrolledAt, progress: {} },
        });
        api.settings.quests = true;
        api.settings.questsVideo = false;
        api.settings.questsPlay = true;
        api.settings.questsActivity = true;
        http.post = (req) => {
            requests.push({ method: 'post', url: req.url });
            const refused = new Error('HTTP 401'); refused.status = 401;
            return Promise.reject(refused);
        };
        internal.questsScan();
        await flush(12);
        assert.equal(internal.quest.authPaused, true, 'the refusal pauses quests');
        assert.equal(api.settings.questsPlay, false, 'Play Quests turn off after their own refusal');
        assert.equal(api.settings.questsActivity, false, 'Activity Quests turn off too');
        const before25 = requests.length;
        internal.questsSettingChanged('quests', true);
        advance(2000);
        await flush(12);
        assert.equal(requests.length, before25, 'switching Quests back on sends nothing for the refused kind');
        ok('#25: a refused desktop Play Quest turns Play/Activity off and stays off when Quests is switched back on');

        // 2g. #25: "Skip desktop-only Quests" (default off) leaves PLAY_ON_DESKTOP and STREAM_ON_DESKTOP alone:
        //     no auto-accept, and no heartbeat sent with the phone's token.
        http.post = origPost;
        requests.length = 0;
        questsMap.clear();
        internal.quest.skip.clear();
        internal.quest.running = null;
        internal.quest.authPaused = false;
        internal.quest.desktopBlockedUntil = 0;
        const playSkip = {
            id: 'q-play-skip',
            config: {
                expiresAt: future,
                messages: { questName: 'Play Quest skip' },
                taskConfigV2: { tasks: { PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '111222333' }] } } },
            },
            userStatus: null,
        };
        const streamSkip = {
            id: 'q-stream-skip',
            config: {
                expiresAt: future,
                messages: { questName: 'Stream Quest skip' },
                taskConfigV2: { tasks: { STREAM_ON_DESKTOP: { target: 900 } } },
            },
            userStatus: null,
        };
        const videoSkip = {
            id: 'q-video-skip',
            config: {
                expiresAt: future,
                messages: { questName: 'Video Quest skip' },
                taskConfigV2: { tasks: { WATCH_VIDEO: { target: 30 } } },
            },
            userStatus: null,
        };
        // #25: an Activity Quest without Discord's mobile flag is reported as Discord for Windows too.
        const activitySkip = {
            id: 'q-activity-skip',
            config: {
                expiresAt: future,
                messages: { questName: 'Desktop Activity Quest skip' },
                taskConfigV2: { tasks: { PLAY_ACTIVITY: { target: 900, applications: [{ id: '444555666' }] } } },
            },
            userStatus: null,
        };
        const activityMobile = {
            id: 'q-activity-mobile',
            config: {
                expiresAt: future,
                messages: { questName: 'Mobile Activity Quest' },
                features: [36],
                taskConfigV2: { tasks: { PLAY_ACTIVITY: { target: 900, applications: [{ id: '777888999' }] } } },
            },
            userStatus: null,
        };
        for (const item of [playSkip, streamSkip, videoSkip, activitySkip, activityMobile]) questsMap.set(item.id, item);
        api.settings.quests = true;
        api.settings.questsVideo = true;
        api.settings.questsPlay = true;
        api.settings.questsActivity = true;
        api.settings.questsEnroll = true;
        api.settings.questsSkipDesktop = true;
        assert.equal(internal.questTask(playSkip), null, 'a desktop Play Quest has no task while the skip is on');
        assert.equal(internal.questTask(streamSkip), null, 'a desktop Stream Quest has no task either');
        assert.equal(internal.questTask(videoSkip) && internal.questTask(videoSkip).kind, 'video', 'native Video Quests still run');
        assert.equal(internal.questTask(activitySkip), null, 'an Activity Quest sent as Discord for Windows has no task while the skip is on');
        assert.equal(internal.questTask(activityMobile) && internal.questTask(activityMobile).mobile, true,
            'an Activity Quest Discord reports from the phone still runs');
        assert.equal(internal.questDesktopOnly(playSkip.config.taskConfigV2.tasks), true);
        assert.equal(internal.questDesktopOnly(videoSkip.config.taskConfigV2.tasks), false);
        // The row in Available Quests uses this to say the Quest was skipped for being desktop-only.
        assert.equal(internal.questDesktopOnlyQuest(playSkip), true);
        assert.equal(internal.questDesktopOnlyQuest(streamSkip), true);
        assert.equal(internal.questDesktopOnlyQuest(activitySkip), true, 'a desktop Activity Quest counts as desktop-only');
        assert.equal(internal.questDesktopOnlyQuest(activityMobile), false, 'a mobile Activity Quest is not desktop-only');
        assert.equal(internal.questDesktopOnlyQuest(videoSkip), false, 'a Video Quest is not desktop-only');
        // Without a game id the Activity task cannot run at all, so the row must not blame the desktop-only skip.
        const noAppActivity = {
            id: 'q-activity-no-app',
            config: { expiresAt: future, messages: { questName: 'Activity Quest without a game' },
                taskConfigV2: { tasks: { PLAY_ACTIVITY: { target: 900 } } } },
            userStatus: null,
        };
        assert.equal(internal.questTask(noAppActivity), null, 'an Activity Quest without a game has no task');
        assert.equal(internal.questDesktopOnlyQuest(noAppActivity), false, 'and the list does not call it desktop-only');
        // A Quest that offers a desktop Play task and a mobile Activity task is not desktop-only: the phone's own
        // app reports the Activity, so the skip must not throw the whole Quest away.
        const mixedSkip = {
            id: 'q-mixed-skip',
            config: {
                expiresAt: future,
                messages: { questName: 'Play and mobile Activity Quest' },
                features: [36],
                taskConfigV2: { tasks: {
                    PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '111222333' }] },
                    PLAY_ACTIVITY: { target: 900, applications: [{ id: '777888999' }] },
                } },
            },
            userStatus: null,
        };
        const mixedTask = internal.questTask(mixedSkip);
        assert.equal(internal.questDesktopOnlyQuest(mixedSkip), false, 'Play plus a mobile Activity is not desktop-only');
        assert.equal(mixedTask && mixedTask.kind, 'activity', 'the skip picks the mobile Activity over the desktop Play task');
        assert.equal(mixedTask && mixedTask.mobile, true, 'the mixed Quest is reported as the phone app');
        // The mobile Activity gives nothing with the Activity setting off, so the same Quest is then desktop-only.
        api.settings.questsActivity = false;
        assert.equal(internal.questDesktopOnlyQuest(mixedSkip), true, 'with Activity off only the desktop Play task is left');
        assert.equal(internal.questTask(mixedSkip), null, 'and the skip leaves the Quest alone');
        api.settings.questsActivity = true;
        // A Video task gives nothing with the video setting off, so a Quest left with a desktop Play task is skipped
        // and has to say so in the list, not look unsupported.
        const videoOffPlay = {
            id: 'q-video-off-play',
            config: {
                expiresAt: future,
                messages: { questName: 'Video and Play Quest' },
                taskConfigV2: { tasks: {
                    WATCH_VIDEO: { target: 30 },
                    PLAY_ON_DESKTOP: { target: 900, applications: [{ id: '111222333' }] },
                } },
            },
            userStatus: null,
        };
        api.settings.questsVideo = false;
        assert.equal(internal.questTask(videoOffPlay), null, 'with video off the Quest is skipped through its Play task');
        assert.equal(internal.questDesktopOnlyQuest(videoOffPlay), true, 'and the list says it is desktop-only');
        api.settings.questsVideo = true;
        assert.equal(internal.questTask(videoOffPlay) && internal.questTask(videoOffPlay).kind, 'video', 'with video on the Video task runs');
        assert.equal(internal.questDesktopOnlyQuest(videoOffPlay), false, 'and the Quest is not desktop-only any more');
        internal.questsScan();
        await flush(12);
        assert.ok(!requests.some(r => r.url.includes('q-play-skip')), 'no accept or heartbeat for a desktop Play Quest');
        assert.ok(!requests.some(r => r.url.includes('q-stream-skip')), 'no accept or heartbeat for a desktop Stream Quest');
        assert.ok(!requests.some(r => r.url.includes('q-activity-skip')), 'no accept or heartbeat for a desktop Activity Quest');
        const runningPlay = { id: 'q-play-skip', name: 'Play Quest skip', generation: internal.quest.generation,
            task: { type: 'PLAY_ON_DESKTOP', target: 900, kind: 'play', applicationId: '111222333' } };
        internal.quest.running = runningPlay;
        internal.questsSettingChanged('questsSkipDesktop', true);
        assert.equal(internal.quest.running, null, 'switching the skip on stops a running desktop Play Quest');
        const runningActivity = { id: 'q-activity-skip', name: 'Desktop Activity Quest skip', generation: internal.quest.generation,
            task: { type: 'PLAY_ACTIVITY', target: 900, kind: 'activity', applicationId: '444555666', mobile: false } };
        internal.quest.running = runningActivity;
        api.settings.questsSkipDesktop = false;
        internal.questsSettingChanged('questsSkipDesktop', true);
        assert.equal(internal.quest.running, null, 'switching the skip on stops a desktop Activity Quest');
        const runningMobile = { id: 'q-activity-mobile', name: 'Mobile Activity Quest', generation: internal.quest.generation,
            task: { type: 'PLAY_ACTIVITY', target: 900, kind: 'activity', applicationId: '777888999', mobile: true } };
        internal.quest.running = runningMobile;
        internal.questsSettingChanged('questsSkipDesktop', true);
        assert.equal(internal.quest.running, runningMobile, 'switching the skip on keeps a mobile Activity Quest running');
        internal.quest.running = null;
        api.settings.questsSkipDesktop = false;
        api.settings.questsVideo = false;
        assert.equal(internal.questTask(playSkip) && internal.questTask(playSkip).kind, 'play', 'Play Quests come back when the skip goes off');
        api.settings.questsSkipDesktop = false;
        api.settings.quests = false;
        internal.questsSettingChanged('quests', false);
        // Drain anything this block left running (a settling enroll, a scheduled scan) before the badge block below
        // collects every POST into its own list.
        await flush(16);
        advance(120000);
        await flush(16);
        requests.length = 0;
        ok('#25: Skip desktop-only Quests keeps PLAY_ON_DESKTOP, STREAM_ON_DESKTOP and desktop PLAY_ACTIVITY out of accept and heartbeat');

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
        // Issue #25 comment: after that refusal, an option change or a reconnect must not send the refused report again.
        assert.equal(internal.badges.authPaused, true, 'the refusal pauses badge reports');
        internal.badgesSettingChanged('badgesGameTime', true);
        internal.badgesStart(0);
        advance(5000);
        await flush(12);
        assert.equal(badgeReqs.length, 0, 'no badge report after a refusal, even when another option changes');
        assert.equal(internal.badges.current, null, 'no game starts while paused');
        internal.badgePresence({ game: { id: '1', name: 'Test' } }, 0);
        assert.equal(internal.badges.authPaused, true, 'a presence update cannot lift the pause');
        assert.equal(await internal.badgeGrantHours(10), false, 'adding hours sends nothing while paused');
        assert.equal(badgeReqs.length, 0, 'no report from adding hours while paused');
        internal.badgesSettingChanged('badges', true);
        assert.equal(internal.badges.authPaused, false, 'only switching the feature on again lifts the pause');
        ok('badges pauses on HTTP 401 without firing closing /science or /activities request, and stays paused');
    }

    // 2g. Every control on the Auto-Badge page has an answer while reports are stopped: the add-hours panel says so
    // instead of drawing a button that does nothing.
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(19, { Fragment:'Fragment', createElement:ce,
            useState: init => [typeof init === 'function' ? init() : init, () => {}],
            useEffect() {}, useMemo: f => f(), useCallback: f => f, useRef: value => ({current:value}) });
        defMod(17, { View:'View', Text:'Text', Modal:'Modal', Pressable:'Pressable', StyleSheet:{create: s => s, flatten: s => s} });
        __r(19); __r(17);
        internal.setSetting('badges', true);
        internal.badges.user = '999999999999999999';
        const panel = () => JSON.stringify(internal.BadgeGrantPanel({ s: { card: {} }, onClose() {} }));
        assert.ok(!panel().includes('Discord refused the last report'), 'no stop notice while reports run');
        internal.badgeProblem({ status: 401 });
        assert.equal(internal.badges.authPaused, true, 'the refusal stops reports');
        const json = panel();
        assert.ok(json.includes('Discord refused the last report'), 'the add-hours panel says the reports stopped');
        assert.ok(!json.includes('How many hours?'), 'the hours step is not drawn while stopped');
        assert.ok(!json.includes('Add 100 hours'), 'no add button is drawn while stopped');
        assert.ok(json.includes('Try again'), 'the stop card offers Try again');
        // One tap does the two switch taps: reports ask Discord again and the stop card goes away.
        assert.equal(internal.badges.error, 401, 'the refusal is still on record before the retry');
        assert.equal(internal.badgeTryAgain(), true, 'Try again restarts reports');
        assert.equal(internal.badges.authPaused, false, 'Try again lifts the pause');
        assert.equal(internal.badges.error, '', 'the old refusal is forgotten, so no warning is left on the card');
        assert.equal(internal.settings.badges, true, 'the feature stays on');
        assert.ok(!panel().includes('Discord refused the last report'), 'the stop card is gone after Try again');
        assert.equal(internal.badgeTryAgain(), false, 'a second tap does nothing while reports run');
        ok('the add-hours panel explains the stopped reports instead of showing a dead button, and Try again restarts them');
    }

    // 2h. The card at the top of the Auto-Badge page carries the same Try again while reports are stopped, so the
    // switch on the Features list is not the only way back from the top of the page either.
    {
        const cardHarness = () => {
            const h = createHarness();
            const { ctx, __r } = h;
            const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
            const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
            defMod(19, { Fragment:'Fragment', createElement:ce,
                useState: init => [typeof init === 'function' ? init() : init, () => {}],
                useEffect() {}, useMemo: f => f(), useCallback: f => f, useRef: value => ({current:value}) });
            defMod(17, { View:'View', Text:'Text', Modal:'Modal', Pressable:'Pressable', StyleSheet:{create: s => s, flatten: s => s} });
            return h;
        };
        // Every element in the returned tree, so the button's place can be checked, not just its text.
        const nodesOf = node => {
            const out = [];
            const walk = n => { if (!n || typeof n !== 'object') return; if (Array.isArray(n)) return n.forEach(walk); out.push(n); walk(n.props && n.props.children); };
            walk(node);
            return out;
        };
        const h = cardHarness(), { __r, internal } = h;
        __r(19); __r(17);
        internal.setSetting('badges', true);
        internal.badges.user = '999999999999999999';
        const card = () => internal.badgeNowCard({ art: {} });
        assert.ok(!JSON.stringify(card()).includes('Try again'), 'no Try again on the top card while reports run');
        internal.badgeProblem({ status: 401 });
        assert.equal(internal.badges.authPaused, true, 'the refusal stops reports');
        const tree = card(), json = JSON.stringify(tree);
        assert.ok(json.includes('Discord refused the last report'), 'the top card says the reports stopped');
        const retries = nodesOf(tree).filter(n => n.props && (n.props.text === 'Try again' || n.props.accessibilityLabel === 'Try again'));
        assert.equal(retries.length, 1, 'the top card draws one Try again');
        // It sits under the card's lines (its footer), not beside them: at 360 px a trailing button leaves the German
        // text one word per line.
        const holder = nodesOf(tree).find(n => n.props && n.props.key === 'foot');
        assert.ok(holder, 'the page status card has a footer');
        const under = [].concat(holder.props.children).filter(Boolean);
        assert.equal(under[under.length - 1], retries[0], 'the button is the last thing under the card text');
        assert.ok(nodesOf(tree).some(n => n.props && n.props.key === 'status'), 'the footer belongs to the page status card');
        assert.equal(retries[0].props.accessibilityRole, 'button', 'without Discord Button it is a labeled pressable');
        retries[0].props.onPress();
        assert.equal(internal.badges.authPaused, false, 'the top card Try again lifts the pause');
        assert.ok(!JSON.stringify(card()).includes('Try again'), 'the button is gone from the top card after the tap');
        // The card also tells the user to switch it off and on. That way must forget the refusal too, or the card keeps a
        // warning that is no longer true.
        internal.badgeProblem({ status: 401 });
        assert.equal(internal.badges.error, 401, 'a second refusal is on record');
        internal.badgesSettingChanged('badges', false);
        internal.badgesSettingChanged('badges', true);
        assert.equal(internal.badges.authPaused, false, 'the switch path lifts the pause');
        assert.equal(internal.badges.error, '', 'the switch path forgets the old refusal');
        assert.ok(!JSON.stringify(card()).includes('refused'), 'no refusal warning is left on the top card');
        // With Discord's own Button loaded, the same slot uses it.
        const h2 = cardHarness(), { __r: __r2, internal: internal2 } = h2;
        h2.ctx.__d((g, r, i, ia, m) => { m.exports = { Button: 'Button' }; }, 5926, []);
        __r2(19); __r2(17); __r2(5926);
        internal2.setSetting('badges', true);
        internal2.badges.user = '999999999999999999';
        internal2.badgeProblem({ status: 401 });
        const withButton = nodesOf(internal2.badgeNowCard({ art: {} })).filter(n => n.type === 'Button');
        assert.equal(withButton.length, 1, 'the top card uses Discord Button for Try again');
        assert.equal(withButton[0].props.text, 'Try again', 'the Button says Try again');
        assert.equal(withButton[0].props.variant, 'primary', 'the retry is the primary action');
        ok('the Auto-Badge top card offers Try again while reports are stopped, and one tap restarts them');
    }

    // 2i. The Hub gathers every stopped feature in one place: what stopped, Discord's code, a copy for a bug report
    // and Try again. Without this the pause is only visible on the page that explains it.
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const clip = { text: "", setString(value) { clip.text = value; } };
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(19, { Fragment:'Fragment', createElement:ce,
            useState: init => [typeof init === 'function' ? init() : init, () => {}],
            useEffect() {}, useMemo: f => f(), useCallback: f => f, useRef: value => ({current:value}) });
        defMod(17, { View:'View', Text:'Text', Modal:'Modal', Pressable:'Pressable', Clipboard:clip, StyleSheet:{create: s => s, flatten: s => s} });
        __r(19); __r(17);
        internal.setSetting('badges', true);
        internal.setSetting('quests', true);
        internal.badges.user = '999999999999999999';
        assert.equal(internal.attentionState().length, 0, 'nothing is listed while both features run');
        internal.badgeProblem({ status: 401 });
        const one = internal.attentionState();
        assert.equal(one.length, 1, 'the Hub lists the stopped feature');
        assert.equal(one[0].key, 'badges');
        assert.equal(one[0].route, 'FIFIX_BADGES', 'the row opens the page that explains it');
        assert.equal(one[0].code, 401, 'the row keeps Discord\'s code');
        assert.equal(one[0].title, 'Complete badges automatically', 'the row carries the feature title');
        assert.ok(typeof one[0].retry === 'function', 'the row carries a retry');
        assert.ok(internal.attentionLine(one[0]).includes('Stopped after Discord refused a request.'), 'the row says what happened');
        assert.ok(internal.attentionLine(one[0]).includes('HTTP 401'), 'the row shows the code');
        const details = internal.attentionDetails(one[0]);
        assert.ok(details.includes('Complete badges automatically'), 'the copy names the feature');
        assert.ok(details.includes('HTTP 401'), 'the copy has the code');
        assert.ok(/\d{4}-\d{2}-\d{2} \d{2}:\d{2} UTC/.test(details), 'the copy has when it stopped');
        assert.ok(!details.includes('999999999999999999'), 'the copy holds no account id');
        assert.equal(internal.attentionCopyDetails(one[0]), true, 'Copy details writes to the clipboard');
        assert.equal(clip.text, details, 'the clipboard gets the same text');
        // Quests stop on their own refusal: both are listed, each retries only its own feature.
        internal.quest.authPaused = true; internal.quest.pausedAt = h.getNow(); internal.quest.pausedCode = 40001;
        const both = internal.attentionState();
        assert.equal(JSON.stringify(both.map(e => e.key)), '["badges","quests"]', 'both stopped features are listed');
        assert.equal(both[1].route, 'FIFIX_QUESTS');
        assert.equal(internal.questsTryAgain(), true, 'Quest Try again restarts requests');
        assert.equal(internal.quest.authPaused, false, 'Quest Try again lifts its pause');
        assert.equal(internal.quest.error, '', 'Quest Try again forgets the old refusal');
        assert.equal(internal.badges.authPaused, true, 'Quest Try again leaves the other feature alone');
        assert.equal(JSON.stringify(internal.attentionState().map(e => e.key)), '["badges"]', 'only the stopped one stays listed');
        internal.setSetting('badges', false);
        assert.equal(internal.attentionState().length, 0, 'a feature that is off is not listed');
        assert.equal(internal.questsTryAgain(), false, 'a second Quest Try again does nothing');
        // The Hub draws the section, and its row keeps both buttons.
        assert.ok(/el\(Group, \{key:"attention", title:tr\("Needs attention"\)\}/.test(SRC), 'the Hub draws the Needs attention group');
        assert.ok(/chipAction\("retry-" \+ entry\.key, "Try again"/.test(SRC), 'each row keeps its Try again button');
        assert.ok(/chip\("copy", "Copy details"/.test(SRC), 'a stopped card offers Copy details');
        assert.ok(/quest\.authPaused \? pauseActions\(/.test(SRC), 'the Quests card offers both while stopped');
        assert.ok(!/trailing:[^\n]*pauseActions/.test(SRC), 'the two buttons sit under the card text, not beside it');
        assert.ok(/button\("copy", tr\("Copy details"\)/.test(SRC), 'the add-hours panel offers Copy details');
        assert.ok(/props\.setting === "badges" && badges\.authPaused/.test(SRC), 'a risky row says when it stopped');
        ok('the Hub lists every stopped feature with its code, a copy for bug reports and its own Try again');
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
        // The text travels in the body: in the address, a long Japanese message was refused with HTTP 400 and went out untranslated.
        const asked = [], long = '\u3053\u308c\u306f'.repeat(600);
        h.ctx.fetch = (url, init) => { asked.push({ url, init }); return asked.length === 1 ? Promise.resolve({ ok: false, status: 429 }) :
            Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve([['hola [[BC0]]', 'ja']]) }); };
        const said = await h.internal.translateOutgoingFetch(long + ' <@10000000000000001> https://example.com/a', 'es');
        assert.ok(asked.length === 2 && asked.every(a => a.url.length < 200 && a.init.method === 'POST' && a.init.body.startsWith('q=')), 'sent in the body');
        assert.notEqual(asked[0].url, asked[1].url, 'a refusal is tried once at the second address');
        assert.equal(said, 'hola <@10000000000000001> https://example.com/a', 'a link the translator left out is kept');
        ok('translateOutgoing: long messages, a refused request and dropped links');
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

        // Long message (>500 chars) decoupled from line limit (wordMuteMaxLines)
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm2', content: 'a'.repeat(501) })), 'long message');
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3', content: Array(14).fill('x').join('\n') })), null, '14 lines not muted while wordMuteMaxLines is 0');
        internal.setSetting('wordMuteMaxLines', 8);
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3a', content: Array(8).fill('x').join('\n') })), null, 'exactly 8 lines stays visible');
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3b', content: Array(9).fill('x').join('\n') })), 'too many lines', '9 lines hits wordMuteMaxLines=8');
        internal.setSetting('wordMuteMaxLines', 15);
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3c', content: Array(14).fill('x').join('\n') })), null, '14 lines stays visible under 15-line cap');
        assert.equal(internal.wordMuteReason(Object.assign({}, base, { id: 'm3d', content: Array(16).fill('x').join('\n') })), 'too many lines', '16 lines hits wordMuteMaxLines=15');

        // wordMuteMaxLines works independently in #9159 (wordMuteMessageRow) and #14561 (chatRowPass + hideBlockedChannelStream) even when wordMuteList="" & wordMuteMaxChars=0
        internal.setSetting('wordMuteList', '');
        internal.setSetting('wordMuteMaxChars', 0);
        internal.setSetting('wordMuteMaxLines', 8);
        internal.setSetting('wordMuteMode', 'collapse');
        const tallMsg = Object.assign({}, base, { id: 'm3e', content: Array(10).fill('x').join('\n') });
        const rowOut = internal.wordMuteMessageRow({ id: 'm3e', channelId: 'ch1', content: tallMsg.content }, tallMsg);
        assert.ok(String(rowOut.content).includes('too many lines'), 'wordMuteMessageRow collapses tall message without keywords/char limit');
        const passCollapse = internal.chatRowPass({ messages: [tallMsg] });
        assert.ok(passCollapse && String(passCollapse[0].content).includes('too many lines'), 'chatRowPass collapses tall message without keywords/char limit');
        internal.setSetting('wordMuteMode', 'hide');
        const passHide = internal.chatRowPass({ messages: [tallMsg] });
        assert.equal(Array.isArray(passHide) && passHide.length, 0, 'chatRowPass hides tall message without keywords/char limit');
        const nonArr = { size: 1, forEach(cb) { cb(tallMsg, 0, this); } };
        const seenNonArr = [];
        internal.hideBlockedChannelStream(p => { p.messages.forEach(m => seenNonArr.push(m)); }, null, [{ messages: nonArr }]);
        assert.equal(seenNonArr.length, 0, 'hideBlockedChannelStream hides tall message on non-Array ChannelMessages');
        internal.setSetting('wordMuteMode', 'collapse');
        internal.setSetting('wordMuteMaxLines', 0);
        internal.setSetting('wordMuteMaxChars', 500);
        internal.setSetting('wordMuteList', 'crypto\n/giveaway\\s+now/i');

        // wordMuteMergeRules dedupes case-insensitively and preserves regex rules up to 80 rules
        const merged = internal.wordMuteMergeRules('Crypto\n/giveaway\\s+now/i', ['CRYPTO', 'airdrop', '/GiveAway\\s+Now/i', '  scam  ', '']);
        assert.equal(merged.added, 2);
        assert.equal(merged.text, 'Crypto\n/giveaway\\s+now/i\nairdrop\nscam');

        // Hide mode returns null and tracks hidden key
        internal.setSetting('wordMuteMode', 'hide');
        assert.equal(internal.wordMuteApplyRow(Object.assign({}, base, { id: 'm4' })), null, 'hide mode drops row');
        assert.deepEqual(Array.from(internal.wordMuteChannelHidden('ch1')), ['ch1:m4'], 'tracks hidden key per channel');
        ok('wordMute collapse/hide, decoupled char/line limits, merge rules, reveal, and own/DM exclusions work');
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

    // 67. noMosaic (#15186): disables mosaic for attachments/embeds independently while leaving isVisualMedia untouched
    {
        const h = createHarness({ noMosaic: true });
        const { ctx, __r, internal } = h;
        const origAttach = () => 'MOSAIC_MEDIA_GRID';
        const origEmbed = () => 'MOSAIC_EMBED_GRID';
        const origVisual = () => true;
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                getMosaicMediaTypeForAttachment: origAttach,
                getMosaicMediaTypeForUnfurledMediaItem: origEmbed,
                isVisualMedia: origVisual,
            };
        }, 15186, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) }), useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        __r(19); __r(17);
        const mod = __r(15186);
        assert.equal(mod.isVisualMedia, origVisual, 'isVisualMedia is never hooked by noMosaic');
        assert.equal(mod.getMosaicMediaTypeForAttachment({}), 'MOSAIC_MEDIA_GRID', 'off: attachment mosaic passes through');
        assert.equal(mod.getMosaicMediaTypeForUnfurledMediaItem({}), 'MOSAIC_EMBED_GRID', 'off: embed mosaic passes through');

        internal.setSetting('noMosaic', true);
        assert.equal(mod.getMosaicMediaTypeForAttachment({}), null, 'on: attachment mosaic returns null');
        assert.equal(mod.getMosaicMediaTypeForUnfurledMediaItem({}), null, 'on: embed mosaic returns null');
        internal.setSetting('noMosaicEmbeds', false);
        assert.equal(mod.getMosaicMediaTypeForAttachment({}), null, 'attachments remain stacked when embeds toggle is off');
        assert.equal(mod.getMosaicMediaTypeForUnfurledMediaItem({}), 'MOSAIC_EMBED_GRID', 'embeds restore mosaic when noMosaicEmbeds is false');
        assert.ok(internal.NoMosaicSettings(), 'NoMosaicSettings renders cleanly');
        ok('noMosaic (#15186) disables attachment/embed mosaics independently without touching isVisualMedia');
    }

    // 68. silentRead (#7874 + #10895 + Flux): scope filtering, bulkAck filtering, readAll/manual bypass, ack-on-send, LOGOUT reset
    {
        const h = createHarness({ silentRead: true, readAll: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const ceMod = {
            createElement: ce,
            cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }),
            useState: v => [typeof v === 'function' ? v() : v, () => {}],
            useEffect: () => {}, useMemo: f => f(), useCallback: f => f,
        };
        ctx.__d((g, r, id, ia, m) => { m.exports = ceMod; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        const ackLog = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getChannel: cid => cid === '20000000000000001'
                        ? { id: cid, type: 1, guild_id: null }
                        : cid === '30000000000000001'
                            ? { id: cid, type: 0, guild_id: '40000000000000001' }
                            : null,
                },
            };
        }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUser: () => ({ id: '10000000000000001' }) } }; }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => '20000000000000001' } }; }, 5209, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { lastMessageId: cid => 'msg-' + cid } }; }, 7015, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                ack: (...a) => ackLog.push(['ack', a]),
                ackChannel: (...a) => ackLog.push(['ackChannel', a]),
                ackCategory: (...a) => ackLog.push(['ackCategory', a]),
                bulkAck: list => ackLog.push(['bulkAck', list]),
            };
        }, 7874, []);
        const listeners = {};
        const flux = {
            subscribe: (ev, fn) => { (listeners[ev] = listeners[ev] || []).push(fn); },
            dispatch: () => {},
        };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: flux }; }, 572, []);
        const baseRow = { key: 'orig', props: { label: 'Mute', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } };
        const baseRow2 = { key: 'orig2', props: { label: 'Pin', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } };
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: () => ce('View', {}, baseRow, baseRow2) };
        }, 10895, []);

        __r(19); __r(17); __r(5155); __r(1388); __r(5209); __r(7015);
        const readActions = __r(7874);
        __r(572);
        const sheet = __r(10895);

        // When off, acks pass through
        readActions.ack('30000000000000001');
        assert.equal(ackLog.length, 1);

        // Turn on silentRead (scope=all)
        internal.setSetting('silentRead', true);
        readActions.ack('20000000000000001');
        readActions.ackChannel('30000000000000001');
        readActions.ackCategory('40000000000000001');
        assert.equal(ackLog.length, 1, 'all scope blocks ack/ackChannel/ackCategory');
        assert.equal(internal.silentReadState.blocked, 3);

        // Scope = dms blocks DM acks, allows guild acks & ackCategory, filters bulkAck
        internal.setSetting('silentReadScope', 'dms');
        readActions.bulkAck([
            { channelId: '20000000000000001', messageId: 'm1' },
            { channelId: '30000000000000001', messageId: 'm2' },
        ]);
        readActions.ackCategory('40000000000000001');
        assert.equal(ackLog.length, 3);
        assert.equal(JSON.stringify(ackLog[1]), JSON.stringify(['bulkAck', [{ channelId: '30000000000000001', messageId: 'm2' }]]), 'bulkAck strips only blocked DM channel');
        assert.equal(ackLog[2][0], 'ackCategory', 'dms scope permits ackCategory');

        // withSilentReadBypass & manual ack work even in scope=all
        internal.setSetting('silentReadScope', 'all');
        internal.withSilentReadBypass(() => readActions.ack('20000000000000001'));
        assert.equal(ackLog.length, 4);
        assert.equal(internal.silentReadMarkChannel('30000000000000001'), true);
        assert.equal(ackLog.length, 5);
        assert.equal(ackLog[4][1][4], 'msg-30000000000000001', 'manual ack passes lastMessageId');

        // Auto-ack on optimistic own MESSAGE_CREATE
        for (const fn of listeners.MESSAGE_CREATE || []) fn({ optimistic: true, channelId: '20000000000000001', message: { author: { id: '10000000000000001' } } });
        assert.equal(ackLog.length, 6, 'optimistic own MESSAGE_CREATE triggers manual ack');
        for (const fn of listeners.MESSAGE_CREATE || []) fn({ optimistic: false, channelId: '20000000000000001', message: { author: { id: '10000000000000001' } } });
        assert.equal(ackLog.length, 6, 'non-optimistic MESSAGE_CREATE does not ack');

        // LOGOUT resets blocked count
        for (const fn of listeners.LOGOUT || []) fn({});
        assert.equal(internal.silentReadState.blocked, 0, 'LOGOUT resets blocked ack counter');

        // Channel sheet injection + Settings render
        const sheetTree = sheet.default({ channel: { id: '20000000000000001' } });
        assert.ok(JSON.stringify(sheetTree).includes('Mark as read (bypass ghost)'), 'ChannelLongPressActionSheet includes silentRead bypass row');
        assert.ok(internal.SilentReadSettings(), 'SilentReadSettings renders cleanly');
        ok('silentRead blocks acks by scope, filters bulkAck, bypasses for manual/readAll/send, and resets on LOGOUT');
    }

    // 69. channelNotes: local JSON store, 1000-char clamp, 200 LRU cap, fileExists+clearedAt race guard, #10895 row, Settings UI
    {
        const h = createHarness({ channelNotes: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                createElement: ce,
                cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }),
                useState: v => [typeof v === 'function' ? v() : v, () => {}],
                useEffect: () => {}, useMemo: f => f(), useCallback: f => f,
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: cid => ({ id: cid, guild_id: '55555555555555555', name: 'general' }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: () => ({ name: 'Dev Guild' }) } }; }, 5177, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => '10000000000000009' } }; }, 5209, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { Button: 'Button5926' }; }, 5926, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: () => ce('View', {}, { key: 'r1', props: { label: 'Pin', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } }, { key: 'r2', props: { label: 'Mute', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } }) };
        }, 10895, []);
        __r(19); __r(17); __r(5155); __r(5177); __r(5209); __r(5926); __r(7746); __r(7443);
        const sheet = __r(10895);

        let resolveRead, existsCalls = 0, writtenText = '';
        const fm = {
            getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
            fileExists: p => { if (String(p).includes('fifix-channel-notes')) existsCalls++; return Promise.resolve(String(p).includes('fifix-channel-notes')); },
            readFile: p => String(p).includes('fifix-channel-notes') ? new Promise(res => { resolveRead = res; }) : Promise.resolve(null),
            writeFile: (dir, file, data) => { writtenText = data; return Promise.resolve(); },
        };
        internal.initFiles(fm);
        await h.flush();
        internal.setSetting('channelNotes', true);
        await h.flush();
        // Clear mid-load so stale read result is discarded (clearedAt guard)
        internal.channelNotesClear();
        resolveRead(JSON.stringify([{ id: '10000000000000099', text: 'stale note', updatedAt: 1 }]));
        await h.flush();
        assert.ok(existsCalls >= 1, 'channelNotesLoad checks fileExists');
        assert.equal(internal.channelNotesMap.size, 0, 'clearedAt guard discards stale read after clear');

        assert.equal(internal.channelNoteSet('bad-id', 'nope'), false, 'rejects non-snowflake channel id');
        assert.equal(internal.channelNoteSet('10000000000000009', '  ' + 'x'.repeat(1200)), true);
        assert.equal(internal.channelNotesMap.get('10000000000000009').text.length, 1000, 'clamps note text to 1000 chars');
        assert.equal(internal.channelNotesMap.get('10000000000000009').guildName, 'Dev Guild');

        // #10895 switches from Add -> Edit when note exists
        assert.ok(JSON.stringify(sheet.default({ channel: { id: '10000000000000009' } })).includes('Edit channel note'));
        assert.ok(JSON.stringify(sheet.default({ channel: { id: '10000000000000010' } })).includes('Add channel note'));

        // LRU cap at 200
        for (let i = 0; i < 205; i++) {
            h.setNow(h.getNow() + 10);
            internal.channelNoteSet('10000000000000' + String(1000 + i), 'note-' + i);
        }
        assert.equal(internal.channelNotesMap.size, 200, 'channelNotes caps at 200 channels');
        const exported = JSON.parse(internal.channelNotesExportJson());
        assert.equal(exported.length, 200);
        // ChannelNoteSheet uses real 5926 Button & ChannelNotesSettings does not pass user note text through tr()
        assert.ok(JSON.stringify(internal.ChannelNoteSheet({ channelId: '10000000000000009' })).includes('Button5926'), 'ChannelNoteSheet uses 5926 Button');
        internal.channelNoteSet('10000000000000009', 'Off');
        internal.setSetting('language', 'id');
        assert.ok(JSON.stringify(internal.ChannelNotesSettings()).includes('"subLabel":"Off"'), 'ChannelNotesSettings keeps user note literal without translating');
        assert.ok(writtenText.length > 10 && internal.ChannelNotesSettings(), 'writes JSON and renders ChannelNotesSettings');
        ok('channelNotes persists notes offline, clamps 1000 chars, enforces 200 LRU cap, and injects #10895 row');
    }

    // 70. readingAnchor: one marker per channel, 150 LRU cap, #12633 + #10895 rows, #1099 jump, Settings UI
    {
        const h = createHarness({ readingAnchor: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                createElement: ce,
                cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }),
                useState: v => [typeof v === 'function' ? v() : v, () => {}],
                useEffect: () => {}, useMemo: f => f(), useCallback: f => f,
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: cid => ({ id: cid, guild_id: '77777777777777777', name: 'reading' }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: () => ({ name: 'Book Club' }) } }; }, 5177, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => '20000000000000009' } }; }, 5209, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        const jumps = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { transitionToGuild: (...a) => jumps.push(a) }; }, 1099, []);
        const tpl = () => ce('View', {}, { key: 'r1', props: { label: 'Reply', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } }, { key: 'r2', props: { label: 'Copy', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } });
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: tpl }; }, 12633, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: tpl }; }, 10895, []);
        __r(19); __r(17); __r(5155); __r(5177); __r(5209); __r(7746); __r(7443); __r(1099);
        const msgSheet = __r(12633);
        const chSheet = __r(10895);

        internal.setSetting('readingAnchor', true);
        const msg1 = { id: '90000000000000001', channel_id: '20000000000000009', author: { globalName: 'Alice' }, content: 'Resume here!' };
        assert.equal(internal.readingAnchorSet('20000000000000009', msg1), true);
        assert.ok(JSON.stringify(msgSheet.default({ message: msg1 })).includes('Clear reading anchor'), '#12633 toggles to Clear for anchored message');
        assert.ok(JSON.stringify(msgSheet.default({ message: { id: '90000000000000002', channel_id: '20000000000000009', content: 'next' } })).includes('Set reading anchor'), '#12633 offers Set for other message');
        assert.ok(JSON.stringify(chSheet.default({ channel: { id: '20000000000000009' } })).includes('Jump to reading anchor'), '#10895 adds Jump row when anchored');
        assert.equal(internal.readingAnchorJump(internal.readingAnchorMap.get('20000000000000009')), true);
        assert.equal(JSON.stringify(jumps[0]), JSON.stringify(['77777777777777777', '20000000000000009', '90000000000000001']), 'transitionToGuild jumps to anchored message');

        // LRU cap at 150
        for (let i = 0; i < 155; i++) {
            h.setNow(h.getNow() + 10);
            internal.readingAnchorSet('20000000000000' + String(1000 + i), { id: '91000000000000' + String(1000 + i), content: 'msg ' + i });
        }
        assert.equal(internal.readingAnchorMap.size, 150, 'readingAnchor caps at 150 channels');
        assert.equal(JSON.parse(internal.readingAnchorExportJson()).length, 150);
        internal.readingAnchorSet('20000000000000009', { id: '90000000000000003', channel_id: '20000000000000009', content: 'Off' });
        internal.setSetting('language', 'id');
        assert.ok(JSON.stringify(internal.ReadingAnchorSettings()).includes('"subLabel":"Off"'), 'ReadingAnchorSettings keeps message preview literal without translating');
        assert.ok(internal.ReadingAnchorSettings(), 'ReadingAnchorSettings renders cleanly');
        ok('readingAnchor sets/jumps/clears anchors via #12633/#10895/#1099 and enforces 150 LRU cap');
    }

    // 71. v0.1.18 upgrades: hideCosmetics++ (#9191/#9189/#6340), noTyping++ scope/allowlist, expandBar++ presets/auto, typingIndicatorUnlockPreview
    {
        // a) hideCosmetics++ Rules-of-Hooks & row strip
        const h = createHarness({ hideCosmetics: true, noTyping: true, expandBar: true, typingIndicatorUnlock: true });
        const { ctx, __r, internal } = h;
        let origCalls = 0;
        ctx.__d((g, r, id, ia, m) => { m.exports = { createDisplayNameStylesMobile: () => ({ font: 'Nitro' }), getDisplayNameFontIdForMobileUser: () => 5 }; }, 9191, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { isNativeMessageEligibleForEnhancedRoleColors: () => true, useIsRoleStyleAndRoleColorsEligibleForERC: () => { origCalls++; return true; } }; }, 9189, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => true, getHasEnhancedRoleColors: () => true, getHasEnhancedRoleColorsForRole: () => true, useHasEnhancedRoleColorsForRole: () => { origCalls++; return true; } }; }, 6340, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getChannel: cid => cid === '11111111111111111'
                        ? { id: cid, type: 1, guild_id: null, recipients: ['33333333333333333'] }
                        : cid === '22222222222222222'
                            ? { id: cid, type: 0, guild_id: '44444444444444444' }
                            : null,
                },
            };
        }, 5155, []);
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', TextInput: 'TextInput', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => '11111111111111111' } }; }, 5209, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);

        __r(19); __r(17); __r(5155); __r(5209); __r(7746); __r(7443); __r(7954);
        const m9191 = __r(9191), m9189 = __r(9189), m6340 = __r(6340);
        internal.setSetting('hideCosmetics', true);
        assert.equal(m9191.createDisplayNameStylesMobile(), null, '#9191 createDisplayNameStylesMobile suppressed');
        assert.equal(m9191.getDisplayNameFontIdForMobileUser(), null, '#9191 getDisplayNameFontIdForMobileUser suppressed');
        assert.equal(m9189.useIsRoleStyleAndRoleColorsEligibleForERC(), false, '#9189 hook returns false');
        assert.equal(m6340.useHasEnhancedRoleColorsForRole(), false, '#6340 hook returns false');
        assert.equal(origCalls, 2, 'hideCosmetics hooks invoke orig before returning false (Rules of Hooks)');
        assert.equal(internal.hideCosmeticsMessageRow({ displayNameStyles: { fontId: 1 } }).displayNameStyles, undefined, 'strips message.displayNameStyles');

        // b) noTyping++ scope + allowlist (channel, guild, DM recipient) + cleanSnowflakeList
        internal.setSetting('noTyping', true);
        assert.equal(internal.noTypingShouldBlock('11111111111111111'), true);
        assert.equal(internal.noTypingShouldBlock('22222222222222222'), true);
        internal.setSetting('noTypingScope', 'guilds');
        assert.equal(internal.noTypingShouldBlock('11111111111111111'), false, 'guilds scope allows DM typing');
        assert.equal(internal.noTypingShouldBlock('22222222222222222'), true, 'guilds scope blocks guild typing');
        internal.setSetting('noTypingAllowlist', '44444444444444444, bogus, 44444444444444444');
        assert.equal(internal.settings.noTypingAllowlist, '44444444444444444', 'cleanSnowflakeList strips invalid IDs and dedupes');
        assert.equal(internal.noTypingShouldBlock('22222222222222222'), false, 'guild ID in allowlist unblocks typing');
        internal.setSetting('noTypingScope', 'dms');
        internal.setSetting('noTypingAllowlist', '33333333333333333');
        assert.equal(internal.noTypingShouldBlock('11111111111111111'), false, 'DM recipient ID in allowlist unblocks typing');
        assert.ok(internal.NoTypingSettings(), 'NoTypingSettings renders cleanly');

        // c) expandBar++ height presets (full/medium/compact) + auto-expand once per tall draft
        let sharedVal = 0, scaleVal = 1;
        const kbW = Object.assign(() => ({ keyboardHeight: 0, keyboardType: 0, customKeyboardHeight: 0 }), { __workletHash: 1 });
        const winW = Object.assign(() => ({ width: 360, height: 800 }), { __workletHash: 2 });
        const wtW = Object.assign(v => v, { __workletHash: 3 });
        const insW = Object.assign(() => ({ bottom: 16 }), { __workletHash: 4 });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                makeMutable: v => {
                    let cur = v;
                    return { get: () => cur, set: x => { cur = x; if (v === 0) sharedVal = x; else scaleVal = x; } };
                },
                withTiming: wtW,
                Easing: { linear: () => 0 },
            };
        }, 1655, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getKeyboardStateWorklet: kbW }; }, 13810, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getWindowDimensionsWorklet: winW }; }, 13811, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { KeyboardTypes: { SYSTEM: 0 } }; }, 1628, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { timingFastDuration: 150 }; }, 5541, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getSafeAreaInsetsWorklet: insW }; }, 12012, []);
        const listeners = {};
        const flux = { subscribe: (e, fn) => { (listeners[e] = listeners[e] || []).push(fn); }, dispatch: () => {} };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: flux }; }, 572, []);
        __r(1655); __r(13810); __r(13811); __r(1628); __r(5541); __r(12012); __r(572);
        const origMax = Object.assign(() => 120, { __workletHash: 10, __closure: {} });
        const origTiming = Object.assign(() => ({ v: 120 }), { __workletHash: 11, __closure: {} });
        const hMod = internal.expandBarHeights({ getChatInputMaxHeightWorklet: origMax, getChatInputHeightAnimationTimingWorklet: origTiming, getChatInputMinHeight: () => 44 });
        const runMax = vm.runInNewContext(hMod.getChatInputMaxHeightWorklet.__initData.code).bind({ __closure: hMod.getChatInputMaxHeightWorklet.__closure });
        hMod.getChatInputMaxHeightWorklet.__closure.shared.set(200);
        assert.equal(runMax(), 584, 'full preset gives 584');
        internal.setSetting('expandBarHeight', 'medium');
        assert.equal(runMax(), Math.floor(584 * 0.65), 'medium preset scales expanded height to 65%');
        internal.setSetting('expandBarHeight', 'compact');
        assert.equal(runMax(), Math.floor(584 * 0.45), 'compact preset scales expanded height to 45%');
        assert.equal(scaleVal, 0.45, 'expandBarSyncScale updates scaleShared');

        internal.setSetting('expandBar', true);
        internal.setSetting('expandBarAuto', true);
        internal.expandBarSet(false);
        internal.expandBarContent({ nativeEvent: { height: 240 } });
        assert.equal(internal.expandBar.expanded, true, 'expandBarAuto opens once at height >= 220');
        internal.expandBarSet(false);
        internal.expandBarContent({ nativeEvent: { height: 260 } });
        assert.equal(internal.expandBar.expanded, false, 'manual collapse holds while draft remains tall');
        internal.expandBarContent({ nativeEvent: { height: 80 } });
        assert.equal(internal.expandBar.autoDone, false, 'shrinking draft < 120 resets autoDone');
        internal.expandBarContent({ nativeEvent: { height: 230 } });
        assert.equal(internal.expandBar.expanded, true, 'auto-expands again after clearing draft');
        assert.ok(sharedVal >= 0);

        // d) typingIndicatorUnlockPreview toggle + switch row
        internal.setSetting('typingIndicatorUnlock', true);
        assert.equal(internal.typingIndicatorUnlockConfig({ canSet: false, canView: false }).canView, true, 'preview=true relaxes canView');
        internal.setSetting('typingIndicatorUnlockPreview', false);
        assert.equal(internal.typingIndicatorUnlockConfig({ canSet: false, canView: false }).canView, false, 'preview=false keeps Discord canView');
        const tiTree = internal.TypingIndicatorUnlockSettings();
        assert.ok(JSON.stringify(tiTree).includes('TableSwitchRow') && JSON.stringify(tiTree).includes('Show custom typing previews'), 'TypingIndicatorUnlockSettings exposes preview switch');
        ok('v0.1.18 upgrades verified: hideCosmetics++, noTyping++, expandBar++, and typingIndicatorUnlockPreview');
    }

    // 72. v0.1.18 bug-hunt fixes: customRPCTimer migration, initFiles double-call guard, reviewJson/translateRequest race catches, lastSeenPresence label trim
    {
        const h = createHarness({ lastSeen: true });
        const { ctx, __r, internal } = h;
        const m1 = internal.migrateSettings({ customRPCTimer: false });
        assert.equal(m1.customRPCTimerMode, 'off', 'legacy customRPCTimer=false migrates to off');
        const m2 = internal.migrateSettings({ customRPCTimer: false, customRPCTimerMode: 'countdown' });
        assert.equal(m2.customRPCTimerMode, 'countdown', 'existing customRPCTimerMode is preserved');

        let read1 = 0, read2 = 0;
        internal.initFiles({
            getConstants: () => ({ DocumentsDirPath: '/tmp/docs' }),
            fileExists: () => { read1++; return Promise.resolve(false); },
            readFile: () => Promise.resolve(null),
            writeFile: () => Promise.resolve(),
        });
        internal.initFiles({
            getConstants: () => ({ DocumentsDirPath: '/tmp/docs2' }),
            fileExists: () => { read2++; return Promise.resolve(false); },
            readFile: () => Promise.resolve(null),
            writeFile: () => Promise.resolve(),
        });
        await h.flush();
        assert.ok(read1 >= 1 && read2 === 0, 'initFiles ignores duplicate calls once files is initialized');

        // reviewJson & translateRequest suppress losing Promise.race rejection after timeout
        const unhandled = [];
        const onRej = e => unhandled.push(e);
        process.on('unhandledRejection', onRej);
        try {
            let rej1, rej2;
            ctx.fetch = url => String(url).includes('translate')
                ? new Promise((_, r) => { rej2 = r; })
                : new Promise((_, r) => { rej1 = r; });
            let e1 = '', e2 = '';
            internal.reviewJson('https://example.invalid/r').catch(e => { e1 = String(e.message || e); });
            internal.translateRequest(['hello'], 'id', 0).catch(e => { e2 = String(e.message || e); });
            h.advance(20000);
            await h.flush();
            assert.ok(e1 && e2, 'both reviewJson and translateRequest reject on timeout');
            rej1(new Error('AbortError'));
            rej2(new Error('AbortError'));
            await h.flush();
            await new Promise(r => setTimeout(r, 25));
            assert.equal(unhandled.length, 0, 'no unhandled rejections escape reviewJson or translateRequest');
        } finally {
            process.removeListener('unhandledRejection', onRej);
        }

        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954);
        const lsTree = JSON.stringify(internal.LastSeenSettings());
        assert.ok(lsTree.includes('"Online status"') && !lsTree.includes('"Online status "'), 'lastSeenPresence label has no trailing space');
        ok('v0.1.18 bug-hunt fixes verified cleanly');
    }

    // 73. swipeGuards: disables swipe-to-reply (#12403) and swipe-for-member-list (#12406) independently + Settings UI
    {
        const h = createHarness({ swipeGuards: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { useIsMessageSwipeActionsEnabled: () => true }; }, 12403, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                isSwipeToMemberListEnabled: () => true,
                isSwipeToMemberListEnabledForChannel: () => true,
                useIsSwipeToMemberListEnabled: () => true,
            };
        }, 12406, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954);
        const m12403 = __r(12403), m12406 = __r(12406);

        assert.equal(m12403.useIsMessageSwipeActionsEnabled(), true, 'off by default');
        assert.equal(m12406.isSwipeToMemberListEnabled(), true);
        internal.setSetting('swipeGuards', true);
        assert.equal(m12403.useIsMessageSwipeActionsEnabled(), false, 'disables swipe-to-reply');
        assert.equal(m12406.isSwipeToMemberListEnabled(), false, 'disables isSwipeToMemberListEnabled');
        assert.equal(m12406.isSwipeToMemberListEnabledForChannel('1'), false, 'disables isSwipeToMemberListEnabledForChannel');
        assert.equal(m12406.useIsSwipeToMemberListEnabled(), false, 'disables useIsSwipeToMemberListEnabled');

        internal.setSetting('swipeGuardsReply', false);
        assert.equal(m12403.useIsMessageSwipeActionsEnabled(), true, 're-enabling reply swipe restores #12403');
        assert.equal(m12406.isSwipeToMemberListEnabled(), false, 'member list guard stays active');
        internal.setSetting('swipeGuardsReply', true);
        internal.setSetting('swipeGuardsMembers', false);
        assert.equal(m12403.useIsMessageSwipeActionsEnabled(), false);
        assert.equal(m12406.isSwipeToMemberListEnabled(), true, 'disabling member guard restores #12406');
        assert.ok(JSON.stringify(internal.SwipeGuardsSettings()).includes('Disable swipe-to-reply'));
        ok('swipeGuards suppresses #12403 and #12406 with independent sub-toggles');
    }

    // 74. hideReactions: strips all or burst-only reactions via #9159 + #9184, honors DM exception + Settings UI
    {
        const h = createHarness({ hideReactions: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRadioGroup: 'TableRadioGroup', TableRadioRow: 'TableRadioRow' }; }, 7750, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getChannel: cid => cid === 'dm-1'
                        ? { id: cid, type: 1, guild_id: null }
                        : { id: cid, type: 0, guild_id: 'guild-1' },
                },
            };
        }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: list => list }; }, 9184, []);
        const Gen = function () {};
        Gen.prototype.generate = function (row) { return { rowType: 1, message: row.message }; };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: Gen }; }, 9159, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(7750); __r(5155);
        const m9184 = __r(9184);
        const m9159 = __r(9159);
        const gen = new m9159.default();

        const mixed = [
            { emoji: { name: '👍' }, count: 3, isBurst: false },
            { emoji: { name: '🔥' }, count: 2, isBurst: true, burst_count: 2 },
            { emoji: { name: '🎉' }, count: 4, isBurst: true, count_details: { normal: 1, burst: 3 }, me_burst: true },
        ];
        internal.setSetting('hideReactions', true);
        assert.deepEqual(m9184.default(mixed, 'guild-ch').length, 0, 'mode=all clears #9184 output');
        const rowAll = gen.generate({ rowType: 1, message: { id: '1', channelId: 'guild-ch', reactions: mixed } });
        assert.equal(rowAll.message.reactions.length, 0, 'mode=all clears #9159 row reactions');

        internal.setSetting('hideReactionsMode', 'burst');
        const filtered = m9184.default(mixed, 'guild-ch');
        assert.equal(filtered.length, 2, 'burst mode drops pure burst reaction and keeps normal + hybrid');
        assert.equal(filtered[1].burst_count, 0);
        assert.equal(filtered[1].count_details.burst, 0);
        assert.equal(filtered[1].count_details.normal, 1);

        internal.setSetting('hideReactionsDms', true);
        assert.equal(gen.generate({ rowType: 1, message: { id: '2', channelId: 'dm-1', reactions: mixed } }).message.reactions.length, 3, 'DM keeps reactions when hideReactionsDms=true');
        assert.equal(m9184.default(mixed, 'dm-1').length, 3, '#9184 keeps DM reactions');
        assert.equal(m9184.default(mixed, 'guild-ch').length, 2, '#9184 still filters guild reactions');
        assert.ok(JSON.stringify(internal.HideReactionsSettings()).includes('Hide Super Reactions only'));
        ok('hideReactions handles all/burst filtering and DM exceptions cleanly');
    }

    // 75. unreadDigest: collects unreads + mentions + DMs, respects muted filter, sorts, jumps via #1099, bulkAcks via SilentRead bypass
    {
        const h = createHarness({ unreadDigest: true, silentRead: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRadioGroup: 'TableRadioGroup', TableRadioRow: 'TableRadioRow' }; }, 7750, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { SearchBar: 'SearchBar' }; }, 7825, []);

        const channels = {
            'dm-1': { id: 'dm-1', type: 1, recipients: ['u1'], rawRecipients: [{ username: 'Alex' }], lastMessageId: '9000' },
            'ch-1': { id: 'ch-1', type: 0, guild_id: 'g-1', name: 'general', lastMessageId: '9500' },
            'ch-muted': { id: 'ch-muted', type: 0, guild_id: 'g-1', name: 'spam', lastMessageId: '9999' },
        };
        const readStates = {
            'dm-1': { unread: true, mentions: 1, lastId: '9000' },
            'ch-1': { unread: true, mentions: 3, lastId: '9500' },
            'ch-muted': { unread: true, mentions: 0, lastId: '9999' },
        };
        const jumps = [], bulkAcks = [], listeners = {};
        const flux = { subscribe: (e, fn) => { (listeners[e] = listeners[e] || []).push(fn); }, dispatch: () => {} };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: flux }; }, 572, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: id => channels[id] || null } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuilds: () => ({ 'g-1': { id: 'g-1', name: 'Fifix Guild' } }), getGuild: () => ({ name: 'Fifix Guild' }) } }; }, 5177, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannels: () => ({ SELECTABLE: [{ channel: channels['ch-1'] }, { channel: channels['ch-muted'] }], VOCAL: [] }) } }; }, 5236, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getUnreadPrivateChannelIds: () => ['dm-1', 'dm-1'] } }; }, 16258, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getPrivateChannelIds: () => ['dm-1'] } }; }, 7240, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { filterOutMessageRequestsAndSpamById: ids => ids }; }, 7058, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { isGuildOrCategoryOrChannelMuted: (g, c) => c === 'ch-muted' } }; }, 6948, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { ReadStateTypes: { CHANNEL: 0 } }; }, 6949, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    hasUnreadOrMentions: id => !!(readStates[id] && readStates[id].unread),
                    getMentionCount: id => (readStates[id] && readStates[id].mentions) || 0,
                    lastMessageId: id => (readStates[id] && readStates[id].lastId) || '',
                },
            };
        }, 7015, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { transitionTo: p => jumps.push(p) }; }, 1099, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { ack: () => {}, bulkAck: items => { bulkAcks.push(items); } }; }, 7874, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(7750); __r(7825);
        __r(572); __r(5155); __r(5177); __r(5236); __r(16258); __r(7240); __r(7058); __r(6948); __r(6949); __r(7015); __r(1099); __r(7874);

        internal.setSetting('unreadDigest', true);
        internal.setSetting('silentRead', true);
        const list1 = internal.unreadDigestCollect();
        assert.equal(list1.length, 2, 'excludes muted channel by default');
        assert.equal(list1[0].channelId, 'ch-1', 'sorts highest mentions first');
        assert.equal(list1[1].channelId, 'dm-1');

        internal.setSetting('unreadDigestIncludeMuted', true);
        assert.equal(internal.unreadDigestCollect().length, 3, 'includes muted channel when enabled');

        assert.equal(internal.unreadDigestJump(list1[0]), true);
        assert.equal(jumps[0], '/channels/g-1/ch-1', 'jumps via transitionTo');
        assert.equal(internal.unreadDigestMarkRead(list1), 2, 'bulkAck bypasses silentRead cleanly');
        assert.equal(bulkAcks.length, 1);
        assert.equal(bulkAcks[0][0].readStateType, 0);

        assert.ok(JSON.stringify(internal.UnreadDigestSettings()).includes('Mark visible as read'));
        ok('unreadDigest collects, sorts, filters muted channels, jumps, and marks read past silentRead');
    }

    // 76. linkSafety: @-trick, punycode, Cyrillic/Greek lookalike, IP URLs, trackers, phishing domains, custom blocklist, plain HTTP, alerts, #9159 badges
    {
        const h = createHarness({ linkSafety: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', TextInput: 'TextInput', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        const shownAlerts = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { show: o => shownAlerts.push(o) } }; }, 6259, []);
        const opened = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: u => { opened.push(u); return Promise.resolve(true); } }; }, 5998, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { browserManagerOpenUrl: u => opened.push(u) }; }, 6034, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { handleClick: u => opened.push(u) }; }, 7653, []);
        const Gen = function () {};
        Gen.prototype.generate = function (row) { return { rowType: 1, message: row.message }; };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: Gen }; }, 9159, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(6259);
        const m5998 = __r(5998), m6034 = __r(6034), m7653 = __r(7653), m9159 = __r(9159);
        const gen = new m9159.default();

        internal.setSetting('linkSafety', true);
        assert.equal(internal.linkSafetyAnalyze('https://discord.com/channels/@me'), null, 'allows official discord.com');
        assert.equal(internal.linkSafetyAnalyze('https://cdn.discordapp.com/attachments/1/2/a.png'), null, 'allows official subdomains');
        assert.ok(internal.linkSafetyAnalyze('https://discord.com@evil.example/login').reason.includes('@ redirect'), 'detects @-trick');
        assert.ok(internal.linkSafetyAnalyze('https://d\u0456scord.com/gift').reason.includes('non-Latin'), 'detects Cyrillic lookalike including Ukrainian i');
        assert.ok(internal.linkSafetyAnalyze('https://xn--d1acpjx3f.xn--p1ai').reason.includes('punycode'), 'detects punycode xn--');
        assert.ok(internal.linkSafetyAnalyze('https://192.0.2.10/login').reason.includes('Direct IP'), 'detects direct IP');
        assert.equal(internal.linkSafetyAnalyze('http://127.0.0.1:8080/health'), null, 'allows loopback IPv4');
        assert.equal(internal.linkSafetyAnalyze('http://localhost:3000'), null, 'allows localhost');
        assert.ok(internal.linkSafetyAnalyze('https://grabify.link/XYZ').reason.includes('IP-logger'), 'detects IP logger');
        assert.ok(internal.linkSafetyAnalyze('https://dlscord-nitro.example/claim').reason.includes('phishing'), 'detects phishing lookalike');

        internal.setSetting('linkSafetyDomains', 'https://BadSite.com/foo, badsite.com, *.scam.org');
        assert.equal(internal.settings.linkSafetyDomains, 'badsite.com, scam.org', 'cleanDomainList normalizes and deduplicates domains');
        assert.ok(internal.linkSafetyAnalyze('https://sub.scam.org/x').reason.includes('scam.org'), 'matches subdomains in custom blocklist');
        assert.equal(internal.linkSafetyAnalyze('http://example.com'), null, 'allows plain HTTP until linkSafetyPlainHttp=true');
        internal.setSetting('linkSafetyPlainHttp', true);
        assert.ok(internal.linkSafetyAnalyze('http://example.com').reason.includes('HTTP'), 'flags plain HTTP when enabled');

        // Intercepts #5998, #6034, #7653 and proceeds on Open anyway
        await m5998.default('https://grabify.link/1');
        m6034.browserManagerOpenUrl({ url: 'https://xn--test-0qa.com' });
        m7653.handleClick('https://dlscord-nitro.example');
        assert.equal(opened.length, 0, 'suspicious links paused before alert confirmation');
        assert.equal(shownAlerts.length, 3, 'confirmation alert shown on all 3 URL entry points');
        shownAlerts[0].onConfirm();
        assert.equal(opened.length, 1, 'Open anyway bypass opens original handler');

        const flaggedRow = gen.generate({ rowType: 1, message: { id: '1', content: 'claim free nitro at https://dlscord-nitro.example/a' } });
        assert.ok(flaggedRow.message.content.includes('[Suspicious link: dlscord-nitro.example]'), '#9159 adds suspicious link badge');
        const safeRow = gen.generate({ rowType: 1, message: { id: '2', content: 'https://discord.com/app' } });
        assert.equal(safeRow.message.content, 'https://discord.com/app', 'safe URL gets no badge');
        assert.ok(JSON.stringify(internal.LinkSafetySettings()).includes('Save domain blocklist'));
        ok('linkSafety detects URL spoofing/blocklists, gates open-URL hooks, and renders #9159 warning badges');
    }

    // 77. v0.1.19 upgrades & fixes: reduceAnimations++, hideUpsells++, backup/clipboard import, wordMute reveal/stickers, stealth scope
    {
        const h = createHarness({
            reduceAnimations: true, hideUpsells: true, localNicknames: true, channelNotes: true,
            readingAnchor: true, wordMute: true, privacyQuickPanel: true, noTyping: true,
        });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: ce, cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }), useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {}, useMemo: f => f(), useCallback: f => f }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { useShouldAnimateSticker: () => true }; }, 11357, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { shouldUseAnimatedWebPThumbnail: () => true }; }, 11341, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { shouldAnimate: () => true }; }, 9496, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ({ ok: true }) }; }, 17250, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => true }; }, 10708, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: id => ({ id, guild_id: '55555555555555555', name: 'general' }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: () => ({ name: 'Guild' }) } }; }, 5177, []);
        const jumps = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { transitionTo: p => jumps.push(p) }; }, 1099, []);
        const rawStoreMsgs = { '10000000000000001:90000000000000001': { id: '90000000000000001', channel_id: '10000000000000001', content: 'buy spam now', embeds: [{ title: 'promo' }] } };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getMessage: (c, id) => rawStoreMsgs[c + ':' + id] || null } }; }, 6362, []);
        const sheetTpl = () => ce('View', {}, { key: 'r1', props: { label: 'Reply', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } }, { key: 'r2', props: { label: 'Copy', icon: { props: { IconComponent: 'I' } }, onPress: () => {} } });
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: sheetTpl }; }, 12633, []);

        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(5155); __r(5177); __r(1099); __r(6362);
        const m11357 = __r(11357), m11341 = __r(11341), m9496 = __r(9496), m17250 = __r(17250), m10708 = __r(10708), m12633 = __r(12633);

        // reduceAnimations++ (#11357/#11341/#9496)
        internal.setSetting('reduceAnimations', true);
        assert.equal(m11357.useShouldAnimateSticker(), false, 'disables sticker animation');
        assert.equal(m11341.shouldUseAnimatedWebPThumbnail(), false, 'disables animated GIF thumbnail');
        assert.equal(m9496.shouldAnimate(), false, 'disables profile effect animation');
        internal.setSetting('reduceAnimationsStickers', false);
        assert.equal(m11357.useShouldAnimateSticker(), true, 're-enabling sticker animations restores #11357');
        assert.ok(JSON.stringify(internal.ReduceAnimationsSettings()).includes('Disable sticker animations'));

        // hideUpsells++ (#17250/#10708)
        internal.setSetting('hideUpsells', true);
        assert.equal(m17250.default(), null, '#17250 upsell returns null');
        assert.equal(m10708.default(), false, '#10708 powerup badge hook returns false');

        // Clipboard merge + Backup round-trip for channelNotes & readingAnchors
        const lnRes = internal.localNicknamesMergeJson('{"10000000000000001":"  Ada  ","bad":"ignored","10000000000000002":"  "}');
        assert.equal(lnRes.ok && lnRes.added === 1, true, 'localNicknamesMergeJson validates snowflake IDs and trims');
        assert.equal(internal.localNicknamesMap().get('10000000000000001'), 'Ada');

        const cnRes = internal.channelNotesMergeJson('[{"id":"10000000000000001","text":"Pinned guide","name":"general"}]');
        assert.equal(cnRes.ok && cnRes.added === 1, true, 'channelNotesMergeJson imports valid channel notes');
        const raRes = internal.readingAnchorMergeJson('[{"channelId":"10000000000000001","messageId":"90000000000000001","guildId":"55555555555555555"}]');
        assert.equal(raRes.ok && raRes.added === 1, true, 'readingAnchorMergeJson imports valid anchors');
        assert.equal(internal.readingAnchorJump(internal.readingAnchorMap.get('10000000000000001')), true);
        assert.equal(jumps[0], '/channels/55555555555555555/10000000000000001/90000000000000001', 'readingAnchorJump prefers #1099.transitionTo');

        const backupJson = internal.backupText();
        const parsedBackup = JSON.parse(backupJson);
        assert.ok(Array.isArray(parsedBackup.channelNotes) && Array.isArray(parsedBackup.readingAnchors), 'backupText includes channelNotes & readingAnchors');
        internal.channelNotesClear();
        internal.readingAnchorClearAll();
        internal.backupApply(internal.backupParse(backupJson));
        assert.equal(internal.channelNotesMap.get('10000000000000001').text, 'Pinned guide', 'backupApply restores channelNotes');
        assert.equal(internal.readingAnchorMap.get('10000000000000001').messageId, '90000000000000001', 'backupApply restores readingAnchors');

        // wordMute collapsed stickers/components + #12633 reveal row using msgStore fallback & __fifixWordMuted
        internal.setSetting('wordMute', true);
        internal.setSetting('wordMuteList', 'spam');
        internal.setSetting('wordMuteMode', 'collapse');
        const collapsed = internal.wordMuteApplyRow({
            id: '90000000000000001', channel_id: '10000000000000001',
            content: 'buy spam now', stickerItems: [{ id: 's1' }], stickers: [{ id: 's1' }], components: [{ type: 1 }],
        });
        assert.equal(collapsed.stickerItems.length, 0, 'wordMute collapse strips stickerItems');
        assert.equal(collapsed.components.length, 0, 'wordMute collapse strips components');
        assert.ok(internal.wordMuteCollapsedKeys.has('10000000000000001:90000000000000001'));
        assert.ok(JSON.stringify(m12633.default({ message: { id: '90000000000000001', channelId: '10000000000000001', content: '[Muted]' } })).includes('Reveal muted message'), 'wordMuteMessageSheet keeps Reveal action on collapsed row');

        // Stealth mode sets noTypingScope='all' when enabling
        internal.setSetting('privacyQuickPanel', true);
        internal.setSetting('noTyping', false);
        internal.setSetting('noTypingScope', 'guilds');
        const pqTree = internal.PrivacyQuickPanelSettings();
        const findNode = (n, pred) => {
            if (!n || typeof n !== 'object') return null;
            if (pred(n)) return n;
            const kids = n.props && n.props.children;
            if (Array.isArray(kids)) { for (const k of kids) { const r = findNode(k, pred); if (r) return r; } }
            else if (kids) return findNode(kids, pred);
            return null;
        };
        const stealthBtn = findNode(pqTree, x => x.key === 'go-stealth' || (x.props && x.props.label === 'Enable Stealth Mode'));
        assert.ok(stealthBtn && typeof stealthBtn.props.onPress === 'function', 'PrivacyQuickPanel exposes Enable Stealth Mode action');
        stealthBtn.props.onPress();
        assert.equal(internal.settings.noTyping, true);
        assert.equal(internal.settings.noTypingScope, 'all', 'Enable Stealth Mode resets noTypingScope to all');
        ok('v0.1.19 upgrades and fixes verified across reduceAnimations++, hideUpsells++, backup/import, wordMute, and readingAnchor jump');
    }

    // 78. revealMaskedLinks skips empty hidden-embed content and Discord emoji/sticker CDN links, while Mask links with name is clearly labeled
    {
        const h = createHarness({ revealMaskedLinks: true, freeNitro: true, emojis: true, stickers: true, hyperlinks: true });
        const { ctx, __r, internal } = h;
        const sent = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUser: () => ({ id: '1', premiumType: 0 }) } }; }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: id => ({ id, guild_id: '55555555555555555' }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCustomEmojiById: id => id === '123456' ? { id, name: '0105', guildId: '99999999999999999', animated: false, available: true } : null } }; }, 6969, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getStickerById: id => id === '789012' ? { id, name: 'wave', guild_id: '99999999999999999', format_type: 1, available: true } : null } }; }, 7010, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { sendMessage: (c, msg) => sent.push({ c, msg }), sendStickers: (c, keep, msg) => sent.push({ c, keep, msg }) } }; }, 8660, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ({}) }; }, 15481, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { useStackNavigation: () => null }; }, 1502, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { createElement: (t, p, ...k) => ({ type: t, props: p || {}, k }) }; }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View' }; }, 17, []);
        __r(1388); __r(5155); __r(6969); __r(7010); __r(19); __r(17);
        const actions = __r(8660).default;
        const reg = internal.nativeRegistry({ ACCOUNT: { IconComponent: 'Icon' } });

        internal.setSetting('revealMaskedLinks', true);
        // Standalone hidden-embed emoji/sticker (Discord emptied message.content): must not leak dangling (↗ cdn.discordapp.com)
        const soloEmoji = internal.revealMaskedLinksRow(
            { content: [] },
            { content: '[0105](https://cdn.discordapp.com/emojis/123456.webp?size=48&quality=lossless)' }
        );
        assert.deepEqual(soloEmoji.content, [], 'standalone hidden Nitro emoji link keeps empty content without phantom domain');

        const soloImage = internal.revealMaskedLinksRow(
            { content: [] },
            { content: '[art](https://i.imgur.com/sample.png)' }
        );
        assert.deepEqual(soloImage.content, [], 'standalone hidden external image link keeps empty content without phantom domain');

        // Inline Nitro emoji and sticker AST links: must not append (↗ cdn.discordapp.com) / (↗ media.discordapp.net)
        const inlineEmoji = internal.revealMaskedLinksRow(
            {
                content: [
                    { type: 'text', content: 'like it ' },
                    { type: 'link', target: 'https://cdn.discordapp.com/emojis/123456.webp?size=48&quality=lossless', content: [{ type: 'text', content: '0105' }] },
                ],
            },
            { content: 'like it [0105](https://cdn.discordapp.com/emojis/123456.webp?size=48&quality=lossless)' }
        );
        assert.equal(inlineEmoji.content.length, 2, 'inline Nitro emoji keeps clean masked name without (↗ cdn.discordapp.com)');

        const inlineSticker = internal.revealMaskedLinksRow(
            {
                content: [
                    { type: 'link', target: 'https://media.discordapp.net/stickers/789012.png?size=160', content: [{ type: 'text', content: 'wave' }] },
                ],
            },
            { content: '[wave](https://media.discordapp.net/stickers/789012.png?size=160)' }
        );
        assert.equal(inlineSticker.content.length, 1, 'Nitro sticker link skips (↗ media.discordapp.net)');

        // Real disguised links + non-expression Discord attachments + punycode + @-host tricks must still reveal
        const phish = internal.revealMaskedLinksRow(
            { content: [{ type: 'link', target: 'https://evil.example/login', content: [{ type: 'text', content: 'discord.com' }] }] },
            { content: '[discord.com](https://evil.example/login)' }
        );
        assert.ok(phish.content[1].content.includes('evil.example'), 'still reveals disguised external links');

        const attachment = internal.revealMaskedLinksRow(
            { content: [{ type: 'link', target: 'https://cdn.discordapp.com/attachments/1/2/payload.apk', content: [{ type: 'text', content: 'image' }] }] },
            { content: '[image](https://cdn.discordapp.com/attachments/1/2/payload.apk)' }
        );
        assert.ok(attachment.content[1].content.includes('cdn.discordapp.com'), 'still reveals masked Discord attachment links');

        const puny = internal.revealMaskedLinksRow(
            { content: [{ type: 'link', target: 'https://xn--pypal-4ve.com/', content: [{ type: 'text', content: 'paypal' }] }] },
            { content: '[paypal](https://xn--pypal-4ve.com/)' }
        );
        assert.ok(puny.content[1].content.includes('xn--pypal-4ve.com') && puny.content[1].content.includes('\u26a0'), 'still flags punycode masked links');

        assert.equal(internal.isDiscordExpressionCdn('https://cdn.discordapp.com@evil.example/emojis/1.png'), false, 'rejects @-userinfo spoofing');
        assert.equal(internal.isDiscordExpressionCdn('http://cdn.discordapp.com/emojis/1.png'), false, 'rejects unencrypted http://');

        // freeNitro Mask links with name option wording and send masking
        internal.setSetting('freeNitro', true);
        internal.setSetting('emojis', true);
        internal.setSetting('stickers', true);
        internal.setSetting('hyperlinks', true);
        assert.equal(reg.FIFIX_HYPERLINKS.useTitle(), 'Mask links with name', 'hyperlinks row uses clear masking title');
        assert.ok(reg.FIFIX_HYPERLINKS.useDescription().includes('[name](link)'), 'hyperlinks description explains [name](link) masking');
        actions.sendMessage('10000000000000001', { content: 'hi <:0105:123456>' });
        actions.sendStickers('10000000000000001', ['789012'], { content: '' });
        assert.equal(sent[0].msg.content, 'hi [0105](https://cdn.discordapp.com/emojis/123456.webp?size=48&quality=lossless)');
        assert.equal(sent[1].msg.content, '[wave](https://media.discordapp.net/stickers/789012.png?size=160)');
        ok('revealMaskedLinks hides phantom Discord CDN hints on Nitro emojis/stickers while Mask links with name is cleanly labeled');
    }

    // 78b. emojiPadding (#23): the sent emoji carries its own clear edge, so the 16 dp rounding on anyone's phone misses it.
    {
        const h = createHarness({ revealMaskedLinks: true, freeNitro: true, emojis: true, hyperlinks: true });
        const { ctx, __r, internal } = h;
        const sent = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUser: () => ({ id: '1', premiumType: 0 }) } }; }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: id => ({ id, guild_id: '55555555555555555' }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCustomEmojiById: id => ({ id, name: 'e', guildId: '99999999999999999', animated: id === '222222', available: true }) } }; }, 6969, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { sendMessage: (c, msg) => sent.push(msg.content) } }; }, 8660, []);
        __r(1388); __r(5155); __r(6969);
        const actions = __r(8660).default;
        const send = content => { sent.length = 0; actions.sendMessage('10000000000000001', { content }); return sent[0]; };
        const gif = 'https://wsrv.nl/e.gif?url=cdn.discordapp.com/emojis/222222.gif%3Fsize=48&n=-1&w=60&h=60&fit=contain&we&cbg=0000';
        const png = 'https://wsrv.nl/e.png?url=cdn.discordapp.com/emojis/111111.png%3Fsize=48&w=60&h=60&fit=contain&we&cbg=0000';
        const plainGif = 'https://cdn.discordapp.com/emojis/222222.gif?size=48&quality=lossless';
        internal.setSetting('freeNitro', true);
        internal.setSetting('emojis', true);
        assert.equal(h.api.settings.emojiPadding, false, 'third-party links are off until asked for');
        assert.equal(send('<a:e:222222>'), plainGif, 'off: Discord\'s own link, no third party');
        internal.setSetting('emojiPadding', true);
        assert.equal(send('<a:e:222222>'), gif, 'animated: every frame, 48 px in a 60 px square');
        assert.equal(send('a <:e:111111> b'), 'a ' + png + ' b', 'still: lossless PNG');
        assert.equal(send('`<a:e:222222>`'), '`<a:e:222222>`', 'inline code stays as typed');
        internal.setSetting('hyperlinks', true);
        assert.equal(send('<a:e:222222>'), '[e](' + gif + ')', 'masked link holds the padded address');
        internal.setSetting('hyperlinks', false);
        // 1900 characters + a 124-character link is over 2000; Discord's 74-character one fits.
        const long = 'x'.repeat(1890) + ' ';
        assert.equal(send(long + '<a:e:222222>'), long + plainGif, 'near the limit: the shorter link instead of an unsent emoji');
        internal.setSetting('emojis', false);
        assert.equal(send('<a:e:222222>'), '<a:e:222222>', 'Emojis off: nothing is converted');

        internal.setSetting('revealMaskedLinks', true);
        const reveal = target => internal.revealMaskedLinksRow({ content: [{ type: 'link', target, content: [{ type: 'text', content: 'e' }] }] }, { content: '[e](' + target + ')' }).content.length;
        assert.equal(reveal(gif), 1, 'padded emoji keeps its clean name');
        assert.equal(reveal(png), 1, 'padded still emoji too');
        for (const bad of ['https://wsrv.nl/?url=evil.example/a.png', gif + '&url=evil.example/a.gif', gif.replace('cdn.discordapp.com/emojis', 'evil.example/emojis'), gif.replace('wsrv.nl', 'wsrv.nl.evil.example')])
            assert.equal(reveal(bad), 2, 'still reveals ' + bad);
        ok('emojiPadding sends #23 emojis with a clear edge, only when asked, and falls back near the message limit');
    }

    // 79. shareMediaAsFile (#10234): the file-share experiment reads on only while the switch is on, and the original always runs.
    {
        const h = createHarness({ shareMediaAsFile: true });
        const { ctx, __r, internal } = h;
        const calls = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                getMobileMediaViewerShareExperimentEnabled: () => { calls.push('get'); return false; },
                useMobileMediaViewerShareExperimentEnabled: () => { calls.push('use'); return false; },
            };
        }, 10234, []);
        const mod = __r(10234);
        assert.equal(mod.getMobileMediaViewerShareExperimentEnabled(), false, 'off: Discord decides the share sheet');
        assert.equal(mod.useMobileMediaViewerShareExperimentEnabled(), false, 'off: Discord decides the viewer actions');
        internal.setSetting('shareMediaAsFile', true);
        assert.equal(mod.getMobileMediaViewerShareExperimentEnabled(), true, 'on: the share sheet stages the file');
        assert.equal(mod.useMobileMediaViewerShareExperimentEnabled(), true, 'on: the viewer uses the file share');
        assert.deepEqual(calls, ['get', 'use', 'get', 'use'], 'the original runs on every call, on or off');
        ok('shareMediaAsFile (#10234) turns on Discord\'s own file share only while the switch is on');
    }

    // 80. originalQuality (#8873, #8889, #8892): allowOptimization, the video transcode skip and HEIC quality change only while the switch is on.
    {
        const h = createHarness({ originalQuality: true });
        const { ctx, __r, internal } = h;
        const seen = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { CloudUpload: class {
                constructor() { this.allowOptimization = true; }
                reactNativeCompressAndExtractData() { seen.push(this.allowOptimization); return 'prepared'; }
            } };
        }, 8873, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { canSkipVideoTranscode: () => false }; }, 8889, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getAdaptiveImageCompressionQuality: () => 0.4 }; }, 8892, []);
        const { CloudUpload } = __r(8873), video = __r(8889), image = __r(8892);
        const skip = (size, limit) => video.canSkipVideoTranscode({}, { width: 1920, height: 1080 }, size, limit);
        assert.equal(new CloudUpload().reactNativeCompressAndExtractData(), 'prepared', 'off: the upload is prepared as before');
        assert.equal(skip(5e6, 10e6), false, 'off: Discord decides the transcode');
        assert.equal(image.getAdaptiveImageCompressionQuality(1e7), 0.4, 'off: Discord picks the HEIC quality');
        internal.setSetting('originalQuality', true);
        new CloudUpload().reactNativeCompressAndExtractData();
        assert.deepEqual(seen, [true, false], 'on: Discord reads allowOptimization off');
        assert.equal(skip(5e6, 10e6), true, 'on: a video under the limit goes up as it is');
        assert.equal(skip(15e6, 10e6), false, 'on: a video over the limit is still made to fit');
        assert.equal(image.getAdaptiveImageCompressionQuality(1e7), 0.95, 'on: HEIC converts at 0.95');
        {
            const h2 = createHarness({ originalQuality: true });
            const seen2 = [];
            let fileSize = 5e6;
            h2.ctx.__d((g, r, id, ia, m) => {
                m.exports = { default: { getSize: async () => fileSize, readFile: async () => '{}', writeFile: async () => true, fileExists: async () => false } };
            }, 1149, []);
            h2.ctx.__d((g, r, id, ia, m) => { m.exports = { FREE_UPLOAD_LIMIT_BYTES: 10e6 }; }, 8890, []);
            h2.__r(1149);
            class PhotoUpload {
                constructor(uri) { this.allowOptimization = true; this.item = { uri }; }
                reactNativeCompressAndExtractData() { seen2.push(this.allowOptimization); return 'prepared'; }
            }
            h2.ctx.__d((g, r, id, ia, m) => { m.exports = { CloudUpload: PhotoUpload }; }, 8873, []);
            const photoCloud = h2.__r(8873).CloudUpload;
            h2.internal.setSetting('originalQuality', true);
            fileSize = 5e6;
            await new photoCloud('file:///small.jpg').reactNativeCompressAndExtractData();
            fileSize = 15e6;
            await new photoCloud('file:///huge.jpg').reactNativeCompressAndExtractData();
            assert.deepEqual(seen2, [false, true], 'on without compressUploads: keeps allowOptimization true when photo exceeds upload limit');
        }
        ok('originalQuality (#8873, #8889, #8892) sends photos and videos as they are only while the switch is on');
    }

    // 81. v0.1.21 upgrades: hideUpsells (+17 Orbs/coachmark/promo hooks preserving hook order),
    //     hideSystemMessages (+3 #1088 categories + cache invalidation), and fullImages/originalQuality Wi-Fi-only (#6200 NetworkStore).
    {
        const h = createHarness({ hideUpsells: true, hideSystemMessages: true, fullImages: true, originalQuality: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        let hookCalls = 0;
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                createElement: ce,
                forwardRef: fn => fn,
                useState: v => { hookCalls++; return [typeof v === 'function' ? v() : v, () => {}]; },
                useEffect: () => { hookCalls++; },
                useMemo: f => { hookCalls++; return f(); },
                useCallback: f => { hookCalls++; return f; },
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', Pressable: 'Pressable', ScrollView: 'ScrollView' };
        }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        let netType = 'cellular';
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getType: () => netType } };
        }, 6200, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                useScheduledMessageDraftCoachmarkState: () => {
                    hookCalls += 2; // simulate React hooks inside Discord hook
                    return { isCoachmarkVisible: true, dismissCoachmark: () => {} };
                },
            };
        }, 14601, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                openBalanceWidgetActionSheet: () => {},
                useIsOrbWalletEntrypointEnabled: () => true,
                useOrbBalanceEntrypoint: () => ({}),
            };
        }, 17528, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                Orbchievements: {}, OrbchievementsMobile: {},
                useIsOrbchievementsEnabled: () => true,
                useIsOrbchievementsMobileEnabled: () => true,
            };
        }, 17541, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: () => ce('Menu', null),
                OrbsOnboardingMenuDismissibleContent: {},
                useIsOrbWalletEntryRowShown: () => true,
                useOpenOrbWalletFromYouScreen: () => () => {},
            };
        }, 18343, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { OrbOnboardingPill: () => ce('Pill', null), default: () => ce('Pill', null), displayName: 'OrbOnboardingPill' }; }, 18344, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { OrbWalletEntryRow: () => ce('Row', null) }; }, 18345, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ce('Shop', null) }; }, 19639, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { BalanceWidgetPill: () => ce('Bal', null), default: () => ce('Bal', null), displayName: 'BalanceWidgetPill' }; }, 10044, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getMobileOptimizedSrc: src => src + '&resized=1' }; }, 1495, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getUserAvatarURL: () => 'https://cdn.discordapp.com/avatars/1/a.png?size=64' } }; }, 1414, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { canSkipVideoTranscode: () => false }; }, 8889, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getAdaptiveImageCompressionQuality: () => 0.4 }; }, 8892, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { MessageTypes: { USER_JOIN: 7, CHANNEL_PINNED_MESSAGE: 6, THREAD_CREATED: 18, POLL_RESULT: 46, CALL: 3, VOICE_SESSION: 65, GUILD_DEADCHAT_REVIVE_PROMPT: 40, CHAT_WALLPAPER_SET: 56, EMOJI_ADDED: 63 } };
        }, 1072, []);
        let streamCalls = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: p => { const out = []; p.messages.forEach(msg => out.push(msg.id)); streamCalls.push({ ids: out, forceRender: !!p.forceRender }); return out; } };
        }, 14561, []);

        __r(19); __r(17); __r(6200); __r(1072);
        const m14601 = __r(14601), m17528 = __r(17528), m17541 = __r(17541), m18343 = __r(18343), m18344 = __r(18344), m18345 = __r(18345), m19639 = __r(19639), m10044 = __r(10044);
        const m1495 = __r(1495), m1414 = __r(1414), m8889 = __r(8889), m8892 = __r(8892), stream = __r(14561).default;

        // hideUpsells: off vs on, hook order preserved on #14601
        internal.setSetting('hideUpsells', false);
        hookCalls = 0;
        assert.equal(m14601.useScheduledMessageDraftCoachmarkState().isCoachmarkVisible, true);
        const offHooks = hookCalls;
        assert.equal(m17528.useIsOrbWalletEntrypointEnabled(), true);
        assert.equal(m17541.useIsOrbchievementsMobileEnabled(), true);
        assert.equal(m18343.useIsOrbWalletEntryRowShown(), true);
        assert.ok(m18345.OrbWalletEntryRow() !== null);

        internal.setSetting('hideUpsells', true);
        hookCalls = 0;
        const onDraft = m14601.useScheduledMessageDraftCoachmarkState();
        assert.equal(onDraft.isCoachmarkVisible, false, '#14601 hides draft coachmark');
        assert.equal(typeof onDraft.dismissCoachmark, 'function', '#14601 keeps extra fields intact');
        assert.equal(hookCalls, offHooks, '#14601 runs exact same hook count whether hideUpsells is on or off');
        assert.equal(m17528.useIsOrbWalletEntrypointEnabled(), false);
        assert.equal(m17541.useIsOrbchievementsEnabled(), false);
        assert.equal(m17541.useIsOrbchievementsMobileEnabled(), false);
        assert.equal(m18343.useIsOrbWalletEntryRowShown(), false);
        assert.equal(m18343.default(), null);
        assert.equal(m18344.OrbOnboardingPill(), null);
        assert.equal(m18345.OrbWalletEntryRow(), null);
        assert.equal(m10044.BalanceWidgetPill(), null);
        assert.equal(m19639.default(), null);

        // hideSystemMessages: Prompts (default true), Calls, Cosmetic + stream cache invalidation
        internal.setSetting('hideSystemMessages', true);
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 40 }), true, 'Prompts hidden by default when hideSystemMessages is on');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 47 }), true, 'CHANGELOG prompt hidden');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 3 }), false, 'Calls kept by default');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 56 }), false, 'Cosmetic kept by default');
        internal.setSetting('hideSystemMessagesCalls', true);
        internal.setSetting('hideSystemMessagesCosmetic', true);
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 3 }), true, 'CALL hidden when Calls switch on');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 65 }), true, 'VOICE_SESSION hidden when Calls switch on');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 56 }), true, 'CHAT_WALLPAPER_SET hidden when Cosmetic switch on');
        assert.equal(internal.hideSystemMessageShouldDropMsg({ type: 63 }), true, 'EMOJI_ADDED hidden when Cosmetic switch on');
        const mgr = {};
        const batch = [{ id: 'n1', type: 0 }, { id: 'p1', type: 40 }, { id: 'c1', type: 3 }, { id: 'w1', type: 56 }];
        stream({ chatManager: mgr, messages: batch });
        assert.deepEqual(streamCalls[0].ids, ['n1'], 'stream filters Prompts, Calls, and Cosmetic');
        internal.setSetting('hideSystemMessagesCosmetic', false);
        stream({ chatManager: mgr, messages: batch });
        assert.deepEqual(streamCalls[1].ids, ['n1', 'w1'], 'toggling Cosmetic immediately updates stream');
        assert.equal(streamCalls[1].forceRender, true, 'toggling Cosmetic triggers forceRender via ver change');
        assert.ok(JSON.stringify(internal.HideSystemMessagesSettings()).includes('Prompts & promos'));

        // fullImages & originalQuality Wi-Fi-only (#6200)
        internal.setSetting('fullImages', true);
        internal.setSetting('fullImagesWifiOnly', true);
        internal.setSetting('originalQuality', true);
        internal.setSetting('originalQualityWifiOnly', true);
        netType = 'cellular';
        assert.equal(internal.isOnWifiNetwork(), false, 'cellular detected as non-Wi-Fi');
        assert.ok(m1495.getMobileOptimizedSrc('https://cdn.discordapp.com/attachments/1/2/pic.png?width=400', 800, 600).includes('resized=1'), 'fullImages stays resized on cellular when WifiOnly');
        assert.ok(m1414.default.getUserAvatarURL().includes('size=64'), 'avatars stay 64px on cellular when WifiOnly');
        assert.equal(m8889.canSkipVideoTranscode({}, {}, 5e6, 10e6), false, 'originalQuality skips video bypass on cellular when WifiOnly');
        assert.equal(m8892.getAdaptiveImageCompressionQuality(1e7), 0.4, 'originalQuality keeps stock HEIC compression on cellular when WifiOnly');

        netType = 'wifi';
        assert.equal(internal.isOnWifiNetwork(), true, 'wifi detected as Wi-Fi');
        assert.equal(m1495.getMobileOptimizedSrc('https://cdn.discordapp.com/attachments/1/2/pic.png?width=400', 800, 600), 'https://cdn.discordapp.com/attachments/1/2/pic.png', 'fullImages loads original URL on Wi-Fi');
        assert.ok(m1414.default.getUserAvatarURL().includes('size=512'), 'avatars upscale to 512px on Wi-Fi');
        assert.equal(m8889.canSkipVideoTranscode({}, {}, 5e6, 10e6), true, 'originalQuality restores video bypass on Wi-Fi');
        assert.equal(m8892.getAdaptiveImageCompressionQuality(1e7), 0.95, 'originalQuality restores 0.95 HEIC quality on Wi-Fi');
        assert.ok(JSON.stringify(internal.FullImagesSettings()).includes('Only on Wi-Fi'));
        assert.ok(JSON.stringify(internal.OriginalQualitySettings()).includes('Only on Wi-Fi'));
        ok('v0.1.21 upgrades verified: hideUpsells Orbs/coachmark hooks, hideSystemMessages #1088 categories, and Wi-Fi-only HD/original');
    }

    // 82. v0.1.21 new features: collapseCategories (#7881/#5236/#572/#19068/#10895) & quickPins (#12589/#12649/#15640/#10895/#18839)
    {
        const h = createHarness({ collapseCategories: true, quickPins: true });
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const renderTree = n => {
            if (!n || typeof n !== 'object') return n;
            if (Array.isArray(n)) return n.map(renderTree);
            if (typeof n.type === 'function') return renderTree(n.type(n.props || {}));
            if (n.props && n.props.children) return Object.assign({}, n, { props: Object.assign({}, n.props, { children: renderTree(n.props.children) }) });
            return n;
        };
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                Fragment: 'Fragment',
                createElement: ce,
                cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }),
                useState: v => [typeof v === 'function' ? v() : v, () => {}],
                useEffect: () => {},
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', Pressable: 'Pressable', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup', ActionSheet: 'ActionSheet' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { open() {}, hideActionSheet() {} } }; }, 5542, []);

        const collapsedSet = new Set();
        const subs = new Map();
        const dispatched = [];
        const flux = {
            dispatch(a) {
                dispatched.push(a);
                if (a.type === 'CATEGORY_COLLAPSE') collapsedSet.add(a.id);
                if (a.type === 'CATEGORY_EXPAND') collapsedSet.delete(a.id);
                if (a.type === 'CATEGORY_COLLAPSE_ALL') ['cat1', 'cat2', 'cat3'].forEach(id => collapsedSet.add(id));
                if (a.type === 'CATEGORY_EXPAND_ALL') collapsedSet.clear();
                (subs.get(a.type) || []).forEach(fn => fn(a));
            },
            subscribe(t, fn) { if (!subs.has(t)) subs.set(t, []); subs.get(t).push(fn); },
            unsubscribe() {},
        };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: flux }; }, 572, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { isCollapsed: id => collapsedSet.has(id) } }; }, 7881, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getChannels: () => ({ GUILD_CATEGORY: [{ channel: { id: 'cat1' } }, { channel: { id: 'cat2' } }, { channel: { id: 'cat3' } }] }) } };
        }, 5236, []);
        ctx.__d((g, r, id, ia, m) => {
            const chans = { cat1: { id: 'cat1', guild_id: '11111111111111111' }, ch1: { id: 'ch1', name: 'general', guild_id: '11111111111111111' } };
            m.exports = { default: { getChannel: id => chans[id] || null } };
        }, 5155, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { getGuilds: () => ({ '11111111111111111': { id: '11111111111111111', name: 'Alpha Server' } }) } };
        }, 5177, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => 'ch1' } }; }, 5209, []);
        const pinCalls = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: (cid, src) => pinCalls.push({ cid, src }) }; }, 12589, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getPins: cid => cid === 'ch1' ? [{ id: 'm1' }, { id: 'm2' }] : [] } }; }, 12649, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: p => ce('GuildTitle', p) }; }, 15640, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => [{ label: 'Invite', action: () => {} }] }; }, 19068, []);
        const makeSheet = () => {
            const Inner = () => ce('View', null, ce('TableRow', { key: 'orig1', label: 'Mute', onPress: () => {} }), ce('TableRow', { key: 'orig2', label: 'Settings', onPress: () => {} }));
            return { default: () => ce(Inner, { channel: { id: 'ch1', guild_id: '11111111111111111' } }) };
        };
        ctx.__d((g, r, id, ia, m) => { m.exports = makeSheet(); }, 10895, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = makeSheet(); }, 18839, []);

        __r(19); __r(17); __r(572); __r(7881); __r(5236); __r(5155); __r(5177); __r(5209); __r(12589); __r(12649);
        const srvMenu = __r(19068).default;
        const chSheet = __r(10895).default;
        const thSheet = __r(18839).default;
        const chHeader = __r(15640).default;

        internal.setSetting('collapseCategories', true);
        internal.setSetting('quickPins', true);

        // 1) Server menu & channel sheet show Collapse all categories -> dispatch CATEGORY_COLLAPSE_ALL -> flips to Expand all categories
        const items1 = srvMenu('11111111111111111');
        const colRow = items1.find(x => x.label === 'Collapse all categories');
        assert.ok(colRow, '#19068 adds Collapse all categories');
        colRow.action();
        assert.equal(collapsedSet.size, 3, 'all 3 categories collapsed');
        const items2 = srvMenu('11111111111111111');
        const expRow = items2.find(x => x.label === 'Expand all categories');
        assert.ok(expRow, '#19068 flips to Expand all categories when all collapsed');
        expRow.action();
        assert.equal(collapsedSet.size, 0, 'all categories expanded');

        // 2) Accordion mode closes sibling categories when one expands
        internal.setSetting('collapseCategoriesAccordion', true);
        flux.dispatch({ type: 'CATEGORY_EXPAND', id: 'cat1' });
        h.advance(10);
        assert.equal(collapsedSet.has('cat1'), false, 'expanded category stays open');
        assert.equal(collapsedSet.has('cat2') && collapsedSet.has('cat3'), true, 'accordion collapses sibling categories');

        // 3) Channel sheet (#10895) gets both Collapse/Expand categories and Pinned messages (2); Thread sheet (#18839) gets Pinned messages (2)
        const chTree = JSON.stringify(renderTree(chSheet()));
        assert.ok(chTree.includes('fifix-collapse-cats'), '#10895 adds collapse categories row');
        assert.ok(chTree.includes('Pinned messages (2)'), '#10895 shows Pinned messages with loaded count');
        const thTree = JSON.stringify(renderTree(thSheet()));
        assert.ok(thTree.includes('Pinned messages (2)'), '#18839 shows Pinned messages with loaded count');

        // 4) ChannelHeader (#15640) renders quick pin button with count 2 and opens #12589 openPinnedMessages
        const hdrTree = renderTree(chHeader({ channelId: 'ch1' }));
        const hdrStr = JSON.stringify(hdrTree);
        assert.ok(hdrStr.includes('Pinned messages (2)'), '#15640 adds quick pins header button with count');
        function findBtn(n) {
            if (!n || typeof n !== 'object') return null;
            if (n.props && n.props.accessibilityLabel === 'Pinned messages (2)') return n;
            const kids = n.props && n.props.children;
            if (Array.isArray(kids)) { for (const k of kids) { const r = findBtn(k); if (r) return r; } }
            else if (kids) return findBtn(kids);
            return null;
        }
        const pinBtn = findBtn(hdrTree);
        assert.ok(pinBtn && typeof pinBtn.props.onPress === 'function');
        pinBtn.props.onPress();
        assert.deepEqual(pinCalls, [{ cid: 'ch1', src: 'header' }], 'tapping header pin calls #12589 openPinnedMessages');
        assert.ok(JSON.stringify(internal.CollapseCategoriesSettings()).includes('Alpha Server'));
        assert.ok(JSON.stringify(internal.QuickPinsSettings()).includes('#general'));
        ok('collapseCategories & quickPins verified end-to-end across stores, menus, headers, and settings pages');
    }

    // 83. Port & Upgrade pass: #6849 spoiler gate, #9301/#15661 upsells, forceKrisp (#13034/#13035/#2133), noVoiceCancel options, screenshotRedactorAvatars
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                Fragment: 'Fragment', createElement: ce,
                cloneElement: (el, p) => Object.assign({}, el, { props: Object.assign({}, el.props, p) }),
                useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {},
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ({}), Toast: { show() {} } }; }, 18, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { didAgree: () => false } }; }, 6849, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { isPremiumOfferReminderExperimentEnabled: () => true }; }, 9301, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ({ banner: true }) }; }, 15661, []);
        const ncCalls = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { setNoiseCancellation: (v, ctx) => ncCalls.push(['nc', v, ctx]), setNoiseSuppression: (v) => ncCalls.push(['ns', v]) } }; }, 6215, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { KRISP: 'KRISP', getSelectedNoiseSuppressionOption: () => 'NONE', useSelectedNoiseSuppressionOption: () => 'NONE' }; }, 13034, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getNoiseCancellationDeferredToSystem: () => true, useNoiseCancellationDeferredToSystem: () => true }; }, 13035, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { isNoiseCancellationSupported: () => false } }; }, 2133, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => false }; }, 16569, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { VoiceMessageAnimationState: { CANCELLING: 'CANCELLING' } }; }, 14573, []);
        let recState = 'STARTED', animRuns = 0, ends = 0;
        ctx.__d((g, r, id, ia, m) => { m.exports = { setVoiceMessageAnimationState: () => { animRuns++; }, useVoiceMessagesUIStore: { getState: () => ({ recordingStatus: recState }) } }; }, 14572, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { endAudioRecording: () => { ends++; return Promise.resolve(); } }; }, 14664, []);

        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(6215); __r(14573);
        const s6849 = __r(6849), s9301 = __r(9301), s15661 = __r(15661);
        const s13034 = __r(13034), s13035 = __r(13035), s2133 = __r(2133), s16569 = __r(16569);
        const s14572 = __r(14572), s14664 = __r(14664);

        internal.setSetting('bypassGates', true);
        internal.setSetting('bypassGatesSpoilers', true);
        assert.equal(s6849.default.didAgree('ch1'), true, '#6849.didAgree bypassed');
        internal.setSetting('hideUpsells', true);
        assert.equal(s9301.isPremiumOfferReminderExperimentEnabled(), false, '#9301 suppressed');
        assert.equal(s15661.default({}), null, '#15661 upsell suppressed');

        internal.setSetting('forceKrisp', true);
        internal.setSetting('forceKrispSkipSystem', true);
        assert.equal(s16569.default(), true);
        assert.equal(s13034.getSelectedNoiseSuppressionOption(), 'KRISP');
        assert.equal(s13034.useSelectedNoiseSuppressionOption(), 'KRISP');
        assert.equal(s13035.getNoiseCancellationDeferredToSystem(), false);
        assert.equal(s13035.useNoiseCancellationDeferredToSystem(), false);
        assert.equal(s2133.default.isNoiseCancellationSupported(), true);
        assert.equal(internal.forceKrispApplyNow(), true);
        assert.equal(ncCalls[0][0] === 'nc' && ncCalls[0][1] === true && ncCalls[1][1] === false, true);
        assert.ok(JSON.stringify(internal.ForceKrispSettings()).includes('Bypass OS system noise cancellation'));

        // noVoiceCancel guards respect sub-options
        internal.setSetting('noVoiceCancel', true);
        internal.setSetting('noVoiceCancelGuardLock', false);
        s14572.setVoiceMessageAnimationState('CANCELLING');
        assert.equal(animRuns, 1, 'noVoiceCancelGuardLock=false lets CANCELLING pass');
        internal.setSetting('noVoiceCancelGuardLock', true);
        s14572.setVoiceMessageAnimationState('CANCELLING');
        assert.equal(animRuns, 1, 'noVoiceCancelGuardLock=true blocks CANCELLING');
        internal.setSetting('noVoiceCancelAppSwitch', false);
        s14664.endAudioRecording();
        assert.equal(ends, 1, 'noVoiceCancelAppSwitch=false lets endAudioRecording pass');
        assert.ok(JSON.stringify(internal.NoVoiceCancelSettings()).includes('Guard slide-to-cancel gesture'));

        // screenshotRedactorAvatars switch & redactorMessage
        internal.setSetting('screenshotRedactor', true);
        internal.setSetting('screenshotRedactorAvatars', true);
        const red = internal.redactorMessage({ id: 'm1', username: 'Alice', authorId: '1', avatarURL: 'https://cdn/av.png', author: { id: '1', username: 'Alice', avatar: 'h', avatarURL: 'https://cdn/av.png' }, content: 'hi' });
        assert.equal(red.avatarURL, null, 'avatar redacted when screenshotRedactorAvatars=true');
        assert.equal(red.author.avatar, null, 'author.avatar redacted when screenshotRedactorAvatars=true');
        internal.setSetting('screenshotRedactorAvatars', false);
        const keptAv = internal.redactorMessage({ id: 'm2', username: 'Alice', authorId: '1', avatarURL: 'https://cdn/av.png', author: { id: '1', username: 'Alice', avatar: 'h', avatarURL: 'https://cdn/av.png' }, content: 'hi' });
        assert.equal(keptAv.avatarURL, 'https://cdn/av.png', 'avatar preserved when screenshotRedactorAvatars=false');
        assert.ok(JSON.stringify(internal.ScreenshotRedactorSettings()).includes('Hide profile avatars'));
        ok('port & upgrade hooks (#6849, #9301, #15661, forceKrisp, noVoiceCancel sub-options, screenshotRedactorAvatars) verified');
    }

    // 84. voicePlayback: background pause suppression (#17027/#17028) & speed Settings UI
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { Fragment: 'Fragment', createElement: ce, cloneElement: (e, p) => Object.assign({}, e, { props: Object.assign({}, e.props, p) }), useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {} };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        let mgrOrigCalls = 0, modPauseCalls = 0, nativePauseCalls = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: { appState: 'active', handleAppStateChanged(n) { mgrOrigCalls++; this.appState = n.state; } },
                pauseCurrentAudioPlayer: x => { modPauseCalls++; return x; },
            };
        }, 17027, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { default: { pauseCurrentPlayer: x => { nativePauseCalls.push(x); } } };
        }, 17028, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954);
        const m17027 = __r(17027), m17028 = __r(17028);

        internal.setSetting('voicePlayback', true);
        internal.setSetting('voicePlaybackBg', true);
        m17027.default.handleAppStateChanged({ state: 'background' });
        assert.equal(m17027.default.appState, 'background');
        assert.equal(mgrOrigCalls, 0, 'background state skips manager pause');
        m17027.pauseCurrentAudioPlayer(true);
        m17028.default.pauseCurrentPlayer(true);
        assert.equal(modPauseCalls, 0);
        assert.equal(nativePauseCalls.length, 0);
        m17027.pauseCurrentAudioPlayer(false);
        m17028.default.pauseCurrentPlayer(false);
        assert.equal(modPauseCalls, 1, 'explicit user pause (false) still fires');
        assert.deepEqual(nativePauseCalls, [false]);
        m17027.default.handleAppStateChanged({ state: 'active' });
        assert.equal(mgrOrigCalls, 1, 'returning to active runs manager normally');
        const uiStr = JSON.stringify(internal.VoicePlaybackSettings());
        assert.ok(uiStr.includes('1.0x (Default)') && uiStr.includes('1.5x') && uiStr.includes('Keep playing in background'));
        ok('voicePlayback background pause guard & speed UI verified');
    }

    // 85. hideIcymi (#10220 hook-order-safe & #10205 empty feeds) + messageRequests (#7031/#10987)
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { Fragment: 'Fragment', createElement: ce, cloneElement: (e, p) => Object.assign({}, e, { props: Object.assign({}, e.props, p) }), useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {} };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView', Alert: { alert: (t, msg, btns) => btns && btns[1] && btns[1].onPress && btns[1].onPress() } }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        let hookOrderCalls = 0;
        ctx.__d((g, r, id, ia, m) => { m.exports = { getICYMIEnabled: () => true, useICYMIEnabled: () => { hookOrderCalls++; return true; }, icymiEnabled: () => true }; }, 10220, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { hasNewContent: () => true, getHydratedItems: () => ['a'], getDehydratedItems: () => ['b'], getUnreadDisplayItems: () => ['c'], getNewUnreadItems: () => ['d'] } }; }, 10205, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getUser: id => ({ id, globalName: 'User-' + id }) } }; }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannel: cid => ({ id: cid, recipients: ['u-' + cid] }) } }; }, 5155, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getMessageRequestChannelIds: () => ['c1'] } }; }, 7030, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getSpamChannelsCount: () => 4, getSpamChannelIds: () => ['s1', 's2'] } }; }, 7031, []);
        const mrCalls = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                acceptMessageRequest: id => { mrCalls.push(['accept', id]); return Promise.resolve(); },
                rejectMessageRequest: id => { mrCalls.push(['reject', id]); return Promise.resolve(); },
                rejectMessageRequestBatch: ids => { mrCalls.push(['batch', ids]); return Promise.resolve(); },
            };
        }, 10987, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(1388); __r(5155); __r(7030); __r(10987);
        const m10220 = __r(10220), m10205 = __r(10205), m7031 = __r(7031);

        internal.setSetting('hideIcymi', true);
        internal.setSetting('hideIcymiClearFeeds', true);
        assert.equal(m10220.useICYMIEnabled(), false);
        assert.equal(hookOrderCalls, 1, 'useICYMIEnabled ran orig hook before overriding');
        assert.equal(m10205.default.hasNewContent(), false);
        assert.equal(m10205.default.getHydratedItems().length, 0);
        assert.ok(JSON.stringify(internal.HideIcymiSettings()).includes('Clear cached ICYMI feed data'));

        internal.setSetting('messageRequests', true);
        internal.setSetting('messageRequestsHideSpam', false);
        assert.equal(m7031.default.getSpamChannelsCount(), 4);
        internal.setSetting('messageRequestsHideSpam', true);
        assert.equal(m7031.default.getSpamChannelsCount(), 0);
        assert.equal(m7031.default.getSpamChannelIds().length, 0);
        const col = internal.messageRequestsCollect();
        assert.equal(col.requests.length, 1);
        assert.equal(col.requests[0].title, 'User-u-c1');
        assert.equal(internal.messageRequestsAct('c1', true), true);
        internal.messageRequestsRejectBatch(['s1', 's2'], 'filtered spam threads');
        assert.deepEqual(mrCalls, [['accept', 'c1'], ['batch', ['s1', 's2']]]);
        assert.ok(JSON.stringify(internal.MessageRequestsSettings()).includes('User-u-c1'));
        ok('hideIcymi (#10220/#10205) & messageRequests (#7030/#7031/#10987) verified');
    }

    // 86. pollTools (#8861/#13539/#12633/#10895) & codecControl (#16849/#6147/#6100)
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const renderTree = n => {
            if (!n || typeof n !== 'object') return n;
            if (Array.isArray(n)) return n.map(renderTree);
            if (typeof n.type === 'function') return renderTree(n.type(n.props || {}));
            if (n.props && n.props.children) return Object.assign({}, n, { props: Object.assign({}, n.props, { children: renderTree(n.props.children) }) });
            return n;
        };
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { Fragment: 'Fragment', createElement: ce, cloneElement: (e, p) => Object.assign({}, e, { props: Object.assign({}, e.props, p) }), useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect: () => {} };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup', ActionSheet: 'ActionSheet' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getChannelId: () => 'ch-poll' } }; }, 5209, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { getTotalVotes: p => 10 }; }, 8861, []);
        const modalOpens = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { openCreatePollModal: cid => modalOpens.push(cid) }; }, 13539, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ce('View', null, ce('TableRow', { key: 'a', label: 'A', onPress: () => {} }), ce('TableRow', { key: 'b', label: 'B', onPress: () => {} })) }; }, 12633, []);
        ctx.__d((g, r, id, ia, m) => {
            const Inner = () => ce('View', null, ce('TableRow', { key: 'a', label: 'A', onPress: () => {} }), ce('TableRow', { key: 'b', label: 'B', onPress: () => {} }));
            m.exports = { default: () => ce(Inner, { channel: { id: 'ch-poll' } }) };
        }, 10895, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { canUseVoiceActivity: () => false } }; }, 16849, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                getExperimentCodecs: () => [{ name: 'VP8', decode: true, encode: true }, { name: 'AV1', decode: true, encode: false }],
                filterVideoCodecs: arr => arr,
                filterParsedVideoCodecs: arr => arr,
            };
        }, 6147, []);
        class VQM { setGoliveQuality(q) { this.last = q; } }
        ctx.__d((g, r, id, ia, m) => { m.exports = { VideoQualityManager: VQM }; }, 6100, []);
        __r(19); __r(17); __r(7746); __r(7443); __r(7954); __r(5209); __r(8861); __r(13539);
        const msgSheet = __r(12633).default, chSheet = __r(10895).default;
        const m16849 = __r(16849), m6147 = __r(6147), m6100 = __r(6100);

        internal.setSetting('pollTools', true);
        internal.setSetting('pollToolsCopyVotes', true);
        const pollMsg = {
            poll: {
                question: { text: 'Lunch?' },
                answers: [{ answerId: 1, pollMedia: { text: 'Pizza' } }, { answerId: 2, pollMedia: { text: 'Tacos' } }],
                results: { answerCounts: [{ id: 1, count: 7 }, { id: 2, count: 3 }] }
            }
        };
        const formatted = internal.pollToolsFormat(pollMsg);
        assert.ok(formatted.includes('Lunch? (10 votes)') && formatted.includes('Pizza: 7 (70%)') && formatted.includes('Tacos: 3 (30%)'));
        assert.ok(JSON.stringify(msgSheet({ message: pollMsg })).includes('Copy poll results'));
        assert.ok(JSON.stringify(renderTree(chSheet())).includes('Create poll'));
        assert.equal(internal.pollToolsOpenModal('ch-poll'), true);
        assert.deepEqual(modalOpens, ['ch-poll']);
        assert.ok(JSON.stringify(internal.PollToolsSettings()).includes('Open poll builder'));

        internal.setSetting('codecControl', true);
        internal.setSetting('codecControlForceVad', true);
        assert.equal(m16849.default.canUseVoiceActivity(), true);
        internal.setSetting('codecControlMode', 'av1_hevc');
        const c1 = m6147.getExperimentCodecs();
        assert.ok(c1.find(x => x.name === 'AV1' && x.encode) && c1.find(x => x.name === 'H265' && x.encode));
        internal.setSetting('codecControlMode', 'h264_compat');
        assert.equal(m6147.getExperimentCodecs().some(x => x.name === 'AV1'), false);
        const f1 = m6147.filterVideoCodecs([{ name: 'AV1' }, { name: 'H265' }, { name: 'H264' }]);
        assert.deepEqual(f1.map(x => x.name), ['H264']);
        internal.setSetting('codecControlHighBitrate', true);
        const mgr = new m6100.VideoQualityManager();
        mgr.setGoliveQuality({ bitrateMin: 150000, bitrateMax: 2500000, bitrateTarget: 1500000 });
        assert.equal(mgr.last.bitrateMax, 6000000);
        assert.equal(mgr.last.bitrateTarget, 3500000);
        assert.ok(JSON.stringify(internal.CodecControlSettings()).includes('Prefer AV1 & HEVC'));
        ok('pollTools (#8861/#13539/#12633/#10895) & codecControl (#16849/#6147/#6100) verified');
    }

    // 40. #18: Mod View snapshot collection, flags/roles/permissions/voice/messages, supplemental invite, native mod actions & UI hooks
    {
        const h = createHarness();
        const { ctx, __r, api, internal } = h;
        const ce = (type, props, ...children) => ({
            $$typeof: Symbol.for('react.element'),
            type,
            key: props && props.key != null ? String(props.key) : null,
            props: Object.assign({}, props || {}, {
                children: children.length <= 1 ? children[0] : children
            })
        });
        const renderTree = n => {
            if (!n || typeof n !== 'object') return n;
            if (Array.isArray(n)) return n.map(renderTree);
            if (typeof n.type === 'function') return renderTree(n.type(n.props || {}));
            if (n.props && n.props.children) return Object.assign({}, n, { props: Object.assign({}, n.props, { children: renderTree(n.props.children) }) });
            return n;
        };
        const effectCbs = [];
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                Fragment: 'Fragment',
                createElement: ce,
                cloneElement: (e, p) => Object.assign({}, e, { key: p && p.key != null ? String(p.key) : e.key, props: Object.assign({}, e.props, p || {}) }),
                useState: v => [typeof v === 'function' ? v() : v, () => {}],
                useEffect: fn => effectCbs.push(fn),
                useRef: v => ({ current: v }),
                useMemo: f => f(),
                useCallback: f => f,
            };
        }, 19, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' }; }, 17, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRowGroup: 'TableRowGroup', ActionSheet: 'ActionSheet' }; }, 7746, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableRow: 'TableRow' }; }, 7443, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { TableSwitchRow: 'TableSwitchRow' }; }, 7954, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { Text: 'Text' }; }, 5919, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { Button: 'Button' }; }, 5926, []);
        const copied = [], openedSheets = [], toasts = [], actions = [];
        ctx.__d((g, r, id, ia, m) => { m.exports = { Clipboard: { setString: s => copied.push(s), getString: () => Promise.resolve('') } }; }, 7946, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { hideActionSheet: () => {} }, showActionSheet: o => openedSheets.push(o) }; }, 5542, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { open: (k, o) => toasts.push(o && o.text) } }; }, 6005, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                Permissions: {
                    ADMINISTRATOR: 8n, MANAGE_GUILD: 32n, MANAGE_ROLES: 268435456n,
                    MANAGE_CHANNELS: 16n, KICK_MEMBERS: 2n, BAN_MEMBERS: 4n,
                    MODERATE_MEMBERS: 1099511627776n, MANAGE_MESSAGES: 8192n,
                    MENTION_EVERYONE: 131072n, MANAGE_WEBHOOKS: 536870912n
                }
            };
        }, 1083, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { computePermissions: () => 2n | 4n | 8192n | 268435456n };
        }, 5243, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    can: () => true,
                    canManageUser: (perm, user, guild) => !!(user && guild && user.id === '300000000000000001')
                }
            };
        }, 5238, []);
        const me = { id: '100000000000000001', username: 'moduser', globalName: 'ModUser' };
        const target = { id: '300000000000000001', username: 'suspect', globalName: 'Suspect', bot: false };
        const inviter = { id: '200000000000000001', username: 'inviter', globalName: 'Inviter' };
        const guild = { id: '900000000000000001', name: 'ModGuild', ownerId: '500000000000000001' };
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getCurrentUser: () => me,
                    getUser: uid => ({ [me.id]: me, [target.id]: target, [inviter.id]: inviter }[uid] || null)
                }
            };
        }, 1388, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getGuild: gid => gid === guild.id ? guild : null } }; }, 5177, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getChannel: cid => ({
                        '701': { id: '701', guild_id: guild.id, name: 'general' },
                        '702': { id: '702', guild_id: guild.id, name: 'mod-log' },
                        '799': { id: '799', name: 'dm-only' },
                    }[cid] || null)
                }
            };
        }, 5155, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getChannels: () => ({
                        SELECTABLE: [{ channel: { id: '701' } }, { channel: { id: '702' } }],
                        VOCAL: []
                    })
                }
            };
        }, 5236, []);
        const futureIso = new Date(Date.now() + 90 * 60000).toISOString();
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getMember: (gid, uid) => uid === target.id ? {
                        userId: target.id, guildId: guild.id, nick: 'SusNick',
                        roles: ['r1', 'r2'], flags: (1 << 0) | (1 << 8),
                        joinedAt: '2025-05-01T00:00:00Z',
                        communicationDisabledUntil: futureIso
                    } : null
                }
            };
        }, 5218, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getRole: (gid, rid) => ({
                        r1: { id: 'r1', name: 'Member', colorString: '#99aab5', position: 1 },
                        r2: { id: 'r2', name: 'Verified', colorString: '#57f287', position: 10 },
                    }[rid] || null)
                }
            };
        }, 5212, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                GuildMemberFlags: { DID_REJOIN: 1 << 0, COMPLETED_ONBOARDING: 1 << 1, AUTOMOD_QUARANTINED_USERNAME_OR_GUILD_NICKNAME: 1 << 8 }
            };
        }, 5224, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { isMemberCommunicationDisabled: mem => !!(mem && mem.communicationDisabledUntil) };
        }, 5225, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getVoiceStateForUser: uid => uid === target.id ? { channelId: '702', selfMute: true, selfStream: false } : null
                }
            };
        }, 5971, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                default: {
                    getMessages: cid => ({
                        _array: cid === '701' ? [
                            { id: 'm-other', author: { id: me.id }, content: 'Ignore me', timestamp: '2026-12-01T00:00:00Z' },
                            { id: 'm-old', author: { id: target.id }, content: 'Older cached note', timestamp: '2026-12-02T00:00:00Z' },
                        ] : cid === '702' ? [
                            { id: 'm-new', author: { id: target.id }, content: 'Latest alert message', timestamp: '2026-12-03T00:00:00Z' },
                        ] : []
                    })
                }
            };
        }, 6362, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getEnhancedMember: () => ({ hasUnusualDmActivity: true }) } }; }, 8697, []);
        let fetchedArgs = null;
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                getMemberSupplementalByGuildId: gid => gid === guild.id ? {
                    [target.id]: { sourceInviteCode: 'abc123', joinSourceType: 5, inviterId: inviter.id }
                } : null
            };
        }, 8704, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                fetchMemberSupplemental: (gid, uids) => { fetchedArgs = [gid, uids]; return Promise.resolve(); },
                getJoinSourceTypeLabel: () => 'Invite'
            };
        }, 8705, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { canToggleCommunicationDisableOnUser: (g, u) => u === target.id }; }, 11418, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { canKickMember: u => !!(u && u.id === target.id), canBanMember: u => !!(u && u.id === target.id) }; }, 14137, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: 'EditComp' }; }, 14138, []);
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                openDisableCommunication: o => actions.push(['disableComm', o]),
                openEnableCommunication: o => actions.push(['enableComm', o])
            };
        }, 14142, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: o => actions.push(['kick', o]) }; }, 14161, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: o => actions.push(['ban', o]) }; }, 14163, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { push: (cmp, props) => actions.push(['manage', cmp, props.guildId, props.userId]), pop: () => {} } }; }, 6838, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { ContextMenu: 'ContextMenu' }; }, 9148, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ce('ContextMenu', { items: [[{ label: 'Copy User ID', action() {} }]] }) }; }, 15675, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ce('TableRowGroup', null, ce('TableRow', { key: 'native-kick', label: 'Kick' })) }; }, 15771, []);
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: () => ce('View', null, ce('TableRow', { key: 'a', label: 'Reply', onPress: () => {} }), ce('TableRow', { key: 'b', label: 'Forward', onPress: () => {} })) }; }, 12633, []);

        __r(19); __r(17); __r(7746); __r(7443); __r(7946); __r(5542); __r(6005); __r(9148);
        __r(1083); __r(5243); __r(5238); __r(1388); __r(5177); __r(5155); __r(5236);
        __r(5218); __r(5212); __r(5224); __r(5225); __r(5971); __r(6362); __r(8697);
        __r(8704); __r(8705); __r(11418); __r(14137); __r(14138); __r(14142); __r(14161); __r(14163); __r(6838);

        assert.equal(internal.featureFor('modViewProfileMenu'), 'modView');
        assert.equal(internal.featureFor('modViewFetchSupplemental'), 'modView');
        assert.ok(api.settings && typeof internal.ModViewSettings === 'function');
        internal.setSetting('modView', true);
        internal.setSetting('modViewFetchSupplemental', false);

        const snap = internal.modViewCollectSnapshot(guild.id, target.id, '701', target);
        assert.equal(snap.displayName, 'SusNick');
        assert.equal(snap.isTimedOut, true);
        assert.equal(snap.roles[0].name, 'Verified', 'roles sorted descending by position');
        assert.ok(snap.flags.includes('Rejoined server') && snap.flags.includes('AutoMod quarantined name') && snap.flags.includes('Unusual DM activity'));
        assert.ok(snap.keyPerms.includes('Kick Members') && snap.keyPerms.includes('Ban Members') && snap.keyPerms.includes('Manage Roles'));
        assert.ok(snap.joinSummary.includes('abc123') && snap.joinSummary.includes('Inviter'));
        assert.equal(snap.voiceSummary, '#mod-log (Muted)');
        assert.deepEqual(JSON.parse(JSON.stringify(snap.messages.map(m => m.id))), ['m-new', 'm-old'], 'only target messages collected and sorted newest-first');
        assert.equal(snap.canTimeout && snap.canKick && snap.canBan && snap.canManage, true);

        const selfSnap = internal.modViewCollectSnapshot(guild.id, me.id, '701', me);
        assert.equal(selfSnap.canTimeout || selfSnap.canKick || selfSnap.canBan || selfSnap.canManage, false, 'moderation actions disabled on self');

        const summary = internal.modViewBuildSummaryText(snap);
        assert.ok(summary.includes('Mod View: SusNick (@suspect)') && summary.includes('Join source: Invite: abc123'));

        await internal.modViewInvokeAction('copySummary', { guildId: guild.id, userId: target.id, snapshot: snap });
        assert.equal(copied[0], summary);
        assert.ok(toasts.includes('Mod View summary copied'));

        await internal.modViewInvokeAction('fetchSupplemental', { guildId: guild.id, userId: target.id });
        assert.deepEqual(JSON.parse(JSON.stringify(fetchedArgs)), [guild.id, [target.id]]);

        for (const kind of ['timeout', 'manage', 'kick', 'ban']) {
            await internal.modViewInvokeAction(kind, { guildId: guild.id, userId: target.id, isTimedOut: false });
        }
        h.advance(100);
        assert.equal(actions[0][0], 'disableComm');
        assert.equal(actions[1][0], 'manage');
        assert.equal(actions[1][1], 'EditComp');
        assert.equal(actions[2][0], 'kick');
        assert.equal(actions[3][0], 'ban');

        const profMenu = renderTree(__r(15675).default({ user: target, guildId: guild.id, channelId: '701' }));
        assert.ok(JSON.stringify(profMenu).includes('Mod View'), 'profile menu injects Mod View');
        const modCard = renderTree(__r(15771).default({ user: target, guildId: guild.id, channelId: '701' }));
        assert.ok(JSON.stringify(modCard).includes('fifix-mod-view'), 'Moderator Actions card injects Mod View row');
        const msgMenuGuild = renderTree(__r(12633).default({ message: { id: 'm1', channel_id: '701', author: target }, channel: { id: '701', guild_id: guild.id } }));
        assert.ok(JSON.stringify(msgMenuGuild).includes('fifix-mod-view-msg'), 'guild message menu injects Mod View');
        const msgMenuDm = renderTree(__r(12633).default({ message: { id: 'm2', channel_id: '799', author: target }, channel: { id: '799' } }));
        assert.equal(JSON.stringify(msgMenuDm).includes('fifix-mod-view-msg'), false, 'DM message menu skips Mod View');

        assert.equal(internal.openModView(target.id, guild.id, '701', target), true);
        assert.equal(openedSheets.length, 1);
        const sheetJson = JSON.stringify(internal.ModViewSheet({ guildId: guild.id, userId: target.id, channelId: '701', user: target }));
        assert.ok(sheetJson.includes('Mod View') && sheetJson.includes('Verified') && sheetJson.includes('Latest alert message') && sheetJson.includes('Remove timeout'));

        internal.setSetting('modView', false);
        const mvOffJson = JSON.stringify(renderTree(internal.ModViewSettings()));
        assert.ok(mvOffJson.includes('status') && mvOffJson.includes('Turned off') && mvOffJson.includes('Where to open Mod View'));
        ok('#18: Mod View snapshot, flags/roles/permissions/messages, actions, UI hooks & Settings verified');
    }

    // #20: the switch and local gradient data must survive independent saves and restarts.
    {
        const uid = '10000000000000001';
        let disk = JSON.stringify({nitroThemes: {users: {[uid]: {preset: 42, theme: 1}}}, debugLogDefaultOn: true});
        const fm = {
            getConstants: () => ({DocumentsDirPath: '/docs'}),
            fileExists: p => Promise.resolve(String(p).endsWith('/fifix-settings.json')),
            readFile: () => Promise.resolve(disk),
            writeFile: (dir, file, text) => { if (file === 'fifix-settings.json') disk = text; return Promise.resolve(); },
        };
        const first = createHarness();
        first.internal.initFiles(fm);
        await first.flush();
        assert.equal(first.internal.nitroTheme.users[uid].preset, 42, 'recover legacy theme data');
        assert.equal(first.internal.settings.nitroThemes, false, 'do not guess overwritten old toggle');
        first.internal.setSetting('nitroThemes', true);
        await first.flush();
        let saved = JSON.parse(disk);
        assert.equal(saved.nitroThemes, true, 'toggle is stored as a boolean');
        assert.equal(saved.nitroThemeData.users[uid].preset, 42, 'theme data gets a separate key');
        const second = createHarness();
        second.internal.initFiles(fm);
        await second.flush();
        assert.equal(second.internal.settings.nitroThemes, true, 'toggle survives restart');
        assert.equal(second.internal.nitroTheme.users[uid].preset, 42, 'gradient survives restart');
        // Shared base themes remain when gradients are switched off.
        second.internal.nitroTheme.shared = {preset: null, theme: 1};
        second.internal.setSetting('nitroThemes', false);
        await second.flush();
        saved = JSON.parse(disk);
        assert.equal(saved.nitroThemes, false, 'off is not overwritten by saved theme data');
        const third = createHarness();
        third.internal.initFiles(fm);
        await third.flush();
        assert.equal(third.internal.settings.nitroThemes, false, 'off survives restart');
        assert.equal(third.internal.nitroTheme.shared.theme, 1, 'shared base theme preserved when off');
        assert.equal(third.internal.nitroTheme.users[uid], undefined, 'turning off clears local gradients');
        const plain = createHarness();
        assert.equal(JSON.parse(plain.internal.settingsSnapshot()).nitroThemes, false, 'plain boolean works without gradient data');
        ok('#20: Nitro theme toggle and legacy theme data persist independently across restarts');
    }

    // Guard every snapshot metadata field against colliding with a user-facing setting.
    {
        const h = createHarness();
        const body = SRC.slice(SRC.indexOf('    function settingsSnapshot()'), SRC.indexOf('    function save()'));
        const metadata = [...body.matchAll(/\bextra\.([A-Za-z][A-Za-z0-9_]*)\s*=/g)].map(m => m[1]);
        assert.ok(metadata.length > 10, 'snapshot fields are discoverable');
        for (const key of metadata) assert.equal(Object.hasOwn(h.internal.defaultSettings(), key), false, `snapshot metadata ${key} shadows a setting`);
        ok('snapshot metadata does not shadow any setting');
    }

    // Bookmarks had the same switch-vs-data collision; recover old lists without guessing the switch.
    {
        const item = {channelId:'10000000000000001', id:'10000000000000002', content:'saved'};
        let disk = JSON.stringify({localBookmarks:[item], debugLogDefaultOn:true});
        const fm = {
            getConstants: () => ({DocumentsDirPath:'/docs'}),
            fileExists: p => Promise.resolve(String(p).endsWith('/fifix-settings.json')),
            readFile: () => Promise.resolve(disk),
            writeFile: (dir, file, text) => { if (file === 'fifix-settings.json') disk = text; return Promise.resolve(); },
        };
        const h = createHarness(); h.internal.initFiles(fm); await h.flush();
        assert.equal(h.internal.localBookmarksMap.size, 1, 'legacy bookmark recovered');
        assert.equal(h.internal.settings.localBookmarks, false, 'overwritten switch is not guessed');
        h.internal.setSetting('localBookmarks', true); await h.flush();
        let saved = JSON.parse(disk);
        assert.equal(saved.localBookmarks, true);
        assert.equal(saved.localBookmarkData[0].content, 'saved');
        const next = createHarness(); next.internal.initFiles(fm); await next.flush();
        assert.equal(next.internal.settings.localBookmarks, true);
        assert.equal(next.internal.localBookmarksMap.size, 1);
        next.internal.setSetting('localBookmarks', false); await next.flush();
        saved = JSON.parse(disk);
        assert.equal(saved.localBookmarks, false);
        assert.equal(saved.localBookmarkData.length, 1, 'switching off does not delete bookmarks');
        const last = createHarness(); last.internal.initFiles(fm); await last.flush();
        assert.equal(last.internal.settings.localBookmarks, false);
        assert.equal(last.internal.localBookmarksMap.size, 1);
        const key = item.channelId + ':' + item.id;
        assert.equal(last.internal.localBookmarkSetNote(key, 'Important'), true);
        await last.flush();
        const withNote = createHarness(); withNote.internal.initFiles(fm); await withNote.flush();
        assert.equal(withNote.internal.localBookmarksMap.get(key).note, 'Important', 'bookmark note survives restart');
        ok('bookmark switch, notes and legacy bookmarks survive independently across restarts');
    }

    // Restart must wait for both settings restoration and all queued writes.
    {
        const h = createHarness();
        const events = [], pendingWrites = [];
        let releaseRead, disk = JSON.stringify({nitroThemes: false, picker: true, debugLogDefaultOn: true});
        const fm = {
            getConstants: () => ({DocumentsDirPath: '/docs'}),
            fileExists: p => Promise.resolve(String(p).endsWith('/fifix-settings.json')),
            readFile: () => new Promise(resolve => { releaseRead = () => resolve(disk); }),
            writeFile: (dir, name, text) => name !== 'fifix-settings.json' ? Promise.resolve() : new Promise(resolve => {
                events.push('write'); pendingWrites.push(() => { disk = text; resolve(); });
            }),
            clearFolder: name => { if (String(name).endsWith('restart')) events.push('restart'); return Promise.resolve(''); },
        };
        h.internal.initFiles(fm);
        await h.flush();
        h.internal.setSetting('nitroThemes', true);
        h.internal.reopenDiscord();
        await h.flush();
        assert.deepEqual(events, [], 'no writes or restart while preferences are loading');
        releaseRead();
        await h.flush();
        assert.equal(pendingWrites.length, 1, 'restore queues first write');
        assert.equal(events.includes('restart'), false);
        h.internal.setSetting('picker', false);
        pendingWrites.shift()();
        await h.flush();
        assert.equal(pendingWrites.length, 1, 'newest settings queued after in-flight write');
        assert.equal(events.includes('restart'), false, 'restart waits for latest write');
        pendingWrites.shift()();
        await h.flush();
        assert.equal(events.filter(e => e === 'restart').length, 1, 'restart after writes finish');
        const saved = JSON.parse(disk);
        assert.equal(saved.nitroThemes, true, 'edit while loading is preserved');
        assert.equal(saved.picker, false, 'later edit is preserved');
        ok('restart waits for settings restore and serialized latest snapshot');
    }

    // A failed preferences read/write must not reopen and lose settings.
    {
        for (const failure of ['read', 'write']) {
            const h = createHarness(), events = [];
            const fm = {
                getConstants: () => ({DocumentsDirPath:'/docs'}),
                fileExists: p => Promise.resolve(String(p).endsWith('/fifix-settings.json')),
                readFile: () => failure === 'read' ? Promise.reject(new Error('read failed')) : Promise.resolve('{}'),
                writeFile: () => { events.push('write'); return Promise.reject(new Error('write failed')); },
                clearFolder: name => { if (String(name).endsWith('restart')) events.push('restart'); return Promise.resolve(''); },
            };
            h.internal.initFiles(fm); await h.flush();
            if (failure === 'read') { h.internal.setSetting('nitroThemes', true); await h.flush(); }
            h.internal.reopenDiscord(); await h.flush();
            assert.equal(events.includes('restart'), false, `${failure} failure prevents restart`);
            if (failure === 'read') assert.equal(events.includes('write'), false, 'failed read cannot overwrite preferences');
        }
        ok('failed settings reads or writes prevent restart and data loss');
    }

    // Backup includes local Nitro theme data and bookmarks, including raw settings migrations.
    {
        const uid = '10000000000000001', cid = '10000000000000002', mid = '10000000000000003';
        const h = createHarness();
        h.internal.settings.nitroThemes = true;
        h.internal.settings.localBookmarks = true;
        h.internal.nitroTheme.users[uid] = {preset: 42, theme: 1};
        h.internal.localBookmarksMap.set(cid + ':' + mid, {key:cid + ':' + mid, channelId:cid, id:mid, content:'private text'});
        assert.equal(h.internal.localBookmarkSetNote(cid + ':' + mid, '  important  '), true);
        assert.equal(h.internal.localBookmarkSetNote('missing', 'no'), false);
        assert.equal(h.internal.localBookmarksMap.get(cid + ':' + mid).note, 'important');
        const backup = h.internal.backupText(), raw = JSON.parse(backup);
        const settingsOnly = JSON.parse(h.internal.backupText(true));
        assert.equal(settingsOnly.localBookmarks, undefined, 'settings-only backup excludes saved message content');
        const selective = JSON.parse(h.internal.backupText(false, {localBookmarks:true}));
        assert.equal(selective.localBookmarks, undefined, 'selective backup excludes chosen collection');
        assert.ok(selective.nitroThemeData, 'selective backup retains unexcluded collections');
        assert.equal(settingsOnly.nitroThemeData, undefined, 'settings-only backup excludes theme collection');
        assert.ok(settingsOnly.settings && h.internal.backupParse(JSON.stringify(settingsOnly)).values, 'settings-only backup is restorable');
        assert.equal(raw.nitroThemeData.users[uid].preset, 42);
        assert.equal(raw.localBookmarks[0].content, 'private text');
        const dest = createHarness();
        dest.internal.backupApply(dest.internal.backupParse(backup), false);
        assert.equal(dest.internal.settings.nitroThemes, true);
        assert.equal(dest.internal.nitroTheme.users[uid].preset, 42);
        assert.equal(dest.internal.localBookmarksMap.get(cid + ':' + mid).content, 'private text');
        assert.equal(dest.internal.localBookmarksMap.get(cid + ':' + mid).note, 'important');
        assert.equal(dest.internal.localBookmarksSanitize([{channelId:cid,id:mid,note:'x'.repeat(600)}])[0].note.length, 500);
        assert.deepEqual(Array.from(dest.internal.bookmarkCleanTags(' #Work,work, Foo, , #Foo ')), ['Work','Foo']);
        assert.equal(dest.internal.localBookmarkSetTags(cid + ':' + mid, 'Work, Test'), true);
        const withTags = JSON.parse(dest.internal.backupText()).localBookmarks[0];
        assert.deepEqual(Array.from(withTags.tags), ['Work','Test'], 'tags persist in full backup');
        assert.equal(dest.internal.localBookmarksSanitize([withTags])[0].tags.length, 2);
        const legacy = dest.internal.backupParse(JSON.stringify({nitroThemes:{users:{[uid]:{preset:7,theme:1}, 'bad':{preset:8}}}, localBookmarks:[{channelId:cid,id:mid,content:'old'}], picker:false, debugLogDefaultOn:true}));
        assert.equal(legacy.nitroThemeData.users[uid].preset, 7);
        assert.equal(legacy.nitroThemeData.users.bad, undefined);
        assert.equal(legacy.localBookmarks[0].content, 'old');
        assert.equal(legacy.values.nitroThemes, undefined, 'lost switch is not guessed');
        ok('backups round-trip Nitro themes and bookmarks, sanitize legacy settings');
    }

    // A bad UI subscriber must not block notifications and poison the settings save queue.
    {
        const h = createHarness(); let called = 0;
        h.internal.listeners.add({key:null, fn:() => { throw new Error('render listener failed'); }});
        h.internal.listeners.add({key:null, fn:() => { called++; }});
        assert.doesNotThrow(() => h.internal.notify('nitroThemes'));
        assert.equal(called, 1, 'later subscribers are still notified');
        let writes = 0;
        h.internal.initFiles({getConstants:() => ({DocumentsDirPath:'/docs'}), fileExists:() => Promise.resolve(false),
            readFile:() => Promise.resolve(null), writeFile:() => { writes++; return Promise.resolve(); }});
        await h.flush();
        h.internal.setSetting('nitroThemes', true); await h.flush();
        h.internal.setSetting('nitroThemes', false); await h.flush();
        assert.ok(writes >= 2, 'saving continues after listener exceptions');
        ok('throwing settings subscribers do not block subsequent listeners or saves');
    }

    // A draft cleared while the on-disk read is pending must not be resurrected.
    {
        const h = createHarness(), handlers = new Map();
        let finishRead;
        const cid = '10000000000000001';
        h.internal.initFiles({getConstants:() => ({DocumentsDirPath:'/docs'}),
            fileExists:p => Promise.resolve(String(p).endsWith('/fifix-drafts.json')),
            readFile:p => String(p).endsWith('/fifix-drafts.json') ? new Promise(resolve => { finishRead = resolve; }) : Promise.resolve(null),
            writeFile:() => Promise.resolve()});
        await h.flush();
        h.internal.setSetting('persistentDrafts', true);
        h.internal.persistentDraftsInit({subscribe:(type,fn) => handlers.set(type,fn)});
        await h.flush();
        assert.equal(typeof finishRead, 'function');
        handlers.get('DRAFT_CLEAR')({channelId:cid});
        finishRead(JSON.stringify({[cid]:'stale secret'}));
        await h.flush();
        assert.equal(h.internal.persistDraftState.map[cid], undefined, 'late disk read must not restore a cleared draft');
        ok('late draft restore does not resurrect drafts cleared while loading');
    }

    {
        const h = createHarness();
        const cid = '10000000000000001', id = '10000000000000002';
        const text = JSON.stringify([{channelId:cid,id,content:'hello',note:'private'}]);
        assert.equal(h.internal.localBookmarksImportJson(text), 1);
        assert.equal(h.internal.localBookmarksImportJson(text), 0, 'does not duplicate or replace');
        assert.equal(h.internal.localBookmarksMap.get(cid+':'+id).note, 'private');
        assert.throws(() => h.internal.localBookmarksImportJson('{broken'));
        assert.throws(() => h.internal.localBookmarksImportJson(JSON.stringify([{id:'invalid'}])));
        assert.equal(h.internal.localBookmarksMap.size, 1, 'invalid import does not mutate');
        ok('bookmark JSON import validates and merges without overwriting');
    }

    {
        const h = createHarness(), handlers = new Map(), pending = [], writes = [];
        const cid = '10000000000000001';
        h.internal.initFiles({getConstants:() => ({DocumentsDirPath:'/docs'}), fileExists:() => Promise.resolve(false), readFile:() => Promise.resolve(null),
            writeFile:(dir,name,text) => name === 'fifix-drafts.json' ? new Promise(resolve => { writes.push(JSON.parse(text)); pending.push(resolve); }) : Promise.resolve()});
        await h.flush(); h.internal.setSetting('persistentDrafts', true);
        h.internal.persistentDraftsInit({subscribe:(type,fn) => handlers.set(type,fn)}); await h.flush();
        handlers.get('DRAFT_CHANGE')({channelId:cid,draft:'first'}); h.advance(600); await h.flush();
        assert.equal(writes.length, 1);
        handlers.get('DRAFT_CHANGE')({channelId:cid,draft:'second'}); h.advance(600); await h.flush();
        assert.equal(writes.length, 1, 'second write waits for first');
        pending.shift()(); await h.flush();
        assert.equal(writes.length, 2);
        assert.equal(writes[1][cid], 'second'); pending.shift()(); await h.flush();
        h.internal.setSetting('persistentDrafts', false);
        handlers.get('DRAFT_CLEAR')({channelId:cid});
        assert.equal(h.internal.persistDraftState.map[cid], 'second', 'disabled feature must not delete saved drafts');
        ok('draft writes are serialized and newest edit is last');
    }

    {
        const h = createHarness(), channel = '10000000000000001', guild = '10000000000000002';
        assert.equal(h.internal.translateScopeBlocked(channel, guild), false);
        assert.equal(h.internal.translateToggleScope(guild), true);
        assert.equal(h.internal.translateScopeBlocked(channel, guild), true);
        assert.equal(h.internal.translateScopeBlocked(channel, null), false);
        assert.equal(h.internal.translateToggleScope(guild), true);
        assert.equal(h.internal.translateScopeBlocked(channel, guild), false);
        assert.equal(h.internal.translateToggleScope('invalid'), false);
        ok('translation exclusions validate IDs and respect server and channel scope');
    }

    {
        const h = createHarness(), f = h.internal, c = '10000000000000001', g = '10000000000000002';
        h.ctx.__d((global, require, id, imports, module) => { module.exports = {default:{getChannel:channel => channel === c ? {id:c,guild_id:g} : null}}; }, 5155, []);
        h.__r(5155);
        assert.equal(f.translateScopeSet('guild', g, 'ja'), true);
        assert.equal(f.translateScopeTarget(c, g), 'ja');
        assert.equal(f.translateTarget(c), 'ja', 'the real target resolver looks up the channel server');
        f.setSetting('translate', true);
        const source = {id:'message',channel_id:c,content:'hello world',author:{id:'someone'}};
        const row = {id:'message',channelId:c,content:[{type:'text',content:'hello world'}]};
        f.translateRow(row, source, c, source.id);
        assert.ok(Array.from(f.translate.cache.values()).some(entry => entry.target === 'ja'), 'message path queues server target');
        assert.equal(f.translateScopeSet('channel', c, 'id'), true);
        assert.equal(f.translateScopeTarget(c, g), 'id');
        assert.equal(f.translateScopeTarget(c, null), 'id');
        assert.equal(f.translateTarget(c), 'id');
        assert.equal(f.translateScopeSet('channel', c, null), true);
        assert.equal(f.translateScopeTarget(c, g), 'ja');
        assert.equal(f.translateScopeSet('guild', g, null), true);
        assert.equal(f.translateScopeTarget(c, g), null);
        assert.equal(f.translateScopeSet('channel', c, 'not-a-language'), false);
        assert.equal(f.translateScopeSet('guild', 'bad', 'en'), false);
        assert.equal(f.acceptedSetting('translateScopeTargets', '{broken'), undefined);
        const cleaned = JSON.parse(f.translateScopeTargetsClean(JSON.stringify({['channel:'+c]:'fr', evil:'en', ['guild:'+g]:'invalid'})));
        assert.deepEqual(Object.keys(cleaned), ['channel:'+c]);
        assert.equal(cleaned['channel:'+c], 'fr');
        assert.equal(f.setSetting('translateScopeTargets', JSON.stringify(cleaned)), true);
        const backup = JSON.parse(f.backupText(true));
        assert.equal(JSON.parse(backup.settings.translateScopeTargets)['channel:'+c], 'fr');
        const state = f.translate; state.queue.length = 0; state.cache.clear();
        for (const [key,target] of [['a','fr'],['b','ja'],['c','ja']]) { state.cache.set(key, {state:'queued',text:'hello',target}); state.queue.push(key); }
        let batch = f.translateBatch(); assert.equal(batch.target,'fr'); assert.deepEqual(Array.from(batch.keys),['a']);
        batch = f.translateBatch(); assert.equal(batch.target,'ja'); assert.deepEqual(Array.from(batch.keys),['b','c']);
        state.cache.set('d',{state:'sending'}); state.cache.set('e',{state:'queued'}); state.queue.push('e');
        const generation = state.generation; f.translateScopeSet('channel',c,'de');
        assert.equal(state.generation,generation+1); assert.equal(state.queue.length,0); assert.equal(state.cache.has('d'),false); assert.equal(state.cache.has('e'),false);
        ok('translation scope preferences validate, persist, prioritize and isolate batches and in-flight work');
    }

    {
        const h = createHarness(), f = h.internal, url = 'https://cdn.discordapp.com/attachments/1/2/cat.gif?sig=abc', key = url.split('?')[0];
        const calls = [], handlers = {};
        const ce = (type, props, ...kids) => ({type, props:Object.assign({},props || {},kids.length ? {children:kids.length === 1 ? kids[0] : kids} : {})});
        const clone = (element, props, ...kids) => ce(element.type,Object.assign({},element.props,props || {}),...(kids.length ? kids : [element.props.children]));
        h.ctx.__d((g,r,i,a,m) => {m.exports={createElement:ce,cloneElement:clone,useState:v=>[typeof v==='function'?v():v,()=>{}],useEffect:()=>{},useMemo:fn=>fn()};},19,[]);
        h.ctx.__d((g,r,i,a,m) => {m.exports={View:'View',Text:'Text',Modal:'Modal',TextInput:'TextInput',Pressable:'Pressable'};},17,[]);
        h.ctx.__d((g,r,i,a,m) => {m.exports={GIFPickerResultTypes:{SEARCH:'search',FAVORITES:'favorites'}};},1072,[]);
        h.ctx.__d((g,r,i,a,m) => {m.exports={gifUrlKey:u=>u.split('?')[0],search:(...args)=>calls.push(args),addFavoriteGIF:()=>{}};},11339,[]);
        h.__r(19); h.__r(17); h.__r(1072); h.__r(11339);
        f.setSetting('favouriteAnything',true);
        assert.equal(f.featureFor('favouriteAnythingTags'),'favouriteAnything');
        assert.equal(f.favouriteTagsSet(url,'Cat, happy, CAT'),true);
        assert.deepEqual(Array.from(f.favouriteTags().get(key)),['Cat','happy']);
        const items=[{url:key,src:'x'}, {url:'https://example.com/other.gif',src:'y'}];
        const native=(list, query)=>list.filter(x=>x.url.includes(query));
        h.ctx.__d((g,r,i,a,m)=>{m.exports={filterFavoriteGIFsByQuery:native};},11344,[]);
        h.ctx.__d((g,r,i,a,m)=>{m.exports={useFavoriteGIFsMobile:()=>({favorites:items,favoritesCategory:{src:'x'}})};},11342,[]);
        const favorites = h.__r(11342).useFavoriteGIFsMobile().favorites;
        assert.deepEqual(Array.from(h.__r(11344).filterFavoriteGIFsByQuery(favorites,'HAPP')),[items[0]],'native picker hook searches saved tag');
        assert.deepEqual(Array.from(f.favouriteFilter(native,null,[items,'HAPP'])),[items[0]]);
        assert.deepEqual(Array.from(f.favouriteFilter(native,null,[items,'other'])),[items[1]]);
        assert.equal(JSON.parse(f.backupText(true)).settings.favouriteAnythingTags,f.settings.favouriteAnythingTags);
        assert.equal(f.acceptedSetting('favouriteAnythingTags','broken'),undefined);
        assert.equal(f.favouriteTagsSet('file:///private','cat'),false);
        const tree=ce('BottomSheet',{},ce('View',{},ce('Image',{})));
        h.ctx.__d((g,r,i,a,m)=>{m.exports={default:()=>tree};},11351,[]);
        const sheet=h.__r(11351).default({item:{url}});
        assert.equal(sheet.props.children.props.children[1].type,f.FavouriteGifTagsEditor,'editor is attached to native item sheet');
        let selected; const nativeSelect = item => { selected=item; };
        h.ctx.__d((g,r,i,a,m)=>{m.exports={default:props=>props.onPressGIF(props.item,0)};},11350,[]);
        h.__r(11350).default({item:favorites[0],onPressGIF:nativeSelect});
        assert.equal(selected,items[0],'tag search preserves the native selection item and callback');
        f.favouriteGifInit({subscribe:(type,cb)=>{handlers[type]=cb;}});
        handlers.GIF_PICKER_QUERY({type:'GIF_PICKER_QUERY',query:'cat'});
        assert.equal(f.favouriteGifSearch.status,'loading');
        handlers.GIF_PICKER_QUERY_FAILURE({type:'GIF_PICKER_QUERY_FAILURE',query:'old'});
        assert.equal(f.favouriteGifSearch.status,'loading','stale failure ignored');
        handlers.GIF_PICKER_QUERY_FAILURE({type:'GIF_PICKER_QUERY_FAILURE',query:'cat'});
        assert.equal(f.favouriteGifSearch.status,'error');
        const error=f.favouriteGifNoResults(()=>ce('Empty',{}),null,[{categoryType:'search'}]);
        assert.equal(error.type,'View'); error.props.children[1].props.onPress();
        assert.deepEqual(calls[0],['cat','search',true]);
        assert.equal(f.favouriteGifNoResults(()=>tree,null,[{categoryType:'favorites'}]),tree,'favorite empty is not a network error');
        handlers.GIF_PICKER_QUERY_SUCCESS({type:'GIF_PICKER_QUERY_SUCCESS',query:'cat'});
        assert.equal(f.favouriteGifSearch.status,'ready');
        assert.equal(f.favouriteTagsSet(url,''),true); assert.equal(f.favouriteTags().has(key),false);
        ok('GIF tags attach to native sheet, normalize favorite keys, search, backup and handle network failure retry');
    }

    {
        let disk = JSON.stringify({debugLogDefaultOn:true});
        const fm = {getConstants:()=>({DocumentsDirPath:'/docs'}), fileExists:p=>Promise.resolve(String(p).endsWith('/fifix-settings.json')),
            readFile:()=>Promise.resolve(disk), writeFile:(dir,file,text)=>{if(file==='fifix-settings.json')disk=text; return Promise.resolve();}};
        const first=createHarness(); first.internal.initFiles(fm); await first.flush(); const f=first.internal;
        assert.equal(f.hubBackgroundValue('default','#ffffff'),null);
        assert.equal(f.hubBackgroundValue('midnight','#ffffff'),'#172640');
        assert.equal(f.hubBackgroundColor('#ABCDEF'),'#abcdef');
        assert.equal(f.setSetting('hubBackgroundColor','#GG0000'),false);
        assert.equal(f.setSetting('hubBackgroundMode','unknown'),false);
        assert.equal(f.setSetting('hubBackgroundColor','#A1B2C3'),true);
        assert.equal(f.setSetting('hubBackgroundMode','custom'),true); await first.flush();
        assert.equal(JSON.parse(disk).hubBackgroundColor,'#a1b2c3');
        assert.equal(JSON.parse(disk).hubBackgroundMode,'custom');
        const next=createHarness(); next.internal.initFiles(fm); await next.flush();
        assert.equal(next.internal.hubBackgroundValue(next.internal.settings.hubBackgroundMode,next.internal.settings.hubBackgroundColor),'#a1b2c3','restores on startup');
        assert.equal(next.internal.backupIsDefault(),false);
        const backup=next.internal.backupParse(next.internal.backupText(true));
        assert.equal(backup.values.hubBackgroundMode,'custom');
        assert.equal(backup.values.hubBackgroundColor,'#a1b2c3');
        next.internal.setSetting('hubBackgroundMode','forest');
        next.internal.backupApply(backup,false); await next.flush();
        assert.equal(next.internal.settings.hubBackgroundMode,'custom','restores through backup');
        next.internal.setSetting('hubBackgroundMode','default'); next.internal.setSetting('hubBackgroundColor','#22334a'); await next.flush();
        const after=createHarness(); after.internal.initFiles(fm); await after.flush();
        assert.equal(after.internal.settings.hubBackgroundMode,'default'); assert.equal(after.internal.settings.hubBackgroundColor,'#22334a');
        ok('dashboard background validates, saves, restores, backs up and resets');
    }

    {
        const h = createHarness(), f = h.internal, box = {width:300,height:400,imageWidth:600,imageHeight:400};
        const fit = f.imageZoomFit(300,400,600,400);
        assert.equal(fit.width,300); assert.equal(fit.height,200);
        let z = f.imageZoomBound({scale:100,x:10000,y:-10000},box);
        assert.equal(z.scale,4); assert.equal(z.x,450); assert.equal(z.y,-200);
        z = f.imageZoomBound({scale:0,x:200,y:200},box);
        assert.equal(z.scale,1); assert.equal(z.x,0); assert.equal(z.y,0);
        z = f.imageZoomAt({scale:1,x:0,y:0}, 2, {x:60,y:0}, {x:60,y:0},box);
        assert.equal(z.scale,2); assert.equal(z.x,-60); assert.equal(z.y,0);
        z = f.imageZoomAt(z,1,{x:60,y:0},{x:60,y:0},box);
        assert.equal(z.scale,1); assert.equal(z.x,0); assert.equal(z.y,0);
        const image = {url:'https://cdn.discordapp.com/attachments/1/2/a.png',content_type:'image/png',width:600,height:400};
        assert.equal(f.imageZoomAttachment({attachments:[image]}).url,image.url);
        assert.equal(f.imageZoomAttachment({attachments:[{...image,filename:'SPOILER_secret.png'}]}),null);
        assert.equal(f.imageZoomAttachment({attachments:[{...image,url:'https://example.com/a.png'}]}),null);
        assert.equal(f.imageZoomAttachment({attachments:[{...image,content_type:'video/mp4',url:'https://cdn.discordapp.com/attachments/1/2/a.mp4'}]}),null);
        ok('image zoom clamps scale and pan, anchors focal zoom, and rejects spoilers and non-Discord images');
    }
    {
        const h = createHarness(); let handlers, latest, cleanup;
        const ce = (type, props, ...children) => ({type,props:Object.assign({},props || {},{children})});
        h.ctx.__d((g,r,id,ia,m) => {m.exports = {createElement:ce, useRef:value=>({current:value}),
            useState:value=>[value,v=>{latest=v;}], useMemo:fn=>fn(), useEffect:fn=>{cleanup=fn();},useCallback:fn=>fn};},19,[]);
        h.ctx.__d((g,r,id,ia,m) => {m.exports = {View:'View',Text:'Text',Modal:'Modal',Image:'Image',Pressable:'Pressable',
            Dimensions:{get:()=>({height:800})}, PanResponder:{create:h=>{handlers=h;return {panHandlers:{}};}}};},17,[]);
        h.__r(19); h.__r(17);
        const tree = h.internal.ImageZoomSheet({item:{url:'https://cdn.discordapp.com/attachments/1/2/a.png',width:600,height:400}});
        const viewport = tree.props.children[1]; viewport.props.onLayout({nativeEvent:{layout:{width:300,height:400}}});
        const touch=(x,y)=>({pageX:x,pageY:y});
        const event=(touches,changed=touches)=>({nativeEvent:{touches,changedTouches:changed}});
        handlers.onPanResponderGrant(event([touch(100,200),touch(200,200)]));
        handlers.onPanResponderMove(event([touch(50,200),touch(250,200)]));
        assert.equal(latest.scale,2,'pinch doubles scale');
        handlers.onPanResponderMove(event([touch(100,200)]));
        handlers.onPanResponderMove(event([touch(130,200)]));
        assert.equal(latest.x,30,'one-finger pan works after lifting pinch');
        handlers.onPanResponderRelease(event([], [touch(130,200)]));
        handlers.onPanResponderGrant(event([touch(150,200)]));
        handlers.onPanResponderRelease(event([], [touch(150,200)]));
        h.advance(100);
        handlers.onPanResponderGrant(event([touch(150,200)]));
        handlers.onPanResponderRelease(event([], [touch(150,200)]));
        assert.equal(latest.scale,1,'double tap resets enlarged image');
        handlers.onPanResponderGrant(event([touch(150,200)])); handlers.onPanResponderRelease(event([], [touch(150,200)]));
        h.advance(100);
        handlers.onPanResponderGrant(event([touch(150,200)])); handlers.onPanResponderRelease(event([], [touch(150,200)]));
        assert.equal(latest.scale,2,'double tap zooms in');
        cleanup(); const prior = latest;
        handlers.onPanResponderTerminate(); assert.strictEqual(latest,prior,'no state writes after unmount');
        ok('image zoom responder handles pinch, pan, double tap and unmount cleanup');
    }

    // #21: inspect cached roles without faking permissions or mutating Discord stores.
    {
        const h = createHarness(), gid = '10000000000000001', uid = '10000000000000002', rid = '10000000000000003';
        const roles = {[rid]:{id:rid,name:'Helper',position:4,permissions:'8'}};
        const members = [{userId:uid,roles:[rid]}], before = JSON.stringify({roles,members});
        h.ctx.__d((g,r,id,ia,m) => { m.exports = {default:{getUnsafeMutableRoles:x => x === gid ? roles : null}}; }, 5212, []);
        h.ctx.__d((g,r,id,ia,m) => { m.exports = {default:{getMembers:x => x === gid ? members : null}}; }, 5218, []);
        h.ctx.__d((g,r,id,ia,m) => { m.exports = {default:{getUser:x => x === uid ? {username:'A user'} : null}}; }, 1388, []);
        h.ctx.__d((g,r,id,ia,m) => { m.exports = {Permissions:{ADMINISTRATOR:8n, MANAGE_GUILD:32n}}; }, 1083, []);
        h.__r(5212); h.__r(5218); h.__r(1388); h.__r(1083);
        const snap = h.internal.serverSettingsSnapshot(gid);
        assert.equal(snap.roles.length, 1);
        assert.equal(snap.roles[0].name, 'Helper');
        assert.equal(snap.roles[0].members[0].name, 'A user');
        assert.ok(snap.roles[0].flags.includes('Administrator'));
        assert.equal(JSON.stringify({roles,members}), before, 'never mutate cached Discord records');
        assert.equal(h.internal.serverSettingsSnapshot('other').roles.length, 0);
        h.internal.setSetting('serverInfo', true);
        const rows = h.internal.serverInfoMenu(() => [], null, [gid]);
        assert.equal(rows.length, 2);
        h.internal.setSetting('serverInfo', false);
        assert.equal(h.internal.serverInfoMenu(() => [], null, [gid]).length, 0);
        ok('#21: cached server role viewer is read-only and respects the feature switch');
    }

    {
        const h = createHarness(), uid = '10000000000000001', cid = '20000000000000001';
        h.ctx.__d((g,r,id,ia,m) => { m.exports = {default:{getCurrentUser:() => ({id:uid})}}; }, 1388, []); h.__r(1388);
        h.internal.setSetting('persistentDrafts', true);
        const event = n => ({message:{id:String(30000000000000000n + BigInt(n)), channel_id:cid, author:{id:uid}, content:'sent '+n}});
        h.internal.sentHistoryRecord({...event(1), optimistic:true});
        h.internal.sentHistoryRecord({message:{...event(1).message, author:{id:'40000000000000001'}}});
        assert.equal(h.internal.sentHistory.size, 0);
        for (let n = 1; n <= 12; n++) h.internal.sentHistoryRecord(event(n));
        h.internal.sentHistoryRecord(event(12));
        const key = uid+':'+cid;
        assert.equal(h.internal.sentHistory.get(key).length, 10);
        assert.equal(h.internal.sentHistory.get(key)[0].text, 'sent 3');
        const saved = JSON.parse(JSON.stringify(h.internal.sentHistoryData()));
        h.internal.sentHistory.clear(); h.internal.sentHistoryLoad(saved);
        assert.equal(h.internal.sentHistory.get(key).length, 10);
        assert.equal(JSON.parse(h.internal.backupText()).sentHistory, undefined);
        h.internal.setSetting('persistentDrafts', false); h.internal.sentHistoryRecord(event(13));
        assert.equal(h.internal.sentHistory.get(key).length, 10);
        ok('sent history records only confirmed own messages, bounds, reloads and stays out of backup');
    }
    {
        const h = createHarness(), gid='10000000000000001';
        h.internal.serverEditSet(gid,{name:'local',icon:'',wallpaper:'https://example.com/bg.png',accent:'#224466'});
        const disk = h.internal.serverEditData(false), backup = h.internal.serverEditData(true);
        assert.equal(disk[gid].w,'https://example.com/bg.png');
        assert.equal(h.internal.serverEditClean(backup,true).get(gid).accent,'#224466');
        assert.equal(h.internal.serverEditClean({[gid]:{w:'file:///secret',a:'red'}},true).size,0);
        ok('server appearance round-trips safely and rejects invalid URLs and colors');
    }

    {
        const h = createHarness(), gid='10000000000000001';
        h.internal.setSetting('serverEdit',true);
        h.internal.serverEditSet(gid,{hidden:true});
        let calls=0;
        const original=() => ({listDataProps:{itemSize:()=>56,renderItem:(_section,i) => { calls++; return {props:{guildId:i ? '20000000000000001' : gid}}; }}});
        const data=h.internal.serverHiddenBarProps(original,null,[]).listDataProps;
        assert.equal(data.itemSize(7,0),0); assert.equal(data.renderItem(7,0),null);
        assert.equal(data.itemSize(7,1),56); assert.ok(data.renderItem(7,1));
        h.internal.serverEditSet(gid,{hidden:false}); calls=0; assert.equal(data.itemSize(7,0),56); assert.equal(calls,0);
        assert.equal(h.internal.serverEditClean({[gid]:{h:true}},true).get(gid).hidden,true);
        h.internal.setSetting('serverEdit',false);
        assert.equal(h.internal.serverHiddenBarProps(original,null,[]).listDataProps.itemSize(7,0),56);
        ok('hidden servers remove only matching server-bar rows and can be restored');
    }
    {
        const h=createHarness();
        const parts=h.internal.draftPreviewParts('**bold** ||secret|| [site](https://example.com) <@10000000000000001>');
        assert.ok(parts.some(x => x.kind==='bold' && x.text==='bold'));
        assert.ok(parts.some(x => x.kind==='spoiler' && !x.text.includes('secret')));
        assert.ok(parts.some(x => x.kind==='link' && x.text==='site ↗'));
        assert.ok(parts.some(x => x.kind==='mention'));
        ok('approximate preview styles safe tokens without exposing spoiler text');
    }

    {
        const h=createHarness(), calls=[], gid='10000000000000001', rid='20000000000000001';
        h.ctx.__d((g,r,id,ia,m) => { m.exports={requestMembersForRole:(...args) => {calls.push(args); return Promise.resolve(3);}}; },7893,[]);
        assert.equal(await h.internal.serverSettingsRequestMembers(gid,rid),3);
        assert.deepEqual(calls,[[gid,rid,false]],'uses Discord action without faking permissions');
        await assert.rejects(h.internal.serverSettingsRequestMembers('invalid',rid));
        assert.equal(calls.length,1);
        const fail=createHarness();
        fail.ctx.__d((g,r,id,ia,m) => { m.exports={requestMembersForRole:() => Promise.reject(new Error('403'))}; },7893,[]);
        await assert.rejects(fail.internal.serverSettingsRequestMembers(gid,rid));
        ok('#21 requests role members only when asked and propagates denied requests');
    }

    {
        const h=createHarness(), gid='10000000000000001', rid='20000000000000001', bad='20000000000000002';
        const roles={[gid]:{id:gid,name:'@everyone',permissions:'0'},[rid]:{id:rid,name:'Team',permissions:'8'},[bad]:{id:bad,name:'Broken',permissions:'invalid'}};
        const members=Array.from({length:5201},(_,i) => ({userId:String(30000000000000000n+BigInt(i)),roles:[rid,rid]}));
        h.ctx.__d((g,r,id,ia,m) => {m.exports={default:{getUnsafeMutableRoles:() => roles}};},5212,[]);
        h.ctx.__d((g,r,id,ia,m) => {m.exports={default:{getMembers:() => members}};},5218,[]);
        h.ctx.__d((g,r,id,ia,m) => {m.exports={default:{getUser:() => null}};},1388,[]);
        h.ctx.__d((g,r,id,ia,m) => {m.exports={Permissions:{ADMINISTRATOR:8n}};},1083,[]);
        const snapshot=h.internal.serverSettingsSnapshot(gid);
        assert.equal(snapshot.roles.find(r => r.id===gid).members.length,5201);
        assert.equal(snapshot.roles.find(r => r.id===rid).members.length,5201,'no 200 or 5000 member cap; duplicate roles counted once');
        assert.equal(snapshot.roles.find(r => r.id===bad).flags,null,'invalid masks are unavailable, never shown as zero permissions');
        ok('#21 indexes all cached members efficiently and does not misreport invalid permissions');
    }

    {
        const h=createHarness();
        const rows=h.internal.serverSettingsOverview({id:'10000000000000001', name:'Real', verificationLevel:0, afkTimeout:300, systemChannelFlags:0});
        assert.equal(rows.find(r=>r.key==='verification').value,'0');
        assert.equal(rows.find(r=>r.key==='afkTimeout').value,'300');
        assert.equal(rows.find(r=>r.key==='systemFlags').value,'0');
        assert.equal(rows.some(r=>r.key==='mfa'),false,'missing values are not invented');
        assert.equal(h.internal.serverSettingsOverview(null).length,0);
        ok('#21 native overview values are read-only and missing settings are not invented');
    }

    {
        const h=createHarness(), gid='10000000000000001', other='10000000000000002', uid='10000000000000003';
        const perm={can:()=>false,canAccessGuildSettings:()=>false,canAccessMemberSafetyPage:()=>false,canBasicChannel:()=>false,canImpersonateRole:()=>false,canManageUser:()=>false,canWithPartialContext:()=>false,isRoleHigher:()=>false,getGuildPermissions:()=>0n,getChannelPermissions:()=>0n,computePermissions:()=>0n,computeBasicPermissions:()=>0n,getGuildPermissionProps:g => ({guild:g,isOwner:false,canManageRoles:false})};
        let guild={id:gid,ownerId:other};
        const guilds={getGuild:id=>id===gid?guild:{id,ownerId:other}},
            methods={post:()=>Promise.resolve('post'),put:()=>Promise.resolve('put'),patch:()=>Promise.resolve('patch'),del:()=>Promise.resolve('del')},
            http={HTTP:Object.assign({},methods),...methods}, actions={open:()=>Promise.resolve(),close:()=>42};
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:{getCurrentUser:()=>({id:uid})}};},1388,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:perm};},5238,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:guilds};},5177,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports=http;},1285,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:actions};},8404,[]);
        h.__r(1388); h.internal.setSetting('serverInfo',true);
        const p=h.__r(5238).default, gs=h.__r(5177).default, ht=h.__r(1285), ac=h.__r(8404).default;
        const oldCan=p.can, oldPost=ht.HTTP.post, oldOpen=ac.open, oldClose=ac.close;
        const opened=h.internal.serverNativePrepare(gid);
        assert.equal(opened,ac); assert.equal(h.internal.serverNativeExperiment.active,true);
        assert.equal(p.can(0,{}),true); assert.equal(p.getGuildPermissions({id:gid}),~0n);
        assert.equal(p.getGuildPermissionProps({id:gid}).canManageRoles,true);
        assert.equal(gs.getGuild(gid).ownerId,uid); assert.equal(guild.ownerId,other,'does not mutate real guild record');
        assert.strictEqual(gs.getGuild(gid),gs.getGuild(gid),'unchanged guild must preserve identity to avoid repeated React updates');
        const firstCopy=gs.getGuild(gid); guild={id:gid,ownerId:other,name:'updated'};
        assert.notStrictEqual(gs.getGuild(gid),firstCopy,'new store record must invalidate cached copy');
        assert.equal(gs.getGuild(gid).name,'updated');
        assert.equal(gs.getGuild(other).ownerId,other);
        for (const fn of ['post','put','patch','del']) { await assert.rejects(ht.HTTP[fn]()); await assert.rejects(ht[fn]()); }
        assert.equal(ac.close(),42);
        assert.equal(h.internal.serverNativeExperiment.active,false); assert.equal(p.can,oldCan); assert.equal(ht.HTTP.post,oldPost);
        assert.equal(ac.close,oldClose); assert.equal(ac.open,oldOpen); assert.equal(await ht.HTTP.post(),'post');
        assert.equal(h.internal.serverNativeOpen(gid),true);
        assert.equal(h.internal.serverNativeExperiment.active,true);
        h.advance(10000);
        assert.equal(h.internal.serverNativeExperiment.active,false,'watchdog restores checks if the native modal never mounts');
        assert.equal(p.can,oldCan); assert.equal(ht.HTTP.post,oldPost);
        ok('#21 experimental native mode blocks tested writes, simulates permissions and restores on close or failed open');
    }
    {
        const h=createHarness(), gid='10000000000000001', uid='10000000000000003';
        const http={HTTP:{post:()=>1,put:()=>1,patch:()=>1,del:()=>1},post:()=>1,put:()=>1,patch:()=>1,del:()=>1};
        const oldPost=http.HTTP.post;
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:{getCurrentUser:()=>({id:uid})}};},1388,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:{can:()=>false}};},5238,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:{getGuild:()=>({id:gid})}};},5177,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports=http;},1285,[]);
        h.ctx.__d((g,r,id,ia,m)=>{m.exports={default:{open:()=>{},close:()=>{}}};},8404,[]);
        h.__r(1388); h.internal.setSetting('serverInfo',true); h.__r(1285);
        const before=http.HTTP.post;
        assert.throws(()=>h.internal.serverNativePrepare(gid),/Missing hook/);
        assert.equal(http.HTTP.post,before,'partial safety hooks must be rolled back');
        assert.equal(h.internal.serverNativeExperiment.active,false); assert.equal(h.internal.serverNativeExperiment.undo.length,0);
        ok('#21 experimental mode refuses to start and rolls back if any required hook is missing');
    }

    {
        const h=createHarness(), registry={ACCOUNT:{IconComponent:null}}, configs=[];
        h.ctx.__d((g,r,id,ia,m) => {m.exports={SETTING_RENDERER_CONFIG:registry};},17062,[]);
        const original=function(cfg){configs.push(cfg); return cfg;};
        h.ctx.__d((g,r,id,ia,m) => {m.exports={createList:original};},12408,[]);
        const createList=h.__r(12408).createList;
        const unrelated={sections:[{settings:['APPEARANCE']}]};
        assert.equal(createList(unrelated),unrelated,'other lists must not load registry');
        assert.equal(h.internal.status.menu,false);
        const stock={sections:[{label:'Account Settings',settings:['ACCOUNT']},{label:'Payment Settings',settings:['SHOP']}]};
        const result=createList(stock);
        assert.equal(h.internal.status.menu,true,'settings list must load Fifix registry even if Discord asks for the list first');
        assert.ok(result.sections.some(section => section.settings.includes('FIFIX_PLUGINS')),'Features entry appears');
        assert.equal(stock.sections.length,2,'never mutate Discord input');
        assert.ok(h.__r(17062).SETTING_RENDERER_CONFIG.FIFIX_PLUGINS);
        assert.equal(createList(result).sections.filter(section => section.settings.includes('FIFIX_PLUGINS')).length,1,'do not duplicate section');
        ok('settings list recovers when registry loads after the initial list');
    }

    // #22: a 4004 close while backgrounded must not sign the account out until the token is verified refused.
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        for (const k of Object.keys(ctx.__fifixPatches.settings)) {
            if (typeof ctx.__fifixPatches.settings[k] === 'boolean') ctx.__fifixPatches.settings[k] = true;
        }
        // The auth store module (502) with a recording handleConnectionClosed.
        const calls = { deauth: 0, verify: 0 };
        const store = {
            getId: () => '1',
            handleConnectionClosed(close) { calls.deauth++; return 'ran:' + JSON.stringify(close); }
        };
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: store }; }, 502, []);
        // TokenManager (1098) and HTTP (1285) for the re-check; accountSwitchCheck is shared with the switcher.
        ctx.__d((g, r, id, ia, m) => { m.exports = { getToken: uid => 'token-1', setToken: () => {} }; }, 1098, []);
        let answer = { ok: true, status: 200, body: { id: '1' } };
        ctx.__d((g, r, id, ia, m) => { m.exports = { HTTP: { get(req) {
            calls.verify++;
            // Honor accountSwitchCheck's interceptResponse contract the way Discord's real client does.
            if (!answer.ok && typeof req.interceptResponse === 'function') {
                const error = new Error('HTTP ' + answer.status); error.status = answer.status;
                return Promise.reject(req.interceptResponse(answer, null, e => e) ? error : error);
            }
            return Promise.resolve(answer);
        } } }; }, 1285, []);
        // currentUser comes from UserStore (1388); the keeper compares the token's owner to it.
        ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getCurrentUser: () => ({ id: '1', username: 'u' }), getUser: () => ({ id: '1', username: 'u' }) } }; }, 1388, []);
        // No RN in the harness: the keeper is already "active" by default, which is the foreground case.
        // Activate the stores first, the way Discord's own imports would: UserStore sets userStore (case 1388),
        // TokenManager and HTTP are lazily read by the keeper's re-check through accountTokens/accountSwitchCheck.
        __r(1388); __r(1098); __r(1285);
        const exported = __r(502);
        assert.equal(exported.default.handleConnectionClosed.__fifixSessionKeeper, true, 'hook wraps handleConnectionClosed');
        // A non-4004 close runs straight through.
        const direct = store.handleConnectionClosed.__fifixOrig.call(store, [0, 1000]);
        assert.equal(direct, 'ran:[0,1000]', 'non-4004 close path is untouched');
        // A 4004 close in the foreground is held, verified, and dropped when the token still answers.
        const p1 = exported.default.handleConnectionClosed.call(store, [0, 4004]);
        assert.ok(p1 && typeof p1.then === 'function', 'held close answers a promise, like Flux dispatch');
        await h.flush();
        assert.equal(calls.deauth, 1, 'the non-4004 call above is the only direct run');
        assert.equal(calls.verify, 1, 'one re-check for the held close');
        assert.ok(internal.sessionKeeper.suspended.length === 0, 'nothing is left held after draining');
        // A 4004 close while backgrounded stays held until the foreground listener fires.
        internal.sessionKeeper.lastState = 'background';
        exported.default.handleConnectionClosed.call(store, [0, 4004]);
        assert.equal(internal.sessionKeeper.suspended.length, 1, 'close is held while backgrounded');
        assert.equal(calls.deauth, 1, 'no logout ran while hidden');
        internal.sessionKeeperState('active');
        await h.flush();
        assert.equal(calls.verify, 2, 'the held close is verified on return');
        assert.equal(calls.deauth, 1, 'a token Discord still answers never logs out');
        // A really refused token (401) finishes the logout.
        internal.sessionKeeper.lastState = 'background';
        answer = { ok: false, status: 401, body: { } };
        // accountSwitchCheck maps 401 to "invalid" through interceptResponse; emulate that answer directly.
        exported.default.handleConnectionClosed.call(store, [0, 4004]);
        internal.sessionKeeperState('active');
        await h.flush();
        assert.equal(calls.deauth, 2, 'a refused token completes its logout');
        ok('#22: 4004 close is held while hidden, verified once, dropped when the token answers, finished when refused');
    }

    // Copy emoji name and the AI text helper: option keys follow the main switch, the request is built only when
    // it can work, and an OpenAI-compatible answer is read in both content shapes.
    {
        const h = createHarness();
        const { internal } = h;
        assert.equal(internal.settings.copyEmojiName, false, 'Copy emoji name is off by default');
        assert.equal(internal.settings.aiTextHelper, false, 'AI text helper is off by default');
        assert.equal(internal.featureFor('copyEmojiName'), 'copyEmojiName');
        assert.equal(internal.featureFor('aiTextHelperKey'), 'aiTextHelper', 'option keys follow the main switch');
        assert.equal(internal.featureFor('aiTextHelperInstruction'), 'aiTextHelper');
        const request = internal.aiTextRequest({aiTextHelperEndpoint:'https://api.example.com/v1/chat/completions', aiTextHelperModel:'m', aiTextHelperKey:'k', aiTextHelperInstruction:'Be short.'}, '  hi  ');
        assert.equal(request.method, 'POST');
        assert.equal(request.headers.Authorization, 'Bearer k');
        const body = JSON.parse(request.body);
        assert.equal(body.model, 'm');
        assert.deepEqual(body.messages.map(m => m.role), ['system', 'user'], 'instruction goes first');
        assert.equal(body.messages[1].content, 'hi', 'text is trimmed');
        const noKey = internal.aiTextRequest({aiTextHelperEndpoint:'http://localhost:11434/v1/chat/completions', aiTextHelperModel:'llama'}, 'x');
        assert.ok(noKey && !noKey.headers.Authorization, 'a local endpoint needs no key header');
        assert.equal(internal.aiTextRequest({aiTextHelperModel:'m'}, 'x'), null, 'no endpoint, no request');
        assert.equal(internal.aiTextRequest({aiTextHelperEndpoint:'u'}, 'x'), null, 'no model, no request');
        assert.equal(internal.aiTextRequest({aiTextHelperEndpoint:'u', aiTextHelperModel:'m'}, '   '), null, 'empty text, no request');
        assert.equal(internal.aiTextAnswer({choices:[{message:{content:' done '}}]}), 'done');
        assert.equal(internal.aiTextAnswer({choices:[{message:{content:[{type:'text', text:'a'},{type:'text', text:'b'}]}}]}), 'ab', 'content parts are joined');
        assert.equal(internal.aiTextAnswer({}), '', 'a junk answer is empty, not a crash');
        const said = content => internal.aiTextAnswer({ choices: [{ message: { content } }] });
        assert.equal(said('<think>\nThe user wants <b>less</b>.\n</think>\n\nHello world'), 'Hello world', 'a model\'s thinking is not part of its answer');
        assert.equal(said('Okay, fix it.\n</think>\nHello world'), 'Hello world', 'also when the opening tag is missing');
        assert.equal(said('<think>cut off'), '', 'thinking that never ends is no answer');
        assert.equal(said('a < b, and 1 > 0'), 'a < b, and 1 > 0', 'ordinary text with < and > is left alone');
        assert.equal(said('Use the <think> tag'), 'Use the <think> tag', 'and so is a tag in the middle');
        ok('Copy emoji name and AI text helper: default-off switches, option mapping, request shape and answer parsing');
    }

    // The AI text helper page itself, not only its request builder: the fields draw, Rewrite sends to the endpoint on the
    // page, the fake answer is drawn and copied, and a failed try says why and drops the old answer.
    {
        const h = createHarness();
        const { ctx, internal } = h;
        let slots = new Map(), seq = 0, dirty = false;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(19, {
            Fragment: 'Fragment', createElement: ce,
            useState(init) {
                const i = seq++;
                if (!slots.has(i)) slots.set(i, typeof init === 'function' ? init() : init);
                return [slots.get(i), v => { const next = typeof v === 'function' ? v(slots.get(i)) : v; if (next !== slots.get(i)) { slots.set(i, next); dirty = true; } }];
            },
            useEffect() {}, useLayoutEffect() {}, useMemo: f => f(), useCallback: f => f, useRef: v => ({ current: v }),
            cloneElement: (e, p) => Object.assign({}, e, { props: Object.assign({}, e.props, p) }),
        });
        const clipboard = [];
        defMod(17, { View: 'View', Text: 'Text', TextInput: 'TextInput', ScrollView: 'ScrollView', Switch: 'Switch', Modal: 'Modal',
            StyleSheet: { create: x => x, flatten: x => x, hairlineWidth: 1 }, Platform: { OS: 'android', Version: 35 },
            Dimensions: { get: () => ({ width: 412, height: 915 }) }, Vibration: { vibrate() {} },
            Clipboard: { setString: v => clipboard.push(v) } });
        defMod(7619, { TextInput: 'TextInput' });
        defMod(5926, { Button: 'Button' });
        defMod(7746, { TableRowGroup: 'TableRowGroup', TableRowGroupTitle: 'TableRowGroupTitle' });
        defMod(7946, { Clipboard: { setString: v => clipboard.push(v) } });
        // Loading React Native and React the way Discord does hands them to the page.
        ctx.__r(19); ctx.__r(17);
        const render = () => {
            for (let i = 0; i < 25; i++) {
                seq = 0; dirty = false;
                const tree = internal.AiTextHelperSettings();
                if (!dirty) return tree;
            }
            throw new Error('the AI text helper page never settled');
        };
        const nodes = tree => {
            const out = [], walk = n => {
                if (!n || typeof n !== 'object') return;
                if (Array.isArray(n)) { n.forEach(walk); return; }
                out.push(n);
                const p = n.props || {};
                if (p.child) walk(p.child);
                if (p.children) walk(p.children);
            };
            walk(tree);
            return out;
        };
        const box = tree => nodes(tree).find(n => n.type === 'TextInput' && n.props.label === 'Paste the text to rewrite');
        const rewrite = () => nodes(render()).find(n => n.type === 'Button' && n.props.text === 'Rewrite');
        internal.setSetting('aiTextHelper', true);
        assert.equal(internal.setSetting('aiTextHelperEndpoint', 'https://fake.test/v1/chat/completions'), true, 'the endpoint is kept as a string');
        internal.setSetting('aiTextHelperModel', 'fake-model');
        internal.setSetting('aiTextHelperKey', 'fake-key');
        const calls = [];
        ctx.fetch = (url, init) => { calls.push({ url, init }); return Promise.resolve({ json: () => Promise.resolve({ choices: [{ message: { content: ' Hello there ' } }] }) }); };
        let tree = render();
        let json = JSON.stringify(tree);
        assert.ok(json.includes('Endpoint URL') && json.includes('Model') && json.includes('API key') && json.includes('Instruction'), 'the page draws every endpoint field');
        assert.equal(calls.length, 0, 'nothing is sent until Rewrite is pressed');
        // The spelling preset fills Instruction, and that filled text is what the request sends.
        const presetButton = () => nodes(render()).find(n => n.type === 'Button' && n.props.text === 'Fix typos');
        const instructionField = () => nodes(render()).find(n => n.type === 'TextInput' && n.props.label === 'Instruction');
        assert.ok(presetButton(), 'the page offers the Fix typos preset');
        assert.ok(!String(instructionField().props.value || '').startsWith('Fix only spelling'), 'the preset is not applied before it is pressed');
        presetButton().props.onPress();
        tree = render();
        const presetText = String(instructionField().props.value || '');
        assert.ok(presetText.startsWith('Fix only spelling'), 'the preset fills the Instruction field');
        assert.equal(internal.settings.aiTextHelperInstruction, presetText, 'the preset is saved as the instruction');
        json = JSON.stringify(tree);
        assert.ok(box(tree), 'the page has a box for the text');
        box(tree).props.onChange('helo wrld');
        tree = render();
        assert.equal(box(tree).props.value, 'helo wrld', 'typed text stays in the box');
        assert.ok(rewrite(), 'the Rewrite button is on the page');
        rewrite().props.onPress();
        await h.flush(10);
        tree = render();
        json = JSON.stringify(tree);
        assert.equal(calls.length, 1, 'one press sends one request');
        assert.equal(calls[0].url, 'https://fake.test/v1/chat/completions', 'the request goes to the endpoint on the page');
        assert.equal(JSON.parse(calls[0].init.body).model, 'fake-model', 'the request carries the model from the page');
        assert.equal(calls[0].init.headers.Authorization, 'Bearer fake-key', 'the request carries the key from the page');
        assert.equal(JSON.parse(calls[0].init.body).messages[0].content, presetText, 'the preset instruction is the one sent');
        assert.ok(json.includes('Hello there'), 'the answer is drawn on the page');
        assert.ok(json.includes('Result'), 'the answer sits under its own title');
        assert.ok(!json.includes('The endpoint did not answer'), 'no problem card on a good answer');
        const copy = nodes(tree).find(n => n.type === 'Button' && n.props.text === 'Copy result');
        assert.ok(copy, 'the page offers Copy result');
        copy.props.onPress();
        assert.deepEqual(clipboard, ['Hello there'], 'Copy result puts the answer on the clipboard');
        ctx.fetch = () => Promise.resolve({ json: () => Promise.resolve({}) });
        rewrite().props.onPress();
        await h.flush(10);
        json = JSON.stringify(render());
        assert.ok(json.includes('The endpoint did not answer. Check the URL, model and key.'), 'a junk answer shows the problem card');
        assert.ok(!json.includes('Hello there'), 'the old answer is gone after a failed try');
        internal.setSetting('aiTextHelperEndpoint', '');
        const before = calls.length;
        rewrite().props.onPress();
        await h.flush(6);
        assert.ok(JSON.stringify(render()).includes('Add an endpoint and a model first.'), 'a missing endpoint is named');
        assert.equal(calls.length, before, 'a missing endpoint sends nothing');
        // With an endpoint set, an empty box names the text instead of the endpoint it already has.
        internal.setSetting('aiTextHelperEndpoint', 'https://fake.test/v1/chat/completions');
        box(render()).props.onChange('');
        const empty = calls.length;
        rewrite().props.onPress();
        await h.flush(6);
        json = JSON.stringify(render());
        assert.ok(json.includes('Add the text to rewrite first.'), 'an empty box says the text is missing');
        assert.ok(!json.includes('Add an endpoint and a model first.'), 'and the set endpoint is no longer blamed');
        assert.equal(calls.length, empty, 'empty text sends nothing');
        // A message held in chat hands its text to the page through the row's own press.
        defMod(12633, { default: () => ce('View', null, ce('TableRow', {key:'a', label:'A', onPress:() => {}}), ce('TableRow', {key:'b', label:'B', onPress:() => {}})) });
        const msgSheet = ctx.__r(12633).default;
        const rowOf = tree => nodes(tree).find(n => n && n.props && n.props.key === 'fifix-ai-text');
        const withText = msgSheet({ message: { content: '  rewrite me  ' } });
        assert.ok(JSON.stringify(withText).includes('Rewrite with AI'), 'a text message offers Rewrite with AI in its hold menu');
        assert.ok(!rowOf(msgSheet({ message: { content: '   ' } })), 'a message with no text has no row');
        rowOf(withText).props.onPress();
        h.advance(60);
        await h.flush(6);
        assert.equal(box(render()).props.value, 'rewrite me', 'the row fills the page with the message text');
        box(render()).props.onChange('typed by hand');
        assert.equal(box(render()).props.value, 'typed by hand', 'text typed after the row is kept');
        // One row in the hold menu; the presets sit on the page, and each fills its own instruction.
        const menuRows = nodes(msgSheet({ message: { content: '  rewrite me  ' } })).filter(n => n.props && typeof n.props.key === 'string' && n.props.key.indexOf('fifix-ai-') === 0);
        assert.deepEqual(menuRows.map(n => n.props.key), ['fifix-ai-text'], 'the hold menu keeps one AI row');
        const presetBtn = label => nodes(render()).find(n => n.type === 'Button' && n.props.text === label);
        assert.ok(presetBtn('Fix typos') && presetBtn('Shorten') && presetBtn('Translate'), 'the page offers all three presets');
        presetBtn('Shorten').props.onPress();
        assert.ok(String(internal.settings.aiTextHelperInstruction).startsWith('Rewrite the text shorter'), 'Shorten fills its own instruction');
        presetBtn('Translate').props.onPress();
        assert.ok(String(internal.settings.aiTextHelperInstruction).startsWith('Translate the text into English'), 'Translate fills its own instruction');
        // Test endpoint: one small request proves the endpoint, then the page says so.
        const testButton = () => nodes(render()).find(n => n.type === 'Button' && n.props.text === 'Test endpoint');
        assert.ok(testButton(), 'the page offers Test endpoint');
        assert.equal(internal.aiTextRequest({ aiTextHelperModel: 'm' }, 'Reply with OK.'), null, 'a test needs an endpoint too');
        ctx.fetch = (url, init) => { calls.push({ url, init }); return Promise.resolve({ json: () => Promise.resolve({ choices: [{ message: { content: 'OK' } }] }) }); };
        const beforeTest = calls.length;
        testButton().props.onPress();
        await h.flush(10);
        assert.equal(calls.length, beforeTest + 1, 'Test endpoint sends one request');
        assert.equal(JSON.parse(calls[calls.length - 1].init.body).messages[0].content, 'Reply with OK.', 'the test sends a tiny prompt');
        assert.ok(JSON.stringify(render()).includes('The endpoint works.'), 'a good test says the endpoint works');
        ok('AI text helper page: fields draw, Rewrite sends to the set endpoint, the answer and Copy result work, and failures say why');
    }

    // #23 sharp emoji corners, on the shapes Discord 355.10 really builds. Emoji.tsx (7894) has no radius of its own: the
    // emoji sheet's grid (11312) hands it one as fastImageStyle. The sheet's large emoji (11307) is drawn by the sheet.
    // Emojis sent as links are Android's EmbedView, which PrivacyTest.kt covers.
    {
        const h = createHarness();
        const { ctx, internal } = h;
        assert.equal(internal.settings.sharpEmojiCorners, false, 'Sharp emoji corners is off by default');
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        ctx.__d((g, r, id, ia, m) => {
            m.exports = { createElement: ce, cloneElement: (node, props) => ({ type: node.type, props: Object.assign({}, node.props, props) }),
                useState: v => [v, () => {}], useEffect() {} };
        }, 19, []);
        h.__r(19);
        const emoji = props => ce('View', { style: props.style }, ce('FastImage', { resizeMode: 'contain', style: props.fastImageStyle, source: { uri: props.src } }));
        const draw = props => internal.sharpEmojiCornersHook(emoji, null, [props]);
        const last = node => [].concat(node.props.style).slice(-1)[0];
        const grid = { src: 'https://cdn.discordapp.com/emojis/1.gif', fastImageStyle: { height: 40, width: 40, borderRadius: 8 } };
        assert.equal(last(draw(grid).props.children).borderRadius, 8, 'nothing changes while the switch is off');
        internal.setSetting('sharpEmojiCorners', true);
        const image = draw(grid).props.children;
        assert.equal(last(image).borderRadius, 0, 'the sheet grid emoji gets a zero radius last');
        assert.equal(image.props.style[0], grid.fastImageStyle, 'its own style entries stay first');
        assert.equal(grid.fastImageStyle.borderRadius, 8, 'the style that was passed is not changed');
        const plain = emoji({ src: 'x', fastImageStyle: { height: 20, width: 20 } });
        assert.equal(internal.sharpEmojiCornersHook(() => plain, null, []), plain, 'an emoji without a radius is returned as it was');
        // CustomEmojiContent: Fragment > View(emojiContainer) > [FastImage(emojiIcon), View(texts)], then buttons.
        const icon = { width: 48, height: 48, marginRight: 16, borderRadius: 8, resizeMode: 'contain' }, texts = ce('View', { style: { flex: 1 } });
        const sheet = ce('Fragment', null, ce('View', { style: { flexDirection: 'row' } }, ce('FastImage', { style: icon, source: {} }), texts), ce('Button', { text: 'x' }));
        const drawn = internal.sharpEmojiCornersHook(() => sheet, null, []);
        assert.equal(last(drawn.props.children[0].props.children[0]).borderRadius, 0, "the sheet's large emoji is sharp too");
        assert.equal(drawn.props.children[0].props.children[1], texts, 'the texts beside it are untouched');
        assert.equal(drawn.props.children[1], sheet.props.children[1], 'and so are the buttons');
        assert.equal(internal.roundedStyle({ borderTopLeftRadius: 4 }), true, 'one rounded corner counts');
        assert.equal(internal.roundedStyle([null, [{ borderRadius: 4 }]]), true, 'a nested style list is read too');
        assert.equal(internal.roundedStyle({ width: 1 }), false, 'a style with no radius is left alone');
        assert.ok(/features\.sharpEmojiCorners\) selectModules\(\[7894, 11307\]\)/.test(SRC), 'both emoji renderers are selected with the switch');
        for (const id of [7894, 11307]) assert.ok(new RegExp('case ' + id + ':[\\s\\S]{0,400}?sharpEmojiCornersHook').test(SRC), 'the hook sits on ' + id);
        {
            // The native half reads the settings file: the open chat may only redraw once the new value is in it.
            const h2 = createHarness(), order = []; let disk = null;
            h2.ctx.__d((g, r, id, ia, m) => { m.exports = { default: {
                getConstants: () => ({ DocumentsDirPath: '/docs' }), getSize: () => Promise.resolve(0),
                fileExists: () => Promise.resolve(disk !== null), readFile: () => Promise.resolve(disk || ''),
                writeFile: (scope, name, data) => new Promise(done => setImmediate(() => {
                    if (name === 'fifix-settings.json') { disk = data; order.push('saved'); }
                    done();
                })),
            } }; }, 1149, []);
            h2.ctx.__d((g, r, id, ia, m) => { m.exports = { default: { getMessage() {}, getMessages: () => ({ _array: [] }),
                emitChange() { order.push(disk && JSON.parse(disk).sharpEmojiCorners === true ? 'redraw:new' : 'redraw:old'); } } }; }, 6362, []);
            h2.__r(1149); h2.__r(6362);
            await h2.flush(); h2.advance(5000); await h2.flush();
            order.length = 0;
            h2.api.setSetting('sharpEmojiCorners', true);
            for (let i = 0; i < 4; i++) { h2.advance(10); await h2.flush(); }
            assert.ok(order.includes('redraw:new'), 'the open chat redraws with the saved value: ' + order);
            assert.ok(!order.includes('redraw:old'), 'and never before the save: ' + order);
        }
        ok('#23: sharp corners on the emoji sheet, every other element left alone, and the open chat redraws after the save');
    }

    // Sharp emoji corners has no row of its own when Send Nitro stickers and emojis as links is patched in: both emoji corner
    // switches sit together on that page. Without that patch it is still a plain switch on the Features list.
    {
        const rowsOf = h => {
            const registry = { ACCOUNT: { IconComponent: null } };
            h.ctx.__d((g, r, id, ia, m) => { m.exports = { SETTING_RENDERER_CONFIG: registry }; }, 17062, []);
            return h.__r(17062).SETTING_RENDERER_CONFIG;
        };
        const h = createHarness(), { ctx, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const defMod = (id, exp) => ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []);
        defMod(19, { Fragment: 'Fragment', createElement: ce, cloneElement: (e, p) => Object.assign({}, e, { props: Object.assign({}, e.props, p) }),
            useState: v => [typeof v === 'function' ? v() : v, () => {}], useEffect() {}, useLayoutEffect() {}, useMemo: f => f(), useCallback: f => f, useRef: v => ({ current: v }) });
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView', StyleSheet: { create: x => x, flatten: x => x, hairlineWidth: 1 },
            Platform: { OS: 'android', Version: 35 }, Dimensions: { get: () => ({ width: 412, height: 915 }) }, Vibration: { vibrate() {} } });
        defMod(7954, { TableSwitchRow: 'TableSwitchRow' });
        defMod(7746, { TableRowGroup: 'TableRowGroup', TableRowGroupTitle: 'TableRowGroupTitle' });
        ctx.__r(19); ctx.__r(17);
        const nodes = rowsOf(h);
        const keys = Array.from(internal.featureSearch.rows, r => r.key);
        assert.ok(keys.includes('freeNitro') && !keys.includes('sharpEmojiCorners'), 'one row on the Features list, not two');
        assert.equal(nodes.FIFIX_SHARPEMOJICORNERS.type, 'toggle');
        assert.equal(nodes.FIFIX_SHARPEMOJICORNERS.parent, 'FIFIX_FREENITRO', "Discord's settings search opens the Nitro page");
        assert.equal(nodes.FIFIX_SHARPEMOJICORNERS_ROW, undefined, 'no page of its own is left behind');
        assert.equal(nodes.FIFIX_EDIT_sharpEmojiCorners, undefined, 'nor a row in Edit list');
        assert.ok(Array.from(internal.featureMatches('sharp emoji')).includes('FIFIX_FREENITRO_ROW') || Array.from(internal.featureMatches('sharp emoji')).includes('FIFIX_FREENITRO'), 'the old name still finds it');
        assert.equal('sharpEmojiCorners' in internal.FEATURE_ICONS, false, 'not counted as a feature');
        const find = (tree, test) => { const out = [], walk = n => { if (!n || typeof n !== 'object') return; if (Array.isArray(n)) { n.forEach(walk); return; }
            if (test(n)) out.push(n); const p = n.props || {}; walk(p.child); walk(p.children); }; walk(tree); return out; };
        const corners = () => find(internal.FreeNitroSettings(), n => n.type === 'TableRowGroup' && n.props.title === 'Emoji corners')[0];
        const rows = () => find(corners(), n => n.type === 'TableSwitchRow').map(n => n.props);
        internal.setSetting('freeNitro', false);
        assert.deepEqual(rows().map(r => [r.label, !!r.disabled]), [['Sharp corners on my screen', false], ['Whole emoji corners for everyone', true]],
            'with sending as links off, only the switch about sending is greyed out');
        rows()[0].onValueChange(true);
        assert.equal(internal.settings.sharpEmojiCorners, true, 'the switch works with sending as links off');
        assert.equal(internal.enabled('sharpEmojiCorners'), true);
        assert.equal(rows()[0].value, true);
        assert.ok(Array.from(internal.activeFeatureKeys()).includes('sharpEmojiCorners'), 'turning everything off covers it');
        internal.setSetting('hiddenFeatures', 'sharpEmojiCorners,noDelete');
        assert.deepEqual(Array.from(internal.hiddenFeatureKeys()), ['noDelete'], 'a row that was hidden before the move is not counted as hidden');
        internal.setSetting('freeNitro', true);
        assert.deepEqual(rows().map(r => !!r.disabled), [false, false]);
        internal.exitSafeMode(true);
        assert.equal(internal.settings.sharpEmojiCorners, false, 'Turn off all turns it off');

        const alone = createHarness({ without: ['freeNitro'] }), aloneNodes = rowsOf(alone);
        assert.ok(Array.from(alone.internal.featureSearch.rows, r => r.key).includes('sharpEmojiCorners'), 'without the Nitro patch it keeps its own row');
        assert.equal(aloneNodes.FIFIX_SHARPEMOJICORNERS.parent, 'FIFIX_PLUGINS');
        assert.equal('sharpEmojiCorners' in alone.internal.FEATURE_ICONS, true);
        assert.deepEqual(Array.from(alone.internal.PAGE_SWITCHES), []);
        const noSharp = createHarness({ without: ['sharpEmojiCorners'] }), noSharpNodes = rowsOf(noSharp);
        assert.equal(noSharpNodes.FIFIX_SHARPEMOJICORNERS, undefined, 'without its own patch the switch is not offered');
        ok('#23: Sharp emoji corners is a switch on the Nitro page, works on its own there, and keeps its row when that page is not patched in');
    }

    // The quick AI button (aiTextHelper): one control right before the emoji button, on the message bar's right side. The gift
    // slot and the emoji button stay the same elements, and the button draws nothing while the switch is off.
    {
        const h = createHarness();
        const { ctx, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const cloneElement = (node, props) => ({ type: node.type, props: Object.assign({}, node.props, props) });
        const hooks = { useState: v => [v, () => {}], useEffect() {}, useRef: v => ({ current: v }), useMemo: v => v() };
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(17, Object.assign({ View() {}, Text() {}, Pressable() {}, ActivityIndicator: 'Spinner', Image() {}, Modal() {}, StyleSheet: { create: x => x },
            AppState: { currentState: 'active', addEventListener() { return { remove() {} }; } }, Platform: { OS: 'android', Version: 36 } }, hooks, { createElement: ce, cloneElement }));
        defMod(19, Object.assign({}, hooks, { createElement: ce, cloneElement }));
        // Discord's own two modules, as 355.10 ships them: the bar's handles (a hook) and its right side (memo, ref as a prop).
        const sideRef = { current: null }, emoji = ce('EmojiButton', {}), gift = ce('TransitionItem', {});
        let boxText = 'helo wrld', set = [], draft = 'older saved draft', drafts = [], opened = [], copied = [];
        const refs = { chatInput: { current: { getText: () => boxText, setText: t => { set.push(t); boxText = t; } } }, chatInputNative: { current: {} }, chatInputRightActions: sideRef };
        defMod(14602, { default: () => refs });
        defMod(14849, { default: { $$typeof: Symbol.for('react.memo'), compare: null, type: props => ce('View', { style: 'container', children: [props.shouldShowGiftButton ? gift : null, emoji] }) } });
        defMod(14646, { default: { $$typeof: Symbol.for('react.memo'), compare: null, type: () => ce('View', null, ce('Attach', {})) } });
        defMod(5209, { default: { getChannelId: () => 'c1' } });
        defMod(8725, { default: { getDraft: () => draft } });
        defMod(9004, { default: { changeDraft: (c, t) => { drafts.push([c, t]); draft = t; }, saveDraft() {} } });
        defMod(8604, { openUserSettings: v => { opened.push(v); } });
        defMod(7946, { Clipboard: { setString: v => copied.push(v) } });
        const sheets = [], hidden = [];
        defMod(5542, { default: { hideActionSheet: key => hidden.push(key) }, showActionSheet: v => sheets.push(v) });
        defMod(7951, { ActionSheet: 'ActionSheet' }); defMod(7913, { BottomSheetTitleHeader: 'Header' }); defMod(7952, { ActionSheetCloseButton: 'Close' });
        defMod(7443, { TableRow: 'TableRow' }); defMod(7746, { TableRowGroup: 'TableRowGroup' }); defMod(7455, { TableRowIcon: 'TableRowIcon' });
        for (const id of [17, 19, 7946, 14602, 14849, 14646, 5209, 8725, 9004]) h.__r(id);
        const channel = { id: 'c1' }, useRefs = c => h.__r(14602).default({ chatInputProps: { channel: c }, ref: null });
        const side = props => h.__r(14849).default.type(Object.assign({ channel, ref: sideRef }, props));
        const button = row => row.props.children.filter(kid => kid && kid.type === internal.AiDraftButton);
        const draw = row => { const [b] = button(row); return b.type(b.props); };
        assert.equal(useRefs(channel), refs, 'the bar gets its own handles back');
        assert.equal(draw(side({})), null, 'switched off, the button draws nothing');
        internal.setSetting('aiTextHelper', true);
        const row = side({ shouldShowGiftButton: true });
        assert.deepEqual(Array.from(row.props.children, kid => kid && kid.type), ['TransitionItem', internal.AiDraftButton, 'EmojiButton'], 'gift, AI, emoji, and then Discord draws send');
        assert.ok(row.props.children[0] === gift && row.props.children[2] === emoji, 'the gift slot and the emoji button are kept by identity');
        assert.equal(row.props.style, 'container', 'the row keeps its own layout');
        assert.equal(side({}).props.children[1].type, internal.AiDraftButton, 'an empty gift slot stays in its place');
        const single = ce('View', null, emoji);
        assert.deepEqual(Array.from(internal.aiDraftButtons(() => single, null, [{ channel }]).props.children, kid => kid.type), [internal.AiDraftButton, 'EmojiButton'], 'a row with one child works too');
        assert.equal(single.props.children, emoji, 'and the original row is not changed');
        assert.equal(internal.aiDraftButtons(() => null, null, []), null, 'a side that does not draw stays that way');
        assert.equal(h.__r(14646).default.type({}).props.children.type, 'Attach', 'the left side has no second button');

        // With no endpoint the button is still there: it says what is missing and opens the page to add it.
        const unset = draw(side({}));
        assert.equal(unset.props.accessibilityLabel, 'Rewrite with AI', 'the button shows before an endpoint is set');
        unset.props.onPress();
        assert.equal(opened.length, 1, 'and a tap opens the helper page');
        internal.setSetting('aiTextHelperEndpoint', 'https://api.example.com/v1/chat/completions');
        internal.setSetting('aiTextHelperModel', 'm');
        // The text comes from the bar itself and goes back in there: a saved draft never redraws a bar that is open.
        let answer = null; const sent = [];
        ctx.fetch = (url, init) => { sent.push(JSON.parse(init.body)); return new Promise(done => { answer = text => done({ json: () => Promise.resolve({ choices: [{ message: { content: text } }] }) }); }); };
        const bar = internal.composerBars.get(sideRef);
        assert.equal(bar.cid, 'c1', 'the bar is known by its channel');
        // One tap rewrites the draft in place, with the instruction from the helper page. No menu in between.
        const tapped = draw(side({}));
        assert.equal(tapped.props.children.type === 'Spinner', false, 'at rest it shows its icon');
        tapped.props.onPress(); await h.flush(6);
        assert.equal(opened.length, 1, 'once it is set, a tap no longer leaves the chat');
        assert.equal(sent.length, 1, 'one tap sends one request');
        assert.equal(sent[0].messages[1].content, 'helo wrld', 'what is in the box is sent, not the older saved draft');
        assert.ok(sent[0].messages[0].content.startsWith(internal.settings.aiTextHelperInstruction), 'with the instruction of the helper page');
        assert.ok(/do not answer it/.test(sent[0].messages[0].content), 'a draft that is a question gets rewritten, not answered');
        assert.equal(draw(side({})).props.children.type, 'Spinner', 'while the answer is on its way the button spins');
        draw(side({})).props.onPress(); await h.flush(6);
        assert.equal(sent.length, 1, 'and a second tap does not start a second rewrite');
        answer('Hello world'); await h.flush(12);
        assert.deepEqual([set, drafts], [['Hello world'], []], 'the answer goes into the open box');
        assert.notEqual(draw(side({})).props.children.type, 'Spinner', 'then the icon is back');
        // Holding it opens the menu in a real sheet: Discord's host draws the content as it is, so it needs its own ActionSheet.
        const find = (tree, test, out = []) => { if (Array.isArray(tree)) tree.forEach(t => find(t, test, out)); else if (tree && typeof tree === 'object') { if (test(tree)) out.push(tree); const p = tree.props || {}; find(p.header, test, out); find(p.children, test, out); } return out; };
        const menu = () => { sheets.length = 0; draw(side({})).props.onLongPress(); assert.equal(sheets.length, 1, 'a hold opens one sheet'); const { content } = sheets[0]; return content.type(content.props); };
        const rowsOf = tree => find(tree, n => n.type === 'TableRow').map(n => n.props);
        let sheet = menu();
        assert.equal(sheet.type, 'ActionSheet', 'the menu brings its own panel');
        assert.equal(find(sheet, n => n.type === 'Header')[0].props.title, 'Rewrite with AI');
        assert.deepEqual(rowsOf(sheet).map(r => r.label), ['Undo', 'Rewrite', 'Fix typos', 'Shorten', 'Translate'], 'after a rewrite there is an Undo, and an instruction of your own is a choice too');
        assert.equal(rowsOf(sheet)[0].subLabel, 'helo wrld', 'Undo shows what comes back');
        assert.ok(rowsOf(sheet).every(r => r.icon && r.icon.type === 'TableRowIcon'), 'every row has its icon');
        rowsOf(sheet)[0].onPress(); h.advance(100); await h.flush(4);
        assert.deepEqual([boxText, hidden], ['helo wrld', ['FifixAiDraft']], 'Undo closes the menu and puts the old text back');
        internal.setSetting('aiTextHelperInstruction', internal.AI_DRAFT_PRESETS[0][1]);
        sheet = menu();
        assert.deepEqual(rowsOf(sheet).map(r => [r.label, r.subLabel]), [['Fix typos', 'What a tap does'], ['Shorten', undefined], ['Translate', undefined]], 'with a preset as the instruction, that one is marked');
        rowsOf(sheet)[1].onPress(); h.advance(100); await h.flush(6);
        assert.ok(sent[1].messages[0].content.startsWith(internal.AI_DRAFT_PRESETS[1][1]), 'a row uses its own instruction');
        answer('Hello world'); await h.flush(12);
        boxText = 'Hello world, edited';
        assert.equal(internal.aiDraftUndoable(bar, 'c1'), null, 'an edited answer is not thrown away by Undo');
        boxText = 'Hello world'; set.length = 1; sent.length = 0; copied.length = 0;
        internal.aiDraftRun('fix', bar, 'c1'); await h.flush(6);
        boxText = 'Hello world and more'; answer('SHORT'); await h.flush(12);
        assert.deepEqual([set.length, copied], [1, ['SHORT']], 'text typed meanwhile is kept and the answer is on the clipboard');
        // The same bar moved to another channel meanwhile: that channel's box is never touched.
        boxText = draft = 'for channel one';
        internal.aiDraftRun('fix', bar, 'c1'); await h.flush(6);
        useRefs({ id: 'c2' }); boxText = 'something for channel two';
        answer('For channel one.'); await h.flush(12);
        assert.deepEqual([set.length, boxText, drafts], [1, 'something for channel two', [['c1', 'For channel one.']]], 'the answer waits in the draft of its own channel');
        // The bar is gone (chat closed): nothing is written to a dead view.
        useRefs(channel); refs.chatInputNative.current = null;
        assert.equal(internal.composerField(bar, 'c1'), null, 'a closed bar is not written to');
        ok('Quick AI button: next to the emoji button, shown before setup, reads and fills the open message box of its own channel');
    }

    // The button's icon has to have a size in pixels. Discord's createStyles (5306) turns a token into what its resolve()
    // returns, and in 355.10 CHAT_INPUT_ICON_SIZE returns a size name, so an icon sized with it is there but never drawn.
    for (const [refresh, box, glyph] of [[false, 40, 24], [true, 32, 20], [null, 40, 24]]) {
        const h = createHarness(), { ctx, internal } = h;
        const ce = (type, props, ...kids) => ({ type, props: Object.assign({}, props || {}, kids.length ? { children: kids.length === 1 ? kids[0] : kids } : {}) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        const token = (normal, refreshed) => ({ resolve: ({ enabledExperiments }) => enabledExperiments.includes('mobile-visual-refresh') ? refreshed : normal });
        const mobile = { CHAT_INPUT_ACTION_BUTTON_SIZE: token(40, 32), CHAT_INPUT_ACTION_ICON_PIXEL_SIZE: token(24, 20), CHAT_INPUT_ICON_SIZE: token('medium', 'small20') };
        // null: a Discord whose token turned into something that is not a number.
        if (refresh === null) mobile.CHAT_INPUT_ACTION_ICON_PIXEL_SIZE = mobile.CHAT_INPUT_ICON_SIZE;
        const tint = { css: 'tint' }, context = { enabledExperiments: refresh ? ['mobile-visual-refresh'] : [], density: 'compact' };
        const parse = style => Object.fromEntries(Object.entries(style).map(([key, value]) => [key, value === tint ? '#c7c8ce' : value && typeof value.resolve === 'function' ? value.resolve(context) : value]));
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', Pressable: 'Pressable', StyleSheet: { create: x => x }, Platform: { OS: 'android', Version: 36 } });
        defMod(19, { createElement: ce, cloneElement: (n, p) => ({ type: n.type, props: Object.assign({}, n.props, p) }), useState: v => [v, () => {}], useEffect() {}, useRef: v => ({ current: v }), useMemo: f => f() });
        defMod(575, { default: { colors: { CHAT_INPUT_ICON_DEFAULT_TINT: tint }, modules: { mobile } } });
        defMod(5306, { createStyles: styles => () => Object.fromEntries(Object.entries(styles).map(([name, style]) => [name, parse(style)])) });
        defMod(13355, { SparklesIcon: 'SparklesIcon' });
        for (const id of [17, 19, 575, 5306, 13355]) h.__r(id);
        internal.setSetting('aiTextHelper', true);
        const button = internal.AiDraftButton({ channel: { id: 'c1' }, side: null }), icon = button.props.children, drawn = icon.type(icon.props);
        assert.equal(button.props.style({})[0].width, box, "the button is as wide as Discord's own");
        assert.equal(drawn.type, 'SparklesIcon');
        assert.deepEqual([drawn.props.size, drawn.props.style.width, drawn.props.style.height, drawn.props.color], ['custom', glyph, glyph, '#c7c8ce'], 'and its icon has a size in pixels and the tint of the emoji button');
    }
    ok("Quick AI button: its icon is sized in pixels, in both of Discord's layouts, so it is really drawn");

    // Every sheet needs a panel of its own. Discord's sheet host draws the content as it is: a plain View ends up over the
    // chat with nothing behind it. A sheet without one paints its own background, and has to call useSheetLeave() or Discord
    // keeps it mounted for good: only ActionSheet tells the host that the sheet is gone.
    {
        const bare = [];
        for (const m of SRC.matchAll(/showSheet\(\{key[^,]*,\s*content:\s*(?:el\((\w+)[,)]|(\w+)\()/g)) {
            const name = m[1] || m[2], at = SRC.indexOf('\n    function ' + name + '('), body = at < 0 ? '' : SRC.slice(at, SRC.indexOf('\n    }\n', at));
            if (!/ActionSheet|serverEditScroll\(|useSheetLeave\(/.test(body)) bare.push(name);
        }
        assert.deepEqual(bare, [], 'sheets with no ActionSheet around their content');
        ok('every Fifix sheet brings its own ActionSheet panel');
    }

    // Discord's sheet host (16447) unmounts a closed sheet only once its content calls onLeave from the sheet context (5887).
    {
        const h = createHarness(), { ctx, internal } = h, SheetContext = {}, left = [];
        const ce = (type, props, ...children) => ({ type, props: Object.assign({}, props || {}, { children }) });
        let sheet = { transitionState: 'entered', onLeave: () => left.push('left') };
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', Image: 'Image', Pressable: 'Pressable' });
        defMod(19, { createElement: ce, useState: v => [v, () => {}], useRef: v => ({ current: v }), useMemo: f => f(), useEffect: f => { f(); }, useCallback: f => f,
            useContext: c => c === SheetContext ? sheet : null });
        defMod(5887, { default: SheetContext });
        defMod(1630, { default: () => ({ top: 30, bottom: 20 }) });
        for (const id of [17, 19, 5887, 1630]) h.__r(id);
        const item = { url: 'https://cdn.discordapp.com/attachments/1/2/a.png', width: 600, height: 400 };
        const tree = internal.ImageZoomSheet({ item });
        assert.equal(left.length, 0, 'an open viewer stays');
        assert.deepEqual([tree.props.style.position, tree.props.style.paddingTop, tree.props.style.paddingBottom], ['absolute', 30, 20], 'it fills the screen, clear of the system bars');
        sheet = Object.assign({}, sheet, { transitionState: 'exiting' });
        internal.ImageZoomSheet({ item });
        assert.equal(left.length, 1, 'closing it tells the host, so it really goes away');
        sheet = null;
        assert.doesNotThrow(() => internal.ImageZoomSheet({ item }));
        ok('image zoom viewer: fills the screen and leaves when Discord closes the sheet');
    }

    // Remind me later: the saved reminders are read as Discord starts, not the first time a message is held.
    {
        const store = { 'fifix-reminders.json': JSON.stringify([
            { key: '1:2', at: 1, text: 'came due while Discord was closed' }, { key: '1:3', at: Date.now() + 9e8, text: 'still to come' }]),
            'fifix-settings.json': JSON.stringify({ remindMe: true }) };
        const h = createHarness({ features: { remindMe: true } }), { internal } = h;
        const name = p => p.slice(p.lastIndexOf('/') + 1);
        internal.initFiles({ getConstants: () => ({ DocumentsDirPath: '/d' }), fileExists: async p => name(p) in store, readFile: async p => store[name(p)],
            writeFile: async (d, p, text) => { store[name(p)] = text; } });
        for (let i = 0; i < 5; i++) await h.flush();
        assert.equal(internal.reminders.size, 2, 'read without opening the hold menu');
        for (let i = 0; i < 8; i++) { h.advance(2000); await h.flush(); }
        assert.deepEqual(Array.from(internal.reminders.keys()), ['1:3'], 'the one that is due has been shown');
        assert.deepEqual(JSON.parse(store['fifix-reminders.json']).map(e => e.key), ['1:3'], 'and is gone from the file');
        ok('Remind me later: reminders come back after a restart on their own');
    }

    // Crash and troubleshooting reports list text settings and are made to be shared: typed text, above all the AI key, stays out.
    {
        const native = fs.readFileSync(path.join(__dirname, '../extensions/diag/src/main/kotlin/app/fifix/diag/Diagnostics.kt'), 'utf8');
        const parts = Array.from(native.match(/val TYPED = arrayOf\(([\s\S]*?)\)/)[1].matchAll(/"(\w+)"/g), m => m[1]);
        const hidden = key => parts.some(part => key.toLowerCase().includes(part));
        assert.ok(/value is String && value\.length <= 60 && !typedText\(lower\)/.test(native), 'text settings are checked');
        ['aiTextHelperKey', 'aiTextHelperEndpoint', 'keywordAlertsWords', 'wordMuteList', 'localNicknamesData', 'favoriteChannelsList', 'pinDMsList',
            'textMacrosCustom', 'sendGuardRailCustom', 'customRPCStreamUrl'].forEach(key => assert.ok(hidden(key), key + ' is left out'));
        assert.ok(!hidden('noDeleteColor') && !hidden('translateOutgoingLang'), 'plain choices stay');
        ok('reports never print the AI key or typed lists');
    }

    // A bookmark removed while its note is open: an emptied sheet can't be closed any more, so what it opened with stays.
    {
        const h = createHarness(), { ctx, internal } = h, refs = [];
        const ce = (type, props, ...children) => ({ type, props: Object.assign({}, props || {}, { children }) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); h.__r(id); };
        let slot = 0;
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', TextInput: 'TextInput', ScrollView: 'ScrollView' });
        defMod(19, { createElement: ce, useState: v => [v, () => {}], useRef: v => refs[slot] || (refs[slot] = { current: v }), useMemo: f => f(), useEffect() {}, useCallback: f => f });
        internal.setSetting('localBookmarks', true);
        const key = '10000000000000001:20000000000000001';
        internal.localBookmarksMap.set(key, { key, channelId: '10000000000000001', id: '20000000000000001', content: 'hello', note: 'mine', tags: [], savedAt: 1 });
        assert.ok(internal.localBookmarksMap.has(key), 'bookmarked');
        assert.ok(internal.BookmarkNoteSheet({ itemKey: key }), 'opens');
        internal.localBookmarksMap.delete(key);
        slot = 0;
        assert.ok(internal.BookmarkNoteSheet({ itemKey: key }), 'and stays drawn, so it can be closed');
        ok('bookmark note sheet: still closes when its bookmark is removed meanwhile');
    }

    // A switch changed during a call counts for that call: off stops a countdown that's running, on starts one.
    {
        const h = createHarness({ features: { voiceSleepTimer: true, autoLeaveEmpty: true, callReminder: true, lateCallNotice: true, aloneAlert: true } }), { internal, ctx } = h;
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); h.__r(id); };
        defMod(5971, { default: { getVoiceStatesForChannel: () => ({ a: { userId: 'other' } }) } });
        for (const key of ['voiceSleepTimer', 'autoLeaveEmpty', 'callReminder', 'aloneAlert']) internal.setSetting(key, false);
        internal.setSetting('voiceSleepTimer', true);
        internal.voiceSleepStart(30);
        assert.ok(internal.sleepTimerState.timer, 'counting down');
        internal.setSetting('voiceSleepTimer', false);
        assert.deepEqual([internal.sleepTimerState.timer, internal.sleepTimerState.endsAt], [null, 0], 'switching it off stops the countdown');
        internal.autoLeaveState.myCh = 'c1';
        internal.setSetting('autoLeaveEmpty', true);
        const first = internal.autoLeaveState.timer;
        assert.ok(first, 'already alone in a call: it starts counting');
        internal.setSetting('autoLeaveEmptyMinutes', 60);
        assert.notEqual(internal.autoLeaveState.timer, first, 'a new time counts from now');
        internal.setSetting('autoLeaveEmpty', false);
        assert.equal(internal.autoLeaveState.timer, null);
        internal.callWatch.ch = 'c1'; internal.callWatch.since = 1;
        internal.setSetting('callReminder', true);
        assert.ok(internal.callWatch.remindTimer, 'reminds in this call too');
        internal.setSetting('callReminder', false);
        assert.equal(internal.callWatch.remindTimer, null);
        internal.setSetting('aloneAlert', true);
        assert.deepEqual([internal.callWatch.seeded, Array.from(internal.callWatch.peers).join()], [true, 'other'], 'it knows who is here');
        ok('call features switched on or off during a call take effect in that call');
    }

    // Hub search: the same rows and matches as the Features list, drawn above the Hub instead of inside it.
    {
        const h = createHarness();
        const { internal } = h;
        internal.featureSearch.rows = [
            {id:'FIFIX_NODELETE', key:'noDelete', title:'Keep deleted messages', hint:'Deleted messages stay in chat.', group:'Messages', route:null},
            {id:'FIFIX_NODELETE_ROW', key:'noDelete', title:'Keep deleted messages', hint:'Deleted messages stay in chat.', page:'Deleted messages', group:'Messages', route:'FIFIX_NODELETE'},
            {id:'FIFIX_TRANSLATE', key:'translate', title:'Translate messages', page:'Translate messages', group:'Messages', route:'FIFIX_TRANSLATE'},
            {id:'FIFIX_BADGES', key:'badges', title:'Badges', page:'Badges', group:'Advanced', route:'FIFIX_BADGES'},
        ];
        const pushed = [], nav = { navigate: key => pushed.push(key) };
        const hits = internal.hubSearchRows(nav, 'deleted');
        assert.deepEqual(Array.from(hits, r => r.key), ['FIFIX_NODELETE', 'FIFIX_NODELETE_ROW'], 'only the rows that hold the word');
        assert.equal(hits[0].sub, 'Deleted messages stay in chat.', 'a result keeps the hint as its second line');
        hits[0].open();
        assert.deepEqual(pushed, ['FIFIX_PLUGINS'], 'a plain switch opens the Features list');
        hits[1].open();
        assert.deepEqual(pushed, ['FIFIX_PLUGINS', 'FIFIX_NODELETE'], 'a row with a page opens that page');
        assert.deepEqual(Array.from(internal.hubSearchRows(nav, 'badges'), r => r.title), ['Badges'], 'a title finds its own row');
        assert.equal(internal.hubSearchRows(nav, '   ').length, 0, 'no word, no rows');
        assert.deepEqual(Array.from(internal.hubSearchRows(nav, 'zzzz'), r => r.key), [], 'an unknown word matches nothing');
        ok('Hub search: the word filters rows, a row with a page opens it, and a plain switch opens the filtered list');
    }

    // #25: Auto-Quest & Auto-Badge sign-out protections
    {
        const h = createHarness();
        const { ctx, __r, internal } = h;
        // 1. questIntercept preserves response headers for Retry-After
        let capturedErr = null;
        internal.questIntercept({ ok: false, status: 429, body: {}, headers: { 'retry-after': '120' } }, null, e => { capturedErr = e; });
        assert.equal(capturedErr.headers['retry-after'], '120', 'questIntercept preserves response headers');
        assert.equal(internal.questRetryAfter(capturedErr), 120000, 'questRetryAfter reads preserved header');

        // 2. questExecutable rethrows 403 and 429 instead of proceeding to desktop heartbeat
        ctx.__d((g, r, id, ia, m) => {
            m.exports = {
                HTTP: {
                    get: () => Promise.reject(Object.assign(new Error('HTTP 403'), { status: 403 })),
                    post: () => Promise.resolve({ body: {} }),
                },
            };
        }, 1285, []);
        let execErr = null;
        try { await internal.questExecutable('999'); } catch (e) { execErr = e; }
        assert.equal(execErr && execErr.status, 403, 'questExecutable rethrows 403 instead of swallowing');

        // 3. badges pauses on 403/401, clears all presence slots, does not restart on reconnect/loaded/sub-toggle, and clears on toggle
        internal.settings.badges = true;
        internal.settings.badgesGameTime = true;
        internal.badges.user = 'u1';
        internal.badges.current = { game: { id: 'g1', name: 'G1', exePath: 'g1.exe' }, user: 'u1', generation: internal.badges.generation, startedAt: 1000 };
        internal.badges.extra = [{ game: { id: 'g2', name: 'G2', exePath: 'g2.exe' }, user: 'u1', generation: internal.badges.generation, startedAt: 1000 }];
        internal.badgeProblem({ status: 403 });
        assert.equal(internal.badges.authPaused, true, 'badges.authPaused trips on 403');
        assert.equal(internal.badges.current, null, 'badges.current cleared on 403');
        assert.equal(internal.badges.extra.length, 0, 'badges.extra cleared on 403');
        internal.badgesConnected({ user: { id: 'u1' } });
        internal.badgesLoaded();
        internal.badgesSettingChanged('badgesGameTime', false);
        internal.badgesSettingChanged('badgesGameTime', true);
        assert.equal(internal.badges.startTimer, undefined, 'badges does not restart while authPaused');
        assert.equal(internal.badges.error, 403, 'badges.error records 403');
        internal.badgesSettingChanged('badges', false);
        assert.equal(internal.badges.authPaused, false, 'toggling badges off clears authPaused');

        // 4. badgeActivity does not send Android session_id on Windows-spoofed /activities
        {
            const h4 = createHarness();
            const actBodies = [];
            h4.ctx.__d((g, r, id, ia, m) => {
                m.exports = {
                    HTTP: {
                        post: req => { actBodies.push(req.body); return Promise.resolve({ body: { token: 't1' } }); },
                    },
                };
            }, 1285, []);
            h4.ctx.__d((g, r, id, ia, m) => {
                m.exports = { getToken: () => 'tok' };
            }, 1098, []);
            h4.ctx.__d((g, r, id, ia, m) => {
                m.exports = { default: { getId: () => 'u1', getToken: () => 'tok', getSessionId: () => 'android-session-123' } };
            }, 502, []);
            h4.internal.badges.user = 'u1';
            const actEntry = { game: { id: 'g1', exePath: 'g1.exe' }, user: 'u1', generation: h4.internal.badges.generation, activityAt: h4.getNow() - 5000 };
            h4.internal.badges.current = actEntry;
            await h4.internal.badgeActivity(actEntry, false);
            assert.equal(actBodies.length, 1, 'badgeActivity sent request');
            assert.equal(actBodies[0].session_id, null, 'badgeActivity does not leak Android session_id');
        }
        ok('#25: Auto-Quest & Auto-Badge refusal pauses, header preservation, and session_id isolation verified');
    }

    // AI text helper: the key never reaches a log or a backup, only leaves over https (or inside your own network), and an
    // answer never replaces what was typed while it was on its way.
    {
        const h = createHarness();
        const { ctx, internal } = h;
        internal.setSetting('debugLog', true);
        internal.setSetting('aiTextHelper', true);
        for (const typed of ['s', 'sk', 'sk-SECRET-123']) internal.setSetting('aiTextHelperKey', typed);
        internal.setSetting('aiTextHelperModel', 'm-visible');
        const logged = () => JSON.stringify([internal.debugLog.lines, internal.debugLog.early]);
        assert.ok(logged().includes('m-visible'), 'other settings are still logged');
        assert.ok(logged().includes('aiTextHelperKey = (set, hidden)'), 'the log says that a key was set');
        assert.ok(!/aiTextHelperKey = s/.test(logged()) && !logged().includes('sk-SECRET'), 'but never what it is, not even while it is typed');
        assert.ok(!internal.backupText(false).includes('sk-SECRET'), 'and it stays out of a backup');

        const exposes = (endpoint, key) => internal.aiEndpointExposesKey({ aiTextHelperEndpoint: endpoint, aiTextHelperKey: key === undefined ? 'k' : key });
        for (const url of ['https://api.example.com/v1', 'HTTPS://API.EXAMPLE.COM', 'http://localhost:11434/v1', 'http://127.0.0.1:1234', 'http://10.0.2.2/v1', 'http://192.168.1.5:11434/v1',
            'http://172.16.0.2', 'http://[::1]:11434/v1', 'http://pc.local:1234/v1']) assert.equal(exposes(url), false, url + ' may get the key');
        for (const url of ['http://api.example.com/v1', 'http://localhost@evil.example/v1', 'http://localhost.evil.example', 'http://8.8.8.8', 'http://172.32.0.1', 'http://192.169.1.1', 'api.example.com/v1'])
            assert.equal(exposes(url), true, url + ' may not');
        assert.equal(exposes('http://api.example.com/v1', ''), false, 'without a key there is nothing to expose');

        let draft = 'helo wrld', answer = null;
        const copied = [], sent = [];
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); };
        defMod(5209, { default: { getChannelId: () => 'c1' } });
        defMod(8725, { default: { getDraft: () => draft } });
        defMod(9004, { default: { changeDraft: (c, text) => { draft = text; }, saveDraft() {} } });
        defMod(7946, { Clipboard: { setString: v => copied.push(v) } });
        defMod(17, { View: 'View', Text: 'Text', Clipboard: { setString: v => copied.push(v) }, Modal: 'Modal', StyleSheet: { create: x => x } });
        for (const id of [17, 5209, 8725, 9004, 7946]) ctx.__r(id);
        ctx.fetch = (url, init) => { sent.push({ url, init }); return new Promise(done => { answer = text => done({ json: () => Promise.resolve({ choices: [{ message: { content: text } }] }) }); }); };
        internal.setSetting('aiTextHelperEndpoint', 'http://api.example.com/v1');
        internal.aiDraftRun('fix');
        await h.flush(6);
        assert.equal(sent.length, 0, 'the key is not sent over plain http');
        assert.match(internal.aiRequestProblem(), /https/, 'and the reason is said');
        internal.setSetting('aiTextHelperEndpoint', 'https://api.example.com/v1');
        internal.aiDraftRun('fix');
        await h.flush(6);
        answer('Hello world');
        await h.flush(12);
        assert.equal(draft, 'Hello world', 'an untouched draft is replaced');
        internal.aiDraftRun('fix');
        await h.flush(6);
        draft = 'Hello world, and more typed meanwhile';
        answer('SHORT');
        await h.flush(12);
        assert.equal(draft, 'Hello world, and more typed meanwhile', 'text typed meanwhile is never replaced');
        assert.deepEqual(copied, ['SHORT'], 'the answer is not lost: it is on the clipboard');
        internal.setSetting('debugLog', false);
        ok('AI text helper: the key stays out of logs and plain http, and an answer never replaces newer typing');
    }

    // Remind me later switched off waits instead of firing, and picks up again when it's switched on.
    {
        const h = createHarness({ features: { remindMe: true } }), { internal } = h;
        internal.initFiles({ getConstants: () => ({ DocumentsDirPath: '/d' }), fileExists: async () => false, readFile: async () => '{}', writeFile: async () => {} });
        await h.flush();
        internal.setSetting('remindMe', true);
        await h.flush();
        internal.reminders.set('1:9', { key: '1:9', at: h.getNow() + 5000, text: 'x' });
        internal.setSetting('remindMe', false);
        for (let i = 0; i < 6; i++) { h.advance(2000); await h.flush(); }
        assert.equal(internal.reminders.size, 1, 'nothing is shown while it is off');
        internal.setSetting('remindMe', true);
        for (let i = 0; i < 4; i++) { h.advance(2000); await h.flush(); }
        assert.equal(internal.reminders.size, 0, 'switched on again, what came due is shown');
        ok('Remind me later: off means off, and on again catches up');
    }

    // Stay in empty calls: Discord's own 3 minute timer never starts while it's on, and a running one is stopped.
    {
        const h = createHarness(), { ctx, internal } = h, log = [];
        const manager = { idleTimeout: { start(...a) { log.push(['start', this === manager.idleTimeout, ...a]); }, stop() { log.push(['stop']); } } };
        ctx.__d((g, r, i, ia, m) => { m.exports = { default: manager }; }, 20194, []);
        const live = h.__r(20194).default;
        live.idleTimeout.start(180000, 'cb', true);
        assert.deepEqual(log, [['start', true, 180000, 'cb', true]], 'off: untouched');
        internal.setSetting('stayInCalls', true);
        assert.deepEqual(log[1], ['stop'], 'switched on while alone: the running timer stops');
        live.idleTimeout.start(180000, 'cb', true);
        assert.equal(log.length, 2, 'on: it never starts');
        internal.setSetting('stayInCalls', false);
        live.idleTimeout.start(180000, 'cb', true);
        assert.equal(log.length, 3, 'off again: Discord decides');
        ok('Stay in empty calls: Discord\'s idle timer is held only while it is on');
    }

    // Copy link in the leaving warning: a third button between Discord's two, on a copy of the tree.
    {
        const h = createHarness(), { ctx, internal } = h, copied = [];
        const ce = (type, props, ...children) => ({ type, props: Object.assign({}, props || {}, children.length ? { children: children.length > 1 ? children : children[0] } : {}) });
        const defMod = (id, exp) => ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []);
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal' });
        defMod(19, { createElement: ce, cloneElement: (e, p) => ({ type: e.type, props: Object.assign({}, e.props, p) }), useState: v => [v, () => {}], useEffect() {}, useMemo: f => f(), useRef: v => ({ current: v }) });
        defMod(5926, { Button: 'Button' });
        defMod(7946, { Clipboard: { setString: t => copied.push(t) } });
        const kids = ['confirm', 'cancel'], actions = { type: 'AlertActions', props: { children: kids } };
        defMod(15957, { default: () => ({ type: 'AlertModal', props: { title: 'Leaving', actions } }) });
        for (const id of [17, 19, 5926, 7946]) h.__r(id);
        const Modal = h.__r(15957).default;
        assert.equal(Modal({ url: 'https://example.com/a' }).props.actions, actions, 'off: Discord\'s own');
        internal.setSetting('linkAlertCopy', true);
        const shown = Modal({ url: 'https://example.com/a' }).props.actions.props.children;
        assert.deepEqual([shown.length, shown[0], shown[1].type, shown[1].props.text, shown[2]], [3, 'confirm', 'Button', 'Copy link', 'cancel']);
        assert.deepEqual(kids, ['confirm', 'cancel'], 'Discord\'s own list is not changed');
        shown[1].props.onPress();
        assert.deepEqual(copied, ['https://example.com/a'], 'the whole link is copied');
        assert.equal(Modal({}).props.actions, actions, 'no link, no button');
        ok('Copy link in the leaving warning: one more button, the question itself unchanged');
    }

    // Voice channel options: each of Discord's own sounds can be silenced, in its seasonal and sound pack versions too.
    {
        const h = createHarness(), { ctx, internal } = h, log = [];
        class MobileAudioSound {
            constructor(name) { this.name = name; }
            play() { log.push('play ' + this.name); }
            loop() { log.push('loop ' + this.name); }
            playWithListener() { log.push('listen ' + this.name); return Promise.resolve(false); }
        }
        ctx.__d((g, r, i, ia, m) => { m.exports = { MobileAudioSound }; }, 11037, []);
        const Sound = h.__r(11037).MobileAudioSound;
        internal.setSetting('voiceOptionsSoundMute', false);
        new Sound('mute').play();
        assert.deepEqual(log.splice(0), ['play mute'], 'the main switch is off: nothing changes');
        internal.setSetting('voiceOptions', true);
        for (const name of ['mute', 'unmute', 'winter_mute', 'halloween_unmute']) { new Sound(name).play(); assert.ok(internal.soundOff(name), name); }
        assert.deepEqual(log, [], 'silent');
        for (const name of ['deafen', 'camera_on', 'lofi_message1', 'call_ringing', 'activity_launch', 'user_join', 'constructor', 'my_mute']) assert.equal(internal.soundOff(name), false, name);
        internal.setSetting('voiceOptionsSoundMessage', false);
        internal.setSetting('voiceOptionsSoundRinging', false);
        internal.setSetting('voiceOptionsSoundActivity', false);
        assert.equal(await new Sound('lofi_message1').playWithListener(), true, 'no failure is reported for a sound turned off');
        new Sound('call_ringing_halloween').loop(); new Sound('activity_user_left').play();
        assert.deepEqual(log, []);
        new Sound('call_calling').loop();
        assert.equal(internal.soundOff(7), false, 'a bundled sound has a number instead of a name');
        assert.deepEqual(log, ['loop call_calling'], 'the others still play');
        ok('Voice channel options: single sounds can be turned off, in every sound pack');
    }

    // Avatars on reactions: one request at a time, only what Android says is on screen, and nothing once it's off.
    {
        const h = createHarness({ features: { whoReacted: true } }), { ctx, internal } = h;
        const calls = [], gets = [];
        let next = null, answer = null;
        internal.initFiles({ getConstants: () => ({ DocumentsDirPath: '/d' }), fileExists: async () => false, readFile: async () => '{}', writeFile: async () => {},
            saveFileToGallery(request, data, type) {
                assert.ok(request.startsWith('fifix-reactions-v1:') && typeof data === 'string' && type === '');
                calls.push([request.slice(19), data]);
                return request.endsWith(':next') ? new Promise(resolve => { next = resolve; }) : Promise.resolve('');
            } });
        await h.flush();
        ctx.__d((g, r, i, ia, m) => { m.exports = { HTTP: { get(o) { gets.push(o); return new Promise((resolve, reject) => { answer = { resolve, reject }; }); } } }; }, 1285, []);
        h.__r(1285);
        internal.setSetting('whoReacted', true);
        assert.deepEqual(calls, [], 'the pictures are their own switch');
        internal.setSetting('whoReactedAvatars', true);
        await h.flush();
        assert.deepEqual(calls.map(c => c[0]), ['next'], 'it asks Android what is on screen');
        internal.reactionFaces.channels.set('200', 'c2');
        internal.reactionFaces.channels.set('1000', 'c1');
        const row = (id, eid, name, type, count) => [id + ':' + (eid || name) + ':' + type, id, eid, name, type, count];
        next(JSON.stringify([row('200', '', '\u{1F44D}', 0, 2), row('1000', '55', 'cat', 1, 9)]));
        await h.flush();
        assert.equal(gets.length, 1, 'one at a time');
        assert.deepEqual([gets[0].url, gets[0].query.limit, gets[0].query.type], ['/channels/c1/messages/1000/reactions/cat%3A55', 5, 1], 'the newest message first');
        answer.resolve({ body: [{ id: '80351110224678912', avatar: 'abc', discriminator: '0' }, { id: '80351110224678912', avatar: null, discriminator: '0' }, { id: '1', avatar: null, discriminator: '1337' }] });
        await h.flush();
        const put = JSON.parse(calls[1][1]);
        assert.equal(calls[1][0], 'put');
        assert.deepEqual([put[0], put[1]], ['1000:55:1', 9]);
        assert.match(put[2][0], /\/avatars\/80351110224678912\/abc/);
        assert.deepEqual(put[2].slice(1), ['https://cdn.discordapp.com/embed/avatars/5.png', 'https://cdn.discordapp.com/embed/avatars/2.png'], 'default avatars as Discord picks them');
        h.advance(300);
        await h.flush();
        assert.equal(calls[2][0], 'next', 'then it asks again');
        next(JSON.stringify([row('200', '', '\u{1F44D}', 0, 2)]));
        await h.flush();
        assert.equal(gets[1].url, '/channels/c2/messages/200/reactions/%F0%9F%91%8D');
        answer.reject({ status: 429, body: { retry_after: 30 } });
        await h.flush();
        h.advance(20000); await h.flush();
        assert.equal(calls.length, 3, 'told to wait: it waits, and stores nothing');
        h.advance(11000); await h.flush();
        next(JSON.stringify([row('200', '', '\u{1F44D}', 0, 2)]));
        await h.flush();
        answer.reject({ status: 403 });
        await h.flush();
        assert.deepEqual(JSON.parse(calls[4][1]), ['200:\u{1F44D}:0', 2, []], 'not allowed: not asked again until its count changes');
        internal.setSetting('whoReactedAvatars', false);
        await h.flush();
        assert.equal(calls[5][0], 'off');
        h.advance(60000); await h.flush();
        assert.equal(calls.length, 6, 'off: nothing asks any more');
        internal.setSetting('screenshotRedactor', true); internal.setSetting('screenshotRedactorAvatars', true);
        internal.setSetting('whoReactedAvatars', true);
        await h.flush();
        assert.equal(calls.length, 6, 'the screenshot redactor hides avatars, so there are none here either');
        internal.setSetting('screenshotRedactor', false);
        await h.flush();
        assert.equal(calls[6][0], 'next');
        ok('Avatars on reactions: asks only for what is on screen, one at a time, and stops when it is off');
    }

    // The reactor sheet: people come from Discord's own store, both kinds of reaction, and it draws again as they arrive.
    {
        const h = createHarness(), { ctx, internal } = h, asked = [], effects = [];
        let listener = null, drawn = 0;
        const ce = (type, props, ...children) => ({ type, props: Object.assign({}, props || {}, { children }) });
        const defMod = (id, exp) => { ctx.__d((g, r, i, ia, m) => { m.exports = exp; }, id, []); h.__r(id); };
        const people = { 0: new Map(), 1: new Map() };
        defMod(17, { View: 'View', Text: 'Text', Modal: 'Modal', ScrollView: 'ScrollView' });
        defMod(19, { createElement: ce, useState: v => [v, () => { drawn++; }], useEffect: f => { effects.push(f); }, useMemo: f => f(), useRef: v => ({ current: v }), useCallback: f => f });
        defMod(7951, { ActionSheet: 'ActionSheet' });
        for (const [id, key] of [[5887, 'ActionSheetContext']]) defMod(id, { [key]: {} });
        defMod(8862, { default: { addChangeListener: f => { listener = f; }, removeChangeListener: f => { if (listener === f) listener = null; },
            getReactions: (channel, message, emoji, limit, type) => { asked.push([channel, message, emoji.name, limit, type]); return people[type]; } } });
        const sheet = () => JSON.stringify(internal.WhoReactedSheet({ channelId: 'c', message: { id: 'm', reactions: [
            { emoji: { name: 'a' }, count: 3, count_details: { burst: 1, normal: 2 } }, { emoji: { name: 'b' }, count: 1 }, { emoji: { name: 'c' }, count: 1, burst_count: 1 }] } }));
        sheet();
        assert.deepEqual(asked, [['c', 'm', 'a', 100, 0], ['c', 'm', 'a', 100, 1], ['c', 'm', 'b', 100, 0], ['c', 'm', 'c', 100, 1]], 'each kind that has people');
        const off = effects.map(f => f()).filter(Boolean);
        assert.ok(listener, 'it listens to the store');
        listener();
        assert.equal(drawn, 1, 'and draws again when people arrive');
        off.forEach(f => f());
        assert.equal(listener, null, 'closed: it stops listening');
        ok('reactor sheet: lists both kinds of reactors and fills in as they load');
    }

    console.log(`\nissue regressions OK: ${passed}/${passed} passed`);
    process.exit(0);
}

run().catch(err => {
    console.error(err);
    process.exit(1);
});
