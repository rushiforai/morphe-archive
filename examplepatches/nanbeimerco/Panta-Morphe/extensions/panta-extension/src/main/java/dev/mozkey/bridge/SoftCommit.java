package dev.mozkey.bridge;

import android.util.Log;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import java.util.ArrayDeque;

/**
 * Mozkey's "soft commit" for Gboard.
 *
 * Gboard keeps its sentence as composing text (underlined, not yet in the document). This wrapper
 * writes that text as ordinary committed text instead, while Gboard still believes it is
 * composing: later setComposingText calls rewrite the same range, so candidate selection and
 * further typing still change the sentence. To keep Gboard's belief consistent, a patch routes
 * Gboard's onUpdateSelection through {@link #fixSelection}, which reports the range that would
 * have been composing.
 */
public final class SoftCommit extends InputConnectionWrapper {
    private static final String TAG = "MozkeyBridge";
    private static final Object LOCK = new Object();
    private static SoftCommit current;
    private static InputConnection currentTarget;
    private static int fixedCandEnd = -1;
    /** Set while Mozkey itself reports a selection to Gboard: pass it through unchanged. */
    private static volatile boolean synthetic;

    /** Start of the soft-committed sentence in the editor, or -1 when there is none. */
    private int start = -1;
    /** The sentence text as last written to the editor. */
    private String written = "";
    /** Gboard set a composing region itself (reconversion): pass everything through. */
    private boolean native_;
    /** Last selection the editor reported. */
    private int selStart = -1;
    private int selEnd = -1;
    /**
     * Selections our own edits will produce: {cursor, compStart, compEnd, time}. The editor may
     * merge the updates of several edits into one, so some never come: an entry older than
     * {@link #EXPECT_MS} is dropped. Otherwise a later tap at the same place (back to the end of
     * the sentence, say) would pass for one of our edits, and Gboard would not move its cursor.
     */
    private final ArrayDeque<int[]> expected = new ArrayDeque<>();
    // Long: an editor busy while keys come fast reports old cursor positions late, and an old
    // one taken for a tap put the engine's cursor inside the sentence ("文字|文字").
    private static final int EXPECT_MS = 3000;

    private static int now() {
        return (int) android.os.SystemClock.uptimeMillis();
    }

    private final InputConnection target;

    private SoftCommit(InputConnection target) {
        super(target, true);
        this.target = target;
    }

    // Gboard checks that its connection equals the binding's; the wrapper stands for its target.
    @Override
    public boolean equals(Object o) {
        return o == this || o == target;
    }

    @Override
    public int hashCode() {
        return target.hashCode();
    }

    private static final boolean DEBUG = false;

    private static void d(String msg) {
        if (DEBUG) Log.d(TAG, msg);
        MozkeyBridge.trace("sc " + msg);  // test builds only
    }

    /** Called from the patched LatinIME.getCurrentInputConnection(). */
    public static InputConnection wrap(InputConnection ic) {
        if (ic == null) return null;
        synchronized (LOCK) {
            if (ic != currentTarget) {
                // Another editor (or the same one restarted): any open sentence belongs to the old one.
                if (current != null && current.start >= 0) SegmentStrip.onSentenceClosed();
                currentTarget = ic;
                current = new SoftCommit(ic);
                d("wrap " + ic.getClass().getName());
            }
            return current;
        }
    }

