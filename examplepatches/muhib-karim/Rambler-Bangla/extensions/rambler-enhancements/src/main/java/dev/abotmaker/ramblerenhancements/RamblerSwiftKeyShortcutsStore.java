/*
 * Rambler Bangla - SwiftKey-style custom text expansion shortcuts store.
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

/** On-device store for SwiftKey Mode custom text-expansion shortcuts. */
public final class RamblerSwiftKeyShortcutsStore {
    public static final String PREF_KEY_SWIFTKEY_ENABLED = "pref_rambler_swiftkey_mode_enabled";
    public static final String PREF_KEY_SHORTCUTS_ENABLED = "pref_rambler_swiftkey_shortcuts_enabled";
    public static final String PREF_KEY_SHORTCUTS_DATA = "pref_rambler_swiftkey_shortcuts_v1";
    public static final boolean DEFAULT_SWIFTKEY_ENABLED = false, DEFAULT_SHORTCUTS_ENABLED = false;
    public static final int MAX_SHORTCUTS = 100, MAX_TRIGGER_LENGTH = 32, MAX_EXPANSION_LENGTH = 512;

    private static final String PUNCT_BOUNDARIES =
            "()[]{}<>\"',;:.?\u0964\u2013\u2014\u2018\u2019\u201c\u201d";

    public static final class Shortcut {
        public final String trigger, expansion;
        public final boolean pinned;
        final String lowerTrigger;

        public Shortcut(String trigger, String expansion) { this(trigger, expansion, false); }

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
    private static boolean cacheLoaded, cacheLoadedFromFallbackDe;
    private static SharedPreferences cachedPrefs;

    private RamblerSwiftKeyShortcutsStore() {}

    public static boolean isActive(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) return false;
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
            if (cachedSnapshot == null) {
                cachedSnapshot = cachedShortcuts.isEmpty()
                        ? Collections.emptyList()
                        : Collections.unmodifiableList(new ArrayList<>(cachedShortcuts.values()));
            }
            return cachedSnapshot;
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
        if (all.isEmpty() || maxItems <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0, limit = Math.min(all.size(), maxItems); i < limit; i++) {
            Shortcut s = all.get(i);
            if (s == null || s.trigger == null || s.expansion == null) continue;
            if (sb.length() > 0) sb.append(", ");
            String exp = s.expansion.length() > 24 ? s.expansion.substring(0, 23) + "\u2026" : s.expansion;
            sb.append(s.trigger).append(" \u2192 ").append(exp);
        }
        return sb.toString();
    }

    public static boolean putShortcut(Context context, String rawTrigger, String rawExpansion) {
        return putShortcutInternal(context, rawTrigger, rawExpansion, null);
    }

    public static boolean putShortcut(Context context, String rawTrigger, String rawExpansion, boolean pinned) {
        return putShortcutInternal(context, rawTrigger, rawExpansion, pinned);
    }

    private static boolean putShortcutInternal(
            Context context, String rawTrigger, String rawExpansion, Boolean explicitPinned) {
        if (!isCredentialStorageAvailable(context)) return false;
        String trigger = sanitizeTrigger(rawTrigger), expansion = sanitizeExpansion(rawExpansion);
        if (trigger == null || expansion == null) return false;
        String key = trigger.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Shortcut existing = cachedShortcuts.get(key);
            if (existing == null && cachedShortcuts.size() >= MAX_SHORTCUTS) return false;
            boolean pinned = explicitPinned != null ? explicitPinned : (existing != null && existing.pinned);
            cachedShortcuts.put(key, new Shortcut(trigger, expansion, pinned));
            cachedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static boolean setPinned(Context context, String rawTrigger, boolean pinned) {
        if (rawTrigger == null || !isCredentialStorageAvailable(context)) return false;
        String key = rawTrigger.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            Shortcut existing = cachedShortcuts.get(key);
            if (existing == null) return false;
            cachedShortcuts.put(key, new Shortcut(existing.trigger, existing.expansion, pinned));
            cachedSnapshot = null;
            return persistLocked(context, true);
        }
    }

