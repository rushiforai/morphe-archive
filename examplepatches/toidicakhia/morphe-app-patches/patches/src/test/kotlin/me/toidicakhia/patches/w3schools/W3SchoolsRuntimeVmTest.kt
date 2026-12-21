// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/W3SchoolsRuntimeVmTest.kt
package me.toidicakhia.patches.w3schools

import kotlin.test.Test
import me.toidicakhia.patches.w3schools.W3SchoolsRuntimeVmHarness.quoteJs
import me.toidicakhia.patches.w3schools.W3SchoolsRuntimeVmHarness.runNodeVmTest
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX

class W3SchoolsRuntimeVmTest {
    @Test
    fun `AkiraRuntime caches localStorage, supports master switch, storage events, and blocks prototype pollution`() {
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val bootOff = AkiraRuntime.bootstrapScript(startEnabled = false)

        runNodeVmTest(
            """
            const { box: b1, classes, meta, listeners } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, b1);
            // Re-running bootstrap (e.g. second turbopack chunk) must not re-run snippets or double-wrap matchMedia
            const wrappedMatchMedia = b1.matchMedia;
            vm.runInNewContext(${quoteJs(bootOn)}, b1);
            assert.strictEqual(b1.matchMedia, wrappedMatchMedia, 'matchMedia must not be double-wrapped');

            const rt = b1.__w3sAkira;
            assert.strictEqual(rt.g('unlimitedEnergy', true), true);
            assert.strictEqual(rt.g('fastStartup', false), false);
            assert.strictEqual(rt.v('enablePinchZoom.maxScale', '5'), '5');
            assert.strictEqual(reads, 1, 'Expected O(1) cached localStorage read across bootstrap + snippets');

            const snap1 = rt.snap();
            assert.strictEqual(rt.snap(), snap1, 'useSyncExternalStore requires referential stability');

            let notified = 0;
            const unsub = rt.sub(() => { notified++; });
            rt.s({ unlimitedEnergy: false, amoledDarkTheme: false, 'enablePinchZoom.maxScale': '10' });
            assert.strictEqual(notified, 1);
            assert.notStrictEqual(rt.snap(), snap1);
            assert.strictEqual(rt.v('enablePinchZoom.maxScale', '5'), '10');
            assert.strictEqual(meta.content.includes('maximum-scale=10'), true);

            rt.s({ __enabled: false, unlimitedEnergy: true, amoledDarkTheme: true });
            assert.strictEqual(rt.g('unlimitedEnergy', true), false);
            assert.strictEqual(classes.has('akira-amoled'), false);

            rt.r();
            assert.strictEqual(rt.g('unlimitedEnergy', true), true);
            assert.strictEqual(classes.has('akira-amoled'), false);
            assert.strictEqual(classes.has('akira-ui-sans'), false);
            assert.strictEqual(classes.has('akira-code-dracula'), false);
            assert.strictEqual(classes.has('akira-reduce-motion'), false);
            assert.strictEqual(meta.content.includes('maximum-scale=5'), true);
            unsub();

            // Corrupt localStorage recovery via storage event
            store['w3s-akira-patches'] = '{corrupt';
            listeners.storage({ key: 'w3s-akira-patches' });
            assert.strictEqual(rt.g('unlimitedEnergy', true), true);

            // startEnabled = false boot
            store = {};
            const { box: b2 } = mkBox();
            vm.runInNewContext(${quoteJs(bootOff)}, b2);
            assert.strictEqual(b2.__w3sAkira.def(), false);
            assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), false);
            b2.__w3sAkira.s({ __enabled: true });
            assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), true);

            // Prototype pollution hardening on AkiraRuntime R(), S(), g(), v()
            store['w3s-akira-patches'] = '{"__proto__":{"polluted":true},"constructor":{"bad":1},"prototype":{"bad":2},"unlimitedEnergy":false}';
            listeners.storage({ key: 'w3s-akira-patches' });
            assert.strictEqual(({}).polluted, undefined);
            assert.strictEqual(rt.g('unlimitedEnergy', true), false);
            assert.strictEqual(rt.g('toString', true), true);
            assert.strictEqual(rt.v('toString', 'def'), 'def');

            const poisoned = JSON.parse('{"__proto__":{"evil":1},"constructor":"x","prototype":"y","fastStartup":true}');
            rt.s(poisoned);
            assert.strictEqual(({}).evil, undefined);
            assert.strictEqual(Object.prototype.hasOwnProperty.call(JSON.parse(store['w3s-akira-patches']), 'constructor'), false);
            assert.strictEqual(Object.prototype.hasOwnProperty.call(JSON.parse(store['w3s-akira-patches']), 'prototype'), false);
            assert.strictEqual(rt.g('fastStartup', false), true);
            """.trimIndent(),
        )
    }

