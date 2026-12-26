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
 * Registers words, in the strip's place.
 *
 * From a segment (registerFrom: selected in the strip, then its button tapped): the open sentence
 * is put aside, the word is typed into a field beside the segment's reading, and once registered
 * the sentence is open again with the word in it. In the word's field what is typed stays kana
 * until a candidate is picked. While the fields are open, what Gboard would write to the editor
 * (SoftCommit) comes here instead.
 *
 * The button that offers a word the user put together (WordMaker) by itself is off (AUTO).
 *
 * State belongs to the main thread, but for the two fields ("capture"), which the input
 * connection's thread fills: those are under LOCK.
 */
final class WordOffer {
    static final int NONE = 0, OFFER = 1, EDIT = 2, DONE = 3, HIDDEN = 4;

    /** Words put together are looked for, and offered on a button. */
    private static final boolean AUTO = false;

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

    /** Registering from a segment: which, its value and its reading (WordPlace.reading). */
    private static volatile boolean fromSegment;
    private static int fromIndex;
    private static String fromValue = "", fromReading = "", sentence = "";
    private static String particle = "";  // the segment's, not in the fields (WordPlace.particle)
    private static boolean storing;

    private static final Object LOCK = new Object();
    private static volatile boolean capturing;
    private static boolean draining;       // done with, but Gboard still holds its composition
    private static boolean closing;        // draining: the fields close after it
    /** The fields edited, what they hold and where the cursor is in them. */
    static final int WORD = 0, READING = 1;
    private static final String[] typed = {"", ""};
    private static final int[] at = {0, 0};
    private static int field = WORD;
    /** The word as the fields opened with it, all of it selected: typing replaces it. */
    private static boolean selected;
    private static String composing = "";  // what the field shows of what Gboard is composing
    private static String composingText = "";
    private static int believed = -1;      // where Gboard believes the editor's cursor to be

    private WordOffer() {}

    // ------------------------------------------------------------------ what is typed

