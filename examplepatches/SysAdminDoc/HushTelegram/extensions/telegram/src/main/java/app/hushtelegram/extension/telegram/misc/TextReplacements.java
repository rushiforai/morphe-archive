/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Typeface;
import android.text.Editable;
import android.text.NoCopySpan;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.style.CharacterStyle;
import android.text.style.ClickableSpan;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Text replacements: a short text from your list, typed in the message box or a caption and followed
 * by a space, a new line or punctuation, turns into the longer one next to it.
 *
 * <p>Only typing sets one off. A paste, a draft coming back or a message being edited never does, and
 * neither does a word inside a link, code, a bot command, a hashtag or a mention. The swap waits
 * until the keyboard is done with the word. Backspace as the very next thing puts back what was
 * typed, and that word is left alone from then on. What's typed is never kept, logged or sent
 * anywhere: only the list is saved.
 */
public final class TextReplacements {
    private TextReplacements() {}

    /** Between a short text and what it becomes. */
    static final String ARROW = "->";
    /** How the longer text writes a new line. */
    public static final String NEW_LINE = "\\n";
    public static final int MAX_RULES = 200;
    static final int MAX_SHORT = 32;
    static final int MAX_LONG = 1_000;
    /** The most characters the list can be kept in. A settings file takes 8,192 for one value. */
    public static final int MAX_TEXT = 6_000;

    private static final Pattern SPACED = Pattern.compile("(\\S+)\\s+->\\s+(\\S.*)");
    private static final Pattern TIGHT = Pattern.compile("(\\S+?)\\s*->\\s*(\\S.*)");
    /** An address being typed: a scheme, www, or a dot between two letters or digits. */
    private static final Pattern ADDRESS = Pattern.compile("://|(?i:^\\W*www\\.)|[\\p{L}\\p{N}]\\.[\\p{L}\\p{N}]");
    /** Punctuation that doesn't end a word: it starts or joins a name, a command, a path or a style. */
    private static final String JOINS = "@#/\\%&*'_\u2019";

    /** One line of the list: [from] typed becomes [to]. */
    public static final class Rule {
        final String from;
        final String to;

        Rule(String from, String to) {
            this.from = from;
            this.to = to;
        }

        /** The rule as the editor shows it, a new line in the longer text written {@code \n}. */
        @Override
        public String toString() {
            return from + ' ' + ARROW + ' ' + to.replace("\\", "\\\\").replace("\n", NEW_LINE);
        }
    }

    /** What a list holds: its rules in order, and how many lines with something on them weren't one. */
    public static final class Parsed {
        public final List<Rule> rules;
        public final int skipped;

        Parsed(List<Rule> rules, int skipped) {
            this.rules = Collections.unmodifiableList(rules);
            this.skipped = skipped;
        }

        /** The rules, one a line, as they're kept. */
        public String text() {
            StringBuilder text = new StringBuilder();
            for (Rule rule : rules) {
                if (text.length() > 0) text.append('\n');
                text.append(rule);
            }
            return text.toString();
        }
    }

    // ---- The list ------------------------------------------------------------------------------

    /**
     * The rules in [typed], one a line. A line that isn't one, or whose short text an earlier line
     * already has, is skipped and counted.
     */
    public static Parsed parse(String typed) {
        List<Rule> rules = new ArrayList<>();
        Set<String> taken = new HashSet<>();
        int skipped = 0;
        if (typed != null) {
            for (String line : typed.split("\n")) {
                if (line.trim().isEmpty()) continue;
                Rule rule = rules.size() < MAX_RULES ? rule(line.trim()) : null;
                if (rule == null || !taken.add(rule.from.toLowerCase(Locale.ROOT))) {
                    skipped++;
                } else {
                    rules.add(rule);
                }
            }
        }
        return new Parsed(rules, skipped);
    }

    /** Whether [text] is a list as the editor keeps it: every line a rule, written its way, and short enough. */
    public static boolean allowed(String text) {
        if (text == null || text.length() > MAX_TEXT) return false;
        Parsed parsed = parse(text);
        return parsed.skipped == 0 && parsed.text().equals(text);
    }

