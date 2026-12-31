package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.os.SystemClock;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.*;

import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerRowSwipeTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        RamblerRowSwipeRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = true;
        RamblerDynamicConfig.UNDO_EXTENSION_CLASS = FakeUndoExtension.class.getName();
        RamblerDynamicConfig.UNDO_EXTENSION_STACK_FIELD = "stack";
        RamblerDynamicConfig.UNDO_EXTENSION_SUSPENDED_FIELD = "suspended";
        RamblerDynamicConfig.UNDO_EXTENSION_STEP_METHOD = "step";
        RamblerDynamicConfig.UNDO_STACK_GET_RANGE_METHOD = "getRange";
        RamblerDynamicConfig.UNDO_RANGE_OLDER_FIELD = "olderChunks";
        RamblerDynamicConfig.UNDO_RANGE_NEWER_FIELD = "newerChunks";
        RamblerDynamicConfig.UNDO_RANGE_CURRENT_ID_FIELD = "currentChunkId";
    }

    @After
    public void tearDown() { RamblerRowSwipeRuntime.resetForTesting(); }

    private static EditorInfo standardEditor(String pkg, int fieldId) {
        EditorInfo info = RamblerTestFixtures.editor(pkg, InputType.TYPE_CLASS_TEXT, 0);
        info.fieldId = fieldId;
        return info;
    }

    private static View hostView(Context ctx, RecInputConn ic, EditorInfo info) {
        return new View(new FakeImeService(ctx, ic, info));
    }

    private static RecordingKeyboardView buildKeyboardWithC04(Context ctx) {
        RecordingKeyboardView kb = new RecordingKeyboardView(ctx); kb.layout(0, 0, 800, 400);
        LinearLayout row2 = new LinearLayout(ctx); row2.layout(0, 100, 800, 200);
        FrameLayout keyC04 = new FrameLayout(ctx); keyC04.setId(2002); keyC04.layout(240, 0, 320, 100);
        row2.addView(keyC04); kb.addView(row2);
        RamblerRowSwipeRuntime.seedKeyNameForTesting(2002, "C04");
        return kb;
    }

    private static boolean touch(View v, long d, long e, int a, float x, float y) {
        MotionEvent ev = MotionEvent.obtain(d, e, a, x, y, 0);
        try { return RamblerRowSwipeRuntime.onKeyboardTouchEvent(v, ev); } finally { ev.recycle(); }
    }

    @Test
    public void gestureTriggersLeftAndRightOnCleanHorizontalFlick() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        g.begin(0, 300f, 500f, 1000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 290f, 502f, 1020L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 260f, 504f, 1040L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT, g.onMove(0, 200f, 506f, 1080L, 2f, 16f, 300L));
        assertTrue(g.isConsumed());
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 100f, 508f, 1120L, 2f, 16f, 300L));

        g.begin(0, 100f, 500f, 2000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 140f, 502f, 2040L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT, g.onMove(0, 200f, 505f, 2080L, 2f, 16f, 300L));
    }

    @Test
    public void spacebarSwipeNeedsEightyPercentWidthAndCommitsOnRelease() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        g.beginSpacebar(0, 100f, 500f, 1000L, 600f, 100f, true);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 300f, 500f, 1040L, 2f, 16f, 300L));
        assertFalse(g.isSpacebarSwipeReady());
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 600f, 500f, 1080L, 2f, 16f, 300L));
        assertTrue(g.isSpacebarSwipeReady());
        assertEquals(1, g.spacebarSwipeDirection());

        g.beginSpacebar(0, 500f, 500f, 2000L, 600f, 100f, true);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 480f, 500f, 2050L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 0f, 500f, 3400L, 2f, 16f, 300L));
        assertTrue(g.isSpacebarSwipeReady());
        assertEquals(-1, g.spacebarSwipeDirection());
    }

    @Test
    public void spacebarSwipeRidmikCancelsWhenSlidBackBelowThresholdBeforeRelease() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        g.beginSpacebar(0, 100f, 500f, 1000L, 600f, 100f, true);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 600f, 500f, 1080L, 2f, 16f, 300L));
        assertTrue(g.isSpacebarSwipeReady());
        // Slide back below 80% (480px) before finger-up: stays swallowed (no space insert) but cancels switch.
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 400f, 500f, 1140L, 2f, 16f, 300L));
        assertTrue(g.isConsumed());
        assertFalse(g.isSpacebarSwipeReady());
        // Sliding back past 80% re-arms the switch cleanly.
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED, g.onMove(0, 590f, 500f, 1200L, 2f, 16f, 300L));
        assertTrue(g.isSpacebarSwipeReady());
        assertEquals(1, g.spacebarSwipeDirection());
    }

    @Test
    public void spacebarSwipeQuickModeTriggersAt28dpImmediatelyAndRejectsSlowDrags() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        g.beginSpacebar(0, 100f, 500f, 1000L, 600f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 112f, 500f, 1020L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 140f, 500f, 1040L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT, g.onMove(0, 160f, 500f, 1060L, 2f, 16f, 300L));
        assertTrue(g.isConsumed());

        g.beginSpacebar(0, 100f, 500f, 2000L, 600f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 130f, 500f, 2100L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 140f, 500f, 2500L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 170f, 500f, 2700L, 2f, 16f, 300L));
        assertTrue(g.isDisqualified());
    }

    @Test
    public void gestureDisqualifiesVerticalDiagonalLongPressAndSlowDrag() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        g.begin(0, 200f, 500f, 1000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 230f, 470f, 1030L, 2f, 16f, 300L));
        assertTrue(g.isDisqualified());
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 400f, 470f, 1090L, 2f, 16f, 300L));

        g.begin(0, 200f, 500f, 2000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 204f, 502f, 2320L, 2f, 16f, 300L));
        assertTrue(g.isDisqualified());
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 350f, 502f, 2380L, 2f, 16f, 300L));

        g.begin(0, 200f, 500f, 3000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD, g.onMove(0, 240f, 500f, 3060L, 2f, 16f, 300L));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH, g.onMove(0, 320f, 500f, 3700L, 2f, 16f, 300L));
        assertTrue(g.isDisqualified());
    }

    @Test
    public void classifiesOnlyRow2AndRow3KeysAndExcludesTopShiftBackspaceSpace() {
        for (String k : new String[]{"C01", "C09", "C13"}) assertEquals(RamblerRowSwipeRuntime.ROW_2, RamblerRowSwipeRuntime.classifyKeyName(k));
        for (String k : new String[]{"B00", "B01", "B07", "B12"}) assertEquals(RamblerRowSwipeRuntime.ROW_3, RamblerRowSwipeRuntime.classifyKeyName(k));
        for (String k : new String[]{"D01", "E01", "F01", "A01", "C00", "C14", "B13", "key_pos_shift", "key_pos_del", "key_pos_number_line1_1", null, ""})
            assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName(k));
        assertEquals(RamblerRowSwipeRuntime.ROW_SPACEBAR, RamblerRowSwipeRuntime.classifyKeyName("key_pos_space"));
        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_SPACEBAR, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));
    }

    @Test
    public void activeRowPreferenceFiltersRow2AndRow3Accurately() {
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY));
        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY));
        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));
    }

    @Test
    public void computePreviousWordDeleteLengthHandlesEnglishBanglaConjunctsAndPunctuation() {
        assertEquals(6, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("hello world "));
        assertEquals(5, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("I don't"));
        assertEquals("বাংলাদেশ ".length(), RamblerRowSwipeRuntime.computePreviousWordDeleteLength("আমি বাংলাদেশ "));
        assertEquals("হ্যাঁ".length(), RamblerRowSwipeRuntime.computePreviousWordDeleteLength("বলো হ্যাঁ"));
        assertEquals("। ".length(), RamblerRowSwipeRuntime.computePreviousWordDeleteLength("ভালো। "));
        assertEquals(1, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("line1\n"));
        assertEquals(2, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("line1\r\n"));
        String fam = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66";
        assertEquals(fam.length(), RamblerRowSwipeRuntime.computePreviousWordDeleteLength("hi " + fam));
        assertEquals(0, RamblerRowSwipeRuntime.computePreviousWordDeleteLength(""));
        assertEquals(0, RamblerRowSwipeRuntime.computePreviousWordDeleteLength(null));
    }

    @Test
    public void undoAndRedoUseGboardNativeUndoExtensionFirstAndFallBackToEditorAction() {
        FakeUndoExtension undoExt = new FakeUndoExtension(2, 0);
        RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);
        RecInputConn ic = new RecInputConn(new View(app), "hello world");
        View hv = hostView(app, ic, standardEditor("com.whatsapp", 1));

        assertTrue(RamblerRowSwipeRuntime.performUndo(hv));
        assertEquals(Arrays.asList(-1), undoExt.stepDeltas); assertTrue(ic.contextMenuActions.isEmpty());
        assertTrue(RamblerRowSwipeRuntime.performRedo(hv));
        assertEquals(Arrays.asList(-1, 1), undoExt.stepDeltas); assertTrue(ic.contextMenuActions.isEmpty());

        undoExt.stack.olderChunks = 0; undoExt.stack.newerChunks = 0;
        assertTrue(RamblerRowSwipeRuntime.performUndo(hv));
        assertEquals(Arrays.asList(android.R.id.undo), ic.contextMenuActions);
        assertTrue(RamblerRowSwipeRuntime.performRedo(hv));
        assertEquals(Arrays.asList(android.R.id.undo, android.R.id.redo), ic.contextMenuActions);

        undoExt.stack.olderChunks = 3; undoExt.suspended = true;
        int prev = undoExt.stepDeltas.size();
        assertTrue(RamblerRowSwipeRuntime.performUndo(hv));
        assertEquals(prev, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(android.R.id.undo), ic.contextMenuActions.get(2));
    }

    @Test
    public void deleteWordModeDeletesBanglaWordRestoresOnSwipeRightAndClearsOnEditorChange() {
        RecInputConn ic = new RecInputConn(new View(app), "আমি বাংলাদেশ ");
        FakeImeService ime = new FakeImeService(app, ic, standardEditor("com.whatsapp", 10));
        View hv = new View(ime);
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv)); assertEquals("আমি ", ic.getText());
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hv)); assertEquals("আমি বাংলাদেশ ", ic.getText());

        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv)); assertEquals("আমি ", ic.getText());
        ime.editorInfo = standardEditor("com.android.chrome", 20);
        RecInputConn chromeIc = new RecInputConn(new View(app), "existing");
        ime.customIc = chromeIc;
        RamblerRowSwipeRuntime.performRestoreOrRedo(hv);
        assertEquals("existing", chromeIc.getText());
    }

    @Test
    public void deleteWordModeNeverCachesPasswordTextInRestoreStack() {
        EditorInfo pw = standardEditor("com.example.login", 99);
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RecInputConn ic = new RecInputConn(new View(app), "supersecret");
        View hv = hostView(app, ic, pw);
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv)); assertEquals("", ic.getText());
        RamblerRowSwipeRuntime.performRestoreOrRedo(hv); assertEquals("", ic.getText());

        EditorInfo inc = standardEditor("com.example.notes", 77);
        inc.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        RecInputConn incIc = new RecInputConn(new View(app), "privateword");
        View incV = hostView(app, incIc, inc);
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(incV)); assertEquals("", incIc.getText());
        RamblerRowSwipeRuntime.performRestoreOrRedo(incV); assertEquals("", incIc.getText());
    }

    @Test
    public void restoreHistoryClearsOnInputSessionChangeAndRefusesToOverwriteNewTextOrFailedCommit() {
        RecInputConn icA = new RecInputConn(new View(app), "hello world");
        FakeImeService ime = new FakeImeService(app, icA, standardEditor("com.whatsapp", 0));
        View hv = new View(ime);
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv)); assertEquals("hello ", icA.getText());

        icA.beforeBuf.append("draft");
        assertFalse(RamblerRowSwipeRuntime.performRestoreOrRedo(hv)); assertEquals("hello draft", icA.getText());

        icA.beforeBuf.setLength("hello ".length()); icA.rejectNextCommit = true;
        assertFalse(RamblerRowSwipeRuntime.performRestoreOrRedo(hv)); assertEquals("hello ", icA.getText());
        icA.rejectNextCommit = false;
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hv)); assertEquals("hello world", icA.getText());

        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv)); assertEquals("hello ", icA.getText());
        RamblerRowSwipeRuntime.onInputSessionChanged();
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hv)); assertEquals("hello ", icA.getText());

        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hv));
        RecInputConn icB = new RecInputConn(new View(app), "");
        ime.customIc = icB;
        RamblerRowSwipeRuntime.performRestoreOrRedo(hv);
        assertEquals("", icB.getText());
    }

    @Test
    public void batchedHistoricalDiagonalMoveIsRejectedSameAsSeparateEvents() {
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);
        FakeUndoExtension undoExt = new FakeUndoExtension(3, 1); RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);
        FakeImeService ime = new FakeImeService(app, new RecInputConn(new View(app), "test"), standardEditor("com.whatsapp", 1));
        RecordingKeyboardView kb = buildKeyboardWithC04(ime);

        long t0 = SystemClock.uptimeMillis();
        assertFalse(touch(kb, t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f));
        MotionEvent batched = MotionEvent.obtain(t0, t0 + 15, MotionEvent.ACTION_MOVE, 255f, 190f, 0);
        batched.addBatch(t0 + 45, 140f, 152f, 1f, 1f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, batched)); batched.recycle();
        assertTrue(undoExt.stepDeltas.isEmpty());
    }

    @Test
    public void endToEndKeyboardTouchDispatchesCancelAndTriggersUndoOnlyOnRow2AndRow3() {
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);
        FakeUndoExtension undoExt = new FakeUndoExtension(3, 1); RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);
        FakeImeService ime = new FakeImeService(app, new RecInputConn(new View(app), "test text"), standardEditor("com.whatsapp", 1));
        RecordingKeyboardView kb = new RecordingKeyboardView(ime); kb.layout(0, 0, 800, 400);

        LinearLayout r1 = new LinearLayout(ime); r1.layout(0, 0, 800, 100);
        FrameLayout kD01 = new FrameLayout(ime); kD01.setId(1001); kD01.layout(0, 0, 80, 100); r1.addView(kD01); kb.addView(r1);
        LinearLayout r2 = new LinearLayout(ime); r2.layout(0, 100, 800, 200);
        FrameLayout kC04 = new FrameLayout(ime); kC04.setId(1002); kC04.layout(240, 0, 320, 100); r2.addView(kC04); kb.addView(r2);
        LinearLayout r3 = new LinearLayout(ime); r3.layout(0, 200, 800, 300);
        FrameLayout kB03 = new FrameLayout(ime); kB03.setId(1003); kB03.layout(160, 0, 240, 100);
        FrameLayout kDel = new FrameLayout(ime); kDel.setId(1004); kDel.layout(700, 0, 800, 100);
        r3.addView(kB03); r3.addView(kDel); kb.addView(r3);
        RamblerRowSwipeRuntime.seedKeyNameForTesting(1001, "D01"); RamblerRowSwipeRuntime.seedKeyNameForTesting(1002, "C04");
        RamblerRowSwipeRuntime.seedKeyNameForTesting(1003, "B03"); RamblerRowSwipeRuntime.seedKeyNameForTesting(1004, "key_pos_del");

        long t0 = SystemClock.uptimeMillis();
        assertFalse(touch(kb, t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f));
        assertTrue(touch(kb, t0, t0 + 30, MotionEvent.ACTION_MOVE, 245f, 152f));
        assertTrue(touch(kb, t0, t0 + 60, MotionEvent.ACTION_MOVE, 160f, 153f));
        assertTrue(touch(kb, t0, t0 + 80, MotionEvent.ACTION_UP, 140f, 153f));
        assertEquals(1, kb.receivedCancelCount); assertEquals(Arrays.asList(-1), undoExt.stepDeltas);

        long t1 = t0 + 500;
        assertFalse(touch(kb, t1, t1, MotionEvent.ACTION_DOWN, 200f, 250f));
        assertTrue(touch(kb, t1, t1 + 50, MotionEvent.ACTION_MOVE, 340f, 252f));
        assertTrue(touch(kb, t1, t1 + 70, MotionEvent.ACTION_UP, 350f, 252f));
        assertEquals(2, kb.receivedCancelCount); assertEquals(Arrays.asList(-1, 1), undoExt.stepDeltas);

        long t2 = t1 + 500;
        assertFalse(touch(kb, t2, t2, MotionEvent.ACTION_DOWN, 40f, 50f));
        assertFalse(touch(kb, t2, t2 + 40, MotionEvent.ACTION_MOVE, 200f, 50f));
        assertFalse(touch(kb, t2 + 200, t2 + 200, MotionEvent.ACTION_DOWN, 750f, 250f));
        assertFalse(touch(kb, t2 + 200, t2 + 240, MotionEvent.ACTION_MOVE, 600f, 250f));
        assertEquals(2, undoExt.stepDeltas.size());
    }

    @Test
    public void settingsDefaultsAndPersistenceRoundTripCleanly() {
        assertFalse(RamblerEnhancementsSettings.readRowSwipeUndoEnabled(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO, RamblerEnhancementsSettings.readRowSwipeUndoMode(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH, RamblerEnhancementsSettings.readRowSwipeUndoRows(app));
        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoMode(app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD));
        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoRows(app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));
        assertTrue(RamblerEnhancementsSettings.readRowSwipeUndoEnabled(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD, RamblerEnhancementsSettings.readRowSwipeUndoMode(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY, RamblerEnhancementsSettings.readRowSwipeUndoRows(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO, RamblerEnhancementsSettings.normalizeRowSwipeUndoMode("bogus"));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH, RamblerEnhancementsSettings.normalizeRowSwipeUndoRows("bogus"));
        assertEquals(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_QUICK, RamblerEnhancementsSettings.readSpacebarSwipeLanguageStyle(app));
        assertTrue(RamblerEnhancementsSettings.writeSpacebarSwipeLanguageStyle(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_RIDMIK));
        assertEquals(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_RIDMIK, RamblerEnhancementsSettings.readSpacebarSwipeLanguageStyle(app));
        assertEquals(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_QUICK, RamblerEnhancementsSettings.normalizeSpacebarSwipeStyle("bogus"));
    }

    public static final class FakeUndoRange { public int olderChunks, newerChunks, currentChunkId; public FakeUndoRange(int o, int n, int c) { olderChunks = o; newerChunks = n; currentChunkId = c; } }
    public static final class FakeUndoStack { public int olderChunks, newerChunks, currentChunkId = 10; public FakeUndoStack(int o, int n) { olderChunks = o; newerChunks = n; } public FakeUndoRange getRange() { return new FakeUndoRange(olderChunks, newerChunks, currentChunkId); } }
    public static final class FakeUndoExtension {
        public final FakeUndoStack stack; public boolean suspended; public final List<Integer> stepDeltas = new ArrayList<>();
        public FakeUndoExtension(int o, int n) { stack = new FakeUndoStack(o, n); }
        public void step(int delta) {
            stepDeltas.add(delta);
            if (delta < 0 && stack.olderChunks > 0) { stack.olderChunks--; stack.newerChunks++; stack.currentChunkId--; }
            else if (delta > 0 && stack.newerChunks > 0) { stack.newerChunks--; stack.olderChunks++; stack.currentChunkId++; }
        }
    }
    private static final class RecordingKeyboardView extends FrameLayout {
        int receivedCancelCount;
        RecordingKeyboardView(Context c) { super(c); }
        @Override public boolean dispatchTouchEvent(MotionEvent ev) { if (ev != null && ev.getActionMasked() == MotionEvent.ACTION_CANCEL) receivedCancelCount++; return super.dispatchTouchEvent(ev); }
    }
}
