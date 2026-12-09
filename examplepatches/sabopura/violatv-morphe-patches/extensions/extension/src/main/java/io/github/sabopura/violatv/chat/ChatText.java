package io.github.sabopura.violatv.chat;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Settings;

/**
 * A live chat message's text, read from its tokens as Twitch prints them (Kotlin's toString of each token), for the
 * features that look at what a message says. Every reader of a message's text reads it here, and each token kind is
 * read one way (QA 1.1.0, Q6-W1). Twitch 32.2.0's live tokens (lpp) print "TextToken(text=…)", "MentionToken(text=@…,
 * userName=…, isLocalUser=…)", "EmoteToken(id=…, text=…)", "GifToken(text=…, id=…, url=…)", "UrlToken(url=…, hidden=…)",
 * "BitsToken(cheermote=…, numBits=…)" and "CensoredTextToken(text=…, trackingInfo=CensoredMessageTrackingInfo(…))";
 * those Twitch makes itself (dpp, MessageToken) print "TextToken(text=…, flags=…)", "MentionToken(text=…, username=…, …)",
 * "EmoticonToken(text=…, id=…)", "EmoteToken(text=…, id=…)", "GifToken(…)", "UrlToken(url=…, hidden=false)" and
 * "BitsToken(prefix=…, numBits=…)". Each is read for two uses:
 * <ul>
 *   <li>shown ([part], [of], [words]): what the viewer may see, copy, search or have translated. A censored word is
 *   as many "*" as it has characters, as Twitch's chat row draws it, and a link Twitch hides (hidden=true, drawn as
 *   "link deleted") is left out: the word Twitch hid never reaches the danmaku, the streamer's notes, the menu's copy
 *   or search, or a translator.</li>
 *   <li>matched ([matched]): what the viewer's own lists are matched with (hidden and highlighted words,
 *   the viewer's names). A censored word is the word itself: a message holding a word the viewer hides is hidden even
 *   when Twitch has starred that word, since it still says it. Nothing read this way is shown.</li>
 * </ul>
 * A cheer, and a token of a kind not known here, has no text: it is skipped, never printed whole. A token's text may
 * hold ", " itself, so each is cut at the last of the names of the fields after it. A text token's flags are AutoMod's
 * levels, printed as AutoModFlags or AutoModMessageFlags in every Twitch version here: only that whole form is cut off,
 * so a live message saying ", flags=" keeps its text (QA 1.1.0, Q6-V8).
 */
final class ChatText {
    /** The longest text kept of one message: Twitch's limit is 500 characters (code points: an emoji is one). */
    static final int LONGEST = 500;
    /** The flags a text token Twitch made ends with: AutoMod's four levels. */
    private static final Pattern FLAGS = Pattern.compile("^TextToken\\(text=(.*), flags=AutoMod(?:Message)?Flags\\(identityLevel=-?\\d+, "
            + "sexualLevel=-?\\d+, aggressiveLevel=-?\\d+, profanityLevel=-?\\d+\\)\\)$", Pattern.DOTALL);

    private ChatText() {
    }

    /**
     * The text [tokens] print, joined, at most [LONGEST] code points (Twitch counts an emoji as one, so a message of 250
     * emoji and a word keeps its word, QA 1.1.0, Q6-V8); "" for none.
     */
    static String of(List<?> tokens) {
        return join(tokens, false);
    }

    private static String join(List<?> tokens, boolean matched) {
        if (tokens == null) return "";
        StringBuilder out = new StringBuilder();
        for (Object token : tokens) {
            String part = read(String.valueOf(token), matched);
            if (part != null) out.append(part);
            if (out.length() > 2 * LONGEST) break;
        }
        return cutPoints(out.toString(), LONGEST);
    }

    /** [text] cut to at most [most] code points. */
    static String cutPoints(String text, int most) {
        if (text.codePointCount(0, text.length()) <= most) return text;
        return text.substring(0, text.offsetByCodePoints(0, most));
    }

