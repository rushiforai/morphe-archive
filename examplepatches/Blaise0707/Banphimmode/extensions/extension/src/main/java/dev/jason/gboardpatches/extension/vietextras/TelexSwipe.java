package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Decodes swipes that start on a letter as Telex, in place of Gboard's own decoder.
 *
 * <p>What is a swipe is decided here, so that none gets lost: Gboard is told to start drawing the
 * trail as soon as the finger has left its first key ({@link #start}), and the finished path does
 * not go to its decoder ({@link #blockDispatch}). If Gboard does not play along, it gets the touch
 * taken away at the end and the word is typed all the same.
 */
final class TelexSwipe {
    /** Travel, in key widths (keys count as 1.15 high), for a swipe that Gboard sees as one too. */
    private static final float MIN_TRAVEL = 0.5f;
    /** The same if Gboard does not, so that an unsteady tap stays a tap. */
    private static final float SURE_TRAVEL = 0.75f;
    /** Enough if the finger is on another letter by then. */
    private static final float NEXT_LETTER_TRAVEL = 0.6f;
    /** A finger that has not moved this far for so long is on a long press and picks an accent. */
    private static final float LEAVE_TRAVEL = 0.3f;
    private static final long LEAVE_MS = 280;
    private static final float CANCELLED_TRAVEL = 1.5f;
    private static final long LOAD_WAIT_MS = 2500;
    private static final long REJECTED_MS = 8000;
    private static final long CHIPS_MS = 8000;
    private static final int CHOICES = 3;

    /** One finger, from a letter until it is lifted. */
    private static final class Track {
        final View view;
        final int pointer;
        final TelexDecoder.Layout layout;
        final long downTime;
        /** The key it began on, or -1 a little above the letters. */
        final int first;
        boolean onAnother;
        /** Another finger was down already. Gboard has its own way with those. */
        final boolean second;
        float[] xs = new float[128];
        float[] ys = new float[128];
        int count;
        float travel;
        /** When it left the first key; 0 before. */
        long leftAt;
        /** Gboard treats it as a swipe. */
        boolean started;
        boolean ended;
        boolean queued;
        long queuedAt;
        /** What the keys showed: 1 capitals, -1 small letters, 0 unknown. */
        final int shown;
        final boolean shift;

        Track(View view, MotionEvent event, int index, TelexDecoder.Layout layout, int first) {
            this.view = view;
            this.first = first;
            this.layout = layout;
            pointer = event.getPointerId(index);
            downTime = event.getEventTime();
            second = index > 0 || event.getPointerCount() > 1;
            shown = KeyLayoutReader.shownCase(layout.key);
            shift = shiftUsed;
            sawCapitals |= shown > 0;
            sawSmall |= shown < 0;
            add(event.getX(index), event.getY(index), downTime);
        }

        void add(MotionEvent event) {
            int index = event.findPointerIndex(pointer);
            if (index < 0) return;
            for (int i = 0; i < event.getHistorySize(); i++) {
                add(event.getHistoricalX(index, i), event.getHistoricalY(index, i),
                        event.getHistoricalEventTime(i));
            }
            add(event.getX(index), event.getY(index), event.getEventTime());
        }

        private void add(float x, float y, long time) {
            if (count == xs.length) {
                xs = Arrays.copyOf(xs, count * 2);
                ys = Arrays.copyOf(ys, count * 2);
            }
            xs[count] = x;
            ys[count] = y;
            count++;
            travel = Math.max(travel, (float) Math.hypot(
                    (x - xs[0]) / layout.keyWidth, 1.15f * (y - ys[0]) / layout.keyHeight));
            if (leftAt == 0 && travel >= LEAVE_TRAVEL) leftAt = time;
            if (!onAnother && travel >= NEXT_LETTER_TRAVEL && travel < SURE_TRAVEL) {
                int letter = letterAt(layout, x, y, false);
                onAnother = letter >= 0 && letter != first;
            }
        }

        boolean isSwipe() {
            if (started) return travel >= MIN_TRAVEL;
            return (travel >= SURE_TRAVEL || onAnother) && leftAt - downTime <= LEAVE_MS;
        }
    }

    /** The fingers of the current touch, in the order they came down. */
    private static final List<Track> TRACKS = new ArrayList<>();
    private static final ArrayDeque<Track> FINISHED = new ArrayDeque<>();
    /** There was a swipe since the first finger came down, so Gboard must not decode any. */
    private static boolean swiped;
    private static boolean swallowing;
    /** Where and when the first finger came down. The space bar is in the row below the Z. */
    private static boolean startedOnSpace;
    private static long startedAt;
    /** The view that is touched, if swipes on it are ours to handle. */
    private static View touched;

    private static TelexDecoder.Layout layout;
    private static WeakReference<View> layoutView = new WeakReference<>(null);
    private static int layoutWidth;
    private static int layoutHeight;
    private static long layoutUntil;

    private static String lastWord;
    /** Deleted right after it was swiped: the same swipe should give something else. */
    private static String rejected;
    private static long rejectedAt;
    /** The shift key was used after the last word, so what the keys show counts. */
    private static boolean shiftUsed;
    /** Both have to be seen before what the keys show can be trusted. */
    private static boolean sawCapitals;
    private static boolean sawSmall;
    /** When something else than a letter was last touched: space, punctuation, a suggestion. */
    private static long otherKeyAt;
    private static boolean loading;

    // For the check report; never what was typed.
    private static int done;
    private static int forced;
    private static int taken;
    private static int empty;
    private static final Map<String, Integer> MISSED = new TreeMap<>();
    private static String refusal;

    private TelexSwipe() {
    }

    static void preload() {
        if (loading) return;
        loading = true;
        new Thread(TelexLexicon::tryLoad, "telex-lexicon").start();
    }

    static String status() {
        return done + " words, " + forced + " started here, " + taken + " taken over, " + empty
                + " without result, passed on " + MISSED;
    }

    /** Keeps the back gesture from taking swipes that begin at the edge of the letters. */
    static void onLettersShown(View view) {
        if (Build.VERSION.SDK_INT < 29) return;
        TelexDecoder.Layout keys = layoutOf(view);
        if (keys == null) return;
        int top = Math.max(0, Math.round(keys.y['q' - 'a'] - keys.keyHeight * 0.6f));
        int bottom = Math.min(view.getHeight(),
                Math.round(keys.y['m' - 'a'] + keys.keyHeight * 0.6f));
        view.setSystemGestureExclusionRects(Collections.singletonList(
                new Rect(0, top, view.getWidth(), bottom)));
    }

    /** Returns the event Gboard should see, or null to hide it from Gboard. */
    static MotionEvent filter(View view, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            finishAll();
            TRACKS.clear();
            swiped = false;
            swallowing = false;
            touched = null;
            startedAt = event.getEventTime();
            startedOnSpace = false;
            if (!KeyboardHost.isKeyArea(view)) otherKeyAt = SystemClock.uptimeMillis();
            else if (onDown(view, event)) touched = view;
            return swallowing ? null : event;
        }
        if (touched != view) return swallowing ? null : event;
        for (Track track : TRACKS) if (!track.ended) track.add(event);
        MotionEvent result = event;
        switch (action) {
            case MotionEvent.ACTION_POINTER_DOWN:
                // The next finger is down before the last one is up, as in quick typing. Gboard
                // types the letter under the first one now, if it did not move.
                for (Track track : TRACKS) {
                    if (!track.ended && !track.isSwipe()) separateFromLastWord(track);
                }
                // While the space bar is held to move the cursor, nothing else is typed.
                if (!startedOnSpace || event.getEventTime() - startedAt <= LEAVE_MS) {
                    follow(view, event);
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_UP:
                int pointer = event.getPointerId(event.getActionIndex());
                for (int i = 0; i < TRACKS.size(); i++) {
                    Track track = TRACKS.get(i);
                    if (!track.ended && track.pointer == pointer) result = end(i, event);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                for (Track track : TRACKS) {
                    if (!track.ended && track.isSwipe() && track.travel >= CANCELLED_TRAVEL) {
                        queue(track);
                    }
                    track.ended = true;
                }
                break;
            default:
                break;
        }
        return swallowing && result == event ? null : result;
    }

    private static MotionEvent end(int position, MotionEvent event) {
        Track track = TRACKS.get(position);
        track.ended = true;
        if (!track.isSwipe()) {
            // Held down, a letter can give punctuation.
            if (event.getEventTime() - track.downTime > LEAVE_MS) {
                otherKeyAt = SystemClock.uptimeMillis();
            }
            separateFromLastWord(track);
            return event;
        }
        // The word of a finger that came first is first, even if it is lifted last.
        for (Track earlier : TRACKS.subList(0, position)) {
            if (!earlier.ended && earlier.isSwipe()) queue(earlier);
        }
        queue(track);
        if (track.started || swallowing) return event;
        // To Gboard this was a tap or nothing. Without this it would type a letter as well.
        taken++;
        swallowing = true;
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        return cancel;
    }

    /** Where Gboard decides if a swipe begins. Asked again for every movement until it does. */
    static boolean start(boolean stock) {
        boolean result = stock;
        for (Track track : TRACKS) {
            if (track.ended || track.started) continue;
            if (stock) {
                if (track.travel >= LEAVE_TRAVEL) track.started = true;
            } else if (!track.second && track.isSwipe()) {
                track.started = true;
                forced++;
                result = true;
            }
        }
        return result;
    }

    /** Called where Gboard is about to send a swipe to its decoder. */
    static boolean blockDispatch() {
        for (Track track : TRACKS) {
            if (track.queued || track.travel < MIN_TRAVEL) continue;
            track.started = true;
            if (track.ended) queue(track);
            return true;
        }
        if (TRACKS.isEmpty() && refusal != null) {
            MISSED.merge(refusal, 1, Integer::sum);
            refusal = null;
        }
        return swiped;
    }

    private static void queue(Track finished) {
        swiped = true;
        if (finished.queued) return;
        finished.queued = true;
        finished.ended = true;
        finished.queuedAt = SystemClock.uptimeMillis();
        FINISHED.addLast(finished);
        // Gboard sees the event after us, and has to be done with it first.
        KeyboardHost.MAIN.post(TelexSwipe::finishAll);
    }

    private static void finishAll() {
        while (!FINISHED.isEmpty()) {
            Track next = FINISHED.peekFirst();
            if (TelexLexicon.loaded() == null) {
                preload();
                if (SystemClock.uptimeMillis() - next.queuedAt < LOAD_WAIT_MS) {
                    KeyboardHost.MAIN.postDelayed(TelexSwipe::finishAll, 30);
                    return;
                }
                FINISHED.clear();
                MISSED.merge("words not loaded", 1, Integer::sum);
                return;
            }
            FINISHED.removeFirst();
            try {
                finish(next);
            } catch (Throwable t) {
                Diagnostics.error("swipe", t);
            }
        }
    }

    /** True if this touch is one to follow. */
    private static boolean onDown(View view, MotionEvent event) {
        KeyboardHost.hideChips();
        refusal = null;
        long otherBefore = otherKeyAt;
        otherKeyAt = SystemClock.uptimeMillis();
        InputMethodService service = service(view);
        if (service == null) {
            refusal = "no service";
            return false;
        }
        if (ExtrasSettings.swipeMode(service) == ExtrasSettings.SWIPE_OFF
                || !KeyboardHost.isPlainText(service.getCurrentInputEditorInfo())) {
            refusal = "off or special field";
            lastWord = null;
            return false;
        }
        if (TelexLexicon.isBroken()) {
            refusal = "no word list";
            return false;
        }
        if (TelexLexicon.loaded() == null) preload();
        layout = layoutOf(view);
        if (layout == null) {
            refusal = "keys not found";
            lastWord = null;
            return false;
        }
        startedOnSpace = event.getY() > layout.y['z' - 'a'] + layout.keyHeight * 0.6f;
        if (lastWord != null && isOnBackspace(event.getX(), event.getY())) {
            String word = lastWord;
            if (replaceLastWord(service, "")) {
                rejected = word;
                rejectedAt = SystemClock.uptimeMillis();
                swallowing = true;
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                return false;
            }
        }
        if (KeyboardHost.typesIntoGboard(view)) {
            refusal = "Gboard's own field";
            lastWord = null;
            return false;
        }
        if (isOnShift(event.getX(), event.getY())) shiftUsed = true;
        else if (letterAt(layout, event.getX(), event.getY(), false) >= 0) {
            // Never 0, which stands for "no idea what is touched".
            otherKeyAt = Math.max(1, otherBefore);
        }
        follow(view, event);
        if (TRACKS.isEmpty() && !isOnShift(event.getX(), event.getY())) lastWord = null;
        return true;
    }

    /** False if only letters were touched lately, so no word can have been finished. */
    static boolean mayHaveEndedWord() {
        return otherKeyAt == 0 || SystemClock.uptimeMillis() - otherKeyAt < 1500;
    }

    /** The keys are somewhere else now. */
    static void modeChanged() {
        reset();
        forget();
        layout = null;
    }

    /** Another field: nothing of the last one matters any more. */
    static void forget() {
        TypingAssist.reset();
        lastWord = null;
        rejected = null;
        shiftUsed = false;
    }

    /** Follows the finger that just came down, if it is on a letter. */
    private static void follow(View view, MotionEvent event) {
        int index = event.getActionIndex();
        int letter = letterAt(layout, event.getX(index), event.getY(index), false);
        if (letter < 0) otherKeyAt = SystemClock.uptimeMillis();
        if (letter < 0 && letterAt(layout, event.getX(index), event.getY(index), true) < 0) return;
        InputMethodService service = service(view);
        if (service == null) return;
        if (ExtrasSettings.swipeMode(service) == ExtrasSettings.SWIPE_AUTO
                && !typesVietnamese(service)) {
            refusal = "other language";
            return;
        }
        TRACKS.add(new Track(view, event, index, layout, letter));
    }

    static boolean typesVietnamese(InputMethodService service) {
        return layout != null && layout.vietnamese || TypingLanguage.isVietnamese(service);
    }

    /** What is typed goes into a field of Gboard, such as the emoji search, not into the app. */
    static boolean inGboardsField() {
        View view = layoutView.get();
        return view != null && KeyboardHost.typesIntoGboard(view);
    }

    private static InputMethodService service(View view) {
        InputMethodService service = KeyboardHost.service(view);
        return service == null ? KeyboardHost.lastService() : service;
    }

    /** Reading the keys takes reflection, and one keyboard is touched many times. */
    private static TelexDecoder.Layout layoutOf(View view) {
        long now = SystemClock.uptimeMillis();
        if (layout == null || layoutView.get() != view || layoutWidth != view.getWidth()
                || layoutHeight != view.getHeight() || now > layoutUntil) {
            layout = KeyLayoutReader.read(view);
            layoutView = new WeakReference<>(view);
            layoutWidth = view.getWidth();
            layoutHeight = view.getHeight();
            // The same view can change its keys or language.
            layoutUntil = now + 1000;
        }
        return layout;
    }

    /** Right of M, on the same row. */
    private static boolean isOnBackspace(float x, float y) {
        int m = 'm' - 'a';
        return x > layout.x[m] + layout.keyWidth * 0.6f
                && Math.abs(y - layout.y[m]) <= layout.keyHeight * 0.5f;
    }

    /** Left of Z, on the same row. */
    private static boolean isOnShift(float x, float y) {
        int z = 'z' - 'a';
        return x < layout.x[z] - layout.keyWidth * 0.6f
                && Math.abs(y - layout.y[z]) <= layout.keyHeight * 0.5f;
    }

    /** What the app wants at this place, unless the user has pressed shift. */
    private static boolean wantsCapital(Track swipe, boolean automatic) {
        boolean readable = swipe.shown != 0 && sawCapitals && sawSmall;
        return swipe.shift && readable ? swipe.shown > 0 : automatic;
    }

    private static void finish(Track swipe) {
        InputMethodService service = service(swipe.view);
        InputConnection connection = service == null ? null : service.getCurrentInputConnection();
        TelexDecoder decoder = TelexLexicon.loaded();
        if (connection == null || decoder == null) {
            MISSED.merge("no text field", 1, Integer::sum);
            return;
        }

        connection.beginBatchEdit();
        List<String> words;
        try {
            connection.finishComposingText();
            CharSequence before = connection.getTextBeforeCursor(48, 0);
            words = decode(service, decoder, swipe, before == null ? "" : before.toString());
            if (words.isEmpty()) {
                empty++;
                return;
            }
            done++;
            // No answer means a busy app, not an empty field.
            if (before == null ? lastWord != null : needsSpace(before)) {
                connection.commitText(" ", 1);
            }
            EditorInfo info = service.getCurrentInputEditorInfo();
            words.replaceAll(word -> TypingMemory.form(decoder, word));
            if (wantsCapital(swipe, info != null
                    && connection.getCursorCapsMode(info.inputType) != 0)) {
                for (int i = 0; i < words.size(); i++) words.set(i, capitalize(words.get(i)));
            }
            if (words.size() > 1 && words.get(0).equalsIgnoreCase(rejected)
                    && SystemClock.uptimeMillis() - rejectedAt < REJECTED_MS) {
                words.add(words.remove(0));
            }
            rejected = null;
            shiftUsed = false;
            lastWord = words.get(0);
            connection.commitText(lastWord, 1);
        } finally {
            connection.endBatchEdit();
        }
        if (ExtrasSettings.swipeChoices(service)) showChoices(swipe.view, service, words);
    }

    private static List<String> decode(
            Context context, TelexDecoder decoder, Track swipe, String before) {
        String previous = previousWord(before);
        List<String> words = new ArrayList<>();
        for (TelexDecoder.Candidate candidate
                : decoder.decode(swipe.xs, swipe.ys, swipe.count, swipe.layout, previous,
                        TypingMemory.habits(context), CHOICES + 3)) {
            words.add(candidate.word);
        }
        if (!words.isEmpty()) {
            String learned = ExtrasSettings.learnedPick(context, words.get(0));
            if (learned != null && words.remove(learned)) words.add(0, learned);
        }
        return words;
    }

    /** Null at the start of a sentence, where the word before says nothing about the next one. */
    static String previousWord(String before) {
        int end = before.length();
        while (end > 0 && !Character.isLetter(before.charAt(end - 1))
                && Character.getType(before.charAt(end - 1)) != Character.NON_SPACING_MARK) {
            if (".!?\u2026\n".indexOf(before.charAt(--end)) >= 0) return null;
        }
        int start = end;
        while (start > 0 && (Character.isLetter(before.charAt(start - 1))
                || Character.getType(before.charAt(start - 1)) == Character.NON_SPACING_MARK)) {
            start--;
        }
        return start == end ? null : ExtrasSettings.normalize(before.substring(start, end));
    }

    private static void showChoices(View view, InputMethodService service, List<String> words) {
        List<String> others = new ArrayList<>(
                words.subList(1, Math.min(words.size(), CHOICES + 1)));
        List<String> labels = new ArrayList<>(others);
        labels.add("Aa");
        labels.add("");
        List<String> icons = new ArrayList<>(Collections.nCopies(labels.size(), null));
        icons.set(icons.size() - 1, PanelIcons.CLOSE);
        KeyboardHost.showChips(view, labels, icons, CHIPS_MS, position -> {
            if (position < others.size()) {
                String guessed = lastWord;
                String chosen = others.get(position);
                if (replaceLastWord(service, chosen) && mayLearn(service)) {
                    ExtrasSettings.recordPick(service, guessed, chosen);
                }
            } else if (position == others.size()) {
                String word = lastWord;
                if (word == null) return;
                String lower = word.toLowerCase(Locale.ROOT);
                replaceLastWord(service, word.equals(lower) ? capitalize(word) : lower);
                showChoices(view, service, words);
            } else {
                replaceLastWord(service, "");
            }
        });
    }

    private static boolean mayLearn(InputMethodService service) {
        EditorInfo info = service.getCurrentInputEditorInfo();
        return info != null
                && (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0;
    }

    /** Whether the text ends with a word that was written as a whole and is finished. */
    static boolean endsWithWord(String text) {
        return lastWord != null && text.endsWith(lastWord);
    }

    /** Something else has written this word: a space has to follow it, as after a swipe. */
    static void wrote(String word) {
        lastWord = word;
        rejected = null;
        shiftUsed = false;
    }

    private static boolean replaceLastWord(InputMethodService service, String replacement) {
        InputConnection connection = service.getCurrentInputConnection();
        if (connection == null || !endsWithLastWord(connection)) return false;
        connection.beginBatchEdit();
        try {
            connection.finishComposingText();
            connection.deleteSurroundingText(lastWord.length(), 0);
            if (!replacement.isEmpty()) connection.commitText(replacement, 1);
        } finally {
            connection.endBatchEdit();
        }
        lastWord = replacement.isEmpty() ? null : replacement;
        return true;
    }

    /** Tapping a letter right after a swiped word starts a new word. Before Gboard types it. */
    private static void separateFromLastWord(Track tapped) {
        rejected = null;
        shiftUsed = false;
        if (lastWord == null || tapped.first < 0) {
            lastWord = null;
            return;
        }
        InputMethodService service = service(tapped.view);
        InputConnection connection = service == null ? null : service.getCurrentInputConnection();
        if (connection != null && endsWithLastWord(connection)) connection.commitText(" ", 1);
        lastWord = null;
    }

    private static boolean endsWithLastWord(InputConnection connection) {
        if (lastWord == null) return false;
        CharSequence before = connection.getTextBeforeCursor(lastWord.length(), 0);
        return before != null && lastWord.contentEquals(before);
    }

    static boolean needsSpace(CharSequence before) {
        if (before == null || before.length() == 0) return false;
        char last = before.charAt(before.length() - 1);
        return !Character.isWhitespace(last) && "([{<\"'\u201C\u2018/@#-_".indexOf(last) < 0;
    }

    static String capitalize(String word) {
        return word.isEmpty() ? word
                : word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
    }

    /**
     * The letter whose part of the keyboard this is, or -1. The gaps between the keys belong to
     * the nearest one, like the empty space beside A and L. With {@code above}, so does most of the
     * number row: a tap there is a number, but a swipe that begins there was aimed too high.
     */
    static int letterAt(TelexDecoder.Layout keys, float x, float y, boolean above) {
        float width = keys.columns();
        float height = keys.rows();
        int best = -1;
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i < 26; i++) {
            float dx = Math.abs(x - keys.x[i]) / width;
            float dy = Math.abs(y - keys.y[i]) / height;
            boolean outer = i == 0 && x < keys.x[i] || i == 'l' - 'a' && x > keys.x[i];
            boolean high = above && y < keys.y[i] && keys.y[i] < keys.y[0] - height / 2;
            if (dx > (outer ? 1.05f : 0.56f) || dy > (high ? 0.95f : 0.56f)) continue;
            float distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = i;
            }
        }
        for (int i = 0; best < 0 && keys.split && i < 26; i++) {
            if (Math.abs(x - keys.otherX[i]) <= 0.56f * width
                    && Math.abs(y - keys.otherY[i]) <= 0.56f * height) {
                best = i;
            }
        }
        return best;
    }

    static void reset() {
        TRACKS.clear();
        touched = null;
        swallowing = false;
        FINISHED.clear();
    }
}
