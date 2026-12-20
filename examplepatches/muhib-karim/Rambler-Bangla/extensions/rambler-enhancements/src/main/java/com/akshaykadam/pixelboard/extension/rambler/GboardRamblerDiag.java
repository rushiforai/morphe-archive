/*
 * Rambler Bangla diagnostic counter helper (opt-in, no raw text stored).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import android.content.SharedPreferences;

public final class GboardRamblerDiag {
    private GboardRamblerDiag() {}

    private static SharedPreferences appPrefs(boolean checkSuppress) {
        if (checkSuppress && GboardRamblerScriptFixSettings.isSuppressingSideEffects()) return null;
        return GboardRamblerScriptFixSettings.prefsOrNull(GboardRamblerScriptFixSettings.currentApplication());
    }

    public static void bump(String key) {
        try { SharedPreferences p = appPrefs(true); if (p != null) p.edit().putInt(key, p.getInt(key, 0) + 1).apply(); }
        catch (Throwable ignored) {}
    }

    public static void note(String key, String value) {
        try { SharedPreferences p = appPrefs(true); if (p != null) p.edit().putString(key, value == null ? "" : value).apply(); }
        catch (Throwable ignored) {}
    }

    public static void appendGate(String entry) {
        try {
            SharedPreferences p = appPrefs(true); if (p == null) return;
            String cur = p.getString("diag_gate_history", ""), updated = (cur == null || cur.isEmpty()) ? entry : (cur + " | " + entry);
            if (updated.length() > 600) updated = updated.substring(updated.length() - 600);
            p.edit().putString("diag_gate_history", updated).apply();
        } catch (Throwable ignored) {}
    }

    public static String readString(String key) {
        try { SharedPreferences p = appPrefs(false); String v = p == null ? null : p.getString(key, ""); return v == null ? "" : v; }
        catch (Throwable ignored) { return ""; }
    }
}
