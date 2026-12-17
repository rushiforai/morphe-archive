/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookLinkSanitizer.java
// Java / Android API 26+ / Offline URL sanitizer, l.facebook.com unwrapper & anti-phishing guard

package app.zaxor.extension.facebook;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FacebookLinkSanitizer {

    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s\"'<>]+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "mibextid", "ref", "refsrc", "refid", "fref", "h", "__cft__[0]",
            "__tn__", "sfnsn", "rdid", "share_url", "utm_source", "utm_medium",
            "utm_campaign", "utm_term", "utm_content", "utm_id", "gclid", "igshid", "si",
            "igsh", "xmt", "fb_action_ids", "fb_action_types", "fb_source", "fb_ref"
    ));

    private FacebookLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = unwrapFacebookShim(rawUrl.trim());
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
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.US);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("__cft__")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String unwrapFacebookShim(String url) {
        if (url == null) return null;
        try {
            URI u = URI.create(url);
            String host = u.getHost();
            if (host != null && (host.equalsIgnoreCase("l.facebook.com")
                    || host.equalsIgnoreCase("lm.facebook.com")
                    || host.equalsIgnoreCase("l.messenger.com"))) {
                String query = u.getRawQuery();
                if (query != null) {
                    for (String pair : query.split("&")) {
                        if (pair.startsWith("u=")) {
                            String decoded = URLDecoder.decode(pair.substring(2), "UTF-8");
                            if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
                                return decoded;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return url;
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
            if ((lower.contains("faceb00k") || lower.contains("meta-verify") || lower.contains("vcb-"))
                    && !lower.endsWith(".facebook.com") && !lower.endsWith(".meta.com")) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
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

    public static String extractTargetDomain(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return "";
        try {
            URI u = URI.create(sanitizeUrl(rawUrl));
            String host = u.getHost();
            return host != null ? host.toLowerCase(Locale.US) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }
}
