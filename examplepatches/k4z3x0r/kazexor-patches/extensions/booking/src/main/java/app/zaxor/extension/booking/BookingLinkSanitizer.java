/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingLinkSanitizer.java

package app.zaxor.extension.booking;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BookingLinkSanitizer {

    private static final Pattern URL_IN_TEXT = Pattern.compile("https?://[^\\s<>\"']+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "aid", "label", "sid", "srpvid", "chal_t", "force_referer",
            "ucfs", "tracking_id", "dist", "sb_price_type", "srepoch", "srpisl",
            "from_sustainable_property_sr", "from", "share_synergy", "md_index",
            "fbclid", "gclid", "igshid", "si", "ref", "ref_src", "ref_url", "share_id",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "af_dp", "af_web_dp", "af_channel", "adjust_t", "adjust_campaign", "mibextid"
    ));

    private BookingLinkSanitizer() {}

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

    public static String sanitizeTextPayload(String text) {
        if (text == null || text.isEmpty()) return text;
        Matcher m = URL_IN_TEXT.matcher(text);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String raw = m.group();
            int end = raw.length();
            while (end > 0 && isTrailingPunct(raw.charAt(end - 1))) {
                end--;
            }
            String urlPart = raw.substring(0, end);
            String trail = raw.substring(end);
            String clean = sanitizeUrl(urlPart) + trail;
            if (!raw.equals(clean)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(clean));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    private static boolean isTrailingPunct(char c) {
        return c == '.' || c == ',' || c == ';' || c == ')' || c == ']' || c == '!';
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
