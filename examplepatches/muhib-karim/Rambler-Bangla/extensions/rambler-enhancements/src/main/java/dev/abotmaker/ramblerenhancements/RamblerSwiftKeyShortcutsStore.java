/*
 * Rambler Bangla - SwiftKey-style custom text expansion shortcuts store.
 *
 * Maps short triggers (including symbols or numbers like "!email", "@@", "addr", "ph")
 * to full phrases/emails/addresses surfaced directly on Gboard's native suggestion strip.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * On-device store for SwiftKey Mode custom text-expansion shortcuts.
 */
public final class RamblerSwiftKeyShortcutsStore {
    public static final String PREF_KEY_SWIFTKEY_ENABLED = "pref_rambler_swiftkey_mode_enabled";
    public static final String PREF_KEY_SHORTCUTS_ENABLED = "pref_rambler_swiftkey_shortcuts_enabled";
    public static final String PREF_KEY_SHORTCUTS_DATA = "pref_rambler_swiftkey_shortcuts_v1";
    public static final boolean DEFAULT_SWIFTKEY_ENABLED = false;
    public static final boolean DEFAULT_SHORTCUTS_ENABLED = false;
    public static final int MAX_SHORTCUTS = 100;
    public static final int MAX_TRIGGER_LENGTH = 32;
    public static final int MAX_EXPANSION_LENGTH = 512;

    public static final class Shortcut {
        public final String trigger;
        public final String expansion;
        public final boolean pinned;
        final String lowerTrigger;

        public Shortcut(String trigger, String expansion) {
            this(trigger, expansion, false);
        }

        public Shortcut(String trigger, String expansion, boolean pinned) {
            this.trigger = trigger;
            this.expansion = expansion;
            this.pinned = pinned;
            this.lowerTrigger = trigger == null ? null : trigger.toLowerCase(Locale.US);
        }
    }

    public static final class ActiveMatch {
        public final String triggerPrefix;
        public final int deleteCount;
        public final List<Shortcut> matches;

        public ActiveMatch(String triggerPrefix, int deleteCount, List<Shortcut> matches) {
            this.triggerPrefix = triggerPrefix;
            this.deleteCount = deleteCount;
            this.matches = matches;
        }
    }

    private static final Object LOCK = new Object();
    private static Map<String, Shortcut> cachedShortcuts;
    private static volatile List<Shortcut> cachedSnapshot;
    private static boolean cacheLoaded;
    private static SharedPreferences cachedPrefs;
    private static boolean cacheLoadedFromFallbackDe;

    private RamblerSwiftKeyShortcutsStore() {
    }

    public static boolean isActive(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.getBoolean(PREF_KEY_SWIFTKEY_ENABLED, DEFAULT_SWIFTKEY_ENABLED)
                    && prefs.getBoolean(PREF_KEY_SHORTCUTS_ENABLED, DEFAULT_SHORTCUTS_ENABLED);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<Shortcut> readShortcuts(Context context) {
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            List<Shortcut> snapshot = cachedSnapshot;
            if (snapshot == null) {
                if (cachedShortcuts.isEmpty()) {
                    snapshot = Collections.emptyList();
                } else {
                    snapshot = Collections.unmodifiableList(
                            new ArrayList<Shortcut>(cachedShortcuts.values()));
                }
                cachedSnapshot = snapshot;
            }
            return snapshot;
        }
    }

