/*
 * Rambler Bangla EN/BN multilingual layout pairing helper.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.List;

public final class GboardRamblerLayoutPair {
    public static final String PREF = "pref_rambler_enbn_multilingual";
    static final long TTL_MS = 3000L;
    static volatile Boolean jvmBnLatnEnabled, jvmToggleOn;
    private static volatile long checkedAt;
    private static volatile boolean cached;

    private GboardRamblerLayoutPair() {}

    static int adjust(int layoutKind, String locale, String languageTag) {
        if (layoutKind == 3) {
            try { if (isEnglish(locale, languageTag) && toggleOn() && bnLatnEnabled()) return 2; } catch (Throwable ignored) {}
        }
        return layoutKind;
    }

    static boolean toggleOn() {
        Boolean jvm = jvmToggleOn; if (jvm != null) return jvm;
        try { return isToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(GboardRamblerScriptFixSettings.currentApplication())); }
        catch (Throwable ignored) { return false; }
    }

    public static boolean showToggle() { try { return bnLatnEnabled(); } catch (Throwable ignored) { return false; } }
    public static boolean isToggleOn(Context context) { return isToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(context)); }
    public static boolean isToggleOn(SharedPreferences prefs) { try { return prefs != null && prefs.getBoolean(PREF, false); } catch (Throwable ignored) { return false; } }
    public static void setToggleOn(Context context, boolean enabled) { setToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(context), enabled); }
    public static void setToggleOn(SharedPreferences prefs, boolean enabled) {
        if (prefs == null) return;
        try { prefs.edit().putBoolean(PREF, enabled).apply(); } catch (Throwable ignored) {}
    }

    static boolean isEnglish(String locale, String languageTag) {
        return (locale != null && locale.startsWith("en")) || ((locale == null || locale.isEmpty()) && languageTag != null && languageTag.startsWith("en"));
    }

    private static boolean startsWithBn(String s) {
        return s != null && s.length() >= 2 && (s.charAt(0) == 'b' || s.charAt(0) == 'B') && (s.charAt(1) == 'n' || s.charAt(1) == 'N');
    }

    static boolean isBnLatn(String locale, String languageTag) {
        if (startsWithBn(locale)) return true;
        return startsWithBn(languageTag) && (languageTag.length() == 2 || languageTag.charAt(2) == '-' || languageTag.charAt(2) == '_');
    }

    static boolean bnLatnEnabled() {
        Boolean jvm = jvmBnLatnEnabled; if (jvm != null) return jvm;
        long now = System.currentTimeMillis(); if (checkedAt != 0L && now - checkedAt < TTL_MS) return cached;
        boolean found = false;
        try {
            Context app = GboardRamblerScriptFixSettings.currentApplication();
            if (app != null && app.getSystemService("input_method") instanceof InputMethodManager imm) {
                List<InputMethodSubtype> list = imm.getEnabledInputMethodSubtypeList(null, true);
                if (list != null) for (InputMethodSubtype sub : list) if (sub != null && isBnLatn(sub.getLocale(), sub.getLanguageTag())) { found = true; break; }
            }
        } catch (Throwable ignored) {}
        cached = found; checkedAt = now; return found;
    }
}
