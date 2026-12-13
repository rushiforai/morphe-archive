/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import app.zaxor.aurora.AuroraI18n;

/**
 * Trilingual Vietnamese / Turkish / English localization + diacritic-insensitive search folding.
 */
public final class MessengerI18n {
    private MessengerI18n() {}

    public static boolean isVietnamese() {
        String lang = MessengerSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = MessengerSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String vi, String en) {
        String lang = MessengerSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    /**
     * Strips Vietnamese & Turkish diacritics (including đ/Đ and ı/İ) and lowercases for live search.
     */
    public static String fold(String input) {
        return AuroraI18n.foldForSearch(input);
    }
}
