package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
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

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerRowSwipeTest {

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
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
    public void tearDown() {
        RamblerRowSwipeRuntime.resetForTesting();
    }

    // -------------------------------------------------------------------------
    // 1. Pure gesture state machine tests
    // -------------------------------------------------------------------------

    @Test
    public void gestureTriggersLeftAndRightOnCleanHorizontalFlick() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        float density = 2.0f; // 1dp = 2px
        float touchSlop = 16f; // 8dp
        long lpTimeout = 300L;

        // Swipe left: keyWidth=80px (40dp) -> trigger = max(38*2=76, 1.15*80=92) = 92px
        g.begin(0, 300f, 500f, 1000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 290f, 502f, 1020L, density, touchSlop, lpTimeout));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD,
                g.onMove(0, 260f, 504f, 1040L, density, touchSlop, lpTimeout));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT,
                g.onMove(0, 200f, 506f, 1080L, density, touchSlop, lpTimeout));
        assertTrue(g.isConsumed());
        // Further movement in same swipe must NOT double-fire (1 swipe = 1 action)
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.SWALLOW_CONSUMED,
                g.onMove(0, 100f, 508f, 1120L, density, touchSlop, lpTimeout));

        // Swipe right
        g.begin(0, 100f, 500f, 2000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD,
                g.onMove(0, 140f, 502f, 2040L, density, touchSlop, lpTimeout));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT,
                g.onMove(0, 200f, 505f, 2080L, density, touchSlop, lpTimeout));
    }

    @Test
    public void gestureDisqualifiesVerticalDiagonalLongPressAndSlowDrag() {
        RamblerRowSwipeGesture g = new RamblerRowSwipeGesture();
        float density = 2.0f;
        float touchSlop = 16f;
        long lpTimeout = 300L;

        // 1. Diagonal glide-typing movement (|dy| too large relative to |dx|)
        g.begin(0, 200f, 500f, 1000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 230f, 470f, 1030L, density, touchSlop, lpTimeout));
        assertTrue(g.isDisqualified());
        // Even if it later goes horizontal, remains disqualified for this stroke
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 400f, 470f, 1090L, density, touchSlop, lpTimeout));

        // 2. Long-press popup protection: stays inside touchSlop >= 300ms then drags horizontally
        g.begin(0, 200f, 500f, 2000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 204f, 502f, 2320L, density, touchSlop, lpTimeout));
        assertTrue(g.isDisqualified());
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 350f, 502f, 2380L, density, touchSlop, lpTimeout));

        // 3. Slow drag exceeding MAX_SWIPE_DURATION_MS
        g.begin(0, 200f, 500f, 3000L, 80f, 100f);
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.HOLD,
                g.onMove(0, 240f, 500f, 3060L, density, touchSlop, lpTimeout));
        assertEquals(RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH,
                g.onMove(0, 320f, 500f, 3700L, density, touchSlop, lpTimeout));
        assertTrue(g.isDisqualified());
    }

    // -------------------------------------------------------------------------
    // 2. ISO 9995 row classification tests (Row 2 = C01..C13, Row 3 = B00..B12)
    // -------------------------------------------------------------------------

    @Test
    public void classifiesOnlyRow2AndRow3KeysAndExcludesTopShiftBackspaceSpace() {
        assertEquals(RamblerRowSwipeRuntime.ROW_2, RamblerRowSwipeRuntime.classifyKeyName("C01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_2, RamblerRowSwipeRuntime.classifyKeyName("C09"));
        assertEquals(RamblerRowSwipeRuntime.ROW_2, RamblerRowSwipeRuntime.classifyKeyName("C13"));
        assertEquals(RamblerRowSwipeRuntime.ROW_3, RamblerRowSwipeRuntime.classifyKeyName("B00"));
        assertEquals(RamblerRowSwipeRuntime.ROW_3, RamblerRowSwipeRuntime.classifyKeyName("B01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_3, RamblerRowSwipeRuntime.classifyKeyName("B07"));
        assertEquals(RamblerRowSwipeRuntime.ROW_3, RamblerRowSwipeRuntime.classifyKeyName("B12"));

        // Must NOT match top row (D*/E*/F*), bottom row (A*), Shift, Backspace, Space, or Numpad
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("D01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("E01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("F01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("A01"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("C00"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("C14"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("B13"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("key_pos_shift"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("key_pos_del"));
        assertEquals(RamblerRowSwipeRuntime.ROW_SPACEBAR, RamblerRowSwipeRuntime.classifyKeyName("key_pos_space"));
        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_SPACEBAR,
                RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName("key_pos_number_line1_1"));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName(null));
        assertEquals(RamblerRowSwipeRuntime.ROW_NONE, RamblerRowSwipeRuntime.classifyKeyName(""));
    }

    @Test
    public void activeRowPreferenceFiltersRow2AndRow3Accurately() {
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH));

        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY));
        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY));

        assertFalse(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_2, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));
        assertTrue(RamblerRowSwipeRuntime.isRowAllowed(
                RamblerRowSwipeRuntime.ROW_3, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));
    }

    // -------------------------------------------------------------------------
    // 3. Bengali & English Unicode-safe previous word deletion length
    // -------------------------------------------------------------------------

    @Test
    public void computePreviousWordDeleteLengthHandlesEnglishBanglaConjunctsAndPunctuation() {
        // English with trailing space
        assertEquals(6, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("hello world "));
        // English contraction
        assertEquals(5, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("I don't"));
        // Bengali with matras + hasanta conjuncts (বাংলাদেশ = 8 UTF-16 code units + trailing space = 9)
        String bnSentence = "আমি বাংলাদেশ ";
        assertEquals("বাংলাদেশ ".length(),
                RamblerRowSwipeRuntime.computePreviousWordDeleteLength(bnSentence));
        // Bengali word ending in matra + candrabindu (হ্যাঁ = হ + ্ + য + া + ঁ = 5 code units)
        assertEquals("হ্যাঁ".length(),
                RamblerRowSwipeRuntime.computePreviousWordDeleteLength("বলো হ্যাঁ"));
        // Bengali dari punctuation
        assertEquals("। ".length(),
                RamblerRowSwipeRuntime.computePreviousWordDeleteLength("ভালো। "));
        // Trailing newline deletes only the newline, preserving previous line
        assertEquals(1, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("line1\n"));
        assertEquals(2, RamblerRowSwipeRuntime.computePreviousWordDeleteLength("line1\r\n"));
        // ZWJ family emoji sequence must delete as a single intact grapheme (never leave a broken fragment)
        String familyEmoji = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66";
        assertEquals(familyEmoji.length(),
                RamblerRowSwipeRuntime.computePreviousWordDeleteLength("hi " + familyEmoji));
        // Empty
        assertEquals(0, RamblerRowSwipeRuntime.computePreviousWordDeleteLength(""));
        assertEquals(0, RamblerRowSwipeRuntime.computePreviousWordDeleteLength(null));
    }

    // -------------------------------------------------------------------------
    // 4. Native Gboard UndoExtension + Android InputConnection fallback tests
    // -------------------------------------------------------------------------

    @Test
    public void undoAndRedoUseGboardNativeUndoExtensionFirstAndFallBackToEditorAction() {
        FakeUndoExtension undoExt = new FakeUndoExtension(2, 0);
        RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);

        FakeInputConnection ic = new FakeInputConnection("hello world");
        FakeImeService ime = new FakeImeService(app, ic, standardEditor("com.whatsapp", 1));
        View hostView = new View(ime);

        // Tier 1: Gboard native UndoExtension has 2 older chunks -> uses step(-1)
        assertTrue(RamblerRowSwipeRuntime.performUndo(hostView));
        assertEquals(1, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(-1), undoExt.stepDeltas.get(0));
        assertTrue(ic.contextMenuActions.isEmpty());

        // Now newerChunks == 1 -> Redo uses native step(+1)
        assertTrue(RamblerRowSwipeRuntime.performRedo(hostView));
        assertEquals(2, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(1), undoExt.stepDeltas.get(1));
        assertTrue(ic.contextMenuActions.isEmpty());

        // Drain older chunks to 0 -> Undo falls back to android.R.id.undo
        undoExt.stack.olderChunks = 0;
        undoExt.stack.newerChunks = 0;
        assertTrue(RamblerRowSwipeRuntime.performUndo(hostView));
        assertEquals(1, ic.contextMenuActions.size());
        assertEquals(Integer.valueOf(android.R.id.undo), ic.contextMenuActions.get(0));

        assertTrue(RamblerRowSwipeRuntime.performRedo(hostView));
        assertEquals(2, ic.contextMenuActions.size());
        assertEquals(Integer.valueOf(android.R.id.redo), ic.contextMenuActions.get(1));

        // Suspended UndoExtension (e.g. password/suppressed app) skips native step and falls back cleanly
        undoExt.stack.olderChunks = 3;
        undoExt.suspended = true;
        int prevSteps = undoExt.stepDeltas.size();
        assertTrue(RamblerRowSwipeRuntime.performUndo(hostView));
        assertEquals(prevSteps, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(android.R.id.undo), ic.contextMenuActions.get(2));
    }

    @Test
    public void deleteWordModeDeletesBanglaWordRestoresOnSwipeRightAndClearsOnEditorChange() {
        FakeInputConnection ic = new FakeInputConnection("আমি বাংলাদেশ ");
        EditorInfo whatsapp = standardEditor("com.whatsapp", 10);
        FakeImeService ime = new FakeImeService(app, ic, whatsapp);
        View hostView = new View(ime);

        // Swipe left deletes "বাংলাদেশ "
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        assertEquals("আমি ", ic.buffer.toString());

        // Swipe right restores "বাংলাদেশ "
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hostView));
        assertEquals("আমি বাংলাদেশ ", ic.buffer.toString());

        // Delete again, then switch editor (different app) -> restore stack MUST clear (privacy)
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        assertEquals("আমি ", ic.buffer.toString());
        ime.currentEditorInfo = standardEditor("com.android.chrome", 20);
        FakeInputConnection chromeIc = new FakeInputConnection("existing");
        ime.currentInputConnection = chromeIc;
        // Swipe right must NOT leak WhatsApp's deleted Bangla word into Chrome!
        RamblerRowSwipeRuntime.performRestoreOrRedo(hostView);
        assertEquals("existing", chromeIc.buffer.toString());
    }

    @Test
    public void deleteWordModeNeverCachesPasswordTextInRestoreStack() {
        FakeInputConnection ic = new FakeInputConnection("supersecret");
        EditorInfo pw = standardEditor("com.example.login", 99);
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        FakeImeService ime = new FakeImeService(app, ic, pw);
        View hostView = new View(ime);

        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        assertEquals("", ic.buffer.toString());

        // Swipe right must NOT restore deleted password text
        RamblerRowSwipeRuntime.performRestoreOrRedo(hostView);
        assertEquals("", ic.buffer.toString());

        // Incognito field (IME_FLAG_NO_PERSONALIZED_LEARNING) must also skip restore stack
        FakeInputConnection incIc = new FakeInputConnection("privateword");
        EditorInfo incInfo = standardEditor("com.example.notes", 77);
        incInfo.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        FakeImeService incIme = new FakeImeService(app, incIc, incInfo);
        View incView = new View(incIme);
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(incView));
        assertEquals("", incIc.buffer.toString());
        RamblerRowSwipeRuntime.performRestoreOrRedo(incView);
        assertEquals("", incIc.buffer.toString());
    }

    @Test
    public void restoreHistoryClearsOnInputSessionChangeAndRefusesToOverwriteNewTextOrFailedCommit() {
        FakeInputConnection icA = new FakeInputConnection("hello world");
        EditorInfo sameSignature = standardEditor("com.whatsapp", 0);
        FakeImeService ime = new FakeImeService(app, icA, sameSignature);
        View hostView = new View(ime);

        // Delete "world" -> buffer is "hello "
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        assertEquals("hello ", icA.buffer.toString());

        // User types new text "draft" -> swipe right MUST NOT overwrite or insert stale word
        icA.buffer.append("draft");
        assertFalse(RamblerRowSwipeRuntime.performRestoreOrRedo(hostView));
        assertEquals("hello draft", icA.buffer.toString());

        // Remove "draft" back to "hello ", simulate editor rejecting commit -> word stays on stack for retry
        icA.buffer.setLength("hello ".length());
        icA.rejectNextCommit = true;
        assertFalse(RamblerRowSwipeRuntime.performRestoreOrRedo(hostView));
        assertEquals("hello ", icA.buffer.toString());
        // Retry succeeds now
        icA.rejectNextCommit = false;
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hostView));
        assertEquals("hello world", icA.buffer.toString());

        // Delete again, then switch sessions (even back to identical EditorInfo signature) -> must NOT leak!
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        assertEquals("hello ", icA.buffer.toString());
        RamblerRowSwipeRuntime.onInputSessionChanged();
        assertTrue(RamblerRowSwipeRuntime.performRestoreOrRedo(hostView)); // falls back to Redo, no commit
        assertEquals("hello ", icA.buffer.toString());

        // Different InputConnection instance with identical EditorInfo signature -> must NOT leak!
        assertTrue(RamblerRowSwipeRuntime.performDeletePreviousWord(hostView));
        FakeInputConnection icB = new FakeInputConnection("");
        ime.currentInputConnection = icB;
        RamblerRowSwipeRuntime.performRestoreOrRedo(hostView);
        assertEquals("", icB.buffer.toString());
    }

    @Test
    public void batchedHistoricalDiagonalMoveIsRejectedSameAsSeparateEvents() {
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(
                app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(
                app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);

        FakeUndoExtension undoExt = new FakeUndoExtension(3, 1);
        RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);
        FakeInputConnection ic = new FakeInputConnection("test");
        FakeImeService ime = new FakeImeService(app, ic, standardEditor("com.whatsapp", 1));
        RecordingKeyboardView kb = new RecordingKeyboardView(ime);
        kb.layout(0, 0, 800, 400);
        LinearLayout row2 = new LinearLayout(ime);
        row2.layout(0, 100, 800, 200);
        FrameLayout keyC04 = new FrameLayout(ime);
        keyC04.setId(2002);
        keyC04.layout(240, 0, 320, 100);
        row2.addView(keyC04);
        kb.addView(row2);
        RamblerRowSwipeRuntime.seedKeyNameForTesting(2002, "C04");

        long t0 = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, down));
        down.recycle();

        // First historical sample moves strongly diagonally (dy=40, dx=-25), then final sample ends horizontally left
        MotionEvent batched = MotionEvent.obtain(t0, t0 + 15, MotionEvent.ACTION_MOVE, 255f, 190f, 0);
        batched.addBatch(t0 + 45, 140f, 152f, 1f, 1f, 0);
        assertFalse("Diagonal historical sample must disqualify swipe even when final sample is horizontal",
                RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, batched));
        batched.recycle();
        assertTrue("Disqualified batched diagonal stroke must not trigger Undo", undoExt.stepDeltas.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 5. Full SoftKeyboardView touch pipeline integration test
    // -------------------------------------------------------------------------

    @Test
    public void endToEndKeyboardTouchDispatchesCancelAndTriggersUndoOnlyOnRow2AndRow3() {
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeRowSwipeUndoMode(
                app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO);
        RamblerEnhancementsSettings.writeRowSwipeUndoRows(
                app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH);

        FakeUndoExtension undoExt = new FakeUndoExtension(3, 1);
        RamblerRowSwipeRuntime.onUndoExtensionCreated(undoExt);

        FakeInputConnection ic = new FakeInputConnection("test text");
        FakeImeService ime = new FakeImeService(app, ic, standardEditor("com.whatsapp", 1));

        RecordingKeyboardView kb = new RecordingKeyboardView(ime);
        kb.layout(0, 0, 800, 400);

        // Build row 1 (D01), row 2 (C04), row 3 (B03), and Backspace (key_pos_del)
        LinearLayout row1 = new LinearLayout(ime);
        row1.layout(0, 0, 800, 100);
        FrameLayout keyD01 = new FrameLayout(ime);
        keyD01.setId(1001);
        keyD01.layout(0, 0, 80, 100);
        row1.addView(keyD01);
        kb.addView(row1);

        LinearLayout row2 = new LinearLayout(ime);
        row2.layout(0, 100, 800, 200);
        FrameLayout keyC04 = new FrameLayout(ime);
        keyC04.setId(1002);
        keyC04.layout(240, 0, 320, 100);
        row2.addView(keyC04);
        kb.addView(row2);

        LinearLayout row3 = new LinearLayout(ime);
        row3.layout(0, 200, 800, 300);
        FrameLayout keyB03 = new FrameLayout(ime);
        keyB03.setId(1003);
        keyB03.layout(160, 0, 240, 100);
        FrameLayout keyDel = new FrameLayout(ime);
        keyDel.setId(1004);
        keyDel.layout(700, 0, 800, 100);
        row3.addView(keyB03);
        row3.addView(keyDel);
        kb.addView(row3);

        RamblerRowSwipeRuntime.seedKeyNameForTesting(1001, "D01");
        RamblerRowSwipeRuntime.seedKeyNameForTesting(1002, "C04");
        RamblerRowSwipeRuntime.seedKeyNameForTesting(1003, "B03");
        RamblerRowSwipeRuntime.seedKeyNameForTesting(1004, "key_pos_del");

        // 1. Swipe left starting on Row 2 (C04 at x=280, y=150) -> triggers Undo + synthetic CANCEL
        long t0 = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 280f, 150f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, down));
        down.recycle();

        MotionEvent move1 = MotionEvent.obtain(t0, t0 + 30, MotionEvent.ACTION_MOVE, 245f, 152f, 0);
        assertTrue("Horizontal move past slop must be held (no glide trail)",
                RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, move1));
        move1.recycle();

        MotionEvent move2 = MotionEvent.obtain(t0, t0 + 60, MotionEvent.ACTION_MOVE, 160f, 153f, 0);
        assertTrue(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, move2));
        move2.recycle();

        MotionEvent up = MotionEvent.obtain(t0, t0 + 80, MotionEvent.ACTION_UP, 140f, 153f, 0);
        assertTrue("ACTION_UP of consumed swipe must be swallowed",
                RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, up));
        up.recycle();

        assertEquals(1, kb.receivedCancelCount);
        assertEquals(1, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(-1), undoExt.stepDeltas.get(0));

        // 2. Swipe right starting on Row 3 (B03 at x=200, y=250) -> triggers Redo
        long t1 = t0 + 500;
        MotionEvent downR = MotionEvent.obtain(t1, t1, MotionEvent.ACTION_DOWN, 200f, 250f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, downR));
        downR.recycle();

        MotionEvent moveR = MotionEvent.obtain(t1, t1 + 50, MotionEvent.ACTION_MOVE, 340f, 252f, 0);
        assertTrue(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, moveR));
        moveR.recycle();

        MotionEvent upR = MotionEvent.obtain(t1, t1 + 70, MotionEvent.ACTION_UP, 350f, 252f, 0);
        assertTrue(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, upR));
        upR.recycle();

        assertEquals(2, kb.receivedCancelCount);
        assertEquals(2, undoExt.stepDeltas.size());
        assertEquals(Integer.valueOf(1), undoExt.stepDeltas.get(1));

        // 3. Swipe on Row 1 (D01) or Backspace (key_pos_del) MUST pass straight through untouched
        long t2 = t1 + 500;
        MotionEvent downTop = MotionEvent.obtain(t2, t2, MotionEvent.ACTION_DOWN, 40f, 50f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, downTop));
        downTop.recycle();
        MotionEvent moveTop = MotionEvent.obtain(t2, t2 + 40, MotionEvent.ACTION_MOVE, 200f, 50f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, moveTop));
        moveTop.recycle();

        MotionEvent downDel = MotionEvent.obtain(t2 + 200, t2 + 200, MotionEvent.ACTION_DOWN, 750f, 250f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, downDel));
        downDel.recycle();
        MotionEvent moveDel = MotionEvent.obtain(t2 + 200, t2 + 240, MotionEvent.ACTION_MOVE, 600f, 250f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(kb, moveDel));
        moveDel.recycle();

        assertEquals("Top row & Backspace must never trigger row-swipe Undo", 2, undoExt.stepDeltas.size());
    }

    @Test
    public void settingsDefaultsAndPersistenceRoundTripCleanly() {
        assertFalse(RamblerEnhancementsSettings.readRowSwipeUndoEnabled(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO,
                RamblerEnhancementsSettings.readRowSwipeUndoMode(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH,
                RamblerEnhancementsSettings.readRowSwipeUndoRows(app));

        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoMode(
                app, RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD));
        assertTrue(RamblerEnhancementsSettings.writeRowSwipeUndoRows(
                app, RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY));

        assertTrue(RamblerEnhancementsSettings.readRowSwipeUndoEnabled(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD,
                RamblerEnhancementsSettings.readRowSwipeUndoMode(app));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY,
                RamblerEnhancementsSettings.readRowSwipeUndoRows(app));

        // Unknown values normalize safely back to defaults
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO,
                RamblerEnhancementsSettings.normalizeRowSwipeUndoMode("bogus"));
        assertEquals(RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH,
                RamblerEnhancementsSettings.normalizeRowSwipeUndoRows("bogus"));
    }

    // -------------------------------------------------------------------------
    // Test doubles
    // -------------------------------------------------------------------------

    private static EditorInfo standardEditor(String pkg, int fieldId) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = fieldId;
        info.inputType = InputType.TYPE_CLASS_TEXT;
        return info;
    }

    public static final class FakeUndoRange {
        public int olderChunks;
        public int newerChunks;
        public int currentChunkId;

        public FakeUndoRange(int older, int newer, int currentId) {
            this.olderChunks = older;
            this.newerChunks = newer;
            this.currentChunkId = currentId;
        }
    }

    public static final class FakeUndoStack {
        public int olderChunks;
        public int newerChunks;
        public int currentChunkId = 10;

        public FakeUndoStack(int older, int newer) {
            this.olderChunks = older;
            this.newerChunks = newer;
        }

        public FakeUndoRange getRange() {
            return new FakeUndoRange(olderChunks, newerChunks, currentChunkId);
        }
    }

    public static final class FakeUndoExtension {
        public final FakeUndoStack stack;
        public boolean suspended;
        public final List<Integer> stepDeltas = new ArrayList<Integer>();

        public FakeUndoExtension(int older, int newer) {
            this.stack = new FakeUndoStack(older, newer);
        }

        public void step(int delta) {
            stepDeltas.add(delta);
            if (delta < 0 && stack.olderChunks > 0) {
                stack.olderChunks--;
                stack.newerChunks++;
                stack.currentChunkId--;
            } else if (delta > 0 && stack.newerChunks > 0) {
                stack.newerChunks--;
                stack.olderChunks++;
                stack.currentChunkId++;
            }
        }
    }

    private static final class FakeInputConnection extends BaseInputConnection {
        final StringBuilder buffer;
        final List<Integer> contextMenuActions = new ArrayList<Integer>();
        boolean rejectNextCommit;

        FakeInputConnection(String initial) {
            super(new View(RuntimeEnvironment.getApplication()), true);
            this.buffer = new StringBuilder(initial);
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            return null;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            int len = buffer.length();
            int start = Math.max(0, len - Math.max(0, n));
            return buffer.substring(start, len);
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            int del = Math.min(Math.max(0, beforeLength), buffer.length());
            buffer.delete(buffer.length() - del, buffer.length());
            return true;
        }

        @Override
        public boolean commitText(CharSequence text, int newCursorPosition) {
            if (rejectNextCommit) {
                return false;
            }
            if (text != null) {
                buffer.append(text);
            }
            return true;
        }

        @Override
        public boolean finishComposingText() {
            return true;
        }

        @Override
        public boolean beginBatchEdit() {
            return true;
        }

        @Override
        public boolean endBatchEdit() {
            return true;
        }

        @Override
        public boolean performContextMenuAction(int id) {
            contextMenuActions.add(id);
            return true;
        }
    }

    private static final class FakeImeService extends InputMethodService {
        InputConnection currentInputConnection;
        EditorInfo currentEditorInfo;

        FakeImeService(Context base, InputConnection ic, EditorInfo info) {
            attachBaseContext(base);
            this.currentInputConnection = ic;
            this.currentEditorInfo = info;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return currentInputConnection;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentEditorInfo;
        }
    }

    private static final class RecordingKeyboardView extends FrameLayout {
        int receivedCancelCount;

        RecordingKeyboardView(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev != null && ev.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                receivedCancelCount++;
            }
            return super.dispatchTouchEvent(ev);
        }
    }
}
