/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteLinkSanitizer.java
// Java / Android API 26+ / Pure URL redirect unwrapper & Facebook tracking parameter stripper

package app.zaxor.extension.fblite;

import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class FbLiteLinkSanitizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid",
            "__cft__[0]",
            "__cft__",
            "__tn__",
            "mibextid",
            "ref",
            "ref_src",
            "ref_url",
            "refid",
            "sfnsn",
            "eav",
            "paipv",
            "utm_source",
            "utm_medium",
            "utm_campaign",
            "utm_term",
            "utm_content",
            "utm_id",
            "h",
            "__xts__[0]",
            "__xts__"
    ));

    private FbLiteLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null) return null;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return rawUrl;
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return rawUrl;
        }
        String current = unwrapFacebookRedirect(trimmed);
        return stripTrackingQueryParams(current);
    }

    public static String unwrapFacebookRedirect(String url) {
        if (url == null) return null;
        String lower = url.toLowerCase(Locale.US);
        if (!lower.contains("l.facebook.com/l.php")
                && !lower.contains("lm.facebook.com/l.php")
                && !lower.contains("m.facebook.com/flx/warn")) {
            return url;
        }
        int qIdx = url.indexOf('?');
        if (qIdx < 0 || qIdx + 1 >= url.length()) return url;
        String query = url.substring(qIdx + 1);
        int hashIdx = query.indexOf('#');
        if (hashIdx >= 0) query = query.substring(0, hashIdx);
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq <= 0) continue;
            String k = pair.substring(0, eq);
            if ("u".equals(k)) {
                String encoded = pair.substring(eq + 1);
                try {
                    String decoded = URLDecoder.decode(encoded, "UTF-8");
                    if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
                        return decoded;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return url;
    }

    public static String stripTrackingQueryParams(String url) {
        if (url == null) return null;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + fragment;

        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String rawKey = eq >= 0 ? pair.substring(0, eq) : pair;
            String decodedKey = rawKey;
            try {
                decodedKey = URLDecoder.decode(rawKey, "UTF-8");
            } catch (Throwable ignored) {
            }
            String lowerKey = decodedKey.toLowerCase(Locale.US);
            if (isTrackingParam(lowerKey)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    private static boolean isTrackingParam(String lowerKey) {
        if (TRACKING_PARAMS.contains(lowerKey)) return true;
        return lowerKey.startsWith("utm_")
                || lowerKey.startsWith("__cft__")
                || lowerKey.startsWith("__xts__")
                || lowerKey.startsWith("fb_action_");
    }
}
