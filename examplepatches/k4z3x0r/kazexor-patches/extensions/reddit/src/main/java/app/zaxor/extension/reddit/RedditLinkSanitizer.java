/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditLinkSanitizer.java

package app.zaxor.extension.reddit;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RedditLinkSanitizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "igshid", "si", "ref", "ref_src", "ref_url", "ref_source", "ref_campaign",
            "share_id", "rdt", "correlation_id", "utm_source", "utm_medium", "utm_campaign", "utm_term",
            "utm_content", "utm_id", "utm_name", "af_dp", "af_web_dp", "af_channel", "adjust_t",
            "adjust_campaign", "mibextid", "$deep_link", "$android_deeplink_path", "$ios_deeplink_path",
            "$og_redirect", "deep_link_value"
    ));

    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s\"'<>]+");

    private RedditLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = unwrapOutboundRedirect(rawUrl.trim());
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
                    || k.startsWith("$")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String sanitizeShareUrl(String rawUrl) {
        return sanitizeShareUrl(rawUrl, RedditSettings.getShareHostRewriteMode());
    }

    public static String sanitizeShareUrl(String rawUrl, String hostRewriteMode) {
        String cleaned = sanitizeUrl(rawUrl);
        if (cleaned == null || cleaned.isEmpty()) return cleaned;
        if (hostRewriteMode == null || "off".equalsIgnoreCase(hostRewriteMode) || hostRewriteMode.isEmpty()) {
            return cleaned;
        }
        String targetHost = hostRewriteMode.trim().toLowerCase(Locale.US);
        if (!"old.reddit.com".equals(targetHost)
                && !"vxreddit.com".equals(targetHost)
                && !"rxddit.com".equals(targetHost)) {
            return cleaned;
        }
        return cleaned.replaceFirst("(?i)^https?://(?:www\\.|new\\.|np\\.)?reddit\\.com(?=/|$)", "https://" + targetHost);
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
            String cleaned = sanitizeShareUrl(found);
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

    private static String unwrapOutboundRedirect(String url) {
        try {
            String lower = url.toLowerCase(Locale.US);
            if (!lower.startsWith("https://out.reddit.com/") && !lower.startsWith("http://out.reddit.com/")) {
                return url;
            }
            int qIdx = url.indexOf('?');
            if (qIdx < 0) return url;
            for (String pair : url.substring(qIdx + 1).split("&")) {
                int eq = pair.indexOf('=');
                if (eq > 0 && "url".equalsIgnoreCase(pair.substring(0, eq))) {
                    String decoded = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                    if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
                        return decoded;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return url;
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
