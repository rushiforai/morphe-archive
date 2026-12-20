package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe, Credential-Encrypted (CE-only, Direct-Boot fail-closed) on-device ring buffer
 * for Local Dictation History (50 entries max).
 */
final class RamblerDictationHistoryStore {
    private static final Object HISTORY_LOCK = new Object();
    private static final long DEDUP_HISTORY_WINDOW_MS = 2000L;
    private static final AtomicLong ENTRY_SEQ = new AtomicLong();

    private RamblerDictationHistoryStore() {}

    private static SharedPreferences historyPrefsOrNull(Context context) {
        if (context == null || !RamblerTextPipeline.isUserUnlockedSafely(context)) return null;
        return RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
    }

    static List<RamblerTextPipeline.HistoryEntry> readHistory(Context context) {
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsOrNull(context);
            return prefs == null ? Collections.emptyList()
                    : parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null));
        }
    }

    static boolean recordHistory(Context context, String packageName, String text, long timestampMs) {
        if (context == null || RamblerEnhancementsSettings.isBlank(text)) return false;
        String trimmed = RamblerRegexSafety.truncateSurrogateSafe(text.trim(), RamblerTextPipeline.MAX_HISTORY_ENTRY_CHARS);
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsOrNull(context);
            if (prefs == null) return false;
            List<RamblerTextPipeline.HistoryEntry> list = new ArrayList<>(
                    parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null)));
            if (!list.isEmpty()) {
                RamblerTextPipeline.HistoryEntry latest = list.get(0);
                if (trimmed.equals(latest.text) && Math.abs(timestampMs - latest.timestampMs) <= DEDUP_HISTORY_WINDOW_MS) {
                    return true;
                }
            }
            list.add(0, new RamblerTextPipeline.HistoryEntry("hist_" + timestampMs + "_" + ENTRY_SEQ.incrementAndGet(),
                    timestampMs, packageName, trimmed));
            while (list.size() > RamblerTextPipeline.MAX_HISTORY_ENTRIES) list.remove(list.size() - 1);
            prefs.edit().putString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, serializeHistoryJson(list)).apply();
            RamblerEnhancementsSettings.PREFS_BUCKET.invalidateKey(RamblerTextPipeline.PREF_KEY_HISTORY_JSON);
            return true;
        }
    }

    static boolean deleteHistoryEntry(Context context, String entryId) {
        if (context == null || entryId == null) return false;
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsOrNull(context);
            if (prefs == null) return false;
            List<RamblerTextPipeline.HistoryEntry> list = new ArrayList<>(
                    parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null)));
            return list.removeIf(e -> entryId.equals(e.id)) && RamblerEnhancementsSettings.commitEdit(
                    prefs, ed -> ed.putString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, serializeHistoryJson(list)), null);
        }
    }

    static boolean clearHistory(Context context) {
        if (context == null) return false;
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsOrNull(context);
            return prefs != null && RamblerEnhancementsSettings.commitEdit(
                    prefs, ed -> ed.remove(RamblerTextPipeline.PREF_KEY_HISTORY_JSON), null);
        }
    }

    static List<RamblerTextPipeline.HistoryEntry> parseHistoryJson(String raw) {
        return RamblerBackupManager.parseJsonArray(raw, "Failed to parse history JSON", (obj, i) -> {
            String text = obj.optString("text", "");
            if (RamblerEnhancementsSettings.isBlank(text)) return null;
            long ts = obj.optLong("timestampMs", 0L);
            return new RamblerTextPipeline.HistoryEntry(
                    obj.optString("id", "hist_" + ts + "_" + i), ts, obj.optString("packageName", ""), text);
        });
    }

    static String serializeHistoryJson(List<RamblerTextPipeline.HistoryEntry> entries) {
        return RamblerBackupManager.serializeJsonArray(entries, e -> e.text.isEmpty() ? null
                : new JSONObject().put("id", e.id).put("timestampMs", e.timestampMs)
                        .put("packageName", e.packageName).put("text", e.text));
    }
}