    /**
     * The words alone of [tokens] (their text tokens, a censored word as its stars), with spaces made one and the ends
     * trimmed, at most [LONGEST] characters: no mention, emote, link, GIF or cheer. This is what chat.translate
     * translates and sends, so the word Twitch hid is never sent.
     */
    static String words(List<?> tokens) {
        if (tokens == null) return "";
        StringBuilder out = new StringBuilder();
        for (Object token : tokens) {
            String printed = String.valueOf(token);
            String part = printed.startsWith("CensoredTextToken(") ? part(printed) : textOf(printed);
            if (part != null) out.append(part).append(' ');
        }
        String words = Settings.oneSpace(out.toString());
        return cut(words, LONGEST);
    }

    /** [text] cut to at most [most] chars, never between the two halves of an emoji or another character beyond them. */
    static String cut(String text, int most) {
        if (text.length() <= most) return text;
        return text.substring(0, Character.isHighSurrogate(text.charAt(most - 1)) ? most - 1 : most);
    }

    /** The text of a text token, with or without its flags; null for a token of another kind. */
    static String textOf(String token) {
        Matcher flagged = FLAGS.matcher(token);
        return flagged.matches() ? flagged.group(1) : between(token, "TextToken(text=", ")");
    }

    /** What one token shows: its text, a censored word's stars, or null for a token with none (a cheer, a hidden link, a kind not known). */
    static String part(String token) {
        return read(token, false);
    }

    /**
     * The text [tokens] say for the viewer's lists, joined as [of] joins what they show, but a censored word as itself
     * and a hidden link's address; never shown.
     */
    static String matched(List<?> tokens) {
        return join(tokens, true);
    }

    private static String read(String token, boolean matched) {
        String text = textOf(token);
        if (text != null) return text;
        if (token.startsWith("CensoredTextToken(")) {
            String word = censored(token);
            return matched ? word : stars(word == null ? UNREAD_STARS : word.length());
        }
        text = between(token, "MentionToken(text=", ", userName=");
        if (text == null) text = between(token, "MentionToken(text=", ", username=");
        if (text == null && token.startsWith("EmoteToken(id=") && token.endsWith(")") && token.contains(", text=")) {
            text = token.substring(token.indexOf(", text=") + ", text=".length(), token.length() - 1);
        }
        if (text == null) text = between(token, "EmoticonToken(text=", ", id=");
        if (text == null) text = between(token, "EmoteToken(text=", ", id=");
        if (text == null) text = between(token, "GifToken(text=", ", id=");
        if (text == null && token.endsWith(", hidden=false)")) text = between(token, "UrlToken(url=", ", hidden=");
        if (text == null && matched && token.endsWith(", hidden=true)")) text = between(token, "UrlToken(url=", ", hidden=");
        return text;
    }

    /** How many stars stand for a censored word whose token does not read as Twitch 32.2.0 prints it. */
    static final int UNREAD_STARS = 3;
    private static final String CENSORED = "CensoredTextToken(text=";
    private static final String TRACKED = ", trackingInfo=CensoredMessageTrackingInfo(originalMessagePart=";
    /** How a censored token ends: which of the viewer's chat filters starred it (Twitch's ChatFiltersTriggered). */
    private static final Pattern FILTERED = Pattern.compile(", chatFiltersTriggered=ChatFiltersTriggered\\((?:[A-Za-z]+=(?:true|false)(?:, )?)*\\)\\)\\)$");

    /**
     * The word Twitch starred in a censored token, or null when the token does not read as Twitch prints it. The word
     * is printed twice (its text, and the original part its tracking keeps: Twitch passes one string for both), so it
     * is found by its length whatever it holds, ", trackingInfo=" too.
     */
    static String censored(String token) {
        if (!token.startsWith(CENSORED)) return null;
        Matcher end = FILTERED.matcher(token);
        if (!end.find()) return null;
        String body = token.substring(CENSORED.length(), end.start());
        int word = (body.length() - TRACKED.length()) / 2;
        if (word < 0 || 2 * word + TRACKED.length() != body.length() || !body.startsWith(TRACKED, word)
                || !body.regionMatches(0, body, word + TRACKED.length(), word)) {
            return null;
        }
        return body.substring(0, word);
    }

