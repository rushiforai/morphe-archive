package dev.mozkey.bridge;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.time.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowSystemClock;

/** Unit tests for Settings.ENTER, Settings.THREE_ZENZ_PREFIX, EnterSwipe.Tracker, and SoftCommit Enter modes. */
@RunWith(RobolectricTestRunner.class)
public class EnterKeyTest {
    private static final class FakeEditor extends BaseInputConnection {
        final StringBuilder text = new StringBuilder();
        int s, e, cs = -1, ce = -1;
        int enterCount;
        int lastEnterCursor = -1;

        FakeEditor(View v) {
            super(v, true);
        }

        @Override public boolean setComposingRegion(int a, int b) {
            cs = a;
            ce = b;
            return true;
        }

        @Override public boolean commitText(CharSequence t, int c) {
            int a = cs >= 0 ? cs : s, b = cs >= 0 ? ce : e;
            text.replace(a, b, t.toString());
            s = e = a + t.length();
            cs = ce = -1;
            return true;
        }

        @Override public boolean setSelection(int a, int b) {
            s = a;
            e = b;
            return true;
        }

        @Override public boolean deleteSurroundingText(int before, int after) {
            text.delete(s - before, s);
            s = e = s - before;
            return true;
        }

        @Override public boolean sendKeyEvent(KeyEvent k) {
            if (k.getAction() == KeyEvent.ACTION_DOWN && k.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                enterCount++;
                lastEnterCursor = s;
                text.insert(s, "\n");
                s = e = s + 1;
            }
            return true;
        }

        @Override public CharSequence getTextBeforeCursor(int n, int f) {
            return text.substring(Math.max(0, s - n), s);
        }

        @Override public CharSequence getTextAfterCursor(int n, int f) {
            return text.substring(e, Math.min(text.length(), e + n));
        }

        @Override public CharSequence getSelectedText(int f) {
            return s == e ? null : text.substring(s, e);
        }

