package dev.mozkey.bridge;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** The first segments fixed by themselves (Settings.AUTO_COMMIT): the sentence goes on after them. */
@RunWith(RobolectricTestRunner.class)
public class AutoCommitTest {
    private static final class Editor extends BaseInputConnection {
        final StringBuilder text = new StringBuilder();
        int s, e, cs = -1, ce = -1, edits;

        Editor(View v) {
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
            edits++;
            return true;
        }

        @Override public boolean setSelection(int a, int b) {
            s = a;
            e = b;
            return true;
        }

        @Override public CharSequence getTextBeforeCursor(int n, int f) {
            return text.substring(Math.max(0, s - n), s);
        }

        @Override public CharSequence getTextAfterCursor(int n, int f) {
            return text.substring(e, Math.min(text.length(), e + n));
        }

        @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int f) {
            ExtractedText t = new ExtractedText();
            t.text = text.toString();
            t.selectionStart = s;
            t.selectionEnd = e;
            return t;
        }
    }

    private Editor app;
    private SoftCommit sc;

    @Before public void setUp() {
        SoftCommit.testEnterMode = null;
        MozkeyBridge.testEnterCommit = false;
        MozkeyBridge.testCommitCursor = MozkeyBridge.testDisplayCursor = -1;
        MozkeyBridge.testHead = null;
        app = new Editor(new View(RuntimeEnvironment.getApplication()));
        sc = (SoftCommit) SoftCommit.wrap(app);
        SoftCommit.fixSelection(0, 0, 0, 0, -1, -1);
    }

    @After public void tearDown() {
        MozkeyBridge.testHead = null;
        MozkeyBridge.testEnterCommit = false;
        SoftCommit.dropCommitMarks();
    }

    @Test public void theSentenceGoesOn() {
        sc.setComposingText("今日は天気が良い", 1);
        int edits = app.edits;
        MozkeyBridge.testHead = "今日は";
        sc.commitText("今日は", 1);
        assertEquals("nothing is written for it", edits, app.edits);
        assertTrue(SoftCommit.sentenceOpen());
        sc.setComposingText("天気が良いk", 1);
        assertEquals("今日は天気が良いk", app.text.toString());
        sc.setComposingText("天気が酔いから", 1);
        assertEquals("今日は天気が酔いから", app.text.toString());
        // The editor's report: to Gboard the sentence begins after what was fixed.
        assertEquals(3, SoftCommit.fixSelection(9, 9, 10, 10, -1, -1));
        assertEquals(10, SoftCommit.fixedCandEnd());
        sc.commitText("天気が良いから", 1);
        assertEquals("今日は天気が良いから", app.text.toString());
        assertFalse(SoftCommit.sentenceOpen());
    }

    @Test public void enterIsNotForIt() {
        SoftCommit.testEnterMode = Settings.ENTER_NEWLINE;
        sc.setComposingText("今日は天気", 1);
        MozkeyBridge.testHead = "今日は";
        MozkeyBridge.testEnterCommit = true;
        sc.commitText("今日は", 1);
        assertTrue(MozkeyBridge.takeEnterCommit());
        assertEquals("今日は天気", app.text.toString());
    }

    @Test public void notWhatIsShown() {
        sc.setComposingText("京は天気", 1);
        MozkeyBridge.testHead = "今日は";
        sc.commitText("今日は", 1);
        sc.setComposingText("天気が", 1);
        assertEquals("今日は天気が", app.text.toString());
    }

    @Test public void anOrdinaryCommit() {
        sc.setComposingText("今日は天気", 1);
        sc.commitText("今日は", 1);
        assertFalse(SoftCommit.sentenceOpen());
        assertEquals("今日は", app.text.toString());
    }

    @Test public void theMarkMovesAlong() {
        assertEquals("てんき", SegmentStrip.without("きょうは", "きょうはてんき"));
        assertNull(SegmentStrip.without("きょうは", "あしたは"));
        assertNull(SegmentStrip.without("きょうは", (String) null));
        assertArrayEquals(new String[] {"1", "2", "てんき"},
            SegmentStrip.without("きょうは", new String[] {"5", "2", "きょうはてんき"}));
        assertNull(SegmentStrip.without("きょうは", new String[] {"0", "2", "きょうは"}));
        assertNull(SegmentStrip.without("きょうは", (String[]) null));
    }

    @Test public void settings() {
        int found = 0;
        for (Settings.Section s : Settings.SECTIONS) {
            for (Settings.Item i : s.items) {
                if (Settings.AUTO_COMMIT.equals(i.key)) {
                    ++found;
                    assertEquals("0", i.def);
                } else if (Settings.TYPO_STRENGTH.equals(i.key) || Settings.TAP_STRENGTH.equals(i.key)) {
                    ++found;
                    assertEquals(Settings.STRENGTH_NORMAL, i.def);
                    assertArrayEquals(new String[] {"weak", "normal", "strong"}, i.values);
                }
            }
        }
        assertEquals(3, found);
    }
}
