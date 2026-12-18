/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicLinkSanitizer.java

package app.zaxor.extension.amazonmusic;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class AmazonMusicLinkSanitizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "ref", "ref_", "tag", "qid", "sr", "keywords", "linkcode", "camp", "creative",
            "creativeasin", "dplnk", "si", "fbclid", "gclid", "mcid", "pf_rd_p", "pf_rd_r",
            "pd_rd_w", "pd_rd_r", "pd_rd_wg", "utm_source", "utm_medium", "utm_campaign",
            "utm_term", "utm_content", "utm_id", "referrer", "marketplaceid"
    ));

    private static final Pattern RAW_IPV4 = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}$");

    private AmazonMusicLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        String trimmed = rawUrl.trim();
        int qIdx = trimmed.indexOf('?');
        if (qIdx < 0) return trimmed;
        int hashIdx = trimmed.indexOf('#', qIdx);
        String base = trimmed.substring(0, qIdx);
        String query = hashIdx >= 0 ? trimmed.substring(qIdx + 1, hashIdx) : trimmed.substring(qIdx + 1);
        String frag = hashIdx >= 0 ? trimmed.substring(hashIdx) : "";

        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("pf_rd_") || key.startsWith("pd_rd_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.length() > 0 ? base + "?" + kept + frag : base + frag;
    }

    public static boolean isSuspiciousPhishingUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        try {
            URI uri = URI.create(rawUrl.trim());
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.ROOT);
            if (lower.contains("xn--")) return true;
            if (RAW_IPV4.matcher(lower).matches() && !lower.startsWith("127.") && !lower.startsWith("192.168.")) {
                return true;
            }
            return lower.contains("@");
        } catch (Throwable ignored) {
            return false;
        }
    }
}
