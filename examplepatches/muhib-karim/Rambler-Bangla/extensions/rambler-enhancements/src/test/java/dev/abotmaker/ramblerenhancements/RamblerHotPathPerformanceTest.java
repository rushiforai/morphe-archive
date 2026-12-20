package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerHotPathPerformanceTest {
    private Application app;

    @Before public void setUp() { app = RuntimeEnvironment.getApplication(); resetAllRuntimes(app); FakeHiddenFlagFactory.reset(); }
    @After public void tearDown() { resetAllRuntimes(app); FakeHiddenFlagFactory.reset(); }

    @Test
    public void plainTextSelectionUpdateUsesAtMostOneInputConnectionIpc() {
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerAtMentionStore.recordToken(app, "@alice", 1000L);
        RamblerAtMentionStore.recordToken(app, "@alex", 2000L);
        RamblerAtMentionStore.recordToken(app, "#bangla", 3000L);
        RamblerAtMentionStore.putSlashSnippet(app, "/sig", "Best regards", false);

        RecInputConn ic = new RecInputConn(new View(app), "hello world");
        FakeInputBundle bundle = new FakeInputBundle();
        FakePerfIme ime = new FakePerfIme(app, ic, textEditor("com.whatsapp"), bundle);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.currentEditorInfo);

        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 11, 11);
        assertEquals(1, ic.totalIpcCount()); assertEquals(1, ic.beforeCalls); assertEquals(0, ic.afterCalls); assertEquals(0, bundle.updateCalls);

        ic.setText("\u0986\u09ae\u09bf \u09ac\u09be\u0982\u09b2\u09be \u09b2\u09bf\u0996\u099b\u09bf");
        ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, ic.getText().length(), ic.getText().length());
        assertTrue(ic.totalIpcCount() <= 1 && ic.afterCalls == 0 && bundle.updateCalls == 0);

        ic.setText(""); ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 0, 0);
        assertTrue(ic.totalIpcCount() <= 1 && ic.afterCalls == 0);

        ic.setText("hi @al"); ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 6, 6);
        assertEquals(1, ic.beforeCalls); assertEquals(0, ic.afterCalls); assertEquals(1, bundle.updateCalls); assertTrue(bundle.lastHasCandidates);

        ic.setText("hi @al "); ic.resetCounts();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 7, 7);
        assertEquals(1, ic.beforeCalls); assertEquals(0, ic.afterCalls); assertEquals(1, ic.totalIpcCount());

        for (String s : new String[]{"hello world", "hello ", "\u09ac\u09be\u0982\u09b2\u09be"}) {
            assertFalse(RamblerAtMentionStripRuntime.hasPotentialStripTrigger(s, false, false));
        }
        for (String s : new String[]{"hi @al", "hi #bn", "run /s", "user.n"}) {
            assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger(s, false, false));
        }
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("ab", true, false));
        assertTrue(RamblerAtMentionStripRuntime.hasPotentialStripTrigger("+88", false, true));

        ic.setText("plain burst text"); ic.resetCounts();
        Thread t = new Thread(() -> { for (int i = 0; i < 25; i++) RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 16, 16); });
        t.start();
        try { t.join(5000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); fail("Interrupted"); }
        idle();
        assertEquals(1, ic.totalIpcCount()); assertEquals(0, ic.afterCalls);
    }

    @Test
    public void atMentionAndSwiftKeyStoresCacheImmutableSnapshotsAndInvalidateOnWrite() {
        RamblerAtMentionStore.recordToken(app, "@alice", 1000L);
        RamblerAtMentionStore.recordToken(app, "@bob", 2000L);
        RamblerAtMentionStore.recordToken(app, "#bangla", 3000L);

        List<RamblerAtMentionStore.Entry> snap1 = RamblerAtMentionStore.readEntries(app);
        assertSame(snap1, RamblerAtMentionStore.readEntries(app));
        assertEquals(3, snap1.size()); assertEquals("#bangla", snap1.get(0).token);
        assertThrows(UnsupportedOperationException.class, () -> snap1.add(new RamblerAtMentionStore.Entry("@mutated", 1, 9999L)));

        RamblerAtMentionStore.recordToken(app, "@charlie", 4000L);
        List<RamblerAtMentionStore.Entry> snap3 = RamblerAtMentionStore.readEntries(app);
        assertNotSame(snap1, snap3); assertEquals(4, snap3.size()); assertEquals("@charlie", snap3.get(0).token);
        assertSame(snap3, RamblerAtMentionStore.readEntries(app));

        assertTrue(RamblerAtMentionStore.setPinned(app, "@alice", true));
        List<RamblerAtMentionStore.Entry> snapPinned = RamblerAtMentionStore.readEntries(app);
        assertNotSame(snap3, snapPinned); assertEquals("@alice", snapPinned.get(0).token); assertTrue(snapPinned.get(0).pinned);

        assertTrue(RamblerAtMentionStore.forgetToken(app, "@bob"));
        List<RamblerAtMentionStore.Entry> snapForget = RamblerAtMentionStore.readEntries(app);
        assertNotSame(snapPinned, snapForget); assertEquals(3, snapForget.size());

        RamblerAtMentionStore.clearAll(app);
        List<RamblerAtMentionStore.Entry> snapEmpty = RamblerAtMentionStore.readEntries(app);
        assertTrue(snapEmpty.isEmpty()); assertSame(snapEmpty, RamblerAtMentionStore.readEntries(app));

        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!em", "alice@example.com"));
        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!addr", "Dhaka, Bangladesh"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> sc1 = RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertSame(sc1, RamblerSwiftKeyShortcutsStore.readShortcuts(app)); assertEquals(2, sc1.size());
        assertThrows(UnsupportedOperationException.class, sc1::clear);

        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "!ph", "+8801712345678"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> sc3 = RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(sc1, sc3); assertEquals(3, sc3.size()); assertSame(sc3, RamblerSwiftKeyShortcutsStore.readShortcuts(app));

        assertTrue(RamblerSwiftKeyShortcutsStore.setPinned(app, "!em", true));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scPin = RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(sc3, scPin);
        assertTrue(RamblerSwiftKeyShortcutsStore.removeShortcut(app, "!addr"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scRem = RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertNotSame(scPin, scRem); assertEquals(2, scRem.size());

        RamblerSwiftKeyShortcutsStore.clearAll(app);
        List<RamblerSwiftKeyShortcutsStore.Shortcut> scEmpty = RamblerSwiftKeyShortcutsStore.readShortcuts(app);
        assertTrue(scEmpty.isEmpty()); assertSame(scEmpty, RamblerSwiftKeyShortcutsStore.readShortcuts(app));
    }

    @Test
    public void flagRuntimeCachesMultipleDistinctSubclassesWithoutThrashing() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        setupOkiFlagFields();

        CountingPrefsContext cCtx = new CountingPrefsContext(app);
        RamblerFlagRuntime.seedApplicationContext(cCtx);
        Object[] flags = {new FlagSubA(RamblerFlagRuntime.SEND_WORDS_FLAG), new FlagSubB(RamblerFlagRuntime.CURSOR_AWARENESS_FLAG),
                new FlagSubC(RamblerFlagRuntime.APP_CONTEXT_FLAG), new FlagSubD(RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG),
                new FlagSubE(RamblerFlagRuntime.QUICK_PASTE_DIRECT_CHIP_FLAG), new FlagSubF("unrelated_stock_flag_xyz")};
        boolean[] expected = {true, true, true, false, true, false};
        for (int r = 0; r < 500; r++) {
            for (int i = 0; i < flags.length; i++) assertEquals(expected[i], RamblerFlagRuntime.applyResolvedFlag(flags[i], Boolean.FALSE));
        }
        assertEquals(6, RamblerFlagRuntime.cachedHandleCountForTesting());
        assertEquals(6L, RamblerFlagRuntime.handleResolutionCountForTesting());

        cCtx.prefReads.set(0);
        for (int i = 0; i < 200; i++) {
            assertTrue(RamblerFlagRuntime.isUseDictionaryWordsEnabled() && RamblerFlagRuntime.isCursorEditingEnabled() && RamblerFlagRuntime.isAppContextEnabled());
        }
        assertEquals(0, cCtx.prefReads.get());

        RamblerEnhancementsSettings.defaultPreferencesOrNull(cCtx).edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, false).commit();
        assertFalse(RamblerFlagRuntime.isUseDictionaryWordsEnabled());
        assertTrue(cCtx.prefReads.get() > 0);
        cCtx.prefReads.set(0);
        for (int i = 0; i < 100; i++) assertFalse(RamblerFlagRuntime.isUseDictionaryWordsEnabled());
        assertEquals(0, cCtx.prefReads.get());

        RamblerFlagRuntime.resetForTesting();
        assertEquals(0, RamblerFlagRuntime.cachedHandleCountForTesting());
        assertEquals(0L, RamblerFlagRuntime.handleResolutionCountForTesting());
    }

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

        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = "";
        assertFalse(RamblerHiddenFlagOverrideRuntime.applyOverride("test_dynamic_flag_c", true));
        assertFalse(FakeHiddenFlagFactory.WRITTEN.containsKey("test_dynamic_flag_c"));
    }

    @Test
    public void rowSwipeTouchDispatchHandles2000ActionMoveEventsWithinFrameBudget() {
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = true;
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);

        FrameLayout kb = new FrameLayout(app); kb.layout(0, 0, 800, 400);
        LinearLayout row2 = new LinearLayout(app); row2.layout(0, 100, 800, 200);
        FrameLayout keyC04 = new FrameLayout(app); keyC04.setId(2002); keyC04.layout(240, 0, 320, 100);
        row2.addView(keyC04); kb.addView(row2);
        RamblerRowSwipeRuntime.seedKeyNameForTesting(2002, "C04");

        FakeWidgetSoftKeyboardView disallowed = new FakeWidgetSoftKeyboardView(app);
        long t0 = SystemClock.uptimeMillis();
        MotionEvent disDown = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 10f, 10f, 0);
        try { assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(disallowed, disDown)); } finally { disDown.recycle(); }

        MotionEvent down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f, 0);
        MotionEvent[] ring = new MotionEvent[16];
        for (int i = 0; i < ring.length; i++) ring[i] = MotionEvent.obtain(t0, t0 + 10L + (i * 10L), MotionEvent.ACTION_MOVE, 258f - (i & 3), 150f, 0);
        try {
            assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, down));
            for (int i = 0; i < 1000; i++) assertTrue(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, ring[i & 15]));
            double bestMs = Double.MAX_VALUE;
            for (int b = 0; b < 3; b++) {
                long s = System.nanoTime(); int held = 0;
                for (int i = 0; i < 2000; i++) if (RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, ring[i & 15])) held++;
                double ms = (System.nanoTime() - s) / 1_000_000.0;
                assertEquals(2000, held);
                if (ms < bestMs) bestMs = ms;
            }
            assertTrue("Expected < 150ms, best=" + bestMs, bestMs < 150.0);
        } finally { down.recycle(); for (MotionEvent ev : ring) if (ev != null) ev.recycle(); }
    }

    @SuppressWarnings("unused") public static final class FakeInputBundle {
        int updateCalls; boolean lastHasCandidates;
        public void K(boolean has) { updateCalls++; lastHasCandidates = has; }
    }
    @SuppressWarnings("unused") public static final class FakePerfIme extends InputMethodService {
        final InputConnection currentInputConnection; final EditorInfo currentEditorInfo; final FakeInputBundle bundle;
        FakePerfIme(Context b, InputConnection ic, EditorInfo ei, FakeInputBundle bn) {
            attachBaseContext(b); currentInputConnection = ic; currentEditorInfo = ei; bundle = bn;
        }
        @Override public InputConnection getCurrentInputConnection() { return currentInputConnection; }
        @Override public EditorInfo getCurrentInputEditorInfo() { return currentEditorInfo; }
        public FakeInputBundle ah() { return bundle; }
    }
    @SuppressWarnings("unused") private static class BaseFakeFlag { final String flagName; BaseFakeFlag(String n) { flagName = n; } boolean recompute() { return false; } void notifyListeners() {} }
    private static final class FlagSubA extends BaseFakeFlag { FlagSubA(String n) { super(n); } }
    private static final class FlagSubB extends BaseFakeFlag { FlagSubB(String n) { super(n); } }
    private static final class FlagSubC extends BaseFakeFlag { FlagSubC(String n) { super(n); } }
    @SuppressWarnings("unused") private static final class FlagSubD extends BaseFakeFlag { final String flagName; FlagSubD(String n) { super(n); flagName = n; } }
    @SuppressWarnings("unused") private static final class FlagSubE extends BaseFakeFlag { final String flagName; FlagSubE(String n) { super(n); flagName = n; } }
    @SuppressWarnings("unused") private static final class FlagSubF extends BaseFakeFlag { final String flagName; FlagSubF(String n) { super(n); flagName = n; } }

    private static final class CountingPrefsContext extends ContextWrapper {
        final AtomicInteger prefReads = new AtomicInteger(0);
        private final Map<String, SharedPreferences> wrappers = new HashMap<>();
        CountingPrefsContext(Context base) { super(base); }
        @Override public Context getApplicationContext() { return this; }
        @Override public synchronized SharedPreferences getSharedPreferences(String n, int m) {
            return wrappers.computeIfAbsent(n, k -> {
                SharedPreferences del = super.getSharedPreferences(k, m);
                return (SharedPreferences) java.lang.reflect.Proxy.newProxyInstance(
                        SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (p, method, args) -> {
                            String mn = method.getName();
                            if ("getBoolean".equals(mn) || "contains".equals(mn)) prefReads.incrementAndGet();
                            return method.invoke(del, args);
                        });
            });
        }
    }
    public enum FakeFlagPriority { DEFAULT, OVERRIDE }
    @SuppressWarnings("unused") public static final class FakeHiddenFlagWriter { public void writeBool(String n, boolean v) { FakeHiddenFlagFactory.WRITTEN.put(n, v); } }
    @SuppressWarnings("unused") public static final class FakeHiddenFlagFactory {
        static final Map<String, Boolean> WRITTEN = new HashMap<>(); static FakeFlagPriority lastPriority;
        static void reset() { WRITTEN.clear(); lastPriority = null; }
        static FakeHiddenFlagWriter openWriter(FakeFlagPriority p) { lastPriority = p; return new FakeHiddenFlagWriter(); }
    }
    private static final class FakeWidgetSoftKeyboardView extends FrameLayout { FakeWidgetSoftKeyboardView(Context c) { super(c); } }
}
