package dev.jason.gboardpatches.extension.vietextras;

import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.inputmethod.InputConnection;

import java.util.Locale;

/**
 * Two things that Gboard's Telex does not do when tapping. "ưo" is no Vietnamese, so a w is added
 * after its o and đưojc gives được. And a word whose last letter is held for effect keeps its
 * marks: bawnggggg gives bănggggg.
 */
final class TypingAssist {
    /** Between two taps on the same key lies more than this; less is one tap reported twice. */
    private static final long SAME_TAP_MS = 12;
    private static final long PAUSE_MS = 5000;
    private static final long CHECK_MS = 150;
    private static final long RESTORE_MS = 60;
    private static final int CONTEXT = 64;
    private static final int KEY_SPACE = 62;
    /** So often may the text be another one than expected before this stops trying. */
    private static final int MAX_FAILURES = 2;

    /** Letter keys pressed since the word began, small. */
    private static final StringBuilder TYPED = new StringBuilder();
    private static long lastAt;
    private static char lastLetter;
    private static boolean lastTaken;

    /** The w of the current "uw", to press again. */
    private static Object keptW;
    /** The w that belongs to "uwow" was pressed for the user already. */
    private static boolean skipW;

    /**
     * A word whose last letter came once more. It can be on the way to another word, as in "quá"
     * and "quấn", or in "visit". Once more after that, and it is for effect.
     */
    private static String beforeRepeat;
    private static char repeated;

    /** The word that is being stretched, as it should be in the text now. */
    private static String stretched;
    /** The keys of a word that is only one letter longer yet, in case it is "roommate". */
    private static String keysOfStretched;
    /** Gboard might correct this one at the space that was just typed. */
    private static String restoring;

    private static int hornDone;
    private static int hornFailed;
    private static int tailDone;
    private static int tailFailed;

    private TypingAssist() {
    }

    static String status() {
        return "horn " + hornDone + " failed " + hornFailed
                + ", tail " + tailDone + " failed " + tailFailed;
    }

    static void reset() {
        TYPED.setLength(0);
        keptW = null;
        skipW = false;
        beforeRepeat = null;
        stretched = null;
        keysOfStretched = null;
        lastLetter = 0;
    }

    /** A key event before Gboard handles it. True if Gboard should not. */
    static boolean onKey(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        String action = KeyEvents.action(event);
        if (!action.equals(KeyEvents.PRESS)) {
            if (action.equals(KeyEvents.LONG_PRESS)) reset();
            return false;
        }
        char letter = KeyEvents.letter(event);
        if (letter == 0) {
            restoring = KeyEvents.code(event) == KEY_SPACE ? stretched : null;
            reset();
            if (restoring != null) {
                KeyboardHost.MAIN.postDelayed(() -> KeyboardHost.attempt("stretched word",
                        () -> restore(service.getCurrentInputConnection())), RESTORE_MS);
            }
            return false;
        }
        // Nothing of a password is kept here, not even for the length of a word.
        if (!KeyboardHost.isPlainText(service.getCurrentInputEditorInfo())) {
            reset();
            return false;
        }
        if (restoring != null) restore(service.getCurrentInputConnection());
        long now = SystemClock.uptimeMillis();
        if (letter == lastLetter && now - lastAt < SAME_TAP_MS) return lastTaken;
        if (now - lastAt > PAUSE_MS) reset();
        lastAt = now;
        lastLetter = letter;
        lastTaken = onLetter(service, event, letter);
        return lastTaken;
    }

    private static boolean onLetter(InputMethodService service, Object event, char letter)
            throws ReflectiveOperationException {
        char small = Character.toLowerCase(letter);
        if (skipW && small == 'w') {
            skipW = false;
            return true;
        }

        if (small == 'w' && endsWith("u")) keptW = KeyEvents.copy(event);
        boolean horn = small == 'o' && keptW != null && endsWithHornedU();
        boolean repeat = small == lastMain() && mayHaveMarks();
        boolean twice = endsWith(String.valueOf(small));
        if (small != repeated) beforeRepeat = null;
        TYPED.append(small);

        if (horn) {
            Object w = keptW;
            keptW = null;
            if (hornFailed < MAX_FAILURES && ExtrasSettings.hornFix(service)
                    && TelexSwipe.typesVietnamese(service) && isBehindU(service)) {
                addHorn(service, w, event);
            }
            return false;
        }
        if (repeat && tailFailed < MAX_FAILURES && ExtrasSettings.keepTails(service)
                && TelexSwipe.typesVietnamese(service) && !TelexSwipe.inGboardsField()) {
            return stretch(service.getCurrentInputConnection(), letter, small, twice);
        }
        if (keysOfStretched != null) unstretch(service.getCurrentInputConnection());
        stretched = null;
        return false;
    }

