/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Strips tracking query parameters from Reddit share URLs.
 */
public final class ShareLinkSanitizer {
    private static final Set<String> STRIPPED_PARAMS = new HashSet<>(Arrays.asList(
        "share_id",
        "utm_source",
        "utm_medium",
        "utm_name",
        "utm_term",
        "utm_content",
        "utm_campaign",
        "ref",
        "ref_source",
        "rdt",
        "rdt_cid",
        "correlation_id",
        "web3xcss"
    ));

    private ShareLinkSanitizer() {}

    /** Patched share-link builder: the cleaned link, or null to let Reddit build its own short link. */
    public static String sanitizeIfEnabled(String url) {
        if (url == null || !RedditPatchSettings.isSanitizeShareLinksEnabled()) return null;
        return sanitizeUrl(url);
    }

    public static String sanitizeUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        int queryIdx = url.indexOf('?');
        if (queryIdx < 0) {
            return url;
        }
        int fragmentIdx = url.indexOf('#', queryIdx);
        String base = url.substring(0, queryIdx);
        String query = fragmentIdx >= 0 ? url.substring(queryIdx + 1, fragmentIdx) : url.substring(queryIdx + 1);
        String fragment = fragmentIdx >= 0 ? url.substring(fragmentIdx) : "";

        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase();
            if (STRIPPED_PARAMS.contains(key) || key.startsWith("utm_")) {
                continue;
            }
            if (kept.length() > 0) {
                kept.append('&');
            }
            kept.append(pair);
        }

        if (kept.length() == 0) {
            return base + fragment;
        }
        return base + "?" + kept + fragment;
    }
}
