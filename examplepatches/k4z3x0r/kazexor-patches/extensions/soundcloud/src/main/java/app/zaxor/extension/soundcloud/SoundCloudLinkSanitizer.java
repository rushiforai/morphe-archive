/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudLinkSanitizer.java

package app.zaxor.extension.soundcloud;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SoundCloudLinkSanitizer {

    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s\"'<>]+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "igshid", "si", "ref", "ref_src", "ref_url", "share_id",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "af_dp", "af_web_dp", "af_channel", "adjust_t", "adjust_campaign", "mibextid",
            "in", " in_system_playlist"
    ));

    private SoundCloudLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = rawUrl.trim();
        int qIdx = current.indexOf('?');
        if (qIdx < 0) return current;
        String base = current.substring(0, qIdx);
        String tail = current.substring(qIdx + 1);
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
            String k = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.US);
            if (TRACKING_PARAMS.contains(k) || k.startsWith("utm_") || k.startsWith("af_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String sanitizeUrlsInText(String rawText) {
        if (rawText == null || rawText.isEmpty() || !rawText.contains("http")) return rawText;
        Matcher m = HTTP_URL_PATTERN.matcher(rawText);
        StringBuffer sb = new StringBuffer(rawText.length());
        boolean changed = false;
        while (m.find()) {
            String raw = m.group();
            String clean = sanitizeUrl(raw);
            if (!raw.equals(clean)) {
                changed = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(clean));
        }
        if (!changed) return rawText;
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Extracts and sanitizes the primary SoundCloud/HTTP URL from native share copy
     * (e.g. "Listen to ... on SoundCloud: https://on.soundcloud.com/..."), returning URL-only.
     */
    public static String extractCleanUrlOnly(String rawText) {
        if (rawText == null || rawText.isEmpty() || !rawText.contains("http")) return rawText;
        Matcher m = HTTP_URL_PATTERN.matcher(rawText);
        if (m.find()) {
            return sanitizeUrl(m.group());
        }
        return rawText;
    }

    public static String appendPlaybackTimestampFragment(String url, long positionMs) {
        if (url == null || url.isEmpty() || positionMs < 1000L) return url;
        if (url.contains("#t=")) return url;
        long totalSec = positionMs / 1000L;
        long mins = totalSec / 60L;
        long secs = totalSec % 60L;
        String stamp = mins > 0L
                ? String.format(Locale.US, "#t=%dm%02ds", mins, secs)
                : String.format(Locale.US, "#t=%ds", secs);
        return url + stamp;
    }

    public static boolean isSuspiciousPhishingUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            URI u = URI.create(sanitizeUrl(url));
            String host = u.getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.US);
            if (lower.contains("xn--")) return true;
            if (lower.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) return true;
        } catch (Throwable ignored) {}
        return false;
    }
}
