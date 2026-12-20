/*
 * Rambler Bangla - SwiftKey-style custom text expansion shortcuts store.
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.*;

import java.util.*;

/** On-device store for SwiftKey Mode custom text-expansion shortcuts. */
public final class RamblerSwiftKeyShortcutsStore {
    public static final String PREF_KEY_SWIFTKEY_ENABLED = "pref_rambler_swiftkey_mode_enabled";
    public static final String PREF_KEY_SHORTCUTS_ENABLED = "pref_rambler_swiftkey_shortcuts_enabled";
    public static final String PREF_KEY_SHORTCUTS_DATA = "pref_rambler_swiftkey_shortcuts_v1";
    public static final boolean DEFAULT_SWIFTKEY_ENABLED = false, DEFAULT_SHORTCUTS_ENABLED = false;
    public static final int MAX_SHORTCUTS = 100, MAX_TRIGGER_LENGTH = 32, MAX_EXPANSION_LENGTH = 512;
    private static final String PUNCT_BOUNDARIES = "()[]{}<>\"',;:.?\u0964\u2013\u2014\u2018\u2019\u201c\u201d";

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

    public static boolean isActive(Context ctx) {
        return getBool(ctx, PREF_KEY_SWIFTKEY_ENABLED, DEFAULT_SWIFTKEY_ENABLED)
                && getBool(ctx, PREF_KEY_SHORTCUTS_ENABLED, DEFAULT_SHORTCUTS_ENABLED);
    }