    public static int countShortcuts(Context context) {
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            return cachedShortcuts.size();
        }
    }

    /** Short summary of up to {@code maxItems} saved shortcuts for the Settings page. */
    public static String readShortcutsPreview(Context context, int maxItems) {
        List<Shortcut> all = readShortcuts(context);
        if (all.isEmpty() || maxItems <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(all.size(), maxItems);
        for (int i = 0; i < limit; i++) {
            Shortcut s = all.get(i);
            if (s == null || s.trigger == null || s.expansion == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            String expansion = s.expansion.length() > 24
                    ? s.expansion.substring(0, 23) + "\u2026" : s.expansion;
            sb.append(s.trigger).append(" \u2192 ").append(expansion);
        }
        return sb.toString();
    }

    public static boolean putShortcut(Context context, String rawTrigger, String rawExpansion) {
        return putShortcutInternal(context, rawTrigger, rawExpansion, null);
    }

    public static boolean putShortcut(
            Context context, String rawTrigger, String rawExpansion, boolean pinned) {
        return putShortcutInternal(context, rawTrigger, rawExpansion, Boolean.valueOf(pinned));
    }

    private static boolean putShortcutInternal(
            Context context, String rawTrigger, String rawExpansion, Boolean explicitPinned) {
        if (!isCredentialStorageAvailable(context)) {
            return false;
        }
        String trigger = sanitizeTrigger(rawTrigger);
        String expansion = sanitizeExpansion(rawExpansion);
        if (trigger == null || expansion == null) {
            return false;
        }
        String key = trigger.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Shortcut existing = cachedShortcuts.get(key);
            if (existing == null && cachedShortcuts.size() >= MAX_SHORTCUTS) {
                return false;
            }
            boolean pinned = explicitPinned != null
                    ? explicitPinned.booleanValue()
                    : (existing != null && existing.pinned);
            cachedShortcuts.put(key, new Shortcut(trigger, expansion, pinned));
            cachedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static boolean setPinned(Context context, String rawTrigger, boolean pinned) {
        if (rawTrigger == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String key = rawTrigger.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Shortcut existing = cachedShortcuts.get(key);
            if (existing == null) {
                return false;
            }
            cachedShortcuts.put(key, new Shortcut(existing.trigger, existing.expansion, pinned));
            cachedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    /**
     * Parses user-entered shortcut lines in {@code trigger = expansion} or {@code trigger -> expansion}
     * format (one per line, or semicolon-separated).
     */
    public static int addFromFormattedInput(Context context, String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return 0;
        }
        int added = 0;
        String[] lines = rawInput.split("[\\r\\n]+");
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            for (String entry : splitSemicolonEntries(line)) {
                String trimmed = entry.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String trigger = null;
                String expansion = null;
                int arrow = trimmed.indexOf("->");
                int eq = trimmed.indexOf('=');
                if (arrow > 0 && (eq < 0 || arrow < eq)) {
                    trigger = trimmed.substring(0, arrow).trim();
                    expansion = trimmed.substring(arrow + 2).trim();
                } else if (eq > 0) {
                    trigger = trimmed.substring(0, eq).trim();
                    expansion = trimmed.substring(eq + 1).trim();
                }
                if (trigger != null && expansion != null && putShortcut(context, trigger, expansion)) {
                    added++;
                }
            }
        }
        return added;
    }

    private static List<String> splitSemicolonEntries(String line) {
        String[] rawParts = line.split(";");
        List<String> entries = new ArrayList<String>(rawParts.length);
        for (String part : rawParts) {
            String trimmed = part == null ? "" : part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (!entries.isEmpty() && !hasAssignmentSeparator(trimmed)) {
                int last = entries.size() - 1;
                entries.set(last, entries.get(last) + ";" + part);
            } else {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private static boolean hasAssignmentSeparator(String s) {
        return s.indexOf("->") > 0 || s.indexOf('=') > 0;
    }

    public static boolean removeShortcut(Context context, String rawTrigger) {
        if (rawTrigger == null || !isCredentialStorageAvailable(context)) {
            return false;
        }
        String key = rawTrigger.trim().toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            if (cachedShortcuts.remove(key) == null) {
                return false;
            }
            cachedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static void clearAll(Context context) {
        if (!isCredentialStorageAvailable(context)) {
            return;
        }
        synchronized (LOCK) {
            cachedShortcuts = new LinkedHashMap<String, Shortcut>();
            cachedSnapshot = Collections.emptyList();
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            persistLocked(context, false);
        }
    }

    /** Replaces all stored shortcuts in a single synchronous commit. */
    public static boolean replaceShortcuts(Context context, List<Shortcut> shortcuts) {
        if (!isCredentialStorageAvailable(context)) {
            return false;
        }
        synchronized (LOCK) {
            cachedShortcuts = new LinkedHashMap<String, Shortcut>();
            cachedSnapshot = null;
            cacheLoaded = true;
            cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            cacheLoadedFromFallbackDe = false;
            if (shortcuts != null) {
                for (Shortcut s : shortcuts) {
                    if (s == null) {
                        continue;
                    }
                    String trigger = sanitizeTrigger(s.trigger);
                    String expansion = sanitizeExpansion(s.expansion);
                    if (trigger == null || expansion == null) {
                        continue;
                    }
                    String key = trigger.toLowerCase(Locale.US);
                    if (!cachedShortcuts.containsKey(key)
                            && cachedShortcuts.size() >= MAX_SHORTCUTS) {
                        break;
                    }
                    cachedShortcuts.put(key, new Shortcut(trigger, expansion, s.pinned));
                }
            }
            return persistLocked(context, true);
        }
    }

    static void resetCacheForTesting() {
        synchronized (LOCK) {
            cachedShortcuts = null;
            cachedSnapshot = null;
            cacheLoaded = false;
            cachedPrefs = null;
            cacheLoadedFromFallbackDe = false;
        }
    }

    public static ActiveMatch matchBeforeCursor(
            Context context, CharSequence textBeforeCursor, int maxResults) {
        if (context == null || !isActive(context)) {
            return null;
        }
        return matchBeforeCursor(readShortcuts(context), textBeforeCursor, maxResults);
    }

    public static ActiveMatch matchBeforeCursor(
            List<Shortcut> shortcuts, CharSequence textBeforeCursor, int maxResults) {
        if (shortcuts == null || shortcuts.isEmpty()
                || textBeforeCursor == null || textBeforeCursor.length() == 0 || maxResults <= 0) {
            return null;
        }
        int end = textBeforeCursor.length();
        if (Character.isWhitespace(textBeforeCursor.charAt(end - 1))) {
            return null;
        }

        // Find the start of the whitespace-delimited token without falsely slicing >32-char tokens.
        int wsStart = end;
        int wsScanFloor = Math.max(0, end - (MAX_TRIGGER_LENGTH + 1));
        while (wsStart > wsScanFloor && !Character.isWhitespace(textBeforeCursor.charAt(wsStart - 1))) {
            wsStart--;
        }
        boolean wsTokenWithinLimit = (end - wsStart) <= MAX_TRIGGER_LENGTH
                && (wsStart == 0 || Character.isWhitespace(textBeforeCursor.charAt(wsStart - 1)));

        // 1. Try the full whitespace-delimited token first (preserves symbol triggers like "!email", "@@", ";em").
        if (wsTokenWithinLimit && wsStart < end) {
            String fullToken = textBeforeCursor.subSequence(wsStart, end).toString();
            ActiveMatch match = matchTokenAgainstShortcuts(shortcuts, fullToken, maxResults);
            if (match != null) {
                return match;
            }
        }

        // 2. Break on punctuation/bracket boundaries within the last MAX_TRIGGER_LENGTH chars
        //    (e.g. "(!email", "(addr", "hello,addr", "আমার।addr"), never matching mid-token on >32-char runs.
        int searchFloor = Math.max(wsStart, end - MAX_TRIGGER_LENGTH - 1);
        int punctStart = -1;
        int bangStart = -1;
        for (int i = end - 1; i >= searchFloor; i--) {
            char c = textBeforeCursor.charAt(i);
            if (isPunctuationBoundary(c)) {
                punctStart = i + 1;
                break;
            }
            if (c == '!' && bangStart < 0 && i + 1 < end) {
                bangStart = i + 1;
            }
        }
        if (punctStart > 0 && punctStart < end && (end - punctStart) <= MAX_TRIGGER_LENGTH) {
            String sub = textBeforeCursor.subSequence(punctStart, end).toString();
            ActiveMatch match = matchTokenAgainstShortcuts(shortcuts, sub, maxResults);
            if (match != null) {
                return match;
            }
        }
        if (bangStart > 0 && bangStart < end && bangStart != punctStart
                && (end - bangStart) <= MAX_TRIGGER_LENGTH) {
            String sub = textBeforeCursor.subSequence(bangStart, end).toString();
            ActiveMatch match = matchTokenAgainstShortcuts(shortcuts, sub, maxResults);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static ActiveMatch matchTokenAgainstShortcuts(
            List<Shortcut> shortcuts, String token, int maxResults) {
        if (token == null || token.isEmpty() || token.length() > MAX_TRIGGER_LENGTH) {
            return null;
        }
        String lowerToken = token.toLowerCase(Locale.US);
        int tokenLen = lowerToken.length();
        List<Shortcut> exactPinned = null;
        List<Shortcut> exactUnpinned = null;
        List<Shortcut> prefixPinned = null;
        List<Shortcut> prefixUnpinned = null;
        int total = 0;
        for (int i = 0, n = shortcuts.size(); i < n; i++) {
            Shortcut s = shortcuts.get(i);
            if (s == null || s.trigger == null || s.expansion == null) {
                continue;
            }
            String lowerTrig = s.lowerTrigger != null
                    ? s.lowerTrigger
                    : s.trigger.toLowerCase(Locale.US);
            if (lowerTrig.equals(lowerToken)) {
                if (s.pinned) {
                    if (exactPinned == null) {
                        exactPinned = new ArrayList<Shortcut>(2);
                    }
                    exactPinned.add(s);
                } else {
                    if (exactUnpinned == null) {
                        exactUnpinned = new ArrayList<Shortcut>(2);
                    }
                    exactUnpinned.add(s);
                }
                total++;
            } else if (tokenLen >= 2 && lowerTrig.startsWith(lowerToken)) {
                if (s.pinned) {
                    if (prefixPinned == null) {
                        prefixPinned = new ArrayList<Shortcut>(4);
                    }
                    prefixPinned.add(s);
                } else {
                    if (prefixUnpinned == null) {
                        prefixUnpinned = new ArrayList<Shortcut>(4);
                    }
                    prefixUnpinned.add(s);
                }
                total++;
            }
        }
        if (total == 0) {
            return null;
        }
        List<Shortcut> combined = new ArrayList<Shortcut>(Math.min(maxResults, total));
        if (exactPinned != null) {
            appendUpTo(combined, exactPinned, maxResults);
        }
        if (exactUnpinned != null) {
            appendUpTo(combined, exactUnpinned, maxResults);
        }
        if (prefixPinned != null) {
            appendUpTo(combined, prefixPinned, maxResults);
        }
        if (prefixUnpinned != null) {
            appendUpTo(combined, prefixUnpinned, maxResults);
        }
        return new ActiveMatch(token, token.length(), combined);
    }

    private static void appendUpTo(List<Shortcut> dest, List<Shortcut> src, int limit) {
        for (Shortcut s : src) {
            if (dest.size() >= limit) {
                return;
            }
            dest.add(s);
        }
    }

    private static boolean isPunctuationBoundary(char ch) {
        return ch == '(' || ch == ')' || ch == '[' || ch == ']'
                || ch == '{' || ch == '}' || ch == '<' || ch == '>'
                || ch == '"' || ch == '\'' || ch == ',' || ch == ';'
                || ch == ':' || ch == '.' || ch == '?'
                || ch == '\u0964' || ch == '\u2013' || ch == '\u2014'
                || ch == '\u2018' || ch == '\u2019' || ch == '\u201c' || ch == '\u201d';
    }

    public static String serialize(List<Shortcut> shortcuts) {
        if (shortcuts == null || shortcuts.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(shortcuts.size() * 32);
        for (Shortcut s : shortcuts) {
            if (s == null || s.trigger == null || s.expansion == null) {
                continue;
            }
            String escaped = s.expansion
                    .replace("\\", "\\\\")
                    .replace("\t", "\\t")
                    .replace("\n", "\\n")
                    .replace("\r", "");
            sb.append(s.trigger).append('\t').append(escaped);
            if (s.pinned) {
                sb.append('\t').append('1');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Shortcut> deserialize(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Shortcut> out = new ArrayList<Shortcut>();
        for (String rawLine : serialized.split("\n")) {
            if (rawLine == null || rawLine.isEmpty()) {
                continue;
            }
            String line = rawLine.endsWith("\r")
                    ? rawLine.substring(0, rawLine.length() - 1)
                    : rawLine;
            String[] parts = line.split("\t", -1);
            if (parts.length < 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
                continue;
            }
            String trigger = sanitizeTrigger(parts[0]);
            String expansion = unescape(parts[1]);
            boolean pinned = parts.length >= 3 && "1".equals(parts[2].trim());
            if (trigger != null && expansion != null && !expansion.isEmpty()) {
                out.add(new Shortcut(trigger, expansion, pinned));
            }
        }
        return out;
    }

    private static String unescape(String raw) {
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

    static String sanitizeTrigger(String raw) {
        if (raw == null) {
            return null;
        }
        String t = raw.trim();
        if (t.isEmpty() || t.length() > MAX_TRIGGER_LENGTH) {
            return null;
        }
        for (int i = 0; i < t.length(); i++) {
            if (Character.isWhitespace(t.charAt(i))) {
                return null;
            }
        }
        return t;
    }

    static String sanitizeExpansion(String raw) {
        if (raw == null) {
            return null;
        }
        String e = raw.trim();
        if (e.isEmpty() || e.length() > MAX_EXPANSION_LENGTH) {
            return null;
        }
        return e;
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
        if (cacheLoaded && cachedShortcuts != null
                && ((context == null && cachedPrefs == null)
                        || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs)
                        || (context != null && prefs == null && cacheLoadedFromFallbackDe))) {
            return;
        }
        cachedShortcuts = new LinkedHashMap<String, Shortcut>();
        cachedSnapshot = null;
        cacheLoaded = true;
        cachedPrefs = prefs;
        cacheLoadedFromFallbackDe = !ceAvailable;
        if (prefs != null) {
            try {
                String data = prefs.getString(PREF_KEY_SHORTCUTS_DATA, "");
                for (Shortcut s : deserialize(data)) {
                    cachedShortcuts.put(s.trigger.toLowerCase(Locale.US), s);
                }
            } catch (Throwable ignored) {
                // Fail-safe empty store.
            }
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
            SharedPreferences.Editor ed = prefs.edit().putString(
                    PREF_KEY_SHORTCUTS_DATA,
                    serialize(new ArrayList<Shortcut>(cachedShortcuts.values())));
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
}
