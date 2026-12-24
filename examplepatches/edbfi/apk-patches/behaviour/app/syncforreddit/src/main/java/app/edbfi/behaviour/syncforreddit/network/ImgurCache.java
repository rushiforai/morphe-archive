// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.network;

import java.util.List;
import java.util.Locale;

/**
 * How long Sync's Volley cache keeps an answer from Imgur's API. Volley keeps only the last field of a repeated header
 * and compares {@code no-store} and {@code no-cache} case-sensitively, so the answer gets one {@code Cache-Control}
 * field that says what all of Imgur's fields together say.
 */
public final class ImgurCache {
    // Imgur sends no cache headers, so the app would store its answers already expired: it would ask again on every
    // open and forget the album page it was on. An hour, as the app caches its own gallery answers.
    public static final String DEFAULT = "max-age=3600";

    private ImgurCache() {}

    /**
     * The {@code Cache-Control} value to set on an answer, or null to leave its headers as they are. Takes every
     * {@code Cache-Control} and {@code Pragma} field of the answer, in order, and whether it has an {@code Expires}.
     * Any {@code no-store} or {@code no-cache} directive, in any case, wins; repeated fields become one; a 200 that says
     * nothing about caching gets {@link #DEFAULT}.
     */
    public static String cacheControl(int status, List<String> cacheControl, List<String> pragma, boolean expires) {
        boolean noStore = false;
        boolean noCache = false;
        for (String field : cacheControl) {
            noStore |= hasDirective(field, "no-store");
            noCache |= hasDirective(field, "no-cache");
        }
        // HTTP/1.0's Pragma, read for the same directives, as OkHttp reads it.
        for (String field : pragma) {
            noStore |= hasDirective(field, "no-store");
            noCache |= hasDirective(field, "no-cache");
        }
        if (noStore) return "no-store";
        if (noCache) return "no-cache";
        if (cacheControl.size() > 1) {
            StringBuilder combined = new StringBuilder(cacheControl.get(0));
            for (int i = 1; i < cacheControl.size(); i++) combined.append(", ").append(cacheControl.get(i));
            return combined.toString();
        }
        if (status == 200 && cacheControl.isEmpty() && pragma.isEmpty() && !expires) return DEFAULT;
        return null;
    }

    /** Whether the field holds the directive, with or without a value. Commas inside quoted values don't split. */
    static boolean hasDirective(String field, String directive) {
        if (field == null) return false;
        int i = 0;
        int length = field.length();
        while (i < length) {
            int start = i;
            while (i < length && "=,;".indexOf(field.charAt(i)) < 0) i++;
            if (field.substring(start, i).trim().toLowerCase(Locale.ROOT).equals(directive)) return true;
            if (i < length && field.charAt(i) == '=') {
                i++;
                while (i < length && (field.charAt(i) == ' ' || field.charAt(i) == '\t')) i++;
                if (i < length && field.charAt(i) == '"') {
                    i++;
                    while (i < length && field.charAt(i) != '"') i += field.charAt(i) == '\\' ? 2 : 1;
                    i++;
                }
                while (i < length && ",;".indexOf(field.charAt(i)) < 0) i++;
            }
            i++;
        }
        return false;
    }
}