    @Test
    fun `AmoledDarkTheme, PinchToZoom, CustomFont, CodeTheme, CleanTopBar, and DefaultStartTab sync live in VM`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val navChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}nav.js")
        val statusBarFn = Regex("""function u\(e\)\{.*?u\(a\.dark\)\)\)\}""").find(navChunk)?.value
            ?: error("Missing patched StatusBar function in nav.js")
        val startTabChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}starttab.js")
        val energyChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}energy.js")
        val topBarFn =
            Regex(
                """function TopBar\(\{orientation:m="row"\}\)\{.*?return"column"===m\?.*?:T\}""",
            ).find(energyChunk)?.value
                ?: error("Missing patched TopBar function in energy.js")

        runNodeVmTest(
            """
            const { box: b1, classes, meta, themeColorMeta, getQsaCalls, getMoCallback, getElMoCallback, getHeadTakeRecords } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, b1);
            const rt = b1.__w3sAkira;

            assert.strictEqual(classes.has('akira-amoled'), false);
            assert.strictEqual(themeColorMeta.content, '#2c2c2c');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, undefined);
            assert.strictEqual(classes.has('akira-ui-sans'), false);
            assert.strictEqual(classes.has('akira-code-dracula'), false);
            assert.strictEqual(classes.has('akira-codesz-13'), false);
            assert.strictEqual(meta.content.includes('maximum-scale=5'), true);

            // Enable subjective UI/theme toggles for live-sync assertions
            rt.s({ amoledDarkTheme: true, customFont: true, codeTheme: true });
            assert.strictEqual(classes.has('akira-amoled'), true);
            assert.strictEqual(themeColorMeta.content, '#000000');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, '#2c2c2c');
            assert.strictEqual(classes.has('akira-ui-sans'), true);
            assert.strictEqual(classes.has('akira-code-dracula'), true);
            assert.strictEqual(classes.has('akira-codesz-13'), true);

            // AmoledDarkTheme documentElement .dark MutationObserver live-syncs theme-color without overwriting app light-mode color
            classes.delete('dark');
            getElMoCallback()();
            assert.strictEqual(themeColorMeta.content, '#2c2c2c');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, undefined);
            classes.add('dark');
            getElMoCallback()();
            assert.strictEqual(themeColorMeta.content, '#000000');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, '#2c2c2c');
            classes.delete('dark');
            themeColorMeta.content = '#ffffff';
            getElMoCallback()();
            assert.strictEqual(themeColorMeta.content, '#ffffff', 'Must preserve app light-mode theme-color');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, undefined);
            themeColorMeta.content = '#2c2c2c';
            classes.add('dark');
            getElMoCallback()();
            assert.strictEqual(themeColorMeta.content, '#000000');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, '#2c2c2c');

            // Pinch-to-zoom MutationObserver filtering + takeRecords drain
            const qsaBefore = getQsaCalls();
            const trBefore = getHeadTakeRecords();
            getMoCallback()([{ type: 'childList', addedNodes: [{ nodeName: 'SCRIPT', childElementCount: 0 }], removedNodes: [] }]);
            assert.strictEqual(getQsaCalls(), qsaBefore, 'Unrelated head mutation must not trigger querySelectorAll');
            getMoCallback()([{ type: 'attributes', target: { nodeName: 'META', name: 'viewport' } }]);
            assert.strictEqual(getQsaCalls(), qsaBefore + 1, 'Viewport meta attribute change must trigger update');
            assert.strictEqual(getHeadTakeRecords(), trBefore + 1, 'Pinch-to-zoom update must drain self-triggered MutationObserver records');
            getMoCallback()([{ type: 'childList', addedNodes: [{ nodeName: 'META', name: 'viewport' }], removedNodes: [] }]);
            assert.strictEqual(getQsaCalls(), qsaBefore + 2, 'Viewport meta insertion must trigger update');
            rt.s({ enablePinchZoom: false });
            assert.strictEqual(meta.content.includes('user-scalable=no'), true);
            rt.r();

            // Live multi-palette StatusBar & theme-color meta sync check
            let sbCalls = 0;
            b1.d = () => { sbCalls++; };
            vm.runInNewContext('var a;' + ${quoteJs(
                statusBarFn,
            )} + '; globalThis.__callU = u; globalThis.__getA = () => a;', b1);
            b1.__callU(true);
            assert.strictEqual(b1.__getA().color, '#2c2c2c');
            assert.strictEqual(themeColorMeta.content, '#2c2c2c');
            rt.s({ amoledDarkTheme: true });
            assert.strictEqual(b1.__getA().color, '#000000');
            assert.strictEqual(themeColorMeta.content, '#000000');
            rt.s({ amoledDarkTheme: true, 'amoledDarkTheme.palette': 'midnight' });
            assert.strictEqual(classes.has('akira-theme-midnight'), true);
            assert.strictEqual(classes.has('akira-amoled'), false);
            assert.strictEqual(b1.__getA().color, '#0b1120');
            assert.strictEqual(themeColorMeta.content, '#0b1120');
            rt.s({ amoledDarkTheme: true, 'amoledDarkTheme.palette': 'nord' });
            assert.strictEqual(classes.has('akira-theme-nord'), true);
            assert.strictEqual(b1.__getA().color, '#2e3440');
            rt.s({ amoledDarkTheme: true, 'amoledDarkTheme.palette': 'catppuccin' });
            assert.strictEqual(classes.has('akira-theme-catppuccin'), true);
            assert.strictEqual(b1.__getA().color, '#1e1e2e');
            rt.s({ amoledDarkTheme: true, 'amoledDarkTheme.palette': 'gruvbox' });
            assert.strictEqual(classes.has('akira-theme-gruvbox'), true);
            assert.strictEqual(b1.__getA().color, '#1d2021');
            rt.s({ amoledDarkTheme: true, 'amoledDarkTheme.palette': 'toString' });
            assert.strictEqual(classes.has('akira-amoled'), true);
            assert.strictEqual(b1.__getA().color, '#000000');
            rt.s({ amoledDarkTheme: false });
            assert.strictEqual(classes.has('akira-theme-gruvbox'), false);
            assert.strictEqual(b1.__getA().color, '#2c2c2c');
            assert.strictEqual(themeColorMeta.content, '#2c2c2c');
            assert.strictEqual(themeColorMeta.dataset.akiraOrig, undefined);
            b1.__callU(false);
            assert.strictEqual(b1.__getA().color, '#ffffff');
            rt.r();

            // Live CustomFont class switching
            rt.s({ customFont: true, 'customFont.ui': 'mono', 'customFont.code': 'sysmono' });
            assert.strictEqual(classes.has('akira-ui-mono'), true);
            assert.strictEqual(classes.has('akira-ui-sans'), false);
            assert.strictEqual(classes.has('akira-code-sysmono'), true);
            rt.s({ customFont: true, 'customFont.ui': 'pixel', 'customFont.code': 'sans' });
            assert.strictEqual(classes.has('akira-ui-mono'), false);
            assert.strictEqual(classes.has('akira-code-sans'), true);
            rt.s({ customFont: false });
            assert.strictEqual(classes.has('akira-code-sans'), false);
            rt.r();

            // Live CodeTheme class switching + corrupt fallback + disable cleanup
            rt.s({ codeTheme: true, 'codeTheme.palette': 'tokyo-night', 'codeTheme.fontSize': '15' });
            assert.strictEqual(classes.has('akira-code-tokyo-night'), true);
            assert.strictEqual(classes.has('akira-code-dracula'), false);
            assert.strictEqual(classes.has('akira-codesz-15'), true);
            rt.s({ codeTheme: true, 'codeTheme.palette': 'bogus', 'codeTheme.fontSize': '99' });
            assert.strictEqual(classes.has('akira-code-dracula'), true);
            assert.strictEqual(classes.has('akira-codesz-13'), true);
            rt.s({ codeTheme: false });
            assert.strictEqual(classes.has('akira-code-dracula'), false);
            assert.strictEqual(classes.has('akira-codesz-13'), false);
            rt.r();

            // CleanTopBar live useSyncExternalStore + useRef fallback identity + UnlimitedEnergy filter behavior
            let topSubCalls = 0;
            const seenTopSubs = [], seenTopSnaps = [];
            b1.rt = { useRouter: () => ({}) };
            b1.au = { useAuthenticator: () => ({ authStatus: 'authenticated' }) };
            b1.us = { useUser: () => ({ isFreeUser: true, isLoading: false }) };
            b1.en = { useEnergy: () => ({ energy: { chargeCount: 2, currentEnergy: 2 }, hasLoaded: false }) };
            b1.Rc = {
              useState: x => [x, () => {}],
              useRef: v => ({ current: v }),
              useSyncExternalStore: (sub, snap) => { topSubCalls++; seenTopSubs.push(sub); seenTopSnaps.push(snap); return snap(); },
            };
            b1.X = () => 'X'; b1.I = { EnergyTopBarBatteryIcon: 'EB', BatteryIcon: 'B', InfinityIcon: 'INF' };
            b1.j = { jsx: (t, p) => ({ t, p }) };
            vm.runInNewContext(${quoteJs(topBarFn)} + '; globalThis.__topBar = TopBar;', b1);
            assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['xp', 'streak', 'energy']);
            assert.strictEqual(topSubCalls, 1);
            rt.s({ cleanTopBar: true });
            assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['xp', 'energy']);
            rt.s({ cleanTopBar: true, 'cleanTopBar.hideXp': true, 'cleanTopBar.hideStreak': false, 'cleanTopBar.hideEnergy': true });
            assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['streak']);
            rt.s({ cleanTopBar: false });
            assert.deepStrictEqual(Array.from(b1.__topBar({ orientation: 'row' }).map(x => x.key)), ['xp', 'streak', 'energy']);
            rt.r();

            const topHooks = [];
            let topHookIdx = 0;
            b1.Rc.useRef = v => { if (!(topHookIdx in topHooks)) topHooks[topHookIdx] = { current: v }; return topHooks[topHookIdx++]; };
            b1.Rc.useState = x => { if (!(topHookIdx in topHooks)) topHooks[topHookIdx] = [x, () => {}]; return topHooks[topHookIdx++]; };
            b1.__w3sAkira = null;
            topHookIdx = 0; b1.__topBar({ orientation: 'row' });
            topHookIdx = 0; b1.__topBar({ orientation: 'row' });
            assert.strictEqual(seenTopSubs[1], seenTopSubs[2], 'CleanTopBar fallback sub must keep referential identity');
            assert.strictEqual(seenTopSnaps[1], seenTopSnaps[2], 'CleanTopBar fallback snap must keep referential identity');
            b1.__w3sAkira = rt;

            // DefaultStartTab allowlist + redirect behavior
            vm.runInNewContext(${quoteJs(startTabChunk)} + '; globalThis.__bootRoute = bootRoute;', b1);
            const runStartTab = async () => {
              let dest = null;
              await b1.__bootRoute({ fetchAuthSession: () => Promise.resolve({ tokens: { accessToken: 'tok' } }) }, { replace: r => { dest = r; } }, () => {}, false);
              return dest;
            };
            rt.s({ 'defaultStartTab.route': '/duel' });
            assert.strictEqual(await runStartTab(), '/home');
            rt.s({ defaultStartTab: true, 'defaultStartTab.route': '/duel' });
            assert.strictEqual(await runStartTab(), '/duel');
            rt.s({ defaultStartTab: true, 'defaultStartTab.route': '/evil' });
            assert.strictEqual(await runStartTab(), '/home');
            rt.s({ defaultStartTab: false, 'defaultStartTab.route': '/duel' });
            assert.strictEqual(await runStartTab(), '/home');
            """.trimIndent(),
        )
    }

    @Test
    fun `ReduceMotion matchMedia proxy handles listeners, native gating, AbortSignal, and ignores negated or compound queries`() {
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)

        runNodeVmTest(
            """
            const { box: b1, classes } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, b1);
            const rt = b1.__w3sAkira;

            assert.strictEqual(classes.has('akira-reduce-motion'), false);
            const cachedReduceMql = b1.matchMedia('(prefers-reduced-motion: reduce)');
            const cachedNoPrefMql = b1.matchMedia('(prefers-reduced-motion: no-preference)');
            const allAndReduceMql = b1.matchMedia('all and (prefers-reduced-motion: reduce)');
            const onlyAllNoPrefMql = b1.matchMedia('only all and (prefers-reduced-motion: no-preference)');
            assert.strictEqual(cachedReduceMql.matches, false);
            assert.strictEqual(cachedNoPrefMql.matches, false);
            assert.strictEqual(b1.matchMedia('(prefers-color-scheme: dark)').matches, false);

            // Negated, compound, comma-separated, and invalid queries must NOT be hijacked (return native MQL untouched)
            const nonHijackedQueries = [
              'not (prefers-reduced-motion: reduce)',
              'not all and (prefers-reduced-motion: reduce)',
              '(prefers-reduced-motion: reduce) and (min-width: 768px)',
              '(min-width: 768px) and (prefers-reduced-motion: reduce)',
              '(prefers-reduced-motion: reduce), (prefers-color-scheme: dark)',
              '(prefers-reduced-motion: bogus)',
            ];
            const nonHijackedPairs = nonHijackedQueries.map(q => {
              const beforeLen = b1.__nativeMqls.length;
              const mql = b1.matchMedia(q);
              const nativeEntry = b1.__nativeMqls[beforeLen];
              assert.strictEqual(mql, nativeEntry, 'Must return native MQL directly without proxy for: ' + q);
              const events = [];
              mql.addEventListener('change', e => events.push(e.matches));
              return { q, mql, events };
            });

            // Live matchMedia change notifications (addEventListener, once, dedup, AbortSignal, onchange, OS-state sync, case-insensitivity)
            const mqlEvents = [], onceEvents = [], legacyEvents = [], onchangeEvents = [], abortedEvents = [];
            const onMqlChange = function(e) { mqlEvents.push({ matches: e.matches, media: e.media, targetOk: e.target === cachedReduceMql && this === cachedReduceMql }); };
            const onMqlOnce = e => onceEvents.push(e.matches);
            const onMqlLegacy = e => legacyEvents.push(e.matches);
            const onMqlProp = function(e) { onchangeEvents.push({ matches: e.matches, thisOk: this === cachedReduceMql }); };
            const abortListeners = [];
            const liveSignal = { aborted: false, addEventListener: (ev, fn) => { if (ev === 'abort') abortListeners.push(fn); } };
            const preAbortedSignal = { aborted: true, addEventListener: () => { throw new Error('must not subscribe to already-aborted signal'); } };
            cachedReduceMql.addEventListener('change', onMqlChange);
            cachedReduceMql.addEventListener('change', onMqlChange); // duplicate ignored
            cachedReduceMql.addEventListener('change', onMqlOnce, { once: true });
            cachedReduceMql.addEventListener('change', e => abortedEvents.push(e.matches), { signal: preAbortedSignal });
            cachedReduceMql.addEventListener('change', e => abortedEvents.push(e.matches), { signal: liveSignal });
            cachedReduceMql.addListener(onMqlLegacy);
            cachedReduceMql.addListener(onMqlLegacy); // duplicate ignored
            cachedReduceMql.onchange = onMqlProp;
            assert.strictEqual(cachedReduceMql.onchange, onMqlProp);

            liveSignal.aborted = true;
            for (const fn of abortListeners) fn();

            const mixedCaseNoPref = b1.matchMedia('(Prefers-Reduced-Motion: No-Preference)');
            const osMatchedMql = b1.matchMedia('(prefers-reduced-motion: reduce)');
            b1.__nativeMqls[b1.__nativeMqls.length - 1].matches = true;
            const osMatchedEvents = [];
            osMatchedMql.addEventListener('change', e => osMatchedEvents.push(e.matches));

            rt.s({ reduceMotion: true });
            assert.deepStrictEqual(mqlEvents, [{ matches: true, media: '(prefers-reduced-motion: reduce)', targetOk: true }]);
            assert.deepStrictEqual(onceEvents, [true]);
            assert.deepStrictEqual(legacyEvents, [true]);
            assert.deepStrictEqual(onchangeEvents, [{ matches: true, thisOk: true }]);
            assert.deepStrictEqual(abortedEvents, [], 'Aborted AbortSignal listeners must not fire');
            assert.deepStrictEqual(osMatchedEvents, [], 'MQL already matching true via OS must not emit spurious change');
            assert.strictEqual(mixedCaseNoPref.matches, false);
            assert.strictEqual(allAndReduceMql.matches, true);
            assert.strictEqual(onlyAllNoPrefMql.matches, false);
            assert.strictEqual(classes.has('akira-reduce-motion'), true);
            assert.strictEqual(cachedReduceMql.matches, true);
            assert.strictEqual(b1.matchMedia('(prefers-reduced-motion)').matches, true);
            assert.strictEqual(cachedNoPrefMql.matches, false);

            // Negated & compound queries stay untouched when reduceMotion is ON
            for (const { q, mql, events } of nonHijackedPairs) {
              assert.strictEqual(mql.matches, false, 'Non-hijacked query must keep native matches=false: ' + q);
              assert.deepStrictEqual(events, [], 'Non-hijacked query must not receive synthetic toggle events: ' + q);
            }

            rt.s({ reduceMotion: false });
            assert.strictEqual(cachedReduceMql.matches, false);
            assert.strictEqual(cachedNoPrefMql.matches, false);
            assert.deepStrictEqual(mqlEvents.map(x => x.matches), [true, false]);
            assert.deepStrictEqual(onceEvents, [true], 'once listener must fire only once');
            assert.deepStrictEqual(legacyEvents, [true, false]);
            assert.deepStrictEqual(onchangeEvents.map(x => x.matches), [true, false]);

            cachedReduceMql.removeEventListener('change', onMqlChange);
            cachedReduceMql.removeListener(onMqlLegacy);
            cachedReduceMql.onchange = null;
            assert.strictEqual(cachedReduceMql.onchange, null);

            rt.s({ reduceMotion: true });
            assert.strictEqual(cachedReduceMql.matches, true);
            assert.deepStrictEqual(mqlEvents.map(x => x.matches), [true, false], 'removed addEventListener must not fire');
            assert.deepStrictEqual(legacyEvents, [true, false], 'removed addListener must not fire');
            assert.deepStrictEqual(onchangeEvents.map(x => x.matches), [true, false], 'cleared onchange must not fire');

            // Native OS MediaQueryList change events suppressed while reduceMotion is ON and delivered when OFF
            const gatedMql = b1.matchMedia('(prefers-reduced-motion: reduce)');
            const nativeGated = b1.__nativeMqls[b1.__nativeMqls.length - 1];
            const natEv = [], natOnceEv = [], natLegEv = [], natOcEv = [], natObjEv = [], natAbortEv = [];
            const natCb = function(e) { natEv.push({ matches: e.matches, thisOk: this === gatedMql }); };
            const natOnceCb = e => natOnceEv.push(e.matches);
            const natLegCb = function(e) { natLegEv.push({ matches: e.matches, thisOk: this === gatedMql }); };
            const natOcCb = function(e) { natOcEv.push({ matches: e.matches, thisOk: this === gatedMql }); };
            const natObj = { handleEvent(e) { natObjEv.push(e.matches); } };
            const natAbortCbs = [];
            const natSig = { aborted: false, addEventListener: (ev, fn) => { if (ev === 'abort') natAbortCbs.push(fn); } };
            gatedMql.addEventListener('change', natCb);
            gatedMql.addEventListener('change', natOnceCb, { once: true });
            gatedMql.addEventListener('change', natObj);
            gatedMql.addEventListener('change', e => natAbortEv.push(e.matches), { signal: natSig });
            gatedMql.addListener(natLegCb);
            gatedMql.onchange = natOcCb;

            nativeGated.__fireNativeChange(true);
            nativeGated.__fireNativeChange(false);
            assert.deepStrictEqual(natEv, [], 'Native change must be suppressed while reduceMotion is ON');
            assert.deepStrictEqual(natOnceEv, [], 'Native once change must be suppressed while reduceMotion is ON');
            assert.deepStrictEqual(natLegEv, [], 'Native addListener change must be suppressed while reduceMotion is ON');
            assert.deepStrictEqual(natOcEv, [], 'Native onchange must be suppressed while reduceMotion is ON');
            assert.deepStrictEqual(natObjEv, [], 'Native handleEvent must be suppressed while reduceMotion is ON');
            assert.deepStrictEqual(natAbortEv, [], 'Native signal listener must be suppressed while reduceMotion is ON');

            natSig.aborted = true;
            for (const fn of natAbortCbs) fn();

            rt.s({ reduceMotion: false });
            assert.strictEqual(natEv.length, 1);
            assert.strictEqual(natEv[0].matches, false);
            assert.deepStrictEqual(natOnceEv, [false]);
            assert.strictEqual(natLegEv.length, 1);
            assert.strictEqual(natOcEv.length, 1);
            assert.deepStrictEqual(natObjEv, [false]);
            assert.deepStrictEqual(natAbortEv, []);

            const natOffOnceEv = [];
            gatedMql.addEventListener('change', e => natOffOnceEv.push(e.matches), { once: true });
            nativeGated.__fireNativeChange(true);
            assert.deepStrictEqual(natEv.map(x => x.matches), [false, true], 'Native change must deliver when reduceMotion is OFF');
            assert.strictEqual(natEv[1].thisOk, true);
            assert.deepStrictEqual(natOnceEv, [false], 'Synthetically consumed once listener must not fire again natively');
            assert.deepStrictEqual(natOffOnceEv, [true]);
            assert.deepStrictEqual(natLegEv.map(x => x.matches), [false, true]);
            assert.strictEqual(natLegEv[1].thisOk, true);
            assert.deepStrictEqual(natOcEv.map(x => x.matches), [false, true]);
            assert.strictEqual(natOcEv[1].thisOk, true);
            assert.deepStrictEqual(natObjEv, [false, true]);
            assert.deepStrictEqual(natAbortEv, [], 'Aborted listener must also be removed from native MQL');

            nativeGated.__fireNativeChange(false);
            assert.deepStrictEqual(natOffOnceEv, [true], 'Native once listener must fire only once');

            gatedMql.removeEventListener('change', natCb);
            gatedMql.removeEventListener('change', natObj);
            gatedMql.removeListener(natLegCb);
            gatedMql.onchange = null;
            assert.strictEqual(nativeGated.onchange, null, 'Clearing proxy.onchange must clear native onchange');
            const evCountAfterRm = natEv.length;
            const legCountAfterRm = natLegEv.length;
            const ocCountAfterRm = natOcEv.length;
            const objCountAfterRm = natObjEv.length;
            nativeGated.__fireNativeChange(true);
            nativeGated.__fireNativeChange(false);
            assert.strictEqual(natEv.length, evCountAfterRm, 'removeEventListener must detach wrapper from native MQL');
            assert.strictEqual(natLegEv.length, legCountAfterRm, 'removeListener must detach wrapper from native MQL');
            assert.strictEqual(natOcEv.length, ocCountAfterRm, 'onchange=null must detach wrapper from native MQL');
            assert.strictEqual(natObjEv.length, objCountAfterRm, 'removeEventListener(obj) must detach wrapper from native MQL');

            // Suppressed native event while ON must not consume once listener
            rt.s({ reduceMotion: true });
            const natSuppressedOnce = [];
            gatedMql.addEventListener('change', e => natSuppressedOnce.push(e.matches), { once: true });
            nativeGated.__fireNativeChange(true);
            assert.deepStrictEqual(natSuppressedOnce, []);
            rt.s({ reduceMotion: false });
            assert.deepStrictEqual(natSuppressedOnce, []);
            nativeGated.__fireNativeChange(false);
            assert.deepStrictEqual(natSuppressedOnce, [false], 'Suppressed native event while ON must not consume once listener');
            nativeGated.__fireNativeChange(true);
            assert.deepStrictEqual(natSuppressedOnce, [false]);
            nativeGated.__fireNativeChange(false);

            // (prefers-reduced-motion: no-preference) native OS event suppression while ON & delivery when OFF
            const noPrefGated = b1.matchMedia('(prefers-reduced-motion: no-preference)');
            const nativeNoPref = b1.__nativeMqls[b1.__nativeMqls.length - 1];
            nativeNoPref.matches = true;
            const noPrefEv = [];
            const noPrefCb = e => noPrefEv.push(e.matches);
            noPrefGated.addEventListener('change', noPrefCb);
            rt.s({ reduceMotion: true });
            assert.strictEqual(noPrefGated.matches, false);
            assert.deepStrictEqual(noPrefEv, [false]);
            nativeNoPref.__fireNativeChange(false);
            nativeNoPref.__fireNativeChange(true);
            assert.deepStrictEqual(noPrefEv, [false], 'no-preference native events must be suppressed while reduceMotion is ON');
            rt.s({ reduceMotion: false });
            assert.strictEqual(noPrefGated.matches, true);
            assert.deepStrictEqual(noPrefEv, [false, true]);
            nativeNoPref.__fireNativeChange(false);
            assert.deepStrictEqual(noPrefEv, [false, true, false]);
            noPrefGated.removeEventListener('change', noPrefCb);

            // AbortSignal listener cleanup, prototype-getter options, rapid toggles, and mid-dispatch removal
            const mkTrackSignal = () => {
              const set = new Set();
              return {
                aborted: false,
                addEventListener: (ev, fn) => { if (ev === 'abort') set.add(fn); },
                removeEventListener: (ev, fn) => { if (ev === 'abort') set.delete(fn); },
                abort() { this.aborted = true; for (const fn of [...set]) { set.delete(fn); fn(); } },
                size: () => set.size,
              };
            };
            const manualSig = mkTrackSignal();
            const manualCb = () => {};
            gatedMql.addEventListener('change', manualCb, { signal: manualSig });
            assert.strictEqual(manualSig.size(), 1);
            gatedMql.removeEventListener('change', manualCb);
            assert.strictEqual(manualSig.size(), 0, 'Manual removeEventListener must detach abort listener from AbortSignal');

            const protoSig = mkTrackSignal();
            const protoOpt = Object.create({
              get capture() { return true; },
              get once() { return true; },
              get passive() { return true; },
              get signal() { return protoSig; },
            });
            const protoEv = [];
            gatedMql.addEventListener('change', e => protoEv.push(e.matches), protoOpt);
            const lastNativeRec = nativeGated.__nativeAddEvListeners[nativeGated.__nativeAddEvListeners.length - 1];
            assert.strictEqual(lastNativeRec.cp, true, 'Prototype getter capture must be preserved');
            assert.strictEqual(lastNativeRec.passive, true, 'Prototype getter passive must be preserved');
            assert.strictEqual(lastNativeRec.signal, protoSig, 'Prototype getter signal must be preserved');
            assert.strictEqual(lastNativeRec.once, false, 'Native once must be disabled when handled by wrapper');
            assert.strictEqual(protoSig.size(), 1);
            rt.s({ reduceMotion: true });
            assert.deepStrictEqual(protoEv, [true]);
            assert.strictEqual(protoSig.size(), 0, 'Synthetic once fire must detach abort listener from AbortSignal');
            rt.s({ reduceMotion: false });

            const rapidSig = mkTrackSignal();
            const rapidEv = [];
            gatedMql.addEventListener('change', e => rapidEv.push(e.matches), { signal: rapidSig });
            rt.s({ reduceMotion: true });
            rt.s({ reduceMotion: false });
            rt.s({ reduceMotion: true });
            rapidSig.abort();
            rt.s({ reduceMotion: false });
            nativeGated.__fireNativeChange(true);
            nativeGated.__fireNativeChange(false);
            assert.deepStrictEqual(rapidEv, [true, false, true], 'Aborted signal after rapid toggles must stop both synthetic and native events');

            const removedMidEv = [];
            const midTarget = e => removedMidEv.push(e.matches);
            const midRemover = () => { gatedMql.removeEventListener('change', midTarget); };
            gatedMql.addEventListener('change', midRemover);
            gatedMql.addEventListener('change', midTarget);
            rt.s({ reduceMotion: true });
            assert.deepStrictEqual(removedMidEv, [], 'Listener removed mid-dispatch during synthetic toggle must not fire');
            gatedMql.removeEventListener('change', midRemover);
            """.trimIndent(),
        )
    }

    @Test
    fun `AkiraRuntime cp and CopyCodeButton handle Clipboard API, textarea fallback, state transitions, and unmount cleanup`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val codeblockChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}codeblock.js")
        val codePanelFn = codeblockChunk.substring(codeblockChunk.indexOf("function d("),
            codeblockChunk.indexOf("function g("))

        runNodeVmTest(
            """
            const { box: b1 } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, b1);
            const rt = b1.__w3sAkira;

            assert.strictEqual(await rt.cp(''), false);
            assert.strictEqual(await rt.cp(null), false);
            assert.strictEqual(await rt.cp(123), false);

            let clipText = null;
            b1.navigator = { clipboard: { writeText: async v => { clipText = v; } } };
            assert.strictEqual(await rt.cp('hello'), true);
            assert.strictEqual(clipText, 'hello');

            // Fallback path with readOnly/aria-hidden/tabIndex=-1 textarea, setSelectionRange, and focus restoration
            let restoredFocusOpts = null, createdTa = null, execOk = true, selRange = null, taAttrs = {};
            const prevFocus = { focus: opts => { restoredFocusOpts = opts; } };
            b1.navigator = { clipboard: { writeText: async () => { throw new Error('denied'); } } };
            b1.document.activeElement = prevFocus;
            b1.document.body = { append: el => { createdTa = el; } };
            b1.document.createElement = tag => ({
              tag,
              value: '',
              readOnly: false,
              tabIndex: 0,
              setAttribute: (k, v) => { taAttrs[k] = v; },
              style: { cssText: '' },
              select: () => {},
              setSelectionRange: (a, b) => { selRange = [a, b]; },
              remove: () => { createdTa.removed = true; },
            });
            b1.document.execCommand = cmd => cmd === 'copy' && execOk;
            assert.strictEqual(await rt.cp('fallback-text'), true);
            assert.strictEqual(createdTa.readOnly, true);
            assert.strictEqual(createdTa.tabIndex, -1);
            assert.strictEqual(taAttrs['aria-hidden'], 'true');
            assert.deepStrictEqual(selRange, [0, 'fallback-text'.length]);
            assert.strictEqual(createdTa.style.cssText, 'position:fixed;inset-block-start:0;opacity:0;pointer-events:none');
            assert.strictEqual(createdTa.removed, true);
            assert.strictEqual(restoredFocusOpts.preventScroll, true);
            assert.strictEqual(Object.keys(restoredFocusOpts).length, 1);
            execOk = false;
            assert.strictEqual(await rt.cp('fallback-fail'), false);

            // Throwing ta.select() inside try still removes textarea and restores focus
            let throwSelectFocus = null, throwRemoved = false;
            const prevThrowFocus = { focus: opts => { throwSelectFocus = opts; } };
            b1.document.activeElement = prevThrowFocus;
            b1.document.createElement = tag => ({
              tag,
              value: '',
              readOnly: false,
              style: { cssText: '' },
              select: () => { throw new Error('select boom'); },
              remove: () => { throwRemoved = true; },
            });
            assert.strictEqual(await rt.cp('fallback-throw'), false);
            assert.strictEqual(throwRemoved, true);
            assert.strictEqual(throwSelectFocus.preventScroll, true);

            // CopyCodeButton React harness: state 0 -> 1 -> repeat (\u00A0) -> timeout -> 2 -> isolated fallback -> unmount cleanup
            const cbHooks = [], cbCleanups = [];
            let cbIdx = 0, cbTimerId = 0, cbPendingFn = null;
            const clearedTimers = [];
            const cbBox = {
              __w3sAkira: { g: () => true, cp: async () => true },
              o: '',
              t: { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }) },
              s: { cn: (...a) => a.filter(Boolean).join(' ') },
              n: {
                useRef: v => { if (!(cbIdx in cbHooks)) cbHooks[cbIdx] = { current: v }; return cbHooks[cbIdx++]; },
                useState: init => {
                  const i = cbIdx++;
                  if (!(i in cbHooks)) cbHooks[i] = [init, v => { cbHooks[i][0] = typeof v === 'function' ? v(cbHooks[i][0]) : v; }];
                  return cbHooks[i];
                },
                useEffect: (fn) => { if (cbCleanups.length === 0) cbCleanups.push(fn()); },
              },
              setTimeout: (fn) => { cbPendingFn = fn; return ++cbTimerId; },
              clearTimeout: (id) => { if (id) clearedTimers.push(id); },
            };
            cbBox.globalThis = cbBox;
            vm.runInNewContext(${quoteJs(codePanelFn)} + '; globalThis.__CodePanel = d;', cbBox);
            const renderPanel = () => { cbIdx = 0; return cbBox.__CodePanel({ children: 'x', label: 'JS', copyText: 'const a = 1;' }); };
            let pTree = renderPanel();
            const getBtn = tr => findNodes(tr, x => x.t === 'button')[0];
            const getSr = tr => findNodes(tr, x => x.t === 'span' && x.p?.role === 'status')[0];
            assert.strictEqual(getBtn(pTree).p.children, 'COPY');
            assert.strictEqual(getBtn(pTree).p['aria-label'], 'COPY JS');
            assert.strictEqual(getBtn(pTree).p['data-copied'], undefined);
            assert.strictEqual(getSr(pTree).p['aria-live'], 'polite');
            assert.strictEqual(getSr(pTree).p.children, '');
            getBtn(pTree).p.onClick();
            await new Promise(r => setImmediate(r));
            pTree = renderPanel();
            assert.strictEqual(getBtn(pTree).p.children, 'COPIED');
            assert.strictEqual(getBtn(pTree).p['aria-label'], 'COPIED JS');
            assert.strictEqual(getBtn(pTree).p['data-copied'], '');
            assert.strictEqual(getSr(pTree).p.children, 'Copied');

            // Repeat click clears previous timer and appends NBSP to prevent VoiceOver deduplication
            getBtn(pTree).p.onClick();
            await new Promise(r => setImmediate(r));
            pTree = renderPanel();
            assert.strictEqual(clearedTimers.includes(1), true);
            assert.strictEqual(getSr(pTree).p.children, 'Copied\u00A0');
            cbPendingFn();
            pTree = renderPanel();
            assert.strictEqual(getBtn(pTree).p.children, 'COPY');
            assert.strictEqual(getSr(pTree).p.children, '');

            // Failure path
            cbBox.__w3sAkira.cp = async () => false;
            getBtn(pTree).p.onClick();
            await new Promise(r => setImmediate(r));
            pTree = renderPanel();
            assert.strictEqual(getBtn(pTree).p.children, 'FAILED');
            assert.strictEqual(getBtn(pTree).p['data-failed'], '');
            assert.strictEqual(getSr(pTree).p.children, 'Copy failed');

            // Isolated fallback without __w3sAkira.cp uses navigator.clipboard.writeText cleanly
            let directClip = null;
            cbBox.__w3sAkira = null;
            cbBox.navigator = { clipboard: { writeText: async t => { directClip = t; } } };
            pTree = renderPanel();
            getBtn(pTree).p.onClick();
            await new Promise(r => setImmediate(r));
            pTree = renderPanel();
            assert.strictEqual(directClip, 'const a = 1;');
            assert.strictEqual(getBtn(pTree).p.children, 'COPIED');

            // Fallback innerText path trims leading/trailing whitespace when copyText is omitted
            let copiedTrimmed = null;
            cbBox.__w3sAkira = { g: () => true, cp: async t => { copiedTrimmed = t; return true; } };
            cbHooks[0].current = { querySelector: () => ({ innerText: '  const x = 1;  \n' }) };
            cbIdx = 0;
            pTree = cbBox.__CodePanel({ children: 'x', label: 'JS' });
            getBtn(pTree).p.onClick();
            await new Promise(r => setImmediate(r));
            assert.strictEqual(copiedTrimmed, 'const x = 1;');

            // Unmount clears active timeout
            cbCleanups[0]();
            assert.strictEqual(clearedTimers.includes(cbTimerId), true);
            """.trimIndent(),
        )
    }

    @Test
    fun `Settings modal preserves fallback ref stability, hardens JSON import, and guards async copy against mid-copy close`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val settingsChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}settings.js")

        runNodeVmTest(
            """
            const settingsHooks = [];
            let sIdx = 0;
            let memoComputes = 0;
            const seenSettingsSub = [], seenSettingsSnap = [];
            const sBox = {
              a: { useRouter: () => ({ push: () => {} }) },
              b: { useTheme: () => ({ themePreference: 'dark', setTheme: () => {} }) },
              c: { useW3SConfig: () => ({ stage: 'prod' }) },
              d: { isDebugToolsEnv: () => false },
              R: {
                useRef: v => { if (!(sIdx in settingsHooks)) settingsHooks[sIdx] = { current: v }; return settingsHooks[sIdx++]; },
                useMemo: fn => { const idx = sIdx++; if (!(idx in settingsHooks)) { memoComputes++; settingsHooks[idx] = fn(); } return settingsHooks[idx]; },
                useState: init => {
                  const idx = sIdx++;
                  if (!(idx in settingsHooks)) settingsHooks[idx] = [init, next => {
                    assert.strictEqual(sBox.__inStateUpdater, false, 'React state updaters must be pure (no nested setState)');
                    if (typeof next === 'function') {
                      sBox.__inStateUpdater = true;
                      try { settingsHooks[idx][0] = next(settingsHooks[idx][0]); } finally { sBox.__inStateUpdater = false; }
                    } else {
                      settingsHooks[idx][0] = next;
                    }
                  }];
                  return settingsHooks[idx];
                },
                useSyncExternalStore: (sub, snap) => { seenSettingsSub.push(sub); seenSettingsSnap.push(snap); return snap(); },
              },
              __inStateUpdater: false,
              C: { Capacitor: { isNativePlatform: () => false } },
              H: { subscribeHaptics: () => () => {}, getHapticsEnabled: () => false, selectionHaptic: () => {} },
              j: { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }) },
              B: { redirectWebToPathfinderBilling: () => false },
              I: { ChevronRightIcon: 'Chev' },
              V: 'Ver',
              M: { FullPageModal: 'Modal' },
              cls: 'btn', st: {}, tcls: 'txt',
            };
            sBox.globalThis = sBox;
            vm.runInNewContext(${quoteJs(settingsChunk)} + '; globalThis.__SettingsK = K;', sBox);
            const renderSettings = () => { sIdx = 0; return sBox.__SettingsK({ onOpenModal: () => {} }); };

            renderSettings();
            renderSettings();
            // Index 0,2 include subscribeHaptics; index 1,3 are __akiraRt
            assert.strictEqual(seenSettingsSub[1], seenSettingsSub[3], 'Settings fallback sub must stay referentially stable');
            assert.strictEqual(seenSettingsSnap[1], seenSettingsSnap[3], 'Settings fallback snap must stay referentially stable');

            let savedImport = null;
            let resolveCopy = null;
            sBox.__w3sAkira = {
              g: () => true,
              v: (k, f) => f,
              s: v => { savedImport = v; },
              r: () => {},
              snap: () => ({}),
              sub: () => () => {},
              def: () => true,
              cp: () => new Promise(r => { resolveCopy = r; }),
            };
            let tree = renderSettings();
            const openModal = () => {
              const btn = findNodes(tree, n => n.t === 'button' && findNodes(n, c => c.p?.children === 'W3Schools patches').length > 0)[0];
              btn.p.onClick();
              tree = renderSettings();
            };
            const closeModal = () => {
              const modal = findNodes(tree, n => n.t === 'Modal')[0];
              modal.p.onClose();
              tree = renderSettings();
            };

            openModal();
            // Persistent status live region must already be mounted before any message appears
            const footerLiveRegion = findNodes(tree, n => n.t === 'div' && n.p?.role === 'status' && n.p?.['aria-live'] === 'polite');
            assert.strictEqual(footerLiveRegion.length, 1, 'Settings modal footer must mount persistent status live region');

            // Repeat identical status announcements append NBSP so screen readers re-announce
            const resetBtn = findNodes(tree, n => n.t === 'button' && n.p?.children === 'Reset defaults')[0];
            resetBtn.p.onClick();
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Already at build defaults.').length, 1);
            resetBtn.p.onClick();
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Already at build defaults.\u00A0').length, 1);

            // Export copy while open announces success
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Export')[0].p.onClick();
            resolveCopy(true);
            await new Promise(r => setImmediate(r));
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Copied settings JSON to clipboard.').length, 1);

            // Closing modal mid-copy must NOT write stale status message when reopened
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Export')[0].p.onClick();
            const staleResolve = resolveCopy;
            closeModal();
            staleResolve(true);
            await new Promise(r => setImmediate(r));
            openModal();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Copied settings JSON to clipboard.').length, 0, 'Closed mid-copy must not leave stale status on reopen');

            // Closing and immediately reopening before previous copy settles must also ignore stale promise
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Debug info')[0].p.onClick();
            const staleDebugResolve = resolveCopy;
            closeModal();
            openModal();
            staleDebugResolve(true);
            await new Promise(r => setImmediate(r));
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Copied debug info to clipboard.').length, 0, 'Stale copy from previous open session must be ignored after reopen');

            // Import panel a11y, draft clearing, and prototype-hardened JSON import
            const importToggle = findNodes(tree, n => n.t === 'button' && n.p?.children === 'Import')[0];
            assert.strictEqual(importToggle.p['aria-expanded'], false);
            importToggle.p.onClick();
            tree = renderSettings();
            let textarea = findNodes(tree, n => n.t === 'textarea')[0];
            assert.strictEqual(textarea.p['aria-label'], 'Settings JSON to import');
            assert.strictEqual(textarea.p.spellCheck, false);
            assert.strictEqual(textarea.p.autoComplete, 'off');
            textarea.p.onChange({ target: { value: 'stale-draft' } });
            tree = renderSettings();
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Import')[0].p.onClick();
            tree = renderSettings();
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Import')[0].p.onClick();
            tree = renderSettings();
            textarea = findNodes(tree, n => n.t === 'textarea')[0];
            assert.strictEqual(textarea.p.value, '', 'Toggling Import closed must clear draft text');
            textarea.p.onChange({ target: { value: '{}' } });
            tree = renderSettings();
            savedImport = 'UNCHANGED';
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Apply JSON')[0].p.onClick();
            tree = renderSettings();
            assert.strictEqual(savedImport, 'UNCHANGED', 'Importing empty {} must not wipe saved overrides');
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'No settings found in JSON.').length, 1);

            textarea = findNodes(tree, n => n.t === 'textarea')[0];
            textarea.p.onChange({ target: { value: '{"unknownKey":true}' } });
            tree = renderSettings();
            savedImport = 'UNCHANGED';
            findNodes(tree, n => n.t === 'button' && n.p?.children === 'Apply JSON')[0].p.onClick();
            tree = renderSettings();
            assert.strictEqual(savedImport, 'UNCHANGED', 'Importing only unknown keys must not wipe saved overrides');
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'No valid settings found in JSON (1 ignored).').length, 1);

            // Toggle parent Developer tools switch (live) vs mapDebug sub-option switch (requires reload)
            sBox.__w3sAkira.snap = () => ({ enableDevTools: true });
            tree = renderSettings();
            const devSwitch = findNodes(tree, n => n.p?.ariaLabel === 'Developer tools')[0];
            assert.ok(devSwitch, 'Expected Developer tools switch');
            devSwitch.p.onCheckedChange(true);
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Applied live.').length, 1);
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Changes saved. Tap Apply & reload so cached screens update.').length, 0);

            const mapDebugSwitch = findNodes(tree, n => n.p?.ariaLabel === 'Phaser map debug overlay (reload)')[0];
            assert.ok(mapDebugSwitch, 'Expected mapDebug sub-option switch');
            mapDebugSwitch.p.onCheckedChange(true);
            tree = renderSettings();
            assert.strictEqual(findNodes(tree, n => n.t === 'p' && n.p?.children === 'Changes saved. Tap Apply & reload so cached screens update.').length, 1);
            assert.strictEqual(memoComputes, 1, 'Constant settings metadata must be memoized once across re-renders');

            textarea = findNodes(tree, n => n.t === 'textarea')[0];
            textarea.p.onChange({ target: { value: '{"__proto__":{"polluted":true},"constructor":"bad","prototype":"bad","unlimitedEnergy":false,"unknownKey":true}' } });
            tree = renderSettings();
            const applyJsonBtn = findNodes(tree, n => n.t === 'button' && n.p?.children === 'Apply JSON')[0];
            applyJsonBtn.p.onClick();
            assert.deepStrictEqual(Array.from(Object.keys(savedImport)), ['unlimitedEnergy']);
            assert.strictEqual(savedImport.unlimitedEnergy, false);
            assert.strictEqual(({}).polluted, undefined);
            """.trimIndent(),
        )
    }

    @Test
    fun `SkipCompletionScreens auto-collects once via __akiraAuto ref guard and skips animations when enabled`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val completedChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}completed.js")
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)

        runNodeVmTest(
            """
            const { box } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, box);
            const rt = box.__w3sAkira;

            const calls = [];
            const hooks = [];
            let hIdx = 0;
            let effects = [];
            let rafCount = 0;

            box.r = { push: p => calls.push(['push', p]) };
            box.I = '/home';
            box.o = { storage: { setItem: async (k, v) => calls.push(['setItem', k, v]) } };
            box.w = { STORAGE_KEYS: { returningFromCurriculumAutoWalk: 'returningFromCurriculumAutoWalk' } };
            box.A = async () => true;
            box.P = v => calls.push(['P', v]);
            box.${'$'} = v => calls.push(['barDone', v]);
            box.X = v => calls.push(['X', v]);
            box.z = v => calls.push(['xpDone', v]);
            box.E = { heavyHaptic: () => calls.push(['haptic']) };
            box.Q = { current: false };
            box.V = { current: 0 };
            box.Y = true;
            box.Z = 42;
            box.e = { jsx: (t, p) => ({ t, p }) };
            box.h = {
              useRef: v => { if (!(hIdx in hooks)) hooks[hIdx] = { current: v }; return hooks[hIdx++]; },
              useEffect: (fn) => { effects.push(fn); },
            };
            box.requestAnimationFrame = () => { rafCount++; return rafCount; };
            box.cancelAnimationFrame = () => {};

            vm.runInNewContext(${quoteJs(completedChunk)} + '; globalThis.__D = D;', box);

            const runRenderAndEffects = async () => {
              hIdx = 0;
              effects = [];
              box.__D();
              for (const fn of effects) fn();
              await new Promise(r => setImmediate(r));
            };

            // 1. Toggle OFF: no auto-collect, runs requestAnimationFrame animations
            box.G = { id: 1 }; box.S = false; box.W = false;
            rt.s({ skipCompletionScreens: false });
            await runRenderAndEffects();
            assert.strictEqual(calls.filter(c => c[0] === 'setItem').length, 0);
            assert.ok(rafCount > 0, 'Animations should use requestAnimationFrame when disabled');

            // 2. Toggle ON while loading/busy/null lesson: must NOT auto-collect or trip __akiraAuto
            calls.length = 0; rafCount = 0;
            box.Q.current = false;
            rt.s({ skipCompletionScreens: true });
            box.G = null; box.S = false; box.W = false;
            await runRenderAndEffects();
            box.G = { id: 1 }; box.S = true; box.W = false;
            await runRenderAndEffects();
            box.G = { id: 1 }; box.S = false; box.W = true;
            await runRenderAndEffects();
            assert.strictEqual(calls.filter(c => c[0] === 'setItem').length, 0);
            assert.strictEqual(rafCount, 0, 'Animations must be skipped when enabled');
            assert.strictEqual(hooks[0].current, false, '__akiraAuto must stay false until lesson is ready');
            assert.ok(calls.some(c => c[0] === 'P' && c[1] === 100));
            assert.ok(calls.some(c => c[0] === 'barDone' && c[1] === true));
            assert.ok(calls.some(c => c[0] === 'X' && c[1] === 42));
            assert.ok(calls.some(c => c[0] === 'xpDone' && c[1] === true));

            // 3. Ready state: auto-collects once and jumps bar + XP immediately on fresh Q ref
            calls.length = 0; rafCount = 0;
            box.Q.current = false;
            box.G = { id: 1 }; box.S = false; box.W = false;
            await runRenderAndEffects();
            assert.strictEqual(hooks[0].current, true, '__akiraAuto must latch true on auto-collect');
            assert.deepStrictEqual(calls.filter(c => c[0] === 'setItem'), [['setItem', 'returningFromCurriculumAutoWalk', 'true']]);
            assert.deepStrictEqual(calls.filter(c => c[0] === 'push'), [['push', '/home']]);
            assert.ok(calls.some(c => c[0] === 'P' && c[1] === 100));
            assert.ok(calls.some(c => c[0] === 'barDone' && c[1] === true));
            assert.ok(calls.some(c => c[0] === 'X' && c[1] === 42));
            assert.ok(calls.some(c => c[0] === 'xpDone' && c[1] === true));
            assert.strictEqual(rafCount, 0);

            // 4. Subsequent re-renders must NOT auto-collect a second time
            calls.length = 0;
            await runRenderAndEffects();
            assert.strictEqual(calls.filter(c => c[0] === 'setItem').length, 0, '__akiraAuto one-shot guard must prevent duplicate Collect XP');
            assert.strictEqual(calls.filter(c => c[0] === 'push').length, 0);
            """.trimIndent(),
        )
    }
}