    /** Parses {@code trigger = expansion} or {@code trigger -> expansion} (newline/semicolon). */
    public static int addFromFormattedInput(Context context, String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) return 0;
        int added = 0;
        for (String line : rawInput.split("[\\r\\n]+")) {
            if (line == null || line.trim().isEmpty()) continue;
            for (String entry : splitSemicolonEntries(line)) {
                String trimmed = entry.trim();
                int arrow = trimmed.indexOf("->"), eq = trimmed.indexOf('=');
                int sep = (arrow > 0 && (eq < 0 || arrow < eq)) ? arrow : eq;
                if (sep > 0 && putShortcut(context,
                        trimmed.substring(0, sep).trim(),
                        trimmed.substring(sep + (sep == arrow ? 2 : 1)).trim())) {
                    added++;
                }
            }
        }
        return added;
    }

    private static List<String> splitSemicolonEntries(String line) {
        String[] rawParts = line.split(";");
        List<String> entries = new ArrayList<>(rawParts.length);
        for (String part : rawParts) {
            String trimmed = part == null ? "" : part.trim();
            if (trimmed.isEmpty()) continue;
            if (!entries.isEmpty() && trimmed.indexOf("->") <= 0 && trimmed.indexOf('=') <= 0) {
                int last = entries.size() - 1;
                entries.set(last, entries.get(last) + ";" + part);
            } else {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    public static boolean removeShortcut(Context context, String rawTrigger) {
        if (rawTrigger == null || !isCredentialStorageAvailable(context)) return false;
        String key = rawTrigger.trim().toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            if (cachedShortcuts.remove(key) == null) return false;
            cachedSnapshot = null;
            persistLocked(context, false);
            return true;
        }
    }

    public static void clearAll(Context context) {
        if (!isCredentialStorageAvailable(context)) return;
        synchronized (LOCK) {
            resetCacheLocked(context, Collections.emptyList());
            persistLocked(context, false);
        }
    }

    /** Replaces all stored shortcuts in a single synchronous commit. */
    public static boolean replaceShortcuts(Context context, List<Shortcut> shortcuts) {
        if (!isCredentialStorageAvailable(context)) return false;
        synchronized (LOCK) {
            resetCacheLocked(context, null);
            if (shortcuts != null) {
                for (Shortcut s : shortcuts) {
                    if (s == null) continue;
                    String trigger = sanitizeTrigger(s.trigger), expansion = sanitizeExpansion(s.expansion);
                    if (trigger == null || expansion == null) continue;
                    String key = trigger.toLowerCase(Locale.US);
                    if (!cachedShortcuts.containsKey(key) && cachedShortcuts.size() >= MAX_SHORTCUTS) break;
                    cachedShortcuts.put(key, new Shortcut(trigger, expansion, s.pinned));
                }
            }
            return persistLocked(context, true);
        }
    }

    private static void resetCacheLocked(Context context, List<Shortcut> snapshot) {
        cachedShortcuts = new LinkedHashMap<>();
        cachedSnapshot = snapshot;
        cacheLoaded = true;
        cachedPrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        cacheLoadedFromFallbackDe = false;
    }

    static void resetCacheForTesting() {
        synchronized (LOCK) {
            cachedShortcuts = null;
            cachedSnapshot = null;
            cachedPrefs = null;
            cacheLoaded = cacheLoadedFromFallbackDe = false;
        }
    }

    public static ActiveMatch matchBeforeCursor(Context context, CharSequence textBeforeCursor, int maxResults) {
        return (context == null || !isActive(context))
                ? null : matchBeforeCursor(readShortcuts(context), textBeforeCursor, maxResults);
    }

    public static ActiveMatch matchBeforeCursor(
            List<Shortcut> shortcuts, CharSequence textBeforeCursor, int maxResults) {
        if (shortcuts == null || shortcuts.isEmpty()
                || textBeforeCursor == null || textBeforeCursor.length() == 0 || maxResults <= 0) {
            return null;
        }
        int end = textBeforeCursor.length();
        if (Character.isWhitespace(textBeforeCursor.charAt(end - 1))) return null;

        int wsStart = end, wsScanFloor = Math.max(0, end - (MAX_TRIGGER_LENGTH + 1));
        while (wsStart > wsScanFloor && !Character.isWhitespace(textBeforeCursor.charAt(wsStart - 1))) wsStart--;
        boolean wsWithinLimit = (end - wsStart) <= MAX_TRIGGER_LENGTH
                && (wsStart == 0 || Character.isWhitespace(textBeforeCursor.charAt(wsStart - 1)));

        // 1. Try the full whitespace-delimited token first (preserves "!email", "@@", ";em").
        if (wsWithinLimit && wsStart < end) {
            ActiveMatch match = matchTokenAgainstShortcuts(
                    shortcuts, textBeforeCursor.subSequence(wsStart, end).toString(), maxResults);
            if (match != null) return match;
        }

        // 2. Break on punctuation/bracket boundaries within the last MAX_TRIGGER_LENGTH chars.
        int searchFloor = Math.max(wsStart, end - MAX_TRIGGER_LENGTH - 1);
        int punctStart = -1, bangStart = -1;
        for (int i = end - 1; i >= searchFloor; i--) {
            char c = textBeforeCursor.charAt(i);
            if (PUNCT_BOUNDARIES.indexOf(c) >= 0) { punctStart = i + 1; break; }
            if (c == '!' && bangStart < 0 && i + 1 < end) bangStart = i + 1;
        }
        ActiveMatch match = matchSlice(shortcuts, textBeforeCursor, punctStart, end, maxResults);
        if (match != null) return match;
        return bangStart != punctStart ? matchSlice(shortcuts, textBeforeCursor, bangStart, end, maxResults) : null;
    }

    private static ActiveMatch matchSlice(
            List<Shortcut> shortcuts, CharSequence text, int start, int end, int maxResults) {
        return (start <= 0 || start >= end || (end - start) > MAX_TRIGGER_LENGTH) ? null
                : matchTokenAgainstShortcuts(shortcuts, text.subSequence(start, end).toString(), maxResults);
    }

    @SuppressWarnings("unchecked")
    private static ActiveMatch matchTokenAgainstShortcuts(List<Shortcut> shortcuts, String token, int maxResults) {
        if (token == null || token.isEmpty() || token.length() > MAX_TRIGGER_LENGTH) return null;
        String lowerToken = token.toLowerCase(Locale.US);
        int tokenLen = lowerToken.length(), total = 0;
        List<Shortcut>[] buckets = null; // 0: exactPinned, 1: exactUnpinned, 2: prefixPinned, 3: prefixUnpinned
        for (int i = 0, n = shortcuts.size(); i < n; i++) {
            Shortcut s = shortcuts.get(i);
            if (s == null || s.trigger == null || s.expansion == null) continue;
            String lowerTrig = s.lowerTrigger != null ? s.lowerTrigger : s.trigger.toLowerCase(Locale.US);
            int slot;
            if (lowerTrig.equals(lowerToken)) slot = s.pinned ? 0 : 1;
            else if (tokenLen >= 2 && lowerTrig.startsWith(lowerToken)) slot = s.pinned ? 2 : 3;
            else continue;
            if (buckets == null) buckets = new List[4];
            if (buckets[slot] == null) buckets[slot] = new ArrayList<>(slot < 2 ? 2 : 4);
            buckets[slot].add(s);
            total++;
        }
        if (total == 0) return null;
        List<Shortcut> combined = new ArrayList<>(Math.min(maxResults, total));
        for (List<Shortcut> bucket : buckets) {
            if (bucket == null) continue;
            for (Shortcut s : bucket) {
                if (combined.size() >= maxResults) return new ActiveMatch(token, token.length(), combined);
                combined.add(s);
            }
        }
        return new ActiveMatch(token, token.length(), combined);
    }

    public static String serialize(List<Shortcut> shortcuts) {
        if (shortcuts == null || shortcuts.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(shortcuts.size() * 32);
        for (Shortcut s : shortcuts) {
            if (s == null || s.trigger == null || s.expansion == null) continue;
            sb.append(s.trigger).append('\t')
                    .append(s.expansion.replace("\\", "\\\\").replace("\t", "\\t")
                            .replace("\n", "\\n").replace("\r", ""));
            if (s.pinned) sb.append("\t1");
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Shortcut> deserialize(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) return Collections.emptyList();
        List<Shortcut> out = new ArrayList<>();
        for (String rawLine : serialized.split("\n")) {
            if (rawLine == null || rawLine.isEmpty()) continue;
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
            String[] parts = line.split("\t", -1);
            if (parts.length < 2 || parts[0].isEmpty() || parts[1].isEmpty()) continue;
            String trigger = sanitizeTrigger(parts[0]), expansion = unescape(parts[1]);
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
                sb.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                sb.append(c);
            }
        }
        return sanitizeExpansion(sb.toString());
    }

    static String sanitizeTrigger(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        if (t.isEmpty() || t.length() > MAX_TRIGGER_LENGTH) return null;
        for (int i = 0; i < t.length(); i++) {
            if (Character.isWhitespace(t.charAt(i))) return null;
        }
        return t;
    }

    static String sanitizeExpansion(String raw) {
        if (raw == null) return null;
        String e = raw.trim();
        return (e.isEmpty() || e.length() > MAX_EXPANSION_LENGTH) ? null : e;
    }

    static boolean isCredentialStorageAvailable(Context context) {
        return context == null || RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context) != null;
    }

    private static void ensureLoadedLocked(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        boolean ceAvailable = context == null || prefs != null;
        if (cacheLoaded && cachedShortcuts != null
                && ((context == null && cachedPrefs == null)
                        || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs)
                        || (context != null && prefs == null && cacheLoadedFromFallbackDe))) {
            return;
        }
        cachedShortcuts = new LinkedHashMap<>();
        cachedSnapshot = null;
        cacheLoaded = true;
        cachedPrefs = prefs;
        cacheLoadedFromFallbackDe = !ceAvailable;
        if (prefs != null) {
            try {
                for (Shortcut s : deserialize(prefs.getString(PREF_KEY_SHORTCUTS_DATA, ""))) {
                    cachedShortcuts.put(s.trigger.toLowerCase(Locale.US), s);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean persistLocked(Context context, boolean syncCommit) {
        if (context == null) return true;
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) return false;
        try {
            SharedPreferences.Editor ed = prefs.edit().putString(
                    PREF_KEY_SHORTCUTS_DATA, serialize(new ArrayList<>(cachedShortcuts.values())));
            if (syncCommit) return ed.commit();
            ed.apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
