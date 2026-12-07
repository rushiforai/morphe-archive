package io.github.sabopura.violatv.chat;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    /** What lies in [token] after [start] (its beginning) and before the last [end]; null when it isn't that token. */
    private static String between(String token, String start, String end) {
        if (!token.startsWith(start) || !token.endsWith(")")) return null;
        int last = end.equals(")") ? token.length() - 1 : token.lastIndexOf(end);
        return last < start.length() ? null : token.substring(start.length(), last);
    }
}
