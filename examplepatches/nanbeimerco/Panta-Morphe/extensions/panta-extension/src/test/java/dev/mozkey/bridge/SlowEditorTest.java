package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

/** An editor that reports the cursor late: the next sentence begins behind the one just fixed. */
@RunWith(RobolectricTestRunner.class)
public class SlowEditorTest {
    /** Text, a cursor, and reports of the cursor kept until they are let go. */
    private static final class Editor extends BaseInputConnection {
        final StringBuilder text = new StringBuilder();
        final ArrayDeque<Integer> reports = new ArrayDeque<>();
        boolean mute;
        int s, e, cs = -1, ce = -1, batch, told, asked, textReads;

        Editor(View v) {
            super(v, true);
        }

        private void changed() {
            if (batch == 0 && s == e && s != told) reports.add(told = s);
        }

        @Override public boolean beginBatchEdit() {
            batch++;
            return true;
        }

        @Override public boolean endBatchEdit() {
            batch--;
            changed();
            return true;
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
            changed();
            return true;
        }

        @Override public boolean setSelection(int a, int b) {
            s = a;
            e = b;
            changed();
            return true;
        }

        @Override public boolean deleteSurroundingText(int before, int after) {
            text.delete(s - before, s);
            s = e = s - before;
            changed();
            return true;
        }

        @Override public boolean sendKeyEvent(KeyEvent k) {
            if (k.getAction() == KeyEvent.ACTION_DOWN && k.getKeyCode() == KeyEvent.KEYCODE_DEL) {
                deleteSurroundingText(1, 0);
            }
            return true;
        }

        @Override public CharSequence getTextBeforeCursor(int n, int f) {
            textReads++;
            return text.substring(Math.max(0, s - n), s);
        }

        @Override public CharSequence getTextAfterCursor(int n, int f) {
            textReads++;
            return text.substring(e, Math.min(text.length(), e + n));
        }

        @Override public CharSequence getSelectedText(int f) {
            return s == e ? null : text.substring(s, e);
        }

