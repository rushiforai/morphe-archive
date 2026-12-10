/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosI18n.java
// Java / Android API 26+ / Bilingual VI/EN resolver and diacritic-free Vietnamese search helper

package app.zaxor.extension.photos;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class PhotosI18n {

    private PhotosI18n() {
    }

    public static boolean isVietnamese() {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String en, String vi) {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    public static String normalizeSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }
}
