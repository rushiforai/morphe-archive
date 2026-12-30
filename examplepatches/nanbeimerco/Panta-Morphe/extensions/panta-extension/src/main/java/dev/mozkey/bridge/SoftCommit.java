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
    /** Package-private test hook: overrides Settings.ENTER when non-null. */
    static String testEnterMode;
    /** Pending Enter down-swipe (Settings.ENTER_SWIPE): uptimeMillis, or -1 if none. */
    private long swipeEnterAt = -1;
    private static final long SWIPE_ENTER_MS = 1500L;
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
    /**
     * Recovery entry added after an in-between report of a rewrite that kept the cursor
     * (e[8] == 2, e[9] == 1): covers keepCursorAt (150 ms) plus editor reply jitter without
     * lingering for EXPECT_MS (3 s).
     */
    private static final int RECOVERY_EXPECT_MS = 300;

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
        if (ic == null || InputMode.simple()) return ic;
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
        if (late(ss, se)) {
            // A slow editor still reports what was before this sentence: not a tap.
            d("late report " + ss + " of before the sentence");
            behind = true;
            fixedCandEnd = ss;
            ignoreMove(0);
            return ss;
        }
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
            expected.removeIf(e -> e[5] == 0 && e.length > 9 && e[9] == 1 && e[8] == 2
                && t - e[3] > RECOVERY_EXPECT_MS);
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
                // A follow-up cursorStays rewrite advances editSeq without adding a b=0 entry,
                // so check the latest non-recovery b=0 entry while placed == ss.
                int[] lastFinal = null;
                for (int[] e : expected) {
                    if (e[5] == 0 && !(e.length > 9 && e[9] == 1 && e[8] == 2)) lastFinal = e;
                }
                if (lastFinal != null && lastFinal[0] == ss && lastFinal[4] > hit[4]
                        && placed == ss) {
                    hit = lastFinal;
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
                if ((hit[7] == 1 || behind) && hit[1] >= 0) ignoreMove(ss - hit[1]);
                if (expected.isEmpty()) behind = false;
                if (hit[5] == 1) {
                    // In between: to Gboard the sentence ends at this cursor, as it did at that
                    // moment of the rewrite; else it sees the cursor inside and moves the engine's.
                    fixedCandEnd = ss;
                    if (edit == editSeq && hit[6] != ss) {
                        boolean hasFinal = false;
                        for (int[] e : expected) {
                            if (e[4] == edit && e[5] == 0) { hasFinal = true; break; }
                        }
                        if (!hasFinal) {
                            // e[8] == 2 marks this recovery entry (short TTL, dropped on tap);
                            // e[9] == 1 excludes it from pending and merges into keepCursorAt's dupOwn.
                            expected.addLast(new int[] {
                                hit[6], hit[1], hit[2], now(), edit, 0, hit[6], 1, 2, 1
                            });
                        }
                    }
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
            // Drop only between-triggered recovery entries (e[8] == 2); keep normal ownSelection
            // snaps (e[8] == 0) so an in-flight cursor move racing a tap is not misread as a tap.
            expected.removeIf(e -> e.length > 9 && e[9] == 1 && e[8] == 2);
            fixedCandEnd = start + written.length();
            placed = ss;
            MozkeyBridge.tapCursor(ss - start);
            scheduleLeave(ss - start);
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
    /**
     * Gboard sends nothing for a tap where it believed its cursor already (the end of the
     * sentence), and the engine takes such a tap with the next key. That must not wait for one:
     * until then the candidate bar stays the one for the place before (食|べ物: 他, 田), a word
     * something was typed into (山な|師) is not read again (山梨|), and the strip's check fixes
     * the sentence with the cursor there.
     */
    private void scheduleLeave(int offset) {
        final SoftCommit self = this;
        MAIN.postDelayed(() -> {
            synchronized (LOCK) {
                if (current != self || native_ || start < 0 || WordOffer.capturing()) return;
            }
            if (!MozkeyBridge.tapPending()) return;
            android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
            if (ims == null) return;
            MozkeyBridge.requestCursorEnd(MozkeyBridge.CURSOR_TAPPED);
            if (!pokeCursor(ims, offset)) MozkeyBridge.requestCursorEnd(-1);
        }, 50);
    }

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
                if (!unreported.isEmpty() && android.os.SystemClock.uptimeMillis() - editedAt < LATE_MS) {
                    // The editor has not reported our last edits yet, and what it did report since
                    // is of before them: ask, else the sentence began inside the one just fixed.
                    int known = selStart, knownEnd = selEnd;
                    selStart = -1;
                    queryCursor();
                    int last = unreported.pollLast();
                    if (selStart < 0) {
                        // It does not answer: as it reported since then, else as we left it.
                        boolean ours = !heard && last != UNKNOWN;
                        selStart = ours ? last : known;
                        selEnd = ours ? last : knownEnd;
                    }
                    if (selStart >= 0) unreported.addLast(selStart);
                    if (known != selStart) d("cursor asked: " + known + " -> " + selStart);
                    expected.clear();  // they are all of the sentence before
                } else {
                    unreported.clear();
                }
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
            // Asked every time: the engine waits for this commit.
            if (MozkeyBridge.takeHead(text)) return commitHead(text.toString());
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
                int out = MozkeyBridge.takeEdgeMove();
                dropCommitMarks();
                return super.commitText(text, out == BACKSPACE_OUT ? 0 : newCursorPosition);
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
            boolean swipeEnter = consumeSwipeEnter() && !space;
            boolean sendNewline = swipeEnter
                || (enter && Settings.ENTER_NEWLINE.equals(enterMode()));
            // Taken by every commit: left over, it would move the cursor (or delete) at a later one.
            int edge = MozkeyBridge.takeEdgeMove();
            boolean ok;
            int left = from(text == null ? 0 : text.length());  // where the cursor goes
            boolean still = false;  // nothing the editor will report
            char spacePrev = lastChar(text);
            String plain = space ? null : plainSpace(text);
            if (plain != null) {
                // Space with no sentence open: the width the setting asks for.
                ok = super.commitText(plain, newCursorPosition);
                left = from(plain.length());
            } else if (native_) {
                native_ = false;
                left = UNKNOWN;
                ok = super.commitText(text, edge == BACKSPACE_OUT ? 0 : newCursorPosition);
            } else if (start < 0) {
                ok = super.commitText(text, newCursorPosition);
            } else {
                int sentenceStart = start;
                // Enter or Space with the cursor inside the sentence (or at its start, as inside
                // （|）): the line break or the space goes there, not at its end.
                String committed = text == null ? "" : text.toString();
                int cursor = cursorNow();
                int enterAt = (enter || space || swipeEnter) && cursor >= start
                    && cursor < start + written.length() && committed.equals(written) ? cursor : -1;
                still = committed.equals(written) && !waiting();
                sentenceLeft();
                replace(committed, newCursorPosition, false);
                int spaceIdx = committed.length();
                if (enterAt >= 0) {
                    d((space ? "space" : swipeEnter ? "enter swipe" : "enter")
                        + " inside the sentence at " + enterAt);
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
                        sendNewline ? "\n" : space ? (meltypeEn ? " " : spaceAfter(spacePrev)) : "");
                }
                SegmentStrip.onSentenceClosed();
                // An arrow key at the sentence's edge: step out of it, as in any text.
                if (edge == 0 && !enter && !swipeEnter && !space && enterAt < 0 && commitCursor < 0
                        && isBracketPair(text) && bracketCursorOn()) {
                    // A bare （） picked from the suggestions: type inside it.
                    int to = selStart - 1;
                    super.setSelection(to, to);
                    selStart = selEnd = to;
                } else if (edge == BACKSPACE_OUT) {
                    // Backspace at the sentence's head: the character before it goes. The editor
                    // deletes it, and knows best what one character is there (an emoji).
                    super.setSelection(sentenceStart, sentenceStart);
                    selStart = selEnd = sentenceStart;
                    if (sentenceStart > 0) {
                        sendSoftKey(android.view.KeyEvent.KEYCODE_DEL);
                        selStart = selEnd = -1;  // the next sentence asks where that left it
                    }
                } else if (edge < 0) {
                    int to = sentenceStart - characterBefore(selStart - sentenceStart);
                    super.setSelection(to, to);
                    selStart = selEnd = to;
                } else if (edge > 0) {
                    int to = selStart + characterAfter();
                    if (to != selStart) super.setSelection(to, to);
                    selStart = selEnd = to;
                }
                left = selStart < 0 ? UNKNOWN : selStart;
                still &= left == cursor;
            }
            String after = space ? (meltypeEn ? " " : spaceAfter(spacePrev)) : sendNewline ? "\n" : "";
            if (!still || !after.isEmpty()) edited(left == UNKNOWN ? UNKNOWN : left + after.length());
            // The text was already in place: send Enter only when the Enter mode (or a down-swipe) asks for it.
            if (sendNewline) sendEnter();
            // Space fixed the sentence (the engine made it SUBMIT); now the space itself.
            if (space) super.commitText(after, 1);
            refreshMeltypeContext();
            return ok;
        }
    }

    /**
     * The engine fixed the first segments by itself (Settings.AUTO_COMMIT) and the sentence goes on:
     * they are in the editor already, so the open sentence only begins after them. No mark of a
     * commit (Enter, Space, an arrow key) is for this one. Runs under LOCK.
     */
    private boolean commitHead(String head) {
        if (WordOffer.capturing() && !passThroughInline()) {
            WordOffer.captureCommit(head, false, false);
            return true;
        }
        if (passThroughInline() || native_ || start < 0) return super.commitText(head, 1);
        if (!written.startsWith(head)) {
            // Not what is shown: written as Gboard has it, and what follows is a sentence of its own.
            d("head not as written '" + written + "'");
            replace(head, 1, false);
            start = -1;
            written = "";
            SegmentStrip.onSentenceClosed();
            return true;
        }
        start += head.length();
        written = written.substring(head.length());
        // A late report of an earlier edit: to Gboard the sentence begins where it does now.
        for (int[] e : expected) {
            if (e[1] < 0) continue;
            e[1] = Math.max(e[1], start);
            e[2] = Math.max(e[2], start);
        }
        if (beforeSentence != null) beforeSentence += head;
        return true;
    }

    // ------------------------------------------------------------------ slow editors

    // An editor busy with its own work reports the cursor late: what it says as a sentence
    // begins, or shortly after, may still be of the text before it.

    /** How long after an edit its report is waited for. */
    private static final int LATE_MS = 1500;
    /** In unreported: a place that cannot be told. */
    private static final int UNKNOWN = Integer.MAX_VALUE;
    /** Where our edits outside an open sentence left the cursor, not reported yet, in order. */
    private final ArrayDeque<Integer> unreported = new ArrayDeque<>();
    /** The part of the text those edits and the sentence before them are in. */
    private int lateFrom = -1, lateTo = -1;
    private long editedAt;
    /** The editor has reported something since then. */
    private boolean heard;
    /** Late reports were kept from Gboard's view of the sentence: its moves are not the user's. */
    private boolean behind;

    /** The cursor after [by] characters more, outside an open sentence. */
    private int from(int by) {
        int at = !unreported.isEmpty() ? unreported.peekLast() : selStart < 0 ? UNKNOWN : Math.min(selStart, selEnd);
        return at == UNKNOWN ? UNKNOWN : Math.max(0, at + by);
    }

    /** We changed the text or moved the cursor outside an open sentence: it is at [to] now. */
    private void edited(int to) {
        if (unreported.isEmpty() && lateFrom < 0) lateFrom = to == UNKNOWN ? 0 : to;
        if (to != UNKNOWN) {
            lateFrom = Math.min(lateFrom, to);
            lateTo = Math.max(lateTo, to);
        }
        unreported.addLast(to);
        while (unreported.size() > 32) unreported.pollFirst();
        heard = false;
        editedAt = android.os.SystemClock.uptimeMillis();
    }

    /** The open sentence is fixed or closed: its edits still to be reported are before the next one. */
    private void sentenceLeft() {
        for (int[] e : expected) if (e[5] == 0) edited(e[0]);
        lateFrom = lateFrom < 0 ? start : Math.min(lateFrom, start);
        lateTo = Math.max(lateTo, start + written.length());
    }

    /** Whether the report [ss, se] is of an edit before the open sentence. */
    private boolean late(int ss, int se) {
        heard = true;
        if (!unreported.isEmpty()) {
            if (android.os.SystemClock.uptimeMillis() - editedAt > LATE_MS) {
                unreported.clear();
            } else if (ss == se && unreported.contains(ss)) {
                // In order, but the editor may leave some out.
                while (unreported.pollFirst() != ss) { }
                if (unreported.isEmpty()) lateFrom = lateTo = -1;
                return start >= 0;
            } else if (start >= 0) {
                boolean own = false;
                for (int[] e : expected) own |= e[0] == ss;
                if (ss == se && !own && ss >= lateFrom && ss <= lateTo) return true;
                unreported.clear();  // it has come to the sentence
            }
        }
        if (unreported.isEmpty()) lateFrom = lateTo = -1;
        return false;
    }

    /** Where a key sent to the editor leaves the cursor, as far as it can be told. */
    private int afterKey(int code) {
        boolean selected = selStart != selEnd && unreported.isEmpty();
        switch (code) {
            case android.view.KeyEvent.KEYCODE_DEL: return from(selected ? 0 : -1);
            case android.view.KeyEvent.KEYCODE_DPAD_LEFT: return selected ? UNKNOWN : from(-1);
            case android.view.KeyEvent.KEYCODE_ENTER:
            case android.view.KeyEvent.KEYCODE_DPAD_RIGHT: return selected ? UNKNOWN : from(1);
            default: return UNKNOWN;
        }
    }

    /** An edit of the open sentence is not reported yet. */
    private boolean waiting() {
        for (int[] e : expected) if (e[5] == 0) return true;
        return false;
    }

    /** Where our latest edit of the open sentence, or the user's tap since, put the cursor. */
    private int placed = -1;

    /** The cursor in the open sentence, whatever late reports have said since; -1: a selection. */
    private int cursorNow() {
        return waiting() ? placed : selStart == selEnd ? selStart : -1;
    }

    /** MozkeyBridge.takeEdgeMove(): Backspace, not an arrow, fixed the sentence at its head. */
    private static final int BACKSPACE_OUT = 2;

    /** How far the editor's text is read to see where one character begins or ends. */
    private static final int CHARACTER_MAX = 32;

    /**
     * The length of the character (as one sees it: an emoji of several code points is one) that
     * ends [back] before the cursor, 0 at the start of the text. Runs under LOCK.
     */
    private int characterBefore(int back) {
        CharSequence t = super.getTextBeforeCursor(back + CHARACTER_MAX, 0);
        if (t == null) return selStart - back > 0 ? 1 : 0;
        int end = t.length() - back;
        if (end <= 0) return 0;
        android.icu.text.BreakIterator it = android.icu.text.BreakIterator.getCharacterInstance();
        it.setText(t.subSequence(0, end).toString());
        return it.last() - it.previous();
    }

    /** The length of the character after the cursor, 0 at the end of the text. Runs under LOCK. */
    private int characterAfter() {
        CharSequence t = super.getTextAfterCursor(CHARACTER_MAX, 0);
        if (t == null || t.length() == 0) return 0;
        android.icu.text.BreakIterator it = android.icu.text.BreakIterator.getCharacterInstance();
        it.setText(t.toString());
        it.first();
        return it.next();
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
    private static final int FAR = 1000;  // characters: over any field of WordOffer

    /** Set while an image, GIF or sticker goes to the editor (main thread). */
    private static volatile boolean exposing;

    @Override
    public boolean commitContent(android.view.inputmethod.InputContentInfo info, int flags,
                                 android.os.Bundle opts) {
        if (forFields()) return true;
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
                edited(from(-1));
                return super.deleteSurroundingText(1, 1);
            }
            if (start < 0 && !native_) edited(from(-before));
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
                    if (k == android.view.KeyEvent.KEYCODE_MOVE_HOME) WordOffer.captureMove(-FAR);
                    if (k == android.view.KeyEvent.KEYCODE_MOVE_END) WordOffer.captureMove(FAR);
                }
                return true;
            }
            if (e.getKeyCode() == android.view.KeyEvent.KEYCODE_DEL && e.hasNoModifiers()) {
                if (e.getAction() == android.view.KeyEvent.ACTION_DOWN && inEmptyPair()) {
                    d("empty bracket pair deleted");
                    pairKeyDown = true;
                    edited(from(-1));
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
                        edited(from(plain.length()));
                        super.commitText(plain, 1);
                        refreshMeltypeContext();
                    }
                    return true;
                }
            }
            if (start < 0 && !native_ && e.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                edited(!e.hasNoModifiers() ? UNKNOWN : afterKey(e.getKeyCode()));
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

    // Registering a word: what else Gboard asks of the editor (its text editing page, corrections,
    // pictures) is not for the app behind the fields either.

    private boolean forFields() {
        return WordOffer.capturing() && !passThroughInline();
    }

    @Override
    public boolean performContextMenuAction(int id) {
        if (!forFields()) return super.performContextMenuAction(id);
        d("menu action " + id + " kept from the app");
        if (id == android.R.id.paste || id == android.R.id.pasteAsPlainText) WordOffer.capturePaste();
        return true;
    }

    @Override
    public boolean deleteSurroundingTextInCodePoints(int before, int after) {
        if (!forFields()) return super.deleteSurroundingTextInCodePoints(before, after);
        WordOffer.captureDelete(before == 0 && after > 0);
        return true;
    }

    @Override
    public boolean replaceText(int s, int e, CharSequence text, int newCursorPosition,
                               android.view.inputmethod.TextAttribute attr) {
        return forFields() || super.replaceText(s, e, text, newCursorPosition, attr);
    }

    @Override
    public boolean commitCorrection(android.view.inputmethod.CorrectionInfo info) {
        return forFields() || super.commitCorrection(info);
    }

    @Override
    public boolean commitCompletion(android.view.inputmethod.CompletionInfo text) {
        return forFields() || super.commitCompletion(text);
    }

    @Override
    public android.view.inputmethod.ExtractedText getExtractedText(
            android.view.inputmethod.ExtractedTextRequest request, int flags) {
        return forFields() ? null : super.getExtractedText(request, flags);
    }

    @Override
    public android.view.inputmethod.SurroundingText getSurroundingText(int before, int after, int flags) {
        if (!forFields()) return super.getSurroundingText(before, after, flags);
        CharSequence b = getTextBeforeCursor(before, flags), a = getTextAfterCursor(after, flags);
        return new android.view.inputmethod.SurroundingText("" + b + a, b.length(), b.length(), -1);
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
        return passwordField(ims != null ? ims.getCurrentInputEditorInfo() : null);
    }

    private static boolean passwordField(android.view.inputmethod.EditorInfo ei) {
        if (ei == null) return false;
        int cls = ei.inputType & android.text.InputType.TYPE_MASK_CLASS;
        int v = ei.inputType & android.text.InputType.TYPE_MASK_VARIATION;
        if (cls == android.text.InputType.TYPE_CLASS_NUMBER) {
            return v == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        if (cls != android.text.InputType.TYPE_CLASS_TEXT) return false;
        return v == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            || v == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
    }

    /** The editor asks for nothing to be learned from it (a browser's private tab). */
    private static boolean privateField() {
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        android.view.inputmethod.EditorInfo ei = ims != null ? ims.getCurrentInputEditorInfo() : null;
        return ei != null && (ei.imeOptions
            & android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
    }

    /** Whether the user's slips may be counted here: in a field that is known, and not a secret one. */
    static boolean mayCountSlips(android.view.inputmethod.EditorInfo ei) {
        return ei != null && !passwordField(ei) && (ei.imeOptions
            & android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0;
    }

    private void refreshMeltypeContext() {
        try {
            android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
            MozkeyBridge.setNoHabit(!mayCountSlips(ims != null ? ims.getCurrentInputEditorInfo() : null));
            MeltypeBridge.setPrivateField(privateField());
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
            swipeEnterAt = -1;
            if (native_) {
                native_ = false;
                return super.finishComposingText();
            }
            if (start < 0) return super.finishComposingText();
            if (beforeSentence != null) WordOffer.sentenceFixed(beforeSentence, afterSentence, written, "", "");
            // The text is already committed; just forget the sentence.
            SegmentStrip.onSentenceClosed();
            if (waiting()) sentenceLeft();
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
            selStart = selEnd = placed = s;
        } else if (!native_ && start < 0) {
            edited(s == e ? s : UNKNOWN);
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
     * cursor does not move. A request the engine has not got after a moment is sent again, and
     * given up at last: left waiting, it would take the user's next tap for its own move. Main
     * thread.
     */
    static boolean pokeCursor(android.inputmethodservice.InputMethodService ims, int offset) {
        final SoftCommit sc;
        final int s;
        final String text;
        synchronized (LOCK) {
            sc = current;
            if (sc == null) return false;
            s = sc.start;
            text = sc.written;
        }
        if (!sendPoke(ims, offset)) return false;
        watchPoke(ims, offset, ++pokeSeq, sc, s, text, 1, now());
        return true;
    }

    /** Counts the requests carried by pokeCursor: only the last one is watched (main thread). */
    private static int pokeSeq;
    private static final int POKE_CHECK_MS = 120;
    private static final int POKE_TRIES = 3;
    private static final int POKE_BUSY_MS = 3000;

    private static void watchPoke(android.inputmethodservice.InputMethodService ims, int offset,
            int seq, SoftCommit sc, int s, String text, int tries, int since) {
        MAIN.postDelayed(() -> {
            if (seq != pokeSeq) return;  // a later request, with a watch of its own
            int waiting = MozkeyBridge.pokeState();
            if (waiting == 0) return;
            if (waiting < 0) {  // the engine is at work, on this very request perhaps
                if (now() - since < POKE_BUSY_MS) watchPoke(ims, offset, seq, sc, s, text, tries, since);
                return;
            }
            boolean same;
            synchronized (LOCK) {
                same = current == sc && sc.start == s && sc.written.equals(text);
            }
            if (same && tries < POKE_TRIES && sendPoke(ims, offset)) {
                d("poke sent again " + tries);
                watchPoke(ims, offset, seq, sc, s, text, tries + 1, since);
                return;
            }
            d("poke given up" + (same ? "" : ", the sentence changed"));
            synchronized (LOCK) {
                if (current == sc) sc.swipeEnterAt = -1;
            }
            MozkeyBridge.dropPokeRequests();
        }, POKE_CHECK_MS);
    }

    /**
     * Gboard drops a report that repeats the last one, and one that matches an edit of its own: a
     * report of the cursor beside goes first, so that one of the two gets through. The engine
     * serves the request with the first that comes and drops the other (ignorePoke).
     */
    private static boolean sendPoke(android.inputmethodservice.InputMethodService ims, int offset) {
        int s, e, at, beside;
        synchronized (LOCK) {
            SoftCommit sc = current;
            if (sc == null || sc.native_ || sc.start < 0 || WordOffer.capturing()) return false;
            String w = sc.written;
            int o = Math.max(0, Math.min(w.length(), offset));
            s = sc.start;
            e = s + w.length();
            at = s + o;
            beside = o < w.length() ? s + w.offsetByCodePoints(o, 1)
                : o > 0 ? s + w.offsetByCodePoints(o, -1) : at;
        }
        MozkeyBridge.ignorePoke(beside - s);
        MozkeyBridge.ignorePoke(at - s);
        synthetic = true;
        try {
            if (beside != at) ims.onUpdateSelection(e, e, beside, beside, s, e);
            ims.onUpdateSelection(beside, beside, at, at, s, e);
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

    private static String enterMode() {
        if (testEnterMode != null) return testEnterMode;
        android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
        return ims == null ? Settings.ENTER_NEWLINE
            : Settings.string(ims, Settings.ENTER, Settings.ENTER_NEWLINE);
    }

    private boolean consumeSwipeEnter() {
        long at = swipeEnterAt;
        swipeEnterAt = -1;
        return at >= 0 && android.os.SystemClock.uptimeMillis() - at < SWIPE_ENTER_MS;
    }

    /** Package-private test hook: arms a pending Enter down-swipe on this SoftCommit. */
    void markSwipeEnterForTest() {
        synchronized (LOCK) {
            swipeEnterAt = android.os.SystemClock.uptimeMillis();
        }
    }

    /** Whether EnterSwipe may intercept a down-swipe on Gboard's Enter / action key. */
    static boolean canEnterSwipe() {
        synchronized (LOCK) {
            return current != null && !current.passThroughInline()
                && !WordOffer.capturing() && !inPasswordField();
        }
    }

    /**
     * Down-swipe on the Enter key (Settings.ENTER_SWIPE): commits any open sentence and sends
     * Enter / editor action; when no sentence is open, sends Enter / editor action directly.
     */
    static void enterDownSwipe() {
        final SoftCommit sc;
        final boolean open;
        synchronized (LOCK) {
            sc = current;
            if (sc == null || sc.passThroughInline() || WordOffer.capturing() || inPasswordField()) return;
            open = !sc.native_ && sc.start >= 0;
            if (open) sc.swipeEnterAt = android.os.SystemClock.uptimeMillis();
        }
        if (open) {
            android.inputmethodservice.InputMethodService ims = SegmentStrip.service();
            if (ims != null) {
                d("enter swipe down: submit open sentence");
                MozkeyBridge.requestSubmit(true);
                if (pokeCursor(ims, 0)) return;
                MozkeyBridge.requestSubmit(false);
            }
            synchronized (LOCK) {
                sc.swipeEnterAt = -1;
                if (current != sc) return;
                if (sc.start >= 0 && !sc.native_) {
                    // Fallback if pokeCursor could not trigger the engine.
                    sc.start = -1;
                    sc.written = "";
                    SegmentStrip.onSentenceClosed();
                }
                sc.sendEnterDirect();
            }
            return;
        }
        synchronized (LOCK) {
            if (current != sc) return;
            if (sc.native_) sc.finishNativeForEnter();
            sc.sendEnterDirect();
        }
    }

    private void finishNativeForEnter() {
        super.finishComposingText();
        native_ = false;
    }

    private void sendEnterDirect() {
        d("enter swipe down: direct enter");
        edited(UNKNOWN);
        sendEnter();
        refreshMeltypeContext();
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
        MozkeyBridge.takeEdgeMove();
        synchronized (LOCK) {
            if (current != null) current.swipeEnterAt = -1;
        }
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
        sendSoftKey(android.view.KeyEvent.KEYCODE_ENTER);
    }

    /** A key pressed and let go, as an on-screen keyboard's. */
    private void sendSoftKey(int code) {
        long now = android.os.SystemClock.uptimeMillis();
        int flags = android.view.KeyEvent.FLAG_SOFT_KEYBOARD | android.view.KeyEvent.FLAG_KEEP_TOUCH_MODE;
        super.sendKeyEvent(new android.view.KeyEvent(now, now, android.view.KeyEvent.ACTION_DOWN,
            code, 0, 0, android.view.KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags));
        super.sendKeyEvent(new android.view.KeyEvent(now, now, android.view.KeyEvent.ACTION_UP,
            code, 0, 0, android.view.KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags));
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
                    if (selStart != diffStart || selEnd != diffStart || cursorNow() != diffStart) {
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
        boolean cursorStays = stillComposing && cursorNow() == cursor;
        if (!cursorStays) {
            expected.addLast(stillComposing ? new int[] {cursor, start, start + t.length(), now(), edit, 0, cursor, 1}
                                            : new int[] {cursor, -1, -1, now(), edit, 0, cursor, 1});
        }
        while (expected.size() > 32) expected.pollFirst();
        selStart = selEnd = placed = cursor;
    }
}
