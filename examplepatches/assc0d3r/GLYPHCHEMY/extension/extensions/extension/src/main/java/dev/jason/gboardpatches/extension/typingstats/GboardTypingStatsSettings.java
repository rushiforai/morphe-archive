package dev.jason.gboardpatches.extension.typingstats;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Privacy-first local aggregate storage for Typing Statistics & Typo Analyze.
 * Stores strictly numeric daily counters and single-character typo pair counts (rolling 7 days).
 * Never stores typed words, sentences, or clipboard content.
 */
public final class GboardTypingStatsSettings {
    public static final String PREF_FILE = "gboard_typing_stats";
    public static final String KEY_ENABLED = "pref_typing_stats_enabled";
    public static final String KEY_DAYS_JSON = "pref_typing_stats_days_v1";
    public static final int MAX_ROLLING_DAYS = 7;
    private static final int MAX_TYPO_PAIRS_PER_DAY = 64;

    private GboardTypingStatsSettings() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) return false;
        SharedPreferences preferences = prefs(context);
        return preferences != null && preferences.getBoolean(KEY_ENABLED, true);
    }

    public static void writeEnabled(Context context, boolean enabled) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) return;
        SharedPreferences preferences = prefs(context);
        if (preferences == null) return;
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static void resetAll(Context context) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) return;
        SharedPreferences preferences = prefs(context);
        if (preferences == null) return;
        preferences.edit().remove(KEY_DAYS_JSON).apply();
    }

    public static String todayDayKey() {
        return formatDayKey(System.currentTimeMillis());
    }

    public static String formatDayKey(long epochMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return sdf.format(new Date(epochMs));
    }

    public static synchronized void recordBatch(
            Context context,
            String dayKey,
            int keystrokesDelta,
            int backspacesDelta,
            int wordsDelta,
            long activeMsDelta,
            Map<String, Integer> typoPairsDelta) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context) || dayKey == null || dayKey.isEmpty()) return;
        if (keystrokesDelta <= 0 && backspacesDelta <= 0 && wordsDelta <= 0
                && activeMsDelta <= 0L && (typoPairsDelta == null || typoPairsDelta.isEmpty())) {
            return;
        }
        try {
            List<DayBucket> buckets = parseBuckets(prefs(context).getString(KEY_DAYS_JSON, "[]"));
            DayBucket target = null;
            for (DayBucket b : buckets) {
                if (dayKey.equals(b.dayKey)) {
                    target = b;
                    break;
                }
            }
            if (target == null) {
                target = new DayBucket(dayKey);
                buckets.add(target);
            }
            target.keystrokes += Math.max(0, keystrokesDelta);
            target.backspaces += Math.max(0, backspacesDelta);
            target.words += Math.max(0, wordsDelta);
            target.activeMs += Math.max(0L, activeMsDelta);
            if (typoPairsDelta != null) {
                for (Map.Entry<String, Integer> e : typoPairsDelta.entrySet()) {
                    String pairKey = e.getKey();
                    int count = e.getValue() == null ? 0 : e.getValue();
                    if (pairKey != null && pairKey.length() == 3 && pairKey.charAt(1) == '>' && count > 0) {
                        int prev = target.typos.containsKey(pairKey) ? target.typos.get(pairKey) : 0;
                        if (target.typos.size() < MAX_TYPO_PAIRS_PER_DAY || target.typos.containsKey(pairKey)) {
                            target.typos.put(pairKey, prev + count);
                        }
                    }
                }
            }
            pruneBuckets(buckets);
            prefs(context).edit().putString(KEY_DAYS_JSON, serializeBuckets(buckets)).apply();
        } catch (Throwable ignored) {
            // Telemetry storage must never impact IME stability.
        }
    }

    public static Snapshot readSnapshot(Context context, boolean lastSevenDays) {
        return readSnapshotForDay(context, todayDayKey(), lastSevenDays);
    }

    public static Snapshot readSnapshotForDay(Context context, String todayKey, boolean lastSevenDays) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) {
            return Snapshot.empty();
        }
        SharedPreferences preferences = prefs(context);
        if (preferences == null) return Snapshot.empty();
        List<DayBucket> buckets = parseBuckets(preferences.getString(KEY_DAYS_JSON, "[]"));
        return aggregateBuckets(buckets, todayKey, lastSevenDays);
    }

    static Snapshot aggregateBuckets(List<DayBucket> buckets, String todayKey, boolean lastSevenDays) {
        int keystrokes = 0;
        int backspaces = 0;
        int words = 0;
        long activeMs = 0L;
        Map<String, Integer> combinedTypos = new HashMap<>();

        for (DayBucket b : buckets) {
            if (!lastSevenDays && !todayKey.equals(b.dayKey)) {
                continue;
            }
            keystrokes += b.keystrokes;
            backspaces += b.backspaces;
            words += b.words;
            activeMs += b.activeMs;
            for (Map.Entry<String, Integer> e : b.typos.entrySet()) {
                int prev = combinedTypos.containsKey(e.getKey()) ? combinedTypos.get(e.getKey()) : 0;
                combinedTypos.put(e.getKey(), prev + e.getValue());
            }
        }

        int wpm = computeWpm(keystrokes, activeMs);
        int accuracy = computeAccuracyPercent(keystrokes, backspaces);

        List<TypoPair> pairs = new ArrayList<>();
        Map<Character, Integer> typoCounts = new HashMap<>();
        Map<Character, Integer> expectedCounts = new HashMap<>();
        for (Map.Entry<String, Integer> e : combinedTypos.entrySet()) {
            String key = e.getKey();
            int count = e.getValue();
            if (key.length() == 3 && key.charAt(1) == '>' && count > 0) {
                char typo = key.charAt(0);
                char expected = key.charAt(2);
                pairs.add(new TypoPair(typo, expected, count));
                typoCounts.put(typo, (typoCounts.containsKey(typo) ? typoCounts.get(typo) : 0) + count);
                expectedCounts.put(expected,
                        (expectedCounts.containsKey(expected) ? expectedCounts.get(expected) : 0) + count);
            }
        }
        Collections.sort(pairs, (a, b) -> {
            int cmp = Integer.compare(b.count, a.count);
            if (cmp != 0) return cmp;
            return Character.compare(a.typo, b.typo);
        });
        return new Snapshot(wpm, words, keystrokes, backspaces, accuracy, activeMs,
                Collections.unmodifiableList(pairs),
                Collections.unmodifiableMap(typoCounts),
                Collections.unmodifiableMap(expectedCounts));
    }

    public static int computeWpm(int keystrokes, long activeMs) {
        if (keystrokes < 5 || activeMs < 1500L) {
            return 0;
        }
        double minutes = activeMs / 60_000.0;
        double words = keystrokes / 5.0;
        int raw = (int) Math.round(words / minutes);
        return Math.max(0, Math.min(250, raw));
    }

    public static int computeAccuracyPercent(int keystrokes, int backspaces) {
        if (keystrokes <= 0) {
            return 100;
        }
        int effectiveErrors = Math.min(keystrokes, Math.max(0, backspaces));
        int pct = (int) Math.round(((keystrokes - effectiveErrors) * 100.0) / keystrokes);
        return Math.max(0, Math.min(100, pct));
    }

    static void pruneBuckets(List<DayBucket> buckets) {
        Collections.sort(buckets, Comparator.comparing(b -> b.dayKey));
        while (buckets.size() > MAX_ROLLING_DAYS) {
            buckets.remove(0);
        }
    }

    static List<DayBucket> parseBuckets(String raw) {
        List<DayBucket> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;
                String dayKey = obj.optString("d", "");
                if (dayKey.isEmpty()) continue;
                DayBucket b = new DayBucket(dayKey);
                b.keystrokes = Math.max(0, obj.optInt("k", 0));
                b.backspaces = Math.max(0, obj.optInt("b", 0));
                b.words = Math.max(0, obj.optInt("w", 0));
                b.activeMs = Math.max(0L, obj.optLong("t", 0L));
                JSONObject typosObj = obj.optJSONObject("m");
                if (typosObj != null) {
                    Iterator<String> keys = typosObj.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        int c = typosObj.optInt(k, 0);
                        if (k.length() == 3 && k.charAt(1) == '>' && c > 0) {
                            b.typos.put(k, c);
                        }
                    }
                }
                out.add(b);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String serializeBuckets(List<DayBucket> buckets) {
        JSONArray array = new JSONArray();
        try {
            for (DayBucket b : buckets) {
                JSONObject obj = new JSONObject();
                obj.put("d", b.dayKey);
                obj.put("k", b.keystrokes);
                obj.put("b", b.backspaces);
                obj.put("w", b.words);
                obj.put("t", b.activeMs);
                JSONObject typosObj = new JSONObject();
                for (Map.Entry<String, Integer> e : b.typos.entrySet()) {
                    typosObj.put(e.getKey(), e.getValue());
                }
                obj.put("m", typosObj);
                array.put(obj);
            }
        } catch (Throwable ignored) {
        }
        return array.toString();
    }

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        return GboardPatchesSettings.openCredentialProtectedPreferences(
                app != null ? app : context, PREF_FILE);
    }

    static final class DayBucket {
        final String dayKey;
        int keystrokes;
        int backspaces;
        int words;
        long activeMs;
        final Map<String, Integer> typos = new HashMap<>();

        DayBucket(String dayKey) {
            this.dayKey = dayKey;
        }
    }

    public static final class TypoPair {
        public final char typo;
        public final char expected;
        public final int count;

        public TypoPair(char typo, char expected, int count) {
            this.typo = typo;
            this.expected = expected;
            this.count = count;
        }
    }

    public static final class Snapshot {
        public final int wpm;
        public final int words;
        public final int keystrokes;
        public final int backspaces;
        public final int accuracyPercent;
        public final long activeMs;
        public final List<TypoPair> topTypos;
        public final Map<Character, Integer> typoCounts;
        public final Map<Character, Integer> expectedCounts;

        Snapshot(int wpm, int words, int keystrokes, int backspaces, int accuracyPercent,
                long activeMs, List<TypoPair> topTypos,
                Map<Character, Integer> typoCounts, Map<Character, Integer> expectedCounts) {
            this.wpm = wpm;
            this.words = words;
            this.keystrokes = keystrokes;
            this.backspaces = backspaces;
            this.accuracyPercent = accuracyPercent;
            this.activeMs = activeMs;
            this.topTypos = topTypos;
            this.typoCounts = typoCounts;
            this.expectedCounts = expectedCounts;
        }

        public static Snapshot empty() {
            return new Snapshot(0, 0, 0, 0, 100, 0L,
                    Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap());
        }
    }
}