        @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int f) {
            asked++;
            if (mute) return null;
            ExtractedText t = new ExtractedText();
            t.text = text.toString();
            t.selectionStart = s;
            t.selectionEnd = e;
            return t;
        }
    }

    private Editor app;
    private InputConnection ic;

    @Before public void setUp() {
        MozkeyBridge.testDisplayCursor = -1;
        app = new Editor(new View(RuntimeEnvironment.getApplication()));
        ic = SoftCommit.wrap(app);
        report(0);
    }

    @After public void tearDown() {
        MozkeyBridge.testDisplayCursor = -1;
    }

    private static void report(int at) {
        SoftCommit.fixSelection(0, 0, at, at, -1, -1);
    }

    /** The editor gets round to [n] of its reports (all: a large number). */
    private void reports(int n) {
        while (n-- > 0 && !app.reports.isEmpty()) report(app.reports.poll());
    }

    private void type(String... steps) {
        for (String t : steps) ic.setComposingText(t, 1);
    }

    private void backspace() {
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL));
    }

    @Test public void theNextSentenceAfterANewLine() {
        // However many of the reports have come when the next sentence begins, and after its letters.
        for (int before = 0; before <= 5; before++) {
            for (int between = 0; between <= 3; between++) {
                setUp();
                type("き", "きょ", "きょう", "今日は");
                ic.commitText("今日は", 1);
                ic.commitText("\n", 1);
                reports(before);
                type("あ");
                reports(between);
                type("あし");
                reports(between);
                type("明日");
                assertEquals(before + " " + between, "今日は\n明日", app.text.toString());
                reports(99);
                type("明日は");
                assertEquals(before + " " + between, "今日は\n明日は", app.text.toString());
            }
        }
    }

    @Test public void theNextSentenceAfterBackspace() {
        for (int before = 0; before <= 6; before++) {
            for (int between = 0; between <= 4; between++) {
                setUp();
                type("き", "きょう", "今日は");
                ic.commitText("今日は", 1);
                ic.commitText("\n", 1);
                backspace();
                reports(before);
                type("あ");
                reports(between);
                type("あし");
                reports(between);
                type("明日");
                reports(99);
                type("明日も");
                assertEquals(before + " " + between, "今日は明日も", app.text.toString());
            }
        }
    }

    @Test public void aTapAfterItIsStillATap() {
        type("き", "きょう", "今日は");
        ic.commitText("今日は", 1);
        reports(99);
        app.s = app.e = app.told = 1;
        report(1);
        type("か");
        assertEquals("今か日は", app.text.toString());
    }

    @Test public void anEditorThatDoesNotAnswer() {
        app.mute = true;
        // Sent and emptied by Enter: what it reports counts, not the new line that was expected.
        type("き", "今日");
        ic.commitText("今日", 1);
        ic.commitText("\n", 1);
        app.text.setLength(0);
        app.s = app.e = 0;
        app.changed();
        reports(99);
        type("あ", "明日");
        assertEquals("明日", app.text.toString());
        reports(99);
        // Nothing reported yet: as we left it.
        ic.commitText("明日", 1);
        ic.commitText("\n", 1);
        type("か", "過去");
        assertEquals("明日\n過去", app.text.toString());
    }

    @Test public void aQuickEditorIsNotAsked() {
        type("き");
        reports(99);
        type("今日");
        reports(99);
        ic.commitText("今日", 1);
        reports(99);
        ic.commitText("\n", 1);
        reports(99);
        int asked = app.asked;
        type("あ");
        assertEquals(asked, app.asked);
        assertEquals("今日\nあ", app.text.toString());
        assertTrue(app.reports.size() <= 1);
    }

    /** Reports cursor [at] to SoftCommit; true when SoftCommit took it as a user tap. */
    private boolean reportIsTap(int at) {
        app.s = app.e = at;
        int before = app.textReads;
        int cs = SoftCommit.fixSelection(0, 0, at, at, -1, -1);
        assertEquals(0, cs);
        return app.textReads > before;
    }

    private boolean softCommitBehind() throws Exception {
        Field f = SoftCommit.class.getDeclaredField("behind");
        f.setAccessible(true);
        return f.getBoolean(ic);
    }

    /**
     * Three-layer same-length prefix rewrite (記者の運行｜予定 -> 汽車の運行｜予定):
     * cursor stays at 5 (inside length 7), commitEnd is 2, cursorStays == true.
     */
    private void rewriteSameLengthInnerPrefix() {
        type("記者の運行予定");
        reports(99);
        MozkeyBridge.testDisplayCursor = 5;
        ic.setComposingText("記者の運行予定", 1);
        reports(99);
        assertEquals("記者の運行予定", app.text.toString());
        assertEquals(5, app.s);
        ic.setComposingText("汽車の運行予定", 1);
        assertEquals("汽車の運行予定", app.text.toString());
        assertEquals(5, app.s);
    }

    @Test public void sameLengthRewriteBetweenThenFinalIsNotATap() throws Exception {
        rewriteSameLengthInnerPrefix();
        // Editor reports the in-between cursor (commitEnd = 2) and then the final cursor (5).
        assertFalse("in-between cursor must not be a tap", reportIsTap(2));
        assertFalse("behind must stay false after in-between report", softCommitBehind());
        assertFalse("final cursor after in-between report must not be a false tap", reportIsTap(5));
        // A real user tap right afterward works immediately.
        assertTrue("real tap after final cursor must be accepted", reportIsTap(6));
    }

    @Test public void sameLengthRewriteTwoLayerEndBetweenThenFinalIsNotATap() throws Exception {
        // Two-layer sentence-end same-length rewrite (記者の運行 -> 汽車の運行):
        // editor reports both in-between cursors (0 and 2) and then final (5).
        type("記者の運行");
        reports(99);
        ic.setComposingText("汽車の運行", 1);
        assertFalse(reportIsTap(0));
        assertFalse(reportIsTap(2));
        assertFalse("behind must stay false", softCommitBehind());
        assertFalse("final cursor after all in-between reports must not be a false tap", reportIsTap(5));
        assertTrue("real tap after final cursor must be accepted", reportIsTap(3));
    }

    @Test public void sameLengthRewriteNoReportOrFinalOnlyAllowsImmediateTap() {
        // No reports at all (batch-coalescing editor): tap works immediately (not 3s pending).
        rewriteSameLengthInnerPrefix();
        assertTrue("tap with no editor reports must not be blocked", reportIsTap(6));

        // Final cursor only (unchanged): ignored, and immediate tap works.
        setUp();
        rewriteSameLengthInnerPrefix();
        assertFalse("unchanged final cursor is not a tap", reportIsTap(5));
        assertTrue("tap after unchanged final cursor must work", reportIsTap(6));
    }

    @Test public void sameLengthRewriteBetweenOnlyThenOtherTapThenReturnTap() {
        // Editor reports only in-between (2), never final (5). User taps 6, then taps 5
        // within RECOVERY_EXPECT_MS (still inside 300ms): tap at 5 must not be swallowed.
        rewriteSameLengthInnerPrefix();
        assertFalse(reportIsTap(2));
        ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS);
        assertTrue("first tap at another offset must be accepted", reportIsTap(6));
        ShadowLooper.idleMainLooper(30, TimeUnit.MILLISECONDS);
        assertTrue("return tap to original offset (within 300ms) must be accepted", reportIsTap(5));

        // Same scenario when 500ms has elapsed before returning to 5.
        setUp();
        rewriteSameLengthInnerPrefix();
        // Editor actually ended at 5 (emitted only 2); scheduleSnap at 120ms sees app.s == 5.
        int beforeReads = app.textReads;
        assertEquals(0, SoftCommit.fixSelection(0, 0, 2, 2, -1, -1));
        assertEquals(beforeReads, app.textReads);
        ShadowLooper.idleMainLooper(500, TimeUnit.MILLISECONDS);
        assertTrue("tap at 6 after 500ms must be accepted", reportIsTap(6));
        assertTrue("return tap to 5 after 500ms must be accepted", reportIsTap(5));
    }

    @Test public void sameLengthRewriteRecoveryEntryExpiresAfterShortTtl() {
        rewriteSameLengthInnerPrefix();
        assertFalse(reportIsTap(2));
        // Advance clock past RECOVERY_EXPECT_MS (300ms) without any final report arriving.
        ShadowSystemClock.advanceBy(Duration.ofMillis(350));
        assertTrue("tap at original offset after 350ms must not be swallowed", reportIsTap(5));
    }

    @Test public void ownSelectionRacingWithUserTapIsNotFalseTap() {
        type("記者の運行");
        reports(99);
        // Same text, cursor moved to 0: SoftCommit sends ownSelection(0, 0) (e[8] == 0, e[9] == 1).
        ic.setComposingText("記者の運行", 0);
        // User taps 3 before editor reports our own cursor move to 0.
        assertTrue("user tap must be accepted while ownSelection is pending", reportIsTap(3));
        // Late report of our ownSelection(0, 0) arrives: must still match e[8] == 0 (not a false tap).
        assertFalse("late ownSelection report must not become a false tap", reportIsTap(0));
    }

    @Test public void sameLengthRewriteReverseOrderFinalThenBetween() {
        rewriteSameLengthInnerPrefix();
        // Reversed editor reports: final (5) first, then in-between (2).
        assertFalse("final cursor first is unchanged, not a tap", reportIsTap(5));
        assertFalse("late in-between cursor is not a tap", reportIsTap(2));
        ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS);
        // User taps 6 before keepCursorAt (150ms), then taps 5.
        assertTrue("tap at 6 after reversed reports must work", reportIsTap(6));
        ShadowLooper.idleMainLooper(30, TimeUnit.MILLISECONDS);
        assertTrue("tap at 5 after tapping 6 must work", reportIsTap(5));
    }

    @Test public void sameLengthRewriteBetweenThenNextKeyInterrupts() {
        rewriteSameLengthInnerPrefix();
        assertFalse(reportIsTap(2));
        // Next keystroke arrives before the final report of the rewrite (cursor moves 5 -> 6).
        MozkeyBridge.testDisplayCursor = 6;
        ic.setComposingText("汽車の運行を予定", 1);
        assertEquals("汽車の運行を予定", app.text.toString());
        assertFalse("final cursor of new edit is not a tap", reportIsTap(6));
        assertTrue("subsequent tap at 3 must work immediately", reportIsTap(3));
        // After BETWEEN_MS (150ms), tapping 5 (which was the new edit's same-prefix offset) also works.
        ShadowSystemClock.advanceBy(Duration.ofMillis(200));
        assertTrue("subsequent tap at 5 must work", reportIsTap(5));
    }

    @Test public void fastBurstThenCursorStaysRewriteDoesNotTrapLaterTap() {
        // Reproduces real-device Scenario 5b:
        // During rapid typing (unkou inside 記者の|予定), displayCursor runs ahead of Gboard's
        // setComposingText calls:
        //   edit A: 記者の運k予定 with displayCursor=6 -> pushes {5, b=1} and {6, b=0}
        //   edit B: 記者のうんこ予定 with displayCursor=5 -> pushes {5, b=0}
        //   editor reports 6 -> matches edit A's {6, b=0} (leaving edit A's {5, b=1})
        //   edit C: 記者の運行予定 with displayCursor=5 (cursorStays=true -> advances editSeq, no b=0)
        //   editor reports 5 -> must upgrade past edit A's stale {5, b=1} to edit B's {5, b=0},
        //   otherwise edit B's {5, b=0} stays pending for 3 s and swallows taps after prefix Zenz.
        type("記者のうん予定");
        reports(99);
        MozkeyBridge.testDisplayCursor = 5;
        ic.setComposingText("記者のうん予定", 1);
        reports(99);

        // Edit A: displayCursor already jumped to 6 before setComposingText('記者の運k予定').
        MozkeyBridge.testDisplayCursor = 6;
        ic.setComposingText("記者の運k予定", 1);
        // Edit B: displayCursor already dropped back to 5 before setComposingText('記者のうんこ予定').
        MozkeyBridge.testDisplayCursor = 5;
        ic.setComposingText("記者のうんこ予定", 1);
        // Editor catches up to 6 (edit A's final).
        assertFalse(reportIsTap(6));
        // Edit C: cursorStays=true at 5 (no new b=0 entry, editSeq advances past edit B).
        ic.setComposingText("記者の運行予定", 1);
        // Editor catches up to 5 (edit B/C's final).
        assertFalse(reportIsTap(5));

        // 500 ms later, Stage 2/4 prefix Zenz rewrites 記者の -> 汽車の (same length, cursorStays=true).
        ShadowSystemClock.advanceBy(Duration.ofMillis(500));
        ic.setComposingText("汽車の運行予定", 1);
        // Immediate user tap on 汽|車の運行予定 (offset 1) must be accepted, not ignored as stale.
        assertTrue("user tap after fast burst + cursorStays rewrite must not be stale-ignored",
                reportIsTap(1));
    }

    @Test public void staleBetweenHitDoesNotAddRecoveryEntryForSupersededEdit() {
        // Edit A (same-length inner rewrite ending at 5, commitEnd=2) is immediately superseded
        // by Edit B moving the cursor to 6 via ownSelection (same text, cursor 5 -> 6).
        // If Edit A's late in-between (2) arrives, no recovery entry for Edit A's superseded
        // final (5) may be added (otherwise a real tap at 5 before 6 is reported is swallowed).
        rewriteSameLengthInnerPrefix();
        MozkeyBridge.testDisplayCursor = 6;
        ic.setComposingText("汽車の運行予定", 1);
        assertFalse("late in-between of superseded edit is not a tap", reportIsTap(2));
        assertTrue("real tap at superseded edit's old cursor (5) must be accepted",
                reportIsTap(5));
        assertFalse("late ownSelection (6) must still not become a false tap", reportIsTap(6));
    }
}
