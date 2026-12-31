/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailLinks.java
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.Links
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Upgraded for Gmail X0R with live Settings toggle, expanded tracker parameters & external browser routing.

package app.zaxor.extension.gmail;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;

import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailLinks {

    private static final String GMAIL_LINK = "gmail-link:";

    private static final String[] TRACKERS = {
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid", "igshid", "ttclid",
            "mc_cid", "mc_eid", "_hsenc", "_hsmi", "mkt_tok", "vero_id", "oly_enc_id", "oly_anon_id",
            "rb_clickid", "s_cid", "spm", "si", "ref_src", "ref_url",
    };

    private GmailLinks() {
    }

    /**
     * Hooked at entry of {@code AbstractConversationWebViewClient.shouldOverrideUrlLoading(WebView, String)}.
     * Unwraps google.com/url click redirects and strips tracking parameters when Strip Link Trackers is enabled,
     * preserving suspicious-link phishing warnings ({@code safeRedirectReason=}).
     */
    public static String clean(String url) {
        if (url == null || !GmailSettings.isActive(GmailPatchFeature.STRIP_LINK_TRACKERS)) {
            return url;
        }
        return cleanUnconditional(url);
    }

    /** Pure-JVM testable cleaner without Settings dependency. */
    public static String cleanAlways(String url) {
        return cleanUnconditional(url);
    }

    /** Pure-JVM testable cleaner without Settings dependency. */
    public static String cleanUnconditional(String url) {
        if (url == null) return null;
        try {
            if (url.startsWith(GMAIL_LINK)) return cleanGmailLink(url);
            return cleanWeb(url);
        } catch (Throwable t) {
            return url;
        }
    }

    /** Returns true when a gmail-link:// URL carries Gmail's phishing/suspicious-link warning flag. */
    public static boolean hasPhishingWarning(String url) {
        if (url == null || !url.startsWith(GMAIL_LINK)) return false;
        int q = url.indexOf('?');
        if (q < 0) return false;
        for (String pair : url.substring(q + 1).split("&")) {
            if (pair.startsWith("safeRedirectReason=")) {
                return true;
            }
        }
        return false;
    }

    /** Extracts and cleans the destination http(s) URL for the External Link Safety Guard preview. */
    public static String extractCleanPreviewUrl(String url) {
        return extractSafeExternalTarget(url);
    }

    /**
     * When External Link Safety Guard is active and a link has no phishing warning, opens clean http(s) URLs
     * via the user's system browser handler if explicitly requested.
     */
    public static boolean maybeOpenExternalBrowser(WebView webView, String url) {
        if (webView == null || url == null || !GmailSettings.isActive(GmailPatchFeature.EXTERNAL_LINK_GUARD)) {
            return false;
        }
        try {
            String target = extractSafeExternalTarget(url);
            if (target == null) return false;
            Context ctx = webView.getContext();
            if (ctx == null) return false;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            GmailLogger.warn("GmailLinks", "External browser launch fell back to Gmail", t);
            return false;
        }
    }

    /**
     * Strictly validates an external http(s) URL against WHATWG backslash/userinfo authority
     * confusion (e.g. {@code https://evil.com\@accounts.google.com/}) and formats Punycode
     * indicators for non-ASCII IDN hosts. Returns {@code null} on any malformed or ambiguous URL.
     */
    public static String extractVerifiedDisplayHost(String url) {
        if (!isHttpUrl(url)) return null;
        int schemeEnd = url.indexOf("://");
        if (schemeEnd < 0) return null;
        int authStart = schemeEnd + 3;
        int authEnd = url.length();
        for (int i = authStart; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                authEnd = i;
                break;
            }
            // Reject control chars, whitespace, backslashes (\), or userinfo (@) in raw authority
            if (c <= 0x20 || c == '\\' || c == '@') {
                return null;
            }
        }
        if (authEnd <= authStart) return null;
        java.net.URI strictUri;
        try {
            strictUri = new java.net.URI(url);
        } catch (Throwable ignored) {
            return null;
        }
        if (strictUri.getRawUserInfo() != null) return null;
        String strictHost = strictUri.getHost();
        if (strictHost == null || strictHost.isEmpty()) return null;
        String lowerScheme = strictUri.getScheme() == null ? "" : strictUri.getScheme().toLowerCase(Locale.ROOT);
        if (!"http".equals(lowerScheme) && !"https".equals(lowerScheme)) return null;
        try {
            String androidHost = Uri.parse(url).getHost();
            if (androidHost != null && !strictHost.equalsIgnoreCase(androidHost)) {
                return null;
            }
        } catch (Throwable ignored) {
            // Pure JVM unit tests without Robolectric Android Uri stub
        }
        try {
            String asciiHost = java.net.IDN.toASCII(strictHost);
            String unicodeHost = java.net.IDN.toUnicode(asciiHost);
            if (!asciiHost.equalsIgnoreCase(unicodeHost) || asciiHost.toLowerCase(Locale.ROOT).contains("xn--")) {
                return unicodeHost + " (Punycode: " + asciiHost + ")";
            }
            return asciiHost;
        } catch (Throwable ignored) {
            return strictHost;
        }
    }

    static String extractSafeExternalTarget(String url) {
        if (url == null || url.isEmpty()) return null;
        if (url.startsWith(GMAIL_LINK)) {
            int q = url.indexOf('?');
            if (q < 0) return null;
            String[] pairs = url.substring(q + 1).split("&");
            String inner = null;
            for (String pair : pairs) {
                if (pair.startsWith("safeRedirectReason=")) {
                    // Always preserve Gmail's phishing/suspicious-link warning dialog!
                    return null;
                }
                if (pair.startsWith("url=")) {
                    inner = decodePercent(pair.substring(4));
                }
            }
            if (inner == null) return null;
            String cleaned = cleanWeb(inner);
            return extractVerifiedDisplayHost(cleaned) != null ? cleaned : null;
        }
        String cleaned = cleanWeb(url);
        return extractVerifiedDisplayHost(cleaned) != null ? cleaned : null;
    }

    private static boolean isHttpUrl(String s) {
        if (s == null) return false;
        String lower = s.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private static String cleanGmailLink(String url) {
        int at = url.indexOf('?');
        if (at < 0) return url;
        String[] pairs = url.substring(at + 1).split("&");
        boolean warning = false;
        for (String pair : pairs) {
            if (pair.startsWith("safeRedirectReason=")) {
                warning = true;
                break;
            }
        }
        StringBuilder out = new StringBuilder(url.substring(0, at + 1));
        boolean first = true;
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            if (!warning && pair.startsWith("safeRedirectUrl=")) continue;
            if (pair.startsWith("url=")) {
                String decoded = decodePercent(pair.substring(4));
                pair = "url=" + encodePercent(cleanWeb(decoded));
            }
            if (!first) out.append('&');
            out.append(pair);
            first = false;
        }
        return out.toString();
    }

    private static String cleanWeb(String url) {
        if (url == null) return null;
        try {
            String out = url;
            for (int i = 0; i < 3; i++) {
                String inner = unwrap(out);
                if (inner == null) break;
                out = inner;
            }
            return strip(out);
        } catch (Throwable t) {
            return url;
        }
    }

    private static String unwrap(String url) {
        java.net.URI uri;
        try {
            uri = java.net.URI.create(url);
        } catch (IllegalArgumentException e) {
            return null;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null) return null;
        scheme = scheme.toLowerCase(Locale.ROOT);
        host = host.toLowerCase(Locale.ROOT);
        if (!"http".equals(scheme) && !"https".equals(scheme)) return null;
        if (!"google.com".equals(host) && !"www.google.com".equals(host)) return null;
        if (!"/url".equals(uri.getPath())) return null;
        String rawQuery = uri.getRawQuery();
        if (rawQuery == null || rawQuery.isEmpty()) return null;
        String target = queryParam(rawQuery, "q");
        if (target == null || target.isEmpty()) target = queryParam(rawQuery, "url");
        if (target == null) return null;
        return isHttpUrl(target) ? target : null;
    }

    private static String queryParam(String rawQuery, String wanted) {
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq <= 0) continue;
            String k = decodePercent(pair.substring(0, eq));
            if (wanted.equals(k)) {
                return decodePercent(pair.substring(eq + 1));
            }
        }
        return null;
    }

    private static String strip(String url) {
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        String lowerPrefix = url.substring(0, Math.min(8, url.length())).toLowerCase(Locale.ROOT);
        if (!lowerPrefix.startsWith("http://") && !lowerPrefix.startsWith("https://")) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String beforeQuery = url.substring(0, qIdx);
        String rawQuery = hashIdx < 0 ? url.substring(qIdx + 1) : url.substring(qIdx + 1, hashIdx);
        String fragment = hashIdx < 0 ? "" : url.substring(hashIdx);
        if (rawQuery.isEmpty()) return url;

        StringBuilder kept = new StringBuilder();
        boolean dropped = false;
        for (String pair : rawQuery.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String name = decodePercent(eq < 0 ? pair : pair.substring(0, eq)).toLowerCase(Locale.ROOT);
            if (isTrackerParam(name)) {
                dropped = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (!dropped) return url;
        if (kept.length() == 0) return beforeQuery + fragment;
        return beforeQuery + "?" + kept + fragment;
    }

    private static boolean isTrackerParam(String name) {
        if (name.startsWith("utm_")) return true;
        for (String t : TRACKERS) {
            if (t.equals(name)) return true;
        }
        return false;
    }

    private static String decodePercent(String s) {
        try {
            return java.net.URLDecoder.decode(s.replace("+", "%2B"), "UTF-8");
        } catch (Throwable ignored) {
            return s;
        }
    }

    private static String encodePercent(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (Throwable ignored) {
            return s;
        }
    }
}
