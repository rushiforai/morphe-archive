/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsLinkSanitizer.java

package app.zaxor.extension.threads;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ThreadsLinkSanitizer {

    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s\"'<>]+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "xmt", "igsh", "igshid", "fbclid", "gclid", "si", "slof", "ref", "ref_src",
            "ref_url", "share_id", "share_url", "rdid", "utm_source", "utm_medium",
            "utm_campaign", "utm_term", "utm_content", "utm_id", "af_dp", "af_web_dp",
            "af_channel", "adjust_t", "adjust_campaign", "mibextid"
    ));

    private static final Set<String> SHIM_HOSTS = new HashSet<>(Arrays.asList(
            "l.threads.com", "l.threads.net", "l.instagram.com", "l.facebook.com", "lm.facebook.com"
    ));

    private ThreadsLinkSanitizer() {}

    public static String unwrapLinkShim(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = rawUrl.trim();
        for (int hop = 0; hop < 2; hop++) {
            try {
                URI u = URI.create(current);
                String host = u.getHost();
                if (host == null || !SHIM_HOSTS.contains(host.toLowerCase(Locale.US))) {
                    break;
                }
                String query = u.getRawQuery();
                if (query == null || query.isEmpty()) break;
                String next = null;
                for (String pair : query.split("&")) {
                    int eq = pair.indexOf('=');
                    if (eq <= 0) continue;
                    String k = pair.substring(0, eq).toLowerCase(Locale.US);
                    if ("u".equals(k) || "url".equals(k)) {
                        String rawVal = pair.substring(eq + 1).replace("+", "%2B");
                        String decoded = URLDecoder.decode(rawVal, "UTF-8").trim();
                        if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
                            next = decoded;
                            break;
                        }
                    }
                }
                if (next == null || next.equals(current)) break;
                current = next;
            } catch (Throwable ignored) {
                break;
            }
        }
        return current;
    }

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = unwrapLinkShim(rawUrl.trim());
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
            if (TRACKING_PARAMS.contains(k) || k.startsWith("utm_") || k.startsWith("af_") || k.startsWith("__cft__")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String sanitizeTextWithLinks(String rawText) {
        if (rawText == null || rawText.isEmpty() || !rawText.contains("http")) return rawText;
        Matcher matcher = HTTP_URL_PATTERN.matcher(rawText);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (matcher.find()) {
            String matched = matcher.group();
            String cleaned = sanitizeUrl(matched);
            if (cleaned != null && !cleaned.equals(matched)) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
                changed = true;
            } else {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matched));
            }
        }
        if (!changed) return rawText;
        matcher.appendTail(sb);
        return sb.toString();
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
