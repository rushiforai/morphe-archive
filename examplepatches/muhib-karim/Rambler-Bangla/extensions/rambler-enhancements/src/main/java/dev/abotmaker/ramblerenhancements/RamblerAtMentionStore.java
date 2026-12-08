/*
 * Rambler Bangla - SwiftKey-style @mention, #hashtag, /command, /snippet & email suggestion store.
 *
 * Automatically learns typed @handles (e.g. @username, @team), #hashtags (ASCII & Bengali),
 * /commands, and email domains (e.g. @gmail.com) on-device, ranks pinned + frequent + recent
 * entries cleanly, and never records anything from password, incognito, or Direct-Boot-locked
 * sessions.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pure-Java + SharedPreferences MRU/frequency store for personalized Strip 2.0 suggestions
 * ({@code @mentions}, {@code #hashtags}, {@code /commands}, {@code /snippets}, email domains,
 * full emails, and manual phone/ID entries) on Gboard's native suggestion strip.
 */
public final class RamblerAtMentionStore {
    public static final String PREF_KEY_ENABLED = "pref_rambler_at_mentions_enabled";
    public static final String PREF_KEY_HASHTAGS_ENABLED = "pref_rambler_hashtags_enabled";
    public static final String PREF_KEY_MACROS_ENABLED = "pref_rambler_strip_macros_enabled";
    public static final String PREF_KEY_ENTRIES_JSON = "pref_rambler_at_mentions_v1";
    public static final boolean DEFAULT_ENABLED = true;
    public static final boolean DEFAULT_HASHTAGS_ENABLED = true;
    public static final boolean DEFAULT_MACROS_ENABLED = true;
    public static final int MAX_ENTRIES = 250;
    public static final int MAX_PINNED = 50;
    public static final int MAX_TOKEN_LENGTH = 64;
    public static final int MAX_EXPANSION_LENGTH = 512;

    static final List<String> DEFAULT_EMAIL_DOMAINS = Collections.unmodifiableList(Arrays.asList(
            "@gmail.com",
            "@outlook.com",
            "@yahoo.com",
            "@icloud.com",
            "@proton.me",
            "@hotmail.com"));

