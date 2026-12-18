/*
 * Anomaly Hex 2-strike learned fixes store for Offline Voice Typing.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.inputmethod.EditorInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 2-strike post-dictation self-learning store ({@code heard -> meant}): tracks single-word user
 * corrections within 15 seconds of an Offline dictation commit, auto-promotes when seen twice
 * without contradictions, and fails closed on password/PIN/OTP/incognito fields.
 */
public final class HexLearnedFixesStore {
    public static final int PROMOTE_STRIKE_COUNT = 2;
    public static final int MAX_RULES = 200;
    private static final String PREF_KEY_RULES_JSON = "hex_learned_fixes_json";

    public static final class FixRule {
        public final String id;
        public final String heard;
        public final String meant;
        public final int count;
        public final int contradictions;
        public final boolean promoted;
        public final boolean enabled;
        public final long updatedMs;

        public FixRule(String id, String heard, String meant, int count, int contradictions,
                boolean promoted, boolean enabled, long updatedMs) {
            this.id = id;
            this.heard = heard;
            this.meant = meant;
            this.count = count;
            this.contradictions = contradictions;
            this.promoted = promoted;
            this.enabled = enabled;
            this.updatedMs = updatedMs;
        }
    }

    private HexLearnedFixesStore() {}

    public static List<FixRule> readAll(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return Collections.emptyList();
        return decode(p.getString(PREF_KEY_RULES_JSON, "[]"));
    }

    public static List<FixRule> readActivePromoted(Context ctx) {
        List<FixRule> all = readAll(ctx);
        if (all.isEmpty()) return Collections.emptyList();
        ArrayList<FixRule> out = new ArrayList<>();
        for (FixRule r : all) {
            if (r.promoted && r.enabled && r.contradictions == 0) out.add(r);
        }
        return out;
    }

    public static FixRule recordCorrection(
            Context ctx, EditorInfo editorInfo, String heard, String meant, long nowMs) {
        if (ctx == null || !HexOfflineSettings.snapshot(ctx).learnFromFixes) return null;
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)) return null;
        String h = heard == null ? "" : heard.trim();
        String m = meant == null ? "" : meant.trim();
        if (h.isEmpty() || m.isEmpty() || h.equals(m)) return null;
        if (h.length() > 64 || m.length() > 64 || h.contains(" ") || m.contains(" ")) return null;

        Map<String, FixRule> map = readMap(ctx);
        String key = buildId(h, m);
        String heardLower = h.toLowerCase(Locale.ROOT);

        // If user previously mapped the same heard word to a different correction, record contradiction
        ArrayList<String> keys = new ArrayList<>(map.keySet());
        for (String existingKey : keys) {
            FixRule existing = map.get(existingKey);
            if (existing != null
                    && existing.heard.toLowerCase(Locale.ROOT).equals(heardLower)
                    && !existing.meant.equals(m)) {
                map.put(existingKey, new FixRule(
                        existing.id, existing.heard, existing.meant,
                        existing.count, existing.contradictions + 1,
                        false, existing.enabled, nowMs));
            }
        }

        FixRule prev = map.get(key);
        int nextCount = prev == null ? 1 : prev.count + 1;
        int contradictions = prev == null ? 0 : prev.contradictions;
        boolean promoted = contradictions == 0 && nextCount >= PROMOTE_STRIKE_COUNT;
        boolean enabled = prev == null || prev.enabled;
        FixRule next = new FixRule(key, h, m, nextCount, contradictions, promoted, enabled, nowMs);
        map.put(key, next);
        trimToMax(map);
        saveMap(ctx, map);
        return next;
    }

    public static boolean setRuleEnabled(Context ctx, String id, boolean enabled) {
        Map<String, FixRule> map = readMap(ctx);
        FixRule cur = map.get(id);
        if (cur == null) return false;
        map.put(id, new FixRule(
                cur.id, cur.heard, cur.meant, cur.count, cur.contradictions,
                cur.promoted, enabled, cur.updatedMs));
        return saveMap(ctx, map);
    }

    public static boolean promoteNow(Context ctx, String id, long nowMs) {
        Map<String, FixRule> map = readMap(ctx);
        FixRule cur = map.get(id);
        if (cur == null) return false;
        map.put(id, new FixRule(
                cur.id, cur.heard, cur.meant, Math.max(cur.count, PROMOTE_STRIKE_COUNT),
                0, true, true, nowMs));
        return saveMap(ctx, map);
    }

    public static boolean deleteRule(Context ctx, String id) {
        Map<String, FixRule> map = readMap(ctx);
        if (map.remove(id) == null) return false;
        return saveMap(ctx, map);
    }

    public static boolean clearAll(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p != null && p.edit().putString(PREF_KEY_RULES_JSON, "[]").commit();
    }

    private static Map<String, FixRule> readMap(Context ctx) {
        LinkedHashMap<String, FixRule> map = new LinkedHashMap<>();
        for (FixRule r : readAll(ctx)) map.put(r.id, r);
        return map;
    }

    private static void trimToMax(Map<String, FixRule> map) {
        while (map.size() > MAX_RULES) {
            String firstKey = map.keySet().iterator().next();
            map.remove(firstKey);
        }
    }

    private static boolean saveMap(Context ctx, Map<String, FixRule> map) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        JSONArray arr = new JSONArray();
        for (FixRule r : map.values()) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("heard", r.heard);
                o.put("meant", r.meant);
                o.put("count", r.count);
                o.put("contradictions", r.contradictions);
                o.put("promoted", r.promoted);
                o.put("enabled", r.enabled);
                o.put("updatedMs", r.updatedMs);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        return p.edit().putString(PREF_KEY_RULES_JSON, arr.toString()).commit();
    }

    private static List<FixRule> decode(String json) {
        ArrayList<FixRule> out = new ArrayList<>();
        if (json == null || json.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length() && out.size() < MAX_RULES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String heard = o.optString("heard", "").trim();
                String meant = o.optString("meant", "").trim();
                if (heard.isEmpty() || meant.isEmpty()) continue;
                String id = o.optString("id", buildId(heard, meant));
                out.add(new FixRule(
                        id, heard, meant,
                        o.optInt("count", 1),
                        o.optInt("contradictions", 0),
                        o.optBoolean("promoted", false),
                        o.optBoolean("enabled", true),
                        o.optLong("updatedMs", 0L)));
            }
        } catch (JSONException ignored) {}
        return out;
    }

    public static String buildId(String heard, String meant) {
        return heard.trim().toLowerCase(Locale.ROOT) + "\u2192" + meant.trim();
    }
}
