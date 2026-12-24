package dev.mozkey.bridge;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import java.util.Collections;
import java.util.List;

/**
 * The button that registers a word the user put together (WordMaker) in the strip's place:
 * shown right after it, taken away by the next thing typed. A tap registers it; a long press
 * edits the word and its reading first, in the strip itself: while that is open, what Gboard
 * would write to the editor (SoftCommit) comes here instead.
 *
 * State belongs to the main thread, but for the two fields ("capture"), which the input
 * connection's thread fills: those are under LOCK.
 */
final class WordOffer {
    static final int NONE = 0, OFFER = 1, EDIT = 2, DONE = 3, HIDDEN = 4;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Object SETTLE = new Object(), DONE_TOKEN = new Object(), DRAIN = new Object();
    private static final long SETTLE_MS = 450, SHOW_MS = 250, CUT_SHOW_MS = 800, DONE_MS = 6000;
    private static final int MAX_LENGTH = 40;
    /** From this on (MozkeyBridge.wordRank) a word needs registering. */
    private static final int NEW_WORD = 2;

    private static final WordMaker maker = new WordMaker();
    private static int state = NONE;
    private static String value = "", reading = "", before = "", beforeValue = "";
    private static String offerPackage = "";
    private static volatile int asked;  // the latest word sent to be judged
    private static WordOfferView view;

    private static final Object LOCK = new Object();
    private static volatile boolean capturing;
    private static boolean draining;       // done with, but Gboard still holds its composition
    private static boolean closing;        // draining: the fields close after it
    /** The fields edited, what they hold and where the cursor is in them. */
    static final int WORD = 0, READING = 1;
    private static final String[] typed = {"", ""};
    private static final int[] at = {0, 0};
    private static int field = WORD;
    private static String composing = "";  // what the field shows of what Gboard is composing
    private static String composingText = "";
    private static int believed = -1;      // where Gboard believes the editor's cursor to be

    private WordOffer() {}

    // ------------------------------------------------------------------ what is typed

