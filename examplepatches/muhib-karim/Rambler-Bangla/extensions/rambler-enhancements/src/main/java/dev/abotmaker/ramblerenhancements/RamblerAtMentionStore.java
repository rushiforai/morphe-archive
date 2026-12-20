/*
 * Rambler Bangla - SwiftKey-style @mention, #hashtag, /command, /snippet & email suggestion store.
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;

/** Pure-Java + SharedPreferences MRU/frequency store for personalized Strip 2.0 suggestions. */
public final class RamblerAtMentionStore {
    public static final String PREF_KEY_ENABLED = "pref_rambler_at_mentions_enabled";
    public static final String PREF_KEY_HASHTAGS_ENABLED = "pref_rambler_hashtags_enabled";
    public static final String PREF_KEY_MACROS_ENABLED = "pref_rambler_strip_macros_enabled";
    public static final String PREF_KEY_ENTRIES_JSON = "pref_rambler_at_mentions_v1";
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_HASHTAGS_ENABLED = true, DEFAULT_MACROS_ENABLED = true;
    public static final int MAX_ENTRIES = 250, MAX_PINNED = 50, MAX_TOKEN_LENGTH = 64, MAX_EXPANSION_LENGTH = 512;

    static final List<String> DEFAULT_EMAIL_DOMAINS = Collections.unmodifiableList(Arrays.asList(
            "@gmail.com", "@out" + "look.com", "@yahoo.com", "@icloud.com", "@proton.me", "@hotmail.com"));
    private static final Set<String> KNOWN_EMAIL_TLDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList((
            "com org net edu gov mil int info biz name pro mobi jobs coop aero asia tel travel io co me ai app dev "
            + "cloud tech xyz site online store shop blog email mail page link live life world today digital studio "
            + "design agency media news club space run sh gg tv fm cc to ly vc ac pm eu bd in pk lk np bt mv my sg id "
            + "ph th vn jp kr cn hk tw au nz us ca mx br ar cl pe uk de fr es it nl be ch at se no dk fi pl cz sk hu "
            + "ro bg gr pt ie is ru ua tr il ae sa qa kw bh om eg za ng ke ma").split(" "))));
    private static final Set<String> UNIT_SUFFIXES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList((
            "st nd rd th am pm px dp sp kb mb gb tb kg gm mg cm mm km ml hr hrs min mins sec secs fps hz khz mhz ghz "
            + "ms mah tk bdt usd eur gbp").split(" "))));

    public enum PrefixKind { AT_MENTION, EMAIL_DOMAIN, DIGIT_PREFIX, EMAIL_LOCAL_PREFIX, SLASH_COMMAND, HASHTAG }
    public enum EntryKind { AUTO, AT_MENTION, EMAIL_DOMAIN, FULL_EMAIL, SLASH_COMMAND, HASHTAG, NUMERIC_OR_ID }

    public static final class Entry {
        public final String token, expansion;
        public final int count;
        public final long lastUsedMs;
        public final boolean pinned;
        public final EntryKind kind;
        public Entry(String token, int count, long lastUsedMs) { this(token, count, lastUsedMs, false, null, inferKind(token)); }
        public Entry(String token, int count, long lastUsedMs, boolean pinned, String expansion) { this(token, count, lastUsedMs, pinned, expansion, inferKind(token)); }
        public Entry(String token, int count, long lastUsedMs, boolean pinned, String expansion, EntryKind kind) {
            this.token = token; this.count = Math.max(1, count); this.lastUsedMs = Math.max(0L, lastUsedMs);
            this.pinned = pinned; this.expansion = (expansion == null || expansion.isEmpty()) ? null : expansion;
            this.kind = kind != null ? kind : inferKind(token);
        }
        public boolean isAtToken() { return token != null && token.startsWith("@"); }
        public boolean isSlashCommand() { return token != null && token.startsWith("/"); }
        public boolean isHashtag() { return token != null && token.startsWith("#"); }
        public boolean isSlashSnippet() { return isSlashCommand() && expansion != null && !expansion.isEmpty(); }
        public boolean isFullEmail() { return isValidFullEmail(token); }
        public boolean isEmailDomain() {
            return isAtToken() && isValidAtToken(token, true)
                    && (kind == EntryKind.EMAIL_DOMAIN || (kind != EntryKind.AT_MENTION && hasKnownEmailTld(token)));
        }
        public boolean startsWithDigit() {
            return token != null && !token.isEmpty() && (isDigit(token.charAt(0)) || (token.charAt(0) == '+' && token.length() >= 2 && isDigit(token.charAt(1))));
        }
    }

    public static final class ActivePrefix {
        public final String prefix, emailLocalPart;
        public final int deleteCount;
        public final boolean emailDomainContext;
        public final PrefixKind kind;
        public ActivePrefix(String p, int dc, boolean ed) { this(p, dc, ed, ed ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION, null); }
        public ActivePrefix(String p, int dc, boolean ed, PrefixKind k) { this(p, dc, ed, k, null); }
        public ActivePrefix(String p, int dc, boolean ed, PrefixKind k, String local) {
            prefix = p; deleteCount = dc; emailDomainContext = ed; kind = k; emailLocalPart = local;
        }
    }

    private static final Comparator<Entry> COUNT_THEN_RECENCY = (a, b) -> {
        int c = Integer.compare(b.count, a.count);
        if (c != 0) return c;
        int r = Long.compare(b.lastUsedMs, a.lastUsedMs);
        return r != 0 ? r : a.token.compareToIgnoreCase(b.token);
    };
    private static final Comparator<Entry> READ_ENTRIES_ORDER = (a, b) -> {
        if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
        int r = Long.compare(b.lastUsedMs, a.lastUsedMs);
        if (r != 0) return r;
        int c = Integer.compare(b.count, a.count);
        return c != 0 ? c : a.token.compareToIgnoreCase(b.token);
    };
    private static final Comparator<Entry> EMAIL_MATCH_ORDER = (a, b) -> a.pinned != b.pinned ? (a.pinned ? -1 : 1) : COUNT_THEN_RECENCY.compare(a, b);

    private static final Object LOCK = new Object();
    private static Map<String, Entry> cachedEntries;
    private static volatile List<Entry> cachedSortedSnapshot;
    private static boolean cacheLoaded, cacheLoadedFromFallbackDe;
    private static SharedPreferences cachedPrefs;

    private RamblerAtMentionStore() {}
    public static boolean isEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean setEnabled(Context ctx, boolean v) { return putCeBool(ctx, PREF_KEY_ENABLED, v); }
    public static boolean isHashtagsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_HASHTAGS_ENABLED, DEFAULT_HASHTAGS_ENABLED); }
    public static boolean setHashtagsEnabled(Context ctx, boolean v) { return putCeBool(ctx, PREF_KEY_HASHTAGS_ENABLED, v); }
    public static boolean isMacrosEnabled(Context ctx) { return getBool(ctx, PREF_KEY_MACROS_ENABLED, DEFAULT_MACROS_ENABLED); }
    public static boolean setMacrosEnabled(Context ctx, boolean v) { return putCeBool(ctx, PREF_KEY_MACROS_ENABLED, v); }
    public static ActivePrefix extractActivePrefix(CharSequence s) { return extractActivePrefix(s, false); }

    private static int findTriggerBackward(CharSequence s, int minStart, int end, char trigger, boolean hashtag) {
        for (int i = end - 1; i >= minStart; i--) {
            char ch = s.charAt(i);
            if (ch == trigger) return i;
            if (!(hashtag ? isHashtagBodyChar(ch) : isTokenBodyChar(ch))) return -1;
        }
        return -1;
    }

    public static ActivePrefix extractActivePrefix(CharSequence text, boolean emailField) {
        if (text == null || text.length() == 0) return null;
        int end = text.length(), minStart = Math.max(0, end - MAX_TOKEN_LENGTH);
        int atIdx = findTriggerBackward(text, minStart, end, '@', false);
        if (atIdx >= 0) {
            if (atIdx + 1 < end && text.charAt(atIdx + 1) == '.') return null;
            boolean emailDomain = false; String localPart = null;
            if (atIdx > 0) {
                char prev = text.charAt(atIdx - 1);
                if (isEmailLocalChar(prev)) {
                    emailDomain = true;
                    int ls = atIdx;
                    while (ls > minStart && isEmailLocalChar(text.charAt(ls - 1))) ls--;
                    if (isInsideUrlOrBasicAuth(text, ls) || (ls > 0 && !isTokenBoundaryChar(text.charAt(ls - 1)))) return null;
                    if (ls < atIdx) localPart = text.subSequence(ls, atIdx).toString();
                } else if (isInsideUrlOrBasicAuth(text, atIdx) || !isTokenBoundaryChar(prev)) return null;
            }
            String p = text.subSequence(atIdx, end).toString();
            return new ActivePrefix(p, p.length(), emailDomain, emailDomain ? PrefixKind.EMAIL_DOMAIN : PrefixKind.AT_MENTION, localPart);
        }
        int slashIdx = findTriggerBackward(text, minStart, end, '/', false);
        if (slashIdx >= 0) {
            if ((slashIdx == 0 || Character.isWhitespace(text.charAt(slashIdx - 1))) && (slashIdx + 1 == end || isAlphaNum(text.charAt(slashIdx + 1)))) {
                String p = text.subSequence(slashIdx, end).toString();
                return new ActivePrefix(p, p.length(), false, PrefixKind.SLASH_COMMAND);
            }
            return null;
        }
        int hashIdx = findTriggerBackward(text, minStart, end, '#', true);
        if (hashIdx >= 0) {
            if ((hashIdx == 0 || isTokenBoundaryChar(text.charAt(hashIdx - 1))) && !isInsideUrlOrBasicAuth(text, hashIdx)
                    && (hashIdx + 1 == end || isHashtagStartChar(text.charAt(hashIdx + 1)))) {
                String p = text.subSequence(hashIdx, end).toString();
                return new ActivePrefix(p, p.length(), false, PrefixKind.HASHTAG);
            }
            return null;
        }
        int start = end;
        while (start > minStart && isEmailLocalChar(text.charAt(start - 1))) start--;
        if (start >= end || isInsideUrlOrBasicAuth(text, start) || (start > 0 && !isTokenBoundaryChar(text.charAt(start - 1)))) return null;
        String tok = text.subSequence(start, end).toString(); char first = tok.charAt(0);
        if (isDigit(first) || (first == '+' && tok.length() >= 2 && isDigit(tok.charAt(1)))) return new ActivePrefix(tok, tok.length(), false, PrefixKind.DIGIT_PREFIX);
        if (isAsciiLetter(first) && ((emailField && tok.length() >= 2) || (tok.length() >= 3 && (tok.indexOf('.') > 0 || tok.indexOf('_') > 0 || tok.indexOf('+') > 0 || containsDigit(tok))))) {
            return new ActivePrefix(tok, tok.length(), false, PrefixKind.EMAIL_LOCAL_PREFIX);
        }
        return null;
    }

    public static List<String> extractCompletedTokens(CharSequence text) {
        if (text == null || text.length() < 3) return Collections.emptyList();
        List<String> out = new ArrayList<>();
        int len = text.length();
        for (int i = 0; i < len; ) {
            char ch = text.charAt(i);
            boolean boundary = i == 0 || isTokenBoundaryChar(text.charAt(i - 1));
            if (ch == '@' && (boundary || isEmailLocalChar(text.charAt(i - 1)))) {
                boolean emailDom = i > 0 && isEmailLocalChar(text.charAt(i - 1));
                int j = scanBody(text, i + 1, i, len, false);
                if (j < len && text.charAt(j) == '/') { i = skipUrlRun(text, j); continue; }
                if (j < len && !isInsideUrlOrBasicAuth(text, i)) { String c = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString(); if (isValidAtToken(c, emailDom)) out.add(c); }
                i = Math.max(j, i + 1);
            } else if (ch == '/' && (i == 0 || Character.isWhitespace(text.charAt(i - 1)))) {
                int j = scanBody(text, i + 1, i, len, false);
                if (j > i + 1 && j < len && isSlashTerminatorChar(text.charAt(j))) {
                    String c = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString();
                    if (isValidSlashCommand(c) && !RamblerStripMacroResolver.isBuiltInMacro(c)) out.add(c);
                }
                i = (j < len && text.charAt(j) == '/') ? skipUrlRun(text, j) : Math.max(j, i + 1);
            } else if (ch == '#' && boundary) {
                int j = scanBody(text, i + 1, i, len, true);
                if (j < len && text.charAt(j) == '/') { i = skipUrlRun(text, j); continue; }
                if (j > i + 1 && j < len && (isSlashTerminatorChar(text.charAt(j)) || text.charAt(j) == '.' || text.charAt(j) == ':') && !isInsideUrlOrBasicAuth(text, i)) {
                    String c = text.subSequence(i, trimTrailingStrip(text, i + 1, j)).toString();
                    if (isValidHashtag(c)) out.add(c);
                }
                i = Math.max(j, i + 1);
            } else if (boundary && isAlphaNum(ch)) {
                if (isInsideUrlOrBasicAuth(text, i)) { i = skipUrlRun(text, i); continue; }
                int j = i, atPos = -1;
                while (j < len && (j - i) < MAX_TOKEN_LENGTH) {
                    char c = text.charAt(j);
                    if (c == '@' && atPos < 0 && j > i) atPos = j++; else if (atPos >= 0 ? isTokenBodyChar(c) : isEmailLocalChar(c)) j++; else break;
                }
                if (j < len) {
                    char stop = text.charAt(j);
                    if ((stop == ':' && j + 2 < len && text.charAt(j + 1) == '/' && text.charAt(j + 2) == '/') || stop == '/') { i = skipUrlRun(text, j); continue; }
                    int tEnd = trimTrailingStrip(text, i + 1, j); String c = text.subSequence(i, tEnd).toString();
                    if (atPos > i && atPos < tEnd - 2) {
                        if (isValidFullEmail(c)) out.add(c);
                        String dom = text.subSequence(atPos, tEnd).toString();
                        if (isValidAtToken(dom, true)) out.add(dom);
                    } else if (isDigit(ch) && isValidAutoLearnedDigitId(c)) out.add(c);
                }
                i = Math.max(j, i + 1);
            } else i++;
        }
        return out;
    }

    private static int scanBody(CharSequence s, int from, int base, int len, boolean hashtag) {
        int j = from;
        while (j < len && (hashtag ? isHashtagBodyChar(s.charAt(j)) : isTokenBodyChar(s.charAt(j))) && (j - base) < MAX_TOKEN_LENGTH) j++;
        return j;
    }

    public static List<String> extractAllTokens(CharSequence text) {
        if (text == null || text.length() < 2) return Collections.emptyList();
        String raw = text.toString();
        List<String> out = new ArrayList<>(extractCompletedTokens(raw + " "));
        for (String seg : raw.trim().split("[,;\\r\\n]+")) {
            String trimmedSeg = trimOrEmpty(seg);
            if (trimmedSeg.isEmpty()) continue;
            String whole = normalizeManualNumericToken(trimmedSeg);
            if (whole != null) { addIfAbsent(out, whole); continue; }
            String[] words = trimmedSeg.split("\\s+");
            for (int w = 0; w < words.length; w++) {
                String part = words[w];
                if (part == null || part.isEmpty()) continue;
                if (part.charAt(0) == '+' && part.length() >= 2 && part.length() <= 5 && isAllDigits(part, 1) && w + 1 < words.length) {
                    StringBuilder joined = new StringBuilder(part); int next = w + 1;
                    while (next < words.length && looksLikePhoneContinuation(words[next])) {
                        if (countDigits(joined + " " + words[next]) > 15) break;
                        joined.append(' ').append(words[next++]);
                    }
                    String nj = normalizeManualNumericToken(joined.toString());
                    if (nj != null) { addIfAbsent(out, nj); w = next - 1; continue; }
                }
                String np = normalizeManualNumericToken(part);
                if (np != null) { addIfAbsent(out, np); continue; }
                String cleaned = part.length() > 1 ? part.substring(0, trimTrailingStrip(part, 1, part.length())) : part;
                if (isValidSlashCommand(cleaned) || isValidHashtag(cleaned) || isValidManualDigitId(cleaned)) addIfAbsent(out, cleaned);
            }
        }
        return out;
    }

    public static List<String> extractAutoLearnableTokens(CharSequence text) {
        return (text == null || text.length() < 2) ? Collections.emptyList() : extractCompletedTokens(text.toString() + " ");
    }

    public static int recordTokensFromText(Context context, CharSequence text) {
        boolean hashtagsOn = isHashtagsEnabled(context); int recorded = 0; String prev = null;
        for (String tok : extractAutoLearnableTokens(text)) {
            if ((tok.startsWith("#") && !hashtagsOn) || RamblerStripMacroResolver.isBuiltInMacro(tok)) { prev = tok; continue; }
            if (tok.startsWith("@")) {
                boolean fromEmail = prev != null && isValidFullEmail(prev) && prev.toLowerCase(Locale.US).endsWith(tok.toLowerCase(Locale.US));
                recordToken(context, tok, fromEmail ? EntryKind.EMAIL_DOMAIN : EntryKind.AT_MENTION);
            } else recordToken(context, tok);
            prev = tok; recorded++;
        }
        return recorded;
    }

    public static int recordManualTokensFromText(Context context, CharSequence text) {
        int recorded = 0; long now = System.currentTimeMillis();
        for (String tok : extractAllTokens(text)) if (recordTokenInternal(context, tok, now, null, true)) recorded++;
        return recorded;
    }

    public static String extractPendingToken(CharSequence text) {
        if (text == null || text.length() == 0) return null;
        int end = text.length(), minStart = Math.max(0, end - MAX_TOKEN_LENGTH), cleanEnd = trimTrailingStrip(text, 0, end);
        if (cleanEnd > 1) {
            int hs = cleanEnd, hMin = Math.max(0, cleanEnd - MAX_TOKEN_LENGTH);
            while (hs > hMin && isHashtagBodyChar(text.charAt(hs - 1))) hs--;
            if (hs > 0 && text.charAt(hs - 1) == '#') {
                int hp = hs - 1;
                if ((hp == 0 || isTokenBoundaryChar(text.charAt(hp - 1))) && !isInsideUrlOrBasicAuth(text, hp) && (cleanEnd - hp) <= MAX_TOKEN_LENGTH) {
                    String hc = text.subSequence(hp, cleanEnd).toString();
                    return isValidHashtag(hc) ? hc : null;
                }
                return null;
            }
        }
        int start = end, atCount = 0;
        while (start > minStart) {
            char ch = text.charAt(start - 1);
            if (ch == '@') { if (atCount++ > 0) break; start--; } else if (isEmailLocalChar(ch)) start--; else break;
        }
        if (start >= end) return null;
        if (start > 0 && text.charAt(start - 1) == '/') {
            int sp = start - 1;
            if ((sp == 0 || Character.isWhitespace(text.charAt(sp - 1))) && (end - sp) <= MAX_TOKEN_LENGTH) {
                String rs = text.subSequence(sp, end).toString(), sc = rs.substring(0, trimTrailingStrip(rs, 1, rs.length()));
                return (isValidSlashCommand(sc) && !RamblerStripMacroResolver.isBuiltInMacro(sc)) ? sc : null;
            }
            return null;
        }
        if (isInsideUrlOrBasicAuth(text, start) || (start > 0 && !isTokenBoundaryChar(text.charAt(start - 1)))) return null;
        String raw = text.subSequence(start, end).toString(), cand = raw.substring(0, trimTrailingStrip(raw, 1, raw.length()));
        if (cand.startsWith("@")) return (cand.length() >= 3 && isValidAtToken(cand, false)) ? cand : null;
        if (cand.indexOf('@') > 0) return isValidFullEmail(cand) ? cand : null;
        return (!cand.isEmpty() && isDigit(cand.charAt(0)) && isValidAutoLearnedDigitId(cand)) ? cand : null;
    }

    public static int recordPendingToken(Context context, String rawPending) {
        if (rawPending == null) return 0;
        String t = rawPending.trim();
        if (t.isEmpty()) return 0;
        t = t.substring(0, trimTrailingStrip(t, 1, t.length()));
        if (isValidFullEmail(t)) {
            recordToken(context, t, EntryKind.FULL_EMAIL);
            String dom = t.substring(t.indexOf('@'));
            if (isValidAtToken(dom, true)) { recordToken(context, dom, EntryKind.EMAIL_DOMAIN); return 2; }
            return 1;
        }
        if (t.startsWith("@") && t.length() >= 3 && isValidAtToken(t, false)) { recordToken(context, t, EntryKind.AT_MENTION); return 1; }
        if (t.startsWith("/") && isValidSlashCommand(t) && !RamblerStripMacroResolver.isBuiltInMacro(t)) { recordToken(context, t, EntryKind.SLASH_COMMAND); return 1; }
        if (t.startsWith("#") && isValidHashtag(t) && isHashtagsEnabled(context)) { recordToken(context, t, EntryKind.HASHTAG); return 1; }
        if (isValidAutoLearnedDigitId(t)) { recordToken(context, t, EntryKind.NUMERIC_OR_ID); return 1; }
        return 0;
    }

    public static boolean isValidPendingTokenForCommit(String candidate, boolean emailDomainContext) {
        if (candidate == null) return false;
        String t = candidate.trim(); t = t.substring(0, trimTrailingStrip(t, 1, t.length()));
        if (t.startsWith("@")) return emailDomainContext ? isValidAtToken(t, true) : (t.length() >= 3 && isValidAtToken(t, false));
        if (t.startsWith("/")) return isValidSlashCommand(t) && !RamblerStripMacroResolver.isBuiltInMacro(t);
        if (t.startsWith("#")) return isValidHashtag(t);
        return isValidFullEmail(t) || isValidAutoLearnedDigitId(t);
    }

    public static List<String> suggest(List<Entry> learnedEntries, ActivePrefix active, int maxResults) {
        if (active == null || active.prefix == null || active.prefix.isEmpty() || maxResults <= 0) return Collections.emptyList();
        String lowerPrefix = active.prefix.toLowerCase(Locale.US);
        boolean isBare = (active.kind == PrefixKind.AT_MENTION || active.kind == PrefixKind.SLASH_COMMAND || active.kind == PrefixKind.HASHTAG) && lowerPrefix.length() == 1;
        List<Entry> matched = new ArrayList<>(); Set<String> seenLower = new HashSet<>(); List<String> results = new ArrayList<>(Math.min(maxResults, 12));
        if (active.kind == PrefixKind.EMAIL_DOMAIN && !isBlank(active.emailLocalPart) && learnedEntries != null) {
            List<Entry> emailHits = new ArrayList<>();
            for (Entry e : learnedEntries) {
                if (e == null || !e.isFullEmail()) continue;
                int at = e.token.indexOf('@');
                if (at <= 0 || !e.token.substring(0, at).equalsIgnoreCase(active.emailLocalPart)) continue;
                String ld = e.token.substring(at).toLowerCase(Locale.US);
                if (ld.startsWith(lowerPrefix) && !ld.equals(lowerPrefix)) emailHits.add(e);
            }
            Collections.sort(emailHits, EMAIL_MATCH_ORDER);
            for (Entry e : emailHits) { if (results.size() >= maxResults) return results; String dom = e.token.substring(e.token.indexOf('@')); if (seenLower.add(dom.toLowerCase(Locale.US))) results.add(dom); }
        }
        if (learnedEntries != null) {
            for (Entry e : learnedEntries) {
                if (e == null || e.token == null) continue;
                String lt = e.token.toLowerCase(Locale.US);
                if (!lt.startsWith(lowerPrefix) || (!isBare && lt.equals(lowerPrefix) && !e.isSlashSnippet())) continue;
                boolean kindOk = switch (active.kind) {
                    case EMAIL_DOMAIN -> e.isEmailDomain(); case AT_MENTION -> e.isAtToken(); case SLASH_COMMAND -> e.isSlashCommand();
                    case HASHTAG -> e.isHashtag(); case DIGIT_PREFIX -> e.startsWithDigit(); case EMAIL_LOCAL_PREFIX -> e.isFullEmail();
                };
                if (kindOk && seenLower.add(lt)) matched.add(e);
            }
        }
        Collections.sort(matched, (a, b) -> {
            if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
            if (active.kind == PrefixKind.EMAIL_DOMAIN && a.isEmailDomain() != b.isEmailDomain()) return a.isEmailDomain() ? -1 : 1;
            if (active.kind == PrefixKind.DIGIT_PREFIX && a.count == b.count && a.isFullEmail() != b.isFullEmail()) return a.isFullEmail() ? -1 : 1;
            if (active.kind == PrefixKind.AT_MENTION && a.count == b.count && a.isEmailDomain() != b.isEmailDomain()) return !a.isEmailDomain() ? -1 : 1;
            return COUNT_THEN_RECENCY.compare(a, b);
        });
        for (Entry e : matched) { if (results.size() >= maxResults) return results; results.add(e.token); }
        if (active.kind == PrefixKind.EMAIL_DOMAIN) {
            for (String dom : DEFAULT_EMAIL_DOMAINS) {
                if (results.size() >= maxResults) break;
                String ld = dom.toLowerCase(Locale.US);
                if (ld.startsWith(lowerPrefix) && !ld.equals(lowerPrefix) && seenLower.add(ld)) results.add(dom);
            }
        }
        return results;
    }

    public static List<String> suggestForContext(Context ctx, ActivePrefix active, int maxResults) {
        return (active != null && active.kind == PrefixKind.HASHTAG && !isHashtagsEnabled(ctx)) ? Collections.emptyList() : suggest(readEntries(ctx), active, maxResults);
    }

    public static List<Entry> readEntries(Context ctx) {
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            if (cachedSortedSnapshot == null) {
                if (cachedEntries.isEmpty()) cachedSortedSnapshot = Collections.emptyList();
                else { List<Entry> list = new ArrayList<>(cachedEntries.values()); Collections.sort(list, READ_ENTRIES_ORDER); cachedSortedSnapshot = Collections.unmodifiableList(list); }
            }
            return cachedSortedSnapshot;
        }
    }

    public static int countLearned(Context ctx) { synchronized (LOCK) { ensureLoadedLocked(ctx); return cachedEntries.size(); } }
    public static void recordToken(Context ctx, String tok) { recordToken(ctx, tok, System.currentTimeMillis(), null); }
    static void recordToken(Context ctx, String tok, long nowMs) { recordToken(ctx, tok, nowMs, null); }
    static void recordToken(Context ctx, String tok, EntryKind kind) { recordToken(ctx, tok, System.currentTimeMillis(), kind); }
    static void recordToken(Context ctx, String tok, long nowMs, EntryKind kind) { recordTokenInternal(ctx, tok, nowMs, kind, false); }

    private static boolean recordTokenInternal(Context ctx, String rawToken, long nowMs, EntryKind kind, boolean manualAllow) {
        if (rawToken == null || !isCredentialStorageAvailable(ctx)) return false;
        String token = rawToken.trim();
        if (!isValidStoredToken(token, manualAllow)) return false;
        String key = token.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            Entry ex = cachedEntries.get(key);
            if (!manualAllow && RamblerStripMacroResolver.isBuiltInMacro(token) && (ex == null || !ex.isSlashSnippet())) return false;
            cachedEntries.put(key, new Entry(token, ex == null ? 1 : Math.min(ex.count + 1, 100000), nowMs,
                    ex != null && ex.pinned, ex != null ? ex.expansion : null, resolveRecordedKind(token, ex, kind)));
            trimLocked(); cachedSortedSnapshot = null; persistLocked(ctx, false); return true;
        }
    }

    public static boolean setPinned(Context ctx, String token, boolean pinned) {
        if (token == null || !isCredentialStorageAvailable(ctx)) return false;
        String key = token.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            Entry ex = cachedEntries.get(key);
            if (ex == null || (pinned && !ex.pinned && countPinnedLocked() >= MAX_PINNED)) return false;
            cachedEntries.put(key, new Entry(ex.token, ex.count, ex.lastUsedMs, pinned, ex.expansion, ex.kind));
            cachedSortedSnapshot = null; return persistLocked(ctx, true);
        }
    }

    public static boolean putSlashSnippet(Context ctx, String trigger, String expansion, boolean pinned) {
        if (trigger == null || expansion == null || !isCredentialStorageAvailable(ctx)) return false;
        String cleanTrig = trigger.trim(), cleanExp = sanitizeExpansion(expansion);
        if (!isValidSlashCommand(cleanTrig) || cleanExp == null) return false;
        String key = cleanTrig.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            Entry ex = cachedEntries.get(key);
            if (pinned && (ex == null || !ex.pinned) && countPinnedLocked() >= MAX_PINNED) return false;
            cachedEntries.put(key, new Entry(cleanTrig, ex == null ? 1 : ex.count, System.currentTimeMillis(), pinned, cleanExp, EntryKind.SLASH_COMMAND));
            trimLocked(); cachedSortedSnapshot = null; return persistLocked(ctx, true);
        }
    }

    public static boolean forgetToken(Context ctx, String rawToken) {
        if (rawToken == null || !isCredentialStorageAvailable(ctx)) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            if (cachedEntries.remove(rawToken.trim().toLowerCase(Locale.US)) == null) return false;
            cachedSortedSnapshot = null; persistLocked(ctx, false); return true;
        }
    }

    public static void clearAll(Context ctx) {
        if (isCredentialStorageAvailable(ctx)) synchronized (LOCK) { resetCacheLocked(ctx, Collections.emptyList()); persistLocked(ctx, false); }
    }

    public static boolean replaceEntries(Context ctx, List<Entry> entries) {
        if (!isCredentialStorageAvailable(ctx)) return false;
        synchronized (LOCK) {
            resetCacheLocked(ctx, null);
            if (entries != null) for (Entry e : entries) {
                if (e == null || e.token == null) continue;
                String tok = e.token.trim();
                if (isValidStoredToken(tok, true)) cachedEntries.put(tok.toLowerCase(Locale.US), new Entry(tok, e.count, e.lastUsedMs, e.pinned, sanitizeExpansion(e.expansion), e.kind));
            }
            trimLocked(); return persistLocked(ctx, true);
        }
    }

    private static void resetCacheLocked(Context ctx, List<Entry> snapshot) {
        cachedEntries = new LinkedHashMap<>(); cachedSortedSnapshot = snapshot;
        cacheLoaded = true; cachedPrefs = preferencesCredentialOnlyOrNull(ctx); cacheLoadedFromFallbackDe = false;
    }

    static void resetCacheForTesting() { synchronized (LOCK) { cachedEntries = null; cachedSortedSnapshot = null; cachedPrefs = null; cacheLoaded = cacheLoadedFromFallbackDe = false; } }

    public static String serializeEntries(List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(entries.size() * 24);
        for (Entry e : entries) {
            if (e == null || e.token == null) continue;
            boolean nonDefKind = e.isAtToken() && e.kind != null && e.kind != EntryKind.AUTO && e.kind != inferKind(e.token);
            boolean hasExp = e.expansion != null && !e.expansion.isEmpty();
            sb.append(e.token).append('\t').append(e.count).append('\t').append(e.lastUsedMs);
            if (e.pinned || hasExp || nonDefKind) {
                sb.append('\t').append(e.pinned ? '1' : '0');
                if (hasExp || nonDefKind) {
                    sb.append('\t').append(hasExp ? escapeTabText(e.expansion) : "");
                    if (nonDefKind) sb.append('\t').append(e.kind.name());
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Entry> deserializeEntries(String serialized) {
        if (isBlank(serialized)) return Collections.emptyList();
        List<Entry> out = new ArrayList<>();
        for (String rawLine : serialized.split("\n")) {
            if (rawLine == null) continue;
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
            if (line.trim().isEmpty()) continue;
            String[] p = line.split("\t", -1); String tok = p[0].trim(); int count = 1; long ts = 0L;
            try { if (p.length >= 2 && !p[1].trim().isEmpty()) count = Integer.parseInt(p[1].trim()); if (p.length >= 3 && !p[2].trim().isEmpty()) ts = Long.parseLong(p[2].trim()); } catch (NumberFormatException ignored) {}
            boolean pinned = p.length >= 4 && "1".equals(p[3].trim());
            String exp = (p.length >= 5 && !p[4].isEmpty()) ? unescapeTabText(p[4], MAX_EXPANSION_LENGTH) : null;
            EntryKind kind = inferKind(tok);
            if (p.length >= 6 && !p[5].trim().isEmpty()) try { kind = EntryKind.valueOf(p[5].trim()); } catch (IllegalArgumentException ignored) {}
            if (isValidStoredToken(tok, true)) out.add(new Entry(tok, count, ts, pinned, exp, kind));
        }
        return out;
    }

    static boolean isCredentialStorageAvailable(Context ctx) { return ctx == null || preferencesCredentialOnlyOrNull(ctx) != null; }

    private static void ensureLoadedLocked(Context ctx) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(ctx);
        boolean ceAvail = ctx == null || prefs != null;
        if (cacheLoaded && cachedEntries != null && ((ctx == null && cachedPrefs == null)
                || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs) || (ctx != null && prefs == null && cacheLoadedFromFallbackDe))) return;
        cachedEntries = new LinkedHashMap<>(); cachedSortedSnapshot = null; cacheLoaded = true;
        cachedPrefs = prefs; cacheLoadedFromFallbackDe = !ceAvail;
        if (prefs != null) try { for (Entry e : deserializeEntries(prefs.getString(PREF_KEY_ENTRIES_JSON, ""))) cachedEntries.put(e.token.toLowerCase(Locale.US), e); } catch (Throwable ignored) {}
    }

    private static int countPinnedLocked() { int n = 0; for (Entry e : cachedEntries.values()) if (e != null && e.pinned) n++; return n; }

    private static void trimLocked() {
        if (cachedEntries.size() <= MAX_ENTRIES) return;
        List<Entry> pinned = new ArrayList<>(), unpinned = new ArrayList<>();
        for (Entry e : cachedEntries.values()) if (e != null) (e.pinned ? pinned : unpinned).add(e);
        Collections.sort(pinned, COUNT_THEN_RECENCY);
        int prot = Math.min(MAX_PINNED, pinned.size());
        if (pinned.size() > prot) unpinned.addAll(pinned.subList(prot, pinned.size()));
        Collections.sort(unpinned, COUNT_THEN_RECENCY);
        cachedEntries.clear();
        for (int i = 0; i < prot; i++) cachedEntries.put(pinned.get(i).token.toLowerCase(Locale.US), pinned.get(i));
        for (int i = 0, lim = Math.min(MAX_ENTRIES - cachedEntries.size(), unpinned.size()); i < lim; i++) {
            Entry e = unpinned.get(i); cachedEntries.put(e.token.toLowerCase(Locale.US), e);
        }
    }

    private static boolean persistLocked(Context ctx, boolean syncCommit) {
        if (ctx == null) return true;
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(ctx);
        if (prefs == null) return false;
        try {
            String raw = serializeEntries(new ArrayList<>(cachedEntries.values()));
            if (syncCommit) return commitEdit(prefs, ed -> ed.putString(PREF_KEY_ENTRIES_JSON, raw), null);
            prefs.edit().putString(PREF_KEY_ENTRIES_JSON, raw).apply(); PREFS_BUCKET.invalidateKey(PREF_KEY_ENTRIES_JSON); return true;
        } catch (Throwable ignored) { return false; }
    }

    private static EntryKind inferKind(String tok) {
        if (tok == null || tok.isEmpty()) return EntryKind.AUTO;
        return switch (tok.charAt(0)) {
            case '/' -> EntryKind.SLASH_COMMAND; case '#' -> EntryKind.HASHTAG;
            case '@' -> (isValidAtToken(tok, true) && hasKnownEmailTld(tok)) ? EntryKind.EMAIL_DOMAIN : EntryKind.AT_MENTION;
            default -> isValidFullEmail(tok) ? EntryKind.FULL_EMAIL : EntryKind.NUMERIC_OR_ID;
        };
    }

    private static EntryKind resolveRecordedKind(String tok, Entry ex, EntryKind explicit) {
        if (explicit == EntryKind.EMAIL_DOMAIN) return EntryKind.EMAIL_DOMAIN;
        if (ex != null && ex.kind != null && ex.kind != EntryKind.AUTO) return ex.kind;
        return (explicit != null && explicit != EntryKind.AUTO) ? explicit : inferKind(tok);
    }

    private static boolean hasKnownEmailTld(String atDomain) {
        if (atDomain == null || !atDomain.startsWith("@")) return false;
        int dot = atDomain.lastIndexOf('.');
        return dot > 1 && dot < atDomain.length() - 2 && KNOWN_EMAIL_TLDS.contains(atDomain.substring(dot + 1).toLowerCase(Locale.US));
    }

    static String escapeTabText(String s) { return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", ""); }

    static String unescapeTabText(String raw, int maxLen) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) { char next = raw.charAt(++i); sb.append(next == 'n' ? '\n' : (next == 't' ? '\t' : next)); }
            else sb.append(c);
        }
        String t = sb.toString().trim();
        return (t.isEmpty() || t.length() > maxLen) ? null : t;
    }

    private static String sanitizeExpansion(String raw) { String t = trimOrEmpty(raw); return (t.isEmpty() || t.length() > MAX_EXPANSION_LENGTH) ? null : t; }
    private static void addIfAbsent(List<String> out, String v) { if (!isBlank(v) && !out.contains(v)) out.add(v); }
    private static int skipUrlRun(CharSequence t, int from) { int j = from; while (j < t.length() && !Character.isWhitespace(t.charAt(j)) && ")]}>\"',;".indexOf(t.charAt(j)) < 0) j++; return j; }

    private static boolean isInsideUrlOrBasicAuth(CharSequence text, int tokenStart) {
        if (text == null || tokenStart <= 0) return false;
        char prev = text.charAt(tokenStart - 1);
        if (prev == '/' || (prev == ':' && tokenStart >= 2 && !Character.isWhitespace(text.charAt(tokenStart - 2)))) return true;
        int runStart = tokenStart, limit = Math.max(0, tokenStart - 128);
        while (runStart > limit && !Character.isWhitespace(text.charAt(runStart - 1)) && "([{<\"',;".indexOf(text.charAt(runStart - 1)) < 0) runStart--;
        for (int i = runStart; i < tokenStart; i++) if (text.charAt(i) == '/' || (text.charAt(i) == ':' && i > runStart)) return true;
        return false;
    }

    private static int trimTrailingStrip(CharSequence t, int minEnd, int end) {
        int e = end; while (e > minEnd && (t.charAt(e - 1) == '.' || t.charAt(e - 1) == '-' || t.charAt(e - 1) == '_')) e--; return e;
    }

    private static boolean isValidStoredToken(String tok, boolean manual) {
        return isValidLearnedToken(tok, false) || isValidLearnedToken(tok, true) || (manual && isValidDigitId(tok, 4, 2, false));
    }

    private static boolean isValidLearnedToken(String tok, boolean requireDom) {
        if (tok == null || tok.length() < 2 || tok.length() > MAX_TOKEN_LENGTH) return false;
        char c0 = tok.charAt(0);
        if (c0 == '@') return isValidAtToken(tok, requireDom);
        if (requireDom) return false;
        if (c0 == '/') return isValidSlashCommand(tok);
        if (c0 == '#') return isValidHashtag(tok);
        return isValidFullEmail(tok) || isValidAutoLearnedDigitId(tok) || isValidManualNumericToken(tok);
    }

    static boolean isValidSlashCommand(String tok) {
        if (tok == null || tok.length() < 2 || tok.length() > MAX_TOKEN_LENGTH || tok.charAt(0) != '/') return false;
        char f = tok.charAt(1), l = tok.charAt(tok.length() - 1);
        if (!isAlphaNum(f) || l == '.' || l == '-') return false;
        boolean hasL = isAsciiLetter(f);
        for (int i = 2; i < tok.length(); i++) { char c = tok.charAt(i); if (!isTokenBodyChar(c)) return false; if (isAsciiLetter(c)) hasL = true; }
        return hasL;
    }

    static boolean isValidHashtag(String tok) {
        if (tok == null || tok.length() < 2 || tok.length() > MAX_TOKEN_LENGTH || tok.charAt(0) != '#' || !isHashtagStartChar(tok.charAt(1))) return false;
        boolean hasL = false, allHex = true, hasDig = false;
        for (int i = 1; i < tok.length(); i++) {
            char c = tok.charAt(i);
            if (!isHashtagBodyChar(c)) return false;
            if (isAsciiLetter(c) || isBengaliLetter(c)) hasL = true;
            if (isDigit(c)) hasDig = true; else if (!isHexLetter(c)) allHex = false;
        }
        return hasL && !((tok.length() == 7 || tok.length() == 9) && allHex && hasDig);
    }

    private static boolean isSlashTerminatorChar(char c) { return Character.isWhitespace(c) || ")]}>,;!?\"'\u0964\u2013\u2014\u2018\u2019\u201c\u201d".indexOf(c) >= 0; }

    static boolean isValidAtToken(String tok, boolean requireDom) {
        if (tok == null || tok.length() < 2 || tok.length() > MAX_TOKEN_LENGTH || tok.charAt(0) != '@') return false;
        if (requireDom) return isValidEmailDomainLabels(tok);
        char f = tok.charAt(1);
        if (!isAlphaNum(f) && f != '_') return false;
        boolean hasL = isAsciiLetter(f);
        for (int i = 1; i < tok.length(); i++) { char c = tok.charAt(i); if (!isTokenBodyChar(c)) return false; if (isAsciiLetter(c)) hasL = true; }
        return hasL;
    }

    private static boolean isValidEmailDomainLabels(String tok) {
        int len = tok.length(), labels = 0, start = 1; boolean hasL = false;
        for (int i = 1; i <= len; i++) {
            if (i < len && tok.charAt(i) != '.') continue;
            int lblLen = i - start;
            if (lblLen < 1 || lblLen > 63 || tok.charAt(start) == '-' || tok.charAt(i - 1) == '-') return false;
            for (int k = start; k < i; k++) {
                char c = tok.charAt(k);
                if (i == len ? !isAsciiLetter(c) : (!isAlphaNum(c) && c != '-')) return false;
                if (i < len && isAsciiLetter(c)) hasL = true;
            }
            if (i == len && lblLen < 2) return false;
            labels++; start = i + 1;
        }
        return labels >= 2 && (hasL || len >= 5);
    }

    static boolean isValidFullEmail(String tok) {
        if (tok == null || tok.length() < 6 || tok.length() > MAX_TOKEN_LENGTH) return false;
        int at = tok.indexOf('@');
        if (at <= 0 || at != tok.lastIndexOf('@') || at >= tok.length() - 4 || !isAlphaNum(tok.charAt(0)) || !isAlphaNum(tok.charAt(at - 1))) return false;
        boolean hasL = false;
        for (int i = 0; i < at; i++) { char c = tok.charAt(i); if (!isEmailLocalChar(c)) return false; if (isAsciiLetter(c)) hasL = true; }
        return isValidAtToken(tok.substring(at), true) && (hasL || at >= 2);
    }

    static boolean isValidAutoLearnedDigitId(String tok) { return isValidDigitId(tok, 5, 3, true); }
    private static boolean isValidManualDigitId(String tok) { return isValidDigitId(tok, 4, 2, false); }

    private static boolean isValidDigitId(String tok, int minLen, int minLetters, boolean strictAuto) {
        if (tok == null || tok.length() < minLen || tok.length() > MAX_TOKEN_LENGTH || !isDigit(tok.charAt(0))) return false;
        if (strictAuto && tok.charAt(0) == '0' && (tok.charAt(1) == 'x' || tok.charAt(1) == 'X')) return false;
        int letters = 0, digits = 0, run = 0, maxRun = 0, firstL = -1;
        boolean hasLower = false, hasNonHex = false;
        for (int i = 0; i < tok.length(); i++) {
            char c = tok.charAt(i);
            if (!isEmailLocalChar(c)) return false;
            if (isAsciiLetter(c)) {
                letters++; if (++run > maxRun) maxRun = run; if (firstL < 0) firstL = i;
                if (c >= 'a' && c <= 'z') hasLower = true; if (!isHexLetter(c)) hasNonHex = true;
            } else { run = 0; if (isDigit(c)) digits++; }
        }
        return letters >= minLetters && (!strictAuto || (maxRun >= 3 && letters >= digits && hasLower && hasNonHex))
                && (firstL <= 0 || !UNIT_SUFFIXES.contains(tok.substring(firstL).toLowerCase(Locale.US)));
    }

    static boolean isValidManualNumericToken(String tok) { return parseManualPhone(tok, false) != null; }
    static String normalizeManualNumericToken(String raw) { return parseManualPhone(raw, true); }

    private static String parseManualPhone(String raw, boolean normalizeSpaces) {
        if (raw == null) return null;
        String t = normalizeSpaces ? raw.trim() : raw;
        if (t.length() < 7 || t.length() > (normalizeSpaces ? 24 : 20)) return null;
        char first = t.charAt(0);
        if ((!isDigit(first) && first != '+') || (first == '+' && !isDigit(t.charAt(1))) || !isDigit(t.charAt(t.length() - 1))) return null;
        StringBuilder sb = normalizeSpaces ? new StringBuilder(t.length()) : null;
        int digits = 0; boolean prevSep = false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (isDigit(c)) { digits++; prevSep = false; if (sb != null) sb.append(c); }
            else if (i == 0 && c == '+') { prevSep = false; if (sb != null) sb.append(c); }
            else if (c == '-' || c == '.' || (normalizeSpaces && c == ' ')) { if (c != ' ' && prevSep) return null; prevSep = c != ' '; }
            else return null;
        }
        return (digits >= 7 && digits <= 15) ? (normalizeSpaces ? parseManualPhone(sb.toString(), false) : t) : null;
    }

    private static boolean isAllDigits(String s, int from) { if (from >= s.length()) return false; for (int i = from; i < s.length(); i++) if (!isDigit(s.charAt(i))) return false; return true; }
    private static boolean looksLikePhoneContinuation(String s) {
        if (s == null || s.isEmpty() || !isDigit(s.charAt(0)) || !isDigit(s.charAt(s.length() - 1))) return false;
        for (int i = 0; i < s.length(); i++) if (!isDigit(s.charAt(i)) && s.charAt(i) != '-' && s.charAt(i) != '.') return false;
        return true;
    }
    private static int countDigits(String s) { int d = 0; for (int i = 0; i < s.length(); i++) if (isDigit(s.charAt(i))) d++; return d; }
    private static boolean isTokenBodyChar(char c) { return isAlphaNum(c) || c == '_' || c == '-' || c == '.'; }
    private static boolean isEmailLocalChar(char c) { return isAlphaNum(c) || c == '.' || c == '_' || c == '+' || c == '-'; }
    private static boolean isHashtagStartChar(char c) { return isAlphaNum(c) || c == '_' || isBengaliLetter(c) || (c >= '\u09E6' && c <= '\u09EF'); }
    private static boolean isHashtagBodyChar(char c) { return isAlphaNum(c) || c == '_' || (c >= '\u0980' && c <= '\u09FF') || c == '\u200C' || c == '\u200D'; }
    private static boolean isBengaliLetter(char c) { return c >= '\u0980' && c <= '\u09FF' && Character.isLetter(c); }
    private static boolean isTokenBoundaryChar(char c) { return Character.isWhitespace(c) || "()[]{}<>\"',;:|\u0964\u2013\u2014\u2018\u2019\u201c\u201d".indexOf(c) >= 0; }
    private static boolean containsDigit(String s) { for (int i = 0; i < s.length(); i++) if (isDigit(s.charAt(i))) return true; return false; }
    private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private static boolean isAsciiLetter(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
    private static boolean isHexLetter(char c) { return (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'); }
    private static boolean isAlphaNum(char c) { return isAsciiLetter(c) || isDigit(c); }
}