    public static List<Shortcut> readShortcuts(Context ctx) {
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            if (cachedSnapshot == null) {
                cachedSnapshot = cachedShortcuts.isEmpty() ? Collections.emptyList()
                        : Collections.unmodifiableList(new ArrayList<>(cachedShortcuts.values()));
            }
            return cachedSnapshot;
        }
    }

    public static int countShortcuts(Context ctx) {
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            return cachedShortcuts.size();
        }
    }

    public static String readShortcutsPreview(Context ctx, int maxItems) {
        List<Shortcut> all = readShortcuts(ctx);
        if (all.isEmpty() || maxItems <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0, lim = Math.min(all.size(), maxItems); i < lim; i++) {
            Shortcut s = all.get(i);
            if (s == null || s.trigger == null || s.expansion == null) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(s.trigger).append(" \u2192 ").append(s.expansion.length() > 24 ? s.expansion.substring(0, 23) + "\u2026" : s.expansion);
        }
        return sb.toString();
    }

    public static boolean putShortcut(Context ctx, String trig, String exp) { return putShortcutInternal(ctx, trig, exp, null); }
    public static boolean putShortcut(Context ctx, String trig, String exp, boolean pinned) { return putShortcutInternal(ctx, trig, exp, pinned); }

    private static boolean putShortcutInternal(Context ctx, String rawTrig, String rawExp, Boolean explicitPinned) {
        if (!isCredentialStorageAvailable(ctx)) return false;
        String trig = sanitizeTrigger(rawTrig), exp = sanitizeExpansion(rawExp);
        if (trig == null || exp == null) return false;
        String key = trig.toLowerCase(Locale.US);
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            Shortcut ex = cachedShortcuts.get(key);
            if (ex == null && cachedShortcuts.size() >= MAX_SHORTCUTS) return false;
            cachedShortcuts.put(key, new Shortcut(trig, exp, explicitPinned != null ? explicitPinned : (ex != null && ex.pinned)));
            cachedSnapshot = null;
            persistLocked(ctx, false);
            return true;
        }
    }

    public static boolean setPinned(Context ctx, String rawTrig, boolean pinned) {
        if (rawTrig == null || !isCredentialStorageAvailable(ctx)) return false;
        String key = rawTrig.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            Shortcut ex = cachedShortcuts.get(key);
            if (ex == null) return false;
            cachedShortcuts.put(key, new Shortcut(ex.trigger, ex.expansion, pinned));
            cachedSnapshot = null;
            return persistLocked(ctx, true);
        }
    }

    public static int addFromFormattedInput(Context ctx, String rawInput) {
        if (isBlank(rawInput)) return 0;
        int added = 0;
        for (String line : rawInput.split("[\\r\\n]+")) {
            if (isBlank(line)) continue;
            for (String entry : splitSemicolonEntries(line)) {
                String t = entry.trim();
                int arrow = t.indexOf("->"), eq = t.indexOf('=');
                int sep = (arrow > 0 && (eq < 0 || arrow < eq)) ? arrow : eq;
                if (sep > 0 && putShortcut(ctx, t.substring(0, sep).trim(), t.substring(sep + (sep == arrow ? 2 : 1)).trim())) added++;
            }
        }
        return added;
    }

    private static List<String> splitSemicolonEntries(String line) {
        String[] rawParts = line.split(";");
        List<String> entries = new ArrayList<>(rawParts.length);
        for (String part : rawParts) {
            String t = trimOrEmpty(part);
            if (t.isEmpty()) continue;
            if (!entries.isEmpty() && t.indexOf("->") <= 0 && t.indexOf('=') <= 0) {
                int last = entries.size() - 1;
                entries.set(last, entries.get(last) + ";" + part);
            } else {
                entries.add(t);
            }
        }
        return entries;
    }

    public static boolean removeShortcut(Context ctx, String rawTrig) {
        if (rawTrig == null || !isCredentialStorageAvailable(ctx)) return false;
        synchronized (LOCK) {
            ensureLoadedLocked(ctx);
            if (cachedShortcuts.remove(rawTrig.trim().toLowerCase(Locale.US)) == null) return false;
            cachedSnapshot = null;
            persistLocked(ctx, false);
            return true;
        }
    }

    public static void clearAll(Context ctx) {
        if (!isCredentialStorageAvailable(ctx)) return;
        synchronized (LOCK) {
            resetCacheLocked(ctx, Collections.emptyList());
            persistLocked(ctx, false);
        }
    }

    public static boolean replaceShortcuts(Context ctx, List<Shortcut> shortcuts) {
        if (!isCredentialStorageAvailable(ctx)) return false;
        synchronized (LOCK) {
            resetCacheLocked(ctx, null);
            if (shortcuts != null) {
                for (Shortcut s : shortcuts) {
                    if (s == null) continue;
                    String trig = sanitizeTrigger(s.trigger), exp = sanitizeExpansion(s.expansion);
                    if (trig == null || exp == null) continue;
                    String key = trig.toLowerCase(Locale.US);
                    if (!cachedShortcuts.containsKey(key) && cachedShortcuts.size() >= MAX_SHORTCUTS) break;
                    cachedShortcuts.put(key, new Shortcut(trig, exp, s.pinned));
                }
            }
            return persistLocked(ctx, true);
        }
    }

    private static void resetCacheLocked(Context ctx, List<Shortcut> snapshot) {
        cachedShortcuts = new LinkedHashMap<>();
        cachedSnapshot = snapshot;
        cacheLoaded = true;
        cachedPrefs = preferencesCredentialOnlyOrNull(ctx);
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

    public static ActiveMatch matchBeforeCursor(Context ctx, CharSequence text, int maxResults) {
        return (ctx == null || !isActive(ctx)) ? null : matchBeforeCursor(readShortcuts(ctx), text, maxResults);
    }

    public static ActiveMatch matchBeforeCursor(List<Shortcut> shortcuts, CharSequence text, int maxResults) {
        if (shortcuts == null || shortcuts.isEmpty() || text == null || text.length() == 0 || maxResults <= 0) return null;
        int end = text.length();
        if (Character.isWhitespace(text.charAt(end - 1))) return null;
        int wsStart = end, floor = Math.max(0, end - (MAX_TRIGGER_LENGTH + 1));
        while (wsStart > floor && !Character.isWhitespace(text.charAt(wsStart - 1))) wsStart--;
        if ((end - wsStart) <= MAX_TRIGGER_LENGTH && (wsStart == 0 || Character.isWhitespace(text.charAt(wsStart - 1))) && wsStart < end) {
            ActiveMatch m = matchTokenAgainstShortcuts(shortcuts, text.subSequence(wsStart, end).toString(), maxResults);
            if (m != null) return m;
        }
        int searchFloor = Math.max(wsStart, end - MAX_TRIGGER_LENGTH - 1), punctStart = -1, bangStart = -1;
        for (int i = end - 1; i >= searchFloor; i--) {
            char c = text.charAt(i);
            if (PUNCT_BOUNDARIES.indexOf(c) >= 0) { punctStart = i + 1; break; }
            if (c == '!' && bangStart < 0 && i + 1 < end) bangStart = i + 1;
        }
        ActiveMatch m = matchSlice(shortcuts, text, punctStart, end, maxResults);
        return (m != null || bangStart == punctStart) ? m : matchSlice(shortcuts, text, bangStart, end, maxResults);
    }

    private static ActiveMatch matchSlice(List<Shortcut> shortcuts, CharSequence text, int start, int end, int max) {
        return (start <= 0 || start >= end || (end - start) > MAX_TRIGGER_LENGTH) ? null
                : matchTokenAgainstShortcuts(shortcuts, text.subSequence(start, end).toString(), max);
    }

    @SuppressWarnings("unchecked")
    private static ActiveMatch matchTokenAgainstShortcuts(List<Shortcut> shortcuts, String token, int maxResults) {
        if (isBlank(token) || token.length() > MAX_TRIGGER_LENGTH) return null;
        String lowerTok = token.toLowerCase(Locale.US);
        int len = lowerTok.length(), total = 0;
        List<Shortcut>[] buckets = null;
        for (int i = 0, n = shortcuts.size(); i < n; i++) {
            Shortcut s = shortcuts.get(i);
            if (s == null || s.trigger == null || s.expansion == null) continue;
            String lt = s.lowerTrigger != null ? s.lowerTrigger : s.trigger.toLowerCase(Locale.US);
            int slot = lt.equals(lowerTok) ? (s.pinned ? 0 : 1)
                    : ((len >= 2 && lt.startsWith(lowerTok)) ? (s.pinned ? 2 : 3) : -1);
            if (slot < 0) continue;
            if (buckets == null) buckets = new List[4];
            if (buckets[slot] == null) buckets[slot] = new ArrayList<>(slot < 2 ? 2 : 4);
            buckets[slot].add(s);
            total++;
        }
        if (total == 0) return null;
        List<Shortcut> out = new ArrayList<>(Math.min(maxResults, total));
        for (List<Shortcut> b : buckets) {
            if (b == null) continue;
            for (Shortcut s : b) {
                if (out.size() >= maxResults) return new ActiveMatch(token, token.length(), out);
                out.add(s);
            }
        }
        return new ActiveMatch(token, token.length(), out);
    }

    public static String serialize(List<Shortcut> shortcuts) {
        if (shortcuts == null || shortcuts.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(shortcuts.size() * 32);
        for (Shortcut s : shortcuts) {
            if (s == null || s.trigger == null || s.expansion == null) continue;
            sb.append(s.trigger).append('\t').append(RamblerAtMentionStore.escapeTabText(s.expansion));
            if (s.pinned) sb.append("\t1");
            sb.append('\n');
        }
        return sb.toString();
    }

    public static List<Shortcut> deserialize(String serialized) {
        if (isBlank(serialized)) return Collections.emptyList();
        List<Shortcut> out = new ArrayList<>();
        for (String rawLine : serialized.split("\n")) {
            if (rawLine == null || rawLine.isEmpty()) continue;
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
            String[] p = line.split("\t", -1);
            if (p.length < 2 || p[0].isEmpty() || p[1].isEmpty()) continue;
            String trig = sanitizeTrigger(p[0]);
            String exp = RamblerAtMentionStore.unescapeTabText(p[1], MAX_EXPANSION_LENGTH);
            if (trig != null && exp != null) out.add(new Shortcut(trig, exp, p.length >= 3 && "1".equals(p[2].trim())));
        }
        return out;
    }

    static String sanitizeTrigger(String raw) {
        String t = trimOrEmpty(raw);
        if (t.isEmpty() || t.length() > MAX_TRIGGER_LENGTH) return null;
        for (int i = 0; i < t.length(); i++) if (Character.isWhitespace(t.charAt(i))) return null;
        return t;
    }

    static String sanitizeExpansion(String raw) {
        String e = trimOrEmpty(raw);
        return (e.isEmpty() || e.length() > MAX_EXPANSION_LENGTH) ? null : e;
    }

    static boolean isCredentialStorageAvailable(Context ctx) { return ctx == null || preferencesCredentialOnlyOrNull(ctx) != null; }

    private static void ensureLoadedLocked(Context ctx) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(ctx);
        boolean ceAvail = ctx == null || prefs != null;
        if (cacheLoaded && cachedShortcuts != null && ((ctx == null && cachedPrefs == null)
                || (prefs != null && !cacheLoadedFromFallbackDe && cachedPrefs == prefs)
                || (ctx != null && prefs == null && cacheLoadedFromFallbackDe))) return;
        cachedShortcuts = new LinkedHashMap<>();
        cachedSnapshot = null;
        cacheLoaded = true;
        cachedPrefs = prefs;
        cacheLoadedFromFallbackDe = !ceAvail;
        if (prefs != null) {
            try {
                for (Shortcut s : deserialize(prefs.getString(PREF_KEY_SHORTCUTS_DATA, ""))) {
                    cachedShortcuts.put(s.trigger.toLowerCase(Locale.US), s);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean persistLocked(Context ctx, boolean syncCommit) {
        if (ctx == null) return true;
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(ctx);
        if (prefs == null) return false;
        try {
            String raw = serialize(new ArrayList<>(cachedShortcuts.values()));
            if (syncCommit) return commitEdit(prefs, ed -> ed.putString(PREF_KEY_SHORTCUTS_DATA, raw), null);
            prefs.edit().putString(PREF_KEY_SHORTCUTS_DATA, raw).apply();
            PREFS_BUCKET.invalidateKey(PREF_KEY_SHORTCUTS_DATA);
            return true;
        } catch (Throwable ignored) { return false; }
    }
}
