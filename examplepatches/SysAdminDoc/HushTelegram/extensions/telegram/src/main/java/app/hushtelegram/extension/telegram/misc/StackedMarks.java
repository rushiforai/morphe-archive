/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;

import java.util.function.Predicate;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Zalgo text, letters with so many marks above and below them that a message runs over the ones
 * around it. Telegram swaps the plainest of these marks for an invisible character in messages over
 * 200 characters long. With {@link Settings#FILTER_ZALGO} on, the marks a letter has beyond what a
 * written language uses are swapped the same way in every message and caption. The text keeps its
 * length, so its links and formatting stay where they are.
 */
public final class StackedMarks {
    private StackedMarks() {}

    static final String CLEANED = "zalgo text cleaned";

    /** The zero-width non-joiner Telegram puts in a removed mark's place. */
    static final char NOTHING = (char) 0x200C;

    /** Polytonic Greek puts three accents on one letter, and nothing common goes past that. */
    private static final int ACCENTS = 3;

    /** A Hebrew letter can carry a dot, a second dot, a vowel, a chant mark and a stress mark. */
    private static final int MARKS = 5;

    /**
     * Called with each message's text and caption before Telegram adds emoji and links to it.
     *
     * @param message Telegram's MessageObject
     * @return the text to show, as long as the text given
     */
    public static CharSequence clean(Object message, CharSequence text) {
        HookStatus.invoked(FamilyNames.REVEAL_SPOILERS);
        return thinned(message, text, StackedMarks::mine);
    }

    static CharSequence thinned(Object message, CharSequence text, Predicate<Object> mine) {
        try {
            if (text == null || !Utils.settingsReady() || !Settings.FILTER_ZALGO.get()) return text;
            String plain = without(text);
            // Yours stay as you wrote them, so editing one brings back what you sent.
            if (plain == null || mine.test(message)) return text;
            HookStatus.counted(FamilyNames.REVEAL_SPOILERS, CLEANED);
            if (!(text instanceof Spanned)) return plain;
            SpannableStringBuilder styled = new SpannableStringBuilder(plain);
            TextUtils.copySpansFrom((Spanned) text, 0, text.length(), Object.class, styled, 0);
            return styled;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.REVEAL_SPOILERS, "zalgo text", failure);
            return text;
        }
    }

    /**
     * The text with each letter's surplus marks swapped for {@link #NOTHING}, or null when there are
     * none. Once a letter has one too many, the rest of its marks go as well: a mark that follows the
     * swapped one would have no letter to sit on. The same mark twice in a row is one too many.
     */
    static String without(CharSequence text) {
        char[] out = null;
        int accents = 0;
        int marks = 0;
        char last = 0;
        boolean over = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!isMark(c)) {
                accents = marks = 0;
                last = 0;
                over = false;
                continue;
            }
            marks++;
            if (isAccent(c)) accents++;
            over |= c == last || accents > ACCENTS || marks > MARKS;
            last = c;
            if (!over) continue;
            if (out == null) out = text.toString().toCharArray();
            out[i] = NOTHING;
        }
        return out == null ? null : new String(out);
    }

    private static boolean isMark(char c) {
        if (c < 0x300) return false;
        // These choose how an emoji or letter before them is drawn, and take no room.
        if (c >= 0xFE00 && c <= 0xFE0F) return false;
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK;
    }

    /** The marks that belong to no one script, which zalgo generators pick from. */
    private static boolean isAccent(char c) {
        return c <= 0x36F || c >= 0x1AB0 && c <= 0x1AFF || c >= 0x1DC0 && c <= 0x1DFF || c >= 0x20D0 && c <= 0x20FF
                || c >= 0xFE20 && c <= 0xFE2F;
    }

    // Stub. The patch writes its body.

    /** Whether you sent the message (MessageObject.messageOwner.out). Replaced when patching. */
    public static boolean mine(Object message) { return false; }
}