    /** Words are looked for in this editor. Any thread. */
    static boolean on() {
        InputMethodService ims = SegmentStrip.service();
        if (ims == null || !Settings.WORD_ASK.equals(
                Settings.string(ims, Settings.WORD_REGISTER, Settings.WORD_ASK))) return false;
        if (SoftCommit.inPasswordField()) return false;
        EditorInfo ei = ims.getCurrentInputEditorInfo();
        return ei != null && (ei.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0;
    }

    /** Sentences opened or fixed that the main thread has not heard of: the text is ahead of it. */
    private static final java.util.concurrent.atomic.AtomicInteger ahead =
        new java.util.concurrent.atomic.AtomicInteger();

    /** A sentence begins between [text] and [next]. */
    static void sentenceOpened(String text, String next) {
        ahead.incrementAndGet();
        main.post(() -> {
            ahead.decrementAndGet();
            main.removeCallbacksAndMessages(SETTLE);
            maker.observe(text, next, now());
            maker.settled();  // typed on: not offered
            passedOver();
        });
    }

    /** The sentence, [segments] as "value TAB reading" lines, was fixed between
     *  [text] and [next], and [typed] right behind it. */
    static void sentenceFixed(String text, String next, String sentence, String segments, String typed) {
        ahead.incrementAndGet();
        main.post(() -> {
            ahead.decrementAndGet();
            List<String[]> segs = SegmentStrip.parseSegments(segments);
            if (!joined(segs).equals(sentence)) segs = SegmentStrip.shown();
            if (text == null || !joined(segs).equals(sentence)) {
                if (!sentence.isEmpty()) MozkeyBridge.trace("word maker: segments not known");
                maker.forget();
                return;
            }
            WordMaker.Word w = maker.committed(text, next, segs, typed, now());
            judge(w != null ? Collections.singletonList(w) : WordMaker.kanaWords(segs), SHOW_MS);
        });
    }

    /** The sentence was deleted before it was fixed. */
    static void sentenceDropped() {
        main.post(() -> maker.tried(SegmentStrip.longestReading(), now()));
    }

    /**
     * The cursor or the text changed with no sentence open: followed at once, step by step; the word
     * it makes is offered when it settles (more may be deleted, or something typed in its place).
     */
    static void editorChanged() {
        main.post(() -> {
            if (!maker.following()) return;
            main.removeCallbacksAndMessages(SETTLE);
            look();
            main.postAtTime(() -> {
                look();
                WordMaker.Word w = maker.settled();
                if (w != null) judge(Collections.singletonList(w), CUT_SHOW_MS);
            }, SETTLE, SystemClock.uptimeMillis() + SETTLE_MS);
        });
    }

    private static void look() {
        if (!on() || SoftCommit.sentenceOpen() || capturing) return;
        String[] text = SoftCommit.textAround();
        if (text == null || ahead.get() > 0) return;
        maker.watch(text[0], text[1], now());
        if (maker.wordGone) {
            asked++;
            if (state == OFFER) close();
        }
    }

    /** Another editor. Any thread. */
    static void editorReplaced() {
        cancelCapture();
        main.post(() -> {
            maker.forget();
            InputMethodService ims = SegmentStrip.service();
            EditorInfo ei = ims == null ? null : ims.getCurrentInputEditorInfo();
            // A message sent may bring a new connection to the same field: the button stays.
            if (state == EDIT || (state != NONE
                    && (ei == null || !offerPackage.equals(ei.packageName) || !on()))) close();
        });
    }

    private static String joined(List<String[]> segs) {
        StringBuilder b = new StringBuilder();
        for (String[] s : segs) b.append(s[0]);
        return b.toString();
    }

    private static long now() {
        return SystemClock.uptimeMillis();
    }

    /** Off the main thread: their readings, and the first that Mozc does not know after all. */
    private static void judge(List<WordMaker.Word> words, long delay) {
        InputMethodService ims = SegmentStrip.service();
        if (words.isEmpty() || ims == null || !on()) return;
        final int id = ++asked;
        final long due = SystemClock.uptimeMillis() + delay;
        SegmentStrip.runOffMain(() -> {
            for (WordMaker.Word w : words.subList(0, Math.min(words.size(), 4))) {
                if (id != asked || judged(ims, w, id, due)) return;
            }
        });
    }

    private static boolean judged(InputMethodService ims, WordMaker.Word w, int id, long due) {
        if (!WordStore.offers(ims, w.value)) {
            MozkeyBridge.trace("word " + w.value + " registered already, or closed twice");
            return false;
        }
        String r = WordMaker.reading(w, (k, y) -> {
            String s = MozkeyBridge.kanjiSplit(k + "\t" + y);
            return s.trim();
        });
        int rank = MozkeyBridge.wordRank(r, w.value);
        MozkeyBridge.trace("word made " + w.value + " reading=" + r + " tried=" + w.tried + " rank=" + rank);
        if (rank >= (w.chosen ? 1 : 0) && rank < NEW_WORD) return false;
        main.postAtTime(() -> {
            if (id != asked || capturing || SoftCommit.sentenceOpen() || !on()) return;
            EditorInfo ei = ims.getCurrentInputEditorInfo();
            offerPackage = ei == null || ei.packageName == null ? "" : ei.packageName;
            value = w.value;
            reading = r;
            set(OFFER);
        }, due);
        return true;
    }

    /** Something else is typed: the button goes. */
    private static void passedOver() {
        asked++;
        if (state != NONE && state != EDIT) close();
    }

    // ------------------------------------------------------------------ the button

    static boolean showing() {
        return state != NONE;
    }

    /** The word and its reading are edited: two rows, where the strip may have them. */
    static boolean editing() {
        return state == EDIT;
    }

    static WordOfferView view(Context ctx) {
        view = new WordOfferView(ctx);
        return view;
    }

    private static void set(int s) {
        main.removeCallbacksAndMessages(DONE_TOKEN);
        state = s;
        SegmentStrip.showOffer();
    }

    /** What was done, with a button to take it back. */
    private static void setForAWhile(int s) {
        set(s);
        main.postAtTime(() -> {
            if (state == s) close();
        }, DONE_TOKEN, SystemClock.uptimeMillis() + DONE_MS);
    }

    private static void close() {
        cancelCapture();
        set(NONE);
    }

    /** Gives the view what to show; from the strip's rendering. */
    static void fill(WordOfferView v, int[] pal, boolean dark) {
        v.show(state, value, reading, pal, dark);
        if (state != EDIT) return;
        synchronized (LOCK) {
            for (int f = WORD; f <= READING; f++) {
                boolean on = f == field;
                String c = on ? composing : "";
                v.field(f, on, typed[f].substring(0, at[f]) + c + typed[f].substring(at[f]),
                    at[f], at[f] + c.length());
            }
        }
    }

    /** The word is being converted: Gboard's candidates are to be seen. */
    static boolean converting() {
        synchronized (LOCK) {
            return state == EDIT && capturing && !draining && field == WORD && !composing.isEmpty();
        }
    }

    static void tapMain() {
        if (state == OFFER) {
            if (reading.isEmpty()) edit();
            else register(reading);
        }
    }

    static boolean longPressMain() {
        if (state != OFFER) return false;
        edit();
        return true;
    }

    /** The button at the side: close, undo, or (editing) register. */
    static void tapSide() {
        if (state == OFFER) {
            final String v = value;
            final Context ctx = SegmentStrip.service();
            if (ctx == null) return;
            // Once: not now. Twice: never again, said so and taken back with a tap.
            boolean never = WordStore.closed(ctx, v) + 1 >= WordStore.NEVER;
            SegmentStrip.runOffMain(() -> WordStore.close(ctx, v));
            MozkeyBridge.trace("word closed " + v + " never=" + never);
            asked++;
            if (never) setForAWhile(HIDDEN);
            else close();
        } else if (state == HIDDEN) {
            final String v = value;
            final Context ctx = SegmentStrip.service();
            if (ctx == null) return;
            SegmentStrip.runOffMain(() -> WordStore.offerAgain(ctx, v));
            set(OFFER);
        } else if (state == DONE) {
            final String v = value, r = reading;
            final Context ctx = SegmentStrip.service();
            if (ctx == null) return;
            SegmentStrip.runOffMain(() -> {
                if (WordStore.remove(ctx, r, v)) MozkeyBridge.reloadWords();
            });
            MozkeyBridge.trace("word taken back " + v);
            set(OFFER);
        } else if (state == EDIT) {
            confirmEdit();
        }
    }

    private static void register(String r) {
        final Context ctx = SegmentStrip.service();
        if (ctx == null) return;
        final String v = value;
        reading = r;
        SegmentStrip.runOffMain(() -> {
            boolean ok = WordStore.add(ctx, r, v);
            if (ok) MozkeyBridge.reloadWords();
            MozkeyBridge.trace("word registered " + v + " " + r + " ok=" + ok);
            main.post(() -> {
                if (!v.equals(value) || state == NONE) return;
                if (!ok) {
                    if (view != null) view.refuse(-1);
                    return;
                }
                setForAWhile(DONE);
            });
        });
    }

    // ------------------------------------------------------------------ the fields

    /** What Gboard writes goes to a field here, not to the editor. Any thread. */
    static boolean capturing() {
        return capturing;
    }

    private static void edit() {
        synchronized (LOCK) {
            typed[WORD] = value;
            typed[READING] = reading;
            at[WORD] = value.length();
            at[READING] = reading.length();
            field = reading.isEmpty() ? READING : WORD;
            composing = composingText = "";
            draining = closing = false;
            believed = -1;
            capturing = true;
        }
        before = reading;
        beforeValue = value;
        MozkeyBridge.trace("word edit " + value + " " + reading);
        set(EDIT);
    }

    /** A tap in field [f], at [offset] of what it shows. */
    static void tapField(int f, int offset) {
        if (state != EDIT) return;
        synchronized (LOCK) {
            if (!capturing || draining) return;
            settle();
            field = f;
            at[f] = Math.max(0, Math.min(offset, typed[f].length()));
            if (at[f] > 0 && at[f] < typed[f].length()
                    && Character.isLowSurrogate(typed[f].charAt(at[f]))) at[f]--;
        }
        drop(false);
        SegmentStrip.showOffer();
    }

    /** What is being composed stays in its field as shown. Under LOCK. */
    private static void settle() {
        insert(composing);
        composing = "";
    }

    private static void insert(String t) {
        typed[field] = typed[field].substring(0, at[field]) + t + typed[field].substring(at[field]);
        at[field] += t.length();
    }

    /** "Back": the word and the reading as they were. */
    static void cancelEdit() {
        if (state != EDIT) return;
        reading = before;
        value = beforeValue;
        drop(true);
        set(OFFER);
    }

    private static void confirmEdit() {
        if (state != EDIT) return;
        String v, r;
        synchronized (LOCK) {
            if (!capturing || draining) return;
            settle();
            v = typed[WORD].trim();
            r = WordMaker.hiragana(typed[READING]);
        }
        if (r.endsWith("n") || r.endsWith("ｎ")) r = r.substring(0, r.length() - 1) + "ん";
        boolean word = !v.isEmpty() && v.length() <= MAX_LENGTH, kana = WordMaker.allHiragana(r);
        if (!word || !kana) {
            synchronized (LOCK) {
                field = word ? READING : WORD;
            }
            drop(false);
            SegmentStrip.showOffer();
            if (view != null) view.refuse(word ? READING : WORD);
            return;
        }
        drop(true);
        value = v;
        register(r);
    }

    /**
     * What Gboard still composes is dropped by the engine: it stands in the field already. Then
     * the capture ends ([close]), or typing goes on.
     */
    private static void drop(boolean close) {
        int n;
        synchronized (LOCK) {
            if (!capturing) return;
            n = composingText.length();
            if (n == 0) {
                if (close) cancelCapture();
                return;
            }
            draining = true;
            closing = close;
        }
        InputMethodService ims = SegmentStrip.service();
        MozkeyBridge.requestDrop(true);
        boolean poked = ims != null && SoftCommit.pokeCaptured(ims, n);
        MozkeyBridge.trace("word field drained poked=" + poked + " close=" + close);
        main.removeCallbacksAndMessages(DRAIN);
        main.postAtTime(WordOffer::drained, DRAIN, SystemClock.uptimeMillis() + 800);
    }

    /** Gboard composes nothing any more. Any thread. */
    private static void drained() {
        synchronized (LOCK) {
            if (!draining) return;
            if (closing) {
                cancelCapture();
                return;
            }
            draining = false;
            composing = composingText = "";
        }
        main.removeCallbacksAndMessages(DRAIN);
        MozkeyBridge.requestDrop(false);
    }

    /** Whatever Gboard still holds goes to the editor again from here on. Any thread. */
    private static void cancelCapture() {
        synchronized (LOCK) {
            if (!capturing) return;
            capturing = draining = closing = false;
            composing = composingText = "";
            for (int f = WORD; f <= READING; f++) {
                typed[f] = "";
                at[f] = 0;
            }
        }
        main.removeCallbacksAndMessages(DRAIN);
        MozkeyBridge.requestDrop(false);
    }

    /** The user moved the cursor in the editor while the fields were open. Any thread. */
    static void captureLeft() {
        main.post(() -> {
            if (state == EDIT) {
                reading = before;
                value = beforeValue;
                drop(true);
                set(NONE);
            }
        });
    }

    static void captureComposing(String text) {
        synchronized (LOCK) {
            if (draining) {
                if (text.isEmpty()) drained();
                return;
            }
            composingText = text;
            composing = text.isEmpty() || field == WORD ? text : compositionReading(text);
        }
        main.post(SegmentStrip::showOffer);
    }

    static void captureCommit(String text, boolean enter) {
        boolean confirm;
        synchronized (LOCK) {
            if (draining) {
                drained();
                return;
            }
            // Enter that fixes what is converted for the word only does that.
            confirm = enter && (field == READING || composing.isEmpty());
            String t = text.replaceAll("[\\t\\r\\n]", "");
            if (field == READING) {
                if (!composing.isEmpty()) t = composing;
                else if (!WordMaker.allHiragana(t = WordMaker.hiragana(t))) t = "";
            } else if (t.isEmpty()) {
                t = composing;  // finished as it was shown
            }
            insert(t);
            composing = composingText = "";
        }
        main.post(confirm ? WordOffer::confirmEdit : SegmentStrip::showOffer);
    }

    static void captureEnter() {
        main.post(WordOffer::confirmEdit);
    }

    static void captureDelete(boolean forward) {
        synchronized (LOCK) {
            if (draining || !composing.isEmpty()) return;
            String t = typed[field];
            int a = at[field];
            if (forward ? a >= t.length() : a == 0) return;
            int b = t.offsetByCodePoints(a, forward ? 1 : -1);
            typed[field] = t.substring(0, Math.min(a, b)) + t.substring(Math.max(a, b));
            at[field] = Math.min(a, b);
        }
        main.post(SegmentStrip::showOffer);
    }

    /** Moves the field's cursor by [n] characters (arrow keys). */
    static void captureMove(int n) {
        synchronized (LOCK) {
            if (draining || !composing.isEmpty()) return;
            String t = typed[field];
            int left = t.codePointCount(0, at[field]), all = t.codePointCount(0, t.length());
            at[field] = t.offsetByCodePoints(0, Math.max(0, Math.min(all, left + n)));
        }
        main.post(SegmentStrip::showOffer);
    }

    /** Gboard moves the cursor to [to] (a slide on the space bar), from [editor] at first. */
    static void captureSelection(int to, int editor) {
        int n;
        synchronized (LOCK) {
            n = to - (believed >= 0 ? believed : editor);
            if (n == 0) n = to - editor;  // it goes by the editor, whose cursor stays
            believed = to;
        }
        if (n != 0) captureMove(n);
    }

    static String captureText(boolean after) {
        synchronized (LOCK) {
            return after ? typed[field].substring(at[field]) : typed[field].substring(0, at[field]);
        }
    }

    private static String compositionReading(String text) {
        StringBuilder b = new StringBuilder();
        for (String[] s : SegmentStrip.parseSegments(MozkeyBridge.segments())) b.append(s[1]);
        return b.length() == 0 ? text : b.toString();
    }

    static void haptic(View v) {
        SegmentStrip.keyHaptic(v);
    }
}
