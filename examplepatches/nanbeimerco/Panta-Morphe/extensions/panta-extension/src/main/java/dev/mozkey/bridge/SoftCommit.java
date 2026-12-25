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
    /**
     * The sentence a selection elsewhere closed, and when: Gboard may still be answering a
     * command sent before (a cursor poke) with that sentence as its composing text, which
     * would write it again at the new cursor.
     */
    private String closedText = "";
    private long closedAt;
    /** The text before the open sentence, for WordOffer (null: not asked). */
    private String beforeSentence, afterSentence = "";
    /** Gboard set a composing region itself (reconversion): pass everything through. */
    private boolean native_;
    /** Last selection the editor reported. */
    private int selStart = -1;
    private int selEnd = -1;
    /**
     * Selections our own edits will produce: {cursor, compStart, compEnd, time, edit, between,
     * final cursor, own}. [own]: 1 for our rewrites and cursor moves, 0 for Gboard's own
     * setSelection (space bar drag), whose MOVE_CURSOR the engine must follow. [between]: some editors (com.android.notes) report one more selection per
     * rewrite, where the old and the new text part, and may report it after the final one. The editor may
     * merge the updates of several edits into one, so some never come: an entry older than
     * {@link #EXPECT_MS} is dropped. Otherwise a later tap at the same place (back to the end of
     * the sentence, say) would pass for one of our edits, and Gboard would not move its cursor.
     */
    private final ArrayDeque<int[]> expected = new ArrayDeque<>();
    private int editSeq;
    // Long: an editor busy while keys come fast reports old cursor positions late, and an old
    // one taken for a tap put the engine's cursor inside the sentence ("文字|文字").
    private static final int EXPECT_MS = 3000;
    /**
     * An in-between cursor of a rewrite is reported only by editors that do not merge the
     * batch, and then at once. Most merge it, so the entry is never used: waited for 3 s, it
     * took the user's tap there (the end of the unchanged part, 田園|都市線) for ours.
     */
    private static final int BETWEEN_MS = 150;
    /**
     * The sentence's end as an in-between cursor of a rewrite inside it: an editor that reports
     * it does so within tens of ms. Kept 400 ms, it took the user's tap at the end right after
     * typing inside (Discord: 画像を| then a tap at the end went back inside).
     */
    private static final int END_BETWEEN_MS = 150;

    private static int now() {
        return (int) android.os.SystemClock.uptimeMillis();
    }

    private final InputConnection target;
    /** True when target is an in-process EditText connection (e.g. Gboard Translate / search box). */
    private final boolean inlineEditor;

    private SoftCommit(InputConnection target) {
        super(target, true);
        this.target = target;
        String cls = target.getClass().getName();
        this.inlineEditor = cls.contains("EditableInputConnection") || cls.contains("EditTextOnKeyboard");
    }

    private boolean passThroughInline() {
        return inlineEditor || SegmentStrip.isInlineEditorActive();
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
        // Inside commitContent: InputMethodService.exposeContent grants the editor read access
        // to the image only if getCurrentInputConnection() is the very connection that asks.
        if (exposing) return ic;
        synchronized (LOCK) {
            if (ic != currentTarget) {
                // Another editor (or the same one restarted): any open sentence belongs to the old one.
                if (current != null && current.start >= 0) SegmentStrip.onSentenceClosed();
                currentTarget = ic;
                current = new SoftCommit(ic);
                current.refreshMeltypeContext();
                SegmentStrip.refreshInlineEditor();
                WordOffer.editorReplaced();
                d("wrap " + ic.getClass().getName() + (current.inlineEditor ? " (inline)" : ""));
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
        final boolean unchanged = ss == se && selStart == ss && selEnd == se;
        if (WordOffer.capturing() && start >= 0) {
            // The sentence put aside while a word is registered from it: late reports of our own
            // edits change nothing; the cursor moved by the user, the sentence stays as it is.
            boolean own = unchanged;
            for (int[] e : expected) own |= ss == se && e[0] == ss && now() - e[3] <= EXPECT_MS;
            if (!own && selStart >= 0) {
                WordOffer.captureLeft();
                start = -1;
                written = "";
                expected.clear();
            }
            selStart = ss;
            selEnd = se;
            return cs;
        }
        if (WordOffer.capturing() && !unchanged && selStart >= 0) WordOffer.captureLeft();
        selStart = ss;
        selEnd = se;
        if (passThroughInline() || native_ || cs >= 0) {
            if (passThroughInline() && start >= 0) {
                start = -1;
                written = "";
                SegmentStrip.onSentenceClosed();
            }
            expected.clear();
            return cs;
        }
        if (ss == se) {
            // An update caused by one of our own edits: report the range as it was then.
            int t = now();
            while (!expected.isEmpty() && t - expected.peekFirst()[3] > EXPECT_MS) expected.pollFirst();
            expected.removeIf(e -> e[5] == 1
                && t - e[3] > (e.length > 8 && e[8] == 1 ? END_BETWEEN_MS : BETWEEN_MS));
            int[] hit = null;
            for (int[] e : expected) {
                // Reports arrive in order, so the oldest edit that leads there is this one; a
                // newer edit can end at the same cursor (しxy, しゃ, しゃr), and taking it would
                // drop the entries the late reports still need.
                if (e[0] == ss) { hit = e; break; }
            }
            if (hit != null && hit[5] == 1 && hit[4] != editSeq) {
                // An older edit's in-between cursor, where the latest edit also ends: the
                // editor has caught up with the latest edit. Taking the older one would leave
                // the latest edit's entry waiting, and the user's taps look stale for 3 s.
                for (int[] e : expected) {
                    if (e[0] == ss && e[5] == 0 && e[4] == editSeq) { hit = e; break; }
                }
            }
            if (hit == null && start >= 0 && ss == start + written.length()) {
                // Some editors leave the cursor at the end of the sentence after a rewrite
                // inside it (a zenz correction of the part after the cursor, 着て -> 来て)
                // instead of after the replaced text: the latest edit's in-between cursor,
                // not a tap (a tap there moved the cursor to the end).
                for (int[] e : expected) {
                    if (e[5] == 1 && e[4] == editSeq) { hit = e; break; }
                }
                if (hit != null) d("end of the sentence taken as the rewrite's in-between cursor");
            }
            // If consecutive following entries are ownSelection snaps to the same cursor
            // (the editor coalesces redundant setSelection calls), consume them together
            // so no leftover entry traps subsequent taps.
            if (hit != null && hit[5] == 0 && hit[7] == 1) {
                for (int[] e : expected) {
                    if (e[4] <= hit[4]) continue;
                    if (e[0] == ss && e[5] == 0 && e[7] == 1 && e.length > 9 && e[9] == 1) {
                        hit = e;
                    } else {
                        break;
                    }
                }
            }
            if (hit != null) {
                // Older edits are done; the other selection of the same edit may still come.
                final int edit = hit[4];
                final int[] h = hit;
                expected.removeIf(e -> e == h || e[4] < edit);
                fixedCandEnd = hit[2];
                // A report of our own edit: a MOVE_CURSOR Gboard sends for it is not the user's.
                if (hit[7] == 1 && hit[1] >= 0) ignoreMove(ss - hit[1]);
                if (hit[5] == 1) {
                    // In between: to Gboard the sentence ends at this cursor, as it did at that
                    // moment of the rewrite; else it sees the cursor inside and moves the engine's.
                    fixedCandEnd = ss;
                    keepCursorAt(ss, hit[6], edit);
                }
                return hit[1];
            }
        }
        // The cursor where it already was: a late report of a rewrite that kept it (no entry
        // is waited for those), not a tap.
        if (unchanged && start >= 0 && ss >= start && ss <= start + written.length()) {
            d("selection unchanged " + ss + ": not a tap");
            fixedCandEnd = ss;
            ignoreMove(ss - start);
            return start;
        }
        // A report of our own edits that we did not predict (the editor coalesced or lagged
        // behind a burst of glide taps), while edits of ours are still unreported: not a tap.
        // Only text rewrites (replace) count as pending here: an ownSelection cursor snap must
        // not swallow a user tap, otherwise tap -> ignored -> snap -> new ownSelection loops forever.
        if (ss == se && start >= 0 && ss >= start && ss <= start + written.length()) {
            boolean pending = false;
            for (int[] e : expected) {
                if (e[5] == 0 && !(e.length > 9 && e[9] == 1)) {
                    pending = true;
                    break;
                }
            }
            if (pending) {
                d("stale selection " + ss + " ignored");
                fixedCandEnd = ss;
                ignoreMove(ss - start);
                return start;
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
            closedText = written;
            closedAt = android.os.SystemClock.uptimeMillis();
            if (beforeSentence != null) WordOffer.sentenceFixed(beforeSentence, afterSentence, written, "", "");
            SegmentStrip.onSentenceClosed();
        }
        WordOffer.editorChanged();
        start = -1;
        written = "";
        expected.clear();
        refreshMeltypeContext();
        return cs;
    }

    private static final android.os.Handler MAIN =
        new android.os.Handler(android.os.Looper.getMainLooper());

    /**
     * Gboard may answer a report of our own edit with a MOVE_CURSOR to it (it sees the cursor
     * short of the sentence it holds): the engine drops a move to [offset] for a moment, so its
     * cursor stays put (a zenz rewrite's in-between cursor put it inside the sentence, and
     * Backspace then deleted there). Should the report have been the user's tap after all, the
     * editor's cursor goes back to the engine's (scheduleSnap) instead of the two parting.
     * Runs under LOCK.
     */
    private void ignoreMove(int offset) {
        if (offset < 0) return;
        MozkeyBridge.ignoreMove(offset);
        scheduleSnap();
    }

    /**
     * The in-between selection of a rewrite came last: if the editor really left its cursor
     * there (no later report), put it back where the edit ended. Runs under LOCK. Only for the
     * latest edit, and only inside the sentence as it is now: an older edit's report can end at
     * the same cursor after the sentence shrank (a zenz correction), and its end would then be
     * past the sentence (after a line break, say).
     */
    private void keepCursorAt(final int between, final int end, final int edit) {
        if (between == end) return;
        final SoftCommit self = this;
        MAIN.postDelayed(() -> {
            synchronized (LOCK) {
                if (current != self || native_ || start < 0 || WordOffer.capturing()) return;
                if (selStart != between || selEnd != between) return;
                if (edit != editSeq || end < start || end > start + written.length()) {
                    d("cursor stays at " + between + " (stale edit " + edit + "/" + editSeq + ", end " + end + ")");
                    return;
                }
                d("cursor back from " + between + " to " + end);
                ownSelection(end, end);
            }
        }, 150);
    }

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
                if (current != self || native_ || start < 0 || WordOffer.capturing()) return;
                if (MozkeyBridge.tapPending()) return;  // the engine has not taken it yet
                // Where the editor's cursor really is: a quick tap right after a rewrite can
                // leave it where our own setSelection put it although the tap was reported last.
                queryCursor();
                if (selStart != selEnd) return;
                int dc = MozkeyBridge.displayCursor();
                int at = start + (dc < 0 ? written.length() : Math.min(dc, written.length()));
                if (at != selStart) {
                    d("snap cursor " + selStart + " -> " + at);
                    ownSelection(at, at);
                }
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
            if (passThroughInline()) {
                if (start >= 0) {
                    start = -1;
                    written = "";
                    expected.clear();
                    SegmentStrip.onSentenceClosed();
                }
                return super.setComposingText(text, newCursorPosition);
            }
            if (WordOffer.capturing()) {
                WordOffer.captureComposing(text == null ? "" : text.toString());
                return true;
            }
            if (native_) return super.setComposingText(text, newCursorPosition);
            String t = text == null ? "" : text.toString();
            if (start < 0) {
                if (t.isEmpty()) return true;
                if (!closedText.isEmpty() && t.equals(closedText)
                        && android.os.SystemClock.uptimeMillis() - closedAt < 800) {
                    // A late answer to a command sent while the sentence was open.
                    d("late composing text of the closed sentence ignored");
                    closedText = "";
                    return true;
                }
                closedText = "";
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
                beforeSentence = WordOffer.on() ? textAt() : null;
                afterSentence = beforeSentence == null ? "" : textNext();
                if (beforeSentence != null) WordOffer.sentenceOpened(beforeSentence, afterSentence);
            }
            // Backspace in （|） with only the closing bracket open (the engine dropped it):
            // the opening one before it goes too.
            boolean pairGone = false;
            if (t.isEmpty() && written.length() == 1 && start > 0 && selStart == start && selEnd == start) {
                CharSequence before = super.getTextBeforeCursor(1, 0);
                pairGone = before != null && before.length() == 1
                    && isBracketPair("" + before.charAt(0) + written.charAt(0));
            }
            replace(t, newCursorPosition, !t.isEmpty());
            if (pairGone) {
                d("empty bracket pair deleted");
                super.deleteSurroundingText(1, 0);
            }
            if (t.isEmpty()) {
                start = -1;
                written = "";
                if (beforeSentence != null) WordOffer.sentenceDropped();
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
            if (passThroughInline()) {
                if (start >= 0) {
                    start = -1;
                    written = "";
                    expected.clear();
                    SegmentStrip.onSentenceClosed();
                }
                native_ = false;
                // Gboard's own editor handles Enter and Space itself: the engine's marks for this
                // commit are dropped here, else the next commit elsewhere would act on them
                dropCommitMarks();
                return super.commitText(text, newCursorPosition);
            }
            if (WordOffer.capturing()) {
                boolean byEnter = MozkeyBridge.takeEnterCommit(), bySpace = MozkeyBridge.takeSpaceCommit();
                dropCommitMarks();
                WordOffer.captureCommit(text == null ? "" : text.toString(),
                    byEnter || "\n".contentEquals(text == null ? "" : text), bySpace);
                return true;
            }
            boolean enter = MozkeyBridge.takeEnterCommit();
            boolean space = MozkeyBridge.takeSpaceCommit();
            int commitCursor = MozkeyBridge.takeCommitCursor();
            boolean meltypeEn = MozkeyBridge.takeMeltypeEnglishCommit();
            boolean ok;
            char spacePrev = lastChar(text);
            String plain = space ? null : plainSpace(text);
            if (plain != null) {
                // Space with no sentence open: the width the setting asks for.
                ok = super.commitText(plain, newCursorPosition);
            } else if (native_) {
                native_ = false;
                ok = super.commitText(text, newCursorPosition);
            } else if (start < 0) {
                ok = super.commitText(text, newCursorPosition);
            } else {
                int sentenceStart = start;
                // Enter or Space with the cursor inside the sentence (or at its start, as inside
                // （|）): the line break or the space goes there, not at its end.
                String committed = text == null ? "" : text.toString();
                int enterAt = (enter || space) && selStart == selEnd && selStart >= start
                    && selStart < start + written.length() && committed.equals(written) ? selStart : -1;
                replace(committed, newCursorPosition, false);
                int spaceIdx = committed.length();
                if (enterAt >= 0) {
                    d((enter ? "enter" : "space") + " inside the sentence at " + enterAt);
                    super.setSelection(enterAt, enterAt);
                    selStart = selEnd = enterAt;
                    spaceIdx = enterAt - sentenceStart;
                } else if (commitCursor >= 0 && commitCursor < committed.length()) {
                    // A mark fixed the sentence inside it: the cursor stays after the mark.
                    d("committed inside the sentence, cursor at " + (sentenceStart + commitCursor));
                    super.setSelection(sentenceStart + commitCursor, sentenceStart + commitCursor);
                    selStart = selEnd = sentenceStart + commitCursor;
                    spaceIdx = commitCursor;
                }
                if (space) {
                    if (spaceIdx > 0 && spaceIdx <= committed.length()) {
                        spacePrev = committed.charAt(spaceIdx - 1);
                    } else if (spaceIdx == 0) {
                        CharSequence before = super.getTextBeforeCursor(1, 0);
                        spacePrev = (before != null && before.length() > 0)
                            ? before.charAt(before.length() - 1) : 0;
                    }
                }
                start = -1;
                written = "";
                ok = true;
                if (beforeSentence != null) {
                    WordOffer.sentenceFixed(beforeSentence, afterSentence, committed, MozkeyBridge.takeCommitSegments(),
                        enter ? "\n" : space ? (meltypeEn ? " " : spaceAfter(spacePrev)) : "");
                }
                SegmentStrip.onSentenceClosed();
                // An arrow key at the sentence's edge: step out of it, as in any text.
                int edge = MozkeyBridge.takeEdgeMove();
                if (edge == 0 && !enter && !space && isBracketPair(text) && bracketCursorOn()) {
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
            // Space fixed the sentence (the engine made it SUBMIT); now the space itself.
            if (space) super.commitText(meltypeEn ? " " : spaceAfter(spacePrev), 1);
            refreshMeltypeContext();
            return ok;
        }
    }

    /** The cursor sits in an empty bracket pair, outside any open sentence: （|）. */
    private boolean inEmptyPair() {
        if (native_ || start >= 0) return false;
        CharSequence sel = super.getSelectedText(0);
        if (sel != null && sel.length() > 0) return false;
        CharSequence b = super.getTextBeforeCursor(1, 0);
        CharSequence a = super.getTextAfterCursor(1, 0);
        return b != null && a != null && b.length() == 1 && a.length() == 1
            && isBracketPair("" + b.charAt(0) + a.charAt(0));
    }

    private boolean pairKeyDown;

    /** Set while an image, GIF or sticker goes to the editor (main thread). */
    private static volatile boolean exposing;

    @Override
    public boolean commitContent(android.view.inputmethod.InputContentInfo info, int flags,
                                 android.os.Bundle opts) {
        // Wrapped, getCurrentInputConnection() was not the connection exposeContent got, which
        // then gave the editor no permission for the image (Discord: "Failed to find provider
        // info ... fileprovider").
        exposing = true;
        try {
            return super.commitContent(info, flags, opts);
        } finally {
            exposing = false;
        }
    }

    @Override
    public boolean deleteSurroundingText(int before, int after) {
        synchronized (LOCK) {
            if (WordOffer.capturing()) {
                WordOffer.captureDelete(before == 0 && after > 0);
                return true;
            }
            if (before == 1 && after == 0 && inEmptyPair()) {
                d("empty bracket pair deleted");
                return super.deleteSurroundingText(1, 1);
            }
            return super.deleteSurroundingText(before, after);
        }
    }

    @Override
    public boolean sendKeyEvent(android.view.KeyEvent e) {
        synchronized (LOCK) {
            if (WordOffer.capturing()) {
                if (e.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                    int k = e.getKeyCode();
                    if (k == android.view.KeyEvent.KEYCODE_DEL) WordOffer.captureDelete(false);
                    if (k == android.view.KeyEvent.KEYCODE_FORWARD_DEL) WordOffer.captureDelete(true);
                    if (k == android.view.KeyEvent.KEYCODE_ENTER) WordOffer.captureEnter();
                    if (k == android.view.KeyEvent.KEYCODE_DPAD_LEFT) WordOffer.captureMove(-1);
                    if (k == android.view.KeyEvent.KEYCODE_DPAD_RIGHT) WordOffer.captureMove(1);
                }
                return true;
            }
            if (e.getKeyCode() == android.view.KeyEvent.KEYCODE_DEL && e.hasNoModifiers()) {
                if (e.getAction() == android.view.KeyEvent.ACTION_DOWN && inEmptyPair()) {
                    d("empty bracket pair deleted");
                    pairKeyDown = true;
                    super.deleteSurroundingText(1, 1);
                    refreshMeltypeContext();
                    return true;
                }
                if (e.getAction() == android.view.KeyEvent.ACTION_UP && pairKeyDown) {
                    pairKeyDown = false;
                    return true;
                }
            }
            if (e.getKeyCode() == android.view.KeyEvent.KEYCODE_SPACE && e.hasNoModifiers()) {
                String plain = plainSpace(" ");
                if (plain != null) {
                    if (e.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                        super.commitText(plain, 1);
                        refreshMeltypeContext();
                    }
                    return true;
                }
            }
            return super.sendKeyEvent(e);
        }
    }

    // ------------------------------------------------------------------ space (Settings.SPACE)

    private static String spaceMode() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        if (ims == null) return Settings.SPACE_MODE;
        return Settings.string(ims, Settings.SPACE, Settings.SPACE_MODE);
    }

    /**
     * A lone space Gboard types with no sentence open, in the width the setting asks for; null
     * to leave it as it is (not a space, a sentence open, the setting off, not Japanese).
     */
    private String plainSpace(CharSequence text) {
        if (text == null || native_ || start >= 0) return null;
        String t = text.toString();
        if (!t.equals(" ") && !t.equals("\u3000")) return null;
        if (Settings.SPACE_CANDIDATE.equals(spaceMode()) || !japaneseKeyboard()) return null;
        CharSequence before = super.getTextBeforeCursor(1, 0);
        return spaceAfter(before == null || before.length() == 0 ? 0 : before.charAt(before.length() - 1));
    }

    private static char lastChar(CharSequence t) {
        return t == null || t.length() == 0 ? 0 : t.charAt(t.length() - 1);
    }

    /** The space to type after [prev] (0: nothing before it). */
    private static String spaceAfter(char prev) {
        if (halfWidthField()) return " ";
        String mode = spaceMode();
        if (Settings.SPACE_HALF.equals(mode)) return " ";
        if (Settings.SPACE_FULL.equals(mode)) return "\u3000";
        if (Settings.SPACE_MODE.equals(mode)) {
            // Japanese keys: full width. English (the engine in Latin mode, or an English word
            // or number just typed on the Japanese keys: vivo x fold 3) or the symbol and number
            // keys (no letter or kana keys showing): half width.
            int m = MozkeyBridge.inputMode();
            if (m == 3 || m == 4) return " ";
            if ((prev >= 'a' && prev <= 'z') || (prev >= 'A' && prev <= 'Z') || (prev >= '0' && prev <= '9')) {
                return " ";
            }
            return Glide.lettersShowing() ? "\u3000" : " ";
        }
        // After English, digits or ASCII symbols (a half-width space too): half width. After
        // Japanese, full-width punctuation, a line break or nothing: full width.
        boolean half = (prev > ' ' && prev < 0x7F) || prev == ' ' || (prev >= 0xFF61 && prev <= 0xFF9F);
        return half ? " " : "\u3000";
    }

    /** A sentence is open in the editor (soft-committed, still Mozkey's). */
    static boolean sentenceOpen() {
        synchronized (LOCK) {
            return current != null && current.start >= 0;
        }
    }

    /** The text before and after the cursor (WordMaker.WINDOW characters each at most), or null. */
    static String[] textAround() {
        synchronized (LOCK) {
            if (current == null || current.start >= 0) return null;
            String b = current.textAt();
            return b == null ? null : new String[] {b, current.textNext()};
        }
    }

    private String textNext() {
        try {
            CharSequence a = super.getTextAfterCursor(WordMaker.WINDOW, 0);
            return a == null ? "" : a.toString();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String textAt() {
        try {
            CharSequence b = super.getTextBeforeCursor(WordMaker.WINDOW, 0);
            return b == null ? null : b.toString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Gboard composes a reading for WordOffer, [length] characters that are not in the editor: tells
     * it the cursor moved to their start, so that it asks the engine (which drops them). Main thread.
     */
    static boolean pokeCaptured(android.inputmethodservice.InputMethodService ims, int length) {
        int s;
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null) return false;
            if (sc.selStart < 0) sc.queryCursor();
            s = Math.max(0, sc.selStart);
        }
        synthetic = true;
        try {
            ims.onUpdateSelection(s + length, s + length, s, s, s, s + length);
        } finally {
            synthetic = false;
        }
        return true;
    }

    // While a word or its reading is typed for WordOffer, Gboard sees that field, not the editor.

    @Override
    public CharSequence getTextBeforeCursor(int n, int flags) {
        if (WordOffer.capturing()) {
            String t = WordOffer.captureText(false);
            return t.substring(Math.max(0, t.length() - n));
        }
        return super.getTextBeforeCursor(n, flags);
    }

    @Override
    public CharSequence getTextAfterCursor(int n, int flags) {
        if (WordOffer.capturing()) {
            String t = WordOffer.captureText(true);
            return t.substring(0, Math.min(n, t.length()));
        }
        return super.getTextAfterCursor(n, flags);
    }

    @Override
    public CharSequence getSelectedText(int flags) {
        return WordOffer.capturing() ? null : super.getSelectedText(flags);
    }

    @Override
    public boolean performEditorAction(int action) {
        if (WordOffer.capturing()) {
            WordOffer.captureEnter();
            return true;
        }
        return super.performEditorAction(action);
    }

    static boolean inPasswordField() {
        return passwordField();
    }

    private static boolean passwordField() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        android.view.inputmethod.EditorInfo ei = ims != null ? ims.getCurrentInputEditorInfo() : null;
        if (ei == null) return false;
        int cls = ei.inputType & android.text.InputType.TYPE_MASK_CLASS;
        if (cls != android.text.InputType.TYPE_CLASS_TEXT) return false;
        int v = ei.inputType & android.text.InputType.TYPE_MASK_VARIATION;
        return v == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
    }

    private void refreshMeltypeContext() {
        try {
            boolean pw = passwordField();
            if (pw) {
                MeltypeBridge.updateEditorContext(null, null, true);
                return;
            }
            CharSequence b = super.getTextBeforeCursor(64, 0);
            CharSequence a = super.getTextAfterCursor(16, 0);
            MeltypeBridge.updateEditorContext(
                b == null ? "" : b.toString(),
                a == null ? "" : a.toString(),
                false);
        } catch (Throwable ignored) {
        }
    }

    /** Mail, password and number fields break on a full-width space. */
    private static boolean halfWidthField() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        android.view.inputmethod.EditorInfo ei = ims != null ? ims.getCurrentInputEditorInfo() : null;
        if (ei == null) return false;
        int cls = ei.inputType & android.text.InputType.TYPE_MASK_CLASS;
        if (cls != android.text.InputType.TYPE_CLASS_TEXT) return cls != 0;
        // URL and search fields (a browser's address bar is both) follow the setting: a
        // Japanese search there takes full-width spaces when asked to.
        int v = ei.inputType & android.text.InputType.TYPE_MASK_VARIATION;
        return v == android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            || v == android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
            || v == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
    }

    /** Gboard types Japanese now (its other languages keep their own spaces). */
    private static boolean japaneseKeyboard() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        if (ims == null) return false;
        try {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                ims.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            android.view.inputmethod.InputMethodSubtype st = imm != null ? imm.getCurrentInputMethodSubtype() : null;
            if (st == null) return true;
            String lang = st.getLanguageTag();
            if (lang == null || lang.isEmpty()) lang = st.getLocale();
            return lang == null || lang.isEmpty() || lang.startsWith("ja");
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public boolean finishComposingText() {
        synchronized (LOCK) {
            if (passThroughInline()) {
                if (start >= 0) {
                    start = -1;
                    written = "";
                    expected.clear();
                    SegmentStrip.onSentenceClosed();
                }
                native_ = false;
                return super.finishComposingText();
            }
            if (WordOffer.capturing()) {
                WordOffer.captureCommit("", false, false);
                return true;
            }
            if (native_) {
                native_ = false;
                return super.finishComposingText();
            }
            if (start < 0) return super.finishComposingText();
            if (beforeSentence != null) WordOffer.sentenceFixed(beforeSentence, afterSentence, written, "", "");
            // The text is already committed; just forget the sentence.
            SegmentStrip.onSentenceClosed();
            start = -1;
            written = "";
            expected.clear();
            refreshMeltypeContext();
            return true;
        }
    }

    @Override
    public boolean setSelection(int s, int e) {
        synchronized (LOCK) {
            if (WordOffer.capturing()) {
                if (s == e) WordOffer.captureSelection(s, selStart);
                return true;
            }
            return selection(s, e, 0);
        }
    }

    /** Our own cursor move (not Gboard's). Runs under LOCK. */
    private boolean ownSelection(int s, int e) {
        return selection(s, e, 1);
    }

    // Runs under LOCK.
    private boolean selection(int s, int e, int own) {
        d((own == 1 ? "ownSelection " : "gboard setSelection ") + s + "-" + e
            + " start=" + start + " len=" + written.length() + " expected=" + expected.size());
        if (!native_ && start >= 0 && s == e && s >= start && s <= start + written.length()) {
            int[] last = expected.peekLast();
            boolean dupOwn = own == 1 && last != null && last[0] == s && last[5] == 0
                && last[7] == 1 && last.length > 9 && last[9] == 1;
            if (dupOwn) {
                last[3] = now();
            } else {
                // [9]: 1 marks an ownSelection cursor snap (excluded from pending stale-tap guard).
                expected.addLast(new int[] {s, start, start + written.length(), now(), ++editSeq, 0, s, own, 0, own});
            }
            selStart = selEnd = s;
        }
        return super.setSelection(s, e);
    }

    @Override
    public boolean setComposingRegion(int s, int e) {
        synchronized (LOCK) {
            if (WordOffer.capturing()) return true;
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
            if ((native_ && !WordOffer.capturing()) || passThroughInline()) {
                if (passThroughInline() && start >= 0) {
                    start = -1;
                    written = "";
                    expected.clear();
                    SegmentStrip.onSentenceClosed();
                }
                return super.setComposingText(text, newCursorPosition, attr);
            }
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
            if (sc == null || sc.native_ || sc.start < 0 || WordOffer.capturing()) return false;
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
        return !WordOffer.capturing() && pokeSentence(ims);
    }

    /**
     * The sentence in the editor stays as [text] and is ours no more: the engine did not open it
     * again after a word was registered from it. Main thread.
     */
    static void closeSentence(String text) {
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0) return;
            if (!text.equals(sc.written)) sc.replace(text, 1, false);
            sc.start = -1;
            sc.written = "";
            SegmentStrip.onSentenceClosed();
            sc.refreshMeltypeContext();
        }
    }

    /** pokeEnd, for the sentence put aside too (WordOffer). */
    static boolean pokeSentence(android.inputmethodservice.InputMethodService ims) {
        int s, e;
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0 || sc.written.length() == 0) return false;
            s = sc.start;
            e = sc.start + sc.written.length();
        }
        d("poke end " + (e - 1 - s) + "," + (e - s) + " sel=" + selNow());
        synthetic = true;
        try {
            ims.onUpdateSelection(e, e, e - 1, e - 1, s, e);
            ims.onUpdateSelection(e - 1, e - 1, e, e, s, e);
        } finally {
            synthetic = false;
        }
        return true;
    }

    private static String selNow() {
        synchronized (LOCK) {
            SoftCommit sc = current;
            return sc == null ? "-" : sc.selStart + " expected=" + sc.expected.size();
        }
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

    /**
     * Drops what the engine marked for the next commit (it came by Enter or Space, where the
     * cursor goes, Meltype's English): for a commit that is not the engine's.
     */
    static void dropCommitMarks() {
        MozkeyBridge.takeEnterCommit();
        MozkeyBridge.takeSpaceCommit();
        MozkeyBridge.takeCommitCursor();
        MozkeyBridge.takeMeltypeEnglishCommit();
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
        if (stillComposing && !inner && selStart == selEnd && selStart < end && selStart >= start) {
            d("rewrite moves cursor " + selStart + " -> " + cursor + " dc=" + dc);
        }
        if (stillComposing && t.equals(written) && selStart == cursor && selEnd == cursor) {
            // Nothing changes (a segment picked or focused rewrites the same sentence): the
            // editor reports no selection for it, and an entry waiting for one would make the
            // user's own cursor moves look like late reports of ours (stale) for 3 s.
            d("same text and cursor: no rewrite");
            return;
        }
        if (stillComposing && t.equals(written) && cursor >= start && cursor <= end) {
            // Text unchanged, only the cursor moved (e.g. arrow keys in three-layer):
            // move the selection directly instead of rewriting with commitText, which
            // briefly flashed the cursor to the end of the sentence.
            d("same text, move cursor " + selStart + " -> " + cursor);
            ownSelection(cursor, cursor);
            while (expected.size() > 32) expected.pollFirst();
            return;
        }
        int same = 0;
        int suf = 0;
        if (stillComposing && !written.isEmpty() && !t.isEmpty()) {
            int n = Math.min(written.length(), t.length());
            while (same < n && written.charAt(same) == t.charAt(same)) same++;
            // Never split a UTF-16 surrogate pair (emoji).
            if (same > 0 && Character.isHighSurrogate(written.charAt(same - 1))) same--;
            int rem = n - same;
            while (suf < rem
                    && written.charAt(written.length() - 1 - suf) == t.charAt(t.length() - 1 - suf)) {
                suf++;
            }
            if (suf > 0 && Character.isLowSurrogate(written.charAt(written.length() - suf))) suf--;
        }
        boolean useDiff = stillComposing && !written.isEmpty() && !t.isEmpty() && (same > 0 || suf > 0);
        int commitEnd = start + t.length();
        super.beginBatchEdit();
        try {
            if (written.isEmpty()) {
                super.commitText(t, newCursorPosition);
            } else if (useDiff) {
                int diffStart = start + same;
                int diffEnd = end - suf;
                String mid = t.substring(same, t.length() - suf);
                commitEnd = diffStart + mid.length();
                if (diffStart == diffEnd) {
                    // Pure insertion: setSelection + commitText avoids empty setComposingRegion(a, a)
                    // which Android ignores on many editors.
                    if (selStart != diffStart || selEnd != diffStart) {
                        super.setSelection(diffStart, diffStart);
                    }
                    super.commitText(mid, 1);
                } else if (super.setComposingRegion(diffStart, diffEnd)) {
                    super.commitText(mid, 1);
                } else {
                    super.setSelection(diffEnd, diffEnd);
                    super.deleteSurroundingText(diffEnd - diffStart, 0);
                    if (!mid.isEmpty()) super.commitText(mid, 1);
                }
                if (commitEnd != cursor) super.setSelection(cursor, cursor);
            } else if (super.setComposingRegion(start, end)) {
                super.commitText(t, newCursorPosition);
                if (inner) super.setSelection(cursor, cursor);
            } else {
                // Editors without composing regions: delete the old text before the cursor.
                super.setSelection(end, end);
                super.deleteSurroundingText(written.length(), 0);
                super.commitText(t, newCursorPosition);
                if (inner) super.setSelection(cursor, cursor);
            }
        } finally {
            super.endBatchEdit();
        }
        int edit = ++editSeq;
        if (stillComposing && !written.isEmpty()) {
            // The whole sentence rewritten (a zenz correction): older in-between cursors are void.
            if (same == 0 && suf == 0) expected.removeIf(e -> e[5] == 1);
            if (start + same != cursor) {
                expected.addLast(new int[] {start + same, start, start + t.length(), now(), edit, 1, cursor, 1});
            }
            // If commitText ended at a different offset than the final cursor (e.g. full rewrite
            // with inner cursor, or suffix Zenz update while cursor stays earlier), expect that
            // intermediate position and put the cursor back if the editor leaves it there.
            if (commitEnd != cursor && commitEnd != start + same) {
                expected.addLast(new int[] {commitEnd, start, start + t.length(), now(), edit, 1, cursor, 1, 1});
            }
        }
        // The cursor ends where it already was (a rewrite of the same length, ても for てm):
        // the editor reports no selection for it, so none is waited for; an entry that never
        // matches would make the user's cursor moves look like late reports (stale) for 3 s.
        boolean cursorStays = stillComposing && selStart == cursor && selEnd == cursor;
        if (!cursorStays) {
            expected.addLast(stillComposing ? new int[] {cursor, start, start + t.length(), now(), edit, 0, cursor, 1}
                                            : new int[] {cursor, -1, -1, now(), edit, 0, cursor, 1});
        }
        while (expected.size() > 32) expected.pollFirst();
        selStart = selEnd = cursor;
    }
}