    /** The rule [line] holds, or null when it isn't one. */
    private static Rule rule(String line) {
        Matcher parts = SPACED.matcher(line);
        if (!parts.matches()) {
            parts = TIGHT.matcher(line);
            if (!parts.matches()) return null;
        }
        String from = parts.group(1);
        String to = unescaped(parts.group(2));
        if (from.length() > MAX_SHORT || to.length() > MAX_LONG || to.trim().isEmpty() || from.equals(to)) return null;
        // A command, a mention, a hashtag, an address or a style mark never sets one off, so it can't be one.
        if ("/@#".indexOf(from.charAt(0)) >= 0 || from.indexOf('`') >= 0 || ADDRESS.matcher(from).find()) return null;
        for (int at = 0; at < from.length(); at++) {
            if (blank(from.charAt(at))) return null;
        }
        return new Rule(from, to);
    }

    /** {@code \n} in the longer text is a new line and {@code \\} a backslash. Any other backslash stays. */
    private static String unescaped(String written) {
        StringBuilder text = new StringBuilder(written.length());
        for (int at = 0; at < written.length(); at++) {
            char next = at + 1 < written.length() ? written.charAt(at + 1) : 0;
            if (written.charAt(at) == '\\' && (next == 'n' || next == '\\')) {
                text.append(next == 'n' ? '\n' : '\\');
                at++;
            } else {
                text.append(written.charAt(at));
            }
        }
        return text.toString();
    }

    /** The list kept for the row. What was saved, paused or not. */
    public static Parsed saved() {
        return parse(Settings.TEXT_REPLACEMENT_LIST.savedValue());
    }

    /** Keeps [list] in place of any before. Off the main thread. */
    public static boolean save(Parsed list) {
        return Settings.TEXT_REPLACEMENT_LIST.saveCommitted(list.text());
    }

    private static volatile String readFrom;
    private static volatile List<Rule> read = Collections.emptyList();

    /** The rules typing is checked against, read again only when the list changed. */
    private static List<Rule> rules() {
        String list = Settings.TEXT_REPLACEMENT_LIST.savedValue();
        if (!list.equals(readFrom)) {
            read = parse(list).rules;
            readFrom = list;
        }
        return read;
    }

    // ---- The word before a space or punctuation --------------------------------------------------

    /** A short text found in what's typed, and what goes in its place. */
    static final class Swap {
        final int start;
        final String typed;
        final String put;
        final char after;

        Swap(int start, String typed, String put, char after) {
            this.start = start;
            this.typed = typed;
            this.put = put;
            this.after = after;
        }

        /** Where the longer text ends and what set the swap off begins. */
        int end() {
            return start + put.length();
        }
    }

    /** Whether [c] ends a word: a space, a new line or punctuation that doesn't join names together. */
    static boolean endsWord(char c) {
        if (blank(c)) return true;
        if (JOINS.indexOf(c) >= 0) return false;
        int type = Character.getType(c);
        return type == Character.OTHER_PUNCTUATION || type == Character.END_PUNCTUATION
                || type == Character.FINAL_QUOTE_PUNCTUATION;
    }

