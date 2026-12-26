package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.util.ArrayDeque;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** An editor that reports the cursor late: the next sentence begins behind the one just fixed. */
@RunWith(RobolectricTestRunner.class)
public class SlowEditorTest {
    /** Text, a cursor, and reports of the cursor kept until they are let go. */
    private static final class Editor extends BaseInputConnection {
        final StringBuilder text = new StringBuilder();
        final ArrayDeque<Integer> reports = new ArrayDeque<>();
        boolean mute;
        int s, e, cs = -1, ce = -1, batch, told, asked;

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
            return text.substring(Math.max(0, s - n), s);
        }

        @Override public CharSequence getTextAfterCursor(int n, int f) {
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
        app = new Editor(new View(RuntimeEnvironment.getApplication()));
        ic = SoftCommit.wrap(app);
        report(0);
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
}
