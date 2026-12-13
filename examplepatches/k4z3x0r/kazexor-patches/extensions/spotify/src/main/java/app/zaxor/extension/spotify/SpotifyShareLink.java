/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyShareLink.java
// Java 8 / Android API 26 / Pure share-link cleaner wired to SpotifySettings & live toggle.

package app.zaxor.extension.spotify;

import java.util.Locale;

@SuppressWarnings("unused")
public final class SpotifyShareLink {
    private SpotifyShareLink() {}

    private static boolean isTracking(String name, boolean keepContext) {
        String n = name.toLowerCase(Locale.ROOT);
        if (keepContext && n.equals("context")) return false;
        return n.startsWith("utm_") || n.equals("si") || n.equals("nd") || n.equals("dlsi")
                || n.equals("context") || n.equals("fbclid") || n.equals("gclid") || n.equals("igshid");
    }

    private static boolean isSpotifyShareHost(String host) {
        String h = host.toLowerCase(Locale.ROOT);
        return h.equals("open.spotify.com") || h.equals("play.spotify.com");
    }

    /** Called from patched bytecode and unit tests. Never throws; unknown input is returned unchanged. */
    public static String sanitize(String url) {
        if (!SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.SANITIZE_SHARE_LINKS)) {
            return url;
        }
        return sanitizeForce(url, SpotifySettings.isKeepShareContextEnabled());
    }

    /** Pure deterministic URL cleaner (testable without global toggle state). */
    public static String sanitizeForce(String url, boolean keepContext) {
        if (url == null || url.isEmpty()) return url;
        int schemeEnd = url.indexOf("://");
        if (schemeEnd <= 0) return url;
        String scheme = url.substring(0, schemeEnd).toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) return url;

        int hash = url.indexOf('#');
        String fragment = hash >= 0 ? url.substring(hash) : "";
        String beforeFragment = hash >= 0 ? url.substring(0, hash) : url;

        int hostStart = schemeEnd + 3;
        int hostEnd = hostStart;
        while (hostEnd < beforeFragment.length() && "/?:".indexOf(beforeFragment.charAt(hostEnd)) < 0) hostEnd++;
        if (hostEnd == hostStart || !isSpotifyShareHost(beforeFragment.substring(hostStart, hostEnd))) return url;

        int q = beforeFragment.indexOf('?');
        if (q < 0) return url;
        String base = beforeFragment.substring(0, q);
        String query = beforeFragment.substring(q + 1);

        StringBuilder kept = new StringBuilder();
        boolean removed = false;
        for (String pair : query.split("&", -1)) {
            if (pair.isEmpty()) { removed = true; continue; }
            int eq = pair.indexOf('=');
            String name = eq >= 0 ? pair.substring(0, eq) : pair;
            if (isTracking(name, keepContext)) { removed = true; continue; }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (!removed) return url;
        return base + (kept.length() > 0 ? "?" + kept : "") + fragment;
    }
}