    private static boolean blank(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    /**
     * The swap for the word that ends at [end] in [text], where the character that ends it is, or
     * null when that word isn't on the list or is somewhere nothing is swapped. The longest short
     * text wins. One typed with a capital first, as a keyboard starts a sentence, starts the longer
     * text with one too.
     */
    static Swap find(CharSequence text, int end, List<Rule> rules) {
        Swap best = null;
        for (Rule rule : rules) {
            int start = end - rule.from.length();
            if (start < 0 || best != null && start >= best.start) continue;
            String put = holds(text, start, rule.from) ? rule.to
                    : holds(text, start, capital(rule.from)) ? capital(rule.to) : null;
            if (put == null || !standsAlone(text, start)) continue;
            best = new Swap(start, text.subSequence(start, end).toString(), put, text.charAt(end));
        }
        return best == null || shielded(text, best.start, end) ? null : best;
    }

    private static String capital(String text) {
        int first = text.codePointAt(0);
        return new StringBuilder(text.length()).appendCodePoint(Character.toTitleCase(first))
                .append(text, Character.charCount(first), text.length()).toString();
    }

    private static boolean holds(CharSequence text, int start, String word) {
        if (start < 0 || start + word.length() > text.length()) return false;
        for (int at = 0; at < word.length(); at++) {
            if (text.charAt(start + at) != word.charAt(at)) return false;
        }
        return true;
    }

    /**
     * Whether nothing before [start] belongs to the same word: the text starts there, or a space,
     * an opening bracket or quote, a mark between words or an emoji comes right before.
     */
    private static boolean standsAlone(CharSequence text, int start) {
        int at = start;
        while (at > 0) {
            int before = Character.codePointBefore(text, at);
            at -= Character.charCount(before);
            switch (Character.getType(before)) {
                // An accent or a variation mark belongs to the letter or emoji before it.
                case Character.NON_SPACING_MARK:
                case Character.ENCLOSING_MARK:
                case Character.COMBINING_SPACING_MARK:
                case Character.FORMAT:
                    continue;
                case Character.START_PUNCTUATION:
                case Character.INITIAL_QUOTE_PUNCTUATION:
                case Character.FINAL_QUOTE_PUNCTUATION:
                case Character.OTHER_SYMBOL:
                case Character.MODIFIER_SYMBOL:
                    return before != '`' && JOINS.indexOf(before) < 0;
                default:
                    return Character.isWhitespace(before) || Character.isSpaceChar(before)
                            || ",;!?\"\u060C\u061B\u061F\u3002\u3001\uFF0C\uFF1B\uFF01\uFF1F\u2026".indexOf(before) >= 0;
            }
        }
        return true;
    }

    /** Whether the word from [start] to [end] is in a link, code or a mention, or was put back by hand. */
    private static boolean shielded(CharSequence text, int start, int end) {
        int token = start;
        while (token > 0 && !blank(text.charAt(token - 1))) token--;
        if (token < start && ADDRESS.matcher(text.subSequence(token, start)).find()) return true;
        if (inTypedCode(text, start)) return true;
        if (!(text instanceof Spanned)) return false;
        Spanned styled = (Spanned) text;
        for (Object span : styled.getSpans(start, end, Object.class)) {
            int from = styled.getSpanStart(span);
            int to = styled.getSpanEnd(span);
            // One that only touches the word, like the keyboard's own marks, says nothing about it.
            if (from >= end || to <= start) continue;
            if (span instanceof ClickableSpan || span instanceof PutBack && from == start && to == end) return true;
            if (span instanceof CharacterStyle && monospace((CharacterStyle) span)) return true;
        }
        return false;
    }

    /** Whether a code mark typed before [start] is still open: three backticks anywhere, or one on the line. */
    private static boolean inTypedCode(CharSequence text, int start) {
        boolean block = false;
        boolean inline = false;
        for (int at = 0; at < start; at++) {
            char c = text.charAt(at);
            if (c == '\n') {
                inline = false;
            } else if (c == '`') {
                if (at + 2 < start && text.charAt(at + 1) == '`' && text.charAt(at + 2) == '`') {
                    block = !block;
                    inline = false;
                    at += 2;
                } else if (!block) {
                    inline = !inline;
                }
            }
        }
        return block || inline;
    }

    /**
     * Whether [style] draws text in a fixed width face, which is how Telegram's box shows code. Its
     * own style classes have obfuscated names, so this asks what the text would be drawn in.
     */
    private static boolean monospace(CharacterStyle style) {
        TextPaint paint = new TextPaint();
        paint.setTypeface(null);
        style.updateDrawState(paint);
        Typeface face = paint.getTypeface();
        if (face == null) return false;
        if (face.equals(Typeface.MONOSPACE)) return true;
        paint.setTextSize(100f);
        return paint.measureText("i") == paint.measureText("W");
    }

    /** Marks a word that was put back, so ending it again leaves it. It goes with the word and is never copied. */
    private static final class PutBack implements NoCopySpan {}

    // ---- Typing ----------------------------------------------------------------------------------

    private static boolean on() {
        return Utils.settingsReady() && Settings.TEXT_REPLACEMENTS.get();
    }

    /**
     * Watches one of Telegram's editors. A swap is made in a turn of its own, after the keyboard's
     * edit is through, and only if the word is still there and the keyboard has let go of it.
     */
    static final class Watcher implements TextWatcher {
        private final EditText box;
        /** The edit under way is this class's own. */
        private boolean own;
        /** The swap Backspace still takes back: gone with whatever is typed or deleted next. */
        private Swap last;

        Watcher(EditText box) {
            this.box = box;
        }

        @Override
        public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

        @Override
        public void afterTextChanged(Editable text) {}

        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
            if (own) return;
            Swap done = last;
            last = null;
            // An undo puts text back. Nobody typed it.
            if (MessageUndo.applying()) return;
            try {
                if (!on()) return;
                int end = start + count;
                if (done != null && holds(text, done.start, done.put)) {
                    // Only what set the swap off was deleted.
                    if (before - count == 1 && start + before == done.end() + 1) {
                        Utils.runOnMainThread(() -> putBack(done, String.valueOf(done.after)));
                        return;
                    }
                    // A letter right after the dot: it was an address all along.
                    if (done.after == '.' && count - before == 1 && end == done.end() + 2
                            && Character.isLetterOrDigit(text.charAt(end - 1))) {
                        Utils.runOnMainThread(() -> putBack(done, ""));
                        return;
                    }
                }
                if (count < 1 || count - before != 1 || !endsWord(text.charAt(end - 1))) return;
                List<Rule> rules = rules();
                if (rules.isEmpty() || MessageBox.kind(box) == MessageBox.OTHER) return;
                Swap swap = find(text, end - 1, rules);
                if (swap != null) Utils.runOnMainThread(() -> put(swap));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.NORMAL_PASTE, "text replacement", failure);
            }
        }

