// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import java.util.Locale;

/**
 * Gif IDs. The apps keep the case of IDs they take from links and media URLs
 * ({@code redgifs.com/watch/PeskyShinyHarvestmouse}, {@code BothPrivatePigeon-mobile.mp4}), and the API answers 404
 * for any but lowercase.
 */
public final class RedgifsGifs {
    private RedgifsGifs() {}

    /** The ID lowercased, or null for anything that isn't a plain ID. */
    public static String id(String segment) {
        if (segment == null || !segment.matches("[A-Za-z0-9]+")) return null;
        return segment.toLowerCase(Locale.ROOT);
    }

    /** The lowercased ID in an API lookup URL, {@code https://api.redgifs.com/v2/gifs/<id>?user-addr=…}, or null. */
    public static String idFromApiUrl(String url) {
        if (url == null || !url.startsWith(RedgifsApi.GIF_URL)) return null;
        String rest = url.substring(RedgifsApi.GIF_URL.length());
        int end = rest.length();
        for (char stop : new char[] {'?', '/', '#'}) {
            int at = rest.indexOf(stop);
            if (at >= 0 && at < end) end = at;
        }
        return id(rest.substring(0, end));
    }
}
