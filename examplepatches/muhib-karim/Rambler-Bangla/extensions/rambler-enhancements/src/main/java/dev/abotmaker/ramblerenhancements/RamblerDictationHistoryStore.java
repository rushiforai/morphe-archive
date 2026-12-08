package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thread-safe, Credential-Encrypted (CE-only, Direct-Boot fail-closed) on-device ring buffer
 * for Local Dictation History (50 entries max).
 */
final class RamblerDictationHistoryStore {
    private static final Object HISTORY_LOCK = new Object();
    private static final long DEDUP_HISTORY_WINDOW_MS = 2000L;

    private RamblerDictationHistoryStore() {
    }

    private static SharedPreferences historyPrefsCredentialOnlyOrNull(Context context) {
        if (context == null || !RamblerTextPipeline.isUserUnlockedSafely(context)) {
            return null;
        }
        return RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
    }

    static List<RamblerTextPipeline.HistoryEntry> readHistory(Context context) {
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsCredentialOnlyOrNull(context);
            if (prefs == null) {
                return Collections.emptyList();
            }
            return parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null));
        }
    }

    static boolean recordHistory(
            Context context, String packageName, String text, long timestampMs) {
        if (context == null || text == null || text.trim().isEmpty()) {
            return false;
        }
        String trimmed = RamblerRegexSafety.truncateSurrogateSafe(
                text.trim(), RamblerTextPipeline.MAX_HISTORY_ENTRY_CHARS);
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsCredentialOnlyOrNull(context);
            if (prefs == null) {
                return false;
            }
            List<RamblerTextPipeline.HistoryEntry> list = new ArrayList<RamblerTextPipeline.HistoryEntry>(
                    parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null)));
            if (!list.isEmpty()) {
                RamblerTextPipeline.HistoryEntry latest = list.get(0);
                if (trimmed.equals(latest.text)
                        && Math.abs(timestampMs - latest.timestampMs) <= DEDUP_HISTORY_WINDOW_MS) {
                    return true;
                }
            }
            String id = "hist_" + timestampMs + "_" + list.size();
            list.add(0, new RamblerTextPipeline.HistoryEntry(id, timestampMs, packageName, trimmed));
            while (list.size() > RamblerTextPipeline.MAX_HISTORY_ENTRIES) {
                list.remove(list.size() - 1);
            }
            prefs.edit()
                    .putString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, serializeHistoryJson(list))
                    .apply();
            return true;
        }
    }

    static boolean deleteHistoryEntry(Context context, String entryId) {
        if (context == null || entryId == null) {
            return false;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsCredentialOnlyOrNull(context);
            if (prefs == null) {
                return false;
            }
            List<RamblerTextPipeline.HistoryEntry> list = new ArrayList<RamblerTextPipeline.HistoryEntry>(
                    parseHistoryJson(prefs.getString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, null)));
            boolean removed = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (entryId.equals(list.get(i).id)) {
                    list.remove(i);
                    removed = true;
                }
            }
            return removed && prefs.edit()
                    .putString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, serializeHistoryJson(list))
                    .commit();
        }
    }

    static boolean clearHistory(Context context) {
        if (context == null) {
            return false;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = historyPrefsCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().remove(RamblerTextPipeline.PREF_KEY_HISTORY_JSON).commit();
        }
    }

    static List<RamblerTextPipeline.HistoryEntry> parseHistoryJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<RamblerTextPipeline.HistoryEntry> out =
                    new ArrayList<RamblerTextPipeline.HistoryEntry>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String text = obj.optString("text", "");
                if (text.trim().isEmpty()) {
                    continue;
                }
                long ts = obj.optLong("timestampMs", 0L);
                String id = obj.optString("id", "hist_" + ts + "_" + i);
                String pkg = obj.optString("packageName", "");
                out.add(new RamblerTextPipeline.HistoryEntry(id, ts, pkg, text));
            }
            return out;
        } catch (Throwable err) {
            RamblerTextPipeline.logWarningSafely("Failed to parse history JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeHistoryJson(List<RamblerTextPipeline.HistoryEntry> entries) {
        JSONArray array = new JSONArray();
        if (entries != null) {
            for (RamblerTextPipeline.HistoryEntry entry : entries) {
                if (entry == null || entry.text.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", entry.id);
                    obj.put("timestampMs", entry.timestampMs);
                    obj.put("packageName", entry.packageName);
                    obj.put("text", entry.text);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }
}
