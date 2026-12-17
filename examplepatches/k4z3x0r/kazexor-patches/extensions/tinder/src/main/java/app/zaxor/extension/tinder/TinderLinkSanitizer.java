/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderLinkSanitizer.java

package app.zaxor.extension.tinder;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TinderLinkSanitizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "igshid", "si", "ref", "ref_src", "ref_url", "share_id",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "af_dp", "af_web_dp", "af_channel", "adjust_t", "adjust_campaign", "mibextid",
            "deep_link_value", "_branch_match_id", "_branch_referrer", "$deep_link",
            "$android_url", "$ios_url", "$desktop_url", "attribution_id"
    ));

    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s\"'<>]+");

    private TinderLinkSanitizer() {}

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
            String rawKey = eq >= 0 ? pair.substring(0, eq) : pair;
            String k = decodeKeySafe(rawKey).toLowerCase(Locale.US);
            if (TRACKING_PARAMS.contains(k)
                    || k.startsWith("utm_")
                    || k.startsWith("af_")
                    || k.startsWith("_branch_")
                    || k.startsWith("$")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String sanitizeTextContainingUrls(String rawText) {
        if (rawText == null || rawText.isEmpty() || !rawText.contains("http")) {
            return rawText;
        }
        Matcher matcher = HTTP_URL_PATTERN.matcher(rawText);
        StringBuffer sb = new StringBuffer(rawText.length());
        boolean changed = false;
        while (matcher.find()) {
            String found = matcher.group();
            String cleaned = sanitizeUrl(found);
            if (!found.equals(cleaned)) {
                changed = true;
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) {
            return rawText;
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String decodeKeySafe(String key) {
        if (key == null || key.indexOf('%') < 0) return key != null ? key : "";
        try {
            return URLDecoder.decode(key, "UTF-8");
        } catch (Throwable ignored) {
            return key;
        }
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
