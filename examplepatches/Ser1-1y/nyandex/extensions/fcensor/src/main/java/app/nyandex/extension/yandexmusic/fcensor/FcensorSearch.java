/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The rules of the list's search, without Android classes, so the tests can run them. */
final class FcensorSearch {
    static final String ARTIST = "artist";
    static final String TRACK = "track";
    static final String ALBUM = "album";
    private static final String[] KINDS = {ARTIST, TRACK, ALBUM};
    /** The app's default filter, the mixed results. */
    private static final String TOP_FILTER = "top";

    private FcensorSearch() {
    }

    /** Lower case, ё as е, and only letters and digits separated by single spaces. */
    static String normalize(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase(Locale.ROOT).replace('ё', 'е');
        StringBuilder out = new StringBuilder(lower.length());
        boolean space = true;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                out.append(c);
                space = false;
            } else if (!space) {
                out.append(' ');
                space = true;
            }
        }
        return out.toString().trim();
    }

    /** Whether every word of the query is in the text; both are normalized. */
    static boolean matches(String text, String query) {
        for (String word : query.split(" ")) {
            if (!text.contains(word)) return false;
        }
        return true;
    }

    /**
     * The kinds of items a search request asks for, out of those the list has. {@code query} is
     * the request's parameters by name: {@code type} is a comma-separated list or {@code all},
     * {@code filter} is the filter chosen on the search screen, {@code contentType} is set by the
     * kids, podcasts and concerts searches, and {@code artistId} by the search inside an artist.
     */
    static Set<String> kinds(Map<String, String> query) {
        Set<String> kinds = new LinkedHashSet<>();
        if (!value(query, "contentType").isEmpty()) return kinds;
        List<String> types = Arrays.asList(value(query, "type").split(","));
        String filter = value(query, "filter");
        boolean filtered = !filter.isEmpty() && !filter.equals(TOP_FILTER);
        for (String kind : KINDS) {
            if (!types.contains("all") && !types.contains(kind)) continue;
            if (filtered && !filter.equals(kind)) continue;
            if (kind.equals(ARTIST) && !value(query, "artistId").isEmpty()) continue;
            kinds.add(kind);
        }
        return kinds;
    }

    static String value(Map<String, String> query, String name) {
        String value = query.get(name);
        return value != null ? value : "";
    }

    /** An id the catalog can have: the list's made-up ids are longer. */
    static boolean isCatalogId(String id) {
        if (id == null || id.isEmpty() || id.length() > 10) return false;
        for (int i = 0; i < id.length(); i++) {
            if (id.charAt(i) < '0' || id.charAt(i) > '9') return false;
        }
        return id.charAt(0) != '0';
    }
}