    private static final Set<String> KNOWN_EMAIL_TLDS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(
                    // Generic & standard email TLDs
                    "com", "org", "net", "edu", "gov", "mil", "int", "info", "biz", "name",
                    "pro", "mobi", "jobs", "coop", "aero", "asia", "tel", "travel",
                    // Popular modern & tech email TLDs
                    "io", "co", "me", "ai", "app", "dev", "cloud", "tech", "xyz", "site",
                    "online", "store", "shop", "blog", "email", "mail", "page", "link",
                    "live", "life", "world", "today", "digital", "studio", "design", "agency",
                    "media", "news", "club", "space", "run", "sh", "gg", "tv", "fm", "cc",
                    "to", "ly", "vc", "ac", "pm", "eu",
                    // Country-code TLDs (South Asia, APAC, Europe, Americas, MENA, Africa)
                    "bd", "in", "pk", "lk", "np", "bt", "mv", "my", "sg", "id", "ph", "th",
                    "vn", "jp", "kr", "cn", "hk", "tw", "au", "nz", "us", "ca", "mx", "br",
                    "ar", "cl", "pe", "uk", "de", "fr", "es", "it", "nl", "be", "ch", "at",
                    "se", "no", "dk", "fi", "pl", "cz", "sk", "hu", "ro", "bg", "gr", "pt",
                    "ie", "is", "ru", "ua", "tr", "il", "ae", "sa", "qa", "kw", "bh", "om",
                    "eg", "za", "ng", "ke", "ma")));

    public enum PrefixKind {
        AT_MENTION,
        EMAIL_DOMAIN,
        DIGIT_PREFIX,
        EMAIL_LOCAL_PREFIX,
        SLASH_COMMAND,
        HASHTAG
    }

    public enum EntryKind {
        AUTO,
        AT_MENTION,
        EMAIL_DOMAIN,
        FULL_EMAIL,
        SLASH_COMMAND,
        HASHTAG,
        NUMERIC_OR_ID
    }

    public static final class Entry {
        public final String token;
        public final int count;
        public final long lastUsedMs;
        public final boolean pinned;
        public final String expansion;
        public final EntryKind kind;

        public Entry(String token, int count, long lastUsedMs) {
            this(token, count, lastUsedMs, false, null, inferKind(token));
        }

        public Entry(
                String token,
                int count,
                long lastUsedMs,
                boolean pinned,
                String expansion) {
            this(token, count, lastUsedMs, pinned, expansion, inferKind(token));
        }

        public Entry(
                String token,
                int count,
                long lastUsedMs,
                boolean pinned,
                String expansion,
                EntryKind kind) {
            this.token = token;
            this.count = Math.max(1, count);
            this.lastUsedMs = Math.max(0L, lastUsedMs);
            this.pinned = pinned;
            this.expansion = (expansion == null || expansion.isEmpty()) ? null : expansion;
            this.kind = kind != null ? kind : inferKind(token);
        }

        public boolean isAtToken() {
            return token != null && token.startsWith("@");
        }

        public boolean isSlashCommand() {
            return token != null && token.startsWith("/");
        }

        public boolean isHashtag() {
            return token != null && token.startsWith("#");
        }

        public boolean isSlashSnippet() {
            return isSlashCommand() && expansion != null && !expansion.isEmpty();
        }

        public boolean isEmailDomain() {
            if (!isAtToken() || !isValidAtToken(token, true)) {
                return false;
            }
            if (kind == EntryKind.EMAIL_DOMAIN) {
                return true;
            }
            if (kind == EntryKind.AT_MENTION) {
                return false;
            }
            return hasKnownEmailTld(token);
        }

        public boolean isFullEmail() {
            return isValidFullEmail(token);
        }

        public boolean startsWithDigit() {
            if (token == null || token.isEmpty()) {
                return false;
            }
            char first = token.charAt(0);
            return isDigit(first)
                    || (first == '+' && token.length() >= 2 && isDigit(token.charAt(1)));
        }
    }

    public static final class ActivePrefix {
        public final String prefix;
        public final int deleteCount;
        public final boolean emailDomainContext;
        public final PrefixKind kind;
        public final String emailLocalPart;

        public ActivePrefix(String prefix, int deleteCount, boolean emailDomainContext) {
            this(prefix, deleteCount, emailDomainContext,
                    emailDomainContext ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION, null);
        }

        public ActivePrefix(
                String prefix, int deleteCount, boolean emailDomainContext, PrefixKind kind) {
            this(prefix, deleteCount, emailDomainContext, kind, null);
        }

        public ActivePrefix(
                String prefix,
                int deleteCount,
                boolean emailDomainContext,
                PrefixKind kind,
                String emailLocalPart) {
            this.prefix = prefix;
            this.deleteCount = deleteCount;
            this.emailDomainContext = emailDomainContext;
            this.kind = kind;
            this.emailLocalPart = emailLocalPart;
        }
    }

    private static final Comparator<Entry> READ_ENTRIES_ORDER = new Comparator<Entry>() {
        @Override
        public int compare(Entry a, Entry b) {
            if (a.pinned != b.pinned) {
                return a.pinned ? -1 : 1;
            }
            int recencyCmp = Long.compare(b.lastUsedMs, a.lastUsedMs);
            if (recencyCmp != 0) {
                return recencyCmp;
            }
            int countCmp = Integer.compare(b.count, a.count);
            if (countCmp != 0) {
                return countCmp;
            }
            return a.token.compareToIgnoreCase(b.token);
        }
    };

    private static final Comparator<Entry> EMAIL_MATCH_ORDER = new Comparator<Entry>() {
        @Override
        public int compare(Entry a, Entry b) {
            if (a.pinned != b.pinned) {
                return a.pinned ? -1 : 1;
            }
            int countCmp = Integer.compare(b.count, a.count);
            if (countCmp != 0) {
                return countCmp;
            }
            int recencyCmp = Long.compare(b.lastUsedMs, a.lastUsedMs);
            if (recencyCmp != 0) {
                return recencyCmp;
            }
            return a.token.compareToIgnoreCase(b.token);
        }
    };

    private static final Object LOCK = new Object();
    private static Map<String, Entry> cachedEntries;
    private static volatile List<Entry> cachedSortedSnapshot;
    private static boolean cacheLoaded;
    private static SharedPreferences cachedPrefs;
    private static boolean cacheLoadedFromFallbackDe;

    private RamblerAtMentionStore() {
    }

    public static boolean isEnabled(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_ENABLED;
        }
        try {
            return prefs.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (Throwable ignored) {
            return DEFAULT_ENABLED;
        }
    }

    public static boolean setEnabled(Context context, boolean enabled) {
        if (context != null && !isCredentialStorageAvailable(context)) {
            return false;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isHashtagsEnabled(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_HASHTAGS_ENABLED;
        }
        try {
            return prefs.getBoolean(PREF_KEY_HASHTAGS_ENABLED, DEFAULT_HASHTAGS_ENABLED);
        } catch (Throwable ignored) {
            return DEFAULT_HASHTAGS_ENABLED;
        }
    }

    public static boolean setHashtagsEnabled(Context context, boolean enabled) {
        if (context != null && !isCredentialStorageAvailable(context)) {
            return false;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.edit().putBoolean(PREF_KEY_HASHTAGS_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isMacrosEnabled(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_MACROS_ENABLED;
        }
        try {
            return prefs.getBoolean(PREF_KEY_MACROS_ENABLED, DEFAULT_MACROS_ENABLED);
        } catch (Throwable ignored) {
            return DEFAULT_MACROS_ENABLED;
        }
    }

    public static boolean setMacrosEnabled(Context context, boolean enabled) {
        if (context != null && !isCredentialStorageAvailable(context)) {
            return false;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.edit().putBoolean(PREF_KEY_MACROS_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Extracts the active personalized prefix immediately preceding the cursor:
     * <ul>
     *   <li>{@code @...} standalone mention ({@code "ask @gr"} &rarr; {@code AT_MENTION})</li>
     *   <li>{@code user@...} email domain ({@code "user@g"} &rarr; {@code EMAIL_DOMAIN})</li>
     *   <li>{@code /...} standalone slash command/snippet/macro ({@code "run /sw"} &rarr;
     *       {@code SLASH_COMMAND})</li>
     *   <li>{@code #...} standalone hashtag ({@code "love #বাং"} &rarr; {@code HASHTAG})</li>
     *   <li>Digit-starting prefix from the very 1st digit ({@code "4"}, {@code "42"},
     *       {@code "42a"}, {@code "+88"} &rarr; {@code DIGIT_PREFIX})</li>
     *   <li>Letter-starting email-local prefix containing {@code .}/{@code _}/{@code +}/digit
     *       ({@code "user.n"} &rarr; {@code EMAIL_LOCAL_PREFIX}) without interfering with
     *       normal prose word suggestions</li>
     * </ul>
     */
    public static ActivePrefix extractActivePrefix(CharSequence textBeforeCursor) {
        return extractActivePrefix(textBeforeCursor, false);
    }

    public static ActivePrefix extractActivePrefix(
            CharSequence textBeforeCursor, boolean emailInputField) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            return null;
        }
        int end = textBeforeCursor.length();
        int minStart = Math.max(0, end - MAX_TOKEN_LENGTH);

        // 1. Check @mention or email-domain context first (highest specificity).
        int atIndex = -1;
        boolean allBodyAfterAt = true;
        for (int i = end - 1; i >= minStart; i--) {
            char ch = textBeforeCursor.charAt(i);
            if (ch == '@') {
                atIndex = i;
                break;
            }
            if (!isTokenBodyChar(ch)) {
                allBodyAfterAt = false;
                break;
            }
        }
        if (atIndex >= 0 && allBodyAfterAt) {
            if (atIndex + 1 < end && textBeforeCursor.charAt(atIndex + 1) == '.') {
                return null;
            }
            boolean emailDomainContext = false;
            boolean validAtBoundary = true;
            String emailLocalPart = null;
            if (atIndex > 0) {
                char beforeAt = textBeforeCursor.charAt(atIndex - 1);
                if (isEmailLocalChar(beforeAt)) {
                    emailDomainContext = true;
                    int localStart = atIndex;
                    while (localStart > minStart
                            && isEmailLocalChar(textBeforeCursor.charAt(localStart - 1))) {
                        localStart--;
                    }
                    if (isInsideUrlOrBasicAuth(textBeforeCursor, localStart)) {
                        return null;
                    }
                    if (localStart > 0
                            && !isTokenBoundaryChar(textBeforeCursor.charAt(localStart - 1))) {
                        validAtBoundary = false;
                    } else if (localStart < atIndex) {
                        emailLocalPart = textBeforeCursor
                                .subSequence(localStart, atIndex).toString();
                    }
                } else {
                    if (isInsideUrlOrBasicAuth(textBeforeCursor, atIndex)) {
                        return null;
                    }
                    if (!isTokenBoundaryChar(beforeAt)) {
                        validAtBoundary = false;
                    }
                }
            }
            if (validAtBoundary) {
                String prefix = textBeforeCursor.subSequence(atIndex, end).toString();
                return new ActivePrefix(
                        prefix,
                        prefix.length(),
                        emailDomainContext,
                        emailDomainContext ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION,
                        emailLocalPart);
            }
            return null;
        }

        // 1b. Check standalone /command context (start-of-text or preceded by whitespace).
        //     Never triggers inside URLs (https://...), mid-word paths (foo/bar, /home/u), or dates (2026/12/05).
        int slashIndex = -1;
        boolean allBodyAfterSlash = true;
        for (int i = end - 1; i >= minStart; i--) {
            char ch = textBeforeCursor.charAt(i);
            if (ch == '/') {
                slashIndex = i;
                break;
            }
            if (!isTokenBodyChar(ch)) {
                allBodyAfterSlash = false;
                break;
            }
        }
        if (slashIndex >= 0 && allBodyAfterSlash) {
            boolean validSlashBoundary = slashIndex == 0
                    || Character.isWhitespace(textBeforeCursor.charAt(slashIndex - 1));
            boolean validSlashStart = slashIndex + 1 == end
                    || isAlphaNum(textBeforeCursor.charAt(slashIndex + 1));
            if (validSlashBoundary && validSlashStart) {
                String prefix = textBeforeCursor.subSequence(slashIndex, end).toString();
                return new ActivePrefix(prefix, prefix.length(), false, PrefixKind.SLASH_COMMAND);
            }
            // Non-standalone slash (URL, date, or path segment): never fall through to digit/email prefix.
            return null;
        }

        // 1c. Check standalone #hashtag context (ASCII + Bengali letters/marks + digits/_).
        //     Rejects mid-word C#, Markdown ##heading, and URL anchors (...#anchor).
        int hashIndex = -1;
        boolean allBodyAfterHash = true;
        for (int i = end - 1; i >= minStart; i--) {
            char ch = textBeforeCursor.charAt(i);
            if (ch == '#') {
                hashIndex = i;
                break;
            }
            if (!isHashtagBodyChar(ch)) {
                allBodyAfterHash = false;
                break;
            }
        }
        if (hashIndex >= 0 && allBodyAfterHash) {
            boolean validHashBoundary = (hashIndex == 0
                    || isTokenBoundaryChar(textBeforeCursor.charAt(hashIndex - 1)))
                    && !isInsideUrlOrBasicAuth(textBeforeCursor, hashIndex);
            boolean validHashStart = hashIndex + 1 == end
                    || isHashtagStartChar(textBeforeCursor.charAt(hashIndex + 1));
            if (validHashBoundary && validHashStart) {
                String prefix = textBeforeCursor.subSequence(hashIndex, end).toString();
                return new ActivePrefix(prefix, prefix.length(), false, PrefixKind.HASHTAG);
            }
            // Non-standalone hash (C#, URL #anchor, ##): never fall through to digit/email prefix.
            return null;
        }

        // 2. Check active non-boundary token for digit-prefix ("1", "11", "11m", "+88") or
        //    email-local prefix ("user.n", "alex42", or any 2+ letter prefix in an email field).
        int start = end;
        while (start > minStart && isEmailLocalChar(textBeforeCursor.charAt(start - 1))) {
            start--;
        }
        if (start >= end) {
            return null;
        }
        if (isInsideUrlOrBasicAuth(textBeforeCursor, start)) {
            return null;
        }
        if (start > 0 && !isTokenBoundaryChar(textBeforeCursor.charAt(start - 1))) {
            return null;
        }
        String token = textBeforeCursor.subSequence(start, end).toString();
        char first = token.charAt(0);
        if (isDigit(first)
                || (first == '+' && token.length() >= 2 && isDigit(token.charAt(1)))) {
            return new ActivePrefix(token, token.length(), false, PrefixKind.DIGIT_PREFIX);
        }
        if (isAsciiLetter(first)) {
            if (emailInputField && token.length() >= 2) {
                return new ActivePrefix(token, token.length(), false, PrefixKind.EMAIL_LOCAL_PREFIX);
            }
            if (token.length() >= 3
                    && (token.indexOf('.') > 0
                            || token.indexOf('_') > 0
                            || token.indexOf('+') > 0
                            || containsDigit(token))) {
                return new ActivePrefix(token, token.length(), false, PrefixKind.EMAIL_LOCAL_PREFIX);
            }
        }
        return null;
    }

    /**
     * Extracts completed {@code @handle}, {@code @domain.tld}, {@code #hashtag}, {@code /command},
     * full email addresses (e.g. {@code 42alex@example.com}), and safe digit-starting usernames
     * (e.g. {@code 24x7support}) followed by whitespace or terminating punctuation.
     * URLs ({@code ://}, paths with {@code /}), basic-auth credentials ({@code user:pass@host.com}),
     * bare numbers, OTPs, hex/2FA codes, hex colors, and number+unit pairs are strictly ignored.
     */
    public static List<String> extractCompletedTokens(CharSequence text) {
        if (text == null || text.length() < 3) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<String>();
        int len = text.length();
        int i = 0;
        while (i < len) {
            char ch = text.charAt(i);
            boolean atBoundary = i == 0 || isTokenBoundaryChar(text.charAt(i - 1));
            if (ch == '@' && (atBoundary || isEmailLocalChar(text.charAt(i - 1)))) {
                boolean emailDomain = i > 0 && isEmailLocalChar(text.charAt(i - 1));
                int start = i;
                int j = i + 1;
                while (j < len && isTokenBodyChar(text.charAt(j)) && (j - start) < MAX_TOKEN_LENGTH) {
                    j++;
                }
                if (j < len && text.charAt(j) == '/') {
                    i = skipUrlRun(text, j);
                    continue;
                }
                if (j < len && !isInsideUrlOrBasicAuth(text, start)) {
                    int tokenEnd = trimTrailingStrip(text, start + 1, j);
                    String candidate = text.subSequence(start, tokenEnd).toString();
                    if (isValidAtToken(candidate, emailDomain)) {
                        out.add(candidate);
                    }
                }
                i = Math.max(j, i + 1);
                continue;
            }
            if (ch == '/' && (i == 0 || Character.isWhitespace(text.charAt(i - 1)))) {
                int start = i;
                int j = i + 1;
                while (j < len && isTokenBodyChar(text.charAt(j)) && (j - start) < MAX_TOKEN_LENGTH) {
                    j++;
                }
                if (j > start + 1 && j < len && isSlashTerminatorChar(text.charAt(j))) {
                    int tokenEnd = trimTrailingStrip(text, start + 1, j);
                    String candidate = text.subSequence(start, tokenEnd).toString();
                    if (isValidSlashCommand(candidate)
                            && !RamblerStripMacroResolver.isBuiltInMacro(candidate)) {
                        out.add(candidate);
                    }
                }
                if (j < len && text.charAt(j) == '/') {
                    // Multi-segment filesystem/URL path (e.g. /home/ubuntu): skip the whole run.
                    i = skipUrlRun(text, j);
                    continue;
                }
                i = Math.max(j, i + 1);
                continue;
            }
            if (ch == '#' && atBoundary) {
                int start = i;
                int j = i + 1;
                while (j < len && isHashtagBodyChar(text.charAt(j)) && (j - start) < MAX_TOKEN_LENGTH) {
                    j++;
                }
                if (j < len && text.charAt(j) == '/') {
                    i = skipUrlRun(text, j);
                    continue;
                }
                if (j > start + 1 && j < len
                        && isHashtagTerminatorChar(text.charAt(j))
                        && !isInsideUrlOrBasicAuth(text, start)) {
                    int tokenEnd = trimTrailingStrip(text, start + 1, j);
                    String candidate = text.subSequence(start, tokenEnd).toString();
                    if (isValidHashtag(candidate)) {
                        out.add(candidate);
                    }
                }
                i = Math.max(j, i + 1);
                continue;
            }
            if (atBoundary && isAlphaNum(ch)) {
                int start = i;
                if (isInsideUrlOrBasicAuth(text, start)) {
                    i = skipUrlRun(text, start);
                    continue;
                }
                int j = i;
                int atPos = -1;
                while (j < len && (j - start) < MAX_TOKEN_LENGTH) {
                    char c = text.charAt(j);
                    if (c == '@' && atPos < 0 && j > start) {
                        atPos = j;
                        j++;
                    } else if (atPos >= 0 ? isTokenBodyChar(c) : isEmailLocalChar(c)) {
                        j++;
                    } else {
                        break;
                    }
                }
                if (j < len) {
                    char stopChar = text.charAt(j);
                    // URL scheme (https://...) or path segment (example.com/path, foo/bar): skip whole run.
                    if ((stopChar == ':' && j + 2 < len
                            && text.charAt(j + 1) == '/' && text.charAt(j + 2) == '/')
                            || stopChar == '/') {
                        i = skipUrlRun(text, j);
                        continue;
                    }
                    int tokenEnd = trimTrailingStrip(text, start + 1, j);
                    String candidate = text.subSequence(start, tokenEnd).toString();
                    if (atPos > start && atPos < tokenEnd - 2) {
                        if (isValidFullEmail(candidate)) {
                            out.add(candidate);
                        }
                        String domainPart = text.subSequence(atPos, tokenEnd).toString();
                        if (isValidAtToken(domainPart, true)) {
                            out.add(domainPart);
                        }
                    } else if (isDigit(ch) && isValidAutoLearnedDigitId(candidate)) {
                        out.add(candidate);
                    }
                }
                i = Math.max(j, i + 1);
                continue;
            }
            i++;
        }
        return out;
    }

    /**
     * Extracts all valid {@code @handle}, {@code @domain.tld}, {@code #hashtag}, {@code /command},
     * full email addresses, normalized phone numbers ({@code +880 1712-345678} &rarr;
     * {@code +8801712345678}), and explicit digit IDs from finished text or manual Settings input.
     */
    public static List<String> extractAllTokens(CharSequence text) {
        if (text == null || text.length() < 2) {
            return Collections.emptyList();
        }
        String raw = text.toString();
        List<String> out = new ArrayList<String>(extractCompletedTokens(raw + " "));
        // Split comma/semicolon/newline segments first so spaced international phones
        // like "+880 1712-345678" normalize intact before whitespace-splitting.
        String[] segments = raw.trim().split("[,;\\r\\n]+");
        for (String segment : segments) {
            String trimmedSeg = segment == null ? "" : segment.trim();
            if (trimmedSeg.isEmpty()) {
                continue;
            }
            String wholePhone = normalizeManualNumericToken(trimmedSeg);
            if (wholePhone != null) {
                addIfAbsent(out, wholePhone);
                continue;
            }
            String[] words = trimmedSeg.split("\\s+");
            for (int w = 0; w < words.length; w++) {
                String part = words[w];
                if (part == null || part.isEmpty()) {
                    continue;
                }
                // Join spaced international phone prefix like "+880" + "1712-345678".
                if (part.charAt(0) == '+' && part.length() >= 2 && part.length() <= 5
                        && isAllDigits(part, 1) && w + 1 < words.length) {
                    StringBuilder joined = new StringBuilder(part);
                    int next = w + 1;
                    while (next < words.length && looksLikePhoneContinuation(words[next])) {
                        String trial = joined.toString() + " " + words[next];
                        if (countDigits(trial) > 15) {
                            break;
                        }
                        joined.append(' ').append(words[next]);
                        next++;
                    }
                    String normalizedJoined = normalizeManualNumericToken(joined.toString());
                    if (normalizedJoined != null) {
                        addIfAbsent(out, normalizedJoined);
                        w = next - 1;
                        continue;
                    }
                }
                String normalizedPhone = normalizeManualNumericToken(part);
                if (normalizedPhone != null) {
                    addIfAbsent(out, normalizedPhone);
                    continue;
                }
                String cleaned = part.length() > 1
                        ? part.substring(0, trimTrailingStrip(part, 1, part.length()))
                        : part;
                if (isValidSlashCommand(cleaned)
                        || isValidHashtag(cleaned)
                        || isValidManualDigitId(cleaned)) {
                    addIfAbsent(out, cleaned);
                }
            }
        }
        return out;
    }

    /**
     * Extracts auto-learnable handles, hashtags, slash commands, domains, emails, and safe
     * alphanumeric IDs from committed text. Bare phone/account numbers and hex/2FA codes are
     * never auto-learned passively; those require manual addition.
     */
    public static List<String> extractAutoLearnableTokens(CharSequence text) {
        if (text == null || text.length() < 2) {
            return Collections.emptyList();
        }
        return extractCompletedTokens(text.toString() + " ");
    }

    /**
     * Records every auto-learnable entry found in {@code text} (excluding bare phone numbers
     * and hex/2FA codes), preserving {@link EntryKind} so dotted {@code @mentions} never pollute
     * {@link PrefixKind#EMAIL_DOMAIN}.
     */
    public static int recordTokensFromText(Context context, CharSequence text) {
        List<String> tokens = extractAutoLearnableTokens(text);
        boolean hashtagsEnabled = isHashtagsEnabled(context);
        int recorded = 0;
        String prevToken = null;
        for (String token : tokens) {
            if (token.startsWith("#") && !hashtagsEnabled) {
                prevToken = token;
                continue;
            }
            if (RamblerStripMacroResolver.isBuiltInMacro(token)) {
                prevToken = token;
                continue;
            }
            if (token.startsWith("@")) {
                boolean fromEmail = prevToken != null
                        && isValidFullEmail(prevToken)
                        && prevToken.toLowerCase(Locale.US).endsWith(token.toLowerCase(Locale.US));
                recordToken(
                        context,
                        token,
                        fromEmail ? EntryKind.EMAIL_DOMAIN : EntryKind.AT_MENTION);
            } else {
                recordToken(context, token);
            }
            prevToken = token;
            recorded++;
        }
        return recorded;
    }

    /**
     * Records all valid entries from manual Settings input, including explicit numeric IDs,
     * normalized phone numbers, and manually entered digit-leading codes.
     */
    public static int recordManualTokensFromText(Context context, CharSequence text) {
        List<String> tokens = extractAllTokens(text);
        int recorded = 0;
        for (String token : tokens) {
            if (recordTokenInternal(context, token, System.currentTimeMillis(), null, true)) {
                recorded++;
            }
        }
        return recorded;
    }

    /**
     * Extracts a complete, learnable unterminated token touching the end of {@code textBeforeCursor}
     * (full email {@code alice@example.com}, {@code @handle}, {@code #hashtag}, {@code /command},
     * or safe digit ID {@code 42alex}) with trailing punctuation stripped, so flushing on
     * submit/hide/switch learns the whole token.
     */
    public static String extractPendingToken(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            return null;
        }
        int end = textBeforeCursor.length();
        int minStart = Math.max(0, end - MAX_TOKEN_LENGTH);

        // 0. Check trailing standalone #hashtag (supports Bengali & ASCII).
        int cleanEnd = trimTrailingStrip(textBeforeCursor, 0, end);
        if (cleanEnd > 1) {
            int hashBodyStart = cleanEnd;
            int hashMin = Math.max(0, cleanEnd - MAX_TOKEN_LENGTH);
            while (hashBodyStart > hashMin
                    && isHashtagBodyChar(textBeforeCursor.charAt(hashBodyStart - 1))) {
                hashBodyStart--;
            }
            if (hashBodyStart > 0 && textBeforeCursor.charAt(hashBodyStart - 1) == '#') {
                int hashPos = hashBodyStart - 1;
                if ((hashPos == 0 || isTokenBoundaryChar(textBeforeCursor.charAt(hashPos - 1)))
                        && !isInsideUrlOrBasicAuth(textBeforeCursor, hashPos)
                        && (cleanEnd - hashPos) <= MAX_TOKEN_LENGTH) {
                    String hashCandidate = textBeforeCursor.subSequence(hashPos, cleanEnd).toString();
                    return isValidHashtag(hashCandidate) ? hashCandidate : null;
                }
                return null;
            }
        }

        int start = end;
        int atCount = 0;
        while (start > minStart) {
            char ch = textBeforeCursor.charAt(start - 1);
            if (ch == '@') {
                if (atCount > 0) {
                    break;
                }
                atCount++;
                start--;
            } else if (isEmailLocalChar(ch)) {
                start--;
            } else {
                break;
            }
        }
        if (start >= end) {
            return null;
        }
        if (start > 0 && textBeforeCursor.charAt(start - 1) == '/') {
            int slashPos = start - 1;
            if ((slashPos == 0 || Character.isWhitespace(textBeforeCursor.charAt(slashPos - 1)))
                    && (end - slashPos) <= MAX_TOKEN_LENGTH) {
                String rawSlash = textBeforeCursor.subSequence(slashPos, end).toString();
                int trimmedSlashEnd = trimTrailingStrip(rawSlash, 1, rawSlash.length());
                String slashCandidate = rawSlash.substring(0, trimmedSlashEnd);
                return (isValidSlashCommand(slashCandidate)
                        && !RamblerStripMacroResolver.isBuiltInMacro(slashCandidate))
                        ? slashCandidate
                        : null;
            }
            return null;
        }
        if (isInsideUrlOrBasicAuth(textBeforeCursor, start)) {
            return null;
        }
        if (start > 0 && !isTokenBoundaryChar(textBeforeCursor.charAt(start - 1))) {
            return null;
        }
        String raw = textBeforeCursor.subSequence(start, end).toString();
        int trimmedEnd = trimTrailingStrip(raw, 1, raw.length());
        String candidate = raw.substring(0, trimmedEnd);
        if (candidate.startsWith("@")) {
            return (candidate.length() >= 3 && isValidAtToken(candidate, false)) ? candidate : null;
        }
        if (candidate.indexOf('@') > 0) {
            return isValidFullEmail(candidate) ? candidate : null;
        }
        if (!candidate.isEmpty() && isDigit(candidate.charAt(0))) {
            return isValidAutoLearnedDigitId(candidate) ? candidate : null;
        }
        return null;
    }

    /**
     * Records a pending token (normalizing trailing punctuation). When a full email is learned,
     * its {@code @domain.tld} is also recorded as {@link EntryKind#EMAIL_DOMAIN}.
     */
    public static int recordPendingToken(Context context, String rawPending) {
        if (rawPending == null) {
            return 0;
        }
        String trimmed = rawPending.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        trimmed = trimmed.substring(0, trimTrailingStrip(trimmed, 1, trimmed.length()));
        if (isValidFullEmail(trimmed)) {
            recordToken(context, trimmed, EntryKind.FULL_EMAIL);
            String domain = trimmed.substring(trimmed.indexOf('@'));
            if (isValidAtToken(domain, true)) {
                recordToken(context, domain, EntryKind.EMAIL_DOMAIN);
                return 2;
            }
            return 1;
        }
        if (trimmed.startsWith("@") && trimmed.length() >= 3 && isValidAtToken(trimmed, false)) {
            recordToken(context, trimmed, EntryKind.AT_MENTION);
            return 1;
        }
        if (trimmed.startsWith("/") && isValidSlashCommand(trimmed)) {
            if (RamblerStripMacroResolver.isBuiltInMacro(trimmed)) {
                return 0;
            }
            recordToken(context, trimmed, EntryKind.SLASH_COMMAND);
            return 1;
        }
        if (trimmed.startsWith("#") && isValidHashtag(trimmed)) {
            if (!isHashtagsEnabled(context)) {
                return 0;
            }
            recordToken(context, trimmed, EntryKind.HASHTAG);
            return 1;
        }
        if (isValidAutoLearnedDigitId(trimmed)) {
            recordToken(context, trimmed, EntryKind.NUMERIC_OR_ID);
            return 1;
        }
        return 0;
    }

    /**
     * Returns whether {@code candidate} is a valid pending token suitable for learning
     * when a field is submitted or dismissed without a trailing space.
     */
    public static boolean isValidPendingTokenForCommit(String candidate, boolean emailDomainContext) {
        if (candidate == null) {
            return false;
        }
        String trimmed = candidate.trim();
        while (trimmed.length() > 1 && isTrailingStripChar(trimmed.charAt(trimmed.length() - 1))) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.startsWith("@")) {
            if (emailDomainContext) {
                return isValidAtToken(trimmed, true);
            }
            return trimmed.length() >= 3 && isValidAtToken(trimmed, false);
        }
        if (trimmed.startsWith("/")) {
            return isValidSlashCommand(trimmed)
                    && !RamblerStripMacroResolver.isBuiltInMacro(trimmed);
        }
        if (trimmed.startsWith("#")) {
            return isValidHashtag(trimmed);
        }
        return isValidFullEmail(trimmed) || isValidAutoLearnedDigitId(trimmed);
    }

    /**
     * Ranks personalized learned entries matching {@code active.prefix}.
     *
     * <p>Pinned entries always rank ahead of unpinned entries (when nothing is pinned, ranking
     * is identical to v37.1.0). Standalone {@code @} mentions, {@code #} hashtags, {@code /}
     * commands, and digit prefixes NEVER backfill canned suggestions here — built-in dynamic
     * slash macros are merged only in {@link RamblerAtMentionStripRuntime}.</p>
     */
    public static List<String> suggest(
            List<Entry> learnedEntries, ActivePrefix active, int maxResults) {
        if (active == null || active.prefix == null || active.prefix.isEmpty() || maxResults <= 0) {
            return Collections.emptyList();
        }
        String lowerPrefix = active.prefix.toLowerCase(Locale.US);
        boolean isBareTrigger = (active.kind == PrefixKind.AT_MENTION
                || active.kind == PrefixKind.SLASH_COMMAND
                || active.kind == PrefixKind.HASHTAG)
                && lowerPrefix.length() == 1;

        List<Entry> matchedLearned = new ArrayList<Entry>();
        Map<String, Boolean> seenLower = new LinkedHashMap<String, Boolean>();
        List<String> results = new ArrayList<String>(Math.min(maxResults, 12));

        // When typing "local@", prioritize the domain(s) from learned full emails matching "local".
        if (active.kind == PrefixKind.EMAIL_DOMAIN
                && active.emailLocalPart != null
                && !active.emailLocalPart.isEmpty()
                && learnedEntries != null) {
            List<Entry> matchingEmails = new ArrayList<Entry>();
            for (Entry entry : learnedEntries) {
                if (entry == null || !entry.isFullEmail()) {
                    continue;
                }
                int at = entry.token.indexOf('@');
                if (at <= 0) {
                    continue;
                }
                String local = entry.token.substring(0, at);
                if (!local.equalsIgnoreCase(active.emailLocalPart)) {
                    continue;
                }
                String domain = entry.token.substring(at);
                String lowerDomain = domain.toLowerCase(Locale.US);
                if (!lowerDomain.startsWith(lowerPrefix) || lowerDomain.equals(lowerPrefix)) {
                    continue;
                }
                matchingEmails.add(entry);
            }
            Collections.sort(matchingEmails, EMAIL_MATCH_ORDER);
            for (Entry entry : matchingEmails) {
                if (results.size() >= maxResults) {
                    return results;
                }
                String domain = entry.token.substring(entry.token.indexOf('@'));
                String lowerDomain = domain.toLowerCase(Locale.US);
                if (seenLower.put(lowerDomain, Boolean.TRUE) == null) {
                    results.add(domain);
                }
            }
        }

        if (learnedEntries != null) {
            for (Entry entry : learnedEntries) {
                if (entry == null || entry.token == null) {
                    continue;
                }
                String lowerToken = entry.token.toLowerCase(Locale.US);
                if (!lowerToken.startsWith(lowerPrefix)) {
                    continue;
                }
                if (!isBareTrigger && lowerToken.equals(lowerPrefix) && !entry.isSlashSnippet()) {
                    continue;
                }
                if (active.kind == PrefixKind.EMAIL_DOMAIN && !entry.isEmailDomain()) {
                    continue;
                }
                if (active.kind == PrefixKind.AT_MENTION && !entry.isAtToken()) {
                    continue;
                }
                if (active.kind == PrefixKind.SLASH_COMMAND && !entry.isSlashCommand()) {
                    continue;
                }
                if (active.kind == PrefixKind.HASHTAG && !entry.isHashtag()) {
                    continue;
                }
                if (active.kind == PrefixKind.DIGIT_PREFIX && !entry.startsWithDigit()) {
                    continue;
                }
                if (active.kind == PrefixKind.EMAIL_LOCAL_PREFIX && !entry.isFullEmail()) {
                    continue;
                }
                if (seenLower.put(lowerToken, Boolean.TRUE) == null) {
                    matchedLearned.add(entry);
                }
            }
        }

        Collections.sort(matchedLearned, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.pinned != b.pinned) {
                    return a.pinned ? -1 : 1;
                }
                if (active.kind == PrefixKind.EMAIL_DOMAIN) {
                    boolean ad = a.isEmailDomain();
                    boolean bd = b.isEmailDomain();
                    if (ad != bd) {
                        return ad ? -1 : 1;
                    }
                } else if (active.kind == PrefixKind.DIGIT_PREFIX) {
                    // Prioritize full emails (e.g. 42alex@example.com) when counts tie
                    boolean ae = a.isFullEmail();
                    boolean be = b.isFullEmail();
                    if (ae != be && a.count == b.count) {
                        return ae ? -1 : 1;
                    }
                } else if (active.kind == PrefixKind.AT_MENTION) {
                    // For standalone @mentions, prioritize @handles over @domains when counts tie
                    boolean ah = !a.isEmailDomain();
                    boolean bh = !b.isEmailDomain();
                    if (ah != bh && a.count == b.count) {
                        return ah ? -1 : 1;
                    }
                }
                int countCmp = Integer.compare(b.count, a.count);
                if (countCmp != 0) {
                    return countCmp;
                }
                int recencyCmp = Long.compare(b.lastUsedMs, a.lastUsedMs);
                if (recencyCmp != 0) {
                    return recencyCmp;
                }
                return a.token.compareToIgnoreCase(b.token);
            }
        });

        for (Entry entry : matchedLearned) {
            if (results.size() >= maxResults) {
                return results;
            }
            results.add(entry.token);
        }

        // Only offer common email-domain fallback when typing an email address (e.g. "name@g"),
        // NEVER for standalone "@" mentions, "#hashtags", "/commands", or digit prefixes.
        if (active.kind == PrefixKind.EMAIL_DOMAIN) {
            for (String domain : DEFAULT_EMAIL_DOMAINS) {
                if (results.size() >= maxResults) {
                    break;
                }
                String lowerDomain = domain.toLowerCase(Locale.US);
                if (!lowerDomain.startsWith(lowerPrefix)) {
                    continue;
                }
                if (lowerDomain.equals(lowerPrefix)) {
                    continue;
                }
                if (seenLower.put(lowerDomain, Boolean.TRUE) == null) {
                    results.add(domain);
                }
            }
        }
        return results;
    }

    public static List<String> suggestForContext(
            Context context, ActivePrefix active, int maxResults) {
        if (active != null && active.kind == PrefixKind.HASHTAG && !isHashtagsEnabled(context)) {
            return Collections.emptyList();
        }
        return suggest(readEntries(context), active, maxResults);
    }

    public static List<Entry> readEntries(Context context) {
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            List<Entry> snapshot = cachedSortedSnapshot;
            if (snapshot == null) {
                if (cachedEntries.isEmpty()) {
                    snapshot = Collections.emptyList();
                } else {
                    List<Entry> list = new ArrayList<Entry>(cachedEntries.values());
                    Collections.sort(list, READ_ENTRIES_ORDER);
                    snapshot = Collections.unmodifiableList(list);
                }
                cachedSortedSnapshot = snapshot;
            }
            return snapshot;
        }
    }

    public static int countLearned(Context context) {
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            return cachedEntries.size();
        }
    }

    public static void recordToken(Context context, String rawToken) {
        recordToken(context, rawToken, System.currentTimeMillis(), null);
    }

    static void recordToken(Context context, String rawToken, long nowMs) {
        recordToken(context, rawToken, nowMs, null);
    }

    static void recordToken(Context context, String rawToken, EntryKind explicitKind) {
        recordToken(context, rawToken, System.currentTimeMillis(), explicitKind);
    }

    static void recordToken(
            Context context, String rawToken, long nowMs, EntryKind explicitKind) {
        recordTokenInternal(context, rawToken, nowMs, explicitKind, false);
    }

    private static boolean recordTokenInternal(
            Context context,
            String rawToken,
            long nowMs,
            EntryKind explicitKind,
            boolean manualAllow) {
        if (rawToken == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String token = rawToken.trim();
        if (!isValidStoredToken(token, manualAllow)) {
            return false;
        }
        String key = token.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (!manualAllow && RamblerStripMacroResolver.isBuiltInMacro(token)
                    && (existing == null || !existing.isSlashSnippet())) {
                return false;
            }
            int nextCount = existing == null ? 1 : Math.min(existing.count + 1, 100000);
            boolean nextPinned = existing != null && existing.pinned;
            String nextExpansion = existing != null ? existing.expansion : null;
            EntryKind nextKind = resolveRecordedKind(token, existing, explicitKind);
            // Keep latest casing while preserving frequency, pin state, snippet expansion, and kind.
            cachedEntries.put(
                    key,
                    new Entry(token, nextCount, nowMs, nextPinned, nextExpansion, nextKind));
            trimLocked();
            cachedSortedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static boolean setPinned(Context context, String token, boolean pinned) {
        if (token == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String key = token.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (existing == null) {
                return false;
            }
            if (pinned && !existing.pinned && countPinnedLocked() >= MAX_PINNED) {
                return false;
            }
            cachedEntries.put(
                    key,
                    new Entry(
                            existing.token,
                            existing.count,
                            existing.lastUsedMs,
                            pinned,
                            existing.expansion,
                            existing.kind));
            cachedSortedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    /**
     * Adds or updates a custom {@code /snippet} (a {@code /command} with a text expansion, which
     * may include {@code {{date}}}, {@code {{time}}}, {@code {{now}}}, or {@code {{bdate}}}
     * placeholders evaluated live at commit time).
     */
    public static boolean putSlashSnippet(
            Context context, String trigger, String expansion, boolean pinned) {
        if (trigger == null || expansion == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String cleanTrigger = trigger.trim();
        if (!isValidSlashCommand(cleanTrigger)) {
            return false;
        }
        String cleanExpansion = sanitizeExpansion(expansion);
        if (cleanExpansion == null) {
            return false;
        }
        String key = cleanTrigger.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (pinned && (existing == null || !existing.pinned)
                    && countPinnedLocked() >= MAX_PINNED) {
                return false;
            }
            int nextCount = existing == null ? 1 : existing.count;
            long nowMs = System.currentTimeMillis();
            cachedEntries.put(
                    key,
                    new Entry(
                            cleanTrigger,
                            nextCount,
                            nowMs,
                            pinned,
                            cleanExpansion,
                            EntryKind.SLASH_COMMAND));
            trimLocked();
            cachedSortedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    public static boolean forgetToken(Context context, String rawToken) {
        if (rawToken == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String key = rawToken.trim().toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            if (cachedEntries.remove(key) == null) {
                return false;
            }
            cachedSortedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static void clearAll(Context context) {
        if (!isCredentialStorageAvailable(context)) {
            return;
        }
        synchronized (LOCK) {
            cachedEntries = new LinkedHashMap<String, Entry>();
            cachedSortedSnapshot = Collections.emptyList();
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            persistLocked(context, false);
        }
    }

    /** Replaces all stored entries in a single synchronous commit. */
    public static boolean replaceEntries(Context context, List<Entry> entries) {
        if (!isCredentialStorageAvailable(context)) {
            return false;
        }
        synchronized (LOCK) {
            cachedEntries = new LinkedHashMap<String, Entry>();
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            if (entries != null) {
                for (Entry e : entries) {
                    if (e == null || e.token == null) {
                        continue;
                    }
                    String tok = e.token.trim();
                    if (isValidStoredToken(tok, true)) {
                        String exp = sanitizeExpansion(e.expansion);
                        cachedEntries.put(
                                tok.toLowerCase(Locale.US),
                                new Entry(tok, e.count, e.lastUsedMs, e.pinned, exp, e.kind));
                    }
                }
            }
            trimLocked();
            cachedSortedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    static void resetCacheForTesting() {
        synchronized (LOCK) {
            cachedEntries = null;
            cachedSortedSnapshot = null;
            cacheLoaded = false;
            cachedPrefs = null;
            cacheLoadedFromFallbackDe = false;
        }
    }

    /**
     * Backward-compatible TSV v2 serialization:
     * <ul>
     *   <li>Standard unpinned entry without expansion: 3 columns
     *       ({@code token\tcount\tlastUsedMs}) — byte-identical to v37.1.0.</li>
     *   <li>Pinned entry without expansion: 4 columns ({@code ...\t1}).</li>
     *   <li>Entry with expansion: 5 columns ({@code ...\t0|1\tescapedExpansion}).</li>
     *   <li>Optional 6th column stores explicit {@link EntryKind} only when an {@code @} token's
     *       recorded kind differs from TLD inference.</li>
     * </ul>
     */
    public static String serializeEntries(List<Entry> entries) {
        if (entries == null || entries.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(entries.size() * 24);
        for (Entry e : entries) {
            if (e == null || e.token == null) {
                continue;
            }
            EntryKind inferred = inferKind(e.token);
            boolean nonDefaultKind = e.isAtToken()
                    && e.kind != null
                    && e.kind != EntryKind.AUTO
                    && e.kind != inferred;
            boolean hasExpansion = e.expansion != null && !e.expansion.isEmpty();
            sb.append(e.token)
                    .append('\t')
                    .append(e.count)
                    .append('\t')
                    .append(e.lastUsedMs);
            if (e.pinned || hasExpansion || nonDefaultKind) {
                sb.append('\t').append(e.pinned ? '1' : '0');
                if (hasExpansion || nonDefaultKind) {
                    sb.append('\t').append(hasExpansion ? escapeExpansion(e.expansion) : "");
                    if (nonDefaultKind) {
                        sb.append('\t').append(e.kind.name());
                    }
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Entry> deserializeEntries(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Entry> out = new ArrayList<Entry>();
        String[] lines = serialized.split("\n");
        for (String rawLine : lines) {
            if (rawLine == null) {
                continue;
            }
            String line = rawLine.endsWith("\r")
                    ? rawLine.substring(0, rawLine.length() - 1)
                    : rawLine;
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 1) {
                continue;
            }
            String token = parts[0].trim();
            int count = 1;
            long ts = 0L;
            try {
                if (parts.length >= 2 && !parts[1].trim().isEmpty()) {
                    count = Integer.parseInt(parts[1].trim());
                }
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    ts = Long.parseLong(parts[2].trim());
                }
            } catch (NumberFormatException ignored) {
                // Keep defaults.
            }
            boolean pinned = parts.length >= 4 && "1".equals(parts[3].trim());
            String expansion = (parts.length >= 5 && !parts[4].isEmpty())
                    ? unescapeExpansion(parts[4])
                    : null;
            EntryKind kind = inferKind(token);
            if (parts.length >= 6 && !parts[5].trim().isEmpty()) {
                try {
                    kind = EntryKind.valueOf(parts[5].trim());
                } catch (IllegalArgumentException ignored) {
                    // Fall back to inferred kind.
                }
            }
            if (isValidStoredToken(token, true)) {
                out.add(new Entry(token, count, ts, pinned, expansion, kind));
            }
        }
        return out;
    }

    static boolean isCredentialStorageAvailable(Context context) {
        if (context == null) {
            return true;
        }
        return RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context) != null;
    }

    private static void ensureLoadedLocked(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        boolean ceAvailable = (context == null) || (prefs != null);
        if (cacheLoaded && cachedEntries != null
                && ((context == null && cachedPrefs == null)
                        || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs)
                        || (context != null && prefs == null && cacheLoadedFromFallbackDe))) {
            return;
        }
        cachedEntries = new LinkedHashMap<String, Entry>();
        cachedSortedSnapshot = null;
        cacheLoaded = true;
        cachedPrefs = prefs;
        cacheLoadedFromFallbackDe = !ceAvailable;
        if (prefs != null) {
            try {
                String data = prefs.getString(PREF_KEY_ENTRIES_JSON, "");
                for (Entry e : deserializeEntries(data)) {
                    cachedEntries.put(e.token.toLowerCase(Locale.US), e);
                }
            } catch (Throwable ignored) {
                // Fail-safe empty store.
            }
        }
    }

    private static int countPinnedLocked() {
        int pinned = 0;
        for (Entry e : cachedEntries.values()) {
            if (e != null && e.pinned) {
                pinned++;
            }
        }
        return pinned;
    }

    private static void trimLocked() {
        if (cachedEntries.size() <= MAX_ENTRIES) {
            return;
        }
        List<Entry> pinned = new ArrayList<Entry>();
        List<Entry> unpinned = new ArrayList<Entry>();
        for (Entry e : cachedEntries.values()) {
            if (e == null) {
                continue;
            }
            if (e.pinned) {
                pinned.add(e);
            } else {
                unpinned.add(e);
            }
        }
        Comparator<Entry> rankOrder = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                int c = Integer.compare(b.count, a.count);
                if (c != 0) {
                    return c;
                }
                int t = Long.compare(b.lastUsedMs, a.lastUsedMs);
                if (t != 0) {
                    return t;
                }
                return a.token.compareToIgnoreCase(b.token);
            }
        };
        Collections.sort(pinned, rankOrder);
        // Protect up to MAX_PINNED pinned entries from eviction; any excess beyond MAX_PINNED
        // compete normally with unpinned entries.
        int protectedCount = Math.min(MAX_PINNED, pinned.size());
        if (pinned.size() > protectedCount) {
            unpinned.addAll(pinned.subList(protectedCount, pinned.size()));
        }
        Collections.sort(unpinned, rankOrder);

        cachedEntries.clear();
        for (int i = 0; i < protectedCount; i++) {
            Entry e = pinned.get(i);
            cachedEntries.put(e.token.toLowerCase(Locale.US), e);
        }
        int remaining = MAX_ENTRIES - cachedEntries.size();
        for (int i = 0; i < Math.min(remaining, unpinned.size()); i++) {
            Entry e = unpinned.get(i);
            cachedEntries.put(e.token.toLowerCase(Locale.US), e);
        }
    }

    private static boolean persistLocked(Context context, boolean syncCommit) {
        if (context == null) {
            return true;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            String data = serializeEntries(new ArrayList<Entry>(cachedEntries.values()));
            SharedPreferences.Editor ed = prefs.edit().putString(PREF_KEY_ENTRIES_JSON, data);
            if (syncCommit) {
                return ed.commit();
            }
            ed.apply();
            return true;
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
            return false;
        }
    }

    private static EntryKind inferKind(String token) {
        if (token == null || token.isEmpty()) {
            return EntryKind.AUTO;
        }
        char first = token.charAt(0);
        if (first == '/') {
            return EntryKind.SLASH_COMMAND;
        }
        if (first == '#') {
            return EntryKind.HASHTAG;
        }
        if (first == '@') {
            return (isValidAtToken(token, true) && hasKnownEmailTld(token))
                    ? EntryKind.EMAIL_DOMAIN
                    : EntryKind.AT_MENTION;
        }
        if (isValidFullEmail(token)) {
            return EntryKind.FULL_EMAIL;
        }
        return EntryKind.NUMERIC_OR_ID;
    }

    private static EntryKind resolveRecordedKind(
            String token, Entry existing, EntryKind explicitKind) {
        if (explicitKind == EntryKind.EMAIL_DOMAIN) {
            return EntryKind.EMAIL_DOMAIN;
        }
        if (existing != null && existing.kind != null && existing.kind != EntryKind.AUTO) {
            return existing.kind;
        }
        if (explicitKind != null && explicitKind != EntryKind.AUTO) {
            return explicitKind;
        }
        return inferKind(token);
    }

    private static boolean hasKnownEmailTld(String atDomain) {
        if (atDomain == null || !atDomain.startsWith("@")) {
            return false;
        }
        int lastDot = atDomain.lastIndexOf('.');
        if (lastDot <= 1 || lastDot >= atDomain.length() - 2) {
            return false;
        }
        String tld = atDomain.substring(lastDot + 1).toLowerCase(Locale.US);
        return KNOWN_EMAIL_TLDS.contains(tld);
    }

    private static String escapeExpansion(String expansion) {
        return expansion
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private static String unescapeExpansion(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                if (next == 'n') {
                    sb.append('\n');
                } else if (next == 't') {
                    sb.append('\t');
                } else {
                    sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sanitizeExpansion(sb.toString());
    }

    private static String sanitizeExpansion(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_EXPANSION_LENGTH) {
            return null;
        }
        return trimmed;
    }

    private static void addIfAbsent(List<String> out, String value) {
        if (value != null && !value.isEmpty() && !out.contains(value)) {
            out.add(value);
        }
    }

    private static int skipUrlRun(CharSequence text, int from) {
        int len = text.length();
        int j = from;
        while (j < len && !isUrlEndChar(text.charAt(j))) {
            j++;
        }
        return j;
    }

    private static boolean isUrlEndChar(char ch) {
        return Character.isWhitespace(ch)
                || ch == ')' || ch == ']' || ch == '}' || ch == '>'
                || ch == '"' || ch == '\'' || ch == ',' || ch == ';';
    }

    /**
     * Returns true when {@code tokenStart} sits inside a URL scheme ({@code ://}), URL/filesystem
     * path ({@code /}), or basic-auth credential ({@code user:pass@host.com}, {@code user:@host}).
     */
    private static boolean isInsideUrlOrBasicAuth(CharSequence text, int tokenStart) {
        if (text == null || tokenStart <= 0) {
            return false;
        }
        char immediatePrev = text.charAt(tokenStart - 1);
        if (immediatePrev == '/') {
            return true;
        }
        if (immediatePrev == ':' && tokenStart >= 2
                && !Character.isWhitespace(text.charAt(tokenStart - 2))) {
            return true;
        }
        int runStart = tokenStart;
        int limit = Math.max(0, tokenStart - 128);
        while (runStart > limit) {
            char c = text.charAt(runStart - 1);
            if (Character.isWhitespace(c) || c == '(' || c == '[' || c == '{'
                    || c == '<' || c == '"' || c == '\'' || c == ',' || c == ';') {
                break;
            }
            runStart--;
        }
        for (int i = runStart; i < tokenStart; i++) {
            char c = text.charAt(i);
            if (c == '/') {
                return true;
            }
            if (c == ':' && i > runStart) {
                return true;
            }
        }
        return false;
    }

    private static int trimTrailingStrip(CharSequence text, int minEnd, int end) {
        int tokenEnd = end;
        while (tokenEnd > minEnd && isTrailingStripChar(text.charAt(tokenEnd - 1))) {
            tokenEnd--;
        }
        return tokenEnd;
    }

    private static boolean isValidStoredToken(String token, boolean manualAllow) {
        if (isValidLearnedToken(token, false) || isValidLearnedToken(token, true)) {
            return true;
        }
        return manualAllow && isValidManualDigitId(token);
    }

    private static boolean isValidLearnedToken(String token, boolean requireDomain) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (token.charAt(0) == '@') {
            return isValidAtToken(token, requireDomain);
        }
        if (requireDomain) {
            return false;
        }
        if (token.charAt(0) == '/') {
            return isValidSlashCommand(token);
        }
        if (token.charAt(0) == '#') {
            return isValidHashtag(token);
        }
        return isValidFullEmail(token)
                || isValidAutoLearnedDigitId(token)
                || isValidManualNumericToken(token);
    }

    static boolean isValidSlashCommand(String token) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (token.charAt(0) != '/') {
            return false;
        }
        char first = token.charAt(1);
        if (!isAlphaNum(first)) {
            return false;
        }
        char last = token.charAt(token.length() - 1);
        if (last == '.' || last == '-') {
            return false;
        }
        boolean hasLetter = isAsciiLetter(first);
        for (int i = 2; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isTokenBodyChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch)) {
                hasLetter = true;
            }
        }
        return hasLetter;
    }

    /**
     * Validates a standalone {@code #hashtag} (ASCII or Bengali letters/marks + digits + {@code _},
     * length 2..64, at least 1 letter). Rejects pure-digit tags ({@code #123}, {@code #১২৩}) and
     * 6/8-char digit-bearing hex colors ({@code #a1b2c3}, {@code #ff00aa88}).
     */
    static boolean isValidHashtag(String token) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (token.charAt(0) != '#') {
            return false;
        }
        if (!isHashtagStartChar(token.charAt(1))) {
            return false;
        }
        boolean hasLetter = false;
        for (int i = 1; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isHashtagBodyChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch) || isBengaliLetter(ch)) {
                hasLetter = true;
            }
        }
        if (!hasLetter) {
            return false;
        }
        int bodyLen = token.length() - 1;
        if (bodyLen == 6 || bodyLen == 8) {
            boolean allHex = true;
            boolean hasDigit = false;
            for (int i = 1; i < token.length(); i++) {
                char ch = token.charAt(i);
                if (isDigit(ch)) {
                    hasDigit = true;
                } else if (!isHexLetter(ch)) {
                    allHex = false;
                    break;
                }
            }
            if (allHex && hasDigit) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSlashTerminatorChar(char ch) {
        return Character.isWhitespace(ch)
                || ch == ')' || ch == ']' || ch == '}' || ch == '>'
                || ch == ',' || ch == ';' || ch == '!' || ch == '?'
                || ch == '"' || ch == '\''
                || ch == '\u0964' || ch == '\u2013' || ch == '\u2014'
                || ch == '\u2018' || ch == '\u2019' || ch == '\u201c' || ch == '\u201d';
    }

    private static boolean isHashtagTerminatorChar(char ch) {
        return isSlashTerminatorChar(ch) || ch == '.' || ch == ':';
    }

    static boolean isValidAtToken(String token, boolean requireDomain) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (token.charAt(0) != '@') {
            return false;
        }
        if (requireDomain) {
            return isValidEmailDomainLabels(token);
        }
        char first = token.charAt(1);
        if (!isAlphaNum(first) && first != '_') {
            return false;
        }
        boolean hasLetter = isAsciiLetter(first);
        for (int i = 1; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isTokenBodyChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch)) {
                hasLetter = true;
            }
        }
        return hasLetter;
    }

    /**
     * Strict DNS-label check for {@code @domain.tld}: rejects empty labels ({@code @a..com}),
     * underscores, leading/trailing hyphens on any label ({@code @a-.com}, {@code @-a.com},
     * {@code @a.-com}, {@code @a.com-}), and non-alphabetic or single-char TLDs.
     */
    private static boolean isValidEmailDomainLabels(String token) {
        int len = token.length();
        if (len < 5) { // Minimum: @a.io
            return false;
        }
        int labelCount = 0;
        int labelStart = 1;
        boolean hasLetter = false;
        for (int i = 1; i <= len; i++) {
            if (i == len || token.charAt(i) == '.') {
                int labelLen = i - labelStart;
                if (labelLen < 1 || labelLen > 63) {
                    return false;
                }
                if (token.charAt(labelStart) == '-' || token.charAt(i - 1) == '-') {
                    return false;
                }
                boolean isLastLabel = (i == len);
                if (isLastLabel) {
                    if (labelLen < 2) {
                        return false;
                    }
                    for (int k = labelStart; k < i; k++) {
                        if (!isAsciiLetter(token.charAt(k))) {
                            return false;
                        }
                    }
                } else {
                    for (int k = labelStart; k < i; k++) {
                        char ch = token.charAt(k);
                        if (!isAlphaNum(ch) && ch != '-') {
                            return false;
                        }
                        if (isAsciiLetter(ch)) {
                            hasLetter = true;
                        }
                    }
                }
                labelCount++;
                labelStart = i + 1;
            }
        }
        return labelCount >= 2 && (hasLetter || len >= 5);
    }

    static boolean isValidFullEmail(String token) {
        if (token == null || token.length() < 6 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        int at = token.indexOf('@');
        if (at <= 0 || at != token.lastIndexOf('@') || at >= token.length() - 4) {
            return false;
        }
        if (!isAlphaNum(token.charAt(0)) || !isAlphaNum(token.charAt(at - 1))) {
            return false;
        }
        boolean hasLetter = false;
        for (int i = 0; i < at; i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch)) {
                hasLetter = true;
            }
        }
        String domain = token.substring(at);
        return isValidAtToken(domain, true) && (hasLetter || at >= 2);
    }

    /**
     * Digit-starting alphanumeric usernames (e.g. {@code 42alex}, {@code 24x7support}).
     * Strictly rejects bare numbers, OTPs, hex literals/hashes ({@code 9f8a2b}, {@code 0x1a2b3c},
     * {@code 1a2b3c4d}), 2FA/backup codes ({@code 4829XY}, {@code 7g4h9k}, {@code 1234WXYZ}),
     * and measurement/ordinal suffixes ({@code 10mb}, {@code 5pm}, {@code 2nd}, {@code 100px}).
     */
    static boolean isValidAutoLearnedDigitId(String token) {
        if (token == null || token.length() < 5 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (!isDigit(token.charAt(0))) {
            return false;
        }
        // Reject explicit 0x / 0X hex literals immediately.
        if (token.charAt(0) == '0' && (token.charAt(1) == 'x' || token.charAt(1) == 'X')) {
            return false;
        }
        int letterCount = 0;
        int digitCount = 0;
        int currentLetterRun = 0;
        int maxLetterRun = 0;
        int firstLetterIdx = -1;
        boolean hasLowercase = false;
        boolean hasNonHexLetter = false;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch)) {
                letterCount++;
                currentLetterRun++;
                if (currentLetterRun > maxLetterRun) {
                    maxLetterRun = currentLetterRun;
                }
                if (firstLetterIdx < 0) {
                    firstLetterIdx = i;
                }
                if (ch >= 'a' && ch <= 'z') {
                    hasLowercase = true;
                }
                if (!isHexLetter(ch)) {
                    hasNonHexLetter = true;
                }
            } else {
                currentLetterRun = 0;
                if (isDigit(ch)) {
                    digitCount++;
                }
            }
        }
        // Reject hex-only strings, sparse-letter 2FA/OTP codes, and all-uppercase backup codes.
        if (letterCount < 3 || maxLetterRun < 3 || letterCount < digitCount
                || !hasLowercase || !hasNonHexLetter) {
            return false;
        }
        if (firstLetterIdx > 0) {
            String suffix = token.substring(firstLetterIdx).toLowerCase(Locale.US);
            if (isCommonNumericUnitSuffix(suffix)) {
                return false;
            }
        }
        return true;
    }

    /** Explicit manual digit-leading alphanumeric IDs added via Settings. */
    private static boolean isValidManualDigitId(String token) {
        if (token == null || token.length() < 4 || token.length() > MAX_TOKEN_LENGTH) {
            return false;
        }
        if (!isDigit(token.charAt(0))) {
            return false;
        }
        int letterCount = 0;
        int firstLetterIdx = -1;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) {
                return false;
            }
            if (isAsciiLetter(ch)) {
                letterCount++;
                if (firstLetterIdx < 0) {
                    firstLetterIdx = i;
                }
            }
        }
        if (letterCount < 2) {
            return false;
        }
        if (firstLetterIdx > 0) {
            String suffix = token.substring(firstLetterIdx).toLowerCase(Locale.US);
            if (isCommonNumericUnitSuffix(suffix)) {
                return false;
            }
        }
        return true;
    }

    /** Explicit manual phone/ID numeric tokens added via Settings (never auto-learned). */
    static boolean isValidManualNumericToken(String token) {
        if (token == null || token.length() < 7 || token.length() > 20) {
            return false;
        }
        char first = token.charAt(0);
        if (!isDigit(first) && first != '+') {
            return false;
        }
        if (first == '+' && !isDigit(token.charAt(1))) {
            return false;
        }
        char last = token.charAt(token.length() - 1);
        if (!isDigit(last)) {
            return false;
        }
        int digits = 0;
        boolean prevSep = false;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (isDigit(ch)) {
                digits++;
                prevSep = false;
            } else if (i == 0 && ch == '+') {
                prevSep = false;
            } else if (ch == '-' || ch == '.') {
                if (prevSep) {
                    return false;
                }
                prevSep = true;
            } else {
                return false;
            }
        }
        return digits >= 7 && digits <= 15;
    }

    /**
     * Normalizes a manually entered phone/numeric token (e.g. {@code "+880 1712-345678"} &rarr;
     * {@code "+8801712345678"}), rejecting trailing {@code .}/{@code -} or invalid characters.
     */
    static String normalizeManualNumericToken(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.length() < 7 || trimmed.length() > 24) {
            return null;
        }
        char first = trimmed.charAt(0);
        if (!isDigit(first) && first != '+') {
            return null;
        }
        if (first == '+' && !isDigit(trimmed.charAt(1))) {
            return null;
        }
        if (!isDigit(trimmed.charAt(trimmed.length() - 1))) {
            return null;
        }
        StringBuilder normalized = new StringBuilder(trimmed.length());
        int digits = 0;
        boolean prevSep = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (isDigit(ch)) {
                normalized.append(ch);
                digits++;
                prevSep = false;
            } else if (i == 0 && ch == '+') {
                normalized.append(ch);
                prevSep = false;
            } else if (ch == '-' || ch == '.' || ch == ' ') {
                if (ch != ' ' && prevSep) {
                    return null;
                }
                prevSep = (ch != ' ');
            } else {
                return null;
            }
        }
        if (digits < 7 || digits > 15) {
            return null;
        }
        String out = normalized.toString();
        return isValidManualNumericToken(out) ? out : null;
    }

    private static boolean isAllDigits(String s, int from) {
        if (from >= s.length()) {
            return false;
        }
        for (int i = from; i < s.length(); i++) {
            if (!isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean looksLikePhoneContinuation(String s) {
        if (s == null || s.isEmpty() || !isDigit(s.charAt(0)) || !isDigit(s.charAt(s.length() - 1))) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (!isDigit(ch) && ch != '-' && ch != '.') {
                return false;
            }
        }
        return true;
    }

    private static int countDigits(String s) {
        int digits = 0;
        for (int i = 0; i < s.length(); i++) {
            if (isDigit(s.charAt(i))) {
                digits++;
            }
        }
        return digits;
    }

    private static boolean isCommonNumericUnitSuffix(String s) {
        switch (s) {
            case "st":
            case "nd":
            case "rd":
            case "th":
            case "am":
            case "pm":
            case "px":
            case "dp":
            case "sp":
            case "kb":
            case "mb":
            case "gb":
            case "tb":
            case "kg":
            case "gm":
            case "mg":
            case "cm":
            case "mm":
            case "km":
            case "ml":
            case "hr":
            case "hrs":
            case "min":
            case "mins":
            case "sec":
            case "secs":
            case "fps":
            case "hz":
            case "khz":
            case "mhz":
            case "ghz":
            case "ms":
            case "mah":
            case "tk":
            case "bdt":
            case "usd":
            case "eur":
            case "gbp":
                return true;
            default:
                return false;
        }
    }

    private static boolean isTokenBodyChar(char ch) {
        return isAlphaNum(ch) || ch == '_' || ch == '-' || ch == '.';
    }

    private static boolean isEmailLocalChar(char ch) {
        return isAlphaNum(ch) || ch == '.' || ch == '_' || ch == '+' || ch == '-';
    }

    private static boolean isHashtagStartChar(char ch) {
        return isAlphaNum(ch) || ch == '_' || isBengaliLetter(ch)
                || (ch >= '\u09E6' && ch <= '\u09EF');
    }

    private static boolean isHashtagBodyChar(char ch) {
        return isAlphaNum(ch) || ch == '_'
                || (ch >= '\u0980' && ch <= '\u09FF')
                || ch == '\u200C' || ch == '\u200D';
    }

    private static boolean isBengaliLetter(char ch) {
        return ch >= '\u0980' && ch <= '\u09FF' && Character.isLetter(ch);
    }

    private static boolean isTokenBoundaryChar(char ch) {
        return Character.isWhitespace(ch)
                || ch == '(' || ch == ')' || ch == '[' || ch == ']'
                || ch == '{' || ch == '}' || ch == '<' || ch == '>'
                || ch == '"' || ch == '\'' || ch == ',' || ch == ';'
                || ch == ':' || ch == '|'
                || ch == '\u0964' || ch == '\u2013' || ch == '\u2014'
                || ch == '\u2018' || ch == '\u2019' || ch == '\u201c' || ch == '\u201d';
    }

    private static boolean containsDigit(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (isDigit(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTrailingStripChar(char ch) {
        return ch == '.' || ch == '-' || ch == '_';
    }

    private static boolean isDigit(char ch) {
        return ch >= '0' && ch <= '9';
    }

    private static boolean isAsciiLetter(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private static boolean isHexLetter(char ch) {
        return (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F');
    }

    private static boolean isAlphaNum(char ch) {
        return isAsciiLetter(ch) || isDigit(ch);
    }
}