        @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int f) {
            ExtractedText t = new ExtractedText();
            t.text = text.toString();
            t.selectionStart = s;
            t.selectionEnd = e;
            return t;
        }
    }

    private FakeEditor app;
    private SoftCommit sc;

    @Before public void setUp() {
        SoftCommit.testEnterMode = null;
        MozkeyBridge.testEnterCommit = false;
        MozkeyBridge.testCommitCursor = -1;
        MozkeyBridge.testDisplayCursor = -1;
        app = new FakeEditor(new View(RuntimeEnvironment.getApplication()));
        InputConnection wrapped = SoftCommit.wrap(app);
        sc = (SoftCommit) wrapped;
        report(0);
    }

    @After public void tearDown() {
        SoftCommit.testEnterMode = null;
        MozkeyBridge.testEnterCommit = false;
        MozkeyBridge.testCommitCursor = -1;
        MozkeyBridge.testDisplayCursor = -1;
        SoftCommit.dropCommitMarks();
    }

    private static void report(int at) {
        SoftCommit.fixSelection(at, at, at, at, -1, -1);
    }

    private static Settings.Item findItem(String key) {
        for (Settings.Section sec : Settings.SECTIONS) {
            for (Settings.Item it : sec.items) {
                if (key.equals(it.key)) return it;
            }
        }
        return null;
    }

    // ---- Settings ----

    @Test public void settingsEnterAndThreeZenzPrefixDefinition() {
        Settings.Item enter = findItem(Settings.ENTER);
        assertNotNull(enter);
        assertEquals(Settings.Kind.CHOICE, enter.kind);
        assertEquals(Settings.ENTER_NEWLINE, enter.def);
        assertEquals("エンターキー", enter.title);
        assertEquals("入力中でないときは、どの設定でも普通に改行・送信します", enter.summary);
        assertArrayEquals(
            new String[] {Settings.ENTER_NEWLINE, Settings.ENTER_COMMIT, Settings.ENTER_SWIPE},
            enter.values);
        assertArrayEquals(
            new String[] {"確定して改行・送信（標準）", "確定のみ（✓と同じ）", "確定のみ（下スワイプで確定して改行）"},
            enter.labels);

        // Placed in "変換" right after SPACE_SEGMENT.
        Settings.Section conv = null;
        for (Settings.Section s : Settings.SECTIONS) {
            if ("変換".equals(s.title)) conv = s;
        }
        assertNotNull(conv);
        int spaceSegIdx = -1, enterIdx = -1;
        for (int i = 0; i < conv.items.size(); i++) {
            String k = conv.items.get(i).key;
            if (Settings.SPACE_SEGMENT.equals(k)) spaceSegIdx = i;
            if (Settings.ENTER.equals(k)) enterIdx = i;
        }
        assertTrue(spaceSegIdx >= 0);
        assertEquals(spaceSegIdx + 1, enterIdx);

        // Issue E: default off, title preserved, updated summary.
        Settings.Item zenzPrefix = findItem(Settings.THREE_ZENZ_PREFIX);
        assertNotNull(zenzPrefix);
        assertEquals("false", zenzPrefix.def);
        assertEquals("途中入力で前の文節も見直す（実験的）", zenzPrefix.title);
        assertEquals("文の途中や戻って打ち足したとき、編集中の語と前の文節も Zenz で変換し直します", zenzPrefix.summary);
        assertEquals("use_zenz_live_correction", zenzPrefix.dependsOn);

        // strip.enter must NOT be sent to the native engine.
        Context ctx = RuntimeEnvironment.getApplication();
        Settings.prefs(ctx).edit().putString(Settings.ENTER, Settings.ENTER_SWIPE).commit();
        String engine = Settings.engineText(ctx);
        assertFalse(engine.contains(Settings.ENTER));
    }

    // ---- EnterSwipe.Tracker ----

    @Test public void trackerFiresOnDownSwipeAndSwallowsRemainder() {
        EnterSwipe.Tracker t = new EnterSwipe.Tracker();
        float thr = EnterSwipe.SWIPE_DP * 3f; // 48px at xxhdpi
        t.down(0, 100f, 200f, thr, 150f, 1000L);
        assertTrue(t.armed());
        assertFalse(t.move(102f, 220f)); // 20px < 48px
        assertTrue(t.armed());
        assertTrue(t.move(104f, 248f)); // dy=48 >= 48, 48 > 4*1.4
        assertFalse(t.armed());
        assertTrue(t.swallowing());
        // Further moves do not re-fire.
        assertFalse(t.move(104f, 280f));
        assertTrue(t.swallowing());
        // End reports swallowed and resets cleanly.
        assertTrue(t.end());
        assertFalse(t.swallowing());
        assertFalse(t.armed());
    }

    @Test public void trackerIgnoresTapAndDiagonalAndDisarmsOnUpSideMultiTouch() {
        EnterSwipe.Tracker t = new EnterSwipe.Tracker();
        float thr = EnterSwipe.SWIPE_DP * 2f; // 32px at xhdpi

        // Tap (15dp < 16dp) does not fire.
        t.down(0, 100f, 200f, thr, 120f, 100L);
        assertFalse(t.move(101f, 230f));
        assertFalse(t.end());

        // 45-degree diagonal does not fire (dy <= |dx| * 1.4).
        t.down(0, 100f, 200f, thr, 120f, 200L);
        assertFalse(t.move(132f, 232f));
        assertFalse(t.end());

        // Mild 25-degree diagonal fires (dx=12, dy=34 -> 34 > 16.8).
        t.down(0, 100f, 200f, thr, 120f, 300L);
        assertTrue(t.move(112f, 234f));
        assertTrue(t.end());

        // Upward slide disarms; pulling down afterwards does NOT fire.
        t.down(0, 100f, 200f, thr, 120f, 400L);
        assertFalse(t.move(100f, 160f)); // dy = -40 < -32 -> disarm
        assertFalse(t.armed());
        assertFalse(t.move(100f, 250f));
        assertFalse(t.end());

        // Large sideways drift disarms; pulling down afterwards does NOT fire.
        t.down(0, 100f, 200f, thr, 120f, 500L);
        assertFalse(t.move(200f, 205f)); // adx = 100 > max(48, 72) -> disarm
        assertFalse(t.armed());
        assertFalse(t.move(100f, 260f));
        assertFalse(t.end());

        // Multi-touch disarms before firing.
        t.down(0, 100f, 200f, thr, 120f, 600L);
        t.pointerDown();
        assertFalse(t.armed());
        assertFalse(t.move(100f, 260f));
        assertFalse(t.end());
    }

    // ---- SoftCommit Enter modes ----

    @Test public void enterNewlineCommitsAndSendsEnter() {
        SoftCommit.testEnterMode = Settings.ENTER_NEWLINE;
        sc.setComposingText("今日", 1);
        report(2);

        MozkeyBridge.testEnterCommit = true;
        sc.commitText("今日", 1);

        assertEquals(1, app.enterCount);
        assertEquals("今日\n", app.text.toString());
        assertEquals(3, app.s);
    }

    @Test public void enterCommitAtEndCommitsWithoutNewline() {
        SoftCommit.testEnterMode = Settings.ENTER_COMMIT;
        sc.setComposingText("今日", 1);
        report(2);

        MozkeyBridge.testEnterCommit = true;
        sc.commitText("今日", 1);

        assertEquals(0, app.enterCount);
        assertEquals("今日", app.text.toString());
        assertEquals(2, app.s);

        // Next sentence starts cleanly at offset 2 (no phantom +1 offset from a missing newline).
        sc.setComposingText("は", 1);
        assertEquals("今日は", app.text.toString());
        assertEquals(3, app.s);
    }

    @Test public void enterCommitInsideSentenceKeepsCursorInPlace() {
        SoftCommit.testEnterMode = Settings.ENTER_COMMIT;
        sc.setComposingText("今日は", 1);
        report(3);
        // User tapped between 今 and 日.
        app.setSelection(1, 1);
        report(1);

        MozkeyBridge.testEnterCommit = true;
        sc.commitText("今日は", 1);

        assertEquals(0, app.enterCount);
        assertEquals("今日は", app.text.toString());
        assertEquals(1, app.s);
        assertEquals(1, app.e);
    }

    @Test public void enterCommitWithCommitCursorPlacesCursorWithoutNewline() {
        SoftCommit.testEnterMode = Settings.ENTER_COMMIT;
        sc.setComposingText("きょうは", 1);
        report(4);

        MozkeyBridge.testEnterCommit = true;
        MozkeyBridge.testCommitCursor = 1;
        sc.commitText("今日は", 1);

        assertEquals(0, app.enterCount);
        assertEquals("今日は", app.text.toString());
        assertEquals(1, app.s);
        assertEquals(1, app.e);
    }

    @Test public void enterSwipeTapCommitsOnlyAndDownSwipeSendsEnter() {
        SoftCommit.testEnterMode = Settings.ENTER_SWIPE;

        // 1. Normal tap at end: commits without newline.
        sc.setComposingText("今日", 1);
        report(2);
        MozkeyBridge.testEnterCommit = true;
        sc.commitText("今日", 1);
        assertEquals(0, app.enterCount);
        assertEquals("今日", app.text.toString());
        assertEquals(2, app.s);

        // 2. Down-swipe on open sentence at end: commits AND sends Enter.
        sc.setComposingText("晴れ", 1);
        report(4);
        sc.markSwipeEnterForTest();
        sc.commitText("晴れ", 1);
        assertEquals(1, app.enterCount);
        assertEquals(4, app.lastEnterCursor);
        assertEquals("今日晴れ\n", app.text.toString());
        assertEquals(5, app.s);
    }

    @Test public void enterSwipeDownInsideSentenceBreaksLineAtCursor() {
        SoftCommit.testEnterMode = Settings.ENTER_SWIPE;
        sc.setComposingText("今日は", 1);
        report(3);
        app.setSelection(1, 1);
        report(1);

        sc.markSwipeEnterForTest();
        sc.commitText("今日は", 1);

        assertEquals(1, app.enterCount);
        assertEquals(1, app.lastEnterCursor);
        assertEquals("今\n日は", app.text.toString());
        assertEquals(2, app.s);
    }

    @Test public void enterSwipeDownWithCommitCursorBreaksLineAtCommitCursor() {
        SoftCommit.testEnterMode = Settings.ENTER_SWIPE;
        sc.setComposingText("きょうは", 1);
        report(4);

        sc.markSwipeEnterForTest();
        MozkeyBridge.testCommitCursor = 1;
        sc.commitText("今日は", 1);

        assertEquals(1, app.enterCount);
        assertEquals(1, app.lastEnterCursor);
        assertEquals("今\n日は", app.text.toString());
        assertEquals(2, app.s);
    }

    @Test public void enterSwipeDownWhenNoSentenceOpenSendsEnterDirectly() {
        SoftCommit.testEnterMode = Settings.ENTER_SWIPE;
        app.commitText("abc", 1);
        report(3);

        SoftCommit.enterDownSwipe();

        assertEquals(1, app.enterCount);
        assertEquals(3, app.lastEnterCursor);
        assertEquals("abc\n", app.text.toString());
        assertEquals(4, app.s);
    }

    @Test public void enterSwipeExpiredOrDroppedDoesNotSendEnter() {
        SoftCommit.testEnterMode = Settings.ENTER_SWIPE;

        // Expired after > 1500ms.
        sc.setComposingText("今日", 1);
        report(2);
        sc.markSwipeEnterForTest();
        ShadowSystemClock.advanceBy(Duration.ofMillis(1600));
        sc.commitText("今日", 1);
        assertEquals(0, app.enterCount);
        assertEquals("今日", app.text.toString());

        // Dropped by dropCommitMarks().
        sc.setComposingText("晴れ", 1);
        report(4);
        sc.markSwipeEnterForTest();
        SoftCommit.dropCommitMarks();
        sc.commitText("晴れ", 1);
        assertEquals(0, app.enterCount);
        assertEquals("今日晴れ", app.text.toString());
    }

    // ---- Empty bracket-pair commit cursor ----

    @Test public void bracketPairEmptyCommitByCheckKeepsCursorInside() {
        sc.setComposingText("（）", 1);
        report(2);

        // Three-layer commit of empty （） with cursor between brackets (✓ button).
        MozkeyBridge.testCommitCursor = 1;
        sc.commitText("（）", 1);

        assertEquals(0, app.enterCount);
        assertEquals("（）", app.text.toString());
        assertEquals(1, app.s);
        assertEquals(1, app.e);
    }

    @Test public void bracketPairEmptyCommitAtLeftEdgeStaysAtZero() {
        sc.setComposingText("（）", 1);
        report(2);

        MozkeyBridge.testCommitCursor = 0;
        sc.commitText("（）", 1);

        assertEquals("（）", app.text.toString());
        assertEquals(0, app.s);
        assertEquals(0, app.e);
    }

    @Test public void bracketPairPickedFromSuggestionsPlacesCursorInside() {
        sc.setComposingText("かっこ", 1);
        report(3);

        // Direct suggestion pick: no commitCursor, cursor moves inside （|）.
        sc.commitText("（）", 1);

        assertEquals("（）", app.text.toString());
        assertEquals(1, app.s);
        assertEquals(1, app.e);
    }
}