        /** Puts the longer text where the short one still is. */
        private void put(Swap swap) {
            try {
                Editable text = box.getText();
                int end = swap.start + swap.typed.length();
                if (text == null || !on() || !holds(text, swap.start, swap.typed + swap.after)) return;
                if (composing(text, swap.start, end)) return;
                int rest = text.length() - swap.typed.length();
                replace(text, swap.start, end, swap.put);
                if (text.length() - rest != swap.put.length() || !holds(text, swap.start, swap.put)) {
                    // A length filter on the box cut it short: better the short text than half the long one.
                    replace(text, swap.start, swap.start + Math.max(0, text.length() - rest), swap.typed);
                    return;
                }
                last = swap;
                HookStatus.counted(FamilyNames.NORMAL_PASTE, "text replacement");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.NORMAL_PASTE, "text replacement", failure);
            }
        }

        /** Puts the short text back where the longer one still is, with [deleted] after it again. */
        private void putBack(Swap swap, String deleted) {
            try {
                Editable text = box.getText();
                if (text == null || !holds(text, swap.start, swap.put)) return;
                replace(text, swap.start, swap.end(), swap.typed + deleted);
                int end = swap.start + swap.typed.length();
                if (holds(text, swap.start, swap.typed)) {
                    text.setSpan(new PutBack(), swap.start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.NORMAL_PASTE, "text replacement put back", failure);
            }
        }

        private void replace(Editable text, int start, int end, String with) {
            own = true;
            box.beginBatchEdit();
            try {
                text.replace(start, end, with);
            } finally {
                box.endBatchEdit();
                own = false;
            }
        }

        private static boolean composing(Editable text, int start, int end) {
            int from = BaseInputConnection.getComposingSpanStart(text);
            int to = BaseInputConnection.getComposingSpanEnd(text);
            return from >= 0 && to >= 0 && Math.min(from, to) < end && Math.max(from, to) > start;
        }
    }
}
