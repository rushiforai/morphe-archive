/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/**
 * Fill in Y/N. Reader-insert fics write Y/N where the reader's own name goes, and with a name set
 * this shows that name instead: {@code Y/N}, {@code y/n} and {@code (Y/N)} standing alone in a
 * post's text, with no letter, digit or slash touching them.
 *
 * <p>Only what's drawn changes. Tumblr makes each paragraph's text from the post as it came, through
 * the platform's {@link Spannable.Factory}, then puts the paragraph's formats on it at the places the
 * post gives them. {@link #factory} hands Tumblr a factory that makes that text filled in, and the
 * formats land where they would have, since the filled text moves each place past a Y/N by the
 * difference in length. The post itself stays as written, so what's copied, reblogged or edited
 * keeps its Y/N, and tags and blog names are drawn elsewhere.
 *
 * <p>A paragraph with a spoiler stays as written: Tumblr hides a spoiler on a copy of the text at
 * the post's own places, which the filled text would move.
 */
public final class ReaderName {
    /** The longest name the row takes, about two words. */
    public static final int LONGEST = 40;

    /** What the diagnostic report counts. Fixed text only. */
    static final String FILLED = "paragraph with Y/N filled in";

    /** The format that hides words until a tap. Tumblr's API models keep their names. */
    static final String SPOILER = "com.tumblr.rumblr.model.post.blocks.format.SpoilerFormat";

    /**
     * Pads a name shorter than the Y/N it takes, so the filled text is never shorter than the
     * written one. Tumblr cuts a format that runs past the text at the text's length, and a shorter
     * text would cut a format the post placed before its end. Word joiner, drawn as nothing.
     */
    static final char PAD = (char) 0x2060;

    /** The block class and its one list getter, its formats, found the first time one is read. */
    @Nullable private static volatile Class<?> formatsOwner;
    @Nullable private static volatile Method formatsGetter;

    private ReaderName() {
    }

