package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hot-path performance & allocation-hygiene verification tests for Rambler Bangla v39.0.0:
 * <ul>
 *   <li>Typing-path Binder IPC reduction (plain text {@code onSelectionUpdated} &le; 1 IPC).</li>
 *   <li>Immutable snapshot caching and write invalidation in {@link RamblerAtMentionStore} and
 *       {@link RamblerSwiftKeyShortcutsStore}.</li>
 *   <li>Multi-subclass handle caching (zero thrashing) and listener-invalidated toggle caching
 *       in {@link RamblerFlagRuntime}.</li>
 *   <li>Dynamic {@link RamblerDynamicConfig} binding and fail-closed behavior in
 *       {@link RamblerHiddenFlagOverrideRuntime}.</li>
 *   <li>240 Hz touch dispatch throughput (&lt; 150 ms best-of-3 under Robolectric for 2,000
 *       synthetic {@code ACTION_MOVE} events) in {@link RamblerRowSwipeRuntime}.</li>
 * </ul>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerHotPathPerformanceTest {

    private Application app;

    // Saved RamblerDynamicConfig defaults restored in tearDown.
    private boolean origFeatureAtMentions;
    private boolean origFeatureRowSwipe;
    private boolean origFeaturePersonalDict;
    private boolean origFeatureCursorEditing;
    private boolean origFeatureAppContext;
    private boolean origFeatureProductivity;
    private boolean origFeatureHiddenFlags;
    private String origFlagNameField;
    private String origFlagRecomputeMethod;
    private String origFlagNotifyMethod;
    private String origHiddenFactoryClass;
    private String origHiddenPriorityClass;
    private String origHiddenWriterFactoryMethod;
    private String origHiddenSetBoolMethod;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
        SharedPreferences defaultPrefs = RamblerEnhancementsSettings.defaultPreferencesOrNull(app);
        if (defaultPrefs != null) {
            defaultPrefs.edit().clear().commit();
        }

        origFeatureAtMentions = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        origFeatureRowSwipe = RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO;
        origFeaturePersonalDict = RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY;
        origFeatureCursorEditing = RamblerDynamicConfig.FEATURE_CURSOR_EDITING;
        origFeatureAppContext = RamblerDynamicConfig.FEATURE_APP_CONTEXT;
        origFeatureProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        origFeatureHiddenFlags = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
        origFlagNameField = RamblerDynamicConfig.FLAG_NAME_FIELD;
        origFlagRecomputeMethod = RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD;
        origFlagNotifyMethod = RamblerDynamicConfig.FLAG_NOTIFY_METHOD;
        origHiddenFactoryClass = RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS;
        origHiddenPriorityClass = RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS;
        origHiddenWriterFactoryMethod = RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD;
        origHiddenSetBoolMethod = RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD;

        resetAllRuntimes();
    }

    @After
    public void tearDown() {
        resetAllRuntimes();
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = origFeatureAtMentions;
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = origFeatureRowSwipe;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = origFeaturePersonalDict;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = origFeatureCursorEditing;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = origFeatureAppContext;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = origFeatureProductivity;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = origFeatureHiddenFlags;
        RamblerDynamicConfig.FLAG_NAME_FIELD = origFlagNameField;
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = origFlagRecomputeMethod;
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = origFlagNotifyMethod;
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = origHiddenFactoryClass;
        RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = origHiddenPriorityClass;
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = origHiddenWriterFactoryMethod;
        RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = origHiddenSetBoolMethod;
    }

    private static void resetAllRuntimes() {
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerFlagRuntime.resetForTesting();
        RamblerHiddenFlagOverrideRuntime.resetForTesting();
        RamblerRowSwipeRuntime.resetForTesting();
        FakeHiddenFlagFactory.reset();
    }

    // -------------------------------------------------------------------------
    // 1. Typing-path Binder IPC fast-path
    // -------------------------------------------------------------------------

    @Test
    public void plainTextSelectionUpdateUsesAtMostOneInputConnectionIpc() {
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerAtMentionStore.recordToken(app, "@alice", 1000L);
        RamblerAtMentionStore.recordToken(app, "@alex", 2000L);
        RamblerAtMentionStore.recordToken(app, "#bangla", 3000L);
        RamblerAtMentionStore.putSlashSnippet(app, "/sig", "Best regards", false);

        CountingInputConnection ic = new CountingInputConnection("hello world");
        FakeInputBundle bundle = new FakeInputBundle();
        FakeImeService ime = new FakeImeService(app, ic, standardEditor("com.whatsapp"), bundle);

        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.currentEditorInfo);
        ic.resetCounts();

        // Plain English text: must issue <= 1 InputConnection IPC (only getTextBeforeCursor, 0 getTextAfterCursor).
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 11, 11);
        assertEquals("Plain typing must make at most 1 InputConnection IPC", 1, ic.totalIpcCount());
        assertEquals(1, ic.beforeCalls);
        assertEquals(0, ic.afterCalls);
        assertEquals(0, bundle.updateCalls);

        // Plain Bengali text: still <= 1 IPC.
        ic.setText("\u0986\u09ae\u09bf \u09ac\u09be\u0982\u09b2\u09be \u09b2\u09bf\u0996\u099b\u09bf");
        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, ic.buffer.length(), ic.buffer.length());
        assertTrue("Bengali plain typing must make <= 1 IPC", ic.totalIpcCount() <= 1);
        assertEquals(0, ic.afterCalls);
        assertEquals(0, bundle.updateCalls);

        // Empty field with no pending token: still <= 1 IPC (no getTextAfterCursor needed).
        ic.setText("");
        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 0, 0);
        assertTrue("Empty field without pending token must make <= 1 IPC", ic.totalIpcCount() <= 1);
        assertEquals(0, ic.afterCalls);

        // Active @mention trigger: still activates strip cleanly AND still skips getTextAfterCursor when Shift is off!
        ic.setText("hi @al");
        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 6, 6);
        assertEquals(1, ic.beforeCalls);
        assertEquals(0, ic.afterCalls);
        assertEquals(1, bundle.updateCalls);
        assertTrue(bundle.lastHasCandidates);

        // Moving past trigger with a trailing space dismisses strip cleanly without extra after-cursor IPC.
        ic.setText("hi @al ");
        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 7, 7);
        assertEquals(1, ic.beforeCalls);
        assertEquals(0, ic.afterCalls);
        // Native strip update called with false when nativeSuggestionsActive was true, or no-op if already false.
        assertEquals(1, ic.totalIpcCount());

        // Verify trigger pre-filter invariants directly.
        assertFalse(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("hello world", false, false));
        assertFalse(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("hello ", false, false));
        assertFalse(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("\u09ac\u09be\u0982\u09b2\u09be", false, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("hi @al", false, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("hi #bn", false, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("run /s", false, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("user.n", false, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("ab", true, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("+88", false, true));

        // Bursty off-main-thread selection updates coalesce into a single main-thread refresh.
        ic.setText("plain burst text");
        ic.resetCounts();
        Thread burstThread = new Thread(() -> {
            for (int i = 0; i < 25; i++) {
                RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 16, 16);
            }
        });
        burstThread.start();
        try {
            burstThread.join(5000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Interrupted waiting for burst thread");
        }
        ShadowLooper.idleMainLooper();
        assertEquals("25 bursty background selection updates must coalesce to 1 IPC", 1, ic.totalIpcCount());
        assertEquals(0, ic.afterCalls);
    }

    // -------------------------------------------------------------------------
    // 2. Immutable cached snapshots in RamblerAtMentionStore & RamblerSwiftKeyShortcutsStore
    // -------------------------------------------------------------------------

    @Test
    public void atMentionAndSwiftKeyStoresCacheImmutableSnapshotsAndInvalidateOnWrite() {
        // RamblerAtMentionStore: repeated reads return the exact same immutable sorted snapshot.
        RamblerAtMentionStore.recordToken(app, "@alice", 1000L);
        RamblerAtMentionStore.recordToken(app, "@bob", 2000L);
        RamblerAtMentionStore.recordToken(app, "#bangla", 3000L);

        List<RamblerAtMentionStore.Entry> snap1 = RamblerAtMentionStore.readEntries(app);
        List<RamblerAtMentionStore.Entry> snap2 = RamblerAtMentionStore.readEntries(app);
        assertSame("Repeated readEntries must return exact cached snapshot", snap1, snap2);
        assertEquals(3, snap1.size());
        assertEquals("#bangla", snap1.get(0).token); // Most recent first

        try {
            snap1.add(new RamblerAtMentionStore.Entry("@mutated", 1, 9999L));
            fail("readEntries snapshot must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }

        // Write invalidates snapshot and yields a fresh sorted immutable snapshot.
        RamblerAtMentionStore.recordToken(app, "@charlie", 4000L);
        List<RamblerAtMentionStore.Entry> snap3 = RamblerAtMentionStore.readEntries(app);
        assertNotSame("Mutation must invalidate cached snapshot", snap1, snap3);
        assertEquals(4, snap3.size());
        assertEquals("@charlie", snap3.get(0).token);
        assertSame(snap3, RamblerAtMentionStore.readEntries(app));

        // Pinning invalidates snapshot and re-sorts pinned entry to index 0.
        assertTrue(RamblerAtMentionStore.setPinned(app, "@alice", true));
        List<RamblerAtMentionStore.Entry> snapPinned = RamblerAtMentionStore.readEntries(app);
        assertNotSame(snap3, snapPinned);
        assertEquals("@alice", snapPinned.get(0).token);
        assertTrue(snapPinned.get(0).pinned);

        // Forget & clear invalidate cleanly.
        assertTrue(RamblerAtMentionStore.forgetToken(app, "@bob"));
        List<RamblerAtMentionStore.Entry> snapAfterForget = RamblerAtMentionStore.readEntries(app);
        assertNotSame(snapPinned, snapAfterForget);
        assertEquals(3, snapAfterForget.size());

        RamblerAtMentionStore.clearAll(app);
        List<RamblerAtMentionStore.Entry> snapEmpty = RamblerAtMentionStore.readEntries(app);
        assertTrue(snapEmpty.isEmpty());
        assertSame(snapEmpty, RamblerAtMentionStore.readEntries(app));

        // RamblerSwiftKeyShortcutsStore: repeated reads return the exact same immutable snapshot.
        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!em", "alice@example.com"));
        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!addr", "Dhaka, Bangladesh"));

        List<RamblerSwiftKeyShortcutsStore.Shortcut> sc1 =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        List<RamblerSwiftKeyShortcutsStore.Shortcut> sc2 =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertSame("Repeated readShortcuts must return exact cached snapshot", sc1, sc2);
        assertEquals(2, sc1.size());

        try {
            sc1.clear();
            fail("readShortcuts snapshot must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }

        // Write, pin, remove, and clear invalidate snapshot.
        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!ph", "+8801712345678"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> sc3 =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(sc1, sc3);
        assertEquals(3, sc3.size());
        assertSame(sc3, RamblerSwiftKeyShortcutsStore.readShortcuts(app));

        assertTrue(RamblerSwiftKeyShortcutsStore.setPinned(app, "!em", true));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scPinned =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(sc3, scPinned);

        assertTrue(RamblerSwiftKeyShortcutsStore.removeShortcut(app, "!addr"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scRemoved =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(scPinned, scRemoved);
        assertEquals(2, scRemoved.size());

        RamblerSwiftKeyShortcutsStore.clearAll(app);
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scEmpty =
                RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertTrue(scEmpty.isEmpty());
        assertSame(scEmpty, RamblerSwiftKeyShortcutsStore.readShortcuts(app));
    }

    // -------------------------------------------------------------------------
    // 3. Multi-subclass FlagHandles cache (zero thrashing) & volatile toggle cache
    // -------------------------------------------------------------------------

    @Test
    public void flagRuntimeCachesMultipleDistinctSubclassesWithoutThrashing() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

        CountingPrefsContext countingCtx = new CountingPrefsContext(app);
        RamblerFlagRuntime.seedApplicationContext(countingCtx);

        Object[] distinctFlags = new Object[] {
            new FlagSubA(RamblerFlagRuntime.SEND_WORDS_FLAG),
            new FlagSubB(RamblerFlagRuntime.CURSOR_AWARENESS_FLAG),
            new FlagSubC(RamblerFlagRuntime.APP_CONTEXT_FLAG),
            new FlagSubD(RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG),
            new FlagSubE(RamblerFlagRuntime.QUICK_PASTE_DIRECT_CHIP_FLAG),
            new FlagSubF("unrelated_stock_flag_xyz"),
        };

        // Interleave 500 evaluations across all 6 distinct subclasses (3,000 total calls).
        for (int round = 0; round < 500; round++) {
            assertEquals(Boolean.TRUE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[0], Boolean.FALSE));
            assertEquals(Boolean.TRUE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[1], Boolean.FALSE));
            assertEquals(Boolean.TRUE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[2], Boolean.FALSE));
            assertEquals(Boolean.FALSE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[3], Boolean.FALSE));
            assertEquals(Boolean.TRUE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[4], Boolean.FALSE));
            assertEquals(Boolean.FALSE,
                    RamblerFlagRuntime.applyResolvedFlag(distinctFlags[5], Boolean.FALSE));
        }

        assertEquals(
                "All 6 distinct flag subclasses must remain cached concurrently",
                6,
                RamblerFlagRuntime.cachedHandleCountForTesting());
        assertEquals(
                "Zero handle cache thrashing across 3,000 interleaved flag evaluations",
                6L,
                RamblerFlagRuntime.handleResolutionCountForTesting());

        // Repeated toggle reads hit volatile cache without hitting SharedPreferences.
        countingCtx.resetPrefReads();
        for (int i = 0; i < 200; i++) {
            assertTrue(RamblerFlagRuntime.isUseDictionaryWordsEnabled());
            assertTrue(RamblerFlagRuntime.isCursorEditingEnabled());
            assertTrue(RamblerFlagRuntime.isAppContextEnabled());
        }
        assertEquals(
                "Warm toggle reads must hit volatile cache with 0 SharedPreferences reads",
                0,
                countingCtx.prefReads.get());

        // Mutating SharedPreferences immediately invalidates the volatile cache via listener.
        SharedPreferences defaultPrefs =
                RamblerEnhancementsSettings.defaultPreferencesOrNull(countingCtx);
        defaultPrefs.edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, false)
                .commit();
        assertFalse(RamblerFlagRuntime.isUseDictionaryWordsEnabled());
        assertTrue("Invalidated toggle must re-read SharedPreferences once", countingCtx.prefReads.get() > 0);
        countingCtx.resetPrefReads();
        for (int i = 0; i < 100; i++) {
            assertFalse(RamblerFlagRuntime.isUseDictionaryWordsEnabled());
        }
        assertEquals("Re-cached toggle must stay at 0 SharedPreferences reads", 0, countingCtx.prefReads.get());

        // resetForTesting clears all handle & toggle caches cleanly.
        RamblerFlagRuntime.resetForTesting();
        assertEquals(0, RamblerFlagRuntime.cachedHandleCountForTesting());
        assertEquals(0L, RamblerFlagRuntime.handleResolutionCountForTesting());
    }

    // -------------------------------------------------------------------------
    // 4. Dynamic hidden flag OVERRIDE symbols & fail-closed behavior
    // -------------------------------------------------------------------------

    @Test
    public void hiddenFlagOverrideHonorsDynamicConfigAndFailsClosedWhenEmpty() {
        assertEquals("okf", RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS);
        assertEquals("olk", RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS);
        assertEquals("g", RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD);
        assertEquals("e", RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD);

        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = FakeHiddenFlagFactory.class.getName();
        RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = FakeFlagPriority.class.getName();
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = "openWriter";
        RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = "writeBool";

        assertTrue(RamblerHiddenFlagOverrideRuntime.applyOverride("test_dynamic_flag_a", true));
        assertTrue(RamblerHiddenFlagOverrideRuntime.applyOverride("test_dynamic_flag_b", false));
        assertEquals(Boolean.TRUE, FakeHiddenFlagFactory.WRITTEN.get("test_dynamic_flag_a"));
        assertEquals(Boolean.FALSE, FakeHiddenFlagFactory.WRITTEN.get("test_dynamic_flag_b"));
        assertEquals(FakeFlagPriority.OVERRIDE, FakeHiddenFlagFactory.lastPriority);

        // Fail closed cleanly when patch-time resolution left bindings empty.
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = "";
        assertFalse(RamblerHiddenFlagOverrideRuntime.applyOverride("test_dynamic_flag_c", true));
        assertFalse(FakeHiddenFlagFactory.WRITTEN.containsKey("test_dynamic_flag_c"));
    }

    // -------------------------------------------------------------------------
    // 5. Row-swipe 240 Hz touch pipeline throughput (< 150 ms best-of-3 under Robolectric)
    // -------------------------------------------------------------------------

    @Test
    public void rowSwipeTouchDispatchHandles2000ActionMoveEventsWithinFrameBudget() {
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = true;
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(
                app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(
                app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);

        FrameLayout kb = new FrameLayout(app);
        kb.layout(0, 0, 800, 400);

        LinearLayout row2 = new LinearLayout(app);
        row2.layout(0, 100, 800, 200);
        FrameLayout keyC04 = new FrameLayout(app);
        keyC04.setId(2002);
        keyC04.layout(240, 0, 320, 100);
        row2.addView(keyC04);
        kb.addView(row2);

        RamblerRowSwipeRuntime.seedKeyNameForTesting(2002, "C04");

        // Disallowed surface class is rejected and cached by Class<?>.
        FakeWidgetSoftKeyboardView disallowed = new FakeWidgetSoftKeyboardView(app);
        long t0 = SystemClock.uptimeMillis();
        MotionEvent disallowedDown = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 10f, 10f, 0);
        try {
            assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(disallowed, disallowedDown));
        } finally {
            disallowedDown.recycle();
        }

        // Start a tracking gesture on Row 2 (C04) and enter active HOLD state (past slop, below trigger).
        MotionEvent down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f, 0);
        MotionEvent[] ring = new MotionEvent[16];
        for (int i = 0; i < ring.length; i++) {
            // Horizontal dx = -22..-25 px (> touchSlop=8, < trigger=92 px), elapsed 10..160 ms -> HOLD.
            ring[i] = MotionEvent.obtain(
                    t0, t0 + 10L + (i * 10L), MotionEvent.ACTION_MOVE,
                    258f - (i & 3), 150f, 0);
        }
        try {
            assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, down));

            // Warm up JIT + Robolectric shadow call sites + ViewConfiguration/Class caches.
            for (int i = 0; i < 1000; i++) {
                assertTrue(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, ring[i & 15]));
            }

            // Take best-of-3 batches of 2,000 events so a single GC pause or parallel CI CPU
            // preemption during Gradle dex/lint tasks does not cause wall-clock flakes, while
            // genuine hot-path regressions stay slow across all 3 batches.
            double bestElapsedMs = Double.MAX_VALUE;
            for (int batch = 0; batch < 3; batch++) {
                long startNs = System.nanoTime();
                int heldCount = 0;
                for (int i = 0; i < 2000; i++) {
                    if (RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, ring[i & 15])) {
                        heldCount++;
                    }
                }
                long elapsedNs = System.nanoTime() - startNs;
                double elapsedMs = elapsedNs / 1_000_000.0;
                assertEquals("All 2,000 active HOLD moves must be handled", 2000, heldCount);
                if (elapsedMs < bestElapsedMs) {
                    bestElapsedMs = elapsedMs;
                }
            }

            assertTrue(
                    "Expected best-of-3 2,000 ACTION_MOVE dispatches in < 150 ms (< 0.075 ms/event), best was "
                            + bestElapsedMs + " ms",
                    bestElapsedMs < 150.0);
        } finally {
            down.recycle();
            for (MotionEvent ev : ring) {
                if (ev != null) {
                    ev.recycle();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Test doubles
    // -------------------------------------------------------------------------

    private static EditorInfo standardEditor(String pkg) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.inputType = InputType.TYPE_CLASS_TEXT;
        return info;
    }

    private static final class CountingInputConnection extends BaseInputConnection {
        final StringBuilder buffer;
        int beforeCalls;
        int afterCalls;

        CountingInputConnection(String initial) {
            super(new View(RuntimeEnvironment.getApplication()), true);
            this.buffer = new StringBuilder(initial);
        }

        void setText(String text) {
            buffer.setLength(0);
            buffer.append(text);
        }

        void resetCounts() {
            beforeCalls = 0;
            afterCalls = 0;
        }

        int totalIpcCount() {
            return beforeCalls + afterCalls;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            beforeCalls++;
            int len = buffer.length();
            int start = Math.max(0, len - Math.max(0, n));
            return buffer.substring(start, len);
        }

        @Override
        public CharSequence getTextAfterCursor(int n, int flags) {
            afterCalls++;
            return "";
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeInputBundle {
        int updateCalls;
        boolean lastHasCandidates;

        public void K(boolean hasCandidates) {
            updateCalls++;
            lastHasCandidates = hasCandidates;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeImeService extends InputMethodService {
        final InputConnection currentInputConnection;
        final EditorInfo currentEditorInfo;
        final FakeInputBundle bundle;

        FakeImeService(
                Context base,
                InputConnection ic,
                EditorInfo info,
                FakeInputBundle bundle) {
            attachBaseContext(base);
            this.currentInputConnection = ic;
            this.currentEditorInfo = info;
            this.bundle = bundle;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return currentInputConnection;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentEditorInfo;
        }

        public FakeInputBundle ah() {
            return bundle;
        }
    }

    @SuppressWarnings("unused")
    private static class BaseFakeFlag {
        final String flagName;

        BaseFakeFlag(String flagName) {
            this.flagName = flagName;
        }

        boolean recompute() {
            return false;
        }

        void notifyListeners() {
        }
    }

    private static final class FlagSubA extends BaseFakeFlag {
        FlagSubA(String name) {
            super(name);
        }
    }

    private static final class FlagSubB extends BaseFakeFlag {
        FlagSubB(String name) {
            super(name);
        }
    }

    private static final class FlagSubC extends BaseFakeFlag {
        FlagSubC(String name) {
            super(name);
        }
    }

    private static final class FlagSubD extends BaseFakeFlag {
        final String flagName;

        FlagSubD(String name) {
            super(name);
            this.flagName = name;
        }
    }

    private static final class FlagSubE extends BaseFakeFlag {
        final String flagName;

        FlagSubE(String name) {
            super(name);
            this.flagName = name;
        }
    }

    private static final class FlagSubF extends BaseFakeFlag {
        final String flagName;

        FlagSubF(String name) {
            super(name);
            this.flagName = name;
        }
    }

    private static final class CountingPrefsContext extends ContextWrapper {
        final AtomicInteger prefReads = new AtomicInteger(0);
        private final Map<String, SharedPreferences> wrappers =
                new HashMap<String, SharedPreferences>();

        CountingPrefsContext(Context base) {
            super(base);
        }

        void resetPrefReads() {
            prefReads.set(0);
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public synchronized SharedPreferences getSharedPreferences(String name, int mode) {
            SharedPreferences existing = wrappers.get(name);
            if (existing != null) {
                return existing;
            }
            SharedPreferences delegate = super.getSharedPreferences(name, mode);
            SharedPreferences wrapped = new CountingSharedPreferences(delegate, prefReads);
            wrappers.put(name, wrapped);
            return wrapped;
        }
    }

    private static final class CountingSharedPreferences implements SharedPreferences {
        private final SharedPreferences delegate;
        private final AtomicInteger prefReads;

        CountingSharedPreferences(SharedPreferences delegate, AtomicInteger prefReads) {
            this.delegate = delegate;
            this.prefReads = prefReads;
        }

        @Override
        public Map<String, ?> getAll() {
            return delegate.getAll();
        }

        @Override
        public String getString(String key, String defValue) {
            return delegate.getString(key, defValue);
        }

        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            return delegate.getStringSet(key, defValues);
        }

        @Override
        public int getInt(String key, int defValue) {
            return delegate.getInt(key, defValue);
        }

        @Override
        public long getLong(String key, long defValue) {
            return delegate.getLong(key, defValue);
        }

        @Override
        public float getFloat(String key, float defValue) {
            return delegate.getFloat(key, defValue);
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            prefReads.incrementAndGet();
            return delegate.getBoolean(key, defValue);
        }

        @Override
        public boolean contains(String key) {
            prefReads.incrementAndGet();
            return delegate.contains(key);
        }

        @Override
        public Editor edit() {
            return delegate.edit();
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
            delegate.registerOnSharedPreferenceChangeListener(listener);
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
            delegate.unregisterOnSharedPreferenceChangeListener(listener);
        }
    }

    public enum FakeFlagPriority {
        DEFAULT,
        OVERRIDE
    }

    @SuppressWarnings("unused")
    public static final class FakeHiddenFlagWriter {
        public void writeBool(String name, boolean value) {
            FakeHiddenFlagFactory.WRITTEN.put(name, Boolean.valueOf(value));
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeHiddenFlagFactory {
        static final Map<String, Boolean> WRITTEN = new HashMap<String, Boolean>();
        static FakeFlagPriority lastPriority;

        static void reset() {
            WRITTEN.clear();
            lastPriority = null;
        }

        static FakeHiddenFlagWriter openWriter(FakeFlagPriority priority) {
            lastPriority = priority;
            return new FakeHiddenFlagWriter();
        }
    }

    private static final class FakeWidgetSoftKeyboardView extends FrameLayout {
        FakeWidgetSoftKeyboardView(Context context) {
            super(context);
        }
    }
}