    /** [count] stars, as Twitch draws a censored word. */
    static String stars(int count) {
        char[] stars = new char[count];
        Arrays.fill(stars, '*');
        return new String(stars);
    }

    /** The ID of the Twitch emote [token] is (either way Twitch prints one), or null when it is another token. */
    static String emoteId(String token) {
        if (!token.endsWith(")")) return null;
        if (token.startsWith("EmoteToken(id=") && token.contains(", text=")) {
            return token.substring("EmoteToken(id=".length(), token.indexOf(", text="));
        }
        if ((token.startsWith("EmoticonToken(text=") || token.startsWith("EmoteToken(text=")) && token.contains(", id=")) {
            return token.substring(token.lastIndexOf(", id=") + ", id=".length(), token.length() - 1);
        }
        return null;
    }

    /** Whether [tokens] hold a mention Twitch made of the signed-in viewer (its own "@name" check). */
    static boolean mentionsViewer(List<?> tokens) {
        if (tokens == null) return false;
        for (Object token : tokens) {
            String text = String.valueOf(token);
            if (text.startsWith("MentionToken(") && text.endsWith(", isLocalUser=true)")) return true;
        }
        return false;
    }

    /** What lies in [token] after [start] (its beginning) and before the last [end]; null when it isn't that token. */
    private static String between(String token, String start, String end) {
        if (!token.startsWith(start) || !token.endsWith(")")) return null;
        int last = end.equals(")") ? token.length() - 1 : token.lastIndexOf(end);
        return last < start.length() ? null : token.substring(start.length(), last);
    }

    /** [text] as matched: NFKC (full-width letters as plain ones) and without letter case; "" for null. */
    static String plain(String text) {
        return text == null ? "" : Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    /**
     * Whether [text] names [name] (both plain). A name in a script written with spaces between words (Latin, Cyrillic,
     * Korean…) must stand as a whole word: no letter, digit, mark or _ of such a script right before or after it, so
     * "ann" is found in "@ann", "Ann!" and "annさん" but not in "planning", "ann_99" or "anné". A name holding a
     * letter of a script written without spaces (Japanese, Chinese, Thai…) is found wherever it is, as "きたむ" in
     * "きたむさん". A leading @ of [name] is left out, so "@sora" and "sora" both find "@sora".
     */
    static boolean names(String text, String name) {
        String wanted = name.startsWith("@") ? name.substring(1) : name;
        if (wanted.isEmpty()) return false;
        boolean word = true;
        for (int i = 0; i < wanted.length(); i = wanted.offsetByCodePoints(i, 1)) word &= !spaceless(wanted.codePointAt(i));
        for (int at = text.indexOf(wanted); at >= 0; at = text.indexOf(wanted, at + 1)) {
            if (!word) return true;
            int end = at + wanted.length();
            if ((at == 0 || !inWord(text.codePointBefore(at))) && (end == text.length() || !inWord(text.codePointAt(end)))) return true;
        }
        return false;
    }

    /** Whether [c] goes on a word of a script written with spaces: a letter, digit or mark of one, or _. */
    static boolean inWord(int c) {
        if (c == '_') return true;
        int type = Character.getType(c);
        boolean mark = type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK || type == Character.ENCLOSING_MARK;
        return (mark || Character.isLetterOrDigit(c)) && !spaceless(c);
    }

    /** Whether [c] is of a script written without spaces between words, or the long vowel mark ー that goes with kana. */
    static boolean spaceless(int c) {
        if (c == 0x30FC || c == 0xFF70) return true;
        Character.UnicodeScript script = Character.UnicodeScript.of(c);
        return script == Character.UnicodeScript.HAN || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA || script == Character.UnicodeScript.THAI
                || script == Character.UnicodeScript.LAO || script == Character.UnicodeScript.KHMER
                || script == Character.UnicodeScript.MYANMAR;
    }
}
