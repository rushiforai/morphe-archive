/*
 * Rambler Bangla - SwiftKey-style @mention, #hashtag, /command, /snippet & email suggestion store.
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
 * full emails, and manual phone/ID entries).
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
            "@gmail.com", "@out" + "look.com", "@yahoo.com", "@icloud.com", "@proton.me", "@hotmail.com"));

    private static final Set<String> KNOWN_EMAIL_TLDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com", "org", "net", "edu", "gov", "mil", "int", "info", "biz", "name", "pro", "mobi",
            "jobs", "coop", "aero", "asia", "tel", "travel", "io", "co", "me", "ai", "app", "dev",
            "cloud", "tech", "xyz", "site", "online", "store", "shop", "blog", "email", "mail", "page",
            "link", "live", "life", "world", "today", "digital", "studio", "design", "agency", "media",
            "news", "club", "space", "run", "sh", "gg", "tv", "fm", "cc", "to", "ly", "vc", "ac", "pm",
            "eu", "bd", "in", "pk", "lk", "np", "bt", "mv", "my", "sg", "id", "ph", "th", "vn", "jp",
            "kr", "cn", "hk", "tw", "au", "nz", "us", "ca", "mx", "br", "ar", "cl", "pe", "uk", "de",
            "fr", "es", "it", "nl", "be", "ch", "at", "se", "no", "dk", "fi", "pl", "cz", "sk", "hu",
            "ro", "bg", "gr", "pt", "ie", "is", "ru", "ua", "tr", "il", "ae", "sa", "qa", "kw", "bh",
            "om", "eg", "za", "ng", "ke", "ma")));

    public enum PrefixKind { AT_MENTION, EMAIL_DOMAIN, DIGIT_PREFIX, EMAIL_LOCAL_PREFIX, SLASH_COMMAND, HASHTAG }
    public enum EntryKind { AUTO, AT_MENTION, EMAIL_DOMAIN, FULL_EMAIL, SLASH_COMMAND, HASHTAG, NUMERIC_OR_ID }

    public static final class Entry {
        public final String token, expansion;
        public final int count;
        public final long lastUsedMs;
        public final boolean pinned;
        public final EntryKind kind;

        public Entry(String token, int count, long lastUsedMs) {
            this(token, count, lastUsedMs, false, null, inferKind(token));
        }

        public Entry(String token, int count, long lastUsedMs, boolean pinned, String expansion) {
            this(token, count, lastUsedMs, pinned, expansion, inferKind(token));
        }

        public Entry(String token, int count, long lastUsedMs, boolean pinned, String expansion, EntryKind kind) {
            this.token = token;
            this.count = Math.max(1, count);
            this.lastUsedMs = Math.max(0L, lastUsedMs);
            this.pinned = pinned;
            this.expansion = (expansion == null || expansion.isEmpty()) ? null : expansion;
            this.kind = kind != null ? kind : inferKind(token);
        }

        public boolean isAtToken() { return token != null && token.startsWith("@"); }
        public boolean isSlashCommand() { return token != null && token.startsWith("/"); }
        public boolean isHashtag() { return token != null && token.startsWith("#"); }
        public boolean isSlashSnippet() { return isSlashCommand() && expansion != null && !expansion.isEmpty(); }
        public boolean isFullEmail() { return isValidFullEmail(token); }

        public boolean isEmailDomain() {
            if (!isAtToken() || !isValidAtToken(token, true)) return false;
            if (kind == EntryKind.EMAIL_DOMAIN) return true;
            return kind != EntryKind.AT_MENTION && hasKnownEmailTld(token);
        }

        public boolean startsWithDigit() {
            if (token == null || token.isEmpty()) return false;
            char first = token.charAt(0);
            return isDigit(first) || (first == '+' && token.length() >= 2 && isDigit(token.charAt(1)));
        }
    }

    public static final class ActivePrefix {
        public final String prefix, emailLocalPart;
        public final int deleteCount;
        public final boolean emailDomainContext;
        public final PrefixKind kind;

        public ActivePrefix(String prefix, int deleteCount, boolean emailDomainContext) {
            this(prefix, deleteCount, emailDomainContext,
                    emailDomainContext ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION, null);
        }

        public ActivePrefix(String prefix, int deleteCount, boolean emailDomainContext, PrefixKind kind) {
            this(prefix, deleteCount, emailDomainContext, kind, null);
        }

        public ActivePrefix(String prefix, int deleteCount, boolean emailDomainContext,
                PrefixKind kind, String emailLocalPart) {
            this.prefix = prefix;
            this.deleteCount = deleteCount;
            this.emailDomainContext = emailDomainContext;
            this.kind = kind;
            this.emailLocalPart = emailLocalPart;
        }
    }

    private static final Comparator<Entry> READ_ENTRIES_ORDER = (a, b) -> {
        if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
        int r = Long.compare(b.lastUsedMs, a.lastUsedMs);
        if (r != 0) return r;
        int c = Integer.compare(b.count, a.count);
        return c != 0 ? c : a.token.compareToIgnoreCase(b.token);
    };

    private static final Comparator<Entry> COUNT_THEN_RECENCY = (a, b) -> {
        int c = Integer.compare(b.count, a.count);
        if (c != 0) return c;
        int r = Long.compare(b.lastUsedMs, a.lastUsedMs);
        return r != 0 ? r : a.token.compareToIgnoreCase(b.token);
    };

    private static final Comparator<Entry> EMAIL_MATCH_ORDER = (a, b) ->
            a.pinned != b.pinned ? (a.pinned ? -1 : 1) : COUNT_THEN_RECENCY.compare(a, b);

    private static final Object LOCK = new Object();
    private static Map<String, Entry> cachedEntries;
    private static volatile List<Entry> cachedSortedSnapshot;
    private static boolean cacheLoaded, cacheLoadedFromFallbackDe;
    private static SharedPreferences cachedPrefs;

    private RamblerAtMentionStore() {}

    private static boolean readBoolPref(Context context, String key, boolean def) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) return def;
        try { return prefs.getBoolean(key, def); } catch (Throwable ignored) { return def; }
    }

    private static boolean writeBoolPref(Context context, String key, boolean value) {
        if (context != null && !isCredentialStorageAvailable(context)) return false;
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) return false;
        try { return prefs.edit().putBoolean(key, value).commit(); } catch (Throwable ignored) { return false; }
    }

    public static boolean isEnabled(Context context) { return readBoolPref(context, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean setEnabled(Context context, boolean enabled) { return writeBoolPref(context, PREF_KEY_ENABLED, enabled); }
    public static boolean isHashtagsEnabled(Context context) { return readBoolPref(context, PREF_KEY_HASHTAGS_ENABLED, DEFAULT_HASHTAGS_ENABLED); }
    public static boolean setHashtagsEnabled(Context context, boolean enabled) { return writeBoolPref(context, PREF_KEY_HASHTAGS_ENABLED, enabled); }
    public static boolean isMacrosEnabled(Context context) { return readBoolPref(context, PREF_KEY_MACROS_ENABLED, DEFAULT_MACROS_ENABLED); }
    public static boolean setMacrosEnabled(Context context, boolean enabled) { return writeBoolPref(context, PREF_KEY_MACROS_ENABLED, enabled); }

    public static ActivePrefix extractActivePrefix(CharSequence textBeforeCursor) {
        return extractActivePrefix(textBeforeCursor, false);
    }

    private static int findTriggerBackward(CharSequence s, int minStart, int end, char trigger, boolean hashtag) {
        for (int i = end - 1; i >= minStart; i--) {
            char ch = s.charAt(i);
            if (ch == trigger) return i;
            if (!(hashtag ? isHashtagBodyChar(ch) : isTokenBodyChar(ch))) return -1;
        }
        return -1;
    }

    public static ActivePrefix extractActivePrefix(CharSequence textBeforeCursor, boolean emailInputField) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) return null;
        int end = textBeforeCursor.length(), minStart = Math.max(0, end - MAX_TOKEN_LENGTH);

        int atIndex = findTriggerBackward(textBeforeCursor, minStart, end, '@', false);
        if (atIndex >= 0) {
            if (atIndex + 1 < end && textBeforeCursor.charAt(atIndex + 1) == '.') return null;
            boolean emailDomainContext = false, validAtBoundary = true;
            String emailLocalPart = null;
            if (atIndex > 0) {
                char beforeAt = textBeforeCursor.charAt(atIndex - 1);
                if (isEmailLocalChar(beforeAt)) {
                    emailDomainContext = true;
                    int localStart = atIndex;
                    while (localStart > minStart && isEmailLocalChar(textBeforeCursor.charAt(localStart - 1))) localStart--;
                    if (isInsideUrlOrBasicAuth(textBeforeCursor, localStart)) return null;
                    if (localStart > 0 && !isTokenBoundaryChar(textBeforeCursor.charAt(localStart - 1))) validAtBoundary = false;
                    else if (localStart < atIndex) emailLocalPart = textBeforeCursor.subSequence(localStart, atIndex).toString();
                } else {
                    if (isInsideUrlOrBasicAuth(textBeforeCursor, atIndex)) return null;
                    if (!isTokenBoundaryChar(beforeAt)) validAtBoundary = false;
                }
            }
            if (!validAtBoundary) return null;
            String prefix = textBeforeCursor.subSequence(atIndex, end).toString();
            return new ActivePrefix(prefix, prefix.length(), emailDomainContext,
                    emailDomainContext ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION, emailLocalPart);
        }

        int slashIndex = findTriggerBackward(textBeforeCursor, minStart, end, '/', false);
        if (slashIndex >= 0) {
            boolean validBoundary = slashIndex == 0 || Character.isWhitespace(textBeforeCursor.charAt(slashIndex - 1));
            boolean validStart = slashIndex + 1 == end || isAlphaNum(textBeforeCursor.charAt(slashIndex + 1));
            if (validBoundary && validStart) {
                String prefix = textBeforeCursor.subSequence(slashIndex, end).toString();
                return new ActivePrefix(prefix, prefix.length(), false, PrefixKind.SLASH_COMMAND);
            }
            return null;
        }

        int hashIndex = findTriggerBackward(textBeforeCursor, minStart, end, '#', true);
        if (hashIndex >= 0) {
            boolean validBoundary = (hashIndex == 0 || isTokenBoundaryChar(textBeforeCursor.charAt(hashIndex - 1)))
                    && !isInsideUrlOrBasicAuth(textBeforeCursor, hashIndex);
            boolean validStart = hashIndex + 1 == end || isHashtagStartChar(textBeforeCursor.charAt(hashIndex + 1));
            if (validBoundary && validStart) {
                String prefix = textBeforeCursor.subSequence(hashIndex, end).toString();
                return new ActivePrefix(prefix, prefix.length(), false, PrefixKind.HASHTAG);
            }
            return null;
        }

        int start = end;
        while (start > minStart && isEmailLocalChar(textBeforeCursor.charAt(start - 1))) start--;
        if (start >= end || isInsideUrlOrBasicAuth(textBeforeCursor, start)
                || (start > 0 && !isTokenBoundaryChar(textBeforeCursor.charAt(start - 1)))) return null;
        String token = textBeforeCursor.subSequence(start, end).toString();
        char first = token.charAt(0);
        if (isDigit(first) || (first == '+' && token.length() >= 2 && isDigit(token.charAt(1)))) {
            return new ActivePrefix(token, token.length(), false, PrefixKind.DIGIT_PREFIX);
        }
        if (isAsciiLetter(first)) {
            if ((emailInputField && token.length() >= 2)
                    || (token.length() >= 3 && (token.indexOf('.') > 0 || token.indexOf('_') > 0
                            || token.indexOf('+') > 0 || containsDigit(token)))) {
                return new ActivePrefix(token, token.length(), false, PrefixKind.EMAIL_LOCAL_PREFIX);
            }
        }
        return null;
    }

    public static List<String> extractCompletedTokens(CharSequence text) {
        if (text == null || text.length() < 3) return Collections.emptyList();
        List<String> out = new ArrayList<>();
        int len = text.length();
        for (int i = 0; i < len; ) {
            char ch = text.charAt(i);
            boolean atBoundary = i == 0 || isTokenBoundaryChar(text.charAt(i - 1));
            if (ch == '@' && (atBoundary || isEmailLocalChar(text.charAt(i - 1)))) {
                boolean emailDomain = i > 0 && isEmailLocalChar(text.charAt(i - 1));
                int j = i + 1;
                while (j < len && isTokenBodyChar(text.charAt(j)) && (j - i) < MAX_TOKEN_LENGTH) j++;
                if (j < len && text.charAt(j) == '/') { i = skipUrlRun(text, j); continue; }
                if (j < len && !isInsideUrlOrBasicAuth(text, i)) {
                    String candidate = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString();
                    if (isValidAtToken(candidate, emailDomain)) out.add(candidate);
                }
                i = Math.max(j, i + 1);
            } else if (ch == '/' && (i == 0 || Character.isWhitespace(text.charAt(i - 1)))) {
                int j = i + 1;
                while (j < len && isTokenBodyChar(text.charAt(j)) && (j - i) < MAX_TOKEN_LENGTH) j++;
                if (j > i + 1 && j < len && isSlashTerminatorChar(text.charAt(j))) {
                    String candidate = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString();
                    if (isValidSlashCommand(candidate) && !RamblerStripMacroResolver.isBuiltInMacro(candidate)) out.add(candidate);
                }
                i = (j < len && text.charAt(j) == '/') ? skipUrlRun(text, j) : Math.max(j, i + 1);
            } else if (ch == '#' && atBoundary) {
                int j = i + 1;
                while (j < len && isHashtagBodyChar(text.charAt(j)) && (j - i) < MAX_TOKEN_LENGTH) j++;
                if (j < len && text.charAt(j) == '/') { i = skipUrlRun(text, j); continue; }
                if (j > i + 1 && j < len && isHashtagTerminatorChar(text.charAt(j)) && !isInsideUrlOrBasicAuth(text, i)) {
                    String candidate = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString();
                    if (isValidHashtag(candidate)) out.add(candidate);
                }
                i = Math.max(j, i + 1);
            } else if (atBoundary && isAlphaNum(ch)) {
                if (isInsideUrlOrBasicAuth(text, i)) { i = skipUrlRun(text, i); continue; }
                int j = i, atPos = -1;
                while (j < len && (j - i) < MAX_TOKEN_LENGTH) {
                    char c = text.charAt(j);
                    if (c == '@' && atPos < 0 && j > i) { atPos = j++; }
                    else if (atPos >= 0 ? isTokenBodyChar(c) : isEmailLocalChar(c)) j++;
                    else break;
                }
                if (j < len) {
                    char stopChar = text.charAt(j);
                    if ((stopChar == ':' && j + 2 < len && text.charAt(j + 1) == '/' && text.charAt(j + 2) == '/')
                            || stopChar == '/') { i = skipUrlRun(text, j); continue; }
                    int tokenEnd = trimTrailingStrip(text, i + 1, j);
                    String candidate = text.subSequence(i, tokenEnd).toString();
                    if (atPos > i && atPos < tokenEnd - 2) {
                        if (isValidFullEmail(candidate)) out.add(candidate);
                        String domainPart = text.subSequence(atPos, tokenEnd).toString();
                        if (isValidAtToken(domainPart, true)) out.add(domainPart);
                    } else if (isDigit(ch) && isValidAutoLearnedDigitId(candidate)) {
                        out.add(candidate);
                    }
                }
                i = Math.max(j, i + 1);
            } else {
                i++;
            }
        }
        return out;
    }

    public static List<String> extractAllTokens(CharSequence text) {
        if (text == null || text.length() < 2) return Collections.emptyList();
        String raw = text.toString();
        List<String> out = new ArrayList<>(extractCompletedTokens(raw + " "));
        for (String segment : raw.trim().split("[,;\\r\\n]+")) {
            String trimmedSeg = segment == null ? "" : segment.trim();
            if (trimmedSeg.isEmpty()) continue;
            String wholePhone = normalizeManualNumericToken(trimmedSeg);
            if (wholePhone != null) { addIfAbsent(out, wholePhone); continue; }
            String[] words = trimmedSeg.split("\\s+");
            for (int w = 0; w < words.length; w++) {
                String part = words[w];
                if (part == null || part.isEmpty()) continue;
                if (part.charAt(0) == '+' && part.length() >= 2 && part.length() <= 5
                        && isAllDigits(part, 1) && w + 1 < words.length) {
                    StringBuilder joined = new StringBuilder(part);
                    int next = w + 1;
                    while (next < words.length && looksLikePhoneContinuation(words[next])) {
                        if (countDigits(joined.toString() + " " + words[next]) > 15) break;
                        joined.append(' ').append(words[next++]);
                    }
                    String normalizedJoined = normalizeManualNumericToken(joined.toString());
                    if (normalizedJoined != null) { addIfAbsent(out, normalizedJoined); w = next - 1; continue; }
                }
                String normalizedPhone = normalizeManualNumericToken(part);
                if (normalizedPhone != null) { addIfAbsent(out, normalizedPhone); continue; }
                String cleaned = part.length() > 1 ? part.substring(0, trimTrailingStrip(part, 1, part.length())) : part;
                if (isValidSlashCommand(cleaned) || isValidHashtag(cleaned) || isValidManualDigitId(cleaned)) {
                    addIfAbsent(out, cleaned);
                }
            }
        }
        return out;
    }

    public static List<String> extractAutoLearnableTokens(CharSequence text) {
        return (text == null || text.length() < 2) ? Collections.emptyList() : extractCompletedTokens(text.toString() + " ");
    }

    public static int recordTokensFromText(Context context, CharSequence text) {
        List<String> tokens = extractAutoLearnableTokens(text);
        boolean hashtagsEnabled = isHashtagsEnabled(context);
        int recorded = 0;
        String prevToken = null;
        for (String token : tokens) {
            if ((token.startsWith("#") && !hashtagsEnabled) || RamblerStripMacroResolver.isBuiltInMacro(token)) {
                prevToken = token;
                continue;
            }
            if (token.startsWith("@")) {
                boolean fromEmail = prevToken != null && isValidFullEmail(prevToken)
                        && prevToken.toLowerCase(Locale.US).endsWith(token.toLowerCase(Locale.US));
                recordToken(context, token, fromEmail ? EntryKind.EMAIL_DOMAIN : EntryKind.AT_MENTION);
            } else {
                recordToken(context, token);
            }
            prevToken = token;
            recorded++;
        }
        return recorded;
    }

    public static int recordManualTokensFromText(Context context, CharSequence text) {
        int recorded = 0;
        long now = System.currentTimeMillis();
        for (String token : extractAllTokens(text)) {
            if (recordTokenInternal(context, token, now, null, true)) recorded++;
        }
        return recorded;
    }

    public static String extractPendingToken(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) return null;
        int end = textBeforeCursor.length(), minStart = Math.max(0, end - MAX_TOKEN_LENGTH);

        int cleanEnd = trimTrailingStrip(textBeforeCursor, 0, end);
        if (cleanEnd > 1) {
            int hashBodyStart = cleanEnd, hashMin = Math.max(0, cleanEnd - MAX_TOKEN_LENGTH);
            while (hashBodyStart > hashMin && isHashtagBodyChar(textBeforeCursor.charAt(hashBodyStart - 1))) hashBodyStart--;
            if (hashBodyStart > 0 && textBeforeCursor.charAt(hashBodyStart - 1) == '#') {
                int hashPos = hashBodyStart - 1;
                if ((hashPos == 0 || isTokenBoundaryChar(textBeforeCursor.charAt(hashPos - 1)))
                        && !isInsideUrlOrBasicAuth(textBeforeCursor, hashPos) && (cleanEnd - hashPos) <= MAX_TOKEN_LENGTH) {
                    String hashCandidate = textBeforeCursor.subSequence(hashPos, cleanEnd).toString();
                    return isValidHashtag(hashCandidate) ? hashCandidate : null;
                }
                return null;
            }
        }

        int start = end, atCount = 0;
        while (start > minStart) {
            char ch = textBeforeCursor.charAt(start - 1);
            if (ch == '@') { if (atCount > 0) break; atCount++; start--; }
            else if (isEmailLocalChar(ch)) start--;
            else break;
        }
        if (start >= end) return null;
        if (start > 0 && textBeforeCursor.charAt(start - 1) == '/') {
            int slashPos = start - 1;
            if ((slashPos == 0 || Character.isWhitespace(textBeforeCursor.charAt(slashPos - 1)))
                    && (end - slashPos) <= MAX_TOKEN_LENGTH) {
                String rawSlash = textBeforeCursor.subSequence(slashPos, end).toString();
                String slashCandidate = rawSlash.substring(0, trimTrailingStrip(rawSlash, 1, rawSlash.length()));
                return (isValidSlashCommand(slashCandidate) && !RamblerStripMacroResolver.isBuiltInMacro(slashCandidate))
                        ? slashCandidate : null;
            }
            return null;
        }
        if (isInsideUrlOrBasicAuth(textBeforeCursor, start)
                || (start > 0 && !isTokenBoundaryChar(textBeforeCursor.charAt(start - 1)))) return null;
        String raw = textBeforeCursor.subSequence(start, end).toString();
        String candidate = raw.substring(0, trimTrailingStrip(raw, 1, raw.length()));
        if (candidate.startsWith("@")) return (candidate.length() >= 3 && isValidAtToken(candidate, false)) ? candidate : null;
        if (candidate.indexOf('@') > 0) return isValidFullEmail(candidate) ? candidate : null;
        return (!candidate.isEmpty() && isDigit(candidate.charAt(0)) && isValidAutoLearnedDigitId(candidate)) ? candidate : null;
    }

    public static int recordPendingToken(Context context, String rawPending) {
        if (rawPending == null) return 0;
        String trimmed = rawPending.trim();
        if (trimmed.isEmpty()) return 0;
        trimmed = trimmed.substring(0, trimTrailingStrip(trimmed, 1, trimmed.length()));
        if (isValidFullEmail(trimmed)) {
            recordToken(context, trimmed, EntryKind.FULL_EMAIL);
            String domain = trimmed.substring(trimmed.indexOf('@'));
            if (isValidAtToken(domain, true)) { recordToken(context, domain, EntryKind.EMAIL_DOMAIN); return 2; }
            return 1;
        }
        if (trimmed.startsWith("@") && trimmed.length() >= 3 && isValidAtToken(trimmed, false)) {
            recordToken(context, trimmed, EntryKind.AT_MENTION);
            return 1;
        }
        if (trimmed.startsWith("/") && isValidSlashCommand(trimmed)) {
            if (RamblerStripMacroResolver.isBuiltInMacro(trimmed)) return 0;
            recordToken(context, trimmed, EntryKind.SLASH_COMMAND);
            return 1;
        }
        if (trimmed.startsWith("#") && isValidHashtag(trimmed)) {
            if (!isHashtagsEnabled(context)) return 0;
            recordToken(context, trimmed, EntryKind.HASHTAG);
            return 1;
        }
        if (isValidAutoLearnedDigitId(trimmed)) { recordToken(context, trimmed, EntryKind.NUMERIC_OR_ID); return 1; }
        return 0;
    }

    public static boolean isValidPendingTokenForCommit(String candidate, boolean emailDomainContext) {
        if (candidate == null) return false;
        String trimmed = candidate.trim();
        trimmed = trimmed.substring(0, trimTrailingStrip(trimmed, 1, trimmed.length()));
        if (trimmed.startsWith("@")) {
            return emailDomainContext ? isValidAtToken(trimmed, true) : (trimmed.length() >= 3 && isValidAtToken(trimmed, false));
        }
        if (trimmed.startsWith("/")) return isValidSlashCommand(trimmed) && !RamblerStripMacroResolver.isBuiltInMacro(trimmed);
        if (trimmed.startsWith("#")) return isValidHashtag(trimmed);
        return isValidFullEmail(trimmed) || isValidAutoLearnedDigitId(trimmed);
    }

    public static List<String> suggest(List<Entry> learnedEntries, ActivePrefix active, int maxResults) {
        if (active == null || active.prefix == null || active.prefix.isEmpty() || maxResults <= 0) {
            return Collections.emptyList();
        }
        String lowerPrefix = active.prefix.toLowerCase(Locale.US);
        boolean isBareTrigger = (active.kind == PrefixKind.AT_MENTION
                || active.kind == PrefixKind.SLASH_COMMAND || active.kind == PrefixKind.HASHTAG) && lowerPrefix.length() == 1;

        List<Entry> matchedLearned = new ArrayList<>();
        Set<String> seenLower = new HashSet<>();
        List<String> results = new ArrayList<>(Math.min(maxResults, 12));

        if (active.kind == PrefixKind.EMAIL_DOMAIN && active.emailLocalPart != null
                && !active.emailLocalPart.isEmpty() && learnedEntries != null) {
            List<Entry> matchingEmails = new ArrayList<>();
            for (Entry entry : learnedEntries) {
                if (entry == null || !entry.isFullEmail()) continue;
                int at = entry.token.indexOf('@');
                if (at <= 0 || !entry.token.substring(0, at).equalsIgnoreCase(active.emailLocalPart)) continue;
                String lowerDomain = entry.token.substring(at).toLowerCase(Locale.US);
                if (lowerDomain.startsWith(lowerPrefix) && !lowerDomain.equals(lowerPrefix)) matchingEmails.add(entry);
            }
            Collections.sort(matchingEmails, EMAIL_MATCH_ORDER);
            for (Entry entry : matchingEmails) {
                if (results.size() >= maxResults) return results;
                String domain = entry.token.substring(entry.token.indexOf('@'));
                if (seenLower.add(domain.toLowerCase(Locale.US))) results.add(domain);
            }
        }

        if (learnedEntries != null) {
            for (Entry entry : learnedEntries) {
                if (entry == null || entry.token == null) continue;
                String lowerToken = entry.token.toLowerCase(Locale.US);
                if (!lowerToken.startsWith(lowerPrefix)
                        || (!isBareTrigger && lowerToken.equals(lowerPrefix) && !entry.isSlashSnippet())) continue;
                boolean kindOk = switch (active.kind) {
                    case EMAIL_DOMAIN -> entry.isEmailDomain();
                    case AT_MENTION -> entry.isAtToken();
                    case SLASH_COMMAND -> entry.isSlashCommand();
                    case HASHTAG -> entry.isHashtag();
                    case DIGIT_PREFIX -> entry.startsWithDigit();
                    case EMAIL_LOCAL_PREFIX -> entry.isFullEmail();
                };
                if (kindOk && seenLower.add(lowerToken)) matchedLearned.add(entry);
            }
        }

        Collections.sort(matchedLearned, (a, b) -> {
            if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
            if (active.kind == PrefixKind.EMAIL_DOMAIN) {
                boolean ad = a.isEmailDomain(), bd = b.isEmailDomain();
                if (ad != bd) return ad ? -1 : 1;
            } else if (active.kind == PrefixKind.DIGIT_PREFIX && a.count == b.count) {
                boolean ae = a.isFullEmail(), be = b.isFullEmail();
                if (ae != be) return ae ? -1 : 1;
            } else if (active.kind == PrefixKind.AT_MENTION && a.count == b.count) {
                boolean ah = !a.isEmailDomain(), bh = !b.isEmailDomain();
                if (ah != bh) return ah ? -1 : 1;
            }
            return COUNT_THEN_RECENCY.compare(a, b);
        });

        for (Entry entry : matchedLearned) {
            if (results.size() >= maxResults) return results;
            results.add(entry.token);
        }
        if (active.kind == PrefixKind.EMAIL_DOMAIN) {
            for (String domain : DEFAULT_EMAIL_DOMAINS) {
                if (results.size() >= maxResults) break;
                String lowerDomain = domain.toLowerCase(Locale.US);
                if (lowerDomain.startsWith(lowerPrefix) && !lowerDomain.equals(lowerPrefix) && seenLower.add(lowerDomain)) {
                    results.add(domain);
                }
            }
        }
        return results;
    }

    public static List<String> suggestForContext(Context context, ActivePrefix active, int maxResults) {
        if (active != null && active.kind == PrefixKind.HASHTAG && !isHashtagsEnabled(context)) return Collections.emptyList();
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
                    List<Entry> list = new ArrayList<>(cachedEntries.values());
                    Collections.sort(list, READ_ENTRIES_ORDER);
                    snapshot = Collections.unmodifiableList(list);
                }
                cachedSortedSnapshot = snapshot;
            }
            return snapshot;
        }
    }

    public static int countLearned(Context context) {
        synchronized (LOCK) { ensureLoadedLocked(context); return cachedEntries.size(); }
    }

    public static void recordToken(Context context, String rawToken) { recordToken(context, rawToken, System.currentTimeMillis(), null); }
    static void recordToken(Context context, String rawToken, long nowMs) { recordToken(context, rawToken, nowMs, null); }
    static void recordToken(Context context, String rawToken, EntryKind explicitKind) { recordToken(context, rawToken, System.currentTimeMillis(), explicitKind); }
    static void recordToken(Context context, String rawToken, long nowMs, EntryKind explicitKind) {
        recordTokenInternal(context, rawToken, nowMs, explicitKind, false);
    }

    private static boolean recordTokenInternal(
            Context context, String rawToken, long nowMs, EntryKind explicitKind, boolean manualAllow) {
        if (rawToken == null || !isCredentialStorageAvailable(context)) return false;
        String token = rawToken.trim();
        if (!isValidStoredToken(token, manualAllow)) return false;
        String key = token.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (!manualAllow && RamblerStripMacroResolver.isBuiltInMacro(token)
                    && (existing == null || !existing.isSlashSnippet())) return false;
            int nextCount = existing == null ? 1 : Math.min(existing.count + 1, 100000);
            cachedEntries.put(key, new Entry(token, nextCount, nowMs,
                    existing != null && existing.pinned, existing != null ? existing.expansion : null,
                    resolveRecordedKind(token, existing, explicitKind)));
            trimLocked();
            cachedSortedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static boolean setPinned(Context context, String token, boolean pinned) {
        if (token == null || !isCredentialStorageAvailable(context)) return false;
        String key = token.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (existing == null || (pinned && !existing.pinned && countPinnedLocked() >= MAX_PINNED)) return false;
            cachedEntries.put(key, new Entry(existing.token, existing.count, existing.lastUsedMs,
                    pinned, existing.expansion, existing.kind));
            cachedSortedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    public static boolean putSlashSnippet(Context context, String trigger, String expansion, boolean pinned) {
        if (trigger == null || expansion == null || !isCredentialStorageAvailable(context)) return false;
        String cleanTrigger = trigger.trim();
        String cleanExpansion = sanitizeExpansion(expansion);
        if (!isValidSlashCommand(cleanTrigger) || cleanExpansion == null) return false;
        String key = cleanTrigger.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Entry existing = cachedEntries.get(key);
            if (pinned && (existing == null || !existing.pinned) && countPinnedLocked() >= MAX_PINNED) return false;
            cachedEntries.put(key, new Entry(cleanTrigger, existing == null ? 1 : existing.count,
                    System.currentTimeMillis(), pinned, cleanExpansion, EntryKind.SLASH_COMMAND));
            trimLocked();
            cachedSortedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    public static boolean forgetToken(Context context, String rawToken) {
        if (rawToken == null || !isCredentialStorageAvailable(context)) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            if (cachedEntries.remove(rawToken.trim().toLowerCase(Locale.US)) == null) return false;
            cachedSortedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static void clearAll(Context context) {
        if (!isCredentialStorageAvailable(context)) return;
        synchronized (LOCK) {
            cachedEntries = new LinkedHashMap<>();
            cachedSortedSnapshot = Collections.emptyList();
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            persistLocked(context, false);
        }
    }

    public static boolean replaceEntries(Context context, List<Entry> entries) {
        if (!isCredentialStorageAvailable(context)) return false;
        synchronized (LOCK) {
            cachedEntries = new LinkedHashMap<>();
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            if (entries != null) {
                for (Entry e : entries) {
                    if (e == null || e.token == null) continue;
                    String tok = e.token.trim();
                    if (isValidStoredToken(tok, true)) {
                        cachedEntries.put(tok.toLowerCase(Locale.US),
                                new Entry(tok, e.count, e.lastUsedMs, e.pinned, sanitizeExpansion(e.expansion), e.kind));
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

    public static String serializeEntries(List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(entries.size() * 24);
        for (Entry e : entries) {
            if (e == null || e.token == null) continue;
            boolean nonDefaultKind = e.isAtToken() && e.kind != null && e.kind != EntryKind.AUTO && e.kind != inferKind(e.token);
            boolean hasExpansion = e.expansion != null && !e.expansion.isEmpty();
            sb.append(e.token).append('\t').append(e.count).append('\t').append(e.lastUsedMs);
            if (e.pinned || hasExpansion || nonDefaultKind) {
                sb.append('\t').append(e.pinned ? '1' : '0');
                if (hasExpansion || nonDefaultKind) {
                    sb.append('\t').append(hasExpansion ? escapeExpansion(e.expansion) : "");
                    if (nonDefaultKind) sb.append('\t').append(e.kind.name());
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Entry> deserializeEntries(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) return Collections.emptyList();
        List<Entry> out = new ArrayList<>();
        for (String rawLine : serialized.split("\n")) {
            if (rawLine == null) continue;
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\t", -1);
            String token = parts[0].trim();
            int count = 1;
            long ts = 0L;
            try {
                if (parts.length >= 2 && !parts[1].trim().isEmpty()) count = Integer.parseInt(parts[1].trim());
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) ts = Long.parseLong(parts[2].trim());
            } catch (NumberFormatException ignored) {}
            boolean pinned = parts.length >= 4 && "1".equals(parts[3].trim());
            String expansion = (parts.length >= 5 && !parts[4].isEmpty()) ? unescapeExpansion(parts[4]) : null;
            EntryKind kind = inferKind(token);
            if (parts.length >= 6 && !parts[5].trim().isEmpty()) {
                try { kind = EntryKind.valueOf(parts[5].trim()); } catch (IllegalArgumentException ignored) {}
            }
            if (isValidStoredToken(token, true)) out.add(new Entry(token, count, ts, pinned, expansion, kind));
        }
        return out;
    }

    static boolean isCredentialStorageAvailable(Context context) {
        return context == null || RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context) != null;
    }

    private static void ensureLoadedLocked(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        boolean ceAvailable = context == null || prefs != null;
        if (cacheLoaded && cachedEntries != null
                && ((context == null && cachedPrefs == null)
                        || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs)
                        || (context != null && prefs == null && cacheLoadedFromFallbackDe))) return;
        cachedEntries = new LinkedHashMap<>();
        cachedSortedSnapshot = null;
        cacheLoaded = true;
        cachedPrefs = prefs;
        cacheLoadedFromFallbackDe = !ceAvailable;
        if (prefs != null) {
            try {
                for (Entry e : deserializeEntries(prefs.getString(PREF_KEY_ENTRIES_JSON, ""))) {
                    cachedEntries.put(e.token.toLowerCase(Locale.US), e);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static int countPinnedLocked() {
        int pinned = 0;
        for (Entry e : cachedEntries.values()) if (e != null && e.pinned) pinned++;
        return pinned;
    }

    private static void trimLocked() {
        if (cachedEntries.size() <= MAX_ENTRIES) return;
        List<Entry> pinned = new ArrayList<>(), unpinned = new ArrayList<>();
        for (Entry e : cachedEntries.values()) {
            if (e != null) (e.pinned ? pinned : unpinned).add(e);
        }
        Collections.sort(pinned, COUNT_THEN_RECENCY);
        int protectedCount = Math.min(MAX_PINNED, pinned.size());
        if (pinned.size() > protectedCount) unpinned.addAll(pinned.subList(protectedCount, pinned.size()));
        Collections.sort(unpinned, COUNT_THEN_RECENCY);

        cachedEntries.clear();
        for (int i = 0; i < protectedCount; i++) {
            Entry e = pinned.get(i);
            cachedEntries.put(e.token.toLowerCase(Locale.US), e);
        }
        int remaining = MAX_ENTRIES - cachedEntries.size();
        for (int i = 0, limit = Math.min(remaining, unpinned.size()); i < limit; i++) {
            Entry e = unpinned.get(i);
            cachedEntries.put(e.token.toLowerCase(Locale.US), e);
        }
    }

    private static boolean persistLocked(Context context, boolean syncCommit) {
        if (context == null) return true;
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) return false;
        try {
            SharedPreferences.Editor ed = prefs.edit().putString(
                    PREF_KEY_ENTRIES_JSON, serializeEntries(new ArrayList<>(cachedEntries.values())));
            if (syncCommit) return ed.commit();
            ed.apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static EntryKind inferKind(String token) {
        if (token == null || token.isEmpty()) return EntryKind.AUTO;
        char first = token.charAt(0);
        if (first == '/') return EntryKind.SLASH_COMMAND;
        if (first == '#') return EntryKind.HASHTAG;
        if (first == '@') return (isValidAtToken(token, true) && hasKnownEmailTld(token)) ? EntryKind.EMAIL_DOMAIN : EntryKind.AT_MENTION;
        return isValidFullEmail(token) ? EntryKind.FULL_EMAIL : EntryKind.NUMERIC_OR_ID;
    }

    private static EntryKind resolveRecordedKind(String token, Entry existing, EntryKind explicitKind) {
        if (explicitKind == EntryKind.EMAIL_DOMAIN) return EntryKind.EMAIL_DOMAIN;
        if (existing != null && existing.kind != null && existing.kind != EntryKind.AUTO) return existing.kind;
        if (explicitKind != null && explicitKind != EntryKind.AUTO) return explicitKind;
        return inferKind(token);
    }

    private static boolean hasKnownEmailTld(String atDomain) {
        if (atDomain == null || !atDomain.startsWith("@")) return false;
        int lastDot = atDomain.lastIndexOf('.');
        return lastDot > 1 && lastDot < atDomain.length() - 2
                && KNOWN_EMAIL_TLDS.contains(atDomain.substring(lastDot + 1).toLowerCase(Locale.US));
    }

    private static String escapeExpansion(String expansion) {
        return expansion.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescapeExpansion(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                sb.append(next == 'n' ? '\n' : (next == 't' ? '\t' : next));
            } else {
                sb.append(c);
            }
        }
        return sanitizeExpansion(sb.toString());
    }

    private static String sanitizeExpansion(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        return (trimmed.isEmpty() || trimmed.length() > MAX_EXPANSION_LENGTH) ? null : trimmed;
    }

    private static void addIfAbsent(List<String> out, String value) {
        if (value != null && !value.isEmpty() && !out.contains(value)) out.add(value);
    }

    private static int skipUrlRun(CharSequence text, int from) {
        int j = from, len = text.length();
        while (j < len && !isUrlEndChar(text.charAt(j))) j++;
        return j;
    }

    private static boolean isUrlEndChar(char ch) {
        return Character.isWhitespace(ch) || ")]}>\"',;".indexOf(ch) >= 0;
    }

    private static boolean isInsideUrlOrBasicAuth(CharSequence text, int tokenStart) {
        if (text == null || tokenStart <= 0) return false;
        char immediatePrev = text.charAt(tokenStart - 1);
        if (immediatePrev == '/' || (immediatePrev == ':' && tokenStart >= 2
                && !Character.isWhitespace(text.charAt(tokenStart - 2)))) return true;
        int runStart = tokenStart, limit = Math.max(0, tokenStart - 128);
        while (runStart > limit) {
            char c = text.charAt(runStart - 1);
            if (Character.isWhitespace(c) || "([{<\"',;".indexOf(c) >= 0) break;
            runStart--;
        }
        for (int i = runStart; i < tokenStart; i++) {
            char c = text.charAt(i);
            if (c == '/' || (c == ':' && i > runStart)) return true;
        }
        return false;
    }

    private static int trimTrailingStrip(CharSequence text, int minEnd, int end) {
        int tokenEnd = end;
        while (tokenEnd > minEnd && isTrailingStripChar(text.charAt(tokenEnd - 1))) tokenEnd--;
        return tokenEnd;
    }

    private static boolean isValidStoredToken(String token, boolean manualAllow) {
        return isValidLearnedToken(token, false) || isValidLearnedToken(token, true)
                || (manualAllow && isValidManualDigitId(token));
    }

    private static boolean isValidLearnedToken(String token, boolean requireDomain) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH) return false;
        char c0 = token.charAt(0);
        if (c0 == '@') return isValidAtToken(token, requireDomain);
        if (requireDomain) return false;
        if (c0 == '/') return isValidSlashCommand(token);
        if (c0 == '#') return isValidHashtag(token);
        return isValidFullEmail(token) || isValidAutoLearnedDigitId(token) || isValidManualNumericToken(token);
    }

    static boolean isValidSlashCommand(String token) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH || token.charAt(0) != '/') return false;
        char first = token.charAt(1), last = token.charAt(token.length() - 1);
        if (!isAlphaNum(first) || last == '.' || last == '-') return false;
        boolean hasLetter = isAsciiLetter(first);
        for (int i = 2; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isTokenBodyChar(ch)) return false;
            if (isAsciiLetter(ch)) hasLetter = true;
        }
        return hasLetter;
    }

    static boolean isValidHashtag(String token) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH
                || token.charAt(0) != '#' || !isHashtagStartChar(token.charAt(1))) return false;
        boolean hasLetter = false;
        for (int i = 1; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isHashtagBodyChar(ch)) return false;
            if (isAsciiLetter(ch) || isBengaliLetter(ch)) hasLetter = true;
        }
        if (!hasLetter) return false;
        int bodyLen = token.length() - 1;
        if (bodyLen == 6 || bodyLen == 8) {
            boolean allHex = true, hasDigit = false;
            for (int i = 1; i < token.length(); i++) {
                char ch = token.charAt(i);
                if (isDigit(ch)) hasDigit = true;
                else if (!isHexLetter(ch)) { allHex = false; break; }
            }
            if (allHex && hasDigit) return false;
        }
        return true;
    }

    private static boolean isSlashTerminatorChar(char ch) {
        return Character.isWhitespace(ch) || ")]}>,;!?\"'\u0964\u2013\u2014\u2018\u2019\u201c\u201d".indexOf(ch) >= 0;
    }

    private static boolean isHashtagTerminatorChar(char ch) {
        return isSlashTerminatorChar(ch) || ch == '.' || ch == ':';
    }

    static boolean isValidAtToken(String token, boolean requireDomain) {
        if (token == null || token.length() < 2 || token.length() > MAX_TOKEN_LENGTH || token.charAt(0) != '@') return false;
        if (requireDomain) return isValidEmailDomainLabels(token);
        char first = token.charAt(1);
        if (!isAlphaNum(first) && first != '_') return false;
        boolean hasLetter = isAsciiLetter(first);
        for (int i = 1; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isTokenBodyChar(ch)) return false;
            if (isAsciiLetter(ch)) hasLetter = true;
        }
        return hasLetter;
    }

    private static boolean isValidEmailDomainLabels(String token) {
        int len = token.length();
        if (len < 5) return false;
        int labelCount = 0, labelStart = 1;
        boolean hasLetter = false;
        for (int i = 1; i <= len; i++) {
            if (i < len && token.charAt(i) != '.') continue;
            int labelLen = i - labelStart;
            if (labelLen < 1 || labelLen > 63 || token.charAt(labelStart) == '-' || token.charAt(i - 1) == '-') return false;
            if (i == len) {
                if (labelLen < 2) return false;
                for (int k = labelStart; k < i; k++) if (!isAsciiLetter(token.charAt(k))) return false;
            } else {
                for (int k = labelStart; k < i; k++) {
                    char ch = token.charAt(k);
                    if (!isAlphaNum(ch) && ch != '-') return false;
                    if (isAsciiLetter(ch)) hasLetter = true;
                }
            }
            labelCount++;
            labelStart = i + 1;
        }
        return labelCount >= 2 && (hasLetter || len >= 5);
    }

    static boolean isValidFullEmail(String token) {
        if (token == null || token.length() < 6 || token.length() > MAX_TOKEN_LENGTH) return false;
        int at = token.indexOf('@');
        if (at <= 0 || at != token.lastIndexOf('@') || at >= token.length() - 4
                || !isAlphaNum(token.charAt(0)) || !isAlphaNum(token.charAt(at - 1))) return false;
        boolean hasLetter = false;
        for (int i = 0; i < at; i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) return false;
            if (isAsciiLetter(ch)) hasLetter = true;
        }
        return isValidAtToken(token.substring(at), true) && (hasLetter || at >= 2);
    }

    static boolean isValidAutoLearnedDigitId(String token) {
        if (token == null || token.length() < 5 || token.length() > MAX_TOKEN_LENGTH || !isDigit(token.charAt(0))) return false;
        if (token.charAt(0) == '0' && (token.charAt(1) == 'x' || token.charAt(1) == 'X')) return false;
        int letterCount = 0, digitCount = 0, currentLetterRun = 0, maxLetterRun = 0, firstLetterIdx = -1;
        boolean hasLowercase = false, hasNonHexLetter = false;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) return false;
            if (isAsciiLetter(ch)) {
                letterCount++;
                if (++currentLetterRun > maxLetterRun) maxLetterRun = currentLetterRun;
                if (firstLetterIdx < 0) firstLetterIdx = i;
                if (ch >= 'a' && ch <= 'z') hasLowercase = true;
                if (!isHexLetter(ch)) hasNonHexLetter = true;
            } else {
                currentLetterRun = 0;
                if (isDigit(ch)) digitCount++;
            }
        }
        if (letterCount < 3 || maxLetterRun < 3 || letterCount < digitCount || !hasLowercase || !hasNonHexLetter) return false;
        return firstLetterIdx <= 0 || !isCommonNumericUnitSuffix(token.substring(firstLetterIdx).toLowerCase(Locale.US));
    }

    private static boolean isValidManualDigitId(String token) {
        if (token == null || token.length() < 4 || token.length() > MAX_TOKEN_LENGTH || !isDigit(token.charAt(0))) return false;
        int letterCount = 0, firstLetterIdx = -1;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (!isEmailLocalChar(ch)) return false;
            if (isAsciiLetter(ch)) { letterCount++; if (firstLetterIdx < 0) firstLetterIdx = i; }
        }
        return letterCount >= 2
                && (firstLetterIdx <= 0 || !isCommonNumericUnitSuffix(token.substring(firstLetterIdx).toLowerCase(Locale.US)));
    }

    static boolean isValidManualNumericToken(String token) {
        if (token == null || token.length() < 7 || token.length() > 20) return false;
        char first = token.charAt(0);
        if ((!isDigit(first) && first != '+') || (first == '+' && !isDigit(token.charAt(1)))
                || !isDigit(token.charAt(token.length() - 1))) return false;
        int digits = 0;
        boolean prevSep = false;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (isDigit(ch)) { digits++; prevSep = false; }
            else if (i == 0 && ch == '+') prevSep = false;
            else if ((ch == '-' || ch == '.') && !prevSep) prevSep = true;
            else return false;
        }
        return digits >= 7 && digits <= 15;
    }

    static String normalizeManualNumericToken(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.length() < 7 || trimmed.length() > 24) return null;
        char first = trimmed.charAt(0);
        if ((!isDigit(first) && first != '+') || (first == '+' && !isDigit(trimmed.charAt(1)))
                || !isDigit(trimmed.charAt(trimmed.length() - 1))) return null;
        StringBuilder normalized = new StringBuilder(trimmed.length());
        int digits = 0;
        boolean prevSep = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (isDigit(ch)) { normalized.append(ch); digits++; prevSep = false; }
            else if (i == 0 && ch == '+') { normalized.append(ch); prevSep = false; }
            else if (ch == '-' || ch == '.' || ch == ' ') {
                if (ch != ' ' && prevSep) return null;
                prevSep = ch != ' ';
            } else return null;
        }
        if (digits < 7 || digits > 15) return null;
        String out = normalized.toString();
        return isValidManualNumericToken(out) ? out : null;
    }

    private static boolean isAllDigits(String s, int from) {
        if (from >= s.length()) return false;
        for (int i = from; i < s.length(); i++) if (!isDigit(s.charAt(i))) return false;
        return true;
    }

    private static boolean looksLikePhoneContinuation(String s) {
        if (s == null || s.isEmpty() || !isDigit(s.charAt(0)) || !isDigit(s.charAt(s.length() - 1))) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (!isDigit(ch) && ch != '-' && ch != '.') return false;
        }
        return true;
    }

    private static int countDigits(String s) {
        int digits = 0;
        for (int i = 0; i < s.length(); i++) if (isDigit(s.charAt(i))) digits++;
        return digits;
    }

    private static boolean isCommonNumericUnitSuffix(String s) {
        return switch (s) {
            case "st", "nd", "rd", "th", "am", "pm", "px", "dp", "sp", "kb", "mb", "gb", "tb",
                    "kg", "gm", "mg", "cm", "mm", "km", "ml", "hr", "hrs", "min", "mins", "sec",
                    "secs", "fps", "hz", "khz", "mhz", "ghz", "ms", "mah", "tk", "bdt", "usd", "eur", "gbp" -> true;
            default -> false;
        };
    }

    private static boolean isTokenBodyChar(char ch) { return isAlphaNum(ch) || ch == '_' || ch == '-' || ch == '.'; }
    private static boolean isEmailLocalChar(char ch) { return isAlphaNum(ch) || ch == '.' || ch == '_' || ch == '+' || ch == '-'; }
    private static boolean isHashtagStartChar(char ch) { return isAlphaNum(ch) || ch == '_' || isBengaliLetter(ch) || (ch >= '\u09E6' && ch <= '\u09EF'); }
    private static boolean isHashtagBodyChar(char ch) { return isAlphaNum(ch) || ch == '_' || (ch >= '\u0980' && ch <= '\u09FF') || ch == '\u200C' || ch == '\u200D'; }
    private static boolean isBengaliLetter(char ch) { return ch >= '\u0980' && ch <= '\u09FF' && Character.isLetter(ch); }

    private static boolean isTokenBoundaryChar(char ch) {
        return Character.isWhitespace(ch) || "()[]{}<>\"',;:|" .indexOf(ch) >= 0
                || "\u0964\u2013\u2014\u2018\u2019\u201c\u201d".indexOf(ch) >= 0;
    }

    private static boolean containsDigit(String s) {
        for (int i = 0; i < s.length(); i++) if (isDigit(s.charAt(i))) return true;
        return false;
    }

    private static boolean isTrailingStripChar(char ch) { return ch == '.' || ch == '-' || ch == '_'; }
    private static boolean isDigit(char ch) { return ch >= '0' && ch <= '9'; }
    private static boolean isAsciiLetter(char ch) { return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z'); }
    private static boolean isHexLetter(char ch) { return (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F'); }
    private static boolean isAlphaNum(char ch) { return isAsciiLetter(ch) || isDigit(ch); }
}