    private static boolean endsWith(String keys) {
        return TYPED.length() >= keys.length()
                && TYPED.indexOf(keys, TYPED.length() - keys.length()) >= 0;
    }

    /** u and w, perhaps a tone. */
    private static boolean endsWithHornedU() {
        int end = TYPED.length();
        if (end > 2 && "sfrxj".indexOf(TYPED.charAt(end - 1)) >= 0) end--;
        // In "uuw" the w belongs to the first u, and the u of "qu" is no vowel.
        return end >= 2 && TYPED.charAt(end - 1) == 'w' && TYPED.charAt(end - 2) == 'u'
                && (end < 3 || "uq".indexOf(TYPED.charAt(end - 3)) < 0);
    }

    /** The last letter that is no tone key, or 0. */
    private static char lastMain() {
        for (int i = TYPED.length() - 1; i >= 0; i--) {
            if ("sfrxjzw".indexOf(TYPED.charAt(i)) < 0) return TYPED.charAt(i);
        }
        return 0;
    }

    /** The cursor may have been moved since the w. Gboard may also not be done with that one yet. */
    private static boolean isBehindU(InputMethodService service) {
        if (TelexSwipe.inGboardsField()) return true;
        String word = wordBefore(service.getCurrentInputConnection());
        if (word == null || word.isEmpty()) return false;
        String plain = TelexDecoder.withoutTones(word);
        return "uw\u01B0".indexOf(plain.charAt(plain.length() - 1)) >= 0;
    }

    /** False for "to", so that the second o of every "tô" does not mean asking the app. */
    private static boolean mayHaveMarks() {
        for (int i = 0; i < TYPED.length(); i++) {
            char key = TYPED.charAt(i);
            if (key == 'w' || i > 0 && ("sfrxj".indexOf(key) >= 0 || key == TYPED.charAt(i - 1))) {
                return true;
            }
        }
        return false;
    }

    private static void addHorn(InputMethodService service, Object w, Object o)
            throws ReflectiveOperationException {
        // Gboard gets the o when this returns, and the w has to come before the next key.
        Object after = KeyEvents.copy(o);
        KeyboardHost.MAIN.postAtFrontOfQueue(() -> KeyboardHost.attempt("horn", () -> {
            // The next finger can be on the W already.
            if (TYPED.length() == 0 || TYPED.charAt(TYPED.length() - 1) != 'o') return;
            try {
                KeyEvents.repeat(service, w, after);
            } catch (ReflectiveOperationException e) {
                hornFailed = MAX_FAILURES;
                Diagnostics.error("horn", e);
                return;
            }
            skipW = true;
            TYPED.append('w');
            KeyboardHost.MAIN.postDelayed(() -> KeyboardHost.attempt("horn check",
                    () -> checkHorn(service)), CHECK_MS);
        }));
    }

    /** Only looks, so that a Gboard that works in another way is left alone from then on. */
    private static void checkHorn(InputMethodService service) {
        if (TelexSwipe.inGboardsField()) return;
        String word = wordBefore(service.getCurrentInputConnection());
        if (word == null || word.isEmpty()) return;
        String plain = TelexDecoder.withoutTones(word);
        if (plain.contains("\u01B0\u01A1")) hornDone++;
        else if (plain.contains("\u01B0o")) hornFailed++;
    }

    /** True if the letter is typed here, right behind the word. */
    private static boolean stretch(
            InputConnection connection, char letter, char small, boolean twice) {
        String word = wordBefore(connection);
        TelexDecoder words = TelexLexicon.loaded();
        if (word == null || words == null) return false;
        if (beforeRepeat != null) {
            String wanted = beforeRepeat + letter + letter;
            boolean same = word.regionMatches(true, 0, beforeRepeat, 0, 1);
            beforeRepeat = null;
            if (!same) return false;
            replace(connection, word, wanted);
            expect(wanted);
            return true;
        }
        String base = base(word, small);
        if (base == null || !words.isSyllable(base)) return false;
        boolean first = base.length() == word.length();
        if (first && (!twice || words.isStart(doubled(base)))) {
            beforeRepeat = word;
            repeated = small;
            return false;
        }
        connection.beginBatchEdit();
        try {
            connection.finishComposingText();
            connection.commitText(String.valueOf(letter), 1);
        } finally {
            connection.endBatchEdit();
        }
        expect(word + letter);
        keysOfStretched = first ? TYPED.toString() : null;
        return true;
    }