    /** Words are looked for in this editor. Any thread. */
    static boolean on() {
        if (!AUTO) return false;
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
        boolean aside = fromSegment;
        fromSegment = false;
        cancelCapture();
        if (aside) MozkeyBridge.requestRestore(null);
        main.post(() -> {
            maker.forget();
            InputMethodService ims = SegmentStrip.service();
            EditorInfo ei = ims == null ? null : ims.getCurrentInputEditorInfo();
            // A message sent may bring a new connection to the same field: the button stays.
            if ((state == EDIT && !fromSegment) || (state != EDIT && state != NONE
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
        String note = "";
        if (state == EDIT && fromSegment) {
            synchronized (LOCK) {
                // What the segment becomes, when more than the word stands there.
                String w = shown(WORD), r = WordMaker.hiragana(shown(READING));
                String[] a = WordPlace.around(fromValue, fromReading, particle, r, w);
                // Or when a particle goes with the word that was there (働きを: 作業).
                boolean tell = !(a[0] + a[1]).isEmpty() || WordPlace.loses(fromValue, fromReading, w);
                if (!w.isEmpty() && !r.isEmpty() && tell) note = "文：" + a[0] + w + a[1];
            }
        }
        v.fromSegment(fromSegment, note);
        v.show(state, value, reading, pal, dark);
        if (state != EDIT) return;
        synchronized (LOCK) {
            for (int f = WORD; f <= READING; f++) {
                boolean on = f == field;
                String c = on ? composing : "";
                v.field(f, on, typed[f].substring(0, at[f]) + c + typed[f].substring(at[f]),
                    at[f], at[f] + c.length(), on && selected);
            }
        }
    }

    /** Field [f] with what is being composed in it. Under LOCK. */
    private static String shown(int f) {
        return typed[f].substring(0, at[f]) + (f == field ? composing : "") + typed[f].substring(at[f]);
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
            if (ok) MozkeyBridge.wordAdded(r, v);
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

    // ------------------------------------------------------------------ from a segment

    static boolean canRegister() {
        return !SoftCommit.inPasswordField();
    }

    /** The strip's button was tapped, segment [index] ({value, reading, ..}) selected. Main thread. */
    static void registerFrom(int index, String[] seg) {
        InputMethodService ims = SegmentStrip.service();
        if (ims == null || capturing || state == EDIT || !canRegister()) return;
        if (!MozkeyBridge.requestStash(index)) return;
        StringBuilder all = new StringBuilder();
        List<String[]> segs = SegmentStrip.shown();
        for (int i = 0; i < segs.size(); i++) {
            if (i == index) fromAt = all.length();
            all.append(segs.get(i)[0]);
        }
        sentence = all.toString();
        fromIndex = index;
        fromValue = seg[0];
        fromReading = WordPlace.reading(seg[1], MeltypeBridge::kana);
        particle = WordPlace.particle(fromValue, fromReading,
            MozkeyBridge.wordPart(fromValue, WordPlace.kana(fromReading)));
        String[] start = WordPlace.start(fromValue, fromReading, particle);
        synchronized (LOCK) {
            typed[WORD] = start[0];
            typed[READING] = start[1];
            at[WORD] = start[0].length();
            at[READING] = start[1].length();
            selected = !start[0].isEmpty();
            field = WORD;
            composing = composingText = "";
            // Gboard still holds the sentence, until it hears that it is put aside.
            draining = true;
            closing = false;
            believed = -1;
            fromSegment = capturing = true;
        }
        storing = false;
        MozkeyBridge.trace("word from segment " + index + " " + fromValue + " " + fromReading);
        SegmentStrip.putAside();
        set(EDIT);
        Tutorial.registering(true);
        final boolean poked = SoftCommit.pokeSentence(ims);
        main.postDelayed(() -> {
            if (!fromSegment || state != EDIT) return;
            if (MozkeyBridge.stashed()) {
                drained();
                return;
            }
            MozkeyBridge.trace("word from segment: the sentence was not put aside, poked=" + poked);
            leave("", sentence);
        }, 600);
    }

    /**
     * The fields close and the sentence is open again, its segment as [spec] says. Should Gboard
     * not answer, it stays in the editor as [text], fixed.
     */
    private static void leave(String spec, String text) {
        fromSegment = false;
        Tutorial.registering(false);
        cancelCapture();
        set(NONE);
        InputMethodService ims = SegmentStrip.service();
        if (!MozkeyBridge.stashed()) {
            MozkeyBridge.requestStash(-1);
            MozkeyBridge.requestRestore(null);
            SegmentStrip.onSentenceChanged();
            return;
        }
        MozkeyBridge.requestRestore(spec);
        boolean poked = ims != null && SoftCommit.pokeSentence(ims);
        main.postDelayed(() -> {
            if (!MozkeyBridge.stashed() || fromSegment) return;
            MozkeyBridge.trace("word from segment: the sentence did not open again, poked=" + poked);
            SegmentStrip.selectAgain(-1);
            MozkeyBridge.requestRestore(null);
            SoftCommit.closeSentence(text);
        }, 600);
    }

    /** [v] is registered as [r], then the sentence goes on with it. */
    private static void store(String v, String r) {
        final Context ctx = SegmentStrip.service();
        if (ctx == null || storing) return;
        storing = true;
        final String spec = WordPlace.spec(fromValue, fromReading, particle, r, v);
        String[] a = WordPlace.around(fromValue, fromReading, particle, r, v);
        final String place = a[0] + v + a[1], whole = sentence;
        SegmentStrip.runOffMain(() -> {
            boolean ok = WordStore.add(ctx, r, v);
            if (ok) MozkeyBridge.wordAdded(r, v);
            MozkeyBridge.trace("word registered " + v + " " + r + " ok=" + ok + " in the sentence " + place);
            main.post(() -> {
                storing = false;
                if (!fromSegment || state != EDIT) return;
                if (!ok) {
                    drop(false);
                    SegmentStrip.showOffer();
                    if (view != null) view.refuse(-1);
                    return;
                }
                if (view != null) view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);
                int at = startOf(whole);
                Tutorial.registered(v, r);
                leave(spec, at < 0 ? whole : whole.substring(0, at) + place + whole.substring(at + fromValue.length()));
            });
        });
    }

    /** Where the segment is in the sentence as shown. */
    private static int startOf(String whole) {
        return fromAt >= 0 && whole.startsWith(fromValue, fromAt) ? fromAt : -1;
    }

    private static int fromAt;

    // ------------------------------------------------------------------ the fields

    /** What Gboard writes goes to a field here, not to the editor. Any thread. */
    static boolean capturing() {
        return capturing;
    }

    private static void edit() {
        synchronized (LOCK) {
            typed[WORD] = value;
            typed[READING] = reading;
            selected = false;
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
            selected = false;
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
        insert(composed());
        composing = "";
    }

    /** What is being composed, as it stays: an n at its end may be ん. Under LOCK. */
    private static String composed() {
        if (field == WORD && !fromSegment) return composing;
        String b = selected ? "" : typed[field].substring(0, at[field]);
        return WordMaker.settled(b, composing, field == READING);
    }

    private static void insert(String t) {
        if (!t.isEmpty()) replaceSelected();
        typed[field] = typed[field].substring(0, at[field]) + t + typed[field].substring(at[field]);
        at[field] += t.length();
    }

    /** Something is typed: it takes the selected word's place. Under LOCK. */
    private static void replaceSelected() {
        if (!selected) return;
        selected = false;
        typed[field] = "";
        at[field] = 0;
    }

    /** "Back": the word and the reading as they were. */
    static void cancelEdit() {
        if (state != EDIT) return;
        if (fromSegment) {
            if (storing) return;
            SegmentStrip.selectAgain(fromIndex);
            leave("", sentence);
            return;
        }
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
        if (fromSegment) {
            store(v, r);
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
            capturing = draining = closing = selected = false;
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
            if (state == EDIT && fromSegment) {
                MozkeyBridge.requestRestore(null);
                fromSegment = false;
                Tutorial.registering(false);
                drop(true);
                set(NONE);
            } else if (state == EDIT) {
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
            if (!text.isEmpty()) replaceSelected();
            // Registering from a segment, kana until a candidate is picked.
            composing = text.isEmpty() || (field == WORD && !fromSegment) ? text : compositionReading(text);
        }
        main.post(SegmentStrip::showOffer);
    }

    static void captureCommit(String text, boolean enter, boolean space) {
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
                if (!composing.isEmpty()) t = composed();
                else if (!WordMaker.allHiragana(t = WordMaker.hiragana(t))) t = "";
            } else if (t.isEmpty() || (fromSegment && (enter || space) && !composing.isEmpty())) {
                t = composed();  // finished as it was shown
            }
            insert(t);
            composing = composingText = "";
        }
        main.post(confirm ? WordOffer::confirmEdit : SegmentStrip::showOffer);
    }

    /** The clipboard's text at the field's cursor, or in place of what is selected. Any thread. */
    static void capturePaste() {
        main.post(() -> {
            InputMethodService ims = SegmentStrip.service();
            if (ims == null) return;
            CharSequence text = null;
            try {
                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                    ims.getSystemService(Context.CLIPBOARD_SERVICE);
                android.content.ClipData d = cm == null ? null : cm.getPrimaryClip();
                if (d != null && d.getItemCount() > 0) text = d.getItemAt(0).getText();
            } catch (RuntimeException ignored) {
                // not readable now
            }
            if (text == null) return;
            synchronized (LOCK) {
                if (!capturing || draining) return;
                settle();
                int room = MAX_LENGTH - (selected ? 0 : typed[field].length());
                insert(WordMaker.pasted(text.toString(), field == READING, room));
            }
            drop(false);
            SegmentStrip.showOffer();
        });
    }

    static void captureEnter() {
        main.post(WordOffer::confirmEdit);
    }

    static void captureDelete(boolean forward) {
        synchronized (LOCK) {
            if (draining || !composing.isEmpty()) return;
            selected = false;  // Backspace takes only the last character: a part is corrected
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
            if (selected) {  // to the selection's side, as any text field
                selected = false;
                at[field] = n < 0 ? 0 : t.length();
                n = 0;
            }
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
