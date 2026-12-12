/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraI18n;

/**
 * Trilingual Vietnamese / Turkish / English localization and accent-insensitive search helper
 * for Zaxor Google Maps Customization Hub, synchronized with Aurora X0R's 248-locale picker.
 */
public final class MapsI18n {
    private static final String PREFS = "zaxor_maps_prefs";
    private static final String KEY_LANG = "ui_language"; // auto | vi | tr | en | any BCP-47 tag

    public static final String LANG_AUTO = "auto";
    public static final String LANG_VI = "vi";
    public static final String LANG_TR = "tr";
    public static final String LANG_EN = "en";

    private MapsI18n() {}

    public static String getLanguageMode(Context ctx) {
        if (ctx == null) return LANG_AUTO;
        if (AuroraConfig.hasLanguageModeStored(ctx)) {
            return AuroraI18n.normalizeMode(AuroraConfig.getLanguageMode(ctx));
        }
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String v = p.getString(KEY_LANG, LANG_AUTO);
        return AuroraI18n.normalizeMode(v);
    }

    public static void setLanguageMode(Context ctx, String mode) {
        String clean = AuroraI18n.normalizeMode(mode);
        AuroraI18n.syncActiveLanguageMode(clean);
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, clean).commit();
        if (!clean.equals(AuroraConfig.getLanguageMode(ctx)) || !AuroraConfig.hasLanguageModeStored(ctx)) {
            AuroraConfig.setLanguageMode(ctx, clean);
        }
    }

    private static String resolveEffective(Context ctx) {
        String mode = getLanguageMode(ctx);
        AuroraI18n.syncActiveLanguageMode(mode);
        if (!LANG_AUTO.equals(mode)) {
            if (AuroraI18n.isVietnamese(mode)) return LANG_VI;
            if (AuroraI18n.isTurkish(mode)) return LANG_TR;
            return mode;
        }
        Locale locale = (ctx != null && ctx.getResources() != null && ctx.getResources().getConfiguration() != null)
                ? ctx.getResources().getConfiguration().getLocales().get(0)
                : Locale.getDefault();
        if (locale != null && locale.getLanguage() != null) {
            String lc = locale.getLanguage().toLowerCase(Locale.ROOT);
            if (lc.startsWith("vi")) return LANG_VI;
            if (lc.startsWith("tr")) return LANG_TR;
        }
        return LANG_EN;
    }

    public static boolean isVietnamese(Context ctx) {
        return LANG_VI.equals(resolveEffective(ctx));
    }

    public static boolean isTurkish(Context ctx) {
        return LANG_TR.equals(resolveEffective(ctx));
    }

    public static String t(Context ctx, String vi, String en) {
        return AuroraI18n.selectEnViOrTr(resolveEffective(ctx), en, vi);
    }

    /** Accent-insensitive, lowercase normalization supporting Vietnamese đ/Đ and Turkish ı/İ. */
    public static String normalizeSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }
}
