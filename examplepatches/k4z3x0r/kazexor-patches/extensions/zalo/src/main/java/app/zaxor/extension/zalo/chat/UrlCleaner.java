/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Strips tracking query parameters (UTM, fbclid, gclid, zarsrc, ttclid, igshid, si, etc.) from
 * HTTP/HTTPS links before opening them in Zalo's in-app browser or an external browser.
 * Pure Java string parser: preserves untouched query parameters and fragments verbatim.
 */
public final class UrlCleaner {
    private UrlCleaner() { }

    private static final String TAG = "UrlCleaner";

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "fbclid", "gclid", "gbraid", "wbraid", "dclid", "yclid", "msclkid", "ttclid", "twclid",
        "li_fat_id", "igshid", "igsh", "si", "mc_cid", "mc_eid", "_hsenc", "_hsmi", "hsctatracking",
        "ref_src", "ref_url", "zarsrc", "zalo_ref", "zalo_share", "gidzl", "spm", "scm", "_ga", "_gl",
        "mkt_tok", "vero_id", "oly_enc_id", "oly_anon_id", "s_cid", "icid", "zanpid", "epik", "scid",
        "irclickid", "wickedid", "rb_clickid", "utm",
        // Unambiguous e-commerce & social tracking parameters
        "sp_atk", "xptdk", "tt_medium", "tt_content",
        "share_app_id", "share_link_id", "is_from_webapp", "sender_device", "sender_web_id",
        "click_id", "clickid", "source_caller", "shortlink", "is_retargeting"
    )));

    private static final String[] TRACKING_PREFIXES = {
        "utm_", "mtm_", "pk_", "hsa_", "pf_rd_", "pd_rd_"
    };

    private static final Set<String> X_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "x.com", "www.x.com", "twitter.com", "www.twitter.com", "mobile.twitter.com"
    )));

    private static final Set<String> YOUTUBE_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "pp", "feature"
    )));

    private static final Set<String> AMAZON_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "qid", "sr", "linkcode", "ref_"
    )));

    private static final Set<String> TIKTOK_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "_r", "_t", "u_code", "preview_pb"
    )));

    public static boolean isEnabled(Context context) {
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.CLEAN_TRACKING_URLS, true);
    }

    /** Hook entry point for smali / callers without an explicit Context. */
    public static String cleanIfEnabled(String url) {
        Context context = ZaloEnv.appContext(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER);
        return cleanIfEnabled(context, url);
    }

    public static String cleanIfEnabled(Context context, String url) {
        if (url == null || url.isEmpty() || !isEnabled(context)) return url;
        try {
            String cleaned = clean(url);
            if (!url.equals(cleaned)) {
                ZaxorLog.d(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER, TAG, "stripped tracking params");
            }
            return cleaned;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER, TAG, "url clean failed", failure);
            return url;
        }
    }

    /** Pure RFC-safe redirect unwrapper + tracking parameter stripper (unit-tested directly). */
    public static String clean(String url) {
        if (url == null || url.isEmpty()) return url;
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return url;

        url = unwrapRedirect(url);
        lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return url;

        String host = extractHost(url);
        boolean isXHost = host != null && X_HOSTS.contains(host);
        boolean isYouTube = host != null && (host.equals("youtube.com") || host.endsWith(".youtube.com") || host.equals("youtu.be"));
        boolean isAmazon = host != null && (host.contains(".amazon.") || host.startsWith("amazon."));
        boolean isTikTok = host != null && (host.equals("tiktok.com") || host.endsWith(".tiktok.com"));
        boolean isOneLink = host != null && (host.equals("onelink.me") || host.endsWith(".onelink.me"));

        int hashIdx = url.indexOf('#');
        String beforeHash = hashIdx >= 0 ? url.substring(0, hashIdx) : url;
        String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";

        int queryIdx = beforeHash.indexOf('?');
        if (queryIdx < 0 || queryIdx == beforeHash.length() - 1) return url;

        String base = beforeHash.substring(0, queryIdx);
        String query = beforeHash.substring(queryIdx + 1);
        if (query.isEmpty()) return url;

        String[] parts = query.split("&", -1);
        StringBuilder kept = new StringBuilder(query.length());
        boolean removedAny = false;
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            boolean hostScopedTracker = (isXHost && ("s".equals(key) || "t".equals(key)))
                || (isYouTube && YOUTUBE_PARAMS.contains(key))
                || (isAmazon && AMAZON_PARAMS.contains(key))
                || (isTikTok && TIKTOK_PARAMS.contains(key))
                || (!isOneLink && key.startsWith("af_") && !"af_dp".equals(key) && !"af_web_dp".equals(key));
            if (isTrackingParam(key) || hostScopedTracker) {
                removedAny = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!removedAny) return url;
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    /** Safely unwraps known Facebook/Google redirect links to their direct HTTP/HTTPS destination. */
    static String unwrapRedirect(String url) {
        if (url == null || url.isEmpty() || containsUnsafeChars(url)) return url;
        String host = extractHost(url);
        if (host == null) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        String path = extractPath(url, qIdx);
        String targetParam = null;
        if (("l.facebook.com".equals(host) || "lm.facebook.com".equals(host) || "m.facebook.com".equals(host))
                && "/l.php".equals(path)) {
            targetParam = "u";
        } else if (("www.google.com".equals(host) || "google.com".equals(host)) && "/url".equals(path)) {
            targetParam = "q";
        }
        if (targetParam == null) return url;

        int hashIdx = url.indexOf('#', qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String rawTarget = findQueryParam(query, targetParam);
        if (rawTarget == null && "q".equals(targetParam)) {
            rawTarget = findQueryParam(query, "url");
        }
        if (rawTarget == null || rawTarget.isEmpty()) return url;
        String decoded = urlDecodeSafe(rawTarget);
        if (decoded == null || containsUnsafeChars(decoded)) return url;
        // Strictly allow only public http/https targets with zero userInfo, backslashes, or Bidi overrides.
        String targetHost = extractHost(decoded);
        if (targetHost == null || targetHost.isEmpty() || isPrivateOrLoopbackHost(targetHost)) return url;
        String decLower = decoded.toLowerCase(Locale.ROOT);
        if (!decLower.startsWith("http://") && !decLower.startsWith("https://")) return url;
        return decoded;
    }

    private static boolean containsUnsafeChars(String s) {
        if (s == null) return true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= 0x20 || c == 0x7F || c == '\\') return true;
            if ((c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)
                    || c == 0x200E || c == 0x200F || c == 0x061C) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPrivateOrLoopbackHost(String host) {
        if (host == null || host.isEmpty()) return true;
        if ("localhost".equals(host) || host.endsWith(".localhost") || "0.0.0.0".equals(host)) return true;
        if (host.indexOf(':') >= 0) return true; // Reject IPv6 literals for unwrapped redirect targets.
        String[] parts = host.split("\\.");
        if (parts.length == 4) {
            try {
                int a = Integer.parseInt(parts[0]);
                int b = Integer.parseInt(parts[1]);
                int c = Integer.parseInt(parts[2]);
                int d = Integer.parseInt(parts[3]);
                if (a >= 0 && a <= 255 && b >= 0 && b <= 255 && c >= 0 && c <= 255 && d >= 0 && d <= 255) {
                    if (a == 0 || a == 10 || a == 127) return true;
                    if (a == 169 && b == 254) return true;
                    if (a == 192 && b == 168) return true;
                    if (a == 172 && b >= 16 && b <= 31) return true;
                }
            } catch (NumberFormatException ignored) { }
        }
        return false;
    }

    private static String extractHost(String url) {
        if (url == null || containsUnsafeChars(url)) return null;
        try {
            java.net.URI uri = new java.net.URI(url);
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) return null;
            if (uri.getRawUserInfo() != null) return null;
            String host = uri.getHost();
            if (host == null || host.isEmpty() || !host.matches("[A-Za-z0-9.-]+")) return null;
            return host.toLowerCase(Locale.ROOT);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String extractPath(String url, int queryIdx) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String path = uri.getRawPath();
            return path == null ? "" : path;
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String findQueryParam(String query, String wantedKey) {
        for (String part : query.split("&", -1)) {
            int eq = part.indexOf('=');
            if (eq <= 0) continue;
            if (wantedKey.equalsIgnoreCase(part.substring(0, eq))) {
                return part.substring(eq + 1);
            }
        }
        return null;
    }

    private static String urlDecodeSafe(String raw) {
        try {
            return java.net.URLDecoder.decode(raw, "UTF-8");
        } catch (IllegalArgumentException | java.io.UnsupportedEncodingException ignored) {
            return null;
        }
    }

    static boolean isTrackingParam(String lowerKey) {
        if (lowerKey == null || lowerKey.isEmpty()) return false;
        if (TRACKING_PARAMS.contains(lowerKey)) return true;
        for (String prefix : TRACKING_PREFIXES) {
            if (lowerKey.startsWith(prefix)) return true;
        }
        return false;
    }
}
