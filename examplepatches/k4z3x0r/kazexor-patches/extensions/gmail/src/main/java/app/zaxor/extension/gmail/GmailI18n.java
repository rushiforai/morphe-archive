/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailI18n.java
// Java / Android API 26+ / Patch-Settings-only localization bridge for Gmail X0R (never alters host Gmail language)

package app.zaxor.extension.gmail;

import app.zaxor.aurora.AuroraI18n;

import java.text.Normalizer;
import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailI18n {

    private GmailI18n() {
    }

    public static String resolvedLocaleTag() {
        return AuroraI18n.resolveForAurora(GmailSettings.getAppContext(), isVietnamese());
    }

    public static boolean isVietnamese() {
        String lang = GmailSettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang) || (lang != null && lang.toLowerCase(Locale.ROOT).startsWith("vi-"))) {
            return true;
        }
        if (lang != null && !"auto".equalsIgnoreCase(lang) && !lang.isEmpty()) {
            return false;
        }
        Locale def = Locale.getDefault();
        return def != null && "vi".equalsIgnoreCase(def.getLanguage());
    }

    public static String t(String en, String vi) {
        return isVietnamese() ? vi : en;
    }

    public static String featureTitle(GmailPatchFeature feature) {
        if (feature == null) return "";
        return isVietnamese() ? feature.titleVi : feature.titleEn;
    }

    public static String featureDesc(GmailPatchFeature feature) {
        if (feature == null) return "";
        return isVietnamese() ? feature.descVi : feature.descEn;
    }

    public static String sectionTitle(GmailPatchFeature.Category category) {
        if (category == null) return "";
        return isVietnamese() ? category.vi : category.en;
    }

    public static String foldForSearch(String input) {
        if (input == null || input.isEmpty()) return "";
        String norm = Normalizer.normalize(input, Normalizer.Form.NFKD);
        StringBuilder sb = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            char c = norm.charAt(i);
            if (c == '\u0111' || c == '\u0110') {
                sb.append('d');
            } else if (Character.getType(c) != Character.NON_SPACING_MARK) {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
