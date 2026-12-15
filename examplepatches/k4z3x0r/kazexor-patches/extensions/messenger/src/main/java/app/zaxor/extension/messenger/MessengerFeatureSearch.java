/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

/** Normalize each search query once per list refresh, independently of the settings UI. */
final class MessengerFeatureSearch {
    private final String query;
    private final String[] tokens;

    MessengerFeatureSearch(String rawQuery) {
        query = normalizeSearchText(rawQuery);
        tokens = query.isEmpty() ? new String[0] : query.split("\\s+");
    }

    boolean isEmpty() {
        return query.isEmpty();
    }

    boolean matches(MessengerPatchFeature f) {
        if (f == null) return false;
        if (isEmpty()) return true;
        String hay = normalizeSearchText(
                f.titleVi + " " + f.titleEn + " " + f.descVi + " " + f.descEn + " " + f.id + " " + f.prefKey);
        if (hay.contains(query)) return true;
        for (String token : tokens) {
            if (hay.contains(token)) continue;
            if (token.length() >= 4 && token.endsWith("s")
                    && hay.contains(token.substring(0, token.length() - 1))) continue;
            if (token.length() >= 3 && hay.contains(token + "s")) continue;
            return false;
        }
        return true;
    }

    private static String normalizeSearchText(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String folded = MessengerI18n.fold(raw);
        if (folded.isEmpty()) return "";
        return folded.replace('_', ' ').replace('-', ' ').trim();
    }
}
