/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * What someone typed in a search bar, read as operators and words (#139): {@code from:@name},
 * {@code type:photo}, {@code ext:pdf}, {@code after:2026-01-31}, {@code before:2026-02-28},
 * {@code -word} and {@code "exact phrase"}, with the bar's own Regex and Match case buttons beside
 * them. An operator this can't read, {@code type:sofa} or {@code after:soon}, stays a word, the way
 * Telegram searches for it.
 *
 * <p>Telegram's server takes a text, one sender, one kind of media and two dates, so those go in the
 * request. Everything else is decided here, on the messages the server or the phone's own copy hands
 * back.
 */
final class SearchQuery {
    /** The kinds {@code type:} takes. */
    enum Kind { PHOTO, VIDEO, ROUND, VOICE, MUSIC, GIF, STICKER, FILE, LINK, FORWARDED }

    /** What's wrong with the pattern in the bar, or that nothing is. */
    enum Fault { NONE, UNREADABLE, SLOW }

    /** Longest pattern taken. */
    static final int LONGEST_PATTERN = 200;
    /** A pattern runs on this much text at a time, the longest {@link PatternGuard} answers for. */
    static final int WINDOW = 1 << PatternGuard.LINK_BITS;
    /** How much two windows share, so a match across their edge is still found. */
    static final int OVERLAP = 256;
    /** The shortest run of plain letters in a pattern worth asking the server for. */
    private static final int LITERAL = 3;

    private static final Map<String, Kind> KINDS = new HashMap<>();

    static {
        name(Kind.PHOTO, "photo", "photos", "picture", "image");
        name(Kind.VIDEO, "video", "videos");
        name(Kind.ROUND, "round", "videomessage");
        name(Kind.VOICE, "voice", "voices");
        name(Kind.MUSIC, "music", "audio", "song");
        name(Kind.GIF, "gif", "gifs");
        name(Kind.STICKER, "sticker", "stickers");
        name(Kind.FILE, "file", "files", "document", "doc");
        name(Kind.LINK, "link", "links", "url");
        name(Kind.FORWARDED, "forwarded", "forward", "fwd");
    }

    private static void name(Kind kind, String... names) {
        for (String each : names) KINDS.put(each, kind);
    }

    final List<String> words = new ArrayList<>();
    final List<String> phrases = new ArrayList<>();
    final List<String> without = new ArrayList<>();
    final Set<Kind> kinds = EnumSet.noneOf(Kind.class);
    /** Who sent it, without the @, or null. */
    @Nullable String from;
    /** {@link #from} was written as a username. */
    boolean username;
    @Nullable String ext;
    /** The first second that counts, or 0. */
    int after;
    /** The first second that's too late, or 0. */
    int before;
    final boolean regex;
    final boolean cased;
    @Nullable Pattern pattern;
    Fault fault = Fault.NONE;
    private String literal = "";

    private SearchQuery(boolean regex, boolean cased) {
        this.regex = regex;
        this.cased = cased;
    }

    static SearchQuery parse(@Nullable String typed, boolean regex, boolean cased) {
        return parse(typed, regex, cased, TimeZone.getDefault());
    }

    static SearchQuery parse(@Nullable String typed, boolean regex, boolean cased, TimeZone zone) {
        SearchQuery query = new SearchQuery(regex, cased);
        String text = typed == null ? "" : typed;
        // What's left once the operators are out, with its own spaces: a pattern may hold them.
        StringBuilder rest = new StringBuilder();
        int at = 0;
        while (at < text.length()) {
            char c = text.charAt(at);
            if (Character.isWhitespace(c)) {
                rest.append(c);
                at++;
                continue;
            }
            int[] end = {at};
            if (query.operator(text, at, end, zone)) {
                at = end[0];
                continue;
            }
            if (regex) {
                at = copyToken(text, at, rest);
                continue;
            }
            if (quote(c)) {
                String phrase = quoted(text, at, end);
                if (!phrase.isEmpty()) query.phrases.add(phrase);
                at = end[0];
                continue;
            }
            if (c == '-' && at + 1 < text.length() && !Character.isWhitespace(text.charAt(at + 1)) && text.charAt(at + 1) != '-') {
                String gone = quote(text.charAt(at + 1)) ? quoted(text, at + 1, end) : token(text, at + 1, end);
                if (!gone.isEmpty()) query.without.add(gone);
                at = end[0];
                continue;
            }
            query.words.add(token(text, at, end));
            at = end[0];
        }
        if (regex) query.compile(rest.toString().trim());
        else if (query.words.isEmpty() && query.phrases.isEmpty() && !query.narrows()) {
            // "-5" on its own is a search for what it says.
            for (String gone : query.without) query.words.add("-" + gone);
            query.without.clear();
        }
        return query;
    }

    /** Copies one token of a pattern as it is, and answers where it ends. */
    private static int copyToken(String text, int at, StringBuilder into) {
        while (at < text.length() && !Character.isWhitespace(text.charAt(at))) into.append(text.charAt(at++));
        return at;
    }

    private static String token(String text, int at, int[] end) {
        int start = at;
        while (at < text.length() && !Character.isWhitespace(text.charAt(at))) at++;
        end[0] = at;
        return text.substring(start, at);
    }

    /** A straight quote, or the curly pair a phone's keyboard may put in. */
    private static boolean quote(char c) {
        return c == '"' || c == 0x201c || c == 0x201d || c == 0x201e;
    }

    /** The text between the quote at [at] and the next one, or the rest while it's still being typed. */
    private static String quoted(String text, int at, int[] end) {
        int stop = at + 1;
        while (stop < text.length() && !quote(text.charAt(stop))) stop++;
        end[0] = Math.min(text.length(), stop + 1);
        return text.substring(at + 1, stop).trim();
    }

    /** Takes the operator at [at], if there's one with a value it knows. */
    private boolean operator(String text, int at, int[] end, TimeZone zone) {
        int colon = at;
        while (colon < text.length() && Character.isLetter(text.charAt(colon))) colon++;
        if (colon == at || colon + 1 >= text.length() || text.charAt(colon) != ':') return false;
        String key = text.substring(at, colon).toLowerCase(Locale.ROOT);
        String value = quote(text.charAt(colon + 1)) ? quoted(text, colon + 1, end) : token(text, colon + 1, end);
        if (value.isEmpty()) return false;
        switch (key) {
            case "from":
                boolean named = value.charAt(0) == '@';
                String who = named ? value.substring(1) : value;
                if (who.isEmpty()) return false;
                from = who;
                username = named;
                return true;
            case "type":
                Kind kind = KINDS.get(value.toLowerCase(Locale.ROOT));
                if (kind == null) return false;
                kinds.add(kind);
                return true;
            case "ext":
                String suffix = value.charAt(0) == '.' ? value.substring(1) : value;
                if (suffix.isEmpty()) return false;
                ext = suffix.toLowerCase(Locale.ROOT);
                return true;
            case "after":
                int from = day(value, zone);
                if (from == 0) return false;
                after = Math.max(after, from);
                return true;
            case "before":
                int until = day(value, zone);
                if (until == 0) return false;
                before = before == 0 ? until : Math.min(before, until);
                return true;
            default:
                return false;
        }
    }

    /** The second a day written YYYY-MM-DD begins on this phone's clock, or 0. */
    static int day(String value, TimeZone zone) {
        String[] parts = value.split("-", -1);
        if (parts.length != 3 || parts[0].length() != 4) return 0;
        try {
            for (String part : parts) if (part.isEmpty() || part.length() > 4 || !digits(part)) return 0;
            Calendar day = Calendar.getInstance(zone, Locale.ROOT);
            day.setLenient(false);
            day.clear();
            day.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            long second = day.getTimeInMillis() / 1000;
            return second > 0 && second < Integer.MAX_VALUE ? (int) second : 0;
        } catch (IllegalArgumentException notADay) {
            return 0;
        }
    }

    private static boolean digits(String text) {
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return true;
    }

    private void compile(String text) {
        if (text.isEmpty()) return;
        if (text.length() > LONGEST_PATTERN) {
            fault = Fault.SLOW;
            return;
        }
        try {
            Pattern read = Pattern.compile(text, cased ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            // The phone's regex engine has no time limit, so a pattern that could run on has to be
            // turned away before it's used once.
            if (PatternGuard.couldStall(text)) {
                fault = Fault.SLOW;
                return;
            }
            pattern = read;
            literal = literal(text);
        } catch (PatternSyntaxException unreadable) {
            fault = Fault.UNREADABLE;
        }
    }

    /**
     * The longest run of plain text every match of [pattern] holds, or an empty text. Telegram's
     * server knows nothing of patterns, so this is what it's asked for.
     */
    static String literal(String pattern) {
        String best = "";
        StringBuilder run = new StringBuilder();
        int depth = 0;
        for (int i = 0; i <= pattern.length(); i++) {
            char c = i < pattern.length() ? pattern.charAt(i) : 0;
            if (c == '|' && depth == 0) return "";
            if (depth == 0 && i < pattern.length() && (Character.isLetterOrDigit(c) || c == ' ')) {
                run.append(c);
                continue;
            }
            // A repeat that may be none takes the character before it out of what's certain.
            if (depth == 0 && (c == '*' || c == '?' || c == '{') && run.length() > 0) run.setLength(run.length() - 1);
            String found = run.toString().trim();
            if (found.length() > best.length()) best = found;
            run.setLength(0);
            if (c == '\\') {
                i++;
            } else if (c == '[') {
                i = pastClass(pattern, i);
            } else if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
            } else if (c == '{') {
                while (i < pattern.length() && pattern.charAt(i) != '}') i++;
            }
        }
        return best.length() < LITERAL ? "" : best;
    }

    /** The place of the bracket that ends the class starting at [at]. */
    private static int pastClass(String pattern, int at) {
        int i = at + 1;
        if (i < pattern.length() && pattern.charAt(i) == '^') i++;
        if (i < pattern.length() && pattern.charAt(i) == ']') i++;
        int open = 1;
        while (i < pattern.length()) {
            char c = pattern.charAt(i);
            if (c == '\\') i++;
            else if (c == '[') open++;
            else if (c == ']' && --open == 0) return i;
            i++;
        }
        return i;
    }

    /** Whether something besides the text narrows this search. */
    private boolean narrows() {
        return from != null || !kinds.isEmpty() || ext != null || after != 0 || before != 0;
    }

    /** Whether this is more than Telegram's own search for the same text. */
    boolean active() {
        return regex && (pattern != null || fault != Fault.NONE) || cased && !words.isEmpty()
                || narrows() || !phrases.isEmpty() || !without.isEmpty();
    }

    /** The text the server is asked for. */
    String serverText() {
        if (regex) return literal;
        StringBuilder text = new StringBuilder();
        for (String word : words) text.append(text.length() == 0 ? "" : " ").append(word);
        for (String phrase : phrases) text.append(text.length() == 0 ? "" : " ").append(phrase);
        return text.toString();
    }

    /** The server's filter for the kinds asked for, by its class name, or null when it has none that fits. */
    @Nullable
    String serverFilter() {
        if (kinds.isEmpty()) return ext == null ? null : filterOf(ext);
        if (kinds.size() == 1) {
            switch (kinds.iterator().next()) {
                case PHOTO: return "TL_inputMessagesFilterPhotos";
                case VIDEO: return "TL_inputMessagesFilterVideo";
                case ROUND: return "TL_inputMessagesFilterRoundVideo";
                case VOICE: return "TL_inputMessagesFilterVoice";
                case MUSIC: return "TL_inputMessagesFilterMusic";
                case GIF: return "TL_inputMessagesFilterGif";
                case FILE: return "TL_inputMessagesFilterDocument";
                case LINK: return "TL_inputMessagesFilterUrl";
                default: return null;
            }
        }
        if (kinds.equals(EnumSet.of(Kind.PHOTO, Kind.VIDEO))) return "TL_inputMessagesFilterPhotoVideo";
        if (kinds.equals(EnumSet.of(Kind.ROUND, Kind.VOICE))) return "TL_inputMessagesFilterRoundVoice";
        return null;
    }

    /** Where the server keeps files of this ending: with its music, its videos or its documents. */
    private static String filterOf(String ext) {
        switch (ext) {
            case "mp3": case "m4a": case "flac": case "ogg": case "wav": case "aac":
                return "TL_inputMessagesFilterMusic";
            case "mp4": case "mov": case "m4v":
                return "TL_inputMessagesFilterVideo";
            default:
                return "TL_inputMessagesFilterDocument";
        }
    }

    /**
     * Whether the request alone answers this search, so Telegram's own paging can run it as it is:
     * nothing here needs a second look on the phone.
     *
     * @param sender the request names the sender, or no sender was asked for
     */
    boolean onServer(boolean sender) {
        return !regex && !cased && phrases.isEmpty() && without.isEmpty() && ext == null && sender
                && (kinds.isEmpty() || serverFilter() != null);
    }

    /**
     * Whether a message is one this search asked for.
     *
     * @param asked  the server was given {@link #serverText()}, so its answer already holds the
     *               words. It also finds a word's other forms, which this wouldn't.
     * @param sender whether the message's sender is the one asked for
     */
    boolean matches(Facts message, boolean asked, boolean sender) {
        if (fault != Fault.NONE) return false;
        if (from != null && !sender) return false;
        if (after != 0 && message.date < after) return false;
        if (before != 0 && message.date >= before) return false;
        if (!kinds.isEmpty() && Collections.disjoint(kinds, message.kinds)) return false;
        if (ext != null && !message.file.toLowerCase(Locale.ROOT).endsWith("." + ext)) return false;
        if (regex) return pattern == null || found(message);
        String text = message.all();
        String low = cased ? text : text.toLowerCase(Locale.ROOT);
        if (cased || !asked) {
            for (String word : words) if (!low.contains(cased ? word : word.toLowerCase(Locale.ROOT))) return false;
        }
        if (!phrases.isEmpty()) {
            String flat = flat(low);
            for (String phrase : phrases) if (!flat.contains(flat(cased ? phrase : phrase.toLowerCase(Locale.ROOT)))) return false;
        }
        for (String gone : without) if (low.contains(cased ? gone : gone.toLowerCase(Locale.ROOT))) return false;
        return true;
    }

    /** The pattern against the message's text, its file's name and each of its links, each on its own. */
    private boolean found(Facts message) {
        if (found(message.text) || found(message.file)) return true;
        for (String link : message.links) if (found(link)) return true;
        return false;
    }

    private boolean found(String text) {
        if (pattern == null || text.isEmpty()) return false;
        for (int at = 0; ; at += WINDOW - OVERLAP) {
            int end = Math.min(text.length(), at + WINDOW);
            if (pattern.matcher(text.substring(at, end)).find()) return true;
            if (end == text.length()) return false;
        }
    }

    /** One space for every run of spaces and line breaks. */
    private static String flat(String text) {
        StringBuilder flat = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                space = true;
                continue;
            }
            if (space && flat.length() > 0) flat.append(' ');
            space = false;
            flat.append(c);
        }
        return flat.toString();
    }

    /** What a search needs to know about one message. */
    static final class Facts {
        int date;
        String text = "";
        /** The attached file's name, or an empty text. */
        String file = "";
        /** Every address in the message, those behind other text included. */
        final List<String> links = new ArrayList<>();
        final Set<Kind> kinds = EnumSet.noneOf(Kind.class);

        String all() {
            if (file.isEmpty() && links.isEmpty()) return text;
            StringBuilder all = new StringBuilder(text);
            if (!file.isEmpty()) all.append('\n').append(file);
            for (String link : links) all.append('\n').append(link);
            return all.toString();
        }
    }
}
