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
import org.json.*;
import java.text.Normalizer;
import java.util.*;

/** 2-strike post-dictation self-learning store ({@code heard -> meant}); fails closed on incognito fields. */
public final class HexLearnedFixesStore {
    public static final int PROMOTE_STRIKE_COUNT = 2, MAX_RULES = 200;
    private static final String PREF_RULES = "hex_learned_fixes_json";

    public static final class FixRule {
        public final String id, heard, meant;
        public final int count, contradictions;
        public final boolean promoted, enabled;
        public final long updatedMs;
        public FixRule(String id, String heard, String meant, int count, int contradictions,
                boolean promoted, boolean enabled, long updatedMs) {
            this.id = id; this.heard = heard; this.meant = meant; this.count = count;
            this.contradictions = contradictions; this.promoted = promoted; this.enabled = enabled; this.updatedMs = updatedMs;
        }
    }

    private HexLearnedFixesStore() {}

    public static List<FixRule> readAll(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p == null ? Collections.emptyList() : decode(p.getString(PREF_RULES, "[]"));
    }

    public static List<FixRule> readActivePromoted(Context ctx) {
        ArrayList<FixRule> out = new ArrayList<>();
        for (FixRule r : readAll(ctx)) if (r.promoted && r.enabled && r.contradictions == 0) out.add(r);
        return out;
    }

    public static FixRule recordCorrection(Context ctx, EditorInfo editorInfo, String heard, String meant, long nowMs) {
        if (ctx == null || !HexOfflineSettings.snapshot(ctx).learnFromFixes || RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)) return null;
        String h = normalizeToken(heard), m = normalizeToken(meant);
        if (!isValidPair(h, m)) return null;
        Map<String, FixRule> map = readMap(ctx);
        String key = buildId(h, m), heardLower = h.toLowerCase(Locale.ROOT);
        for (String k : new ArrayList<>(map.keySet())) {
            FixRule ex = map.get(k);
            if (ex != null && ex.heard.toLowerCase(Locale.ROOT).equals(heardLower) && !ex.meant.equals(m)) {
                map.put(k, new FixRule(ex.id, ex.heard, ex.meant, ex.count, ex.contradictions + 1, false, ex.enabled, nowMs));
            }
        }
        FixRule prev = map.get(key);
        int nextCount = prev == null ? 1 : prev.count + 1, contradictions = prev == null ? 0 : prev.contradictions;
        FixRule next = new FixRule(key, h, m, nextCount, contradictions,
                contradictions == 0 && nextCount >= PROMOTE_STRIKE_COUNT, prev == null || prev.enabled, nowMs);
        map.put(key, next);
        while (map.size() > MAX_RULES) map.remove(map.keySet().iterator().next());
        saveMap(ctx, map);
        return next;
    }

    public static boolean setRuleEnabled(Context ctx, String id, boolean enabled) {
        Map<String, FixRule> map = readMap(ctx);
        FixRule c = map.get(id);
        if (c == null) return false;
        map.put(id, new FixRule(c.id, c.heard, c.meant, c.count, c.contradictions, c.promoted, enabled, c.updatedMs));
        return saveMap(ctx, map);
    }

    public static boolean promoteNow(Context ctx, String id, long nowMs) {
        Map<String, FixRule> map = readMap(ctx);
        FixRule c = map.get(id);
        if (c == null) return false;
        map.put(id, new FixRule(c.id, c.heard, c.meant, Math.max(c.count, PROMOTE_STRIKE_COUNT), 0, true, true, nowMs));
        return saveMap(ctx, map);
    }

    public static boolean deleteRule(Context ctx, String id) {
        Map<String, FixRule> map = readMap(ctx);
        return map.remove(id) != null && saveMap(ctx, map);
    }

    public static boolean clearAll(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p != null && p.edit().putString(PREF_RULES, "[]").commit();
    }

    static boolean replaceAll(Context ctx, List<FixRule> rules) {
        LinkedHashMap<String, FixRule> map = new LinkedHashMap<>();
        if (rules != null) for (FixRule r : rules) {
            if (r == null) continue;
            String h = normalizeToken(r.heard), m = normalizeToken(r.meant);
            if (!isValidPair(h, m)) continue;
            String id = buildId(h, m);
            map.put(id, new FixRule(id, h, m, Math.max(1, r.count), Math.max(0, r.contradictions), r.promoted, r.enabled, r.updatedMs));
            if (map.size() >= MAX_RULES) break;
        }
        return saveMap(ctx, map);
    }

    private static boolean isValidPair(String h, String m) {
        return !h.isEmpty() && !m.isEmpty() && !h.equals(m) && h.length() <= 64 && m.length() <= 64 && !h.contains(" ") && !m.contains(" ");
    }

    private static Map<String, FixRule> readMap(Context ctx) {
        LinkedHashMap<String, FixRule> map = new LinkedHashMap<>();
        for (FixRule r : readAll(ctx)) map.put(r.id, r);
        return map;
    }

    private static boolean saveMap(Context ctx, Map<String, FixRule> map) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        JSONArray arr = new JSONArray();
        for (FixRule r : map.values()) try {
            arr.put(new JSONObject().put("id", r.id).put("heard", r.heard).put("meant", r.meant).put("count", r.count)
                    .put("contradictions", r.contradictions).put("promoted", r.promoted).put("enabled", r.enabled).put("updatedMs", r.updatedMs));
        } catch (JSONException ignored) {}
        return p.edit().putString(PREF_RULES, arr.toString()).commit();
    }

    private static List<FixRule> decode(String json) {
        ArrayList<FixRule> out = new ArrayList<>();
        if (json == null || json.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length() && out.size() < MAX_RULES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String heard = normalizeToken(o.optString("heard", "")), meant = normalizeToken(o.optString("meant", ""));
                if (!heard.isEmpty() && !meant.isEmpty()) {
                    out.add(new FixRule(buildId(heard, meant), heard, meant, o.optInt("count", 1),
                            o.optInt("contradictions", 0), o.optBoolean("promoted", false),
                            o.optBoolean("enabled", true), o.optLong("updatedMs", 0L)));
                }
            }
        } catch (JSONException ignored) {}
        return out;
    }

    public static String buildId(String heard, String meant) {
        return normalizeToken(heard).toLowerCase(Locale.ROOT) + "\u2192" + normalizeToken(meant);
    }

    private static String normalizeToken(String raw) {
        String t = raw == null ? "" : raw.trim();
        return t.isEmpty() ? "" : Normalizer.normalize(t, Normalizer.Form.NFC);
    }
}
