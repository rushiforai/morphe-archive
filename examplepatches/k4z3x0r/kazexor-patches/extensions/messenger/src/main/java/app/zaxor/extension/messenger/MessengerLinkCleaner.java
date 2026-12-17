/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.net.Uri;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 100% offline, non-root URL tracking sanitizer & Meta link-shim unwrapper.
 * Strips fbclid / utm_* / igsh / si / mibextid / share_url and unwraps l.facebook.com/l.php safely.
 */
@SuppressWarnings("unused")
public final class MessengerLinkCleaner {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "dclid", "yclid", "msclkid", "twclid",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "igsh", "igshid", "si", "mibextid", "rdid", "share_url", "share_id",
            "ref_src", "ref_url", "tt_from", "tt_medium", "is_from_webapp",
            "sender_device", "mc_cid", "mc_eid", "_branch_match_id", "_branch_referrer"
    ));

    private static final Set<String> EXTENDED_AD_ATTRIBUTION_PARAMS = new HashSet<>(Arrays.asList(
            "sfnsn", "fb_source", "fb_action_ids", "fb_action_types",
            "__cft__[0]", "__tn__", "ref", "fref", "h", "epa", "extid"
    ));

    private static final Set<String> SHIM_HOSTS = new HashSet<>(Arrays.asList(
            "l.facebook.com", "lm.facebook.com", "l.messenger.com", "l.instagram.com"
    ));

    private MessengerLinkCleaner() {}

    /** Entry point invoked by CleanTrackingUrlsPatch bytecode hook on MessengerBrowserLauncher. */
    public static Uri cleanUri(Uri uri) {
        if (uri == null) return null;
        if (!MessengerSettings.isActive(MessengerPatchFeature.CLEAN_TRACKING_URLS)
                && !MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_AD_ATTRIBUTION_LINKS)) {
            return uri;
        }
        try {
            String raw = uri.toString();
            String cleaned = cleanUrlString(raw);
            if (cleaned == null || cleaned.equals(raw)) {
                return uri;
            }
            return Uri.parse(cleaned);
        } catch (Throwable t) {
            MessengerLogger.w("cleanUri skipped: " + t.getMessage());
            return uri;
        }
    }

    /** Pure-JVM URL sanitizer (unit-tested without Android runtime). */
    public static String cleanUrlString(String rawUrl) {
        if (rawUrl == null || rawUrl.length() > 4096 || rawUrl.trim().isEmpty()) return rawUrl;
        String current = rawUrl.trim();
        // Up to 2 unwrap hops for nested l.facebook.com/l.php?u=... wrappers
        for (int hop = 0; hop < 2; hop++) {
            String unwrapped = tryUnwrapShim(current);
            if (unwrapped == null || unwrapped.equals(current)) break;
            current = unwrapped;
        }
        return stripTrackingQueryParams(current);
    }

    private static String tryUnwrapShim(String url) {
        try {
            URI parsed = URI.create(url);
            String scheme = parsed.getScheme();
            String host = parsed.getHost();
            if (scheme == null || host == null) return null;
            String schemeLower = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(schemeLower) && !"https".equals(schemeLower)) return null;
            if (!SHIM_HOSTS.contains(host.toLowerCase(Locale.ROOT))) return null;
            String path = parsed.getPath();
            if (path == null || !path.startsWith("/l.php")) return null;
            String rawQuery = parsed.getRawQuery();
            if (rawQuery == null || rawQuery.isEmpty()) return null;
            for (String pair : rawQuery.split("&")) {
                int eq = pair.indexOf('=');
                if (eq <= 0) continue;
                String k = pair.substring(0, eq);
                if ("u".equals(k)) {
                    String rawVal = pair.substring(eq + 1).replace("+", "%2B");
                    String decoded = URLDecoder.decode(rawVal, "UTF-8").trim();
                    if (isSafeHttpUrl(decoded)) {
                        return decoded;
                    }
                    return null;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean isSafeHttpUrl(String url) {
        if (url == null || url.isEmpty() || url.length() > 4096) return false;
        for (int i = 0; i < url.length(); i++) {
            if (Character.isISOControl(url.charAt(i))) return false;
        }
        try {
            URI u = URI.create(url);
            String s = u.getScheme();
            if (s == null || u.getHost() == null || u.getHost().isEmpty()) return false;
            String sl = s.toLowerCase(Locale.ROOT);
            return "http".equals(sl) || "https".equals(sl);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String stripTrackingQueryParams(String url) {
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        try {
            URI parsed = URI.create(url);
            String scheme = parsed.getScheme();
            if (scheme == null) return url;
            String sl = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(sl) && !"https".equals(sl)) return url;
        } catch (Throwable ignored) {
            return url;
        }

        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + fragment;

        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder(query.length());
        boolean changed = false;
        for (String part : parts) {
            if (part.isEmpty()) {
                changed = true;
                continue;
            }
            int eq = part.indexOf('=');
            String rawKey = eq >= 0 ? part.substring(0, eq) : part;
            String keyLower = rawKey.toLowerCase(Locale.ROOT);
            if (isTrackingKey(keyLower)) {
                changed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!changed) return url;
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    private static boolean isTrackingKey(String keyLower) {
        if (keyLower.startsWith("utm_") || keyLower.startsWith("fb_action_")
                || keyLower.startsWith("fb_ref") || keyLower.startsWith("__cft__")) {
            return true;
        }
        if (EXTENDED_AD_ATTRIBUTION_PARAMS.contains(keyLower)
                && MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_AD_ATTRIBUTION_LINKS)) {
            return true;
        }
        return TRACKING_PARAMS.contains(keyLower);
    }
}
