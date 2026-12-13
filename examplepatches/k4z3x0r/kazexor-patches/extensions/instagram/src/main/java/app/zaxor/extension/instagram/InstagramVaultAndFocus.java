/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramVaultAndFocus.java
// Java / Android API 26+ / Offline Caption & Hashtag Vault + Doomscroll Curfew Guard

package app.zaxor.extension.instagram;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class InstagramVaultAndFocus {

    private static final String PREFS = "kazexor_ig_vault";
    private static final String KEY_ITEMS = "caption_vault_json";

    private static volatile long sessionStartElapsedMs = 0L;
    private static volatile long accumulatedSessionMs = 0L;

    private InstagramVaultAndFocus() {}

    public static final class VaultEntry {
        public final String title;
        public final String body;
        public final long savedAtMs;

        public VaultEntry(String title, String body, long savedAtMs) {
            this.title = title;
            this.body = body;
            this.savedAtMs = savedAtMs;
        }
    }

    public static void onForeground() {
        if (sessionStartElapsedMs == 0L) {
            sessionStartElapsedMs = SystemClock.elapsedRealtime();
        }
    }

    public static void onBackground() {
        if (sessionStartElapsedMs > 0L) {
            long delta = Math.max(0L, SystemClock.elapsedRealtime() - sessionStartElapsedMs);
            accumulatedSessionMs += delta;
            sessionStartElapsedMs = 0L;
        }
    }

    public static long getActiveSessionMinutes() {
        long live = sessionStartElapsedMs > 0L ? Math.max(0L, SystemClock.elapsedRealtime() - sessionStartElapsedMs) : 0L;
        return (accumulatedSessionMs + live) / 60_000L;
    }

    public static boolean isWithinCurfewHour(int hourOfDay, int startHour, int endHour) {
        if (startHour == endHour) return false;
        if (startHour < endHour) {
            return hourOfDay >= startHour && hourOfDay < endHour;
        }
        return hourOfDay >= startHour || hourOfDay < endHour;
    }

    public static boolean shouldShowFocusReminder() {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.DOOMSCROLL_CURFEW)) return false;
        int nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (isWithinCurfewHour(nowHour, InstagramSettings.getCurfewStartHour(), InstagramSettings.getCurfewEndHour())) {
            return true;
        }
        return getActiveSessionMinutes() >= InstagramSettings.getDoomscrollLimitMinutes();
    }

    public static boolean saveEntry(Context ctx, String title, String body) {
        if (ctx == null || body == null || body.trim().isEmpty()) return false;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString(KEY_ITEMS, "[]"));
            JSONObject item = new JSONObject();
            item.put("title", title != null && !title.trim().isEmpty() ? title.trim() : "Caption");
            item.put("body", body.trim());
            item.put("ts", System.currentTimeMillis());
            arr.put(item);
            sp.edit().putString(KEY_ITEMS, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<VaultEntry> loadEntries(Context ctx) {
        List<VaultEntry> out = new ArrayList<>();
        if (ctx == null) return out;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString(KEY_ITEMS, "[]"));
            for (int i = arr.length() - 1; i >= 0; i--) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new VaultEntry(
                        o.optString("title", "Caption"),
                        o.optString("body", ""),
                        o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static void clearTestState() {
        sessionStartElapsedMs = 0L;
        accumulatedSessionMs = 0L;
    }
}