    /**
     * Injected where Tumblr gets the factory that makes a paragraph's text, with that factory and
     * the paragraph's block. Answers the factory to use: the same one unless a name is set. Never
     * throws.
     */
    @Nullable
    public static Spannable.Factory factory(@Nullable Spannable.Factory stock, @Nullable Object block) {
        try {
            if (stock == null) return null;
            String name = name();
            return name.isEmpty() ? stock : new Filling(stock, block, name);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILL_READER_NAME, "paragraph", failure);
            return stock;
        }
    }

    /** The name to show, or nothing while the switch is off, paused or no name is set. */
    static String name() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.READER_NAME_TEXT.installed()) return "";
        HookStatus.invoked(FamilyNames.FILL_READER_NAME);
        if (!Settings.FILL_READER_NAME.get()) return "";
        String name = clean(TextSettings.READER_NAME.get());
        return name == null ? "" : name;
    }

    /**
     * [typed] as the name row keeps it, trimmed, or null when it's more than one line or longer than
     * {@link #LONGEST}. Nothing is a name too: it turns the switch's work off.
     */
    @Nullable
    public static String clean(@Nullable String typed) {
        if (typed == null) return null;
        String name = typed.trim();
        if (name.length() > LONGEST || name.indexOf('\n') >= 0 || name.indexOf('\r') >= 0) return null;
        return name;
    }

    /** Where each Y/N standing alone in [text] starts and ends, two numbers a find, in order. */
    static int[] tokens(String text) {
        int[] found = new int[0];
        int count = 0;
        for (int slash = text.indexOf('/'); slash >= 0; slash = text.indexOf('/', slash + 1)) {
            if (slash < 1 || slash + 1 >= text.length()) continue;
            char y = text.charAt(slash - 1), n = text.charAt(slash + 1);
            boolean upper = y == 'Y' && n == 'N';
            if (!upper && !(y == 'y' && n == 'n')) continue;
            int start = slash - 1, end = slash + 2;
            if (upper && start > 0 && end < text.length() && text.charAt(start - 1) == '(' && text.charAt(end) == ')'
                    && alone(text, start - 2) && alone(text, end + 1)) {
                start--;
                end++;
            } else if (!alone(text, start - 1) || !alone(text, end)) {
                continue;
            }
            if (count == found.length) found = Arrays.copyOf(found, Math.max(4, count * 2));
            found[count++] = start;
            found[count++] = end;
        }
        return Arrays.copyOf(found, count);
    }

    /** Whether the character at [at] leaves a Y/N beside it standing alone: none there, or not a letter, digit or slash. */
    private static boolean alone(String text, int at) {
        if (at < 0 || at >= text.length()) return true;
        char c = text.charAt(at);
        return !Character.isLetterOrDigit(c) && c != '/';
    }

    /**
     * Whether [block] has a spoiler among its formats, or its formats can't be read, as then a
     * spoiler can't be ruled out.
     */
    static boolean mayHideWords(@Nullable Object block) throws ReflectiveOperationException {
        if (block == null) return true;
        Method getter = formatsGetter;
        if (formatsOwner != block.getClass()) {
            getter = null;
            for (Method method : block.getClass().getMethods()) {
                if (method.getParameterTypes().length != 0 || method.getReturnType() != List.class
                        || Modifier.isStatic(method.getModifiers())) continue;
                if (getter != null) return true;
                getter = method;
            }
            formatsGetter = getter;
            formatsOwner = block.getClass();
        }
        if (getter == null) return true;
        Object formats = getter.invoke(block);
        if (!(formats instanceof List)) return formats != null;
        for (Object format : (List<?>) formats) {
            if (format != null && SPOILER.equals(format.getClass().getName())) return true;
        }
        return false;
    }

    /** Makes a paragraph's text filled in when it has a Y/N standing alone, else as Tumblr would. */
    static final class Filling extends Spannable.Factory {
        private final Spannable.Factory stock;
        @Nullable private final Object block;
        private final String name;

        Filling(Spannable.Factory stock, @Nullable Object block, String name) {
            this.stock = stock;
            this.block = block;
            this.name = name;
        }

        @Override
        public Spannable newSpannable(CharSequence source) {
            try {
                // Tumblr makes it from the post's plain string. Anything already on it would need moving too.
                if (source != null && source.length() >= 3 && !(source instanceof Spanned)) {
                    String written = source.toString();
                    int[] found = tokens(written);
                    if (found.length > 0 && !mayHideWords(block)) {
                        HookStatus.counted(FamilyNames.FILL_READER_NAME, FILLED);
                        return new Filled(written, found, name);
                    }
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.FILL_READER_NAME, "paragraph", failure);
            }
            return stock.newSpannable(source);
        }
    }

    /**
     * A paragraph's text with the name in place of each Y/N, which takes the places Tumblr's
     * formats give, counted in the text as written, and puts each where it falls now.
     */
    static final class Filled extends SpannableStringBuilder {
        private final int[] tokens;
        private final int name;

        Filled(String written, int[] tokens, String name) {
            super(fill(written, tokens, name));
            this.tokens = tokens;
            this.name = name.length();
        }

        private static String fill(String written, int[] tokens, String name) {
            StringBuilder filled = new StringBuilder(written.length() + tokens.length * name.length());
            int from = 0;
            for (int k = 0; k < tokens.length; k += 2) {
                filled.append(written, from, tokens[k]).append(name);
                for (int pad = name.length(); pad < tokens[k + 1] - tokens[k]; pad++) filled.append(PAD);
                from = tokens[k + 1];
            }
            return filled.append(written, from, written.length()).toString();
        }

        /** How long the name stands in this text in place of a Y/N [length] long. */
        private int width(int length) {
            return Math.max(name, length);
        }

        /**
         * Where place [at] of the text as written falls in this one. A place inside a Y/N goes to
         * the name's start, or to its end when it ends a span. Past the text, the text's end.
         */
        int shown(int at, boolean end) {
            int shift = 0;
            for (int k = 0; k < tokens.length; k += 2) {
                if (at <= tokens[k]) break;
                int length = tokens[k + 1] - tokens[k];
                if (at < tokens[k + 1]) return tokens[k] + shift + (end ? width(length) : 0);
                shift += width(length) - length;
            }
            return Math.max(0, Math.min(at + shift, length()));
        }

        @Override
        public void setSpan(Object what, int start, int end, int flags) {
            super.setSpan(what, shown(start, false), shown(end, true), flags);
        }
    }
}