    /** Another letter follows, so this was no stretched word but one with a double letter. */
    private static void unstretch(InputConnection connection) {
        String keys = keysOfStretched;
        keysOfStretched = null;
        String word = wordBefore(connection);
        if (word == null || !word.equals(stretched)) return;
        if (word.equals(word.toUpperCase(Locale.ROOT))) keys = keys.toUpperCase(Locale.ROOT);
        else if (Character.isUpperCase(word.charAt(0))) keys = TelexSwipe.capitalize(keys);
        replace(connection, word, keys);
    }

    private static void replace(InputConnection connection, String old, String wanted) {
        connection.beginBatchEdit();
        try {
            connection.finishComposingText();
            connection.deleteSurroundingText(old.length(), 0);
            connection.commitText(wanted, 1);
        } finally {
            connection.endBatchEdit();
        }
    }

    private static void expect(String word) {
        boolean first = stretched == null;
        stretched = word;
        if (!first || tailDone > 2) return;
        // If Gboard types the letter as well, this is not the way to do it.
        KeyboardHost.MAIN.postDelayed(() -> KeyboardHost.attempt("tail check", () -> {
            InputMethodService service = KeyboardHost.lastService();
            String expected = stretched;
            String now = service == null || expected == null
                    ? null : wordBefore(service.getCurrentInputConnection());
            if (now == null || now.isEmpty()) return;
            if (now.equals(expected)) tailDone++;
            else tailFailed++;
        }), CHECK_MS);
    }

    /** Puts a stretched word back if Gboard has corrected it at the space. */
    private static void restore(InputConnection connection) {
        String word = restoring;
        restoring = null;
        if (word == null) return;
        CharSequence before = connection == null
                ? null : connection.getTextBeforeCursor(word.length() + CONTEXT, 0);
        if (before == null || before.length() < 2) return;
        String text = before.toString();
        if (!text.endsWith(" ") || text.endsWith(word + " ")) return;
        String now = lastWord(text.substring(0, text.length() - 1));
        if (now.isEmpty() || !collapse(now).equals(collapse(word))) return;
        replace(connection, now + " ", word + " ");
    }

    /**
     * The word that is being stretched by one more {@code letter}, or null if it does not end with
     * that letter or has no marks to lose.
     */
    static String base(String word, char letter) {
        int end = word.length();
        while (end > 0 && Character.toLowerCase(word.charAt(end - 1)) == letter) end--;
        boolean toned = end > 0 && isLetterWithTone(word.charAt(end - 1), letter);
        if (!toned && end == word.length()) return null;
        String base = word.substring(0, toned ? end : end + 1);
        for (int i = 0; i < base.length(); i++) if (base.charAt(i) > 0x7F) return base;
        return null;
    }

    private static boolean isLetterWithTone(char c, char letter) {
        String plain = TelexDecoder.withoutTones(String.valueOf(c));
        return plain.length() == 1 && plain.charAt(0) == letter;
    }

    /** What Telex makes of the word if a, e or o comes once more; else something never found. */
    static String doubled(String word) {
        String plain = TelexDecoder.withoutTones(word);
        int vowel = "aeo".indexOf(plain.charAt(plain.length() - 1));
        return vowel < 0 ? "?" : plain.substring(0, plain.length() - 1)
                + "\u00E2\u00EA\u00F4".charAt(vowel);
    }

    private static String collapse(String word) {
        StringBuilder result = new StringBuilder();
        for (char c : TelexDecoder.withoutTones(word).toCharArray()) {
            if (result.length() == 0 || result.charAt(result.length() - 1) != c) result.append(c);
        }
        return result.toString();
    }

    private static String wordBefore(InputConnection connection) {
        CharSequence before = connection == null
                ? null : connection.getTextBeforeCursor(CONTEXT, 0);
        return before == null ? null : lastWord(before.toString());
    }

    private static String lastWord(String text) {
        int start = text.length();
        while (start > 0 && (Character.isLetter(text.charAt(start - 1))
                || Character.getType(text.charAt(start - 1)) == Character.NON_SPACING_MARK)) {
            start--;
        }
        return text.substring(start);
    }
}