    /**
     * Called at the start of Gboard's onUpdateSelection. Returns the candidatesStart Gboard should
     * see; {@link #fixedCandEnd()} gives the matching candidatesEnd.
     */
    public static int fixSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd,
                                   int candStart, int candEnd) {
        synchronized (LOCK) {
            SoftCommit sc = current;
            fixedCandEnd = candEnd;
            if (sc == null || synthetic) return candStart;
            return sc.onSelection(newSelStart, newSelEnd, candStart, candEnd);
        }
    }

    public static int fixedCandEnd() {
        synchronized (LOCK) {
            return fixedCandEnd;
        }
    }

    // Runs under LOCK.
    private int onSelection(int ss, int se, int cs, int ce) {
        d("selection " + ss + "-" + se + " cand " + cs + "-" + ce + " start=" + start
            + " len=" + written.length() + " expected=" + expected.size());
        selStart = ss;
        selEnd = se;
        if (native_ || cs >= 0) {
            expected.clear();
            return cs;
        }
        if (ss == se) {
            // An update caused by one of our own edits: report the range as it was then.
            int t = now();
            while (!expected.isEmpty() && t - expected.peekFirst()[3] > EXPECT_MS) expected.pollFirst();
            int[] hit = null;
            for (int[] e : expected) {
                if (e[0] == ss) { hit = e; break; }
            }
            if (hit != null) {
                while (!expected.isEmpty() && expected.peekFirst() != hit) expected.pollFirst();
                expected.pollFirst();
                fixedCandEnd = hit[2];
                return hit[1];
            }
        }
        // A tap inside the open sentence: keep it open. Gboard sees the cursor inside its
        // composing range and moves the engine's cursor there (mozcjni.cc maps the offset), so
        // typing inserts at that point and the whole sentence stays rewritable.
        if (ss == se && start >= 0 && ss >= start && ss <= start + written.length()
                && stillInEditor(ss)) {
            fixedCandEnd = start + written.length();
            MozkeyBridge.tapCursor(ss - start);
            scheduleSnap();
            return start;
        }
        // Anywhere else: the sentence is closed and stays as written.
        if (start >= 0) {
            d("soft commit closed by selection " + ss + "-" + se);
            SegmentStrip.onSentenceClosed();
        }
        start = -1;
        written = "";
        expected.clear();
        return cs;
    }

    private static final android.os.Handler MAIN =
        new android.os.Handler(android.os.Looper.getMainLooper());

    /**
     * A tap inside a word whose kanji have no known boundary (今日) puts the engine's cursor at
     * the word's edge, but the editor keeps its cursor where the finger was, and typing went in
     * somewhere else than shown. Once the engine has answered, move the editor's cursor to where
     * the engine's is. Runs under LOCK.
     */
    private void scheduleSnap() {
        final SoftCommit self = this;
        Runnable snap = () -> {
            synchronized (LOCK) {
                if (current != self || native_ || start < 0 || selStart != selEnd) return;
                if (MozkeyBridge.tapPending()) return;  // the engine has not taken it yet
                int dc = MozkeyBridge.displayCursor();
                int at = start + (dc < 0 ? written.length() : Math.min(dc, written.length()));
                if (at != selStart) setSelection(at, at);
            }
        };
        MAIN.postDelayed(snap, 120);
        MAIN.postDelayed(snap, 300);
    }

    /**
     * Whether the sentence is still in the editor around cursor [at]. An app may clear or
     * replace the text itself (X after posting): then the sentence is gone, not tapped. Runs
     * under LOCK.
     */
    private boolean stillInEditor(int at) {
        try {
            int before = at - start;
            int after = start + written.length() - at;
            CharSequence b = before > 0 ? super.getTextBeforeCursor(before, 0) : "";
            CharSequence a = after > 0 ? super.getTextAfterCursor(after, 0) : "";
            return b != null && a != null && (b.toString() + a).equals(written);
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public boolean setComposingText(CharSequence text, int newCursorPosition) {
        synchronized (LOCK) {
            d("setComposingText '" + text + "' " + newCursorPosition + " start=" + start
                + " written='" + written + "' sel=" + selStart + " native=" + native_);
            if (native_) return super.setComposingText(text, newCursorPosition);
            String t = text == null ? "" : text.toString();
            if (start < 0) {
                if (t.isEmpty()) return true;
                if (selStart < 0) queryCursor();
                if (selStart < 0) {
                    // Position unknown: behave like stock Gboard for this sentence.
                    native_ = true;
                    return super.setComposingText(text, newCursorPosition);
                }
                start = Math.min(selStart, selEnd);
                if (selStart != selEnd) {
                    // Typing over a selection replaces it.
                    super.commitText("", 1);
                    selEnd = selStart = start;
                }
                written = "";
            }
            replace(t, newCursorPosition, !t.isEmpty());
            if (t.isEmpty()) {
                start = -1;
                written = "";
                SegmentStrip.onSentenceClosed();
            } else {
                written = t;
                SegmentStrip.onSentenceChanged();
            }
            return true;
        }
    }

    @Override
    public boolean commitText(CharSequence text, int newCursorPosition) {
        synchronized (LOCK) {
            d("commitText '" + text + "' start=" + start + " native=" + native_);
            boolean enter = MozkeyBridge.takeEnterCommit();
            boolean ok;
            if (native_) {
                native_ = false;
                ok = super.commitText(text, newCursorPosition);
            } else if (start < 0) {
                ok = super.commitText(text, newCursorPosition);
            } else {
                int sentenceStart = start;
                replace(text == null ? "" : text.toString(), newCursorPosition, false);
                start = -1;
                written = "";
                ok = true;
                SegmentStrip.onSentenceClosed();
                // An arrow key at the sentence's edge: step out of it, as in any text.
                int edge = MozkeyBridge.takeEdgeMove();
                if (edge == 0 && !enter && isBracketPair(text) && bracketCursorOn()) {
                    // A bare （） picked from the suggestions: type inside it.
                    super.setSelection(selStart - 1, selStart - 1);
                } else if (edge < 0 && sentenceStart > 0) {
                    super.setSelection(sentenceStart - 1, sentenceStart - 1);
                } else if (edge > 0) {
                    CharSequence after = super.getTextAfterCursor(1, 0);
                    if (after != null && after.length() > 0) {
                        super.setSelection(selStart + 1, selStart + 1);
                    }
                }
            }
            // The text was already in place: this Enter is the user's Enter, not a commit.
            if (enter) sendEnter();
            return ok;
        }
    }

    @Override
    public boolean finishComposingText() {
        synchronized (LOCK) {
            if (native_) {
                native_ = false;
                return super.finishComposingText();
            }
            if (start < 0) return super.finishComposingText();
            // The text is already committed; just forget the sentence.
            SegmentStrip.onSentenceClosed();
            start = -1;
            written = "";
            expected.clear();
            return true;
        }
    }

    @Override
    public boolean setSelection(int s, int e) {
        synchronized (LOCK) {
            if (!native_ && start >= 0 && s == e && s >= start && s <= start + written.length()) {
                expected.addLast(new int[] {s, start, start + written.length(), now()});
                selStart = selEnd = s;
            }
            return super.setSelection(s, e);
        }
    }

    @Override
    public boolean setComposingRegion(int s, int e) {
        synchronized (LOCK) {
            start = -1;
            written = "";
            expected.clear();
            native_ = true;
            return super.setComposingRegion(s, e);
        }
    }

    // Gboard on Android 13+ uses the TextAttribute variants; route them through the same logic.
    @Override
    public boolean setComposingText(CharSequence text, int newCursorPosition,
                                    android.view.inputmethod.TextAttribute attr) {
        synchronized (LOCK) {
            if (native_) return super.setComposingText(text, newCursorPosition, attr);
        }
        return setComposingText(text, newCursorPosition);
    }

    @Override
    public boolean commitText(CharSequence text, int newCursorPosition,
                              android.view.inputmethod.TextAttribute attr) {
        return commitText(text, newCursorPosition);
    }

    @Override
    public boolean setComposingRegion(int s, int e, android.view.inputmethod.TextAttribute attr) {
        return setComposingRegion(s, e);
    }

    /** Rewrites the open sentence after Mozkey changed it behind Gboard (segment strip). */
    static boolean rewrite(String text) {
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0 || text.isEmpty()) return false;
            sc.replace(text, 1, true);
            sc.written = text;
            return true;
        }
    }

    /**
     * Tells Gboard the cursor moved to [offset] inside the open sentence, which makes it send
     * MOVE_CURSOR to the engine (answered with the segment the strip asked for). The editor's
     * cursor does not move. Main thread.
     */
    static boolean pokeCursor(android.inputmethodservice.InputMethodService ims, int offset) {
        int s, e;
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0) return false;
            s = sc.start;
            e = sc.start + sc.written.length();
        }
        int at = Math.max(s, Math.min(e, s + offset));
        synthetic = true;
        try {
            ims.onUpdateSelection(e, e, at, at, s, e);
        } finally {
            synthetic = false;
        }
        return true;
    }

    /**
     * Pokes at the end of the open sentence (the engine's delayed live conversion). Gboard sends
     * nothing for a move to where its cursor already is, so this moves it one back (which the
     * engine ignores) and then to the end. Main thread.
     */
    static boolean pokeEnd(android.inputmethodservice.InputMethodService ims) {
        int s, e;
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0 || sc.written.length() == 0) return false;
            s = sc.start;
            e = sc.start + sc.written.length();
        }
        synthetic = true;
        try {
            ims.onUpdateSelection(e, e, e - 1, e - 1, s, e);
            ims.onUpdateSelection(e - 1, e - 1, e, e, s, e);
        } finally {
            synthetic = false;
        }
        return true;
    }

    private static final String BRACKET_PAIRS = "（）()「」『』【】［］[]〔〕｛｝{}〈〉《》〘〙〖〗＜＞<>“”‘’";

    /** [t] is exactly an opening and a closing bracket (mozcjni.cc IsBracketPair). */
    private static boolean isBracketPair(CharSequence t) {
        if (t == null || t.length() != 2) return false;
        for (int i = 0; i + 1 < BRACKET_PAIRS.length(); i += 2) {
            if (t.charAt(0) == BRACKET_PAIRS.charAt(i) && t.charAt(1) == BRACKET_PAIRS.charAt(i + 1)) return true;
        }
        return false;
    }

    private static boolean bracketCursorOn() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        return ims == null || Settings.bool(ims, Settings.BRACKET_CURSOR, true);
    }

    /** Lets the editor handle Enter: a new line, or its action (search, send...) when single-line. */
    private void sendEnter() {
        d("enter after soft commit");
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        android.view.inputmethod.EditorInfo ei = ims != null ? ims.getCurrentInputEditorInfo() : null;
        if (ei != null) {
            // Some editors (X's composer, for one) ignore a synthetic Enter key: do what Gboard does.
            int cls = ei.inputType & android.text.InputType.TYPE_MASK_CLASS;
            boolean multiLine = cls == android.text.InputType.TYPE_CLASS_TEXT
                && (ei.inputType & android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
            int action = ei.imeOptions & android.view.inputmethod.EditorInfo.IME_MASK_ACTION;
            boolean noAction = (ei.imeOptions & android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
                || action == android.view.inputmethod.EditorInfo.IME_ACTION_NONE
                || action == android.view.inputmethod.EditorInfo.IME_ACTION_UNSPECIFIED;
            if (multiLine && noAction) {
                super.commitText("\n", 1);
                return;
            }
            if (!noAction) {
                super.performEditorAction(action);
                return;
            }
        }
        long now = android.os.SystemClock.uptimeMillis();
        int flags = android.view.KeyEvent.FLAG_SOFT_KEYBOARD | android.view.KeyEvent.FLAG_KEEP_TOUCH_MODE;
        super.sendKeyEvent(new android.view.KeyEvent(now, now, android.view.KeyEvent.ACTION_DOWN,
            android.view.KeyEvent.KEYCODE_ENTER, 0, 0, android.view.KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags));
        super.sendKeyEvent(new android.view.KeyEvent(now, now, android.view.KeyEvent.ACTION_UP,
            android.view.KeyEvent.KEYCODE_ENTER, 0, 0, android.view.KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags));
    }

    /** Reads the cursor from the editor when no selection update has arrived yet. */
    private void queryCursor() {
        android.view.inputmethod.ExtractedText et =
            super.getExtractedText(new android.view.inputmethod.ExtractedTextRequest(), 0);
        if (et == null || et.selectionStart < 0) return;
        selStart = et.startOffset + et.selectionStart;
        selEnd = et.startOffset + et.selectionEnd;
    }

    /** Replaces [start, start + written) with t as committed text. Runs under LOCK. */
    private void replace(String t, int newCursorPosition, boolean stillComposing) {
        int end = start + written.length();
        int cursor = newCursorPosition > 0
            ? start + t.length() + newCursorPosition - 1
            : start + newCursorPosition;
        // Inserting inside the sentence: the cursor goes where the engine's is.
        int dc = stillComposing ? MozkeyBridge.displayCursor() : -1;
        boolean inner = dc >= 0 && dc < t.length();
        if (inner) cursor = start + dc;
        super.beginBatchEdit();
        try {
            if (written.isEmpty()) {
                super.commitText(t, newCursorPosition);
            } else if (super.setComposingRegion(start, end)) {
                super.commitText(t, newCursorPosition);
            } else {
                // Editors without composing regions: delete the old text before the cursor.
                super.setSelection(end, end);
                super.deleteSurroundingText(written.length(), 0);
                super.commitText(t, newCursorPosition);
            }
            // Inside the batch, so the editor reports one selection only.
            if (inner) super.setSelection(cursor, cursor);
        } finally {
            super.endBatchEdit();
        }
        expected.addLast(stillComposing ? new int[] {cursor, start, start + t.length(), now()}
                                        : new int[] {cursor, -1, -1, now()});
        while (expected.size() > 32) expected.pollFirst();
        selStart = selEnd = cursor;
    }
}
