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
import java.util.Locale;

public final class GboardRamblerLayoutPair {
    public static final String PREF = "pref_rambler_enbn_multilingual";
    static final long TTL_MS = 3000L;
    static volatile Boolean jvmBnLatnEnabled;
    static volatile Boolean jvmToggleOn;
    private static volatile long checkedAt;
    private static volatile boolean cached;

    private GboardRamblerLayoutPair() {}

    static int adjust(int layoutKind, String locale, String languageTag) {
        if (layoutKind == 3) {
            try {
                if (isEnglish(locale, languageTag) && toggleOn() && bnLatnEnabled()) return 2;
            } catch (Throwable ignored) {}
        }
        return layoutKind;
    }

    static boolean toggleOn() {
        Boolean jvm = jvmToggleOn;
        if (jvm != null) return jvm;
        try {
            return isToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(
                    GboardRamblerScriptFixSettings.currentApplication()));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean showToggle() {
        try { return bnLatnEnabled(); } catch (Throwable ignored) { return false; }
    }

    public static boolean isToggleOn(Context context) {
        return isToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(context));
    }

    public static boolean isToggleOn(SharedPreferences prefs) {
        if (prefs == null) return false;
        try { return prefs.getBoolean(PREF, false); } catch (Throwable ignored) { return false; }
    }

    public static void setToggleOn(Context context, boolean enabled) {
        setToggleOn(GboardRamblerScriptFixSettings.prefsOrNull(context), enabled);
    }

    public static void setToggleOn(SharedPreferences prefs, boolean enabled) {
        if (prefs == null) return;
        try { prefs.edit().putBoolean(PREF, enabled).apply(); } catch (Throwable ignored) {}
    }

    static boolean isEnglish(String locale, String languageTag) {
        String loc = locale == null ? "" : locale;
        String tag = languageTag == null ? "" : languageTag;
        return loc.startsWith("en") || (loc.isEmpty() && tag.startsWith("en"));
    }

    static boolean isBnLatn(String locale, String languageTag) {
        String loc = locale == null ? "" : locale.toLowerCase(Locale.US);
        String tag = languageTag == null ? "" : languageTag.toLowerCase(Locale.US);
        return loc.startsWith("bn") || "bn".equals(tag) || tag.startsWith("bn-") || tag.startsWith("bn_");
    }

    static boolean bnLatnEnabled() {
        Boolean jvm = jvmBnLatnEnabled;
        if (jvm != null) return jvm;
        long now = System.currentTimeMillis();
        if (checkedAt != 0L && now - checkedAt < TTL_MS) return cached;
        boolean found = false;
        try {
            Context app = GboardRamblerScriptFixSettings.currentApplication();
            if (app != null && app.getSystemService("input_method") instanceof InputMethodManager imm) {
                List<InputMethodSubtype> list = imm.getEnabledInputMethodSubtypeList(null, true);
                if (list != null) {
                    for (InputMethodSubtype sub : list) {
                        if (sub != null && isBnLatn(sub.getLocale(), sub.getLanguageTag())) { found = true; break; }
                    }
                }
            }
        } catch (Throwable ignored) {}
        cached = found;
        checkedAt = now;
        return found;
    }
}
