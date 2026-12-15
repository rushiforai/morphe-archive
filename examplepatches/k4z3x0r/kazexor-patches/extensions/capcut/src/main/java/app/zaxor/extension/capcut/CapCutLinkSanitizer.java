/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutLinkSanitizer.java
// Java / Android API 26+ / Offline URL sanitizer & phishing guard for CapCut template links

package app.zaxor.extension.capcut;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class CapCutLinkSanitizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
            "tt_from", "tt_medium", "share_id", "sender_device", "u_code", "sec_uid",
            "fbclid", "gclid", "si"
    ));

    private CapCutLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String url = rawUrl.trim();
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        String base = url.substring(0, qIdx);
        String tail = url.substring(qIdx + 1);
        String fragment = "";
        int hashIdx = tail.indexOf('#');
        if (hashIdx >= 0) {
            fragment = tail.substring(hashIdx);
            tail = tail.substring(0, hashIdx);
        }
        StringBuilder kept = new StringBuilder();
        for (String pair : tail.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.US);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("tt_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static boolean isSuspiciousPhishingUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            URI u = URI.create(sanitizeUrl(url));
            String host = u.getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.US);
            return lower.contains("xn--") || lower.matches("^\\d{1,3}(\\.\\d{1,3}){3}$");
        } catch (Throwable ignored) {
            return false;
        }
    }
}
